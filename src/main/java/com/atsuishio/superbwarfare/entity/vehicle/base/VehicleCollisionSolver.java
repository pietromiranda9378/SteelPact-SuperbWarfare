package com.atsuishio.superbwarfare.entity.vehicle.base;

import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class VehicleCollisionSolver {
   @NotNull
   public static final VehicleCollisionSolver INSTANCE = new VehicleCollisionSolver();

   private VehicleCollisionSolver() {
   }

   @NotNull
   public final Vec3 collide(
      @NotNull Vec3 requested,
      @NotNull AABB bounds,
      boolean groundedForStepping,
      double stepHeight,
      @NotNull Function2<? super Vec3, ? super AABB, ? extends Vec3> resolve
   ) {
      Intrinsics.checkNotNullParameter(requested, "requested");
      Intrinsics.checkNotNullParameter(bounds, "bounds");
      Intrinsics.checkNotNullParameter(resolve, "resolve");
      if (requested.lengthSqr() == 0.0) {
         return requested;
      } else {
         Vec3 resolved = (Vec3)resolve.invoke(requested, bounds);
         boolean collidedX = requested.x != resolved.x;
         boolean collidedY = requested.y != resolved.y;
         boolean collidedZ = requested.z != resolved.z;
         boolean canStep = groundedForStepping || collidedY && requested.y < 0.0;
         if (!(stepHeight <= 0.0) && canStep && (collidedX || collidedZ)) {
            Vec3 step = (Vec3)resolve.invoke(new Vec3(requested.x, stepHeight, requested.z), bounds);
            Vec3 var10001 = new Vec3(0.0, stepHeight, 0.0);
            AABB var10002 = bounds.expandTowards(requested.x, 0.0, requested.z);
            Intrinsics.checkNotNullExpressionValue(var10002, "expandTowards(...)");
            Vec3 vertical = (Vec3)resolve.invoke(var10001, var10002);
            if (vertical.y < stepHeight) {
               var10001 = new Vec3(requested.x, 0.0, requested.z);
               var10002 = bounds.move(vertical);
               Intrinsics.checkNotNullExpressionValue(var10002, "move(...)");
               Vec3 horizontal = ((Vec3)resolve.invoke(var10001, var10002)).add(vertical);
               if (horizontal.horizontalDistanceSqr() > step.horizontalDistanceSqr()) {
                  step = horizontal;
               }
            }

            if (step.horizontalDistanceSqr() <= resolved.horizontalDistanceSqr()) {
               return resolved;
            } else {
               Vec3 var17 = new Vec3(0.0, -step.y + requested.y, 0.0);
               AABB var10003 = bounds.move(step);
               Intrinsics.checkNotNullExpressionValue(var10003, "move(...)");
               Vec3 var10000 = step.add((Vec3)resolve.invoke(var17, var10003));
               Intrinsics.checkNotNullExpressionValue(var10000, "add(...)");
               return var10000;
            }
         } else {
            return resolved;
         }
      }
   }
}
