package com.atsuishio.superbwarfare.api.projectile.impact;

import com.atsuishio.superbwarfare.Mod;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentSkipListMap;
import net.minecraft.resources.ResourceLocation;

public final class VehicleImpactVolumes {
   private static final Map<String, VehicleImpactVolumes.RegisteredProvider> PROVIDERS = new ConcurrentSkipListMap<>();

   private VehicleImpactVolumes() {
   }

   public static void register(ResourceLocation id, VehicleImpactVolumeProvider provider) {
      ResourceLocation checkedId = Objects.requireNonNull(id, "id");
      PROVIDERS.put(checkedId.toString(), new VehicleImpactVolumes.RegisteredProvider(checkedId, Objects.requireNonNull(provider, "provider")));
   }

   public static void unregister(ResourceLocation id) {
      if (id != null) {
         PROVIDERS.remove(id.toString());
      }
   }

   public static VehicleImpactVolumeResult query(ProjectileImpactContext context) {
      Objects.requireNonNull(context, "context");
      if (context.getKind() == ProjectileImpactContext.Kind.ENTITY && !context.getProjectile().level().isClientSide) {
         Map<ResourceLocation, VehicleImpactVolumeView> views = null;

         for (VehicleImpactVolumes.RegisteredProvider registered : PROVIDERS.values()) {
            try {
               VehicleImpactVolumeView view = registered.provider.query(context);
               if (view != null) {
                  if (views == null) {
                     views = new LinkedHashMap<>();
                  }

                  views.put(registered.id, view);
               }
            } catch (RuntimeException var5) {
               Mod.LOGGER.warn("Vehicle impact-volume provider {} failed for target {}", registered.id, context.getTarget(), var5);
            }
         }

         return VehicleImpactVolumeResult.of(views);
      } else {
         return VehicleImpactVolumeResult.empty();
      }
   }

   static ProjectileImpactContext attach(ProjectileImpactContext context) {
      VehicleImpactVolumeResult result = query(context);
      return result.isEmpty() ? context : context.withVehicleImpactVolumes(result);
   }

   private record RegisteredProvider(ResourceLocation id, VehicleImpactVolumeProvider provider) {
   }
}
