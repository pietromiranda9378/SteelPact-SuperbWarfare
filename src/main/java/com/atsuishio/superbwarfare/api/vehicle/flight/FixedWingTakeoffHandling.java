package com.atsuishio.superbwarfare.api.vehicle.flight;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FixedWingTakeoffHandling {
   private final double referenceSpeedMps;
   private final double lowSpeedThrustMultiplier;

   public FixedWingTakeoffHandling(double referenceSpeedMps, double lowSpeedThrustMultiplier) {
      this.referenceSpeedMps = referenceSpeedMps;
      this.lowSpeedThrustMultiplier = lowSpeedThrustMultiplier;
      double var5 = this.referenceSpeedMps;
      if (Double.isInfinite(var5) || Double.isNaN(var5) || !(this.referenceSpeedMps > 0.0)) {
         String var9 = "Failed requirement.";
         throw new IllegalArgumentException(var9.toString());
      } else {
         boolean var10000;
         label39: {
            var5 = this.lowSpeedThrustMultiplier;
            if (!Double.isInfinite(var5) && !Double.isNaN(var5)) {
               var5 = this.lowSpeedThrustMultiplier;
               if (1.0 <= var5 ? var5 <= 4.0 : false) {
                  var10000 = true;
                  break label39;
               }
            }

            var10000 = false;
         }

         if (!var10000) {
            String var6 = "Failed requirement.";
            throw new IllegalArgumentException(var6.toString());
         }
      }
   }

   public final double getReferenceSpeedMps() {
      return this.referenceSpeedMps;
   }

   public final double getLowSpeedThrustMultiplier() {
      return this.lowSpeedThrustMultiplier;
   }

   public final double component1() {
      return this.referenceSpeedMps;
   }

   public final double component2() {
      return this.lowSpeedThrustMultiplier;
   }

   @NotNull
   public final FixedWingTakeoffHandling copy(double referenceSpeedMps, double lowSpeedThrustMultiplier) {
      return new FixedWingTakeoffHandling(referenceSpeedMps, lowSpeedThrustMultiplier);
   }

   // $VF: synthetic method
   public static FixedWingTakeoffHandling copy$default(FixedWingTakeoffHandling var0, double var1, double var3, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.referenceSpeedMps;
      }

      if ((var5 & 2) != 0) {
         var3 = var0.lowSpeedThrustMultiplier;
      }

      return var0.copy(var1, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "FixedWingTakeoffHandling(referenceSpeedMps=" + this.referenceSpeedMps + ", lowSpeedThrustMultiplier=" + this.lowSpeedThrustMultiplier + ")";
   }

   @Override
   public int hashCode() {
      int result = Double.hashCode(this.referenceSpeedMps);
      return result * 31 + Double.hashCode(this.lowSpeedThrustMultiplier);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FixedWingTakeoffHandling var2)) {
         return false;
      } else {
         return Double.compare(this.referenceSpeedMps, var2.referenceSpeedMps) != 0
            ? false
            : Double.compare(this.lowSpeedThrustMultiplier, var2.lowSpeedThrustMultiplier) == 0;
      }
   }
}
