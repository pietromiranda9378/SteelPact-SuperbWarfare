package com.atsuishio.superbwarfare.api.vehicle.flight

internal class FixedWingAfterburnerBoost {
    private var active = false
    private var started = Long.MIN_VALUE
    private var lastActive = Long.MIN_VALUE

    fun reset() {
        active = false
        started = Long.MIN_VALUE
        lastActive = Long.MIN_VALUE
    }

    fun update(nextActive: Boolean, tick: Long): Double {
        if (tick < 0L ||
            (started != Long.MIN_VALUE && tick < started) ||
            (lastActive != Long.MIN_VALUE && tick < lastActive)
        ) {
            reset()
            return 1.0
        }

        if (nextActive && !active && (lastActive == Long.MIN_VALUE || tick - lastActive >= REARM_OFF_TICKS)) {
            started = tick
        }

        active = nextActive
        if (active) {
            lastActive = tick
        }

        return if (active && started != Long.MIN_VALUE) {
            val remaining = (1.0 - (tick - started).toDouble() / SURGE_TICKS.toDouble()).coerceIn(0.0, 1.0)
            1.0 + SURGE * remaining
        } else {
            1.0
        }
    }

    companion object {
        const val SURGE = 0.15
        const val SURGE_TICKS = 30L
        const val REARM_OFF_TICKS = 200L
    }
}
