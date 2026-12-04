package com.atsuishio.superbwarfare.client.flightdisplay

internal class AircraftSensorFeedState<T> {
   private final var sequence: Long = -1L
   private final var tick: Long = -1L
   private final var previousTick: Long = -1L
   private final var previous: Any?
   private final var current: Any?
   private final var receivedAt: Long

   public fun reset() {
      this.sequence = -1L
      this.tick = -1L
      this.previousTick = -1L
      this.previous = null
      this.current = null
      this.receivedAt = 0L
   }

   public fun accept(sequence: Long, tick: Long, value: Any?, now: Long): Boolean {
      if (sequence >= 0L && tick >= 0L && sequence >= this.sequence && (sequence != this.sequence || tick > this.tick)) {
         var var10001: Any
         if (sequence == this.sequence) {
            var10001 = this.current
            if (this.current == null) {
               var10001 = value
            }
         } else {
            var10001 = value
         }

         this.previous = (T)var10001
         this.previousTick = if (sequence == this.sequence && this.current != null) this.tick else tick
         this.sequence = sequence
         this.tick = tick
         this.current = (T)value
         this.receivedAt = now
         if (value == null) {
            this.previous = null
         }

         return true
      } else {
         return false
      }
   }

   public fun sample(now: Long): com.atsuishio.superbwarfare.client.flightdisplay.AircraftSensorFeedState.Sample<Any>? {
      if (this.current == null) {
         return null
      } else {
         val value: Any = this.current
         val elapsed: Long = now - this.receivedAt
         if (now - this.receivedAt >= 0L && now - this.receivedAt < 1000000000L) {
            val interval: Double = RangesKt.coerceIn(this.tick - this.previousTick, 1L, 10L) * 5.0E7
            val var10000: AircraftSensorFeedState.Sample = new AircraftSensorFeedState.Sample
            var var10002: Any = this.previous
            if (this.previous == null) {
               var10002 = value
            }

            var10000./* $VF: Unable to resugar constructor */<init>(var10002, value, RangesKt.coerceIn(elapsed.toDouble() / interval, 0.0, 1.0))
            return var10000
         } else {
            return null
         }
      }
   }

   public data class Sample<T>(previous: Any, current: Any, fraction: Double) {
      public final val previous: Any
      public final val current: Any
      public final val fraction: Double

      init {
         this.previous = (T)previous
         this.current = (T)current
         this.fraction = fraction
      }

      public operator fun component1(): Any {
         return this.previous
      }

      public operator fun component2(): Any {
         return this.current
      }

      public operator fun component3(): Double {
         return this.fraction
      }

      public fun copy(previous: Any = this.previous, current: Any = this.current, fraction: Double = this.fraction): com.atsuishio.superbwarfare.client.flightdisplay.AircraftSensorFeedState.Sample<
            Any
         > {
         return new AircraftSensorFeedState.Sample<>((T)previous, (T)current, fraction)
      }

      public override fun toString(): String {
         return "Sample(previous=${this.previous}, current=${this.current}, fraction=${this.fraction})"
      }

      public override fun hashCode(): Int {
         return ((if (this.previous == null) 0 else this.previous.hashCode()) * 31 + (if (this.current == null) 0 else this.current.hashCode())) * 31
            + java.lang.Double.hashCode(this.fraction)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftSensorFeedState.Sample) {
            return false
         } else {
            val var2: AircraftSensorFeedState.Sample = other as AircraftSensorFeedState.Sample
            if (!(this.previous == (other as AircraftSensorFeedState.Sample).previous)) {
               return false
            } else if (!(this.current == var2.current)) {
               return false
            } else {
               return java.lang.Double.compare(this.fraction, var2.fraction) == 0
            }
         }
      }
   }
}
