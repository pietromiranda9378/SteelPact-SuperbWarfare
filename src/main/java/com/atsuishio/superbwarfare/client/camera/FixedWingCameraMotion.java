package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent;
import java.util.ArrayDeque;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FixedWingCameraMotion {
   @NotNull
   public static final FixedWingCameraMotion.Companion Companion = new FixedWingCameraMotion.Companion(null);
   @NotNull
   private final FixedWingCameraMotion.Axis yaw = new FixedWingCameraMotion.Axis();
   @NotNull
   private final FixedWingCameraMotion.Axis pitch = new FixedWingCameraMotion.Axis();
   private long frame = Long.MIN_VALUE;
   private long nanos;
   @NotNull
   private Pair<Double, Double> angles = TuplesKt.to(0.0, 0.0);
   @NotNull
   private final ArrayDeque<FixedWingCameraMotion.TargetSample> targets = new ArrayDeque<>();
   private static final long CHASE_DELAY_NANOS = 75000000L;
   private static final double MAX_FRAME_GAP_SECONDS = 0.25;

   private final FixedWingCameraMotion.TargetSample delayedTarget(long now, double targetYaw, double targetPitch, double baseYaw, double basePitch) {
      if (this.targets.isEmpty()) {
         this.targets.add(new FixedWingCameraMotion.TargetSample(now - 75000000L, baseYaw + this.yaw.getValue(), basePitch + this.pitch.getValue()));
      }

      FixedWingCameraMotion.TargetSample last = this.targets.getLast();
      if (now - last.getNanos() < 1000000L) {
         this.targets.removeLast();
         this.targets.add(new FixedWingCameraMotion.TargetSample(last.getNanos(), targetYaw, targetPitch));
      } else {
         this.targets.add(new FixedWingCameraMotion.TargetSample(now, targetYaw, targetPitch));
      }

      long cutoff = now - 75000000L;

      while (this.targets.size() > 1) {
         FixedWingCameraMotion.TargetSample first = this.targets.removeFirst();
         if (this.targets.getFirst().getNanos() > cutoff) {
            this.targets.addFirst(first);
            break;
         }
      }

      Object var10000 = this.targets.getFirst();
      Intrinsics.checkNotNullExpressionValue(var10000, "getFirst(...)");
      return (FixedWingCameraMotion.TargetSample)var10000;
   }

   public final void advance(
      long frameId, long nowNanos, @Nullable FixedWingPilotIntent target, double baseYaw, double basePitch, double strength, boolean manual
   ) {
      if (this.frame != frameId) {
         double seconds = this.frame == Long.MIN_VALUE ? 0.0 : (nowNanos - this.nanos) * 1.0E-9;
         this.frame = frameId;
         this.nanos = nowNanos;
         if (!Double.isInfinite(baseYaw)
            && !Double.isNaN(baseYaw)
            && !Double.isInfinite(basePitch)
            && !Double.isNaN(basePitch)
            && !Double.isInfinite(strength)
            && !Double.isNaN(strength)
            && !(strength <= 0.0)
            && target != null
            && !Double.isInfinite(seconds)
            && !Double.isNaN(seconds)
            && !(seconds < 0.0)) {
            double var10000;
            if (seconds > 0.25) {
               this.yaw.stop();
               this.pitch.stop();
               this.targets.clear();
               var10000 = 0.0;
            } else {
               var10000 = RangesKt.coerceAtMost(seconds, 0.1);
            }

            double stepSeconds = var10000;
            double aimYaw = Math.toDegrees(Math.atan2(-target.getDirectionX(), target.getDirectionZ()));
            double aimPitch = Math.toDegrees(Math.atan2(-target.getDirectionY(), Math.hypot(target.getDirectionX(), target.getDirectionZ())));
            double alternateYaw = aimYaw + 180.0;
            double alternatePitch = 180.0 - aimPitch;
            if (advance$distance(baseYaw, this, basePitch, alternateYaw, alternatePitch) < advance$distance(baseYaw, this, basePitch, aimYaw, aimPitch)) {
               aimYaw = alternateYaw;
               aimPitch = alternatePitch;
            }

            FixedWingCameraMotion.TargetSample delayed = this.delayedTarget(nowNanos, aimYaw, aimPitch, baseYaw, basePitch);
            double targetYaw = delayed.getYaw();
            double targetPitch = delayed.getPitch();
            double desiredYaw = this.yaw.getValue() + Companion.wrap(targetYaw - baseYaw - this.yaw.getValue());
            double desiredPitch = this.pitch.getValue() + Companion.wrap(targetPitch - basePitch - this.pitch.getValue());
            double frequency = 12.0 + 24.0 * RangesKt.coerceIn(strength, 0.0, 1.0);
            this.yaw.advance(desiredYaw, stepSeconds, frequency);
            this.pitch.advance(desiredPitch, stepSeconds, frequency);
            this.angles = TuplesKt.to(this.yaw.getValue(), this.pitch.getValue());
         } else {
            this.yaw.reset();
            this.pitch.reset();
            this.targets.clear();
            this.angles = TuplesKt.to(0.0, 0.0);
         }
      }
   }

   @NotNull
   public final Pair<Double, Double> sample() {
      return this.angles;
   }

   public final void reset() {
      this.yaw.reset();
      this.pitch.reset();
      this.targets.clear();
      this.angles = TuplesKt.to(0.0, 0.0);
      this.frame = Long.MIN_VALUE;
      this.nanos = 0L;
   }

   private static final double advance$distance(double $baseYaw, FixedWingCameraMotion this$0, double $basePitch, double y, double p) {
      return Math.pow(Companion.wrap(y - $baseYaw - this$0.yaw.getValue()), 2) + Math.pow(Companion.wrap(p - $basePitch - this$0.pitch.getValue()), 2);
   }

      private static final class Axis {
      private double value;
      private double velocity;

      public Axis() {
      }

      public final double getValue() {
         return this.value;
      }

      public final void setValue(double var1) {
         this.value = <set-?>;
      }

      public final double getVelocity() {
         return this.velocity;
      }

      public final void setVelocity(double var1) {
         this.velocity = <set-?>;
      }

      public final void advance(double target, double seconds, double frequency) {
         double error = this.value - target;
         double impulse = (this.velocity + frequency * error) * seconds;
         double decay = Math.exp(-frequency * seconds);
         this.value = target + (error + impulse) * decay;
         this.velocity = (this.velocity - frequency * impulse) * decay;
         if (Math.abs(this.value - target) < 1.0E-8 && Math.abs(this.velocity) < 1.0E-8) {
            this.value = target;
            this.velocity = 0.0;
         }
      }

      public final void stop() {
         this.velocity = 0.0;
      }

      public final void reset() {
         this.value = 0.0;
         this.velocity = 0.0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      private final double wrap(double degrees) {
         return ((degrees + 180.0) % 360.0 + 360.0) % 360.0 - 180.0;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      private static final class TargetSample {
      private final long nanos;
      private final double yaw;
      private final double pitch;

      public TargetSample(long nanos, double yaw, double pitch) {
         this.nanos = nanos;
         this.yaw = yaw;
         this.pitch = pitch;
      }

      public final long getNanos() {
         return this.nanos;
      }

      public final double getYaw() {
         return this.yaw;
      }

      public final double getPitch() {
         return this.pitch;
      }

      public final long component1() {
         return this.nanos;
      }

      public final double component2() {
         return this.yaw;
      }

      public final double component3() {
         return this.pitch;
      }

      @NotNull
      public final FixedWingCameraMotion.TargetSample copy(long nanos, double yaw, double pitch) {
         return new FixedWingCameraMotion.TargetSample(nanos, yaw, pitch);
      }

      // $VF: synthetic method
      public static FixedWingCameraMotion.TargetSample copy$default(
         FixedWingCameraMotion.TargetSample var0, long var1, double var3, double var5, int var7, Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.nanos;
         }

         if ((var7 & 2) != 0) {
            var3 = var0.yaw;
         }

         if ((var7 & 4) != 0) {
            var5 = var0.pitch;
         }

         return var0.copy(var1, var3, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "TargetSample(nanos=" + this.nanos + ", yaw=" + this.yaw + ", pitch=" + this.pitch + ")";
      }

      @Override
      public int hashCode() {
         int result = Long.hashCode(this.nanos);
         result = result * 31 + Double.hashCode(this.yaw);
         return result * 31 + Double.hashCode(this.pitch);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FixedWingCameraMotion.TargetSample var2)) {
            return false;
         } else if (this.nanos != var2.nanos) {
            return false;
         } else {
            return Double.compare(this.yaw, var2.yaw) != 0 ? false : Double.compare(this.pitch, var2.pitch) == 0;
         }
      }
   }
}
