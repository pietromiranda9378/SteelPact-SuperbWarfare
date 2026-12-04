package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent
import com.atsuishio.superbwarfare.config.client.PlaneControlConfig
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.world.phys.Vec2

object FixedWingDynamicCamera {
    private var vehicle: VehicleEntity? = null
    private var cameraType: CameraType? = null
    private var observedPlayer: Any? = null
    private var observedLevel: Any? = null
    private val motion = FixedWingCameraMotion()
    private val returnState = FixedWingCameraReturnState()
    private var observedTick: Long = Long.MIN_VALUE

    @JvmStatic
    fun getStrength(): Double {
        return PlaneControlConfig.DYNAMIC_CAMERA_STRENGTH.get().toDouble().coerceIn(0.0, 1.0)
    }

    @JvmStatic
    fun setStrength(value: Double) {
        if (!value.isFinite()) return
        PlaneControlConfig.DYNAMIC_CAMERA_STRENGTH.set(value.coerceIn(0.0, 1.0))
        PlaneControlConfig.DYNAMIC_CAMERA_STRENGTH.save()
    }

    private fun eligible(candidate: VehicleEntity): Boolean {
        val mc = Minecraft.getInstance()
        val player = mc.player ?: return false
        return player.isAlive &&
            !player.isSpectator &&
            player.vehicle === candidate &&
            candidate.level() === player.level() &&
            candidate.level() === mc.level &&
            candidate.usesPilotIntentSteering() &&
            candidate.getSeatIndex(player) == 0 &&
            !candidate.isRemoved &&
            !candidate.isWreck &&
            mc.screen == null &&
            mc.isWindowActive &&
            mc.mouseHandler.isMouseGrabbed &&
            !VehicleFreeCameraController.hasPresentation(player, candidate)
    }

    fun observe(
        candidate: VehicleEntity,
        frame: Long,
        nanos: Long,
        partialTick: Float,
        target: FixedWingPilotIntent?,
        manual: Boolean
    ) {
        if (!eligible(candidate)) {
            reset()
            return
        }

        val mc = Minecraft.getInstance()
        val type = mc.options.cameraType
        if (vehicle != candidate || cameraType != type || observedPlayer != mc.player || observedLevel != candidate.level()) {
            reset()
            vehicle = candidate
            cameraType = type
            observedPlayer = mc.player
            observedLevel = candidate.level()
        }

        observedTick = candidate.level().gameTime
        if (!partialTick.isFinite()) {
            reset()
        } else if (returnState.isBodyCentered) {
            returnState.observeBodyFrame(frame, nanos)
        } else {
            motion.advance(
                frame,
                nanos,
                target,
                candidate.getResolvedChassisYaw(partialTick).toDouble(),
                candidate.getPitch(partialTick).toDouble(),
                getStrength(),
                manual
            )
        }
    }

    fun offset(candidate: VehicleEntity, partialTick: Float): Vec2 {
        val mc = Minecraft.getInstance()
        if (vehicle != candidate ||
            cameraType != mc.options.cameraType ||
            observedPlayer != mc.player ||
            observedLevel != candidate.level() ||
            !eligible(candidate)
        ) {
            reset()
            return Vec2.ZERO
        }

        if (!partialTick.isFinite() ||
            getStrength() == 0.0 ||
            returnState.isBodyCentered ||
            !isCameraObservationAvailable(observedTick, candidate.level().gameTime)
        ) {
            return Vec2.ZERO
        }

        val (yaw, pitch) = motion.sample()
        return Vec2(yaw.toFloat(), pitch.toFloat())
    }

    fun reset() {
        vehicle = null
        cameraType = null
        observedPlayer = null
        observedLevel = null
        motion.reset()
        observedTick = Long.MIN_VALUE

        val mc = Minecraft.getInstance()
        val seat = mc.player?.takeIf { it.isAlive && !it.isSpectator }
        val activeVehicle = (seat?.vehicle as? VehicleEntity)?.takeIf { !it.isRemoved && !it.isWreck }
        returnState.retainContext(
            seat,
            activeVehicle,
            mc.level,
            if (seat != null && activeVehicle != null) activeVehicle.getSeatIndex(seat) else -1
        )
    }

    @JvmStatic
    fun onFreeCameraReleased(candidate: VehicleEntity) {
        reset()
        if (eligible(candidate)) {
            val player = Minecraft.getInstance().player ?: return
            returnState.hold(player, candidate, candidate.level(), candidate.getSeatIndex(player))
        }
    }

    @JvmStatic
    fun rearmFromMouseGesture(candidate: VehicleEntity, frame: Long, nanos: Long) {
        if (eligible(candidate)) {
            val player = Minecraft.getInstance().player ?: return
            returnState.retainContext(player, candidate, candidate.level(), candidate.getSeatIndex(player))
            if (returnState.rearm(frame, nanos)) {
                motion.reset()
            }
        }
    }

    @JvmStatic
    fun getReturnPhase(): String = returnState.phase

    @JvmStatic
    fun getSuppressedReturnGestures(): Long = returnState.suppressedGestures

    @JvmStatic
    fun getReturnRearms(): Long = returnState.rearms
}

internal fun isCameraObservationAvailable(observedTick: Long, renderTick: Long): Boolean {
    return observedTick != Long.MIN_VALUE && renderTick >= observedTick
}
