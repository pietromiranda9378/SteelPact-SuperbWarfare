package com.atsuishio.superbwarfare.api.aircraft

import java.util.ArrayDeque

class KinematicCountermeasureState {
    private val flareReleases = ArrayDeque<Long>()
    private val chaffReleases = ArrayDeque<Long>()
    private var nextFlareTick = 0.0
    private var nextChaffTick = 0.0
    private var flareRollback: Pair<Int, Double>? = null

    fun tick(
        now: Long,
        flareHeld: Boolean,
        chaffHeld: Boolean,
        flaresEnabled: Boolean,
        chaffEnabled: Boolean,
        flaresPerSecond: Int,
        flaresLeft: Int,
        chaffLeft: Int,
        ecmPods: Int = 0
    ): Output {
        prune(flareReleases, now, LEGACY_FLARE_WINDOW_TICKS)
        prune(chaffReleases, now, CHAFF_WINDOW_TICKS)
        flareRollback = null
        val interval = pairInterval(flaresPerSecond)

        var flares = 0
        if (flaresEnabled && flareHeld && flaresLeft > 0 && now >= nextFlareTick) {
            flares = minOf(2, flaresLeft)
            flareRollback = flares to nextFlareTick
            repeat(flares) {
                flareReleases.addLast(now)
            }
            nextFlareTick = cadence(now, nextFlareTick, interval)
        }

        var chaff = 0
        if (chaffEnabled && chaffHeld && chaffLeft > 0 && now >= nextChaffTick) {
            chaff = minOf(2, chaffLeft)
            repeat(chaff) {
                chaffReleases.addLast(now)
            }
            nextChaffTick = cadence(now, nextChaffTick, interval)
        }

        val pods = ecmPods.coerceAtLeast(0)
        return Output(
            flares = flares,
            chaff = chaff,
            flareLevel = flareReleases.size,
            chaffLevel = (if (chaffEnabled) chaffReleases.size else 0) + pods / 4,
            chaffQuarters = pods % 4,
            chaffEmitting = chaffEnabled && chaffReleases.isNotEmpty()
        )
    }

    fun abortFlares() {
        val (count, next) = flareRollback ?: return
        flareRollback = null
        repeat(count) {
            flareReleases.removeLast()
        }
        nextFlareTick = next
    }

    fun restore(now: Long) {
        flareReleases.clear()
        chaffReleases.clear()
        nextFlareTick = now + 1.0
        nextChaffTick = now + 1.0
    }

    companion object {
        const val FLARE_LIFETIME_TICKS: Int = 88
        const val FLARE_RISE_TICKS: Int = 8
        const val FLARE_FULL_UNTIL_TICKS: Int = 80
        const val LEGACY_FLARE_WINDOW_TICKS: Int = 40
        const val CHAFF_WINDOW_TICKS: Int = 30

        fun pairInterval(flaresPerSecond: Int): Double {
            return 40.0 / flaresPerSecond.coerceIn(2, 40)
        }

        private fun cadence(now: Long, next: Double, interval: Double): Double {
            return (if (now - next >= 1.0) now.toDouble() else next) + interval
        }

        private fun prune(releases: ArrayDeque<Long>, now: Long, window: Int) {
            while (releases.isNotEmpty() && releases.first + window <= now) {
                releases.removeFirst()
            }
        }

        @JvmStatic
        fun flareBrightness(age: Int): Double = when {
            age < 0 || age >= FLARE_LIFETIME_TICKS -> 0.0
            age < FLARE_RISE_TICKS -> (age + 1).toDouble() / FLARE_RISE_TICKS
            age < FLARE_FULL_UNTIL_TICKS -> 1.0
            else -> (FLARE_LIFETIME_TICKS - age).toDouble() / FLARE_RISE_TICKS
        }
    }

    data class Output(
        val flares: Int,
        val chaff: Int,
        val flareLevel: Int,
        val chaffLevel: Int,
        val chaffQuarters: Int,
        val chaffEmitting: Boolean
    )
}
