package com.atsuishio.superbwarfare.api.projectile;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ProjectileTerrainInput {
   @Nullable
   private final ResourceLocation profileId;
   @Nullable
   private final ResourceLocation weaponId;
   private final boolean vehicleMountedOwner;

   public ProjectileTerrainInput(@Nullable ResourceLocation profileId, @Nullable ResourceLocation weaponId, boolean vehicleMountedOwner) {
      this.profileId = profileId;
      this.weaponId = weaponId;
      this.vehicleMountedOwner = vehicleMountedOwner;
   }

   @Nullable
   public final ResourceLocation getProfileId() {
      return this.profileId;
   }

   @Nullable
   public final ResourceLocation getWeaponId() {
      return this.weaponId;
   }

   public final boolean getVehicleMountedOwner() {
      return this.vehicleMountedOwner;
   }

   @Nullable
   public final ResourceLocation component1() {
      return this.profileId;
   }

   @Nullable
   public final ResourceLocation component2() {
      return this.weaponId;
   }

   public final boolean component3() {
      return this.vehicleMountedOwner;
   }

   @NotNull
   public final ProjectileTerrainInput copy(@Nullable ResourceLocation profileId, @Nullable ResourceLocation weaponId, boolean vehicleMountedOwner) {
      return new ProjectileTerrainInput(profileId, weaponId, vehicleMountedOwner);
   }

   // $VF: synthetic method
   public static ProjectileTerrainInput copy$default(
      ProjectileTerrainInput var0, ResourceLocation var1, ResourceLocation var2, boolean var3, int var4, Object var5
   ) {
      if ((var4 & 1) != 0) {
         var1 = var0.profileId;
      }

      if ((var4 & 2) != 0) {
         var2 = var0.weaponId;
      }

      if ((var4 & 4) != 0) {
         var3 = var0.vehicleMountedOwner;
      }

      return var0.copy(var1, var2, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "ProjectileTerrainInput(profileId=" + this.profileId + ", weaponId=" + this.weaponId + ", vehicleMountedOwner=" + this.vehicleMountedOwner + ")";
   }

   @Override
   public int hashCode() {
      int result = this.profileId == null ? 0 : this.profileId.hashCode();
      result = result * 31 + (this.weaponId == null ? 0 : this.weaponId.hashCode());
      return result * 31 + Boolean.hashCode(this.vehicleMountedOwner);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProjectileTerrainInput var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.profileId, var2.profileId)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.weaponId, var2.weaponId) ? false : this.vehicleMountedOwner == var2.vehicleMountedOwner;
      }
   }
}
