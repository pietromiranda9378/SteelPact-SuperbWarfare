package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.client.camera.FixedWingNoseCamera;
import com.atsuishio.superbwarfare.client.camera.HelicopterWtCamera;
import com.atsuishio.superbwarfare.client.camera.PilotNoseCamera;
import com.atsuishio.superbwarfare.client.input.VehicleWeaponSelectionInput;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.network.NetworkRegistry;
import com.atsuishio.superbwarfare.network.message.send.ChangeVehicleSeatMessage;
import com.atsuishio.superbwarfare.network.message.send.SwitchVehicleWeaponMessage;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
   @Inject(method = "handleKeybinds()V", at = @At("HEAD"), cancellable = true)
   private void handleKeybinds(CallbackInfo ci) {
      Minecraft minecraft = (Minecraft)(Object)this;
      LocalPlayer player = minecraft.player;
      Options options = minecraft.options;
      if (player != null && player.getVehicle() instanceof VehicleEntity vehicle) {
         if (vehicle.getVehicleType() == VehicleType.HELICOPTER) {
            if (options.getCameraType() == CameraType.THIRD_PERSON_FRONT) {
               options.setCameraType(CameraType.THIRD_PERSON_BACK);
            }

            if (options.keyTogglePerspective.consumeClick() && !HelicopterWtCamera.togglePerspective(player, vehicle)) {
               options.setCameraType(options.getCameraType() == CameraType.FIRST_PERSON ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON);
            }
         } else if (FixedWingNoseCamera.ownsPerspective(player, vehicle)
            && options.keyTogglePerspective.consumeClick()
            && !FixedWingNoseCamera.togglePerspective(player, vehicle)) {
            PilotNoseCamera.report(vehicle, "nose:f5", "F5 was taken for the pilot's views but the seat is not the local pilot's", "That press does nothing");
         }

         int index = -1;

         for (int i = 0; i < 9; i++) {
            if (options.keyHotbarSlots[i].isDown()) {
               index = i;
               break;
            }
         }

         if (index != -1) {
            if (vehicle.getMaxPassengers() > 1 && options.keyShift.isDown() && index < vehicle.getMaxPassengers() && vehicle.getNthEntity(index) == null) {
               ci.cancel();
               options.keyHotbarSlots[index].consumeClick();
               NetworkRegistry.PACKET_HANDLER.sendToServer(new ChangeVehicleSeatMessage(index));
               vehicle.changeSeat(player, index);
            } else {
               int seatIndex = vehicle.getSeatIndex(player);
               if (vehicle.banHand(player)) {
                  ci.cancel();
                  options.keyHotbarSlots[index].consumeClick();
                  if (!options.keyShift.isDown()
                     && !VehicleWeaponSelectionInput.defersPrimary(options.keyHotbarSlots[index])
                     && vehicle.hasWeapon(seatIndex)
                     && selectsOtherWeapon(vehicle, seatIndex, index)
                     && ClientEventHandler.switchVehicleWeaponCooldown <= 0) {
                     NetworkRegistry.PACKET_HANDLER.sendToServer(new SwitchVehicleWeaponMessage(seatIndex, index, false));
                     ClientEventHandler.switchVehicleWeaponCooldown = 3;
                  }
               }
            }
         }
      }
   }

   @Unique
   private static boolean selectsOtherWeapon(VehicleEntity vehicle, int seatIndex, int key) {
      Integer target = vehicle.selectionKeyWeaponIndex(seatIndex, key);
      return target != null && target != vehicle.getWeaponIndex(seatIndex);
   }
}
