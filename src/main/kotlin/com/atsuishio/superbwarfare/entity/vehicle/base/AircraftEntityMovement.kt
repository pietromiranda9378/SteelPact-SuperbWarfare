package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep
import com.atsuishio.superbwarfare.tools.OBB
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3

internal object AircraftEntityMovement {
   public fun resolve(requested: Vec3, bounds: AABB, parts: List<OBB>, nativeCollision: (Vec3, AABB) -> Vec3): Vec3 {
      var current: AABB = bounds
      val admitted: DoubleArray = new double[]{requested.x, requested.y, requested.z}

      val var10000: IntArray
      for (int axis : var10000) {
         if (admitted[axis] != 0.0) {
            var amount: Double = this.component(nativeCollision.invoke(this.vector(axis, admitted[axis]), current) as Vec3, axis)

            for (OBB part : parts) {
               val movement: Vec3 = this.vector(axis, amount)
               val var22: FixedWingContactSweep.Body = FixedWingContactSweep.Body(part)
               val var10001: Vec3 = movement.reverse()
               val var23: FixedWingContactSweep.Contact = var22.sweep(var10001, current)
               if (var23 != null) {
                  if (!(movement.dot(var23.getNormal().reverse()) >= -1.0E-10)) {
                     amount *= var23.getFraction()
                  }
               }
            }

            admitted[axis] = amount
            current = current.move(this.vector(axis, amount))
         }
      }

      return Vec3(admitted[0], admitted[1], admitted[2])
   }

   private fun vector(axis: Int, value: Double): Vec3 {
      var var10000: Vec3
      switch (axis) {
         case 0:
            var10000 = Vec3(value, 0.0, 0.0)
            break
         case 1:
            var10000 = Vec3(0.0, value, 0.0)
            break
         default:
            var10000 = Vec3(0.0, 0.0, value)
      }

      return var10000
   }

   private fun component(value: Vec3, axis: Int): Double {
      var var10000: Double
      switch (axis) {
         case 0:
            var10000 = value.x
            break
         case 1:
            var10000 = value.y
            break
         default:
            var10000 = value.z
      }

      return var10000
   }
}
