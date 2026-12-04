package com.atsuishio.superbwarfare.client.renderer.vehicle

import java.util.ArrayList
import java.util.HashSet

public class TrackBeltPath private constructor(segZ0: FloatArray,
   segY0: FloatArray,
   segZ1: FloatArray,
   segY1: FloatArray,
   start: FloatArray,
   length: Float,
   touched: IntArray
) {
   private final val segZ0: FloatArray
   private final val segY0: FloatArray
   private final val segZ1: FloatArray
   private final val segY1: FloatArray
   private final val start: FloatArray
   public final val length: Float
   public final val touched: IntArray

   public final val segments: Int
      public final get() {
         return this.segZ0.length
      }


   init {
      this.segZ0 = segZ0
      this.segY0 = segY0
      this.segZ1 = segZ1
      this.segY1 = segY1
      this.start = start
      this.length = length
      this.touched = touched
   }

   public fun pointInto(distance: Float, out: FloatArray, offset: Int) {
      var d: Float = distance % this.length
      if (distance % this.length < 0.0F) {
         d += this.length
      }

      var low: Int = 0
      var high: Int = this.segZ0.length - 1

      while (low < high) {
         val segLength: Int = low + high + 1 ushr 1
         if (this.start[low + high + 1 ushr 1] <= d) {
            low = segLength
         } else {
            high = segLength - 1
         }
      }

      val t: Float = if ((if (low + 1 < this.start.length) this.start[low + 1] else this.length) - this.start[low] > 1.0E-6F)
         RangesKt.coerceIn((d - this.start[low]) / ((if (low + 1 < this.start.length) this.start[low + 1] else this.length) - this.start[low]), 0.0F, 1.0F)
         else
         0.0F
      out[offset] = this.segZ0[low] + (this.segZ1[low] - this.segZ0[low]) * t
      out[offset + 1] = this.segY0[low] + (this.segY1[low] - this.segY0[low]) * t
   }

      public companion object {
      private const val ARC_STEP: Float

      public fun fromWheels(z: FloatArray, y: FloatArray, radii: FloatArray, ordered: Boolean): TrackBeltPath? {
         val n: Int = z.length
         if (y.length != z.length || radii.length != z.length) {
            throw IllegalArgumentException("Failed requirement.".toString())
         } else {
            val loop: java.lang.Iterable = RangesKt.until(0, n) as java.lang.Iterable
            val `destination$iv$iv`: java.util.Collection = ArrayList()

            for (Object element$iv$iv : $this$filter$iv) {
               val it: Int = (`element$iv$iv` as java.lang.Number).intValue()
               if (!java.lang.Float.isInfinite(z[it])
                  && !java.lang.Float.isNaN(z[it])
                  && !java.lang.Float.isInfinite(y[it])
                  && !java.lang.Float.isNaN(y[it])
                  && !java.lang.Float.isInfinite(radii[it])
                  && !java.lang.Float.isNaN(radii[it])
                  && radii[it] > 0.0F) {
                  `destination$iv$iv`.add(`element$iv$iv`)
               }
            }

            val usable: java.util.List = `destination$iv$iv` as java.util.List
            if ((`destination$iv$iv` as java.util.List).size() < 2) {
               return null
            } else {
               val var17: java.util.List = if (ordered) this.orientClockwise(usable, z, y) else this.hull(usable, z, y, radii)
               return if (var17.size() < 2) null else this.build(var17, z, y, radii)
            }
         }
      }

      private fun orientClockwise(order: List<Int>, z: FloatArray, y: FloatArray): List<Int> {
         var area: Double = 0.0
         var k: Int = 0

         for (int var7 = order.size(); k < var7; k++) {
            val a: Int = (order.get(k) as java.lang.Number).intValue()
            val b: Int = (order.get((k + 1) % order.size()) as java.lang.Number).intValue()
            area += (z[b] - z[a]).toDouble() * (y[b] + y[a])
         }

         return if (area >= 0.0) order else CollectionsKt.reversed(order)
      }

      private fun hull(ids: List<Int>, z: FloatArray, y: FloatArray, r: FloatArray): List<Int> {
         val samples: Int = 72
         val points: ArrayList = ArrayList(ids.size() * 72)
         val lower: java.util.Iterator = ids.iterator()

         while (lower.hasNext()) {
            val upper: Int = (lower.next() as java.lang.Number).intValue()

            for (int k = 0; k < samples; k++) {
               points.add(
                  Triple(
                     z.toDouble()[upper] + r.toDouble()[upper] * Math.cos((Math.PI * 2) * ccw.toDouble() / samples.toDouble()),
                     y.toDouble()[upper] + r.toDouble()[upper] * Math.sin((Math.PI * 2) * ccw.toDouble() / samples.toDouble()),
                     upper
                  )
               )
            }
         }

         CollectionsKt.sortWith(points, new TrackBeltPath$Companion$hull$$inlined$thenBy$1(new TrackBeltPath$Companion$hull$$inlined$compareBy$1()))
         val var24: ArrayList = ArrayList()
         var var44: java.util.Iterator = points.iterator()
         val var25: java.util.Iterator = var44

         while (var25.hasNext()) {
            var44 = (java.util.Iterator)var25.next()
            val var27: Triple = var44 as Triple

            while (lower.size() >= 2) {
               var44 = (java.util.Iterator)var24.get(var24.size() - 2)
               val var47: Triple = var44 as Triple
               val var10001: Any = var24.get(var24.size() - 1)
               if (!(hull$cross(var47, var10001 as Triple<java.lang.Double, java.lang.Double, Integer>, var27) <= 0.0)) {
                  break
               }

               var24.remove(var24.size() - 1)
            }

            var24.add(var27)
         }

         val var26: ArrayList = ArrayList()

         for (Triple p : CollectionsKt.asReversedMutable(points)) {
            while (upper.size() >= 2) {
               var44 = (java.util.Iterator)var26.get(var26.size() - 2)
               val var49: Triple = var44 as Triple
               val var51: Any = var26.get(var26.size() - 1)
               if (!(hull$cross(var49, var51 as Triple<java.lang.Double, java.lang.Double, Integer>, var30) <= 0.0)) {
                  break
               }

               var26.remove(var26.size() - 1)
            }

            var26.add(var30)
         }

         val var29: java.util.List = CollectionsKt.plus(CollectionsKt.dropLast(var24, 1), CollectionsKt.dropLast(var26, 1))
         val var31: ArrayList = ArrayList()

         for (Triple p : CollectionsKt.asReversed(ccw)) {
            if (var31.isEmpty() || (CollectionsKt.last(var31) as java.lang.Number).intValue() != (unique.getThird() as java.lang.Number).intValue()) {
               var31.add(unique.getThird())
            }
         }

         while (order.size() > 1 && ((java.lang.Number)CollectionsKt.first(order)).intValue() == ((java.lang.Number)CollectionsKt.last(order)).intValue()) {
            var31.remove(var31.size() - 1)
         }

         val var32: HashSet = HashSet()
         val front: java.lang.Iterable = var31
         val `$i$f$minByOrNull`: java.util.Collection = ArrayList()

         for (Object element$iv$iv : $this$filter$iv) {
            if (var32.add((`minValue$iv` as java.lang.Number).intValue())) {
               `$i$f$minByOrNull`.add(`minValue$iv`)
            }
         }

         val var33: java.util.List = `$i$f$minByOrNull` as java.util.List
         val var36: java.util.Iterator = (CollectionsKt.getIndices(`$i$f$minByOrNull` as java.util.List) as java.lang.Iterable).iterator()
         if (!var36.hasNext()) {
            var44 = null
         } else {
            var var37: Any = var36.next()
            if (!var36.hasNext()) {
               var44 = (java.util.Iterator)var37
            } else {
               var var39: Float = z[(var33.get((var37 as java.lang.Number).intValue()) as java.lang.Number).intValue()]

               do {
                  val var41: Any = var36.next()
                  val var43: Float = z[(var33.get((var41 as java.lang.Number).intValue()) as java.lang.Number).intValue()]
                  if (java.lang.Float.compare(var39, var43) > 0) {
                     var37 = var41
                     var39 = var43
                  }
               } while (iterator$iv.hasNext())

               var44 = (java.util.Iterator)var37
            }
         }

         val var34: Int = if (var44 as Int != null) var44 as Int else 0
         return CollectionsKt.plus(CollectionsKt.drop(var33, var34), CollectionsKt.take(var33, var34))
      }

      private fun build(loop: List<Int>, z: FloatArray, y: FloatArray, r: FloatArray): TrackBeltPath? {
         val m: Int = loop.size()
         val tz0: FloatArray = new float[m]
         val ty0: FloatArray = new float[m]
         val tz1: FloatArray = new float[m]
         val ty1: FloatArray = new float[m]

         for (int k = 0; k < m; k++) {
            val py: Int = (loop.get(pz) as java.lang.Number).intValue()
            val count: Int = (loop.get((pz + 1) % m) as java.lang.Number).intValue()
            val z0: Float = z[count] - z[py]
            val y0: Float = y[count] - y[py]
            val z1: Float = Math.hypot.toFloat()(z0.toDouble(), (y[count] - y[py]).toDouble())
            if (z1 < 1.0E-4F) {
               return null
            }

            val total: Float = Math.atan2.toFloat()(y0.toDouble(), z0.toDouble())
               + Math.asin.toFloat()(RangesKt.coerceIn.toDouble()((r[count] - r[py]) / z1, -1.0F, 1.0F))
               + (Math.PI / 2).toFloat()
            tz0[pz] = z[py] + Math.cos.toFloat()(total.toDouble()) * r[py]
            ty0[pz] = y[py] + Math.sin.toFloat()(total.toDouble()) * r[py]
            tz1[pz] = z[count] + Math.cos.toFloat()(total.toDouble()) * r[count]
            ty1[pz] = y[count] + Math.sin.toFloat()(total.toDouble()) * r[count]
         }

         val var21: ArrayList = ArrayList()
         val var22: ArrayList = ArrayList()

         for (int k = 0; k < m; k++) {
            build$add(var21, var22, tz0[var23], ty0[var23])
            build$add(var21, var22, tz1[var23], ty1[var23])
            val var25: Int = (loop.get((var23 + 1) % m) as java.lang.Number).intValue()
            val var27: Float = Math.atan2.toFloat()((ty1[var23] - y[var25]).toDouble(), (tz1[var23] - z[var25]).toDouble())
            var var33: Float = Math.atan2.toFloat()((double)(ty0[(var23 + 1) % m] - y[var25]), (double)(tz0[(var23 + 1) % m] - z[var25])) - var27

            while (sweep > 0.0F) {
               var33 -= (Math.PI * 2).toFloat()
            }

            while (sweep <= (-Math.PI * 2).toFloat()) {
               var33 += (Math.PI * 2).toFloat()
            }

            val var35: Int = Math.max(1, (int)(Math.ceil.toFloat()((double)(Math.abs(var33) / 0.08726647F))))

            for (int s = 1; s < steps; s++) {
               build$add(
                  var21,
                  var22,
                  z[var25] + Math.cos.toFloat()((double)(var27 + var33 * i.toFloat() / var35.toFloat())) * r[var25],
                  y[var25] + Math.sin.toFloat()((double)(var27 + var33 * i.toFloat() / var35.toFloat())) * r[var25]
               )
            }
         }

         if (var21.size() >= 2
            && Math.hypot.toFloat()(
                  (double)((CollectionsKt.first(var21) as java.lang.Number).floatValue() - (CollectionsKt.last(var21) as java.lang.Number).floatValue()),
                  (double)((CollectionsKt.first(var22) as java.lang.Number).floatValue() - (CollectionsKt.last(var22) as java.lang.Number).floatValue())
               )
               < 1.0E-4F) {
            var21.remove(var21.size() - 1)
            var22.remove(var22.size() - 1)
         }

         val var24: Int = var21.size()
         if (var24 < 3) {
            return null
         } else {
            val var26: FloatArray = new float[var24]
            val var28: FloatArray = new float[var24]
            val var30: FloatArray = new float[var24]
            val var32: FloatArray = new float[var24]
            val var34: FloatArray = new float[var24]
            var var36: Float = 0.0F

            for (int i = 0; i < count; i++) {
               val var38: Int = (var37 + 1) % var24
               var var10002: Any = var21.get(var37)
               var26[var37] = (var10002 as java.lang.Number).floatValue()
               var10002 = var22.get(var37)
               var28[var37] = (var10002 as java.lang.Number).floatValue()
               var10002 = var21.get(var38)
               var30[var37] = (var10002 as java.lang.Number).floatValue()
               var10002 = var22.get(var38)
               var32[var37] = (var10002 as java.lang.Number).floatValue()
               var34[var37] = var36
               var36 += Math.hypot.toFloat()((var30[var37] - var26[var37]).toDouble(), (var32[var37] - var28[var37]).toDouble())
            }

            return if (!(var36 > 0.001F)) null else TrackBeltPath(var26, var28, var30, var32, var34, var36, CollectionsKt.toIntArray(loop), null)
         }
      }

      @JvmStatic
      fun `hull$cross`(
         o: Triple<java.lang.Double, java.lang.Double, Integer>,
         a: Triple<java.lang.Double, java.lang.Double, Integer>,
         b: Triple<java.lang.Double, java.lang.Double, Integer>
      ): Double {
         return ((a.getFirst() as java.lang.Number).doubleValue() - (o.getFirst() as java.lang.Number).doubleValue())
               * ((b.getSecond() as java.lang.Number).doubleValue() - (o.getSecond() as java.lang.Number).doubleValue())
            - ((a.getSecond() as java.lang.Number).doubleValue() - (o.getSecond() as java.lang.Number).doubleValue())
               * ((b.getFirst() as java.lang.Number).doubleValue() - (o.getFirst() as java.lang.Number).doubleValue())
      }

      @JvmStatic
      fun `build$add`(pz: ArrayList<java.lang.Float>, py: ArrayList<java.lang.Float>, zv: Float, yv: Float) {
         if (pz.isEmpty()
            || !(
               Math.hypot.toFloat()(
                     (double)(zv - (CollectionsKt.last(pz) as java.lang.Number).floatValue()),
                     (double)(yv - (CollectionsKt.last(py) as java.lang.Number).floatValue())
                  )
                  < 1.0E-4F
            )) {
            pz.add(zv)
            py.add(yv)
         }
      }
   }
}
