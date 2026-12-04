package com.atsuishio.superbwarfare.client.aircraft;

import kotlin.Pair;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftSeekerPresentation {
   @NotNull
   public static final AircraftSeekerPresentation.Companion Companion = new AircraftSeekerPresentation.Companion(null);
   @NotNull
   private String identity = "";
   private double lastTime = Double.NaN;
   private double convergence;
   @Nullable
   private AircraftSeekerPresentation.Circle circle;
   private double circleTime = Double.NaN;

   public final double getConvergence() {
      return this.convergence;
   }

   @NotNull
   public final AircraftSeekerPresentation.Circle circle(
      @NotNull AircraftSeekView seek, double seconds, double searchX, double searchY, double searchRadius, @Nullable Pair<Double, Double> target
   ) {
      Intrinsics.checkNotNullParameter(seek, "seek");
      double progress = this.sample(seek, seconds);
      double blend = target == null ? 0.0 : progress * progress * (3 - 2 * progress);
      AircraftSeekerPresentation.Circle desired = new AircraftSeekerPresentation.Circle(
         searchX + ((target != null ? ((Number)target.getFirst()).doubleValue() : searchX) - searchX) * blend,
         searchY + ((target != null ? ((Number)target.getSecond()).doubleValue() : searchY) - searchY) * blend,
         searchRadius + (8.0 - searchRadius) * blend
      );
      AircraftSeekerPresentation.Circle previous = this.circle;
      double result = this.circleTime;
      double alpha = Double.isInfinite(result) || Double.isNaN(result) ? 1.0 : 1 - Math.exp(-RangesKt.coerceIn(seconds - this.circleTime, 0.0, 0.2) * 24);
      AircraftSeekerPresentation.Circle resultx = previous == null
         ? desired
         : new AircraftSeekerPresentation.Circle(
            previous.getX() + (desired.getX() - previous.getX()) * alpha,
            previous.getY() + (desired.getY() - previous.getY()) * alpha,
            previous.getRadius() + (desired.getRadius() - previous.getRadius()) * alpha
         );
      this.circle = resultx;
      this.circleTime = seconds;
      return resultx;
   }

   public final double sample(@NotNull AircraftSeekView seek, double seconds) {
      Intrinsics.checkNotNullParameter(seek, "seek");
      String var10000 = seek.getWeaponId();
      Object var10001 = seek.getTarget();
      if (var10001 == null) {
         var10001 = seek.getPosition();
      }

      label48: {
         String next = var10000 + ":" + var10001;
         if (Intrinsics.areEqual(this.identity, next) && !Double.isInfinite(seconds) && !Double.isNaN(seconds)) {
            double dt = this.lastTime;
            if (!Double.isInfinite(dt) && !Double.isNaN(dt)) {
               break label48;
            }
         }

         this.identity = next;
         this.lastTime = seconds;
         this.convergence = 0.0;
      }

      double dt = RangesKt.coerceIn(seconds - this.lastTime, 0.0, 0.2);
      this.lastTime = seconds;
      double goal = seek.getTarget() == null && seek.getPosition() == null ? 0.0 : seek.getProgress();
      this.convergence = seek.getReady() ? 1.0 : this.convergence + (goal - this.convergence) * (1 - Math.exp(-dt * 18));
      return this.convergence;
   }

   public final void reset() {
      this.identity = "";
      this.lastTime = Double.NaN;
      this.convergence = 0.0;
      this.circle = null;
      this.circleTime = Double.NaN;
   }

      public static final class Circle {
      private final double x;
      private final double y;
      private final double radius;

      public Circle(double x, double y, double radius) {
         this.x = x;
         this.y = y;
         this.radius = radius;
      }

      public final double getX() {
         return this.x;
      }

      public final double getY() {
         return this.y;
      }

      public final double getRadius() {
         return this.radius;
      }

      @NotNull
      public final Pair<Double, Double> point(double angle) {
         return new Pair(this.x + Math.cos(angle) * this.radius, this.y - Math.sin(angle) * this.radius);
      }

      public final double component1() {
         return this.x;
      }

      public final double component2() {
         return this.y;
      }

      public final double component3() {
         return this.radius;
      }

      @NotNull
      public final AircraftSeekerPresentation.Circle copy(double x, double y, double radius) {
         return new AircraftSeekerPresentation.Circle(x, y, radius);
      }

      // $VF: synthetic method
      public static AircraftSeekerPresentation.Circle copy$default(
         AircraftSeekerPresentation.Circle var0, double var1, double var3, double var5, int var7, Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.x;
         }

         if ((var7 & 2) != 0) {
            var3 = var0.y;
         }

         if ((var7 & 4) != 0) {
            var5 = var0.radius;
         }

         return var0.copy(var1, var3, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "Circle(x=" + this.x + ", y=" + this.y + ", radius=" + this.radius + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.x);
         result = result * 31 + Double.hashCode(this.y);
         return result * 31 + Double.hashCode(this.radius);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftSeekerPresentation.Circle var2)) {
            return false;
         } else if (Double.compare(this.x, var2.x) != 0) {
            return false;
         } else {
            return Double.compare(this.y, var2.y) != 0 ? false : Double.compare(this.radius, var2.radius) == 0;
         }
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final AircraftSeekerPresentation.Tone tone(@Nullable AircraftSeekView seek) {
         return (seek != null ? !seek.getActiveAam() : true)
            ? AircraftSeekerPresentation.Tone.SILENT
            : (
               seek.getReady()
                  ? AircraftSeekerPresentation.Tone.LOCK
                  : (
                     Intrinsics.areEqual(seek.getGuidanceMode(), "INFRARED") && seek.getTarget() != null && seek.getProgress() > 0.0
                        ? AircraftSeekerPresentation.Tone.ACQUIRE
                        : (
                           Intrinsics.areEqual(seek.getGuidanceMode(), "INFRARED") && Intrinsics.areEqual(seek.getSlot(), "PRIMARY")
                              ? AircraftSeekerPresentation.Tone.SEARCH
                              : AircraftSeekerPresentation.Tone.SILENT
                        )
                  )
            );
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static enum Tone {
      SILENT,
      SEARCH,
      ACQUIRE,
      LOCK;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<AircraftSeekerPresentation.Tone> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final AircraftSeekerPresentation.Tone[] $values() {
         return new AircraftSeekerPresentation.Tone[]{SILENT, SEARCH, ACQUIRE, LOCK};
      }
   }
}
