package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.api.projectile.GuidedPhysicalRocketFlight;
import com.atsuishio.superbwarfare.api.projectile.GuidedPropulsionProfile;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.api.projectile.TvPhysicalRocketFlight;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponGuidanceContext;
import com.atsuishio.superbwarfare.data.CustomData;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.gun.PreparedProjectile;
import com.atsuishio.superbwarfare.item.gun.ProjectileFactory;
import com.atsuishio.superbwarfare.item.gun.ProjectileFactoryKt;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.UUID;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Vector3d;

public final class AircraftLaserLauncher {
   @NotNull
   public static final AircraftLaserLauncher INSTANCE = new AircraftLaserLauncher();

   private AircraftLaserLauncher() {
   }

   @JvmStatic
   @JvmOverloads
   public static final boolean launch(
      @NotNull VehicleEntity vehicle,
      @NotNull ServerPlayer player,
      @NotNull Vec3 localMount,
      @NotNull JsonObject store,
      @Nullable String channel,
      @Nullable Vec3 launchOffset
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(localMount, "localMount");
      Intrinsics.checkNotNullParameter(store, "store");
      if (!vehicle.level().isClientSide && player.level() == vehicle.level() && vehicle.isAlive()) {
         JsonElement var10000 = store.get("LaunchGunProfile");
         if (var10000 != null) {
            String var45 = var10000.getAsString();
            if (var45 != null) {
               String launchId = var45;
               DefaultGunData var46 = CustomData.GUN_DATA.get(launchId);
               if (var46 == null) {
                  return false;
               }

               DefaultGunData rawGun = var46;
               var10000 = store.get("ProjectileProfile");
               if (var10000 != null) {
                  String var48 = var10000.getAsString();
                  if (var48 != null) {
                     String p0 = var48;
                     int $i$a$_let_AircraftLaserLauncher$launch$profileId$1 = 0;
                     ResourceLocation var49 = ResourceLocation.tryParse(p0);
                     if (var49 != null) {
                        Vec3 var52 = null;
                        ResourceLocation profileId = var49;
                        if (ProjectileProfiles.hasConflictingPhysicalPropulsion(profileId)) {
                           return false;
                        }

                        ResolvedProjectileProfile var50 = ProjectileProfiles.resolve(profileId);
                        if (var50 == null) {
                           return false;
                        }

                        ResolvedProjectileProfile resolved = var50;

                        TvPhysicalRocketFlight.Configuration physical;
                        try {
                           physical = TvPhysicalRocketFlight.Companion.fromProfile(resolved);
                        } catch (IllegalArgumentException var29) {
                           return false;
                        }

                        TvPhysicalRocketFlight.Configuration physicalTv = physical;

                        GuidedPhysicalRocketFlight.Configuration data;
                        try {
                           data = physicalTv == null ? GuidedPhysicalRocketFlight.Companion.fromProfile(resolved) : null;
                        } catch (IllegalArgumentException var28) {
                           return false;
                        }

                        if (data == null && physical == null) {
                           GuidedPropulsionProfile var51 = resolved.getGuidedPropulsion();
                           if (var51 != null ? !var51.isValid() : true) {
                              return false;
                           }
                        }

                        GunData datax = GunData.Companion.from(new ItemStack((ItemLike)ModItems.VEHICLE_GUN.get()), () -> AircraftLaserLauncher.launch$lambda$0(rawGun));
                        if (!Intrinsics.areEqual(ProjectileFactoryKt.resolvedProfileId(datax.get(GunProp.PROJECTILE)), profileId)) {
                           return false;
                        }

                        label261: {
                           if (launchOffset != null) {
                              int $i$a$_takeIf_AircraftLaserLauncher$launch$offset$1 = 0;
                              var52 = launchOffset.length() <= 8.0 ? launchOffset : null;
                              if (var52 != null) {
                                 break label261;
                              }
                           }

                           if (store.has("LaunchOffset")) {
                              Vec3 var53 = AircraftArmamentRegistry.INSTANCE.vector(store.get("LaunchOffset"));
                              if (var53 == null) {
                                 return false;
                              }

                              Vec3 var34 = var53;
                              int $i$a$_takeIf_AircraftLaserLauncher$launch$offset$2 = 0;
                              var52 = var34.length() <= 8.0 ? var34 : null;
                              if (var52 == null) {
                                 return false;
                              }
                           } else {
                              var52 = Vec3.ZERO;
                           }
                        }

                        Vec3 offset = var52;
                        Vec3 launchMount = localMount.add(offset);
                        Vec3 var54 = AircraftStoreLaunchDirection.INSTANCE.read(store);
                        if (var54 == null) {
                           return false;
                        }

                        Vec3 launchDirection = var54;
                        Matrix4d transform = vehicle.getVehicleTransform(1.0F);
                        Vector3d position = transform.transformPosition(new Vector3d(launchMount.x, launchMount.y, launchMount.z));
                        Vector3d direction = transform.transformDirection(new Vector3d(launchDirection.x, launchDirection.y, launchDirection.z)).normalize();
                        Vec3 origin = new Vec3(position.x, position.y, position.z);
                        Vec3 forward = new Vec3(direction.x, direction.y, direction.z);
                        double commandMode = origin.x;
                        if (!Double.isInfinite(commandMode) && !Double.isNaN(commandMode)) {
                           commandMode = origin.y;
                           if (!Double.isInfinite(commandMode) && !Double.isNaN(commandMode)) {
                              commandMode = origin.z;
                              if (!Double.isInfinite(commandMode) && !Double.isNaN(commandMode)) {
                                 commandMode = forward.x;
                                 if (!Double.isInfinite(commandMode) && !Double.isNaN(commandMode)) {
                                    commandMode = forward.y;
                                    if (!Double.isInfinite(commandMode) && !Double.isNaN(commandMode)) {
                                       commandMode = forward.z;
                                       if (!Double.isInfinite(commandMode) && !Double.isNaN(commandMode)) {
                                          String var57 = null;
                                          label210: {
                                             JsonObject var55 = store.getAsJsonObject("CommandGuidance");
                                             if (var55 != null) {
                                                var10000 = var55.get("Mode");
                                                if (var10000 != null) {
                                                   var57 = var10000.getAsString();
                                                   break label210;
                                                }
                                             }

                                             var57 = null;
                                          }

                                          String commandModex = var57;
                                          if (physical != null && !Intrinsics.areEqual(commandModex, "TV")) {
                                             return false;
                                          }

                                          if (data != null && commandModex != null) {
                                             return false;
                                          }

                                          VehicleWeaponGuidanceContext var58;
                                          if (commandModex != null && !Intrinsics.areEqual(commandModex, "TV")) {
                                             String[] parameters = new String[]{"MCLOS", "SACLOS"};
                                             if (!SetsKt.setOf(parameters).contains(commandModex) || channel == null) {
                                                return false;
                                             }

                                             var58 = vehicle.captureVehicleWeaponGuidanceContext((LivingEntity)player, channel, datax);
                                             if (var58 == null) {
                                                return false;
                                             }
                                          } else {
                                             var58 = null;
                                          }

                                          VehicleWeaponGuidanceContext guidanceContext = var58;
                                          Entity var10002 = vehicle;
                                          Entity var10003 = (Entity)player;
                                          ServerLevel var10004 = player.serverLevel();
                                          Intrinsics.checkNotNullExpressionValue(var10004, "serverLevel(...)");
                                          ShootParameters parametersx = new ShootParameters(
                                             var10002,
                                             var10003,
                                             var10004,
                                             origin,
                                             forward,
                                             datax,
                                             0.0,
                                             false,
                                             null,
                                             null,
                                             false,
                                             null,
                                             null,
                                             null,
                                             guidanceContext,
                                             null,
                                             null,
                                             112640,
                                             null
                                          );
                                          PreparedProjectile var59 = ProjectileFactory.INSTANCE.prepare$superbwarfare(parametersx);
                                          if (var59 == null) {
                                             return false;
                                          }

                                          PreparedProjectile prepared = var59;
                                          Entity var27 = prepared.getEntity();
                                          WireGuideMissileEntity var60 = var27 instanceof WireGuideMissileEntity ? (WireGuideMissileEntity)var27 : null;
                                          if ((var27 instanceof WireGuideMissileEntity ? (WireGuideMissileEntity)var27 : null) == null) {
                                             return false;
                                          }

                                          WireGuideMissileEntity missile = var60;
                                          if (Intrinsics.areEqual(ProjectileProfiles.profileId((Entity)missile), profileId)
                                             && (
                                                prepared.getPhysicalLaser() != null
                                                   || prepared.getPhysicalTv() != null
                                                   || ProjectileProfiles.guidedPropulsion((Entity)missile) != null
                                             )) {
                                             if (Intrinsics.areEqual(commandModex, "TV")) {
                                                missile.getPersistentData().putString("BvpCommandMode", "TV");
                                                AircraftDesignationData.Companion var62 = AircraftDesignationData.Companion;
                                                ServerLevel var10001 = player.serverLevel();
                                                Intrinsics.checkNotNullExpressionValue(var10001, "serverLevel(...)");
                                                AircraftDesignationData var63 = var62.get(var10001);
                                                UUID var66 = vehicle.getUUID();
                                                Intrinsics.checkNotNullExpressionValue(var66, "getUUID(...)");
                                                AircraftDesignationData.Point var64 = var63.get(var66);
                                                Vec3 var65;
                                                if (var64 != null) {
                                                   var10001 = player.serverLevel();
                                                   Intrinsics.checkNotNullExpressionValue(var10001, "serverLevel(...)");
                                                   var65 = var64.live(var10001);
                                                } else {
                                                   var65 = null;
                                                }

                                                Vec3 designation = var65;
                                                AircraftTvGuidance.attach$default(
                                                   AircraftTvGuidance.INSTANCE, (Entity)missile, vehicle, player, null, designation, 8, null
                                                );
                                                if (!ProjectileFactory.INSTANCE.spawn$superbwarfare(prepared, parametersx)) {
                                                   return false;
                                                }

                                                vehicle.playShootSound3p((LivingEntity)player, datax, origin);
                                                AircraftTvGuidance.INSTANCE.openView((Entity)missile, vehicle, player);
                                                return true;
                                             }

                                             if (commandModex != null) {
                                                missile.getPersistentData().putString("BvpCommandMode", commandModex);
                                                Vector3d up = transform.transformDirection(new Vector3d(0.0, 1.0, 0.0)).normalize();
                                                missile.getPersistentData().putDouble("BvpCommandUpX", up.x);
                                                missile.getPersistentData().putDouble("BvpCommandUpY", up.y);
                                                missile.getPersistentData().putDouble("BvpCommandUpZ", up.z);
                                             } else {
                                                missile.getPersistentData().putUUID("BvpLaserAircraft", vehicle.getUUID());
                                                missile.getPersistentData().putString("BvpLaserDimension", vehicle.level().dimension().location().toString());
                                                CompoundTag var61 = missile.getPersistentData();
                                                Intrinsics.checkNotNullExpressionValue(var61, "getPersistentData(...)");
                                                AircraftArmamentManager.assignLaserPoint(var61, vehicle);
                                                AircraftArmamentManager.laserTarget((Entity)missile);
                                             }

                                             if (!ProjectileFactory.INSTANCE.spawn$superbwarfare(prepared, parametersx)) {
                                                return false;
                                             }

                                             vehicle.playShootSound3p((LivingEntity)player, datax, origin);
                                             return true;
                                          }

                                          return false;
                                       }
                                    }
                                 }
                              }
                           }
                        }

                        return false;
                     }
                  }
               }

               return false;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   // $VF: synthetic method
   public static boolean launch$default(VehicleEntity var0, ServerPlayer var1, Vec3 var2, JsonObject var3, String var4, Vec3 var5, int var6, Object var7) {
      if ((var6 & 16) != 0) {
         var4 = null;
      }

      if ((var6 & 32) != 0) {
         var5 = null;
      }

      return launch(var0, var1, var2, var3, var4, var5);
   }

   @JvmStatic
   @JvmOverloads
   public static final boolean launch(
      @NotNull VehicleEntity vehicle, @NotNull ServerPlayer player, @NotNull Vec3 localMount, @NotNull JsonObject store, @Nullable String channel
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(localMount, "localMount");
      Intrinsics.checkNotNullParameter(store, "store");
      return launch$default(vehicle, player, localMount, store, channel, null, 32, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final boolean launch(@NotNull VehicleEntity vehicle, @NotNull ServerPlayer player, @NotNull Vec3 localMount, @NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(localMount, "localMount");
      Intrinsics.checkNotNullParameter(store, "store");
      return launch$default(vehicle, player, localMount, store, null, null, 48, null);
   }

   private static final DefaultGunData launch$lambda$0(DefaultGunData $rawGun) {
      Intrinsics.checkNotNullParameter($rawGun, "$rawGun");
      return $rawGun;
   }
}
