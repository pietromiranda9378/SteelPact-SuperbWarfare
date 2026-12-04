package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent
import java.util.ArrayDeque

public class FixedWingCameraMotion {
   private final val yaw: com.atsuishio.superbwarfare.client.camera.FixedWingCameraMotion.Axis = FixedWingCameraMotion.Axis()
   private final val pitch: com.atsuishio.superbwarfare.client.camera.FixedWingCameraMotion.Axis = FixedWingCameraMotion.Axis()
   private final var frame: Long = java.lang.Long.MIN_VALUE
   private final var nanos: Long
   private final var angles: Pair<Double, Double> = TuplesKt.to(0.0, 0.0)
   private final val targets: ArrayDeque<com.atsuishio.superbwarfare.client.camera.FixedWingCameraMotion.TargetSample> = ArrayDeque()

   private fun delayedTarget(now: Long, targetYaw: Double, targetPitch: Double, baseYaw: Double, basePitch: Double): com.atsuishio.superbwarfare.client.camera.FixedWingCameraMotion.TargetSample {
      if (this.targets.isEmpty()) {
         this.targets.add(FixedWingCameraMotion.TargetSample(now - 75000000L, baseYaw + this.yaw.getValue(), basePitch + this.pitch.getValue()))
      }

      val last: FixedWingCameraMotion.TargetSample = this.targets.getLast()
      if (now - last.getNanos() < 1000000L) {
         this.targets.removeLast()
         this.targets.add(FixedWingCameraMotion.TargetSample(last.getNanos(), targetYaw, targetPitch))
      } else {
         this.targets.add(FixedWingCameraMotion.TargetSample(now, targetYaw, targetPitch))
      }

      val cutoff: Long = now - 75000000L

      while (this.targets.size() > 1) {
         val first: FixedWingCameraMotion.TargetSample = this.targets.removeFirst()
         if (this.targets.getFirst().getNanos() > cutoff) {
            this.targets.addFirst(first)
            break
         }
      }

      val var10000: Any = this.targets.getFirst()
      return var10000 as FixedWingCameraMotion.TargetSample
   }

   public fun advance(frameId: Long, nowNanos: Long, target: FixedWingPilotIntent?, baseYaw: Double, basePitch: Double, strength: Double, manual: Boolean) {
      if (this.frame != frameId) {
         val seconds: Double = if (this.frame == java.lang.Long.MIN_VALUE) 0.0 else (nowNanos - this.nanos) * 1.0E-9
         this.frame = frameId
         this.nanos = nowNanos
         if (!java.lang.Double.isInfinite(baseYaw)
            && !java.lang.Double.isNaN(baseYaw)
            && !java.lang.Double.isInfinite(basePitch)
            && !java.lang.Double.isNaN(basePitch)
            && !java.lang.Double.isInfinite(strength)
            && !java.lang.Double.isNaN(strength)
            && !(strength <= 0.0)
            && target != null
            && !java.lang.Double.isInfinite(seconds)
            && !java.lang.Double.isNaN(seconds)
            && !(seconds < 0.0)) {
            val var10000: Double
            if (seconds > 0.25) {
               this.yaw.stop()
               this.pitch.stop()
               this.targets.clear()
               var10000 = 0.0
            } else {
               var10000 = RangesKt.coerceAtMost(seconds, 0.1)
            }

            var aimYaw: Double = Math.toDegrees(Math.atan2(-target.getDirectionX(), target.getDirectionZ()))
            var aimPitch: Double = Math.toDegrees(Math.atan2(-target.getDirectionY(), Math.hypot(target.getDirectionX(), target.getDirectionZ())))
            val alternateYaw: Double = aimYaw + 180.0
            val alternatePitch: Double = 180.0 - aimPitch
            if (advance$distance(baseYaw, this, basePitch, alternateYaw, 180.0 - aimPitch) < advance$distance(baseYaw, this, basePitch, aimYaw, aimPitch)) {
               aimYaw = alternateYaw
               aimPitch = alternatePitch
            }

            val delayed: FixedWingCameraMotion.TargetSample = this.delayedTarget(nowNanos, aimYaw, aimPitch, baseYaw, basePitch)
            val desiredYaw: Double = this.yaw.getValue()
               + FixedWingCameraMotion.Companion.access$wrap(Companion, delayed.getYaw() - baseYaw - this.yaw.getValue())
            val desiredPitch: Double = this.pitch.getValue()
               + FixedWingCameraMotion.Companion.access$wrap(Companion, delayed.getPitch() - basePitch - this.pitch.getValue())
            val frequency: Double = 12.0 + 24.0 * RangesKt.coerceIn(strength, 0.0, 1.0)
            this.yaw.advance(desiredYaw, var10000, frequency)
            this.pitch.advance(desiredPitch, var10000, frequency)
            this.angles = TuplesKt.to(this.yaw.getValue(), this.pitch.getValue())
         } else {
            this.yaw.reset()
            this.pitch.reset()
            this.targets.clear()
            this.angles = TuplesKt.to(0.0, 0.0)
         }
      }
   }

   public fun sample(): Pair<Double, Double> {
      return this.angles
   }

   public fun reset() {
      this.yaw.reset()
      this.pitch.reset()
      this.targets.clear()
      this.angles = TuplesKt.to(0.0, 0.0)
      this.frame = java.lang.Long.MIN_VALUE
      this.nanos = 0L
   }

   @JvmStatic
   fun `advance$distance`(`$baseYaw`: Double, `this$0`: FixedWingCameraMotion, `$basePitch`: Double, y: Double, p: Double): Double {
      return Math.pow(FixedWingCameraMotion.Companion.access$wrap(Companion, y - `$baseYaw` - `this$0`.yaw.getValue()), 2.toDouble())
         + Math.pow(FixedWingCameraMotion.Companion.access$wrap(Companion, p - `$basePitch` - `this$0`.pitch.getValue()), 2.toDouble())
   }

   private class Axis {
      public final var value: Double
         internal set

      public final var velocity: Double
         internal set

      public fun advance(target: Double, seconds: Double, frequency: Double) {
         val error: Double = this.value - target
         val impulse: Double = (this.velocity + frequency * (this.value - target)) * seconds
         val decay: Double = Math.exp(-frequency * seconds)
         this.value = target + (error + impulse) * decay
         this.velocity = (this.velocity - frequency * impulse) * decay
         if (Math.abs(this.value - target) < 1.0E-8 && Math.abs(this.velocity) < 1.0E-8) {
            this.value = target
            this.velocity = 0.0
         }
      }

      public fun stop() {
         this.velocity = 0.0
      }

      public fun reset() {
         this.value = 0.0
         this.velocity = 0.0
      }
   }

   public companion object {
      private const val CHASE_DELAY_NANOS: Long
      private const val MAX_FRAME_GAP_SECONDS: Double

      private fun wrap(degrees: Double): Double {
         return ((degrees + 180.0) % 360.0 + 360.0) % 360.0 - 180.0
      }
   }

   private data class TargetSample(nanos: Long, yaw: Double, pitch: Double) {
      public final val nanos: Long
      public final val yaw: Double
      public final val pitch: Double

      init {
         this.nanos = nanos
         this.yaw = yaw
         this.pitch = pitch
      }

      public operator fun component1(): Long {
         return this.nanos
      }

      public operator fun component2(): Double {
         return this.yaw
      }

      public operator fun component3(): Double {
         return this.pitch
      }

      public fun copy(nanos: Long = this.nanos, yaw: Double = this.yaw, pitch: Double = this.pitch): com.atsuishio.superbwarfare.client.camera.FixedWingCameraMotion.TargetSample {
         return FixedWingCameraMotion.TargetSample(nanos, yaw, pitch)
      }

      public override fun toString(): String {
         return "TargetSample(nanos=${this.nanos}, yaw=${this.yaw}, pitch=${this.pitch})"
      }

      public override fun hashCode(): Int {
         return (java.lang.Long.hashCode(this.nanos) * 31 + java.lang.Double.hashCode(this.yaw)) * 31 + java.lang.Double.hashCode(this.pitch)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is FixedWingCameraMotion.TargetSample) {
            return false
         } else {
            val var2: FixedWingCameraMotion.TargetSample = other as FixedWingCameraMotion.TargetSample
            if (this.nanos != (other as FixedWingCameraMotion.TargetSample).nanos) {
               return false
            } else if (java.lang.Double.compare(this.yaw, var2.yaw) != 0) {
               return false
            } else {
               return java.lang.Double.compare(this.pitch, var2.pitch) == 0
            }
         }
      }
   }
}
