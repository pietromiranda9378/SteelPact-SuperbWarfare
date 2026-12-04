package com.atsuishio.superbwarfare.client.input

internal object AircraftMouseFilter {
   public fun advance(previous: Double, target: Double, activity: Double, gain: Double, minimum: Double): Double {
      label35@
      if (Double.isInfinite(target) || Double.isNaN(target) || Double.isInfinite(activity) || Double.isNaN(activity)) {
         return 0.0
      } else {
         return if (Double.isInfinite(previous) || Double.isNaN(previous))
            target
            else
            previous + RangesKt.coerceIn(gain * Math.abs(activity), minimum, 1.0) * (target - previous)
      }
   }
}
