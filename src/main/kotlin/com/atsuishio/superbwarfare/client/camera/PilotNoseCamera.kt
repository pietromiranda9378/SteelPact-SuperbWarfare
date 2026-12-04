package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtFaultLog
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtPilotView
import com.atsuishio.superbwarfare.api.vehicle.flight.PilotNoseView
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec2

object PilotNoseCamera {
    @JvmStatic
    fun inNoseView(player: Player?, vehicle: VehicleEntity?): Boolean {
        return HelicopterWtCamera.pilotView(player, vehicle) === HelicopterWtPilotView.NOSE ||
            FixedWingNoseCamera.pilotView(player, vehicle) === HelicopterWtPilotView.NOSE
    }

    @JvmStatic
    fun hidesAirframe(entity: Entity?): Boolean {
        return HelicopterWtCamera.hidesAirframe(entity) || FixedWingNoseCamera.hidesAirframe(entity)
    }

    @JvmStatic
    fun limitLook(vehicle: VehicleEntity, partialTicks: Float, yaw: Float, pitch: Float): Vec2 {
        val bodyYaw = vehicle.getResolvedChassisYaw(partialTicks)
        val bodyPitch = vehicle.getPitch(partialTicks)
        val bodyRoll = vehicle.getRoll(partialTicks)
        val invalid = com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtGunnerLimits.invalid(
            yaw, pitch, bodyYaw, bodyPitch, bodyRoll
        )
        if (invalid != null) {
            report(
                vehicle,
                "nose:look:$invalid",
                "the nose view cannot be held inside its limits, $invalid is not a number",
                "The view is not limited until the value is back"
            )
            return Vec2(yaw, pitch)
        }
        val look = PilotNoseView.clampLook(yaw, pitch, bodyYaw, bodyPitch, bodyRoll)
        return Vec2(look.yaw, look.pitch)
    }

    @JvmStatic
    fun boundAim(
        player: Player?,
        vehicle: VehicleEntity,
        aim: FixedWingPilotIntent,
        partialTicks: Float
    ): FixedWingPilotIntent {
        if (!inNoseView(player, vehicle)) {
            return aim
        }
        val bodyYaw = vehicle.getResolvedChassisYaw(partialTicks)
        val bodyPitch = vehicle.getPitch(partialTicks)
        val bodyRoll = vehicle.getRoll(partialTicks)
        val invalid = HelicopterWtFaultLog.notNumber(
            "bodyYaw" to bodyYaw.toDouble(),
            "bodyPitch" to bodyPitch.toDouble(),
            "bodyRoll" to bodyRoll.toDouble()
        )
        if (invalid != null) {
            report(
                vehicle,
                "nose:aim:$invalid",
                "the aim cannot be held inside the nose view's limits, $invalid is not a number",
                "The aim is not limited until the value is back"
            )
            return aim
        }
        val clamped = PilotNoseView.clampDirection(
            aim.directionX, aim.directionY, aim.directionZ, bodyYaw, bodyPitch, bodyRoll
        ) ?: return aim
        return if (!clamped.changed) {
            aim
        } else {
            aim.copy(directionX = clamped.x, directionY = clamped.y, directionZ = clamped.z)
        }
    }

    @JvmStatic
    fun report(vehicle: Entity, key: String, what: String, consequence: String) {
        val id = vehicle.type.descriptionId
        if (!HelicopterWtFaultLog.first(id, key)) return
        val text = "Nose camera fault on $id: $what. $consequence."
        Mod.LOGGER.error(text)
        val line = Component.literal("[BVP] $text").withStyle(ChatFormatting.RED)
        for (passenger in vehicle.passengers) {
            if (passenger is Player) {
                passenger.displayClientMessage(line, false)
            }
        }
    }
}
