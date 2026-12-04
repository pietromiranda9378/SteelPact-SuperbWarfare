package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.render.FarFixedWingVisualState;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleCopies;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehiclePresentation;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleSnapshot;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;

public final class AircraftMountPresentation {
   @NotNull
   public static final AircraftMountPresentation INSTANCE = new AircraftMountPresentation();

   private AircraftMountPresentation() {
   }

   @JvmStatic
   public static final double speed(@NotNull VehicleEntity vehicle, float partialTick) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (vehicle.isWreck()) {
         return 0.0;
      } else {
         FarVehiclePresentation far = FarVehicleCopies.frame(vehicle);
         double var10000;
         if (far != null) {
            if (far.getFixedWingControls() == null || far.getSnapshot().getWreck()) {
               return 0.0;
            }

            FarVehicleSnapshot snapshot = far.getSnapshot();
            var10000 = Math.hypot(Math.hypot(snapshot.getMotionX(), snapshot.getMotionY()), snapshot.getMotionZ());
         } else {
            VehicleFlightInstrumentSnapshot flight = vehicle.getVehicleFlightPresentationSnapshot(partialTick);
            if (flight.getServerTick() <= 0L) {
               return 0.0;
            }

            double var6 = flight.getThrottle();
            if (Double.isInfinite(var6) || Double.isNaN(var6)) {
               return 0.0;
            }

            var10000 = flight.getMotion().length();
         }

         double speed = var10000;
         Double var13 = speed;
         double it = var13.doubleValue();
         int $i$a$_takeIf_AircraftMountPresentation$speed$1 = 0;
         Double var14 = !Double.isInfinite(it) && !Double.isNaN(it) ? var13 : null;
         return var14 != null ? var14 : 0.0;
      }
   }

   @JvmStatic
   public static final double sweepFraction(@NotNull VehicleEntity vehicle, float partialTick) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!vehicle.hasVariableWingSweep()) {
         return Double.NaN;
      } else {
         FarVehiclePresentation far = FarVehicleCopies.frame(vehicle);
         double var7;
         if (far != null) {
            FarFixedWingVisualState var10000 = far.getFixedWingControls();
            var7 = var10000 != null ? var10000.getWingSweep() : vehicle.getSynchedWingSweep();
         } else {
            var7 = !Float.isInfinite(partialTick) && !Float.isNaN(partialTick) ? vehicle.wingSweep(partialTick) : vehicle.getSynchedWingSweep();
         }

         double value = var7;
         return !Double.isInfinite(value) && !Double.isNaN(value) ? RangesKt.coerceIn(value, 0.0, 1.0) : 0.0;
      }
   }
}
