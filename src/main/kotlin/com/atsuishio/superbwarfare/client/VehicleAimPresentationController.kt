package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimMath
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimMode
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfile
import com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomController
import com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomView
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.event.ClientEventHandler
import java.util.EnumMap
import java.util.UUID
import java.util.WeakHashMap
import java.util.Map.Entry
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object VehicleAimPresentationController {
   private final val states: WeakHashMap<VehicleEntity, EnumMap<VehicleAimChannel, com.atsuishio.superbwarfare.client.VehicleAimPresentationController.State>> =
      WeakHashMap()
      private const val TICKS_PER_SECOND: Float = 20.0F

   @JvmStatic
   public fun tick(vehicle: VehicleEntity?) {
      INSTANCE.resetInactiveVehicles(vehicle)
      if (vehicle != null) {
         if (vehicle.level().isClientSide) {
            if (vehicle.isWreck()) {
               vehicle.setTurretYRotLock(0.0F)
               INSTANCE.resetVehicle(vehicle)
            } else {
               val player: LocalPlayer = Minecraft.getInstance().player
               if (player != null && player.getVehicle() === vehicle) {
                  val seatIndex: Int = vehicle.getSeatIndex(player as Entity)
                  if (seatIndex < 0) {
                     INSTANCE.resetVehicle(vehicle)
                  } else {
                     val selectedWeaponIndex: Int = vehicle.getPrimaryWeaponIndex(seatIndex)
                     if (vehicle.isPassengerStationLocalAim(seatIndex, selectedWeaponIndex)) {
                        INSTANCE.resetVehicle(vehicle)
                     } else {
                        val `$this$getOrPut$iv`: java.util.Map = states
                        val activeWeapon: Any = states.get(vehicle)
                        var var10000: Any
                        if (activeWeapon == null) {
                           val var16: Any = new EnumMap<>(VehicleAimChannel::class.java)
                           `$this$getOrPut$iv`.put(vehicle, var16)
                           var10000 = (VehicleAimPresentationController)var16
                        } else {
                           var10000 = (VehicleAimPresentationController)activeWeapon
                        }

                        val channelStates: EnumMap = var10000 as EnumMap

                        for (VehicleAimChannel channel : VehicleAimChannel.getEntries()) {
                           val var17: Boolean = var14 === VehicleAimChannel.TURRET
                              && vehicle.isVehicleAimChannelReloadStowed(RangesKt.coerceAtLeast(vehicle.getSelectedWeapon(seatIndex), 0))
                           if (!vehicle.isVehicleAimChannelStowed(var14) && !var17) {
                              var profile: VehicleAimProfile
                              run label80@{
                                 profile = vehicle.getVehicleAimPresentationProfile(player as Entity, var14)
                                 if (profile != null) {
                                    var10000 = profile.getDefaultMode()
                                    if (var10000 != null) {
                                       return@label80
                                    }
                                 }

                                 var10000 = VehicleAimMode.INACTIVE
                              }

                              val ownsChannel: Boolean = profile != null && profile.getChannel() === var14 && INSTANCE.controller(vehicle, var14) === player
                              if (var10000 != VehicleAimMode.PLAYER_LOOK_AIM || !ownsChannel) {
                                 if (ownsChannel) {
                                    if (profile.getSnapToNeutralWhenInactive()) {
                                       INSTANCE.applyInactiveNeutral(vehicle, var14, profile)
                                    }
                                 }

                                 INSTANCE.resetChannel(channelStates, var14)
                              } else {
                                 var10000 = INSTANCE
                                 val var10002: Entity = player as Entity
                                 val var10008: UUID = player.getUUID()
                                 var10000.predict(
                                    vehicle,
                                    var10002,
                                    channelStates,
                                    var14,
                                    profile,
                                    VehicleAimPresentationController.Context(var10008, seatIndex, selectedWeaponIndex)
                                 )
                              }
                           } else {
                              INSTANCE.resetChannel(channelStates, var14)
                           }
                        }

                        if (channelStates.isEmpty()) {
                           states.remove(vehicle)
                        }
                     }
                  }
               } else {
                  INSTANCE.resetVehicle(vehicle)
               }
            }
         }
      }
   }

   @JvmStatic
   public fun localLock(vehicle: VehicleEntity, seatIndex: Int, selectedWeaponIndex: Int): Boolean? {
      val var3: EnumMap = states.get(vehicle)
      if (var3 != null) {
         val var4: java.util.Collection = var3.values()
         if (var4 != null) {
            val var8: java.util.Iterator = var4.iterator()

            var var10000: Any
            while (true) {
               if (!var8.hasNext()) {
                  var10000 = null
                  break
               }

               val `element$iv`: Any = var8.next()
               if ((`element$iv` as VehicleAimPresentationController.State).getContext().getSeatIndex() == seatIndex
                  && (`element$iv` as VehicleAimPresentationController.State).getContext().getSelectedWeaponIndex() == selectedWeaponIndex) {
                  var10000 = `element$iv`
                  break
               }
            }

            val var5: VehicleAimPresentationController.State = var10000 as VehicleAimPresentationController.State
            if (var10000 as VehicleAimPresentationController.State != null) {
               return var5.getLocked()
            }
         }
      }

      return null
   }

   @JvmStatic
   public fun isPredicting(vehicle: VehicleEntity, channel: VehicleAimChannel): Boolean {
      val var10000: EnumMap = states.get(vehicle)
      return var10000 != null && var10000.containsKey(channel)
   }

   private fun predict(
      vehicle: VehicleEntity,
      controller: Entity,
      channelStates: EnumMap<VehicleAimChannel, com.atsuishio.superbwarfare.client.VehicleAimPresentationController.State>,
      channel: VehicleAimChannel,
      profile: VehicleAimProfile,
      context: com.atsuishio.superbwarfare.client.VehicleAimPresentationController.Context
   ) {
      var state: VehicleAimPresentationController.State = channelStates.get(channel) as VehicleAimPresentationController.State
      if (state == null || !(state.getContext() == context)) {
         state = VehicleAimPresentationController.State(context, this.actualYaw(vehicle, channel), this.actualPitch(vehicle, channel), false)
         channelStates.put(channel, state)
      }

      var groundTurret: Boolean
      var var34: Vec3
      run label92@{
         this.setPresentation(vehicle, channel, state.getYaw(), state.getPitch(), state.getYaw(), state.getPitch(), profile)
         groundTurret = channel === VehicleAimChannel.TURRET && vehicle.resolveVehicleFlightStrategy() == null
         val var10000: Player = controller as? Player
         if ((controller as? Player) != null) {
            val var32: Player = if (groundTurret) var10000 else null
            if ((if (groundTurret) var10000 else null) != null) {
               val var33: VehicleGunnerSightClient.Sight = VehicleGunnerSightClient.INSTANCE.tickSight(vehicle, var32)
               var34 = if (var33 != null)
                  VehicleGunnerSightClient.INSTANCE.desiredBore(vehicle, var32, vehicle.getShootPos(var32 as Entity, 1.0F), var33)
                  else
                  null
               if (var34 != null) {
                  return@label92
               }
            }
         }

         var34 = controller.getViewVector(1.0F)
      }

      switch (VehicleAimPresentationController.WhenMappings.$EnumSwitchMapping$0[channel.ordinal()]) {
         case 1:
            var34 = vehicle.getBarrelVector(1.0F)
            break
         case 2:
            var34 = vehicle.getPassengerWeaponStationVector(1.0F)
            break
         default:
            throw NoWhenBranchMatchedException()
      }

      val yawDelta: Float = Mth.wrapDegrees.toFloat()(-VehicleVecUtils.getYRotFromVector(var34) + VehicleVecUtils.getYRotFromVector(var34))
      val var26: Float = Mth.wrapDegrees.toFloat()(-VehicleVecUtils.getXRotFromVector(var34) + VehicleVecUtils.getXRotFromVector(var34))
      val gain: Float = if (groundTurret) this.closeAimGain(var34, var34) else 1.0F
      val var28: Float = vehicle.resolveVehicleAimYawRateDegreesPerSecond(channel, profile.getYawRateDegreesPerSecond()) * gain / 20.0F
      val var29: Float = vehicle.resolveVehicleAimPitchRateDegreesPerSecond(channel, profile.getPitchRateDegreesPerSecond()) * gain / 20.0F
      val var30: Boolean = groundTurret
         && var28 > 0.0F
         && var29 > 0.0F
         && VehicleAimMath.INSTANCE.shouldSnap(yawDelta, var26, this.opticalZoom(vehicle, controller))
      val var31: Float = if (var30) yawDelta else Mth.clamp(yawDelta, -var28, var28)
      val appliedPitch: Float = if (var30) var26 else Mth.clamp(var26, -var29, var29)
      val yawChange: Float = if (var30)
         -var31
         else
         VehicleAimMath.INSTANCE.softenDeltaNearRange(state.getYaw(), -var31, profile.getMinYaw(), profile.getMaxYaw(), profile.getSoftYawLimitDegrees())
      val pitchChange: Float = if (var30)
         appliedPitch
         else
         VehicleAimMath.INSTANCE
            .softenDeltaNearRange(state.getPitch(), appliedPitch, profile.getMinPitch(), profile.getMaxPitch(), profile.getSoftPitchLimitDegrees())
      val nextYaw: Float = VehicleAimMath.INSTANCE.applyYawRange(state.getYaw() + yawChange, profile.getMinYaw(), profile.getMaxYaw())
      val nextPitch: Float = Mth.clamp(state.getPitch() + pitchChange, profile.getMinPitch(), profile.getMaxPitch())
      val locked: Boolean = Math.abs(
               yawDelta
                  - (
                     if (VehicleAimMath.INSTANCE.isFullYawRange(profile.getMinYaw(), profile.getMaxYaw()))
                        Mth.wrapDegrees(state.getYaw() - nextYaw)
                        else
                        state.getYaw() - nextYaw
                  )
            )
            <= profile.getLockToleranceDegrees()
         && Math.abs(var26 - (nextPitch - state.getPitch())) <= profile.getLockToleranceDegrees()
      this.setPresentation(vehicle, channel, state.getYaw(), state.getPitch(), nextYaw, nextPitch, profile)
      state.setYaw(nextYaw)
      state.setPitch(nextPitch)
      state.setLocked(locked)
   }

   private fun closeAimGain(current: Vec3, desired: Vec3): Float {
      val lengths: Double = current.lengthSqr() * desired.lengthSqr()
      return if (!java.lang.Double.isInfinite(lengths) && !java.lang.Double.isNaN(lengths) && !(lengths <= 1.0E-24))
         VehicleAimMath.INSTANCE.closeAimMultiplier(Math.toDegrees(Math.acos(RangesKt.coerceIn(current.dot(desired) / Math.sqrt(lengths), -1.0, 1.0))))
         else
         1.0F
   }

   private fun opticalZoom(vehicle: VehicleEntity, controller: Entity): Float {
      val var10000: Player = controller as? Player
      if ((controller as? Player) == null) {
         return 1.0F
      } else if (!ClientEventHandler.zoomVehicle) {
         return 1.0F
      } else {
         val var4: VehicleOpticalZoomView = VehicleOpticalZoomController.activeView(var10000)
         return if (var4 != null) var4.getMagnification().toFloat() else vehicle.getDefaultZoom(var10000 as Entity).toFloat()
      }
   }

   private fun actualYaw(vehicle: VehicleEntity, channel: VehicleAimChannel): Float {
      var var10000: Float
      switch (VehicleAimPresentationController.WhenMappings.$EnumSwitchMapping$0[channel.ordinal()]) {
         case 1:
            var10000 = vehicle.getTurretYRot()
            break
         case 2:
            var10000 = vehicle.getGunYRot()
            break
         default:
            throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   private fun actualPitch(vehicle: VehicleEntity, channel: VehicleAimChannel): Float {
      var var10000: Float
      switch (VehicleAimPresentationController.WhenMappings.$EnumSwitchMapping$0[channel.ordinal()]) {
         case 1:
            var10000 = vehicle.getTurretXRot()
            break
         case 2:
            var10000 = vehicle.getGunXRot()
            break
         default:
            throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   private fun applyInactiveNeutral(vehicle: VehicleEntity, channel: VehicleAimChannel, profile: VehicleAimProfile) {
      val neutralYaw: Float = VehicleAimMath.INSTANCE.applyYawRange(profile.getNeutralYaw(), profile.getMinYaw(), profile.getMaxYaw())
      val neutralPitch: Float = Mth.clamp(profile.getNeutralPitch(), profile.getMinPitch(), profile.getMaxPitch())
      this.setPresentation(vehicle, channel, neutralYaw, neutralPitch, neutralYaw, neutralPitch, profile)
   }

   private fun resetVehicle(vehicle: VehicleEntity) {
      states.remove(vehicle)
   }

   private fun resetInactiveVehicles(activeVehicle: VehicleEntity?) {
      val iterator: java.util.Iterator = states.entrySet().iterator()

      while (iterator.hasNext()) {
         val var10000: Any = iterator.next()
         if ((var10000 as Entry).getKey() as VehicleEntity != activeVehicle) {
            iterator.remove()
         }
      }
   }

   private fun resetChannel(
      channelStates: EnumMap<VehicleAimChannel, com.atsuishio.superbwarfare.client.VehicleAimPresentationController.State>,
      channel: VehicleAimChannel
   ) {
      channelStates.remove(channel)
   }

   private fun setPresentation(
      vehicle: VehicleEntity,
      channel: VehicleAimChannel,
      previousYaw: Float,
      previousPitch: Float,
      nextYaw: Float,
      nextPitch: Float,
      profile: VehicleAimProfile
   ) {
      val interpolationYaw: Float = VehicleAimMath.INSTANCE.previousYawForInterpolation(previousYaw, nextYaw, profile.getMinYaw(), profile.getMaxYaw())
      switch (VehicleAimPresentationController.WhenMappings.$EnumSwitchMapping$0[channel.ordinal()]) {
         case 1:
            vehicle.setTurretYRotO(interpolationYaw)
            vehicle.setTurretXRotO(previousPitch)
            vehicle.setTurretYRot(nextYaw)
            vehicle.setTurretXRot(nextPitch)
            vehicle.setTurretYRotLock(Mth.wrapDegrees(nextYaw - interpolationYaw))
            break
         case 2:
            vehicle.setGunYRotO(interpolationYaw)
            vehicle.setGunXRotO(previousPitch)
            vehicle.setGunYRot(nextYaw)
            vehicle.setGunXRot(nextPitch)
            break
         default:
            throw NoWhenBranchMatchedException()
      }
   }

   private fun controller(vehicle: VehicleEntity, channel: VehicleAimChannel): Entity? {
      var var10000: Entity
      switch (VehicleAimPresentationController.WhenMappings.$EnumSwitchMapping$0[channel.ordinal()]) {
         case 1:
            var10000 = vehicle.getNthEntity(vehicle.getTurretControllerIndex())
            break
         case 2:
            var10000 = vehicle.getNthEntity(vehicle.getPassengerWeaponStationControllerIndex())
            break
         default:
            throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   private data class Context(controllerId: UUID, seatIndex: Int, selectedWeaponIndex: Int) {
      public final val controllerId: UUID
      public final val seatIndex: Int
      public final val selectedWeaponIndex: Int

      init {
         this.controllerId = controllerId
         this.seatIndex = seatIndex
         this.selectedWeaponIndex = selectedWeaponIndex
      }

      public operator fun component1(): UUID {
         return this.controllerId
      }

      public operator fun component2(): Int {
         return this.seatIndex
      }

      public operator fun component3(): Int {
         return this.selectedWeaponIndex
      }

      public fun copy(controllerId: UUID = this.controllerId, seatIndex: Int = this.seatIndex, selectedWeaponIndex: Int = this.selectedWeaponIndex): com.atsuishio.superbwarfare.client.VehicleAimPresentationController.Context {
         return VehicleAimPresentationController.Context(controllerId, seatIndex, selectedWeaponIndex)
      }

      public override fun toString(): String {
         return "Context(controllerId=${this.controllerId}, seatIndex=${this.seatIndex}, selectedWeaponIndex=${this.selectedWeaponIndex})"
      }

      public override fun hashCode(): Int {
         return (this.controllerId.hashCode() * 31 + Integer.hashCode(this.seatIndex)) * 31 + Integer.hashCode(this.selectedWeaponIndex)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleAimPresentationController.Context) {
            return false
         } else {
            val var2: VehicleAimPresentationController.Context = other as VehicleAimPresentationController.Context
            if (!(this.controllerId == (other as VehicleAimPresentationController.Context).controllerId)) {
               return false
            } else if (this.seatIndex != var2.seatIndex) {
               return false
            } else {
               return this.selectedWeaponIndex == var2.selectedWeaponIndex
            }
         }
      }
   }

   private data class State(context: com.atsuishio.superbwarfare.client.VehicleAimPresentationController.Context, yaw: Float, pitch: Float, locked: Boolean) {
      public final val context: com.atsuishio.superbwarfare.client.VehicleAimPresentationController.Context

      public final var yaw: Float
         internal set

      public final var pitch: Float
         internal set

      public final var locked: Boolean
         internal set

      init {
         this.context = context
         this.yaw = yaw
         this.pitch = pitch
         this.locked = locked
      }

      public operator fun component1(): com.atsuishio.superbwarfare.client.VehicleAimPresentationController.Context {
         return this.context
      }

      public operator fun component2(): Float {
         return this.yaw
      }

      public operator fun component3(): Float {
         return this.pitch
      }

      public operator fun component4(): Boolean {
         return this.locked
      }

      public fun copy(
         context: com.atsuishio.superbwarfare.client.VehicleAimPresentationController.Context = this.context,
         yaw: Float = this.yaw,
         pitch: Float = this.pitch,
         locked: Boolean = this.locked
      ): com.atsuishio.superbwarfare.client.VehicleAimPresentationController.State {
         return VehicleAimPresentationController.State(context, yaw, pitch, locked)
      }

      public override fun toString(): String {
         return "State(context=${this.context}, yaw=${this.yaw}, pitch=${this.pitch}, locked=${this.locked})"
      }

      public override fun hashCode(): Int {
         return ((this.context.hashCode() * 31 + java.lang.Float.hashCode(this.yaw)) * 31 + java.lang.Float.hashCode(this.pitch)) * 31
            + java.lang.Boolean.hashCode(this.locked)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleAimPresentationController.State) {
            return false
         } else {
            val var2: VehicleAimPresentationController.State = other as VehicleAimPresentationController.State
            if (!(this.context == (other as VehicleAimPresentationController.State).context)) {
               return false
            } else if (java.lang.Float.compare(this.yaw, var2.yaw) != 0) {
               return false
            } else if (java.lang.Float.compare(this.pitch, var2.pitch) != 0) {
               return false
            } else {
               return this.locked == var2.locked
            }
         }
      }
   }
}
