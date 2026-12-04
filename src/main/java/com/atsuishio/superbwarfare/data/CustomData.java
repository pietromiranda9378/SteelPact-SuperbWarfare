package com.atsuishio.superbwarfare.data;

import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.vehicle.VehicleDataChecks;
import com.atsuishio.superbwarfare.data.drone_attachment.DroneAttachmentData;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo;
import com.atsuishio.superbwarfare.data.mob_guns.DefaultMobGunData;
import com.atsuishio.superbwarfare.data.mob_guns.MobGunData;
import com.atsuishio.superbwarfare.data.projectile.DefaultProjectileProfile;
import com.atsuishio.superbwarfare.data.projectile.ProjectileModelScale;
import com.atsuishio.superbwarfare.data.projectile.ProjectileModelScales;
import com.atsuishio.superbwarfare.data.projectile.ProjectilePresentation;
import com.atsuishio.superbwarfare.data.projectile.ProjectilePresentations;
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData;
import com.atsuishio.superbwarfare.data.vehicle.VehicleData;
import com.atsuishio.superbwarfare.data.vehicle.WeaponSystemMetadata;
import com.atsuishio.superbwarfare.resource.gun.DefaultGunResource;
import com.atsuishio.superbwarfare.resource.gun.GunResource;
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource;
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource;
import java.util.Map;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public final class CustomData {
   @NotNull
   public static final CustomData INSTANCE = new CustomData();
   @JvmField
   @NotNull
   public static final DataMap<ProjectileInfo> LAUNCHABLE_ENTITY = DataLoader.createData$default(
      DataLoader.INSTANCE, "sbw/launchable", ProjectileInfo.class, false, false, null, 28, null
   );
   @JvmField
   @NotNull
   public static final DataMap<DefaultProjectileProfile> PROJECTILE_PROFILE = DataLoader.INSTANCE
      .createData("sbw/projectile_profiles", DefaultProjectileProfile.class, true, true, CustomData::PROJECTILE_PROFILE$lambda$0);
   @JvmField
   @NotNull
   public static final DataMap<ProjectileModelScale> PROJECTILE_MODEL_SCALE = DataLoader.INSTANCE
      .createData("sbw/projectile_model_scale", ProjectileModelScale.class, true, true, CustomData::PROJECTILE_MODEL_SCALE$lambda$1);
   @JvmField
   @NotNull
   public static final DataMap<ProjectilePresentation> PROJECTILE_PRESENTATION = DataLoader.INSTANCE
      .createData("sbw/projectile_presentation", ProjectilePresentation.class, true, true, CustomData::PROJECTILE_PRESENTATION$lambda$2);
   @JvmField
   @NotNull
   public static final DataMap<DefaultVehicleData> VEHICLE_DATA = DataLoader.INSTANCE
      .createData("sbw/vehicles", DefaultVehicleData.class, true, true, CustomData::VEHICLE_DATA$lambda$3);
   @JvmField
   @NotNull
   public static final DataMap<WeaponSystemMetadata> WEAPON_SYSTEM_METADATA = DataLoader.createData$default(
      DataLoader.INSTANCE, "sbw/weapon_system_metadata", WeaponSystemMetadata.class, true, true, null, 16, null
   );
   @JvmField
   @NotNull
   public static final DataMap<DefaultGunData> GUN_DATA = DataLoader.INSTANCE
      .createData("sbw/guns", DefaultGunData.class, true, true, CustomData::GUN_DATA$lambda$4);
   @JvmField
   @NotNull
   public static final DataMap<DroneAttachmentData> DRONE_ATTACHMENT = DataLoader.createData$default(
      DataLoader.INSTANCE, "sbw/drone_attachments", DroneAttachmentData.class, false, false, null, 28, null
   );
   @JvmField
   @NotNull
   public static final DataMap<DefaultMobGunData> MOB_GUNS = DataLoader.createData$default(
      DataLoader.INSTANCE, "sbw/mob_guns", DefaultMobGunData.class, false, false, _a0 -> CustomData.MOB_GUNS$lambda$5((Map)_a0), 12, null
   );
   @JvmField
   @NotNull
   public static final DataMap<DefaultGunResource> GUN_RESOURCE = DataLoader.createResource$default(
      DataLoader.INSTANCE, "sbw/guns", DefaultGunResource.class, false, _a0 -> CustomData.GUN_RESOURCE$lambda$6((Map)_a0), 4, null
   );
   @JvmField
   @NotNull
   public static final DataMap<DefaultVehicleResource> VEHICLE_RESOURCE = DataLoader.createResource$default(
      DataLoader.INSTANCE, "sbw/vehicles", DefaultVehicleResource.class, false, _a0 -> CustomData.VEHICLE_RESOURCE$lambda$7((Map)_a0), 4, null
   );

   private CustomData() {
   }

   public final void load() {
   }

   private static final void PROJECTILE_PROFILE$lambda$0(Map var0) {
      Intrinsics.checkNotNullParameter(var0, "<unused var>");
      ProjectileProfiles.invalidateCache();
   }

   private static final void PROJECTILE_MODEL_SCALE$lambda$1(Map map) {
      Intrinsics.checkNotNullParameter(map, "map");
      ProjectileModelScales.reload(map);
   }

   private static final void PROJECTILE_PRESENTATION$lambda$2(Map map) {
      Intrinsics.checkNotNullParameter(map, "map");
      ProjectilePresentations.reload(map);
   }

   private static final void VEHICLE_DATA$lambda$3(Map map) {
      Intrinsics.checkNotNullParameter(map, "map");
      VehicleData.invalidateAll();
      VehicleDataChecks.run(map);
   }

   private static final void GUN_DATA$lambda$4(Map var0) {
      Intrinsics.checkNotNullParameter(var0, "<unused var>");
      GunData.Companion.invalidateCache();
   }

   private static final void MOB_GUNS$lambda$5(Map var0) {
      Intrinsics.checkNotNullParameter(var0, "<unused var>");
      MobGunData.dataCache.invalidateAll();
   }

   private static final void GUN_RESOURCE$lambda$6(Map var0) {
      Intrinsics.checkNotNullParameter(var0, "<unused var>");
      GunResource.RESOURCE_CACHE.invalidateAll();
   }

   private static final void VEHICLE_RESOURCE$lambda$7(Map var0) {
      Intrinsics.checkNotNullParameter(var0, "<unused var>");
      VehicleResource.RESOURCE_CACHE.invalidateAll();
   }
}
