package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

final class VehicleZoomSensitivityClient {
   @NotNull
   public static final VehicleZoomSensitivityClient INSTANCE = new VehicleZoomSensitivityClient();

   private VehicleZoomSensitivityClient() {
   }

   public final double current(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      LocalPlayer var10000 = MinecraftUtil.getMc().player;
      if (var10000 == null) {
         return 1.0;
      } else {
         LocalPlayer player = var10000;
         if (player.getVehicle() != vehicle) {
            return 1.0;
         } else {
            double magnification = ClientEventHandler.currentVehicleZoomMagnification(vehicle, (Player)player);
            return VehicleZoomSensitivity.preCubeFactor(((Number)MinecraftUtil.getMc().options.fov().get()).intValue(), magnification);
         }
      }
   }
}
