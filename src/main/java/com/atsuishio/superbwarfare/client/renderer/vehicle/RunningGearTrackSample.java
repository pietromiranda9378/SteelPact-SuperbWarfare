package com.atsuishio.superbwarfare.client.renderer.vehicle;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class RunningGearTrackSample {
   private final float y;
   private final float z;
   private final float rotationXDegrees;

   public RunningGearTrackSample(float y, float z, float rotationXDegrees) {
      this.y = y;
      this.z = z;
      this.rotationXDegrees = rotationXDegrees;
   }

   public final float getY() {
      return this.y;
   }

   public final float getZ() {
      return this.z;
   }

   public final float getRotationXDegrees() {
      return this.rotationXDegrees;
   }

   public final float component1() {
      return this.y;
   }

   public final float component2() {
      return this.z;
   }

   public final float component3() {
      return this.rotationXDegrees;
   }

   @NotNull
   public final RunningGearTrackSample copy(float y, float z, float rotationXDegrees) {
      return new RunningGearTrackSample(y, z, rotationXDegrees);
   }

   // $VF: synthetic method
   public static RunningGearTrackSample copy$default(RunningGearTrackSample var0, float var1, float var2, float var3, int var4, Object var5) {
      if ((var4 & 1) != 0) {
         var1 = var0.y;
      }

      if ((var4 & 2) != 0) {
         var2 = var0.z;
      }

      if ((var4 & 4) != 0) {
         var3 = var0.rotationXDegrees;
      }

      return var0.copy(var1, var2, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "RunningGearTrackSample(y=" + this.y + ", z=" + this.z + ", rotationXDegrees=" + this.rotationXDegrees + ")";
   }

   @Override
   public int hashCode() {
      int result = Float.hashCode(this.y);
      result = result * 31 + Float.hashCode(this.z);
      return result * 31 + Float.hashCode(this.rotationXDegrees);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RunningGearTrackSample var2)) {
         return false;
      } else if (Float.compare(this.y, var2.y) != 0) {
         return false;
      } else {
         return Float.compare(this.z, var2.z) != 0 ? false : Float.compare(this.rotationXDegrees, var2.rotationXDegrees) == 0;
      }
   }
}
