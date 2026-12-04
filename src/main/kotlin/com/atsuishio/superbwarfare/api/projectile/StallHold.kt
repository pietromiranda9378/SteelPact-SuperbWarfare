package com.atsuishio.superbwarfare.api.projectile

class StallHold {
    private var anchorStep: Int = Int.MIN_VALUE
    private var anchorIndex: Long = -1L
    private var anchorClock: Long = Long.MIN_VALUE
    private var anchoredAtNs: Long = Long.MIN_VALUE

    fun anchor(step: Int, nowNs: Long) {
        anchorStep = step
        anchorIndex = ClientServerClock.received
        anchorClock = Long.MIN_VALUE
        anchoredAtNs = nowNs
    }

    fun anchorAt(step: Int, clock: Long, nowNs: Long) {
        require(clock >= 0L) { "Negative anchor clock $clock" }
        anchorStep = step
        anchorIndex = -1L
        anchorClock = clock
        anchoredAtNs = nowNs
    }

    private fun boundClock(nowNs: Long): Long? {
        if (anchorStep == Int.MIN_VALUE) return null
        if (anchorClock == Long.MIN_VALUE) {
            val bound = ClientServerClock.clockAt(anchorIndex)
            if (bound == null) {
                MissingClockReport.check(anchoredAtNs, nowNs)
                return null
            }
            anchorClock = bound
        }
        return anchorClock
    }

    fun serverStep(nowNs: Long): Int? {
        if (anchorStep == Int.MIN_VALUE) return null
        val clock = boundClock(nowNs) ?: return anchorStep
        val latest = ClientServerClock.latest
        if (latest == Long.MIN_VALUE) {
            MissingClockReport.check(anchoredAtNs, nowNs)
            return anchorStep
        }
        return if (latest < clock) anchorStep else anchorStep + (latest - clock).toInt()
    }

    fun serverStepAt(serverTime: Double, nowNs: Long): Double? {
        require(serverTime.isFinite()) { "Smoothed server time $serverTime" }
        if (anchorStep == Int.MIN_VALUE) return null
        val clock = boundClock(nowNs) ?: return anchorStep.toDouble()
        return anchorStep.toDouble() + maxOf(0.0, serverTime - clock.toDouble())
    }

    companion object {
        const val BOUND: Int = 8
        const val STALE_CLOCK_NS: Long = 150_000_000L
    }
}
