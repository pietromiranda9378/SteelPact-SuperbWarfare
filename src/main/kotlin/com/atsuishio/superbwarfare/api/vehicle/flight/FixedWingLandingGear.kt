package com.atsuishio.superbwarfare.api.vehicle.flight

object FixedWingLandingGear {
    const val TRAVEL_PER_TICK = 0.05f

    @JvmStatic
    fun canToggle(fraction: Float, onGround: Boolean, gearUp: Boolean): Boolean {
        return fraction.isFinite() && (gearUp || (fraction == 0.0f && !onGround))
    }

    @JvmStatic
    fun nextFraction(fraction: Float, retract: Boolean, onGround: Boolean): Float {
        if (!fraction.isFinite() || fraction !in 0.0f..1.0f) return 0.0f
        val delta = if (!retract) -TRAVEL_PER_TICK else if (onGround) 0.0f else TRAVEL_PER_TICK
        return (fraction + delta).coerceIn(0.0f, 1.0f)
    }
}
