package com.atsuishio.superbwarfare.api.vehicle.flight

internal object FixedWingGroundAttitude {
    const val ROTATION_START = 0.8
    const val ROTATION_FULL = 0.95

    fun settleWeight(speedMps: Double, referenceSpeedMps: Double): Double {
        if (!speedMps.isFinite() || !referenceSpeedMps.isFinite() || referenceSpeedMps <= 0.0) return 0.0
        val progress = ((speedMps / referenceSpeedMps - 0.35) / 0.3).coerceIn(0.0, 1.0)
        return 1.0 - progress * progress * (3.0 - 2.0 * progress)
    }

    fun rotationAuthority(speedMps: Double, referenceSpeedMps: Double): Double {
        if (!speedMps.isFinite() || !referenceSpeedMps.isFinite() || referenceSpeedMps <= 0.0) return 0.0
        val progress = ((speedMps / referenceSpeedMps - ROTATION_START) / (ROTATION_FULL - ROTATION_START)).coerceIn(0.0, 1.0)
        return progress * progress * (3.0 - 2.0 * progress)
    }
}
