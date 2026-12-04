package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtAim
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtFaults
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtPilotView
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtSuites
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtViewData
import com.atsuishio.superbwarfare.client.FixedWingPilotIntentClient
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.client.input.FixedWingMouseAimInput
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.CameraTool
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.joml.Matrix4d
import org.joml.Vector4d

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
object HelicopterWtCamera {
    const val CHASE_PIVOT_RISE: Double = 0.22
    private var boundVehicle: VehicleEntity? = null
    private var view: HelicopterWtPilotView = HelicopterWtPilotView.FIRST

    private fun localPilot(player: Player?, vehicle: VehicleEntity?): Boolean {
        return player != null &&
            vehicle != null &&
            player === Minecraft.getInstance().player &&
            player.vehicle === vehicle &&
            HelicopterWtSuites.active(vehicle) &&
            vehicle.getSeatIndex(player) == 0
    }

    @JvmStatic
    fun pilotView(player: Player?, vehicle: VehicleEntity?): HelicopterWtPilotView? {
        if (!localPilot(player, vehicle) || boundVehicle !== vehicle) {
            return null
        }
        val firstPerson = Minecraft.getInstance().options.cameraType.isFirstPerson
        return if (view.firstPerson == firstPerson) {
            view
        } else if (firstPerson) {
            HelicopterWtPilotView.COCKPIT
        } else {
            HelicopterWtPilotView.CHASE
        }
    }

    @JvmStatic
    fun togglePerspective(player: Player?, vehicle: VehicleEntity?): Boolean {
        val current = pilotView(player, vehicle) ?: return false
        view = current.next()
        apply()
        return true
    }

    private fun apply() {
        Minecraft.getInstance().options.cameraType =
            if (view.firstPerson) CameraType.FIRST_PERSON else CameraType.THIRD_PERSON_BACK
    }

    @SubscribeEvent
    fun tick(event: ClientTickEvent) {
        if (event.phase !== Phase.END) return
        val player = Minecraft.getInstance().player
        val vehicle = player?.vehicle as? VehicleEntity
        if (!localPilot(player, vehicle)) {
            boundVehicle = null
        } else if (vehicle != null && boundVehicle != vehicle) {
            boundVehicle = vehicle
            view = HelicopterWtPilotView.FIRST
            apply()
        }
    }

    @JvmStatic
    fun aimDirection(player: Player, vehicle: VehicleEntity, partialTicks: Float): Vec3 {
        val suiteAim = FixedWingMouseAimInput.suiteAim(player, vehicle)
        if (suiteAim != null) {
            return Vec3(suiteAim.directionX, suiteAim.directionY, suiteAim.directionZ)
        }

        val active = FixedWingPilotIntentClient.activeView(player)
        if (active != null) {
            val aim = HelicopterWtAim.clamp(active.directionX, active.directionY, active.directionZ)
            if (aim != null) {
                return Vec3(aim.x, aim.y, aim.z)
            }
            HelicopterWtFaults.report(
                vehicle,
                "camera:aim",
                "the aim last sent is not a direction (${active.directionX}, ${active.directionY}, ${active.directionZ})",
                "The view looks along the nose until the mouse gives a new aim"
            )
        }

        return Vec3.directionFromRotation(vehicle.getPitch(partialTicks), vehicle.getResolvedChassisYaw(partialTicks))
    }

    @JvmStatic
    fun worldPoint(vehicle: VehicleEntity, partialTicks: Float, x: Double, y: Double, z: Double): Vec3 {
        val point = vehicle.getTransformFromString("Vehicle", partialTicks).transform(Vector4d(x, y, z, 1.0))
        return Vec3(point.x, point.y, point.z)
    }

    private fun sensorView(vehicle: VehicleEntity): Boolean {
        return AircraftArmamentClient.sensorView(vehicle)
    }

    internal fun rotation(request: VehicleCameraRequest): Vec2? {
        val shown = pilotView(request.player, request.vehicle) ?: return null
        if (sensorView(request.vehicle)) return null
        val aim = aimDirection(request.player, request.vehicle, request.partialTicks)
        val yaw = HelicopterWtAim.yawDegrees(aim.x, aim.z).toFloat()
        val pitch = HelicopterWtAim.pitchDegrees(aim.x, aim.y, aim.z).toFloat()
        return if (shown === HelicopterWtPilotView.NOSE) {
            PilotNoseCamera.limitLook(request.vehicle, request.partialTicks, yaw, pitch)
        } else {
            Vec2(yaw, pitch)
        }
    }

    internal fun position(request: VehicleCameraRequest): Vec3? {
        val data = HelicopterWtSuites.of(request.vehicle)?.wtViewData() ?: return null
        if (sensorView(request.vehicle)) return null
        gunnerSight(request.player, request.vehicle, data, request.firstPerson, request.partialTicks)?.let { return it }

        val shown = pilotView(request.player, request.vehicle) ?: return null
        return when (shown) {
            HelicopterWtPilotView.NOSE ->
                worldPoint(request.vehicle, request.partialTicks, data.noseX, data.noseY, data.noseZ)
            HelicopterWtPilotView.COCKPIT -> null
            HelicopterWtPilotView.CHASE -> {
                val seat = request.vehicle.computed().seats().getOrNull(0)?.cameraPos
                if (seat == null) {
                    HelicopterWtFaults.report(
                        request.vehicle,
                        "camera:chase",
                        "the pilot's seat has no CameraPos in the vehicle data",
                        "The chase view uses the vehicle's default camera"
                    )
                    return null
                }

                val chase = VehicleCameraResolver.helicopterChaseFrame(
                    request.vehicle,
                    request.partialTicks,
                    AircraftChaseCameraOffset.chase(request.vehicle.vehicleType, seat.aircraftCameraPos)
                )
                val pivot = chase.center.add(0.0, chase.radius * CHASE_PIVOT_RISE, 0.0)
                val held = VehicleFreeCameraController.heldRotation(request.player, request.vehicle)
                val look = if (held != null) {
                    Vec3.directionFromRotation(held.y, held.x)
                } else {
                    aimDirection(request.player, request.vehicle, request.partialTicks)
                }
                if (!look.x.isFinite() || !look.y.isFinite() || !look.z.isFinite()) {
                    HelicopterWtFaults.report(
                        request.vehicle,
                        "camera:orbit",
                        "the chase look is not a direction ($look)",
                        "The chase view uses the vehicle's default camera"
                    )
                    return null
                }
                val camera = pivot.subtract(look.scale(chase.radius))
                CameraTool.maxZoom(
                    Vector4d(camera.x, camera.y, camera.z, 1.0),
                    Matrix4d().translation(pivot.x, pivot.y, pivot.z)
                )
            }
        }
    }

    private fun gunnerSight(
        player: Player,
        vehicle: VehicleEntity,
        data: HelicopterWtViewData,
        firstPerson: Boolean,
        partialTicks: Float
    ): Vec3? {
        val station = data.gunner ?: return null
        return if (firstPerson && vehicle.getSeatIndex(player) == station.seat) {
            worldPoint(vehicle, partialTicks, station.sightX, station.sightY, station.sightZ)
        } else {
            null
        }
    }

    @JvmStatic
    fun gunnerView(player: Player?, vehicle: VehicleEntity?): Boolean {
        if (player == null || vehicle == null || player !== Minecraft.getInstance().player) {
            return false
        }
        val data = HelicopterWtSuites.of(vehicle)?.wtViewData() ?: return false
        return player.vehicle === vehicle &&
            data.isGunnerSeat(vehicle.getSeatIndex(player)) &&
            Minecraft.getInstance().options.cameraType.isFirstPerson
    }

    @JvmStatic
    fun hidesAirframe(entity: Entity?): Boolean {
        val vehicle = (entity as? VehicleEntity) ?: (entity?.vehicle as? VehicleEntity) ?: return false
        val player = Minecraft.getInstance().player ?: return false
        return player.vehicle === vehicle &&
            !sensorView(vehicle) &&
            pilotView(player, vehicle) === HelicopterWtPilotView.NOSE
    }

    @JvmStatic
    fun levelFirstPerson(player: Player?, vehicle: VehicleEntity?): Boolean {
        return pilotView(player, vehicle)?.firstPerson == true || gunnerView(player, vehicle)
    }
}
