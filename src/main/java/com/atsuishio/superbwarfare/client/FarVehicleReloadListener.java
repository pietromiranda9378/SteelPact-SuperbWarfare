package com.atsuishio.superbwarfare.client;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare", bus = Bus.MOD)
public final class FarVehicleReloadListener {
   @NotNull
   public static final FarVehicleReloadListener INSTANCE = new FarVehicleReloadListener();

   private FarVehicleReloadListener() {
   }

   @SubscribeEvent
   public static void __sub_register_1(@NotNull RegisterClientReloadListenersEvent event) {
      INSTANCE.register(event);
   }

   public final void register(@NotNull RegisterClientReloadListenersEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener)(_a0 -> FarVehicleReloadListener.register$lambda$1((ResourceManager)_a0)));
   }

   private static final void register$lambda$1$lambda$0() {
      FarVehicleClient.INSTANCE.clear();
   }

   private static final void register$lambda$1(ResourceManager it) {
      Minecraft.getInstance().execute(FarVehicleReloadListener::register$lambda$1$lambda$0);
   }
}
