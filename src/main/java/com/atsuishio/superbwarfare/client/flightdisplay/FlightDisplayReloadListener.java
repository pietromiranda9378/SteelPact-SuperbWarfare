package com.atsuishio.superbwarfare.client.flightdisplay;

import com.mojang.blaze3d.systems.RenderSystem;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare", bus = Bus.MOD)
public final class FlightDisplayReloadListener {
   @NotNull
   public static final FlightDisplayReloadListener INSTANCE = new FlightDisplayReloadListener();

   private FlightDisplayReloadListener() {
   }

   @SubscribeEvent
   public static void __sub_register_1(@NotNull RegisterClientReloadListenersEvent event) {
      INSTANCE.register(event);
   }

   public final void register(@NotNull RegisterClientReloadListenersEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener)(_a0 -> FlightDisplayReloadListener.register$lambda$0((ResourceManager)_a0)));
   }

   private static final void register$lambda$0(ResourceManager it) {
      RenderSystem.assertOnRenderThread();
      CanopyGlass.INSTANCE.resetResources$superbwarfare();
      CockpitGauges.INSTANCE.resetResources();
      Annunciator.INSTANCE.resetResources();
      FlightDisplays.INSTANCE.resetResources();
      AircraftSensorDisplay.INSTANCE.resetResources();
      HeadUpDisplay.INSTANCE.resetResources$superbwarfare();
   }
}
