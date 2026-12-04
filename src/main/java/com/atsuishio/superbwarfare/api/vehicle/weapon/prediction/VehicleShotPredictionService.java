package com.atsuishio.superbwarfare.api.vehicle.weapon.prediction;

import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.RocketMotorFlight;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationFrame;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfile;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleMuzzleFrame;
import com.atsuishio.superbwarfare.api.weapon.ShotFrameReference;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.NominalBallisticsDescriptor;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.item.gun.ProjectileFactoryKt;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.tools.VectorTool;
import java.util.Collection;
import java.util.UUID;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleShotPredictionService {
   @NotNull
   public static final VehicleShotPredictionService INSTANCE = new VehicleShotPredictionService();
   public static final double MAX_PREDICTION_PATH_BLOCKS = 8192.0;
   public static final int MAX_PREDICTION_TICKS = 480;
   public static final double MIN_VEHICLE_BALLISTIC_RANGE_BLOCKS = 4608.0;
   private static final double CLIENT_OWNER_DISTANCE_UNCERTAINTY_BLOCKS = 64.0;
   private static final double STALE_POSITION_DELTA_SQ = 1.0E-4;
   private static final double STALE_DIRECTION_DELTA_SQ = 1.0E-8;
   private static final double STALE_MOTION_DELTA_SQ = 1.0E-6;

   private VehicleShotPredictionService() {
   }

   @JvmStatic
   public static final int effectiveBallisticLifetimeTicks(
      boolean isVehicleWeapon, @Nullable ResourceLocation projectileTypeId, int configuredLifetimeTicks, double launchSpeedBlocksPerTick
   ) {
      if (projectileTypeId != null) {
         String var5 = projectileTypeId.toString();
         switch (var5.hashCode()) {
            case -416645863:
               if (var5.equals("superbwarfare:cannon_shell")) {
                  return 160;
               }
               break;
            case 485477716:
               if (var5.equals("superbwarfare:projectile")) {
                  return 160;
               }
               break;
            case 531073297:
               if (var5.equals("superbwarfare:small_cannon_shell")) {
                  return 160;
               }
         }
      }

      if (isVehicleWeapon
         && projectileTypeId != null
         && configuredLifetimeTicks > 0
         && !Double.isInfinite(launchSpeedBlocksPerTick)
         && !Double.isNaN(launchSpeedBlocksPerTick)
         && !(launchSpeedBlocksPerTick <= 0.0)) {
         String var9 = projectileTypeId.toString();
         int var10000;
         switch (var9.hashCode()) {
            case -1719767228:
               if (var9.equals("superbwarfare:gun_grenade")) {
                  double ratio = 4.838400000000001 / launchSpeedBlocksPerTick;
                  int needed = ratio >= 0.95 ? 480 : (int)Math.ceil(Math.log(1.0 - ratio) / Math.log(0.999));
                  var10000 = Math.max(configuredLifetimeTicks, RangesKt.coerceAtMost(needed, 480));
                  break;
               }
            default:
               var10000 = configuredLifetimeTicks;
         }

         return var10000;
      } else {
         return configuredLifetimeTicks;
      }
   }

   @JvmStatic
   @NotNull
   public static final NominalShotResult predictClientIfFiredNow(@NotNull VehicleEntity vehicle, @NotNull Entity controller, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(controller, "controller");
      return partialTicks != 1.0F
         ? new NominalShotResult(NominalShotStatus.INVALID_CONTEXT, null, null, null, 0.0, 0, NominalShotDiagnostic.CLIENT_CONTEXT, 62, null)
         : predictClientSampledIfFiredNow(vehicle, controller, partialTicks);
   }

   @JvmStatic
   public static final boolean isClientNominalSnapshotMateriallyStale(@NotNull NominalShotSnapshot pending, @NotNull NominalShotSnapshot latest) {
      Intrinsics.checkNotNullParameter(pending, "pending");
      Intrinsics.checkNotNullParameter(latest, "latest");
      if (Intrinsics.areEqual(pending.getVehicleUuid(), latest.getVehicleUuid())
         && pending.getSeatIndex() == latest.getSeatIndex()
         && pending.getSelectedWeaponIndex() == latest.getSelectedWeaponIndex()
         && Intrinsics.areEqual(pending.getWeaponName(), latest.getWeaponName())
         && Intrinsics.areEqual(pending.getProjectileTypeId(), latest.getProjectileTypeId())
         && Intrinsics.areEqual(pending.getProjectileProfileId(), latest.getProjectileProfileId())
         && pending.getConfiguredLifetimeTicks() == latest.getConfiguredLifetimeTicks()
         && pending.getHorizonTicks() == latest.getHorizonTicks()
         && pending.getCollisionModel() == latest.getCollisionModel()
         && pending.getMotionModel() == latest.getMotionModel()
         && !INSTANCE.frameSemanticsChanged(pending.getMuzzle().getFrameReference(), latest.getMuzzle().getFrameReference())
         && pending.getOwnerKinematics() == null == (latest.getOwnerKinematics() == null)) {
         if (INSTANCE.vectorChanged(pending.getMuzzle().getPosition(), latest.getMuzzle().getPosition(), 1.0E-4)
            || INSTANCE.vectorChanged(pending.getMuzzle().getDirection(), latest.getMuzzle().getDirection(), 1.0E-8)
            || INSTANCE.vectorChanged(pending.getInheritedPlatformMotion(), latest.getInheritedPlatformMotion(), 1.0E-6)
            || INSTANCE.vectorChanged(pending.getInitialMotion(), latest.getInitialMotion(), 1.0E-6)) {
            return true;
         } else if (INSTANCE.closeTo(pending.getLaunchSpeedBlocksPerTick(), latest.getLaunchSpeedBlocksPerTick())
            && INSTANCE.closeTo(pending.getGravityPerTick(), latest.getGravityPerTick())
            && INSTANCE.closeTo(pending.getSupportedMaxRangeBlocks(), latest.getSupportedMaxRangeBlocks())) {
            NominalOwnerKinematics pendingOwner = pending.getOwnerKinematics();
            NominalOwnerKinematics latestOwner = latest.getOwnerKinematics();
            return pendingOwner != null
               && latestOwner != null
               && (
                  INSTANCE.vectorChanged(pendingOwner.getPosition(), latestOwner.getPosition(), 1.0E-4)
                     || INSTANCE.vectorChanged(pendingOwner.getMotionPerTick(), latestOwner.getMotionPerTick(), 1.0E-6)
                     || !INSTANCE.closeTo(pendingOwner.getMaximumDistanceBlocks(), latestOwner.getMaximumDistanceBlocks())
                     || !INSTANCE.closeTo(pendingOwner.getUncertaintyMarginBlocks(), latestOwner.getUncertaintyMarginBlocks())
               );
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   @JvmStatic
   @NotNull
   public static final NominalShotCaptureResult captureClientNominalSnapshotIfFiredNow(
      @NotNull VehicleEntity vehicle, @NotNull Entity controller, float partialTicks
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(controller, "controller");
      if (!vehicle.level().isClientSide || controller.getVehicle() != vehicle) {
         return new NominalShotCaptureResult(NominalShotStatus.INVALID_CONTEXT, null, NominalShotDiagnostic.CLIENT_CONTEXT, 2, null);
      } else if (!Float.isInfinite(partialTicks) && !Float.isNaN(partialTicks) && (0.0F <= partialTicks ? partialTicks <= 1.0F : false)) {
         int seatIndex = vehicle.getSeatIndex(controller);
         int weaponIndex = vehicle.getSelectedWeapon(seatIndex);
         VehicleAimProfile profile = vehicle.resolveVehicleAimProfile(seatIndex, weaponIndex);
         VehicleFlightStrategy flightStrategy = vehicle.resolveVehicleFlightStrategy();
         Vec3 var10000;
         if (flightStrategy != null) {
            VehicleFlightInstrumentSnapshot var9 = vehicle.getVehicleFlightInstrumentSnapshot(1.0F);
            int $i$a$-takeIf-VehicleShotPredictionService$captureClientNominalSnapshotIfFiredNow$flightMotion$1 = 0;
            VehicleFlightInstrumentSnapshot muzzle = var9.getSequence() != 0 && INSTANCE.valid(var9.getMotion()) ? var9 : null;
            var10000 = muzzle != null ? muzzle.getMotion() : null;
         } else {
            Vec3 var12 = vehicle.getDeltaMovement();
            VehicleShotPredictionService var14 = INSTANCE;
            int $i$a$-takeIf-VehicleShotPredictionService$captureClientNominalSnapshotIfFiredNow$flightMotion$2 = 0;
            var10000 = var14.valid(var12) ? var12 : null;
         }

         Vec3 flightMotion = var10000;
         VehicleMuzzleFrame var16;
         if (profile != null && flightStrategy == null) {
            VehicleAimPresentationFrame var17 = vehicle.resolveAimPresentationFrame(controller, partialTicks);
            var16 = var17 != null ? var17.getMuzzle() : null;
         } else {
            var16 = vehicle.resolveMuzzleFrame(controller, partialTicks);
         }

         VehicleMuzzleFrame muzzle = var16;
         return INSTANCE.captureSelected(vehicle, controller, muzzle, flightMotion);
      } else {
         return new NominalShotCaptureResult(NominalShotStatus.INVALID_CONTEXT, null, NominalShotDiagnostic.CLIENT_SAMPLE_TIME_INVALID, 2, null);
      }
   }

   @JvmStatic
   @NotNull
   public static final NominalShotResult predictClientSampledIfFiredNow(@NotNull VehicleEntity vehicle, @NotNull Entity controller, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(controller, "controller");
      NominalShotCaptureResult capture = captureClientNominalSnapshotIfFiredNow(vehicle, controller, partialTicks);
      NominalShotSnapshot var10000 = capture.getSnapshot();
      if (var10000 == null) {
         VehicleShotPredictionService $this$predictClientSampledIfFiredNow_u24lambda_u241 = INSTANCE;
         int $i$a$-run-VehicleShotPredictionService$predictClientSampledIfFiredNow$snapshot$1 = 0;
         ClientNominalCollisionResultCache.INSTANCE.invalidate();
         return new NominalShotResult(capture.getStatus(), null, null, null, 0.0, 0, capture.getDiagnostic(), 62, null);
      } else {
         NominalShotSnapshot snapshot = var10000;
         GunData var15 = vehicle.getGunData(snapshot.getSeatIndex(), snapshot.getSelectedWeaponIndex());
         if (var15 == null) {
            VehicleShotPredictionService $this$predictClientSampledIfFiredNow_u24lambda_u242 = INSTANCE;
            int $i$a$-run-VehicleShotPredictionService$predictClientSampledIfFiredNow$gunData$1 = 0;
            ClientNominalCollisionResultCache.INSTANCE.invalidate();
            return new NominalShotResult(NominalShotStatus.INVALID_CONTEXT, null, null, null, 0.0, 0, NominalShotDiagnostic.GUN_DATA_UNAVAILABLE, 62, null);
         } else {
            GunData gunData = var15;
            ClientNominalCollisionResultCache.GunState gunState = ClientNominalCollisionResultCache.INSTANCE.captureGunState(gunData);
            ClientNominalCollisionResultCache var16 = ClientNominalCollisionResultCache.INSTANCE;
            Level var10001 = vehicle.level();
            Intrinsics.checkNotNullExpressionValue(var10001, "level(...)");
            NominalShotResult var17 = var16.lookup(var10001, snapshot, gunState);
            if (var17 != null) {
               NominalShotResult it = var17;
               int $i$a$-let-VehicleShotPredictionService$predictClientSampledIfFiredNow$1 = 0;
               return it;
            } else {
               var10001 = vehicle.level();
               Intrinsics.checkNotNullExpressionValue(var10001, "level(...)");
               NominalShotResult $this$predictClientSampledIfFiredNow_u24lambda_u241 = predictFirstBlock(snapshot, var10001);
               int $i$a$-also-VehicleShotPredictionService$predictClientSampledIfFiredNow$2 = 0;
               ClientNominalCollisionResultCache var18 = ClientNominalCollisionResultCache.INSTANCE;
               var10001 = vehicle.level();
               Intrinsics.checkNotNullExpressionValue(var10001, "level(...)");
               var18.store(var10001, snapshot, gunState, $this$predictClientSampledIfFiredNow_u24lambda_u241);
               return $this$predictClientSampledIfFiredNow_u24lambda_u241;
            }
         }
      }
   }

   @JvmStatic
   @NotNull
   public static final NominalShotResult predictFirstBlock(@NotNull NominalShotSnapshot snapshot, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      Intrinsics.checkNotNullParameter(level, "level");
      if (INSTANCE.valid(snapshot.getMuzzle().getPosition()) && INSTANCE.valid(snapshot.getInitialMotion())) {
         NominalOwnerKinematics var10000 = snapshot.getOwnerKinematics();
         boolean var6;
         if (var10000 == null) {
            var6 = false;
         } else {
            NominalOwnerKinematics it = var10000;
            int $i$a$-let-VehicleShotPredictionService$predictFirstBlock$1 = 0;
            var6 = !INSTANCE.valid(it.getPosition()) || !INSTANCE.valid(it.getMotionPerTick());
         }

         if (!var6) {
            NominalPredictionCursor cursor = ClientNominalPredictionEngine.INSTANCE.begin(snapshot, level);
            NominalPredictionSlice completed = ClientNominalPredictionEngine.INSTANCE
               .advance(cursor, snapshot, level, new NominalPredictionSliceBudget(Integer.MAX_VALUE, Integer.MAX_VALUE, 0L));
            NominalShotResult var7 = completed.getResult();
            if (var7 == null) {
               var7 = new NominalShotResult(NominalShotStatus.INVALID_CONTEXT, null, null, null, 0.0, 0, NominalShotDiagnostic.PREDICTION_CANCELLED, 62, null);
            }

            return var7;
         }
      }

      return new NominalShotResult(NominalShotStatus.NON_FINITE, null, null, null, 0.0, 0, NominalShotDiagnostic.LAUNCH_STATE_NON_FINITE, 62, null);
   }

   @JvmStatic
   @NotNull
   public static final NominalPredictionCursor beginClientNominalPrediction(@NotNull NominalShotSnapshot snapshot, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      Intrinsics.checkNotNullParameter(level, "level");
      return ClientNominalPredictionEngine.INSTANCE.begin(snapshot, level);
   }

   @JvmStatic
   @NotNull
   public static final NominalPredictionSlice advanceClientNominalPrediction(
      @NotNull NominalPredictionCursor cursor, @NotNull NominalShotSnapshot snapshot, @NotNull Level level, @NotNull NominalPredictionSliceBudget budget
   ) {
      Intrinsics.checkNotNullParameter(cursor, "cursor");
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(budget, "budget");
      return ClientNominalPredictionEngine.INSTANCE.advance(cursor, snapshot, level, budget);
   }

   @JvmStatic
   @NotNull
   public static final NominalPredictionSlice cancelClientNominalPrediction() {
      return new NominalPredictionSlice(
         NominalPredictionSliceStatus.CANCELLED,
         null,
         new NominalShotResult(NominalShotStatus.INVALID_CONTEXT, null, null, null, 0.0, 0, NominalShotDiagnostic.PREDICTION_CANCELLED, 62, null),
         0,
         0,
         26,
         null
      );
   }

   @JvmStatic
   @NotNull
   public static final PitchOnlyFireControlResult solveFreeAirPitchOnly(
      @NotNull NominalShotSnapshot snapshot,
      @NotNull Vec3 targetPoint,
      @NotNull PitchOnlyDirectionFamily family,
      double minElevationDegrees,
      double maxElevationDegrees,
      @Nullable HasFcsGAcquisition acquisition
   ) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      Intrinsics.checkNotNullParameter(targetPoint, "targetPoint");
      Intrinsics.checkNotNullParameter(family, "family");
      return PitchOnlyFireControl.solveFreeAirPitchOnly(snapshot, targetPoint, family, minElevationDegrees, maxElevationDegrees, acquisition);
   }

   @JvmStatic
   @NotNull
   public static final PitchOnlyFireControlResult solveFreeAirPitchOnly(
      @NotNull NominalShotSnapshot snapshot,
      @NotNull Vec3 targetPoint,
      double targetRangeBlocks,
      @NotNull PitchOnlyDirectionFamily family,
      double minElevationDegrees,
      double maxElevationDegrees,
      @Nullable HasFcsGAcquisition acquisition
   ) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      Intrinsics.checkNotNullParameter(targetPoint, "targetPoint");
      Intrinsics.checkNotNullParameter(family, "family");
      return PitchOnlyFireControl.solveFreeAirPitchOnly(snapshot, targetPoint, targetRangeBlocks, family, minElevationDegrees, maxElevationDegrees, acquisition);
   }

   private final NominalShotCaptureResult captureSelected(VehicleEntity vehicle, Entity controller, VehicleMuzzleFrame muzzle, Vec3 clientFlightMotion) {
      int seatIndex = vehicle.getSeatIndex(controller);
      if (seatIndex < 0) {
         return new NominalShotCaptureResult(NominalShotStatus.INVALID_CONTEXT, null, NominalShotDiagnostic.SEAT_OR_WEAPON_CONTEXT, 2, null);
      } else {
         int weaponIndex = vehicle.getSelectedWeapon(seatIndex);
         String var10000 = vehicle.getGunName(seatIndex, weaponIndex);
         if (var10000 == null) {
            return new NominalShotCaptureResult(NominalShotStatus.INVALID_CONTEXT, null, NominalShotDiagnostic.SEAT_OR_WEAPON_CONTEXT, 2, null);
         } else {
            String weaponName = var10000;
            GunData var41 = vehicle.getGunData(seatIndex, weaponIndex);
            if (var41 == null) {
               return new NominalShotCaptureResult(NominalShotStatus.INVALID_CONTEXT, null, NominalShotDiagnostic.GUN_DATA_UNAVAILABLE, 2, null);
            } else {
               GunData data = var41;
               if (muzzle == null) {
                  return new NominalShotCaptureResult(NominalShotStatus.INVALID_CONTEXT, null, NominalShotDiagnostic.MUZZLE_FRAME_UNAVAILABLE, 2, null);
               } else if (Intrinsics.areEqual(muzzle.getWeaponName(), weaponName) && this.validMuzzle(muzzle)) {
                  Iterable $this$any$iv = (Iterable)Perk.Type.getEntries();
                  int $i$f$any = 0;
                  boolean var42;
                  if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                     var42 = false;
                  } else {
                     label193: {
                        for (Object element$iv : $this$any$iv) {
                           Perk.Type it = (Perk.Type)element$iv;
                           int $i$a$-any-VehicleShotPredictionService$captureSelected$1 = 0;
                           if (!data.perk.getInstances(it).isEmpty()) {
                              var42 = true;
                              break label193;
                           }
                        }

                        var42 = false;
                     }
                  }

                  if (var42) {
                     return new NominalShotCaptureResult(NominalShotStatus.UNSUPPORTED, null, NominalShotDiagnostic.ACTIVE_PROJECTILE_PERK, 2, null);
                  } else {
                     VehicleShotPredictionService.BallisticsResolution resolution = this.resolveClientBallistics(data);
                     VehicleShotPredictionService.ResolvedBallistics var43 = resolution.getBallistics();
                     if (var43 == null) {
                        return new NominalShotCaptureResult(NominalShotStatus.UNSUPPORTED, null, resolution.getDiagnostic(), 2, null);
                     } else {
                        VehicleShotPredictionService.ResolvedBallistics ballistics = var43;
                        NominalProjectileModels.Model var44 = NominalProjectileModels.INSTANCE.model$superbwarfare(ballistics.getProjectileTypeId());
                        if (var44 == null) {
                           return new NominalShotCaptureResult(
                              NominalShotStatus.UNSUPPORTED, null, NominalShotDiagnostic.PROJECTILE_MODEL_UNREGISTERED, 2, null
                           );
                        } else {
                           NominalProjectileModels.Model model = var44;
                           Level var45 = vehicle.level();
                           Intrinsics.checkNotNullExpressionValue(var45, "level(...)");
                           if (VectorTool.isInLiquid(var45, muzzle.getPosition())) {
                              return new NominalShotCaptureResult(NominalShotStatus.UNSUPPORTED, null, NominalShotDiagnostic.MUZZLE_IN_LIQUID, 2, null);
                           } else {
                              boolean addsPlatformMotion = data.get(GunProp.ADD_SHOOTER_DELTA_MOVEMENT);
                              if (addsPlatformMotion && vehicle.level().isClientSide && clientFlightMotion == null) {
                                 return new NominalShotCaptureResult(
                                    NominalShotStatus.UNSUPPORTED, null, NominalShotDiagnostic.CLIENT_PLATFORM_MOTION_UNAVAILABLE, 2, null
                                 );
                              } else {
                                 Vec3 var46;
                                 if (!addsPlatformMotion) {
                                    var46 = Vec3.ZERO;
                                 } else if (vehicle.level().isClientSide) {
                                    var46 = clientFlightMotion;
                                    if (clientFlightMotion == null) {
                                       String var36 = "Required value was null.";
                                       throw new IllegalArgumentException(var36.toString());
                                    }
                                 } else {
                                    var46 = controller.getRootVehicle().getDeltaMovement();
                                 }

                                 Vec3 inheritedMotion = var46;
                                 Intrinsics.checkNotNull(inheritedMotion);
                                 if (!this.valid(inheritedMotion)) {
                                    return new NominalShotCaptureResult(
                                       NominalShotStatus.NON_FINITE, null, NominalShotDiagnostic.LAUNCH_STATE_NON_FINITE, 2, null
                                    );
                                 } else {
                                    ResourceLocation var47 = ballistics.getProjectileProfileId();
                                    RocketMotorFlight.Motor var48;
                                    if (var47 != null) {
                                       ResourceLocation it = var47;
                                       int $i$a$-let-VehicleShotPredictionService$captureSelected$rocketMotor$1 = 0;
                                       var48 = RocketMotorFlight.Companion.motorOf(ProjectileProfiles.resolve(it));
                                    } else {
                                       var48 = null;
                                    }

                                    RocketMotorFlight.Motor rocketMotor = var48;
                                    RocketMotorFlight var49;
                                    if (rocketMotor != null) {
                                       int $i$a$-let-VehicleShotPredictionService$captureSelected$rocketFlight$1 = 0;
                                       Vec3 var10005 = muzzle.getDirection().normalize();
                                       Intrinsics.checkNotNullExpressionValue(var10005, "normalize(...)");
                                       var49 = new RocketMotorFlight(rocketMotor, 0.0, 0.0, var10005);
                                    } else {
                                       var49 = null;
                                    }

                                    RocketMotorFlight rocketFlight = var49;
                                    double var50;
                                    if (rocketMotor != null) {
                                       int $i$a$-let-VehicleShotPredictionService$captureSelected$launchSpeed$1 = 0;
                                       var50 = rocketMotor.getExitSpeedMetresPerSecond() * 0.32652 / 20.0;
                                    } else {
                                       Level var10001 = vehicle.level();
                                       Intrinsics.checkNotNullExpressionValue(var10001, "level(...)");
                                       var50 = NominalProjectileMotion.launchSpeed(data, var10001, muzzle.getPosition());
                                    }

                                    double launchSpeed = var50;
                                    double gravity = rocketMotor != null ? 0.0 : (float)data.get(GunProp.GRAVITY).doubleValue();
                                    int lifetime = effectiveBallisticLifetimeTicks(
                                       true, ballistics.getProjectileTypeId(), ballistics.getProjectileLife(), launchSpeed
                                    );
                                    if (!Double.isInfinite(launchSpeed)
                                       && !Double.isNaN(launchSpeed)
                                       && !(launchSpeed <= 0.0)
                                       && !Double.isInfinite(gravity)
                                       && !Double.isNaN(gravity)
                                       && !(gravity < 0.0)
                                       && lifetime >= 0) {
                                       Vec3 initialMotion = NominalProjectileMotion.initialMotion(muzzle.getDirection(), launchSpeed, inheritedMotion);
                                       if (!this.valid(initialMotion)) {
                                          return new NominalShotCaptureResult(
                                             NominalShotStatus.NON_FINITE, null, NominalShotDiagnostic.LAUNCH_STATE_NON_FINITE, 2, null
                                          );
                                       } else {
                                          int horizon = (int)Math.min(lifetime + 1L, 480L);
                                          Double var51 = model.getOwnerDistanceLimitBlocks();
                                          NominalOwnerKinematics var54;
                                          if (var51 != null) {
                                             double limit = var51.doubleValue();
                                             int $i$a$-let-VehicleShotPredictionService$captureSelected$ownerKinematics$1 = 0;
                                             Vec3 ownerPosition = controller.position();
                                             Vec3 ownerMotion = controller.getRootVehicle().getDeltaMovement();
                                             VehicleShotPredictionService var52 = INSTANCE;
                                             Intrinsics.checkNotNull(ownerPosition);
                                             if (!var52.valid(ownerPosition)) {
                                                return new NominalShotCaptureResult(
                                                   NominalShotStatus.NON_FINITE, null, NominalShotDiagnostic.OWNER_STATE_NON_FINITE, 2, null
                                                );
                                             }

                                             VehicleShotPredictionService var53 = INSTANCE;
                                             Intrinsics.checkNotNull(ownerMotion);
                                             if (!var53.valid(ownerMotion)) {
                                                return new NominalShotCaptureResult(
                                                   NominalShotStatus.NON_FINITE, null, NominalShotDiagnostic.OWNER_STATE_NON_FINITE, 2, null
                                                );
                                             }

                                             var54 = new NominalOwnerKinematics(ownerPosition, ownerMotion, limit, vehicle.level().isClientSide ? 64.0 : 0.0);
                                          } else {
                                             var54 = null;
                                          }

                                          NominalOwnerKinematics ownerKinematics = var54;
                                          UUID var10002 = vehicle.getUUID();
                                          Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
                                          NominalShotSnapshot preliminarySnapshot = new NominalShotSnapshot(
                                             var10002,
                                             seatIndex,
                                             weaponIndex,
                                             weaponName,
                                             ballistics.getProjectileTypeId(),
                                             ballistics.getProjectileProfileId(),
                                             muzzle,
                                             launchSpeed,
                                             inheritedMotion,
                                             initialMotion,
                                             gravity,
                                             lifetime,
                                             horizon,
                                             8192.0,
                                             model.getCollision(),
                                             model.getMotion(),
                                             ownerKinematics,
                                             rocketFlight
                                          );
                                          double supportedRange = NominalRelativeTrajectoryCache.INSTANCE.get(preliminarySnapshot).getSupportedRangeBlocks();
                                          if (!Double.isInfinite(supportedRange) && !Double.isNaN(supportedRange) && !(supportedRange <= 0.0)) {
                                             NominalShotSnapshot snapshot = NominalShotSnapshot.copy$default(
                                                preliminarySnapshot,
                                                null,
                                                0,
                                                0,
                                                null,
                                                null,
                                                null,
                                                null,
                                                0.0,
                                                null,
                                                null,
                                                0.0,
                                                0,
                                                0,
                                                supportedRange,
                                                null,
                                                null,
                                                null,
                                                null,
                                                253951,
                                                null
                                             );
                                             return new NominalShotCaptureResult(NominalShotStatus.READY, snapshot, null, 4, null);
                                          } else {
                                             return new NominalShotCaptureResult(
                                                NominalShotStatus.NON_FINITE, null, NominalShotDiagnostic.LAUNCH_STATE_NON_FINITE, 2, null
                                             );
                                          }
                                       }
                                    } else {
                                       return new NominalShotCaptureResult(
                                          NominalShotStatus.NON_FINITE, null, NominalShotDiagnostic.LAUNCH_STATE_NON_FINITE, 2, null
                                       );
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               } else {
                  return new NominalShotCaptureResult(NominalShotStatus.INVALID_CONTEXT, null, NominalShotDiagnostic.MUZZLE_FRAME_MISMATCH, 2, null);
               }
            }
         }
      }
   }

   // $VF: synthetic method
   static NominalShotCaptureResult captureSelected$default(
      VehicleShotPredictionService var0, VehicleEntity var1, Entity var2, VehicleMuzzleFrame var3, Vec3 var4, int var5, Object var6
   ) {
      if ((var5 & 8) != 0) {
         var4 = null;
      }

      return var0.captureSelected(var1, var2, var3, var4);
   }

   private final VehicleShotPredictionService.BallisticsResolution resolveClientBallistics(GunData data) {
      NominalBallisticsDescriptor var10000 = data.get(GunProp.NOMINAL_BALLISTICS);
      if (var10000 == null) {
         return new VehicleShotPredictionService.BallisticsResolution(null, NominalShotDiagnostic.CLIENT_DESCRIPTOR_MISSING, 1, null);
      } else {
         NominalBallisticsDescriptor descriptor = var10000;
         if (!descriptor.getSupported()) {
            return new VehicleShotPredictionService.BallisticsResolution(null, NominalShotDiagnostic.CLIENT_DESCRIPTOR_DISABLED, 1, null);
         } else {
            ResourceLocation var13 = ResourceLocation.tryParse(StringsKt.trim(descriptor.getProjectileType()).toString());
            if (var13 == null) {
               return new VehicleShotPredictionService.BallisticsResolution(null, NominalShotDiagnostic.CLIENT_DESCRIPTOR_INVALID_TYPE, 1, null);
            } else {
               ResourceLocation type;
               label56: {
                  type = var13;
                  String var14 = descriptor.getProjectileProfile();
                  if (var14 != null) {
                     String var15 = StringsKt.trim(var14).toString();
                     if (var15 != null) {
                        String profile = var15;
                        int $i$a$-takeIf-VehicleShotPredictionService$resolveClientBallistics$rawProfile$1 = 0;
                        var16 = profile.length() > 0 ? profile : null;
                        break label56;
                     }
                  }

                  var16 = null;
               }

               String rawProfile = var16;
               ResourceLocation var17;
               if (rawProfile == null) {
                  var17 = null;
               } else {
                  var17 = ResourceLocation.tryParse(rawProfile);
                  if (var17 == null) {
                     return new VehicleShotPredictionService.BallisticsResolution(null, NominalShotDiagnostic.CLIENT_DESCRIPTOR_INVALID_PROFILE, 1, null);
                  }
               }

               ResourceLocation descriptorProfile = var17;
               ResourceLocation profile = ProjectileFactoryKt.resolvedProfileId(data.get(GunProp.PROJECTILE));
               ResourceLocation var18;
               if (profile != null) {
                  int $i$a$-takeIf-VehicleShotPredictionService$resolveClientBallistics$authoredProfile$1 = 0;
                  var18 = ProjectileProfiles.resolve(profile) != null ? profile : null;
               } else {
                  var18 = null;
               }

               ResourceLocation authoredProfile = var18;
               ResourceLocation var19 = authoredProfile;
               if (authoredProfile == null) {
                  var19 = descriptorProfile;
               }

               profile = var19;
               return descriptor.getProjectileLife() < 0
                  ? new VehicleShotPredictionService.BallisticsResolution(null, NominalShotDiagnostic.CLIENT_DESCRIPTOR_INVALID_LIFETIME, 1, null)
                  : new VehicleShotPredictionService.BallisticsResolution(
                     new VehicleShotPredictionService.ResolvedBallistics(type, profile, descriptor.getProjectileLife()), null, 2, null
                  );
            }
         }
      }
   }

   private final boolean validMuzzle(VehicleMuzzleFrame muzzle) {
      return this.valid(muzzle.getPosition()) && this.valid(muzzle.getDirection()) && muzzle.getDirection().lengthSqr() > 1.0E-12;
   }

   private final boolean vectorChanged(Vec3 first, Vec3 second, double toleranceSquared) {
      return !this.valid(first) || !this.valid(second) || first.distanceToSqr(second) > toleranceSquared;
   }

   private final boolean frameSemanticsChanged(ShotFrameReference first, ShotFrameReference second) {
      return !Intrinsics.areEqual(first.getWeaponName(), second.getWeaponName())
         || !Intrinsics.areEqual(first.getPositionSlot(), second.getPositionSlot())
         || !Intrinsics.areEqual(first.getDirectionSlot(), second.getDirectionSlot())
         || !Intrinsics.areEqual(first.getMuzzlePositionAttachment(), second.getMuzzlePositionAttachment())
         || !Intrinsics.areEqual(first.getMuzzleDirectionAttachment(), second.getMuzzleDirectionAttachment())
         || !Intrinsics.areEqual(first.getEffectPositionAttachment(), second.getEffectPositionAttachment())
         || !Intrinsics.areEqual(first.getEffectDirectionAttachment(), second.getEffectDirectionAttachment());
   }

   private final boolean closeTo(double $this$closeTo, double other) {
      return !Double.isInfinite($this$closeTo)
         && !Double.isNaN($this$closeTo)
         && !Double.isInfinite(other)
         && !Double.isNaN(other)
         && Math.abs($this$closeTo - other) <= 1.0E-9;
   }

   private final boolean valid(Vec3 vector) {
      double var2 = vector.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = vector.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = vector.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               return true;
            }
         }
      }

      return false;
   }

      private static final class BallisticsResolution {
      @Nullable
      private final VehicleShotPredictionService.ResolvedBallistics ballistics;
      @NotNull
      private final NominalShotDiagnostic diagnostic;

      public BallisticsResolution(@Nullable VehicleShotPredictionService.ResolvedBallistics ballistics, @NotNull NominalShotDiagnostic diagnostic) {
         Intrinsics.checkNotNullParameter(diagnostic, "diagnostic");
         super();
         this.ballistics = ballistics;
         this.diagnostic = diagnostic;
      }

      // $VF: synthetic method
      public BallisticsResolution(VehicleShotPredictionService.ResolvedBallistics var1, NominalShotDiagnostic var2, int var3, DefaultConstructorMarker var4) {
         if ((var3 & 1) != 0) {
            var1 = null;
         }

         if ((var3 & 2) != 0) {
            var2 = NominalShotDiagnostic.NONE;
         }

         this(var1, var2);
      }

      @Nullable
      public final VehicleShotPredictionService.ResolvedBallistics getBallistics() {
         return this.ballistics;
      }

      @NotNull
      public final NominalShotDiagnostic getDiagnostic() {
         return this.diagnostic;
      }

      @Nullable
      public final VehicleShotPredictionService.ResolvedBallistics component1() {
         return this.ballistics;
      }

      @NotNull
      public final NominalShotDiagnostic component2() {
         return this.diagnostic;
      }

      @NotNull
      public final VehicleShotPredictionService.BallisticsResolution copy(
         @Nullable VehicleShotPredictionService.ResolvedBallistics ballistics, @NotNull NominalShotDiagnostic diagnostic
      ) {
         Intrinsics.checkNotNullParameter(diagnostic, "diagnostic");
         return new VehicleShotPredictionService.BallisticsResolution(ballistics, diagnostic);
      }

      // $VF: synthetic method
      public static VehicleShotPredictionService.BallisticsResolution copy$default(
         VehicleShotPredictionService.BallisticsResolution var0,
         VehicleShotPredictionService.ResolvedBallistics var1,
         NominalShotDiagnostic var2,
         int var3,
         Object var4
      ) {
         if ((var3 & 1) != 0) {
            var1 = var0.ballistics;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.diagnostic;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "BallisticsResolution(ballistics=" + this.ballistics + ", diagnostic=" + this.diagnostic + ")";
      }

      @Override
      public int hashCode() {
         int result = this.ballistics == null ? 0 : this.ballistics.hashCode();
         return result * 31 + this.diagnostic.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleShotPredictionService.BallisticsResolution var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.ballistics, var2.ballistics) ? false : this.diagnostic == var2.diagnostic;
         }
      }

      public BallisticsResolution() {
         this(null, null, 3, null);
      }
   }

      private static final class ResolvedBallistics {
      @NotNull
      private final ResourceLocation projectileTypeId;
      @Nullable
      private final ResourceLocation projectileProfileId;
      private final int projectileLife;

      public ResolvedBallistics(@NotNull ResourceLocation projectileTypeId, @Nullable ResourceLocation projectileProfileId, int projectileLife) {
         Intrinsics.checkNotNullParameter(projectileTypeId, "projectileTypeId");
         super();
         this.projectileTypeId = projectileTypeId;
         this.projectileProfileId = projectileProfileId;
         this.projectileLife = projectileLife;
      }

      @NotNull
      public final ResourceLocation getProjectileTypeId() {
         return this.projectileTypeId;
      }

      @Nullable
      public final ResourceLocation getProjectileProfileId() {
         return this.projectileProfileId;
      }

      public final int getProjectileLife() {
         return this.projectileLife;
      }

      @NotNull
      public final ResourceLocation component1() {
         return this.projectileTypeId;
      }

      @Nullable
      public final ResourceLocation component2() {
         return this.projectileProfileId;
      }

      public final int component3() {
         return this.projectileLife;
      }

      @NotNull
      public final VehicleShotPredictionService.ResolvedBallistics copy(
         @NotNull ResourceLocation projectileTypeId, @Nullable ResourceLocation projectileProfileId, int projectileLife
      ) {
         Intrinsics.checkNotNullParameter(projectileTypeId, "projectileTypeId");
         return new VehicleShotPredictionService.ResolvedBallistics(projectileTypeId, projectileProfileId, projectileLife);
      }

      // $VF: synthetic method
      public static VehicleShotPredictionService.ResolvedBallistics copy$default(
         VehicleShotPredictionService.ResolvedBallistics var0, ResourceLocation var1, ResourceLocation var2, int var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.projectileTypeId;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.projectileProfileId;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.projectileLife;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "ResolvedBallistics(projectileTypeId="
            + this.projectileTypeId
            + ", projectileProfileId="
            + this.projectileProfileId
            + ", projectileLife="
            + this.projectileLife
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.projectileTypeId.hashCode();
         result = result * 31 + (this.projectileProfileId == null ? 0 : this.projectileProfileId.hashCode());
         return result * 31 + Integer.hashCode(this.projectileLife);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleShotPredictionService.ResolvedBallistics var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.projectileTypeId, var2.projectileTypeId)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.projectileProfileId, var2.projectileProfileId) ? false : this.projectileLife == var2.projectileLife;
         }
      }
   }
}
