package com.atsuishio.superbwarfare.client.camera

public object TvCameraLook {
   public fun turn(yaw: Double, pitch: Double, deltaYaw: Double, deltaPitch: Double, zoom: Double): com.atsuishio.superbwarfare.client.camera.TvCameraLook.Angles {
      return if (!java.lang.Double.isInfinite(deltaYaw)
            && !java.lang.Double.isNaN(deltaYaw)
            && !java.lang.Double.isInfinite(deltaPitch)
            && !java.lang.Double.isNaN(deltaPitch)
            && !java.lang.Double.isInfinite(zoom)
            && !java.lang.Double.isNaN(zoom)
            && !(zoom < 1.0))
         TvCameraLook.Angles(
            yaw + deltaYaw / zoom - Math.floor((yaw + deltaYaw / zoom + 180.0) / 360.0) * 360.0, RangesKt.coerceIn(pitch + deltaPitch / zoom, -89.9, 89.9)
         )
         else
         TvCameraLook.Angles(yaw, pitch)
   }

   public data class Angles(yaw: Double, pitch: Double) {
      public final val yaw: Double
      public final val pitch: Double

      init {
         this.yaw = yaw
         this.pitch = pitch
      }

      public operator fun component1(): Double {
         return this.yaw
      }

      public operator fun component2(): Double {
         return this.pitch
      }

      public fun copy(yaw: Double = this.yaw, pitch: Double = this.pitch): com.atsuishio.superbwarfare.client.camera.TvCameraLook.Angles {
         return TvCameraLook.Angles(yaw, pitch)
      }

      public override fun toString(): String {
         return "Angles(yaw=${this.yaw}, pitch=${this.pitch})"
      }

      public override fun hashCode(): Int {
         return java.lang.Double.hashCode(this.yaw) * 31 + java.lang.Double.hashCode(this.pitch)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is TvCameraLook.Angles) {
            return false
         } else {
            val var2: TvCameraLook.Angles = other as TvCameraLook.Angles
            if (java.lang.Double.compare(this.yaw, (other as TvCameraLook.Angles).yaw) != 0) {
               return false
            } else {
               return java.lang.Double.compare(this.pitch, var2.pitch) == 0
            }
         }
      }
   }
}
