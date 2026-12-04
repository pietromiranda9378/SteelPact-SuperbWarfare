package com.atsuishio.superbwarfare.client.aircraft

internal class AircraftLandingGearWarningPolicy {
   private final var owner: Any?
   private final var warned: Boolean

   public fun reset() {
      this.owner = null
      this.warned = false
   }

   public fun update(vehicle: Any?, gearRetracted: Boolean, speedKmh: Double): Boolean {
      if (this.owner != vehicle) {
         this.owner = vehicle
         this.warned = false
      }

      if (vehicle != null && !gearRetracted) {
         if (java.lang.Double.isInfinite(speedKmh) || java.lang.Double.isNaN(speedKmh)) {
            return false
         } else {
            if (speedKmh < 80.0) {
               this.warned = false
            }

            if (!this.warned && !(speedKmh < 100.0)) {
               this.warned = true
               return true
            } else {
               return false
            }
         }
      } else {
         this.warned = false
         return false
      }
   }
}
