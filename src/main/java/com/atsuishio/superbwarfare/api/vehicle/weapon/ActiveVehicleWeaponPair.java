package com.atsuishio.superbwarfare.api.vehicle.weapon;

import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ActiveVehicleWeaponPair {
   @NotNull
   private final String primaryWeaponId;
   @Nullable
   private final String secondaryWeaponId;

   public ActiveVehicleWeaponPair(@NotNull String primaryWeaponId, @Nullable String secondaryWeaponId) {
      super();
      Intrinsics.checkNotNullParameter(primaryWeaponId, "primaryWeaponId");
      this.primaryWeaponId = primaryWeaponId;
      this.secondaryWeaponId = secondaryWeaponId;
   }

   @NotNull
   public final String getPrimaryWeaponId() {
      return this.primaryWeaponId;
   }

   @Nullable
   public final String getSecondaryWeaponId() {
      return this.secondaryWeaponId;
   }

   @NotNull
   public final String component1() {
      return this.primaryWeaponId;
   }

   @Nullable
   public final String component2() {
      return this.secondaryWeaponId;
   }

   @NotNull
   public final ActiveVehicleWeaponPair copy(@NotNull String primaryWeaponId, @Nullable String secondaryWeaponId) {
      Intrinsics.checkNotNullParameter(primaryWeaponId, "primaryWeaponId");
      return new ActiveVehicleWeaponPair(primaryWeaponId, secondaryWeaponId);
   }

   // $VF: synthetic method
   public static ActiveVehicleWeaponPair copy$default(ActiveVehicleWeaponPair var0, String var1, String var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.primaryWeaponId;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.secondaryWeaponId;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "ActiveVehicleWeaponPair(primaryWeaponId=" + this.primaryWeaponId + ", secondaryWeaponId=" + this.secondaryWeaponId + ")";
   }

   @Override
   public int hashCode() {
      int result = this.primaryWeaponId.hashCode();
      return result * 31 + (this.secondaryWeaponId == null ? 0 : this.secondaryWeaponId.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ActiveVehicleWeaponPair var2)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.primaryWeaponId, var2.primaryWeaponId) ? false : Intrinsics.areEqual(this.secondaryWeaponId, var2.secondaryWeaponId);
      }
   }
}
