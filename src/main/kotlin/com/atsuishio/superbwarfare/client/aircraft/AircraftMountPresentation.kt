package com.atsuishio.superbwarfare.client.aircraft

import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot
import com.atsuishio.superbwarfare.api.vehicle.render.FarFixedWingVisualState
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleCopies
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehiclePresentation
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleSnapshot
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity

public object AircraftMountPresentation {
   @JvmStatic
   public fun speed(vehicle: VehicleEntity, partialTick: Float): Double {
      if (vehicle.isWreck()) {
         return 0.0
      } else {
         val far: FarVehiclePresentation = FarVehicleCopies.frame(vehicle)
         val var10000: Double
         if (far != null) {
            if (far.getFixedWingControls() == null || far.getSnapshot().getWreck()) {
               return 0.0
            }

            val flight: FarVehicleSnapshot = far.getSnapshot()
            var10000 = Math.hypot(Math.hypot(flight.getMotionX(), flight.getMotionY()), flight.getMotionZ())
         } else {
            val var12: VehicleFlightInstrumentSnapshot = vehicle.getVehicleFlightPresentationSnapshot(partialTick)
            if (var12.getServerTick() <= 0L) {
               return 0.0
            }

            val var6: Double = var12.getThrottle()
            if (java.lang.Double.isInfinite(var6) || java.lang.Double.isNaN(var6)) {
               return 0.0
            }

            var10000 = var12.getMotion().length()
         }

         val var13: java.lang.Double = var10000
         val it: Double = var13.doubleValue()
         val var14: java.lang.Double = if (!java.lang.Double.isInfinite(it) && !java.lang.Double.isNaN(it)) var13 else null
         return var14 ?: 0.0
      }
   }

   @JvmStatic
   public fun sweepFraction(vehicle: VehicleEntity, partialTick: Float): Double {
      if (!vehicle.hasVariableWingSweep()) {
         return java.lang.Double.NaN
      } else {
         val far: FarVehiclePresentation = FarVehicleCopies.frame(vehicle)
         val var7: Double
         if (far != null) {
            val var10000: FarFixedWingVisualState = far.getFixedWingControls()
            var7 = if (var10000 != null) var10000.getWingSweep() else vehicle.getSynchedWingSweep()
         } else {
            var7 = if (!java.lang.Float.isInfinite(partialTick) && !java.lang.Float.isNaN(partialTick))
               vehicle.wingSweep(partialTick)
               else
               vehicle.getSynchedWingSweep()
         }

         return if (!java.lang.Double.isInfinite(var7) && !java.lang.Double.isNaN(var7)) RangesKt.coerceIn(var7, 0.0, 1.0) else 0.0
      }
   }
}
