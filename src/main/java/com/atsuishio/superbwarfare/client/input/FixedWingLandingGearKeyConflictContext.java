package com.atsuishio.superbwarfare.client.input;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class FixedWingLandingGearKeyConflictContext extends VehicleProfileKeyConflictContext {
   @NotNull
   public static final FixedWingLandingGearKeyConflictContext INSTANCE = new FixedWingLandingGearKeyConflictContext();

   private FixedWingLandingGearKeyConflictContext() {
      super(VehicleControlProfile.PLANE);
   }

   @Override
   public boolean isActive() {
      if (!FixedWingPilotKeyConflictContext.INSTANCE.isActive()) {
         return false;
      } else {
         LocalPlayer var10000 = Minecraft.getInstance().player;
         Entity var2 = var10000 != null ? var10000.getVehicle() : null;
         VehicleEntity var3 = var2 instanceof VehicleEntity ? (VehicleEntity)var2 : null;
         if ((var2 instanceof VehicleEntity ? (VehicleEntity)var2 : null) == null) {
            return false;
         } else {
            VehicleEntity vehicle = var3;
            return vehicle.hasFixedWingLandingGear();
         }
      }
   }
}
