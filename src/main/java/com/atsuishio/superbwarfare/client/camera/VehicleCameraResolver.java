package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimMode;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimOpticalCameraPolicy;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationFrame;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimReticleProfileProvider;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimReticleRole;
import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleCameraMode;
import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleCameraPoliciesKt;
import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleSeatPoseResolver;
import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleSeatPoseSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterPilotInputPolicy;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleAttachmentSnapshot;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ShootPos;
import com.atsuishio.superbwarfare.data.vehicle.subdata.CameraPos;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.atsuishio.superbwarfare.event.ClientMouseHandler;
import com.atsuishio.superbwarfare.tools.CameraTool;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Vector4d;

public final class VehicleCameraResolver {
   @NotNull
   public static final VehicleCameraResolver INSTANCE = new VehicleCameraResolver();
   @NotNull
   private static final LinkedHashMap<UUID, VehicleCameraResolver.HeldWeaponView> heldWeaponViews = new LinkedHashMap<>(32, 0.75F, true);
   @NotNull
   private static final LinkedHashMap<UUID, VehicleCameraResolver.CachedSeatPose> cachedSeatPoses = new LinkedHashMap<>(32, 0.75F, true);
   @NotNull
   private static final LinkedHashMap<UUID, VehicleCameraResolver.CameraSessionKey> cameraSessions = new LinkedHashMap<>(32, 0.75F, true);
   @NotNull
   private static final LinkedHashMap<UUID, Boolean> freeCameraSessions = new LinkedHashMap<>(32, 0.75F, true);
   @NotNull
   private static final LinkedHashMap<UUID, VehicleCameraResolver.ThirdPersonFlightView> thirdPersonFlightViews = new LinkedHashMap<>(32, 0.75F, true);
   private static final int MAX_HELD_WEAPON_VIEWS = 64;
   private static final int MAX_CAMERA_SESSIONS = 64;
   private static final long WEAPON_VIEW_HOLD_TICKS = 3L;

   private VehicleCameraResolver() {
   }

   @Nullable
   public final Vec2 rotation(@NotNull VehicleCameraRequest request) {
      Intrinsics.checkNotNullParameter(request, "request");
      int $i$a$_with_VehicleCameraResolver$rotation$1 = 0;
      FixedWingThirdPersonAngles thirdPersonFlight = INSTANCE.thirdPersonFlightAngles(request);
      Vec2 var10000 = AircraftArmamentClient.cameraRotation(request.getVehicle(), request.getPartialTicks());
      if (var10000 != null) {
         Vec2 it = var10000;
         int $i$a$_let_VehicleCameraResolver$rotation$1$1 = 0;
         return it;
      } else {
         var10000 = HelicopterWtCamera.INSTANCE.rotation$superbwarfare(request);
         if (var10000 != null) {
            Vec2 it = var10000;
            int $i$a$_let_VehicleCameraResolver$rotation$1$2 = 0;
            return it;
         } else {
            VehicleAimReticleRole var29 = null;
            int seatIndex;
            int selectedWeaponIndex;
            label202: {
               seatIndex = request.getVehicle().getSeatIndex((Entity)request.getPlayer());
               selectedWeaponIndex = seatIndex >= 0 ? request.getVehicle().getPrimaryWeaponIndex(seatIndex) : -1;
               VehicleEntity seatZoom = request.getVehicle();
               VehicleAimReticleProfileProvider weaponAttachmentZoom = seatZoom instanceof VehicleAimReticleProfileProvider
                  ? (VehicleAimReticleProfileProvider)seatZoom
                  : null;
               if (weaponAttachmentZoom != null) {
                  VehicleAimReticleRole var23 = weaponAttachmentZoom.getVehicleAimReticleRole(seatIndex, selectedWeaponIndex);
                  if (var23 != null) {
                     var29 = var23;
                     break label202;
                  }
               }

               var29 = VehicleAimReticleRole.OTHER;
            }

            VehicleAimReticleRole reticleRole = var29;
            INSTANCE.trackCameraSession(request, reticleRole.getOpticalCameraPolicy());
            boolean weaponAttachmentZoom = request.getZoom()
               && request.getFirstPerson()
               && reticleRole.getOpticalCameraPolicy() == VehicleAimOpticalCameraPolicy.WEAPON_ATTACHMENT;
            boolean seatZoom = request.getZoom() && request.getFirstPerson() && reticleRole.getOpticalCameraPolicy() != VehicleAimOpticalCameraPolicy.FOV_ONLY;
            VehicleAimMode aimMode = seatIndex >= 0
               ? request.getVehicle().getVehicleAimPresentationMode(seatIndex, selectedWeaponIndex)
               : VehicleAimMode.INACTIVE;
            if (request.getFirstPerson()
               && request.getVehicle().isFixedWingFlightVehicle()
               && !request.getVehicle().isPassengerStationLocalAimController((Entity)request.getPlayer())) {
               return FixedWingNoseCamera.INSTANCE
                  .limit$superbwarfare(
                     request,
                     aircraftRotation$default(
                        INSTANCE,
                        request.getVehicle(),
                        request.getPartialTicks(),
                        request.getVehicle().getResolvedChassisYaw(request.getPartialTicks()),
                        0.0F,
                        8,
                        null
                     )
                  );
            } else if (request.getFirstPerson()
               && HelicopterPilotInputPolicy.bodyJoystickCamera(
                  request.getVehicle().getVehicleType() == VehicleType.HELICOPTER && request.getVehicle().usesRotorCoupledHelicopterControls(),
                  seatIndex == 0 && request.getVehicle().getNthEntity(0) == request.getPlayer(),
                  request.getVehicle().usesPilotIntentSteering(),
                  request.getZoom()
               )) {
               return aircraftRotation$default(
                  INSTANCE,
                  request.getVehicle(),
                  request.getPartialTicks(),
                  request.getVehicle().getResolvedChassisYaw(request.getPartialTicks()),
                  0.0F,
                  8,
                  null
               );
            } else if (request.getFirstPerson()
               && VehicleCameraPoliciesKt.controlsPlayerLookAim(request.getVehicle(), (Entity)request.getPlayer(), seatIndex, selectedWeaponIndex, aimMode)) {
               return new Vec2(request.getPlayer().getYRot(), request.getPlayer().getXRot());
            } else {
               VehicleSeatPoseSnapshot pose = seatIndex >= 0 && request.getFirstPerson()
                  ? INSTANCE.resolveSeatPose(request.getVehicle(), request.getPlayer(), request.getPartialTicks(), seatIndex, selectedWeaponIndex, seatZoom)
                  : null;
               VehicleCameraMode poseCameraMode = pose != null ? pose.cameraMode(aimMode) : null;
               if (request.getFirstPerson() && poseCameraMode == VehicleCameraMode.PLAYER_LOOK_AIM) {
                  return new Vec2(request.getPlayer().getYRot(), request.getPlayer().getXRot());
               } else {
                  GunData gunData = seatIndex >= 0 ? request.getVehicle().getGunData((Entity)request.getPlayer()) : null;
                  if (weaponAttachmentZoom && gunData != null) {
                     ShootPos view = gunData.get(GunProp.SHOOT_POS);
                     CharSequence direction = view.getViewDirectionAttachment();
                     if (direction != null && !StringsKt.isBlank(direction) || view.getViewDirection() != null) {
                        if (INSTANCE.usesCoherentCameraAttachments(request.getVehicle(), request.getPlayer(), request.getFirstPerson())) {
                           VehicleCameraResolver.WeaponViewPose var27 = INSTANCE.resolveWeaponViewPose(
                              request.getVehicle(),
                              request.getPlayer(),
                              request.getPartialTicks(),
                              seatIndex,
                              selectedWeaponIndex,
                              view.getViewAttachment(),
                              view.getViewDirectionAttachment()
                           );
                           return var27 != null ? var27.getRotation() : null;
                        }

                        var10000 = INSTANCE.rotationFromDirection(request.getVehicle().getViewVec((Entity)request.getPlayer(), request.getPartialTicks()));
                        if (var10000 != null) {
                           Vec2 it = var10000;
                           int $i$a$_let_VehicleCameraResolver$rotation$1$3 = 0;
                           return it;
                        }
                     }
                  }

                  if (pose == null || poseCameraMode == null || !request.getFirstPerson() && poseCameraMode == VehicleCameraMode.PLAYER_LOOK_AIM) {
                     SeatInfo var32 = (SeatInfo)CollectionsKt.getOrNull(request.getVehicle().computed().seats(), seatIndex);
                     if (var32 != null) {
                        CameraPos var33 = var32.getCameraPos();
                        if (var33 != null) {
                           CameraPos cameraData = var33;
                           if (request.getVehicle().useAircraftCamera(seatIndex)) {
                              if (!request.getFirstPerson() && INSTANCE.isHelicopterChase(request.getVehicle())) {
                                 return INSTANCE.helicopterChaseRotation(
                                    request.getVehicle(),
                                    request.getPartialTicks(),
                                    AircraftChaseCameraOffset.INSTANCE.chase(request.getVehicle().getVehicleType(), cameraData.getAircraftCameraPos())
                                 );
                              }

                              return thirdPersonFlight != null
                                 ? INSTANCE.aircraftRotation(
                                    request.getVehicle(), request.getPartialTicks(), thirdPersonFlight.yaw(), thirdPersonFlight.pitch()
                                 )
                                 : aircraftRotation$default(INSTANCE, request.getVehicle(), request.getPartialTicks(), 0.0F, 0.0F, 12, null);
                           }

                           if (!weaponAttachmentZoom && !request.getFirstPerson()) {
                              return null;
                           }

                           if (INSTANCE.usesCoherentCameraAttachments(request.getVehicle(), request.getPlayer(), request.getFirstPerson())) {
                              return null;
                           }

                           Vec3 direction = request.getVehicle().cameraDirection((Entity)request.getPlayer(), request.getPartialTicks());
                           return new Vec2(-((float)VehicleVecUtils.getYRotFromVector(direction)), -((float)VehicleVecUtils.getXRotFromVector(direction)));
                        }
                     }

                     return null;
                  } else {
                     return switch (poseCameraMode) {
                        case PLAYER_LOOK_AIM -> new Vec2(request.getPlayer().getYRot(), request.getPlayer().getXRot());
                        case AIRCRAFT_FREELOOK -> aircraftRotation$default(INSTANCE, request.getVehicle(), request.getPartialTicks(), 0.0F, 0.0F, 12, null);
                        case FIXED_ATTACHMENT -> INSTANCE.rotationFromDirection(pose.getDirection());
                        default -> throw new NoWhenBranchMatchedException();
                     };
                  }
               }
            }
         }
      }
   }

   @Nullable
   public final Vec3 position(@NotNull VehicleCameraRequest request) {
      Intrinsics.checkNotNullParameter(request, "request");
      int $i$a$_with_VehicleCameraResolver$position$1 = 0;
      FixedWingThirdPersonAngles thirdPersonFlight = INSTANCE.thirdPersonFlightAngles(request);
      Vec3 var10000 = AircraftArmamentClient.cameraPosition(request.getVehicle(), request.getPartialTicks());
      if (var10000 != null) {
         Vec3 it = var10000;
         int $i$a$_let_VehicleCameraResolver$position$1$1 = 0;
         return it;
      } else {
         var10000 = HelicopterWtCamera.INSTANCE.position$superbwarfare(request);
         if (var10000 != null) {
            Vec3 it = var10000;
            int $i$a$_let_VehicleCameraResolver$position$1$2 = 0;
            return it;
         } else {
            var10000 = FixedWingNoseCamera.INSTANCE.position$superbwarfare(request);
            if (var10000 != null) {
               Vec3 it = var10000;
               int $i$a$_let_VehicleCameraResolver$position$1$3 = 0;
               return it;
            } else {
               VehicleAimReticleRole var40 = null;
               int seatIndex;
               int selectedWeaponIndex;
               label164: {
                  seatIndex = request.getVehicle().getSeatIndex((Entity)request.getPlayer());
                  selectedWeaponIndex = seatIndex >= 0 ? request.getVehicle().getPrimaryWeaponIndex(seatIndex) : -1;
                  VehicleEntity seatZoom = request.getVehicle();
                  VehicleAimReticleProfileProvider weaponAttachmentZoom = seatZoom instanceof VehicleAimReticleProfileProvider
                     ? (VehicleAimReticleProfileProvider)seatZoom
                     : null;
                  if (weaponAttachmentZoom != null) {
                     VehicleAimReticleRole var25 = weaponAttachmentZoom.getVehicleAimReticleRole(seatIndex, selectedWeaponIndex);
                     if (var25 != null) {
                        var40 = var25;
                        break label164;
                     }
                  }

                  var40 = VehicleAimReticleRole.OTHER;
               }

               VehicleAimReticleRole reticleRole = var40;
               INSTANCE.trackCameraSession(request, reticleRole.getOpticalCameraPolicy());
               boolean weaponAttachmentZoom = request.getZoom()
                  && request.getFirstPerson()
                  && reticleRole.getOpticalCameraPolicy() == VehicleAimOpticalCameraPolicy.WEAPON_ATTACHMENT;
               boolean seatZoom = request.getZoom()
                  && request.getFirstPerson()
                  && reticleRole.getOpticalCameraPolicy() != VehicleAimOpticalCameraPolicy.FOV_ONLY;
               GunData gunData = seatIndex >= 0 ? request.getVehicle().getGunData((Entity)request.getPlayer()) : null;
               if (weaponAttachmentZoom && gunData != null) {
                  ShootPos view = gunData.get(GunProp.SHOOT_POS);
                  CharSequence transform = view.getViewAttachment();
                  if (transform != null && !StringsKt.isBlank(transform) || view.getViewPosition() != null) {
                     if (INSTANCE.usesCoherentCameraAttachments(request.getVehicle(), request.getPlayer(), request.getFirstPerson())) {
                        VehicleCameraResolver.WeaponViewPose var31 = INSTANCE.resolveWeaponViewPose(
                           request.getVehicle(),
                           request.getPlayer(),
                           request.getPartialTicks(),
                           seatIndex,
                           selectedWeaponIndex,
                           view.getViewAttachment(),
                           view.getViewDirectionAttachment()
                        );
                        return var31 != null ? var31.getPosition() : null;
                     }

                     var10000 = request.getVehicle().getViewPos((Entity)request.getPlayer(), request.getPartialTicks());
                     if (var10000 != null) {
                        Vec3 it = var10000;
                        int $i$a$_let_VehicleCameraResolver$position$1$4 = 0;
                        return it;
                     }
                  }
               }

               if (seatIndex >= 0 && request.getFirstPerson()) {
                  VehicleSeatPoseSnapshot var27 = INSTANCE.resolveSeatPose(
                     request.getVehicle(), request.getPlayer(), request.getPartialTicks(), seatIndex, selectedWeaponIndex, seatZoom
                  );
                  if (var27 != null) {
                     int $i$a$_let_VehicleCameraResolver$position$1$5 = 0;
                     return var27.getEyePosition();
                  }
               }

               SeatInfo var42 = (SeatInfo)CollectionsKt.getOrNull(request.getVehicle().computed().seats(), seatIndex);
               if (var42 != null) {
                  CameraPos var43 = var42.getCameraPos();
                  if (var43 != null) {
                     CameraPos data = var43;
                     if (request.getFirstPerson()) {
                        if (INSTANCE.usesCoherentCameraAttachments(request.getVehicle(), request.getPlayer(), request.getFirstPerson())) {
                           return null;
                        }

                        return seatZoom
                           ? (
                              gunData == null || gunData.get(GunProp.SHOOT_POS).getViewPosition() == null
                                 ? request.getVehicle().getZoomPos((Entity)request.getPlayer(), request.getPartialTicks())
                                 : (
                                    weaponAttachmentZoom
                                       ? request.getVehicle().getViewPos((Entity)request.getPlayer(), request.getPartialTicks())
                                       : request.getVehicle().getZoomPos((Entity)request.getPlayer(), request.getPartialTicks())
                                 )
                           )
                           : request.getVehicle().getCameraPos((Entity)request.getPlayer(), request.getPartialTicks());
                     }

                     if (!request.getVehicle().useAircraftCamera(seatIndex)) {
                        return null;
                     }

                     if (INSTANCE.isHelicopterChase(request.getVehicle())) {
                        Vec3 offset = AircraftChaseCameraOffset.INSTANCE.chase(request.getVehicle().getVehicleType(), data.getAircraftCameraPos());
                        VehicleCameraResolver.HelicopterChaseView chase = INSTANCE.helicopterChaseView(request.getVehicle(), request.getPartialTicks(), offset);
                        Vec2 var44 = VehicleFreeCameraController.rotationOverride(request.getPlayer(), request.getVehicle());
                        if (var44 == null) {
                           var44 = chase.getRotation();
                        }

                        Vec2 view = var44;
                        Vec3 position = AircraftCameraPivot.INSTANCE.orbit(chase.getCenter(), view.x, view.y, chase.getRadius());
                        Vector4d var45 = new Vector4d(position.x, position.y, position.z, 1.0);
                        Matrix4d var10001 = new Matrix4d().translation(chase.getCenter().x, chase.getCenter().y, chase.getCenter().z);
                        Intrinsics.checkNotNullExpressionValue(var10001, "translation(...)");
                        return CameraTool.maxZoom(var45, var10001);
                     }

                     Matrix4d transform = request.getVehicle().getClientVehicleTransform(request.getPartialTicks());
                     Vec2 heldView = VehicleFreeCameraController.rotationOverride(request.getPlayer(), request.getVehicle());
                     if (heldView != null) {
                        transform.setRotationYXZ(Math.toRadians(-heldView.x), Math.toRadians(heldView.y), 0.0);
                     } else if (thirdPersonFlight != null) {
                        thirdPersonFlight.applyOrbitRotation(transform, ClientMouseHandler.freeCameraYaw, ClientMouseHandler.freeCameraPitch);
                     }

                     Vec3 chaseOffset = AircraftChaseCameraOffset.INSTANCE.chase(request.getVehicle().getVehicleType(), data.getAircraftCameraPos());
                     Vector4d maxCameraPosition = request.getVehicle()
                        .transformPosition(
                           transform,
                           chaseOffset.x,
                           chaseOffset.y + 0.1 * ClientMouseHandler.custom3pDistanceLerp,
                           chaseOffset.z - ClientMouseHandler.custom3pDistanceLerp
                        );
                     if (request.getVehicle().isFixedWingFlightVehicle() && heldView == null) {
                        Vec2 offset = FixedWingDynamicCamera.INSTANCE.offset(request.getVehicle(), request.getPartialTicks());
                        float pitchOffset = FixedWingCameraOrbit.INSTANCE
                           .pitchOffsetForBranch(
                              request.getVehicle().getResolvedChassisYaw(request.getPartialTicks()),
                              thirdPersonFlight != null ? thirdPersonFlight.yaw() : request.getVehicle().getResolvedChassisYaw(request.getPartialTicks()),
                              offset.y
                           );
                        if (!FixedWingCameraOrbit.INSTANCE
                           .apply(
                              maxCameraPosition,
                              transform.m30(),
                              transform.m31(),
                              transform.m32(),
                              (float)(
                                 (thirdPersonFlight != null ? thirdPersonFlight.yaw() : request.getVehicle().getResolvedChassisYaw(request.getPartialTicks()))
                                    - ClientMouseHandler.freeCameraYaw
                              ),
                              offset.x,
                              pitchOffset
                           )) {
                           return null;
                        }
                     }

                     return CameraTool.maxZoom(maxCameraPosition, transform);
                  }
               }

               return null;
            }
         }
      }
   }

   private final boolean isHelicopterChase(VehicleEntity vehicle) {
      return vehicle.getVehicleType() == VehicleType.HELICOPTER;
   }

   private final VehicleCameraResolver.HelicopterChaseView helicopterChaseView(VehicleEntity vehicle, float partialTicks, Vec3 offset) {
      Vec3 center = AircraftCameraPivot.INSTANCE.center(vehicle, partialTicks);
      Matrix4d neutral = VehicleVecUtils.INSTANCE
         .getClientVehicleYawOffsetTransform(vehicle, partialTicks)
         .setRotationYXZ(Math.toRadians(-vehicle.getResolvedChassisYaw(partialTicks)), 0.0, 0.0);
      double distance = ClientMouseHandler.custom3pDistanceLerp;
      Intrinsics.checkNotNull(neutral);
      Vector4d point = vehicle.transformPosition(neutral, offset.x, offset.y + 0.1 * distance, offset.z - distance);
      Vec2 framing = AircraftCameraPivot.INSTANCE.lookAt(center, new Vec3(point.x, point.y, point.z));
      Vec2 lead = FixedWingDynamicCamera.INSTANCE.offset(vehicle, partialTicks);
      return new VehicleCameraResolver.HelicopterChaseView(
         center,
         RangesKt.coerceAtLeast(center.distanceTo(new Vec3(point.x, point.y, point.z)), 1.0),
         new Vec2((float)(framing.x - ClientMouseHandler.freeCameraYaw + lead.x), (float)(framing.y + ClientMouseHandler.freeCameraPitch + lead.y))
      );
   }

   private final Vec2 helicopterChaseRotation(VehicleEntity vehicle, float partialTicks, Vec3 offset) {
      return this.helicopterChaseView(vehicle, partialTicks, offset).getRotation();
   }

   @NotNull
   public final VehicleCameraResolver.ChaseFrame helicopterChaseFrame$superbwarfare(@NotNull VehicleEntity vehicle, float partialTicks, @NotNull Vec3 offset) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(offset, "offset");
      VehicleCameraResolver.HelicopterChaseView it = this.helicopterChaseView(vehicle, partialTicks, offset);
      int $i$a$_let_VehicleCameraResolver$helicopterChaseFrame$1 = 0;
      return new VehicleCameraResolver.ChaseFrame(it.getCenter(), it.getRadius());
   }

   private final Vec2 aircraftRotation(VehicleEntity vehicle, float partialTicks, float bodyYaw, float bodyPitch) {
      double baseYaw = bodyYaw - ClientMouseHandler.freeCameraYaw;
      double basePitch = bodyPitch + ClientMouseHandler.freeCameraPitch;
      Vec2 offset = FixedWingDynamicCamera.INSTANCE.offset(vehicle, partialTicks);
      float pitchOffset = FixedWingCameraOrbit.INSTANCE.pitchOffsetForBranch(vehicle.getResolvedChassisYaw(partialTicks), bodyYaw, offset.y);
      return new Vec2((float)(baseYaw + offset.x), (float)(basePitch + pitchOffset));
   }

   // $VF: synthetic method
   static Vec2 aircraftRotation$default(VehicleCameraResolver var0, VehicleEntity var1, float var2, float var3, float var4, int var5, Object var6) {
      if ((var5 & 4) != 0) {
         var3 = var1.isFixedWingFlightVehicle() ? var1.getResolvedChassisYaw(var2) : var1.getYaw(var2);
      }

      if ((var5 & 8) != 0) {
         var4 = var1.getPitch(var2);
      }

      return var0.aircraftRotation(var1, var2, var3, var4);
   }

   private final FixedWingThirdPersonAngles thirdPersonFlightAngles(VehicleCameraRequest request) {
      int $i$a$_with_VehicleCameraResolver$thirdPersonFlightAngles$1 = 0;
      int seat = request.getVehicle().getSeatIndex((Entity)request.getPlayer());
      if (!request.getFirstPerson()) {
         float type = request.getPartialTicks();
         if (!Float.isInfinite(type)
            && !Float.isNaN(type)
            && request.getVehicle().isFixedWingFlightVehicle()
            && request.getPlayer().getVehicle() == request.getVehicle()
            && !request.getVehicle().isRemoved()
            && !request.getVehicle().isWreck()
            && seat >= 0
            && request.getVehicle().useAircraftCamera(seat)
            && !request.getVehicle().isPassengerStationLocalAimController((Entity)request.getPlayer())
            && !AircraftArmamentClient.isPodActive(request.getVehicle())) {
            CameraType typex = Minecraft.getInstance().options.getCameraType();
            VehicleCameraResolver.ThirdPersonFlightView cached = thirdPersonFlightViews.get(request.getPlayer().getUUID());
            if (cached == null
               || cached.getVehicle() != request.getVehicle()
               || cached.getLevel() != request.getVehicle().level()
               || cached.getSeat() != seat
               || cached.getView() != typex
               || request.getVehicle().tickCount < cached.getTick()) {
               VehicleEntity var10002 = request.getVehicle();
               Level var10003 = request.getVehicle().level();
               Intrinsics.checkNotNullExpressionValue(var10003, "level(...)");
               Intrinsics.checkNotNull(typex);
               cached = new VehicleCameraResolver.ThirdPersonFlightView(var10002, var10003, seat, typex, request.getVehicle().tickCount, null, 32, null);
               thirdPersonFlightViews.put(request.getPlayer().getUUID(), cached);

               while (thirdPersonFlightViews.size() > 64) {
                  Iterator iterator = thirdPersonFlightViews.entrySet().iterator();
                  iterator.next();
                  iterator.remove();
               }
            }

            cached.setTick(request.getVehicle().tickCount);
            if (!cached.getAngles()
               .update(request.getVehicle().getResolvedChassisYaw(request.getPartialTicks()), request.getVehicle().getPitch(request.getPartialTicks()))) {
               thirdPersonFlightViews.remove(request.getPlayer().getUUID());
               return null;
            }

            return cached.getAngles().presentation(VehicleFreeCameraController.hasPresentation(request.getPlayer(), request.getVehicle()));
         }
      }

      thirdPersonFlightViews.remove(request.getPlayer().getUUID());
      return null;
   }

   private final Vec2 rotationFromDirection(Vec3 direction) {
      if (direction != null) {
         int $i$a$_takeIf_VehicleCameraResolver$rotationFromDirection$1 = 0;
         Vec3 var2 = direction.lengthSqr() > 1.0E-8 ? direction : null;
         if (var2 != null) {
            $i$a$_takeIf_VehicleCameraResolver$rotationFromDirection$1 = 0;
            return new Vec2(-((float)VehicleVecUtils.getYRotFromVector(var2)), -((float)VehicleVecUtils.getXRotFromVector(var2)));
         }
      }

      return null;
   }

   private final boolean usesCoherentCameraAttachments(VehicleEntity vehicle, Player player, boolean firstPerson) {
      int seat = vehicle.getSeatIndex((Entity)player);
      int weapon = seat >= 0 ? vehicle.getPrimaryWeaponIndex(seat) : -1;
      return firstPerson
         && vehicle.level().isClientSide
         && (vehicle.resolveVehicleFlightStrategy() == null || vehicle.isPassengerStationLocalAimController((Entity)player))
         && seat >= 0
         && weapon >= 0
         && vehicle.resolveVehicleAimProfile(seat, weapon) != null;
   }

   private final VehicleCameraResolver.WeaponViewPose resolveWeaponViewPose(
      VehicleEntity vehicle, Player player, float partialTicks, int seatIndex, int selectedWeaponIndex, String positionAttachment, String directionAttachment
   ) {
      if (positionAttachment != null) {
         int $i$a$_takeIf_VehicleCameraResolver$resolveWeaponViewPose$positionName$1 = 0;
         String var10000 = !StringsKt.isBlank(positionAttachment) ? positionAttachment : null;
         if (var10000 != null) {
            String positionName = var10000;
            if (directionAttachment != null) {
               int $i$a$_takeIf_VehicleCameraResolver$resolveWeaponViewPose$directionName$1 = 0;
               var10000 = !StringsKt.isBlank(directionAttachment) ? directionAttachment : null;
               if (var10000 != null) {
                  String directionName = var10000;
                  Level var10002 = vehicle.level();
                  Intrinsics.checkNotNullExpressionValue(var10002, "level(...)");
                  UUID var10003 = vehicle.getUUID();
                  Intrinsics.checkNotNullExpressionValue(var10003, "getUUID(...)");
                  UUID var10004 = player.getUUID();
                  Intrinsics.checkNotNullExpressionValue(var10004, "getUUID(...)");
                  VehicleCameraResolver.WeaponViewKey key = new VehicleCameraResolver.WeaponViewKey(
                     var10002, var10003, var10004, seatIndex, selectedWeaponIndex, true, vehicle.getAimPresentationEpoch(), positionName, directionName
                  );
                  VehicleCameraResolver.HeldWeaponView existing = heldWeaponViews.get(player.getUUID());
                  if (existing != null && !Intrinsics.areEqual(existing.getKey(), key)) {
                     heldWeaponViews.remove(player.getUUID());
                  }

                  VehicleAimPresentationFrame var21 = vehicle.resolveAimPresentationFrame((Entity)player, partialTicks);
                  VehicleAimPresentationFrame var30;
                  if (var21 != null) {
                     int $i$a$_takeIf_VehicleCameraResolver$resolveWeaponViewPose$authoritativeFrame$1 = 0;
                     var30 = var21.getPresentationEpoch() == key.getPresentationEpoch() ? var21 : null;
                  } else {
                     var30 = null;
                  }

                  VehicleAimPresentationFrame authoritativeFrame = var30;
                  VehicleAimPresentationFrame var31 = authoritativeFrame;
                  if (authoritativeFrame == null) {
                     VehicleCameraResolver $this$resolveWeaponViewPose_u24lambda_u2417 = this;
                     int $i$a$_run_VehicleCameraResolver$resolveWeaponViewPose$frame$1 = 0;
                     VehicleCameraResolver.HeldWeaponView var32 = heldWeaponViews.get(player.getUUID());
                     if (var32 == null) {
                        return null;
                     }

                     VehicleCameraResolver.HeldWeaponView held = var32;
                     long age = vehicle.level().getGameTime() - held.getCapturedGameTime();
                     if (!Intrinsics.areEqual(held.getKey(), key) || (0L <= age ? age >= 4L : true) || vehicle.isRemoved() || vehicle.isWreck()) {
                        heldWeaponViews.remove(player.getUUID());
                        return null;
                     }

                     var31 = vehicle.reprojectAimPresentationContinuity(held.getAuthoritativeFrame(), partialTicks);
                     if (var31 == null) {
                        return null;
                     }
                  }

                  VehicleAimPresentationFrame frame = var31;
                  VehicleAttachmentSnapshot var33 = frame.getAttachments();
                  Vec3 var34 = Vec3.ZERO;
                  Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
                  Vec3 position = var33.point(positionName, var34);
                  Vec2 rotation = this.rotationFromDirection(frame.getAttachments().direction(directionName, new Vec3(0.0, 0.0, 1.0)));
                  if (position != null && rotation != null) {
                     double var25 = position.x;
                     if (!Double.isInfinite(var25) && !Double.isNaN(var25)) {
                        var25 = position.y;
                        if (!Double.isInfinite(var25) && !Double.isNaN(var25)) {
                           var25 = position.z;
                           if (!Double.isInfinite(var25) && !Double.isNaN(var25)) {
                              VehicleCameraResolver.WeaponViewPose pose = new VehicleCameraResolver.WeaponViewPose(position, rotation);
                              if (authoritativeFrame != null && !authoritativeFrame.getContinuityReprojected()) {
                                 heldWeaponViews.put(
                                    player.getUUID(), new VehicleCameraResolver.HeldWeaponView(key, authoritativeFrame, vehicle.level().getGameTime())
                                 );
                                 this.trimWeaponViewCache();
                              }

                              return pose;
                           }
                        }
                     }
                  }

                  return null;
               }
            }

            return null;
         }
      }

      return null;
   }

   public final void invalidateController(@NotNull UUID controllerUuid) {
      Intrinsics.checkNotNullParameter(controllerUuid, "controllerUuid");
      clearCameraHolds$default(this, controllerUuid, false, 2, null);
      freeCameraSessions.remove(controllerUuid);
   }

   public final void invalidateVehicle(@NotNull UUID vehicleUuid) {
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      thirdPersonFlightViews.entrySet().removeIf(_a0 -> VehicleCameraResolver.invalidateVehicle$lambda$18(vehicleUuid, (Entry)_a0));
      heldWeaponViews.entrySet().removeIf(_a0 -> VehicleCameraResolver.invalidateVehicle$lambda$20(vehicleUuid, (Entry)_a0));
      cachedSeatPoses.entrySet().removeIf(_a0 -> VehicleCameraResolver.invalidateVehicle$lambda$22(vehicleUuid, (Entry)_a0));
      cameraSessions.entrySet().removeIf(_a0 -> VehicleCameraResolver.invalidateVehicle$lambda$24(vehicleUuid, (Entry)_a0));
   }

   @JvmStatic
   public static final void updateFreeCameraSession(@NotNull UUID controllerUuid, boolean active) {
      Intrinsics.checkNotNullParameter(controllerUuid, "controllerUuid");
      Boolean previous = freeCameraSessions.get(controllerUuid);
      if (previous != null || active) {
         Boolean var3 = active;
         freeCameraSessions.put(controllerUuid, var3);
         if (previous == null || !Intrinsics.areEqual(previous, active)) {
            INSTANCE.clearCameraHolds(controllerUuid, true);
         }

         INSTANCE.trimBooleanSessionMap(freeCameraSessions);
      }
   }

   private final void clearCameraHolds(UUID controllerUuid, boolean preserveFlightView) {
      if (!preserveFlightView) {
         thirdPersonFlightViews.remove(controllerUuid);
      }

      heldWeaponViews.remove(controllerUuid);
      cachedSeatPoses.remove(controllerUuid);
      cameraSessions.remove(controllerUuid);
      VehicleSeatPoseResolver.INSTANCE.invalidatePassenger(controllerUuid);
   }

   // $VF: synthetic method
   static void clearCameraHolds$default(VehicleCameraResolver var0, UUID var1, boolean var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = false;
      }

      var0.clearCameraHolds(var1, var2);
   }

   private final VehicleSeatPoseSnapshot resolveSeatPose(
      VehicleEntity vehicle, Player player, float partialTicks, int seatIndex, int selectedWeaponIndex, boolean zooming
   ) {
      Level var10002 = vehicle.level();
      Intrinsics.checkNotNullExpressionValue(var10002, "level(...)");
      UUID var10003 = vehicle.getUUID();
      Intrinsics.checkNotNullExpressionValue(var10003, "getUUID(...)");
      UUID var10004 = player.getUUID();
      Intrinsics.checkNotNullExpressionValue(var10004, "getUUID(...)");
      VehicleCameraResolver.SeatPoseKey key = new VehicleCameraResolver.SeatPoseKey(
         var10002,
         var10003,
         var10004,
         seatIndex,
         selectedWeaponIndex,
         zooming,
         vehicle.getAimPresentationEpoch(),
         vehicle.level().getGameTime(),
         Float.floatToRawIntBits(partialTicks)
      );
      VehicleCameraResolver.CachedSeatPose pose = cachedSeatPoses.get(player.getUUID());
      if (pose != null) {
         int $i$a$_takeIf_VehicleCameraResolver$resolveSeatPose$1 = 0;
         VehicleCameraResolver.CachedSeatPose iterator = Intrinsics.areEqual(pose.getKey(), key) ? pose : null;
         if (iterator != null) {
            $i$a$_takeIf_VehicleCameraResolver$resolveSeatPose$1 = 0;
            return iterator.getPose();
         }
      }

      VehicleSeatPoseSnapshot posex = vehicle.resolveVehicleSeatPose((Entity)player, partialTicks, zooming);
      cachedSeatPoses.put(player.getUUID(), new VehicleCameraResolver.CachedSeatPose(key, posex));

      while (cachedSeatPoses.size() > 64) {
         Iterator iterator = cachedSeatPoses.entrySet().iterator();
         if (!iterator.hasNext()) {
            break;
         }

         iterator.next();
         iterator.remove();
      }

      return posex;
   }

   private final void trimBooleanSessionMap(LinkedHashMap<UUID, Boolean> map) {
      while (map.size() > 64) {
         Iterator iterator = map.entrySet().iterator();
         if (iterator.hasNext()) {
            iterator.next();
            iterator.remove();
            continue;
         }
         break;
      }
   }

   private final void trackCameraSession(VehicleCameraRequest request, VehicleAimOpticalCameraPolicy opticalPolicy) {
      int $i$a$_with_VehicleCameraResolver$trackCameraSession$1 = 0;
      Level var10002 = request.getVehicle().level();
      Intrinsics.checkNotNullExpressionValue(var10002, "level(...)");
      UUID var10003 = request.getVehicle().getUUID();
      Intrinsics.checkNotNullExpressionValue(var10003, "getUUID(...)");
      UUID var10004 = request.getPlayer().getUUID();
      Intrinsics.checkNotNullExpressionValue(var10004, "getUUID(...)");
      VehicleCameraResolver.CameraSessionKey current = new VehicleCameraResolver.CameraSessionKey(
         var10002, var10003, var10004, request.getFirstPerson(), request.getZoom(), opticalPolicy, request.getVehicle().getAimPresentationEpoch()
      );
      VehicleCameraResolver.CameraSessionKey previous = cameraSessions.get(request.getPlayer().getUUID());
      if (previous != null && !Intrinsics.areEqual(previous, current)) {
         heldWeaponViews.remove(request.getPlayer().getUUID());
         boolean epochOnly = Intrinsics.areEqual(
            VehicleCameraResolver.CameraSessionKey.copy$default(previous, null, null, null, false, false, null, current.getPresentationEpoch(), 63, null),
            current
         );
         if (epochOnly) {
            VehicleSeatPoseResolver var10000 = VehicleSeatPoseResolver.INSTANCE;
            UUID var10001 = request.getPlayer().getUUID();
            Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
            var10000.invalidateAuthoritativePassenger(var10001);
         } else {
            VehicleSeatPoseResolver var9 = VehicleSeatPoseResolver.INSTANCE;
            UUID var10 = request.getPlayer().getUUID();
            Intrinsics.checkNotNullExpressionValue(var10, "getUUID(...)");
            var9.invalidatePassenger(var10);
         }
      }

      cameraSessions.put(request.getPlayer().getUUID(), current);

      while (cameraSessions.size() > 64) {
         Iterator iterator = cameraSessions.entrySet().iterator();
         if (!iterator.hasNext()) {
            break;
         }

         iterator.next();
         iterator.remove();
      }
   }

   private final void trimWeaponViewCache() {
      while (heldWeaponViews.size() > 64) {
         Iterator iterator = heldWeaponViews.entrySet().iterator();
         if (iterator.hasNext()) {
            iterator.next();
            iterator.remove();
            continue;
         }
         break;
      }
   }

   private static final boolean invalidateVehicle$lambda$18(UUID $vehicleUuid, Entry it) {
      Intrinsics.checkNotNullParameter($vehicleUuid, "$vehicleUuid");
      Intrinsics.checkNotNullParameter(it, "it");
      return Intrinsics.areEqual(((VehicleCameraResolver.ThirdPersonFlightView)it.getValue()).getVehicle().getUUID(), $vehicleUuid);
   }

   private static final boolean invalidateVehicle$lambda$19(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean invalidateVehicle$lambda$20(UUID $vehicleUuid, Entry it) {
      Intrinsics.checkNotNullParameter($vehicleUuid, "$vehicleUuid");
      Intrinsics.checkNotNullParameter(it, "it");
      return Intrinsics.areEqual(((VehicleCameraResolver.HeldWeaponView)it.getValue()).getKey().getVehicleUuid(), $vehicleUuid);
   }

   private static final boolean invalidateVehicle$lambda$21(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean invalidateVehicle$lambda$22(UUID $vehicleUuid, Entry it) {
      Intrinsics.checkNotNullParameter($vehicleUuid, "$vehicleUuid");
      Intrinsics.checkNotNullParameter(it, "it");
      return Intrinsics.areEqual(((VehicleCameraResolver.CachedSeatPose)it.getValue()).getKey().getVehicleUuid(), $vehicleUuid);
   }

   private static final boolean invalidateVehicle$lambda$23(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean invalidateVehicle$lambda$24(UUID $vehicleUuid, Entry it) {
      Intrinsics.checkNotNullParameter($vehicleUuid, "$vehicleUuid");
      Intrinsics.checkNotNullParameter(it, "it");
      return Intrinsics.areEqual(((VehicleCameraResolver.CameraSessionKey)it.getValue()).getVehicleUuid(), $vehicleUuid);
   }

   private static final boolean invalidateVehicle$lambda$25(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

      private static final class CachedSeatPose {
      @NotNull
      private final VehicleCameraResolver.SeatPoseKey key;
      @Nullable
      private final VehicleSeatPoseSnapshot pose;

      public CachedSeatPose(@NotNull VehicleCameraResolver.SeatPoseKey key, @Nullable VehicleSeatPoseSnapshot pose) {
         super();
         Intrinsics.checkNotNullParameter(key, "key");
         this.key = key;
         this.pose = pose;
      }

      @NotNull
      public final VehicleCameraResolver.SeatPoseKey getKey() {
         return this.key;
      }

      @Nullable
      public final VehicleSeatPoseSnapshot getPose() {
         return this.pose;
      }

      @NotNull
      public final VehicleCameraResolver.SeatPoseKey component1() {
         return this.key;
      }

      @Nullable
      public final VehicleSeatPoseSnapshot component2() {
         return this.pose;
      }

      @NotNull
      public final VehicleCameraResolver.CachedSeatPose copy(@NotNull VehicleCameraResolver.SeatPoseKey key, @Nullable VehicleSeatPoseSnapshot pose) {
         Intrinsics.checkNotNullParameter(key, "key");
         return new VehicleCameraResolver.CachedSeatPose(key, pose);
      }

      // $VF: synthetic method
      public static VehicleCameraResolver.CachedSeatPose copy$default(
         VehicleCameraResolver.CachedSeatPose var0, VehicleCameraResolver.SeatPoseKey var1, VehicleSeatPoseSnapshot var2, int var3, Object var4
      ) {
         if ((var3 & 1) != 0) {
            var1 = var0.key;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.pose;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "CachedSeatPose(key=" + this.key + ", pose=" + this.pose + ")";
      }

      @Override
      public int hashCode() {
         int result = this.key.hashCode();
         return result * 31 + (this.pose == null ? 0 : this.pose.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleCameraResolver.CachedSeatPose var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.key, var2.key) ? false : Intrinsics.areEqual(this.pose, var2.pose);
         }
      }
   }

      private static final class CameraSessionKey {
      @NotNull
      private final Level level;
      @NotNull
      private final UUID vehicleUuid;
      @NotNull
      private final UUID controllerUuid;
      private final boolean firstPerson;
      private final boolean zooming;
      @NotNull
      private final VehicleAimOpticalCameraPolicy opticalPolicy;
      private final int presentationEpoch;

      public CameraSessionKey(
         @NotNull Level level,
         @NotNull UUID vehicleUuid,
         @NotNull UUID controllerUuid,
         boolean firstPerson,
         boolean zooming,
         @NotNull VehicleAimOpticalCameraPolicy opticalPolicy,
         int presentationEpoch
      ) {
         super();
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(controllerUuid, "controllerUuid");
         Intrinsics.checkNotNullParameter(opticalPolicy, "opticalPolicy");
         this.level = level;
         this.vehicleUuid = vehicleUuid;
         this.controllerUuid = controllerUuid;
         this.firstPerson = firstPerson;
         this.zooming = zooming;
         this.opticalPolicy = opticalPolicy;
         this.presentationEpoch = presentationEpoch;
      }

      @NotNull
      public final Level getLevel() {
         return this.level;
      }

      @NotNull
      public final UUID getVehicleUuid() {
         return this.vehicleUuid;
      }

      @NotNull
      public final UUID getControllerUuid() {
         return this.controllerUuid;
      }

      public final boolean getFirstPerson() {
         return this.firstPerson;
      }

      public final boolean getZooming() {
         return this.zooming;
      }

      @NotNull
      public final VehicleAimOpticalCameraPolicy getOpticalPolicy() {
         return this.opticalPolicy;
      }

      public final int getPresentationEpoch() {
         return this.presentationEpoch;
      }

      @NotNull
      public final Level component1() {
         return this.level;
      }

      @NotNull
      public final UUID component2() {
         return this.vehicleUuid;
      }

      @NotNull
      public final UUID component3() {
         return this.controllerUuid;
      }

      public final boolean component4() {
         return this.firstPerson;
      }

      public final boolean component5() {
         return this.zooming;
      }

      @NotNull
      public final VehicleAimOpticalCameraPolicy component6() {
         return this.opticalPolicy;
      }

      public final int component7() {
         return this.presentationEpoch;
      }

      @NotNull
      public final VehicleCameraResolver.CameraSessionKey copy(
         @NotNull Level level,
         @NotNull UUID vehicleUuid,
         @NotNull UUID controllerUuid,
         boolean firstPerson,
         boolean zooming,
         @NotNull VehicleAimOpticalCameraPolicy opticalPolicy,
         int presentationEpoch
      ) {
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(controllerUuid, "controllerUuid");
         Intrinsics.checkNotNullParameter(opticalPolicy, "opticalPolicy");
         return new VehicleCameraResolver.CameraSessionKey(level, vehicleUuid, controllerUuid, firstPerson, zooming, opticalPolicy, presentationEpoch);
      }

      // $VF: synthetic method
      public static VehicleCameraResolver.CameraSessionKey copy$default(
         VehicleCameraResolver.CameraSessionKey var0,
         Level var1,
         UUID var2,
         UUID var3,
         boolean var4,
         boolean var5,
         VehicleAimOpticalCameraPolicy var6,
         int var7,
         int var8,
         Object var9
      ) {
         if ((var8 & 1) != 0) {
            var1 = var0.level;
         }

         if ((var8 & 2) != 0) {
            var2 = var0.vehicleUuid;
         }

         if ((var8 & 4) != 0) {
            var3 = var0.controllerUuid;
         }

         if ((var8 & 8) != 0) {
            var4 = var0.firstPerson;
         }

         if ((var8 & 16) != 0) {
            var5 = var0.zooming;
         }

         if ((var8 & 32) != 0) {
            var6 = var0.opticalPolicy;
         }

         if ((var8 & 64) != 0) {
            var7 = var0.presentationEpoch;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7);
      }

      @NotNull
      @Override
      public String toString() {
         return "CameraSessionKey(level="
            + this.level
            + ", vehicleUuid="
            + this.vehicleUuid
            + ", controllerUuid="
            + this.controllerUuid
            + ", firstPerson="
            + this.firstPerson
            + ", zooming="
            + this.zooming
            + ", opticalPolicy="
            + this.opticalPolicy
            + ", presentationEpoch="
            + this.presentationEpoch
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.level.hashCode();
         result = result * 31 + this.vehicleUuid.hashCode();
         result = result * 31 + this.controllerUuid.hashCode();
         result = result * 31 + Boolean.hashCode(this.firstPerson);
         result = result * 31 + Boolean.hashCode(this.zooming);
         result = result * 31 + this.opticalPolicy.hashCode();
         return result * 31 + Integer.hashCode(this.presentationEpoch);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleCameraResolver.CameraSessionKey var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.level, var2.level)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid)) {
            return false;
         } else if (!Intrinsics.areEqual(this.controllerUuid, var2.controllerUuid)) {
            return false;
         } else if (this.firstPerson != var2.firstPerson) {
            return false;
         } else if (this.zooming != var2.zooming) {
            return false;
         } else {
            return this.opticalPolicy != var2.opticalPolicy ? false : this.presentationEpoch == var2.presentationEpoch;
         }
      }
   }

      public static final class ChaseFrame {
      @NotNull
      private final Vec3 center;
      private final double radius;

      public ChaseFrame(@NotNull Vec3 center, double radius) {
         super();
         Intrinsics.checkNotNullParameter(center, "center");
         this.center = center;
         this.radius = radius;
      }

      @NotNull
      public final Vec3 getCenter() {
         return this.center;
      }

      public final double getRadius() {
         return this.radius;
      }

      @NotNull
      public final Vec3 component1() {
         return this.center;
      }

      public final double component2() {
         return this.radius;
      }

      @NotNull
      public final VehicleCameraResolver.ChaseFrame copy(@NotNull Vec3 center, double radius) {
         Intrinsics.checkNotNullParameter(center, "center");
         return new VehicleCameraResolver.ChaseFrame(center, radius);
      }

      // $VF: synthetic method
      public static VehicleCameraResolver.ChaseFrame copy$default(VehicleCameraResolver.ChaseFrame var0, Vec3 var1, double var2, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = var0.center;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.radius;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "ChaseFrame(center=" + this.center + ", radius=" + this.radius + ")";
      }

      @Override
      public int hashCode() {
         int result = this.center.hashCode();
         return result * 31 + Double.hashCode(this.radius);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleCameraResolver.ChaseFrame var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.center, var2.center) ? false : Double.compare(this.radius, var2.radius) == 0;
         }
      }
   }

      private static final class HeldWeaponView {
      @NotNull
      private final VehicleCameraResolver.WeaponViewKey key;
      @NotNull
      private final VehicleAimPresentationFrame authoritativeFrame;
      private final long capturedGameTime;

      public HeldWeaponView(@NotNull VehicleCameraResolver.WeaponViewKey key, @NotNull VehicleAimPresentationFrame authoritativeFrame, long capturedGameTime) {
         super();
         Intrinsics.checkNotNullParameter(key, "key");
         Intrinsics.checkNotNullParameter(authoritativeFrame, "authoritativeFrame");
         this.key = key;
         this.authoritativeFrame = authoritativeFrame;
         this.capturedGameTime = capturedGameTime;
      }

      @NotNull
      public final VehicleCameraResolver.WeaponViewKey getKey() {
         return this.key;
      }

      @NotNull
      public final VehicleAimPresentationFrame getAuthoritativeFrame() {
         return this.authoritativeFrame;
      }

      public final long getCapturedGameTime() {
         return this.capturedGameTime;
      }

      @NotNull
      public final VehicleCameraResolver.WeaponViewKey component1() {
         return this.key;
      }

      @NotNull
      public final VehicleAimPresentationFrame component2() {
         return this.authoritativeFrame;
      }

      public final long component3() {
         return this.capturedGameTime;
      }

      @NotNull
      public final VehicleCameraResolver.HeldWeaponView copy(
         @NotNull VehicleCameraResolver.WeaponViewKey key, @NotNull VehicleAimPresentationFrame authoritativeFrame, long capturedGameTime
      ) {
         Intrinsics.checkNotNullParameter(key, "key");
         Intrinsics.checkNotNullParameter(authoritativeFrame, "authoritativeFrame");
         return new VehicleCameraResolver.HeldWeaponView(key, authoritativeFrame, capturedGameTime);
      }

      // $VF: synthetic method
      public static VehicleCameraResolver.HeldWeaponView copy$default(
         VehicleCameraResolver.HeldWeaponView var0,
         VehicleCameraResolver.WeaponViewKey var1,
         VehicleAimPresentationFrame var2,
         long var3,
         int var5,
         Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.key;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.authoritativeFrame;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.capturedGameTime;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "HeldWeaponView(key=" + this.key + ", authoritativeFrame=" + this.authoritativeFrame + ", capturedGameTime=" + this.capturedGameTime + ")";
      }

      @Override
      public int hashCode() {
         int result = this.key.hashCode();
         result = result * 31 + this.authoritativeFrame.hashCode();
         return result * 31 + Long.hashCode(this.capturedGameTime);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleCameraResolver.HeldWeaponView var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.key, var2.key)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.authoritativeFrame, var2.authoritativeFrame) ? false : this.capturedGameTime == var2.capturedGameTime;
         }
      }
   }

      private static final class HelicopterChaseView {
      @NotNull
      private final Vec3 center;
      private final double radius;
      @NotNull
      private final Vec2 rotation;

      public HelicopterChaseView(@NotNull Vec3 center, double radius, @NotNull Vec2 rotation) {
         super();
         Intrinsics.checkNotNullParameter(center, "center");
         Intrinsics.checkNotNullParameter(rotation, "rotation");
         this.center = center;
         this.radius = radius;
         this.rotation = rotation;
      }

      @NotNull
      public final Vec3 getCenter() {
         return this.center;
      }

      public final double getRadius() {
         return this.radius;
      }

      @NotNull
      public final Vec2 getRotation() {
         return this.rotation;
      }

      @NotNull
      public final Vec3 component1() {
         return this.center;
      }

      public final double component2() {
         return this.radius;
      }

      @NotNull
      public final Vec2 component3() {
         return this.rotation;
      }

      @NotNull
      public final VehicleCameraResolver.HelicopterChaseView copy(@NotNull Vec3 center, double radius, @NotNull Vec2 rotation) {
         Intrinsics.checkNotNullParameter(center, "center");
         Intrinsics.checkNotNullParameter(rotation, "rotation");
         return new VehicleCameraResolver.HelicopterChaseView(center, radius, rotation);
      }

      // $VF: synthetic method
      public static VehicleCameraResolver.HelicopterChaseView copy$default(
         VehicleCameraResolver.HelicopterChaseView var0, Vec3 var1, double var2, Vec2 var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.center;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.radius;
         }

         if ((var5 & 4) != 0) {
            var4 = var0.rotation;
         }

         return var0.copy(var1, var2, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "HelicopterChaseView(center=" + this.center + ", radius=" + this.radius + ", rotation=" + this.rotation + ")";
      }

      @Override
      public int hashCode() {
         int result = this.center.hashCode();
         result = result * 31 + Double.hashCode(this.radius);
         return result * 31 + this.rotation.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleCameraResolver.HelicopterChaseView var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.center, var2.center)) {
            return false;
         } else {
            return Double.compare(this.radius, var2.radius) != 0 ? false : Intrinsics.areEqual(this.rotation, var2.rotation);
         }
      }
   }

      private static final class SeatPoseKey {
      @NotNull
      private final Level level;
      @NotNull
      private final UUID vehicleUuid;
      @NotNull
      private final UUID controllerUuid;
      private final int seatIndex;
      private final int selectedWeaponIndex;
      private final boolean zooming;
      private final int presentationEpoch;
      private final long gameTime;
      private final int partialBits;

      public SeatPoseKey(
         @NotNull Level level,
         @NotNull UUID vehicleUuid,
         @NotNull UUID controllerUuid,
         int seatIndex,
         int selectedWeaponIndex,
         boolean zooming,
         int presentationEpoch,
         long gameTime,
         int partialBits
      ) {
         super();
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(controllerUuid, "controllerUuid");
         this.level = level;
         this.vehicleUuid = vehicleUuid;
         this.controllerUuid = controllerUuid;
         this.seatIndex = seatIndex;
         this.selectedWeaponIndex = selectedWeaponIndex;
         this.zooming = zooming;
         this.presentationEpoch = presentationEpoch;
         this.gameTime = gameTime;
         this.partialBits = partialBits;
      }

      @NotNull
      public final Level getLevel() {
         return this.level;
      }

      @NotNull
      public final UUID getVehicleUuid() {
         return this.vehicleUuid;
      }

      @NotNull
      public final UUID getControllerUuid() {
         return this.controllerUuid;
      }

      public final int getSeatIndex() {
         return this.seatIndex;
      }

      public final int getSelectedWeaponIndex() {
         return this.selectedWeaponIndex;
      }

      public final boolean getZooming() {
         return this.zooming;
      }

      public final int getPresentationEpoch() {
         return this.presentationEpoch;
      }

      public final long getGameTime() {
         return this.gameTime;
      }

      public final int getPartialBits() {
         return this.partialBits;
      }

      @NotNull
      public final Level component1() {
         return this.level;
      }

      @NotNull
      public final UUID component2() {
         return this.vehicleUuid;
      }

      @NotNull
      public final UUID component3() {
         return this.controllerUuid;
      }

      public final int component4() {
         return this.seatIndex;
      }

      public final int component5() {
         return this.selectedWeaponIndex;
      }

      public final boolean component6() {
         return this.zooming;
      }

      public final int component7() {
         return this.presentationEpoch;
      }

      public final long component8() {
         return this.gameTime;
      }

      public final int component9() {
         return this.partialBits;
      }

      @NotNull
      public final VehicleCameraResolver.SeatPoseKey copy(
         @NotNull Level level,
         @NotNull UUID vehicleUuid,
         @NotNull UUID controllerUuid,
         int seatIndex,
         int selectedWeaponIndex,
         boolean zooming,
         int presentationEpoch,
         long gameTime,
         int partialBits
      ) {
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(controllerUuid, "controllerUuid");
         return new VehicleCameraResolver.SeatPoseKey(
            level, vehicleUuid, controllerUuid, seatIndex, selectedWeaponIndex, zooming, presentationEpoch, gameTime, partialBits
         );
      }

      // $VF: synthetic method
      public static VehicleCameraResolver.SeatPoseKey copy$default(
         VehicleCameraResolver.SeatPoseKey var0,
         Level var1,
         UUID var2,
         UUID var3,
         int var4,
         int var5,
         boolean var6,
         int var7,
         long var8,
         int var10,
         int var11,
         Object var12
      ) {
         if ((var11 & 1) != 0) {
            var1 = var0.level;
         }

         if ((var11 & 2) != 0) {
            var2 = var0.vehicleUuid;
         }

         if ((var11 & 4) != 0) {
            var3 = var0.controllerUuid;
         }

         if ((var11 & 8) != 0) {
            var4 = var0.seatIndex;
         }

         if ((var11 & 16) != 0) {
            var5 = var0.selectedWeaponIndex;
         }

         if ((var11 & 32) != 0) {
            var6 = var0.zooming;
         }

         if ((var11 & 64) != 0) {
            var7 = var0.presentationEpoch;
         }

         if ((var11 & 128) != 0) {
            var8 = var0.gameTime;
         }

         if ((var11 & 256) != 0) {
            var10 = var0.partialBits;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var10);
      }

      @NotNull
      @Override
      public String toString() {
         return "SeatPoseKey(level="
            + this.level
            + ", vehicleUuid="
            + this.vehicleUuid
            + ", controllerUuid="
            + this.controllerUuid
            + ", seatIndex="
            + this.seatIndex
            + ", selectedWeaponIndex="
            + this.selectedWeaponIndex
            + ", zooming="
            + this.zooming
            + ", presentationEpoch="
            + this.presentationEpoch
            + ", gameTime="
            + this.gameTime
            + ", partialBits="
            + this.partialBits
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.level.hashCode();
         result = result * 31 + this.vehicleUuid.hashCode();
         result = result * 31 + this.controllerUuid.hashCode();
         result = result * 31 + Integer.hashCode(this.seatIndex);
         result = result * 31 + Integer.hashCode(this.selectedWeaponIndex);
         result = result * 31 + Boolean.hashCode(this.zooming);
         result = result * 31 + Integer.hashCode(this.presentationEpoch);
         result = result * 31 + Long.hashCode(this.gameTime);
         return result * 31 + Integer.hashCode(this.partialBits);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleCameraResolver.SeatPoseKey var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.level, var2.level)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid)) {
            return false;
         } else if (!Intrinsics.areEqual(this.controllerUuid, var2.controllerUuid)) {
            return false;
         } else if (this.seatIndex != var2.seatIndex) {
            return false;
         } else if (this.selectedWeaponIndex != var2.selectedWeaponIndex) {
            return false;
         } else if (this.zooming != var2.zooming) {
            return false;
         } else if (this.presentationEpoch != var2.presentationEpoch) {
            return false;
         } else {
            return this.gameTime != var2.gameTime ? false : this.partialBits == var2.partialBits;
         }
      }
   }

      private static final class ThirdPersonFlightView {
      @NotNull
      private final VehicleEntity vehicle;
      @NotNull
      private final Level level;
      private final int seat;
      @NotNull
      private final CameraType view;
      private int tick;
      @NotNull
      private final FixedWingThirdPersonAngles angles;

      public ThirdPersonFlightView(
         @NotNull VehicleEntity vehicle, @NotNull Level level, int seat, @NotNull CameraType view, int tick, @NotNull FixedWingThirdPersonAngles angles
      ) {
         super();
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(view, "view");
         Intrinsics.checkNotNullParameter(angles, "angles");
         this.vehicle = vehicle;
         this.level = level;
         this.seat = seat;
         this.view = view;
         this.tick = tick;
         this.angles = angles;
      }

      // $VF: synthetic method
      public ThirdPersonFlightView(
         VehicleEntity var1, Level var2, int var3, CameraType var4, int var5, FixedWingThirdPersonAngles var6, int var7, DefaultConstructorMarker var8
      ) {
      this(var1, var2, var3, var4, var5, ((var7 & 32) != 0 ? (new FixedWingThirdPersonAngles()) : var6));
   }

      @NotNull
      public final VehicleEntity getVehicle() {
         return this.vehicle;
      }

      @NotNull
      public final Level getLevel() {
         return this.level;
      }

      public final int getSeat() {
         return this.seat;
      }

      @NotNull
      public final CameraType getView() {
         return this.view;
      }

      public final int getTick() {
         return this.tick;
      }

      public final void setTick(int var1) {
         this.tick = var1;
      }

      @NotNull
      public final FixedWingThirdPersonAngles getAngles() {
         return this.angles;
      }
   }

      private static final class WeaponViewKey {
      @NotNull
      private final Level level;
      @NotNull
      private final UUID vehicleUuid;
      @NotNull
      private final UUID controllerUuid;
      private final int seatIndex;
      private final int selectedWeaponIndex;
      private final boolean zooming;
      private final int presentationEpoch;
      @NotNull
      private final String positionAttachment;
      @NotNull
      private final String directionAttachment;

      public WeaponViewKey(
         @NotNull Level level,
         @NotNull UUID vehicleUuid,
         @NotNull UUID controllerUuid,
         int seatIndex,
         int selectedWeaponIndex,
         boolean zooming,
         int presentationEpoch,
         @NotNull String positionAttachment,
         @NotNull String directionAttachment
      ) {
         super();
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(controllerUuid, "controllerUuid");
         Intrinsics.checkNotNullParameter(positionAttachment, "positionAttachment");
         Intrinsics.checkNotNullParameter(directionAttachment, "directionAttachment");
         this.level = level;
         this.vehicleUuid = vehicleUuid;
         this.controllerUuid = controllerUuid;
         this.seatIndex = seatIndex;
         this.selectedWeaponIndex = selectedWeaponIndex;
         this.zooming = zooming;
         this.presentationEpoch = presentationEpoch;
         this.positionAttachment = positionAttachment;
         this.directionAttachment = directionAttachment;
      }

      @NotNull
      public final Level getLevel() {
         return this.level;
      }

      @NotNull
      public final UUID getVehicleUuid() {
         return this.vehicleUuid;
      }

      @NotNull
      public final UUID getControllerUuid() {
         return this.controllerUuid;
      }

      public final int getSeatIndex() {
         return this.seatIndex;
      }

      public final int getSelectedWeaponIndex() {
         return this.selectedWeaponIndex;
      }

      public final boolean getZooming() {
         return this.zooming;
      }

      public final int getPresentationEpoch() {
         return this.presentationEpoch;
      }

      @NotNull
      public final String getPositionAttachment() {
         return this.positionAttachment;
      }

      @NotNull
      public final String getDirectionAttachment() {
         return this.directionAttachment;
      }

      @NotNull
      public final Level component1() {
         return this.level;
      }

      @NotNull
      public final UUID component2() {
         return this.vehicleUuid;
      }

      @NotNull
      public final UUID component3() {
         return this.controllerUuid;
      }

      public final int component4() {
         return this.seatIndex;
      }

      public final int component5() {
         return this.selectedWeaponIndex;
      }

      public final boolean component6() {
         return this.zooming;
      }

      public final int component7() {
         return this.presentationEpoch;
      }

      @NotNull
      public final String component8() {
         return this.positionAttachment;
      }

      @NotNull
      public final String component9() {
         return this.directionAttachment;
      }

      @NotNull
      public final VehicleCameraResolver.WeaponViewKey copy(
         @NotNull Level level,
         @NotNull UUID vehicleUuid,
         @NotNull UUID controllerUuid,
         int seatIndex,
         int selectedWeaponIndex,
         boolean zooming,
         int presentationEpoch,
         @NotNull String positionAttachment,
         @NotNull String directionAttachment
      ) {
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(controllerUuid, "controllerUuid");
         Intrinsics.checkNotNullParameter(positionAttachment, "positionAttachment");
         Intrinsics.checkNotNullParameter(directionAttachment, "directionAttachment");
         return new VehicleCameraResolver.WeaponViewKey(
            level, vehicleUuid, controllerUuid, seatIndex, selectedWeaponIndex, zooming, presentationEpoch, positionAttachment, directionAttachment
         );
      }

      // $VF: synthetic method
      public static VehicleCameraResolver.WeaponViewKey copy$default(
         VehicleCameraResolver.WeaponViewKey var0,
         Level var1,
         UUID var2,
         UUID var3,
         int var4,
         int var5,
         boolean var6,
         int var7,
         String var8,
         String var9,
         int var10,
         Object var11
      ) {
         if ((var10 & 1) != 0) {
            var1 = var0.level;
         }

         if ((var10 & 2) != 0) {
            var2 = var0.vehicleUuid;
         }

         if ((var10 & 4) != 0) {
            var3 = var0.controllerUuid;
         }

         if ((var10 & 8) != 0) {
            var4 = var0.seatIndex;
         }

         if ((var10 & 16) != 0) {
            var5 = var0.selectedWeaponIndex;
         }

         if ((var10 & 32) != 0) {
            var6 = var0.zooming;
         }

         if ((var10 & 64) != 0) {
            var7 = var0.presentationEpoch;
         }

         if ((var10 & 128) != 0) {
            var8 = var0.positionAttachment;
         }

         if ((var10 & 256) != 0) {
            var9 = var0.directionAttachment;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var9);
      }

      @NotNull
      @Override
      public String toString() {
         return "WeaponViewKey(level="
            + this.level
            + ", vehicleUuid="
            + this.vehicleUuid
            + ", controllerUuid="
            + this.controllerUuid
            + ", seatIndex="
            + this.seatIndex
            + ", selectedWeaponIndex="
            + this.selectedWeaponIndex
            + ", zooming="
            + this.zooming
            + ", presentationEpoch="
            + this.presentationEpoch
            + ", positionAttachment="
            + this.positionAttachment
            + ", directionAttachment="
            + this.directionAttachment
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.level.hashCode();
         result = result * 31 + this.vehicleUuid.hashCode();
         result = result * 31 + this.controllerUuid.hashCode();
         result = result * 31 + Integer.hashCode(this.seatIndex);
         result = result * 31 + Integer.hashCode(this.selectedWeaponIndex);
         result = result * 31 + Boolean.hashCode(this.zooming);
         result = result * 31 + Integer.hashCode(this.presentationEpoch);
         result = result * 31 + this.positionAttachment.hashCode();
         return result * 31 + this.directionAttachment.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleCameraResolver.WeaponViewKey var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.level, var2.level)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid)) {
            return false;
         } else if (!Intrinsics.areEqual(this.controllerUuid, var2.controllerUuid)) {
            return false;
         } else if (this.seatIndex != var2.seatIndex) {
            return false;
         } else if (this.selectedWeaponIndex != var2.selectedWeaponIndex) {
            return false;
         } else if (this.zooming != var2.zooming) {
            return false;
         } else if (this.presentationEpoch != var2.presentationEpoch) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.positionAttachment, var2.positionAttachment)
               ? false
               : Intrinsics.areEqual(this.directionAttachment, var2.directionAttachment);
         }
      }
   }

      private static final class WeaponViewPose {
      @NotNull
      private final Vec3 position;
      @NotNull
      private final Vec2 rotation;

      public WeaponViewPose(@NotNull Vec3 position, @NotNull Vec2 rotation) {
         super();
         Intrinsics.checkNotNullParameter(position, "position");
         Intrinsics.checkNotNullParameter(rotation, "rotation");
         this.position = position;
         this.rotation = rotation;
      }

      @NotNull
      public final Vec3 getPosition() {
         return this.position;
      }

      @NotNull
      public final Vec2 getRotation() {
         return this.rotation;
      }

      @NotNull
      public final Vec3 component1() {
         return this.position;
      }

      @NotNull
      public final Vec2 component2() {
         return this.rotation;
      }

      @NotNull
      public final VehicleCameraResolver.WeaponViewPose copy(@NotNull Vec3 position, @NotNull Vec2 rotation) {
         Intrinsics.checkNotNullParameter(position, "position");
         Intrinsics.checkNotNullParameter(rotation, "rotation");
         return new VehicleCameraResolver.WeaponViewPose(position, rotation);
      }

      // $VF: synthetic method
      public static VehicleCameraResolver.WeaponViewPose copy$default(VehicleCameraResolver.WeaponViewPose var0, Vec3 var1, Vec2 var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.position;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.rotation;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "WeaponViewPose(position=" + this.position + ", rotation=" + this.rotation + ")";
      }

      @Override
      public int hashCode() {
         int result = this.position.hashCode();
         return result * 31 + this.rotation.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleCameraResolver.WeaponViewPose var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.position, var2.position) ? false : Intrinsics.areEqual(this.rotation, var2.rotation);
         }
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[VehicleCameraMode.values().length];

         try {
            var0[VehicleCameraMode.PLAYER_LOOK_AIM.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[VehicleCameraMode.AIRCRAFT_FREELOOK.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleCameraMode.FIXED_ATTACHMENT.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
