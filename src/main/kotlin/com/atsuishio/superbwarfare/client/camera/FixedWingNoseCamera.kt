package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtPilotView
import com.atsuishio.superbwarfare.api.vehicle.flight.PilotNoseView
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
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

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
object FixedWingNoseCamera {
    private var boundVehicle: VehicleEntity? = null
    private var view: HelicopterWtPilotView = HelicopterWtPilotView.FIRST

    private fun localPilot(player: Player?, vehicle: VehicleEntity?): Boolean {
        return player != null &&
            vehicle != null &&
            player === Minecraft.getInstance().player &&
            player.vehicle === vehicle &&
            !vehicle.isRemoved &&
            vehicle.isFixedWingFlightVehicle &&
            vehicle.getSeatIndex(player) == 0 &&
            !vehicle.isPassengerStationLocalAimController(player)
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
    fun ownsPerspective(player: Player?, vehicle: VehicleEntity?): Boolean {
        return localPilot(player, vehicle)
    }

    @JvmStatic
    fun togglePerspective(player: Player?, vehicle: VehicleEntity?): Boolean {
        if (!localPilot(player, vehicle) || vehicle == null) {
            return false
        }
        if (boundVehicle != vehicle) {
            bind(vehicle)
        }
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
            bind(vehicle)
        }
    }

    private fun bind(vehicle: VehicleEntity) {
        boundVehicle = vehicle
        view = HelicopterWtPilotView.FIRST
        apply()
    }

    private fun noseShown(player: Player?, vehicle: VehicleEntity?): Boolean {
        return vehicle != null && pilotView(player, vehicle) === HelicopterWtPilotView.NOSE && !AircraftArmamentClient.sensorView(vehicle)
    }

    @JvmStatic
    fun nosePoint(vehicle: VehicleEntity): PilotNoseView.Point? {
        val contact = vehicle.computed().aircraftTerrainContact
        val point = contact?.let {
            PilotNoseView.nosePoint(
                it.bodyParts.map { part ->
                    PilotNoseView.HullPart(
                        part.minimum.x,
                        part.minimum.y,
                        part.minimum.z,
                        part.maximum.x,
                        part.maximum.y,
                        part.maximum.z,
                        part.wingSide
                    )
                }.toMutableList()
            )
        }

        if (point == null) {
            PilotNoseCamera.report(
                vehicle,
                "nose:point",
                if (contact == null) {
                    "the aircraft data has no AircraftTerrainContact"
                } else {
                    "AircraftTerrainContact.BodyParts has no hull part on the centreline (or one that is not a number)"
                },
                "The nose view shows the cockpit eye, with the airframe drawn"
            )
        }
        return point
    }

    internal fun position(request: VehicleCameraRequest): Vec3? {
        if (!request.firstPerson || !noseShown(request.player, request.vehicle)) {
            return null
        }
        val point = nosePoint(request.vehicle) ?: return null
        return HelicopterWtCamera.worldPoint(request.vehicle, request.partialTicks, point.x, point.y, point.z)
    }

    internal fun limit(request: VehicleCameraRequest, rotation: Vec2): Vec2 {
        return if (request.firstPerson && noseShown(request.player, request.vehicle)) {
            PilotNoseCamera.limitLook(request.vehicle, request.partialTicks, rotation.x, rotation.y)
        } else {
            rotation
        }
    }

    @JvmStatic
    fun hidesAirframe(entity: Entity?): Boolean {
        val vehicle = (entity as? VehicleEntity) ?: (entity?.vehicle as? VehicleEntity) ?: return false
        val player = Minecraft.getInstance().player ?: return false
        return player.vehicle === vehicle && noseShown(player, vehicle) && nosePoint(vehicle) != null
    }
}
