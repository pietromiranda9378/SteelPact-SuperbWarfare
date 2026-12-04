package com.atsuishio.superbwarfare.client.aircraft

internal class AircraftPodViewState {
   private final var owner: Any?

   public final var requested: Boolean
      private set

   public fun sync(current: Any?) {
      if (this.owner != current) {
         this.owner = current
         this.requested = false
      }
   }

   public fun enter() {
      this.requested = this.owner != null
   }

   public fun exit() {
      this.requested = false
   }
}
