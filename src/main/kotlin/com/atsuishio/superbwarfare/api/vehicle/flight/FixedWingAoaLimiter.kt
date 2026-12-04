package com.atsuishio.superbwarfare.api.vehicle.flight

object FixedWingAoaLimiter {
    const val OVERRIDE_INPUT_BIT = 16384

    @JvmStatic
    fun fitted(handling: FixedWingHandlingProfile): Boolean {
        return handling.highAlphaAuthority > 0.0 || handling.thrustVectoring != null
    }
}
