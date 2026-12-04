package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimMode
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimOpticalCameraPolicy
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationFrame
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimReticleProfileProvider
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimReticleRole
import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleCameraMode
import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleCameraPoliciesKt
import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleSeatPoseResolver
import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleSeatPoseSnapshot
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterPilotInputPolicy
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleAttachmentSnapshot
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ShootPos
import com.atsuishio.superbwarfare.data.vehicle.subdata.CameraPos
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.event.ClientMouseHandler
import com.atsuishio.superbwarfare.tools.CameraTool
import java.util.LinkedHashMap
import java.util.UUID
import java.util.Map.Entry
import kotlin.jvm.functions.Function1
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4d
import org.joml.Vector4d

internal object VehicleCameraResolver {
   private final val heldWeaponViews: LinkedHashMap<UUID, com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.HeldWeaponView> =
      LinkedHashMap(32, 0.75F, true)
      private final val cachedSeatPoses: LinkedHashMap<UUID, com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.CachedSeatPose> =
      LinkedHashMap(32, 0.75F, true)
      private final val cameraSessions: LinkedHashMap<UUID, com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.CameraSessionKey> =
      LinkedHashMap(32, 0.75F, true)
      private final val freeCameraSessions: LinkedHashMap<UUID, Boolean> = LinkedHashMap(32, 0.75F, true)
   private final val thirdPersonFlightViews: LinkedHashMap<UUID, com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.ThirdPersonFlightView> =
      LinkedHashMap(32, 0.75F, true)
      private const val MAX_HELD_WEAPON_VIEWS: Int = 64
   private const val MAX_CAMERA_SESSIONS: Int = 64
   private const val WEAPON_VIEW_HOLD_TICKS: Long = 3L

   public fun rotation(request: VehicleCameraRequest): Vec2? {
      val thirdPersonFlight: FixedWingThirdPersonAngles = INSTANCE.thirdPersonFlightAngles(request)
      var var10000: Vec2 = AircraftArmamentClient.cameraRotation(request.getVehicle(), request.getPartialTicks())
      if (var10000 != null) {
         return var10000
      } else {
         var10000 = HelicopterWtCamera.INSTANCE.rotation$superbwarfare(request)
         if (var10000 != null) {
            return var10000
         } else {
            var seatIndex: Int
            var selectedWeaponIndex: Int
            run label202@{
               seatIndex = request.getVehicle().getSeatIndex(request.getPlayer() as Entity)
               selectedWeaponIndex = if (seatIndex >= 0) request.getVehicle().getPrimaryWeaponIndex(seatIndex) else -1
               val seatZoom: VehicleEntity = request.getVehicle()
               val weaponAttachmentZoom: VehicleAimReticleProfileProvider = seatZoom as? VehicleAimReticleProfileProvider
               if ((seatZoom as? VehicleAimReticleProfileProvider) != null) {
                  val var23: VehicleAimReticleRole = weaponAttachmentZoom.getVehicleAimReticleRole(seatIndex, selectedWeaponIndex)
                  if (var23 != null) {
                     var29 = var23
                     return@label202
                  }
               }

               var29 = VehicleAimReticleRole.OTHER
            }

            INSTANCE.trackCameraSession(request, var29.getOpticalCameraPolicy())
            val var20: Boolean = request.getZoom()
               && request.getFirstPerson()
               && var29.getOpticalCameraPolicy() === VehicleAimOpticalCameraPolicy.WEAPON_ATTACHMENT
            val var24: Boolean = request.getZoom() && request.getFirstPerson() && var29.getOpticalCameraPolicy() != VehicleAimOpticalCameraPolicy.FOV_ONLY
            val aimMode: VehicleAimMode = if (seatIndex >= 0)
               request.getVehicle().getVehicleAimPresentationMode(seatIndex, selectedWeaponIndex)
               else
               VehicleAimMode.INACTIVE
            if (request.getFirstPerson()
               && request.getVehicle().isFixedWingFlightVehicle()
               && !request.getVehicle().isPassengerStationLocalAimController(request.getPlayer() as Entity)) {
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
                  )
            } else if (request.getFirstPerson()
               && HelicopterPilotInputPolicy.bodyJoystickCamera(
                  request.getVehicle().getVehicleType() === VehicleType.HELICOPTER && request.getVehicle().usesRotorCoupledHelicopterControls(),
                  seatIndex == 0 && request.getVehicle().getNthEntity(0) === request.getPlayer(),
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
               )
            } else if (request.getFirstPerson()
               && VehicleCameraPoliciesKt.controlsPlayerLookAim(request.getVehicle(), request.getPlayer() as Entity, seatIndex, selectedWeaponIndex, aimMode)) {
               return Vec2(request.getPlayer().getYRot(), request.getPlayer().getXRot())
            } else {
               val pose: VehicleSeatPoseSnapshot = if (seatIndex >= 0 && request.getFirstPerson())
                  INSTANCE.resolveSeatPose(request.getVehicle(), request.getPlayer(), request.getPartialTicks(), seatIndex, selectedWeaponIndex, var24)
                  else
                  null
               val poseCameraMode: VehicleCameraMode = if (pose != null) pose.cameraMode(aimMode) else null
               if (request.getFirstPerson() && poseCameraMode === VehicleCameraMode.PLAYER_LOOK_AIM) {
                  return Vec2(request.getPlayer().getYRot(), request.getPlayer().getXRot())
               } else {
                  val gunData: GunData = if (seatIndex >= 0) request.getVehicle().getGunData(request.getPlayer() as Entity) else null
                  if (var20 && gunData != null) {
                     val cameraData: ShootPos = gunData.get(GunProp.SHOOT_POS)
                     val direction: java.lang.CharSequence = cameraData.getViewDirectionAttachment()
                     if (direction != null && !StringsKt.isBlank(direction) || cameraData.getViewDirection() != null) {
                        if (INSTANCE.usesCoherentCameraAttachments(request.getVehicle(), request.getPlayer(), request.getFirstPerson())) {
                           val var27: VehicleCameraResolver.WeaponViewPose = INSTANCE.resolveWeaponViewPose(
                              request.getVehicle(),
                              request.getPlayer(),
                              request.getPartialTicks(),
                              seatIndex,
                              selectedWeaponIndex,
                              cameraData.getViewAttachment(),
                              cameraData.getViewDirectionAttachment()
                           )
                           return if (var27 != null) var27.getRotation() else null
                        }

                        var10000 = INSTANCE.rotationFromDirection(request.getVehicle().getViewVec(request.getPlayer() as Entity, request.getPartialTicks()))
                        if (var10000 != null) {
                           return var10000
                        }
                     }
                  }

                  if (pose == null || poseCameraMode == null || !request.getFirstPerson() && poseCameraMode === VehicleCameraMode.PLAYER_LOOK_AIM) {
                     val var32: SeatInfo = CollectionsKt.getOrNull(request.getVehicle().computed().seats(), seatIndex) as SeatInfo
                     if (var32 != null) {
                        val var33: CameraPos = var32.getCameraPos()
                        if (var33 != null) {
                           if (request.getVehicle().useAircraftCamera(seatIndex)) {
                              if (!request.getFirstPerson() && INSTANCE.isHelicopterChase(request.getVehicle())) {
                                 return INSTANCE.helicopterChaseRotation(
                                    request.getVehicle(),
                                    request.getPartialTicks(),
                                    AircraftChaseCameraOffset.INSTANCE.chase(request.getVehicle().getVehicleType(), var33.getAircraftCameraPos())
                                 )
                              }

                              return if (thirdPersonFlight != null)
                                 INSTANCE.aircraftRotation(request.getVehicle(), request.getPartialTicks(), thirdPersonFlight.yaw(), thirdPersonFlight.pitch())
                                 else
                                 aircraftRotation$default(INSTANCE, request.getVehicle(), request.getPartialTicks(), 0.0F, 0.0F, 12, null)
                           }

                           if (!var20 && !request.getFirstPerson()) {
                              return null
                           }

                           if (INSTANCE.usesCoherentCameraAttachments(request.getVehicle(), request.getPlayer(), request.getFirstPerson())) {
                              return null
                           }

                           val var26: Vec3 = request.getVehicle().cameraDirection(request.getPlayer() as Entity, request.getPartialTicks())
                           return Vec2(-(VehicleVecUtils.getYRotFromVector(var26).toFloat()), -(VehicleVecUtils.getXRotFromVector(var26).toFloat()))
                        }
                     }

                     return null
                  } else {
                     switch (VehicleCameraResolver.WhenMappings.$EnumSwitchMapping$0[poseCameraMode.ordinal()]) {
                        case 1:
                           var10000 = Vec2(request.getPlayer().getYRot(), request.getPlayer().getXRot())
                           break
                        case 2:
                           var10000 = aircraftRotation$default(INSTANCE, request.getVehicle(), request.getPartialTicks(), 0.0F, 0.0F, 12, null)
                           break
                        case 3:
                           var10000 = INSTANCE.rotationFromDirection(pose.getDirection())
                           break
                        default:
                           throw NoWhenBranchMatchedException()
                     }

                     return var10000
                  }
               }
            }
         }
      }
   }

   public fun position(request: VehicleCameraRequest): Vec3? {
      val thirdPersonFlight: FixedWingThirdPersonAngles = INSTANCE.thirdPersonFlightAngles(request)
      var var10000: Vec3 = AircraftArmamentClient.cameraPosition(request.getVehicle(), request.getPartialTicks())
      if (var10000 != null) {
         return var10000
      } else {
         var10000 = HelicopterWtCamera.INSTANCE.position$superbwarfare(request)
         if (var10000 != null) {
            return var10000
         } else {
            var10000 = FixedWingNoseCamera.INSTANCE.position$superbwarfare(request)
            if (var10000 != null) {
               return var10000
            } else {
               var seatIndex: Int
               var selectedWeaponIndex: Int
               run label164@{
                  seatIndex = request.getVehicle().getSeatIndex(request.getPlayer() as Entity)
                  selectedWeaponIndex = if (seatIndex >= 0) request.getVehicle().getPrimaryWeaponIndex(seatIndex) else -1
                  val seatZoom: VehicleEntity = request.getVehicle()
                  val weaponAttachmentZoom: VehicleAimReticleProfileProvider = seatZoom as? VehicleAimReticleProfileProvider
                  if ((seatZoom as? VehicleAimReticleProfileProvider) != null) {
                     val var25: VehicleAimReticleRole = weaponAttachmentZoom.getVehicleAimReticleRole(seatIndex, selectedWeaponIndex)
                     if (var25 != null) {
                        var40 = var25
                        return@label164
                     }
                  }

                  var40 = VehicleAimReticleRole.OTHER
               }

               INSTANCE.trackCameraSession(request, var40.getOpticalCameraPolicy())
               val var21: Boolean = request.getZoom()
                  && request.getFirstPerson()
                  && var40.getOpticalCameraPolicy() === VehicleAimOpticalCameraPolicy.WEAPON_ATTACHMENT
               val var26: Boolean = request.getZoom() && request.getFirstPerson() && var40.getOpticalCameraPolicy() != VehicleAimOpticalCameraPolicy.FOV_ONLY
               val gunData: GunData = if (seatIndex >= 0) request.getVehicle().getGunData(request.getPlayer() as Entity) else null
               if (var21 && gunData != null) {
                  val data: ShootPos = gunData.get(GunProp.SHOOT_POS)
                  val transform: java.lang.CharSequence = data.getViewAttachment()
                  if (transform != null && !StringsKt.isBlank(transform) || data.getViewPosition() != null) {
                     if (INSTANCE.usesCoherentCameraAttachments(request.getVehicle(), request.getPlayer(), request.getFirstPerson())) {
                        val var31: VehicleCameraResolver.WeaponViewPose = INSTANCE.resolveWeaponViewPose(
                           request.getVehicle(),
                           request.getPlayer(),
                           request.getPartialTicks(),
                           seatIndex,
                           selectedWeaponIndex,
                           data.getViewAttachment(),
                           data.getViewDirectionAttachment()
                        )
                        return if (var31 != null) var31.getPosition() else null
                     }

                     var10000 = request.getVehicle().getViewPos(request.getPlayer() as Entity, request.getPartialTicks())
                     if (var10000 != null) {
                        return var10000
                     }
                  }
               }

               if (seatIndex >= 0 && request.getFirstPerson()) {
                  val var27: VehicleSeatPoseSnapshot = INSTANCE.resolveSeatPose(
                     request.getVehicle(), request.getPlayer(), request.getPartialTicks(), seatIndex, selectedWeaponIndex, var26
                  )
                  if (var27 != null) {
                     return var27.getEyePosition()
                  }
               }

               val var42: SeatInfo = CollectionsKt.getOrNull(request.getVehicle().computed().seats(), seatIndex) as SeatInfo
               if (var42 != null) {
                  val var43: CameraPos = var42.getCameraPos()
                  if (var43 != null) {
                     if (request.getFirstPerson()) {
                        if (INSTANCE.usesCoherentCameraAttachments(request.getVehicle(), request.getPlayer(), request.getFirstPerson())) {
                           return null
                        }

                        return if (var26)
                           (
                              if (gunData == null || gunData.get(GunProp.SHOOT_POS).getViewPosition() == null)
                                 request.getVehicle().getZoomPos(request.getPlayer() as Entity, request.getPartialTicks())
                                 else
                                 (
                                    if (var21)
                                       request.getVehicle().getViewPos(request.getPlayer() as Entity, request.getPartialTicks())
                                       else
                                       request.getVehicle().getZoomPos(request.getPlayer() as Entity, request.getPartialTicks())
                                 )
                           )
                           else
                           request.getVehicle().getCameraPos(request.getPlayer() as Entity, request.getPartialTicks())
                     }

                     if (!request.getVehicle().useAircraftCamera(seatIndex)) {
                        return null
                     }

                     if (INSTANCE.isHelicopterChase(request.getVehicle())) {
                        val var37: VehicleCameraResolver.HelicopterChaseView = INSTANCE.helicopterChaseView(
                           request.getVehicle(),
                           request.getPartialTicks(),
                           AircraftChaseCameraOffset.INSTANCE.chase(request.getVehicle().getVehicleType(), var43.getAircraftCameraPos())
                        )
                        var var44: Vec2 = VehicleFreeCameraController.rotationOverride(request.getPlayer(), request.getVehicle())
                        if (var44 == null) {
                           var44 = var37.getRotation()
                        }

                        val var35: Vec3 = AircraftCameraPivot.INSTANCE.orbit(var37.getCenter(), var44.x, var44.y, var37.getRadius())
                        val var45: Vector4d = Vector4d(var35.x, var35.y, var35.z, 1.0)
                        val var10001: Matrix4d = Matrix4d().translation(var37.getCenter().x, var37.getCenter().y, var37.getCenter().z)
                        return CameraTool.maxZoom(var45, var10001)
                     }

                     val var29: Matrix4d = request.getVehicle().getClientVehicleTransform(request.getPartialTicks())
                     val heldView: Vec2 = VehicleFreeCameraController.rotationOverride(request.getPlayer(), request.getVehicle())
                     if (heldView != null) {
                        var29.setRotationYXZ(Math.toRadians(-(heldView.x.toDouble())), Math.toRadians(heldView.y.toDouble()), 0.0)
                     } else if (thirdPersonFlight != null) {
                        thirdPersonFlight.applyOrbitRotation(var29, ClientMouseHandler.freeCameraYaw, ClientMouseHandler.freeCameraPitch)
                     }

                     val chaseOffset: Vec3 = AircraftChaseCameraOffset.INSTANCE.chase(request.getVehicle().getVehicleType(), var43.getAircraftCameraPos())
                     val maxCameraPosition: Vector4d = request.getVehicle()
                        .transformPosition(
                           var29,
                           chaseOffset.x,
                           chaseOffset.y + 0.1 * ClientMouseHandler.custom3pDistanceLerp,
                           chaseOffset.z - ClientMouseHandler.custom3pDistanceLerp
                        )
                     if (request.getVehicle().isFixedWingFlightVehicle() && heldView == null) {
                        val offset: Vec2 = FixedWingDynamicCamera.INSTANCE.offset(request.getVehicle(), request.getPartialTicks())
                        if (!FixedWingCameraOrbit.INSTANCE
                           .apply(
                              maxCameraPosition,
                              var29.m30(),
                              var29.m31(),
                              var29.m32(),
                              (float)(
                                 (double)(
                                       if (thirdPersonFlight != null)
                                          thirdPersonFlight.yaw()
                                          else
                                          request.getVehicle().getResolvedChassisYaw(request.getPartialTicks())
                                    )
                                    - ClientMouseHandler.freeCameraYaw
                              ),
                              offset.x,
                              FixedWingCameraOrbit.INSTANCE
                                 .pitchOffsetForBranch(
                                    request.getVehicle().getResolvedChassisYaw(request.getPartialTicks()),
                                    if (thirdPersonFlight != null)
                                       thirdPersonFlight.yaw()
                                       else
                                       request.getVehicle().getResolvedChassisYaw(request.getPartialTicks()),
                                    offset.y
                                 )
                           )) {
                           return null
                        }
                     }

                     return CameraTool.maxZoom(maxCameraPosition, var29)
                  }
               }

               return null
            }
         }
      }
   }

   private fun isHelicopterChase(vehicle: VehicleEntity): Boolean {
      return vehicle.getVehicleType() === VehicleType.HELICOPTER
   }

   private fun helicopterChaseView(vehicle: VehicleEntity, partialTicks: Float, offset: Vec3): com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.HelicopterChaseView {
      val center: Vec3 = AircraftCameraPivot.INSTANCE.center(vehicle, partialTicks)
      val neutral: Matrix4d = VehicleVecUtils.INSTANCE
         .getClientVehicleYawOffsetTransform(vehicle, partialTicks)
         .setRotationYXZ(Math.toRadians(-(vehicle.getResolvedChassisYaw(partialTicks).toDouble())), 0.0, 0.0)
      val distance: Double = ClientMouseHandler.custom3pDistanceLerp
      val point: Vector4d = vehicle.transformPosition(neutral, offset.x, offset.y + 0.1 * distance, offset.z - distance)
      val framing: Vec2 = AircraftCameraPivot.INSTANCE.lookAt(center, Vec3(point.x, point.y, point.z))
      val lead: Vec2 = FixedWingDynamicCamera.INSTANCE.offset(vehicle, partialTicks)
      return VehicleCameraResolver.HelicopterChaseView(
         center,
         RangesKt.coerceAtLeast(center.distanceTo(Vec3(point.x, point.y, point.z)), 1.0),
         Vec2((framing.x - ClientMouseHandler.freeCameraYaw + lead.x).toFloat(), (framing.y + ClientMouseHandler.freeCameraPitch + lead.y).toFloat())
      )
   }

   private fun helicopterChaseRotation(vehicle: VehicleEntity, partialTicks: Float, offset: Vec3): Vec2 {
      return this.helicopterChaseView(vehicle, partialTicks, offset).getRotation()
   }

   internal fun helicopterChaseFrame(vehicle: VehicleEntity, partialTicks: Float, offset: Vec3): com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.ChaseFrame {
      val it: VehicleCameraResolver.HelicopterChaseView = this.helicopterChaseView(vehicle, partialTicks, offset)
      return VehicleCameraResolver.ChaseFrame(it.getCenter(), it.getRadius())
   }

   private fun aircraftRotation(
      vehicle: VehicleEntity,
      partialTicks: Float,
      bodyYaw: Float = if (vehicle.isFixedWingFlightVehicle()) vehicle.getResolvedChassisYaw(partialTicks) else vehicle.getYaw(partialTicks),
      bodyPitch: Float = vehicle.getPitch(partialTicks)
   ): Vec2 {
      val baseYaw: Double = bodyYaw - ClientMouseHandler.freeCameraYaw
      val basePitch: Double = bodyPitch + ClientMouseHandler.freeCameraPitch
      val offset: Vec2 = FixedWingDynamicCamera.INSTANCE.offset(vehicle, partialTicks)
      return Vec2(
         (baseYaw + offset.x).toFloat(),
         (float)(basePitch + FixedWingCameraOrbit.INSTANCE.pitchOffsetForBranch(vehicle.getResolvedChassisYaw(partialTicks), bodyYaw, offset.y))
      )
   }

   private fun thirdPersonFlightAngles(request: VehicleCameraRequest): FixedWingThirdPersonAngles? {
      val seat: Int = request.getVehicle().getSeatIndex(request.getPlayer() as Entity)
      if (!request.getFirstPerson()) {
         val type: Float = request.getPartialTicks()
         if (!java.lang.Float.isInfinite(type)
            && !java.lang.Float.isNaN(type)
            && request.getVehicle().isFixedWingFlightVehicle()
            && request.getPlayer().getVehicle() === request.getVehicle()
            && !request.getVehicle().isRemoved()
            && !request.getVehicle().isWreck()
            && seat >= 0
            && request.getVehicle().useAircraftCamera(seat)
            && !request.getVehicle().isPassengerStationLocalAimController(request.getPlayer() as Entity)
            && !AircraftArmamentClient.isPodActive(request.getVehicle())) {
            val var8: CameraType = Minecraft.getInstance().options.getCameraType()
            var cached: VehicleCameraResolver.ThirdPersonFlightView = thirdPersonFlightViews.get(request.getPlayer().getUUID())
            if (cached == null
               || cached.getVehicle() != request.getVehicle()
               || cached.getLevel() != request.getVehicle().level()
               || cached.getSeat() != seat
               || cached.getView() != var8
               || request.getVehicle().tickCount < cached.getTick()) {
               val var10002: VehicleEntity = request.getVehicle()
               val var10003: Level = request.getVehicle().level()
               cached = VehicleCameraResolver.ThirdPersonFlightView(var10002, var10003, seat, var8, request.getVehicle().tickCount, null, 32, null)
               thirdPersonFlightViews.put(request.getPlayer().getUUID(), cached)

               while (thirdPersonFlightViews.size() > 64) {
                  val iterator: java.util.Iterator = thirdPersonFlightViews.entrySet().iterator()
                  iterator.next()
                  iterator.remove()
               }
            }

            cached.setTick(request.getVehicle().tickCount)
            if (!cached.getAngles()
               .update(request.getVehicle().getResolvedChassisYaw(request.getPartialTicks()), request.getVehicle().getPitch(request.getPartialTicks()))) {
               thirdPersonFlightViews.remove(request.getPlayer().getUUID())
               return null
            }

            return cached.getAngles().presentation(VehicleFreeCameraController.hasPresentation(request.getPlayer(), request.getVehicle()))
         }
      }

      thirdPersonFlightViews.remove(request.getPlayer().getUUID())
      return null
   }

   private fun rotationFromDirection(direction: Vec3?): Vec2? {
      if (direction != null) {
         val var2: Vec3 = if (direction.lengthSqr() > 1.0E-8) direction else null
         if (var2 != null) {
            return Vec2(-(VehicleVecUtils.getYRotFromVector(var2).toFloat()), -(VehicleVecUtils.getXRotFromVector(var2).toFloat()))
         }
      }

      return null
   }

   private fun usesCoherentCameraAttachments(vehicle: VehicleEntity, player: Player, firstPerson: Boolean): Boolean {
      val seat: Int = vehicle.getSeatIndex(player as Entity)
      val weapon: Int = if (seat >= 0) vehicle.getPrimaryWeaponIndex(seat) else -1
      return firstPerson
         && vehicle.level().isClientSide
         && (vehicle.resolveVehicleFlightStrategy() == null || vehicle.isPassengerStationLocalAimController(player as Entity))
         && seat >= 0
         && weapon >= 0
         && vehicle.resolveVehicleAimProfile(seat, weapon) != null
   }

   private fun resolveWeaponViewPose(
      vehicle: VehicleEntity,
      player: Player,
      partialTicks: Float,
      seatIndex: Int,
      selectedWeaponIndex: Int,
      positionAttachment: String?,
      directionAttachment: String?
   ): com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.WeaponViewPose? {
      if (positionAttachment != null) {
         var var10000: java.lang.String = if (!StringsKt.isBlank(positionAttachment)) positionAttachment else null
         if (var10000 != null) {
            if (directionAttachment != null) {
               var10000 = if (!StringsKt.isBlank(directionAttachment)) directionAttachment else null
               if (var10000 != null) {
                  val var10002: Level = vehicle.level()
                  val var10003: UUID = vehicle.getUUID()
                  val var10004: UUID = player.getUUID()
                  val key: VehicleCameraResolver.WeaponViewKey = VehicleCameraResolver.WeaponViewKey(
                     var10002, var10003, var10004, seatIndex, selectedWeaponIndex, true, vehicle.getAimPresentationEpoch(), var10000, var10000
                  )
                  val existing: VehicleCameraResolver.HeldWeaponView = heldWeaponViews.get(player.getUUID())
                  if (existing != null && !(existing.getKey() == key)) {
                     heldWeaponViews.remove(player.getUUID())
                  }

                  val var21: VehicleAimPresentationFrame = vehicle.resolveAimPresentationFrame(player as Entity, partialTicks)
                  val var20: VehicleAimPresentationFrame = if (var21 != null)
                     (if (var21.getPresentationEpoch() == key.getPresentationEpoch()) var21 else null)
                     else
                     null
                  var var31: VehicleAimPresentationFrame = var20
                  if (var20 == null) {
                     val rotation: VehicleCameraResolver = this
                     val var32: VehicleCameraResolver.HeldWeaponView = heldWeaponViews.get(player.getUUID())
                     if (var32 == null) {
                        return null
                     }

                     val age: Long = vehicle.level().getGameTime() - var32.getCapturedGameTime()
                     if (!(var32.getKey() == key) || 0L > age || age >= 4L || vehicle.isRemoved() || vehicle.isWreck()) {
                        heldWeaponViews.remove(player.getUUID())
                        return null
                     }

                     var31 = vehicle.reprojectAimPresentationContinuity(var32.getAuthoritativeFrame(), partialTicks)
                     if (var31 == null) {
                        return null
                     }
                  }

                  val var33: VehicleAttachmentSnapshot = var31.getAttachments()
                  val var34: Vec3 = Vec3.ZERO
                  val position: Vec3 = var33.point(var10000, var34)
                  val var23: Vec2 = this.rotationFromDirection(var31.getAttachments().direction(var10000, Vec3(0.0, 0.0, 1.0)))
                  if (position != null && var23 != null) {
                     var var25: Double = position.x
                     if (!java.lang.Double.isInfinite(position.x) && !java.lang.Double.isNaN(var25)) {
                        var25 = position.y
                        if (!java.lang.Double.isInfinite(position.y) && !java.lang.Double.isNaN(var25)) {
                           var25 = position.z
                           if (!java.lang.Double.isInfinite(position.z) && !java.lang.Double.isNaN(var25)) {
                              val var28: VehicleCameraResolver.WeaponViewPose = VehicleCameraResolver.WeaponViewPose(position, var23)
                              if (var20 != null && !var20.getContinuityReprojected()) {
                                 heldWeaponViews.put(player.getUUID(), VehicleCameraResolver.HeldWeaponView(key, var20, vehicle.level().getGameTime()))
                                 this.trimWeaponViewCache()
                              }

                              return var28
                           }
                        }
                     }
                  }

                  return null
               }
            }

            return null
         }
      }

      return null
   }

   public fun invalidateController(controllerUuid: UUID) {
      clearCameraHolds$default(this, controllerUuid, false, 2, null)
      freeCameraSessions.remove(controllerUuid)
   }

   public fun invalidateVehicle(vehicleUuid: UUID) {
      thirdPersonFlightViews.entrySet().removeIf(VehicleCameraResolver::invalidateVehicle$lambda$19)
      heldWeaponViews.entrySet().removeIf(VehicleCameraResolver::invalidateVehicle$lambda$21)
      cachedSeatPoses.entrySet().removeIf(VehicleCameraResolver::invalidateVehicle$lambda$23)
      cameraSessions.entrySet().removeIf(VehicleCameraResolver::invalidateVehicle$lambda$25)
   }

   @JvmStatic
   public fun updateFreeCameraSession(controllerUuid: UUID, active: Boolean) {
      val previous: java.lang.Boolean = freeCameraSessions.get(controllerUuid)
      if (previous != null || active) {
         freeCameraSessions.put(controllerUuid, active)
         if (previous == null || !(previous == active)) {
            INSTANCE.clearCameraHolds(controllerUuid, true)
         }

         INSTANCE.trimBooleanSessionMap(freeCameraSessions)
      }
   }

   private fun clearCameraHolds(controllerUuid: UUID, preserveFlightView: Boolean = false) {
      if (!preserveFlightView) {
         thirdPersonFlightViews.remove(controllerUuid)
      }

      heldWeaponViews.remove(controllerUuid)
      cachedSeatPoses.remove(controllerUuid)
      cameraSessions.remove(controllerUuid)
      VehicleSeatPoseResolver.INSTANCE.invalidatePassenger(controllerUuid)
   }

   private fun resolveSeatPose(vehicle: VehicleEntity, player: Player, partialTicks: Float, seatIndex: Int, selectedWeaponIndex: Int, zooming: Boolean): VehicleSeatPoseSnapshot? {
      val var10002: Level = vehicle.level()
      val var10003: UUID = vehicle.getUUID()
      val var10004: UUID = player.getUUID()
      val key: VehicleCameraResolver.SeatPoseKey = VehicleCameraResolver.SeatPoseKey(
         var10002,
         var10003,
         var10004,
         seatIndex,
         selectedWeaponIndex,
         zooming,
         vehicle.getAimPresentationEpoch(),
         vehicle.level().getGameTime(),
         java.lang.Float.floatToRawIntBits(partialTicks)
      )
      val pose: VehicleCameraResolver.CachedSeatPose = cachedSeatPoses.get(player.getUUID())
      if (pose != null) {
         val iterator: VehicleCameraResolver.CachedSeatPose = if (pose.getKey() == key) pose else null
         if (iterator != null) {
            return iterator.getPose()
         }
      }

      val var13: VehicleSeatPoseSnapshot = vehicle.resolveVehicleSeatPose(player as Entity, partialTicks, zooming)
      cachedSeatPoses.put(player.getUUID(), VehicleCameraResolver.CachedSeatPose(key, var13))

      while (cachedSeatPoses.size() > 64) {
         val var14: java.util.Iterator = cachedSeatPoses.entrySet().iterator()
         if (!var14.hasNext()) {
            break
         }

         var14.next()
         var14.remove()
      }

      return var13
   }

   private fun trimBooleanSessionMap(map: LinkedHashMap<UUID, Boolean>) {
      while (map.size() > 64) {
         val iterator: java.util.Iterator = map.entrySet().iterator()
         if (iterator.hasNext()) {
            iterator.next()
            iterator.remove()
            continue
         }
         break
      }
   }

   private fun trackCameraSession(request: VehicleCameraRequest, opticalPolicy: VehicleAimOpticalCameraPolicy) {
      val var10002: Level = request.getVehicle().level()
      val var10003: UUID = request.getVehicle().getUUID()
      val var10004: UUID = request.getPlayer().getUUID()
      val current: VehicleCameraResolver.CameraSessionKey = VehicleCameraResolver.CameraSessionKey(
         var10002, var10003, var10004, request.getFirstPerson(), request.getZoom(), opticalPolicy, request.getVehicle().getAimPresentationEpoch()
      )
      val previous: VehicleCameraResolver.CameraSessionKey = cameraSessions.get(request.getPlayer().getUUID())
      if (previous != null && !(previous == current)) {
         heldWeaponViews.remove(request.getPlayer().getUUID())
         if (VehicleCameraResolver.CameraSessionKey.copy$default(previous, null, null, null, false, false, null, current.getPresentationEpoch(), 63, null)
            == current) {
            val var10000: VehicleSeatPoseResolver = VehicleSeatPoseResolver.INSTANCE
            val var10001: UUID = request.getPlayer().getUUID()
            var10000.invalidateAuthoritativePassenger(var10001)
         } else {
            val var9: VehicleSeatPoseResolver = VehicleSeatPoseResolver.INSTANCE
            val var10: UUID = request.getPlayer().getUUID()
            var9.invalidatePassenger(var10)
         }
      }

      cameraSessions.put(request.getPlayer().getUUID(), current)

      while (cameraSessions.size() > 64) {
         val var8: java.util.Iterator = cameraSessions.entrySet().iterator()
         if (!var8.hasNext()) {
            break
         }

         var8.next()
         var8.remove()
      }
   }

   private fun trimWeaponViewCache() {
      while (heldWeaponViews.size() > 64) {
         val iterator: java.util.Iterator = heldWeaponViews.entrySet().iterator()
         if (iterator.hasNext()) {
            iterator.next()
            iterator.remove()
            continue
         }
         break
      }
   }

   @JvmStatic
   fun `invalidateVehicle$lambda$18`(`$vehicleUuid`: UUID, it: Entry): Boolean {
      return (it.getValue() as VehicleCameraResolver.ThirdPersonFlightView).getVehicle().getUUID() == `$vehicleUuid`
   }

   @JvmStatic
   fun `invalidateVehicle$lambda$19`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `invalidateVehicle$lambda$20`(`$vehicleUuid`: UUID, it: Entry): Boolean {
      return (it.getValue() as VehicleCameraResolver.HeldWeaponView).getKey().getVehicleUuid() == `$vehicleUuid`
   }

   @JvmStatic
   fun `invalidateVehicle$lambda$21`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `invalidateVehicle$lambda$22`(`$vehicleUuid`: UUID, it: Entry): Boolean {
      return (it.getValue() as VehicleCameraResolver.CachedSeatPose).getKey().getVehicleUuid() == `$vehicleUuid`
   }

   @JvmStatic
   fun `invalidateVehicle$lambda$23`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `invalidateVehicle$lambda$24`(`$vehicleUuid`: UUID, it: Entry): Boolean {
      return (it.getValue() as VehicleCameraResolver.CameraSessionKey).getVehicleUuid() == `$vehicleUuid`
   }

   @JvmStatic
   fun `invalidateVehicle$lambda$25`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   private data class CachedSeatPose(key: com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.SeatPoseKey, pose: VehicleSeatPoseSnapshot?) {
      public final val key: com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.SeatPoseKey
      public final val pose: VehicleSeatPoseSnapshot?

      init {
         this.key = key
         this.pose = pose
      }

      public operator fun component1(): com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.SeatPoseKey {
         return this.key
      }

      public operator fun component2(): VehicleSeatPoseSnapshot? {
         return this.pose
      }

      public fun copy(key: com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.SeatPoseKey = this.key, pose: VehicleSeatPoseSnapshot? = this.pose): com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.CachedSeatPose {
         return VehicleCameraResolver.CachedSeatPose(key, pose)
      }

      public override fun toString(): String {
         return "CachedSeatPose(key=${this.key}, pose=${this.pose})"
      }

      public override fun hashCode(): Int {
         return this.key.hashCode() * 31 + (if (this.pose == null) 0 else this.pose.hashCode())
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleCameraResolver.CachedSeatPose) {
            return false
         } else {
            val var2: VehicleCameraResolver.CachedSeatPose = other as VehicleCameraResolver.CachedSeatPose
            if (!(this.key == (other as VehicleCameraResolver.CachedSeatPose).key)) {
               return false
            } else {
               return this.pose == var2.pose
            }
         }
      }
   }

   private data class CameraSessionKey(level: Level,
      vehicleUuid: UUID,
      controllerUuid: UUID,
      firstPerson: Boolean,
      zooming: Boolean,
      opticalPolicy: VehicleAimOpticalCameraPolicy,
      presentationEpoch: Int
   ) {
      public final val level: Level
      public final val vehicleUuid: UUID
      public final val controllerUuid: UUID
      public final val firstPerson: Boolean
      public final val zooming: Boolean
      public final val opticalPolicy: VehicleAimOpticalCameraPolicy
      public final val presentationEpoch: Int

      init {
         this.level = level
         this.vehicleUuid = vehicleUuid
         this.controllerUuid = controllerUuid
         this.firstPerson = firstPerson
         this.zooming = zooming
         this.opticalPolicy = opticalPolicy
         this.presentationEpoch = presentationEpoch
      }

      public operator fun component1(): Level {
         return this.level
      }

      public operator fun component2(): UUID {
         return this.vehicleUuid
      }

      public operator fun component3(): UUID {
         return this.controllerUuid
      }

      public operator fun component4(): Boolean {
         return this.firstPerson
      }

      public operator fun component5(): Boolean {
         return this.zooming
      }

      public operator fun component6(): VehicleAimOpticalCameraPolicy {
         return this.opticalPolicy
      }

      public operator fun component7(): Int {
         return this.presentationEpoch
      }

      public fun copy(
         level: Level = this.level,
         vehicleUuid: UUID = this.vehicleUuid,
         controllerUuid: UUID = this.controllerUuid,
         firstPerson: Boolean = this.firstPerson,
         zooming: Boolean = this.zooming,
         opticalPolicy: VehicleAimOpticalCameraPolicy = this.opticalPolicy,
         presentationEpoch: Int = this.presentationEpoch
      ): com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.CameraSessionKey {
         return VehicleCameraResolver.CameraSessionKey(level, vehicleUuid, controllerUuid, firstPerson, zooming, opticalPolicy, presentationEpoch)
      }

      public override fun toString(): String {
         return "CameraSessionKey(level=${this.level}, vehicleUuid=${this.vehicleUuid}, controllerUuid=${this.controllerUuid}, firstPerson=${this.firstPerson}, zooming=${this.zooming}, opticalPolicy=${this.opticalPolicy}, presentationEpoch=${this.presentationEpoch})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    ((this.level.hashCode() * 31 + this.vehicleUuid.hashCode()) * 31 + this.controllerUuid.hashCode()) * 31
                                       + java.lang.Boolean.hashCode(this.firstPerson)
                                 )
                                 * 31
                              + java.lang.Boolean.hashCode(this.zooming)
                        )
                        * 31
                     + this.opticalPolicy.hashCode()
               )
               * 31
            + Integer.hashCode(this.presentationEpoch)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleCameraResolver.CameraSessionKey) {
            return false
         } else {
            val var2: VehicleCameraResolver.CameraSessionKey = other as VehicleCameraResolver.CameraSessionKey
            if (!(this.level == (other as VehicleCameraResolver.CameraSessionKey).level)) {
               return false
            } else if (!(this.vehicleUuid == var2.vehicleUuid)) {
               return false
            } else if (!(this.controllerUuid == var2.controllerUuid)) {
               return false
            } else if (this.firstPerson != var2.firstPerson) {
               return false
            } else if (this.zooming != var2.zooming) {
               return false
            } else if (this.opticalPolicy != var2.opticalPolicy) {
               return false
            } else {
               return this.presentationEpoch == var2.presentationEpoch
            }
         }
      }
   }

   internal data class ChaseFrame(center: Vec3, radius: Double) {
      public final val center: Vec3
      public final val radius: Double

      init {
         this.center = center
         this.radius = radius
      }

      public operator fun component1(): Vec3 {
         return this.center
      }

      public operator fun component2(): Double {
         return this.radius
      }

      public fun copy(center: Vec3 = this.center, radius: Double = this.radius): com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.ChaseFrame {
         return VehicleCameraResolver.ChaseFrame(center, radius)
      }

      public override fun toString(): String {
         return "ChaseFrame(center=${this.center}, radius=${this.radius})"
      }

      public override fun hashCode(): Int {
         return this.center.hashCode() * 31 + java.lang.Double.hashCode(this.radius)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleCameraResolver.ChaseFrame) {
            return false
         } else {
            val var2: VehicleCameraResolver.ChaseFrame = other as VehicleCameraResolver.ChaseFrame
            if (!(this.center == (other as VehicleCameraResolver.ChaseFrame).center)) {
               return false
            } else {
               return java.lang.Double.compare(this.radius, var2.radius) == 0
            }
         }
      }
   }

   private data class HeldWeaponView(key: com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.WeaponViewKey,
      authoritativeFrame: VehicleAimPresentationFrame,
      capturedGameTime: Long
   ) {
      public final val key: com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.WeaponViewKey
      public final val authoritativeFrame: VehicleAimPresentationFrame
      public final val capturedGameTime: Long

      init {
         this.key = key
         this.authoritativeFrame = authoritativeFrame
         this.capturedGameTime = capturedGameTime
      }

      public operator fun component1(): com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.WeaponViewKey {
         return this.key
      }

      public operator fun component2(): VehicleAimPresentationFrame {
         return this.authoritativeFrame
      }

      public operator fun component3(): Long {
         return this.capturedGameTime
      }

      public fun copy(
         key: com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.WeaponViewKey = this.key,
         authoritativeFrame: VehicleAimPresentationFrame = this.authoritativeFrame,
         capturedGameTime: Long = this.capturedGameTime
      ): com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.HeldWeaponView {
         return VehicleCameraResolver.HeldWeaponView(key, authoritativeFrame, capturedGameTime)
      }

      public override fun toString(): String {
         return "HeldWeaponView(key=${this.key}, authoritativeFrame=${this.authoritativeFrame}, capturedGameTime=${this.capturedGameTime})"
      }

      public override fun hashCode(): Int {
         return (this.key.hashCode() * 31 + this.authoritativeFrame.hashCode()) * 31 + java.lang.Long.hashCode(this.capturedGameTime)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleCameraResolver.HeldWeaponView) {
            return false
         } else {
            val var2: VehicleCameraResolver.HeldWeaponView = other as VehicleCameraResolver.HeldWeaponView
            if (!(this.key == (other as VehicleCameraResolver.HeldWeaponView).key)) {
               return false
            } else if (!(this.authoritativeFrame == var2.authoritativeFrame)) {
               return false
            } else {
               return this.capturedGameTime == var2.capturedGameTime
            }
         }
      }
   }

   private data class HelicopterChaseView(center: Vec3, radius: Double, rotation: Vec2) {
      public final val center: Vec3
      public final val radius: Double
      public final val rotation: Vec2

      init {
         this.center = center
         this.radius = radius
         this.rotation = rotation
      }

      public operator fun component1(): Vec3 {
         return this.center
      }

      public operator fun component2(): Double {
         return this.radius
      }

      public operator fun component3(): Vec2 {
         return this.rotation
      }

      public fun copy(center: Vec3 = this.center, radius: Double = this.radius, rotation: Vec2 = this.rotation): com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.HelicopterChaseView {
         return VehicleCameraResolver.HelicopterChaseView(center, radius, rotation)
      }

      public override fun toString(): String {
         return "HelicopterChaseView(center=${this.center}, radius=${this.radius}, rotation=${this.rotation})"
      }

      public override fun hashCode(): Int {
         return (this.center.hashCode() * 31 + java.lang.Double.hashCode(this.radius)) * 31 + this.rotation.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleCameraResolver.HelicopterChaseView) {
            return false
         } else {
            val var2: VehicleCameraResolver.HelicopterChaseView = other as VehicleCameraResolver.HelicopterChaseView
            if (!(this.center == (other as VehicleCameraResolver.HelicopterChaseView).center)) {
               return false
            } else if (java.lang.Double.compare(this.radius, var2.radius) != 0) {
               return false
            } else {
               return this.rotation == var2.rotation
            }
         }
      }
   }

   private data class SeatPoseKey(level: Level,
      vehicleUuid: UUID,
      controllerUuid: UUID,
      seatIndex: Int,
      selectedWeaponIndex: Int,
      zooming: Boolean,
      presentationEpoch: Int,
      gameTime: Long,
      partialBits: Int
   ) {
      public final val level: Level
      public final val vehicleUuid: UUID
      public final val controllerUuid: UUID
      public final val seatIndex: Int
      public final val selectedWeaponIndex: Int
      public final val zooming: Boolean
      public final val presentationEpoch: Int
      public final val gameTime: Long
      public final val partialBits: Int

      init {
         this.level = level
         this.vehicleUuid = vehicleUuid
         this.controllerUuid = controllerUuid
         this.seatIndex = seatIndex
         this.selectedWeaponIndex = selectedWeaponIndex
         this.zooming = zooming
         this.presentationEpoch = presentationEpoch
         this.gameTime = gameTime
         this.partialBits = partialBits
      }

      public operator fun component1(): Level {
         return this.level
      }

      public operator fun component2(): UUID {
         return this.vehicleUuid
      }

      public operator fun component3(): UUID {
         return this.controllerUuid
      }

      public operator fun component4(): Int {
         return this.seatIndex
      }

      public operator fun component5(): Int {
         return this.selectedWeaponIndex
      }

      public operator fun component6(): Boolean {
         return this.zooming
      }

      public operator fun component7(): Int {
         return this.presentationEpoch
      }

      public operator fun component8(): Long {
         return this.gameTime
      }

      public operator fun component9(): Int {
         return this.partialBits
      }

      public fun copy(
         level: Level = this.level,
         vehicleUuid: UUID = this.vehicleUuid,
         controllerUuid: UUID = this.controllerUuid,
         seatIndex: Int = this.seatIndex,
         selectedWeaponIndex: Int = this.selectedWeaponIndex,
         zooming: Boolean = this.zooming,
         presentationEpoch: Int = this.presentationEpoch,
         gameTime: Long = this.gameTime,
         partialBits: Int = this.partialBits
      ): com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.SeatPoseKey {
         return VehicleCameraResolver.SeatPoseKey(
            level, vehicleUuid, controllerUuid, seatIndex, selectedWeaponIndex, zooming, presentationEpoch, gameTime, partialBits
         )
      }

      public override fun toString(): String {
         return "SeatPoseKey(level=${this.level}, vehicleUuid=${this.vehicleUuid}, controllerUuid=${this.controllerUuid}, seatIndex=${this.seatIndex}, selectedWeaponIndex=${this.selectedWeaponIndex}, zooming=${this.zooming}, presentationEpoch=${this.presentationEpoch}, gameTime=${this.gameTime}, partialBits=${this.partialBits})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (
                                                      ((this.level.hashCode() * 31 + this.vehicleUuid.hashCode()) * 31 + this.controllerUuid.hashCode()) * 31
                                                         + Integer.hashCode(this.seatIndex)
                                                   )
                                                   * 31
                                                + Integer.hashCode(this.selectedWeaponIndex)
                                          )
                                          * 31
                                       + java.lang.Boolean.hashCode(this.zooming)
                                 )
                                 * 31
                              + Integer.hashCode(this.presentationEpoch)
                        )
                        * 31
                     + java.lang.Long.hashCode(this.gameTime)
               )
               * 31
            + Integer.hashCode(this.partialBits)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleCameraResolver.SeatPoseKey) {
            return false
         } else {
            val var2: VehicleCameraResolver.SeatPoseKey = other as VehicleCameraResolver.SeatPoseKey
            if (!(this.level == (other as VehicleCameraResolver.SeatPoseKey).level)) {
               return false
            } else if (!(this.vehicleUuid == var2.vehicleUuid)) {
               return false
            } else if (!(this.controllerUuid == var2.controllerUuid)) {
               return false
            } else if (this.seatIndex != var2.seatIndex) {
               return false
            } else if (this.selectedWeaponIndex != var2.selectedWeaponIndex) {
               return false
            } else if (this.zooming != var2.zooming) {
               return false
            } else if (this.presentationEpoch != var2.presentationEpoch) {
               return false
            } else if (this.gameTime != var2.gameTime) {
               return false
            } else {
               return this.partialBits == var2.partialBits
            }
         }
      }
   }

   private class ThirdPersonFlightView(vehicle: VehicleEntity,
      level: Level,
      seat: Int,
      view: CameraType,
      tick: Int,
      angles: FixedWingThirdPersonAngles = FixedWingThirdPersonAngles()
   ) {
      public final val vehicle: VehicleEntity
      public final val level: Level
      public final val seat: Int
      public final val view: CameraType

      public final var tick: Int
         internal set

      public final val angles: FixedWingThirdPersonAngles

      init {
         this.vehicle = vehicle
         this.level = level
         this.seat = seat
         this.view = view
         this.tick = tick
         this.angles = angles
      }
   }

   private data class WeaponViewKey(level: Level,
      vehicleUuid: UUID,
      controllerUuid: UUID,
      seatIndex: Int,
      selectedWeaponIndex: Int,
      zooming: Boolean,
      presentationEpoch: Int,
      positionAttachment: String,
      directionAttachment: String
   ) {
      public final val level: Level
      public final val vehicleUuid: UUID
      public final val controllerUuid: UUID
      public final val seatIndex: Int
      public final val selectedWeaponIndex: Int
      public final val zooming: Boolean
      public final val presentationEpoch: Int
      public final val positionAttachment: String
      public final val directionAttachment: String

      init {
         this.level = level
         this.vehicleUuid = vehicleUuid
         this.controllerUuid = controllerUuid
         this.seatIndex = seatIndex
         this.selectedWeaponIndex = selectedWeaponIndex
         this.zooming = zooming
         this.presentationEpoch = presentationEpoch
         this.positionAttachment = positionAttachment
         this.directionAttachment = directionAttachment
      }

      public operator fun component1(): Level {
         return this.level
      }

      public operator fun component2(): UUID {
         return this.vehicleUuid
      }

      public operator fun component3(): UUID {
         return this.controllerUuid
      }

      public operator fun component4(): Int {
         return this.seatIndex
      }

      public operator fun component5(): Int {
         return this.selectedWeaponIndex
      }

      public operator fun component6(): Boolean {
         return this.zooming
      }

      public operator fun component7(): Int {
         return this.presentationEpoch
      }

      public operator fun component8(): String {
         return this.positionAttachment
      }

      public operator fun component9(): String {
         return this.directionAttachment
      }

      public fun copy(
         level: Level = this.level,
         vehicleUuid: UUID = this.vehicleUuid,
         controllerUuid: UUID = this.controllerUuid,
         seatIndex: Int = this.seatIndex,
         selectedWeaponIndex: Int = this.selectedWeaponIndex,
         zooming: Boolean = this.zooming,
         presentationEpoch: Int = this.presentationEpoch,
         positionAttachment: String = this.positionAttachment,
         directionAttachment: String = this.directionAttachment
      ): com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.WeaponViewKey {
         return VehicleCameraResolver.WeaponViewKey(
            level, vehicleUuid, controllerUuid, seatIndex, selectedWeaponIndex, zooming, presentationEpoch, positionAttachment, directionAttachment
         )
      }

      public override fun toString(): String {
         return "WeaponViewKey(level=${this.level}, vehicleUuid=${this.vehicleUuid}, controllerUuid=${this.controllerUuid}, seatIndex=${this.seatIndex}, selectedWeaponIndex=${this.selectedWeaponIndex}, zooming=${this.zooming}, presentationEpoch=${this.presentationEpoch}, positionAttachment=${this.positionAttachment}, directionAttachment=${this.directionAttachment})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (
                                                      ((this.level.hashCode() * 31 + this.vehicleUuid.hashCode()) * 31 + this.controllerUuid.hashCode()) * 31
                                                         + Integer.hashCode(this.seatIndex)
                                                   )
                                                   * 31
                                                + Integer.hashCode(this.selectedWeaponIndex)
                                          )
                                          * 31
                                       + java.lang.Boolean.hashCode(this.zooming)
                                 )
                                 * 31
                              + Integer.hashCode(this.presentationEpoch)
                        )
                        * 31
                     + this.positionAttachment.hashCode()
               )
               * 31
            + this.directionAttachment.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleCameraResolver.WeaponViewKey) {
            return false
         } else {
            val var2: VehicleCameraResolver.WeaponViewKey = other as VehicleCameraResolver.WeaponViewKey
            if (!(this.level == (other as VehicleCameraResolver.WeaponViewKey).level)) {
               return false
            } else if (!(this.vehicleUuid == var2.vehicleUuid)) {
               return false
            } else if (!(this.controllerUuid == var2.controllerUuid)) {
               return false
            } else if (this.seatIndex != var2.seatIndex) {
               return false
            } else if (this.selectedWeaponIndex != var2.selectedWeaponIndex) {
               return false
            } else if (this.zooming != var2.zooming) {
               return false
            } else if (this.presentationEpoch != var2.presentationEpoch) {
               return false
            } else if (!(this.positionAttachment == var2.positionAttachment)) {
               return false
            } else {
               return this.directionAttachment == var2.directionAttachment
            }
         }
      }
   }

   private data class WeaponViewPose(position: Vec3, rotation: Vec2) {
      public final val position: Vec3
      public final val rotation: Vec2

      init {
         this.position = position
         this.rotation = rotation
      }

      public operator fun component1(): Vec3 {
         return this.position
      }

      public operator fun component2(): Vec2 {
         return this.rotation
      }

      public fun copy(position: Vec3 = this.position, rotation: Vec2 = this.rotation): com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver.WeaponViewPose {
         return VehicleCameraResolver.WeaponViewPose(position, rotation)
      }

      public override fun toString(): String {
         return "WeaponViewPose(position=${this.position}, rotation=${this.rotation})"
      }

      public override fun hashCode(): Int {
         return this.position.hashCode() * 31 + this.rotation.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleCameraResolver.WeaponViewPose) {
            return false
         } else {
            val var2: VehicleCameraResolver.WeaponViewPose = other as VehicleCameraResolver.WeaponViewPose
            if (!(this.position == (other as VehicleCameraResolver.WeaponViewPose).position)) {
               return false
            } else {
               return this.rotation == var2.rotation
            }
         }
      }
   }
}
