package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.ServerTickEvent
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.entity.EntityLeaveLevelEvent
import net.minecraftforge.event.level.LevelEvent.Unload
import net.minecraftforge.event.server.ServerStoppedEvent
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import java.util.IdentityHashMap
import java.util.function.Consumer
import kotlin.math.max

@EventBusSubscriber(modid = "superbwarfare")
object FarProjectileSimulation {
    private val dimensions = IdentityHashMap<ServerLevel, Dimension>()
    private var order = FlightOrder<Flight>()
    private val supplementalTurns = ArrayList<Flight>()
    private val terminalChecks = ArrayList<Flight>()
    private val debtChecks = ArrayList<Flight>()
    private var validatingEnd: Boolean = false
    private var reloadedDuringEnd: Boolean = false
    private var supplemental: Entity? = null
    private var stepFlight: Flight? = null
    private var tickStartedNanos: Long = 0L
    private var tickIntervalNanos: Long = 0L
    private var lastDelayWarningNanos: Long = Long.MIN_VALUE
    private var observedProjectiles: Int = 0
    private const val FAR_FLIGHT: String = "sbwCrossedUnloadedColumn"
    private var stepping: Entity? = null
    private var stepFrom: Vec3? = null

    private fun find(level: ServerLevel, entity: Entity): Flight? {
        return dimensions[level]?.byEntity?.get(entity)
    }

    @JvmStatic
    fun flushClock(entity: Entity) {
        val level = entity.level() as? ServerLevel ?: return
        find(level, entity)?.gate?.lifetime?.flush()
    }

    @JvmStatic
    fun restored(entity: Entity) {
        val level = entity.level() as? ServerLevel ?: return
        ActiveProjectileReduction.restored(entity, level)
        val flight = find(level, entity) ?: return
        flight.crossed = entity.persistentData.getBoolean(FAR_FLIGHT)
        flight.gate.lifetime = null
        flight.gate.lifetimeValidAt = Long.MIN_VALUE
        if (validatingEnd) {
            reloadedDuringEnd = true
        }
    }

    private fun optedIn(entity: Entity): Boolean {
        return entity is FarProjectileAccess && entity.farProjectileUsesLoadedFlight()
    }

    private fun gapBeforeFloor(level: ServerLevel, from: Vec3, to: Vec3): Boolean {
        val end = LoadedProjectileFlight.floorPoint(from, to, level.minBuildHeight) ?: to
        return LoadedProjectileFlight.crossesGap(from, end) { x, z ->
            ProjectileCollisionQueries.isLoaded(level, x, z)
        }
    }

    private fun farAfterTravel(
        level: ServerLevel,
        entity: Entity,
        from: Vec3,
        to: Vec3,
        flight: Flight?
    ): Boolean {
        if (flight?.crossed ?: entity.persistentData.getBoolean(FAR_FLIGHT)) {
            return true
        }
        if (!gapBeforeFloor(level, from, to)) {
            return false
        }
        entity.persistentData.putBoolean(FAR_FLIGHT, true)
        flight?.crossed = true
        return true
    }

    @JvmStatic
    fun ignoresNativeExpiry(entity: Entity): Boolean {
        val level = entity.level() as? ServerLevel ?: return false
        if (!optedIn(entity)) {
            return false
        }
        val flight = if (stepping === entity) stepFlight else find(level, entity)
        if (flight?.crossed ?: entity.persistentData.getBoolean(FAR_FLIGHT)) {
            return true
        }
        if (stepping !== entity) {
            return false
        }
        val pos = entity.position()
        return pos.y <= level.minBuildHeight || farAfterTravel(level, entity, stepFrom!!, pos, flight)
    }

    @JvmStatic
    fun isBelowBedrock(level: Level?, y: Double): Boolean {
        if (level == null) return false
        val floor = safeMinBuildHeight(level) ?: return false
        return y < floor
    }

    @JvmStatic
    fun isBelowBedrock(entity: Entity): Boolean {
        val pos = entity.position() ?: return false
        return isBelowBedrock(entity.level(), pos.y)
    }

    private fun safeMinBuildHeight(level: Level): Int? {
        return try {
            level.minBuildHeight
        } catch (_: NullPointerException) {
            null
        }
    }

    @JvmStatic
    fun permitsContactHeight(entity: Entity, hitY: Double): Boolean {
        val level = entity.level() ?: return true
        val floor = safeMinBuildHeight(level) ?: return true
        return hitY >= floor
    }

    @JvmStatic
    fun tickLoadedTerrain(level: ServerLevel, entity: Entity) {
        val from = entity.position()
        val floor = level.minBuildHeight
        if (!optedIn(entity)) {
            if (from.y < floor) {
                entity.discard()
            } else {
                entity.tick()
                if (!entity.isRemoved && entity.position().y < floor) {
                    entity.discard()
                }
            }
            return
        }

        if (from.y <= floor) {
            entity.setPos(from.x, floor.toDouble(), from.z)
            entity.discard()
            return
        }

        val previous = stepping
        val previousFrom = stepFrom
        val previousFlight = stepFlight
        val flight = find(level, entity)
        stepFlight = flight
        stepping = entity
        stepFrom = from
        try {
            entity.tick()
            if (!entity.isRemoved) {
                val to = entity.position()
                val end = LoadedProjectileFlight.floorPoint(from, to, floor)
                if (end == null) {
                    farAfterTravel(level, entity, from, to, flight)
                } else {
                    entity.setPos(end)
                    entity.discard()
                }
            }
        } finally {
            stepping = previous
            stepFrom = previousFrom
            stepFlight = previousFlight
        }
    }

    private fun expire(flight: Flight, allowNativeTerminalTick: Boolean = false): Boolean {
        val projectile = flight.projectile
        if (projectile.isRemoved) {
            return true
        }
        val gate = flight.gate
        val level = flight.dimension.level
        if (isBelowBedrock(level, projectile.position().y)) {
            projectile.discard()
            return true
        }

        val now = level.gameTime
        val floorFlight = optedIn(projectile)
        val bulletTtl = (projectile as? FarProjectileAccess)?.farProjectileUsesBulletTtl() == true
        val effectiveBulletTtl = if (bulletTtl) ActiveProjectileReduction.effectiveBulletTtlTicks(level) else 0
        if (!bulletTtl && floorFlight && flight.crossed) {
            return false
        }

        if (now >= 0L && gate.lifetimeValidAt == now) {
            if (!bulletTtl) {
                return false
            }
            val elapsed = gate.lifetime?.elapsedAt(now)
                ?: FarProjectileLifetime.elapsedTicks(projectile.persistentData, now)
            if (projectile.tickCount < effectiveBulletTtl && (elapsed < 0L || elapsed < effectiveBulletTtl)) {
                return false
            }
        }

        val dimensionKey = flight.dimension.key
        val clock = gate.lifetime
        var persistedExpired = false
        if (clock != null && clock.advance(now, dimensionKey)) {
            gate.lifetimeValidAt = now
        } else {
            clock?.flush()
            val access = projectile as FarProjectileAccess
            val data = projectile.persistentData
            if (!FarProjectileLifetime.expired(
                    data,
                    now,
                    dimensionKey,
                    access.farProjectileLifetimeTicks(),
                    projectile.tickCount,
                    access.farProjectileMaximumLifetimeTicks()
                )
            ) {
                gate.lifetimeValidAt = now
                gate.lifetime = FarProjectileLifetime.accepted(data, dimensionKey)
            } else {
                persistedExpired = true
            }
        }

        val ttlExpired = if (!persistedExpired && bulletTtl) {
            val elapsed = gate.lifetime?.elapsedAt(now)
                ?: FarProjectileLifetime.elapsedTicks(projectile.persistentData, now)
            projectile.tickCount >= effectiveBulletTtl || (elapsed >= 0L && elapsed >= effectiveBulletTtl)
        } else {
            false
        }

        if (!persistedExpired && !ttlExpired) {
            return false
        }

        val access = projectile as FarProjectileAccess
        if (allowNativeTerminalTick && (!bulletTtl || !gate.advancedAt(now))) {
            if (access.farProjectileTerminatesNextTick(projectile.tickCount) ||
                (!bulletTtl && floorFlight && gapBeforeFloor(level, projectile.position(), projectile.position().add(projectile.deltaMovement)))
            ) {
                gate.lifetimeValidAt = Long.MIN_VALUE
                return false
            }
        }

        EliteDiagnostics.record(
            projectile,
            "far_projectile",
            "EXPIRED",
            "game_time",
            level.gameTime,
            "native_lifetime",
            access.farProjectileLifetimeTicks(),
            "age",
            projectile.tickCount,
            "position",
            projectile.position(),
            "reason",
            if (ttlExpired) "adaptive_bullet_ttl" else "elapsed_lifetime_or_invalid_clock"
        )
        projectile.discard()
        return true
    }

    private fun register(
        entity: Entity,
        allowNativeTerminalTick: Boolean = false,
        join: EntityJoinLevelEvent? = null
    ): Flight? {
        if (entity !is Projectile || entity !is FarProjectileAccess || entity.isRemoved) {
            return null
        }
        val level = entity.level() as? ServerLevel ?: return null
        if (isBelowBedrock(level, entity.position().y)) {
            entity.discard()
            return null
        }

        val dimension = dimensions.getOrPut(level) { Dimension(level) }
        val existing = dimension.byEntity[entity]
        if (existing != null) {
            return if (expire(existing, allowNativeTerminalTick)) null else existing
        }

        val flight = Flight(entity, dimension)
        flight.join = join
        if (optedIn(entity)) {
            farAfterTravel(level, entity, entity.position(), entity.position(), flight)
        }
        if (expire(flight, allowNativeTerminalTick)) {
            return null
        }
        if (order.size >= FarProjectilePolicy.MAX_REGISTERED) {
            Mod.LOGGER.error(
                "[SBW PROJECTILE] {} projectiles already in flight; discarding {} ({})",
                order.size,
                EntityType.getKey(entity.type),
                entity.stringUUID
            )
            EliteDiagnostics.record(entity, "far_projectile", "EXPIRED", "reason", "projectile_capacity")
            entity.discard()
            return null
        }
        dimension.byEntity[entity] = flight
        order.add(flight)
        return flight
    }

    private fun remove(flight: Flight) {
        if (flight.linked) {
            flight.gate.lifetime?.flush()
            flight.dimension.byEntity.remove(flight.projectile)
            order.remove(flight)
        }
    }

    @SubscribeEvent
    fun joined(event: EntityJoinLevelEvent) {
        val entity = event.entity
        if (entity is Projectile && entity.level() is ServerLevel && isBelowBedrock(entity)) {
            entity.discard()
            event.isCanceled = true
            return
        }
        register(entity, false, event)
        if (entity is Projectile && entity is FarProjectileAccess && entity.level() is ServerLevel && entity.isRemoved) {
            event.isCanceled = true
        }
    }

    @SubscribeEvent
    fun left(event: EntityLeaveLevelEvent) {
        val level = event.level as? ServerLevel ?: return
        if (event.entity.isRemoved) {
            find(level, event.entity)?.let { remove(it) }
        }
    }

    @SubscribeEvent
    fun unloaded(event: Unload) {
        val level = event.level as? ServerLevel ?: return
        ActiveProjectileReduction.unloaded(level)
        val dimension = dimensions.remove(level) ?: return
        for (flight in dimension.byEntity.values) {
            flight.gate.lifetime?.flush()
            order.remove(flight)
        }
        dimension.byEntity.clear()
    }

    @SubscribeEvent
    fun stopped(event: ServerStoppedEvent) {
        event.server?.let { ActiveProjectileReduction.stopped(it) }
        dimensions.clear()
        order = FlightOrder()
        supplemental = null
        stepping = null
        stepFrom = null
        stepFlight = null
        supplementalTurns.clear()
        terminalChecks.clear()
        debtChecks.clear()
        validatingEnd = false
        reloadedDuringEnd = false
        tickStartedNanos = 0L
        tickIntervalNanos = 0L
        observedProjectiles = 0
        lastDelayWarningNanos = Long.MIN_VALUE
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    fun tickStarted(event: ServerTickEvent) {
        if (event.phase == Phase.START) {
            val now = System.nanoTime()
            tickIntervalNanos = if (tickStartedNanos == 0L) 0L else (now - tickStartedNanos).coerceAtLeast(0L)
            tickStartedNanos = now
            observedProjectiles = order.size
        }
    }

    @JvmStatic
    fun beforeEntityTick(level: ServerLevel, entity: Entity): Boolean {
        if (supplemental === entity) {
            return !entity.isRemoved
        }
        val flight = register(entity, true, null)
        flight?.join = null
        if (!entity.isRemoved) {
            val shouldTick = flight?.gate?.ordinary(level.gameTime) ?: true
            if (shouldTick) {
                return true
            }
        }
        return false
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun tick(event: ServerTickEvent) {
        if (event.phase != Phase.END) return
        val server = event.server
        val end = order.sequence
        val registered = order.size
        if (registered == 0) {
            reportDelay(0, 0L, 0)
            ActiveProjectileReduction.tick(server!!)
            return
        }

        var advanced = 0
        var maxFlightDebt = 0L
        validatingEnd = true
        try {
            order.visitThrough(end) { flight ->
                val projectile = flight.projectile
                val level = flight.dimension.level
                val join = flight.join
                flight.join = null
                val rejected = join != null && (
                    join.isCanceled ||
                        !projectile.isAddedToWorld ||
                        (level.getEntity(projectile.uuid)?.let { it !== projectile } == true)
                )
                if (projectile.isRemoved || projectile.level() !== level || rejected) {
                    remove(flight)
                } else if (isBelowBedrock(level, projectile.position().y)) {
                    projectile.discard()
                    remove(flight)
                } else if (level.server === server) {
                    val gate = flight.gate
                    val now = level.gameTime
                    val bulletTtl = (projectile as? FarProjectileAccess)?.farProjectileUsesBulletTtl() == true
                    if ((bulletTtl || now < 0L || gate.lifetimeValidAt != now) && expire(flight, true)) {
                        remove(flight)
                    } else {
                        if (gate.lifetimeValidAt != now && (bulletTtl || !flight.crossed || !optedIn(projectile))) {
                            terminalChecks.add(flight)
                        }
                        if (!gate.advancedAt(now) && !gate.awaitingFirstTick(now)) {
                            supplementalTurns.add(flight)
                        } else if (gate.flightDebtTicks(now, projectile.tickCount) > 0L) {
                            debtChecks.add(flight)
                        }
                    }
                }
            }

            for (i in 0 until supplementalTurns.size) {
                val flight = supplementalTurns[i]
                val projectile = flight.projectile
                val level = flight.dimension.level
                if (flight.linked && !projectile.isRemoved && projectile.level() === level) {
                    if (!projectile.isPassenger && !projectile.isVehicle && projectile.canUpdate() && flight.gate.claim(level.gameTime)) {
                        val before = projectile.position()
                        supplemental = projectile
                        try {
                            level.guardEntityTick(flight.dimension.realTick, projectile)
                        } finally {
                            supplemental = null
                        }
                        advanced++
                        FarProjectileTracking.flush(projectile)
                        if (!projectile.isRemoved && flight.gate.flightDebtTicks(level.gameTime, projectile.tickCount) > 0L) {
                            debtChecks.add(flight)
                        }
                        if (EliteDiagnostics.isServerEnabled()) {
                            EliteDiagnostics.record(
                                projectile,
                                "far_projectile",
                                "SIMULATED",
                                "from",
                                before,
                                "to",
                                projectile.position(),
                                "velocity",
                                projectile.deltaMovement,
                                "age",
                                projectile.tickCount,
                                "removed",
                                projectile.isRemoved
                            )
                        }
                    } else if (flight.gate.flightDebtTicks(level.gameTime, projectile.tickCount) > 0L) {
                        debtChecks.add(flight)
                    }
                }
            }

            if (!reloadedDuringEnd) {
                for (i in 0 until terminalChecks.size) {
                    val flight = terminalChecks[i]
                    if (flight.linked) {
                        expire(flight)
                    }
                }
            } else {
                order.visitThrough(end) { flight ->
                    if (flight.dimension.level.server === server) {
                        expire(flight)
                    }
                }
            }

            for (i in 0 until debtChecks.size) {
                val flight = debtChecks[i]
                if (flight.linked && !flight.projectile.isRemoved) {
                    maxFlightDebt = max(
                        maxFlightDebt,
                        flight.gate.flightDebtTicks(flight.dimension.level.gameTime, flight.projectile.tickCount)
                    )
                }
            }
        } finally {
            supplementalTurns.clear()
            terminalChecks.clear()
            debtChecks.clear()
            validatingEnd = false
            reloadedDuringEnd = false
        }

        reportDelay(registered, maxFlightDebt, advanced)
        ActiveProjectileReduction.tick(server!!)
        if (server.tickCount % 20 == 0 && EliteDiagnostics.isServerEnabled()) {
            for (player in server.playerList.players) {
                EliteDiagnostics.record(
                    player,
                    "far_projectile",
                    "SERVER_STATE",
                    "registered",
                    registered,
                    "simulated",
                    advanced,
                    "continuous_native_collision",
                    true
                )
            }
        }
    }

    private fun reportDelay(registered: Int, maxFlightDebt: Long, advanced: Int) {
        if (observedProjectiles == 0 && registered == 0) return
        val now = System.nanoTime()
        val tickNanos = if (tickStartedNanos == 0L) 0L else (now - tickStartedNanos).coerceAtLeast(0L)
        if ((maxFlightDebt >= 5L || tickNanos >= 250_000_000L || tickIntervalNanos >= 500_000_000L) &&
            (lastDelayWarningNanos == Long.MIN_VALUE || now - lastDelayWarningNanos >= 5_000_000_000L)
        ) {
            lastDelayWarningNanos = now
            Mod.LOGGER.warn(
                "[SBW HITDELAY] registered={} observed_this_tick={} tick_ms={} tick_interval_ms={} max_flight_debt_ticks={} simulated={}",
                registered,
                observedProjectiles,
                tickNanos / 1_000_000L,
                tickIntervalNanos / 1_000_000L,
                maxFlightDebt,
                advanced
            )
        }
    }

    private class Dimension(val level: ServerLevel) {
        val key: String = level.dimension().location().toString()
        val byEntity = IdentityHashMap<Entity, Flight>()
        val realTick: Consumer<Entity> = Consumer(level::tickNonPassenger)
    }

    private class Flight(
        val projectile: Projectile,
        val dimension: Dimension
    ) : FlightOrder.Entry<Flight>() {
        val gate = FarProjectileTickGate(dimension.level.gameTime, projectile.tickCount)
        var crossed: Boolean = projectile.persistentData.getBoolean(FAR_FLIGHT)
        var join: EntityJoinLevelEvent? = null
    }
}
