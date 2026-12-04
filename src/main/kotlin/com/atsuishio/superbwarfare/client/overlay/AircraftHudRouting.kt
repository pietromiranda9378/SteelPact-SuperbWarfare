package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity

internal object AircraftHudRouting {
   public fun isAircraft(vehicle: VehicleEntity): Boolean {
      return this.isAircraft(vehicle.isFixedWingFlightVehicle(), vehicle.getVehicleType())
   }

   public fun isAircraft(fixedWing: Boolean, type: VehicleType?): Boolean {
      return fixedWing || type === VehicleType.AIRPLANE || type === VehicleType.HELICOPTER
   }

   public fun legacyFlightHud(aircraft: Boolean, firstPerson: Boolean): Boolean {
      return !aircraft || firstPerson
   }
}
