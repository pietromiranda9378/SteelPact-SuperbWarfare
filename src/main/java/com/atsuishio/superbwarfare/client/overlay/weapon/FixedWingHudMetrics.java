package com.atsuishio.superbwarfare.client.overlay.weapon;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingAtmosphere;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingControlSurfaceSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FixedWingHudMetrics {
   @NotNull
   public static final FixedWingHudMetrics INSTANCE = new FixedWingHudMetrics();

   private FixedWingHudMetrics() {
   }

   @Nullable
   public final Double speedKmh(@Nullable VehicleFlightInstrumentSnapshot snapshot) {
      VehicleFlightInstrumentSnapshot var10000 = this.acceptedSnapshot(snapshot);
      if (var10000 != null) {
         Vec3 var9 = var10000.getMotion();
         if (var9 != null) {
            Vec3 motion = var9;
            Double var3 = motion.length() * 72.0;
            double it = var3.doubleValue();
            int $i$a$-takeIf-FixedWingHudMetrics$speedKmh$1 = 0;
            return !Double.isInfinite(it) && !Double.isNaN(it) ? var3 : null;
         }
      }

      return null;
   }

   @Nullable
   public final Float angle(float previous, float current, float partialTick) {
      if (!Float.isInfinite(previous)
         && !Float.isNaN(previous)
         && !Float.isInfinite(current)
         && !Float.isNaN(current)
         && !Float.isInfinite(partialTick)
         && !Float.isNaN(partialTick)) {
         Float var4 = Mth.rotLerp(RangesKt.coerceIn(partialTick, 0.0F, 1.0F), previous, current);
         float it = var4.floatValue();
         int $i$a$-takeIf-FixedWingHudMetrics$angle$1 = 0;
         return !Float.isInfinite(it) && !Float.isNaN(it) ? var4 : null;
      } else {
         return null;
      }
   }

   public final boolean visibleProjection(@NotNull Vec3 point, int width, int height) {
      Intrinsics.checkNotNullParameter(point, "point");
      if (width > 0 && height > 0) {
         double var4 = point.x;
         if (!Double.isInfinite(var4) && !Double.isNaN(var4)) {
            var4 = point.y;
            if (!Double.isInfinite(var4) && !Double.isNaN(var4)) {
               var4 = point.z;
               if (!Double.isInfinite(var4)
                  && !Double.isNaN(var4)
                  && point.z > 1.0E-4
                  && point.x >= 0.0
                  && point.x <= width
                  && point.y >= 0.0
                  && point.y <= height) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   @Nullable
   public final VehicleFlightInstrumentSnapshot acceptedSnapshot(@Nullable VehicleFlightInstrumentSnapshot snapshot) {
      if (snapshot == null) {
         return null;
      } else {
         FixedWingControlSurfaceSnapshot var10000 = snapshot.getControlSurfaces();
         if (var10000 == null) {
            return null;
         } else {
            FixedWingControlSurfaceSnapshot controls = var10000;
            int $i$a$-takeIf-FixedWingHudMetrics$acceptedSnapshot$1 = 0;
            return controls.getServerTick() == snapshot.getServerTick() ? snapshot : null;
         }
      }
   }

   @Nullable
   public final Double mach(@Nullable VehicleFlightInstrumentSnapshot snapshot, double presentedVehicleY, double seaLevel, double simulationLengthScale) {
      VehicleFlightInstrumentSnapshot var10000 = this.acceptedSnapshot(snapshot);
      if (var10000 == null) {
         return null;
      } else {
         VehicleFlightInstrumentSnapshot sample = var10000;
         if (!Double.isInfinite(simulationLengthScale)
            && !Double.isNaN(simulationLengthScale)
            && !(simulationLengthScale <= 0.0)
            && !Double.isInfinite(presentedVehicleY)
            && !Double.isNaN(presentedVehicleY)
            && !Double.isInfinite(seaLevel)
            && !Double.isNaN(seaLevel)) {
            Vec3 motion = sample.getMotion();
            double speedMetresPerSecond = motion.x;
            if (!Double.isInfinite(speedMetresPerSecond) && !Double.isNaN(speedMetresPerSecond)) {
               speedMetresPerSecond = motion.y;
               if (!Double.isInfinite(speedMetresPerSecond) && !Double.isNaN(speedMetresPerSecond)) {
                  speedMetresPerSecond = motion.z;
                  if (!Double.isInfinite(speedMetresPerSecond) && !Double.isNaN(speedMetresPerSecond)) {
                     speedMetresPerSecond = Math.hypot(Math.hypot(motion.x, motion.y), motion.z) / simulationLengthScale * 20.0;
                     double referenceAltitudeMetres = (presentedVehicleY - seaLevel) / simulationLengthScale;
                     if (!Double.isInfinite(speedMetresPerSecond)
                        && !Double.isNaN(speedMetresPerSecond)
                        && !Double.isInfinite(referenceAltitudeMetres)
                        && !Double.isNaN(referenceAltitudeMetres)) {
                        double temperature = FixedWingAtmosphere.temperatureKelvin(referenceAltitudeMetres);
                        double soundSpeed = Math.sqrt(401.874018 * temperature) * 1.3060602613200636;
                        Double var18 = speedMetresPerSecond / soundSpeed;
                        double it = var18.doubleValue();
                        int $i$a$-takeIf-FixedWingHudMetrics$mach$1 = 0;
                        return !Double.isInfinite(it) && !Double.isNaN(it) && it >= 0.0 ? var18 : null;
                     }

                     return null;
                  }
               }
            }

            return null;
         } else {
            return null;
         }
      }
   }

   @Nullable
   public final Double signedLiftG(@Nullable VehicleFlightInstrumentSnapshot snapshot) {
      VehicleFlightInstrumentSnapshot var10000 = this.acceptedSnapshot(snapshot);
      if (var10000 != null) {
         Double var8 = var10000.getFixedWingSignedLiftG();
         if (var8 != null) {
            Double var2 = var8;
            double it = var2.doubleValue();
            int $i$a$-takeIf-FixedWingHudMetrics$signedLiftG$1 = 0;
            return !Double.isInfinite(it) && !Double.isNaN(it) ? var2 : null;
         }
      }

      return null;
   }
}
