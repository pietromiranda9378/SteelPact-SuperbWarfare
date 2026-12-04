package com.atsuishio.superbwarfare.client.input

import kotlin.math.abs

internal object AircraftMouseFilter {
    fun advance(previous: Double, target: Double, activity: Double, gain: Double, minimum: Double): Double {
        if (!target.isFinite() || !activity.isFinite()) {
            return 0.0
        }
        return if (!previous.isFinite()) {
            target
        } else {
            previous + (gain * abs(activity)).coerceIn(minimum, 1.0) * (target - previous)
        }
    }
}
