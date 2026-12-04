package com.atsuishio.superbwarfare.client.renderer.vehicle

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationFrame
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationSample
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfile
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimSnapshot
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleCopies
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehiclePresentation
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.AimPresentationTraceSample
import com.atsuishio.superbwarfare.network.NetworkTelemetry
import java.util.WeakHashMap
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.util.Mth
import net.minecraft.world.entity.player.Player

@Serializable
public data class VehicleRenderPartSnapshot(interpolatedHullYawDegrees: Float,
   hullPitchDegrees: Float,
   hullRollDegrees: Float,
   turretWorldYawDegrees: Float,
   turretPitchDegrees: Float,
   turretYawFromRenderedHullDegrees: Float,
   barrelPitchDegrees: Float,
   stationYawRelativeToTurretDegrees: Float,
   stationYawFromRenderedHullDegrees: Float,
   stationPitchDegrees: Float,
   stationPitchRadians: Float,
   ags30PitchDegrees: Float?,
   recoilShake: Float,
   cannonRecoilTime: Int,
   cannonRecoilForce: Float,
   aimPresentationValid: Boolean,
   stationPresentationValid: Boolean,
   turretHiddenByVehicleState: Boolean
) {
   public final val interpolatedHullYawDegrees: Float
   public final val hullPitchDegrees: Float
   public final val hullRollDegrees: Float
   public final val turretWorldYawDegrees: Float
   public final val turretPitchDegrees: Float
   public final val turretYawFromRenderedHullDegrees: Float
   public final val barrelPitchDegrees: Float
   public final val stationYawRelativeToTurretDegrees: Float
   public final val stationYawFromRenderedHullDegrees: Float
   public final val stationPitchDegrees: Float
   public final val stationPitchRadians: Float
   public final val ags30PitchDegrees: Float?
   public final val recoilShake: Float
   public final val cannonRecoilTime: Int
   public final val cannonRecoilForce: Float
   public final val aimPresentationValid: Boolean
   public final val stationPresentationValid: Boolean
   public final val turretHiddenByVehicleState: Boolean

   init {
      this.interpolatedHullYawDegrees = interpolatedHullYawDegrees
      this.hullPitchDegrees = hullPitchDegrees
      this.hullRollDegrees = hullRollDegrees
      this.turretWorldYawDegrees = turretWorldYawDegrees
      this.turretPitchDegrees = turretPitchDegrees
      this.turretYawFromRenderedHullDegrees = turretYawFromRenderedHullDegrees
      this.barrelPitchDegrees = barrelPitchDegrees
      this.stationYawRelativeToTurretDegrees = stationYawRelativeToTurretDegrees
      this.stationYawFromRenderedHullDegrees = stationYawFromRenderedHullDegrees
      this.stationPitchDegrees = stationPitchDegrees
      this.stationPitchRadians = stationPitchRadians
      this.ags30PitchDegrees = ags30PitchDegrees
      this.recoilShake = recoilShake
      this.cannonRecoilTime = cannonRecoilTime
      this.cannonRecoilForce = cannonRecoilForce
      this.aimPresentationValid = aimPresentationValid
      this.stationPresentationValid = stationPresentationValid
      this.turretHiddenByVehicleState = turretHiddenByVehicleState
   }

   public operator fun component1(): Float {
      return this.interpolatedHullYawDegrees
   }

   public operator fun component2(): Float {
      return this.hullPitchDegrees
   }

   public operator fun component3(): Float {
      return this.hullRollDegrees
   }

   public operator fun component4(): Float {
      return this.turretWorldYawDegrees
   }

   public operator fun component5(): Float {
      return this.turretPitchDegrees
   }

   public operator fun component6(): Float {
      return this.turretYawFromRenderedHullDegrees
   }

   public operator fun component7(): Float {
      return this.barrelPitchDegrees
   }

   public operator fun component8(): Float {
      return this.stationYawRelativeToTurretDegrees
   }

   public operator fun component9(): Float {
      return this.stationYawFromRenderedHullDegrees
   }

   public operator fun component10(): Float {
      return this.stationPitchDegrees
   }

   public operator fun component11(): Float {
      return this.stationPitchRadians
   }

   public operator fun component12(): Float? {
      return this.ags30PitchDegrees
   }

   public operator fun component13(): Float {
      return this.recoilShake
   }

   public operator fun component14(): Int {
      return this.cannonRecoilTime
   }

   public operator fun component15(): Float {
      return this.cannonRecoilForce
   }

   public operator fun component16(): Boolean {
      return this.aimPresentationValid
   }

   public operator fun component17(): Boolean {
      return this.stationPresentationValid
   }

   public operator fun component18(): Boolean {
      return this.turretHiddenByVehicleState
   }

   public fun copy(
      interpolatedHullYawDegrees: Float = this.interpolatedHullYawDegrees,
      hullPitchDegrees: Float = this.hullPitchDegrees,
      hullRollDegrees: Float = this.hullRollDegrees,
      turretWorldYawDegrees: Float = this.turretWorldYawDegrees,
      turretPitchDegrees: Float = this.turretPitchDegrees,
      turretYawFromRenderedHullDegrees: Float = this.turretYawFromRenderedHullDegrees,
      barrelPitchDegrees: Float = this.barrelPitchDegrees,
      stationYawRelativeToTurretDegrees: Float = this.stationYawRelativeToTurretDegrees,
      stationYawFromRenderedHullDegrees: Float = this.stationYawFromRenderedHullDegrees,
      stationPitchDegrees: Float = this.stationPitchDegrees,
      stationPitchRadians: Float = this.stationPitchRadians,
      ags30PitchDegrees: Float? = this.ags30PitchDegrees,
      recoilShake: Float = this.recoilShake,
      cannonRecoilTime: Int = this.cannonRecoilTime,
      cannonRecoilForce: Float = this.cannonRecoilForce,
      aimPresentationValid: Boolean = this.aimPresentationValid,
      stationPresentationValid: Boolean = this.stationPresentationValid,
      turretHiddenByVehicleState: Boolean = this.turretHiddenByVehicleState
   ): VehicleRenderPartSnapshot {
      return VehicleRenderPartSnapshot(
         interpolatedHullYawDegrees,
         hullPitchDegrees,
         hullRollDegrees,
         turretWorldYawDegrees,
         turretPitchDegrees,
         turretYawFromRenderedHullDegrees,
         barrelPitchDegrees,
         stationYawRelativeToTurretDegrees,
         stationYawFromRenderedHullDegrees,
         stationPitchDegrees,
         stationPitchRadians,
         ags30PitchDegrees,
         recoilShake,
         cannonRecoilTime,
         cannonRecoilForce,
         aimPresentationValid,
         stationPresentationValid,
         turretHiddenByVehicleState
      )
   }

   public override fun toString(): String {
      return "VehicleRenderPartSnapshot(interpolatedHullYawDegrees=${this.interpolatedHullYawDegrees}, hullPitchDegrees=${this.hullPitchDegrees}, hullRollDegrees=${this.hullRollDegrees}, turretWorldYawDegrees=${this.turretWorldYawDegrees}, turretPitchDegrees=${this.turretPitchDegrees}, turretYawFromRenderedHullDegrees=${this.turretYawFromRenderedHullDegrees}, barrelPitchDegrees=${this.barrelPitchDegrees}, stationYawRelativeToTurretDegrees=${this.stationYawRelativeToTurretDegrees}, stationYawFromRenderedHullDegrees=${this.stationYawFromRenderedHullDegrees}, stationPitchDegrees=${this.stationPitchDegrees}, stationPitchRadians=${this.stationPitchRadians}, ags30PitchDegrees=${this.ags30PitchDegrees}, recoilShake=${this.recoilShake}, cannonRecoilTime=${this.cannonRecoilTime}, cannonRecoilForce=${this.cannonRecoilForce}, aimPresentationValid=${this.aimPresentationValid}, stationPresentationValid=${this.stationPresentationValid}, turretHiddenByVehicleState=${this.turretHiddenByVehicleState})"
   }

   public override fun hashCode(): Int {
      return (
               (
                        (
                                 (
                                          (
                                                   (
                                                            (
                                                                     (
                                                                              (
                                                                                       (
                                                                                                (
                                                                                                         (
                                                                                                                  (
                                                                                                                           (
                                                                                                                                    (
                                                                                                                                             (
                                                                                                                                                      java.lang.Float.hashCode(
                                                                                                                                                               this.interpolatedHullYawDegrees
                                                                                                                                                            )
                                                                                                                                                            * 31
                                                                                                                                                         + java.lang.Float.hashCode(
                                                                                                                                                            this.hullPitchDegrees
                                                                                                                                                         )
                                                                                                                                                   )
                                                                                                                                                   * 31
                                                                                                                                                + java.lang.Float.hashCode(
                                                                                                                                                   this.hullRollDegrees
                                                                                                                                                )
                                                                                                                                          )
                                                                                                                                          * 31
                                                                                                                                       + java.lang.Float.hashCode(
                                                                                                                                          this.turretWorldYawDegrees
                                                                                                                                       )
                                                                                                                                 )
                                                                                                                                 * 31
                                                                                                                              + java.lang.Float.hashCode(
                                                                                                                                 this.turretPitchDegrees
                                                                                                                              )
                                                                                                                        )
                                                                                                                        * 31
                                                                                                                     + java.lang.Float.hashCode(
                                                                                                                        this.turretYawFromRenderedHullDegrees
                                                                                                                     )
                                                                                                               )
                                                                                                               * 31
                                                                                                            + java.lang.Float.hashCode(this.barrelPitchDegrees)
                                                                                                      )
                                                                                                      * 31
                                                                                                   + java.lang.Float.hashCode(
                                                                                                      this.stationYawRelativeToTurretDegrees
                                                                                                   )
                                                                                             )
                                                                                             * 31
                                                                                          + java.lang.Float.hashCode(this.stationYawFromRenderedHullDegrees)
                                                                                    )
                                                                                    * 31
                                                                                 + java.lang.Float.hashCode(this.stationPitchDegrees)
                                                                           )
                                                                           * 31
                                                                        + java.lang.Float.hashCode(this.stationPitchRadians)
                                                                  )
                                                                  * 31
                                                               + (if (this.ags30PitchDegrees == null) 0 else this.ags30PitchDegrees.hashCode())
                                                         )
                                                         * 31
                                                      + java.lang.Float.hashCode(this.recoilShake)
                                                )
                                                * 31
                                             + Integer.hashCode(this.cannonRecoilTime)
                                       )
                                       * 31
                                    + java.lang.Float.hashCode(this.cannonRecoilForce)
                              )
                              * 31
                           + java.lang.Boolean.hashCode(this.aimPresentationValid)
                     )
                     * 31
                  + java.lang.Boolean.hashCode(this.stationPresentationValid)
            )
            * 31
         + java.lang.Boolean.hashCode(this.turretHiddenByVehicleState)
   }

   public override operator fun equals(other: Any?): Boolean {
      if (this === other) {
         return true
      } else if (other !is VehicleRenderPartSnapshot) {
         return false
      } else {
         val var2: VehicleRenderPartSnapshot = other as VehicleRenderPartSnapshot
         if (java.lang.Float.compare(this.interpolatedHullYawDegrees, (other as VehicleRenderPartSnapshot).interpolatedHullYawDegrees) != 0) {
            return false
         } else if (java.lang.Float.compare(this.hullPitchDegrees, var2.hullPitchDegrees) != 0) {
            return false
         } else if (java.lang.Float.compare(this.hullRollDegrees, var2.hullRollDegrees) != 0) {
            return false
         } else if (java.lang.Float.compare(this.turretWorldYawDegrees, var2.turretWorldYawDegrees) != 0) {
            return false
         } else if (java.lang.Float.compare(this.turretPitchDegrees, var2.turretPitchDegrees) != 0) {
            return false
         } else if (java.lang.Float.compare(this.turretYawFromRenderedHullDegrees, var2.turretYawFromRenderedHullDegrees) != 0) {
            return false
         } else if (java.lang.Float.compare(this.barrelPitchDegrees, var2.barrelPitchDegrees) != 0) {
            return false
         } else if (java.lang.Float.compare(this.stationYawRelativeToTurretDegrees, var2.stationYawRelativeToTurretDegrees) != 0) {
            return false
         } else if (java.lang.Float.compare(this.stationYawFromRenderedHullDegrees, var2.stationYawFromRenderedHullDegrees) != 0) {
            return false
         } else if (java.lang.Float.compare(this.stationPitchDegrees, var2.stationPitchDegrees) != 0) {
            return false
         } else if (java.lang.Float.compare(this.stationPitchRadians, var2.stationPitchRadians) != 0) {
            return false
         } else if (!(this.ags30PitchDegrees == var2.ags30PitchDegrees)) {
            return false
         } else if (java.lang.Float.compare(this.recoilShake, var2.recoilShake) != 0) {
            return false
         } else if (this.cannonRecoilTime != var2.cannonRecoilTime) {
            return false
         } else if (java.lang.Float.compare(this.cannonRecoilForce, var2.cannonRecoilForce) != 0) {
            return false
         } else if (this.aimPresentationValid != var2.aimPresentationValid) {
            return false
         } else if (this.stationPresentationValid != var2.stationPresentationValid) {
            return false
         } else {
            return this.turretHiddenByVehicleState == var2.turretHiddenByVehicleState
         }
      }
   }

      public companion object {
      private final val HELD_TURRET_POSES: WeakHashMap<
         VehicleEntity,
         com.atsuishio.superbwarfare.client.renderer.vehicle.VehicleRenderPartSnapshot.Companion.HeldTurretPose
      >
      private final val HELD_STATION_POSES: WeakHashMap<
         VehicleEntity,
         com.atsuishio.superbwarfare.client.renderer.vehicle.VehicleRenderPartSnapshot.Companion.HeldStationPose
      >
      private const val POSE_HOLD_TICKS: Long

      public fun capture(vehicle: VehicleEntity, renderedHullYawDegrees: Float, partialTick: Float): VehicleRenderPartSnapshot {
         val turretSeat: FarVehiclePresentation = FarVehicleCopies.frame(vehicle)
         if (turretSeat != null) {
            return turretSeat.getSnapshot().getParts()
         } else {
            val var42: Int = vehicle.getTurretControllerIndex()
            val stationWeapon: Int = var42
            val localStation: Int = stationWeapon.intValue()
            var var93: Int = if ((if (localStation >= 0) stationWeapon else null) != null)
               vehicle.getSelectedWeapon((if (localStation >= 0) stationWeapon else null).intValue())
               else
               -1
            val stationSeat: Int = vehicle.getPassengerWeaponStationControllerIndex()
            val var47: Int = stationSeat
            val itx: Int = var47.intValue()
            var93 = if ((if (itx >= 0) var47 else null) != null) vehicle.getSelectedWeapon((if (itx >= 0) var47 else null).intValue()) else -1
            val var45: Boolean = vehicle.isPassengerStationLocalAim(stationSeat, var93)
            val var96: VehicleAimSnapshot
            if (var45 && !vehicle.level().isClientSide && !vehicle.isWreck()) {
               val var50: VehicleAimSnapshot = vehicle.getVehicleAimSnapshot(stationSeat, var93)
               var96 = if (var50 != null) (if (var50.getChannel() === VehicleAimChannel.PASSENGER_WEAPON) var50 else null) else null
            } else {
               var96 = null
            }

            val var51: Boolean = vehicle.level().isClientSide
               && !vehicle.isWreck()
               && (vehicle.resolveVehicleFlightStrategy() == null || vehicle.usesStampedFlightPresentation() || var45)
            val var53: Boolean = var51
               && !var45
               && var42 >= 0
               && var93 >= 0
               && (vehicle.getNthEntity(var42) is Player || vehicle.usesStampedFlightPresentation())
               && vehicle.resolveVehicleAimProfile(var42, var93) != null
            val var54: Boolean = var51
               && stationSeat >= 0
               && var93 >= 0
               && (vehicle.getNthEntity(stationSeat) is Player || vehicle.usesStampedFlightPresentation())
               && vehicle.resolveVehicleAimProfile(stationSeat, var93) != null
            val var55: Boolean = var53 || var54
            val presentationEpoch: Int = if (var53 || var54) vehicle.getAimPresentationEpoch() else Integer.MIN_VALUE
            val var97: VehicleAimPresentationFrame
            if (var53 || var54 && !vehicle.isHullParentedPassengerWeaponStation()) {
               val resolvedStation: VehicleAimPresentationFrame = vehicle.resolveAimPresentationFrame(VehicleAimChannel.TURRET, var42, var93, partialTick)
               var97 = if (resolvedStation != null) (if (resolvedStation.getPresentationEpoch() == presentationEpoch) resolvedStation else null) else null
            } else {
               var97 = null
            }

            val var98: VehicleAimPresentationFrame
            if (var54) {
               val turretFrame: VehicleAimPresentationFrame = vehicle.resolveAimPresentationFrame(
                  VehicleAimChannel.PASSENGER_WEAPON, stationSeat, var93, partialTick
               )
               var98 = if (turretFrame != null) (if (turretFrame.getPresentationEpoch() == presentationEpoch) turretFrame else null) else null
            } else {
               var98 = null
            }

            var var99: VehicleAimPresentationFrame = var97
            if (var97 == null) {
               var99 = var98
            }

            val var58: Long = vehicle.level().getGameTime()
            if (vehicle.isRemoved() || vehicle.isWreck()) {
               VehicleRenderPartSnapshot.access$getHELD_TURRET_POSES$cp().remove(vehicle)
               VehicleRenderPartSnapshot.access$getHELD_STATION_POSES$cp().remove(vehicle)
            }

            if (var55 && var99 != null && !var99.getContinuityReprojected()) {
               VehicleRenderPartSnapshot.access$getHELD_TURRET_POSES$cp()
                  .put(
                     vehicle,
                     VehicleRenderPartSnapshot.Companion.HeldTurretPose(
                        presentationEpoch, var42, var93, var99.getPresentedTurretYaw(), var99.getPresentedTurretPitch(), var58
                     )
                  )
            }

            if (var54
               && var98 != null
               && !var98.getContinuityReprojected()
               && var98.getPresentedStationYaw() != null
               && var98.getPresentedStationPitch() != null) {
               val var100: java.util.Map = VehicleRenderPartSnapshot.access$getHELD_STATION_POSES$cp()
               val var10007: java.lang.Float = var98.getPresentedStationYaw()
               val var128: Float = var10007
               val var10008: java.lang.Float = var98.getPresentedStationPitch()
               var100.put(vehicle, VehicleRenderPartSnapshot.Companion.HeldStationPose(presentationEpoch, stationSeat, var93, var128, var10008, var58))
            }

            val var101: VehicleRenderPartSnapshot.Companion.HeldTurretPose = VehicleRenderPartSnapshot.access$getHELD_TURRET_POSES$cp().get(vehicle) as VehicleRenderPartSnapshot.Companion.HeldTurretPose
            val var103: VehicleRenderPartSnapshot.Companion.HeldTurretPose
            if (var101 != null) {
               label537: {
                  if (var101.getEpoch() == presentationEpoch && var101.getSeat() == var42 && var101.getWeapon() == var93) {
                     val synchronizedStationPitch: Long = var58 - var101.getCapturedGameTime()
                     if (0L <= synchronizedStationPitch && synchronizedStationPitch < 4L) {
                        var102 = true
                        break label537
                     }
                  }

                  var102 = false
               }

               var103 = if (var102) var101 else null
            } else {
               var103 = null
            }

            val var104: VehicleRenderPartSnapshot.Companion.HeldStationPose = VehicleRenderPartSnapshot.access$getHELD_STATION_POSES$cp().get(vehicle) as VehicleRenderPartSnapshot.Companion.HeldStationPose
            val var106: VehicleRenderPartSnapshot.Companion.HeldStationPose
            if (var104 != null) {
               label527: {
                  if (var104.getEpoch() == presentationEpoch && var104.getSeat() == stationSeat && var104.getWeapon() == var93) {
                     val aimPresentationValid: Long = var58 - var104.getCapturedGameTime()
                     if (0L <= aimPresentationValid && aimPresentationValid < 4L) {
                        var105 = true
                        break label527
                     }
                  }

                  var105 = false
               }

               var106 = if (var105) var104 else null
            } else {
               var106 = null
            }

            var stationPresentationValid: Boolean
            var var60: Float
            var var61: Float
            var var63: Float
            val var59: Float = VehicleRenderPartAngles.INSTANCE.yaw(vehicle.getTurretYRotO(), vehicle.getTurretYRot(), partialTick)
            var60 = VehicleRenderPartAngles.INSTANCE.pitch(vehicle.getTurretXRotO(), vehicle.getTurretXRot(), partialTick)
            var61 = VehicleRenderPartAngles.INSTANCE.yaw(vehicle.getGunYRotO(), vehicle.getGunYRot(), partialTick)
            var63 = VehicleRenderPartAngles.INSTANCE.pitch(vehicle.getGunXRotO(), vehicle.getGunXRot(), partialTick)
            stationPresentationValid = !var45 || var98 != null || var96 != null
            label513:
            if (var55) {
               if (var99 != null) {
                  val stationWorldYaw: java.lang.Float = var99.getPresentedTurretYaw()
                  val stationPitch: Float = stationWorldYaw.floatValue()
                  val var107: java.lang.Float = if (!java.lang.Float.isInfinite(stationPitch) && !java.lang.Float.isNaN(stationPitch))
                     stationWorldYaw
                     else
                     null
                  if (var107 != null) {
                     var109 = var107
                     break label513
                  }
               }

               val var108: java.lang.Float
               if (var103 == null) {
                  var108 = null
               } else {
                  val var68: java.lang.Float = var103.getYaw()
                  val ags30PitchDegrees: Float = var68.floatValue()
                  var108 = if (!java.lang.Float.isInfinite(ags30PitchDegrees) && !java.lang.Float.isNaN(ags30PitchDegrees)) var68 else null
               }

               var109 = var108 ?: 0.0F
            } else {
               var109 = var59
            }

            label492:
            if (var55) {
               if (var99 != null) {
                  val var66: java.lang.Float = var99.getPresentedTurretPitch()
                  val var69: Float = var66.floatValue()
                  val var110: java.lang.Float = if (!java.lang.Float.isInfinite(var69) && !java.lang.Float.isNaN(var69)) var66 else null
                  if (var110 != null) {
                     var112 = var110
                     break label492
                  }
               }

               val var111: java.lang.Float
               if (var103 == null) {
                  var111 = null
               } else {
                  val var72: java.lang.Float = var103.getPitch()
                  val var76: Float = var72.floatValue()
                  var111 = if (!java.lang.Float.isInfinite(var76) && !java.lang.Float.isNaN(var76)) var72 else null
               }

               var112 = var111 ?: 0.0F
            } else {
               var112 = var60
            }

            var turretYawFromRenderedHull: Float
            turretYawFromRenderedHull = if (var55) var109 else Mth.wrapDegrees(renderedHullYawDegrees - vehicle.getBarrelYRot(partialTick))
            label470:
            if (var45) {
               if (var98 != null) {
                  val var113: java.lang.Float = var98.getPresentedStationYaw()
                  if (var113 != null) {
                     var114 = var113
                     break label470
                  }
               }

               var114 = if (var96 != null) var96.getActualYaw() else 0.0F
            } else {
               label465:
               if (var54) {
                  if (var98 != null) {
                     val var115: java.lang.Float = var98.getPresentedStationYaw()
                     if (var115 != null) {
                        val var77: Float = var115.floatValue()
                        val var116: java.lang.Float = if (!java.lang.Float.isInfinite(var77) && !java.lang.Float.isNaN(var77)) var115 else null
                        if (var116 != null) {
                           var114 = var116
                           break label465
                        }
                     }
                  }

                  val var117: java.lang.Float
                  if (var106 == null) {
                     var117 = null
                  } else {
                     val var82: java.lang.Float = var106.getYaw()
                     val var38: Float = var82.floatValue()
                     var117 = if (!java.lang.Float.isInfinite(var38) && !java.lang.Float.isNaN(var38)) var82 else null
                  }

                  var114 = var117 ?: 0.0F
               } else {
                  var114 = var61
               }
            }

            val var120: Float
            if (var45) {
               label441: {
                  if (var98 != null) {
                     val var118: java.lang.Float = var98.getPresentedStationPitch()
                     if (var118 != null) {
                        var119 = var118
                        break label441
                     }
                  }

                  var119 = if (var96 != null) var96.getActualPitch() else 0.0F
               }

               var120 = -var119
            } else if (var54) {
               label620: {
                  if (var98 != null) {
                     val var121: java.lang.Float = var98.getPresentedStationPitch()
                     if (var121 != null) {
                        val var83: Float = var121.floatValue()
                        val var122: java.lang.Float = if (!java.lang.Float.isInfinite(var83) && !java.lang.Float.isNaN(var83)) var121 else null
                        if (var122 != null) {
                           var124 = var122
                           break label620
                        }
                     }
                  }

                  val var123: java.lang.Float
                  if (var106 != null) {
                     val var86: java.lang.Float = var106.getPitch()
                     val var88: Float = var86.floatValue()
                     var123 = if (!java.lang.Float.isInfinite(var88) && !java.lang.Float.isNaN(var88)) var86 else null
                  } else {
                     var123 = null
                  }

                  var124 = var123 ?: 0.0F
               }

               var120 = Mth.clamp(-var124, vehicle.getPassengerWeaponMinPitch(), vehicle.getPassengerWeaponMaxPitch())
            } else {
               var120 = Mth.clamp(-var63, vehicle.getPassengerWeaponMinPitch(), vehicle.getPassengerWeaponMaxPitch())
            }

            var var70: Float
            label415: {
               var70 = if (var45) var114 else (if (var54) Mth.wrapDegrees(var114 - var109) else Mth.wrapDegrees(var114 - var109))
               if (var53 && vehicle.getGunName(var42, var93) == "GrenadeLauncher") {
                  val var126: VehicleAimProfile = vehicle.resolveVehicleAimProfile(var42, var93)
                  if ((if (var126 != null) var126.getChannel() else null) === VehicleAimChannel.TURRET) {
                     val var80: java.lang.Float = if (var99 != null) var99.getPresentedTurretPitch() else (if (var103 != null) var103.getPitch() else null)
                     if (var80 != null) {
                        val var89: Float = var80.floatValue()
                        val var84: java.lang.Float = if (!java.lang.Float.isInfinite(var89) && !java.lang.Float.isNaN(var89)) var80 else null
                        if (var84 != null) {
                           var127 = Mth.clamp(-var84.floatValue(), vehicle.getTurretMinPitch(), vehicle.getTurretMaxPitch())
                           break label415
                        }
                     }

                     var127 = null
                     break label415
                  }
               }

               var127 = null
            }

            if (var53 || var54) {
               var var10002: VehicleAimChannel
               label392: {
                  if (var99 != null) {
                     var10002 = var99.getChannel()
                     if (var10002 != null) {
                        break label392
                     }
                  }

                  var10002 = VehicleAimChannel.TURRET
               }

               this.recordRendererAimTrace(vehicle, var10002, var99, var109, var112, var103 != null, presentationEpoch, partialTick)
               if (var54) {
                  this.recordRendererAimTrace(
                     vehicle, VehicleAimChannel.PASSENGER_WEAPON, var98, var114, var120, var106 != null, presentationEpoch, partialTick
                  )
               }
            }

            return VehicleRenderPartSnapshot(
               vehicle.getYaw(partialTick),
               vehicle.getPitch(partialTick),
               vehicle.getRoll(partialTick),
               var109,
               var112,
               turretYawFromRenderedHull,
               Mth.clamp(-var112, vehicle.getTurretMinPitch(), vehicle.getTurretMaxPitch()),
               var70,
               if (var45)
                  var114
                  else
                  (if (var54) var70 else Mth.wrapDegrees(renderedHullYawDegrees - vehicle.getGunYRot(partialTick) - turretYawFromRenderedHull)),
               var120,
               var120 * (Math.PI / 180.0).toFloat(),
               var127,
               Mth.lerp(partialTick, vehicle.getRecoilShakeO().toFloat(), vehicle.getRecoilShake().toFloat()),
               vehicle.getCannonRecoilTime(),
               vehicle.getCannonRecoilForce(),
               true,
               stationPresentationValid,
               vehicle.isWreck() && vehicle.hasTurret() && vehicle.getSympatheticDetonated()
            )
         }
      }

      public fun capture(vehicle: VehicleEntity, partialTick: Float): VehicleRenderPartSnapshot {
         return this.capture(vehicle, vehicle.getYaw(partialTick), partialTick)
      }

      private fun recordRendererAimTrace(
         vehicle: VehicleEntity,
         channel: VehicleAimChannel,
         frame: VehicleAimPresentationFrame?,
         consumedYaw: Float,
         consumedPitch: Float,
         heldFallback: Boolean,
         epoch: Int,
         partialTick: Float
      ) {
         if (NetworkTelemetry.INSTANCE.isAimPresentationTraceEnabled()) {
            var aim: VehicleAimPresentationSample
            var continuity: Boolean
            var reason: java.lang.String
            var var71: Long
            var var10000: NetworkTelemetry
            var var10001: java.lang.String
            var var10002: Int
            var var10003: Int
            var var10004: Int
            var var10005: Int
            var var10006: Int
            var var10007: Int
            var var10008: Int
            var var10009: Int
            label198: {
               aim = if (frame != null) frame.getAim() else null
               continuity = frame != null && frame.getContinuityReprojected()
               reason = if (frame != null && continuity)
                  "CONTINUITY"
                  else
                  (
                     if (frame == null || (aim == null || !aim.getTailHeld()) && (aim == null || !aim.getContextRebound()))
                        (if (frame != null) "FRAME" else (if (heldFallback) "HELD_RENDER" else "NEUTRAL_RENDER"))
                        else
                        "HELD_FRAME"
                  )
               var10000 = NetworkTelemetry.INSTANCE
               var10001 = "RENDERED"
               var10002 = vehicle.getId()
               var10003 = vehicle.tickCount
               var10004 = java.lang.Float.floatToRawIntBits(RangesKt.coerceIn(partialTick, 0.0F, 1.0F))
               var10005 = channel.ordinal()
               var10006 = if (aim != null) aim.getSeatIndex() else -1
               var10007 = if (aim != null) aim.getSelectedWeaponIndex() else -1
               var10008 = if (aim != null) aim.getUpperSequence() else -1
               var10009 = if (aim != null) aim.getUpperSequence() else -1
               if (aim != null) {
                  val var13: java.lang.Double = aim.getSourceServerTick()
                  val it: Double = var13.doubleValue()
                  val var29: Boolean = !java.lang.Double.isInfinite(it) && !java.lang.Double.isNaN(it)
                  var10001 = "RENDERED"
                  val var10010: java.lang.Double = if (var29) var13 else null
                  if ((if (var29) var13 else null) != null) {
                     var71 = var10010.doubleValue().toLong()
                     break label198
                  }
               }

               var71 = -1L
            }

            var var72: Double
            label187: {
               if (aim != null) {
                  val var57: java.lang.Double = aim.getSourceServerTick()
                  val var58: Double = var57.doubleValue()
                  val var31: Boolean = !java.lang.Double.isInfinite(var58) && !java.lang.Double.isNaN(var58)
                  val var10011: java.lang.Double = if (var31) var57 else null
                  if ((if (var31) var57 else null) != null) {
                     var72 = var10011
                     break label187
                  }
               }

               var72 = -1.0
            }

            var10000.recordAimPresentationTrace(
               AimPresentationTraceSample(
                  var10001,
                  var10002,
                  var10003,
                  var10004,
                  var10005,
                  var10006,
                  var10007,
                  var10008,
                  var10009,
                  var71,
                  var72,
                  epoch,
                  reason,
                  false,
                  frame != null && !continuity && (aim == null || !aim.getTailHeld()) && (aim == null || !aim.getContextRebound()),
                  continuity,
                  aim != null && aim.getTailHeld() || heldFallback,
                  if (aim != null) aim.getAlpha() else 1.0F,
                  !java.lang.Float.isInfinite(consumedYaw)
                     && !java.lang.Float.isNaN(consumedYaw)
                     && !java.lang.Float.isInfinite(consumedPitch)
                     && !java.lang.Float.isNaN(consumedPitch),
                  if (aim != null) aim.getActualYaw() else consumedYaw,
                  if (aim != null) aim.getActualPitch() else consumedPitch,
                  consumedYaw,
                  consumedPitch
               )
            )
         }
      }

      public fun serializer(): KSerializer<VehicleRenderPartSnapshot> {
         return VehicleRenderPartSnapshot.$serializer.INSTANCE as KSerializer<VehicleRenderPartSnapshot>
      }

      private data class HeldStationPose(epoch: Int, seat: Int, weapon: Int, yaw: Float, pitch: Float, capturedGameTime: Long) {
         public final val epoch: Int
         public final val seat: Int
         public final val weapon: Int
         public final val yaw: Float
         public final val pitch: Float
         public final val capturedGameTime: Long

         init {
            this.epoch = epoch
            this.seat = seat
            this.weapon = weapon
            this.yaw = yaw
            this.pitch = pitch
            this.capturedGameTime = capturedGameTime
         }

         public operator fun component1(): Int {
            return this.epoch
         }

         public operator fun component2(): Int {
            return this.seat
         }

         public operator fun component3(): Int {
            return this.weapon
         }

         public operator fun component4(): Float {
            return this.yaw
         }

         public operator fun component5(): Float {
            return this.pitch
         }

         public operator fun component6(): Long {
            return this.capturedGameTime
         }

         public fun copy(
            epoch: Int = this.epoch,
            seat: Int = this.seat,
            weapon: Int = this.weapon,
            yaw: Float = this.yaw,
            pitch: Float = this.pitch,
            capturedGameTime: Long = this.capturedGameTime
         ): com.atsuishio.superbwarfare.client.renderer.vehicle.VehicleRenderPartSnapshot.Companion.HeldStationPose {
            return VehicleRenderPartSnapshot.Companion.HeldStationPose(epoch, seat, weapon, yaw, pitch, capturedGameTime)
         }

         public override fun toString(): String {
            return "HeldStationPose(epoch=${this.epoch}, seat=${this.seat}, weapon=${this.weapon}, yaw=${this.yaw}, pitch=${this.pitch}, capturedGameTime=${this.capturedGameTime})"
         }

         public override fun hashCode(): Int {
            return (
                     (
                              ((Integer.hashCode(this.epoch) * 31 + Integer.hashCode(this.seat)) * 31 + Integer.hashCode(this.weapon)) * 31
                                 + java.lang.Float.hashCode(this.yaw)
                           )
                           * 31
                        + java.lang.Float.hashCode(this.pitch)
                  )
                  * 31
               + java.lang.Long.hashCode(this.capturedGameTime)
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is VehicleRenderPartSnapshot.Companion.HeldStationPose) {
               return false
            } else {
               val var2: VehicleRenderPartSnapshot.Companion.HeldStationPose = other as VehicleRenderPartSnapshot.Companion.HeldStationPose
               if (this.epoch != (other as VehicleRenderPartSnapshot.Companion.HeldStationPose).epoch) {
                  return false
               } else if (this.seat != var2.seat) {
                  return false
               } else if (this.weapon != var2.weapon) {
                  return false
               } else if (java.lang.Float.compare(this.yaw, var2.yaw) != 0) {
                  return false
               } else if (java.lang.Float.compare(this.pitch, var2.pitch) != 0) {
                  return false
               } else {
                  return this.capturedGameTime == var2.capturedGameTime
               }
            }
         }
      }

      private data class HeldTurretPose(epoch: Int, seat: Int, weapon: Int, yaw: Float, pitch: Float, capturedGameTime: Long) {
         public final val epoch: Int
         public final val seat: Int
         public final val weapon: Int
         public final val yaw: Float
         public final val pitch: Float
         public final val capturedGameTime: Long

         init {
            this.epoch = epoch
            this.seat = seat
            this.weapon = weapon
            this.yaw = yaw
            this.pitch = pitch
            this.capturedGameTime = capturedGameTime
         }

         public operator fun component1(): Int {
            return this.epoch
         }

         public operator fun component2(): Int {
            return this.seat
         }

         public operator fun component3(): Int {
            return this.weapon
         }

         public operator fun component4(): Float {
            return this.yaw
         }

         public operator fun component5(): Float {
            return this.pitch
         }

         public operator fun component6(): Long {
            return this.capturedGameTime
         }

         public fun copy(
            epoch: Int = this.epoch,
            seat: Int = this.seat,
            weapon: Int = this.weapon,
            yaw: Float = this.yaw,
            pitch: Float = this.pitch,
            capturedGameTime: Long = this.capturedGameTime
         ): com.atsuishio.superbwarfare.client.renderer.vehicle.VehicleRenderPartSnapshot.Companion.HeldTurretPose {
            return VehicleRenderPartSnapshot.Companion.HeldTurretPose(epoch, seat, weapon, yaw, pitch, capturedGameTime)
         }

         public override fun toString(): String {
            return "HeldTurretPose(epoch=${this.epoch}, seat=${this.seat}, weapon=${this.weapon}, yaw=${this.yaw}, pitch=${this.pitch}, capturedGameTime=${this.capturedGameTime})"
         }

         public override fun hashCode(): Int {
            return (
                     (
                              ((Integer.hashCode(this.epoch) * 31 + Integer.hashCode(this.seat)) * 31 + Integer.hashCode(this.weapon)) * 31
                                 + java.lang.Float.hashCode(this.yaw)
                           )
                           * 31
                        + java.lang.Float.hashCode(this.pitch)
                  )
                  * 31
               + java.lang.Long.hashCode(this.capturedGameTime)
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is VehicleRenderPartSnapshot.Companion.HeldTurretPose) {
               return false
            } else {
               val var2: VehicleRenderPartSnapshot.Companion.HeldTurretPose = other as VehicleRenderPartSnapshot.Companion.HeldTurretPose
               if (this.epoch != (other as VehicleRenderPartSnapshot.Companion.HeldTurretPose).epoch) {
                  return false
               } else if (this.seat != var2.seat) {
                  return false
               } else if (this.weapon != var2.weapon) {
                  return false
               } else if (java.lang.Float.compare(this.yaw, var2.yaw) != 0) {
                  return false
               } else if (java.lang.Float.compare(this.pitch, var2.pitch) != 0) {
                  return false
               } else {
                  return this.capturedGameTime == var2.capturedGameTime
               }
            }
         }
      }
   }
}
