package com.atsuishio.superbwarfare.api.projectile;

import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.Nullable;

public final class FarProjectileTickGate {
   private final long bornTick;
   private final int bornAge;
   @Nullable
   private FarProjectileLifetime.Accepted lifetime;
   private long observed;
   private long lifetimeValidAt;

   public FarProjectileTickGate(long bornTick, int bornAge) {
      this.bornTick = bornTick;
      this.bornAge = bornAge;
      this.observed = Long.MIN_VALUE;
      this.lifetimeValidAt = Long.MIN_VALUE;
   }

   // $VF: synthetic method
   public FarProjectileTickGate(long var1, int var3, int var4, DefaultConstructorMarker var5) {
      if ((var4 & 1) != 0) {
         var1 = 0L;
      }

      if ((var4 & 2) != 0) {
         var3 = 0;
      }

      this(var1, var3);
   }

   @Nullable
   public final FarProjectileLifetime.Accepted getLifetime() {
      return this.lifetime;
   }

   public final void setLifetime(@Nullable FarProjectileLifetime.Accepted var1) {
      this.lifetime = <set-?>;
   }

   public final long getLifetimeValidAt() {
      return this.lifetimeValidAt;
   }

   public final void setLifetimeValidAt(long var1) {
      this.lifetimeValidAt = <set-?>;
   }

   public final boolean awaitingFirstTick(long tick) {
      return this.observed == Long.MIN_VALUE && tick == this.bornTick;
   }

   public final long flightDebtTicks(long tick, int age) {
      return tick < this.bornTick ? 0L : RangesKt.coerceAtLeast(tick - this.bornTick - ((long)age - this.bornAge), 0L);
   }

   public final boolean advancedAt(long tick) {
      return this.observed == tick;
   }

   public final boolean ordinary(long tick) {
      return this.claim(tick);
   }

   public final boolean claim(long tick) {
      if (this.observed == tick) {
         return false;
      } else {
         this.observed = tick;
         return true;
      }
   }

   public FarProjectileTickGate() {
      this(0L, 0, 3, null);
   }
}
