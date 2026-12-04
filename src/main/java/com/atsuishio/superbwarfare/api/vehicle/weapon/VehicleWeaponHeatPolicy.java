package com.atsuishio.superbwarfare.api.vehicle.weapon;

import kotlin.jvm.internal.DefaultConstructorMarker;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleWeaponHeatPolicy {
   private final int projectileLimit;
   private final int windowTicks;
   private final int cooldownTicks;
   private final int releaseDecayTicks;

   public VehicleWeaponHeatPolicy(int projectileLimit, int windowTicks, int cooldownTicks, int releaseDecayTicks) {
      this.projectileLimit = projectileLimit;
      this.windowTicks = windowTicks;
      this.cooldownTicks = cooldownTicks;
      this.releaseDecayTicks = releaseDecayTicks;
      if (this.projectileLimit <= 0) {
         int $i$a$_require_VehicleWeaponHeatPolicy$1 = 0;
         String var12 = "projectileLimit must be positive";
         throw new IllegalArgumentException(var12.toString());
      } else if (this.windowTicks <= 0) {
         int $i$a$_require_VehicleWeaponHeatPolicy$2 = 0;
         String var10 = "windowTicks must be positive";
         throw new IllegalArgumentException(var10.toString());
      } else if (this.cooldownTicks <= 0) {
         int $i$a$_require_VehicleWeaponHeatPolicy$3 = 0;
         String var8 = "cooldownTicks must be positive";
         throw new IllegalArgumentException(var8.toString());
      } else if (this.releaseDecayTicks <= 0) {
         int $i$a$_require_VehicleWeaponHeatPolicy$4 = 0;
         String var6 = "releaseDecayTicks must be positive";
         throw new IllegalArgumentException(var6.toString());
      }
   }

   // $VF: synthetic method
   public VehicleWeaponHeatPolicy(int var1, int var2, int var3, int var4, int var5, DefaultConstructorMarker var6) {
      if ((var5 & 8) != 0) {
         var4 = 2;
      }

      this(var1, var2, var3, var4);
   }

   public final int getProjectileLimit() {
      return this.projectileLimit;
   }

   public final int getWindowTicks() {
      return this.windowTicks;
   }

   public final int getCooldownTicks() {
      return this.cooldownTicks;
   }

   public final int getReleaseDecayTicks() {
      return this.releaseDecayTicks;
   }

   public final int component1() {
      return this.projectileLimit;
   }

   public final int component2() {
      return this.windowTicks;
   }

   public final int component3() {
      return this.cooldownTicks;
   }

   public final int component4() {
      return this.releaseDecayTicks;
   }

   @NotNull
   public final VehicleWeaponHeatPolicy copy(int projectileLimit, int windowTicks, int cooldownTicks, int releaseDecayTicks) {
      return new VehicleWeaponHeatPolicy(projectileLimit, windowTicks, cooldownTicks, releaseDecayTicks);
   }

   // $VF: synthetic method
   public static VehicleWeaponHeatPolicy copy$default(VehicleWeaponHeatPolicy var0, int var1, int var2, int var3, int var4, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.projectileLimit;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.windowTicks;
      }

      if ((var5 & 4) != 0) {
         var3 = var0.cooldownTicks;
      }

      if ((var5 & 8) != 0) {
         var4 = var0.releaseDecayTicks;
      }

      return var0.copy(var1, var2, var3, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleWeaponHeatPolicy(projectileLimit="
         + this.projectileLimit
         + ", windowTicks="
         + this.windowTicks
         + ", cooldownTicks="
         + this.cooldownTicks
         + ", releaseDecayTicks="
         + this.releaseDecayTicks
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.projectileLimit);
      result = result * 31 + Integer.hashCode(this.windowTicks);
      result = result * 31 + Integer.hashCode(this.cooldownTicks);
      return result * 31 + Integer.hashCode(this.releaseDecayTicks);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleWeaponHeatPolicy var2)) {
         return false;
      } else if (this.projectileLimit != var2.projectileLimit) {
         return false;
      } else if (this.windowTicks != var2.windowTicks) {
         return false;
      } else {
         return this.cooldownTicks != var2.cooldownTicks ? false : this.releaseDecayTicks == var2.releaseDecayTicks;
      }
   }
}
