package com.atsuishio.superbwarfare.client.aircraft

import net.minecraft.client.Minecraft
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RenderGuiEvent.Pre
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object AircraftLoadoutHud {
   @SubscribeEvent
   public fun beforeHud(event: Pre) {
      if (Minecraft.getInstance().screen is AircraftLoadoutScreen) {
         event.setCanceled(true)
      }
   }
}
