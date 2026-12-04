package com.atsuishio.superbwarfare.client.flightdisplay


internal object HudRasterPolicy {
   public const val MAX_SIZE: Int = 4096
   public const val MAX_ZOOM_STROKE: Double = 4.0

   public fun plan(heightPixels: Int, cameraFov: Double, baseFov: Double, texelsPerDegree: Float, hardwareLimit: Int = 4096, widthPixels: Int = heightPixels): com.atsuishio.superbwarfare.client.flightdisplay.HudRasterPolicy.Plan {
      val var12: java.lang.Double = cameraFov
      val ppd: Double = var12.doubleValue()
      var var10000: java.lang.Double = if (!java.lang.Double.isInfinite(ppd) && !java.lang.Double.isNaN(ppd) && ppd > 0.0) var12 else null
      val fov: Double = if (var10000 != null) RangesKt.coerceIn(var10000, 0.01, 175.0) else 70.0
      val focal: java.lang.Double = baseFov
      val itx: Double = focal.doubleValue()
      val var42: Boolean = !java.lang.Double.isInfinite(itx) && !java.lang.Double.isNaN(itx) && 1.0 <= itx && itx <= 175.0
      val base: Double = if ((if (var42) focal else null) != null) if (var42) focal else null else 70.0
      val var37: java.lang.Float = texelsPerDegree
      val itxx: Float = var37.floatValue()
      val var43: java.lang.Float = if (!java.lang.Float.isInfinite(itxx) && !java.lang.Float.isNaN(itxx) && itxx > 0.0F) var37 else null
      val var38: Double = RangesKt.coerceAtLeast(
         RangesKt.coerceAtLeast(heightPixels, 1).toDouble()
            / (2.toDouble() * Math.tan(Math.toRadians(fov) / 2.toDouble()))
            * Math.toRadians(1.0)
            / (var43 ?: 20.0F).toDouble(),
         1.0E-5
      )
      val physicalStroke: Double = RangesKt.coerceIn(
         2.toDouble() * Math.pow(RangesKt.coerceAtLeast(Math.tan(Math.toRadians(base) / 2.toDouble()) / Math.tan(Math.toRadians(fov) / 2.toDouble()), 1.0), 0.25),
         2.0,
         4.0
      )
      val limit: Int = RangesKt.coerceIn(hardwareLimit, 512, 4096)
      val samples: Double = Math.min(2.0, limit.toDouble() / (RangesKt.coerceAtLeast.toDouble()(Math.max(widthPixels, heightPixels), 1) * 1.1))
      val wanted: Int = RangesKt.coerceAtLeast(Math.ceil.toInt()(512.toDouble() * var38 * samples), 1536)
      val var30: java.util.Iterator = CollectionsKt.listOf(new Integer[]{1536, 2048, 3072, 4096}).iterator()

      while (true) {
         if (var30.hasNext()) {
            val `element$iv`: Any = var30.next()
            if ((`element$iv` as java.lang.Number).intValue() < wanted) {
               continue
            }

            var10000 = (java.lang.Double)`element$iv`
            break
         }

         var10000 = null
         break
      }

      val target: Int = RangesKt.coerceAtMost(if (var10000 as Int != null) var10000 as Int else 4096, limit)
      val var41: Double = Math.min(512.0, target.toDouble() / (samples * var38))
      return HudRasterPolicy.Plan(target, (physicalStroke / var38).toFloat(), (0.5 / var38 / var41).toFloat(), var41.toFloat(), var38.toFloat())
   }

   public fun ringSegments(radiusTexels: Float, targetSize: Int, logicalSpan: Float = 512.0F): Int {
      return RangesKt.coerceIn(
         Math.ceil.toInt()(Math.PI * Math.sqrt((double)(RangesKt.coerceAtLeast(radiusTexels, 0.0F) * targetSize.toFloat() / logicalSpan) / 0.5)), 64, 1024
      )
   }

   public data class Plan(targetSize: Int, strokeTexels: Float, haloUv: Float, logicalSpan: Float, screenPixelsPerTexel: Float = 1.0F) {
      public final val targetSize: Int
      public final val strokeTexels: Float
      public final val haloUv: Float
      public final val logicalSpan: Float
      public final val screenPixelsPerTexel: Float

      init {
         this.targetSize = targetSize
         this.strokeTexels = strokeTexels
         this.haloUv = haloUv
         this.logicalSpan = logicalSpan
         this.screenPixelsPerTexel = screenPixelsPerTexel
      }

      public operator fun component1(): Int {
         return this.targetSize
      }

      public operator fun component2(): Float {
         return this.strokeTexels
      }

      public operator fun component3(): Float {
         return this.haloUv
      }

      public operator fun component4(): Float {
         return this.logicalSpan
      }

      public operator fun component5(): Float {
         return this.screenPixelsPerTexel
      }

      public fun copy(
         targetSize: Int = this.targetSize,
         strokeTexels: Float = this.strokeTexels,
         haloUv: Float = this.haloUv,
         logicalSpan: Float = this.logicalSpan,
         screenPixelsPerTexel: Float = this.screenPixelsPerTexel
      ): com.atsuishio.superbwarfare.client.flightdisplay.HudRasterPolicy.Plan {
         return HudRasterPolicy.Plan(targetSize, strokeTexels, haloUv, logicalSpan, screenPixelsPerTexel)
      }

      public override fun toString(): String {
         return "Plan(targetSize=${this.targetSize}, strokeTexels=${this.strokeTexels}, haloUv=${this.haloUv}, logicalSpan=${this.logicalSpan}, screenPixelsPerTexel=${this.screenPixelsPerTexel})"
      }

      public override fun hashCode(): Int {
         return (
                  ((Integer.hashCode(this.targetSize) * 31 + java.lang.Float.hashCode(this.strokeTexels)) * 31 + java.lang.Float.hashCode(this.haloUv)) * 31
                     + java.lang.Float.hashCode(this.logicalSpan)
               )
               * 31
            + java.lang.Float.hashCode(this.screenPixelsPerTexel)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is HudRasterPolicy.Plan) {
            return false
         } else {
            val var2: HudRasterPolicy.Plan = other as HudRasterPolicy.Plan
            if (this.targetSize != (other as HudRasterPolicy.Plan).targetSize) {
               return false
            } else if (java.lang.Float.compare(this.strokeTexels, var2.strokeTexels) != 0) {
               return false
            } else if (java.lang.Float.compare(this.haloUv, var2.haloUv) != 0) {
               return false
            } else if (java.lang.Float.compare(this.logicalSpan, var2.logicalSpan) != 0) {
               return false
            } else {
               return java.lang.Float.compare(this.screenPixelsPerTexel, var2.screenPixelsPerTexel) == 0
            }
         }
      }
   }
}
