package com.atsuishio.superbwarfare.api.vehicle.flight

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.IdentityHashMap

class FixedWingExternalCommand(
    override val elevatorCommand: Double,
    override val aileronCommand: Double,
    override val rudderCommand: Double,
    val throttle: Double,
    val afterburner: Boolean,
    override val groundRollAuthority: Double = 1.0,
    override val groundYaw: Boolean = false
) : FixedWingSurfaceInput {
    fun valid(): Boolean {
        return elevatorCommand.isFinite() && elevatorCommand in -1.0..1.0 &&
            aileronCommand.isFinite() && aileronCommand in -1.0..1.0 &&
            rudderCommand.isFinite() && rudderCommand in -1.0..1.0 &&
            throttle.isFinite() && throttle in 0.0..1.0 &&
            groundRollAuthority.isFinite() && groundRollAuthority in 0.0..1.0
    }
}

interface FixedWingExternalPilot {
    fun command(
        vehicle: VehicleEntity,
        strategy: FixedWingFlightStrategy,
        model: FixedWingFlightModel,
        input: VehicleFlightInputContext
    ): FixedWingExternalCommand?

    companion object {
        private val pilots = IdentityHashMap<VehicleEntity, FixedWingExternalPilot>()

        @JvmStatic
        fun register(vehicle: VehicleEntity, pilot: FixedWingExternalPilot) {
            pilots[vehicle] = pilot
        }

        @JvmStatic
        fun unregister(vehicle: VehicleEntity) {
            pilots.remove(vehicle)
        }

        @JvmStatic
        fun of(vehicle: VehicleEntity): FixedWingExternalPilot? {
            return if (vehicle.level().isClientSide) null else pilots[vehicle]
        }

        @JvmStatic
        fun clear() {
            pilots.clear()
        }
    }
}
