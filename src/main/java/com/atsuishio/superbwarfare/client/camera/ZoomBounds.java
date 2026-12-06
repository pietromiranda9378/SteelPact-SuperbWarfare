package com.atsuishio.superbwarfare.client.camera;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

final class ZoomBounds {
   private final double min;
   private final double max;

   public ZoomBounds(double min, double max) {
      this.min = min;
      this.max = max;
   }

   public final double getMin() {
      return this.min;
   }

   public final double getMax() {
      return this.max;
   }

   public final double component1() {
      return this.min;
   }

   public final double component2() {
      return this.max;
   }

   @NotNull
   public final ZoomBounds copy(double min, double max) {
      return new ZoomBounds(min, max);
   }

   // $VF: synthetic method
   public static ZoomBounds copy$default(ZoomBounds var0, double var1, double var3, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.min;
      }

      if ((var5 & 2) != 0) {
         var3 = var0.max;
      }

      return var0.copy(var1, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "ZoomBounds(min=" + this.min + ", max=" + this.max + ")";
   }

   @Override
   public int hashCode() {
      int result = Double.hashCode(this.min);
      return result * 31 + Double.hashCode(this.max);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ZoomBounds var2)) {
         return false;
      } else {
         return Double.compare(this.min, var2.min) != 0 ? false : Double.compare(this.max, var2.max) == 0;
      }
   }
}
