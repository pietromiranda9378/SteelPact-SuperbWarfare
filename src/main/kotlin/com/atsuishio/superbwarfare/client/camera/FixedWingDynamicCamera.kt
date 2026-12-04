package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent
import com.atsuishio.superbwarfare.config.client.PlaneControlConfig
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec2

public object FixedWingDynamicCamera {
   private final var vehicle: VehicleEntity?
   private final var cameraType: CameraType?
   private final var observedPlayer: Any?
   private final var observedLevel: Any?
   private final val motion: FixedWingCameraMotion = FixedWingCameraMotion()
   private final val returnState: FixedWingCameraReturnState = FixedWingCameraReturnState()
   private final var observedTick: Long = java.lang.Long.MIN_VALUE

   @JvmStatic
   public fun getStrength(): Double {
      val var10000: Any = PlaneControlConfig.DYNAMIC_CAMERA_STRENGTH.get()
      return RangesKt.coerceIn((var10000 as java.lang.Number).doubleValue(), 0.0, 1.0)
   }

   @JvmStatic
   public fun setStrength(value: Double) {
      if (!java.lang.Double.isInfinite(value) && !java.lang.Double.isNaN(value)) {
         PlaneControlConfig.DYNAMIC_CAMERA_STRENGTH.set(RangesKt.coerceIn(value, 0.0, 1.0))
         PlaneControlConfig.DYNAMIC_CAMERA_STRENGTH.save()
      }
   }

   private fun eligible(candidate: VehicleEntity): Boolean {
      val mc: Minecraft = Minecraft.getInstance()
      if (mc.player == null) {
         return false
      } else {
         val player: LocalPlayer = mc.player
         return mc.player.isAlive()
            && !player.isSpectator()
            && player.getVehicle() === candidate
            && candidate.level() === player.level()
            && candidate.level() === mc.level
            && candidate.usesPilotIntentSteering()
            && candidate.getSeatIndex(player as Entity) == 0
            && !candidate.isRemoved()
            && !candidate.isWreck()
            && mc.screen == null
            && mc.isWindowActive()
            && mc.mouseHandler.isMouseGrabbed()
            && !VehicleFreeCameraController.hasPresentation(player as Player, candidate)
      }
   }

   public fun observe(candidate: VehicleEntity, frame: Long, nanos: Long, partialTick: Float, target: FixedWingPilotIntent?, manual: Boolean) {
      if (!this.eligible(candidate)) {
         this.reset()
      } else {
         val mc: Minecraft = Minecraft.getInstance()
         val type: CameraType = mc.options.getCameraType()
         if (vehicle != candidate || cameraType != type || observedPlayer != mc.player || observedLevel != candidate.level()) {
            this.reset()
            vehicle = candidate
            cameraType = type
            observedPlayer = mc.player
            observedLevel = candidate.level()
         }

         observedTick = candidate.level().getGameTime()
         if (java.lang.Float.isInfinite(partialTick) || java.lang.Float.isNaN(partialTick)) {
            this.reset()
         } else if (returnState.isBodyCentered()) {
            returnState.observeBodyFrame(frame, nanos)
         } else {
            motion.advance(
               frame, nanos, target, candidate.getResolvedChassisYaw(partialTick).toDouble(), candidate.getPitch(partialTick).toDouble(), getStrength(), manual
            )
         }
      }
   }

   public fun offset(candidate: VehicleEntity, partialTick: Float): Vec2 {
      val mc: Minecraft = Minecraft.getInstance()
      if (vehicle != candidate
         || cameraType != mc.options.getCameraType()
         || observedPlayer != mc.player
         || observedLevel != candidate.level()
         || !this.eligible(candidate)) {
         this.reset()
         val var9: Vec2 = Vec2.ZERO
         return var9
      } else if (!java.lang.Float.isInfinite(partialTick)
         && !java.lang.Float.isNaN(partialTick)
         && getStrength() != 0.0
         && !returnState.isBodyCentered()
         && FixedWingDynamicCameraKt.isCameraObservationAvailable(observedTick, candidate.level().getGameTime())) {
         val var4: Pair = motion.sample()
         return Vec2((float)(var4.component1() as java.lang.Number).doubleValue(), (float)(var4.component2() as java.lang.Number).doubleValue())
      } else {
         val var10000: Vec2 = Vec2.ZERO
         return var10000
      }
   }

   public fun reset() {
      vehicle = null
      cameraType = null
      observedPlayer = null
      observedLevel = null
      motion.reset()
      observedTick = java.lang.Long.MIN_VALUE
      val mc: Minecraft = Minecraft.getInstance()
      val var10000: LocalPlayer
      if (mc.player != null) {
         val seat: LocalPlayer = mc.player
         var10000 = if (mc.player.isAlive() && !seat.isSpectator()) seat else null
      } else {
         var10000 = null
      }

      val it: Entity = if (var10000 != null) var10000.getVehicle() else null
      val var10: VehicleEntity = it as? VehicleEntity
      val var11: VehicleEntity = if ((it as? VehicleEntity) != null)
         (if (!(it as? VehicleEntity).isRemoved() && !(it as? VehicleEntity).isWreck()) (it as? VehicleEntity) else null)
         else
         null
      returnState.retainContext(var10000, var11, mc.level, if (var10000 != null && var11 != null) var11.getSeatIndex(var10000 as Entity) else -1)
   }

   @JvmStatic
   public fun onFreeCameraReleased(candidate: VehicleEntity) {
      INSTANCE.reset()
      if (INSTANCE.eligible(candidate)) {
         val var10000: LocalPlayer = Minecraft.getInstance().player
         if (var10000 != null) {
            val var2: FixedWingCameraReturnState = returnState
            val var10003: Level = candidate.level()
            var2.hold(var10000, candidate, var10003, candidate.getSeatIndex(var10000 as Entity))
         }
      }
   }

   @JvmStatic
   public fun rearmFromMouseGesture(candidate: VehicleEntity, frame: Long, nanos: Long) {
      if (INSTANCE.eligible(candidate)) {
         val var10000: LocalPlayer = Minecraft.getInstance().player
         if (var10000 != null) {
            returnState.retainContext(var10000, candidate, candidate.level(), candidate.getSeatIndex(var10000 as Entity))
            if (returnState.rearm(frame, nanos)) {
               motion.reset()
            }
         }
      }
   }

   @JvmStatic
   public fun getReturnPhase(): String {
      return returnState.getPhase()
   }

   @JvmStatic
   public fun getSuppressedReturnGestures(): Long {
      return returnState.getSuppressedGestures()
   }

   @JvmStatic
   public fun getReturnRearms(): Long {
      return returnState.getRearms()
   }
}
