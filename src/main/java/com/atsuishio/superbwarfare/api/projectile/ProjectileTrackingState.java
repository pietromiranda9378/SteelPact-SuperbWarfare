package com.atsuishio.superbwarfare.api.projectile;

public interface ProjectileTrackingState {
   boolean sbw$sentAt(long var1);

   void sbw$markSent(long var1);

   boolean sbw$isFlightPaused();

   void sbw$setFlightPaused(boolean var1);

   long sbw$originalShooter();

   void sbw$rememberOriginalShooter(int var1);
}
