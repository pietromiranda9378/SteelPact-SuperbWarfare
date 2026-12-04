package com.atsuishio.superbwarfare.entity.vehicle.base;

import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class GroundDriveControlResult {
   @NotNull
   private final GroundDriveControls controls;
   private final float power;
   private final float rotation;
   private final int holdTicks;
   private final double targetSpeed;

   public GroundDriveControlResult(@NotNull GroundDriveControls controls, float power, float rotation, int holdTicks, double targetSpeed) {
      Intrinsics.checkNotNullParameter(controls, "controls");
      super();
      this.controls = controls;
      this.power = power;
      this.rotation = rotation;
      this.holdTicks = holdTicks;
      this.targetSpeed = targetSpeed;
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

   public final double getTargetSpeed() {
      return this.targetSpeed;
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

   public final double component5() {
      return this.targetSpeed;
   }

   @NotNull
   public final GroundDriveControlResult copy(@NotNull GroundDriveControls controls, float power, float rotation, int holdTicks, double targetSpeed) {
      Intrinsics.checkNotNullParameter(controls, "controls");
      return new GroundDriveControlResult(controls, power, rotation, holdTicks, targetSpeed);
   }

   // $VF: synthetic method
   public static GroundDriveControlResult copy$default(
      GroundDriveControlResult var0, GroundDriveControls var1, float var2, float var3, int var4, double var5, int var7, Object var8
   ) {
      if ((var7 & 1) != 0) {
         var1 = var0.controls;
      }

      if ((var7 & 2) != 0) {
         var2 = var0.power;
      }

      if ((var7 & 4) != 0) {
         var3 = var0.rotation;
      }

      if ((var7 & 8) != 0) {
         var4 = var0.holdTicks;
      }

      if ((var7 & 16) != 0) {
         var5 = var0.targetSpeed;
      }

      return var0.copy(var1, var2, var3, var4, var5);
   }

   @NotNull
   @Override
   public String toString() {
      return "GroundDriveControlResult(controls="
         + this.controls
         + ", power="
         + this.power
         + ", rotation="
         + this.rotation
         + ", holdTicks="
         + this.holdTicks
         + ", targetSpeed="
         + this.targetSpeed
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.controls.hashCode();
      result = result * 31 + Float.hashCode(this.power);
      result = result * 31 + Float.hashCode(this.rotation);
      result = result * 31 + Integer.hashCode(this.holdTicks);
      return result * 31 + Double.hashCode(this.targetSpeed);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof GroundDriveControlResult var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.controls, var2.controls)) {
         return false;
      } else if (Float.compare(this.power, var2.power) != 0) {
         return false;
      } else if (Float.compare(this.rotation, var2.rotation) != 0) {
         return false;
      } else {
         return this.holdTicks != var2.holdTicks ? false : Double.compare(this.targetSpeed, var2.targetSpeed) == 0;
      }
   }
}
