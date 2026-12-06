package com.atsuishio.superbwarfare.api.vehicle.weapon;

import com.atsuishio.superbwarfare.api.internal.OrderedProviderRegistry;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public final class VehicleWeaponCadencePolicies {
   @NotNull
   public static final VehicleWeaponCadencePolicies INSTANCE = new VehicleWeaponCadencePolicies();
   @NotNull
   private static final OrderedProviderRegistry<ResourceLocation, VehicleWeaponCadencePolicy> policies = new OrderedProviderRegistry<>();

   private VehicleWeaponCadencePolicies() {
   }

   @JvmStatic
   public static final void register(@NotNull ResourceLocation id, @NotNull VehicleWeaponCadencePolicy policy) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(policy, "policy");
      policies.register(id, policy);
   }

   @JvmStatic
   public static final boolean unregister(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return policies.unregister(id);
   }

   @JvmStatic
   @NotNull
   public static final VehicleWeaponScheduleProfile apply(@NotNull VehicleWeaponCadenceInput input, @NotNull VehicleWeaponScheduleProfile profile) {
      Intrinsics.checkNotNullParameter(input, "input");
      Intrinsics.checkNotNullParameter(profile, "profile");

      for (VehicleWeaponCadencePolicy policy : policies.snapshot().values()) {
         Integer var10000 = policy.eventRpm(input);
         if (var10000 != null) {
            int rate = var10000;
            if (rate <= 0) {
               int $i$a$_require_VehicleWeaponCadencePolicies$apply$1 = 0;
               String var7 = "Cadence policy must provide a positive event rate";
               throw new IllegalArgumentException(var7.toString());
            }

            int var5 = (int)RangesKt.coerceAtMost((long)rate * profile.getProjectilesPerEvent(), 2147483647L);
            return VehicleWeaponScheduleProfile.copy$default(
               profile, null, var5, rate, 0, 0, null, false, false, 0, 0, 0.0F, 0.0F, 0.0F, false, 0, 0, 65529, null
            );
         }
      }

      return profile;
   }
}
