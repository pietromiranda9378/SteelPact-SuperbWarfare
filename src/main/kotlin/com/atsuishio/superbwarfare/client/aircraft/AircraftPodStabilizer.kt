package com.atsuishio.superbwarfare.client.aircraft

import net.minecraft.world.phys.Vec3
import org.joml.Matrix4d
import org.joml.Matrix4dc
import org.joml.Vector3d

internal class AircraftPodStabilizer {
   private final var anchor: Vec3?
   private final var cursorX: Double = java.lang.Double.NaN
   private final var cursorY: Double = java.lang.Double.NaN

   public fun reset() {
      this.anchor = null
      this.resetCursor()
   }

   public fun resetCursor() {
      this.cursorX = java.lang.Double.NaN
      this.cursorY = java.lang.Double.NaN
   }

   public fun begin(pod: AircraftPodView, hull: Matrix4d, origin: Vec3) {
      val local: Vec3 = this.preciseDirection(RangesKt.coerceIn(30.0, pod.getPitchMin().toDouble(), pod.getPitchMax().toDouble()), 0.0)
      val world: Vector3d = hull.transformDirection(Vector3d(local.x, local.y, local.z)).normalize()
      this.anchor = origin.add(Vec3(world.x, world.y, world.z).scale(pod.getRange()))
      this.resetCursor()
   }

   public fun designate(point: Vec3) {
      if (this.finite(point)) {
         this.anchor = point
      }
   }

   public fun direction(pod: AircraftPodView, hull: Matrix4d, origin: Vec3): Vec3? {
      if (this.anchor == null) {
         return null
      } else {
         val delta: Vec3 = this.anchor.subtract(origin)
         if (this.finite(delta) && !(delta.lengthSqr() < 1.0E-8)) {
            val wanted: Vec3 = delta.normalize()
            val local: Vector3d = Matrix4d(hull as Matrix4dc).invert().transformDirection(Vector3d(wanted.x, wanted.y, wanted.z)).normalize()
            val yaw: Double = Math.toDegrees(Math.atan2(-local.x, local.z))
            val pitch: Double = Math.toDegrees(Math.atan2(-local.y, Math.hypot(local.x, local.z)))
            val boundedYaw: Double = RangesKt.coerceIn(yaw, -(pod.getYawLimit().toDouble()), pod.getYawLimit().toDouble())
            val boundedPitch: Double = RangesKt.coerceIn(pitch, pod.getPitchMin().toDouble(), pod.getPitchMax().toDouble())
            if (Math.abs(yaw - boundedYaw) < 1.0E-5 && Math.abs(pitch - boundedPitch) < 1.0E-5) {
               return wanted
            } else {
               val constrained: Vec3 = this.preciseDirection(boundedPitch, boundedYaw)
               val world: Vector3d = hull.transformDirection(Vector3d(constrained.x, constrained.y, constrained.z)).normalize()
               val result: Vec3 = Vec3(world.x, world.y, world.z)
               this.anchor = origin.add(result.scale(RangesKt.coerceIn(delta.length(), 1.0, pod.getRange())))
               return result
            }
         } else {
            return null
         }
      }
   }

   public fun sample(x: Double, y: Double, sensitivity: Double, zoom: Double, pod: AircraftPodView, hull: Matrix4d, origin: Vec3): Boolean {
      if (!java.lang.Double.isInfinite(x)
         && !java.lang.Double.isNaN(x)
         && !java.lang.Double.isInfinite(y)
         && !java.lang.Double.isNaN(y)
         && !java.lang.Double.isInfinite(sensitivity)
         && !java.lang.Double.isNaN(sensitivity)) {
         var var10000: Vec3 = this.direction(pod, hull, origin)
         if (var10000 == null) {
            return false
         } else {
            var moved: Boolean = false
            var scale: Double = this.cursorX
            if (!java.lang.Double.isInfinite(this.cursorX) && !java.lang.Double.isNaN(scale)) {
               scale = this.cursorY
               if (!java.lang.Double.isInfinite(this.cursorY) && !java.lang.Double.isNaN(scale) && (x != this.cursorX || y != this.cursorY)) {
                  moved = true
                  scale = RangesKt.coerceIn(sensitivity, 0.01, 2.0) / RangesKt.coerceIn(zoom, 1.0, pod.getMaxZoom())
                  val yaw: Double = Math.toDegrees(Math.atan2(-var10000.x, var10000.z)) + RangesKt.coerceIn(x - this.cursorX, -256.0, 256.0) * scale
                  val pitch: Double = RangesKt.coerceIn(
                     Math.toDegrees(Math.atan2(-var10000.y, Math.hypot(var10000.x, var10000.z))) + RangesKt.coerceIn(y - this.cursorY, -256.0, 256.0) * scale,
                     -89.99,
                     89.99
                  )
                  var10000 = this.anchor
                  this.anchor = origin.add(this.preciseDirection(pitch, yaw).scale(RangesKt.coerceIn(var10000.distanceTo(origin), 1.0, pod.getRange())))
                  this.direction(pod, hull, origin)
               }
            }

            this.cursorX = x
            this.cursorY = y
            return moved
         }
      } else {
         this.resetCursor()
         return false
      }
   }

   private fun finite(v: Vec3): Boolean {
      var var2: Double = v.x
      if (!java.lang.Double.isInfinite(v.x) && !java.lang.Double.isNaN(var2)) {
         var2 = v.y
         if (!java.lang.Double.isInfinite(v.y) && !java.lang.Double.isNaN(var2)) {
            var2 = v.z
            if (!java.lang.Double.isInfinite(v.z) && !java.lang.Double.isNaN(var2)) {
               return true
            }
         }
      }

      return false
   }

   private fun preciseDirection(pitch: Double, yaw: Double): Vec3 {
      val p: Double = Math.toRadians(pitch)
      val y: Double = Math.toRadians(yaw)
      return Vec3(-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p))
   }
}
