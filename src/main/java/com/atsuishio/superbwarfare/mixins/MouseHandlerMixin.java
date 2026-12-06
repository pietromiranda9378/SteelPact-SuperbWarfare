package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.client.camera.VehicleMouseRollMix;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientMouseHandler;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
   @Unique
   private static double sbw$x;
   @Unique
   private static double sbw$y;

   @ModifyVariable(method = "turnPlayer()V", at = @At(value = "STORE", opcode = 57), ordinal = 2)
   private double sensitivity(double original) {
      return ClientMouseHandler.changeSensitivity(original);
   }

   @ModifyVariable(method = "turnPlayer()V", at = @At(value = "STORE", opcode = 54))
   private int modifyI(int i) {
      return i * ClientMouseHandler.invertY();
   }

   @ModifyVariable(method = "turnPlayer()V", at = @At(value = "STORE", opcode = 57), ordinal = 5)
   private double modifyD2(double d) {
      sbw$x = d;
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player == null) {
         return d;
      } else if (mc.options.getCameraType() != CameraType.FIRST_PERSON) {
         return d;
      } else if (player.getVehicle() instanceof VehicleEntity vehicle) {
         if (vehicle.isPassengerStationLocalAimController(player)) {
            return d;
         } else if (AircraftArmamentClient.isSightActive(vehicle)) {
            return d;
         } else {
            return !VehicleMouseRollMix.appliesRollMix(vehicle.resolveVehicleFlightStrategy() != null, vehicle.getVehicleType())
               ? d
               : VehicleMouseRollMix.mixYaw(d, sbw$y, vehicle.getRoll());
         }
      } else {
         return d;
      }
   }

   @ModifyVariable(method = "turnPlayer()V", at = @At(value = "STORE", opcode = 57), ordinal = 6)
   private double modifyD3(double d) {
      sbw$y = d;
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player == null) {
         return d;
      } else if (mc.options.getCameraType() != CameraType.FIRST_PERSON) {
         return d;
      } else if (player.getVehicle() instanceof VehicleEntity vehicle) {
         if (vehicle.isPassengerStationLocalAimController(player)) {
            return d;
         } else if (AircraftArmamentClient.isSightActive(vehicle)) {
            return d;
         } else {
            return !VehicleMouseRollMix.appliesRollMix(vehicle.resolveVehicleFlightStrategy() != null, vehicle.getVehicleType())
               ? d
               : VehicleMouseRollMix.mixPitch(d, sbw$x, vehicle.getRoll());
         }
      } else {
         return d;
      }
   }
}
