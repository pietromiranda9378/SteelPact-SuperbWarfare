package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent
import com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Basis
import org.joml.Vector3d
import org.joml.Vector3dc

public object HelicopterDirectorSpring {
   public const val QUIET_NANOS: Long = 150000000L
   public const val RETURN_HALF_LIFE_SECONDS: Double = 1.5
   private const val SOFT_START_DEGREES: Double = 30.0
   private const val EDGE_STIFFNESS: Double = 4.0

   public fun rotate(from: FixedWingPilotIntent, input: Basis, body: Basis, dx: Double, dy: Double, sensitivity: Double, inverted: Boolean): FixedWingPilotIntent? {
      if (!java.lang.Double.isInfinite(dx)
         && !java.lang.Double.isNaN(dx)
         && !java.lang.Double.isInfinite(dy)
         && !java.lang.Double.isNaN(dy)
         && !java.lang.Double.isInfinite(sensitivity)
         && !java.lang.Double.isNaN(sensitivity)
         && !(sensitivity < 0.0)) {
         val length: Double = Math.hypot(dx, dy)
         if (length != 0.0 && sensitivity != 0.0) {
            var var24: Double = Math.min(1.0, 256.0 / length)
            val degrees: Double = length * var24 * sensitivity * 0.15
            if (java.lang.Double.isInfinite(length * var24 * sensitivity * 0.15) || java.lang.Double.isNaN(length * var24 * sensitivity * 0.15)) {
               return null
            } else {
               var24 = var24 * Math.min(1.0, Math.toDegrees(Math.PI / 2) / degrees)
               val steps: Int = RangesKt.coerceAtLeast(Math.ceil.toInt()(Math.min(degrees, 90.0)), 1)
               var var23: FixedWingPilotIntent = from

               for (int var17 = 0; var17 < steps; var17++) {
                  val var10000: FixedWingPilotIntent = FixedWingMouseAimMath.INSTANCE
                     .rotate(var23, input, dx * var24 / steps.toDouble(), dy * var24 / steps.toDouble(), sensitivity, inverted)
                  if (var10000 == null) {
                     return null
                  }

                  var23 = INSTANCE.resist(var23, var10000, body)
               }

               return var23
            }
         } else {
            return from
         }
      } else {
         return null
      }
   }

   public fun resist(from: FixedWingPilotIntent, proposed: FixedWingPilotIntent, body: Basis): FixedWingPilotIntent {
      val a: Vector3d = FixedWingMouseAimMath.INSTANCE.localDirection(from, body)
      val b: Vector3d = FixedWingMouseAimMath.INSTANCE.localDirection(proposed, body)
      val yaw: Double = Math.toRadians(this.resistAxis(this.heading(a), this.heading(b), 60.0))
      val pitch: Double = Math.toRadians(this.resistAxis(this.elevation(a), this.elevation(b), 60.0))
      val ray: Vector3d = Vector3d(body.getRight() as Vector3dc)
         .mul(Math.sin(yaw) * Math.cos(pitch))
         .fma(-Math.sin(pitch), body.getUp() as Vector3dc)
         .fma(Math.cos(yaw) * Math.cos(pitch), Vector3d(body.getRight() as Vector3dc).cross(body.getUp() as Vector3dc).negate() as Vector3dc)
      var var10000: FixedWingPilotIntent = FixedWingPilotIntent.Companion.normalized$default(
         FixedWingPilotIntent.Companion, ray.x, ray.y, ray.z, proposed.getManualMask(), null, false, false, 112, null
      )
      if (var10000 == null) {
         var10000 = from
      }

      return var10000
   }

   private fun heading(ray: Vector3d): Double {
      return if (Math.hypot(ray.x, ray.z) < 1.0E-10) 0.0 else Math.toDegrees(Math.atan2(ray.x, ray.z))
   }

   private fun elevation(ray: Vector3d): Double {
      return Math.toDegrees(Math.atan2(-ray.y, Math.hypot(ray.x, ray.z)))
   }

   private fun resistAxis(from: Double, proposed: Double, limit: Double): Double {
      if (Math.abs(proposed) <= Math.abs(from) && from * proposed >= 0.0) {
         return RangesKt.coerceIn(proposed, -limit, limit)
      } else {
         val start: Double = if (from * proposed > 0.0) RangesKt.coerceAtMost(Math.abs(from), limit) else 0.0
         val wanted: Double = this.extension(start, limit)
            + RangesKt.coerceAtLeast(if (from * proposed > 0.0) Math.abs(proposed) - start else Math.abs(proposed), 0.0)
         if (wanted <= 30.0) {
            return Math.copySign(wanted, proposed)
         } else if (wanted >= this.extension(limit, limit)) {
            return Math.copySign(limit, proposed)
         } else {
            var var23: Double = start
            var var24: Double = limit
            val var13: Byte = 32

            for (int var14 = 0; var14 < var13; var14++) {
               val mid: Double = (var23 + var24) * 0.5
               if (INSTANCE.extension((var23 + var24) * 0.5, limit) < wanted) {
                  var23 = mid
               } else {
                  var24 = mid
               }
            }

            return Math.copySign((var23 + var24) * 0.5, proposed)
         }
      }
   }

   private fun extension(angle: Double, limit: Double): Double {
      val d: Double = RangesKt.coerceAtLeast(angle - 30.0, 0.0)
      return angle + 4.0 * d * d * d / (3.0 * (limit - 30.0) * (limit - 30.0))
   }
}
