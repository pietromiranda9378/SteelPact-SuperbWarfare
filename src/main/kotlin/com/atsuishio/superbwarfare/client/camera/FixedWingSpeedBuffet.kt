package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategy
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingSpeedEffects
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.client.Minecraft
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.ViewportEvent.ComputeCameraAngles
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import kotlin.math.sin

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
object FixedWingSpeedBuffet {
    @SubscribeEvent
    fun diagnostics(event: ClientTickEvent) {
        if (event.phase !== Phase.END || !EliteDiagnostics.isClientEnabled()) return
        val vehicle = Minecraft.getInstance().player?.vehicle as? VehicleEntity ?: return
        if (!vehicle.isFixedWingFlightVehicle || vehicle.level().gameTime % 2L != 0L) return
        val snapshot = vehicle.getVehicleFlightPresentationSnapshot(1.0F) ?: return
        EliteDiagnostics.record(
            vehicle,
            "fixed_wing",
            "SPEED_PRESENTED",
            "snapshot_tick",
            snapshot.serverTick,
            "motion_kmh",
            snapshot.motion.length() * 72.0,
            "positional_kmh",
            vehicle.absoluteSpeed * 72.0,
            "x",
            vehicle.x,
            "y",
            vehicle.y,
            "z",
            vehicle.z
        )
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun camera(event: ComputeCameraAngles) {
        val mc = Minecraft.getInstance()
        val player = mc.player ?: return
        val vehicle = player.vehicle as? VehicleEntity ?: return
        if (mc.isPaused ||
            mc.screen != null ||
            vehicle.isWreck ||
            vehicle.onGround() ||
            vehicle.getNthEntity(0) !== player ||
            AircraftArmamentClient.sensorView(vehicle) ||
            VehicleFreeCameraController.hasPresentation(player, vehicle)
        ) {
            return
        }

        val strategy = vehicle.resolveVehicleFlightStrategy() as? FixedWingFlightStrategy ?: return
        val snapshot = vehicle.getVehicleFlightPresentationSnapshot(event.partialTick.toFloat()) ?: return
        val amplitude = FixedWingSpeedEffects.buffetDegrees(snapshot.motion.length() * 20.0, strategy.handling)
        val time = (vehicle.level().gameTime + event.partialTick) / 20.0
        event.pitch = event.pitch + (amplitude * (0.65 * sin(time * 43.0) + 0.35 * sin(time * 71.0))).toFloat()
        event.yaw = event.yaw + (amplitude * 0.45 * sin(time * 53.0)).toFloat()
        event.roll = event.roll + (amplitude * 0.65 * sin(time * 37.0)).toFloat()
    }
}
