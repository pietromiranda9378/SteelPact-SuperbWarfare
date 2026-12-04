package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimController
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationFrame
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationSample
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfile
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimSnapshot
import com.atsuishio.superbwarfare.api.vehicle.pose.StampedFlightPresentation
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentation
import com.atsuishio.superbwarfare.api.vehicle.pose.VehiclePoseSnapshot
import com.atsuishio.superbwarfare.network.NetworkTelemetry
import java.util.Map.Entry
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3

internal class VehicleClientPresentationService(vehicle: VehicleEntity, state: VehicleClientPresentationStateOwner, aimController: VehicleAimController) {
   private final val vehicle: VehicleEntity
   private final val state: VehicleClientPresentationStateOwner
   private final val aimController: VehicleAimController
   private final var chassisCacheStationLocal: Boolean

   init {
      this.vehicle = vehicle
      this.state = state
      this.aimController = aimController
   }

   public fun resolveChassisPresentation(partialTicks: Float): VehicleChassisPresentation {
      val `$this$resolveChassisPresentation_u24lambda_u243`: VehicleEntity = this.vehicle
      var var32: VehicleChassisPresentation
      if (!this.vehicle.level().isClientSide) {
         var var10000: Vec3 = this.state.getVehiclePoseCurrent().getAnchor()
         if (var10000 == null) {
            var10000 = `$this$resolveChassisPresentation_u24lambda_u243`.position()
         }

         val partialBits: VehiclePoseSnapshot = VehiclePoseSnapshot.copy$default(
            this.state.getVehiclePoseCurrent(),
            0,
            0L,
            `$this$resolveChassisPresentation_u24lambda_u243`.getYRot(),
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.0,
            0.0,
            0.0,
            var10000,
            1019,
            null
         )
         var32 = VehicleChassisPresentation(
            partialBits,
            var10000,
            `$this$resolveChassisPresentation_u24lambda_u243`.getYRot(),
            `$this$resolveChassisPresentation_u24lambda_u243`.level().getGameTime(),
            1.0F,
            partialBits.getSequence(),
            partialBits.getSequence(),
            1,
            VehicleChassisPresentation.Mode.AUTHORITATIVE,
            0.0,
            0.0,
            0.0F,
            3584,
            null
         )
      } else {
         val var19: Float = RangesKt.coerceIn(partialTicks, 0.0F, 1.0F)
         val var22: Int = java.lang.Float.floatToRawIntBits(var19)
         val var20: Int = `$this$resolveChassisPresentation_u24lambda_u243`.getPassengerWeaponStationControllerIndex()
         val var21: Boolean = var20 >= 0
            && `$this$resolveChassisPresentation_u24lambda_u243`.isPassengerStationLocalAim(
               var20, `$this$resolveChassisPresentation_u24lambda_u243`.getSelectedWeapon(var20)
            )
         var32 = this.state.getChassisPresentationCache()
         if (var32 != null) {
            if (this.state.getChassisPresentationCacheTick() == `$this$resolveChassisPresentation_u24lambda_u243`.tickCount
               && this.state.getChassisPresentationCachePartialBits() == var22
               && this.chassisCacheStationLocal == var21) {
               return var32
            }
         }

         val legacyAnchor: Vec3 = `$this$resolveChassisPresentation_u24lambda_u243`.getLegacyInterpolatedPosition(var19)
         val legacyYaw: Float = if (`$this$resolveChassisPresentation_u24lambda_u243`.isFixedWingFlightVehicle())
            `$this$resolveChassisPresentation_u24lambda_u243`.getYaw(var19)
            else
            Mth.rotLerp(var19, `$this$resolveChassisPresentation_u24lambda_u243`.yRotO, `$this$resolveChassisPresentation_u24lambda_u243`.getYRot())
         if (`$this$resolveChassisPresentation_u24lambda_u243`.usesStampedFlightPresentation()
            && this.state.getVehicleChassisPresentationTimeline().getDepth() > 0) {
            val var25: VehicleChassisPresentation = this.state.getVehicleChassisPresentationTimeline().resolveRemote(var19)
            var32 = if (var25 != null) StampedFlightPresentation.INSTANCE.sampledTime(var25) else null
         } else if (!`$this$resolveChassisPresentation_u24lambda_u243`.getFlightStrategyOwnsAttitudeThisTick()
            && `$this$resolveChassisPresentation_u24lambda_u243`.resolveVehiclePoseProvider() != null) {
            val var35: PendingVehiclePoseAbsolute = this.state.getVehiclePoseAbsolutePending()
            if (var35 != null && var35.getHardDiscontinuity()) {
               val var36: PendingVehiclePoseAbsolute = this.state.getVehiclePoseAbsolutePending()
               val var26: VehiclePoseSnapshot = VehiclePoseSnapshot.copy$default(
                  this.state.getVehiclePoseCurrent(), 0, 0L, var36.getWireYaw(), 0.0F, 0.0F, 0.0F, 0.0F, 0.0, 0.0, 0.0, var36.getTarget(), 1019, null
               )
               var32 = VehicleChassisPresentation(
                  var26,
                  var36.getTarget(),
                  var36.getWireYaw(),
                  var26.getServerTick(),
                  1.0F,
                  var26.getSequence(),
                  var26.getSequence(),
                  this.state.getVehicleChassisPresentationTimeline().getDepth(),
                  VehicleChassisPresentation.Mode.DISCONTINUITY,
                  0.0,
                  0.0,
                  0.0F,
                  3584,
                  null
               )
            } else {
               var32 = this.state.getVehicleChassisPresentationTimeline().resolveOwned(var19, legacyAnchor, legacyYaw)
            }
         } else {
            val pending: VehiclePoseSnapshot = VehiclePoseSnapshot.IDENTITY
               .withAuthority(this.state.getVehiclePoseCurrent().getSequence(), this.state.getVehiclePoseCurrent().getServerTick(), legacyAnchor, legacyYaw)
            val `$this$resolveChassisPresentation_u24lambda_u243_u24lambda_u242`: VehiclePoseSnapshot = if (!var21
                  && (
                     `$this$resolveChassisPresentation_u24lambda_u243`.getFlightStrategyOwnsAttitudeThisTick()
                        || `$this$resolveChassisPresentation_u24lambda_u243`.isFixedWingFlightVehicle()
                        || `$this$resolveChassisPresentation_u24lambda_u243`.resolveVehicleFlightStrategy() != null
                  ))
               pending
               else
               pending.withBasePose(
                  `$this$resolveChassisPresentation_u24lambda_u243`.getPitch(var19), `$this$resolveChassisPresentation_u24lambda_u243`.getRoll(var19)
               )
            var32 = VehicleChassisPresentation(
               `$this$resolveChassisPresentation_u24lambda_u243_u24lambda_u242`,
               legacyAnchor,
               legacyYaw,
               (double)`$this$resolveChassisPresentation_u24lambda_u243`.level().getGameTime() + var19,
               var19,
               `$this$resolveChassisPresentation_u24lambda_u243_u24lambda_u242`.getSequence(),
               `$this$resolveChassisPresentation_u24lambda_u243_u24lambda_u242`.getSequence(),
               0,
               VehicleChassisPresentation.Mode.LEGACY,
               0.0,
               0.0,
               0.0F,
               3584,
               null
            )
         }

         if (var32 == null) {
            run label68@{
               val var37: Vec3 = this.state.getVehiclePoseCurrent().getAnchor()
               if (var37 != null) {
                  var38 = VehiclePoseSnapshot.copy$default(
                     this.state.getVehiclePoseCurrent(), 0, 0L, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0, 0.0, 0.0, var37, 1023, null
                  )
                  if (var38 != null) {
                     return@label68
                  }
               }

               var38 = VehiclePoseSnapshot.IDENTITY
                  .withAuthority(this.state.getVehiclePoseCurrent().getSequence(), this.state.getVehiclePoseCurrent().getServerTick(), legacyAnchor, legacyYaw)
            }

            var var39: Vec3 = var38.getAnchor()
            if (var39 == null) {
               var39 = legacyAnchor
            }

            var32 = VehicleChassisPresentation(
               var38,
               var39,
               var38.getChassisYawDegrees(),
               var38.getServerTick(),
               1.0F,
               var38.getSequence(),
               var38.getSequence(),
               this.state.getVehicleChassisPresentationTimeline().getDepth(),
               VehicleChassisPresentation.Mode.REMOTE_BASELINE,
               0.0,
               0.0,
               0.0F,
               3584,
               null
            )
         }

         this.state.setChassisPresentationCache(var32)
         this.state.setChassisPresentationCacheTick(`$this$resolveChassisPresentation_u24lambda_u243`.tickCount)
         this.state.setChassisPresentationCachePartialBits(var22)
         this.chassisCacheStationLocal = var21
         var32 = var32
      }

      return var32
   }

   public fun invalidateChassisCache() {
      this.state.setChassisPresentationCache(null)
      this.state.setChassisPresentationCacheTick(Integer.MIN_VALUE)
   }

   public fun resolveAimPresentationFrame(controller: Entity?, partialTicks: Float): VehicleAimPresentationFrame? {
      this.vehicle.refreshClientAimPresentationFromSyncedData$superbwarfare(partialTicks)
      val seatIndex: Int = this.vehicle.getSeatIndex(controller)
      if (seatIndex < 0) {
         return null
      } else {
         var weaponIndex: Int
         var var6: VehicleAimChannel
         run label22@{
            weaponIndex = this.vehicle.getSelectedWeapon(seatIndex)
            val var10000: VehicleAimProfile = this.vehicle.resolveVehicleAimProfile(seatIndex, weaponIndex)
            if (var10000 != null) {
               var6 = var10000.getChannel()
               if (var6 != null) {
                  return@label22
               }
            }

            val var7: VehicleAimSnapshot = this.aimController.snapshot(seatIndex, weaponIndex)
            if (var7 == null) {
               return null
            }

            var6 = var7.getChannel()
         }

         return this.resolveAimPresentationFrame(var6, seatIndex, weaponIndex, partialTicks)
      }
   }

   public fun resolveAimPresentationFrame(channel: VehicleAimChannel, seatIndex: Int, weaponIndex: Int, partialTicks: Float): VehicleAimPresentationFrame? {
      val `$this$resolveAimPresentationFrame_u24lambda_u249`: VehicleEntity = this.vehicle
      this.vehicle.refreshClientAimPresentationFromSyncedData$superbwarfare(partialTicks)
      var var10000: VehicleAimPresentationFrame
      if (`$this$resolveAimPresentationFrame_u24lambda_u249`.level().isClientSide
         && !`$this$resolveAimPresentationFrame_u24lambda_u249`.isWreck()
         && (
            `$this$resolveAimPresentationFrame_u24lambda_u249`.resolveVehicleFlightStrategy() == null
               || `$this$resolveAimPresentationFrame_u24lambda_u249`.usesStampedFlightPresentation()
               || `$this$resolveAimPresentationFrame_u24lambda_u249`.isPassengerStationLocalAim(seatIndex, weaponIndex)
         )
         && seatIndex >= 0
         && weaponIndex >= 0) {
         val partial: Float = RangesKt.coerceIn(partialTicks, 0.0F, 1.0F)
         val partialBits: Int = java.lang.Float.floatToRawIntBits(partial)
         this.aimController
            .rebindCompatibleClientPresentation$superbwarfare(
               channel,
               seatIndex,
               weaponIndex,
               `$this$resolveAimPresentationFrame_u24lambda_u249`.getVehicleAimPresentationMode(seatIndex, weaponIndex),
               VehicleClientPresentationService::resolveAimPresentationFrame$lambda$9$lambda$4
            )
         val liveEpoch: Int = `$this$resolveAimPresentationFrame_u24lambda_u249`.getAimPresentationEpoch()
         if (this.state.getAimPresentationContinuityEpoch() != liveEpoch) {
            this.state.getAimPresentationContinuity().clear()
            this.state.getAimPresentationResolvedSequences().clear()
            this.state.getAimPresentationTraceCacheHits().clear()
            this.state.getAimPresentationAdmissionReasons().clear()
            this.state.setAimPresentationContinuityEpoch(liveEpoch)
         }

         if (this.state.getAimPresentationCacheTick() != `$this$resolveAimPresentationFrame_u24lambda_u249`.tickCount
            || this.state.getAimPresentationCachePartialBits() != partialBits
            || this.state.getAimPresentationCacheEpoch() != liveEpoch) {
            this.state.getAimPresentationCache().clear()
            this.state.getAimPresentationTraceCacheHits().clear()
            this.state.setAimPresentationCacheTick(`$this$resolveAimPresentationFrame_u24lambda_u249`.tickCount)
            this.state.setAimPresentationCachePartialBits(partialBits)
            this.state.setAimPresentationCacheEpoch(liveEpoch)
         }

         val key: AimPresentationCacheKey = AimPresentationCacheKey(channel, seatIndex, weaponIndex)
         if (this.state.getAimPresentationCache().containsKey(key)) {
            if (this.state.getAimPresentationTraceCacheHits().add(key)) {
               `$this$resolveAimPresentationFrame_u24lambda_u249`.recordAimPresentationFrameTrace$superbwarfare(
                  key, this.state.getAimPresentationCache().get(key), partialBits, liveEpoch, true
               )
            }

            var10000 = this.state.getAimPresentationCache().get(key)
         } else {
            val direct: VehicleAimPresentationFrame = `$this$resolveAimPresentationFrame_u24lambda_u249`.buildAimPresentationFrame$superbwarfare(key, partial)
            if (direct != null) {
               if (!direct.getContinuityReprojected() && !direct.getAim().getTailHeld() && !direct.getAim().getContextRebound()) {
                  this.state.getAimPresentationContinuity().put(key, direct)
               }

               var10000 = direct
            } else {
               var10000 = this.state.getAimPresentationContinuity().get(key)
               label98@
               if (var10000 == null) {
                  val var31: java.util.Set = this.state.getAimPresentationContinuity().entrySet()
                  val previous: java.util.Iterator = var31.iterator()

                  while (true) {
                     if (!previous.hasNext()) {
                        var34 = null
                        break
                     }

                     val var15: Any = previous.next()
                     val reboundWeaponName: Entry = var15 as Entry
                     var var32: Any = reboundWeaponName.getKey()
                     val candidateKey: AimPresentationCacheKey = var32 as AimPresentationCacheKey
                     var32 = reboundWeaponName.getValue()
                     if (candidateKey.getChannel() === channel
                        && candidateKey.getSeatIndex() == seatIndex
                        && (var32 as VehicleAimPresentationFrame).getPresentationEpoch() == liveEpoch
                        && `$this$resolveAimPresentationFrame_u24lambda_u249`.sharesClientPhysicalAimSemantics$superbwarfare(
                           seatIndex, candidateKey.getWeaponIndex(), weaponIndex
                        )) {
                        var34 = var15
                        break
                     }
                  }

                  val var20: Entry = var34 as Entry
                  if (var34 as Entry != null) {
                     val var24: VehicleAimPresentationFrame = var20.getValue() as VehicleAimPresentationFrame
                     if (var24 != null) {
                        val var35: java.lang.String = `$this$resolveAimPresentationFrame_u24lambda_u249`.getGunName(seatIndex, weaponIndex)
                        var10000 = if (var35 == null)
                           null
                           else
                           VehicleAimPresentationFrame.copy$default(
                              var24,
                              null,
                              0,
                              null,
                              0,
                              weaponIndex,
                              var35,
                              null,
                              VehicleAimPresentationSample.copy$default(
                                 var24.getAim(), null, 0, weaponIndex, null, 0.0F, 0.0F, 0.0, 0.0, false, false, 0, 0, 0.0F, false, 0.0F, 24571, null
                              ),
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
                           )
                        break@label98
                     }
                  }

                  var10000 = null
               }

               var10000 = if (var10000 != null)
                  `$this$resolveAimPresentationFrame_u24lambda_u249`.reprojectAimPresentationContinuity(var10000, partial)
                  else
                  null
            }

            this.state.getAimPresentationCache().put(key, var10000)
            if (var10000 != null) {
               run label130@{
                  val var37: Int = this.state.getAimPresentationResolvedSequences().get(key)
                  val var26: Int = var10000.getAim().getUpperSequence()
                  if (var37 != null) {
                     if (var37 == var26) {
                        return@label130
                     }
                  }

                  this.state.getAimPresentationResolvedSequences().put(key, var10000.getAim().getUpperSequence())
                  NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "aim.snapshot.resolved", 0, 0, 0, 0, 0L, 62, null)
               }
            }

            `$this$resolveAimPresentationFrame_u24lambda_u249`.recordAimPresentationFrameTrace$superbwarfare(key, var10000, partialBits, liveEpoch, false)
            var10000 = var10000
         }
      } else {
         `$this$resolveAimPresentationFrame_u24lambda_u249`.recordAimPresentationAdmission$superbwarfare(
            AimPresentationCacheKey(channel, seatIndex, weaponIndex), AimPresentationAdmissionReason.REJECT_APPLICABILITY
         )
         var10000 = null
      }

      return var10000
   }

   @JvmStatic
   fun `resolveAimPresentationFrame$lambda$9$lambda$4`(`$this_with`: VehicleEntity, `$seatIndex`: Int, `$weaponIndex`: Int, previousWeaponIndex: Int): Boolean {
      return `$this_with`.sharesClientPhysicalAimSemantics$superbwarfare(`$seatIndex`, previousWeaponIndex, `$weaponIndex`)
   }
}
