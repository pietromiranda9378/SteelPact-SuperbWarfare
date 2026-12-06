package com.atsuishio.superbwarfare.entity.vehicle.base;

import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class GroundDriveControlInput {
   @NotNull
   private final GroundDriveControls controls;
   private final float power;
   private final float rotation;
   private final int holdTicks;
   private final float pitchDegrees;
   private final boolean inFluid;
   private final boolean occupied;
   private final boolean operationalPower;
   private final float increment;
   private final float decrement;
   private final float steeringSpeed;
   private final float maxForwardSpeedRate;
   private final float maxBackwardSpeedRate;

   public GroundDriveControlInput(
      @NotNull GroundDriveControls controls,
      float power,
      float rotation,
      int holdTicks,
      float pitchDegrees,
      boolean inFluid,
      boolean occupied,
      boolean operationalPower,
      float increment,
      float decrement,
      float steeringSpeed,
      float maxForwardSpeedRate,
      float maxBackwardSpeedRate
   ) {
      super();
      Intrinsics.checkNotNullParameter(controls, "controls");
      this.controls = controls;
      this.power = power;
      this.rotation = rotation;
      this.holdTicks = holdTicks;
      this.pitchDegrees = pitchDegrees;
      this.inFluid = inFluid;
      this.occupied = occupied;
      this.operationalPower = operationalPower;
      this.increment = increment;
      this.decrement = decrement;
      this.steeringSpeed = steeringSpeed;
      this.maxForwardSpeedRate = maxForwardSpeedRate;
      this.maxBackwardSpeedRate = maxBackwardSpeedRate;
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

   public final float getPitchDegrees() {
      return this.pitchDegrees;
   }

   public final boolean getInFluid() {
      return this.inFluid;
   }

   public final boolean getOccupied() {
      return this.occupied;
   }

   public final boolean getOperationalPower() {
      return this.operationalPower;
   }

   public final float getIncrement() {
      return this.increment;
   }

   public final float getDecrement() {
      return this.decrement;
   }

   public final float getSteeringSpeed() {
      return this.steeringSpeed;
   }

   public final float getMaxForwardSpeedRate() {
      return this.maxForwardSpeedRate;
   }

   public final float getMaxBackwardSpeedRate() {
      return this.maxBackwardSpeedRate;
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
      return this.pitchDegrees;
   }

   public final boolean component6() {
      return this.inFluid;
   }

   public final boolean component7() {
      return this.occupied;
   }

   public final boolean component8() {
      return this.operationalPower;
   }

   public final float component9() {
      return this.increment;
   }

   public final float component10() {
      return this.decrement;
   }

   public final float component11() {
      return this.steeringSpeed;
   }

   public final float component12() {
      return this.maxForwardSpeedRate;
   }

   public final float component13() {
      return this.maxBackwardSpeedRate;
   }

   @NotNull
   public final GroundDriveControlInput copy(
      @NotNull GroundDriveControls controls,
      float power,
      float rotation,
      int holdTicks,
      float pitchDegrees,
      boolean inFluid,
      boolean occupied,
      boolean operationalPower,
      float increment,
      float decrement,
      float steeringSpeed,
      float maxForwardSpeedRate,
      float maxBackwardSpeedRate
   ) {
      Intrinsics.checkNotNullParameter(controls, "controls");
      return new GroundDriveControlInput(
         controls,
         power,
         rotation,
         holdTicks,
         pitchDegrees,
         inFluid,
         occupied,
         operationalPower,
         increment,
         decrement,
         steeringSpeed,
         maxForwardSpeedRate,
         maxBackwardSpeedRate
      );
   }

   // $VF: synthetic method
   public static GroundDriveControlInput copy$default(
      GroundDriveControlInput var0,
      GroundDriveControls var1,
      float var2,
      float var3,
      int var4,
      float var5,
      boolean var6,
      boolean var7,
      boolean var8,
      float var9,
      float var10,
      float var11,
      float var12,
      float var13,
      int var14,
      Object var15
   ) {
      if ((var14 & 1) != 0) {
         var1 = var0.controls;
      }

      if ((var14 & 2) != 0) {
         var2 = var0.power;
      }

      if ((var14 & 4) != 0) {
         var3 = var0.rotation;
      }

      if ((var14 & 8) != 0) {
         var4 = var0.holdTicks;
      }

      if ((var14 & 16) != 0) {
         var5 = var0.pitchDegrees;
      }

      if ((var14 & 32) != 0) {
         var6 = var0.inFluid;
      }

      if ((var14 & 64) != 0) {
         var7 = var0.occupied;
      }

      if ((var14 & 128) != 0) {
         var8 = var0.operationalPower;
      }

      if ((var14 & 256) != 0) {
         var9 = var0.increment;
      }

      if ((var14 & 512) != 0) {
         var10 = var0.decrement;
      }

      if ((var14 & 1024) != 0) {
         var11 = var0.steeringSpeed;
      }

      if ((var14 & 2048) != 0) {
         var12 = var0.maxForwardSpeedRate;
      }

      if ((var14 & 4096) != 0) {
         var13 = var0.maxBackwardSpeedRate;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13);
   }

   @NotNull
   @Override
   public String toString() {
      return "GroundDriveControlInput(controls="
         + this.controls
         + ", power="
         + this.power
         + ", rotation="
         + this.rotation
         + ", holdTicks="
         + this.holdTicks
         + ", pitchDegrees="
         + this.pitchDegrees
         + ", inFluid="
         + this.inFluid
         + ", occupied="
         + this.occupied
         + ", operationalPower="
         + this.operationalPower
         + ", increment="
         + this.increment
         + ", decrement="
         + this.decrement
         + ", steeringSpeed="
         + this.steeringSpeed
         + ", maxForwardSpeedRate="
         + this.maxForwardSpeedRate
         + ", maxBackwardSpeedRate="
         + this.maxBackwardSpeedRate
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.controls.hashCode();
      result = result * 31 + Float.hashCode(this.power);
      result = result * 31 + Float.hashCode(this.rotation);
      result = result * 31 + Integer.hashCode(this.holdTicks);
      result = result * 31 + Float.hashCode(this.pitchDegrees);
      result = result * 31 + Boolean.hashCode(this.inFluid);
      result = result * 31 + Boolean.hashCode(this.occupied);
      result = result * 31 + Boolean.hashCode(this.operationalPower);
      result = result * 31 + Float.hashCode(this.increment);
      result = result * 31 + Float.hashCode(this.decrement);
      result = result * 31 + Float.hashCode(this.steeringSpeed);
      result = result * 31 + Float.hashCode(this.maxForwardSpeedRate);
      return result * 31 + Float.hashCode(this.maxBackwardSpeedRate);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof GroundDriveControlInput var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.controls, var2.controls)) {
         return false;
      } else if (Float.compare(this.power, var2.power) != 0) {
         return false;
      } else if (Float.compare(this.rotation, var2.rotation) != 0) {
         return false;
      } else if (this.holdTicks != var2.holdTicks) {
         return false;
      } else if (Float.compare(this.pitchDegrees, var2.pitchDegrees) != 0) {
         return false;
      } else if (this.inFluid != var2.inFluid) {
         return false;
      } else if (this.occupied != var2.occupied) {
         return false;
      } else if (this.operationalPower != var2.operationalPower) {
         return false;
      } else if (Float.compare(this.increment, var2.increment) != 0) {
         return false;
      } else if (Float.compare(this.decrement, var2.decrement) != 0) {
         return false;
      } else if (Float.compare(this.steeringSpeed, var2.steeringSpeed) != 0) {
         return false;
      } else {
         return Float.compare(this.maxForwardSpeedRate, var2.maxForwardSpeedRate) != 0
            ? false
            : Float.compare(this.maxBackwardSpeedRate, var2.maxBackwardSpeedRate) == 0;
      }
   }
}
