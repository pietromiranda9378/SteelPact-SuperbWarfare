package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.entity.projectile.AerialBombEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.UUID;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftBombLauncher {
   @NotNull
   public static final AircraftBombLauncher INSTANCE = new AircraftBombLauncher();

   private AircraftBombLauncher() {
   }

   @JvmStatic
   @JvmOverloads
   public static final boolean launch(
      @NotNull VehicleEntity vehicle,
      @NotNull ServerPlayer player,
      @NotNull Vec3 mount,
      @NotNull JsonObject store,
      @Nullable String channel,
      @Nullable Vec3 launchOffset
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      Level retarder = vehicle.level();
      ServerLevel var10000 = retarder instanceof ServerLevel ? (ServerLevel)retarder : null;
      if ((retarder instanceof ServerLevel ? (ServerLevel)retarder : null) == null) {
         return false;
      } else {
         ServerLevel level = var10000;
         if (player.level() == level && vehicle.isAlive()) {
            JsonObject var45 = store.getAsJsonObject("Bomb");
            if (var45 == null) {
               return false;
            } else {
               JsonObject config = var45;

               AircraftBombRetarder.Configuration tv;
               try {
                  tv = AircraftBombRetarder.Companion.resolveFromBomb(store, config);
               } catch (RuntimeException var24) {
                  return false;
               }

               JsonElement var46 = config.get("Mode");
               boolean tvx = Intrinsics.areEqual(var46 != null ? var46.getAsString() : null, "TV");
               Entity var47;
               if (tvx
                  && channel != null
                  && AircraftMissileLauncher.update$default(AircraftMissileLauncher.INSTANCE, vehicle, player, channel, store, null, 16, null) == 2) {
                  CompoundTag lock = AircraftMissileLauncher.INSTANCE.state(vehicle, channel);
                  if (lock.hasUUID("TargetUUID")) {
                     Entity var48 = level.getEntity(lock.getUUID("TargetUUID"));
                     if (var48 != null) {
                        Entity entity = var48;
                        int $i$a$_takeIf_AircraftBombLauncher$launch$target$1 = 0;
                        var47 = entity.isAlive() && !entity.isRemoved() ? entity : null;
                     } else {
                        var47 = null;
                     }
                  } else {
                     var47 = null;
                  }
               } else {
                  var47 = null;
               }

               Entity target = var47;
               JsonObject var49 = config.getAsJsonObject("Cluster");
               if (var49 != null) {
                  JsonObject cluster = var49;
                  int $i$a$_let_AircraftBombLauncher$launch$1 = 0;
                  JsonElement var50 = cluster.get("Mode");
                  String var31 = var50 != null ? var50.getAsString() : null;
                  String profileKey = Intrinsics.areEqual(var31, "HEAT")
                     ? "BombletProfile"
                     : (Intrinsics.areEqual(var31, "SENSOR_FUZED") ? "SensorProjectileProfile" : null);
                  if (profileKey != null) {
                     String var52 = null;
                     label247: {
                        JsonElement var51 = cluster.get(profileKey);
                        if (var51 != null) {
                           var52 = var51.getAsString();
                           if (var52 != null) {
                              break label247;
                           }
                        }

                        var52 = "";
                     }

                     ResourceLocation var53 = ResourceLocation.tryParse(var52);
                     if (var53 == null) {
                        return false;
                     }

                     ResourceLocation id = var53;
                     ResolvedProjectileProfile var54 = ProjectileProfiles.resolve(id);
                     if ((var54 != null ? var54.getCombat() : null) == null) {
                        return false;
                     }
                  }
               }

               JsonElement var55 = store.get("MassKg");
               if (var55 != null) {
                  double var27 = var55.getAsDouble();
                  AerialBombEntity var56 = var27 < 125.0
                     ? (AerialBombEntity)((EntityType)ModEntities.SC_50.get()).create((Level)level)
                     : (
                        var27 < 1000.0
                           ? (AerialBombEntity)((EntityType)ModEntities.SC_250.get()).create((Level)level)
                           : (AerialBombEntity)((EntityType)ModEntities.MK_82.get()).create((Level)level)
                     );
                  if (var56 == null) {
                     return false;
                  } else {
                     AerialBombEntity entity = var56;
                     Vec3 var57 = launchOffset;
                     if (launchOffset == null) {
                        var57 = AircraftArmamentRegistry.INSTANCE.vector(store.get("LaunchOffset"));
                        if (var57 == null) {
                           var57 = Vec3.ZERO;
                        }
                     }

                     Vec3 offset = var57;
                     Vec3 local = mount.add(offset);
                     Vec3 gps = AircraftBombTargeting.gpsTarget(vehicle);
                     Intrinsics.checkNotNull(local);
                     Vec3 origin = AircraftBombFlight.launchOrigin(vehicle, local);
                     Vec3 var58 = vehicle.getDeltaMovement();
                     Intrinsics.checkNotNullExpressionValue(var58, "getDeltaMovement(...)");
                     Vec3 motion = AircraftBombFlight.initialMotion(var58);
                     double accepted = origin.x;
                     if (!Double.isInfinite(accepted) && !Double.isNaN(accepted)) {
                        accepted = origin.y;
                        if (!Double.isInfinite(accepted) && !Double.isNaN(accepted)) {
                           accepted = origin.z;
                           if (!Double.isInfinite(accepted) && !Double.isNaN(accepted)) {
                              accepted = motion.x;
                              if (!Double.isInfinite(accepted) && !Double.isNaN(accepted)) {
                                 accepted = motion.y;
                                 if (!Double.isInfinite(accepted) && !Double.isNaN(accepted)) {
                                    accepted = motion.z;
                                    if (!Double.isInfinite(accepted) && !Double.isNaN(accepted)) {
                                       entity.setOwner((Entity)player);
                                       entity.setPos(origin.x, origin.y, origin.z);
                                       entity.setDeltaMovement(motion);
                                       entity.setLifeValue(tvx ? 1800 : 600);
                                       String var10001 = config.get("Mode").getAsString();
                                       Intrinsics.checkNotNullExpressionValue(var10001, "getAsString(...)");
                                       UUID var10002 = vehicle.getUUID();
                                       Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
                                       entity.configure(
                                          var10001,
                                          var10002,
                                          config.get("Gravity").getAsFloat(),
                                          tv != null ? 0.0 : config.get("DragMultiplier").getAsDouble(),
                                          config.get("TurnDegreesPerTick").getAsDouble(),
                                          config.get("BlastDamage").getAsFloat(),
                                          config.get("BlastRadius").getAsFloat(),
                                          gps,
                                          target != null ? target.getUUID() : null
                                       );
                                       if (Intrinsics.areEqual(config.get("Mode").getAsString(), "LASER")) {
                                          CompoundTag var59 = entity.getPersistentData();
                                          Intrinsics.checkNotNullExpressionValue(var59, "getPersistentData(...)");
                                          AircraftArmamentManager.assignLaserPoint(var59, vehicle);
                                       }

                                       AircraftBombFlight.Glide.Companion var60 = AircraftBombFlight.Glide.Companion;
                                       CompoundTag var67 = entity.getPersistentData();
                                       Intrinsics.checkNotNullExpressionValue(var67, "getPersistentData(...)");
                                       var60.store(var67, config);
                                       if (tv != null) {
                                          int $i$a$_let_AircraftBombLauncher$launch$2 = 0;
                                          entity.configureRetarder(tv);
                                       }

                                       Entity var61 = (Entity)entity;
                                       JsonElement var68 = config.get("TntEquivalentKg");
                                       TntEquivalents.set(var61, var68 != null ? var68.getAsDouble() : 0.0);
                                       JsonObject var62 = config.getAsJsonObject("Cluster");
                                       if (var62 != null) {
                                          JsonObject it = var62;
                                          int $i$a$_let_AircraftBombLauncher$launch$3 = 0;
                                          AircraftClusterBomb.configure(entity, it);
                                       }

                                       JsonObject var63 = config.getAsJsonObject("Penetrator");
                                       if (var63 != null) {
                                          JsonObject it = var63;
                                          int $i$a$_let_AircraftBombLauncher$launch$4 = 0;
                                          AircraftBombPenetrator.INSTANCE.configure(entity, it);
                                       }

                                       JsonElement var64 = store.get("ProjectileProfile");
                                       if (var64 != null) {
                                          String var65 = var64.getAsString();
                                          if (var65 != null) {
                                             String it = var65;
                                             int $i$a$_let_AircraftBombLauncher$launch$5 = 0;
                                             ProjectileProfiles.assign((Entity)entity, new ResourceLocation(it));
                                          }
                                       }

                                       if (tvx) {
                                          AircraftTvGuidance var66 = AircraftTvGuidance.INSTANCE;
                                          Entity var69 = (Entity)entity;
                                          AircraftDesignationData var10005 = AircraftDesignationData.Companion.get(level);
                                          UUID var10006 = vehicle.getUUID();
                                          Intrinsics.checkNotNullExpressionValue(var10006, "getUUID(...)");
                                          AircraftDesignationData.Point var70 = var10005.get(var10006);
                                          var66.attach(var69, vehicle, player, target, var70 != null ? var70.live(level) : null);
                                       }

                                       boolean acceptedx = level.addFreshEntity((Entity)entity);
                                       if (acceptedx && tvx) {
                                          AircraftTvGuidance.INSTANCE.openView((Entity)entity, vehicle, player);
                                       }

                                       if (acceptedx && Intrinsics.areEqual(config.get("Mode").getAsString(), "GPS")) {
                                          AircraftBombTargeting.consumeGpsTarget(vehicle, gps);
                                       }

                                       if (acceptedx) {
                                          AircraftMunitionDebug.log(
                                             (Entity)entity, "bomb release mode=" + config.get("Mode").getAsString() + " massKg=" + var27
                                          );
                                       }

                                       return acceptedx;
                                    }
                                 }
                              }
                           }
                        }
                     }

                     return false;
                  }
               } else {
                  return false;
               }
            }
         } else {
            return false;
         }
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
      @NotNull VehicleEntity vehicle, @NotNull ServerPlayer player, @NotNull Vec3 mount, @NotNull JsonObject store, @Nullable String channel
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      return launch$default(vehicle, player, mount, store, channel, null, 32, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final boolean launch(@NotNull VehicleEntity vehicle, @NotNull ServerPlayer player, @NotNull Vec3 mount, @NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      return launch$default(vehicle, player, mount, store, null, null, 48, null);
   }
}
