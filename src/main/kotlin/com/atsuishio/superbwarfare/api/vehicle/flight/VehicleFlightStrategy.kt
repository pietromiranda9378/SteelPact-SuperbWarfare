package com.atsuishio.superbwarfare.api.vehicle.flight

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity

abstract class VehicleFlightStrategy {
    open val strategyKind: VehicleFlightStrategyKind = VehicleFlightStrategyKind.LEGACY

    open fun onActivated(vehicle: VehicleEntity) {}

    open fun prepareServer(vehicle: VehicleEntity) {}

    abstract fun tickServer(vehicle: VehicleEntity, input: VehicleFlightInputContext): VehicleFlightTickResult

    open fun onClientInstrumentSnapshot(vehicle: VehicleEntity, snapshot: VehicleFlightInstrumentSnapshot) {}

    open fun onDeactivated(vehicle: VehicleEntity) {}
}
