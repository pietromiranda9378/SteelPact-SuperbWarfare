package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.Entity
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object VehiclePassengerCamera {
   private final var priorView: CameraType?

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         enforce()
      }
   }

   @JvmStatic
   public fun enforce() {
      val mc: Minecraft = Minecraft.getInstance()
      val player: LocalPlayer = mc.player
      val index: Entity = if (mc.player != null) mc.player.getVehicle() else null
      val vehicle: VehicleEntity = index as? VehicleEntity
      val var8: Int = if ((index as? VehicleEntity) != null) (index as? VehicleEntity).getSeatIndex(mc.player as Entity) else -1
      val seat: SeatInfo = if ((index as? VehicleEntity) != null) (index as? VehicleEntity).getSeat(var8) else null
      if (seat != null
         && VehiclePassengerCameraKt.transportPassengerView(if (vehicle != null) vehicle.getVehicleType() else null, var8, !seat.weapons().isEmpty())) {
         if (priorView == null) {
            priorView = mc.options.getCameraType()
         }

         if (mc.options.getCameraType() === CameraType.FIRST_PERSON) {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK)
         }
      } else {
         if (priorView != null) {
            mc.options.setCameraType(priorView)
         }

         priorView = null
      }
   }
}
