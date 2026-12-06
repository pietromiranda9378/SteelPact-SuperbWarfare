package com.atsuishio.superbwarfare.client.input;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public final class AircraftCollisionPicking {
   private static final ThreadLocal<AircraftCollisionPicking.UiPickScope> UI_PICK = ThreadLocal.withInitial(AircraftCollisionPicking.UiPickScope::new);

   private AircraftCollisionPicking() {
   }

   public static void beginUiPick(float partialTicks) {
      UI_PICK.get().begin(partialTicks);
   }

   public static void endUiPick() {
      UI_PICK.get().end();
   }

   public static boolean isUiPickActive() {
      return UI_PICK.get().isActive();
   }

   @Nullable
   public static EntityHitResult pickInUiScope(Entity viewer, Vec3 start, Vec3 end, AABB queryBounds, Predicate<Entity> filter, double maxDistanceSquared) {
      AircraftCollisionPicking.UiPickScope scope = UI_PICK.get();
      float partialTicks = scope.enter();
      boolean completed = false;

      EntityHitResult var11;
      try {
         EntityHitResult hit = pick(viewer, start, end, queryBounds, filter, maxDistanceSquared, partialTicks);
         completed = true;
         var11 = hit;
      } finally {
         scope.leave(completed);
      }

      return var11;
   }

   @Nullable
   public static EntityHitResult pick(
      Entity viewer, Vec3 start, Vec3 end, AABB queryBounds, Predicate<Entity> filter, double maxDistanceSquared, float partialTicks
   ) {
      EntityHitResult nearest = ProjectileUtil.getEntityHitResult(
         viewer, start, end, queryBounds, entityx -> filter.test(entityx) && !hasPhysicalParts(entityx, partialTicks), maxDistanceSquared
      );

      for (Entity entity : viewer.level().getEntities(viewer, queryBounds.inflate(8.0), filter)) {
         if (entity instanceof VehicleEntity vehicle
            && hasPhysicalParts(vehicle, partialTicks)
            && !vehicle.getPassengers().contains(viewer)
            && (vehicle.getRootVehicle() != viewer.getRootVehicle() || vehicle.canRiderInteract())) {
            nearest = nearer(start, nearest, vehicle.clipPhysicalCollision(start, end, partialTicks), maxDistanceSquared);
         }
      }

      return nearest;
   }

   private static boolean hasPhysicalParts(Entity entity, float partialTicks) {
      return entity instanceof VehicleEntity vehicle && vehicle.getAircraftCollisionSnapshot(partialTicks) != null;
   }

   @Nullable
   static EntityHitResult nearer(Vec3 start, @Nullable EntityHitResult current, @Nullable EntityHitResult candidate, double maxDistanceSquared) {
      if (candidate == null) {
         return current;
      } else {
         double distance = start.distanceToSqr(candidate.getLocation());
         if (Double.isFinite(distance) && !(distance > maxDistanceSquared)) {
            return current != null && !(distance < start.distanceToSqr(current.getLocation())) ? current : candidate;
         } else {
            return current;
         }
      }
   }

   static final class UiPickScope {
      private boolean active;
      private boolean resolving;
      private float partialTicks;

      void begin(float partialTicks) {
         this.active = Float.isFinite(partialTicks);
         this.resolving = false;
         this.partialTicks = partialTicks;
      }

      void end() {
         this.active = false;
         this.resolving = false;
      }

      boolean isActive() {
         return this.active && !this.resolving;
      }

      float enter() {
         this.resolving = true;
         return this.partialTicks;
      }

      void leave(boolean completed) {
         this.resolving = false;
         if (!completed) {
            this.active = false;
         }
      }
   }
}
