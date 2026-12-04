package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.config.client.PlaneControlConfig

public object FixedWingPitchControl {
   public const val DEFAULT_INVERTED: Boolean = false

   @JvmStatic
   public fun isInverted(): Boolean {
      val var10000: Any = PlaneControlConfig.INVERT_POINTING_PITCH.get()
      return var10000 as java.lang.Boolean
   }

   @JvmStatic
   public fun setAndSave(inverted: Boolean) {
      if (!(PlaneControlConfig.INVERT_POINTING_PITCH.get() == inverted)) {
         PlaneControlConfig.INVERT_POINTING_PITCH.set(inverted)
         PlaneControlConfig.INVERT_POINTING_PITCH.save()
      }
   }

   @JvmStatic
   public fun apply(delta: Double): Double {
      return if (isInverted()) -delta else delta
   }
}
