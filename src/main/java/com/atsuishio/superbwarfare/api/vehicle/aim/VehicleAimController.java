package com.atsuishio.superbwarfare.api.vehicle.aim;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.RocketMotorFlight;
import com.atsuishio.superbwarfare.api.projectile.VisiblePopulation;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleTransformSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleMuzzleFrame;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalBlockCollisionModel;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalMotionModel;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalOwnerKinematics;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalProjectileMotion;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalRelativeTrajectoryCache;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.VehicleRangeBallistics;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.VehicleShotPredictionService;
import com.atsuishio.superbwarfare.config.server.VehicleConfig;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.NominalBallisticsDescriptor;
import com.atsuishio.superbwarfare.data.gun.ShootPos;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.atsuishio.superbwarfare.item.gun.ProjectileFactoryKt;
import com.atsuishio.superbwarfare.network.AimPresentationTraceSample;
import com.atsuishio.superbwarfare.network.NetworkTelemetry;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.tools.VectorTool;
import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.ConcurrentHashMap.KeySetView;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Vector3d;

public final class VehicleAimController {
   @NotNull
   public static final VehicleAimController.Companion Companion = new VehicleAimController.Companion(null);
   @NotNull
   private final VehicleEntity vehicle;
   @NotNull
   private final EnumMap<VehicleAimChannel, VehicleAimSnapshot> snapshots;
   @NotNull
   private final VehicleAimPresentationTimeline clientPresentationTimeline;
   private int snapshotSequence;
   @NotNull
   private String clientPayload;
   @Nullable
   private Entity zoomController;
   private long zoomReceiptTick;
   private float opticalZoom;
   private float closeAimYawMultiplier;
   private float closeAimPitchMultiplier;
   private int turretGeometricZeroDistanceBlocks;
   @Nullable
   private Entity turretGeometricZeroController;
   private int turretGeometricZeroSeatIndex;
   @Nullable
   private VehicleAimProfile turretGeometricZeroProfile;
   @Nullable
   private VehicleFcsZeroState fcsZeroState;
   @Nullable
   private Entity fcsZeroController;
   @Nullable
   private VehicleAimProfile fcsZeroProfile;
   @Nullable
   private Level fcsZeroLevel;
   private long fcsZeroLastRequestSequence;
   private long fcsZeroRevision;
   private long fcsZeroContextEpoch;
   @NotNull
   private final VehicleGunStabilizerState turretStabilizer;
   @Nullable
   private VehicleTransformSnapshot turretStabilizerBase;
   @Nullable
   private VehicleAimController.StabilizerContext turretStabilizerContext;
   private long turretStabilizerTick;
   @NotNull
   private final VehicleGunStabilizerState stationStabilizer;
   @Nullable
   private Matrix4d stationStabilizerBase;
   @Nullable
   private VehicleAimController.StabilizerContext stationStabilizerContext;
   private long stationStabilizerTick;
   private double turretConvergenceRangeBlocks;
   private long turretConvergenceRangeTick;
   private static final KeySetView<Object, Boolean> stationFrameFaultReported = ConcurrentHashMap.newKeySet();
   private static final float TICKS_PER_SECOND = 20.0F;
   private static final float RELOAD_STOW_MIN_YAW_RATE_DPS = 225.0F;
   private static final float RELOAD_STOW_MIN_PITCH_RATE_DPS = 90.0F;
   private static final double MIN_DIRECTION_LENGTH_SQR = 1.0E-12;
   private static final double MAX_FCS_ZERO_RANGE_BLOCKS = 8192.0;
   private static final float LASE_STOP_MARGIN_DEGREES = 15.0F;
   private static final double LOCAL_YAW_TOLERANCE_DEGREES = 0.001;
   private static final float PITCH_LIMIT_EPSILON = 1.0E-4F;

   public VehicleAimController(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      super();
      this.vehicle = vehicle;
      this.snapshots = new EnumMap<>(VehicleAimChannel.class);
      this.clientPresentationTimeline = new VehicleAimPresentationTimeline();
      this.clientPayload = "";
      this.zoomReceiptTick = -100L;
      this.opticalZoom = 1.0F;
      this.closeAimYawMultiplier = 1.0F;
      this.closeAimPitchMultiplier = 1.0F;
      this.turretGeometricZeroDistanceBlocks = 100;
      this.turretGeometricZeroSeatIndex = -1;
      this.fcsZeroLastRequestSequence = -1L;
      this.turretStabilizer = new VehicleGunStabilizerState();
      this.turretStabilizerTick = Long.MIN_VALUE;
      this.stationStabilizer = new VehicleGunStabilizerState();
      this.stationStabilizerTick = Long.MIN_VALUE;
      this.turretConvergenceRangeBlocks = Double.NaN;
      this.turretConvergenceRangeTick = Long.MIN_VALUE;
   }

   public final void acceptOpticalZoom(@NotNull Entity player, float magnification) {
      Intrinsics.checkNotNullParameter(player, "player");
      if (!this.vehicle.level().isClientSide && this.controller(VehicleAimChannel.TURRET) == player) {
         this.zoomController = player;
         this.zoomReceiptTick = this.vehicle.level().getGameTime();
         this.opticalZoom = !Float.isInfinite(magnification) && !Float.isNaN(magnification) ? RangesKt.coerceIn(magnification, 1.0F, 24.0F) : 1.0F;
      }
   }

   public final boolean sightZoomed(@NotNull Entity controller) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      if (this.zoomController == controller) {
         long var2 = this.vehicle.level().getGameTime() - this.zoomReceiptTick;
         if ((0L <= var2 ? var2 < 41L : false) && this.opticalZoom > 1.0001F) {
            return true;
         }
      }

      return false;
   }

   @Nullable
   public final VehicleAimProfile profileFor(@Nullable Entity controller, @NotNull VehicleAimChannel channel) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      if (controller == null) {
         return null;
      } else {
         int seatIndex = this.vehicle.getSeatIndex(controller);
         if (seatIndex < 0) {
            return null;
         } else {
            int weaponIndex = this.vehicle.getSelectedWeapon(seatIndex);
            VehicleAimProfile var10000 = this.resolveProfile(seatIndex, weaponIndex);
            if (var10000 != null) {
               VehicleAimProfile var5 = var10000;
               int $i$a$_takeIf_VehicleAimController$profileFor$1 = 0;
               var10000 = var5.getChannel() == channel ? var5 : null;
            } else {
               var10000 = null;
            }

            return var10000;
         }
      }
   }

   public final boolean handles(@Nullable Entity controller, @NotNull VehicleAimChannel channel) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      return controller instanceof Player && this.profileFor(controller, channel) != null;
   }

   public final boolean capturesMouseInput(@NotNull Player controller) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      if (this.vehicle.level().isClientSide) {
         return false;
      } else {
         for (VehicleAimChannel channel : VehicleAimChannel.getEntries()) {
            if (this.controller(channel) == controller) {
               VehicleAimProfile var10000 = this.profileFor((Entity)controller, channel);
               if (var10000 != null) {
                  VehicleAimProfile profile = var10000;
                  if (profile.getDefaultMode() == VehicleAimMode.PLAYER_LOOK_AIM) {
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   public final void tickServer() {
      if (!this.vehicle.level().isClientSide) {
         if (this.vehicle.isWreck()) {
            this.resetTurretGeometricZeroState();
            clearFcsZeroState$default(this, false, 1, null);
            this.snapshots.clear();
            this.vehicle.setTurretYRotLock(0.0F);
            this.vehicle.publishVehicleAimSnapshots(VehicleAimSnapshots.encode(CollectionsKt.emptyList()));
         } else {
            this.snapshots.clear();
            boolean turretContextSeen = false;

            for (VehicleAimChannel channel : VehicleAimChannel.getEntries()) {
               if (this.vehicle.isVehicleAimChannelStowed(channel)) {
                  VehicleAimSnapshot var17 = this.stow(channel);
                  if (var17 != null) {
                     VehicleAimSnapshot it = var17;
                     int $i$a$_let_VehicleAimController$tickServer$1 = 0;
                     this.snapshots.put(channel, it);
                  }
               } else if (channel == VehicleAimChannel.TURRET && this.isTurretReloadStowed()) {
                  VehicleAimSnapshot var16 = this.slewToReloadStow();
                  if (var16 != null) {
                     VehicleAimSnapshot it = var16;
                     int $i$a$_let_VehicleAimController$tickServer$2 = 0;
                     this.snapshots.put(channel, it);
                  }
               } else {
                  Entity controller = this.controller(channel);
                  if (controller == null) {
                     VehicleAimProxy var14 = this.vehicle.vehicleAimProxy(channel);
                     if (var14 != null) {
                        VehicleAimProxy proxy = var14;
                        VehicleAimProfile var15 = this.resolveProfile(proxy.getSeatIndex(), proxy.getWeaponIndex());
                        if (var15 != null) {
                           VehicleAimProfile proxyProfile = var15;
                           if (proxyProfile.getChannel() == channel && proxyProfile.getDefaultMode() != VehicleAimMode.INACTIVE) {
                              this.snapshots
                                 .put(
                                    channel, this.updateChannel((Entity)proxy.getOperator(), proxy.getSeatIndex(), proxy.getWeaponIndex(), proxyProfile, proxy)
                                 );
                           }
                        }
                     }
                  } else if (controller instanceof Player) {
                     int seatIndex = this.vehicle.getSeatIndex(controller);
                     if (seatIndex >= 0) {
                        int weaponIndex = this.vehicle.getSelectedWeapon(seatIndex);
                        VehicleAimProfile var10000 = this.resolveProfile(seatIndex, weaponIndex);
                        if (var10000 != null) {
                           VehicleAimProfile profile = var10000;
                           if (profile.getChannel() == channel) {
                              if (channel == VehicleAimChannel.TURRET) {
                                 if (profile.getDefaultMode() == VehicleAimMode.PLAYER_LOOK_AIM && this.vehicle.resolveVehicleFlightStrategy() == null) {
                                    turretContextSeen = true;
                                    this.syncTurretGeometricZeroContext(controller, seatIndex, weaponIndex, profile);
                                    this.syncFcsZeroContext(controller, seatIndex, weaponIndex, profile);
                                 } else {
                                    this.resetTurretGeometricZeroState();
                                    clearFcsZeroState$default(this, false, 1, null);
                                 }
                              }

                              this.snapshots.put(channel, updateChannel$default(this, controller, seatIndex, weaponIndex, profile, null, 16, null));
                           }
                        }
                     }
                  }
               }
            }

            if (!turretContextSeen) {
               this.resetTurretGeometricZeroState();
               clearFcsZeroState$default(this, false, 1, null);
            }

            this.ensurePassiveParentTurretSnapshot();
            this.publishPassiveStampedFlightChannels();
            VehicleEntity var18 = this.vehicle;
            Collection var10001 = this.snapshots.values();
            Intrinsics.checkNotNullExpressionValue(var10001, "<get-values>(...)");
            var18.publishVehicleAimSnapshots(VehicleAimSnapshots.encode(var10001));
         }
      }
   }

   public final void onPassengerRemoved(@NotNull Entity passenger) {
      Intrinsics.checkNotNullParameter(passenger, "passenger");
      if (this.controller(VehicleAimChannel.TURRET) == passenger || this.turretGeometricZeroController == passenger || this.fcsZeroController == passenger) {
         this.resetTurretGeometricZeroState();
         clearFcsZeroState$default(this, false, 1, null);
      }

      this.publishRemainingContextBaselines();
   }

   public final void onControlContextChanged(@NotNull Entity controller) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      if (this.controller(VehicleAimChannel.TURRET) == controller || this.turretGeometricZeroController == controller || this.fcsZeroController == controller) {
         this.resetTurretGeometricZeroState();
         clearFcsZeroState$default(this, false, 1, null);
      }

      publishContextTransitionBaseline$default(this, controller, null, 2, null);
   }

   public final boolean setGeometricZeroDistance(@Nullable Entity controller, int requestedDistanceBlocks) {
      if (!VehicleAimProfile.Companion.isSupportedGeometricZeroDistance(requestedDistanceBlocks)) {
         return false;
      } else {
         VehicleAimController.LiveTurretContext var10000 = this.resolveLiveTurretContext(controller);
         if (var10000 == null) {
            return false;
         } else {
            VehicleAimController.LiveTurretContext context = var10000;
            this.syncTurretGeometricZeroContext(context.getController(), context.getSeatIndex(), context.getWeaponIndex(), context.getProfile());
            if (VehicleLaserRangefinder.INSTANCE.enabled(this.vehicle, context.getSeatIndex(), context.getWeaponIndex())) {
               return false;
            } else {
               this.turretGeometricZeroDistanceBlocks = requestedDistanceBlocks;
               return true;
            }
         }
      }
   }

   public final int geometricZeroDistanceBlocks() {
      return this.turretGeometricZeroDistanceBlocks;
   }

   @NotNull
   public final VehicleFcsZeroState requestFcsZero(@Nullable Entity controller, long requestSequence) {
      Object var10000 = this.beginFcsZero(controller, requestSequence, false).join();
      Intrinsics.checkNotNullExpressionValue(var10000, "join(...)");
      return (VehicleFcsZeroState)var10000;
   }

   @NotNull
   public final CompletableFuture<VehicleFcsZeroState> requestFcsZeroAsync(@Nullable Entity controller, long requestSequence) {
      return this.beginFcsZero(controller, requestSequence, true);
   }

   private final CompletableFuture<VehicleFcsZeroState> beginFcsZero(Entity controller, long requestSequence, boolean savedTerrain) {
      VehicleAimController.LiveTurretContext context = this.resolveLiveTurretContext(controller);
      if (requestSequence < 0L || context == null) {
         VehicleFcsZeroState.Companion var28 = VehicleFcsZeroState.Companion;
         UUID var10001 = this.vehicle.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
         CompletableFuture var16 = beginFcsZero$done(
            var28.inactive(var10001, this.fcsZeroRevision, this.fcsZeroContextEpoch, this.vehicle.level().getGameTime(), requestSequence)
         );
         Intrinsics.checkNotNullExpressionValue(var16, "beginFcsZero$done(...)");
         return var16;
      } else if (requestSequence <= this.fcsZeroLastRequestSequence) {
         CompletableFuture var27 = beginFcsZero$done(this.fcsZeroState());
         Intrinsics.checkNotNullExpressionValue(var27, "beginFcsZero$done(...)");
         return var27;
      } else {
         this.fcsZeroLastRequestSequence = requestSequence;
         this.clearFcsZeroState(true);
         this.fcsZeroController = context.getController();
         this.fcsZeroProfile = context.getProfile();
         this.fcsZeroLevel = this.vehicle.level();
         if (!VehicleLaserRangefinder.INSTANCE.enabled(this.vehicle, context.getSeatIndex(), context.getWeaponIndex())) {
            CompletableFuture var26 = beginFcsZero$done(publishFcsResult$default(this, context, VehicleFcsZeroStatus.UNSUPPORTED, null, null, null, 28, null));
            Intrinsics.checkNotNullExpressionValue(var26, "beginFcsZero$done(...)");
            return var26;
         } else {
            Level muzzle = this.vehicle.level();
            ServerLevel var10000 = muzzle instanceof ServerLevel ? (ServerLevel)muzzle : null;
            if ((muzzle instanceof ServerLevel ? (ServerLevel)muzzle : null) == null) {
               CompletableFuture var25 = beginFcsZero$done(
                  publishFcsResult$default(this, context, VehicleFcsZeroStatus.UNSUPPORTED, null, null, null, 28, null)
               );
               Intrinsics.checkNotNullExpressionValue(var25, "beginFcsZero$done(...)");
               return var25;
            } else {
               ServerLevel level = var10000;
               VehicleAimCameraRay var19 = this.vehicle.resolveVehicleAimCameraRay(context.getController(), VehicleAimChannel.TURRET, 1.0F);
               if (var19 == null) {
                  CompletableFuture var24 = beginFcsZero$done(
                     publishFcsResult$default(this, context, VehicleFcsZeroStatus.UNSUPPORTED, null, null, null, 28, null)
                  );
                  Intrinsics.checkNotNullExpressionValue(var24, "beginFcsZero$done(...)");
                  return var24;
               } else {
                  VehicleAimCameraRay ray = var19;
                  VehicleMuzzleFrame epoch = this.vehicle.resolveMuzzleFrame(context.getController(), 1.0F);
                  if (epoch != null) {
                     int $i$a$_takeIf_VehicleAimController$beginFcsZero$muzzle$1 = 0;
                     VehicleMuzzleFrame var10 = Intrinsics.areEqual(
                           epoch.getWeaponName(), this.vehicle.getGunName(context.getSeatIndex(), context.getWeaponIndex())
                        )
                        ? epoch
                        : null;
                     if (var10 != null) {
                        if (this.finite(var10.getPosition()) && this.finite(var10.getDirection()) && !(var10.getDirection().lengthSqr() <= 1.0E-12)) {
                           publishFcsResult$default(this, context, VehicleFcsZeroStatus.INACTIVE, null, null, null, 28, null);
                           long epochx = this.fcsZeroContextEpoch;
                           VehicleTransformSnapshot base = this.vehicle.getTurretBaseTransformSnapshot(1.0F);
                           NominalShotSnapshot snapshot = this.buildFcsNominalSnapshot(context, var10, level);
                           boolean directLineZero = snapshot == null && this.supportsDirectLineRangeZero(context, var10, level);
                           if (snapshot == null && !directLineZero) {
                              CompletableFuture var23 = beginFcsZero$done(
                                 publishFcsResult$default(this, context, VehicleFcsZeroStatus.UNSUPPORTED, null, null, null, 28, null)
                              );
                              Intrinsics.checkNotNullExpressionValue(var23, "beginFcsZero$done(...)");
                              return var23;
                           }

                           CompletableFuture measurement = savedTerrain
                              ? VehicleLaserRangefinder.measureAsync$default(
                                 VehicleLaserRangefinder.INSTANCE, level, this.vehicle, ray.getOrigin(), ray.getDirection(), 8192.0, false, 32, null
                              )
                              : CompletableFuture.completedFuture(
                                 VehicleLaserRangefinder.INSTANCE.measure(level, this.vehicle, ray.getOrigin(), ray.getDirection(), 8192.0)
                              );
                           Executor serverExecutor = VehicleAimController::beginFcsZero$lambda$4;
                           CompletableFuture var22 = measurement.thenApplyAsync(VehicleAimController::beginFcsZero$lambda$6, serverExecutor);
                           Intrinsics.checkNotNullExpressionValue(var22, "thenApplyAsync(...)");
                           return var22;
                        }

                        CompletableFuture var21 = beginFcsZero$done(
                           publishFcsResult$default(this, context, VehicleFcsZeroStatus.UNSUPPORTED, null, null, null, 28, null)
                        );
                        Intrinsics.checkNotNullExpressionValue(var21, "beginFcsZero$done(...)");
                        return var21;
                     }
                  }

                  CompletableFuture var20 = beginFcsZero$done(
                     publishFcsResult$default(this, context, VehicleFcsZeroStatus.UNSUPPORTED, null, null, null, 28, null)
                  );
                  Intrinsics.checkNotNullExpressionValue(var20, "beginFcsZero$done(...)");
                  return var20;
               }
            }
         }
      }
   }

   private final VehicleFcsZeroState solveDirectLineFcsRange(
      VehicleAimController.LiveTurretContext context, VehicleAimCameraRay ray, VehicleTransformSnapshot base, double measuredRange
   ) {
      if (!Double.isInfinite(measuredRange) && !Double.isNaN(measuredRange) && !(measuredRange <= 1.0E-12) && !(measuredRange > 8192.0)) {
         Vec3 target = ray.pointAt(measuredRange);
         Vec3 var10001 = ray.getDirection().normalize();
         Intrinsics.checkNotNullExpressionValue(var10001, "normalize(...)");
         Vec3 local = base.worldDirectionToLocal(var10001);
         VehicleAimMath.DirectionAngles angles = VehicleAimMath.INSTANCE.directionAngles(local.x, local.y, local.z);
         if (!this.isLaseDirectionAdmissible(context.getProfile(), angles.getYaw(), angles.getPitch())) {
            return publishFcsResult$default(this, context, VehicleFcsZeroStatus.NO_SOLUTION, measuredRange, null, base, 8, null);
         } else {
            boolean validTarget = this.finite(target);
            return validTarget
               ? this.publishFcsResult(context, VehicleFcsZeroStatus.SOLUTION, measuredRange, 0.0, base)
               : publishFcsResult$default(this, context, VehicleFcsZeroStatus.NO_SOLUTION, measuredRange, null, base, 8, null);
         }
      } else {
         return publishFcsResult$default(this, context, VehicleFcsZeroStatus.NO_SOLUTION, measuredRange, null, null, 24, null);
      }
   }

   private final VehicleFcsZeroState solveFcsRange(
      VehicleAimController.LiveTurretContext context,
      VehicleAimCameraRay ray,
      VehicleMuzzleFrame muzzle,
      VehicleTransformSnapshot base,
      NominalShotSnapshot snapshot,
      double measuredRange
   ) {
      if (!Double.isInfinite(measuredRange) && !Double.isNaN(measuredRange) && !(measuredRange <= 1.0E-12) && !(measuredRange > 8192.0)) {
         Vec3 target = ray.pointAt(measuredRange);
         Vec3 var10000 = this.solveRangeDirection(context, snapshot, base, target);
         if (var10000 == null) {
            return publishFcsResult$default(this, context, VehicleFcsZeroStatus.NO_SOLUTION, measuredRange, null, base, 8, null);
         } else {
            Vec3 solution = var10000;
            Vec3 raw = target.subtract(muzzle.getPosition());
            float rawPitch = VehicleAimMath.INSTANCE.directionAngles(raw.x, raw.y, raw.z).getPitch();
            float solvedPitch = VehicleAimMath.INSTANCE.directionAngles(solution.x, solution.y, solution.z).getPitch();
            return this.publishFcsResult(context, VehicleFcsZeroStatus.SOLUTION, measuredRange, (double)(rawPitch - solvedPitch), base);
         }
      } else {
         return publishFcsResult$default(this, context, VehicleFcsZeroStatus.NO_SOLUTION, measuredRange, null, null, 24, null);
      }
   }

   private final boolean isLaseDirectionAdmissible(VehicleAimProfile profile, float localYaw, float localPitch) {
      boolean yawAdmissible = VehicleAimMath.INSTANCE.isFullYawRange(profile.getMinYaw(), profile.getMaxYaw())
         || localYaw >= profile.getMinYaw() - 15.0F && localYaw <= profile.getMaxYaw() + 15.0F;
      float minPitchBound = Math.min(profile.getMinPitch() - 15.0F, -45.0F);
      float maxPitchBound = Math.max(profile.getMaxPitch() + 15.0F, 45.0F);
      return yawAdmissible && (minPitchBound <= localPitch ? localPitch <= maxPitchBound : false);
   }

   private final Vec3 solveRangeDirection(
      VehicleAimController.LiveTurretContext context, NominalShotSnapshot snapshot, VehicleTransformSnapshot base, Vec3 target
   ) {
      VehicleRangeBallistics.Solution var5 = VehicleRangeBallistics.INSTANCE.solve(snapshot, target, VehicleAimController::solveRangeDirection$lambda$7);
      return var5 != null ? var5.getDirection() : null;
   }

   @NotNull
   public final VehicleFcsZeroState fcsZeroState() {
      VehicleFcsZeroState var10000 = this.fcsZeroState;
      if (this.fcsZeroState == null) {
         VehicleFcsZeroState.Companion var1 = VehicleFcsZeroState.Companion;
         UUID var10001 = this.vehicle.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
         var10000 = var1.inactive(var10001, this.fcsZeroRevision, this.fcsZeroContextEpoch, this.vehicle.level().getGameTime(), this.fcsZeroLastRequestSequence);
      }

      return var10000;
   }

   public final void onWeaponContextChanged(@NotNull Entity controller, int seatIndex, int previousWeaponIndex, int selectedWeaponIndex) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      clearFcsZeroState$default(this, false, 1, null);
      VehicleAimProfile previousProfile = this.resolveProfile(seatIndex, previousWeaponIndex);
      VehicleAimProfile selectedProfile = this.resolveProfile(seatIndex, selectedWeaponIndex);
      if (controller instanceof Player
         && this.vehicle.getSeatIndex(controller) == seatIndex
         && this.vehicle.getSelectedWeapon(seatIndex) == selectedWeaponIndex
         && previousProfile != null
         && selectedProfile != null
         && this.sharesPhysicalAimSemantics(previousProfile, selectedProfile)
         && this.controller(selectedProfile.getChannel()) == controller) {
         this.syncTurretGeometricZeroContext(controller, seatIndex, selectedWeaponIndex, selectedProfile);
         VehicleAimSnapshot var10000 = this.snapshots.get(selectedProfile.getChannel());
         if (var10000 != null) {
            VehicleAimSnapshot var8 = var10000;
            int $i$a$_takeIf_VehicleAimController$onWeaponContextChanged$previousSnapshot$1 = 0;
            var10000 = var8.getSeatIndex() == seatIndex && var8.getSelectedWeaponIndex() == previousWeaponIndex ? var8 : null;
         } else {
            var10000 = null;
         }

         VehicleAimSnapshot previousSnapshot = var10000;
         this.publishContextTransitionBaseline(controller, previousSnapshot);
      } else {
         this.onControlContextChanged(controller);
      }
   }

   public final void consumeClient(@Nullable String payload, float receiptPartialTicks) {
      if (this.vehicle.level().isClientSide && !Intrinsics.areEqual(payload, this.clientPayload)) {
         NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "aim.snapshot.received", 0, 0, 0, 0, 0L, 62, null);
         recordClientAimTrace$default(this, "RECEIVED", null, "PAYLOAD_RECEIVED", 0, 10, null);
         String var10001 = payload;
         if (payload == null) {
            var10001 = "";
         }

         this.clientPayload = var10001;
         List decoded = VehicleAimSnapshots.decodeStrict(payload);
         if (decoded == null) {
            NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "aim.snapshot.rejected", 0, 0, 0, 0, 0L, 62, null);
            recordClientAimTrace$default(this, "REJECTED", null, "MALFORMED", 0, 10, null);
         } else {
            NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "aim.snapshot.decoded", decoded.size(), 0, 0, 0, 0L, 60, null);
            if (decoded.isEmpty()) {
               this.snapshots.clear();
               this.clientPresentationTimeline.clear();
               this.applyClientActuals();
               recordClientAimTrace$default(this, "REJECTED", null, "EMPTY_RESET", 0, 10, null);
            } else {
               Iterable $this$forEach$iv = decoded;
               int $i$f$forEach = 0;

               for (Object element$iv : $this$forEach$iv) {
                  VehicleAimSnapshot it = (VehicleAimSnapshot)element$iv;
                  int $i$a$_forEach_VehicleAimController$consumeClient$1 = 0;
                  recordClientAimTrace$default(this, "DECODED", it, "DECODED_PAYLOAD", 0, 8, null);
               }

               Iterable var14 = decoded;
               EnumSet var10000 = EnumSet.noneOf(VehicleAimChannel.class);
               Intrinsics.checkNotNullExpressionValue(var10000, "noneOf(...)");
               var destination$iv = var10000;
               int $i$f$mapTo = 0;

               for (Object item$iv : var14) {
                  VehicleAimSnapshot var10 = (VehicleAimSnapshot)item$iv;
                  int $i$a$_mapTo_VehicleAimController$consumeClient$activeChannels$1 = 0;
                  destination$iv.add(var10.getChannel());
               }

               EnumSet activeChannels = (EnumSet)destination$iv;
               var $this$none$iv = decoded;
               int $i$f$none = 0;
               boolean var43;
               if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                  var43 = true;
               } else {
                  Iterator var25 = $this$none$iv.iterator();

                  while (true) {
                     if (!var25.hasNext()) {
                        var43 = true;
                        break;
                     }

                     Object element$iv = var25.next();
                     VehicleAimSnapshot it = (VehicleAimSnapshot)element$iv;
                     int $i$a$_none_VehicleAimController$consumeClient$2 = 0;
                     if (this.clientPresentationTimeline.canAccept(it)) {
                        var43 = false;
                        break;
                     }
                  }
               }

               if (!var43) {
                  this.clientPresentationTimeline.retainChannels(activeChannels);
                  Iterable $this$forEach$ivx = (Iterable)VehicleAimChannel.getEntries();
                  int $i$f$forEachx = 0;

                  for (Object element$iv : $this$forEach$ivx) {
                     VehicleAimChannel channel = (VehicleAimChannel)element$iv;
                     int $i$a$_forEach_VehicleAimController$consumeClient$4 = 0;
                     if (!activeChannels.contains(channel)) {
                        this.snapshots.remove(channel);
                     }
                  }

                  Iterable $this$forEach$ivxx = decoded;
                  int $i$f$forEachxx = 0;

                  for (Object element$ivx : $this$forEach$ivxx) {
                     VehicleAimSnapshot it = (VehicleAimSnapshot)element$ivx;
                     int $i$a$_forEach_VehicleAimController$consumeClient$5 = 0;
                     if (!this.clientPresentationTimeline.canAccept(it)) {
                        NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "aim.snapshot.rejected", 0, 0, 0, 0, 0L, 62, null);
                        recordClientAimTrace$default(this, "REJECTED", it, "STALE_OR_REORDERED", 0, 8, null);
                     } else {
                        this.clientPresentationTimeline
                           .rebindCompatibleContext(
                              it.getChannel(),
                              it.getSeatIndex(),
                              it.getSelectedWeaponIndex(),
                              it.getMode(),
                              this.vehicle.tickCount,
                              VehicleAimController::consumeClient$lambda$15$lambda$14
                           );
                        if (this.clientPresentationTimeline
                           .offer(
                              it,
                              this.vehicle.tickCount,
                              receiptPartialTicks,
                              this.clientHullBasis(it.getChannel()),
                              this.clientHullPitchBasis(it.getChannel())
                           )) {
                           this.snapshots.put(it.getChannel(), it);
                           NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "aim.snapshot.admitted", 0, 0, 0, 0, 0L, 62, null);
                           this.recordClientAimTrace("ADMITTED", it, "ADMITTED", this.getClientPresentationEpoch$superbwarfare());
                        } else {
                           NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "aim.snapshot.rejected", 0, 0, 0, 0, 0L, 62, null);
                           recordClientAimTrace$default(this, "REJECTED", it, "TIMELINE_REJECTED", 0, 8, null);
                        }
                     }
                  }

                  this.applyClientActuals();
               } else {
                  Iterable $this$forEach$ivx = decoded;
                  int $i$f$forEachx = 0;

                  for (Object element$ivxx : $this$forEach$ivx) {
                     VehicleAimSnapshot it = (VehicleAimSnapshot)element$ivxx;
                     int $i$a$_forEach_VehicleAimController$consumeClient$3 = 0;
                     NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "aim.snapshot.rejected", 0, 0, 0, 0, 0L, 62, null);
                     recordClientAimTrace$default(this, "REJECTED", it, "STALE_OR_REORDERED", 0, 8, null);
                  }
               }
            }
         }
      }
   }

   // $VF: synthetic method
   public static void consumeClient$default(VehicleAimController var0, String var1, float var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = 0.0F;
      }

      var0.consumeClient(var1, var2);
   }

   private final float clientHullBasis(VehicleAimChannel channel) {
      return channel == VehicleAimChannel.TURRET && this.vehicle.resolveVehicleFlightStrategy() == null ? this.vehicle.getServerYaw() : Float.NaN;
   }

   private final float clientHullPitchBasis(VehicleAimChannel channel) {
      return channel == VehicleAimChannel.TURRET && this.groundHullBasis() ? this.vehicle.getServerPitch() : Float.NaN;
   }

   private final boolean groundHullBasis() {
      return this.vehicle.resolveVehicleFlightStrategy() == null && this.vehicle.getEngineInfo() instanceof EngineInfo.Wheel;
   }

   public final void serverHullBasisAfterServo$superbwarfare() {
      if (!this.vehicle.level().isClientSide && this.vehicle.resolveVehicleFlightStrategy() == null) {
         this.vehicle.setServerYaw(this.vehicle.getYRot());
         if (this.groundHullBasis()) {
            this.vehicle.setServerPitch(this.vehicle.getXRot());
         }
      }
   }

   private final void recordClientAimTrace(String stage, VehicleAimSnapshot snapshot, String reason, int epoch) {
      if (NetworkTelemetry.INSTANCE.isAimPresentationTraceEnabled()) {
         int var5;
         NetworkTelemetry var10000;
         AimPresentationTraceSample var10001;
         int var10004;
         label70: {
            var10000 = NetworkTelemetry.INSTANCE;
            var10001 = new AimPresentationTraceSample;
            var10004 = this.vehicle.getId();
            if (snapshot != null) {
               VehicleAimChannel var10007 = snapshot.getChannel();
               if (var10007 != null) {
                  var5 = var10007.ordinal();
                  break label70;
               }
            }

            var5 = -1;
         }

         var10001./* $VF: Unable to resugar constructor */<init>(
            stage,
            var10004,
            this.vehicle.tickCount,
            0,
            var5,
            snapshot != null ? snapshot.getSeatIndex() : -1,
            snapshot != null ? snapshot.getSelectedWeaponIndex() : -1,
            snapshot != null ? snapshot.getSequence() : -1,
            snapshot != null ? snapshot.getSequence() : -1,
            snapshot != null ? snapshot.getServerTick() : -1L,
            snapshot != null ? snapshot.getServerTick() : -1.0,
            epoch,
            reason,
            false,
            false,
            false,
            false,
            1.0F,
            snapshot != null,
            snapshot != null ? snapshot.getActualYaw() : 0.0F,
            snapshot != null ? snapshot.getActualPitch() : 0.0F,
            snapshot != null ? snapshot.getActualYaw() : 0.0F,
            snapshot != null ? snapshot.getActualPitch() : 0.0F
         );
         var10000.recordAimPresentationTrace(var10001);
      }
   }

   // $VF: synthetic method
   static void recordClientAimTrace$default(VehicleAimController var0, String var1, VehicleAimSnapshot var2, String var3, int var4, int var5, Object var6) {
      if ((var5 & 2) != 0) {
         var2 = null;
      }

      if ((var5 & 8) != 0) {
         var4 = var0.getClientPresentationEpoch$superbwarfare();
      }

      var0.recordClientAimTrace(var1, var2, var3, var4);
   }

   @Nullable
   public final VehicleAimPresentationSample resolveClientPresentationAt$superbwarfare(
      @NotNull VehicleAimChannel channel, int seatIndex, int weaponIndex, double serverTick
   ) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      return this.clientPresentationTimeline.resolveAt(channel, seatIndex, weaponIndex, serverTick);
   }

   @Nullable
   public final VehicleAimPresentationSample resolveLatestClientPresentation$superbwarfare(
      @NotNull VehicleAimChannel channel,
      int seatIndex,
      int weaponIndex,
      float partialTicks,
      double presentationServerTick,
      float presentedHullYaw,
      float presentedHullPitch,
      float presentedHullRoll,
      float turretCustomPitch
   ) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      return this.clientPresentationTimeline
         .resolveLatest(
            channel,
            seatIndex,
            weaponIndex,
            partialTicks,
            this.vehicle.tickCount,
            presentationServerTick,
            presentedHullYaw,
            presentedHullPitch,
            presentedHullRoll,
            turretCustomPitch
         );
   }

   // $VF: synthetic method
   public static VehicleAimPresentationSample resolveLatestClientPresentation$superbwarfare$default(
      VehicleAimController var0,
      VehicleAimChannel var1,
      int var2,
      int var3,
      float var4,
      double var5,
      float var7,
      float var8,
      float var9,
      float var10,
      int var11,
      Object var12
   ) {
      if ((var11 & 32) != 0) {
         var7 = Float.NaN;
      }

      if ((var11 & 64) != 0) {
         var8 = Float.NaN;
      }

      if ((var11 & 128) != 0) {
         var9 = 0.0F;
      }

      if ((var11 & 256) != 0) {
         var10 = 0.0F;
      }

      return var0.resolveLatestClientPresentation$superbwarfare(var1, var2, var3, var4, var5, var7, var8, var9, var10);
   }

   @Nullable
   public final VehicleAimPresentationSample resolveClientChannelPresentationAt$superbwarfare(@NotNull VehicleAimChannel channel, double serverTick) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      return this.clientPresentationTimeline.resolveChannelAt(channel, serverTick);
   }

   @Nullable
   public final VehicleAimPresentationSample resolveLatestClientChannelPresentation$superbwarfare(
      @NotNull VehicleAimChannel channel,
      float partialTicks,
      double presentationServerTick,
      float presentedHullYaw,
      float presentedHullPitch,
      float presentedHullRoll,
      float turretCustomPitch
   ) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      return this.clientPresentationTimeline
         .resolveLatestChannel(
            channel, partialTicks, this.vehicle.tickCount, presentationServerTick, presentedHullYaw, presentedHullPitch, presentedHullRoll, turretCustomPitch
         );
   }

   // $VF: synthetic method
   public static VehicleAimPresentationSample resolveLatestClientChannelPresentation$superbwarfare$default(
      VehicleAimController var0, VehicleAimChannel var1, float var2, double var3, float var5, float var6, float var7, float var8, int var9, Object var10
   ) {
      if ((var9 & 8) != 0) {
         var5 = Float.NaN;
      }

      if ((var9 & 16) != 0) {
         var6 = Float.NaN;
      }

      if ((var9 & 32) != 0) {
         var7 = 0.0F;
      }

      if ((var9 & 64) != 0) {
         var8 = 0.0F;
      }

      return var0.resolveLatestClientChannelPresentation$superbwarfare(var1, var2, var3, var5, var6, var7, var8);
   }

   public final boolean rebindCompatibleClientPresentation$superbwarfare(
      @NotNull VehicleAimChannel channel,
      int seatIndex,
      int selectedWeaponIndex,
      @NotNull VehicleAimMode mode,
      @NotNull Function1<? super Integer, Boolean> compatible
   ) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      Intrinsics.checkNotNullParameter(mode, "mode");
      Intrinsics.checkNotNullParameter(compatible, "compatible");
      return this.clientPresentationTimeline.rebindCompatibleContext(channel, seatIndex, selectedWeaponIndex, mode, this.vehicle.tickCount, compatible);
   }

   public final int getClientPresentationEpoch$superbwarfare() {
      return this.clientPresentationTimeline.getEpoch();
   }

   public final void clearClientPresentation$superbwarfare() {
      this.clientPayload = "";
      this.clientPresentationTimeline.clear();
   }

   public final void beginClientControllerEpoch$superbwarfare(@NotNull Set<? extends VehicleAimChannel> changedChannels) {
      Intrinsics.checkNotNullParameter(changedChannels, "changedChannels");
      this.clientPresentationTimeline.beginControllerEpoch(changedChannels);
   }

   @Nullable
   public final VehicleAimSnapshot snapshot(int seatIndex, int weaponIndex) {
      Collection var10000 = this.snapshots.values();
      Intrinsics.checkNotNullExpressionValue(var10000, "<get-values>(...)");
      Iterable $this$firstOrNull$iv = var10000;
      int $i$f$firstOrNull = 0;
      Iterator var5 = $this$firstOrNull$iv.iterator();

      while (true) {
         if (!var5.hasNext()) {
            var10000 = null;
            break;
         }

         Object element$iv = var5.next();
         VehicleAimSnapshot it = (VehicleAimSnapshot)element$iv;
         int $i$a$_firstOrNull_VehicleAimController$snapshot$1 = 0;
         if (it.getSeatIndex() == seatIndex && it.getSelectedWeaponIndex() == weaponIndex) {
            var10000 = (Collection)element$iv;
            break;
         }
      }

      return (VehicleAimSnapshot)var10000;
   }

   @Nullable
   public final VehicleAimSnapshot snapshot(@NotNull VehicleAimChannel channel) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      return this.snapshots.get(channel);
   }

   private final VehicleAimSnapshot updateChannel(Entity controller, int seatIndex, int weaponIndex, VehicleAimProfile profile, VehicleAimProxy proxy) {
      VehicleAimMode mode = profile.getDefaultMode();
      if (mode == VehicleAimMode.INACTIVE) {
         if (profile.getSnapToNeutralWhenInactive()) {
            this.setInactiveNeutral(profile);
         }

         boolean parentedToTurret = this.usesTurretParentYawFrame(profile);
         float parentYaw = parentedToTurret ? Mth.wrapDegrees(this.vehicle.getTurretYRot()) : 0.0F;
         float neutralLocalYaw = VehicleAimMath.INSTANCE.applyYawRange(profile.getNeutralYaw(), profile.getMinYaw(), profile.getMaxYaw());
         float neutralWorldYaw = this.toPassengerWorldYaw(neutralLocalYaw, parentedToTurret, parentYaw);
         float actualYaw = this.actualYaw(profile.getChannel());
         float actualPitch = this.actualPitch(profile.getChannel());
         return this.snapshot(
            profile.getChannel(),
            seatIndex,
            weaponIndex,
            mode,
            neutralWorldYaw,
            profile.getNeutralPitch(),
            actualYaw,
            actualPitch,
            Math.abs(Mth.wrapDegrees(actualYaw - neutralWorldYaw)) <= profile.getLockToleranceDegrees()
               && Math.abs(actualPitch - profile.getNeutralPitch()) <= profile.getLockToleranceDegrees()
         );
      } else {
         Vec3 var10000;
         label318: {
            if (proxy != null) {
               var10000 = proxy.getDirection();
               if (var10000 != null) {
                  break label318;
               }
            }

            var10000 = profile.getChannel() == VehicleAimChannel.TURRET && this.vehicle.resolveVehicleFlightStrategy() == null
               ? Companion.serverAimLook$superbwarfare(controller)
               : controller.getViewVector(1.0F);
         }

         Vec3 rawDesired = var10000;
         boolean hasFcs = proxy == null
            && profile.getChannel() == VehicleAimChannel.TURRET
            && VehicleLaserRangefinder.INSTANCE.enabled(this.vehicle, seatIndex, weaponIndex)
            && this.vehicle.resolveVehicleFlightStrategy() == null;
         if (hasFcs) {
            Intrinsics.checkNotNull(rawDesired);
            var10000 = this.resolveFcsDesiredDirection(controller, seatIndex, weaponIndex, profile, rawDesired);
         } else {
            var10000 = null;
         }

         Vec3 fcsDesired = var10000;
         if (fcsDesired != null) {
            var10000 = null;
         } else if (proxy != null) {
            var10000 = this.resolveProxyConvergenceDirection(proxy, profile);
         } else {
            var10000 = this.resolveSightConvergenceDirection(controller, profile);
            if (var10000 == null) {
               var10000 = this.resolveHelicopterStationConvergence(controller, seatIndex, profile);
            }
         }

         Vec3 convergedDesired = var10000;
         var10000 = fcsDesired;
         if (fcsDesired == null) {
            var10000 = convergedDesired;
            if (convergedDesired == null) {
               var10000 = rawDesired;
            }
         }

         Vec3 desired = var10000;
         float laidRangeBlocks = (fcsDesired != null || convergedDesired != null) && this.turretConvergenceRangeTick == this.vehicle.level().getGameTime()
            ? (float)this.turretConvergenceRangeBlocks
            : Float.NaN;
         boolean stationLocal = profile.getDirectionFrame() == VehicleAimDirectionFrame.PASSENGER_STATION_LOCAL;
         Matrix4d stationBase = stationLocal ? this.vehicle.getPassengerStationAimBase(1.0F) : null;
         VehicleAimMath.DirectionAngles var78;
         if (stationBase != null) {
            int $i$a$_let_VehicleAimController$updateChannel$stationAngles$1 = 0;
            Intrinsics.checkNotNull(desired);
            var78 = VehiclePassengerStationFrame.angles(stationBase, desired);
         } else {
            var78 = null;
         }

         VehicleAimMath.DirectionAngles stationAngles = var78;
         if (stationLocal && stationAngles == null) {
            float yaw = this.actualYaw(profile.getChannel());
            float pitch = this.actualPitch(profile.getChannel());
            return this.snapshot(profile.getChannel(), seatIndex, weaponIndex, mode, yaw, pitch, yaw, pitch, false);
         } else {
            Vec3 currentVector;
            boolean parentedToTurret;
            float previousWorldYaw;
            float previousYaw;
            float previousPitch;
            VehicleTransformSnapshot turretBase;
            VehicleAimMath.DirectionAngles turretDesiredAngles;
            float parentYaw;
            label319: {
               currentVector = switch (profile.getChannel()) {
                  case TURRET -> this.vehicle.getBarrelVector(1.0F);
                  case PASSENGER_WEAPON -> this.vehicle.getPassengerWeaponStationVector(1.0F);
                  default -> throw new NoWhenBranchMatchedException();
               };
               parentedToTurret = this.usesTurretParentYawFrame(profile);
               parentYaw = parentedToTurret ? Mth.wrapDegrees(this.vehicle.getTurretYRot()) : 0.0F;
               previousWorldYaw = this.actualYaw(profile.getChannel());
               previousYaw = this.toPassengerLocalYaw(previousWorldYaw, parentedToTurret, parentYaw);
               previousPitch = this.actualPitch(profile.getChannel());
               turretBase = profile.getChannel() == VehicleAimChannel.TURRET ? this.vehicle.getTurretBaseTransformSnapshot(1.0F) : null;
               Intrinsics.checkNotNull(desired);
               turretDesiredAngles = updateChannel$turretAngles(turretBase, desired);
               if (turretBase != null) {
                  int $i$a$_takeIf_VehicleAimController$updateChannel$stabilizerResidual$1 = 0;
                  VehicleTransformSnapshot var80 = stationAngles == null ? turretBase : null;
                  if ((stationAngles == null ? turretBase : null) != null) {
                     VehicleTransformSnapshot it = var80;
                     int $i$a$_let_VehicleAimController$updateChannel$stabilizerResidual$2 = 0;
                     var81 = this.turretStabilizerResidual(controller, seatIndex, it, previousYaw, previousPitch);
                     if (var81 != null) {
                        break label319;
                     }
                  }
               }

               if (stationBase != null) {
                  int $i$a$_takeIf_VehicleAimController$updateChannel$stabilizerResidual$3 = 0;
                  Matrix4d pitchDelta = stationAngles != null && HelicopterTurretAim.gunner(this.vehicle.getVehicleType(), profile.getChannel(), seatIndex)
                     ? stationBase
                     : null;
                  if (pitchDelta != null) {
                     $i$a$_takeIf_VehicleAimController$updateChannel$stabilizerResidual$3 = 0;
                     var81 = this.stationStabilizerResidual(controller, seatIndex, pitchDelta, previousYaw, previousPitch);
                     break label319;
                  }
               }

               var81 = null;
            }

            VehicleAimController.StabilizerResidual stabilizerResidual = var81;
            float worldYawDelta = (float)Mth.wrapDegrees(-VehicleVecUtils.getYRotFromVector(desired) + VehicleVecUtils.getYRotFromVector(currentVector));
            VehicleAimMath.DirectionAngles var82 = turretDesiredAngles;
            if (turretDesiredAngles == null) {
               var82 = stationAngles;
            }

            float var83;
            if (var82 != null) {
               VehicleAimMath.DirectionAngles it = var82;
               int $i$a$_let_VehicleAimController$updateChannel$commandPitchDelta$1 = 0;
               var83 = it.getPitch() - previousPitch;
            } else {
               var83 = (float)Mth.wrapDegrees(-VehicleVecUtils.getXRotFromVector(desired) + VehicleVecUtils.getXRotFromVector(currentVector));
            }

            float commandPitchDelta = var83;
            float pitchDelta = commandPitchDelta - (stabilizerResidual != null ? stabilizerResidual.getPitch() : 0.0F);
            float targetWorldYaw = previousWorldYaw - worldYawDelta;
            VehicleAimMath.DirectionAngles var84 = turretDesiredAngles;
            if (turretDesiredAngles == null) {
               var84 = stationAngles;
            }

            float yawDelta;
            boolean closeAimReachable;
            float yawStep;
            float pitchStep;
            float commandYaw;
            float commandYawDelta;
            label240: {
               commandYaw = var84 != null ? var84.getYaw() : this.toPassengerLocalYaw(targetWorldYaw, parentedToTurret, parentYaw);
               float targetYaw = commandYaw - (stabilizerResidual != null ? stabilizerResidual.getYaw() : 0.0F);
               commandYawDelta = Mth.wrapDegrees(previousYaw - commandYaw);
               yawDelta = Mth.wrapDegrees(previousYaw - targetYaw);
               float pitchTarget = previousPitch + pitchDelta;
               Vec3 closeAimDesired = stabilizerResidual != null && turretBase != null
                  ? VehicleGunStabilizerMath.INSTANCE
                     .closeAimDirection(
                        desired,
                        stabilizerResidual.getSpec(),
                        targetYaw,
                        pitchTarget,
                        (Function1<? super Vec3, ? extends Vec3>)(new Function1<Vec3, Vec3>(turretBase) {
                           public final Vec3 invoke(Vec3 p0) {
                              Intrinsics.checkNotNullParameter(p0, "p0");
                              return ((VehicleTransformSnapshot)this.receiver).localDirectionToWorld(p0);
                           }

                           // $VF: synthetic method
                           // $VF: bridge method
                           public Object invoke(Object p1) {
                              return this.invoke((Vec3)p1);
                           }
                        })
                     )
                  : (
                     stabilizerResidual != null && stationBase != null
                        ? VehicleGunStabilizerMath.INSTANCE
                           .closeAimDirection(desired, stabilizerResidual.getSpec(), targetYaw, pitchTarget, VehicleAimController::updateChannel$lambda$24)
                        : desired
                  );
               closeAimReachable = this.isCommandReachable(profile, targetYaw, pitchTarget)
                  && (!hasFcs || (this.fcsZeroState != null ? !this.fcsZeroState.getHasSolution() : true) || fcsDesired != null);
               Intrinsics.checkNotNull(closeAimDesired);
               this.updateCloseAimState(profile, currentVector, closeAimDesired, closeAimReachable);
               yawStep = this.vehicle.resolveVehicleAimYawRateDegreesPerSecond(profile.getChannel(), profile.getYawRateDegreesPerSecond())
                  * this.closeAimYawMultiplier
                  / 20.0F;
               pitchStep = this.vehicle.resolveVehicleAimPitchRateDegreesPerSecond(profile.getChannel(), profile.getPitchRateDegreesPerSecond())
                  * this.closeAimPitchMultiplier
                  / 20.0F;
               if (this.zoomController == controller) {
                  long snap = this.vehicle.level().getGameTime() - this.zoomReceiptTick;
                  if (0L <= snap ? snap < 41L : false) {
                     var85 = this.opticalZoom;
                     break label240;
                  }
               }

               var85 = 1.0F;
            }

            float zoom = var85;
            boolean snap = profile.getChannel() == VehicleAimChannel.TURRET
               && closeAimReachable
               && yawStep > 0.0F
               && pitchStep > 0.0F
               && VehicleAimMath.INSTANCE.shouldSnap(yawDelta, pitchDelta, zoom);
            float appliedYaw = snap ? yawDelta : Mth.clamp(yawDelta, -yawStep, yawStep);
            float appliedPitch = snap ? pitchDelta : Mth.clamp(pitchDelta, -pitchStep, pitchStep);
            float yawChange = snap
               ? -appliedYaw
               : VehicleAimMath.INSTANCE
                  .softenDeltaNearRange(previousYaw, -appliedYaw, profile.getMinYaw(), profile.getMaxYaw(), profile.getSoftYawLimitDegrees());
            float pitchChange = snap
               ? appliedPitch
               : VehicleAimMath.INSTANCE
                  .softenDeltaNearRange(previousPitch, appliedPitch, profile.getMinPitch(), profile.getMaxPitch(), profile.getSoftPitchLimitDegrees());
            float rangedYaw = VehicleAimMath.INSTANCE.applyYawRange(previousYaw + yawChange, profile.getMinYaw(), profile.getMaxYaw());
            float rangedPitch = Mth.clamp(previousPitch + pitchChange, profile.getMinPitch(), profile.getMaxPitch());
            float[] stopped = profile.getChannel() == VehicleAimChannel.PASSENGER_WEAPON && !parentedToTurret
               ? this.vehicle.stopPassengerWeaponSlew(previousYaw, previousPitch, rangedYaw, rangedPitch)
               : null;
            float nextYaw = stopped != null ? stopped[0] : rangedYaw;
            float nextPitch = stopped != null ? stopped[1] : rangedPitch;
            float actualAppliedYaw = this.actualAppliedYaw(previousYaw, nextYaw, profile.getMinYaw(), profile.getMaxYaw());
            float actualAppliedPitch = nextPitch - previousPitch;
            boolean locked = Math.abs(commandYawDelta - actualAppliedYaw) <= profile.getLockToleranceDegrees()
               && Math.abs(commandPitchDelta - actualAppliedPitch) <= profile.getLockToleranceDegrees();
            float nextWorldYaw = this.toPassengerWorldYaw(nextYaw, parentedToTurret, parentYaw);
            float boundedTargetYaw = VehicleAimMath.INSTANCE.applyYawRange(commandYaw, profile.getMinYaw(), profile.getMaxYaw());
            float boundedTargetWorldYaw = this.toPassengerWorldYaw(boundedTargetYaw, parentedToTurret, parentYaw);
            this.setActual(profile.getChannel(), nextWorldYaw, nextPitch, profile.getMinYaw(), profile.getMaxYaw());
            return this.snapshot(
               profile.getChannel(),
               seatIndex,
               weaponIndex,
               mode,
               boundedTargetWorldYaw,
               Mth.clamp(previousPitch + commandPitchDelta, profile.getMinPitch(), profile.getMaxPitch()),
               nextWorldYaw,
               nextPitch,
               locked,
               laidRangeBlocks
            );
         }
      }
   }

   // $VF: synthetic method
   static VehicleAimSnapshot updateChannel$default(
      VehicleAimController var0, Entity var1, int var2, int var3, VehicleAimProfile var4, VehicleAimProxy var5, int var6, Object var7
   ) {
      if ((var6 & 16) != 0) {
         var5 = null;
      }

      return var0.updateChannel(var1, var2, var3, var4, var5);
   }

   private final VehicleAimController.StabilizerResidual turretStabilizerResidual(
      Entity controller, int seatIndex, VehicleTransformSnapshot base, float previousYaw, float previousPitch
   ) {
      long now = this.vehicle.level().getGameTime();
      UUID var10002 = controller.getUUID();
      Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
      VehicleAimController.StabilizerContext context = new VehicleAimController.StabilizerContext(var10002, seatIndex);
      VehicleTransformSnapshot spec = this.turretStabilizerBase;
      int $i$a$_takeIf_VehicleAimController$turretStabilizerResidual$previousBase$1 = 0;
      VehicleTransformSnapshot previousBase = Companion.stabilizerContinuous$superbwarfare(
            this.turretStabilizerTick, now, this.turretStabilizerContext, context
         )
         ? spec
         : null;
      this.turretStabilizerBase = base;
      this.turretStabilizerTick = now;
      this.turretStabilizerContext = context;
      VehicleGunStabilizerSpec specx = this.gunStabilizerSimulationEnabled() ? this.vehicle.resolveVehicleGunStabilizer(VehicleAimChannel.TURRET) : null;
      if (specx != null && previousBase != null) {
         VehicleAimMath.DirectionAngles disturbance = VehicleGunStabilizerMath.INSTANCE
            .hullDisturbance((Function1<? super Vec3, ? extends Vec3>)(new Function1<Vec3, Vec3>(previousBase) {
               public final Vec3 invoke(Vec3 p0) {
                  Intrinsics.checkNotNullParameter(p0, "p0");
                  return ((VehicleTransformSnapshot)this.receiver).localDirectionToWorld(p0);
               }

               // $VF: synthetic method
               // $VF: bridge method
               public Object invoke(Object p1) {
                  return this.invoke((Vec3)p1);
               }
            }), (Function1<? super Vec3, ? extends Vec3>)(new Function1<Vec3, Vec3>(base) {
               public final Vec3 invoke(Vec3 p0) {
                  Intrinsics.checkNotNullParameter(p0, "p0");
                  return ((VehicleTransformSnapshot)this.receiver).worldDirectionToLocal(p0);
               }

               // $VF: synthetic method
               // $VF: bridge method
               public Object invoke(Object p1) {
                  return this.invoke((Vec3)p1);
               }
            }), previousYaw, previousPitch);
         boolean operational = this.vehicle.isVehicleGunStabilizerOperational(VehicleAimChannel.TURRET)
            && !VehicleGunStabilizerMath.INSTANCE.overturned((Function1<? super Vec3, ? extends Vec3>)(new Function1<Vec3, Vec3>(base) {
               public final Vec3 invoke(Vec3 p0) {
                  Intrinsics.checkNotNullParameter(p0, "p0");
                  return ((VehicleTransformSnapshot)this.receiver).localDirectionToWorld(p0);
               }

               // $VF: synthetic method
               // $VF: bridge method
               public Object invoke(Object p1) {
                  return this.invoke((Vec3)p1);
               }
            }));
         VehicleGunStabilizerState.step$default(this.turretStabilizer, specx, disturbance.getYaw(), disturbance.getPitch(), operational, 0.0F, 16, null);
         return new VehicleAimController.StabilizerResidual(this.turretStabilizer.getYawResidual(), this.turretStabilizer.getPitchResidual(), specx);
      } else {
         this.turretStabilizer.reset();
         return null;
      }
   }

   private final VehicleAimController.StabilizerResidual stationStabilizerResidual(
      Entity controller, int seatIndex, Matrix4d base, float previousYaw, float previousPitch
   ) {
      long now = this.vehicle.level().getGameTime();
      UUID var10002 = controller.getUUID();
      Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
      VehicleAimController.StabilizerContext context = new VehicleAimController.StabilizerContext(var10002, seatIndex);
      Matrix4d spec = this.stationStabilizerBase;
      int $i$a$_takeIf_VehicleAimController$stationStabilizerResidual$previousBase$1 = 0;
      Matrix4d previousBase = Companion.stabilizerContinuous$superbwarfare(this.stationStabilizerTick, now, this.stationStabilizerContext, context)
         ? spec
         : null;
      this.stationStabilizerBase = new Matrix4d((Matrix4dc)base);
      this.stationStabilizerTick = now;
      this.stationStabilizerContext = context;
      VehicleGunStabilizerSpec specx = this.gunStabilizerSimulationEnabled()
         ? this.vehicle.resolveVehicleGunStabilizer(VehicleAimChannel.PASSENGER_WEAPON)
         : null;
      if (specx != null && previousBase != null) {
         Matrix4d inverse = new Matrix4d((Matrix4dc)base).invert();
         VehicleAimMath.DirectionAngles disturbance = VehicleGunStabilizerMath.INSTANCE
            .hullDisturbance(
               VehicleAimController::stationStabilizerResidual$lambda$27, VehicleAimController::stationStabilizerResidual$lambda$28, previousYaw, previousPitch
            );
         boolean operational = this.vehicle.isVehicleGunStabilizerOperational(VehicleAimChannel.PASSENGER_WEAPON)
            && !VehicleGunStabilizerMath.INSTANCE.overturned(VehicleAimController::stationStabilizerResidual$lambda$29);
         VehicleGunStabilizerState.step$default(this.stationStabilizer, specx, disturbance.getYaw(), disturbance.getPitch(), operational, 0.0F, 16, null);
         return new VehicleAimController.StabilizerResidual(this.stationStabilizer.getYawResidual(), this.stationStabilizer.getPitchResidual(), specx);
      } else {
         this.stationStabilizer.reset();
         return null;
      }
   }

   private final Vec3 stationDirectionToWorld(Matrix4d matrix, Vec3 direction) {
      Vector3d out = matrix.transformDirection(new Vector3d(direction.x, direction.y, direction.z));
      return new Vec3(out.x, out.y, out.z);
   }

   private final Vec3 resolveHelicopterStationConvergence(Entity controller, int seatIndex, VehicleAimProfile profile) {
      if (profile.getChannel() == VehicleAimChannel.PASSENGER_WEAPON
         && HelicopterTurretAim.gunner(this.vehicle.getVehicleType(), profile.getChannel(), seatIndex)) {
         Level base = this.vehicle.level();
         ServerLevel var10000 = base instanceof ServerLevel ? (ServerLevel)base : null;
         if ((base instanceof ServerLevel ? (ServerLevel)base : null) == null) {
            return null;
         } else {
            ServerLevel level = var10000;
            VehicleAimCameraRay var28 = this.vehicle.resolveVehicleAimCameraRay(controller, profile.getChannel(), 1.0F);
            if (var28 == null) {
               return null;
            } else {
               VehicleAimCameraRay ray = var28;
               Matrix4d basex = this.vehicle.getPassengerStationAimBase(1.0F);
               if (basex == null) {
                  if (stationFrameFaultReported.add(this.vehicle.getType())) {
                     Mod.LOGGER
                        .error(
                           "Helicopter gunner station of {} has no hull-parented station frame (getPassengerStationAimBase): its gun is laid parallel to the gunner's look and its crosshair does not converge on the screen centre",
                           this.vehicle.getType()
                        );
                  }

                  return null;
               } else {
                  Vec3 pivot = new Vec3(basex.m30(), basex.m31(), basex.m32());
                  Vec3 var29 = this.vehicle.getPassengerWeaponStationBarrelPosition();
                  if (var29 == null) {
                     var29 = Vec3.ZERO;
                  }

                  Vec3 trunnion = var29;
                  int weaponIndex = this.vehicle.getSelectedWeapon(seatIndex);
                  Vec3 var30;
                  if (this.vehicle.isPassengerWeaponStationWeapon(seatIndex, weaponIndex)) {
                     GunData invBase = this.vehicle.getGunData(seatIndex, weaponIndex);
                     ShootPos shootPos = invBase != null ? invBase.get(GunProp.SHOOT_POS) : null;
                     String var25 = shootPos != null ? shootPos.getTransform() : null;
                     if (Intrinsics.areEqual(var25, "WeaponStationBarrel")) {
                        var30 = (Vec3)CollectionsKt.firstOrNull(shootPos.getPositions());
                        if (var30 == null) {
                           var30 = Vec3.ZERO;
                        }
                     } else if (Intrinsics.areEqual(var25, "WeaponStation")) {
                        Vec3 var31 = (Vec3)CollectionsKt.firstOrNull(shootPos.getPositions());
                        if (var31 == null) {
                           var31 = Vec3.ZERO;
                        }

                        var30 = var31.subtract(trunnion);
                     } else {
                        var30 = Vec3.ZERO;
                     }
                  } else {
                     var30 = Vec3.ZERO;
                  }

                  Vec3 barrelMuzzle = var30;
                  Vec3 var10002 = Vec3.ZERO;
                  Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
                  Intrinsics.checkNotNull(trunnion);
                  Intrinsics.checkNotNull(barrelMuzzle);
                  VehicleSightConvergence.TurretBoreGeometry geometry = new VehicleSightConvergence.TurretBoreGeometry(var10002, trunnion, barrelMuzzle);
                  Matrix4d invBase = new Matrix4d((Matrix4dc)basex).invert();
                  VehicleSightConvergence var32 = VehicleSightConvergence.INSTANCE;
                  Level var10001 = (Level)level;
                  VehicleEntity var33 = this.vehicle;
                  Vec3 var10003 = ray.getOrigin();
                  Vec3 var10004 = ray.getDirection();
                  Iterable var10005 = VisiblePopulation.forLevel(level);
                  Intrinsics.checkNotNullExpressionValue(var10005, "forLevel(...)");
                  double measured = var32.measure(var10001, var33, var10003, var10004, var10005);
                  double minReach = ray.getOrigin().distanceTo(pivot) + trunnion.length() + barrelMuzzle.length() + 1.0;
                  double near = Math.max(measured, ray.getOrigin().distanceTo(pivot) + 2.0);
                  double range = VehicleSightConvergence.INSTANCE
                     .nearestLayableRange(near, Math.max(near, Math.min(minReach, 512.0)), VehicleAimController::resolveHelicopterStationConvergence$lambda$30);
                  VehicleSightConvergence.BoreAngles angles = VehicleSightConvergence.solveBoreAngles$default(
                     VehicleSightConvergence.INSTANCE, geometry, resolveHelicopterStationConvergence$localTarget(ray, invBase, range), 0.0, 4, null
                  );
                  if (angles != null) {
                     Vec3 direction = this.stationDirectionToWorld(basex, angles.localDirection());
                     if (this.finite(direction) && direction.lengthSqr() > 1.0E-12) {
                        this.turretConvergenceRangeBlocks = range;
                        this.turretConvergenceRangeTick = this.vehicle.level().getGameTime();
                        return direction.normalize();
                     }
                  }

                  Vec3 toPoint = ray.pointAt(range).subtract(pivot);
                  Intrinsics.checkNotNull(toPoint);
                  if (this.finite(toPoint) && !(toPoint.lengthSqr() <= 1.0E-12)) {
                     this.turretConvergenceRangeBlocks = range;
                     this.turretConvergenceRangeTick = this.vehicle.level().getGameTime();
                     return toPoint.normalize();
                  } else {
                     return null;
                  }
               }
            }
         }
      } else {
         return null;
      }
   }

   private final boolean gunStabilizerSimulationEnabled() {
      VehicleAimController var1 = this;

      VehicleAimController $this$gunStabilizerSimulationEnabled_u24lambda_u2431;
      try {
         $this$gunStabilizerSimulationEnabled_u24lambda_u2431 = var1;
         int $i$a$_runCatching_VehicleAimController$gunStabilizerSimulationEnabled$1 = 0;
         $this$gunStabilizerSimulationEnabled_u24lambda_u2431 = (VehicleAimController)Result.constructor-impl(
            (Boolean)VehicleConfig.GUN_STABILIZER_SIMULATION.get()
         );
      } catch (Throwable var4) {
         $this$gunStabilizerSimulationEnabled_u24lambda_u2431 = (VehicleAimController)Result.constructor-impl(ResultKt.createFailure(var4));
      }

      Boolean var7 = true;
      return (Boolean)(
         Result.isFailure-impl($this$gunStabilizerSimulationEnabled_u24lambda_u2431) ? var7 : $this$gunStabilizerSimulationEnabled_u24lambda_u2431
      );
   }

   private final boolean usesTurretParentYawFrame(VehicleAimProfile profile) {
      return profile.getChannel() == VehicleAimChannel.PASSENGER_WEAPON
         && !this.vehicle.isHullParentedPassengerWeaponStation()
         && !VehicleAimMath.INSTANCE.isFullYawRange(profile.getMinYaw(), profile.getMaxYaw());
   }

   private final float toPassengerLocalYaw(float worldYaw, boolean parentedToTurret, float parentYaw) {
      return parentedToTurret ? Mth.wrapDegrees(worldYaw - parentYaw) : worldYaw;
   }

   private final float toPassengerWorldYaw(float localYaw, boolean parentedToTurret, float parentYaw) {
      return parentedToTurret ? Mth.wrapDegrees(parentYaw + localYaw) : localYaw;
   }

   public final double getTurretConvergenceRangeBlocks$superbwarfare() {
      return this.turretConvergenceRangeBlocks;
   }

   public final long getTurretConvergenceRangeTick$superbwarfare() {
      return this.turretConvergenceRangeTick;
   }

   private final Vec3 resolveSightConvergenceDirection(Entity controller, VehicleAimProfile profile) {
      if (profile.getChannel() != VehicleAimChannel.TURRET) {
         return null;
      } else {
         Level measured = this.vehicle.level();
         ServerLevel var10000 = measured instanceof ServerLevel ? (ServerLevel)measured : null;
         if ((measured instanceof ServerLevel ? (ServerLevel)measured : null) == null) {
            return null;
         } else {
            ServerLevel level = var10000;
            VehicleAimCameraRay var11 = this.vehicle.resolveVehicleAimCameraRay(controller, profile.getChannel(), 1.0F);
            if (var11 == null) {
               return null;
            } else {
               VehicleAimCameraRay ray = var11;
               VehicleSightConvergence var12 = VehicleSightConvergence.INSTANCE;
               Level var10001 = (Level)level;
               VehicleEntity var10002 = this.vehicle;
               Vec3 var10003 = ray.getOrigin();
               Vec3 var10004 = ray.getDirection();
               Iterable var10005 = VisiblePopulation.forLevel(level);
               Intrinsics.checkNotNullExpressionValue(var10005, "forLevel(...)");
               double measuredx = var12.measure(var10001, var10002, var10003, var10004, var10005);
               Vec3 muzzle = this.vehicle.getShootPos(controller, 1.0F);
               double range = VehicleSightConvergence.INSTANCE
                  .turretConvergenceRange(this.vehicle, muzzle, ray.getOrigin(), ray.getDirection(), measuredx, 1.0F);
               return this.layTurretBore(muzzle, ray.pointAt(range), range, ray.getDirection());
            }
         }
      }
   }

   private final Vec3 resolveProxyConvergenceDirection(VehicleAimProxy proxy, VehicleAimProfile profile) {
      Vec3 var10000 = proxy.getSightOrigin();
      if (var10000 == null) {
         return null;
      } else {
         Vec3 origin = var10000;
         if (profile.getChannel() != VehicleAimChannel.TURRET) {
            return null;
         } else {
            Level measured = this.vehicle.level();
            ServerLevel var13 = measured instanceof ServerLevel ? (ServerLevel)measured : null;
            if ((measured instanceof ServerLevel ? (ServerLevel)measured : null) == null) {
               return null;
            } else {
               ServerLevel level = var13;
               VehicleAimCameraRay var14 = VehicleAimCameraRay.Companion.validated(origin, proxy.getDirection());
               if (var14 == null) {
                  return null;
               } else {
                  VehicleAimCameraRay ray = var14;
                  VehicleSightConvergence var15 = VehicleSightConvergence.INSTANCE;
                  Level var10001 = (Level)level;
                  VehicleEntity var10002 = this.vehicle;
                  Vec3 var10003 = ray.getOrigin();
                  Vec3 var10004 = ray.getDirection();
                  Iterable var10005 = VisiblePopulation.forLevel(level);
                  Intrinsics.checkNotNullExpressionValue(var10005, "forLevel(...)");
                  double measuredx = var15.measure(var10001, var10002, var10003, var10004, var10005);
                  String var16 = this.vehicle.getGunName(proxy.getSeatIndex(), proxy.getWeaponIndex());
                  if (var16 == null) {
                     return null;
                  } else {
                     String name = var16;
                     Vec3 muzzle = this.vehicle.getShootPos(name, 1.0F);
                     double range = VehicleSightConvergence.INSTANCE
                        .turretConvergenceRange(this.vehicle, muzzle, ray.getOrigin(), ray.getDirection(), measuredx, 1.0F);
                     return this.layTurretBore(muzzle, ray.pointAt(range), range, ray.getDirection());
                  }
               }
            }
         }
      }
   }

   private final Vec3 layTurretBore(Vec3 muzzle, Vec3 aimPoint, double range, Vec3 fallback) {
      Vec3 solved = VehicleSightConvergence.INSTANCE.turretBoreThrough(this.vehicle, muzzle, aimPoint, 1.0F);
      this.turretConvergenceRangeBlocks = solved != null ? range : Double.NaN;
      this.turretConvergenceRangeTick = this.vehicle.level().getGameTime();
      Vec3 var10000 = solved;
      if (solved == null) {
         var10000 = fallback.normalize();
         Intrinsics.checkNotNullExpressionValue(var10000, "normalize(...)");
      }

      return var10000;
   }

   private final Vec3 resolveFcsDesiredDirection(Entity controller, int seatIndex, int weaponIndex, VehicleAimProfile profile, Vec3 rawDesired) {
      if (this.fcsZeroState == null) {
         return null;
      } else {
         VehicleFcsZeroState state = this.fcsZeroState;
         if (state.getHasSolution()
            && this.fcsZeroController == controller
            && Intrinsics.areEqual(state.getOperatorUuid(), controller.getUUID())
            && state.getSeatIndex() == seatIndex
            && state.getSelectedWeaponIndex() == weaponIndex
            && Intrinsics.areEqual(state.getWeaponName(), this.vehicle.getGunName(seatIndex, weaponIndex))
            && state.getStatus() == VehicleFcsZeroStatus.SOLUTION) {
            Double var10000 = state.getMeasuredRangeBlocks();
            if (var10000 != null) {
               double range = var10000;
               Level context = this.vehicle.level();
               ServerLevel var22 = context instanceof ServerLevel ? (ServerLevel)context : null;
               if ((context instanceof ServerLevel ? (ServerLevel)context : null) == null) {
                  return null;
               } else {
                  ServerLevel level = var22;
                  VehicleMuzzleFrame var23 = this.vehicle.resolveMuzzleFrame(controller, 1.0F);
                  if (var23 == null) {
                     return null;
                  } else {
                     VehicleMuzzleFrame muzzle = var23;
                     VehicleAimController.LiveTurretContext contextx = new VehicleAimController.LiveTurretContext(controller, seatIndex, weaponIndex, profile);
                     NominalShotSnapshot snapshot = this.buildFcsNominalSnapshot(contextx, muzzle, level);
                     boolean directLineZero = snapshot == null && this.supportsDirectLineRangeZero(contextx, muzzle, level);
                     if (snapshot == null && !directLineZero) {
                        return null;
                     } else {
                        VehicleAimCameraRay var24 = this.vehicle.resolveVehicleAimCameraRay(controller, profile.getChannel(), 1.0F);
                        if (var24 == null) {
                           return null;
                        } else {
                           VehicleAimCameraRay ray = var24;
                           double laidRange = VehicleSightConvergence.INSTANCE
                              .turretConvergenceRange(this.vehicle, muzzle.getPosition(), ray.getOrigin(), ray.getDirection(), range, 1.0F);
                           Vec3 target = ray.pointAt(laidRange);
                           if (snapshot == null) {
                              Vec3 line = muzzle.getPosition().vectorTo(target);
                              Intrinsics.checkNotNull(line);
                              if (this.finite(line) && !(line.lengthSqr() <= 1.0E-12)) {
                                 Vec3 var26 = muzzle.getPosition();
                                 Vec3 var10004 = line.normalize();
                                 Intrinsics.checkNotNullExpressionValue(var10004, "normalize(...)");
                                 return this.layTurretBore(var26, target, laidRange, var10004);
                              } else {
                                 return null;
                              }
                           } else {
                              Vec3 var25 = Companion.solveFcsLayDirection$superbwarfare(snapshot, target);
                              if (var25 == null) {
                                 return null;
                              } else {
                                 Vec3 ballistic = var25;
                                 Vec3 aimPoint = muzzle.getPosition().add(ballistic.scale(muzzle.getPosition().distanceTo(target)));
                                 Vec3 var10001 = muzzle.getPosition();
                                 Intrinsics.checkNotNull(aimPoint);
                                 return this.layTurretBore(var10001, aimPoint, laidRange, ballistic);
                              }
                           }
                        }
                     }
                  }
               }
            } else {
               return null;
            }
         } else {
            return null;
         }
      }
   }

   private final boolean supportsDirectLineRangeZero(VehicleAimController.LiveTurretContext context, VehicleMuzzleFrame muzzle, ServerLevel level) {
      if (!this.vehicle.computed().getHasFCS()) {
         return false;
      } else {
         GunData var10000 = this.vehicle.getGunData(context.getSeatIndex(), context.getWeaponIndex());
         if (var10000 == null) {
            return false;
         } else {
            GunData data = var10000;
            if (VectorTool.isInLiquid((Level)level, muzzle.getPosition())) {
               return false;
            } else {
               NominalBallisticsDescriptor descriptor = data.get(GunProp.NOMINAL_BALLISTICS);
               if (descriptor != null && !descriptor.getSupported()) {
                  return true;
               } else {
                  String rawType = StringsKt.trim(data.get(GunProp.PROJECTILE).getItemId()).toString();
                  return StringsKt.contains$default(rawType, "missile", false, 2, null) || StringsKt.contains$default(rawType, "atgm", false, 2, null);
               }
            }
         }
      }
   }

   private final NominalShotSnapshot buildFcsNominalSnapshot(VehicleAimController.LiveTurretContext context, VehicleMuzzleFrame muzzle, ServerLevel level) {
      GunData var10000 = this.vehicle.getGunData(context.getSeatIndex(), context.getWeaponIndex());
      if (var10000 == null) {
         return null;
      } else {
         GunData data = var10000;
         Iterable $this$any$iv = (Iterable)Perk.Type.getEntries();
         int $i$f$any = 0;
         boolean var43;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var43 = false;
         } else {
            label222: {
               for (Object element$iv : $this$any$iv) {
                  Perk.Type it = (Perk.Type)element$iv;
                  int $i$a$_any_VehicleAimController$buildFcsNominalSnapshot$1 = 0;
                  if (!data.perk.getInstances(it).isEmpty()) {
                     var43 = true;
                     break label222;
                  }
               }

               var43 = false;
            }
         }

         if (var43) {
            return null;
         } else {
            NominalBallisticsDescriptor var44 = data.get(GunProp.NOMINAL_BALLISTICS);
            if (var44 == null) {
               return null;
            } else {
               NominalBallisticsDescriptor descriptor = var44;
               if (descriptor.getSupported() && descriptor.getProjectileLife() >= 0) {
                  ResourceLocation var45 = ResourceLocation.tryParse(StringsKt.trim(descriptor.getProjectileType()).toString());
                  if (var45 == null) {
                     return null;
                  } else {
                     ResourceLocation projectileType = var45;
                     VehicleAimController.FcsNominalModel var46 = this.resolveFcsNominalModel(projectileType);
                     if (var46 == null) {
                        return null;
                     } else {
                        VehicleAimController.FcsNominalModel model;
                        label179: {
                           model = var46;
                           String var31 = descriptor.getProjectileProfile();
                           if (var31 != null) {
                              String var33 = StringsKt.trim(var31).toString();
                              if (var33 != null) {
                                 int $i$a$_takeIf_VehicleAimController$buildFcsNominalSnapshot$descriptorProfile$1 = 0;
                                 String inheritedMotion = var33.length() > 0 ? var33 : null;
                                 if (inheritedMotion != null) {
                                    $i$a$_takeIf_VehicleAimController$buildFcsNominalSnapshot$descriptorProfile$1 = 0;
                                    var47 = ResourceLocation.tryParse(inheritedMotion);
                                    if (var47 == null) {
                                       return null;
                                    }
                                    break label179;
                                 }
                              }
                           }

                           var47 = null;
                        }

                        ResourceLocation descriptorProfile = var47;
                        ResourceLocation projectileProfile = ProjectileFactoryKt.resolvedProfileId(data.get(GunProp.PROJECTILE));
                        ResourceLocation var48;
                        if (projectileProfile != null) {
                           int $i$a$_takeIf_VehicleAimController$buildFcsNominalSnapshot$authoredProfile$1 = 0;
                           var48 = ProjectileProfiles.resolve(projectileProfile) != null ? projectileProfile : null;
                        } else {
                           var48 = null;
                        }

                        ResourceLocation authoredProfile = var48;
                        ResourceLocation var49 = authoredProfile;
                        if (authoredProfile == null) {
                           var49 = descriptorProfile;
                        }

                        projectileProfile = var49;
                        if (VectorTool.isInLiquid((Level)level, muzzle.getPosition())) {
                           return null;
                        } else {
                           Vec3 inheritedMotion = data.get(GunProp.ADD_SHOOTER_DELTA_MOVEMENT)
                              ? context.getController().getRootVehicle().getDeltaMovement()
                              : Vec3.ZERO;
                           Intrinsics.checkNotNull(inheritedMotion);
                           if (!this.finite(inheritedMotion)) {
                              return null;
                           } else {
                              RocketMotorFlight.Motor var50;
                              if (projectileProfile != null) {
                                 int $i$a$_let_VehicleAimController$buildFcsNominalSnapshot$rocketMotor$1 = 0;
                                 var50 = RocketMotorFlight.Companion.motorOf(ProjectileProfiles.resolve(projectileProfile));
                              } else {
                                 var50 = null;
                              }

                              RocketMotorFlight.Motor rocketMotor = var50;
                              RocketMotorFlight var51;
                              if (rocketMotor != null) {
                                 int $i$a$_let_VehicleAimController$buildFcsNominalSnapshot$rocketFlight$1 = 0;
                                 Vec3 var10005 = muzzle.getDirection().normalize();
                                 Intrinsics.checkNotNullExpressionValue(var10005, "normalize(...)");
                                 var51 = new RocketMotorFlight(rocketMotor, 0.0, 0.0, var10005);
                              } else {
                                 var51 = null;
                              }

                              RocketMotorFlight rocketFlight = var51;
                              double var52;
                              if (rocketMotor != null) {
                                 int $i$a$_let_VehicleAimController$buildFcsNominalSnapshot$launchSpeed$1 = 0;
                                 var52 = rocketMotor.getExitSpeedMetresPerSecond() * 0.32652 / 20.0;
                              } else {
                                 var52 = NominalProjectileMotion.launchSpeed(data, (Level)level, muzzle.getPosition());
                              }

                              double launchSpeed = var52;
                              double gravity = rocketMotor != null ? 0.0 : (float)data.get(GunProp.GRAVITY).doubleValue();
                              if (!Double.isInfinite(launchSpeed)
                                 && !Double.isNaN(launchSpeed)
                                 && !(launchSpeed <= 0.0)
                                 && !Double.isInfinite(gravity)
                                 && !Double.isNaN(gravity)
                                 && !(gravity < 0.0)) {
                                 Vec3 var53 = muzzle.getDirection().normalize();
                                 Intrinsics.checkNotNullExpressionValue(var53, "normalize(...)");
                                 Vec3 initialMotion = NominalProjectileMotion.initialMotion(var53, launchSpeed, inheritedMotion);
                                 if (!this.finite(initialMotion)) {
                                    return null;
                                 } else {
                                    Double var54 = model.getOwnerDistanceLimitBlocks();
                                    NominalOwnerKinematics var55;
                                    if (var54 != null) {
                                       double limit = var54.doubleValue();
                                       int $i$a$_let_VehicleAimController$buildFcsNominalSnapshot$ownerKinematics$1 = 0;
                                       Vec3 ownerPosition = context.getController().position();
                                       Vec3 ownerMotion = context.getController().getRootVehicle().getDeltaMovement();
                                       Intrinsics.checkNotNull(ownerPosition);
                                       if (!this.finite(ownerPosition)) {
                                          return null;
                                       }

                                       Intrinsics.checkNotNull(ownerMotion);
                                       if (!this.finite(ownerMotion)) {
                                          return null;
                                       }

                                       var55 = new NominalOwnerKinematics(ownerPosition, ownerMotion, limit, 0.0);
                                    } else {
                                       var55 = null;
                                    }

                                    NominalOwnerKinematics ownerKinematics = var55;
                                    int lifetime = VehicleShotPredictionService.effectiveBallisticLifetimeTicks(
                                       true, projectileType, descriptor.getProjectileLife(), launchSpeed
                                    );
                                    int horizon = (int)Math.min(lifetime + 1L, 480L);
                                    if (1 <= horizon ? horizon >= 481 : true) {
                                       return null;
                                    } else {
                                       UUID var10002 = this.vehicle.getUUID();
                                       Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
                                       NominalShotSnapshot preliminary = new NominalShotSnapshot(
                                          var10002,
                                          context.getSeatIndex(),
                                          context.getWeaponIndex(),
                                          muzzle.getWeaponName(),
                                          projectileType,
                                          projectileProfile,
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
                                       double supportedRange = NominalRelativeTrajectoryCache.INSTANCE.get(preliminary).getSupportedRangeBlocks();
                                       return !Double.isInfinite(supportedRange) && !Double.isNaN(supportedRange) && !(supportedRange <= 0.0)
                                          ? NominalShotSnapshot.copy$default(
                                             preliminary,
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
                                          )
                                          : null;
                                    }
                                 }
                              } else {
                                 return null;
                              }
                           }
                        }
                     }
                  }
               } else {
                  return null;
               }
            }
         }
      }
   }

   private final VehicleAimController.FcsNominalModel resolveFcsNominalModel(ResourceLocation type) {
      String var2 = type.toString();
      switch (var2.hashCode()) {
         case -1719767228:
            if (var2.equals("superbwarfare:gun_grenade")) {
               return new VehicleAimController.FcsNominalModel(
                  NominalBlockCollisionModel.STANDARD_PROJECTILE, NominalMotionModel.FAST_THROWABLE_LINEAR_GRAVITY_AIR, null, 4, null
               );
            }
            break;
         case -1681252937:
            if (var2.equals("superbwarfare:small_rocket")) {
               return new VehicleAimController.FcsNominalModel(
                  NominalBlockCollisionModel.STANDARD_PROJECTILE, NominalMotionModel.FAST_THROWABLE_LINEAR_GRAVITY_AIR, null, 4, null
               );
            }
            break;
         case -416645863:
            if (var2.equals("superbwarfare:cannon_shell")) {
               return new VehicleAimController.FcsNominalModel(
                  NominalBlockCollisionModel.STANDARD_PROJECTILE, NominalMotionModel.FAST_THROWABLE_LINEAR_GRAVITY_AIR, null, 4, null
               );
            }
            break;
         case -401467501:
            if (var2.equals("superbwarfare:medium_rocket")) {
               return new VehicleAimController.FcsNominalModel(
                  NominalBlockCollisionModel.STANDARD_PROJECTILE, NominalMotionModel.FAST_THROWABLE_LINEAR_GRAVITY_AIR, null, 4, null
               );
            }
            break;
         case 485477716:
            if (var2.equals("superbwarfare:projectile")) {
               return new VehicleAimController.FcsNominalModel(
                  NominalBlockCollisionModel.SBW_PROJECTILE, NominalMotionModel.DIRECT_LINEAR_GRAVITY, null, 4, null
               );
            }
            break;
         case 531073297:
            if (var2.equals("superbwarfare:small_cannon_shell")) {
               return new VehicleAimController.FcsNominalModel(
                  NominalBlockCollisionModel.STANDARD_PROJECTILE, NominalMotionModel.FAST_THROWABLE_LINEAR_GRAVITY_AIR, 4608.0
               );
            }
      }

      return null;
   }

   private final VehicleFcsZeroState publishFcsResult(
      VehicleAimController.LiveTurretContext context,
      VehicleFcsZeroStatus status,
      Double measuredRangeBlocks,
      Double elevationOffsetDegrees,
      VehicleTransformSnapshot source
   ) {
      this.fcsZeroRevision++;
      int sourceSequence = source != null ? source.getSequence() : -1;
      long sourceServerTick = source != null ? source.getServerTick() : -1L;
      UUID var10000 = this.vehicle.getUUID();
      Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
      UUID var10001 = context.getController().getUUID();
      int var10002 = context.getSeatIndex();
      int var10003 = context.getWeaponIndex();
      String var10004 = this.vehicle.getGunName(context.getSeatIndex(), context.getWeaponIndex());
      long var10005 = this.fcsZeroLastRequestSequence;
      long var10006 = this.fcsZeroRevision;
      long var10007 = this.fcsZeroContextEpoch;
      long var10008 = this.vehicle.level().getGameTime();
      VehicleFcsZeroStatus var10009 = status;
      Double var10010;
      if (measuredRangeBlocks != null) {
         double it = measuredRangeBlocks.doubleValue();
         long var26 = var10008;
         long var24 = var10007;
         long var22 = var10006;
         long var20 = var10005;
         String var19 = var10004;
         int var18 = var10003;
         int var17 = var10002;
         UUID var16 = var10001;
         UUID var15 = var10000;
         int $i$a$_takeIf_VehicleAimController$publishFcsResult$1 = 0;
         boolean var29 = !Double.isInfinite(it) && !Double.isNaN(it) && it >= 0.0;
         var10000 = var15;
         var10001 = var16;
         var10002 = var17;
         var10003 = var18;
         var10004 = var19;
         var10005 = var20;
         var10006 = var22;
         var10007 = var24;
         var10008 = var26;
         var10009 = status;
         var10010 = var29 ? measuredRangeBlocks : null;
      } else {
         var10010 = null;
      }

      Double var10011;
      if (elevationOffsetDegrees != null) {
         double var50 = elevationOffsetDegrees.doubleValue();
         Double var61 = var10010;
         VehicleFcsZeroStatus var28 = var10009;
         long var60 = var10008;
         long var59 = var10007;
         long var58 = var10006;
         long var57 = var10005;
         String var56 = var10004;
         int var55 = var10003;
         int var54 = var10002;
         UUID var53 = var10001;
         UUID var52 = var10000;
         int $i$a$_takeIf_VehicleAimController$publishFcsResult$2 = 0;
         boolean var30 = !Double.isInfinite(var50) && !Double.isNaN(var50);
         var10000 = var52;
         var10001 = var53;
         var10002 = var54;
         var10003 = var55;
         var10004 = var56;
         var10005 = var57;
         var10006 = var58;
         var10007 = var59;
         var10008 = var60;
         var10009 = var28;
         var10010 = var61;
         var10011 = var30 ? elevationOffsetDegrees : null;
      } else {
         var10011 = null;
      }

      Double var34 = var10011;
      Double var35 = var10010;
      VehicleFcsZeroStatus var36 = var10009;
      long var37 = var10008;
      long var39 = var10007;
      long var41 = var10006;
      long var43 = var10005;
      String var45 = var10004;
      int var46 = var10003;
      int var47 = var10002;
      UUID var48 = var10001;
      UUID var49 = var10000;
      VehicleFcsZeroState var9 = new VehicleFcsZeroState(
         var49, var48, var47, var46, var45, var43, var41, var39, var37, var36, var35, var34, sourceSequence, sourceServerTick
      );
      int $i$a$_also_VehicleAimController$publishFcsResult$3 = 0;
      this.fcsZeroState = var9;
      return var9;
   }

   // $VF: synthetic method
   static VehicleFcsZeroState publishFcsResult$default(
      VehicleAimController var0,
      VehicleAimController.LiveTurretContext var1,
      VehicleFcsZeroStatus var2,
      Double var3,
      Double var4,
      VehicleTransformSnapshot var5,
      int var6,
      Object var7
   ) {
      if ((var6 & 4) != 0) {
         var3 = null;
      }

      if ((var6 & 8) != 0) {
         var4 = null;
      }

      if ((var6 & 16) != 0) {
         var5 = null;
      }

      return var0.publishFcsResult(var1, var2, var3, var4, var5);
   }

   private final void syncFcsZeroContext(Entity controller, int seatIndex, int weaponIndex, VehicleAimProfile profile) {
      if (this.fcsZeroState != null) {
         VehicleFcsZeroState state = this.fcsZeroState;
         if (state.getStatus() != VehicleFcsZeroStatus.INACTIVE || this.fcsZeroController != null) {
            boolean contextMatches = this.fcsZeroController == controller
               && this.fcsZeroLevel == this.vehicle.level()
               && this.fcsZeroProfile == profile
               && Intrinsics.areEqual(state.getOperatorUuid(), controller.getUUID())
               && state.getSeatIndex() == seatIndex
               && state.getSelectedWeaponIndex() == weaponIndex
               && Intrinsics.areEqual(state.getWeaponName(), this.vehicle.getGunName(seatIndex, weaponIndex))
               && profile.getChannel() == VehicleAimChannel.TURRET
               && profile.getDefaultMode() == VehicleAimMode.PLAYER_LOOK_AIM;
            if (!contextMatches
               || state.getStatus() != VehicleFcsZeroStatus.INACTIVE && !VehicleLaserRangefinder.INSTANCE.enabled(this.vehicle, seatIndex, weaponIndex)) {
               clearFcsZeroState$default(this, false, 1, null);
            }
         }
      }
   }

   private final void clearFcsZeroState(boolean forceEpoch) {
      if (forceEpoch || this.fcsZeroState != null || this.fcsZeroController != null) {
         this.fcsZeroContextEpoch++;
         this.fcsZeroRevision++;
         this.fcsZeroController = null;
         this.fcsZeroProfile = null;
         this.fcsZeroLevel = null;
         VehicleFcsZeroState.Companion var10001 = VehicleFcsZeroState.Companion;
         UUID var10002 = this.vehicle.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
         this.fcsZeroState = var10001.inactive(
            var10002, this.fcsZeroRevision, this.fcsZeroContextEpoch, this.vehicle.level().getGameTime(), this.fcsZeroLastRequestSequence
         );
      }
   }

   // $VF: synthetic method
   static void clearFcsZeroState$default(VehicleAimController var0, boolean var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = false;
      }

      var0.clearFcsZeroState(var1);
   }

   private final Vec3 directionFromAngles(double yawDegrees, double pitchDegrees) {
      double yaw = Math.toRadians(yawDegrees);
      double pitch = Math.toRadians(pitchDegrees);
      double horizontal = Math.cos(pitch);
      return new Vec3(Math.sin(yaw) * horizontal, -Math.sin(pitch), Math.cos(yaw) * horizontal);
   }

   private final boolean finite(Vec3 vector) {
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

   private final boolean isCommandReachable(VehicleAimProfile profile, float targetYaw, float targetPitch) {
      boolean yawReachable = VehicleAimMath.INSTANCE.isFullYawRange(profile.getMinYaw(), profile.getMaxYaw())
         || targetYaw >= profile.getMinYaw() && targetYaw <= profile.getMaxYaw();
      boolean pitchReachable = targetPitch >= profile.getMinPitch() && targetPitch <= profile.getMaxPitch();
      return yawReachable && pitchReachable;
   }

   private final void updateCloseAimState(VehicleAimProfile profile, Vec3 currentVector, Vec3 desired, boolean commandReachable) {
      this.closeAimYawMultiplier = 1.0F;
      this.closeAimPitchMultiplier = 1.0F;
      if (profile.getChannel() == VehicleAimChannel.TURRET) {
         if (commandReachable) {
            double currentLengthSqr = currentVector.lengthSqr();
            double desiredLengthSqr = desired.lengthSqr();
            if (!Double.isInfinite(currentLengthSqr)
               && !Double.isNaN(currentLengthSqr)
               && !Double.isInfinite(desiredLengthSqr)
               && !Double.isNaN(desiredLengthSqr)
               && !(currentLengthSqr <= 1.0E-12)
               && !(desiredLengthSqr <= 1.0E-12)) {
               double dot = RangesKt.coerceIn(currentVector.dot(desired) / Math.sqrt(currentLengthSqr * desiredLengthSqr), -1.0, 1.0);
               float gain = VehicleAimMath.INSTANCE.closeAimMultiplier(Math.toDegrees(Math.acos(dot)));
               this.closeAimYawMultiplier = gain;
               this.closeAimPitchMultiplier = gain;
            }
         }
      }
   }

   private final VehicleAimSnapshot snapshot(
      VehicleAimChannel channel,
      int seatIndex,
      int weaponIndex,
      VehicleAimMode mode,
      float targetYaw,
      float targetPitch,
      float actualYaw,
      float actualPitch,
      boolean locked
   ) {
      return this.snapshot(channel, seatIndex, weaponIndex, mode, targetYaw, targetPitch, actualYaw, actualPitch, locked, Float.NaN);
   }

   private final VehicleAimSnapshot snapshot(
      VehicleAimChannel channel,
      int seatIndex,
      int weaponIndex,
      VehicleAimMode mode,
      float targetYaw,
      float targetPitch,
      float actualYaw,
      float actualPitch,
      boolean locked,
      float laidRangeBlocks
   ) {
      this.snapshotSequence++;
      return new VehicleAimSnapshot(
         this.snapshotSequence,
         this.vehicle.level().getGameTime(),
         channel,
         seatIndex,
         weaponIndex,
         mode,
         targetYaw,
         targetPitch,
         actualYaw,
         actualPitch,
         locked,
         laidRangeBlocks
      );
   }

   private final void setActual(VehicleAimChannel channel, float yaw, float pitch, float minYaw, float maxYaw) {
      switch (channel) {
         case TURRET: {
            float previousYaw = this.vehicle.getTurretYRot();
            this.vehicle.setTurretYRotO(VehicleAimMath.INSTANCE.previousYawForInterpolation(previousYaw, yaw, minYaw, maxYaw));
            this.vehicle.setTurretXRotO(this.vehicle.getTurretXRot());
            this.vehicle.setTurretYRot(yaw);
            this.vehicle.setTurretXRot(pitch);
            this.vehicle.setTurretYRotLock(Mth.wrapDegrees(yaw - this.vehicle.getTurretYRotO()));
            break;
         }
         case PASSENGER_WEAPON: {
            float previousYaw = this.vehicle.getGunYRot();
            this.vehicle.setGunYRotO(VehicleAimMath.INSTANCE.previousYawForInterpolation(previousYaw, yaw, minYaw, maxYaw));
            this.vehicle.setGunXRotO(this.vehicle.getGunXRot());
            this.vehicle.setGunYRot(yaw);
            this.vehicle.setGunXRot(pitch);
            break;
         }
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   // $VF: synthetic method
   static void setActual$default(VehicleAimController var0, VehicleAimChannel var1, float var2, float var3, float var4, float var5, int var6, Object var7) {
      if ((var6 & 8) != 0) {
         var4 = -180.0F;
      }

      if ((var6 & 16) != 0) {
         var5 = 180.0F;
      }

      var0.setActual(var1, var2, var3, var4, var5);
   }

   private final VehicleAimSnapshot stow(VehicleAimChannel channel) {
      int seatIndex = switch (channel) {
         case TURRET -> this.vehicle.hasTurret() ? this.vehicle.getTurretControllerIndex() : -1;
         case PASSENGER_WEAPON -> this.vehicle.hasPassengerWeaponStation() ? this.vehicle.getPassengerWeaponStationControllerIndex() : -1;
         default -> throw new NoWhenBranchMatchedException();
      };
      if (seatIndex < 0) {
         return null;
      } else {
         float yaw = 0.0F;
         float pitch = 0.0F;
         switch (channel) {
            case TURRET:
               yaw = Companion.stowedAngle$superbwarfare(-this.vehicle.getTurretMaxYaw(), -this.vehicle.getTurretMinYaw());
               pitch = Companion.stowedAngle$superbwarfare(-this.vehicle.getTurretMaxPitch(), -this.vehicle.getTurretMinPitch());
               this.vehicle.setTurretYRotO(yaw);
               this.vehicle.setTurretXRotO(pitch);
               this.vehicle.setTurretYRot(yaw);
               this.vehicle.setTurretXRot(pitch);
               this.vehicle.setTurretYRotLock(0.0F);
               break;
            case PASSENGER_WEAPON:
               float parentYaw = !this.vehicle.isHullParentedPassengerWeaponStation() && this.vehicle.hasTurret()
                  ? Mth.wrapDegrees(this.vehicle.getTurretYRot())
                  : 0.0F;
               yaw = Mth.wrapDegrees(
                  parentYaw + Companion.stowedAngle$superbwarfare(-this.vehicle.getPassengerWeaponMaxYaw(), -this.vehicle.getPassengerWeaponMinYaw())
               );
               pitch = Companion.stowedAngle$superbwarfare(-this.vehicle.getPassengerWeaponMaxPitch(), -this.vehicle.getPassengerWeaponMinPitch());
               this.vehicle.setGunYRotO(yaw);
               this.vehicle.setGunXRotO(pitch);
               this.vehicle.setGunYRot(yaw);
               this.vehicle.setGunXRot(pitch);
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }

         int weaponIndex = RangesKt.coerceAtLeast(this.vehicle.getSelectedWeapon(seatIndex), 0);
         return this.snapshot(channel, seatIndex, weaponIndex, VehicleAimMode.INACTIVE, yaw, pitch, yaw, pitch, true);
      }
   }

   private final boolean isTurretReloadStowed() {
      if (!this.vehicle.hasTurret()) {
         return false;
      } else {
         int seatIndex = this.vehicle.getTurretControllerIndex();
         int weaponIndex = seatIndex >= 0 ? RangesKt.coerceAtLeast(this.vehicle.getSelectedWeapon(seatIndex), 0) : 0;
         return this.vehicle.isVehicleAimChannelReloadStowed(weaponIndex);
      }
   }

   private final VehicleAimSnapshot slewToReloadStow() {
      int seatIndex = this.vehicle.getTurretControllerIndex();
      if (seatIndex < 0) {
         return null;
      } else {
         int weaponIndex = RangesKt.coerceAtLeast(this.vehicle.getSelectedWeapon(seatIndex), 0);
         Entity controller = this.controller(VehicleAimChannel.TURRET);
         VehicleAimProfile var20;
         if (controller instanceof Player) {
            var20 = this.resolveProfile(seatIndex, weaponIndex);
            if (var20 != null) {
               VehicleAimProfile maxYaw = var20;
               int $i$a$_takeIf_VehicleAimController$slewToReloadStow$profile$1 = 0;
               var20 = maxYaw.getChannel() == VehicleAimChannel.TURRET ? maxYaw : null;
            } else {
               var20 = null;
            }
         } else {
            var20 = null;
         }

         float targetYaw;
         float targetPitch;
         VehicleAimController.Companion.ReloadStowStep step;
         label63: {
            VehicleAimProfile profile = var20;
            float minYaw = profile != null ? profile.getMinYaw() : -this.vehicle.getTurretMaxYaw();
            float maxYaw = profile != null ? profile.getMaxYaw() : -this.vehicle.getTurretMinYaw();
            float minPitch = profile != null ? profile.getMinPitch() : -this.vehicle.getTurretMaxPitch();
            float maxPitch = profile != null ? profile.getMaxPitch() : -this.vehicle.getTurretMinPitch();
            targetYaw = Companion.stowedAngle$superbwarfare(minYaw, maxYaw);
            targetPitch = Companion.stowedAngle$superbwarfare(minPitch, maxPitch);
            float configuredYawRate = profile != null ? profile.getYawRateDegreesPerSecond() : Math.abs(this.vehicle.getTurretTurnYSpeed());
            float configuredPitchRate = profile != null ? profile.getPitchRateDegreesPerSecond() : Math.abs(this.vehicle.getTurretTurnXSpeed());
            float yawRate = this.vehicle.resolveVehicleAimYawRateDegreesPerSecond(VehicleAimChannel.TURRET, configuredYawRate);
            float pitchRate = this.vehicle.resolveVehicleAimPitchRateDegreesPerSecond(VehicleAimChannel.TURRET, configuredPitchRate);
            float lockTol = profile != null ? profile.getLockToleranceDegrees() : 0.25F;
            step = Companion.stepReloadStow$superbwarfare(
               this.vehicle.getTurretYRot(),
               this.vehicle.getTurretXRot(),
               targetYaw,
               targetPitch,
               minYaw,
               maxYaw,
               minPitch,
               maxPitch,
               yawRate,
               pitchRate,
               lockTol
            );
            this.turretStabilizer.reset();
            this.setActual(VehicleAimChannel.TURRET, step.getNextYaw(), step.getNextPitch(), minYaw, maxYaw);
            if (profile != null) {
               var21 = profile.getDefaultMode();
               if (var21 != null) {
                  break label63;
               }
            }

            var21 = VehicleAimMode.INACTIVE;
         }

         VehicleAimMode mode = var21;
         return this.snapshot(
            VehicleAimChannel.TURRET, seatIndex, weaponIndex, mode, targetYaw, targetPitch, step.getNextYaw(), step.getNextPitch(), step.getLocked()
         );
      }
   }

   private final void setInactiveNeutral(VehicleAimProfile profile) {
      boolean parentedToTurret = this.usesTurretParentYawFrame(profile);
      float parentYaw = parentedToTurret ? Mth.wrapDegrees(this.vehicle.getTurretYRot()) : 0.0F;
      float yaw = this.toPassengerWorldYaw(
         VehicleAimMath.INSTANCE.applyYawRange(profile.getNeutralYaw(), profile.getMinYaw(), profile.getMaxYaw()), parentedToTurret, parentYaw
      );
      float pitch = Mth.clamp(profile.getNeutralPitch(), profile.getMinPitch(), profile.getMaxPitch());
      switch (profile.getChannel()) {
         case TURRET:
            this.vehicle.setTurretYRotO(yaw);
            this.vehicle.setTurretXRotO(pitch);
            this.vehicle.setTurretYRot(yaw);
            this.vehicle.setTurretXRot(pitch);
            this.vehicle.setTurretYRotLock(0.0F);
            break;
         case PASSENGER_WEAPON:
            this.vehicle.setGunYRotO(yaw);
            this.vehicle.setGunXRotO(pitch);
            this.vehicle.setGunYRot(yaw);
            this.vehicle.setGunXRot(pitch);
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   private final float actualYaw(VehicleAimChannel channel) {
      return switch (channel) {
         case TURRET -> this.vehicle.getTurretYRot();
         case PASSENGER_WEAPON -> this.vehicle.getGunYRot();
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private final float actualPitch(VehicleAimChannel channel) {
      return switch (channel) {
         case TURRET -> this.vehicle.getTurretXRot();
         case PASSENGER_WEAPON -> this.vehicle.getGunXRot();
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private final void applyClientActuals() {
      for (VehicleAimSnapshot snapshot : this.snapshots.values()) {
         if (this.vehicle.shouldApplyClientAimChannel$superbwarfare(snapshot.getChannel())) {
            setActual$default(this, snapshot.getChannel(), snapshot.getActualYaw(), snapshot.getActualPitch(), 0.0F, 0.0F, 24, null);
         }
      }
   }

   private final void publishContextTransitionBaseline(Entity controller, VehicleAimSnapshot preservedPhysicalState) {
      if (this.writeContextTransitionBaseline(controller, preservedPhysicalState)) {
         this.ensurePassiveParentTurretSnapshot();
         VehicleEntity var10000 = this.vehicle;
         Collection var10001 = this.snapshots.values();
         Intrinsics.checkNotNullExpressionValue(var10001, "<get-values>(...)");
         var10000.publishVehicleAimSnapshots(VehicleAimSnapshots.encode(var10001));
      }
   }

   // $VF: synthetic method
   static void publishContextTransitionBaseline$default(VehicleAimController var0, Entity var1, VehicleAimSnapshot var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = null;
      }

      var0.publishContextTransitionBaseline(var1, var2);
   }

   private final boolean writeContextTransitionBaseline(Entity controller, VehicleAimSnapshot preservedPhysicalState) {
      if (!this.vehicle.level().isClientSide && !this.vehicle.isWreck() && controller instanceof Player) {
         int seatIndex = this.vehicle.getSeatIndex(controller);
         if (seatIndex < 0) {
            return false;
         } else {
            int weaponIndex = this.vehicle.getSelectedWeapon(seatIndex);
            VehicleAimProfile var10000 = this.resolveProfile(seatIndex, weaponIndex);
            if (var10000 == null) {
               return false;
            } else {
               VehicleAimProfile profile = var10000;
               if (this.controller(profile.getChannel()) != controller) {
                  return false;
               } else {
                  float yaw = this.actualYaw(profile.getChannel());
                  float pitch = this.actualPitch(profile.getChannel());
                  VehicleAimSnapshot var18;
                  if (preservedPhysicalState != null) {
                     int $i$a$_takeIf_VehicleAimController$writeContextTransitionBaseline$preserved$1 = 0;
                     var18 = preservedPhysicalState.getChannel() == profile.getChannel() ? preservedPhysicalState : null;
                  } else {
                     var18 = null;
                  }

                  VehicleAimSnapshot preserved = var18;
                  VehicleAimSnapshot var19 = preserved;
                  if (preserved == null) {
                     var19 = this.snapshots.get(profile.getChannel());
                  }

                  label59: {
                     VehicleAimSnapshot it = var19;
                     if (it != null) {
                        int $i$a$_takeIf_VehicleAimController$writeContextTransitionBaseline$laidRangeBlocks$1 = 0;
                        VehicleAimSnapshot var16 = it.getSeatIndex() == seatIndex ? it : null;
                        if (var16 != null) {
                           var20 = var16.getLaidRangeBlocks();
                           break label59;
                        }
                     }

                     var20 = Float.NaN;
                  }

                  float laidRangeBlocks = var20;
                  Map var15 = this.snapshots;
                  VehicleAimChannel var17 = profile.getChannel();
                  VehicleAimSnapshot var12 = this.snapshot(
                     profile.getChannel(),
                     seatIndex,
                     weaponIndex,
                     profile.getDefaultMode(),
                     preserved != null ? preserved.getTargetYaw() : yaw,
                     preserved != null ? preserved.getTargetPitch() : pitch,
                     yaw,
                     pitch,
                     false,
                     laidRangeBlocks
                  );
                  var15.put(var17, var12);
                  return true;
               }
            }
         }
      } else {
         return false;
      }
   }

   // $VF: synthetic method
   static boolean writeContextTransitionBaseline$default(VehicleAimController var0, Entity var1, VehicleAimSnapshot var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = null;
      }

      return var0.writeContextTransitionBaseline(var1, var2);
   }

   private final void publishRemainingContextBaselines() {
      if (!this.vehicle.level().isClientSide && !this.vehicle.isWreck()) {
         boolean wroteBaseline = false;
         boolean removedStaleChannel = false;

         for (VehicleAimChannel channel : VehicleAimChannel.getEntries()) {
            Entity remainingController = this.controller(channel);
            if (remainingController == null) {
               removedStaleChannel = this.snapshots.remove(channel) != null || removedStaleChannel;
            } else {
               wroteBaseline = writeContextTransitionBaseline$default(this, remainingController, null, 2, null) || wroteBaseline;
            }
         }

         if (wroteBaseline || removedStaleChannel) {
            this.ensurePassiveParentTurretSnapshot();
            VehicleEntity var10000 = this.vehicle;
            Collection var10001 = this.snapshots.values();
            Intrinsics.checkNotNullExpressionValue(var10001, "<get-values>(...)");
            var10000.publishVehicleAimSnapshots(VehicleAimSnapshots.encode(var10001));
         }
      }
   }

   private final boolean sharesPhysicalAimSemantics(VehicleAimProfile previous, VehicleAimProfile selected) {
      return previous.getChannel() == selected.getChannel()
         && previous.getDirectionFrame() == selected.getDirectionFrame()
         && previous.getYawRateDegreesPerSecond() == selected.getYawRateDegreesPerSecond()
         && previous.getPitchRateDegreesPerSecond() == selected.getPitchRateDegreesPerSecond()
         && previous.getMinYaw() == selected.getMinYaw()
         && previous.getMaxYaw() == selected.getMaxYaw()
         && previous.getMinPitch() == selected.getMinPitch()
         && previous.getMaxPitch() == selected.getMaxPitch()
         && previous.getSoftYawLimitDegrees() == selected.getSoftYawLimitDegrees()
         && previous.getSoftPitchLimitDegrees() == selected.getSoftPitchLimitDegrees()
         && previous.getDefaultMode() == selected.getDefaultMode()
         && previous.getSnapToNeutralWhenInactive() == selected.getSnapToNeutralWhenInactive()
         && previous.getNeutralYaw() == selected.getNeutralYaw()
         && previous.getNeutralPitch() == selected.getNeutralPitch()
         && previous.getGeometricZeroDistanceBlocks() == selected.getGeometricZeroDistanceBlocks();
   }

   private final VehicleAimController.LiveTurretContext resolveLiveTurretContext(Entity controller) {
      if (!this.vehicle.level().isClientSide
         && controller instanceof Player
         && ((Player)controller).getVehicle() == this.vehicle
         && ((Player)controller).level() == this.vehicle.level()
         && ((Player)controller).isAlive()
         && !this.vehicle.isRemoved()
         && !this.vehicle.isWreck()
         && this.vehicle.resolveVehicleFlightStrategy() == null
         && this.controller(VehicleAimChannel.TURRET) == controller) {
         int seatIndex = this.vehicle.getSeatIndex(controller);
         if (seatIndex < 0) {
            return null;
         } else {
            int weaponIndex = this.vehicle.getSelectedWeapon(seatIndex);
            VehicleAimProfile var10000 = this.resolveProfile(seatIndex, weaponIndex);
            if (var10000 == null) {
               return null;
            } else {
               VehicleAimProfile profile = var10000;
               return profile.getChannel() == VehicleAimChannel.TURRET && profile.getDefaultMode() == VehicleAimMode.PLAYER_LOOK_AIM
                  ? new VehicleAimController.LiveTurretContext(controller, seatIndex, weaponIndex, profile)
                  : null;
            }
         }
      } else {
         return null;
      }
   }

   private final void syncTurretGeometricZeroContext(Entity controller, int seatIndex, int weaponIndex, VehicleAimProfile profile) {
      if (profile.getChannel() == VehicleAimChannel.TURRET
         && profile.getDefaultMode() == VehicleAimMode.PLAYER_LOOK_AIM
         && this.vehicle.resolveVehicleFlightStrategy() == null) {
         VehicleAimProfile previousProfile = this.turretGeometricZeroProfile;
         boolean compatible = this.turretGeometricZeroController == controller
            && this.turretGeometricZeroSeatIndex == seatIndex
            && previousProfile != null
            && this.sharesPhysicalAimSemantics(previousProfile, profile);
         if (!compatible) {
            this.turretGeometricZeroDistanceBlocks = profile.getGeometricZeroDistanceBlocks();
         }

         this.turretGeometricZeroController = controller;
         this.turretGeometricZeroSeatIndex = seatIndex;
         this.turretGeometricZeroProfile = profile;
      } else {
         this.resetTurretGeometricZeroState();
      }
   }

   private final void resetTurretGeometricZeroState() {
      this.turretGeometricZeroDistanceBlocks = 100;
      this.turretGeometricZeroController = null;
      this.turretGeometricZeroSeatIndex = -1;
      this.turretGeometricZeroProfile = null;
   }

   private final void publishPassiveStampedFlightChannels() {
      if (this.vehicle.usesStampedFlightPresentation()) {
         for (VehicleAimChannel channel : VehicleAimChannel.getEntries()) {
            if (!this.snapshots.containsKey(channel)) {
               boolean exists = switch (channel) {
                  case TURRET -> this.vehicle.hasTurret();
                  case PASSENGER_WEAPON -> this.vehicle.hasPassengerWeaponStation();
                  default -> throw new NoWhenBranchMatchedException();
               };
               if (exists) {
                  int seat = switch (channel) {
                     case TURRET -> this.vehicle.getTurretControllerIndex();
                     case PASSENGER_WEAPON -> this.vehicle.getPassengerWeaponStationControllerIndex();
                     default -> throw new NoWhenBranchMatchedException();
                  };
                  if (seat >= 0) {
                     int weapon = this.vehicle.getSelectedWeapon(seat);
                     if (weapon >= 0 && this.vehicle.getGunName(seat, weapon) != null) {
                        float yaw = this.actualYaw(channel);
                        float pitch = this.actualPitch(channel);
                        this.snapshots.put(channel, this.snapshot(channel, seat, weapon, VehicleAimMode.INACTIVE, yaw, pitch, yaw, pitch, false));
                     }
                  }
               }
            }
         }
      }
   }

   private final void ensurePassiveParentTurretSnapshot() {
      if (this.snapshots.containsKey(VehicleAimChannel.PASSENGER_WEAPON) && this.vehicle.hasTurret()) {
         long currentTick = this.vehicle.level().getGameTime();
         VehicleAimSnapshot var10000 = this.snapshots.get(VehicleAimChannel.TURRET);
         if (var10000 != null ? var10000.getServerTick() != currentTick : true) {
            int seatIndex = this.vehicle.getTurretControllerIndex();
            int weaponIndex = this.vehicle.getSelectedWeapon(seatIndex);
            if (seatIndex >= 0 && weaponIndex >= 0 && this.vehicle.getGunName(seatIndex, weaponIndex) != null) {
               float yaw = this.actualYaw(VehicleAimChannel.TURRET);
               float pitch = this.actualPitch(VehicleAimChannel.TURRET);
               this.snapshots
                  .put(
                     VehicleAimChannel.TURRET,
                     this.snapshot(VehicleAimChannel.TURRET, seatIndex, weaponIndex, VehicleAimMode.INACTIVE, yaw, pitch, yaw, pitch, false)
                  );
            }
         }
      }
   }

   private final VehicleAimProfile resolveProfile(int seatIndex, int weaponIndex) {
      VehicleAimProfile var3 = this.vehicle.resolveVehicleAimProfile(seatIndex, weaponIndex);
      VehicleAimProfile var10000;
      if (var3 != null) {
         int $i$a$_takeIf_VehicleAimController$resolveProfile$1 = 0;
         var10000 = var3.getDirectionFrame() != VehicleAimDirectionFrame.PASSENGER_STATION_LOCAL
               || this.vehicle.isPassengerStationLocalAim(seatIndex, weaponIndex)
            ? var3
            : null;
      } else {
         var10000 = null;
      }

      return var10000;
   }

   private final Entity controller(VehicleAimChannel channel) {
      return switch (channel) {
         case TURRET -> this.vehicle.getNthEntity(this.vehicle.getTurretControllerIndex());
         case PASSENGER_WEAPON -> this.vehicle.getNthEntity(this.vehicle.getPassengerWeaponStationControllerIndex());
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private final float actualAppliedYaw(float previousYaw, float nextYaw, float minYaw, float maxYaw) {
      return VehicleAimMath.INSTANCE.isFullYawRange(minYaw, maxYaw) ? Mth.wrapDegrees(previousYaw - nextYaw) : previousYaw - nextYaw;
   }

   private static final CompletableFuture<VehicleFcsZeroState> beginFcsZero$done(VehicleFcsZeroState state) {
      return CompletableFuture.completedFuture(state);
   }

   private static final void beginFcsZero$lambda$4(ServerLevel $level, Runnable action) {
      Intrinsics.checkNotNullParameter($level, "$level");
      if ($level.getServer().isSameThread()) {
         action.run();
      } else {
         $level.getServer().execute(action);
      }
   }

   private static final VehicleFcsZeroState beginFcsZero$lambda$5(
      VehicleAimController this$0,
      Entity $controller,
      long $epoch,
      long $requestSequence,
      VehicleAimController.LiveTurretContext $context,
      ServerLevel $level,
      NominalShotSnapshot $snapshot,
      VehicleAimCameraRay $ray,
      VehicleMuzzleFrame $muzzle,
      VehicleTransformSnapshot $base,
      Double measured
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter($ray, "$ray");
      Intrinsics.checkNotNullParameter($muzzle, "$muzzle");
      Intrinsics.checkNotNullParameter($base, "$base");
      VehicleAimController.LiveTurretContext live = this$0.resolveLiveTurretContext($controller);
      VehicleFcsZeroState var14;
      if ($epoch == this$0.fcsZeroContextEpoch
         && $requestSequence == this$0.fcsZeroLastRequestSequence
         && live != null
         && live.getController() == $context.getController()
         && live.getProfile() == $context.getProfile()
         && live.getSeatIndex() == $context.getSeatIndex()
         && live.getWeaponIndex() == $context.getWeaponIndex()
         && this$0.vehicle.level() == $level) {
         var14 = measured == null
            ? publishFcsResult$default(this$0, $context, VehicleFcsZeroStatus.NO_BLOCK_HIT, null, null, null, 28, null)
            : (
               $snapshot != null
                  ? this$0.solveFcsRange($context, $ray, $muzzle, $base, $snapshot, measured)
                  : this$0.solveDirectLineFcsRange($context, $ray, $base, measured)
            );
      } else {
         VehicleFcsZeroState.Companion var10000 = VehicleFcsZeroState.Companion;
         UUID var10001 = this$0.vehicle.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
         var14 = var10000.inactive(var10001, this$0.fcsZeroRevision, this$0.fcsZeroContextEpoch, $level.getGameTime(), $requestSequence);
      }

      return var14;
   }

   private static final VehicleFcsZeroState beginFcsZero$lambda$6(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (VehicleFcsZeroState)$tmp0.invoke(p0);
   }

   private static final boolean solveRangeDirection$lambda$7(
      VehicleTransformSnapshot $base, VehicleAimController this$0, VehicleAimController.LiveTurretContext $context, Vec3 direction
   ) {
      Intrinsics.checkNotNullParameter($base, "$base");
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($context, "$context");
      Intrinsics.checkNotNullParameter(direction, "direction");
      Vec3 local = $base.worldDirectionToLocal(direction);
      VehicleAimMath.DirectionAngles angles = VehicleAimMath.INSTANCE.directionAngles(local.x, local.y, local.z);
      return this$0.isLaseDirectionAdmissible($context.getProfile(), angles.getYaw(), angles.getPitch());
   }

   private static final boolean consumeClient$lambda$15$lambda$14(VehicleAimController this$0, VehicleAimSnapshot $it, int previousWeaponIndex) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($it, "$it");
      return this$0.vehicle.sharesClientPhysicalAimSemantics$superbwarfare($it.getSeatIndex(), previousWeaponIndex, $it.getSelectedWeaponIndex());
   }

   private static final VehicleAimMath.DirectionAngles updateChannel$turretAngles(VehicleTransformSnapshot turretBase, Vec3 direction) {
      VehicleAimMath.DirectionAngles var10000;
      if (turretBase != null) {
         int $i$a$_let_VehicleAimController$updateChannel$turretAngles$1 = 0;
         Vec3 local = turretBase.worldDirectionToLocal(direction);
         var10000 = VehicleAimMath.INSTANCE.directionAngles(local.x, local.y, local.z);
      } else {
         var10000 = null;
      }

      return var10000;
   }

   private static final Vec3 updateChannel$lambda$24(VehicleAimController this$0, Matrix4d $stationBase, Vec3 it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(it, "it");
      return this$0.stationDirectionToWorld($stationBase, it);
   }

   private static final Vec3 stationStabilizerResidual$lambda$27(VehicleAimController this$0, Matrix4d $previousBase, Vec3 it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(it, "it");
      return this$0.stationDirectionToWorld($previousBase, it);
   }

   private static final Vec3 stationStabilizerResidual$lambda$28(VehicleAimController this$0, Matrix4d $inverse, Vec3 it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(it, "it");
      Intrinsics.checkNotNull($inverse);
      return this$0.stationDirectionToWorld($inverse, it);
   }

   private static final Vec3 stationStabilizerResidual$lambda$29(VehicleAimController this$0, Matrix4d $base, Vec3 it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($base, "$base");
      Intrinsics.checkNotNullParameter(it, "it");
      return this$0.stationDirectionToWorld($base, it);
   }

   private static final Vec3 resolveHelicopterStationConvergence$localTarget(VehicleAimCameraRay ray, Matrix4d invBase, double candidateRange) {
      Vec3 p = ray.pointAt(candidateRange);
      Vector3d v = invBase.transformPosition(new Vector3d(p.x, p.y, p.z));
      return new Vec3(v.x, v.y, v.z);
   }

   private static final boolean resolveHelicopterStationConvergence$lambda$30(
      VehicleSightConvergence.TurretBoreGeometry $geometry, VehicleAimCameraRay $ray, Matrix4d $invBase, double candidate
   ) {
      Intrinsics.checkNotNullParameter($geometry, "$geometry");
      Intrinsics.checkNotNullParameter($ray, "$ray");
      return VehicleSightConvergence.INSTANCE.solveBoreAngles($geometry, resolveHelicopterStationConvergence$localTarget($ray, $invBase, candidate), 1.0)
         != null;
   }

   @JvmStatic
   public static final float stowedAngle$superbwarfare(float minimum, float maximum) {
      return Companion.stowedAngle$superbwarfare(minimum, maximum);
   }

   @JvmStatic
   @NotNull
   public static final VehicleAimController.Companion.ReloadStowStep stepReloadStow$superbwarfare(
      float previousYaw,
      float previousPitch,
      float targetYaw,
      float targetPitch,
      float minYaw,
      float maxYaw,
      float minPitch,
      float maxPitch,
      float yawRateDegreesPerSecond,
      float pitchRateDegreesPerSecond,
      float lockToleranceDegrees
   ) {
      return Companion.stepReloadStow$superbwarfare(
         previousYaw,
         previousPitch,
         targetYaw,
         targetPitch,
         minYaw,
         maxYaw,
         minPitch,
         maxPitch,
         yawRateDegreesPerSecond,
         pitchRateDegreesPerSecond,
         lockToleranceDegrees
      );
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final Vec3 serverAimLook$superbwarfare(@NotNull Entity controller) {
         Intrinsics.checkNotNullParameter(controller, "controller");
         return VehicleAimMath.INSTANCE.viewDirection(controller.getXRot(), controller.getYRot());
      }

      public final boolean stabilizerContinuous$superbwarfare(
         long previousTick, long now, @Nullable VehicleAimController.StabilizerContext previousContext, @NotNull VehicleAimController.StabilizerContext context
      ) {
         Intrinsics.checkNotNullParameter(context, "context");
         return previousTick == now - 1L && Intrinsics.areEqual(previousContext, context);
      }

      @Nullable
      public final Vec3 solveFcsLayDirection$superbwarfare(@NotNull NominalShotSnapshot snapshot, @NotNull Vec3 target) {
         Intrinsics.checkNotNullParameter(snapshot, "snapshot");
         Intrinsics.checkNotNullParameter(target, "target");
         VehicleRangeBallistics.Solution var10000 = VehicleRangeBallistics.solve$default(VehicleRangeBallistics.INSTANCE, snapshot, target, null, 4, null);
         return var10000 != null ? var10000.getDirection() : null;
      }

      @JvmStatic
      public final float stowedAngle$superbwarfare(float minimum, float maximum) {
         return minimum <= maximum ? Mth.clamp(0.0F, minimum, maximum) : 0.0F;
      }

      @JvmStatic
      @NotNull
      public final VehicleAimController.Companion.ReloadStowStep stepReloadStow$superbwarfare(
         float previousYaw,
         float previousPitch,
         float targetYaw,
         float targetPitch,
         float minYaw,
         float maxYaw,
         float minPitch,
         float maxPitch,
         float yawRateDegreesPerSecond,
         float pitchRateDegreesPerSecond,
         float lockToleranceDegrees
      ) {
         boolean fullYaw = VehicleAimMath.INSTANCE.isFullYawRange(minYaw, maxYaw);
         float yawError = fullYaw ? Mth.wrapDegrees(targetYaw - previousYaw) : targetYaw - previousYaw;
         float pitchError = targetPitch - previousPitch;
         float yawStep = Math.max(yawRateDegreesPerSecond, 225.0F) / 20.0F;
         float pitchStep = Math.max(pitchRateDegreesPerSecond, 90.0F) / 20.0F;
         float nextYaw = VehicleAimMath.INSTANCE.applyYawRange(previousYaw + Mth.clamp(yawError, -yawStep, yawStep), minYaw, maxYaw);
         float nextPitch = Mth.clamp(previousPitch + Mth.clamp(pitchError, -pitchStep, pitchStep), minPitch, maxPitch);
         float remainingYaw = fullYaw ? Mth.wrapDegrees(targetYaw - nextYaw) : targetYaw - nextYaw;
         boolean locked = Math.abs(remainingYaw) <= lockToleranceDegrees && Math.abs(targetPitch - nextPitch) <= lockToleranceDegrees;
         return new VehicleAimController.Companion.ReloadStowStep(nextYaw, nextPitch, locked);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }

            public static final class ReloadStowStep {
         private final float nextYaw;
         private final float nextPitch;
         private final boolean locked;

         public ReloadStowStep(float nextYaw, float nextPitch, boolean locked) {
            this.nextYaw = nextYaw;
            this.nextPitch = nextPitch;
            this.locked = locked;
         }

         public final float getNextYaw() {
            return this.nextYaw;
         }

         public final float getNextPitch() {
            return this.nextPitch;
         }

         public final boolean getLocked() {
            return this.locked;
         }

         public final float component1() {
            return this.nextYaw;
         }

         public final float component2() {
            return this.nextPitch;
         }

         public final boolean component3() {
            return this.locked;
         }

         @NotNull
         public final VehicleAimController.Companion.ReloadStowStep copy(float nextYaw, float nextPitch, boolean locked) {
            return new VehicleAimController.Companion.ReloadStowStep(nextYaw, nextPitch, locked);
         }

         // $VF: synthetic method
         public static VehicleAimController.Companion.ReloadStowStep copy$default(
            VehicleAimController.Companion.ReloadStowStep var0, float var1, float var2, boolean var3, int var4, Object var5
         ) {
            if ((var4 & 1) != 0) {
               var1 = var0.nextYaw;
            }

            if ((var4 & 2) != 0) {
               var2 = var0.nextPitch;
            }

            if ((var4 & 4) != 0) {
               var3 = var0.locked;
            }

            return var0.copy(var1, var2, var3);
         }

         @NotNull
         @Override
         public String toString() {
            return "ReloadStowStep(nextYaw=" + this.nextYaw + ", nextPitch=" + this.nextPitch + ", locked=" + this.locked + ")";
         }

         @Override
         public int hashCode() {
            int result = Float.hashCode(this.nextYaw);
            result = result * 31 + Float.hashCode(this.nextPitch);
            return result * 31 + Boolean.hashCode(this.locked);
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof VehicleAimController.Companion.ReloadStowStep var2)) {
               return false;
            } else if (Float.compare(this.nextYaw, var2.nextYaw) != 0) {
               return false;
            } else {
               return Float.compare(this.nextPitch, var2.nextPitch) != 0 ? false : this.locked == var2.locked;
            }
         }
      }
   }

      private static final class FcsNominalModel {
      @NotNull
      private final NominalBlockCollisionModel collision;
      @NotNull
      private final NominalMotionModel motion;
      @Nullable
      private final Double ownerDistanceLimitBlocks;

      public FcsNominalModel(@NotNull NominalBlockCollisionModel collision, @NotNull NominalMotionModel motion, @Nullable Double ownerDistanceLimitBlocks) {
         Intrinsics.checkNotNullParameter(collision, "collision");
         Intrinsics.checkNotNullParameter(motion, "motion");
         super();
         this.collision = collision;
         this.motion = motion;
         this.ownerDistanceLimitBlocks = ownerDistanceLimitBlocks;
      }

      // $VF: synthetic method
      public FcsNominalModel(NominalBlockCollisionModel var1, NominalMotionModel var2, Double var3, int var4, DefaultConstructorMarker var5) {
         if ((var4 & 4) != 0) {
            var3 = null;
         }

         this(var1, var2, var3);
      }

      @NotNull
      public final NominalBlockCollisionModel getCollision() {
         return this.collision;
      }

      @NotNull
      public final NominalMotionModel getMotion() {
         return this.motion;
      }

      @Nullable
      public final Double getOwnerDistanceLimitBlocks() {
         return this.ownerDistanceLimitBlocks;
      }

      @NotNull
      public final NominalBlockCollisionModel component1() {
         return this.collision;
      }

      @NotNull
      public final NominalMotionModel component2() {
         return this.motion;
      }

      @Nullable
      public final Double component3() {
         return this.ownerDistanceLimitBlocks;
      }

      @NotNull
      public final VehicleAimController.FcsNominalModel copy(
         @NotNull NominalBlockCollisionModel collision, @NotNull NominalMotionModel motion, @Nullable Double ownerDistanceLimitBlocks
      ) {
         Intrinsics.checkNotNullParameter(collision, "collision");
         Intrinsics.checkNotNullParameter(motion, "motion");
         return new VehicleAimController.FcsNominalModel(collision, motion, ownerDistanceLimitBlocks);
      }

      // $VF: synthetic method
      public static VehicleAimController.FcsNominalModel copy$default(
         VehicleAimController.FcsNominalModel var0, NominalBlockCollisionModel var1, NominalMotionModel var2, Double var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.collision;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.motion;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.ownerDistanceLimitBlocks;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "FcsNominalModel(collision=" + this.collision + ", motion=" + this.motion + ", ownerDistanceLimitBlocks=" + this.ownerDistanceLimitBlocks + ")";
      }

      @Override
      public int hashCode() {
         int result = this.collision.hashCode();
         result = result * 31 + this.motion.hashCode();
         return result * 31 + (this.ownerDistanceLimitBlocks == null ? 0 : this.ownerDistanceLimitBlocks.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleAimController.FcsNominalModel var2)) {
            return false;
         } else if (this.collision != var2.collision) {
            return false;
         } else {
            return this.motion != var2.motion ? false : Intrinsics.areEqual(this.ownerDistanceLimitBlocks, var2.ownerDistanceLimitBlocks);
         }
      }
   }

      private static final class LiveTurretContext {
      @NotNull
      private final Entity controller;
      private final int seatIndex;
      private final int weaponIndex;
      @NotNull
      private final VehicleAimProfile profile;

      public LiveTurretContext(@NotNull Entity controller, int seatIndex, int weaponIndex, @NotNull VehicleAimProfile profile) {
         Intrinsics.checkNotNullParameter(controller, "controller");
         Intrinsics.checkNotNullParameter(profile, "profile");
         super();
         this.controller = controller;
         this.seatIndex = seatIndex;
         this.weaponIndex = weaponIndex;
         this.profile = profile;
      }

      @NotNull
      public final Entity getController() {
         return this.controller;
      }

      public final int getSeatIndex() {
         return this.seatIndex;
      }

      public final int getWeaponIndex() {
         return this.weaponIndex;
      }

      @NotNull
      public final VehicleAimProfile getProfile() {
         return this.profile;
      }

      @NotNull
      public final Entity component1() {
         return this.controller;
      }

      public final int component2() {
         return this.seatIndex;
      }

      public final int component3() {
         return this.weaponIndex;
      }

      @NotNull
      public final VehicleAimProfile component4() {
         return this.profile;
      }

      @NotNull
      public final VehicleAimController.LiveTurretContext copy(@NotNull Entity controller, int seatIndex, int weaponIndex, @NotNull VehicleAimProfile profile) {
         Intrinsics.checkNotNullParameter(controller, "controller");
         Intrinsics.checkNotNullParameter(profile, "profile");
         return new VehicleAimController.LiveTurretContext(controller, seatIndex, weaponIndex, profile);
      }

      // $VF: synthetic method
      public static VehicleAimController.LiveTurretContext copy$default(
         VehicleAimController.LiveTurretContext var0, Entity var1, int var2, int var3, VehicleAimProfile var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.controller;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.seatIndex;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.weaponIndex;
         }

         if ((var5 & 8) != 0) {
            var4 = var0.profile;
         }

         return var0.copy(var1, var2, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "LiveTurretContext(controller="
            + this.controller
            + ", seatIndex="
            + this.seatIndex
            + ", weaponIndex="
            + this.weaponIndex
            + ", profile="
            + this.profile
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.controller.hashCode();
         result = result * 31 + Integer.hashCode(this.seatIndex);
         result = result * 31 + Integer.hashCode(this.weaponIndex);
         return result * 31 + this.profile.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleAimController.LiveTurretContext var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.controller, var2.controller)) {
            return false;
         } else if (this.seatIndex != var2.seatIndex) {
            return false;
         } else {
            return this.weaponIndex != var2.weaponIndex ? false : Intrinsics.areEqual(this.profile, var2.profile);
         }
      }
   }

      public static final class StabilizerContext {
      @NotNull
      private final UUID controller;
      private final int seatIndex;

      public StabilizerContext(@NotNull UUID controller, int seatIndex) {
         Intrinsics.checkNotNullParameter(controller, "controller");
         super();
         this.controller = controller;
         this.seatIndex = seatIndex;
      }

      @NotNull
      public final UUID getController() {
         return this.controller;
      }

      public final int getSeatIndex() {
         return this.seatIndex;
      }

      @NotNull
      public final UUID component1() {
         return this.controller;
      }

      public final int component2() {
         return this.seatIndex;
      }

      @NotNull
      public final VehicleAimController.StabilizerContext copy(@NotNull UUID controller, int seatIndex) {
         Intrinsics.checkNotNullParameter(controller, "controller");
         return new VehicleAimController.StabilizerContext(controller, seatIndex);
      }

      // $VF: synthetic method
      public static VehicleAimController.StabilizerContext copy$default(VehicleAimController.StabilizerContext var0, UUID var1, int var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.controller;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.seatIndex;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "StabilizerContext(controller=" + this.controller + ", seatIndex=" + this.seatIndex + ")";
      }

      @Override
      public int hashCode() {
         int result = this.controller.hashCode();
         return result * 31 + Integer.hashCode(this.seatIndex);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleAimController.StabilizerContext var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.controller, var2.controller) ? false : this.seatIndex == var2.seatIndex;
         }
      }
   }

      private static final class StabilizerResidual {
      private final float yaw;
      private final float pitch;
      @NotNull
      private final VehicleGunStabilizerSpec spec;

      public StabilizerResidual(float yaw, float pitch, @NotNull VehicleGunStabilizerSpec spec) {
         Intrinsics.checkNotNullParameter(spec, "spec");
         super();
         this.yaw = yaw;
         this.pitch = pitch;
         this.spec = spec;
      }

      public final float getYaw() {
         return this.yaw;
      }

      public final float getPitch() {
         return this.pitch;
      }

      @NotNull
      public final VehicleGunStabilizerSpec getSpec() {
         return this.spec;
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[VehicleAimChannel.values().length];

         try {
            var0[VehicleAimChannel.TURRET.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleAimChannel.PASSENGER_WEAPON.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
