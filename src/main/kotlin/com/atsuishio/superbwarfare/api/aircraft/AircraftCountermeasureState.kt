package com.atsuishio.superbwarfare.api.aircraft

import java.util.ArrayDeque
import kotlin.math.ceil
import kotlin.math.min

class AircraftCountermeasureState {
    private val flareExpiries: ArrayDeque<Long> = ArrayDeque()
    private var burstUsed: Int = 0
    private var nextPairTick: Double = 0.0

    var flareReadyAt: Long = 0L
        private set

    var chaffReadyAt: Long = 0L
        private set

    private var chaffStartedAt: Long? = null
    private var chaffProgramTicks: Int = CHAFF_RELEASE_TICKS
    private var pairRollback: Pair<Int, Long>? = null

    fun tick(
        now: Long,
        flareHeld: Boolean,
        chaffHeld: Boolean,
        flaresEnabled: Boolean,
        chaffEnabled: Boolean,
        flaresPerSecond: Int,
        flaresPerBurst: Int,
        chaffReleaseTicks: Int = CHAFF_RELEASE_TICKS,
        ecmPods: Int = 0,
    ): Output {
        require(chaffReleaseTicks in 10..MAX_CHAFF_RELEASE_TICKS && chaffReleaseTicks % 10 == 0)
        while (flareExpiries.isNotEmpty() && flareExpiries.first <= now) {
            flareExpiries.removeFirst()
        }

        pairRollback = null
        var pairs = 0
        if (flaresEnabled && flareHeld && now >= flareReadyAt && now >= nextPairTick) {
            pairs = 1
            pairRollback = burstUsed to flareReadyAt
            flareExpiries.addLast(now + FLARE_LIFETIME_TICKS)
            flareExpiries.addLast(now + FLARE_LIFETIME_TICKS)
            burstUsed += 2
            val baseTick = if (now - nextPairTick >= 1.0) now.toDouble() else nextPairTick
            nextPairTick = baseTick + 40.0 / flaresPerSecond.coerceIn(2, 40)
            if (burstUsed >= flaresPerBurst.coerceIn(2, 128)) {
                burstUsed = 0
                flareReadyAt = now + FLARE_COOLDOWN_TICKS
            }
        }

        val chaffStarted = chaffEnabled && chaffHeld && now >= chaffReadyAt
        if (chaffStarted) {
            chaffStartedAt = now
            chaffProgramTicks = chaffReleaseTicks
            chaffReadyAt = now + chaffProgramTicks + COOLDOWN_TICKS
        }

        val elapsed = chaffStartedAt?.let { now - it }
        val chaffLevel = (if (chaffEnabled && elapsed != null) chaffLevelAt(elapsed, chaffProgramTicks, ecmPods) else 0) +
            ecmPods / QUARTERS_PER_LEVEL
        if (elapsed != null && elapsed >= chaffProgramTicks + CHAFF_DECAY_TICKS) {
            chaffStartedAt = null
        }

        return Output(
            flarePairs = pairs,
            flareLevel = flareExpiries.size,
            chaffLevel = chaffLevel,
            chaffEmitting = chaffEnabled && elapsed != null && elapsed in 0L..chaffProgramTicks.toLong(),
            flareCooldown = (flareReadyAt - now).coerceIn(0L, FLARE_COOLDOWN_TICKS.toLong()).toInt(),
            chaffCooldown = (chaffReadyAt - now).coerceIn(0L, COOLDOWN_TICKS.toLong()).toInt(),
            chaffStarted = chaffStarted,
            chaffQuarters = ecmPods % QUARTERS_PER_LEVEL,
        )
    }

    fun restore(now: Long, flareReady: Long, chaffReady: Long, used: Int) {
        flareExpiries.clear()
        chaffStartedAt = null
        flareReadyAt = flareReady.coerceIn(now, now + FLARE_COOLDOWN_TICKS)
        chaffReadyAt = chaffReady.coerceIn(now, now + MAX_CHAFF_RELEASE_TICKS + COOLDOWN_TICKS)
        burstUsed = used.coerceIn(0, 126)
        nextPairTick = now + 1.0
    }

    fun burstExpenditure(): Int {
        return burstUsed
    }

    fun abortPair() {
        val previous = pairRollback ?: return
        pairRollback = null
        flareExpiries.removeLast()
        flareExpiries.removeLast()
        burstUsed = previous.first
        flareReadyAt = previous.second
    }

    companion object {
        const val FLARE_LIFETIME_TICKS: Int = 40
        const val CHAFF_RELEASE_TICKS: Int = 60
        const val MAX_CHAFF_RELEASE_TICKS: Int = 1200
        const val CHAFF_DECAY_TICKS: Int = 60
        const val COOLDOWN_TICKS: Int = 400
        const val FLARE_COOLDOWN_TICKS: Int = 200
        const val QUARTERS_PER_LEVEL: Int = 4

        fun chaffLevelAt(elapsed: Long, releaseTicks: Int = CHAFF_RELEASE_TICKS, ecmPods: Int = 0): Int {
            require(releaseTicks in 10..MAX_CHAFF_RELEASE_TICKS && releaseTicks % 10 == 0)
            if (elapsed < 0L || elapsed >= releaseTicks + CHAFF_DECAY_TICKS) return 0

            fun accumulated(ticks: Long): Int {
                val steps = (ticks / 10L).toInt()
                return min(steps, 2) +
                    (steps - 2).coerceIn(0, 2) * 2 +
                    (steps - 4).coerceAtLeast(0) * 3 +
                    steps * ecmPods
            }

            return if (elapsed <= releaseTicks) {
                accumulated(elapsed)
            } else {
                ceil(
                    accumulated(releaseTicks.toLong()).toDouble() *
                        (releaseTicks + CHAFF_DECAY_TICKS - elapsed).toDouble() /
                        CHAFF_DECAY_TICKS.toDouble()
                ).toInt()
            }
        }
    }

    data class Output(
        val flarePairs: Int,
        val flareLevel: Int,
        val chaffLevel: Int,
        val chaffEmitting: Boolean,
        val flareCooldown: Int,
        val chaffCooldown: Int,
        val chaffStarted: Boolean,
        val chaffQuarters: Int = 0,
    )
}
