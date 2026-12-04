package com.atsuishio.superbwarfare.client.renderer.projectile

import java.util.concurrent.ConcurrentHashMap
import net.minecraft.resources.ResourceLocation

public object ProjectileVisualProviders {
   private final val factories: ConcurrentHashMap<ResourceLocation, ProjectileVisualProviderFactory> = ConcurrentHashMap()

   @JvmStatic
   public fun register(id: ResourceLocation, factory: ProjectileVisualProviderFactory) {
      factories.put(id, factory)
   }

   @JvmStatic
   public fun unregister(id: ResourceLocation) {
      factories.remove(id)
   }

   internal fun factory(id: ResourceLocation): ProjectileVisualProviderFactory? {
      return factories.get(id)
   }
}
