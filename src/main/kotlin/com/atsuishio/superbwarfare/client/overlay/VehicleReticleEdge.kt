package com.atsuishio.superbwarfare.client.overlay


public object VehicleReticleEdge {
   public const val BEHIND_DEAD_BAND_DEGREES: Double = 2.0
   public const val DEFAULT_ANGLE: Double = -Math.PI / 2

   @JvmStatic
   public fun edgeAngle(right: Double, up: Double, forward: Double, screenX: Double, screenY: Double, width: Double, height: Double, previous: Double?): Double? {
      if (!(forward > 0.0)
         || Double.isInfinite(screenX)
         || Double.isNaN(screenX)
         || Double.isInfinite(screenY)
         || Double.isNaN(screenY)) {
         return cameraAngle(right, up, forward, previous)
      } else {
         return if (isOnScreen(screenX, screenY, width, height)) null else screenAngle(screenX, screenY, width, height)
      }
   }

   @JvmStatic
   public fun isOnScreen(x: Double, y: Double, width: Double, height: Double): Boolean {
      return 0.0 <= x && x <= width && 0.0 <= y && y <= height
   }

   @JvmStatic
   public fun screenAngle(x: Double, y: Double, width: Double, height: Double): Double {
      return Math.atan2(height / 2.0 - y, x - width / 2.0)
   }

   @JvmStatic
   public fun cameraAngle(right: Double, up: Double, forward: Double, previous: Double?): Double {
      val lateral: Double = Math.hypot(right, up)
      if (!Double.isInfinite(lateral)
         && !Double.isNaN(lateral)
         && !(lateral <= 1.0E-9)
         && (!(forward < 0.0) || !(lateral <= Math.tan(Math.toRadians(2.0)) * -forward))) {
         return Math.atan2(up, right)
      } else {
         if (previous != null) {
            val it: Double = previous.toDouble()
            val var10000: Double = if (!Double.isInfinite(it) && !Double.isNaN(it)) previous else null
            if (var10000 != null) {
               return var10000
            }
         }

         return -Math.PI / 2
      }
   }

   @JvmStatic
   public fun edgePoint(angle: Double, width: Double, height: Double, margin: Double): Pair<Double, Double> {
      val cx: Double = width / 2.0
      val cy: Double = height / 2.0
      val halfX: Double = RangesKt.coerceAtLeast(cx - margin, 0.0)
      val halfY: Double = RangesKt.coerceAtLeast(cy - margin, 0.0)
      val dx: Double = Math.cos(angle)
      val dy: Double = -Math.sin(angle)
      val var26: Double = Math.min(
         if (Math.abs(dx) > 1.0E-9) halfX / Math.abs(dx) else Double.POSITIVE_INFINITY,
         if (Math.abs(dy) > 1.0E-9) halfY / Math.abs(dy) else Double.POSITIVE_INFINITY
      )
      val it: Double = var26.toDouble()
      val var10000: Double = if (!Double.isInfinite(it) && !Double.isNaN(it)) var26 else null
      val t: Double = var10000 ?: 0.0
      return TuplesKt.to(cx + dx * t, cy + dy * t)
   }

   @JvmStatic
   public fun markerCoordinate(projected: Double, margin: Int, extent: Int): Double {
      return RangesKt.coerceIn(projected, margin.toDouble(), RangesKt.coerceAtLeast(extent - margin - 1, margin).toDouble())
   }
}
