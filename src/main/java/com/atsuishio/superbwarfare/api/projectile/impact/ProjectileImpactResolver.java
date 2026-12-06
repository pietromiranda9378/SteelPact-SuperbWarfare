package com.atsuishio.superbwarfare.api.projectile.impact;

import com.atsuishio.superbwarfare.api.aircraft.AircraftProjectileDamage;
import com.atsuishio.superbwarfare.api.vehicle.damage.LightPlatformProjectileDamage;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.mixin.OBBHitter;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentSkipListMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;

public final class ProjectileImpactResolver {
   private static final Map<String, ProjectileImpactHandler> HANDLERS = new ConcurrentSkipListMap<>();

   private ProjectileImpactResolver() {
   }

   public static void register(ResourceLocation id, ProjectileImpactHandler handler) {
      HANDLERS.put(Objects.requireNonNull(id, "id").toString(), Objects.requireNonNull(handler, "handler"));
   }

   public static void unregister(ResourceLocation id) {
      if (id != null) {
         HANDLERS.remove(id.toString());
      }
   }

   public static ProjectileImpactResult resolve(ProjectileImpactContext context) {
      Objects.requireNonNull(context, "context");
      if (context.getProjectile().level().isClientSide()) {
         return ProjectileImpactResult.defaultResult();
      } else {
         if (EliteDiagnostics.isEnabled(context.getProjectile().level())) {
            Projectile projectile = context.getProjectile();
            Entity subject = (Entity)(context.getTarget() == null ? projectile : context.getTarget());
            EliteDiagnostics.record(
               subject,
               "hitreg",
               "impact_dispatch",
               "projectile",
               projectile.getUUID(),
               "owner",
               context.getOwner() == null ? null : context.getOwner().getUUID(),
               "kind",
               context.getKind(),
               "point",
               context.getHitVec(),
               "incoming_velocity",
               context.getIncomingVelocity(),
               "contact",
               OBBHitter.getInstance(projectile).sbw$getProjectileContact(),
               "block",
               context.getBlockPos()
            );
         }

         ProjectileImpactResult lightPlatform = LightPlatformProjectileDamage.resolve(context);
         if (lightPlatform != null) {
            return lightPlatform;
         } else {
            ProjectileImpactResult aircraft = AircraftProjectileDamage.resolve(context);
            if (aircraft != null) {
               return aircraft;
            } else {
               ProjectileImpactContext resolvedContext = VehicleImpactVolumes.attach(context);
               ProjectileImpactResult resolvedResult = ProjectileImpactResult.defaultResult();

               for (ProjectileImpactHandler handler : HANDLERS.values()) {
                  ProjectileImpactResult result = handler.resolve(resolvedContext);
                  if (result != null && result.hasOverrides()) {
                     resolvedResult = result;
                     break;
                  }
               }

               ProjectileImpactPresentations.dispatch(resolvedContext, resolvedResult);
               return resolvedResult;
            }
         }
      }
   }
}
