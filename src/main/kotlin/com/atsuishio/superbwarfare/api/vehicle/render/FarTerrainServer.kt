package com.atsuishio.superbwarfare.api.vehicle.render

import com.atsuishio.superbwarfare.api.aircraft.AircraftTvGuidance
import com.atsuishio.superbwarfare.api.projectile.FarProjectileAccess
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries
import com.atsuishio.superbwarfare.api.vehicle.deck.DeckSurfaceEntity
import com.atsuishio.superbwarfare.config.server.FarRenderConfig
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.receive.FarTerrainPlan
import com.atsuishio.superbwarfare.network.message.send.FarTerrainAck
import com.atsuishio.superbwarfare.network.message.send.FarTerrainRequest
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet
import it.unimi.dsi.fastutil.longs.LongOpenHashSet
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.TicketType
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.Entity.RemovalReason
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import java.util.UUID
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.max

object FarTerrainServer {
    private val ticket: TicketType<Long> = TicketType.create("sbw_far_terrain", { a, b -> a.compareTo(b) }, 60)
    private val tvTicket: TicketType<Long> = TicketType.create("sbw_tv_munition", { a, b -> a.compareTo(b) }, 40)
    private val sessions = HashMap<UUID, Session>()
    private val leased = HashMap<ServerLevel, MutableSet<Long>>()
    private val tvLeased = HashMap<ServerLevel, MutableSet<Long>>()
    private val discoveries = HashMap<ServerLevel, FarVehicleDiscovery>()
    private var clock: Long = 0L
    private var sessionsVersion: Long = 0L
    private var observerPlayer: ServerPlayer? = null
    private var observerLevel: Any? = null
    private var observerClock: Long = -1L
    private var observerVersion: Long = -1L
    private var observerActive: Boolean = false

    const val PROJECTILE_VISIBILITY_RADIUS: Int = 16384

    fun request(player: ServerPlayer, request: FarTerrainRequest) {
        sessionsVersion++
        if (request.dimension != player.level().dimension().location().toString()) return
        if (request.viewChunks !in 2..32) return
        val normalizedToken = runCatching { UUID.fromString(request.token).toString() }.getOrNull()
        if (normalizedToken != request.token) return
        if (!request.enabled) {
            sessions.remove(player.uuid)
            return
        }
        if (FarTerrainView.parse(request.visibleVehicles, request.cameraOffsetX, request.cameraOffsetZ) == null) {
            return
        }
        val existing = sessions[player.uuid]
        if (existing != null && existing.token == request.token && existing.level === player.serverLevel()) {
            if (existing.view != request.viewChunks) {
                existing.lastSelection = -100L
            }
            existing.view = request.viewChunks
            existing.touched = clock
        } else {
            sessions[player.uuid] = Session(request.token, player.serverLevel(), request.viewChunks, clock)
        }
    }

    fun ack(player: ServerPlayer, ack: FarTerrainAck) {
        val state = sessions[player.uuid] ?: return
        val chunks = LongOpenHashSet(ack.chunks)
        val accepted = state.level === player.serverLevel() &&
            ack.chunks.isEmpty() &&
            chunks.size == ack.chunks.size &&
            state.gate.acknowledge(ack.token, ack.dimension, ack.revision, chunks)
        EliteDiagnostics.record(
            player,
            "far_terrain",
            "ACK_RECEIVED",
            "accepted",
            accepted,
            "token",
            ack.token,
            "revision",
            ack.revision,
            "current_revision",
            state.revision,
            "ready_chunks",
            ack.chunks.size,
            "sent_chunks",
            0
        )
    }

    internal fun needsVehicleVisibility(publishing: Boolean): Boolean =
        FarVehicleObservationCadence.INSTANCE.needsVisibilityBeforeTick(clock, publishing, sessions.isNotEmpty())

    fun radius(player: ServerPlayer): Int = sessions[player.uuid]?.radius ?: 0

    fun revision(player: ServerPlayer): Long = sessions[player.uuid]?.revision ?: -1L

    fun token(player: ServerPlayer): String = sessions[player.uuid]?.token ?: ""

    @JvmStatic
    fun admitsEffect(player: ServerPlayer, x: Double, z: Double): Boolean {
        val activeRound = ProjectileCollisionQueries.currentProjectile()
        if (activeRound != null &&
            activeRound.level() === player.serverLevel() &&
            AircraftTvGuidance.INSTANCE.operatorOf(activeRound) == player.uuid
        ) {
            return true
        }
        val state = sessions[player.uuid] ?: return false
        return FarRenderConfig.ENABLED.get() &&
            state.level === player.serverLevel() &&
            clock - state.touched <= FarTerrainPolicy.REQUEST_TTL &&
            FarTerrainPolicy.inside(player.x, player.z, x, z, state.radius)
    }

    internal fun tvTargetChunks(x: Double, z: Double, vx: Double, vz: Double): Set<Long> {
        val result = LongLinkedOpenHashSet()
        if (x.isInfinite() || x.isNaN() || z.isInfinite() || z.isNaN()) return result
        val cx = FarTerrainPolicy.chunk(x)
        val cz = FarTerrainPolicy.chunk(z)
        for (dx in -1..1) {
            for (dz in -1..1) {
                result.add(FarTerrainPolicy.key(cx + dx, cz + dz))
            }
        }
        if (!vx.isInfinite() && !vx.isNaN() && !vz.isInfinite() && !vz.isNaN()) {
            val horizSpeed = hypot(vx, vz)
            if (horizSpeed > 0.1) {
                val leadDist = (horizSpeed * 6.0).coerceIn(16.0, 64.0)
                val steps = ceil(leadDist / 12.0).toInt().coerceIn(1, 6)
                val nx = vx / horizSpeed
                val nz = vz / horizSpeed
                for (step in 1..steps) {
                    val dist = leadDist * step.toDouble() / steps.toDouble()
                    val lx = FarTerrainPolicy.chunk(x + nx * dist)
                    val lz = FarTerrainPolicy.chunk(z + nz * dist)
                    result.add(FarTerrainPolicy.key(lx, lz))
                    result.add(FarTerrainPolicy.key(lx + 1, lz))
                    result.add(FarTerrainPolicy.key(lx - 1, lz))
                    result.add(FarTerrainPolicy.key(lx, lz + 1))
                    result.add(FarTerrainPolicy.key(lx, lz - 1))
                }
            }
        }
        return result
    }

    fun ensureTvMunitionChunks(level: ServerLevel, munition: Entity) {
        val active = tvLeased.getOrPut(level) { LongLinkedOpenHashSet() }
        val vel = munition.deltaMovement
        for (key in tvTargetChunks(munition.x, munition.z, vel.x, vel.z)) {
            if (active.add(key)) {
                level.chunkSource.addRegionTicket(tvTicket, ChunkPos(key), 0, key)
            }
        }
    }

    private fun tickTvMunitionChunks() {
        val desired = HashMap<ServerLevel, MutableSet<Long>>()
        for (munition in AircraftTvGuidance.INSTANCE.activeMunitions()) {
            val level = munition.level() as? ServerLevel ?: continue
            val chunks = desired.getOrPut(level) { LongLinkedOpenHashSet() }
            val vel = munition.deltaMovement
            chunks.addAll(tvTargetChunks(munition.x, munition.z, vel.x, vel.z))
        }

        val levelIter = tvLeased.entries.iterator()
        while (levelIter.hasNext()) {
            val (level, active) = levelIter.next()
            val target = desired[level] ?: emptySet()
            val chunkIter = active.iterator()
            while (chunkIter.hasNext()) {
                val key = chunkIter.next()
                if (key !in target) {
                    level.chunkSource.removeRegionTicket(tvTicket, ChunkPos(key), 0, key)
                    chunkIter.remove()
                }
            }
            if (active.isEmpty() && level !in desired) {
                levelIter.remove()
            }
        }

        for ((level, chunks) in desired) {
            val active = tvLeased.getOrPut(level) { LongLinkedOpenHashSet() }
            for (key in chunks) {
                if (active.add(key) || clock % 20L == 0L) {
                    level.chunkSource.addRegionTicket(tvTicket, ChunkPos(key), 0, key)
                }
            }
        }
    }

    @JvmStatic
    @JvmOverloads
    fun rememberEffect(level: ServerLevel, position: Vec3, size: Double = 8.0) {
    }

    @JvmStatic
    fun projectileTrackingRange(player: ServerPlayer, entity: Entity, normal: Int): Int = when {
        entity is FarProjectileAccess && EntityTrackingIndex.isOriginalShooter(entity, player) -> Int.MAX_VALUE
        entity is FarProjectileAccess && observerActive(player) -> max(normal, PROJECTILE_VISIBILITY_RADIUS)
        entity is Projectile && AircraftTvGuidance.INSTANCE.operatorOf(entity) == player.uuid -> max(normal, PROJECTILE_VISIBILITY_RADIUS)
        entity is DeckSurfaceEntity -> normal + (entity.deckSurface()?.radius?.toInt() ?: 0)
        else -> normal
    }

    @JvmStatic
    fun raisesProjectileRange(player: ServerPlayer): Boolean = observerActive(player)

    private fun observerActive(player: ServerPlayer): Boolean {
        if (player === observerPlayer &&
            player.level() === observerLevel &&
            clock == observerClock &&
            sessionsVersion == observerVersion
        ) {
            return observerActive
        }
        observerActive = observerActiveUncached(player)
        observerPlayer = player
        observerLevel = player.level()
        observerClock = clock
        observerVersion = sessionsVersion
        return observerActive
    }

    private fun observerActiveUncached(player: ServerPlayer): Boolean {
        val state = sessions[player.uuid] ?: return false
        return FarRenderConfig.ENABLED.get() &&
            state.level === player.serverLevel() &&
            clock - state.touched <= FarTerrainPolicy.REQUEST_TTL
    }

    internal fun ownsTerrainTicket(level: ServerLevel, chunk: Long): Boolean =
        leased[level]?.contains(chunk) == true

    fun frame(player: ServerPlayer, updates: List<FarVehicleSnapshot>): List<FarVehicleSnapshot> {
        val state = sessions[player.uuid] ?: return emptyList()
        val index = FarVehicleIndex.get(state.level)
        val live = state.selected.filterTo(LinkedHashSet()) { id ->
            val position = index.positions[id]
            val vehicle = state.level.getEntity(id)
            position != null && (vehicle == null || !vehicle.isRemoved) && (vehicle == null || !vehicle.isInvisible)
        }
        return state.publication.reconcile(live, updates)
    }

    fun selected(player: ServerPlayer, vehicle: VehicleEntity): Boolean {
        val state = sessions[player.uuid] ?: return false
        return state.level === player.serverLevel() && vehicle.uuid in state.selected
    }

    fun ready(player: ServerPlayer, vehicle: VehicleEntity): Boolean = selected(player, vehicle)

    fun selectedIds(player: ServerPlayer): Set<UUID> {
        val state = sessions[player.uuid] ?: return emptySet()
        return if (state.level === player.serverLevel()) state.selected else emptySet()
    }

    @JvmStatic
    fun changed(level: Level, chunk: Long) {
    }

    fun remember(vehicle: VehicleEntity) {
        val level = vehicle.level() as? ServerLevel ?: return
        FarVehicleIndex.get(level).put(vehicle.uuid, vehicle.x, vehicle.z)
    }

    fun departed(vehicle: VehicleEntity) {
        val level = vehicle.level() as? ServerLevel ?: return
        if (vehicle.removalReason?.shouldDestroy() == true || vehicle.removalReason == RemovalReason.CHANGED_DIMENSION) {
            FarVehicleIndex.get(level).remove(vehicle.uuid)
        } else {
            remember(vehicle)
        }
    }

    fun tick(server: MinecraftServer, vehicles: List<VehicleEntity>) {
        clock++
        sessions.entries.removeIf { (id, state) ->
            val player = server.playerList.getPlayer(id)
            player == null || player.serverLevel() !== state.level
        }
        if (FarVehicleObservationCadence.INSTANCE.observesAt(clock)) {
            for (vehicle in vehicles) {
                remember(vehicle)
            }
        }

        for (player in server.playerList.players) {
            val state = sessions[player.uuid] ?: continue
            val level = state.level
            val radius = max(
                FarTerrainPolicy.radius(state.view, server.playerList.viewDistance),
                FarRenderConfig.RANGE.get().coerceIn(FarTerrainPolicy.MIN_ACQUISITION_RADIUS, FarTerrainPolicy.MAX_ACQUISITION_RADIUS)
            )
            if (!FarRenderConfig.ENABLED.get()) {
                state.selected = emptySet()
                if (state.gate.update(radius, emptySet(), emptySet())) {
                    MinecraftUtil.sendPacketTo(
                        player,
                        FarTerrainPlan(
                            state.token,
                            level.dimension().location().toString(),
                            state.revision,
                            radius,
                            emptyList(),
                            emptyList()
                        )
                    )
                }
                continue
            }

            val center = FarTerrainPolicy.key(FarTerrainPolicy.chunk(player.x), FarTerrainPolicy.chunk(player.z))
            if (state.discoveryCenter == Long.MIN_VALUE ||
                abs(FarTerrainPolicy.x(center) - FarTerrainPolicy.x(state.discoveryCenter)) > max(1, radius / 64) ||
                abs(FarTerrainPolicy.z(center) - FarTerrainPolicy.z(state.discoveryCenter)) > max(1, radius / 64) ||
                !state.discovery.hasNext() ||
                state.radius != radius
            ) {
                state.discoveryCenter = center
                state.discovery = discoveryChunks(center, radius / 16).iterator()
            }
            discoveries.getOrPut(level) { FarVehicleDiscovery(level) }.pump(state.discovery, clock)

            if (clock - state.lastSelection >= 10L || radius != state.radius) {
                state.lastSelection = clock
                val index = FarVehicleIndex.get(level)
                val maxVehicles = FarRenderConfig.MAX_VEHICLES.get()
                val candidates = index.positions.entries
                    .asSequence()
                    .filter { FarTerrainPolicy.inside(player.x, player.z, it.value.x, it.value.z, radius) }
                    .sortedWith(
                        compareBy<Map.Entry<UUID, FarVehicleIndex.Position>> {
                            val dx = it.value.x - player.x
                            val dz = it.value.z - player.z
                            FarTerrainPolicy.selectionDistance(dx * dx + dz * dz, it.key in state.selected)
                        }.thenBy { it.key }
                    )
                    .take(maxVehicles)
                    .toList()
                val reconciled = FarVehicleSubscription.reconcile(
                    state.selected,
                    index.positions.keys,
                    candidates.map { it.key },
                    maxVehicles
                )
                state.selected = reconciled.filterTo(LinkedHashSet()) { id ->
                    val pos = index.positions[id]
                    if (pos == null) {
                        false
                    } else if (id !in state.selected &&
                        level.areEntitiesLoaded(
                            FarTerrainPolicy.key(
                                FarTerrainPolicy.chunk(pos.x),
                                FarTerrainPolicy.chunk(pos.z)
                            )
                        ) &&
                        level.getEntity(id) == null
                    ) {
                        index.remove(id)
                        false
                    } else {
                        true
                    }
                }
            }

            if (state.gate.update(radius, emptySet(), emptySet())) {
                MinecraftUtil.sendPacketTo(
                    player,
                    FarTerrainPlan(
                        state.token,
                        level.dimension().location().toString(),
                        state.revision,
                        radius,
                        emptyList(),
                        emptyList()
                    )
                )
            }

            if (clock % 20L == 0L && EliteDiagnostics.isServerEnabled()) {
                val loadedCount = state.selected.count { id -> level.getEntity(id) is VehicleEntity }
                EliteDiagnostics.record(
                    player,
                    "far_terrain",
                    "SERVER_STATE",
                    "token",
                    state.token,
                    "revision",
                    state.revision,
                    "radius",
                    radius,
                    "selected",
                    state.selected.size,
                    "loaded",
                    loadedCount,
                    "terrain_streaming",
                    false,
                    "desired_chunks",
                    0,
                    "sent_chunks",
                    0,
                    "leased_chunks",
                    leased[level]?.size ?: 0,
                    "indexed_vehicles",
                    FarVehicleIndex.get(level).positions.size
                )
            }
        }

        val required = HashMap<ServerLevel, MutableSet<Long>>()
        for (state in sessions.values) {
            if (!FarRenderConfig.ENABLED.get()) continue
            val target = required.getOrPut(state.level) { LongLinkedOpenHashSet() }
            val index = FarVehicleIndex.get(state.level)
            for (id in state.selected) {
                val pos = index.positions[id] ?: continue
                target.add(FarTerrainPolicy.key(FarTerrainPolicy.chunk(pos.x), FarTerrainPolicy.chunk(pos.z)))
            }
        }

        for ((level, active) in leased) {
            val keep = required[level] ?: emptySet()
            val stale = active.filter { it !in keep }
            for (key in stale) {
                level.chunkSource.removeRegionTicket(ticket, ChunkPos(key), 2, key)
                active.remove(key)
            }
        }

        var remainingTickets = FarTerrainDelivery.NEW_TICKETS_PER_TICK
        FarTerrainDelivery.forEachPrioritized(emptyMap(), required) { level, key ->
            val active = leased.getOrPut(level) { LongLinkedOpenHashSet() }
            if (key !in active) {
                if (remainingTickets > 0) {
                    level.chunkSource.addRegionTicket(ticket, ChunkPos(key), 2, key)
                    active.add(key)
                    remainingTickets--
                }
            } else if (clock % 20L == 0L) {
                level.chunkSource.addRegionTicket(ticket, ChunkPos(key), 2, key)
            }
        }

        tickTvMunitionChunks()
    }

    private fun discoveryChunks(center: Long, radius: Int): Sequence<Long> = sequence {
        val cx = FarTerrainPolicy.x(center)
        val cz = FarTerrainPolicy.z(center)
        yield(center)
        for (ring in 1..radius) {
            for (dx in -ring..ring) {
                for (dz in listOf(-ring, ring)) {
                    if (dx * dx + dz * dz <= radius * radius) {
                        yield(FarTerrainPolicy.key(cx + dx, cz + dz))
                    }
                }
            }
            for (dz in (-ring + 1) until ring) {
                for (dx in listOf(-ring, ring)) {
                    if (dx * dx + dz * dz <= radius * radius) {
                        yield(FarTerrainPolicy.key(cx + dx, cz + dz))
                    }
                }
            }
        }
    }

    fun clear() {
        for ((level, active) in leased) {
            for (key in active) {
                level.chunkSource.removeRegionTicket(ticket, ChunkPos(key), 0, key)
            }
        }
        for ((level, active) in tvLeased) {
            for (key in active) {
                level.chunkSource.removeRegionTicket(tvTicket, ChunkPos(key), 0, key)
            }
        }
        sessionsVersion++
        leased.clear()
        tvLeased.clear()
        sessions.clear()
        discoveries.clear()
        clock = 0L
    }

    private class Session(
        val token: String,
        val level: ServerLevel,
        var view: Int,
        var touched: Long
    ) {
        val gate = FarTerrainHandshake(token, level.dimension().location().toString())
        val revision: Long
            get() = gate.revision
        val radius: Int
            get() = gate.radius
        var selected: Set<UUID> = emptySet()
        val publication = FarVehiclePublication<FarVehicleSnapshot> { UUID.fromString(it.uuid) }
        var discovery: Iterator<Long> = emptyList<Long>().iterator()
        var discoveryCenter: Long = Long.MIN_VALUE
        var lastSelection: Long = -100L
    }
}
