package com.atsuishio.superbwarfare.client.camera

import org.joml.Vector4d

internal object FixedWingCameraOrbit {
   public fun pitchOffsetForBranch(canonicalYaw: Float, viewYaw: Float, pitchOffset: Float): Float {
      return if (Math.abs(Math.IEEEremainder((viewYaw - canonicalYaw).toDouble(), 360.0)) > 90.0) -pitchOffset else pitchOffset
   }

   public fun apply(position: Vector4d, pivotX: Double, pivotY: Double, pivotZ: Double, baseYaw: Float, yawOffset: Float, pitchOffset: Float): Boolean {
      var yaw: Double = position.x
      if (!Double.isInfinite(position.x) && !Double.isNaN(yaw)) {
         yaw = position.y
         if (!Double.isInfinite(position.y) && !Double.isNaN(yaw)) {
            yaw = position.z
            if (!Double.isInfinite(position.z)
               && !Double.isNaN(yaw)
               && !Double.isInfinite(pivotX)
               && !Double.isNaN(pivotX)
               && !Double.isInfinite(pivotY)
               && !Double.isNaN(pivotY)
               && !Double.isInfinite(pivotZ)
               && !Double.isNaN(pivotZ)
               && !Float.isInfinite(baseYaw)
               && !Float.isNaN(baseYaw)
               && !Float.isInfinite(yawOffset)
               && !Float.isNaN(yawOffset)
               && !Float.isInfinite(pitchOffset)
               && !Float.isNaN(pitchOffset)) {
               if (yawOffset == 0.0F && pitchOffset == 0.0F) {
                  return true
               }

               yaw = Math.toRadians(baseYaw.toDouble())
               val targetYaw: Double = Math.toRadians(baseYaw.toDouble() + yawOffset.toDouble())
               val pitch: Double = Math.toRadians(pitchOffset.toDouble())
               val dx: Double = position.x - pivotX
               val dy: Double = position.y - pivotY
               val dz: Double = position.z - pivotZ
               val localX: Double = Math.cos(yaw) * dx + Math.sin(yaw) * dz
               val localZ: Double = -Math.sin(yaw) * dx + Math.cos(yaw) * dz
               val pitchedY: Double = Math.cos(pitch) * dy - Math.sin(pitch) * localZ
               val pitchedZ: Double = Math.sin(pitch) * dy + Math.cos(pitch) * localZ
               val x: Double = pivotX + Math.cos(targetYaw) * localX - Math.sin(targetYaw) * pitchedZ
               val y: Double = pivotY + pitchedY
               val z: Double = pivotZ + Math.sin(targetYaw) * localX + Math.cos(targetYaw) * pitchedZ
               if (!Double.isInfinite(x)
                  && !Double.isNaN(x)
                  && !Double.isInfinite(y)
                  && !Double.isNaN(y)
                  && !Double.isInfinite(z)
                  && !Double.isNaN(z)) {
                  position.set(x, y, z, position.w)
                  return true
               }

               return false
            }
         }
      }

      return false
   }
}
