package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.config.client.PlaneControlConfig

public object FixedWingJoystickSensitivity {
   public const val MINIMUM: Double = 0.1
   public const val MAXIMUM: Double = 2.0
   public const val DEFAULT: Double = 1.0

   @JvmStatic
   public fun normalize(value: Double): Double {
      return if (!java.lang.Double.isInfinite(value) && !java.lang.Double.isNaN(value)) RangesKt.coerceIn(value, 0.1, 2.0) else 1.0
   }

   @JvmStatic
   public fun get(): Double {
      val var10000: Any = PlaneControlConfig.JOYSTICK_SENSITIVITY.get()
      return normalize((var10000 as java.lang.Number).doubleValue())
   }

   @JvmStatic
   public fun setAndSave(value: Double) {
      val normalized: Double = normalize(value)
      if (!(PlaneControlConfig.JOYSTICK_SENSITIVITY.get() as java.lang.Double == normalized)) {
         PlaneControlConfig.JOYSTICK_SENSITIVITY.set(normalized)
         PlaneControlConfig.JOYSTICK_SENSITIVITY.save()
      }
   }

   @JvmStatic
   public fun scale(delta: Double, multiplier: Double): Double {
      return delta * normalize(multiplier)
   }
}
