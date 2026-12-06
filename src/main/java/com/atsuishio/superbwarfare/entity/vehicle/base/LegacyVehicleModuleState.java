package com.atsuishio.superbwarfare.entity.vehicle.base;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class LegacyVehicleModuleState {
   private final float health;
   private final boolean destroyed;

   public LegacyVehicleModuleState(float health, boolean destroyed) {
      this.health = health;
      this.destroyed = destroyed;
   }

   public final float getHealth() {
      return this.health;
   }

   public final boolean getDestroyed() {
      return this.destroyed;
   }

   public final float component1() {
      return this.health;
   }

   public final boolean component2() {
      return this.destroyed;
   }

   @NotNull
   public final LegacyVehicleModuleState copy(float health, boolean destroyed) {
      return new LegacyVehicleModuleState(health, destroyed);
   }

   // $VF: synthetic method
   public static LegacyVehicleModuleState copy$default(LegacyVehicleModuleState var0, float var1, boolean var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.health;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.destroyed;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "LegacyVehicleModuleState(health=" + this.health + ", destroyed=" + this.destroyed + ")";
   }

   @Override
   public int hashCode() {
      int result = Float.hashCode(this.health);
      return result * 31 + Boolean.hashCode(this.destroyed);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof LegacyVehicleModuleState var2)) {
         return false;
      } else {
         return Float.compare(this.health, var2.health) != 0 ? false : this.destroyed == var2.destroyed;
      }
   }
}
