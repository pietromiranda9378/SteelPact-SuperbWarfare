package com.atsuishio.superbwarfare.client.input;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class FixedWingPilotKeyConflictContext extends VehicleProfileKeyConflictContext {
   @NotNull
   public static final FixedWingPilotKeyConflictContext INSTANCE = new FixedWingPilotKeyConflictContext();

   private FixedWingPilotKeyConflictContext() {
      super(VehicleControlProfile.PLANE);
   }

   @Override
   public boolean isActive() {
      if (!super.isActive()) {
         return false;
      } else {
         LocalPlayer var10000 = Minecraft.getInstance().player;
         if (var10000 == null) {
            return false;
         } else {
            LocalPlayer player = var10000;
            Entity var3 = player.getVehicle();
            VehicleEntity var4 = var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null;
            if ((var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null) == null) {
               return false;
            } else {
               VehicleEntity vehicle = var4;
               return player.isAlive() && !player.isSpectator() && vehicle.isFixedWingFlightVehicle() && vehicle.getNthEntity(0) == player;
            }
         }
      }
   }
}
