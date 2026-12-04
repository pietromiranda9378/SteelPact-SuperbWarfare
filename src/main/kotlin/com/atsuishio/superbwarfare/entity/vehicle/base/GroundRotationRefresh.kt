package com.atsuishio.superbwarfare.entity.vehicle.base

import net.minecraft.util.Mth

internal object GroundRotationRefresh {
   public const val JUMP_DEGREES: Float = 10.0F

   public fun angle(wireDegrees: Float, preciseDegrees: Float, stationaryRefresh: Boolean): Float {
      if (stationaryRefresh
         && !java.lang.Float.isInfinite(wireDegrees)
         && !java.lang.Float.isNaN(wireDegrees)
         && !java.lang.Float.isInfinite(preciseDegrees)
         && !java.lang.Float.isNaN(preciseDegrees)) {
         return if (Mth.wrapDegrees((float)((byte)((preciseDegrees * 256.0F / 360.0F).toInt())) * 360.0F / 256.0F - wireDegrees) == 0.0F)
            preciseDegrees
            else
            wireDegrees
      } else {
         return wireDegrees
      }
   }

   public fun refreshAngle(currentDegrees: Float, wireDegrees: Float, preciseDegrees: Float): Float? {
      if (java.lang.Float.isInfinite(wireDegrees) || java.lang.Float.isNaN(wireDegrees)) {
         return null
      } else if (java.lang.Float.isInfinite(currentDegrees) || java.lang.Float.isNaN(currentDegrees)) {
         return this.angle(wireDegrees, preciseDegrees, true)
      } else {
         return if (Math.abs(Mth.wrapDegrees(wireDegrees - currentDegrees)) >= 10.0F) this.angle(wireDegrees, preciseDegrees, true) else null
      }
   }
}
