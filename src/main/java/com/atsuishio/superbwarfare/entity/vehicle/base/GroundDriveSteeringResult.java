package com.atsuishio.superbwarfare.entity.vehicle.base;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class GroundDriveSteeringResult {
   private final float power;
   private final float rotation;
   private final int holdTicks;
   private final int damageBias;

   public GroundDriveSteeringResult(float power, float rotation, int holdTicks, int damageBias) {
      this.power = power;
      this.rotation = rotation;
      this.holdTicks = holdTicks;
      this.damageBias = damageBias;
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

   public final int getDamageBias() {
      return this.damageBias;
   }

   public final float component1() {
      return this.power;
   }

   public final float component2() {
      return this.rotation;
   }

   public final int component3() {
      return this.holdTicks;
   }

   public final int component4() {
      return this.damageBias;
   }

   @NotNull
   public final GroundDriveSteeringResult copy(float power, float rotation, int holdTicks, int damageBias) {
      return new GroundDriveSteeringResult(power, rotation, holdTicks, damageBias);
   }

   // $VF: synthetic method
   public static GroundDriveSteeringResult copy$default(GroundDriveSteeringResult var0, float var1, float var2, int var3, int var4, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.power;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.rotation;
      }

      if ((var5 & 4) != 0) {
         var3 = var0.holdTicks;
      }

      if ((var5 & 8) != 0) {
         var4 = var0.damageBias;
      }

      return var0.copy(var1, var2, var3, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "GroundDriveSteeringResult(power="
         + this.power
         + ", rotation="
         + this.rotation
         + ", holdTicks="
         + this.holdTicks
         + ", damageBias="
         + this.damageBias
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Float.hashCode(this.power);
      result = result * 31 + Float.hashCode(this.rotation);
      result = result * 31 + Integer.hashCode(this.holdTicks);
      return result * 31 + Integer.hashCode(this.damageBias);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof GroundDriveSteeringResult var2)) {
         return false;
      } else if (Float.compare(this.power, var2.power) != 0) {
         return false;
      } else if (Float.compare(this.rotation, var2.rotation) != 0) {
         return false;
      } else {
         return this.holdTicks != var2.holdTicks ? false : this.damageBias == var2.damageBias;
      }
   }
}
