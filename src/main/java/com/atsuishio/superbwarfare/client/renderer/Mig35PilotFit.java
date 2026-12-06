package com.atsuishio.superbwarfare.client.renderer;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class Mig35PilotFit {
   public static final float SCALE = 0.7F;
   public static final double CUSHION_HEIGHT = 0.54;
   public static final double OFFSET_Y = 0.04715625839307913;
   public static final double OFFSET_Z = 0.19;

   private Mig35PilotFit() {
   }

   public static boolean applies(String vehicleId, boolean player, int seatIndex) {
      return player && seatIndex == 0 && "berts_vehicle_pack:mig_35".equals(vehicleId);
   }

   public static void apply(LivingEntity rider, VehicleEntity vehicle, int seatIndex, PoseStack pose) {
      if (rider instanceof Player) {
         if (applies(BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.getType()).toString(), true, seatIndex)) {
            transform(pose);
         }
      }
   }

   public static void transform(PoseStack pose) {
      pose.translate(0.0, 0.04715625839307913, 0.19);
      pose.scale(0.7F, 0.7F, 0.7F);
   }
}
