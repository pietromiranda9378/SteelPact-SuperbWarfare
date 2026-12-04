package com.atsuishio.superbwarfare.client.flightdisplay


internal object ThirdPersonHudProjection {
   public const val PAINT_WIDTH: Float = 512.0F
   public const val PAINT_HEIGHT: Float = 368.0F
   public const val STROKE_SCALE: Float = 0.0F
   public const val RING_WEIGHT: Float = 0.5F
   public const val WIDTH_SHARE: Double = 0.6
   public const val HEIGHT_SHARE: Double = 0.9
   public const val HOTBAR_CLEARANCE: Int = 60

   public fun fit(width: Int, height: Int, x: Double, y: Double, w: Double, degreeX: Double, degreeY: Double, degreeW: Double): com.atsuishio.superbwarfare.client.flightdisplay.ThirdPersonHudProjection.Placement? {
      if (width > 0 && height > 0) {
         val var25: java.lang.Iterable = CollectionsKt.listOf(new java.lang.Double[]{x, y, w, degreeX, degreeY, degreeW})
         var var10000: Boolean
         if (var25 is java.util.Collection && (var25 as java.util.Collection).isEmpty()) {
            var10000 = true
         } else {
            val hudWidth: java.util.Iterator = var25.iterator()

            while (true) {
               if (!hudWidth.hasNext()) {
                  var10000 = true
                  break
               }

               val hudHeight: Double = (hudWidth.next() as java.lang.Number).doubleValue()
               if (java.lang.Double.isInfinite(hudHeight) || java.lang.Double.isNaN(hudHeight)) {
                  var10000 = false
                  break
               }
            }
         }

         if (var10000 && !(w <= 1.0E-4) && !(degreeW <= 1.0E-4) && 0.0 <= x && x <= width && 0.0 <= y && y <= height) {
            val var26: Double = Math.hypot(degreeX - x, degreeY - y)
            if (var26 < 1.0E-4) {
               return null
            }

            val var27: Double = Math.min(width.toDouble() * 0.6, height.toDouble() * 0.9)
            val var28: Double = var27 * 368.0F / 512.0F
            val var29: Double = var26 * 512.0F / var27
            if (!java.lang.Double.isInfinite(var26 * 512.0F.toDouble() / var27)
               && !java.lang.Double.isNaN(var26 * 512.0F.toDouble() / var27)
               && !(var26 * 512.0F / var27 > java.lang.Float.MAX_VALUE)) {
               return ThirdPersonHudProjection.Placement((x - var27 / 2).toFloat(), (y - var28 / 2).toFloat(), var27.toFloat(), var28.toFloat(), var29.toFloat())
            }

            return null
         }
      }

      return null
   }

   public fun clipBottom(height: Int): Int {
      return RangesKt.coerceAtLeast(height - 60, 0)
   }

   public data class Placement(left: Float, top: Float, width: Float, height: Float, texelsPerDegree: Float) {
      public final val left: Float
      public final val top: Float
      public final val width: Float
      public final val height: Float
      public final val texelsPerDegree: Float

      public final val scale: Float
         public final get() {
            return this.width / 512.0F
         }


      init {
         this.left = left
         this.top = top
         this.width = width
         this.height = height
         this.texelsPerDegree = texelsPerDegree
      }

      public operator fun component1(): Float {
         return this.left
      }

      public operator fun component2(): Float {
         return this.top
      }

      public operator fun component3(): Float {
         return this.width
      }

      public operator fun component4(): Float {
         return this.height
      }

      public operator fun component5(): Float {
         return this.texelsPerDegree
      }

      public fun copy(
         left: Float = this.left,
         top: Float = this.top,
         width: Float = this.width,
         height: Float = this.height,
         texelsPerDegree: Float = this.texelsPerDegree
      ): com.atsuishio.superbwarfare.client.flightdisplay.ThirdPersonHudProjection.Placement {
         return ThirdPersonHudProjection.Placement(left, top, width, height, texelsPerDegree)
      }

      public override fun toString(): String {
         return "Placement(left=${this.left}, top=${this.top}, width=${this.width}, height=${this.height}, texelsPerDegree=${this.texelsPerDegree})"
      }

      public override fun hashCode(): Int {
         return (
                  ((java.lang.Float.hashCode(this.left) * 31 + java.lang.Float.hashCode(this.top)) * 31 + java.lang.Float.hashCode(this.width)) * 31
                     + java.lang.Float.hashCode(this.height)
               )
               * 31
            + java.lang.Float.hashCode(this.texelsPerDegree)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is ThirdPersonHudProjection.Placement) {
            return false
         } else {
            val var2: ThirdPersonHudProjection.Placement = other as ThirdPersonHudProjection.Placement
            if (java.lang.Float.compare(this.left, (other as ThirdPersonHudProjection.Placement).left) != 0) {
               return false
            } else if (java.lang.Float.compare(this.top, var2.top) != 0) {
               return false
            } else if (java.lang.Float.compare(this.width, var2.width) != 0) {
               return false
            } else if (java.lang.Float.compare(this.height, var2.height) != 0) {
               return false
            } else {
               return java.lang.Float.compare(this.texelsPerDegree, var2.texelsPerDegree) == 0
            }
         }
      }
   }
}
