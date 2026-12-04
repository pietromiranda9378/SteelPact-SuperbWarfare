package com.atsuishio.superbwarfare.client.camera

import kotlin.enums.EnumEntries

public class VehicleZoomSmoother(ratePerSecond: Double = 14.0) {
   private final val ratePerSecond: Double

   public final var current: Double
      private set

   private final var lastTimeNanos: Long
   private final var contextVehicleId: Int
   private final var contextSeatIndex: Int
   private final var contextMode: com.atsuishio.superbwarfare.client.camera.VehicleZoomSmoother.Mode

   init {
      this.ratePerSecond = ratePerSecond
      this.current = 1.0
      this.lastTimeNanos = java.lang.Long.MIN_VALUE
      this.contextVehicleId = Integer.MIN_VALUE
      this.contextSeatIndex = Integer.MIN_VALUE
      this.contextMode = VehicleZoomSmoother.Mode.NONE
   }

   public fun reset() {
      this.current = 1.0
      this.lastTimeNanos = java.lang.Long.MIN_VALUE
      this.contextVehicleId = Integer.MIN_VALUE
      this.contextSeatIndex = Integer.MIN_VALUE
      this.contextMode = VehicleZoomSmoother.Mode.NONE
   }

   public fun sample(
      vehicleId: Int,
      seatIndex: Int,
      mode: com.atsuishio.superbwarfare.client.camera.VehicleZoomSmoother.Mode,
      targetMagnification: Double,
      nowNanos: Long,
      advance: Boolean = true
   ): Double {
      val clampedTarget: Double = Companion.sanitize(targetMagnification)
      if (vehicleId != this.contextVehicleId || seatIndex != this.contextSeatIndex || mode != this.contextMode) {
         this.contextVehicleId = vehicleId
         this.contextSeatIndex = seatIndex
         this.contextMode = mode
         this.current = 1.0
         this.lastTimeNanos = nowNanos
         return this.current
      } else if (!advance) {
         return this.current
      } else {
         val dtSeconds: Double = if (this.lastTimeNanos == java.lang.Long.MIN_VALUE)
            0.0
            else
            RangesKt.coerceIn((nowNanos - this.lastTimeNanos).toDouble() * 1.0E-9, 0.0, 0.25)
         this.lastTimeNanos = nowNanos
         this.current = Companion.step(this.current, clampedTarget, dtSeconds, this.ratePerSecond)
         return this.current
      }
   }

   public fun currentForSeat(vehicleId: Int, seatIndex: Int): Double {
      return if (vehicleId == this.contextVehicleId && seatIndex == this.contextSeatIndex) this.current else 1.0
   }

   fun VehicleZoomSmoother() {
      this(0.0, 1, null)
   }

   public companion object {
      public const val DEFAULT_RATE_PER_SECOND: Double
      private const val MAX_STEP_SECONDS: Double
      private const val SNAP_LOG_EPSILON: Double
      private const val NO_CONTEXT: Int

      public fun sanitize(magnification: Double): Double {
         return if (!java.lang.Double.isInfinite(magnification) && !java.lang.Double.isNaN(magnification) && magnification > 1.0) magnification else 1.0
      }

      public fun step(current: Double, target: Double, dtSeconds: Double, ratePerSecond: Double = 14.0): Double {
         val cur: Double = this.sanitize(current)
         val tgt: Double = this.sanitize(target)
         if (dtSeconds <= 0.0 || java.lang.Double.isInfinite(dtSeconds) || java.lang.Double.isNaN(dtSeconds)) {
            return cur
         } else if (!java.lang.Double.isInfinite(ratePerSecond) && !java.lang.Double.isNaN(ratePerSecond) && !(ratePerSecond <= 0.0)) {
            val logCur: Double = Math.log(cur)
            val logTgt: Double = Math.log(tgt)
            val delta: Double = logTgt - logCur
            if (Math.abs(logTgt - logCur) <= 1.0E-4) {
               return tgt
            } else {
               val nextLog: Double = logCur + delta * (1.0 - Math.exp(-ratePerSecond * dtSeconds))
               return if (Math.abs(logTgt - nextLog) <= 1.0E-4) tgt else Math.exp(nextLog)
            }
         } else {
            return tgt
         }
      }

      public fun applyOpticalFov(baseFovDegrees: Double, magnification: Double): Double {
         val mag: Double = this.sanitize(magnification)
         return if (mag <= 1.0) baseFovDegrees else baseFovDegrees / mag
      }

      public fun applyPodFov(baseFovDegrees: Double, magnification: Double): Double {
         val mag: Double = this.sanitize(magnification)
         return if (mag <= 1.0) baseFovDegrees else Math.toDegrees(2.0 * Math.atan(Math.tan(Math.toRadians(baseFovDegrees) / 2.0) / mag))
      }
   }

   public enum class Mode {
      NONE,
      OPTICAL,
      POD
      @JvmStatic
      fun getEntries(): EnumEntries<VehicleZoomSmoother.Mode> {
         return $ENTRIES;
      }
   }
}
