package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.client.animation.AnimationCurves
import net.minecraft.world.phys.Vec3

internal object BulletOriginEase {
   public const val TICKS: Double = 5.0

   public fun offset(origin: Vec3, position: Vec3, age: Double): Vec3 {
      if (java.lang.Double.isInfinite(age) || java.lang.Double.isNaN(age)) {
         throw IllegalArgumentException(("Muzzle ease at a non-finite flight age $age").toString())
      } else if (age >= 5.0) {
         val var8: Vec3 = Vec3.ZERO
         return var8
      } else {
         val var10001: Any = AnimationCurves.EASE_OUT_CIRC.apply(Math.min(1.0, Math.max(0.0, age) / 5.0))
         val var10000: Vec3 = origin.subtract(position).scale(1.0 - (var10001 as java.lang.Number).doubleValue())
         return var10000
      }
   }
}
