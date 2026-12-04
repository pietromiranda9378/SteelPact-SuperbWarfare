package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.Mod

object ClientServerClock {
    private const val RING: Int = 1024
    private val times = LongArray(RING)
    private val arrivals = LongArray(RING)

    @JvmStatic
    var received: Long = 0L
        private set

    @JvmStatic
    var latest: Long = Long.MIN_VALUE
        private set

    @JvmStatic
    var lastArrivalNs: Long = Long.MIN_VALUE
        private set

    @JvmStatic
    var lastLongGapEndNs: Long = Long.MIN_VALUE
        private set

    @JvmStatic
    var lastLongGapNs: Long = 0L
        private set

    @JvmStatic
    fun accept(gameTime: Long, nowNs: Long) {
        require(gameTime >= 0L) { "Server clock with a negative game time $gameTime" }
        if (received > 0L) {
            if (gameTime == latest) {
                return
            }
            if (gameTime < latest) {
                Mod.LOGGER.warn(
                    "[SBW PROJECTILE] Server clock stepped backwards from {} to {}; resetting client clock estimate",
                    latest,
                    gameTime
                )
                reset()
            }
        }

        if (received > 0L && nowNs - lastArrivalNs > 150_000_000L) {
            lastLongGapEndNs = nowNs
            lastLongGapNs = nowNs - lastArrivalNs
        }

        val slot = (received % RING).toInt()
        times[slot] = gameTime
        arrivals[slot] = nowNs
        received++
        latest = gameTime
        lastArrivalNs = nowNs
        ServerTimeEstimate.accept(gameTime, nowNs)
    }

    @JvmStatic
    fun clockAt(index: Long): Long? {
        require(index >= 0L) { "Negative clock index $index" }
        if (index >= received) {
            return null
        }
        check(received - index <= RING) {
            "Clock $index is no longer kept ($received received, $RING kept): an anchor waited longer than $RING server ticks unbound"
        }
        return times[(index % RING).toInt()]
    }

    @JvmStatic
    fun stale(nowNs: Long): Boolean {
        return received > 0L && nowNs - lastArrivalNs > 150_000_000L
    }

    @JvmStatic
    fun ageNs(nowNs: Long): Long? {
        return if (received == 0L) null else nowNs - lastArrivalNs
    }

    @JvmStatic
    fun runningNormally(gaps: Int, maxGapNs: Long): Boolean {
        require(gaps in 1 until RING) { "Gap count $gaps" }
        if (received <= gaps) {
            return false
        }
        for (k in 0 until gaps) {
            val newer = arrivals[((received - 1L - k) % RING).toInt()]
            val older = arrivals[((received - 2L - k) % RING).toInt()]
            if (newer - older > maxGapNs) {
                return false
            }
        }
        return true
    }

    @JvmStatic
    fun reset() {
        received = 0L
        latest = Long.MIN_VALUE
        lastArrivalNs = Long.MIN_VALUE
        lastLongGapEndNs = Long.MIN_VALUE
        lastLongGapNs = 0L
        ServerTimeEstimate.reset()
    }
}
