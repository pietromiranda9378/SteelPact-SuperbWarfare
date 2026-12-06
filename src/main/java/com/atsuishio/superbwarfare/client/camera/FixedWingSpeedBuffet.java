package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategy;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingSpeedEffects;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent.ComputeCameraAngles;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class FixedWingSpeedBuffet {
   @NotNull
   public static final FixedWingSpeedBuffet INSTANCE = new FixedWingSpeedBuffet();

   private FixedWingSpeedBuffet() {
   }

   @SubscribeEvent
   public static void __sub_diagnostics_1(@NotNull ClientTickEvent event) {
      INSTANCE.diagnostics(event);
   }

   public final void diagnostics(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END && EliteDiagnostics.isClientEnabled()) {
         LocalPlayer var10000 = Minecraft.getInstance().player;
         Entity var4 = var10000 != null ? var10000.getVehicle() : null;
         VehicleEntity var6 = var4 instanceof VehicleEntity ? (VehicleEntity)var4 : null;
         if ((var4 instanceof VehicleEntity ? (VehicleEntity)var4 : null) != null) {
            VehicleEntity vehicle = var6;
            if (vehicle.isFixedWingFlightVehicle() && vehicle.level().getGameTime() % 2L == 0L) {
               VehicleFlightInstrumentSnapshot var7 = vehicle.getVehicleFlightPresentationSnapshot(1.0F);
               if (var7 != null) {
                  VehicleFlightInstrumentSnapshot snapshot = var7;
                  Entity var8 = vehicle;
                  Object[] var5 = new Object[]{
                     "snapshot_tick",
                     snapshot.getServerTick(),
                     "motion_kmh",
                     snapshot.getMotion().length() * 72.0,
                     "positional_kmh",
                     vehicle.getAbsoluteSpeed() * 72.0,
                     "x",
                     vehicle.getX(),
                     "y",
                     vehicle.getY(),
                     "z",
                     vehicle.getZ()
                  };
                  EliteDiagnostics.record(var8, "fixed_wing", "SPEED_PRESENTED", var5);
               }
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void __sub_camera_2(@NotNull ComputeCameraAngles event) {
      INSTANCE.camera(event);
   }

   public final void camera(@NotNull ComputeCameraAngles event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null) {
         LocalPlayer player = mc.player;
         Entity partial = player.getVehicle();
         VehicleEntity var10000 = partial instanceof VehicleEntity ? (VehicleEntity)partial : null;
         if ((partial instanceof VehicleEntity ? (VehicleEntity)partial : null) != null) {
            VehicleEntity vehicle = var10000;
            if (!mc.isPaused()
               && mc.screen == null
               && !vehicle.isWreck()
               && !vehicle.onGround()
               && vehicle.getNthEntity(0) == player
               && !AircraftArmamentClient.sensorView(vehicle)
               && !VehicleFreeCameraController.hasPresentation((Player)player, vehicle)) {
               VehicleFlightStrategy snapshot = vehicle.resolveVehicleFlightStrategy();
               FixedWingFlightStrategy var14 = snapshot instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)snapshot : null;
               if ((snapshot instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)snapshot : null) != null) {
                  FixedWingFlightStrategy strategy = var14;
                  float partialx = (float)event.getPartialTick();
                  VehicleFlightInstrumentSnapshot var15 = vehicle.getVehicleFlightPresentationSnapshot(partialx);
                  if (var15 != null) {
                     VehicleFlightInstrumentSnapshot snapshotx = var15;
                     double amplitude = FixedWingSpeedEffects.INSTANCE.buffetDegrees(snapshotx.getMotion().length() * 20.0, strategy.getHandling());
                     double time = (vehicle.level().getGameTime() + event.getPartialTick()) / 20.0;
                     event.setPitch(event.getPitch() + (float)(amplitude * (0.65 * Math.sin(time * 43.0) + 0.35 * Math.sin(time * 71.0))));
                     event.setYaw(event.getYaw() + (float)(amplitude * 0.45 * Math.sin(time * 53.0)));
                     event.setRoll(event.getRoll() + (float)(amplitude * 0.65 * Math.sin(time * 37.0)));
                  }
               }
            }
         }
      }
   }
}
