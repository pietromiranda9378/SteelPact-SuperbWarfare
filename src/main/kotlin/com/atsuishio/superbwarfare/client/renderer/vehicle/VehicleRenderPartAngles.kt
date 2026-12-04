package com.atsuishio.superbwarfare.client.renderer.vehicle

import net.minecraft.util.Mth

internal object VehicleRenderPartAngles {
   public fun yaw(previous: Float, current: Float, partialTick: Float): Float {
      return this.sample(previous, current, partialTick, true)
   }

   public fun pitch(previous: Float, current: Float, partialTick: Float): Float {
      return this.sample(previous, current, partialTick, false)
   }

   private fun sample(previous: Float, current: Float, partialTick: Float, angular: Boolean): Float {
      if (!java.lang.Float.isInfinite(previous)
         && !java.lang.Float.isNaN(previous)
         && !java.lang.Float.isInfinite(current)
         && !java.lang.Float.isNaN(current)
         && !java.lang.Float.isInfinite(partialTick)
         && !java.lang.Float.isNaN(partialTick)) {
         val alpha: Float = RangesKt.coerceIn(partialTick, 0.0F, 1.0F)
         return if (angular) Mth.rotLerp(alpha, previous, current) else Mth.lerp(alpha, previous, current)
      } else {
         val var6: java.lang.Float = current
         val p0: Float = var6.floatValue()
         val var10000: java.lang.Float = if (!java.lang.Float.isInfinite(p0) && !java.lang.Float.isNaN(p0)) var6 else null
         val var13: Float
         if (var10000 != null) {
            var13 = var10000
         } else {
            val var11: java.lang.Float = previous
            val p0x: Float = var11.floatValue()
            val var14: java.lang.Float = if (!java.lang.Float.isInfinite(p0x) && !java.lang.Float.isNaN(p0x)) var11 else null
            var13 = var14 ?: 0.0F
         }

         return var13
      }
   }
}
