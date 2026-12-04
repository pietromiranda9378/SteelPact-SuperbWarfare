package com.atsuishio.superbwarfare.client.renderer.vehicle

import com.atsuishio.superbwarfare.api.internal.OrderedProviderRegistry
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.PreparableReloadListener
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net/minecraftforge/fml/common/Mod.EventBusSubscriber.Bus

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare", bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD)
public object VehicleRenderBackends {
   private final val providers: OrderedProviderRegistry<ResourceLocation, VehicleRenderBackendProvider> = OrderedProviderRegistry()
   private final var generation: Int

   @JvmStatic
   public fun register(id: ResourceLocation, provider: VehicleRenderBackendProvider) {
      synchronized (INSTANCE) {
         providers.register(id, provider)
         val var4: Int = generation++
      }
   }

   @JvmStatic
   public fun unregister(id: ResourceLocation): Boolean {
      synchronized (INSTANCE) {
         val removed: Boolean = providers.unregister(id)
         if (removed) {
            val var4: Int = generation++
         }

         return removed
      }
   }

   internal fun provider(id: ResourceLocation): VehicleRenderBackendProvider? {
      return providers.get(id)
   }

   internal fun generation(): Int {
      return generation
   }

   @SubscribeEvent
   public fun onRegisterReloadListeners(event: RegisterClientReloadListenersEvent) {
      event.registerReloadListener((VehicleRenderBackends::onRegisterReloadListeners$lambda$2) as PreparableReloadListener)
   }

   private fun invalidateInstances() {
      synchronized (this) {
         val var3: Int = generation++
      }
   }

   @JvmStatic
   fun `onRegisterReloadListeners$lambda$2`(it: ResourceManager) {
      INSTANCE.invalidateInstances()
   }
}
