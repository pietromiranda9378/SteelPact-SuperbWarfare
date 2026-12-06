package com.atsuishio.superbwarfare.api.projectile.impact;

import com.atsuishio.superbwarfare.api.projectile.PairedGunImpact;
import com.mojang.logging.LogUtils;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.slf4j.Logger;

public final class ProjectileImpactPresentations {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Map<String, ProjectileImpactPresentationProvider> PROVIDERS = new ConcurrentSkipListMap<>();
   private static final Map<String, Predicate<Entity>> MATERIAL_AUDIO_OWNERS = new ConcurrentSkipListMap<>();

   private ProjectileImpactPresentations() {
   }

   public static void register(ResourceLocation id, ProjectileImpactPresentationProvider provider) {
      PROVIDERS.put(Objects.requireNonNull(id, "id").toString(), Objects.requireNonNull(provider, "provider"));
   }

   public static void unregister(ResourceLocation id) {
      if (id != null) {
         PROVIDERS.remove(id.toString());
         MATERIAL_AUDIO_OWNERS.remove(id.toString());
      }
   }

   public static void registerMaterialAudioOwner(ResourceLocation id, Predicate<Entity> owns) {
      MATERIAL_AUDIO_OWNERS.put(Objects.requireNonNull(id, "id").toString(), Objects.requireNonNull(owns, "owns"));
   }

   public static boolean ownsMaterialAudio(Entity projectile) {
      if (projectile == null) {
         return false;
      } else if (PairedGunImpact.isAdditional(projectile)) {
         return true;
      } else {
         for (Predicate<Entity> owner : MATERIAL_AUDIO_OWNERS.values()) {
            try {
               if (owner.test(projectile)) {
                  return true;
               }
            } catch (RuntimeException var4) {
               LOGGER.debug("Material audio owner failed for {}", projectile, var4);
            }
         }

         return false;
      }
   }

   static boolean dispatch(ProjectileImpactContext context, ProjectileImpactResult result) {
      Objects.requireNonNull(context, "context");
      Objects.requireNonNull(result, "result");
      if (!context.getProjectile().level().isClientSide() && !PairedGunImpact.isAdditional(context.getProjectile())) {
         for (Entry<String, ProjectileImpactPresentationProvider> entry : PROVIDERS.entrySet()) {
            try {
               if (entry.getValue().present(context, result)) {
                  return true;
               }
            } catch (RuntimeException var5) {
               LOGGER.warn("Projectile impact presentation provider {} failed for {}", new Object[]{entry.getKey(), context.getProjectile(), var5});
            }
         }

         return false;
      } else {
         return false;
      }
   }
}
