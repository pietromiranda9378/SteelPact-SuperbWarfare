package com.atsuishio.superbwarfare.client.renderer.vehicle;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TrackBoundsProfile {
   private final float yCenter;
   private final float radius;
   private final float zRear;
   private final float zFront;

   public TrackBoundsProfile(float yCenter, float radius, float zRear, float zFront) {
      this.yCenter = yCenter;
      this.radius = radius;
      this.zRear = zRear;
      this.zFront = zFront;
   }

   public final float getYCenter() {
      return this.yCenter;
   }

   public final float getRadius() {
      return this.radius;
   }

   public final float getZRear() {
      return this.zRear;
   }

   public final float getZFront() {
      return this.zFront;
   }

   public final float component1() {
      return this.yCenter;
   }

   public final float component2() {
      return this.radius;
   }

   public final float component3() {
      return this.zRear;
   }

   public final float component4() {
      return this.zFront;
   }

   @NotNull
   public final TrackBoundsProfile copy(float yCenter, float radius, float zRear, float zFront) {
      return new TrackBoundsProfile(yCenter, radius, zRear, zFront);
   }

   // $VF: synthetic method
   public static TrackBoundsProfile copy$default(TrackBoundsProfile var0, float var1, float var2, float var3, float var4, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.yCenter;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.radius;
      }

      if ((var5 & 4) != 0) {
         var3 = var0.zRear;
      }

      if ((var5 & 8) != 0) {
         var4 = var0.zFront;
      }

      return var0.copy(var1, var2, var3, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "TrackBoundsProfile(yCenter=" + this.yCenter + ", radius=" + this.radius + ", zRear=" + this.zRear + ", zFront=" + this.zFront + ")";
   }

   @Override
   public int hashCode() {
      int result = Float.hashCode(this.yCenter);
      result = result * 31 + Float.hashCode(this.radius);
      result = result * 31 + Float.hashCode(this.zRear);
      return result * 31 + Float.hashCode(this.zFront);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TrackBoundsProfile var2)) {
         return false;
      } else if (Float.compare(this.yCenter, var2.yCenter) != 0) {
         return false;
      } else if (Float.compare(this.radius, var2.radius) != 0) {
         return false;
      } else {
         return Float.compare(this.zRear, var2.zRear) != 0 ? false : Float.compare(this.zFront, var2.zFront) == 0;
      }
   }
}
