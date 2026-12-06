package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class VehiclePassengerCamera {
   @NotNull
   public static final VehiclePassengerCamera INSTANCE = new VehiclePassengerCamera();
   @Nullable
   private static CameraType priorView;

   private VehiclePassengerCamera() {
   }

   @SubscribeEvent
   public static void __sub_tick_1(@NotNull ClientTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         enforce();
      }
   }

   @JvmStatic
   public static final void enforce() {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      Entity index = player != null ? player.getVehicle() : null;
      VehicleEntity vehicle = index instanceof VehicleEntity ? (VehicleEntity)index : null;
      int indexx = vehicle != null ? vehicle.getSeatIndex((Entity)player) : -1;
      SeatInfo seat = vehicle != null ? vehicle.getSeat(indexx) : null;
      boolean restricted = seat != null
         && VehiclePassengerCameraKt.transportPassengerView(vehicle != null ? vehicle.getVehicleType() : null, indexx, !seat.weapons().isEmpty());
      if (restricted) {
         if (priorView == null) {
            priorView = mc.options.getCameraType();
         }

         if (mc.options.getCameraType() == CameraType.FIRST_PERSON) {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
         }
      } else {
         if (priorView != null) {
            CameraType it = priorView;
            int $i$a$_let_VehiclePassengerCamera$enforce$1 = 0;
            mc.options.setCameraType(it);
         }

         priorView = null;
      }
   }
}
