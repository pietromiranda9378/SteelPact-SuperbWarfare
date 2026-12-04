package com.atsuishio.superbwarfare.client.aircraft;

import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftLockConfirmation {
   @NotNull
   private String lastIdentity = "";
   private long lastPlayed = Long.MIN_VALUE;
   @Nullable
   private Long missingSince;

   public final boolean update(@Nullable AircraftSeekView seek, long tick) {
      if ((seek != null ? seek.getActiveAam() : false) && seek.getReady() && (seek.getTarget() != null || seek.getPosition() != null)) {
         String var10000 = seek.getWeaponId();
         Object var10001 = seek.getTarget();
         if (var10001 == null) {
            var10001 = seek.getPosition();
         }

         String identity = var10000 + ":" + var10001;
         boolean var10;
         if (this.missingSince != null) {
            long it = this.missingSince.longValue();
            int $i$a$-let-AircraftLockConfirmation$update$rearmed$1 = 0;
            var10 = tick - it >= 10L;
         } else {
            var10 = false;
         }

         boolean rearmed = var10;
         this.missingSince = null;
         boolean cooled = this.lastPlayed == Long.MIN_VALUE || tick - this.lastPlayed >= 20L;
         if (cooled && (!Intrinsics.areEqual(identity, this.lastIdentity) || rearmed)) {
            this.lastIdentity = identity;
            this.lastPlayed = tick;
            return true;
         } else {
            return false;
         }
      } else {
         if (this.missingSince == null) {
            this.missingSince = tick;
         }

         return false;
      }
   }

   public final void reset() {
      this.lastIdentity = "";
      this.lastPlayed = Long.MIN_VALUE;
      this.missingSince = null;
   }
}
