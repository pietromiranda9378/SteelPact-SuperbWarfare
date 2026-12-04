package com.atsuishio.superbwarfare.api.vehicle.flight

import kotlin.math.max
import kotlin.math.min

object FixedWingSpeedEffects {
    fun buffetDegrees(speedMps: Double, handling: FixedWingHandlingProfile): Double {
        if (!speedMps.isFinite()) return 0.0
        val soft = handling.effectiveSoftSpeedLimitMps
        val onsetRef = if (handling.speedTuning != null) soft else min(handling.maximumSpeedMps, soft)
        return 0.1 * smooth((speedMps / onsetRef - 0.9) / 0.1) +
            0.35 * smooth((speedMps - soft) / max(1.0, handling.hardSpeedLimitMps - soft))
    }

    private fun smooth(value: Double): Double {
        val t = value.coerceIn(0.0, 1.0)
        return t * t * (3.0 - 2.0 * t)
    }
}
