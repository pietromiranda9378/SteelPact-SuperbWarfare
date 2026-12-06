package com.atsuishio.superbwarfare.entity.vehicle.base;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class GroundDriveFinishInput {
   private final float power;
   private final float rotation;
   private final float yawDegrees;
   private final float leftWheelRot;
   private final float rightWheelRot;
   private final float leftTrack;
   private final float rightTrack;
   private final float rudderRot;
   private final double wheelRotSpeed;
   private final double wheelDifferential;
   private final double trackSpeed;
   private final double trackDifferential;
   private final float leftDrift;
   private final float rightDrift;
   private final double longitudinalMotion;
   private final double motionLength;
   private final double horizontalSpeed;
   private final boolean inFluid;
   private final boolean onGround;
   private final boolean leftDamaged;
   private final boolean rightDamaged;
   private final boolean engineDamaged;
   private final int damageBias;
   private final double groundDamping;
   private final double gravity;

   public GroundDriveFinishInput(
      float power,
      float rotation,
      float yawDegrees,
      float leftWheelRot,
      float rightWheelRot,
      float leftTrack,
      float rightTrack,
      float rudderRot,
      double wheelRotSpeed,
      double wheelDifferential,
      double trackSpeed,
      double trackDifferential,
      float leftDrift,
      float rightDrift,
      double longitudinalMotion,
      double motionLength,
      double horizontalSpeed,
      boolean inFluid,
      boolean onGround,
      boolean leftDamaged,
      boolean rightDamaged,
      boolean engineDamaged,
      int damageBias,
      double groundDamping,
      double gravity
   ) {
      this.power = power;
      this.rotation = rotation;
      this.yawDegrees = yawDegrees;
      this.leftWheelRot = leftWheelRot;
      this.rightWheelRot = rightWheelRot;
      this.leftTrack = leftTrack;
      this.rightTrack = rightTrack;
      this.rudderRot = rudderRot;
      this.wheelRotSpeed = wheelRotSpeed;
      this.wheelDifferential = wheelDifferential;
      this.trackSpeed = trackSpeed;
      this.trackDifferential = trackDifferential;
      this.leftDrift = leftDrift;
      this.rightDrift = rightDrift;
      this.longitudinalMotion = longitudinalMotion;
      this.motionLength = motionLength;
      this.horizontalSpeed = horizontalSpeed;
      this.inFluid = inFluid;
      this.onGround = onGround;
      this.leftDamaged = leftDamaged;
      this.rightDamaged = rightDamaged;
      this.engineDamaged = engineDamaged;
      this.damageBias = damageBias;
      this.groundDamping = groundDamping;
      this.gravity = gravity;
   }

   public final float getPower() {
      return this.power;
   }

   public final float getRotation() {
      return this.rotation;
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

   public final double getWheelRotSpeed() {
      return this.wheelRotSpeed;
   }

   public final double getWheelDifferential() {
      return this.wheelDifferential;
   }

   public final double getTrackSpeed() {
      return this.trackSpeed;
   }

   public final double getTrackDifferential() {
      return this.trackDifferential;
   }

   public final float getLeftDrift() {
      return this.leftDrift;
   }

   public final float getRightDrift() {
      return this.rightDrift;
   }

   public final double getLongitudinalMotion() {
      return this.longitudinalMotion;
   }

   public final double getMotionLength() {
      return this.motionLength;
   }

   public final double getHorizontalSpeed() {
      return this.horizontalSpeed;
   }

   public final boolean getInFluid() {
      return this.inFluid;
   }

   public final boolean getOnGround() {
      return this.onGround;
   }

   public final boolean getLeftDamaged() {
      return this.leftDamaged;
   }

   public final boolean getRightDamaged() {
      return this.rightDamaged;
   }

   public final boolean getEngineDamaged() {
      return this.engineDamaged;
   }

   public final int getDamageBias() {
      return this.damageBias;
   }

   public final double getGroundDamping() {
      return this.groundDamping;
   }

   public final double getGravity() {
      return this.gravity;
   }

   public final float component1() {
      return this.power;
   }

   public final float component2() {
      return this.rotation;
   }

   public final float component3() {
      return this.yawDegrees;
   }

   public final float component4() {
      return this.leftWheelRot;
   }

   public final float component5() {
      return this.rightWheelRot;
   }

   public final float component6() {
      return this.leftTrack;
   }

   public final float component7() {
      return this.rightTrack;
   }

   public final float component8() {
      return this.rudderRot;
   }

   public final double component9() {
      return this.wheelRotSpeed;
   }

   public final double component10() {
      return this.wheelDifferential;
   }

   public final double component11() {
      return this.trackSpeed;
   }

   public final double component12() {
      return this.trackDifferential;
   }

   public final float component13() {
      return this.leftDrift;
   }

   public final float component14() {
      return this.rightDrift;
   }

   public final double component15() {
      return this.longitudinalMotion;
   }

   public final double component16() {
      return this.motionLength;
   }

   public final double component17() {
      return this.horizontalSpeed;
   }

   public final boolean component18() {
      return this.inFluid;
   }

   public final boolean component19() {
      return this.onGround;
   }

   public final boolean component20() {
      return this.leftDamaged;
   }

   public final boolean component21() {
      return this.rightDamaged;
   }

   public final boolean component22() {
      return this.engineDamaged;
   }

   public final int component23() {
      return this.damageBias;
   }

   public final double component24() {
      return this.groundDamping;
   }

   public final double component25() {
      return this.gravity;
   }

   @NotNull
   public final GroundDriveFinishInput copy(
      float power,
      float rotation,
      float yawDegrees,
      float leftWheelRot,
      float rightWheelRot,
      float leftTrack,
      float rightTrack,
      float rudderRot,
      double wheelRotSpeed,
      double wheelDifferential,
      double trackSpeed,
      double trackDifferential,
      float leftDrift,
      float rightDrift,
      double longitudinalMotion,
      double motionLength,
      double horizontalSpeed,
      boolean inFluid,
      boolean onGround,
      boolean leftDamaged,
      boolean rightDamaged,
      boolean engineDamaged,
      int damageBias,
      double groundDamping,
      double gravity
   ) {
      return new GroundDriveFinishInput(
         power,
         rotation,
         yawDegrees,
         leftWheelRot,
         rightWheelRot,
         leftTrack,
         rightTrack,
         rudderRot,
         wheelRotSpeed,
         wheelDifferential,
         trackSpeed,
         trackDifferential,
         leftDrift,
         rightDrift,
         longitudinalMotion,
         motionLength,
         horizontalSpeed,
         inFluid,
         onGround,
         leftDamaged,
         rightDamaged,
         engineDamaged,
         damageBias,
         groundDamping,
         gravity
      );
   }

   // $VF: synthetic method
   public static GroundDriveFinishInput copy$default(
      GroundDriveFinishInput var0,
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      double var9,
      double var11,
      double var13,
      double var15,
      float var17,
      float var18,
      double var19,
      double var21,
      double var23,
      boolean var25,
      boolean var26,
      boolean var27,
      boolean var28,
      boolean var29,
      int var30,
      double var31,
      double var33,
      int var35,
      Object var36
   ) {
      if ((var35 & 1) != 0) {
         var1 = var0.power;
      }

      if ((var35 & 2) != 0) {
         var2 = var0.rotation;
      }

      if ((var35 & 4) != 0) {
         var3 = var0.yawDegrees;
      }

      if ((var35 & 8) != 0) {
         var4 = var0.leftWheelRot;
      }

      if ((var35 & 16) != 0) {
         var5 = var0.rightWheelRot;
      }

      if ((var35 & 32) != 0) {
         var6 = var0.leftTrack;
      }

      if ((var35 & 64) != 0) {
         var7 = var0.rightTrack;
      }

      if ((var35 & 128) != 0) {
         var8 = var0.rudderRot;
      }

      if ((var35 & 256) != 0) {
         var9 = var0.wheelRotSpeed;
      }

      if ((var35 & 512) != 0) {
         var11 = var0.wheelDifferential;
      }

      if ((var35 & 1024) != 0) {
         var13 = var0.trackSpeed;
      }

      if ((var35 & 2048) != 0) {
         var15 = var0.trackDifferential;
      }

      if ((var35 & 4096) != 0) {
         var17 = var0.leftDrift;
      }

      if ((var35 & 8192) != 0) {
         var18 = var0.rightDrift;
      }

      if ((var35 & 16384) != 0) {
         var19 = var0.longitudinalMotion;
      }

      if ((var35 & 32768) != 0) {
         var21 = var0.motionLength;
      }

      if ((var35 & 65536) != 0) {
         var23 = var0.horizontalSpeed;
      }

      if ((var35 & 131072) != 0) {
         var25 = var0.inFluid;
      }

      if ((var35 & 262144) != 0) {
         var26 = var0.onGround;
      }

      if ((var35 & 524288) != 0) {
         var27 = var0.leftDamaged;
      }

      if ((var35 & 1048576) != 0) {
         var28 = var0.rightDamaged;
      }

      if ((var35 & 2097152) != 0) {
         var29 = var0.engineDamaged;
      }

      if ((var35 & 4194304) != 0) {
         var30 = var0.damageBias;
      }

      if ((var35 & 8388608) != 0) {
         var31 = var0.groundDamping;
      }

      if ((var35 & 16777216) != 0) {
         var33 = var0.gravity;
      }

      return var0.copy(
         var1,
         var2,
         var3,
         var4,
         var5,
         var6,
         var7,
         var8,
         var9,
         var11,
         var13,
         var15,
         var17,
         var18,
         var19,
         var21,
         var23,
         var25,
         var26,
         var27,
         var28,
         var29,
         var30,
         var31,
         var33
      );
   }

   @NotNull
   @Override
   public String toString() {
      return "GroundDriveFinishInput(power="
         + this.power
         + ", rotation="
         + this.rotation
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
         + ", wheelRotSpeed="
         + this.wheelRotSpeed
         + ", wheelDifferential="
         + this.wheelDifferential
         + ", trackSpeed="
         + this.trackSpeed
         + ", trackDifferential="
         + this.trackDifferential
         + ", leftDrift="
         + this.leftDrift
         + ", rightDrift="
         + this.rightDrift
         + ", longitudinalMotion="
         + this.longitudinalMotion
         + ", motionLength="
         + this.motionLength
         + ", horizontalSpeed="
         + this.horizontalSpeed
         + ", inFluid="
         + this.inFluid
         + ", onGround="
         + this.onGround
         + ", leftDamaged="
         + this.leftDamaged
         + ", rightDamaged="
         + this.rightDamaged
         + ", engineDamaged="
         + this.engineDamaged
         + ", damageBias="
         + this.damageBias
         + ", groundDamping="
         + this.groundDamping
         + ", gravity="
         + this.gravity
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Float.hashCode(this.power);
      result = result * 31 + Float.hashCode(this.rotation);
      result = result * 31 + Float.hashCode(this.yawDegrees);
      result = result * 31 + Float.hashCode(this.leftWheelRot);
      result = result * 31 + Float.hashCode(this.rightWheelRot);
      result = result * 31 + Float.hashCode(this.leftTrack);
      result = result * 31 + Float.hashCode(this.rightTrack);
      result = result * 31 + Float.hashCode(this.rudderRot);
      result = result * 31 + Double.hashCode(this.wheelRotSpeed);
      result = result * 31 + Double.hashCode(this.wheelDifferential);
      result = result * 31 + Double.hashCode(this.trackSpeed);
      result = result * 31 + Double.hashCode(this.trackDifferential);
      result = result * 31 + Float.hashCode(this.leftDrift);
      result = result * 31 + Float.hashCode(this.rightDrift);
      result = result * 31 + Double.hashCode(this.longitudinalMotion);
      result = result * 31 + Double.hashCode(this.motionLength);
      result = result * 31 + Double.hashCode(this.horizontalSpeed);
      result = result * 31 + Boolean.hashCode(this.inFluid);
      result = result * 31 + Boolean.hashCode(this.onGround);
      result = result * 31 + Boolean.hashCode(this.leftDamaged);
      result = result * 31 + Boolean.hashCode(this.rightDamaged);
      result = result * 31 + Boolean.hashCode(this.engineDamaged);
      result = result * 31 + Integer.hashCode(this.damageBias);
      result = result * 31 + Double.hashCode(this.groundDamping);
      return result * 31 + Double.hashCode(this.gravity);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof GroundDriveFinishInput var2)) {
         return false;
      } else if (Float.compare(this.power, var2.power) != 0) {
         return false;
      } else if (Float.compare(this.rotation, var2.rotation) != 0) {
         return false;
      } else if (Float.compare(this.yawDegrees, var2.yawDegrees) != 0) {
         return false;
      } else if (Float.compare(this.leftWheelRot, var2.leftWheelRot) != 0) {
         return false;
      } else if (Float.compare(this.rightWheelRot, var2.rightWheelRot) != 0) {
         return false;
      } else if (Float.compare(this.leftTrack, var2.leftTrack) != 0) {
         return false;
      } else if (Float.compare(this.rightTrack, var2.rightTrack) != 0) {
         return false;
      } else if (Float.compare(this.rudderRot, var2.rudderRot) != 0) {
         return false;
      } else if (Double.compare(this.wheelRotSpeed, var2.wheelRotSpeed) != 0) {
         return false;
      } else if (Double.compare(this.wheelDifferential, var2.wheelDifferential) != 0) {
         return false;
      } else if (Double.compare(this.trackSpeed, var2.trackSpeed) != 0) {
         return false;
      } else if (Double.compare(this.trackDifferential, var2.trackDifferential) != 0) {
         return false;
      } else if (Float.compare(this.leftDrift, var2.leftDrift) != 0) {
         return false;
      } else if (Float.compare(this.rightDrift, var2.rightDrift) != 0) {
         return false;
      } else if (Double.compare(this.longitudinalMotion, var2.longitudinalMotion) != 0) {
         return false;
      } else if (Double.compare(this.motionLength, var2.motionLength) != 0) {
         return false;
      } else if (Double.compare(this.horizontalSpeed, var2.horizontalSpeed) != 0) {
         return false;
      } else if (this.inFluid != var2.inFluid) {
         return false;
      } else if (this.onGround != var2.onGround) {
         return false;
      } else if (this.leftDamaged != var2.leftDamaged) {
         return false;
      } else if (this.rightDamaged != var2.rightDamaged) {
         return false;
      } else if (this.engineDamaged != var2.engineDamaged) {
         return false;
      } else if (this.damageBias != var2.damageBias) {
         return false;
      } else {
         return Double.compare(this.groundDamping, var2.groundDamping) != 0 ? false : Double.compare(this.gravity, var2.gravity) == 0;
      }
   }
}
