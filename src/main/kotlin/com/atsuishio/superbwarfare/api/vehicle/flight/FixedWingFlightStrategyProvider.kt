package com.atsuishio.superbwarfare.api.vehicle.flight

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity

fun interface FixedWingFlightStrategyProvider {
    fun createFixedWingFlightStrategy(vehicle: VehicleEntity): FixedWingFlightStrategy?
}
