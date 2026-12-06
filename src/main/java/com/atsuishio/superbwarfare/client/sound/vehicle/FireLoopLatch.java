package com.atsuishio.superbwarfare.client.sound.vehicle;


public final class FireLoopLatch {
   private final int holdTicks;
   private int last;
   private int quiet;
   private boolean firing;

   public FireLoopLatch(int holdTicks) {
      this.holdTicks = holdTicks;
   }

   public final boolean getFiring() {
      return this.firing;
   }

   public final boolean tick(int timer) {
      boolean shot = timer > 0 && timer >= this.last;
      this.last = timer;
      if (shot) {
         this.quiet = 0;
         this.firing = true;
      } else if (this.firing) {
         this.quiet++;
         if (this.quiet > this.holdTicks) {
            this.firing = false;
         }
      }

      return this.firing;
   }
}
