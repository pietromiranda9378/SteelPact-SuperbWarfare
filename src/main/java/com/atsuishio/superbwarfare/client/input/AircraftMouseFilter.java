package com.atsuishio.superbwarfare.client.input;

import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;

public final class AircraftMouseFilter {
   @NotNull
   public static final AircraftMouseFilter INSTANCE = new AircraftMouseFilter();

   private AircraftMouseFilter() {
   }

   public final double advance(double previous, double target, double activity, double gain, double minimum) {
      if (Double.isInfinite(target) || Double.isNaN(target) || Double.isInfinite(activity) || Double.isNaN(activity)) {
         return 0.0;
      } else if (Double.isInfinite(previous) || Double.isNaN(previous)) {
         return target;
      } else {
         double response = RangesKt.coerceIn(gain * Math.abs(activity), minimum, 1.0);
         return previous + response * (target - previous);
      }
   }
}
