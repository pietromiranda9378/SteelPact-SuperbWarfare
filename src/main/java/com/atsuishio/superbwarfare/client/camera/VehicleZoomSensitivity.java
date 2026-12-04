package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public final class VehicleZoomSensitivity {
   @NotNull
   public static final VehicleZoomSensitivity INSTANCE = new VehicleZoomSensitivity();

   private VehicleZoomSensitivity() {
   }

   @JvmStatic
   public static final double preCubeFactor(double baseFovDegrees, double magnification) {
      return Math.cbrt(turnRateFactor(baseFovDegrees, magnification));
   }

   @JvmStatic
   public static final double turnRateFactor(double baseFovDegrees, double magnification) {
      if (!Double.isInfinite(magnification) && !Double.isNaN(magnification) && !(magnification <= 1.0)) {
         if (!Double.isInfinite(baseFovDegrees) && !Double.isNaN(baseFovDegrees) && !(baseFovDegrees <= 0.0) && !(baseFovDegrees >= 180.0)) {
            double base = Math.toRadians(baseFovDegrees) / 2.0;
            double zoomed = Math.toRadians(baseFovDegrees / magnification) / 2.0;
            return Math.tan(zoomed) / Math.tan(base);
         } else {
            return 1.0 / magnification;
         }
      } else {
         return 1.0;
      }
   }

   @JvmStatic
   public static final double currentPreCubeFactor(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return VehicleZoomSensitivityClient.INSTANCE.current(vehicle);
   }
}
