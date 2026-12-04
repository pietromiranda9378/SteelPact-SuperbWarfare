package com.atsuishio.superbwarfare.api.vehicle.weapon;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ResolvedVehicleWeaponSchedule {
   @NotNull
   private final ResourceLocation providerId;
   @NotNull
   private final VehicleWeaponScheduleProvider provider;
   @NotNull
   private final VehicleWeaponSelection selection;
   @NotNull
   private final VehicleWeaponScheduleProfile profile;

   public ResolvedVehicleWeaponSchedule(
      @NotNull ResourceLocation providerId,
      @NotNull VehicleWeaponScheduleProvider provider,
      @NotNull VehicleWeaponSelection selection,
      @NotNull VehicleWeaponScheduleProfile profile
   ) {
      super();
      Intrinsics.checkNotNullParameter(providerId, "providerId");
      Intrinsics.checkNotNullParameter(provider, "provider");
      Intrinsics.checkNotNullParameter(selection, "selection");
      Intrinsics.checkNotNullParameter(profile, "profile");
      this.providerId = providerId;
      this.provider = provider;
      this.selection = selection;
      this.profile = profile;
   }

   @NotNull
   public final ResourceLocation getProviderId() {
      return this.providerId;
   }

   @NotNull
   public final VehicleWeaponScheduleProvider getProvider() {
      return this.provider;
   }

   @NotNull
   public final VehicleWeaponSelection getSelection() {
      return this.selection;
   }

   @NotNull
   public final VehicleWeaponScheduleProfile getProfile() {
      return this.profile;
   }

   @NotNull
   public final ResourceLocation component1() {
      return this.providerId;
   }

   @NotNull
   public final VehicleWeaponScheduleProvider component2() {
      return this.provider;
   }

   @NotNull
   public final VehicleWeaponSelection component3() {
      return this.selection;
   }

   @NotNull
   public final VehicleWeaponScheduleProfile component4() {
      return this.profile;
   }

   @NotNull
   public final ResolvedVehicleWeaponSchedule copy(
      @NotNull ResourceLocation providerId,
      @NotNull VehicleWeaponScheduleProvider provider,
      @NotNull VehicleWeaponSelection selection,
      @NotNull VehicleWeaponScheduleProfile profile
   ) {
      Intrinsics.checkNotNullParameter(providerId, "providerId");
      Intrinsics.checkNotNullParameter(provider, "provider");
      Intrinsics.checkNotNullParameter(selection, "selection");
      Intrinsics.checkNotNullParameter(profile, "profile");
      return new ResolvedVehicleWeaponSchedule(providerId, provider, selection, profile);
   }

   // $VF: synthetic method
   public static ResolvedVehicleWeaponSchedule copy$default(
      ResolvedVehicleWeaponSchedule var0,
      ResourceLocation var1,
      VehicleWeaponScheduleProvider var2,
      VehicleWeaponSelection var3,
      VehicleWeaponScheduleProfile var4,
      int var5,
      Object var6
   ) {
      if ((var5 & 1) != 0) {
         var1 = var0.providerId;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.provider;
      }

      if ((var5 & 4) != 0) {
         var3 = var0.selection;
      }

      if ((var5 & 8) != 0) {
         var4 = var0.profile;
      }

      return var0.copy(var1, var2, var3, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "ResolvedVehicleWeaponSchedule(providerId="
         + this.providerId
         + ", provider="
         + this.provider
         + ", selection="
         + this.selection
         + ", profile="
         + this.profile
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.providerId.hashCode();
      result = result * 31 + this.provider.hashCode();
      result = result * 31 + this.selection.hashCode();
      return result * 31 + this.profile.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ResolvedVehicleWeaponSchedule var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.providerId, var2.providerId)) {
         return false;
      } else if (!Intrinsics.areEqual(this.provider, var2.provider)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.selection, var2.selection) ? false : Intrinsics.areEqual(this.profile, var2.profile);
      }
   }
}
