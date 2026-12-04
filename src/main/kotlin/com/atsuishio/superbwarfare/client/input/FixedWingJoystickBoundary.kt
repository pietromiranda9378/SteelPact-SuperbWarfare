package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent
import com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Basis
import org.joml.Matrix4d
import org.joml.Matrix4dc
import org.joml.Matrix4f
import org.joml.Matrix4fc
import org.joml.Vector3d
import org.joml.Vector3dc
import org.joml.Vector4d

public object FixedWingJoystickBoundary {
   public fun halfSize(width: Int, height: Int): Float {
      return Math.min(width, height) * 0.3F
   }

   public fun halfTravel(width: Int, height: Int): Float {
      return RangesKt.coerceAtLeast(this.halfSize(width, height) - 7.0F, 1.0F)
   }

   public fun heldAxes(target: FixedWingPilotIntent, body: Basis, width: Int, height: Int): com.atsuishio.superbwarfare.client.input.FixedWingJoystickBoundary.Axes? {
      if (width >= 32 && height >= 32 && FixedWingMouseAimMath.INSTANCE.validBasis(body)) {
         val local: Vector3d = FixedWingMouseAimMath.INSTANCE.localDirection(target, body)
         val scale: Double = height / (2.0 * this.halfTravel(width, height) * Math.tan(Math.toRadians(35.0)))
         val divisor: Double = RangesKt.coerceAtLeast(Math.abs(local.z), 1.0E-8)
         val horizontal: Double = local.x * scale / divisor
         var vertical: Double = -local.y * scale / divisor
         if (local.z <= 0.0 && Math.hypot(horizontal, -local.y * scale / divisor) < 1.0E-8) {
            vertical = -1.0
         }

         val length: Double = RangesKt.coerceAtLeast(Math.hypot(horizontal, vertical), 1.0)
         return FixedWingJoystickBoundary.Axes((horizontal / length).toFloat(), (vertical / length).toFloat())
      } else {
         return null
      }
   }

   public fun constrainHeld(target: FixedWingPilotIntent, body: Basis, width: Int, height: Int): FixedWingPilotIntent {
      if (width >= 32 && height >= 32 && FixedWingMouseAimMath.INSTANCE.validBasis(body)) {
         val local: Vector3d = FixedWingMouseAimMath.INSTANCE.localDirection(target, body)
         val limit: Double = 2.0 * this.halfTravel(width, height) / height * Math.tan(Math.toRadians(35.0))
         val radial: Double = Math.hypot(local.x, local.y)
         if (local.z > 0.0 && radial <= local.z * limit) {
            return target
         } else {
            val x: Double = if (radial <= 1.0E-8) 0.0 else local.x / radial
            val y: Double = if (radial <= 1.0E-8) 1.0 else local.y / radial
            val ray: Vector3d = Vector3d(body.getRight() as Vector3dc)
               .cross(body.getUp() as Vector3dc)
               .negate()
               .fma(x * limit, body.getRight() as Vector3dc)
               .fma(y * limit, body.getUp() as Vector3dc)
               .normalize()
            var var10000: FixedWingPilotIntent = FixedWingPilotIntent.Companion
               .normalized(ray.x, ray.y, ray.z, target.getManualMask(), target.getScreenRollInput(), target.getFirstPerson(), target.getInversionRequested())
            if (var10000 == null) {
               var10000 = target
            }

            return var10000
         }
      } else {
         return target
      }
   }

   private fun steeringProjection(projection: Matrix4fc, width: Int, height: Int): Matrix4f {
      val scale: Float = (float)(1.0 / Math.tan(Math.toRadians(35.0)))
      val var10000: Matrix4f = Matrix4f(projection).m00(scale * height.toFloat() / width.toFloat()).m11(scale)
      return var10000
   }

   public fun axes(target: FixedWingPilotIntent, nose: Vector3d, modelView: Matrix4fc, projection: Matrix4fc, width: Int, height: Int): com.atsuishio.superbwarfare.client.input.FixedWingJoystickBoundary.Axes? {
      if (width >= 32 && height >= 32) {
         val steering: Matrix4f = this.steeringProjection(projection, width, height)
         var var10000: java.lang.Float = FixedWingMouseAimMath.INSTANCE.screenRollError(target, nose.x, nose.y, nose.z, modelView, steering as Matrix4fc)
         if (var10000 != null) {
            val x: Float = var10000
            var10000 = FixedWingMouseAimMath.INSTANCE.screenVerticalError(target, nose.x, nose.y, nose.z, modelView, steering as Matrix4fc)
            if (var10000 != null) {
               val y: Float = var10000
               val travel: Float = this.halfTravel(width, height)
               val length: Float = RangesKt.coerceAtLeast(
                  Math.hypot.toFloat()((double)(x * width.toFloat() / (2.0F * travel)), (double)(y * height.toFloat() / (2.0F * travel))), 1.0F
               )
               return FixedWingJoystickBoundary.Axes(x * width / (2.0F * travel) / length, y * height / (2.0F * travel) / length)
            } else {
               return null
            }
         } else {
            return null
         }
      } else {
         return null
      }
   }

   public fun constrain(target: FixedWingPilotIntent, nose: Vector3d, modelView: Matrix4fc, projection: Matrix4fc, width: Int, height: Int): FixedWingPilotIntent {
      if (width >= 32 && height >= 32) {
         val steering: Matrix4f = this.steeringProjection(projection, width, height)
         val aim: Vector4d = Vector4d(target.getDirectionX(), target.getDirectionY(), target.getDirectionZ(), 0.0)
            .mul(modelView)
            .mul(steering as Matrix4fc)
         val origin: Vector4d = Vector4d(nose.x, nose.y, nose.z, 0.0).mul(modelView).mul(steering as Matrix4fc)
         if (aim.isFinite() && origin.isFinite() && !(origin.w <= 1.0E-8)) {
            val spanX: Double = 2.0 * this.halfTravel(width, height) / width
            val spanY: Double = 2.0 * this.halfTravel(width, height) / height
            val ox: Double = origin.x / origin.w
            val oy: Double = origin.y / origin.w
            val divisor: Double = RangesKt.coerceAtLeast(Math.abs(aim.w), 1.0E-8)
            val dx: Double = aim.x / divisor - ox
            val dy: Double = aim.y / divisor - oy
            val length: Double = Math.hypot(dx / spanX, (aim.y / divisor - oy) / spanY)
            if (aim.w > 1.0E-8 && length <= 1.0) {
               return target
            } else {
               val scale: Double = RangesKt.coerceAtLeast(length, 1.0)
               val viewRay: Vector4d = Vector4d(ox + dx / scale, oy + dy / scale, -1.0, 1.0).mul(Matrix4d(steering as Matrix4fc).invert() as Matrix4dc)
               val direction: Vector3d = Matrix4d(modelView).invert().transformDirection(Vector3d(viewRay.x, viewRay.y, viewRay.z)).normalize()
               if (!direction.isFinite()) {
                  return target
               } else {
                  var var10000: FixedWingPilotIntent = FixedWingPilotIntent.Companion
                     .normalized(
                        direction.x,
                        direction.y,
                        direction.z,
                        target.getManualMask(),
                        target.getScreenRollInput(),
                        target.getFirstPerson(),
                        target.getInversionRequested()
                     )
                  if (var10000 == null) {
                     var10000 = target
                  }

                  return var10000
               }
            }
         } else {
            return target
         }
      } else {
         return target
      }
   }

   public data class Axes(horizontal: Float, vertical: Float) {
      public final val horizontal: Float
      public final val vertical: Float

      init {
         this.horizontal = horizontal
         this.vertical = vertical
      }

      public operator fun component1(): Float {
         return this.horizontal
      }

      public operator fun component2(): Float {
         return this.vertical
      }

      public fun copy(horizontal: Float = this.horizontal, vertical: Float = this.vertical): com.atsuishio.superbwarfare.client.input.FixedWingJoystickBoundary.Axes {
         return FixedWingJoystickBoundary.Axes(horizontal, vertical)
      }

      public override fun toString(): String {
         return "Axes(horizontal=${this.horizontal}, vertical=${this.vertical})"
      }

      public override fun hashCode(): Int {
         return java.lang.Float.hashCode(this.horizontal) * 31 + java.lang.Float.hashCode(this.vertical)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is FixedWingJoystickBoundary.Axes) {
            return false
         } else {
            val var2: FixedWingJoystickBoundary.Axes = other as FixedWingJoystickBoundary.Axes
            if (java.lang.Float.compare(this.horizontal, (other as FixedWingJoystickBoundary.Axes).horizontal) != 0) {
               return false
            } else {
               return java.lang.Float.compare(this.vertical, var2.vertical) == 0
            }
         }
      }
   }
}
