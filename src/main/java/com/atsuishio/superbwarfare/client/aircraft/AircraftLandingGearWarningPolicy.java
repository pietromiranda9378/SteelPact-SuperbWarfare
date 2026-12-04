package com.atsuishio.superbwarfare.client.aircraft;

import org.jetbrains.annotations.Nullable;

public final class AircraftLandingGearWarningPolicy {
   @Nullable
   private Object owner;
   private boolean warned;

   public final void reset() {
      this.owner = null;
      this.warned = false;
   }

   public final boolean update(@Nullable Object vehicle, boolean gearRetracted, double speedKmh) {
      if (this.owner != vehicle) {
         this.owner = vehicle;
         this.warned = false;
      }

      if (vehicle != null && !gearRetracted) {
         if (Double.isInfinite(speedKmh) || Double.isNaN(speedKmh)) {
            return false;
         } else {
            if (speedKmh < 80.0) {
               this.warned = false;
            }

            if (!this.warned && !(speedKmh < 100.0)) {
               this.warned = true;
               return true;
            } else {
               return false;
            }
         }
      } else {
         this.warned = false;
         return false;
      }
   }
}
