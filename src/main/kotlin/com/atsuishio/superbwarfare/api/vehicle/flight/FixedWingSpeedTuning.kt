package com.atsuishio.superbwarfare.api.vehicle.flight

data class FixedWingSpeedTuning(
    val softCapKmh: Double,
    val hardCapKmh: Double,
    val rampStartKmh: Double,
    val rampEndKmh: Double,
    val lowThrustMultiplier: Double,
    val highThrustMultiplier: Double,
) {
    init {
        require(softCapKmh.isFinite() && hardCapKmh.isFinite() && softCapKmh > 0.0 && softCapKmh < hardCapKmh && hardCapKmh <= 1200.0)
        require(rampStartKmh.isFinite() && rampEndKmh.isFinite() && rampStartKmh >= 0.0 && rampEndKmh > rampStartKmh && rampEndKmh <= hardCapKmh)
        require(
            lowThrustMultiplier.isFinite() &&
                lowThrustMultiplier in 0.1..2.0 &&
                highThrustMultiplier.isFinite() &&
                highThrustMultiplier in 1.0..10.0 &&
                highThrustMultiplier >= lowThrustMultiplier
        )
    }

    fun thrustMultiplier(speedKmh: Double): Double {
        if (!speedKmh.isFinite()) {
            return lowThrustMultiplier
        }
        val t = ((speedKmh - rampStartKmh) / (rampEndKmh - rampStartKmh)).coerceIn(0.0, 1.0)
        return lowThrustMultiplier + (highThrustMultiplier - lowThrustMultiplier) * (t * t * (3.0 - 2.0 * t))
    }
}
