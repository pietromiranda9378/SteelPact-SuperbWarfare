package com.atsuishio.superbwarfare.api.vehicle.flight

object FixedWingWingSweep {
    const val DEFAULT_TRAVEL_PER_TICK: Float = 0.02F
    private const val ENDPOINT_SNAP_EPSILON: Float = 1.0E-5F

    @JvmStatic
    fun canToggle(fraction: Float): Boolean = fraction.isFinite()

    @JvmOverloads
    @JvmStatic
    fun nextFraction(fraction: Float, swept: Boolean, travelPerTick: Float = DEFAULT_TRAVEL_PER_TICK): Float {
        if (!fraction.isFinite() || fraction !in 0.0F..1.0F) {
            return 0.0F
        }
        val step = if (travelPerTick.isFinite() && travelPerTick > 0.0F) travelPerTick else DEFAULT_TRAVEL_PER_TICK
        val next = (fraction + (if (swept) step else -step)).coerceIn(0.0F, 1.0F)
        return when {
            swept && next >= 1.0F - ENDPOINT_SNAP_EPSILON -> 1.0F
            !swept && next <= ENDPOINT_SNAP_EPSILON -> 0.0F
            else -> next
        }
    }
}
