package com.atsuishio.superbwarfare.api.vehicle.render

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.aircraft.AircraftTvGuidance
import com.atsuishio.superbwarfare.api.projectile.FarProjectileAccess
import com.atsuishio.superbwarfare.api.projectile.ProjectileTrackingState
import com.atsuishio.superbwarfare.api.vehicle.deck.DeckSurfaceEntity
import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.mixins.FarProjectileTrackedEntityAccessor
import it.unimi.dsi.fastutil.ints.Int2ObjectMap
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import it.unimi.dsi.fastutil.objects.ObjectCollection
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.network.ServerPlayerConnection
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraftforge.event.TickEvent.LevelTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent
import net.minecraftforge.event.level.LevelEvent.Unload
import net.minecraftforge.event.server.ServerStoppedEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import java.util.Collections
import java.util.IdentityHashMap
import kotlin.math.sqrt

interface TrackingStamp {
    fun `sbw$stamp`(): Long

    fun `sbw$setStamp`(stamp: Long)
}

@EventBusSubscriber(modid = "superbwarfare")
object EntityTrackingIndex {
    private val seen = IdentityHashMap<ServerPlayerConnection, MutableSet<Any>>()
    private const val FAR_PROJECTILE = 1
    private const val DECK = 2
    private const val PROJECTILE = 4
    private const val MARGIN = 64.0
    private val snapshots = IdentityHashMap<Int2ObjectMap<*>, Snapshot>()
    private var epoch: Long = 0L
    private var levelTicks: Int = 0
    private var pass: Long = 0L
    private val VERIFY: Boolean = java.lang.Boolean.getBoolean("sbw.trackingIndexVerify")

    var verifiedSkips: Long = 0L
        private set

    var verifyFailures: Long = 0L
        private set

    @SubscribeEvent
    fun onRoundJoin(event: EntityJoinLevelEvent) {
        val shot = event.entity
        if (event.level is ServerLevel && shot is Projectile && shot is FarProjectileAccess && shot.farProjectileUsesLoadedFlight()) {
            val shooter = shot.owner as? ServerPlayer ?: return
            (shot as ProjectileTrackingState).`sbw$rememberOriginalShooter`(shooter.id)
        }
    }

    internal fun isOriginalShooter(entity: Entity, player: ServerPlayer): Boolean =
        entity is Projectile &&
            entity.level() === player.level() &&
            player.isAlive &&
            (entity as ProjectileTrackingState).`sbw$originalShooter`() == player.id.toLong()

    @SubscribeEvent
    fun onLevelTick(event: LevelTickEvent) {
        if (!event.level.isClientSide) {
            levelTick(event.phase === Phase.START)
        }
    }

    @SubscribeEvent
    fun onLevelUnload(event: Unload) {
        if (event.level is ServerLevel) {
            snapshots.clear()
            epoch++
        }
    }

    @SubscribeEvent
    fun onServerStopped(event: ServerStoppedEvent) {
        seen.clear()
        snapshots.clear()
    }

    @SubscribeEvent
    fun onPlayerLoggedOut(event: PlayerLoggedOutEvent) {
        val player = event.entity as? ServerPlayer ?: return
        seen.remove(player.connection)
    }

    @JvmStatic
    fun added(connection: ServerPlayerConnection, tracked: Any) {
        seen.getOrPut(connection) { Collections.newSetFromMap(IdentityHashMap()) }.add(tracked)
    }

    @JvmStatic
    fun removed(connection: ServerPlayerConnection, tracked: Any) {
        val mine = seen[connection] ?: return
        mine.remove(tracked)
        if (mine.isEmpty()) {
            seen.remove(connection)
        }
    }

    @JvmStatic
    fun mapChanged() {
        epoch++
    }

    @JvmStatic
    fun levelTick(start: Boolean) {
        epoch++
        levelTicks += if (start) 1 else -1
        if (levelTicks < 0) {
            levelTicks = 0
        }
    }

    private fun snapshot(map: Int2ObjectMap<*>): Snapshot {
        val old = snapshots[map]
        if (old != null && old.epoch == epoch) {
            return old
        }
        val snap = Snapshot(map, epoch, map.size)
        var i = 0
        val iterator = map.values.iterator()
        while (iterator.hasNext() && i < snap.size) {
            val tracked = iterator.next()
            val entity = (tracked as FarProjectileTrackedEntityAccessor).`sbw$entity`()
            snap.tracked[i] = tracked
            snap.entities[i] = entity
            snap.xs[i] = entity.x
            snap.zs[i] = entity.z
            snap.kinds[i] = (
                (if (entity is FarProjectileAccess) FAR_PROJECTILE else 0) or
                    (if (entity is DeckSurfaceEntity) DECK else 0) or
                    (if (entity is Projectile) PROJECTILE else 0)
                ).toByte()
            if (entity is Projectile && entity is FarProjectileAccess) {
                snap.shooterIds[i] = (entity as ProjectileTrackingState).`sbw$originalShooter`()
            }
            i++
        }
        snapshots[map] = snap
        return snap
    }

    @JvmStatic
    fun candidates(map: Int2ObjectMap<*>, player: ServerPlayer, viewDistance: Int): ObjectCollection<*> {
        val all = map.values
        if (!VehicleConfig.ENTITY_TRACKING_INDEX.get() || levelTicks > 0) {
            return all
        }
        val snap = snapshot(map)
        val reach = viewDistance * 16.0 + MARGIN
        val reachSquared = reach * reach
        val far = FarTerrainServer.INSTANCE.raisesProjectileRange(player)
        val operators = AircraftTvGuidance.INSTANCE.hasOperators()
        val px = player.x
        val pz = player.z
        pass++
        val stamp = pass
        val out = ObjectArrayList<Any>()
        val xs = snap.xs
        val zs = snap.zs
        val kinds = snap.kinds
        for (i in 0 until snap.size) {
            val dx = xs[i] - px
            val dz = zs[i] - pz
            val kind = kinds[i].toInt()
            if (dx * dx + dz * dz > reachSquared &&
                (!far || (kind and FAR_PROJECTILE) == 0) &&
                snap.shooterIds[i] != player.id.toLong() &&
                (kind and DECK) == 0 &&
                snap.entities[i] !== player
            ) {
                if (!operators || (kind and PROJECTILE) == 0) continue
                val entity = snap.entities[i] ?: continue
                if (AircraftTvGuidance.INSTANCE.operatorOf(entity) != player.uuid) continue
            }
            val tracked = snap.tracked[i] ?: continue
            (tracked as? TrackingStamp)?.`sbw$setStamp`(stamp)
            out.add(tracked)
        }

        val mine = seen[player.connection]
        if (mine != null) {
            val iterator = mine.iterator()
            while (iterator.hasNext()) {
                val tracked = iterator.next()
                val stamped = tracked as? TrackingStamp
                if (stamped == null || stamped.`sbw$stamp`() != stamp) {
                    val entity = (tracked as? FarProjectileTrackedEntityAccessor)?.`sbw$entity`()
                    if (entity == null || map.get(entity.id) !== tracked) {
                        iterator.remove()
                    } else {
                        out.add(tracked)
                    }
                }
            }
            if (mine.isEmpty()) {
                seen.remove(player.connection)
            }
        }

        if (VERIFY) {
            verify(all, out, player, viewDistance)
        }
        return out
    }

    private fun verify(all: ObjectCollection<*>, out: List<Any>, player: ServerPlayer, viewDistance: Int) {
        val kept = Collections.newSetFromMap(IdentityHashMap<Any, Boolean>()).apply { addAll(out) }
        for (tracked in all) {
            if (tracked in kept) continue
            val accessor = tracked as FarProjectileTrackedEntityAccessor
            val entity = accessor.`sbw$entity`()
            val range = FarTerrainServer.INSTANCE.projectileTrackingRange(player, entity, viewDistance * 16)
            val dx = player.x - entity.x
            val dz = player.z - entity.z
            if (!accessor.`sbw$seenBy`().contains(player.connection) &&
                (dx * dx + dz * dz > range * range || !entity.broadcastToPlayer(player))
            ) {
                verifiedSkips++
                if (verifiedSkips % 1_000_000L == 0L) {
                    Mod.LOGGER.info("TRACKING_INDEX verified {} skips, {} failures", verifiedSkips, verifyFailures)
                }
            } else {
                verifyFailures++
                if (verifyFailures <= 20L) {
                    Mod.LOGGER.error(
                        "TRACKING_INDEX skipped {} seen by {} at {} blocks",
                        entity,
                        player.gameProfile.name,
                        sqrt(dx * dx + dz * dz)
                    )
                }
            }
        }
    }

    private class Snapshot(
        val map: Int2ObjectMap<*>,
        val epoch: Long,
        val size: Int
    ) {
        val tracked = arrayOfNulls<Any>(size)
        val entities = arrayOfNulls<Entity>(size)
        val xs = DoubleArray(size)
        val zs = DoubleArray(size)
        val kinds = ByteArray(size)
        val shooterIds = LongArray(size) { Long.MIN_VALUE }
    }
}
