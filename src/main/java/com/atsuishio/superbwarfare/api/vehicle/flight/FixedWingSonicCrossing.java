package com.atsuishio.superbwarfare.api.vehicle.flight;

import kotlin.jvm.internal.DefaultConstructorMarker;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FixedWingSonicCrossing {
   @NotNull
   public static final FixedWingSonicCrossing.Companion Companion = new FixedWingSonicCrossing.Companion(null);
   @Nullable
   private Double previous;
   private boolean armed;
   private long lastBoom = Long.MIN_VALUE;
   public static final double BOOM_KMH = 400.0;
   public static final double REARM_KMH = 380.0;

   public final boolean update(double speedKmh, long tick) {
      if (Double.isInfinite(speedKmh) || Double.isNaN(speedKmh)) {
         this.reset();
         return false;
      } else {
         Double old = this.previous;
         this.previous = speedKmh;
         if (old == null) {
            this.armed = speedKmh < 400.0;
            return false;
         } else {
            if (speedKmh <= 380.0) {
               this.armed = true;
            }

            if (!(old >= 400.0) && !(speedKmh < 400.0) && this.armed && (this.lastBoom == Long.MIN_VALUE || tick - this.lastBoom >= 100L)) {
               this.armed = false;
               this.lastBoom = tick;
               return true;
            } else {
               return false;
            }
         }
      }
   }

   public final void reset() {
      this.previous = null;
      this.armed = false;
      this.lastBoom = Long.MIN_VALUE;
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
