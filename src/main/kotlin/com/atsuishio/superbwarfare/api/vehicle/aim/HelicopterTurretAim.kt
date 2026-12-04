package com.atsuishio.superbwarfare.api.vehicle.aim

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType

object HelicopterTurretAim {
    const val STATION_MIN_CONVERGENCE_BEYOND_PIVOT: Double = 2.0

    @JvmStatic
    fun gunner(type: VehicleType?, channel: VehicleAimChannel, seatIndex: Int): Boolean {
        return type === VehicleType.HELICOPTER && seatIndex > 0 &&
            (channel === VehicleAimChannel.TURRET || channel === VehicleAimChannel.PASSENGER_WEAPON)
    }
}
