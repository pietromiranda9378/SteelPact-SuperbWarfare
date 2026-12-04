package com.atsuishio.superbwarfare.api.projectile.impact;

@FunctionalInterface
public interface VehicleImpactVolumeProvider {
   VehicleImpactVolumeView query(ProjectileImpactContext var1);
}
