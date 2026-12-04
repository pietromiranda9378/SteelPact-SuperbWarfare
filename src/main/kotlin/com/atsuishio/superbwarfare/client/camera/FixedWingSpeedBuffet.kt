package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategy
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingSpeedEffects
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.ViewportEvent.ComputeCameraAngles
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object FixedWingSpeedBuffet {
   @SubscribeEvent
   public fun diagnostics(event: ClientTickEvent) {
      if (event.phase === Phase.END && EliteDiagnostics.isClientEnabled()) {
         val var10000: LocalPlayer = Minecraft.getInstance().player
         val var4: Entity = if (var10000 != null) var10000.getVehicle() else null
         val var6: VehicleEntity = var4 as? VehicleEntity
         if ((var4 as? VehicleEntity) != null) {
            if (var6.isFixedWingFlightVehicle() && var6.level().getGameTime() % 2L == 0L) {
               val var7: VehicleFlightInstrumentSnapshot = var6.getVehicleFlightPresentationSnapshot(1.0F)
               if (var7 != null) {
                  EliteDiagnostics.record(
                     var6,
                     "fixed_wing",
                     "SPEED_PRESENTED",
                     "snapshot_tick",
                     var7.getServerTick(),
                     "motion_kmh",
                     var7.getMotion().length() * 72.0,
                     "positional_kmh",
                     var6.getAbsoluteSpeed() * 72.0,
                     "x",
                     var6.getX(),
                     "y",
                     var6.getY(),
                     "z",
                     var6.getZ()
                  )
               }
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public fun camera(event: ComputeCameraAngles) {
      val mc: Minecraft = Minecraft.getInstance()
      if (mc.player != null) {
         val player: LocalPlayer = mc.player
         val partial: Entity = mc.player.getVehicle()
         val var10000: VehicleEntity = partial as? VehicleEntity
         if ((partial as? VehicleEntity) != null) {
            if (!mc.isPaused()
               && mc.screen == null
               && !var10000.isWreck()
               && !var10000.onGround()
               && var10000.getNthEntity(0) === player
               && !AircraftArmamentClient.sensorView(var10000)
               && !VehicleFreeCameraController.hasPresentation(player as Player, var10000)) {
               val snapshot: VehicleFlightStrategy = var10000.resolveVehicleFlightStrategy()
               val var14: FixedWingFlightStrategy = snapshot as? FixedWingFlightStrategy
               if ((snapshot as? FixedWingFlightStrategy) != null) {
                  val var15: VehicleFlightInstrumentSnapshot = var10000.getVehicleFlightPresentationSnapshot(event.getPartialTick().toFloat())
                  if (var15 != null) {
                     val amplitude: Double = FixedWingSpeedEffects.INSTANCE.buffetDegrees(var15.getMotion().length() * 20.0, var14.getHandling())
                     val time: Double = (var10000.level().getGameTime() + event.getPartialTick()) / 20.0
                     event.setPitch(event.getPitch() + (float)(amplitude * (0.65 * Math.sin(time * 43.0) + 0.35 * Math.sin(time * 71.0))))
                     event.setYaw(event.getYaw() + (float)(amplitude * 0.45 * Math.sin(time * 53.0)))
                     event.setRoll(event.getRoll() + (float)(amplitude * 0.65 * Math.sin(time * 37.0)))
                  }
               }
            }
         }
      }
   }
}
