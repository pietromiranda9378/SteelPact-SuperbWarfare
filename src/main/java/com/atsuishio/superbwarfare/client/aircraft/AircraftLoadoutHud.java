package com.atsuishio.superbwarfare.client.aircraft;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent.Pre;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class AircraftLoadoutHud {
   @NotNull
   public static final AircraftLoadoutHud INSTANCE = new AircraftLoadoutHud();

   private AircraftLoadoutHud() {
   }

   @SubscribeEvent
   public static void __sub_beforeHud_1(@NotNull Pre event) {
      INSTANCE.beforeHud(event);
   }

   public final void beforeHud(@NotNull Pre event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (Minecraft.getInstance().screen instanceof AircraftLoadoutScreen) {
         event.setCanceled(true);
      }
   }
}
