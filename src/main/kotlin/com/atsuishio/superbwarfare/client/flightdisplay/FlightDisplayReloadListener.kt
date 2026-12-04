package com.atsuishio.superbwarfare.client.flightdisplay

import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.server.packs.resources.PreparableReloadListener
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net/minecraftforge/fml/common/Mod.EventBusSubscriber.Bus

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare", bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD)
public object FlightDisplayReloadListener {
   @SubscribeEvent
   public fun register(event: RegisterClientReloadListenersEvent) {
      event.registerReloadListener((FlightDisplayReloadListener::register$lambda$0) as PreparableReloadListener)
   }

   @JvmStatic
   fun `register$lambda$0`(it: ResourceManager) {
      RenderSystem.assertOnRenderThread()
      CanopyGlass.INSTANCE.resetResources$superbwarfare()
      CockpitGauges.INSTANCE.resetResources()
      Annunciator.INSTANCE.resetResources()
      FlightDisplays.INSTANCE.resetResources()
      AircraftSensorDisplay.INSTANCE.resetResources()
      HeadUpDisplay.INSTANCE.resetResources$superbwarfare()
   }
}
