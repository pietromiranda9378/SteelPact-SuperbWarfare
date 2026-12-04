package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity

public object VehicleZoomSensitivity {
   @JvmStatic
   public fun preCubeFactor(baseFovDegrees: Double, magnification: Double): Double {
      return Math.cbrt(turnRateFactor(baseFovDegrees, magnification))
   }

   @JvmStatic
   public fun turnRateFactor(baseFovDegrees: Double, magnification: Double): Double {
      label30:
      if (!java.lang.Double.isInfinite(magnification) && !java.lang.Double.isNaN(magnification) && !(magnification <= 1.0)) {
         return if (!java.lang.Double.isInfinite(baseFovDegrees)
               && !java.lang.Double.isNaN(baseFovDegrees)
               && !(baseFovDegrees <= 0.0)
               && !(baseFovDegrees >= 180.0))
            Math.tan(Math.toRadians(baseFovDegrees / magnification) / 2.0) / Math.tan(Math.toRadians(baseFovDegrees) / 2.0)
            else
            1.0 / magnification
      } else {
         return 1.0
      }
   }

   @JvmStatic
   public fun currentPreCubeFactor(vehicle: VehicleEntity): Double {
      return VehicleZoomSensitivityClient.INSTANCE.current(vehicle)
   }
}
