package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.command.ActiveProjectileReductionNotice
import com.atsuishio.superbwarfare.network.NativeProjectileTick
import java.util.IdentityHashMap
import java.util.Locale
import java.util.SplittableRandom
import kotlin.math.max
import kotlin.math.min
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level

object ActiveProjectileReduction {
    const val MAX_BULLET_TTL_TICKS: Int = 160
    const val MIN_BULLET_TTL_TICKS: Int = 90
    const val TTL_STEP_TICKS: Int = 10

    private val servers = IdentityHashMap<MinecraftServer, ServerState>()

    @JvmStatic
    fun effectiveBulletTtlTicks(server: MinecraftServer?): Int {
        return server?.let { servers[it]?.ttl?.currentTtlTicks } ?: MAX_BULLET_TTL_TICKS
    }

    @JvmStatic
    fun effectiveBulletTtlTicks(level: Level?): Int {
        if (level == null || level.isClientSide) return MAX_BULLET_TTL_TICKS
        val server = (level as? ServerLevel)?.server ?: level.server
        return effectiveBulletTtlTicks(server)
    }

    internal fun controllerFor(server: MinecraftServer): AdaptiveBulletTtlController {
        return servers.getOrPut(server) { ServerState() }.ttl
    }

    @JvmStatic
    fun admitted(entity: Entity) {
        val level = entity.level() as? ServerLevel ?: return
        if (entity.isRemoved) return
        val kind = ProjectileReductionEligibility.classify(entity) ?: return
        val state = servers.getOrPut(level.server) { ServerState() }
        state.pool().add(entity, kind)
    }

    @JvmStatic
    fun committedRemoval(entity: Entity) {
        val level = entity.level() as? ServerLevel ?: return
        val state = servers[level.server] ?: return
        val pool = state.pool ?: return
        val selected = pool.committedRemoval(entity)
        if (pool.size == 0) {
            state.pool = null
        }
        if (selected && entity.removalReason == Entity.RemovalReason.DISCARDED) {
            ProjectileVisualContinuation.reductionDiscardCommitted(entity)
        }
    }

    internal fun restored(entity: Entity, level: ServerLevel) {
        val state = servers[level.server] ?: return
        val pool = state.pool ?: return
        if (!pool.contains(entity)) return
        val kind = if (entity.isRemoved) null else ProjectileReductionEligibility.classify(entity)
        if (kind == null) {
            pool.remove(entity)
            if (pool.size == 0) {
                state.pool = null
            }
        } else {
            pool.add(entity, kind)
        }
    }

    internal fun unloaded(level: ServerLevel) {
        val state = servers[level.server] ?: return
        val pool = state.pool ?: return
        pool.removeIf { it.level() === level }
        if (pool.size == 0) {
            state.pool = null
        }
    }

    internal fun stopped(server: MinecraftServer) {
        servers.remove(server)
    }

    internal fun tick(server: MinecraftServer) {
        val state = servers[server] ?: return
        val serverTick = server.tickCount.toLong()
        if (state.lastObservedServerTick == serverTick) return
        val pool = state.pool
        val needsDrain = pool != null && (pool.active || pool.size >= ActiveProjectileReductionPool.START_AT)
        if (!needsDrain && state.pendingEpisodeStarts == 0 && state.ttl.isIdle()) return

        state.lastObservedServerTick = serverTick
        val averageTickMillis = (server as? NativeProjectileTick)?.`sbw$averageProjectileServerTickMillis`() ?: 0.0
        val discarded = if (needsDrain) {
            pool!!.drain(
                server.tickCount,
                averageTickMillis,
                { ActiveProjectileReductionNotice.started(server) },
                { entity ->
                    if (!entity.isRemoved && (entity.level() as? ServerLevel)?.server === server) {
                        ProjectileReductionEligibility.classify(entity)
                    } else {
                        null
                    }
                },
                { entity ->
                    entity.discard()
                    entity.isRemoved
                }
            )
        } else {
            0
        }

        val episodes = state.pendingEpisodeStarts
        state.pendingEpisodeStarts = 0
        val currentPool = state.pool
        val change = state.ttl.observe(
            discarded,
            episodes,
            currentPool?.active ?: false,
            currentPool?.size ?: 0,
            averageTickMillis
        )
        if (change != null) {
            if (change.newTtl < change.previousTtl) {
                Mod.LOGGER.info(
                    "[SBW APR] Sustained active projectile reduction (drain_ticks={}/{}, episodes={}/{}); stepping bullet/shell TTL down {} -> {} ticks",
                    change.drainTicksInWindow,
                    AdaptiveBulletTtlController.DRAIN_WINDOW_TICKS,
                    change.episodesInWindow,
                    AdaptiveBulletTtlController.EPISODE_WINDOW_TICKS,
                    change.previousTtl,
                    change.newTtl
                )
            } else {
                Mod.LOGGER.info(
                    "[SBW APR] Server load eased (pool_size={}, avg_tick_ms={}); stepping bullet/shell TTL up {} -> {} ticks",
                    change.poolSize,
                    java.lang.String.format(Locale.ROOT, "%.1f", change.averageTickMillis),
                    change.previousTtl,
                    change.newTtl
                )
            }
        }
    }

    private class ServerState {
        var pool: ActiveProjectileReductionPool<Entity>? = null
        val ttl = AdaptiveBulletTtlController()
        var pendingEpisodeStarts: Int = 0
        var lastObservedServerTick: Long = Long.MIN_VALUE

        fun pool(): ActiveProjectileReductionPool<Entity> {
            return pool ?: ActiveProjectileReductionPool<Entity>(
                SplittableRandom(),
                { pendingEpisodeStarts++ },
                { round -> round.tickCount.coerceAtLeast(0) }
            ).also { pool = it }
        }
    }
}

internal class AdaptiveBulletTtlController {
    var currentTtlTicks: Int = ActiveProjectileReduction.MAX_BULLET_TTL_TICKS
        private set

    private var tickCursor: Long = 0L
    private var stepDownCooldown: Int = 0
    private var holdRemaining: Int = 0
    private var calmTicks: Int = 0
    private val drainTicks = ArrayDeque<Long>()
    private val episodeTicks = ArrayDeque<Long>()

    fun isIdle(): Boolean {
        return currentTtlTicks >= ActiveProjectileReduction.MAX_BULLET_TTL_TICKS
            && stepDownCooldown == 0
            && holdRemaining == 0
            && calmTicks == 0
            && drainTicks.isEmpty()
            && episodeTicks.isEmpty()
    }

    fun observe(
        discarded: Int,
        episodesStartedThisTick: Int,
        poolActive: Boolean,
        poolSize: Int,
        averageTickMillis: Double
    ): StepChange? {
        tickCursor++
        val now = tickCursor
        if (stepDownCooldown > 0) {
            stepDownCooldown--
        }

        val hadAprActivity = discarded > 0 || episodesStartedThisTick > 0
        if (discarded > 0) {
            drainTicks.addLast(now)
        }
        while (drainTicks.isNotEmpty() && now - drainTicks.first() >= DRAIN_WINDOW_TICKS) {
            drainTicks.removeFirst()
        }

        if (episodesStartedThisTick > 0) {
            repeat(episodesStartedThisTick) {
                episodeTicks.addLast(now)
            }
        }
        while (episodeTicks.isNotEmpty() && now - episodeTicks.first() >= EPISODE_WINDOW_TICKS) {
            episodeTicks.removeFirst()
        }

        if (currentTtlTicks > ActiveProjectileReduction.MIN_BULLET_TTL_TICKS
            && stepDownCooldown == 0
            && (drainTicks.size >= DRAIN_THRESHOLD_TICKS || episodeTicks.size >= EPISODE_THRESHOLD)
        ) {
            val previous = currentTtlTicks
            val drainCount = drainTicks.size
            val episodeCount = episodeTicks.size
            currentTtlTicks = max(
                ActiveProjectileReduction.MIN_BULLET_TTL_TICKS,
                currentTtlTicks - ActiveProjectileReduction.TTL_STEP_TICKS
            )
            stepDownCooldown = STEP_DOWN_COOLDOWN_TICKS
            holdRemaining = HOLD_TICKS
            calmTicks = 0
            drainTicks.clear()
            episodeTicks.clear()
            return StepChange(previous, currentTtlTicks, drainCount, episodeCount, poolSize, averageTickMillis)
        }

        if (currentTtlTicks >= ActiveProjectileReduction.MAX_BULLET_TTL_TICKS) {
            holdRemaining = 0
            calmTicks = 0
            return null
        }

        if (hadAprActivity) {
            holdRemaining = HOLD_TICKS
            calmTicks = 0
            return null
        }

        if (holdRemaining > 0) {
            holdRemaining--
            calmTicks = 0
            return null
        }

        val calm = !poolActive && poolSize <= RECOVERY_MAX_POOL_SIZE && averageTickMillis <= RECOVERY_MAX_TICK_MS
        if (!calm) {
            calmTicks = 0
            return null
        }

        calmTicks++
        if (calmTicks >= RECOVERY_CALM_TICKS) {
            val previous = currentTtlTicks
            currentTtlTicks = min(
                ActiveProjectileReduction.MAX_BULLET_TTL_TICKS,
                currentTtlTicks + ActiveProjectileReduction.TTL_STEP_TICKS
            )
            calmTicks = 0
            return StepChange(previous, currentTtlTicks, drainTicks.size, episodeTicks.size, poolSize, averageTickMillis)
        }

        return null
    }

    companion object {
        const val DRAIN_WINDOW_TICKS: Int = 200
        const val DRAIN_THRESHOLD_TICKS: Int = 60
        const val EPISODE_WINDOW_TICKS: Int = 600
        const val EPISODE_THRESHOLD: Int = 3
        const val STEP_DOWN_COOLDOWN_TICKS: Int = 200
        const val HOLD_TICKS: Int = 400
        const val RECOVERY_CALM_TICKS: Int = 200
        const val RECOVERY_MAX_POOL_SIZE: Int = 7500
        const val RECOVERY_MAX_TICK_MS: Double = 40.0
    }

    data class StepChange(
        val previousTtl: Int,
        val newTtl: Int,
        val drainTicksInWindow: Int,
        val episodesInWindow: Int,
        val poolSize: Int,
        val averageTickMillis: Double
    )
}
