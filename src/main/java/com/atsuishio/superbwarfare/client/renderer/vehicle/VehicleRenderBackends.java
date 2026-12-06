package com.atsuishio.superbwarfare.client.renderer.vehicle;

import com.atsuishio.superbwarfare.api.internal.OrderedProviderRegistry;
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
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare", bus = Bus.MOD)
public final class VehicleRenderBackends {
   @NotNull
   public static final VehicleRenderBackends INSTANCE = new VehicleRenderBackends();
   @NotNull
   private static final OrderedProviderRegistry<ResourceLocation, VehicleRenderBackendProvider> providers = new OrderedProviderRegistry<>();
   private static volatile int generation;

   private VehicleRenderBackends() {
   }

   // $VF: Extended synchronized range to monitorexit
   @JvmStatic
   public static final void register(@NotNull ResourceLocation id, @NotNull VehicleRenderBackendProvider provider) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(provider, "provider");
      VehicleRenderBackends var2 = INSTANCE;
      synchronized (var2) {
         int $i$a$_synchronized_VehicleRenderBackends$register$1 = 0;
         providers.register(id, provider);
         int var4 = generation++;
      }
   }

   // $VF: Extended synchronized range to monitorexit
   @JvmStatic
   public static final boolean unregister(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      VehicleRenderBackends var1 = INSTANCE;
      synchronized (var1) {
         int $i$a$_synchronized_VehicleRenderBackends$unregister$1 = 0;
         boolean removed = providers.unregister(id);
         if (removed) {
            int var4 = generation++;
         }

         return removed;
      }
   }

   @Nullable
   public final VehicleRenderBackendProvider provider$superbwarfare(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return providers.get(id);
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
      event.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener)(_a0 -> VehicleRenderBackends.onRegisterReloadListeners$lambda$2((ResourceManager)_a0)));
   }

   // $VF: Extended synchronized range to monitorexit
   private final void invalidateInstances() {
      synchronized (this) {
         int $i$a$_synchronized_VehicleRenderBackends$invalidateInstances$1 = 0;
         int var3 = generation++;
      }
   }

   private static final void onRegisterReloadListeners$lambda$2(ResourceManager it) {
      INSTANCE.invalidateInstances();
   }
}
