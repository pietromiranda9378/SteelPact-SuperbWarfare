package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.client.Minecraft;

public final class VehicleCameraEffectOwnership {
   private VehicleCameraEffectOwnership() {
   }

   public static boolean ownsMountedCamera() {
      Minecraft mc = Minecraft.getInstance();
      return mc.player != null
         && mc.level != null
         && mc.player.isAlive()
         && !mc.player.isSpectator()
         && mc.getCameraEntity() == mc.player
         && mc.player.getVehicle() instanceof VehicleEntity vehicle
         && !vehicle.isRemoved()
         && vehicle.level() == mc.level;
   }

   public static final class State {
      private boolean awaitingFreshUpdate;

      public boolean suppressTransform(boolean vehicleOwned) {
         if (vehicleOwned) {
            this.awaitingFreshUpdate = true;
         }

         return vehicleOwned || this.awaitingFreshUpdate;
      }

      public boolean suppressUpdate(boolean vehicleOwned) {
         if (vehicleOwned) {
            this.awaitingFreshUpdate = true;
         }

         return vehicleOwned;
      }

      public boolean resetBeforeOrdinaryUpdate() {
         if (!this.awaitingFreshUpdate) {
            return false;
         } else {
            this.awaitingFreshUpdate = false;
            return true;
         }
      }
   }
}
