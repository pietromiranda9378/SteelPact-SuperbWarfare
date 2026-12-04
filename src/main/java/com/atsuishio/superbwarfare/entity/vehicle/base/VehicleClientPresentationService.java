package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimController;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationFrame;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationSample;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfile;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.pose.StampedFlightPresentation;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentation;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehiclePoseSnapshot;
import com.atsuishio.superbwarfare.network.NetworkTelemetry;
import java.util.Iterator;
import java.util.Set;
import java.util.Map.Entry;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleClientPresentationService {
   @NotNull
   private final VehicleEntity vehicle;
   @NotNull
   private final VehicleClientPresentationStateOwner state;
   @NotNull
   private final VehicleAimController aimController;
   private boolean chassisCacheStationLocal;

   public VehicleClientPresentationService(
      @NotNull VehicleEntity vehicle, @NotNull VehicleClientPresentationStateOwner state, @NotNull VehicleAimController aimController
   ) {
      super();
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(aimController, "aimController");
      this.vehicle = vehicle;
      this.state = state;
      this.aimController = aimController;
   }

   @NotNull
   public final VehicleChassisPresentation resolveChassisPresentation(float partialTicks) {
      VehicleEntity $this$resolveChassisPresentation_u24lambda_u243 = this.vehicle;
      int $i$a$_with_VehicleClientPresentationService$resolveChassisPresentation$1 = 0;
      VehicleChassisPresentation var32;
      if (!$this$resolveChassisPresentation_u24lambda_u243.level().isClientSide) {
         Vec3 var10000 = this.state.getVehiclePoseCurrent().getAnchor();
         if (var10000 == null) {
            var10000 = $this$resolveChassisPresentation_u24lambda_u243.position();
         }

         Vec3 anchor = var10000;
         VehiclePoseSnapshot stationSeat = this.state.getVehiclePoseCurrent();
         float localStation = $this$resolveChassisPresentation_u24lambda_u243.getYRot();
         VehiclePoseSnapshot pose = (stationSeat).copy(stationSeat.getSequence(), stationSeat.getServerTick(), localStation, stationSeat.getBasePitchDegrees(), stationSeat.getBaseRollDegrees(), stationSeat.getPitchDegrees(), stationSeat.getRollDegrees(), stationSeat.getGroundBias(), stationSeat.getCollisionStepOffset(), stationSeat.getCollisionStepVelocity(), anchor);
         Intrinsics.checkNotNull(anchor);
         var32 = new VehicleChassisPresentation(pose, anchor, $this$resolveChassisPresentation_u24lambda_u243.getYRot(), $this$resolveChassisPresentation_u24lambda_u243.level().getGameTime(), 1.0F, pose.getSequence(), pose.getSequence(), 1, VehicleChassisPresentation.Mode.AUTHORITATIVE, 0.0, 0.0, 0.0F);
      } else {
         float partial = RangesKt.coerceIn(partialTicks, 0.0F, 1.0F);
         int partialBits = Float.floatToRawIntBits(partial);
         int stationSeat = $this$resolveChassisPresentation_u24lambda_u243.getPassengerWeaponStationControllerIndex();
         boolean localStation = stationSeat >= 0
            && $this$resolveChassisPresentation_u24lambda_u243.isPassengerStationLocalAim(
               stationSeat, $this$resolveChassisPresentation_u24lambda_u243.getSelectedWeapon(stationSeat)
            );
         var32 = this.state.getChassisPresentationCache();
         if (var32 != null) {
            VehicleChassisPresentation cached = var32;
            int $i$a$_let_VehicleClientPresentationService$resolveChassisPresentation$1$1 = 0;
            if (this.state.getChassisPresentationCacheTick() == $this$resolveChassisPresentation_u24lambda_u243.tickCount
               && this.state.getChassisPresentationCachePartialBits() == partialBits
               && this.chassisCacheStationLocal == localStation) {
               return cached;
            }
         }

         Vec3 legacyAnchor = $this$resolveChassisPresentation_u24lambda_u243.getLegacyInterpolatedPosition(partial);
         float legacyYaw = $this$resolveChassisPresentation_u24lambda_u243.isFixedWingFlightVehicle()
            ? $this$resolveChassisPresentation_u24lambda_u243.getYaw(partial)
            : Mth.rotLerp(partial, $this$resolveChassisPresentation_u24lambda_u243.yRotO, $this$resolveChassisPresentation_u24lambda_u243.getYRot());
         if ($this$resolveChassisPresentation_u24lambda_u243.usesStampedFlightPresentation()
            && this.state.getVehicleChassisPresentationTimeline().getDepth() > 0) {
            VehicleChassisPresentation var25 = this.state.getVehicleChassisPresentationTimeline().resolveRemote(partial);
            if (var25 != null) {
               StampedFlightPresentation var27 = StampedFlightPresentation.INSTANCE;
               int $i$a$_let_VehicleClientPresentationService$resolveChassisPresentation$1$result$1 = 0;
               var32 = var27.sampledTime(var25);
            } else {
               var32 = null;
            }
         } else if (!$this$resolveChassisPresentation_u24lambda_u243.getFlightStrategyOwnsAttitudeThisTick()
            && $this$resolveChassisPresentation_u24lambda_u243.resolveVehiclePoseProvider() != null) {
            PendingVehiclePoseAbsolute var35 = this.state.getVehiclePoseAbsolutePending();
            if (var35 != null ? var35.getHardDiscontinuity() : false) {
               PendingVehiclePoseAbsolute var36 = this.state.getVehiclePoseAbsolutePending();
               Intrinsics.checkNotNull(var36);
               PendingVehiclePoseAbsolute pending = var36;
               VehiclePoseSnapshot var14 = this.state.getVehiclePoseCurrent();
               Vec3 it = pending.getTarget();
               float var16 = pending.getWireYaw();
               VehiclePoseSnapshot pose = (var14).copy(var14.getSequence(), var14.getServerTick(), var16, var14.getBasePitchDegrees(), var14.getBaseRollDegrees(), var14.getPitchDegrees(), var14.getRollDegrees(), var14.getGroundBias(), var14.getCollisionStepOffset(), var14.getCollisionStepVelocity(), it);
               var32 = new VehicleChassisPresentation(pose, pending.getTarget(), pending.getWireYaw(), pose.getServerTick(), 1.0F, pose.getSequence(), pose.getSequence(), this.state.getVehicleChassisPresentationTimeline().getDepth(), VehicleChassisPresentation.Mode.DISCONTINUITY, 0.0, 0.0, 0.0F);
            } else {
               var32 = this.state.getVehicleChassisPresentationTimeline().resolveOwned(partial, legacyAnchor, legacyYaw);
            }
         } else {
            VehiclePoseSnapshot legacyPose = VehiclePoseSnapshot.IDENTITY
               .withAuthority(this.state.getVehiclePoseCurrent().getSequence(), this.state.getVehiclePoseCurrent().getServerTick(), legacyAnchor, legacyYaw);
            VehiclePoseSnapshot pose = !localStation
                  && (
                     $this$resolveChassisPresentation_u24lambda_u243.getFlightStrategyOwnsAttitudeThisTick()
                        || $this$resolveChassisPresentation_u24lambda_u243.isFixedWingFlightVehicle()
                        || $this$resolveChassisPresentation_u24lambda_u243.resolveVehicleFlightStrategy() != null
                  )
               ? legacyPose
               : legacyPose.withBasePose(
                  $this$resolveChassisPresentation_u24lambda_u243.getPitch(partial), $this$resolveChassisPresentation_u24lambda_u243.getRoll(partial)
               );
            var32 = new VehicleChassisPresentation(pose, legacyAnchor, legacyYaw, (double)$this$resolveChassisPresentation_u24lambda_u243.level().getGameTime() + partial, partial, pose.getSequence(), pose.getSequence(), 0, VehicleChassisPresentation.Mode.LEGACY, 0.0, 0.0, 0.0F);
         }

         if (var32 == null) {
            VehiclePoseSnapshot var38 = null;
            label68: {
               int $i$a$_run_VehicleClientPresentationService$resolveChassisPresentation$1$result$2 = 0;
               Vec3 var37 = this.state.getVehiclePoseCurrent().getAnchor();
               if (var37 != null) {
                  Vec3 it = var37;
                  int $i$a$_let_VehicleClientPresentationService$resolveChassisPresentation$1$result$2$fallback$1 = 0;
                  var38 = (this.state.getVehiclePoseCurrent()).copy(this.state.getVehiclePoseCurrent().getSequence(), this.state.getVehiclePoseCurrent().getServerTick(), this.state.getVehiclePoseCurrent().getChassisYawDegrees(), this.state.getVehiclePoseCurrent().getBasePitchDegrees(), this.state.getVehiclePoseCurrent().getBaseRollDegrees(), this.state.getVehiclePoseCurrent().getPitchDegrees(), this.state.getVehiclePoseCurrent().getRollDegrees(), this.state.getVehiclePoseCurrent().getGroundBias(), this.state.getVehiclePoseCurrent().getCollisionStepOffset(), this.state.getVehiclePoseCurrent().getCollisionStepVelocity(), it);
                  if (var38 != null) {
                     break label68;
                  }
               }

               var38 = VehiclePoseSnapshot.IDENTITY
                  .withAuthority(this.state.getVehiclePoseCurrent().getSequence(), this.state.getVehiclePoseCurrent().getServerTick(), legacyAnchor, legacyYaw);
            }

            VehiclePoseSnapshot fallback = var38;
            Vec3 var39 = fallback.getAnchor();
            if (var39 == null) {
               var39 = legacyAnchor;
            }

            Vec3 anchor = var39;
            var32 = new VehicleChassisPresentation(fallback, anchor, fallback.getChassisYawDegrees(), fallback.getServerTick(), 1.0F, fallback.getSequence(), fallback.getSequence(), this.state.getVehicleChassisPresentationTimeline().getDepth(), VehicleChassisPresentation.Mode.REMOTE_BASELINE, 0.0, 0.0, 0.0F);
         }

         VehicleChassisPresentation result = var32;
         this.state.setChassisPresentationCache(result);
         this.state.setChassisPresentationCacheTick($this$resolveChassisPresentation_u24lambda_u243.tickCount);
         this.state.setChassisPresentationCachePartialBits(partialBits);
         this.chassisCacheStationLocal = localStation;
         var32 = result;
      }

      return var32;
   }

   public final void invalidateChassisCache() {
      this.state.setChassisPresentationCache(null);
      this.state.setChassisPresentationCacheTick(Integer.MIN_VALUE);
   }

   @Nullable
   public final VehicleAimPresentationFrame resolveAimPresentationFrame(@Nullable Entity controller, float partialTicks) {
      this.vehicle.refreshClientAimPresentationFromSyncedData$superbwarfare(partialTicks);
      int seatIndex = this.vehicle.getSeatIndex(controller);
      if (seatIndex < 0) {
         return null;
      } else {
         int weaponIndex;
         VehicleAimChannel var6;
         label22: {
            weaponIndex = this.vehicle.getSelectedWeapon(seatIndex);
            VehicleAimProfile var10000 = this.vehicle.resolveVehicleAimProfile(seatIndex, weaponIndex);
            if (var10000 != null) {
               var6 = var10000.getChannel();
               if (var6 != null) {
                  break label22;
               }
            }

            VehicleAimSnapshot var7 = this.aimController.snapshot(seatIndex, weaponIndex);
            if (var7 == null) {
               return null;
            }

            var6 = var7.getChannel();
         }

         VehicleAimChannel channel = var6;
         return this.resolveAimPresentationFrame(channel, seatIndex, weaponIndex, partialTicks);
      }
   }

   @Nullable
   public final VehicleAimPresentationFrame resolveAimPresentationFrame(@NotNull VehicleAimChannel channel, int seatIndex, int weaponIndex, float partialTicks) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      VehicleEntity $this$resolveAimPresentationFrame_u24lambda_u249 = this.vehicle;
      int $i$a$_with_VehicleClientPresentationService$resolveAimPresentationFrame$1 = 0;
      $this$resolveAimPresentationFrame_u24lambda_u249.refreshClientAimPresentationFromSyncedData$superbwarfare(partialTicks);
      VehicleAimPresentationFrame var10000;
      if ($this$resolveAimPresentationFrame_u24lambda_u249.level().isClientSide
         && !$this$resolveAimPresentationFrame_u24lambda_u249.isWreck()
         && (
            $this$resolveAimPresentationFrame_u24lambda_u249.resolveVehicleFlightStrategy() == null
               || $this$resolveAimPresentationFrame_u24lambda_u249.usesStampedFlightPresentation()
               || $this$resolveAimPresentationFrame_u24lambda_u249.isPassengerStationLocalAim(seatIndex, weaponIndex)
         )
         && seatIndex >= 0
         && weaponIndex >= 0) {
         float partial = RangesKt.coerceIn(partialTicks, 0.0F, 1.0F);
         int partialBits = Float.floatToRawIntBits(partial);
         this.aimController
            .rebindCompatibleClientPresentation$superbwarfare(
               channel,
               seatIndex,
               weaponIndex,
               $this$resolveAimPresentationFrame_u24lambda_u249.getVehicleAimPresentationMode(seatIndex, weaponIndex),
               _a0 -> VehicleClientPresentationService.resolveAimPresentationFrame$lambda$9$lambda$4(this_with, seatIndex, weaponIndex, _a0)
            );
         int liveEpoch = $this$resolveAimPresentationFrame_u24lambda_u249.getAimPresentationEpoch();
         if (this.state.getAimPresentationContinuityEpoch() != liveEpoch) {
            this.state.getAimPresentationContinuity().clear();
            this.state.getAimPresentationResolvedSequences().clear();
            this.state.getAimPresentationTraceCacheHits().clear();
            this.state.getAimPresentationAdmissionReasons().clear();
            this.state.setAimPresentationContinuityEpoch(liveEpoch);
         }

         if (this.state.getAimPresentationCacheTick() != $this$resolveAimPresentationFrame_u24lambda_u249.tickCount
            || this.state.getAimPresentationCachePartialBits() != partialBits
            || this.state.getAimPresentationCacheEpoch() != liveEpoch) {
            this.state.getAimPresentationCache().clear();
            this.state.getAimPresentationTraceCacheHits().clear();
            this.state.setAimPresentationCacheTick($this$resolveAimPresentationFrame_u24lambda_u249.tickCount);
            this.state.setAimPresentationCachePartialBits(partialBits);
            this.state.setAimPresentationCacheEpoch(liveEpoch);
         }

         AimPresentationCacheKey key = new AimPresentationCacheKey(channel, seatIndex, weaponIndex);
         if (this.state.getAimPresentationCache().containsKey(key)) {
            if (this.state.getAimPresentationTraceCacheHits().add(key)) {
               $this$resolveAimPresentationFrame_u24lambda_u249.recordAimPresentationFrameTrace$superbwarfare(
                  key, this.state.getAimPresentationCache().get(key), partialBits, liveEpoch, true
               );
            }

            var10000 = this.state.getAimPresentationCache().get(key);
         } else {
            VehicleAimPresentationFrame direct = $this$resolveAimPresentationFrame_u24lambda_u249.buildAimPresentationFrame$superbwarfare(key, partial);
            if (direct != null) {
               if (!direct.getContinuityReprojected() && !direct.getAim().getTailHeld() && !direct.getAim().getContextRebound()) {
                  this.state.getAimPresentationContinuity().put(key, direct);
               }

               var10000 = direct;
            } else {
               var10000 = this.state.getAimPresentationContinuity().get(key);
               label98:
               if (var10000 == null) {
                  Object var34 = null;
                  Set var31 = this.state.getAimPresentationContinuity().entrySet();
                  Intrinsics.checkNotNullExpressionValue(var31, "<get-entries>(...)");
                  Iterable $this$firstOrNull$iv = var31;
                  int $i$f$firstOrNull = 0;
                  Iterator previous = $this$firstOrNull$iv.iterator();

                  while (true) {
                     if (!previous.hasNext()) {
                        var34 = null;
                        break;
                     }

                     Object element$iv = previous.next();
                     Entry reboundWeaponName = (Entry)element$iv;
                     int $i$a$_firstOrNull_VehicleClientPresentationService$resolveAimPresentationFrame$1$result$continuity$1 = 0;
                     Intrinsics.checkNotNull(reboundWeaponName);
                     Object var32 = reboundWeaponName.getKey();
                     Intrinsics.checkNotNullExpressionValue(var32, "component1(...)");
                     AimPresentationCacheKey candidateKey = (AimPresentationCacheKey)var32;
                     var32 = reboundWeaponName.getValue();
                     Intrinsics.checkNotNullExpressionValue(var32, "component2(...)");
                     VehicleAimPresentationFrame candidate = (VehicleAimPresentationFrame)var32;
                     if (candidateKey.getChannel() == channel
                        && candidateKey.getSeatIndex() == seatIndex
                        && candidate.getPresentationEpoch() == liveEpoch
                        && $this$resolveAimPresentationFrame_u24lambda_u249.sharesClientPhysicalAimSemantics$superbwarfare(
                           seatIndex, candidateKey.getWeaponIndex(), weaponIndex
                        )) {
                        var34 = element$iv;
                        break;
                     }
                  }

                  Entry var20 = (Entry)var34;
                  if (var20 != null) {
                     VehicleAimPresentationFrame var24 = (VehicleAimPresentationFrame)var20.getValue();
                     if (var24 != null) {
                        int $i$a$_let_VehicleClientPresentationService$resolveAimPresentationFrame$1$result$continuity$2 = 0;
                        String var35 = $this$resolveAimPresentationFrame_u24lambda_u249.getGunName(seatIndex, weaponIndex);
                        if (var35 == null) {
                           var10000 = null;
                        } else {
                           String reboundWeaponName = var35;
                           var10000 = VehicleAimPresentationFrame.copy$default(
                              var24,
                              null,
                              0,
                              null,
                              0,
                              weaponIndex,
                              reboundWeaponName,
                              null,
                              var24.getAim().copy(var24.getAim().getChannel(), var24.getAim().getSeatIndex(), weaponIndex, var24.getAim().getMode(), var24.getAim().getActualYaw(), var24.getAim().getActualPitch(), var24.getAim().getPresentationServerTick(), var24.getAim().getSourceServerTick(), var24.getAim().getTailHeld(), var24.getAim().getContextRebound(), var24.getAim().getLowerSequence(), var24.getAim().getUpperSequence(), var24.getAim().getAlpha(), false, var24.getAim().getLaidRangeBlocks()),
                              null,
                              null,
                              0.0F,
                              0.0F,
                              null,
                              null,
                              null,
                              null,
                              null,
                              0,
                              false,
                              524111,
                              null
                           );
                        }
                        break label98;
                     }
                  }

                  var10000 = null;
               }

               VehicleAimPresentationFrame continuity = var10000;
               if (continuity != null) {
                  int $i$a$_let_VehicleClientPresentationService$resolveAimPresentationFrame$1$result$1 = 0;
                  var10000 = $this$resolveAimPresentationFrame_u24lambda_u249.reprojectAimPresentationContinuity(continuity, partial);
               } else {
                  var10000 = null;
               }
            }

            VehicleAimPresentationFrame result = var10000;
            this.state.getAimPresentationCache().put(key, result);
            if (result != null) {
               int $i$a$_let_VehicleClientPresentationService$resolveAimPresentationFrame$1$2 = 0;
               Integer var37 = this.state.getAimPresentationResolvedSequences().get(key);
               int var26 = result.getAim().getUpperSequence();
               if (var37 == null || var37 != var26) {
                  this.state.getAimPresentationResolvedSequences().put(key, result.getAim().getUpperSequence());
                  NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "aim.snapshot.resolved", 0, 0, 0, 0, 0L, 62, null);
               }
            }

            $this$resolveAimPresentationFrame_u24lambda_u249.recordAimPresentationFrameTrace$superbwarfare(key, result, partialBits, liveEpoch, false);
            var10000 = result;
         }
      } else {
         $this$resolveAimPresentationFrame_u24lambda_u249.recordAimPresentationAdmission$superbwarfare(
            new AimPresentationCacheKey(channel, seatIndex, weaponIndex), AimPresentationAdmissionReason.REJECT_APPLICABILITY
         );
         var10000 = null;
      }

      return var10000;
   }

   private static final boolean resolveAimPresentationFrame$lambda$9$lambda$4(
      VehicleEntity $this_with, int $seatIndex, int $weaponIndex, int previousWeaponIndex
   ) {
      Intrinsics.checkNotNullParameter($this_with, "$this_with");
      return $this_with.sharesClientPhysicalAimSemantics$superbwarfare($seatIndex, previousWeaponIndex, $weaponIndex);
   }
}
