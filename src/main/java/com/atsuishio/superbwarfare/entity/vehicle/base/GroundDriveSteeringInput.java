package com.atsuishio.superbwarfare.entity.vehicle.base;

import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class GroundDriveSteeringInput {
   @NotNull
   private final GroundDriveControls controls;
   private final float power;
   private final float rotation;
   private final int holdTicks;
   private final float steeringSpeed;
   private final double horizontalSpeed;
   private final boolean leftDamaged;
   private final boolean rightDamaged;
   private final boolean engineDamaged;

   public GroundDriveSteeringInput(
      @NotNull GroundDriveControls controls,
      float power,
      float rotation,
      int holdTicks,
      float steeringSpeed,
      double horizontalSpeed,
      boolean leftDamaged,
      boolean rightDamaged,
      boolean engineDamaged
   ) {
      Intrinsics.checkNotNullParameter(controls, "controls");
      super();
      this.controls = controls;
      this.power = power;
      this.rotation = rotation;
      this.holdTicks = holdTicks;
      this.steeringSpeed = steeringSpeed;
      this.horizontalSpeed = horizontalSpeed;
      this.leftDamaged = leftDamaged;
      this.rightDamaged = rightDamaged;
      this.engineDamaged = engineDamaged;
   }

   @NotNull
   public final GroundDriveControls getControls() {
      return this.controls;
   }

   public final float getPower() {
      return this.power;
   }

   public final float getRotation() {
      return this.rotation;
   }

   public final int getHoldTicks() {
      return this.holdTicks;
   }

   public final float getSteeringSpeed() {
      return this.steeringSpeed;
   }

   public final double getHorizontalSpeed() {
      return this.horizontalSpeed;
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

   @NotNull
   public final GroundDriveControls component1() {
      return this.controls;
   }

   public final float component2() {
      return this.power;
   }

   public final float component3() {
      return this.rotation;
   }

   public final int component4() {
      return this.holdTicks;
   }

   public final float component5() {
      return this.steeringSpeed;
   }

   public final double component6() {
      return this.horizontalSpeed;
   }

   public final boolean component7() {
      return this.leftDamaged;
   }

   public final boolean component8() {
      return this.rightDamaged;
   }

   public final boolean component9() {
      return this.engineDamaged;
   }

   @NotNull
   public final GroundDriveSteeringInput copy(
      @NotNull GroundDriveControls controls,
      float power,
      float rotation,
      int holdTicks,
      float steeringSpeed,
      double horizontalSpeed,
      boolean leftDamaged,
      boolean rightDamaged,
      boolean engineDamaged
   ) {
      Intrinsics.checkNotNullParameter(controls, "controls");
      return new GroundDriveSteeringInput(controls, power, rotation, holdTicks, steeringSpeed, horizontalSpeed, leftDamaged, rightDamaged, engineDamaged);
   }

   // $VF: synthetic method
   public static GroundDriveSteeringInput copy$default(
      GroundDriveSteeringInput var0,
      GroundDriveControls var1,
      float var2,
      float var3,
      int var4,
      float var5,
      double var6,
      boolean var8,
      boolean var9,
      boolean var10,
      int var11,
      Object var12
   ) {
      if ((var11 & 1) != 0) {
         var1 = var0.controls;
      }

      if ((var11 & 2) != 0) {
         var2 = var0.power;
      }

      if ((var11 & 4) != 0) {
         var3 = var0.rotation;
      }

      if ((var11 & 8) != 0) {
         var4 = var0.holdTicks;
      }

      if ((var11 & 16) != 0) {
         var5 = var0.steeringSpeed;
      }

      if ((var11 & 32) != 0) {
         var6 = var0.horizontalSpeed;
      }

      if ((var11 & 64) != 0) {
         var8 = var0.leftDamaged;
      }

      if ((var11 & 128) != 0) {
         var9 = var0.rightDamaged;
      }

      if ((var11 & 256) != 0) {
         var10 = var0.engineDamaged;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var8, var9, var10);
   }

   @NotNull
   @Override
   public String toString() {
      return "GroundDriveSteeringInput(controls="
         + this.controls
         + ", power="
         + this.power
         + ", rotation="
         + this.rotation
         + ", holdTicks="
         + this.holdTicks
         + ", steeringSpeed="
         + this.steeringSpeed
         + ", horizontalSpeed="
         + this.horizontalSpeed
         + ", leftDamaged="
         + this.leftDamaged
         + ", rightDamaged="
         + this.rightDamaged
         + ", engineDamaged="
         + this.engineDamaged
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.controls.hashCode();
      result = result * 31 + Float.hashCode(this.power);
      result = result * 31 + Float.hashCode(this.rotation);
      result = result * 31 + Integer.hashCode(this.holdTicks);
      result = result * 31 + Float.hashCode(this.steeringSpeed);
      result = result * 31 + Double.hashCode(this.horizontalSpeed);
      result = result * 31 + Boolean.hashCode(this.leftDamaged);
      result = result * 31 + Boolean.hashCode(this.rightDamaged);
      return result * 31 + Boolean.hashCode(this.engineDamaged);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof GroundDriveSteeringInput var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.controls, var2.controls)) {
         return false;
      } else if (Float.compare(this.power, var2.power) != 0) {
         return false;
      } else if (Float.compare(this.rotation, var2.rotation) != 0) {
         return false;
      } else if (this.holdTicks != var2.holdTicks) {
         return false;
      } else if (Float.compare(this.steeringSpeed, var2.steeringSpeed) != 0) {
         return false;
      } else if (Double.compare(this.horizontalSpeed, var2.horizontalSpeed) != 0) {
         return false;
      } else if (this.leftDamaged != var2.leftDamaged) {
         return false;
      } else {
         return this.rightDamaged != var2.rightDamaged ? false : this.engineDamaged == var2.engineDamaged;
      }
   }
}
