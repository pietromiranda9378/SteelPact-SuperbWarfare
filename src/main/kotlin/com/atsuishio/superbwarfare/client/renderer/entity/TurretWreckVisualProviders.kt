package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.api.internal.OrderedProviderRegistry
import kotlin.collections.Map.Entry
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.PreparableReloadListener
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net/minecraftforge/fml/common/Mod.EventBusSubscriber.Bus

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare", bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD)
public object TurretWreckVisualProviders {
   private final val factories: OrderedProviderRegistry<ResourceLocation, TurretWreckVisualProviderFactory> = OrderedProviderRegistry()
   private final var generation: Int

   @JvmStatic
   public fun register(id: ResourceLocation, factory: TurretWreckVisualProviderFactory) {
      synchronized (INSTANCE) {
         factories.register(id, factory)
         val var4: Int = generation++
      }
   }

   @JvmStatic
   public fun unregister(id: ResourceLocation): Boolean {
      synchronized (INSTANCE) {
         val var10000: Boolean
         if (!factories.unregister(id)) {
            var10000 = false
         } else {
            val var3: Int = generation++
            var10000 = true
         }

         return var10000
      }
   }

   internal fun snapshot(): Set<Entry<ResourceLocation, TurretWreckVisualProviderFactory>> {
      return factories.snapshot().entrySet()
   }

   internal fun generation(): Int {
      return generation
   }

   @SubscribeEvent
   public fun onRegisterReloadListeners(event: RegisterClientReloadListenersEvent) {
      event.registerReloadListener((TurretWreckVisualProviders::onRegisterReloadListeners$lambda$3) as PreparableReloadListener)
   }

   // $VF: Extended synchronized range to monitorexit
   @JvmStatic
   fun `onRegisterReloadListeners$lambda$3`(it: ResourceManager) {
      synchronized (INSTANCE) {
         val var3: Int = generation++
      }
   }
}
