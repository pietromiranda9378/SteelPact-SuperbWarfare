package com.atsuishio.superbwarfare.entity.vehicle.base

internal class AircraftGearImpactGate(minimumImpactSpeedBlocksPerTick: Double = 0.01) {
   private final val minimumImpactSpeedBlocksPerTick: Double
   private final var previousTick: Long?
   private final var lastImpactTick: Long?
   private final var clearTicks: Int
   private final var armed: Boolean

   init {
      this.minimumImpactSpeedBlocksPerTick = minimumImpactSpeedBlocksPerTick
   }

   public fun sample(tick: Long, complete: Boolean, gearGroundContact: Boolean, speedBlocksPerTick: Double): Double {
      val previous: java.lang.Long = this.previousTick
      if (this.previousTick != null && tick <= this.previousTick) {
         return 0.0
      } else {
         this.previousTick = tick
         if (previous != null && tick != previous + 1L) {
            this.armed = false
            this.clearTicks = 0
         }

         if (!complete || java.lang.Double.isInfinite(speedBlocksPerTick) || java.lang.Double.isNaN(speedBlocksPerTick) || speedBlocksPerTick < 0.0) {
            this.armed = false
            this.clearTicks = 0
            return 0.0
         } else if (!gearGroundContact) {
            this.clearTicks = RangesKt.coerceAtMost(this.clearTicks + 1, 2)
            if (this.clearTicks == 2) {
               this.armed = true
            }

            return 0.0
         } else {
            this.clearTicks = 0
            val emit: Boolean = this.armed
               && speedBlocksPerTick >= this.minimumImpactSpeedBlocksPerTick
               && (this.lastImpactTick == null || tick - this.lastImpactTick >= 8L)
            this.armed = false
            if (!emit) {
               return 0.0
            } else {
               this.lastImpactTick = tick
               return speedBlocksPerTick
            }
         }
      }
   }

   fun AircraftGearImpactGate() {
      this(0.0, 1, null)
   }
}
