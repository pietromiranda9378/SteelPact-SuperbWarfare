package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightAttitude
import org.joml.Matrix4d
import org.joml.Matrix4fc
import org.joml.Quaterniond
import org.joml.Vector3d
import org.joml.Vector3dc
import org.joml.Vector4d

public object FixedWingMouseAimMath {
   public const val MAX_PIXELS_PER_SAMPLE: Double = 256.0
   public const val DEGREES_PER_PIXEL: Double = 0.15
   public const val MAX_RADIANS_PER_SAMPLE: Double = Math.PI / 2

   public fun cameraBasis(modelView: Matrix4fc): com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Basis {
      val inverse: Matrix4d = Matrix4d(modelView).invert()
      val var10002: Vector3d = inverse.transformDirection(Vector3d(1.0, 0.0, 0.0)).normalize()
      val var10003: Vector3d = inverse.transformDirection(Vector3d(0.0, 1.0, 0.0)).normalize()
      return FixedWingMouseAimMath.Basis(var10002, var10003)
   }

   public fun steeringBasis(nose: Vector3d, camera: com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Basis): com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Basis? {
      if (nose.isFinite() && !(nose.lengthSquared() < 1.0E-8) && this.validBasis(camera)) {
         val forward: Vector3d = Vector3d(nose as Vector3dc).normalize()
         val right: Vector3d = Vector3d(camera.getRight() as Vector3dc).fma(-camera.getRight().dot(forward as Vector3dc), forward as Vector3dc)
         if (right.lengthSquared() < 1.0E-8) {
            right.set(forward as Vector3dc).cross(camera.getUp() as Vector3dc)
         }

         if (right.lengthSquared() < 1.0E-8) {
            return null
         } else {
            right.normalize()
            val var10003: Vector3d = Vector3d(right as Vector3dc).cross(forward as Vector3dc).normalize()
            return FixedWingMouseAimMath.Basis(right, var10003)
         }
      } else {
         return null
      }
   }

   public fun aircraftBasis(yaw: Float, pitch: Float, roll: Float): com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Basis {
      val attitude: Quaterniond = VehicleFlightAttitude.INSTANCE.quaternion(yaw, pitch, roll)
      val var10002: Vector3d = attitude.transform(Vector3d(-1.0, 0.0, 0.0))
      val var10003: Vector3d = attitude.transform(Vector3d(0.0, 1.0, 0.0))
      return FixedWingMouseAimMath.Basis(var10002, var10003)
   }

   public fun localDirection(intent: FixedWingPilotIntent, frame: com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Basis): Vector3d {
      val ray: Vector3d = Vector3d(intent.getDirectionX(), intent.getDirectionY(), intent.getDirectionZ())
      return Vector3d(
         ray.dot(frame.getRight() as Vector3dc),
         ray.dot(frame.getUp() as Vector3dc),
         ray.dot(Vector3d(frame.getRight() as Vector3dc).cross(frame.getUp() as Vector3dc).negate() as Vector3dc)
      )
   }

   public fun rotate(
      intent: FixedWingPilotIntent,
      basis: com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Basis,
      dx: Double,
      dy: Double,
      sensitivity: Double,
      inverted: Boolean
   ): FixedWingPilotIntent? {
      if (java.lang.Double.isInfinite(dx)
         || java.lang.Double.isNaN(dx)
         || java.lang.Double.isInfinite(dy)
         || java.lang.Double.isNaN(dy)
         || java.lang.Double.isInfinite(sensitivity)
         || java.lang.Double.isNaN(sensitivity)
         || sensitivity < 0.0
         || !this.validBasis(basis)) {
         return null
      } else if (dx == 0.0 && dy == 0.0) {
         return intent
      } else {
         val scale: Double = Math.min(1.0, 256.0 / Math.hypot(dx, dy))
         val axis: Vector3d = Vector3d(basis.getUp() as Vector3dc)
            .mul(Math.toRadians(-dx * scale * sensitivity * 0.15))
            .fma(Math.toRadians(-dy * scale * sensitivity * 0.15) * (if (inverted) -1.0 else 1.0), basis.getRight() as Vector3dc)
         val angle: Double = axis.length()
         if (java.lang.Double.isInfinite(angle) || java.lang.Double.isNaN(angle)) {
            return null
         } else if (angle == 0.0) {
            return intent
         } else {
            axis.div(angle)
            val result: Vector3d = Vector3d(intent.getDirectionX(), intent.getDirectionY(), intent.getDirectionZ())
               .rotateAxis(Math.min(angle, Math.PI / 2), axis.x, axis.y, axis.z)
               .normalize()
            return FixedWingPilotIntent.Companion.normalized$default(
               FixedWingPilotIntent.Companion, result.x, result.y, result.z, intent.getManualMask(), null, false, false, 112, null
            )
         }
      }
   }

   public fun validBasis(basis: com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Basis): Boolean {
      return basis.getRight().isFinite()
         && basis.getUp().isFinite()
         && Math.abs(basis.getRight().lengthSquared() - 1.0) < 1.0E-4
         && Math.abs(basis.getUp().lengthSquared() - 1.0) < 1.0E-4
         && Math.abs(basis.getRight().dot(basis.getUp() as Vector3dc)) < 1.0E-4
   }

   public fun rebase(
      intent: FixedWingPilotIntent,
      old: com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Basis,
      next: com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Basis
   ): FixedWingPilotIntent {
      val ray: Vector3d = Vector3d(intent.getDirectionX(), intent.getDirectionY(), intent.getDirectionZ())
      val result: Vector3d = Vector3d(next.getRight() as Vector3dc)
         .mul(ray.dot(old.getRight() as Vector3dc))
         .fma(ray.dot(old.getUp() as Vector3dc), next.getUp() as Vector3dc)
         .fma(
            ray.dot(Vector3d(old.getRight() as Vector3dc).cross(old.getUp() as Vector3dc).negate() as Vector3dc),
            Vector3d(next.getRight() as Vector3dc).cross(next.getUp() as Vector3dc).negate() as Vector3dc
         )
      var var10000: FixedWingPilotIntent = FixedWingPilotIntent.Companion.normalized$default(
         FixedWingPilotIntent.Companion, result.x, result.y, result.z, intent.getManualMask(), null, false, false, 112, null
      )
      if (var10000 == null) {
         var10000 = intent
      }

      return var10000
   }

   public fun smooth(current: FixedWingPilotIntent, target: FixedWingPilotIntent, seconds: Double): FixedWingPilotIntent {
      if (current.getDirectionX() == target.getDirectionX()
         && current.getDirectionY() == target.getDirectionY()
         && current.getDirectionZ() == target.getDirectionZ()) {
         return target
      } else {
         val blend: Double = 1.0 - Math.exp(-RangesKt.coerceIn(seconds, 0.0, 0.1) / 0.018)
         val a: Vector3d = Vector3d(current.getDirectionX(), current.getDirectionY(), current.getDirectionZ())
         val b: Vector3d = Vector3d(target.getDirectionX(), target.getDirectionY(), target.getDirectionZ())
         if (a.distanceSquared(b as Vector3dc) < 1.0E-16) {
            return target
         } else {
            val axis: Vector3d = Vector3d(a as Vector3dc).cross(b as Vector3dc)
            val angle: Double = Math.atan2(axis.length(), RangesKt.coerceIn(a.dot(b as Vector3dc), -1.0, 1.0))
            if (axis.lengthSquared() < 1.0E-20) {
               return target
            } else {
               axis.normalize()
               a.rotateAxis(angle * blend, axis.x, axis.y, axis.z)
               var var10000: FixedWingPilotIntent = FixedWingPilotIntent.Companion.normalized$default(
                  FixedWingPilotIntent.Companion, a.x, a.y, a.z, target.getManualMask(), null, false, false, 112, null
               )
               if (var10000 == null) {
                  var10000 = target
               }

               return var10000
            }
         }
      }
   }

   public fun relax(intent: FixedWingPilotIntent, body: com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Basis, seconds: Double): FixedWingPilotIntent {
      return this.relax(intent, body, seconds, 20.0)
   }

   public fun relax(
      intent: FixedWingPilotIntent,
      body: com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Basis,
      seconds: Double,
      halfLifeSeconds: Double
   ): FixedWingPilotIntent {
      if (!java.lang.Double.isInfinite(halfLifeSeconds) && !java.lang.Double.isNaN(halfLifeSeconds) && !(halfLifeSeconds <= 0.0)) {
         val nose: Vector3d = Vector3d(body.getRight() as Vector3dc).cross(body.getUp() as Vector3dc).negate()
         val ray: Vector3d = Vector3d(intent.getDirectionX(), intent.getDirectionY(), intent.getDirectionZ())
         val axis: Vector3d = Vector3d(ray as Vector3dc).cross(nose as Vector3dc)
         if (axis.lengthSquared() < 1.0E-20) {
            return intent
         } else {
            val angle: Double = Math.atan2(axis.length(), RangesKt.coerceIn(ray.dot(nose as Vector3dc), -1.0, 1.0))
            axis.normalize()
            ray.rotateAxis(angle * (1.0 - Math.exp(-Math.log(2.0) * RangesKt.coerceIn(seconds, 0.0, 0.5) / halfLifeSeconds)), axis.x, axis.y, axis.z)
            var var10000: FixedWingPilotIntent = FixedWingPilotIntent.Companion.normalized$default(
               FixedWingPilotIntent.Companion, ray.x, ray.y, ray.z, intent.getManualMask(), null, false, false, 112, null
            )
            if (var10000 == null) {
               var10000 = intent
            }

            return var10000
         }
      } else {
         return intent
      }
   }

   public fun project(x: Double, y: Double, z: Double, modelView: Matrix4fc, projection: Matrix4fc, width: Int, height: Int): com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Marker? {
      label13:
      if (width >= 32 && height >= 32) {
         val var10000: FixedWingMouseAimMath.Projection = this.projectDirection(x, y, z, modelView, projection)
         return if (var10000 == null)
            null
            else
            FixedWingMouseAimMath.Marker(
               RangesKt.coerceIn((float)(width.toDouble() * (0.5 + var10000.getHorizontal() * 0.5)), 10.0F, width.toFloat() - 11.0F),
               RangesKt.coerceIn((float)(height.toDouble() * (0.5 + var10000.getVertical() * 0.5)), 10.0F, height.toFloat() - 11.0F),
               var10000.getOnScreen()
            )
      } else {
         return null
      }
   }

   public fun screenRollInput(x: Double, y: Double, z: Double, modelView: Matrix4fc, projection: Matrix4fc): Float? {
      val var10000: FixedWingMouseAimMath.Projection = this.projectDirection(x, y, z, modelView, projection)
      return if (var10000 != null) RangesKt.coerceIn.toFloat()(var10000.getHorizontal(), -1.0, 1.0) else null
   }

   public fun screenVerticalInput(x: Double, y: Double, z: Double, modelView: Matrix4fc, projection: Matrix4fc): Float? {
      val var10000: FixedWingMouseAimMath.Projection = this.projectDirection(x, y, z, modelView, projection)
      return if (var10000 != null) RangesKt.coerceIn.toFloat()(var10000.getVertical(), -1.0, 1.0) else null
   }

   public fun screenRollError(target: FixedWingPilotIntent, noseX: Double, noseY: Double, noseZ: Double, modelView: Matrix4fc, projection: Matrix4fc): Float? {
      return this.screenAxisError(target, noseX, noseY, noseZ, modelView, projection, false)
   }

   public fun screenVerticalError(target: FixedWingPilotIntent, noseX: Double, noseY: Double, noseZ: Double, modelView: Matrix4fc, projection: Matrix4fc): Float? {
      return this.screenAxisError(target, noseX, noseY, noseZ, modelView, projection, true)
   }

   private fun screenAxisError(
      target: FixedWingPilotIntent,
      noseX: Double,
      noseY: Double,
      noseZ: Double,
      modelView: Matrix4fc,
      projection: Matrix4fc,
      vertical: Boolean
   ): Float? {
      var var10000: java.lang.Double = screenAxisError$coordinate(
         modelView, projection, vertical, target.getDirectionX(), target.getDirectionY(), target.getDirectionZ()
      )
      if (var10000 != null) {
         val aim: Double = var10000
         var10000 = screenAxisError$coordinate(modelView, projection, vertical, noseX, noseY, noseZ)
         if (var10000 == null) {
            return null
         } else {
            val var15: java.lang.Double = aim - var10000
            val it: Double = var15.doubleValue()
            var10000 = if (!java.lang.Double.isInfinite(it) && !java.lang.Double.isNaN(it)) var15 else null
            return if (var10000 != null) RangesKt.coerceIn(var10000, -1.0, 1.0).toFloat() else null
         }
      } else {
         return null
      }
   }

   private fun projectDirection(x: Double, y: Double, z: Double, modelView: Matrix4fc, projection: Matrix4fc): com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Projection? {
      if (!java.lang.Double.isInfinite(x)
         && !java.lang.Double.isNaN(x)
         && !java.lang.Double.isInfinite(y)
         && !java.lang.Double.isNaN(y)
         && !java.lang.Double.isInfinite(z)
         && !java.lang.Double.isNaN(z)) {
         val clip: Vector4d = Vector4d(x, y, z, 0.0).mul(modelView).mul(projection)
         if (clip.isFinite() && !(x * x + y * y + z * z < 1.0E-12)) {
            val inFront: Boolean = clip.w > 1.0E-8
            val divisor: Double = Math.max(Math.abs(clip.w), 1.0E-8)
            var horizontal: Double = clip.x / divisor
            var vertical: Double = -clip.y / divisor
            val onScreen: Boolean = inFront && Math.abs(horizontal) <= 1.0 && Math.abs(vertical) <= 1.0
            if (!onScreen) {
               if (Math.abs(horizontal) + Math.abs(vertical) < 1.0E-8) {
                  vertical = -1.0
               }

               val edge: Double = Math.max(Math.abs(horizontal), Math.abs(vertical))
               horizontal /= edge
               vertical /= edge
            }

            return FixedWingMouseAimMath.Projection(horizontal, vertical, onScreen)
         } else {
            return null
         }
      } else {
         return null
      }
   }

   @JvmStatic
   fun `screenAxisError$coordinate`(`$modelView`: Matrix4fc, `$projection`: Matrix4fc, `$vertical`: Boolean, x: Double, y: Double, z: Double): java.lang.Double {
      if (!java.lang.Double.isInfinite(x)
         && !java.lang.Double.isNaN(x)
         && !java.lang.Double.isInfinite(y)
         && !java.lang.Double.isNaN(y)
         && !java.lang.Double.isInfinite(z)
         && !java.lang.Double.isNaN(z)
         && !(x * x + y * y + z * z < 1.0E-12)) {
         val clip: Vector4d = Vector4d(x, y, z, 0.0).mul(`$modelView`).mul(`$projection`)
         if (!clip.isFinite()) {
            return null
         } else {
            val var10000: java.lang.Double
            if (clip.w > 1.0E-8) {
               var10000 = (if (`$vertical`) -clip.y else clip.x) / clip.w
            } else {
               val var13: FixedWingMouseAimMath.Projection = INSTANCE.projectDirection(x, y, z, `$modelView`, `$projection`)
               var10000 = if (var13 != null) if (`$vertical`) var13.getVertical() else var13.getHorizontal() else null
            }

            return var10000
         }
      } else {
         return null
      }
   }

   public data class Basis(right: Vector3d, up: Vector3d) {
      public final val right: Vector3d
      public final val up: Vector3d

      init {
         this.right = right
         this.up = up
      }

      public operator fun component1(): Vector3d {
         return this.right
      }

      public operator fun component2(): Vector3d {
         return this.up
      }

      public fun copy(right: Vector3d = this.right, up: Vector3d = this.up): com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Basis {
         return FixedWingMouseAimMath.Basis(right, up)
      }

      public override fun toString(): String {
         return "Basis(right=${this.right}, up=${this.up})"
      }

      public override fun hashCode(): Int {
         return this.right.hashCode() * 31 + this.up.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is FixedWingMouseAimMath.Basis) {
            return false
         } else {
            val var2: FixedWingMouseAimMath.Basis = other as FixedWingMouseAimMath.Basis
            if (!(this.right == (other as FixedWingMouseAimMath.Basis).right)) {
               return false
            } else {
               return this.up == var2.up
            }
         }
      }
   }

   public data class Marker(x: Float, y: Float, onScreen: Boolean) {
      public final val x: Float
      public final val y: Float
      public final val onScreen: Boolean

      init {
         this.x = x
         this.y = y
         this.onScreen = onScreen
      }

      public operator fun component1(): Float {
         return this.x
      }

      public operator fun component2(): Float {
         return this.y
      }

      public operator fun component3(): Boolean {
         return this.onScreen
      }

      public fun copy(x: Float = this.x, y: Float = this.y, onScreen: Boolean = this.onScreen): com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Marker {
         return FixedWingMouseAimMath.Marker(x, y, onScreen)
      }

      public override fun toString(): String {
         return "Marker(x=${this.x}, y=${this.y}, onScreen=${this.onScreen})"
      }

      public override fun hashCode(): Int {
         return (java.lang.Float.hashCode(this.x) * 31 + java.lang.Float.hashCode(this.y)) * 31 + java.lang.Boolean.hashCode(this.onScreen)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is FixedWingMouseAimMath.Marker) {
            return false
         } else {
            val var2: FixedWingMouseAimMath.Marker = other as FixedWingMouseAimMath.Marker
            if (java.lang.Float.compare(this.x, (other as FixedWingMouseAimMath.Marker).x) != 0) {
               return false
            } else if (java.lang.Float.compare(this.y, var2.y) != 0) {
               return false
            } else {
               return this.onScreen == var2.onScreen
            }
         }
      }
   }

   private data class Projection(horizontal: Double, vertical: Double, onScreen: Boolean) {
      public final val horizontal: Double
      public final val vertical: Double
      public final val onScreen: Boolean

      init {
         this.horizontal = horizontal
         this.vertical = vertical
         this.onScreen = onScreen
      }

      public operator fun component1(): Double {
         return this.horizontal
      }

      public operator fun component2(): Double {
         return this.vertical
      }

      public operator fun component3(): Boolean {
         return this.onScreen
      }

      public fun copy(horizontal: Double = this.horizontal, vertical: Double = this.vertical, onScreen: Boolean = this.onScreen): com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Projection {
         return FixedWingMouseAimMath.Projection(horizontal, vertical, onScreen)
      }

      public override fun toString(): String {
         return "Projection(horizontal=${this.horizontal}, vertical=${this.vertical}, onScreen=${this.onScreen})"
      }

      public override fun hashCode(): Int {
         return (java.lang.Double.hashCode(this.horizontal) * 31 + java.lang.Double.hashCode(this.vertical)) * 31 + java.lang.Boolean.hashCode(this.onScreen)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is FixedWingMouseAimMath.Projection) {
            return false
         } else {
            val var2: FixedWingMouseAimMath.Projection = other as FixedWingMouseAimMath.Projection
            if (java.lang.Double.compare(this.horizontal, (other as FixedWingMouseAimMath.Projection).horizontal) != 0) {
               return false
            } else if (java.lang.Double.compare(this.vertical, var2.vertical) != 0) {
               return false
            } else {
               return this.onScreen == var2.onScreen
            }
         }
      }
   }
}
