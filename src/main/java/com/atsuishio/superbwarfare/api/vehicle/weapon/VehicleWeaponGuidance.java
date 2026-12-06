package com.atsuishio.superbwarfare.api.vehicle.weapon;

import com.atsuishio.superbwarfare.api.projectile.ProjectileCombatDescriptor;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.data.CustomData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltResolution;
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltResolutionStatus;
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleWeaponGuidance {
   @NotNull
   public static final VehicleWeaponGuidance INSTANCE = new VehicleWeaponGuidance();
   @NotNull
   private static final ResourceLocation atgmMunitionType = new ResourceLocation("berts_vehicle_pack", "atgm");

   private VehicleWeaponGuidance() {
   }

   @JvmStatic
   public static final boolean isAtgm(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return atgmRoundId(data) != null;
   }

   @JvmStatic
   @Nullable
   public static final ResourceLocation atgmRoundId(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      ProjectileBeltResolution belt = data.resolveProjectileBelt();
      GunData var10000;
      switch (belt.getStatus()) {
         case NONE:
            var10000 = data;
            break;
         case READY:
            var10000 = belt.getProjectileData();
            if (var10000 == null) {
               return null;
            }
            break;
         case INVALID:
            return null;
         default:
            throw new NoWhenBranchMatchedException();
      }

      GunData effectiveData = var10000;
      ProjectileInfo projectile = effectiveData.get(GunProp.PROJECTILE);
      ResourceLocation var6 = projectile.getProfile();
      if (var6 == null) {
         ProjectileInfo var7 = CustomData.LAUNCHABLE_ENTITY.get(StringsKt.trim(projectile.getItemId()).toString());
         var6 = var7 != null ? var7.getProfile() : null;
         if (var6 == null) {
            return null;
         }
      }

      ResourceLocation profileId = var6;
      ResolvedProjectileProfile var8 = ProjectileProfiles.resolve(profileId);
      if (var8 != null) {
         ProjectileCombatDescriptor var9 = var8.getCombat();
         if (var9 != null) {
            ProjectileCombatDescriptor combat = var9;
            if (!Intrinsics.areEqual(combat.getMunitionType(), atgmMunitionType)) {
               return null;
            }

            return combat.getRoundId();
         }
      }

      return null;
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[ProjectileBeltResolutionStatus.values().length];

         try {
            var0[ProjectileBeltResolutionStatus.NONE.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[ProjectileBeltResolutionStatus.READY.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[ProjectileBeltResolutionStatus.INVALID.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
