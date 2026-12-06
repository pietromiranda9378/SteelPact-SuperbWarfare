package com.atsuishio.superbwarfare.api.projectile;

import kotlin.jvm.internal.DefaultConstructorMarker;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class StallHold {
   @NotNull
   public static final StallHold.Companion Companion = new StallHold.Companion(null);
   private int anchorStep = Integer.MIN_VALUE;
   private long anchorIndex = -1L;
   private long anchorClock = Long.MIN_VALUE;
   private long anchoredAtNs = Long.MIN_VALUE;
   public static final int BOUND = 8;
   public static final long STALE_CLOCK_NS = 150000000L;

   public final void anchor(int step, long nowNs) {
      this.anchorStep = step;
      this.anchorIndex = ClientServerClock.getReceived();
      this.anchorClock = Long.MIN_VALUE;
      this.anchoredAtNs = nowNs;
   }

   public final void anchorAt(int step, long clock, long nowNs) {
      if (clock < 0L) {
         int $i$a$_require_StallHold$anchorAt$1 = 0;
         String var7 = "Negative anchor clock " + clock;
         throw new IllegalArgumentException(var7.toString());
      } else {
         this.anchorStep = step;
         this.anchorIndex = -1L;
         this.anchorClock = clock;
         this.anchoredAtNs = nowNs;
      }
   }

   private final Long boundClock(long nowNs) {
      if (this.anchorStep == Integer.MIN_VALUE) {
         return null;
      } else {
         if (this.anchorClock == Long.MIN_VALUE) {
            Long bound = ClientServerClock.clockAt(this.anchorIndex);
            if (bound == null) {
               MissingClockReport.INSTANCE.check$superbwarfare(this.anchoredAtNs, nowNs);
               return null;
            }

            this.anchorClock = bound;
         }

         return this.anchorClock;
      }
   }

   @Nullable
   public final Integer serverStep(long nowNs) {
      if (this.anchorStep == Integer.MIN_VALUE) {
         return null;
      } else {
         Long var10000 = this.boundClock(nowNs);
         if (var10000 != null) {
            long clock = var10000;
            long latest = ClientServerClock.getLatest();
            if (latest == Long.MIN_VALUE) {
               MissingClockReport.INSTANCE.check$superbwarfare(this.anchoredAtNs, nowNs);
               return this.anchorStep;
            } else {
               return latest < clock ? this.anchorStep : this.anchorStep + (int)(latest - clock);
            }
         } else {
            return this.anchorStep;
         }
      }
   }

   @Nullable
   public final Double serverStepAt(double serverTime, long nowNs) {
      if (Double.isInfinite(serverTime) || Double.isNaN(serverTime)) {
         int $i$a$_require_StallHold$serverStepAt$1 = 0;
         String var7 = "Smoothed server time " + serverTime;
         throw new IllegalArgumentException(var7.toString());
      } else if (this.anchorStep == Integer.MIN_VALUE) {
         return null;
      } else {
         Long var10000 = this.boundClock(nowNs);
         if (var10000 != null) {
            long clock = var10000;
            return this.anchorStep + Math.max(0.0, serverTime - clock);
         } else {
            return (double)this.anchorStep;
         }
      }
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
