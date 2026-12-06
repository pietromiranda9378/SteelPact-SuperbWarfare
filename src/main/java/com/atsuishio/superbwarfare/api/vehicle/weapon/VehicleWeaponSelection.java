package com.atsuishio.superbwarfare.api.vehicle.weapon;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleWeaponSelection {
   @NotNull
   private final VehicleEntity vehicle;
   @NotNull
   private final LivingEntity controller;
   private final int seatIndex;
   private final int weaponIndex;
   @NotNull
   private final String weaponName;
   @NotNull
   private final GunData gunData;

   public VehicleWeaponSelection(
      @NotNull VehicleEntity vehicle, @NotNull LivingEntity controller, int seatIndex, int weaponIndex, @NotNull String weaponName, @NotNull GunData gunData
   ) {
      super();
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(controller, "controller");
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      Intrinsics.checkNotNullParameter(gunData, "gunData");
      this.vehicle = vehicle;
      this.controller = controller;
      this.seatIndex = seatIndex;
      this.weaponIndex = weaponIndex;
      this.weaponName = weaponName;
      this.gunData = gunData;
   }

   @NotNull
   public final VehicleEntity getVehicle() {
      return this.vehicle;
   }

   @NotNull
   public final LivingEntity getController() {
      return this.controller;
   }

   public final int getSeatIndex() {
      return this.seatIndex;
   }

   public final int getWeaponIndex() {
      return this.weaponIndex;
   }

   @NotNull
   public final String getWeaponName() {
      return this.weaponName;
   }

   @NotNull
   public final GunData getGunData() {
      return this.gunData;
   }

   @NotNull
   public final VehicleEntity component1() {
      return this.vehicle;
   }

   @NotNull
   public final LivingEntity component2() {
      return this.controller;
   }

   public final int component3() {
      return this.seatIndex;
   }

   public final int component4() {
      return this.weaponIndex;
   }

   @NotNull
   public final String component5() {
      return this.weaponName;
   }

   @NotNull
   public final GunData component6() {
      return this.gunData;
   }

   @NotNull
   public final VehicleWeaponSelection copy(
      @NotNull VehicleEntity vehicle, @NotNull LivingEntity controller, int seatIndex, int weaponIndex, @NotNull String weaponName, @NotNull GunData gunData
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(controller, "controller");
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      Intrinsics.checkNotNullParameter(gunData, "gunData");
      return new VehicleWeaponSelection(vehicle, controller, seatIndex, weaponIndex, weaponName, gunData);
   }

   // $VF: synthetic method
   public static VehicleWeaponSelection copy$default(
      VehicleWeaponSelection var0, VehicleEntity var1, LivingEntity var2, int var3, int var4, String var5, GunData var6, int var7, Object var8
   ) {
      if ((var7 & 1) != 0) {
         var1 = var0.vehicle;
      }

      if ((var7 & 2) != 0) {
         var2 = var0.controller;
      }

      if ((var7 & 4) != 0) {
         var3 = var0.seatIndex;
      }

      if ((var7 & 8) != 0) {
         var4 = var0.weaponIndex;
      }

      if ((var7 & 16) != 0) {
         var5 = var0.weaponName;
      }

      if ((var7 & 32) != 0) {
         var6 = var0.gunData;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleWeaponSelection(vehicle="
         + this.vehicle
         + ", controller="
         + this.controller
         + ", seatIndex="
         + this.seatIndex
         + ", weaponIndex="
         + this.weaponIndex
         + ", weaponName="
         + this.weaponName
         + ", gunData="
         + this.gunData
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.vehicle.hashCode();
      result = result * 31 + this.controller.hashCode();
      result = result * 31 + Integer.hashCode(this.seatIndex);
      result = result * 31 + Integer.hashCode(this.weaponIndex);
      result = result * 31 + this.weaponName.hashCode();
      return result * 31 + this.gunData.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleWeaponSelection var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.vehicle, var2.vehicle)) {
         return false;
      } else if (!Intrinsics.areEqual(this.controller, var2.controller)) {
         return false;
      } else if (this.seatIndex != var2.seatIndex) {
         return false;
      } else if (this.weaponIndex != var2.weaponIndex) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.weaponName, var2.weaponName) ? false : Intrinsics.areEqual(this.gunData, var2.gunData);
      }
   }
}
