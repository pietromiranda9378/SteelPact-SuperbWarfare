package com.atsuishio.superbwarfare.client.input;

import com.atsuishio.superbwarfare.config.client.PlaneControlConfig;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;

public final class FixedWingJoystickSensitivity {
   @NotNull
   public static final FixedWingJoystickSensitivity INSTANCE = new FixedWingJoystickSensitivity();
   public static final double MINIMUM = 0.1;
   public static final double MAXIMUM = 2.0;
   public static final double DEFAULT = 1.0;

   private FixedWingJoystickSensitivity() {
   }

   @JvmStatic
   public static final double normalize(double value) {
      return !Double.isInfinite(value) && !Double.isNaN(value) ? RangesKt.coerceIn(value, 0.1, 2.0) : 1.0;
   }

   @JvmStatic
   public static final double get() {
      Object var10000 = PlaneControlConfig.JOYSTICK_SENSITIVITY.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return normalize(((Number)var10000).doubleValue());
   }

   @JvmStatic
   public static final void setAndSave(double value) {
      double normalized = normalize(value);
      if (!Intrinsics.areEqual((Double)PlaneControlConfig.JOYSTICK_SENSITIVITY.get(), normalized)) {
         PlaneControlConfig.JOYSTICK_SENSITIVITY.set(normalized);
         PlaneControlConfig.JOYSTICK_SENSITIVITY.save();
      }
   }

   @JvmStatic
   public static final double scale(double delta, double multiplier) {
      return delta * normalize(multiplier);
   }
}
