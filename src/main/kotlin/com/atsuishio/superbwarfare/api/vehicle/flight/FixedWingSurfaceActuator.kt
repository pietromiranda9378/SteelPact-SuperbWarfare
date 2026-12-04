package com.atsuishio.superbwarfare.api.vehicle.flight

object FixedWingSurfaceActuator {
    fun advance(current: Double, requested: Double, travelPerSecond: Double, seconds: Double): Double {
        require(current.isFinite() && requested.isFinite())
        require(travelPerSecond.isFinite() && travelPerSecond > 0.0)
        require(seconds.isFinite() && seconds >= 0.0)
        val start = current.coerceIn(-1.0, 1.0)
        val maxStep = travelPerSecond * seconds
        return start + (requested.coerceIn(-1.0, 1.0) - start).coerceIn(-maxStep, maxStep)
    }
}
