package com.atsuishio.superbwarfare.client.input

internal object AircraftMouseFilter {
   public fun advance(previous: Double, target: Double, activity: Double, gain: Double, minimum: Double): Double {
      label35:
      if (java.lang.Double.isInfinite(target) || java.lang.Double.isNaN(target) || java.lang.Double.isInfinite(activity) || java.lang.Double.isNaN(activity)) {
         return 0.0
      } else {
         return if (java.lang.Double.isInfinite(previous) || java.lang.Double.isNaN(previous))
            target
            else
            previous + RangesKt.coerceIn(gain * Math.abs(activity), minimum, 1.0) * (target - previous)
      }
   }
}
