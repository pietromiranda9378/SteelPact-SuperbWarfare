package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainServer
import com.atsuishio.superbwarfare.config.server.ProjectileConfig
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.mixins.RoundManagerChunkMapAccessor
import com.atsuishio.superbwarfare.network.NetworkRegistry
import com.atsuishio.superbwarfare.network.message.receive.DetachedRoundBurstMessage
import io.netty.buffer.Unpooled
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
import it.unimi.dsi.fastutil.ints.IntArrayList
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
import java.io.ByteArrayOutputStream
import java.util.IdentityHashMap
import java.util.UUID
import net.minecraft.core.SectionPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.Entity.RemovalReason
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.entity.EntityInLevelCallback
import net.minecraft.world.phys.AABB
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.entity.IEntityAdditionalSpawnData
import net.minecraftforge.event.ForgeEventFactory
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.ServerTickEvent
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.entity.EntityLeaveLevelEvent
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent
import net.minecraftforge.event.level.LevelEvent.Unload
import net.minecraftforge.event.server.ServerStoppedEvent
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.network.NetworkDirection
import net.minecraftforge.network.PacketDistributor

@EventBusSubscriber(modid = "superbwarfare")
object RoundManager {
    private const val NOT_INDEXED: Long = Long.MIN_VALUE
    private const val BURST_BYTES: Int = 98304
    private const val PAIRING_INTERVAL: Long = 4L

    private val levels = IdentityHashMap<ServerLevel, Rounds>()
    private val outs = IdentityHashMap<ServerPlayer, Out>()
    private var count: Int = 0
    private var entityLoopLevel: ServerLevel? = null

    @JvmStatic
    fun active(): Boolean = count > 0

    @JvmStatic
    fun count(level: ServerLevel): Int = levels[level]?.byId?.size ?: 0

    @JvmStatic
    fun isDetached(entity: Entity): Boolean = roundOf(entity) != null

    private fun eligible(entity: Entity): Boolean {
        if (entity.type === ModEntities.PROJECTILE.get() || entity.type === ModEntities.SMALL_CANNON_SHELL.get()) {
            return (entity as SmoothedBallisticProjectile).smoothsBallisticFlight() && !entity.isPassenger && !entity.isVehicle
        }
        return false
    }

    private fun roundOf(entity: Entity): Round? {
        val level = entity.level() as? ServerLevel ?: return null
        if (count == 0) return null
        val round = levels[level]?.byId?.get(entity.id) ?: return null
        return round.takeIf { it.entity === entity }
    }

    @JvmStatic
    fun add(level: ServerLevel, entity: Entity): Boolean? {
        if (entity.isRemoved || !eligible(entity) || !ProjectileConfig.DETACHED_GUN_ROUNDS.get()) {
            return null
        }
        if (FarProjectileSimulation.isBelowBedrock(level, entity.position().y)) {
            entity.discard()
            return false
        }
        val rounds = levels.getOrPut(level) { Rounds(level) }
        if (rounds.byUuid.containsKey(entity.uuid) || level.entities.get(entity.uuid) != null) {
            return null
        }
        if (MinecraftForge.EVENT_BUS.post(EntityJoinLevelEvent(entity, level, false)) || entity.isRemoved) {
            return false
        }

        val round = Round(entity, rounds)
        if (entityLoopLevel === level) {
            round.skipTick = level.gameTime
        }
        rounds.list.add(round)
        rounds.byId.put(entity.id, round)
        rounds.byUuid[entity.uuid] = round
        count++
        entity.setLevelCallback(round)
        if (entity is ProjectileEntity) {
            rounds.index(round)
        }
        pair(round, level.players(), trackingRange(level, entity))
        entity.onAddedToWorld()
        ActiveProjectileReduction.admitted(entity)
        return true
    }

    @JvmStatic
    fun find(level: ServerLevel, id: Int): Entity? = levels[level]?.byId?.get(id)?.entity

    @JvmStatic
    fun find(level: ServerLevel, uuid: UUID): Entity? = levels[level]?.byUuid?.get(uuid)?.entity

    @JvmStatic
    fun <T : Entity> addTargets(level: Level, box: AABB, out: MutableList<in T>, except: Entity?, type: Class<T>) {
        if (count == 0) return
        val serverLevel = level as? ServerLevel ?: return
        val rounds = levels[serverLevel] ?: return
        if (rounds.targets.isEmpty) return

        val x0 = SectionPos.posToSectionCoord(box.minX - 2.0)
        val x1 = SectionPos.posToSectionCoord(box.maxX + 2.0)
        val z0 = SectionPos.posToSectionCoord(box.minZ - 2.0)
        val z1 = SectionPos.posToSectionCoord(box.maxZ + 2.0)

        if ((x1 - x0 + 1).toLong() * (z1 - z0 + 1).toLong() > rounds.targets.size * 4L) {
            val iterator = rounds.targets.values.iterator()
            while (iterator.hasNext()) {
                val list = iterator.next()
                val chunk = list.first().entity.chunkPosition()
                if (chunk.x in x0..x1 && chunk.z in z0..z1 && rounds.level.chunkSource.getChunkNow(chunk.x, chunk.z) != null) {
                    for (round in list) {
                        offer(round.entity, box, out, except, type)
                    }
                }
            }
        } else {
            for (x in x0..x1) {
                for (z in z0..z1) {
                    val list = rounds.targets.get(ChunkPos.asLong(x, z)) ?: continue
                    if (rounds.level.chunkSource.getChunkNow(x, z) != null) {
                        for (round in list) {
                            offer(round.entity, box, out, except, type)
                        }
                    }
                }
            }
        }
    }

    private fun <T : Entity> offer(entity: Entity, box: AABB, out: MutableList<in T>, except: Entity?, type: Class<T>) {
        if (entity != except && !entity.isRemoved && type.isInstance(entity) && entity.boundingBox.intersects(box)) {
            out.add(type.cast(entity))
        }
    }

    @JvmStatic
    fun entityLoop(level: ServerLevel) {
        entityLoopLevel = level
    }

    @JvmStatic
    fun tick(level: ServerLevel) {
        entityLoopLevel = null
        val rounds = levels[level] ?: return
        if (rounds.list.isEmpty()) return

        val profiler = level.profiler
        profiler.push("sbw_detached_rounds")
        updatePairings(rounds)
        flushAll()

        val now = level.gameTime
        val size = rounds.list.size
        for (i in 0 until size) {
            val round = rounds.list[i]
            val entity = round.entity
            if (!entity.isRemoved && round.skipTick != now) {
                if (FarProjectileSimulation.isBelowBedrock(level, entity.position().y)) {
                    entity.discard()
                } else {
                    profiler.push("checkDespawn")
                    entity.checkDespawn()
                    profiler.pop()
                    if (level.isPositionEntityTicking(entity.blockPosition())) {
                        profiler.push("tick")
                        if (!entity.isRemoved) {
                            level.guardEntityTick(level::tickNonPassenger, entity)
                        }
                        profiler.pop()
                        if (!entity.isRemoved) {
                            sendDirtyData(round)
                        }
                    }
                }
            }
        }

        compact(rounds)
        flushAll()
        profiler.pop()
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun serverTick(event: ServerTickEvent) {
        if (event.phase !== Phase.END) return
        if (count == 0 && outs.values.all { it.spawns.isEmpty() && it.removed.isEmpty() }) {
            return
        }
        for (rounds in levels.values) {
            for (round in rounds.list) {
                if (!round.entity.isRemoved) {
                    sendDirtyData(round)
                }
            }
            compact(rounds)
        }
        flushAll()
    }

    @SubscribeEvent
    fun unloaded(event: Unload) {
        val rounds = levels.remove(event.level) ?: return
        for (round in rounds.list) {
            if (!round.entity.isRemoved) {
                round.entity.discard()
            }
        }
        count -= rounds.list.size
    }

    @SubscribeEvent
    fun stopped(event: ServerStoppedEvent) {
        levels.clear()
        outs.clear()
        count = 0
        entityLoopLevel = null
    }

    @SubscribeEvent
    fun loggedOut(event: PlayerLoggedOutEvent) {
        val player = event.entity as? ServerPlayer ?: return
        outs.remove(player)
        for (rounds in levels.values) {
            for (round in rounds.list) {
                round.seenBy.remove(player)
                round.sentTo.remove(player)
            }
        }
    }

    @JvmStatic
    fun sendToTracking(entity: Entity, packet: Any): Boolean {
        val round = roundOf(entity) ?: return false
        if (round.seenBy.isEmpty()) return true
        var vanilla: Packet<*>? = null
        for (player in round.seenBy.toTypedArray()) {
            if (!round.sentTo.contains(player)) {
                outs[player]?.let { flush(it) }
            }
            if (round.sentTo.contains(player) && !player.hasDisconnected()) {
                if (vanilla == null) {
                    vanilla = NetworkRegistry.PACKET_HANDLER.toVanillaPacket(packet, NetworkDirection.PLAY_TO_CLIENT)
                }
                player.connection.send(vanilla)
            }
        }
        return true
    }

    private fun compact(rounds: Rounds) {
        if (!rounds.holes) return
        rounds.holes = false
        val before = rounds.list.size
        rounds.list.removeIf { it.entity.isRemoved }
        count -= before - rounds.list.size
    }

    private fun trackingRange(level: ServerLevel, entity: Entity): Int {
        val scaled = level.server.getScaledTrackingDistance(entity.type.clientTrackingRange() * 16)
        val viewDistance = (level.chunkSource.chunkMap as RoundManagerChunkMapAccessor).`sbw$viewDistance`() * 16
        return minOf(scaled, viewDistance)
    }

    private fun wants(round: Round, player: ServerPlayer, range: Int): Boolean {
        val entity = round.entity
        val dx = player.x - entity.x
        val dz = player.z - entity.z
        val limit = FarTerrainServer.projectileTrackingRange(player, entity, range)
        return dx * dx + dz * dz <= limit * limit && entity.broadcastToPlayer(player)
    }

    private fun pair(round: Round, players: List<ServerPlayer>, range: Int) {
        for (player in players) {
            if (wants(round, player, range)) {
                round.seenBy.add(player)
                outs.getOrPut(player) { Out(player) }.spawns.add(round)
            }
        }
    }

    private fun updatePairings(rounds: Rounds) {
        val level = rounds.level
        val players = level.players()
        val phase = level.gameTime
        for (round in rounds.list) {
            val entity = round.entity
            if (entity.isRemoved || (entity.id + phase) % PAIRING_INTERVAL != 0L) continue
            val range = trackingRange(level, entity)
            for (player in players) {
                val want = wants(round, player, range)
                val has = round.seenBy.contains(player)
                if (want && !has) {
                    round.seenBy.add(player)
                    outs.getOrPut(player) { Out(player) }.spawns.add(round)
                } else if (!want && has) {
                    unpair(round, player)
                }
            }
            for (i in round.seenBy.size - 1 downTo 0) {
                val player = round.seenBy[i]
                if (player.level() != level || player.isRemoved) {
                    unpair(round, player)
                }
            }
        }
    }

    private fun unpair(round: Round, player: ServerPlayer) {
        round.seenBy.remove(player)
        if (round.sentTo.remove(player)) {
            unpaired(round.entity, player)
        }
    }

    private fun unpaired(entity: Entity, player: ServerPlayer) {
        entity.stopSeenByPlayer(player)
        outs.getOrPut(player) { Out(player) }.removed.add(entity.id)
        ForgeEventFactory.onStopEntityTracking(entity, player)
    }

    private fun flushAll() {
        if (outs.isEmpty()) return
        for (out in outs.values.toTypedArray()) {
            flush(out)
        }
    }

    private fun flush(out: Out) {
        val player = out.player
        if (player.hasDisconnected()) {
            out.spawns.clear()
            out.removed.clear()
            return
        }
        if (!out.removed.isEmpty) {
            player.connection.send(ClientboundRemoveEntitiesPacket(IntArrayList(out.removed)))
            out.removed.clear()
        }
        if (out.spawns.isNotEmpty()) {
            val sent = ArrayList<Round>(out.spawns.size)
            val bytes = ByteArrayOutputStream(4096)
            for (round in out.spawns) {
                if (!round.entity.isRemoved && round.seenBy.contains(player) && !round.sentTo.contains(player)) {
                    ProjectileProfileTable.ensureSent(player, round.entity)
                    val record = record(round)
                    if (bytes.size() > 0 && bytes.size() + record.size > BURST_BYTES) {
                        send(player, bytes.toByteArray())
                        bytes.reset()
                    }
                    bytes.write(record)
                    sent.add(round)
                }
            }
            out.spawns.clear()
            if (bytes.size() > 0) {
                send(player, bytes.toByteArray())
            }
            for (round in sent) {
                round.sentTo.add(player)
                round.entity.startSeenByPlayer(player)
                ForgeEventFactory.onStartEntityTracking(round.entity, player)
                FarProjectileTracking.paired(round.entity, player)
            }
        }
    }

    private fun send(player: ServerPlayer, records: ByteArray) {
        NetworkRegistry.PACKET_HANDLER.send(PacketDistributor.PLAYER.with { player }, DetachedRoundBurstMessage(records))
    }

    private fun record(round: Round): ByteArray {
        val entity = round.entity
        val now = round.rounds.level.gameTime
        val cached = round.record
        if (cached != null && round.recordTick == now) {
            return cached
        }

        val buf = FriendlyByteBuf(Unpooled.buffer(256))
        buf.writeVarInt(BuiltInRegistries.ENTITY_TYPE.getId(entity.type))
        buf.writeVarInt(entity.id)
        buf.writeUUID(entity.uuid)
        buf.writeDouble(entity.x)
        buf.writeDouble(entity.y)
        buf.writeDouble(entity.z)
        buf.writeByte(Mth.floor(entity.xRot * 256.0f / 360.0f))
        buf.writeByte(Mth.floor(entity.yRot * 256.0f / 360.0f))
        buf.writeByte((entity.yHeadRot * 256.0f / 360.0f).toInt())
        val motion = entity.deltaMovement
        buf.writeShort((Mth.clamp(motion.x, -3.9, 3.9) * 8000.0).toInt())
        buf.writeShort((Mth.clamp(motion.y, -3.9, 3.9) * 8000.0).toInt())
        buf.writeShort((Mth.clamp(motion.z, -3.9, 3.9) * 8000.0).toInt())

        val extra = FriendlyByteBuf(Unpooled.buffer(128))
        (entity as IEntityAdditionalSpawnData).writeSpawnData(extra)
        buf.writeVarInt(extra.readableBytes())
        buf.writeBytes(extra)
        extra.release()

        entity.entityData.nonDefaultValues?.forEach { it.write(buf) }
        buf.writeByte(255)

        val result = ByteArray(buf.readableBytes())
        buf.readBytes(result)
        buf.release()
        round.record = result
        round.recordTick = now
        return result
    }

    private fun sendDirtyData(round: Round) {
        val data = round.entity.entityData
        if (!data.isDirty) return
        val packed = data.packDirty() ?: return
        if (round.sentTo.isEmpty()) return
        val packet = ClientboundSetEntityDataPacket(round.entity.id, packed)
        for (player in round.sentTo) {
            player.connection.send(packet)
        }
    }

    private class Out(val player: ServerPlayer) {
        val spawns = ArrayList<Round>()
        val removed = IntArrayList()
    }

    private class Round(val entity: Entity, val rounds: Rounds) : EntityInLevelCallback {
        var skipTick: Long = Long.MIN_VALUE
        val seenBy = ArrayList<ServerPlayer>(2)
        val sentTo = ArrayList<ServerPlayer>(2)
        var record: ByteArray? = null
        var recordTick: Long = Long.MIN_VALUE
        var chunk: Long = NOT_INDEXED

        override fun onMove() {
            if (chunk != NOT_INDEXED) {
                rounds.moved(this)
            }
        }

        override fun onRemove(reason: RemovalReason) {
            rounds.removed(this)
        }
    }

    private class Rounds(val level: ServerLevel) {
        val list = ArrayList<Round>()
        val byId = Int2ObjectOpenHashMap<Round>()
        val byUuid = HashMap<UUID, Round>()
        val targets = Long2ObjectOpenHashMap<ArrayList<Round>>()
        var holes: Boolean = false

        fun index(round: Round) {
            round.chunk = round.entity.chunkPosition().toLong()
            targets.computeIfAbsent(round.chunk) { ArrayList(4) }.add(round)
        }

        fun unindex(round: Round) {
            if (round.chunk == NOT_INDEXED) return
            val list = targets.get(round.chunk)
            if (list != null && list.remove(round) && list.isEmpty()) {
                targets.remove(round.chunk)
            }
            round.chunk = NOT_INDEXED
        }

        fun moved(round: Round) {
            if (round.entity.chunkPosition().toLong() != round.chunk) {
                unindex(round)
                index(round)
            }
        }

        fun removed(round: Round) {
            val entity = round.entity
            entity.setLevelCallback(EntityInLevelCallback.NULL)
            unindex(round)
            for (player in round.sentTo) {
                unpaired(entity, player)
            }
            round.sentTo.clear()
            round.seenBy.clear()
            byId.remove(entity.id)
            byUuid.remove(entity.uuid)
            holes = true
            entity.onRemovedFromWorld()
            MinecraftForge.EVENT_BUS.post(EntityLeaveLevelEvent(entity, level))
        }
    }
}
