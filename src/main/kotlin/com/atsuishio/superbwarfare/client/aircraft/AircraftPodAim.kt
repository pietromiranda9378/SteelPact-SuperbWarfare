package com.atsuishio.superbwarfare.client.aircraft

import net.minecraft.world.phys.Vec2

internal class AircraftPodAim {
   public final var yaw: Float
      private set

   public final var pitch: Float
      private set

   private final var cursorX: Double = java.lang.Double.NaN
   private final var cursorY: Double = java.lang.Double.NaN

   public fun reset() {
      this.yaw = 0.0F
      this.pitch = 0.0F
      this.resetCursor()
   }

   public fun begin(pod: AircraftPodView) {
      this.yaw = 0.0F
      this.pitch = RangesKt.coerceIn(30.0F, pod.getPitchMin(), pod.getPitchMax())
      this.resetCursor()
   }

   public fun resetCursor() {
      this.cursorX = java.lang.Double.NaN
      this.cursorY = java.lang.Double.NaN
   }

   public fun sample(x: Double, y: Double, sensitivity: Double, pod: AircraftPodView) {
      if (!java.lang.Double.isInfinite(x)
         && !java.lang.Double.isNaN(x)
         && !java.lang.Double.isInfinite(y)
         && !java.lang.Double.isNaN(y)
         && !java.lang.Double.isInfinite(sensitivity)
         && !java.lang.Double.isNaN(sensitivity)
         && !(sensitivity <= 0.0)) {
         var var8: Double = this.cursorX
         if (!java.lang.Double.isInfinite(this.cursorX) && !java.lang.Double.isNaN(var8)) {
            var8 = this.cursorY
            if (!java.lang.Double.isInfinite(this.cursorY) && !java.lang.Double.isNaN(var8)) {
               this.yaw = RangesKt.coerceIn.toFloat()(
                  this.yaw.toDouble() + RangesKt.coerceIn(x - this.cursorX, -256.0, 256.0) * sensitivity, -(pod.getYawLimit().toDouble()), pod.getYawLimit().toDouble()
               )
               this.pitch = RangesKt.coerceIn.toFloat()(
                  this.pitch.toDouble() + RangesKt.coerceIn(y - this.cursorY, -256.0, 256.0) * sensitivity, pod.getPitchMin().toDouble(), pod.getPitchMax().toDouble()
               )
            }
         }

         this.cursorX = x
         this.cursorY = y
      } else {
         this.resetCursor()
      }
   }

      public companion object {
      private const val INITIAL_PITCH_DEGREES: Float

      public fun legacyAxes(mask: Int, sensitivity: Double): Vec2 {
         val pitch: java.lang.Double = sensitivity
         val it: Double = pitch.doubleValue()
         val var10000: java.lang.Double = if (!java.lang.Double.isInfinite(it) && !java.lang.Double.isNaN(it)) pitch else null
         val scale: Double = if (var10000 != null) RangesKt.coerceIn(var10000, 0.0, 2.0) else 0.0
         return Vec2(
            (float)(((if ((mask and 8) != 0) 1 else 0) - (if ((mask and 4) != 0) 1 else 0)) * scale),
            (float)(((if ((mask and 1) != 0) 1 else 0) - (if ((mask and 2) != 0) 1 else 0)) * scale)
         )
      }
   }
}
