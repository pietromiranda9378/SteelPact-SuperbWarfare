package com.atsuishio.superbwarfare.entity.vehicle.base;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class GroundDriveFinishResult {
   private final float power;
   private final float yawDegrees;
   private final float leftWheelRot;
   private final float rightWheelRot;
   private final float leftTrack;
   private final float rightTrack;
   private final float rudderRot;

   public GroundDriveFinishResult(float power, float yawDegrees, float leftWheelRot, float rightWheelRot, float leftTrack, float rightTrack, float rudderRot) {
      this.power = power;
      this.yawDegrees = yawDegrees;
      this.leftWheelRot = leftWheelRot;
      this.rightWheelRot = rightWheelRot;
      this.leftTrack = leftTrack;
      this.rightTrack = rightTrack;
      this.rudderRot = rudderRot;
   }

   public final float getPower() {
      return this.power;
   }

   public final float getYawDegrees() {
      return this.yawDegrees;
   }

   public final float getLeftWheelRot() {
      return this.leftWheelRot;
   }

   public final float getRightWheelRot() {
      return this.rightWheelRot;
   }

   public final float getLeftTrack() {
      return this.leftTrack;
   }

   public final float getRightTrack() {
      return this.rightTrack;
   }

   public final float getRudderRot() {
      return this.rudderRot;
   }

   public final float component1() {
      return this.power;
   }

   public final float component2() {
      return this.yawDegrees;
   }

   public final float component3() {
      return this.leftWheelRot;
   }

   public final float component4() {
      return this.rightWheelRot;
   }

   public final float component5() {
      return this.leftTrack;
   }

   public final float component6() {
      return this.rightTrack;
   }

   public final float component7() {
      return this.rudderRot;
   }

   @NotNull
   public final GroundDriveFinishResult copy(
      float power, float yawDegrees, float leftWheelRot, float rightWheelRot, float leftTrack, float rightTrack, float rudderRot
   ) {
      return new GroundDriveFinishResult(power, yawDegrees, leftWheelRot, rightWheelRot, leftTrack, rightTrack, rudderRot);
   }

   // $VF: synthetic method
   public static GroundDriveFinishResult copy$default(
      GroundDriveFinishResult var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, Object var9
   ) {
      if ((var8 & 1) != 0) {
         var1 = var0.power;
      }

      if ((var8 & 2) != 0) {
         var2 = var0.yawDegrees;
      }

      if ((var8 & 4) != 0) {
         var3 = var0.leftWheelRot;
      }

      if ((var8 & 8) != 0) {
         var4 = var0.rightWheelRot;
      }

      if ((var8 & 16) != 0) {
         var5 = var0.leftTrack;
      }

      if ((var8 & 32) != 0) {
         var6 = var0.rightTrack;
      }

      if ((var8 & 64) != 0) {
         var7 = var0.rudderRot;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7);
   }

   @NotNull
   @Override
   public String toString() {
      return "GroundDriveFinishResult(power="
         + this.power
         + ", yawDegrees="
         + this.yawDegrees
         + ", leftWheelRot="
         + this.leftWheelRot
         + ", rightWheelRot="
         + this.rightWheelRot
         + ", leftTrack="
         + this.leftTrack
         + ", rightTrack="
         + this.rightTrack
         + ", rudderRot="
         + this.rudderRot
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Float.hashCode(this.power);
      result = result * 31 + Float.hashCode(this.yawDegrees);
      result = result * 31 + Float.hashCode(this.leftWheelRot);
      result = result * 31 + Float.hashCode(this.rightWheelRot);
      result = result * 31 + Float.hashCode(this.leftTrack);
      result = result * 31 + Float.hashCode(this.rightTrack);
      return result * 31 + Float.hashCode(this.rudderRot);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof GroundDriveFinishResult var2)) {
         return false;
      } else if (Float.compare(this.power, var2.power) != 0) {
         return false;
      } else if (Float.compare(this.yawDegrees, var2.yawDegrees) != 0) {
         return false;
      } else if (Float.compare(this.leftWheelRot, var2.leftWheelRot) != 0) {
         return false;
      } else if (Float.compare(this.rightWheelRot, var2.rightWheelRot) != 0) {
         return false;
      } else if (Float.compare(this.leftTrack, var2.leftTrack) != 0) {
         return false;
      } else {
         return Float.compare(this.rightTrack, var2.rightTrack) != 0 ? false : Float.compare(this.rudderRot, var2.rudderRot) == 0;
      }
   }
}
