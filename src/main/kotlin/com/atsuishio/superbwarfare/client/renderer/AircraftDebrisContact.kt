package com.atsuishio.superbwarfare.client.renderer

import com.atsuishio.superbwarfare.client.renderer.AircraftDebrisMotion.Contact
import java.util.ArrayList
import net.minecraft.core.Direction
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import org.joml.Quaternionf
import org.joml.Vector3f

internal object AircraftDebrisContact {
   public fun relaxedSweep(from: Vec3, to: Vec3, probe: Double = 1.0, clip: (Vec3, Vec3) -> BlockHitResult?): Contact? {
      val lift: Vec3 = Vec3(0.0, 0.185, 0.0)
      var var10001: Vec3 = from.add(lift)
      val var10002: Vec3 = to.add(lift)
      var var10000: AircraftDebrisMotion.Contact = this.sweep(var10001, var10002, probe, clip)
      if (var10000 == null) {
         return null
      } else {
         if (var10000.getNormal().y > 0.5) {
            var10000 = var10000
         } else {
            var10001 = var10000.getPosition().subtract(lift)
            var10000 = AircraftDebrisMotion.Contact.copy$default(var10000, var10001, null, null, null, 14, null)
         }

         return var10000
      }
   }

   public fun sweep(from: Vec3, to: Vec3, probe: Double = 1.0, clip: (Vec3, Vec3) -> BlockHitResult?): Contact? {
      val var10000: BlockHitResult = clip.invoke(from, to) as BlockHitResult
      if (var10000 == null) {
         return null
      } else if (var10000.isInside()) {
         val var10001: Vec3 = from.add(0.0, RangesKt.coerceAtLeast(probe, 0.5), 0.0)
         var var11: Vec3 = from.add(0.0, -0.003, 0.0)
         val var10: BlockHitResult = clip.invoke(var10001, var11) as BlockHitResult
         if (var10 != null && !var10.isInside() && var10.getDirection() === Direction.UP) {
            var11 = var10.getLocation()
            return AircraftDebrisMotion.Contact(var11, Vec3(0.0, 1.0, 0.0), var10.getLocation(), 0.0)
         } else {
            return null
         }
      } else {
         val delta: Vec3 = to.subtract(from)
         val fraction: Double = if (delta.lengthSqr() > 1.0E-18)
            RangesKt.coerceIn(var10000.getLocation().subtract(from).dot(delta) / delta.lengthSqr(), 0.0, 1.0)
            else
            0.0
         val var10002: Vec3 = var10000.getLocation()
         val var10003: Vec3 = Vec3.atLowerCornerOf(var10000.getDirection().getNormal())
         return AircraftDebrisMotion.Contact(var10002, var10003, var10000.getLocation(), fraction)
      }
   }

   public fun surface(from: Vec3, depth: Double, clip: (Vec3, Vec3) -> BlockHitResult?): Double? {
      val var10002: Vec3 = from.add(0.0, -depth, 0.0)
      val var10000: BlockHitResult = clip.invoke(from, var10002) as BlockHitResult
      if (var10000 == null) {
         return null
      } else if (var10000.isInside()) {
         return java.lang.Double.NEGATIVE_INFINITY
      } else {
         return if (var10000.getDirection() === Direction.UP) var10000.getLocation().y else null
      }
   }

   public fun separation(a: Vec3, aq: Quaternionf, ah: Vec3, b: Vec3, bq: Quaternionf, bh: Vec3, tolerance: Double = 0.0): Vec3? {
      val var10000: Double = a.distanceToSqr(b)
      val ba: Double = ah.length() + bh.length()
      if (var10000 > ba * ba) {
         return null
      } else {
         val aa: java.util.List = separation$axes(aq)
         val var39: java.util.List = separation$axes(bq)
         val delta: Vec3 = a.subtract(b)
         var var40: Double = java.lang.Double.POSITIVE_INFINITY
         var normal: Vec3 = Vec3.ZERO
         val var46: java.util.Collection = CollectionsKt.plus(aa, var39)
         val candidate: java.lang.Iterable = aa
         val `destination$iv$iv`: java.util.Collection = ArrayList()

         for (Object element$iv$iv : candidate) {
            val `list$iv$iv`: Vec3 = `element$iv$iv` as Vec3
            val `$this$map$iv`: java.lang.Iterable = var39
            val `destination$iv$ivx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var39, 10))

            for (Object item$iv$iv : $this$map$iv) {
               `destination$iv$ivx`.add(`list$iv$iv`.cross(`item$iv$iv` as Vec3))
            }

            CollectionsKt.addAll(`destination$iv$iv`, `destination$iv$ivx` as java.util.List)
         }

         for (Vec3 candidatex : CollectionsKt.plus(
            CollectionsKt.plus(var46, (java.util.List)destination$iv$iv), CollectionsKt.listOf(new Vec3[]{Vec3(1.0, 0.0, 0.0), Vec3(0.0, 0.0, 1.0)})
         )) {
            if (!(candidatex.lengthSqr() < 1.0E-10)) {
               val var43: Vec3 = candidatex.normalize()
               val overlap: Double = separation$extent(var43, aa, ah) + separation$extent(var43, var39, bh) - Math.abs(delta.dot(var43))
               if (overlap <= 1.0E-6) {
                  return null
               }

               if (Math.abs(var43.y) < 1.0E-6 && overlap < var40) {
                  var40 = overlap
                  normal = var43.scale(if (delta.dot(var43) < 0.0) -1.0 else 1.0)
               }
            }
         }

         return if (!(var40 <= tolerance) && !(normal == Vec3.ZERO)) normal.scale(var40 - tolerance + 0.002) else null
      }
   }

   @JvmStatic
   fun `separation$axes`(q: Quaternionf): MutableList<Vec3> {
      val var11: java.lang.Iterable = CollectionsKt.listOf(
         new Vector3f[]{Vector3f(1.0F, 0.0F, 0.0F), Vector3f(0.0F, 1.0F, 0.0F), Vector3f(0.0F, 0.0F, 1.0F)}
      )
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var11, 10))

      for (Object item$iv$iv : var11) {
         val it: Vector3f = `item$iv$iv` as Vector3f
         q.transform(`item$iv$iv` as Vector3f)
         `destination$iv$iv`.add(Vec3(it.x.toDouble(), it.y.toDouble(), it.z.toDouble()))
      }

      return `destination$iv$iv` as MutableList<Vec3>
   }

   @JvmStatic
   fun `separation$extent`(axis: Vec3, basis: MutableList<Vec3>, half: Vec3): Double {
      return Math.abs(axis.dot(basis.get(0) as Vec3)) * half.x
         + Math.abs(axis.dot(basis.get(1) as Vec3)) * half.y
         + Math.abs(axis.dot(basis.get(2) as Vec3)) * half.z
   }
}
