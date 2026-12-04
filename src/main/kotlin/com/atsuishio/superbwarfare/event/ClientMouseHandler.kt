package com.atsuishio.superbwarfare.event

import com.atsuishio.superbwarfare.client.MouseMovementHandler
import com.atsuishio.superbwarfare.client.VehicleAimPresentationController
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.client.aircraft.AircraftTvClient
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController
import com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomController
import com.atsuishio.superbwarfare.client.flightdisplay.AircraftSensorRenderPass
import com.atsuishio.superbwarfare.client.input.AircraftMouseFilter
import com.atsuishio.superbwarfare.client.input.FixedWingMouseAimInput
import com.atsuishio.superbwarfare.config.client.ControlConfig
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.network.message.send.MouseMoveMessage
import com.atsuishio.superbwarfare.tools.*
import com.atsuishio.superbwarfare.tools.MinecraftUtil.*
import net.minecraft.client.CameraType
import net.minecraft.util.Mth
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec2
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.ViewportEvent
import net.minecraftforge.event.TickEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import kotlin.math.abs
import kotlin.math.sqrt

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.FORGE, value = [Dist.CLIENT])
object ClientMouseHandler {
    private var legacyPodOwner: VehicleEntity? = null
    private var sightMouse: Boolean = false

    @JvmField
    var posO: Vec2 = Vec2(0f, 0f)

    @JvmField
    var posN: Vec2 = Vec2(0f, 0f)

    @JvmField
    var lerpSpeedX: Double = 0.0

    @JvmField
    var lerpSpeedY: Double = 0.0

    @JvmField
    var speedX: Double = 0.0

    @JvmField
    var speedY: Double = 0.0

    @JvmField
    var freeCameraPitch: Double = 0.0

    @JvmField
    var freeCameraYaw: Double = 0.0

    @JvmField
    var custom3pDistance: Double = 0.0

    @JvmField
    var custom3pDistanceLerp: Double = 0.0

    @JvmField
    var mouseXMoveTick: Double = 0.0

    @JvmField
    var mouseYMoveTick: Double = 0.0

    @SubscribeEvent
    fun handleClientTick(event: TickEvent.ClientTickEvent) {
        if (event.phase == TickEvent.Phase.START) return

        VehicleFreeCameraController.tick(localPlayer)
        VehicleOpticalZoomController.tick(localPlayer)
        if (VehicleFreeCameraController.consumeMouseReset()) {
            resetMouseSampling()
        }

        val player = localPlayer
        if (player == null) {
            legacyPodOwner = null
            resetMouseSampling()
            FixedWingMouseAimInput.clear()
            VehicleAimPresentationController.tick(null)
            return
        }

        val vehicle = player.vehicle
        VehicleAimPresentationController.tick(vehicle as? VehicleEntity)

        posO = posN
        posN = MouseMovementHandler.getMousePos()
        val speed = 256f
        val moveSpeedX = Mth.clamp(posN.x - posO.x, -speed, speed)
        val moveSpeedY = Mth.clamp(posN.y - posO.y, -speed, speed)

        val podAircraft = vehicle as? VehicleEntity
        if (podAircraft != null && AircraftTvClient.activeFor(podAircraft)) {
            legacyPodOwner = podAircraft
            val active = !notInGame && mc.isWindowActive && mc.mouseHandler.isMouseGrabbed && !mc.isPaused
            val sensitivity = podAircraft.mouseSensitivity
            val invertSign = if (mc.options.invertYMouse().get()) -1 else 1
            speedX = if (active) sensitivity * moveSpeedX else 0.0
            speedY = if (active) invertSign * sensitivity * moveSpeedY else 0.0
            lerpSpeedX = Mth.lerp(0.3, lerpSpeedX, speedX)
            lerpSpeedY = Mth.lerp(0.3, lerpSpeedY, speedY)
            mouseXMoveTick = 0.0
            mouseYMoveTick = 0.0
            sendPacketToServer(MouseMoveMessage(0.0, 0.0))
            return
        }

        if (AircraftArmamentClient.isSightActive(podAircraft)) {
            sightMouse = true
            speedX = 0.0
            speedY = 0.0
            lerpSpeedX = 0.0
            lerpSpeedY = 0.0
            mouseXMoveTick = 0.0
            mouseYMoveTick = 0.0
            sendPacketToServer(MouseMoveMessage(0.0, 0.0))
            return
        }

        if (sightMouse) {
            sightMouse = false
            resetMouseSampling()
        }

        val sensorView = AircraftArmamentClient.sensorView(podAircraft)
        if (legacyPodOwner != null && (legacyPodOwner !== podAircraft || !sensorView)) {
            legacyPodOwner = null
            resetMouseSampling()
            sendPacketToServer(MouseMoveMessage(0.0, 0.0))
            return
        }

        if (sensorView && podAircraft != null && !podAircraft.isFixedWingFlightVehicle()) {
            legacyPodOwner = podAircraft
            val axes = AircraftArmamentClient.legacyPodAxes(podAircraft)
            speedX = 0.0
            speedY = 0.0
            lerpSpeedX = 0.0
            lerpSpeedY = 0.0
            mouseXMoveTick = 0.0
            mouseYMoveTick = 0.0
            sendPacketToServer(MouseMoveMessage(axes.x.toDouble(), axes.y.toDouble()))
            return
        }

        if (podAircraft != null && VehicleFreeCameraController.isActive(player)) {
            if (podAircraft.usesPilotIntentSteering()) {
                FixedWingMouseAimInput.clear(player)
            }
            val isPilot = player == podAircraft.firstPassenger &&
                (podAircraft.vehicleType == VehicleType.AIRPLANE || podAircraft.vehicleType == VehicleType.HELICOPTER)
            val ySign = if (isPilot && ControlConfig.INVERT_AIRCRAFT_CONTROL.get()) -1 else 1
            val sensitivity = podAircraft.mouseSensitivity
            speedX = sensitivity * moveSpeedX * (if (ClientEventHandler.zoomVehicle) 0.3 else 1.0)
            speedY = ySign * sensitivity * moveSpeedY * (if (ClientEventHandler.zoomVehicle) 0.4 else 1.0)
            lerpSpeedX = Mth.lerp(0.3, lerpSpeedX, speedX)
            lerpSpeedY = Mth.lerp(0.3, lerpSpeedY, speedY)
            if (isPilot && !podAircraft.isFixedWingFlightVehicle()) {
                sendPacketToServer(MouseMoveMessage(0.0, 0.0))
            }
            return
        }

        val stack = player.mainHandItem
        if (stack.`is`(ModItems.MONITOR.get()) && stack.getOrCreateTag().getBoolean("Using") &&
            stack.getOrCreateTag().getBoolean("Linked")
        ) {
            val drone = EntityFindUtil.findDrone(player.level(), stack.getOrCreateTag().getString("LinkedDrone"))
            if (drone != null) {
                FixedWingMouseAimInput.clear(player)
                speedX = (drone.mouseSensitivity / ClientEventHandler.droneFovLerp) * moveSpeedX
                speedY = (drone.mouseSensitivity / ClientEventHandler.droneFovLerp) * moveSpeedY

                lerpSpeedX = Mth.lerp(0.3, lerpSpeedX, speedX)
                lerpSpeedY = Mth.lerp(0.3, lerpSpeedY, speedY)

                if (notInGame) {
                    sendPacketToServer(MouseMoveMessage(0.0, 0.0))
                } else {
                    sendPacketToServer(MouseMoveMessage(lerpSpeedX, lerpSpeedY))
                }
                return
            }
        }

        if (vehicle is VehicleEntity && vehicle.usesPilotIntentSteering() && vehicle.getSeatIndex(player) == 0) {
            FixedWingMouseAimInput.tick(player, vehicle)
            speedX = 0.0
            speedY = 0.0
            lerpSpeedX = 0.0
            lerpSpeedY = 0.0
            mouseXMoveTick = 0.0
            mouseYMoveTick = 0.0
            return
        }

        FixedWingMouseAimInput.clear()

        if (vehicle is VehicleEntity && player == vehicle.firstPassenger
            && (vehicle.vehicleType == VehicleType.AIRPLANE || vehicle.vehicleType == VehicleType.HELICOPTER)
        ) {
            var y = 1
            if (!vehicle.isFixedWingFlightVehicle() && ControlConfig.INVERT_AIRCRAFT_CONTROL.get()) {
                y = -1
            }

            val sensitivity = vehicle.mouseSensitivity

            speedX = sensitivity * moveSpeedX * (if (ClientEventHandler.zoomVehicle) 0.3 else 1.0)
            speedY = y * sensitivity * moveSpeedY * (if (ClientEventHandler.zoomVehicle) 0.4 else 1.0)

            mouseXMoveTick = Mth.lerp(0.1, mouseXMoveTick, speedX)
            mouseYMoveTick = Mth.lerp(0.1, mouseYMoveTick, speedY)

            if (vehicle.vehicleType == VehicleType.AIRPLANE) {
                lerpSpeedX = AircraftMouseFilter.advance(lerpSpeedX, speedX, mouseXMoveTick, 0.006, 0.12)
                lerpSpeedY = AircraftMouseFilter.advance(lerpSpeedY, speedY, mouseYMoveTick, 0.005, 0.12)
            } else {
                lerpSpeedX = AircraftMouseFilter.advance(lerpSpeedX, speedX * 0.5, mouseXMoveTick, 0.0045, 0.1)
                lerpSpeedY = AircraftMouseFilter.advance(lerpSpeedY, speedY * 0.5, mouseYMoveTick, 0.0035, 0.1)
            }

            var i = 0.0
            if (vehicle.roll < 0) {
                i = 1.0
            } else if (vehicle.roll > 0) {
                i = -1.0
            }

            if (Mth.abs(vehicle.roll) > 90) {
                i *= (1 - (Mth.abs(vehicle.roll) - 90) / 90)
            }

            if (notInGame) {
                sendPacketToServer(MouseMoveMessage(0.0, 0.0))
            } else {
                if (!ClientEventHandler.isFreeCam(player)) {
                    if (mc.options.cameraType == CameraType.FIRST_PERSON) {
                        if (vehicle.computed().engineType != EngineType.TOM6) {
                            sendPacketToServer(
                                MouseMoveMessage(
                                    (1 - abs(vehicle.roll) / 90) * lerpSpeedX + (abs(vehicle.roll) / 90) * lerpSpeedY * i,
                                    (1 - abs(vehicle.roll) / 90) * lerpSpeedY + (abs(vehicle.roll) / 90) * lerpSpeedX * if (vehicle.roll < 0) -1.0 else 1.0
                                )
                            )
                        }
                    } else {
                        sendPacketToServer(MouseMoveMessage(lerpSpeedX, lerpSpeedY))
                    }
                } else {
                    sendPacketToServer(MouseMoveMessage(0.0, 0.0))
                }
            }
        }
    }

    @Suppress("unused")
    @SubscribeEvent
    fun handleClientTick(event: ViewportEvent.ComputeCameraAngles) {
        if (AircraftSensorRenderPass.active()) return
        val player = localPlayer ?: return

        if (notInGame) {
            freeCameraYaw = 0.0
            freeCameraPitch = 0.0
            return
        }

        val times = mc.deltaFrameTime

        if (AircraftTvClient.active()) {
            if (!notInGame && mc.isWindowActive && mc.mouseHandler.isMouseGrabbed && !mc.isPaused) {
                AircraftTvClient.applyMouseDelta(0.2 * times * lerpSpeedX, 0.15 * times * lerpSpeedY)
            }
        } else if (VehicleFreeCameraController.isActive(player)) {
            VehicleFreeCameraController.applyMouseDelta(
                (0.2f * times * lerpSpeedX).toFloat(),
                (0.15f * times * lerpSpeedY).toFloat()
            )
        } else if (isLinkedDroneView(player)) {
            freeCameraYaw -= 0.2f * times * lerpSpeedX
            freeCameraPitch += 0.15f * times * lerpSpeedY
        }

        val vehicle = player.vehicle as? VehicleEntity
        val hover = vehicle != null && vehicle.vehicleType == VehicleType.HELICOPTER && vehicle.hoverMode

        if (!VehicleFreeCameraController.hasPresentation(player, vehicle)) {
            var s = if (mc.options.cameraType == CameraType.FIRST_PERSON) 0.6 else 0.2
            if (hover) {
                s *= 0.5
            }
            freeCameraYaw = Mth.lerp(s * times, freeCameraYaw, 0.0)
            freeCameraPitch = Mth.lerp(s * times, freeCameraPitch, 0.0)
        }

        while (freeCameraYaw > 180F) {
            freeCameraYaw -= 360
        }
        while (freeCameraYaw <= -180F) {
            freeCameraYaw += 360
        }
        while (freeCameraPitch > 180F) {
            freeCameraPitch -= 360
        }
        while (freeCameraPitch <= -180F) {
            freeCameraPitch += 360
        }

        custom3pDistanceLerp = Mth.lerp(times.toDouble(), custom3pDistanceLerp, custom3pDistance)
    }

    private fun resetMouseSampling() {
        val current = MouseMovementHandler.getMousePos()
        posO = current
        posN = current
        speedX = 0.0
        speedY = 0.0
        lerpSpeedX = 0.0
        lerpSpeedY = 0.0
        mouseXMoveTick = 0.0
        mouseYMoveTick = 0.0
    }

    @JvmStatic
    fun resetFreeCameraSampling() {
        resetMouseSampling()
    }

    @JvmStatic
    fun isLinkedDroneView(player: Player): Boolean {
        val stack = player.mainHandItem
        if (!stack.`is`(ModItems.MONITOR.get())) return false
        val tag = stack.getOrCreateTag()
        if (!tag.getBoolean("Using") || !tag.getBoolean("Linked")) return false
        return EntityFindUtil.findDrone(player.level(), tag.getString("LinkedDrone")) != null
    }

    /**
     * 反转鼠标
     */
    @JvmStatic
    fun invertY(): Int {
        val player = localPlayer ?: return 1
        val vehicle = player.vehicle as? VehicleEntity ?: return 1

        if ((vehicle.vehicleType == VehicleType.AIRPLANE || vehicle.vehicleType == VehicleType.HELICOPTER)
            && vehicle.firstPassenger == player
        ) {
            return if (ControlConfig.INVERT_AIRCRAFT_CONTROL.get()) -1 else 1
        }
        return 1
    }

    @JvmStatic
    fun changeSensitivity(original: Double): Double {
        val player = localPlayer ?: return original
        if (AircraftTvClient.active()) {
            return 0.0
        }
        if (player.hasEffect(ModMobEffects.SHOCK.get()) && !player.isSpectator) {
            return 0.0
        }

        val stack = player.mainHandItem

        if (stack.`is`(ModItems.MONITOR.get()) && stack.getOrCreateTag().getBoolean("Using")
            && stack.getOrCreateTag().getBoolean("Linked")
        ) {
            return 0.0
        }

        if (ClientEventHandler.isFreeCam(player)) {
            return 0.0
        }

        if (player.isUsingItem && player.useItem.`is`(ModItems.ARTILLERY_INDICATOR.get()) && mc.options.cameraType == CameraType.FIRST_PERSON) {
            return original / (1 + 0.2 * ClientEventHandler.artilleryIndicatorZoom).coerceAtLeast(0.1)
        }

        val vehicle = player.vehicle
        if (vehicle is VehicleEntity) {
            val magnification = AircraftArmamentClient.sightMagnification(vehicle)
            if (magnification != null) {
                return original / sqrt(magnification.coerceAtLeast(1.0))
            }
        }

        if (vehicle is VehicleEntity && vehicle.banHand(player)) {
            return vehicle.getSensitivity(
                original,
                ClientEventHandler.zoomVehicle,
                vehicle.getSeatIndex(player),
                vehicle.onGround()
            )
        }

        if (stack.item is GunItem) {
            val data = GunData.from(stack)
            val customSens = data.sensitivity.get()

            if (!player.mainHandItem.isEmpty && mc.options.cameraType == CameraType.FIRST_PERSON) {
                return original / (1 + (0.2 * (data.zoom() - (0.3 * customSens)) * ClientEventHandler.zoomTime))
                    .coerceAtLeast(0.1) * (ControlConfig.MOUSE_SENSITIVITY.get() / 100f)
            }
        }

        return original
    }
}