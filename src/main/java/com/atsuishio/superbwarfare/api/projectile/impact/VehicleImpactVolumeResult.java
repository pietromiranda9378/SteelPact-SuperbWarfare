package com.atsuishio.superbwarfare.api.projectile.impact;

import java.util.Map;
import net.minecraft.resources.ResourceLocation;

public final class VehicleImpactVolumeResult {
   private static final VehicleImpactVolumeResult EMPTY = new VehicleImpactVolumeResult(Map.of());
   private final Map<ResourceLocation, VehicleImpactVolumeView> views;

   private VehicleImpactVolumeResult(Map<ResourceLocation, VehicleImpactVolumeView> views) {
      this.views = views;
   }

   static VehicleImpactVolumeResult of(Map<ResourceLocation, VehicleImpactVolumeView> views) {
      return views != null && !views.isEmpty() ? new VehicleImpactVolumeResult(views) : EMPTY;
   }

   public static VehicleImpactVolumeResult empty() {
      return EMPTY;
   }

   public boolean isEmpty() {
      return this.views.isEmpty();
   }

   public VehicleImpactVolumeView get(ResourceLocation providerId) {
      return providerId == null ? null : this.views.get(providerId);
   }

   public <T extends VehicleImpactVolumeView> T get(ResourceLocation providerId, Class<T> viewType) {
      VehicleImpactVolumeView view = this.get(providerId);
      return viewType != null && viewType.isInstance(view) ? viewType.cast(view) : null;
   }
}
