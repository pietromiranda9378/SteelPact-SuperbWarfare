package com.atsuishio.superbwarfare.entity.vehicle.base

import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3

internal object VehicleCollisionSolver {
   public fun collide(requested: Vec3, bounds: AABB, groundedForStepping: Boolean, stepHeight: Double, resolve: (Vec3, AABB) -> Vec3): Vec3 {
      if (requested.lengthSqr() == 0.0) {
         return requested
      } else {
         val resolved: Vec3 = resolve.invoke(requested, bounds) as Vec3
         if (!(stepHeight <= 0.0)
            && (groundedForStepping || requested.y != resolved.y && requested.y < 0.0)
            && (requested.x != resolved.x || requested.z != resolved.z)) {
            var step: Vec3 = resolve.invoke(Vec3(requested.x, stepHeight, requested.z), bounds) as Vec3
            var var10001: Vec3 = Vec3(0.0, stepHeight, 0.0)
            var var10002: AABB = bounds.expandTowards(requested.x, 0.0, requested.z)
            val vertical: Vec3 = resolve.invoke(var10001, var10002) as Vec3
            if (vertical.y < stepHeight) {
               var10001 = Vec3(requested.x, 0.0, requested.z)
               var10002 = bounds.move(vertical)
               val horizontal: Vec3 = (resolve.invoke(var10001, var10002) as Vec3).add(vertical)
               if (horizontal.horizontalDistanceSqr() > step.horizontalDistanceSqr()) {
                  step = horizontal
               }
            }

            if (step.horizontalDistanceSqr() <= resolved.horizontalDistanceSqr()) {
               return resolved
            } else {
               val var17: Vec3 = Vec3(0.0, -step.y + requested.y, 0.0)
               val var10003: AABB = bounds.move(step)
               val var10000: Vec3 = step.add(resolve.invoke(var17, var10003) as Vec3)
               return var10000
            }
         } else {
            return resolved
         }
      }
   }
}
