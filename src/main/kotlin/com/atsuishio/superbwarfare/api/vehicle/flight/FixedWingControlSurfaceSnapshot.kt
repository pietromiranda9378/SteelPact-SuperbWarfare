package com.atsuishio.superbwarfare.api.vehicle.flight

data class FixedWingControlSurfaceSnapshot @JvmOverloads constructor(
    val serverTick: Long,
    val elevator: Float,
    val aileron: Float,
    val rudder: Float,
    val airbrake: Float,
    val throttle: Float,
    val afterburnerActive: Boolean,
    val wheelBrakeActive: Boolean = false
) {
    init {
        require(serverTick >= 0L)
        require(elevator.isFinite() && elevator in -1.0f..1.0f)
        require(aileron.isFinite() && aileron in -1.0f..1.0f)
        require(rudder.isFinite() && rudder in -1.0f..1.0f)
        require(airbrake.isFinite() && airbrake in 0.0f..1.0f)
        require(throttle.isFinite() && throttle in 0.0f..1.0f)
    }
}
