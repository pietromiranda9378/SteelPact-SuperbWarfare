package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity

object AircraftLoadoutAccess {
    const val MAX_STATIONARY_SPEED_SQR: Double = 0.0025
    const val IN_MOTION_MESSAGE: String = "Pylon menu inaccessible while vehicle is in motion"

    @JvmStatic
    fun inMotion(speedSqrBlocksPerTick: Double): Boolean {
        return speedSqrBlocksPerTick > MAX_STATIONARY_SPEED_SQR
    }

    @JvmStatic
    fun inMotion(vehicle: VehicleEntity): Boolean {
        return inMotion(vehicle.deltaMovement.lengthSqr())
    }

    @JvmStatic
    fun canRefit(vehicle: VehicleEntity): Boolean {
        return vehicle.onGround() && !inMotion(vehicle)
    }
}
