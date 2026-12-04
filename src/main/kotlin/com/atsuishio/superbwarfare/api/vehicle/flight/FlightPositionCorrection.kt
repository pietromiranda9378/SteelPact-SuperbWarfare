package com.atsuishio.superbwarfare.api.vehicle.flight

object FlightPositionCorrection {
    fun shouldSnap(distanceSquared: Double, blocksPerTick: Double): Boolean {
        if (!distanceSquared.isFinite() || !blocksPerTick.isFinite()) {
            return true
        }
        val threshold = (8.0 + 3.0 * blocksPerTick.coerceAtLeast(0.0)).coerceAtMost(32.0)
        return distanceSquared > threshold * threshold
    }
}
