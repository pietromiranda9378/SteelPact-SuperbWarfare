package com.atsuishio.superbwarfare.item.gun;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.projectile.ActiveProjectileReduction;
import com.atsuishio.superbwarfare.api.projectile.FarProjectileAccess;
import com.atsuishio.superbwarfare.api.projectile.GuidedPhysicalRocketFlight;
import com.atsuishio.superbwarfare.api.projectile.GuidedPropulsionProfile;
import com.atsuishio.superbwarfare.api.projectile.PairedGunImpact;
import com.atsuishio.superbwarfare.api.projectile.PhysicalRocketFlight;
import com.atsuishio.superbwarfare.api.projectile.PresentedProjectile;
import com.atsuishio.superbwarfare.api.projectile.ProjectileCalibers;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ProjectileReductionEligibility;
import com.atsuishio.superbwarfare.api.projectile.ProjectileVisualContinuation;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.api.projectile.RocketMotorFlight;
import com.atsuishio.superbwarfare.api.projectile.TvPhysicalRocketFlight;
import com.atsuishio.superbwarfare.api.vehicle.weapon.AircraftRoundConsolidation;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponDamagePolicy;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponGuidanceContext;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponShotDiagnostics;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalProjectileMotion;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.VehicleShotPredictionService;
import com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals;
import com.atsuishio.superbwarfare.data.CustomData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo;
import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.data.launchable.LaunchableEntityTool;
import com.atsuishio.superbwarfare.data.launchable.ShootData;
import com.atsuishio.superbwarfare.data.projectile.ProjectilePresentations;
import com.atsuishio.superbwarfare.entity.projectile.CannonShellEntity;
import com.atsuishio.superbwarfare.entity.projectile.CustomDamageProjectile;
import com.atsuishio.superbwarfare.entity.projectile.CustomGravityEntity;
import com.atsuishio.superbwarfare.entity.projectile.ExplosiveProjectile;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity;
import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile;
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity;
import com.atsuishio.superbwarfare.entity.projectile.SmallRocketEntity;
import com.atsuishio.superbwarfare.entity.projectile.SwarmDroneEntity;
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.item.gun.vehicle.VehicleGun;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.perk.PerkInstance;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Iterator;
import java.util.Locale;
import java.util.UUID;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ProjectileFactory {
   @NotNull
   public static final ProjectileFactory INSTANCE = new ProjectileFactory();
   private static final int ENTITY_GUIDANCE = 0;
   private static final int POSITION_GUIDANCE = 1;

   private ProjectileFactory() {
   }

   @Nullable
   public final String presentationWeapon$superbwarfare(@NotNull ShootParameters parameters) {
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      if (parameters.data.vehicleWeaponIdentity == null) {
         return parameters.data.id;
      } else {
         String weapon = parameters.data.vehicleWeaponIdentity;
         Entity[] var4 = new Entity[]{parameters.ammoSupplier, parameters.shooter != null ? parameters.shooter.getRootVehicle() : null};
         Iterator var5 = CollectionsKt.listOf(var4).iterator();

         VehicleEntity var10000;
         while (true) {
            if (var5.hasNext()) {
               Entity it = (Entity)var5.next();
               int $i$a$-firstNotNullOfOrNull-ProjectileFactory$presentationWeapon$vehicle$1 = 0;
               VehicleEntity var8 = it instanceof VehicleEntity ? (VehicleEntity)it : null;
               if (var8 == null) {
                  continue;
               }

               var10000 = var8;
               break;
            }

            var10000 = null;
            break;
         }

         if (var10000 == null) {
            return null;
         } else {
            VehicleEntity vehicle = var10000;
            return EntityType.getKey(vehicle.getType()) + "/" + weapon;
         }
      }
   }

   @Nullable
   public final PreparedProjectile prepare$superbwarfare(@NotNull ShootParameters parameters) {
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      GunData var10000 = parameters.projectileData;
      if (parameters.projectileData == null) {
         var10000 = parameters.data;
      }

      GunData projectileData = var10000;
      ProjectileInfo projectileInfo = projectileData.get(GunProp.PROJECTILE);
      String projectileType = StringsKt.trim(projectileInfo.getItemId()).toString();
      float velocity = this.adjustedVelocity(parameters);
      EntityType entityType = (EntityType)EntityType.byString(projectileType).orElse(null);
      if (entityType == null) {
         VehicleWeaponShotDiagnostics.recordProjectileBoundary(parameters, VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_ENTITY, "TYPE_UNAVAILABLE");
         Mod.LOGGER.warn("Failed to create projectile entity {}", projectileType);
         return null;
      } else {
         Entity entity = entityType.create((Level)parameters.level);
         if (entity == null) {
            VehicleWeaponShotDiagnostics.recordProjectileBoundary(parameters, VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_ENTITY, "CREATE_FAILED");
            Mod.LOGGER.warn("Failed to create projectile entity {}", projectileType);
            return null;
         } else {
            this.configureCommon(entity, parameters, projectileData, velocity);
            this.configureTyped(entity, projectileData);
            this.configureGuidance(entity, parameters);
            this.configureLaunchableData(entity, parameters, projectileData, projectileInfo, projectileType);
            TntEquivalents.stamp(entity, projectileData);
            ResourceLocation requestedProfileId = ProjectileFactoryKt.resolvedProfileId(projectileInfo);
            if (ProjectileProfiles.hasConflictingPhysicalPropulsion(requestedProfileId)) {
               VehicleWeaponShotDiagnostics.recordProjectileBoundary(
                  parameters, VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_PROFILE, "CONFLICTING_PHYSICAL_PROPULSION"
               );
               return null;
            } else {
               ProjectileProfiles.assign(entity, requestedProfileId);
               if (requestedProfileId == null && entity instanceof PresentedProjectile var52) {
                  String var10001 = this.presentationWeapon$superbwarfare(parameters);
                  ProjectileFactory roundWeight = this;
                  String var20 = var10001;
                  PresentedProjectile var19 = var52;

                  ProjectileFactory $this$prepare_u24lambda_u241;
                  try {
                     $this$prepare_u24lambda_u241 = roundWeight;
                     int $i$a$-runCatching-ProjectileFactory$prepare$1 = 0;
                     $this$prepare_u24lambda_u241 = (ProjectileFactory)Result.constructor-impl(
                        GunData.selectedAmmoConsumer$default(parameters.data, null, 1, null).getAmmo()
                     );
                  } catch (Throwable var23) {
                     $this$prepare_u24lambda_u241 = (ProjectileFactory)Result.constructor-impl(ResultKt.createFailure(var23));
                  }

                  var19.setPresentationId(
                     ProjectilePresentations.forShot(var20, (String)(Result.isFailure-impl($this$prepare_u24lambda_u241) ? null : $this$prepare_u24lambda_u241))
                  );
               }

               if (entity instanceof Projectile) {
                  ProjectileCalibers.capture((Projectile)entity, projectileInfo.getCaliberMm());
               }

               VehicleWeaponDamagePolicy.capture(entity, parameters);
               ProjectileReductionEligibility.capture(entity, parameters);
               int roundWeight = AircraftRoundConsolidation.launchWeight();
               if (roundWeight > 1) {
                  AircraftRoundConsolidation.mark(entity, roundWeight);
               }

               if (requestedProfileId != null) {
                  ResourceLocation assignedProfileId = ProjectileProfiles.profileId(entity);
                  if (assignedProfileId == null) {
                     VehicleWeaponShotDiagnostics.recordProjectileBoundary(
                        parameters, VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_PROFILE, "ENTITY_UNSUPPORTED"
                     );
                  } else if (ProjectileProfiles.resolve(entity) == null) {
                     VehicleWeaponShotDiagnostics.recordProjectileBoundary(
                        parameters, VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_PROFILE, "PROFILE_UNAVAILABLE"
                     );
                  }
               }

               this.applyPerks(entity, projectileData);
               if (entity instanceof ExplosiveProjectile && entity instanceof FarProjectileAccess && ((FarProjectileAccess)entity).farProjectileUsesBulletTtl()
                  )
                {
                  ((ExplosiveProjectile)entity).setLife(ActiveProjectileReduction.effectiveBulletTtlTicks(entity.level()));
               }

               ProjectileProfiles.assignTypedSmallWhiteTracerPresentation(entity);
               ProjectileFactory var28 = this;

               try {
                  ProjectileFactory $this$prepare_u24lambda_u242 = var28;
                  int $i$a$-runCatching-ProjectileFactory$prepare$2 = 0;
                  $this$prepare_u24lambda_u242 = (ProjectileFactory)Result.constructor-impl(
                     ProjectileProfiles.assignShotTracerPolicy(entity, parameters.projectileBeltTracer)
                  );
               } catch (Throwable var22) {
                  Object var31 = Result.constructor-impl(ResultKt.createFailure(var22));
               }

               ProjectileProfiles.assignShotSequence(entity, GunItemKt.currentProjectileShotSequence());
               PhysicalRocketFlight.Configuration physicalRocket = null;
               GuidedPhysicalRocketFlight.Configuration physicalLaser = null;
               TvPhysicalRocketFlight.Configuration physicalTv = null;
               RocketMotorFlight.Motor rocketMotor = null;

               try {
                  ResolvedProjectileProfile var53 = ProjectileProfiles.resolve(entity);
                  if (var53 == null) {
                     var53 = ProjectileProfiles.resolve(requestedProfileId);
                  }

                  ResolvedProjectileProfile profile = var53;
                  physicalTv = entity instanceof WireGuideMissileEntity ? TvPhysicalRocketFlight.Companion.fromProfile(profile) : null;
                  physicalLaser = entity instanceof WireGuideMissileEntity && physicalTv == null
                     ? GuidedPhysicalRocketFlight.Companion.fromProfile(profile)
                     : null;
                  if (!(entity instanceof WireGuideMissileEntity)) {
                     if ((profile != null ? profile.extension(GuidedPhysicalRocketFlight.ID) : null) != null) {
                        int $i$a$-require-ProjectileFactory$prepare$3 = 0;
                        String var43 = "LASER motor requires a guided missile";
                        throw new IllegalArgumentException(var43.toString());
                     }

                     if ((profile != null ? profile.extension(TvPhysicalRocketFlight.ID) : null) != null) {
                        int $i$a$-require-ProjectileFactory$prepare$4 = 0;
                        String var41 = "TV motor requires a guided missile";
                        throw new IllegalArgumentException(var41.toString());
                     }
                  }

                  PhysicalRocketFlight.Configuration var55;
                  if (entity instanceof WireGuideMissileEntity) {
                     var55 = null;
                  } else {
                     label224: {
                        if (profile != null) {
                           JsonElement var54 = profile.extension(PhysicalRocketFlight.ID);
                           if (var54 != null) {
                              JsonElement it = var54;
                              int $i$a$-let-ProjectileFactory$prepare$5 = 0;
                              if (!(entity instanceof SmallRocketEntity) && !(entity instanceof MediumRocketEntity)) {
                                 int $i$a$-require-ProjectileFactory$prepare$5$1 = 0;
                                 String var47 = "Motor requires a supported rocket";
                                 throw new IllegalArgumentException(var47.toString());
                              }

                              if (!it.isJsonObject()) {
                                 int $i$a$-require-ProjectileFactory$prepare$5$2 = 0;
                                 String var45 = "Motor extension must be an object";
                                 throw new IllegalArgumentException(var45.toString());
                              }

                              PhysicalRocketFlight.Companion var56 = PhysicalRocketFlight.Companion;
                              JsonObject var60 = it.getAsJsonObject();
                              Intrinsics.checkNotNullExpressionValue(var60, "getAsJsonObject(...)");
                              var55 = var56.parseConfiguration(var60);
                              break label224;
                           }
                        }

                        var55 = null;
                     }
                  }

                  var30 = var55;
                  RocketMotorFlight.Motor var57;
                  if (!(entity instanceof WireGuideMissileEntity) && profile != null) {
                     RocketMotorFlight.Motor var58 = RocketMotorFlight.Companion.parse(profile);
                     if (var58 == null) {
                        var57 = null;
                     } else {
                        RocketMotorFlight.Motor var15 = var58;
                        int $i$a$-also-ProjectileFactory$prepare$6 = 0;
                        if (!(entity instanceof SmallRocketEntity) && !(entity instanceof MediumRocketEntity)) {
                           int $i$a$-require-ProjectileFactory$prepare$6$1 = 0;
                           String var51 = "Rocket motor requires a supported rocket";
                           throw new IllegalArgumentException(var51.toString());
                        }

                        if (var30 != null) {
                           int $i$a$-require-ProjectileFactory$prepare$6$2 = 0;
                           String var49 = "Rocket motor and physical rocket motor conflict";
                           throw new IllegalArgumentException(var49.toString());
                        }

                        var57 = var15;
                     }
                  } else {
                     var57 = null;
                  }

                  rocketMotor = var57;
               } catch (IllegalArgumentException var24) {
                  VehicleWeaponShotDiagnostics.recordProjectileBoundary(
                     parameters, VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_PROFILE, "INVALID_PHYSICAL_ROCKET_MOTOR"
                  );
                  return null;
               }

               if (entity instanceof WireGuideMissileEntity && physicalLaser == null && physicalTv == null) {
                  GuidedPropulsionProfile var59 = ProjectileProfiles.guidedPropulsion(entity);
                  if (var59 == null) {
                     var59 = GuidedPropulsionProfile.DEFAULT;
                  }

                  GuidedPropulsionProfile flight = var59;
                  velocity = (float)flight.getInitialSpeed();
               }

               return new PreparedProjectile(entity, velocity, var30, physicalLaser, physicalTv, rocketMotor);
            }
         }
      }
   }

   public final boolean spawn$superbwarfare(@NotNull PreparedProjectile prepared, @NotNull ShootParameters parameters) {
      Intrinsics.checkNotNullParameter(prepared, "prepared");
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      Entity entity = prepared.getEntity();
      entity.setPos(parameters.shootPosition);
      ProjectileProfiles.recordServerLaunchPosition(entity, entity.position());
      Vec3 var10000;
      if (prepared.getPhysicalRocket() != null || prepared.getPhysicalLaser() != null || prepared.getPhysicalTv() != null) {
         Vec3 var20;
         try {
            label191: {
               if (this.finite(parameters.shootDirection)) {
                  double projectileData = parameters.shootDirection.lengthSqr();
                  if (!Double.isInfinite(projectileData) && !Double.isNaN(projectileData) && parameters.shootDirection.lengthSqr() > 1.0E-12) {
                     var33 = true;
                     break label191;
                  }
               }

               var33 = false;
            }

            if (!var33) {
               String var23 = "Failed requirement.";
               throw new IllegalArgumentException(var23.toString());
            }

            this.applyTrajectory(entity, parameters.shootDirection, 1.0F, parameters.spread);
            var20 = entity.getDeltaMovement();
            int $i$a$-also-ProjectileFactory$spawn$physicalLaunchAxis$1 = 0;
            PhysicalRocketFlight.Companion var10001 = PhysicalRocketFlight.Companion;
            Intrinsics.checkNotNull(var20);
            entity.setDeltaMovement(var10001.relativeLaunchMotion(var20, prepared.getVelocity()));
            var20 = var20;
         } catch (IllegalArgumentException var18) {
            ProjectileProfiles.clearServerLaunchPosition(entity);
            VehicleWeaponShotDiagnostics.recordProjectileBoundary(
               parameters, VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_PROFILE, "INVALID_PHYSICAL_ROCKET_LAUNCH_AXIS"
            );
            return false;
         }

         var10000 = var20;
      } else if (prepared.getRocketMotor() != null) {
         if (!this.finite(parameters.shootDirection) || parameters.shootDirection.lengthSqr() <= 1.0E-12) {
            ProjectileProfiles.clearServerLaunchPosition(entity);
            VehicleWeaponShotDiagnostics.recordProjectileBoundary(
               parameters, VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_PROFILE, "INVALID_ROCKET_MOTOR_LAUNCH_AXIS"
            );
            return false;
         }

         Vec3 var10002 = parameters.shootDirection.normalize();
         Intrinsics.checkNotNullExpressionValue(var10002, "normalize(...)");
         this.applyTrajectory(entity, var10002, (float)(prepared.getRocketMotor().getExitSpeedMetresPerSecond() * 0.32652 / 20.0), 0.0);
         var10000 = null;
      } else {
         this.applyTrajectory(entity, parameters.shootDirection, prepared.getVelocity(), parameters.spread);
         var10000 = null;
      }

      Vec3 physicalLaunchAxis = var10000;
      GunData var34 = parameters.projectileData;
      if (parameters.projectileData == null) {
         var34 = parameters.data;
      }

      GunData projectileData = var34;
      Object inheritedMotion = null;
      inheritedMotion = Vec3.ZERO;
      if (projectileData.get(GunProp.ADD_SHOOTER_DELTA_MOVEMENT) && parameters.shooter != null) {
         Entity var35 = parameters.shooter.getRootVehicle();
         if (var35 != null) {
            var10000 = var35.getDeltaMovement();
            if (var10000 != null) {
               Vec3 it = var10000;
               int $i$a$-let-ProjectileFactory$spawn$1 = 0;
               inheritedMotion = it;
               entity.setDeltaMovement(entity.getDeltaMovement().add(it));
            }
         }
      }

      if (entity instanceof WireGuideMissileEntity && prepared.getPhysicalLaser() == null && prepared.getPhysicalTv() == null) {
         WireGuideMissileEntity var37 = (WireGuideMissileEntity)entity;
         GuidedPropulsionProfile var45 = ProjectileProfiles.guidedPropulsion(entity);
         if (var45 == null) {
            var45 = GuidedPropulsionProfile.DEFAULT;
         }

         Vec3 var50 = ((WireGuideMissileEntity)entity).getDeltaMovement().subtract((Vec3)inheritedMotion);
         Intrinsics.checkNotNullExpressionValue(var50, "subtract(...)");
         Intrinsics.checkNotNullExpressionValue(inheritedMotion, "element");
         var37.initializeGuidedPropulsion(var45, var50, (Vec3)inheritedMotion);
      }

      if (prepared.getPhysicalLaser() != null) {
         try {
            Intrinsics.checkNotNull(entity, "null cannot be cast to non-null type com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity");
            WireGuideMissileEntity var38 = (WireGuideMissileEntity)entity;
            GuidedPhysicalRocketFlight.Configuration var46 = prepared.getPhysicalLaser();
            if (physicalLaunchAxis == null) {
               String var27 = "Required value was null.";
               throw new IllegalArgumentException(var27.toString());
            }

            var38.initializePhysicalLaserFlight(var46, physicalLaunchAxis);
         } catch (IllegalArgumentException var17) {
            ProjectileProfiles.clearServerLaunchPosition(entity);
            VehicleWeaponShotDiagnostics.recordProjectileBoundary(
               parameters, VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_PROFILE, "INVALID_PHYSICAL_LASER_LAUNCH"
            );
            return false;
         }
      }

      if (prepared.getPhysicalTv() != null) {
         try {
            Intrinsics.checkNotNull(entity, "null cannot be cast to non-null type com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity");
            WireGuideMissileEntity var39 = (WireGuideMissileEntity)entity;
            TvPhysicalRocketFlight.Configuration var47 = prepared.getPhysicalTv();
            if (physicalLaunchAxis == null) {
               String var26 = "Required value was null.";
               throw new IllegalArgumentException(var26.toString());
            }

            var39.initializePhysicalTvFlight(var47, physicalLaunchAxis);
         } catch (IllegalArgumentException var16) {
            ProjectileProfiles.clearServerLaunchPosition(entity);
            VehicleWeaponShotDiagnostics.recordProjectileBoundary(
               parameters, VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_PROFILE, "INVALID_PHYSICAL_TV_LAUNCH"
            );
            return false;
         }
      }

      if (prepared.getPhysicalRocket() != null) {
         try {
            Intrinsics.checkNotNull(entity, "null cannot be cast to non-null type com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile");
            FastThrowableProjectile var40 = (FastThrowableProjectile)entity;
            PhysicalRocketFlight.Configuration var48 = prepared.getPhysicalRocket();
            if (physicalLaunchAxis == null) {
               String var25 = "Required value was null.";
               throw new IllegalArgumentException(var25.toString());
            }

            var40.initializePhysicalRocketFlight(var48, physicalLaunchAxis);
         } catch (IllegalArgumentException var15) {
            ProjectileProfiles.clearServerLaunchPosition(entity);
            VehicleWeaponShotDiagnostics.recordProjectileBoundary(
               parameters, VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_PROFILE, "INVALID_PHYSICAL_ROCKET_LAUNCH_AXIS"
            );
            return false;
         }
      }

      RocketMotorFlight.Motor var41 = prepared.getRocketMotor();
      if (var41 != null) {
         RocketMotorFlight.Motor it = var41;
         int $i$a$-let-ProjectileFactory$spawn$2 = 0;
         Intrinsics.checkNotNull(entity, "null cannot be cast to non-null type com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile");
         FastThrowableProjectile var42 = (FastThrowableProjectile)entity;
         RocketMotorFlight.Companion var49 = RocketMotorFlight.Companion;
         Vec3 var10003 = parameters.shootDirection;
         RandomSource var10004 = parameters.level.random;
         Intrinsics.checkNotNullExpressionValue(parameters.level.random, "random");
         var42.initializeRocketMotorFlight(var49.launch(it, var10003, var10004));
      }

      int groupSize = PairedGunImpact.supports(entity) ? GunShotPairing.INSTANCE.groupSize(parameters) : 1;
      boolean pairable = groupSize > 1
         && (parameters.shooter != null || parameters.ammoSupplier instanceof VehicleEntity && parameters.data.item instanceof VehicleGun)
         && ProjectileVisualContinuation.supportsLaunch(entity);
      GunShotPairing.Stream phase = pairable ? GunShotPairing.INSTANCE.stream(parameters) : null;
      if (phase != null) {
         LeadWindow window = GunShotPairing.INSTANCE.window(parameters.level);
         LeadWindow.Group group = window.lead(phase, groupSize);
         Entity var43;
         if (group != null) {
            int $i$a$-let-ProjectileFactory$spawn$previous$1 = 0;
            var43 = parameters.level.getEntity(group.getId());
         } else {
            var43 = null;
         }

         Entity previous = var43;
         if (group != null
            && previous != null
            && Intrinsics.areEqual(previous.getClass(), entity.getClass())
            && PairedGunImpact.canPairLead(previous)
            && ProjectileVisualContinuation.visualOnlyLaunch(entity, parameters)) {
            PairedGunImpact.mark(previous, entity);
            prepared.setVisualOnly(true);
            ProjectileProfiles.clearServerLaunchPosition(entity);
            window.appended(phase, group);
            return true;
         }

         PairedGunImpact.prepareLead(entity);
      }

      if (prepared.getPhysicalRocket() == null && prepared.getPhysicalLaser() == null && prepared.getPhysicalTv() == null && prepared.getRocketMotor() == null) {
         FlightRoundVisuals.prepare(entity, parameters);
      }

      boolean inserted = parameters.level.addFreshEntity(entity);
      if (inserted) {
         if (phase != null) {
            LeadWindow var44 = GunShotPairing.INSTANCE.window(parameters.level);
            UUID var51 = entity.getUUID();
            Intrinsics.checkNotNullExpressionValue(var51, "getUUID(...)");
            var44.remember(phase, new LeadWindow.Group(var51, groupSize));
         } else {
            GunShotPairing.INSTANCE.closeIfOpen(parameters);
         }
      }

      if (!inserted) {
         FlightRoundVisuals.abort(entity);
         VehicleWeaponShotDiagnostics.recordProjectileBoundary(parameters, VehicleWeaponShotDiagnostics.Boundary.INSERTION, "LEVEL_REJECTED");
         ProjectileProfiles.clearServerLaunchPosition(entity);
      }

      return inserted;
   }

   private final boolean finite(Vec3 value) {
      double var2 = value.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = value.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = value.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               return true;
            }
         }
      }

      return false;
   }

   private final float adjustedVelocity(ShootParameters parameters) {
      GunData var10000 = parameters.projectileData;
      if (parameters.projectileData == null) {
         var10000 = parameters.data;
      }

      return (float)NominalProjectileMotion.launchSpeed(var10000, (Level)parameters.level, parameters.shootPosition);
   }

   private final void configureCommon(Entity entity, ShootParameters parameters, GunData data, float velocity) {
      Entity shooter = parameters.shooter;
      if (entity instanceof Projectile) {
         ((Projectile)entity).setOwner(shooter);
      }

      if (entity instanceof ProjectileEntity) {
         ((ProjectileEntity)entity)
            .shooter(shooter)
            .damage((float)data.get(GunProp.DAMAGE).doubleValue())
            .headShot((float)data.get(GunProp.HEADSHOT).doubleValue())
            .zoom(parameters.zoom)
            .bypassArmorRate((float)data.get(GunProp.BYPASSES_ARMOR).doubleValue())
            .setGunItemId(data.stack)
            .velocity(velocity);
      }

      if (entity instanceof CustomDamageProjectile) {
         ((CustomDamageProjectile)entity).setDamage((float)data.get(GunProp.DAMAGE).doubleValue());
      }

      if (entity instanceof CustomGravityEntity) {
         ((CustomGravityEntity)entity).setGravity((float)data.get(GunProp.GRAVITY).doubleValue());
      }

      if (entity instanceof ExplosiveProjectile) {
         ((ExplosiveProjectile)entity).setExplosionDamage((float)data.get(GunProp.EXPLOSION_DAMAGE).doubleValue());
         ((ExplosiveProjectile)entity).setExplosionRadius((float)data.get(GunProp.EXPLOSION_RADIUS).doubleValue());
         boolean isVehicleWeapon = data.vehicleWeaponIdentity != null
            || parameters.ammoSupplier instanceof VehicleEntity
            || (parameters.shooter != null ? parameters.shooter.getRootVehicle() : null) instanceof VehicleEntity;
         ResourceLocation typeId = EntityType.getKey(entity.getType());
         int configuredLife = data.get(GunProp.PROJECTILE_LIFE).intValue();
         ((ExplosiveProjectile)entity).setLife(VehicleShotPredictionService.effectiveBallisticLifetimeTicks(isVehicleWeapon, typeId, configuredLife, velocity));
      }
   }

   private final void configureTyped(Entity entity, GunData data) {
      ProjectileFactory.ShellMode shellMode = ProjectileFactory.ShellMode.Companion.parse(data.get(GunProp.SHELL_TYPE));
      if (entity instanceof SmallCannonShellEntity) {
         if (shellMode == ProjectileFactory.ShellMode.AA) {
            ((SmallCannonShellEntity)entity).antiAir(true);
         }

         double proxRadius = data.get(GunProp.PROXIMITY_FUZE_RADIUS).doubleValue();
         if (!Double.isInfinite(proxRadius) && !Double.isNaN(proxRadius) && proxRadius > 0.0) {
            double proxArm = data.get(GunProp.PROXIMITY_ARM_DISTANCE).doubleValue();
            if (Double.isInfinite(proxArm) || Double.isNaN(proxArm) || proxArm < 0.0) {
               throw new IllegalStateException(
                  "[SBW ProximityFuze] " + data.id + ": ProximityArmDistance must be finite and >= 0 when ProximityFuzeRadius > 0 (got " + proxArm + ")"
               );
            }

            ((SmallCannonShellEntity)entity).configureProximityFuze((float)proxRadius, (float)proxArm);
         }
      }

      if (entity instanceof CannonShellEntity) {
         this.configureCannonShell((CannonShellEntity)entity, data, shellMode);
      }

      if (entity instanceof MediumRocketEntity) {
         this.configureMediumRocket((MediumRocketEntity)entity, data, shellMode);
      }
   }

   private final void configureCannonShell(CannonShellEntity entity, GunData data, ProjectileFactory.ShellMode mode) {
      switch (mode) {
         case AP:
            entity.setType(CannonShellEntity.Type.AP);
            entity.durability(data.get(GunProp.AP_DURABILITY).intValue());
            break;
         case HE:
            entity.setType(CannonShellEntity.Type.HE);
            break;
         case CM:
            entity.setType(CannonShellEntity.Type.CM);
            break;
         case WP:
            entity.setType(CannonShellEntity.Type.WP);
            break;
         default:
            return;
      }

      if (mode == ProjectileFactory.ShellMode.CM || mode == ProjectileFactory.ShellMode.WP) {
         this.configureCannonSpread(entity, data);
      }
   }

   private final void configureMediumRocket(MediumRocketEntity entity, GunData data, ProjectileFactory.ShellMode mode) {
      switch (mode) {
         case AP:
            entity.setType(MediumRocketEntity.Type.AP);
            entity.durability(data.get(GunProp.AP_DURABILITY).intValue());
            break;
         case HE:
         case HEAT:
            entity.setType(MediumRocketEntity.Type.HE);
            break;
         case CM:
            entity.setType(MediumRocketEntity.Type.CM);
            break;
         case WP:
         default:
            return;
      }

      if (mode == ProjectileFactory.ShellMode.CM) {
         entity.setSpreadAmount(data.get(GunProp.SPREAD_AMOUNT).intValue());
         entity.setSpreadAngle(data.get(GunProp.SPREAD_ANGLE).intValue());
      }
   }

   private final void configureCannonSpread(CannonShellEntity entity, GunData data) {
      entity.setSpreadAmount(data.get(GunProp.SPREAD_AMOUNT).intValue());
      entity.setSpreadAngle(data.get(GunProp.SPREAD_ANGLE).intValue());
   }

   @JvmStatic
   public static final boolean isLockTargetAllowed(@NotNull ShootParameters parameters, @NotNull Entity target) {
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      Intrinsics.checkNotNullParameter(target, "target");
      if (parameters.shooter == null) {
         return true;
      } else {
         Entity shooter = parameters.shooter;
         if (parameters.ammoSupplier != shooter) {
            return true;
         } else {
            GunData data = parameters.data;
            double range = data.get(GunProp.SEEK_RANGE).doubleValue();
            if (data.get(GunProp.CAN_GUIDED_BY_RADAR)) {
               range = Math.max(range, data.get(GunProp.MAX_GUIDED_RANGE).doubleValue());
            }

            if (target instanceof VehicleEntity) {
               range *= Math.max(1.0, ((VehicleEntity)target).computed().trackDistanceMultiply);
            }

            range += 16.0 + 8.0 * target.getDeltaMovement().length();
            return target.getBoundingBox().distanceToSqr(shooter.getEyePosition()) <= range * range;
         }
      }
   }

   private final void configureGuidance(Entity entity, ShootParameters parameters) {
      Entity shooter = parameters.shooter;
      if (entity instanceof WireGuideMissileEntity && (shooter != null ? shooter.getVehicle() : null) != null) {
         WireGuideMissileEntity var10000 = (WireGuideMissileEntity)entity;
         Entity var10001 = shooter.getVehicle();
         Intrinsics.checkNotNull(var10001);
         var10000.setLauncherVehicle(var10001.getUUID());
         if (parameters.weaponGuidanceContext != null) {
            VehicleWeaponGuidanceContext var5 = parameters.weaponGuidanceContext;
            WireGuideMissileEntity var6 = (WireGuideMissileEntity)entity;
            int $i$a$-let-ProjectileFactory$configureGuidance$1 = 0;
            var6.setLauncherWeaponGuidanceContext(var5);
         }
      }

      if (entity instanceof MissileProjectile && shooter != null) {
         Entity var16;
         label52: {
            UUID var11 = parameters.targetEntityUUID;
            if (var11 != null) {
               int $i$a$-let-ProjectileFactory$configureGuidance$target$1 = 0;
               Level var15 = shooter.level();
               Intrinsics.checkNotNullExpressionValue(var15, "level(...)");
               Entity var13 = EntityFindUtil.findEntity(var15, var11.toString());
               if (var13 != null) {
                  $i$a$-let-ProjectileFactory$configureGuidance$target$1 = 0;
                  var16 = isLockTargetAllowed(parameters, var13) ? var13 : null;
                  break label52;
               }
            }

            var16 = null;
         }

         Entity target = var16;
         if (target != null) {
            ((MissileProjectile)entity).setGuideType(0);
            MissileProjectile var17 = (MissileProjectile)entity;
            String var18 = target.getUUID().toString();
            Intrinsics.checkNotNullExpressionValue(var18, "toString(...)");
            var17.setTargetUuid(var18);
         } else if (parameters.targetPos != null) {
            ((MissileProjectile)entity).setGuideType(1);
            ((MissileProjectile)entity).setTargetVec(parameters.targetPos);
         }
      }

      Entity var12 = shooter != null ? shooter.getVehicle() : null;
      VehicleEntity vehicle = var12 instanceof VehicleEntity ? (VehicleEntity)var12 : null;
      if (entity instanceof SwarmDroneEntity && vehicle != null) {
         ((SwarmDroneEntity)entity).setRotate(vehicle.getTurretVector(1.0F));
      }
   }

   private final void configureLaunchableData(Entity entity, ShootParameters parameters, GunData gunData, ProjectileInfo projectileInfo, String projectileType) {
      int $i$a$-takeIf-ProjectileFactory$configureLaunchableData$launchableInfo$1 = 0;
      ProjectileInfo var10000 = projectileInfo.data != null ? projectileInfo : null;
      if ((projectileInfo.data != null ? projectileInfo : null) == null) {
         var10000 = CustomData.LAUNCHABLE_ENTITY.get(projectileType);
         if (var10000 != null) {
            ProjectileInfo definition = var10000;
            int $i$a$-let-ProjectileFactory$configureLaunchableData$launchableInfo$2 = 0;
            ProjectileInfo var13 = new ProjectileInfo();
            int $i$a$-apply-ProjectileFactory$configureLaunchableData$launchableInfo$2$1 = 0;
            var13.setItemId(projectileType);
            var13.data = definition.data;
            var10000 = var13;
         } else {
            var10000 = null;
         }

         if (var10000 == null) {
            return;
         }
      }

      ProjectileInfo launchableInfo = var10000;
      ShootData shootData = new ShootData(
         parameters.shooter != null ? parameters.shooter.getUUID() : null,
         gunData.get(GunProp.DAMAGE).doubleValue(),
         gunData.get(GunProp.EXPLOSION_DAMAGE).doubleValue(),
         gunData.get(GunProp.EXPLOSION_RADIUS).doubleValue(),
         gunData.get(GunProp.SPREAD).doubleValue()
      );
      CompoundTag var19 = LaunchableEntityTool.getModifiedTag(launchableInfo, shootData);
      if (var19 != null) {
         CompoundTag p0 = var19;
         int $i$a$-let-ProjectileFactory$configureLaunchableData$1 = 0;
         entity.load(p0);
      }
   }

   private final void applyPerks(Entity entity, GunData data) {
      for (Perk.Type type : Perk.Type.getEntries()) {
         for (PerkInstance instance : data.perk.getInstances(type)) {
            instance.perk().modifyProjectile(data, instance, entity);
         }
      }
   }

   private final void applyTrajectory(Entity entity, Vec3 direction, float velocity, double spread) {
      if (entity instanceof Projectile) {
         ((Projectile)entity).shoot(direction.x, direction.y, direction.z, velocity, (float)spread);
      } else {
         RandomSource random = RandomSource.create();
         Vec3 movement = direction.normalize()
            .add(random.triangle(0.0, 0.0172275 * spread), random.triangle(0.0, 0.0172275 * spread), random.triangle(0.0, 0.0172275 * spread))
            .scale(velocity);
         entity.setDeltaMovement(movement);
         entity.hasImpulse = true;
         double horizontalDistance = movement.horizontalDistance();
         entity.setYRot((float)(Mth.atan2(movement.x, movement.z) * 180.0F / (float) Math.PI));
         entity.setXRot((float)(Mth.atan2(movement.y, horizontalDistance) * 180.0F / (float) Math.PI));
         entity.yRotO = entity.getYRot();
         entity.xRotO = entity.getXRot();
      }
   }

      private static enum ShellMode {
      AP,
      HE,
      HEAT,
      CM,
      WP,
      AA,
      UNKNOWN;

      @NotNull
      public static final ProjectileFactory.ShellMode.Companion Companion = new ProjectileFactory.ShellMode.Companion(null);
      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      @NotNull
      public static EnumEntries<ProjectileFactory.ShellMode> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final ProjectileFactory.ShellMode[] $values() {
         return new ProjectileFactory.ShellMode[]{AP, HE, HEAT, CM, WP, AA, UNKNOWN};
      }

                  public static final class Companion {
         private Companion() {
         }

         @NotNull
         public final ProjectileFactory.ShellMode parse(@NotNull String value) {
            Intrinsics.checkNotNullParameter(value, "value");
            Iterable $this$firstOrNull$iv = (Iterable)ProjectileFactory.ShellMode.getEntries();
            int $i$f$firstOrNull = 0;
            Iterator var4 = $this$firstOrNull$iv.iterator();

            Object var10000;
            while (true) {
               if (var4.hasNext()) {
                  Object element$iv = var4.next();
                  ProjectileFactory.ShellMode it = (ProjectileFactory.ShellMode)element$iv;
                  int $i$a$-firstOrNull-ProjectileFactory$ShellMode$Companion$parse$1 = 0;
                  var10000 = it.name();
                  String var10001 = StringsKt.trim(value).toString().toUpperCase(Locale.ROOT);
                  Intrinsics.checkNotNullExpressionValue(var10001, "toUpperCase(...)");
                  if (!Intrinsics.areEqual(var10000, var10001)) {
                     continue;
                  }

                  var10000 = (ProjectileFactory.ShellMode)element$iv;
                  break;
               }

               var10000 = null;
               break;
            }

            var10000 = var10000;
            if (var10000 == null) {
               var10000 = ProjectileFactory.ShellMode.UNKNOWN;
            }

            return var10000;
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[ProjectileFactory.ShellMode.values().length];

         try {
            var0[ProjectileFactory.ShellMode.AP.ordinal()] = 1;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[ProjectileFactory.ShellMode.HE.ordinal()] = 2;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[ProjectileFactory.ShellMode.CM.ordinal()] = 3;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[ProjectileFactory.ShellMode.WP.ordinal()] = 4;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[ProjectileFactory.ShellMode.HEAT.ordinal()] = 5;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
