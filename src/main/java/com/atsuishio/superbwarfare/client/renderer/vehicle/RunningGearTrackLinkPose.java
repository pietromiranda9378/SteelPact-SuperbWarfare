package com.atsuishio.superbwarfare.client.renderer.vehicle;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class RunningGearTrackLinkPose {
   private final float moveY;
   private final float moveZ;
   private final float rotationXDegrees;
   private final float longitudinalScale;

   public RunningGearTrackLinkPose(float moveY, float moveZ, float rotationXDegrees, float longitudinalScale) {
      this.moveY = moveY;
      this.moveZ = moveZ;
      this.rotationXDegrees = rotationXDegrees;
      this.longitudinalScale = longitudinalScale;
   }

   public final float getMoveY() {
      return this.moveY;
   }

   public final float getMoveZ() {
      return this.moveZ;
   }

   public final float getRotationXDegrees() {
      return this.rotationXDegrees;
   }

   public final float getLongitudinalScale() {
      return this.longitudinalScale;
   }

   public final float component1() {
      return this.moveY;
   }

   public final float component2() {
      return this.moveZ;
   }

   public final float component3() {
      return this.rotationXDegrees;
   }

   public final float component4() {
      return this.longitudinalScale;
   }

   @NotNull
   public final RunningGearTrackLinkPose copy(float moveY, float moveZ, float rotationXDegrees, float longitudinalScale) {
      return new RunningGearTrackLinkPose(moveY, moveZ, rotationXDegrees, longitudinalScale);
   }

   // $VF: synthetic method
   public static RunningGearTrackLinkPose copy$default(RunningGearTrackLinkPose var0, float var1, float var2, float var3, float var4, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.moveY;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.moveZ;
      }

      if ((var5 & 4) != 0) {
         var3 = var0.rotationXDegrees;
      }

      if ((var5 & 8) != 0) {
         var4 = var0.longitudinalScale;
      }

      return var0.copy(var1, var2, var3, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "RunningGearTrackLinkPose(moveY="
         + this.moveY
         + ", moveZ="
         + this.moveZ
         + ", rotationXDegrees="
         + this.rotationXDegrees
         + ", longitudinalScale="
         + this.longitudinalScale
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Float.hashCode(this.moveY);
      result = result * 31 + Float.hashCode(this.moveZ);
      result = result * 31 + Float.hashCode(this.rotationXDegrees);
      return result * 31 + Float.hashCode(this.longitudinalScale);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RunningGearTrackLinkPose var2)) {
         return false;
      } else if (Float.compare(this.moveY, var2.moveY) != 0) {
         return false;
      } else if (Float.compare(this.moveZ, var2.moveZ) != 0) {
         return false;
      } else {
         return Float.compare(this.rotationXDegrees, var2.rotationXDegrees) != 0 ? false : Float.compare(this.longitudinalScale, var2.longitudinalScale) == 0;
      }
   }
}
