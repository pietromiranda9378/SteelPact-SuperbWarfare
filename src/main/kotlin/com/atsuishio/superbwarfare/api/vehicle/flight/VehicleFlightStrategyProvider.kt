package com.atsuishio.superbwarfare.api.vehicle.flight

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity

fun interface VehicleFlightStrategyProvider {
    fun createVehicleFlightStrategy(vehicle: VehicleEntity): VehicleFlightStrategy?
}
