package com.atsuishio.superbwarfare.entity.vehicle.utils

import net.minecraft.util.Mth

internal object GroundRestPolicy {
   private const val REST_YAW_SNAP_DEGREES: Float = 0.02F
   private const val REST_YAW_JUMP_DEGREES: Float = 10.0F
   private const val REST_YAW_BLEND: Float = 0.5F

   public fun isAtRest(onGround: Boolean, inFluid: Boolean, horizontalSpeedSquared: Double, hasDriveInput: Boolean): Boolean {
      return onGround
         && !inFluid
         && !hasDriveInput
         && !java.lang.Double.isInfinite(horizontalSpeedSquared)
         && !java.lang.Double.isNaN(horizontalSpeedSquared)
         && horizontalSpeedSquared <= 2.5E-5
   }

   public fun settleAngle(previous: Float, candidate: Float, atRest: Boolean): Float {
      return if (atRest && Math.abs(Mth.wrapDegrees(candidate - previous)) <= 0.015F) previous else candidate
   }

   public fun settleSteering(rotation: Float, atRest: Boolean): Float {
      return if (atRest && Math.abs(rotation) <= 0.015F) 0.0F else rotation
   }

   public fun reconcileYaw(clientYaw: Float, serverYaw: Float, atRest: Boolean): Float {
      if (atRest
         && !java.lang.Float.isInfinite(clientYaw)
         && !java.lang.Float.isNaN(clientYaw)
         && !java.lang.Float.isInfinite(serverYaw)
         && !java.lang.Float.isNaN(serverYaw)) {
         val gap: Float = Mth.wrapDegrees(serverYaw - clientYaw)
         return if (!(Math.abs(gap) <= 0.02F) && !(Math.abs(gap) >= 10.0F)) clientYaw + gap * 0.5F else clientYaw + gap
      } else {
         return clientYaw
      }
   }
}
