package com.atsuishio.superbwarfare.client.renderer.entity;

import com.atsuishio.superbwarfare.api.internal.OrderedProviderRegistry;
import java.util.Set;
import java.util.Map.Entry;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare", bus = Bus.MOD)
public final class TurretWreckVisualProviders {
   @NotNull
   public static final TurretWreckVisualProviders INSTANCE = new TurretWreckVisualProviders();
   @NotNull
   private static final OrderedProviderRegistry<ResourceLocation, TurretWreckVisualProviderFactory> factories = new OrderedProviderRegistry<>();
   private static volatile int generation;

   private TurretWreckVisualProviders() {
   }

   // $VF: Extended synchronized range to monitorexit
   @JvmStatic
   public static final void register(@NotNull ResourceLocation id, @NotNull TurretWreckVisualProviderFactory factory) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(factory, "factory");
      TurretWreckVisualProviders var2 = INSTANCE;
      synchronized (var2) {
         int $i$a$_synchronized_TurretWreckVisualProviders$register$1 = 0;
         factories.register(id, factory);
         int var4 = generation++;
      }
   }

   // $VF: Extended synchronized range to monitorexit
   @JvmStatic
   public static final boolean unregister(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      TurretWreckVisualProviders var1 = INSTANCE;
      synchronized (var1) {
         int $i$a$_synchronized_TurretWreckVisualProviders$unregister$1 = 0;
         boolean var10000;
         if (!factories.unregister(id)) {
            var10000 = false;
         } else {
            int var3 = generation++;
            var10000 = true;
         }

         return var10000;
      }
   }

   @NotNull
   public final Set<Entry<ResourceLocation, TurretWreckVisualProviderFactory>> snapshot$superbwarfare() {
      return factories.snapshot().entrySet();
   }

   public final int generation$superbwarfare() {
      return generation;
   }

   @SubscribeEvent
   public static void __sub_onRegisterReloadListeners_1(@NotNull RegisterClientReloadListenersEvent event) {
      INSTANCE.onRegisterReloadListeners(event);
   }

   public final void onRegisterReloadListeners(@NotNull RegisterClientReloadListenersEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener)(_a0 -> TurretWreckVisualProviders.onRegisterReloadListeners$lambda$3((ResourceManager)_a0)));
   }

   // $VF: Extended synchronized range to monitorexit
   private static final void onRegisterReloadListeners$lambda$3(ResourceManager it) {
      TurretWreckVisualProviders var1 = INSTANCE;
      synchronized (var1) {
         int $i$a$_synchronized_TurretWreckVisualProviders$onRegisterReloadListeners$1$1 = 0;
         int var3 = generation++;
         Unit var5 = Unit.INSTANCE;
      }
   }
}
