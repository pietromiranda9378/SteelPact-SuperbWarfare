package com.atsuishio.superbwarfare.api.vehicle.flight;

import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutLoad;
import com.atsuishio.superbwarfare.config.server.VehicleConfig;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FixedWingArcade {
   @NotNull
   public static final FixedWingArcade INSTANCE = new FixedWingArcade();
   @JvmField
   public static volatile double accelerationAssist = 1.0;
   @JvmField
   public static volatile double spoolMultiplier = 1.0;
   @JvmField
   public static volatile double inducedDragScale = 1.0;
   @JvmField
   public static volatile double turnLoadAssist = 1.12;
   @JvmField
   public static volatile double controlResponseMultiplier = 1.0;
   @JvmField
   public static volatile double pitchRateMultiplier = 1.0;
   @JvmField
   public static volatile double rollRateMultiplier = 1.0;
   @JvmField
   @NotNull
   public static final FixedWingArcade.Factors NEUTRAL = new FixedWingArcade.Factors(1.0, 1.0, 1.0, 1.12, 1.0, 1.0, 1.0);
   @JvmField
   @NotNull
   public static final FixedWingArcade.Factors ARCADE_DEFAULTS = new FixedWingArcade.Factors(1.5, 2.0, 0.8, 1.3, 1.35, 1.1, 1.1);
   @JvmField
   public static volatile double storeWeightScale = 1.0;
   public static final double STORE_WEIGHT_SCALE_DEFAULT = 0.5;

   private FixedWingArcade() {
   }

   @NotNull
   public final FixedWingArcade.Factors current() {
      return new FixedWingArcade.Factors(
         accelerationAssist, spoolMultiplier, inducedDragScale, turnLoadAssist, controlResponseMultiplier, pitchRateMultiplier, rollRateMultiplier
      );
   }

   @JvmStatic
   public static final void set(@NotNull FixedWingArcade.Factors f) {
      Intrinsics.checkNotNullParameter(f, "f");
      Double var1 = f.getAccelerationAssist();
      double it = var1.doubleValue();
      int $i$a$_takeIf_FixedWingArcade$set$1 = 0;
      Double var10000 = !Double.isInfinite(it) && !Double.isNaN(it) ? var1 : null;
      accelerationAssist = var10000 != null ? RangesKt.coerceIn((double)((double)(var10000)), (double)((double)(1.0)), (double)((double)(6.0))) : 1.0;
      var1 = f.getSpoolMultiplier();
      it = var1.doubleValue();
      $i$a$_takeIf_FixedWingArcade$set$1 = 0;
      var10000 = !Double.isInfinite(it) && !Double.isNaN(it) ? var1 : null;
      spoolMultiplier = var10000 != null ? RangesKt.coerceIn((double)((double)(var10000)), (double)((double)(0.25)), (double)((double)(6.0))) : 1.0;
      var1 = f.getInducedDragScale();
      it = var1.doubleValue();
      $i$a$_takeIf_FixedWingArcade$set$1 = 0;
      var10000 = !Double.isInfinite(it) && !Double.isNaN(it) ? var1 : null;
      inducedDragScale = var10000 != null ? RangesKt.coerceIn((double)((double)(var10000)), (double)((double)(0.2)), (double)((double)(2.0))) : 1.0;
      var1 = f.getTurnLoadAssist();
      it = var1.doubleValue();
      $i$a$_takeIf_FixedWingArcade$set$1 = 0;
      var10000 = !Double.isInfinite(it) && !Double.isNaN(it) ? var1 : null;
      turnLoadAssist = var10000 != null ? RangesKt.coerceIn((double)((double)(var10000)), (double)((double)(1.0)), (double)((double)(2.0))) : 1.12;
      var1 = f.getControlResponseMultiplier();
      it = var1.doubleValue();
      $i$a$_takeIf_FixedWingArcade$set$1 = 0;
      var10000 = !Double.isInfinite(it) && !Double.isNaN(it) ? var1 : null;
      controlResponseMultiplier = var10000 != null ? RangesKt.coerceIn((double)((double)(var10000)), (double)((double)(0.5)), (double)((double)(3.0))) : 1.0;
      var1 = f.getPitchRateMultiplier();
      it = var1.doubleValue();
      $i$a$_takeIf_FixedWingArcade$set$1 = 0;
      var10000 = !Double.isInfinite(it) && !Double.isNaN(it) ? var1 : null;
      pitchRateMultiplier = var10000 != null ? RangesKt.coerceIn((double)((double)(var10000)), (double)((double)(0.5)), (double)((double)(2.0))) : 1.0;
      var1 = f.getRollRateMultiplier();
      it = var1.doubleValue();
      $i$a$_takeIf_FixedWingArcade$set$1 = 0;
      var10000 = !Double.isInfinite(it) && !Double.isNaN(it) ? var1 : null;
      rollRateMultiplier = var10000 != null ? RangesKt.coerceIn((double)((double)(var10000)), (double)((double)(0.5)), (double)((double)(2.0))) : 1.0;
   }

   @JvmStatic
   public static final double accelerationShare(double speedMps, double softCapMps) {
      if (!(accelerationAssist <= 1.0) && softCapMps > 0.0 && !Double.isInfinite(speedMps) && !Double.isNaN(speedMps)) {
         double remaining = RangesKt.coerceIn(1.0 - speedMps / softCapMps, 0.0, 1.0);
         return 1.0 + (accelerationAssist - 1.0) * remaining * remaining;
      } else {
         return 1.0;
      }
   }

   @JvmStatic
   @NotNull
   public static final AircraftLoadoutLoad.Effect storeEffect(double referenceMassKg, @NotNull AircraftLoadoutLoad.Load load) {
      Intrinsics.checkNotNullParameter(load, "load");
      Double var5 = storeWeightScale;
      double it = var5.doubleValue();
      int $i$a$_takeIf_FixedWingArcade$storeEffect$k$1 = 0;
      Double var10000 = !Double.isInfinite(it) && !Double.isNaN(it) ? var5 : null;
      double k = var10000 != null ? RangesKt.coerceIn((double)((double)(var10000)), (double)((double)(0.0)), (double)((double)(1.0))) : 1.0;
      return AircraftLoadoutLoad.INSTANCE
         .effect(referenceMassKg, AircraftLoadoutLoad.Load.copy$default(load, load.getMassKg() * k, 0.0, load.getRollInertiaKgM2() * k, 0.0, 10, null));
   }

   @JvmStatic
   public static final void sync() {
      FixedWingArcade var0 = INSTANCE;

      try {
         int $i$a$_runCatching_FixedWingArcade$sync$1 = 0;
         VehicleConfig c = VehicleConfig.INSTANCE;
         Object var10000 = VehicleConfig.FLIGHT_STORE_WEIGHT_SCALE.get();
         Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
         storeWeightScale = RangesKt.coerceIn(((Number)var10000).doubleValue(), 0.0, 1.0);
         Object var10002 = VehicleConfig.FLIGHT_ACCELERATION_ASSIST.get();
         Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
         double var6 = ((Number)var10002).doubleValue();
         Object var10003 = VehicleConfig.FLIGHT_SPOOL_MULTIPLIER.get();
         Intrinsics.checkNotNullExpressionValue(var10003, "get(...)");
         double var7 = ((Number)var10003).doubleValue();
         Object var10004 = VehicleConfig.FLIGHT_INDUCED_DRAG_SCALE.get();
         Intrinsics.checkNotNullExpressionValue(var10004, "get(...)");
         double var8 = ((Number)var10004).doubleValue();
         Object var10005 = VehicleConfig.FLIGHT_TURN_LOAD_ASSIST.get();
         Intrinsics.checkNotNullExpressionValue(var10005, "get(...)");
         double var9 = ((Number)var10005).doubleValue();
         Object var10006 = VehicleConfig.FLIGHT_CONTROL_RESPONSE_MULTIPLIER.get();
         Intrinsics.checkNotNullExpressionValue(var10006, "get(...)");
         double var10 = ((Number)var10006).doubleValue();
         Object var10007 = VehicleConfig.FLIGHT_PITCH_RATE_MULTIPLIER.get();
         Intrinsics.checkNotNullExpressionValue(var10007, "get(...)");
         double var11 = ((Number)var10007).doubleValue();
         Object var10008 = VehicleConfig.FLIGHT_ROLL_RATE_MULTIPLIER.get();
         Intrinsics.checkNotNullExpressionValue(var10008, "get(...)");
         set(new FixedWingArcade.Factors(var6, var7, var8, var9, var10, var11, ((Number)var10008).doubleValue()));
         Object var5 = ((Object)(Unit.INSTANCE));
      } catch (Throwable var4) {
         Object $this$sync_u24lambda_u248 = ((Object)(ResultKt.createFailure(var4)));
      }
   }

      public static final class Factors {
      private final double accelerationAssist;
      private final double spoolMultiplier;
      private final double inducedDragScale;
      private final double turnLoadAssist;
      private final double controlResponseMultiplier;
      private final double pitchRateMultiplier;
      private final double rollRateMultiplier;

      public Factors(
         double accelerationAssist,
         double spoolMultiplier,
         double inducedDragScale,
         double turnLoadAssist,
         double controlResponseMultiplier,
         double pitchRateMultiplier,
         double rollRateMultiplier
      ) {
         this.accelerationAssist = accelerationAssist;
         this.spoolMultiplier = spoolMultiplier;
         this.inducedDragScale = inducedDragScale;
         this.turnLoadAssist = turnLoadAssist;
         this.controlResponseMultiplier = controlResponseMultiplier;
         this.pitchRateMultiplier = pitchRateMultiplier;
         this.rollRateMultiplier = rollRateMultiplier;
      }

      public final double getAccelerationAssist() {
         return this.accelerationAssist;
      }

      public final double getSpoolMultiplier() {
         return this.spoolMultiplier;
      }

      public final double getInducedDragScale() {
         return this.inducedDragScale;
      }

      public final double getTurnLoadAssist() {
         return this.turnLoadAssist;
      }

      public final double getControlResponseMultiplier() {
         return this.controlResponseMultiplier;
      }

      public final double getPitchRateMultiplier() {
         return this.pitchRateMultiplier;
      }

      public final double getRollRateMultiplier() {
         return this.rollRateMultiplier;
      }

      public final double component1() {
         return this.accelerationAssist;
      }

      public final double component2() {
         return this.spoolMultiplier;
      }

      public final double component3() {
         return this.inducedDragScale;
      }

      public final double component4() {
         return this.turnLoadAssist;
      }

      public final double component5() {
         return this.controlResponseMultiplier;
      }

      public final double component6() {
         return this.pitchRateMultiplier;
      }

      public final double component7() {
         return this.rollRateMultiplier;
      }

      @NotNull
      public final FixedWingArcade.Factors copy(
         double accelerationAssist,
         double spoolMultiplier,
         double inducedDragScale,
         double turnLoadAssist,
         double controlResponseMultiplier,
         double pitchRateMultiplier,
         double rollRateMultiplier
      ) {
         return new FixedWingArcade.Factors(
            accelerationAssist, spoolMultiplier, inducedDragScale, turnLoadAssist, controlResponseMultiplier, pitchRateMultiplier, rollRateMultiplier
         );
      }

      // $VF: synthetic method
      public static FixedWingArcade.Factors copy$default(
         FixedWingArcade.Factors var0, double var1, double var3, double var5, double var7, double var9, double var11, double var13, int var15, Object var16
      ) {
         if ((var15 & 1) != 0) {
            var1 = var0.accelerationAssist;
         }

         if ((var15 & 2) != 0) {
            var3 = var0.spoolMultiplier;
         }

         if ((var15 & 4) != 0) {
            var5 = var0.inducedDragScale;
         }

         if ((var15 & 8) != 0) {
            var7 = var0.turnLoadAssist;
         }

         if ((var15 & 16) != 0) {
            var9 = var0.controlResponseMultiplier;
         }

         if ((var15 & 32) != 0) {
            var11 = var0.pitchRateMultiplier;
         }

         if ((var15 & 64) != 0) {
            var13 = var0.rollRateMultiplier;
         }

         return var0.copy(var1, var3, var5, var7, var9, var11, var13);
      }

      @NotNull
      @Override
      public String toString() {
         return "Factors(accelerationAssist="
            + this.accelerationAssist
            + ", spoolMultiplier="
            + this.spoolMultiplier
            + ", inducedDragScale="
            + this.inducedDragScale
            + ", turnLoadAssist="
            + this.turnLoadAssist
            + ", controlResponseMultiplier="
            + this.controlResponseMultiplier
            + ", pitchRateMultiplier="
            + this.pitchRateMultiplier
            + ", rollRateMultiplier="
            + this.rollRateMultiplier
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.accelerationAssist);
         result = result * 31 + Double.hashCode(this.spoolMultiplier);
         result = result * 31 + Double.hashCode(this.inducedDragScale);
         result = result * 31 + Double.hashCode(this.turnLoadAssist);
         result = result * 31 + Double.hashCode(this.controlResponseMultiplier);
         result = result * 31 + Double.hashCode(this.pitchRateMultiplier);
         return result * 31 + Double.hashCode(this.rollRateMultiplier);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FixedWingArcade.Factors var2)) {
            return false;
         } else if (Double.compare(this.accelerationAssist, var2.accelerationAssist) != 0) {
            return false;
         } else if (Double.compare(this.spoolMultiplier, var2.spoolMultiplier) != 0) {
            return false;
         } else if (Double.compare(this.inducedDragScale, var2.inducedDragScale) != 0) {
            return false;
         } else if (Double.compare(this.turnLoadAssist, var2.turnLoadAssist) != 0) {
            return false;
         } else if (Double.compare(this.controlResponseMultiplier, var2.controlResponseMultiplier) != 0) {
            return false;
         } else {
            return Double.compare(this.pitchRateMultiplier, var2.pitchRateMultiplier) != 0
               ? false
               : Double.compare(this.rollRateMultiplier, var2.rollRateMultiplier) == 0;
         }
      }
   }
}
