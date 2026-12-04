package com.atsuishio.superbwarfare.client.flightdisplay


internal object HudRasterPolicy {
   public const val MAX_SIZE: Int = 4096
   public const val MAX_ZOOM_STROKE: Double = 4.0

   public fun plan(heightPixels: Int, cameraFov: Double, baseFov: Double, texelsPerDegree: Float, hardwareLimit: Int = 4096, widthPixels: Int = heightPixels): com.atsuishio.superbwarfare.client.flightdisplay.HudRasterPolicy.Plan {
      val var12: Double = cameraFov
      val ppd: Double = var12.toDouble()
      var var10000: Double = if (!java.lang.Double.isInfinite(ppd) && !java.lang.Double.isNaN(ppd) && ppd > 0.0) var12 else null
      val fov: Double = if (var10000 != null) (var10000).coerceIn(0.01, 175.0) else 70.0
      val focal: Double = baseFov
      val itx: Double = focal.toDouble()
      val var42: Boolean = !java.lang.Double.isInfinite(itx) && !java.lang.Double.isNaN(itx) && 1.0 <= itx && itx <= 175.0
      val base: Double = if ((if (var42) focal else null) != null) if (var42) focal else null else 70.0
      val var37: Float = texelsPerDegree
      val itxx: Float = var37.toFloat()
      val var43: Float = if (!java.lang.Float.isInfinite(itxx) && !java.lang.Float.isNaN(itxx) && itxx > 0.0F) var37 else null
      val var38: Double = (RangesKt.coerceAtLeast(heightPixels, 1).toDouble()
            / (2.toDouble() * Math.tan(Math.toRadians(fov) / 2.toDouble()))
            * Math.toRadians(1.0)
            / (var43 ?: 20.0F).toDouble()).coerceAtLeast(1.0E-5)
      val physicalStroke: Double = (2.toDouble() * Math.pow((Math.tan(Math.toRadians(base) / 2.toDouble()) / Math.tan(Math.toRadians(fov) / 2.toDouble())).coerceAtLeast(1.0), 0.25)).coerceIn(2.0, 4.0)
      val limit: Int = (hardwareLimit).coerceIn(512, 4096)
      val samples: Double = Math.min(2.0, limit.toDouble() / (RangesKt.coerceAtLeast.toDouble()(Math.max(widthPixels, heightPixels), 1) * 1.1))
      val wanted: Int = (Math.ceil.toInt()(512.toDouble() * var38 * samples)).coerceAtLeast(1536)
      val var30 = listOf(new Integer[]{1536, 2048, 3072, 4096}).iterator()

      while (true) {
         if (var30.hasNext()) {
            val `element$iv`: Any = var30.next()
            if ((`element$iv` as java.lang.Number).toInt() < wanted) {
               continue
            }

            var10000 = (Double)`element$iv`
            break
         }

         var10000 = null
         break
      }

      val target: Int = (if (var10000 as Int != null) var10000 as Int else 4096).coerceAtMost(limit)
      val var41: Double = Math.min(512.0, target.toDouble() / (samples * var38))
      return HudRasterPolicy.Plan(target, (physicalStroke / var38).toFloat(), (0.5 / var38 / var41).toFloat(), var41.toFloat(), var38.toFloat())
   }

   public fun ringSegments(radiusTexels: Float, targetSize: Int, logicalSpan: Float = 512.0F): Int {
      return (Math.ceil.toInt()(Math.PI * Math.sqrt((double)((radiusTexels).coerceAtLeast(0.0F) * targetSize.toFloat() / logicalSpan) / 0.5))).coerceIn(64, 1024)
   }

   public data class Plan(val targetSize: Int, val strokeTexels: Float, val haloUv: Float, val logicalSpan: Float, val screenPixelsPerTexel: Float = 1.0F) {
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
                  ((Integer.hashCode(this.targetSize) * 31 + Float.hashCode(this.strokeTexels)) * 31 + Float.hashCode(this.haloUv)) * 31
                     + Float.hashCode(this.logicalSpan)
               )
               * 31
            + Float.hashCode(this.screenPixelsPerTexel)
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
