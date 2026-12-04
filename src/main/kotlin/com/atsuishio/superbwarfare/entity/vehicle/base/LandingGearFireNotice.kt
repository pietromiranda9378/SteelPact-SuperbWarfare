package com.atsuishio.superbwarfare.entity.vehicle.base

import java.util.UUID

internal class LandingGearFireNotice {
   private final var controller: UUID?
   private final var lastTick: Long?

   public fun shouldNotify(player: UUID, tick: Long): Boolean {
      val last: java.lang.Long = this.lastTick
      if (this.controller == player && last != null && tick >= last && tick - last < 40L) {
         return false
      } else {
         this.controller = player
         this.lastTick = tick
         return true
      }
   }
}
