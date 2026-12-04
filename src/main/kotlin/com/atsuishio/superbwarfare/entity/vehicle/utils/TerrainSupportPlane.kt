package com.atsuishio.superbwarfare.entity.vehicle.utils

import java.util.NoSuchElementException
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4d
import org.joml.Vector3d

public object TerrainSupportPlane {
   public fun groundBias(contacts: List<Pair<Vec3, Double>>, pitch: Double, roll: Double, pivot: Double): Double {
      if (contacts.size() < 3) {
         return 0.0
      } else {
         val transform: Matrix4d = Matrix4d()
            .translate(0.0, pivot, 0.0)
            .rotateX(Math.toRadians(pitch))
            .rotateZ(Math.toRadians(roll))
            .translate(0.0, -pivot, 0.0)
         val upY: Double = transform.transformDirection(Vector3d(0.0, 1.0, 0.0)).y
         if (upY < 0.35) {
            return 0.0
         } else {
            val var11: java.util.Iterator = contacts.iterator()
            if (!var11.hasNext()) {
               throw NoSuchElementException()
            } else {
               val var12: Pair = var11.next() as Pair
               val local: Vec3 = var12.component1() as Vec3
               var var18: Double = (
                     (var12.component2() as java.lang.Number).doubleValue() - transform.transformPosition(Vector3d(local.x, local.y, local.z)).y
                  )
                  / upY

               while (var11.hasNext()) {
                  val var27: Pair = var11.next() as Pair
                  val localx: Vec3 = var27.component1() as Vec3
                  var18 = Math.max(
                     var18,
                     ((var27.component2() as java.lang.Number).doubleValue() - transform.transformPosition(Vector3d(localx.x, localx.y, localx.z)).y) / upY
                  )
               }

               return RangesKt.coerceIn(var18, -0.75, 0.75)
            }
         }
      }
   }

   public fun fit(points: List<Vec3>): Vec3? {
      if (points.size() >= 3) {
         val x: java.lang.Iterable = points
         var var54: Boolean
         if (points is java.util.Collection && (points as java.util.Collection).isEmpty()) {
            var54 = false
         } else {
            val y: java.util.Iterator = x.iterator()

            while (true) {
               if (!y.hasNext()) {
                  var54 = false
                  break
               }

               label95: {
                  val z: Vec3 = y.next() as Vec3
                  var xx: Double = z.x
                  if (!java.lang.Double.isInfinite(z.x) && !java.lang.Double.isNaN(xx)) {
                     xx = z.y
                     if (!java.lang.Double.isInfinite(z.y) && !java.lang.Double.isNaN(xx)) {
                        xx = z.z
                        if (!java.lang.Double.isInfinite(z.z) && !java.lang.Double.isNaN(xx)) {
                           var54 = false
                           break label95
                        }
                     }
                  }

                  var54 = true
               }

               if (var54) {
                  var54 = true
                  break
               }
            }
         }

         if (!var54) {
            val var31: java.lang.Iterable = points
            var var33: Double = 0.0

            for (Object var40 : var31) {
               var33 += (var40 as Vec3).x
            }

            val var30: Double = var33 / points.size()
            val var34: java.lang.Iterable = points
            var var37: Double = 0.0

            for (Object var45 : var34) {
               var37 += (var45 as Vec3).y
            }

            val var32: Double = var37 / points.size()
            val var41: java.lang.Iterable = points
            var var44: Double = 0.0

            for (Object var48 : var41) {
               var44 += (var48 as Vec3).z
            }

            val var35: Double = var44 / points.size()
            var var42: Double = 0.0
            var var46: Double = 0.0
            var var49: Double = 0.0
            var var50: Double = 0.0
            var zy: Double = 0.0

            for (Vec3 p : points) {
               val dx: Double = p.x - var30
               val dy: Double = p.y - var32
               val dz: Double = p.z - var35
               var42 += dx * dx
               var46 += dz * dz
               var49 += dx * dz
               var50 += dx * dy
               zy += dz * dy
            }

            val var51: Double = var42 * var46 - var49 * var49
            if (Math.abs(var42 * var46 - var49 * var49) < 1.0E-9) {
               return null
            }

            return Vec3((var50 * var46 - zy * var49) / var51, 0.0, (zy * var42 - var50 * var49) / var51)
         }
      }

      return null
   }
}
