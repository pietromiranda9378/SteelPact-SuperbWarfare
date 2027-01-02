package com.atsuishio.superbwarfare.api.vehicle.weapon;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.internal.OrderedProviderRegistry;
import com.atsuishio.superbwarfare.api.projectile.ProjectileCombatDescriptor;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import com.atsuishio.superbwarfare.data.CustomData;
import com.atsuishio.superbwarfare.data.gun.FireMode;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltFamily;
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltProfile;
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map.Entry;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleWeaponScheduleProviders {
   @NotNull
   public static final VehicleWeaponScheduleProviders INSTANCE = new VehicleWeaponScheduleProviders();
   private static final int LEGACY_DEFAULT_RPM = 240;
   private static final int ATGM_DEFAULT_RPM = 40;
   private static final int AUTOMATIC_RELEASE_GRACE_TICKS = 4;
   @NotNull
   private static final ResourceLocation nativeProviderId = Mod.Companion.loc("native_weapon_cadence");
   @NotNull
   private static final VehicleWeaponScheduleProvider nativeProvider = new VehicleWeaponScheduleProvider() {
      @Override
      public VehicleWeaponScheduleProfile resolve(VehicleWeaponSelection selection) {
         Intrinsics.checkNotNullParameter(selection, "selection");
         boolean atgm = VehicleWeaponScheduleProviders.INSTANCE.isAtgm(selection);
         Object repeatWhileHeld = selection.getGunData().get(GunProp.RPM);
         int it = ((Number)repeatWhileHeld).intValue();
         int $i$a$_takeIf_VehicleWeaponScheduleProviders$nativeProvider$1$resolve$eventRpm$1 = 0;
         int eventRpm = (Integer)(it > 0 ? repeatWhileHeld : null) != null ? (Integer)(it > 0 ? repeatWhileHeld : null) : (atgm ? 40 : 240);
         int projectiles = RangesKt.coerceAtLeast(selection.getGunData().get(GunProp.PROJECTILE_AMOUNT).intValue(), 1);
         boolean repeatWhileHeldx = GunData.selectedFireModeInfo$default(selection.getGunData(), null, 1, null).mode != FireMode.SEMI;
         return new VehicleWeaponScheduleProfile(
            VehicleWeaponScheduleProviders.nativeProviderId,
            VehicleWeaponScheduleProviders.INSTANCE.bulletRpm(eventRpm, projectiles),
            eventRpm,
            projectiles,
            projectiles,
            null,
            repeatWhileHeldx,
            atgm,
            repeatWhileHeldx ? 4 : 0,
            0,
            0.0F,
            0.0F,
            0.0F,
            false,
            0,
            0,
            65056,
            null
         );
      }

      @Override
      public void onAcceptedShot(
         VehicleWeaponSelection selection, ShotResult result, VehicleWeaponScheduleSnapshot snapshot, boolean scheduledSoundDue, float scheduledSoundPitch
      ) {
         VehicleWeaponScheduleProvider.DefaultImpls.onAcceptedShot(this, selection, result, snapshot, scheduledSoundDue, scheduledSoundPitch);
      }
   };
   @NotNull
   private static final OrderedProviderRegistry<ResourceLocation, VehicleWeaponScheduleProvider> providers = new OrderedProviderRegistry<>();
   public static final int GROUND_ATGM_MAX_RPM = 60;
   public static final int LARGE_UNGUIDED_ROCKET_MAX_RPM = 360;
   @NotNull
   private static final Regex LARGE_UNGUIDED_ROCKET_PATTERN = new Regex(
      "(^|[^a-z0-9])(tiny_tim|s24[a-z0-9]*|s25[a-z0-9]*|s13[a-z0-9]*|b13[a-z0-9]*|zuni|lau10|hvar|rp3|s1of|rs132|rs82|m8|matra_t10|hpsrak|srak|psrak)([^a-z0-9]|$)"
   );

   private VehicleWeaponScheduleProviders() {
   }

   @JvmStatic
   public static final void register(@NotNull ResourceLocation id, @NotNull VehicleWeaponScheduleProvider provider) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(provider, "provider");
      providers.register(id, provider);
   }

   @JvmStatic
   public static final boolean unregister(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return providers.unregister(id);
   }

   @Nullable
   public final ResolvedVehicleWeaponSchedule resolve$superbwarfare(@NotNull VehicleEntity vehicle, @NotNull LivingEntity controller) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(controller, "controller");
      return this.resolve$superbwarfare(vehicle, controller, vehicle.getSelectedWeapon(vehicle.getSeatIndex((Entity)controller)));
   }

   @Nullable
   public final ResolvedVehicleWeaponSchedule resolve$superbwarfare(@NotNull VehicleEntity vehicle, @NotNull LivingEntity controller, int weaponIndex) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(controller, "controller");
      int seatIndex = vehicle.getSeatIndex((Entity)controller);
      if (seatIndex < 0) {
         return null;
      } else if (weaponIndex < 0) {
         return null;
      } else {
         String var10000 = vehicle.getGunName(seatIndex, weaponIndex);
         if (var10000 == null) {
            return null;
         } else {
            String weaponName = var10000;
            GunData var14 = vehicle.getGunData(seatIndex, weaponIndex);
            if (var14 == null) {
               return null;
            } else {
               GunData gunData = var14;
               VehicleWeaponSelection selection = new VehicleWeaponSelection(vehicle, controller, seatIndex, weaponIndex, weaponName, gunData);

               for (Entry var9 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)providers.snapshot().entrySet()) {
                  ResourceLocation providerId = (ResourceLocation)var9.getKey();
                  VehicleWeaponScheduleProvider provider = (VehicleWeaponScheduleProvider)var9.getValue();

                  try {
                     VehicleWeaponScheduleProfile var15 = provider.resolve(selection);
                     if (var15 != null) {
                        VehicleWeaponScheduleProfile profile = var15;
                        return new ResolvedVehicleWeaponSchedule(providerId, provider, selection, this.applyCadencePolicy(selection, profile));
                     }
                  } catch (RuntimeException var13) {
                     Mod.LOGGER
                        .warn(
                           "Vehicle weapon schedule provider {} failed for entity {} seat {} weapon {}",
                           providerId,
                           vehicle.getId(),
                           seatIndex,
                           weaponIndex,
                           var13
                        );
                  }
               }

               return new ResolvedVehicleWeaponSchedule(
                  nativeProviderId, nativeProvider, selection, this.applyCadencePolicy(selection, nativeProvider.resolve(selection))
               );
            }
         }
      }
   }

   @JvmStatic
   public static final boolean hasSchedule(@NotNull VehicleEntity vehicle, @NotNull LivingEntity controller) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(controller, "controller");
      int seatIndex = vehicle.getSeatIndex((Entity)controller);
      int weaponIndex = vehicle.getSelectedWeapon(seatIndex);
      return seatIndex >= 0 && weaponIndex >= 0
         ? vehicle.getGunName(seatIndex, weaponIndex) != null && vehicle.getGunData(seatIndex, weaponIndex) != null
         : false;
   }

   private final int bulletRpm(int eventRpm, int projectiles) {
      return (int)RangesKt.coerceAtMost((long)eventRpm * projectiles, 2147483647L);
   }

   private final boolean isAtgm(VehicleWeaponSelection selection) {
      return VehicleWeaponGuidance.isAtgm(selection.getGunData());
   }

   private final VehicleWeaponScheduleProfile applyCadencePolicy(VehicleWeaponSelection selection, VehicleWeaponScheduleProfile profile) {
      Object var24 = null;
      ProjectileBeltProfile belt = selection.getGunData().get(GunProp.PROJECTILE_BELT);
      ProjectileInfo projectile = selection.getGunData().get(GunProp.PROJECTILE);
      ResourceLocation var10000 = projectile.getProfile();
      if (var10000 == null) {
         ProjectileInfo var23 = CustomData.LAUNCHABLE_ENTITY.get(StringsKt.trim(projectile.getItemId()).toString());
         var10000 = var23 != null ? var23.getProfile() : null;
      }

      ResourceLocation profileId;
      ResourceLocation var29;
      ProjectileBeltFamily var10002;
      label50: {
         profileId = var10000;
         // allocated below
         var10002 = belt != null ? belt.getFamily() : null;
         ResolvedProjectileProfile var10003 = ProjectileProfiles.resolve(profileId);
         if (var10003 != null) {
            ProjectileCombatDescriptor var28 = var10003.getCombat();
            if (var28 != null) {
               var29 = var28.getRoundId();
               break label50;
            }
         }

         var29 = null;
      }

      var24 = new VehicleWeaponCadenceInput(var10002, var29);
      VehicleWeaponScheduleProfile cadence = VehicleWeaponCadencePolicies.apply(((VehicleWeaponCadenceInput)var24), profile);
      int adjusted = cadence.getMaxCatchUpEvents();
      Integer var25 = VehicleFixedGunBanks.INSTANCE.eventCapacity$superbwarfare(cadence.getEventRpm());
      int var10 = var25 != null ? var25 : 2;
      int rocketRpm = Math.max(adjusted, var10);
      VehicleWeaponHeatPolicy var20 = cadence.getHeatPolicy();
      int $i$a$_takeIf_VehicleWeaponScheduleProviders$applyCadencePolicy$resolved$1 = 0;
      VehicleWeaponHeatPolicy var16 = selection.getGunData().get(GunProp.OVERHEAT_ENABLED) ? var20 : null;
      VehicleWeaponScheduleProfile resolved = VehicleWeaponScheduleProfile.copy$default(
         cadence, null, 0, 0, 0, 0, var16, false, false, 0, rocketRpm, 0.0F, 0.0F, 0.0F, false, 0, 0, 64991, null
      );
      String projId = projectile.getItemId() != null ? projectile.getItemId() : "";
      if (!this.isAtgm(selection)) {
         VehicleWeaponScheduleProfile adjustedx;
         if (!projId.contains("cannon_shell") && !projId.endsWith(":projectile")) {
            int var10001 = resolved.getEventRpm();
            String[] var18 = new String[]{
               selection.getWeaponName(), selection.getGunData().getDefault().getName(), profileId != null ? profileId.toString() : null, projectile.getItemId()
            };
            rocketRpm = this.rocketEventRpm$superbwarfare(var10001, var18);
            if (rocketRpm != resolved.getEventRpm()) {
               var10 = this.bulletRpm(rocketRpm, resolved.getProjectilesPerEvent());
               byte var22 = 1;
               Integer var26 = VehicleFixedGunBanks.INSTANCE.eventCapacity$superbwarfare(rocketRpm);
               int var13 = var26 != null ? var26 : 1;
               int it = Math.max(var22, var13);
               adjustedx = VehicleWeaponScheduleProfile.copy$default(
                  resolved, null, var10, rocketRpm, 0, 0, null, false, false, 0, it, 0.0F, 0.0F, 0.0F, false, 0, 0, 65017, null
               );
            } else {
               adjustedx = resolved;
            }
         } else {
            adjustedx = resolved;
         }

         return this.consolidate(selection, adjustedx, projectile.getItemId());
      } else {
         rocketRpm = this.atgmEventRpm$superbwarfare(resolved.getEventRpm(), this.airborne(selection.getVehicle()));
         adjusted = this.bulletRpm(rocketRpm, resolved.getProjectilesPerEvent());
         return VehicleWeaponScheduleProfile.copy$default(
            resolved, null, adjusted, rocketRpm, 0, 0, null, false, true, 0, 1, 0.0F, 0.0F, 0.0F, false, 0, 0, 64889, null
         );
      }
   }

   public final boolean isLargeUnguidedRocket$superbwarfare(@NotNull String... identifiers) {
      Intrinsics.checkNotNullParameter(identifiers, "identifiers");
      String joined = CollectionsKt.joinToString(ArraysKt.filterNotNull(identifiers), " ", "", "", -1, "...", VehicleWeaponScheduleProviders::isLargeUnguidedRocket$lambda$1);
      if (StringsKt.isBlank(joined)) {
         return false;
      } else {
         return !StringsKt.contains(joined, "laser", false)
               && !StringsKt.contains(joined, "apkws", false)
               && !StringsKt.contains(joined, "himars", false)
               && !StringsKt.contains(joined, "scud", false)
            ? LARGE_UNGUIDED_ROCKET_PATTERN.containsMatchIn(joined)
            : false;
      }
   }

   public final int rocketEventRpm$superbwarfare(int authoredRpm, @NotNull String... identifiers) {
      Intrinsics.checkNotNullParameter(identifiers, "identifiers");
      return authoredRpm > 400 && this.isLargeUnguidedRocket$superbwarfare(Arrays.copyOf(identifiers, identifiers.length))
         ? Math.min(authoredRpm, 360)
         : authoredRpm;
   }

   public final int atgmEventRpm$superbwarfare(int authoredRpm, boolean airborne) {
      return airborne ? authoredRpm : Math.min(60, authoredRpm);
   }

   private final boolean airborne(VehicleEntity vehicle) {
      VehicleType[] var2 = new VehicleType[]{VehicleType.AIRPLANE, VehicleType.HELICOPTER};
      return CollectionsKt.contains(SetsKt.setOf(var2), vehicle.getVehicleType());
   }

   private final VehicleWeaponScheduleProfile consolidate(VehicleWeaponSelection selection, VehicleWeaponScheduleProfile profile, String projectileItemId) {
      int weight = AircraftRoundConsolidation.scheduleWeight(
         AircraftRoundConsolidation.isAircraft(selection.getVehicle()),
         profile.getEventRpm(),
         profile.getRepeatWhileHeld() && GunData.selectedFireModeInfo$default(selection.getGunData(), null, 1, null).mode != FireMode.BURST,
         AircraftRoundConsolidation.isGunRound(projectileItemId)
      );
      return profile.consolidated(weight);
   }

   private static final CharSequence isLargeUnguidedRocket$lambda$1(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      CharSequence var1 = it;
      Regex var2 = new Regex("([a-z0-9])([A-Z])");
      String var3 = "$1_$2";
      String var10000 = var2.replace(var1, var3).toLowerCase(Locale.ROOT);
      Intrinsics.checkNotNullExpressionValue(var10000, "toLowerCase(...)");
      return var10000;
   }
}
