package com.atsuishio.superbwarfare.client.camera;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;

public final class VehicleZoomSmoother {
   @NotNull
   public static final VehicleZoomSmoother.Companion Companion = new VehicleZoomSmoother.Companion(null);
   private final double ratePerSecond;
   private double current;
   private long lastTimeNanos;
   private int contextVehicleId;
   private int contextSeatIndex;
   @NotNull
   private VehicleZoomSmoother.Mode contextMode;
   public static final double DEFAULT_RATE_PER_SECOND = 14.0;
   private static final double MAX_STEP_SECONDS = 0.25;
   private static final double SNAP_LOG_EPSILON = 1.0E-4;
   private static final int NO_CONTEXT = Integer.MIN_VALUE;

   public VehicleZoomSmoother(double ratePerSecond) {
      this.ratePerSecond = ratePerSecond;
      this.current = 1.0;
      this.lastTimeNanos = Long.MIN_VALUE;
      this.contextVehicleId = Integer.MIN_VALUE;
      this.contextSeatIndex = Integer.MIN_VALUE;
      this.contextMode = VehicleZoomSmoother.Mode.NONE;
   }

   // $VF: synthetic method
   public VehicleZoomSmoother(double var1, int var3, DefaultConstructorMarker var4) {
      if ((var3 & 1) != 0) {
         var1 = 14.0;
      }

      this(var1);
   }

   public final double getCurrent() {
      return this.current;
   }

   public final void reset() {
      this.current = 1.0;
      this.lastTimeNanos = Long.MIN_VALUE;
      this.contextVehicleId = Integer.MIN_VALUE;
      this.contextSeatIndex = Integer.MIN_VALUE;
      this.contextMode = VehicleZoomSmoother.Mode.NONE;
   }

   public final double sample(int vehicleId, int seatIndex, @NotNull VehicleZoomSmoother.Mode mode, double targetMagnification, long nowNanos, boolean advance) {
      Intrinsics.checkNotNullParameter(mode, "mode");
      double clampedTarget = Companion.sanitize(targetMagnification);
      if (vehicleId != this.contextVehicleId || seatIndex != this.contextSeatIndex || mode != this.contextMode) {
         this.contextVehicleId = vehicleId;
         this.contextSeatIndex = seatIndex;
         this.contextMode = mode;
         this.current = 1.0;
         this.lastTimeNanos = nowNanos;
         return this.current;
      } else if (!advance) {
         return this.current;
      } else {
         double dtSeconds = this.lastTimeNanos == Long.MIN_VALUE ? 0.0 : RangesKt.coerceIn((nowNanos - this.lastTimeNanos) * 1.0E-9, 0.0, 0.25);
         this.lastTimeNanos = nowNanos;
         this.current = Companion.step(this.current, clampedTarget, dtSeconds, this.ratePerSecond);
         return this.current;
      }
   }

   // $VF: synthetic method
   public static double sample$default(
      VehicleZoomSmoother var0, int var1, int var2, VehicleZoomSmoother.Mode var3, double var4, long var6, boolean var8, int var9, Object var10
   ) {
      if ((var9 & 32) != 0) {
         var8 = true;
      }

      return var0.sample(var1, var2, var3, var4, var6, var8);
   }

   public final double currentForSeat(int vehicleId, int seatIndex) {
      return vehicleId == this.contextVehicleId && seatIndex == this.contextSeatIndex ? this.current : 1.0;
   }

   public VehicleZoomSmoother() {
      this(0.0, 1, null);
   }

   @JvmStatic
   public static final double sanitize(double magnification) {
      return Companion.sanitize(magnification);
   }

   @JvmStatic
   public static final double step(double current, double target, double dtSeconds, double ratePerSecond) {
      return Companion.step(current, target, dtSeconds, ratePerSecond);
   }

   @JvmStatic
   public static final double applyOpticalFov(double baseFovDegrees, double magnification) {
      return Companion.applyOpticalFov(baseFovDegrees, magnification);
   }

   @JvmStatic
   public static final double applyPodFov(double baseFovDegrees, double magnification) {
      return Companion.applyPodFov(baseFovDegrees, magnification);
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      public final double sanitize(double magnification) {
         return !Double.isInfinite(magnification) && !Double.isNaN(magnification) && magnification > 1.0 ? magnification : 1.0;
      }

      @JvmStatic
      public final double step(double current, double target, double dtSeconds, double ratePerSecond) {
         double cur = this.sanitize(current);
         double tgt = this.sanitize(target);
         if (dtSeconds <= 0.0 || Double.isInfinite(dtSeconds) || Double.isNaN(dtSeconds)) {
            return cur;
         } else if (!Double.isInfinite(ratePerSecond) && !Double.isNaN(ratePerSecond) && !(ratePerSecond <= 0.0)) {
            double logCur = Math.log(cur);
            double logTgt = Math.log(tgt);
            double delta = logTgt - logCur;
            if (Math.abs(delta) <= 1.0E-4) {
               return tgt;
            } else {
               double alpha = 1.0 - Math.exp(-ratePerSecond * dtSeconds);
               double nextLog = logCur + delta * alpha;
               return Math.abs(logTgt - nextLog) <= 1.0E-4 ? tgt : Math.exp(nextLog);
            }
         } else {
            return tgt;
         }
      }

      // $VF: synthetic method
      public static double step$default(VehicleZoomSmoother.Companion var0, double var1, double var3, double var5, double var7, int var9, Object var10) {
         if ((var9 & 8) != 0) {
            var7 = 14.0;
         }

         return var0.step(var1, var3, var5, var7);
      }

      @JvmStatic
      public final double applyOpticalFov(double baseFovDegrees, double magnification) {
         double mag = this.sanitize(magnification);
         return mag <= 1.0 ? baseFovDegrees : baseFovDegrees / mag;
      }

      @JvmStatic
      public final double applyPodFov(double baseFovDegrees, double magnification) {
         double mag = this.sanitize(magnification);
         return mag <= 1.0 ? baseFovDegrees : Math.toDegrees(2.0 * Math.atan(Math.tan(Math.toRadians(baseFovDegrees) / 2.0) / mag));
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static enum Mode {
      NONE,
      OPTICAL,
      POD;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      @NotNull
      public static EnumEntries<VehicleZoomSmoother.Mode> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final VehicleZoomSmoother.Mode[] $values() {
         return new VehicleZoomSmoother.Mode[]{NONE, OPTICAL, POD};
      }
   }
}
