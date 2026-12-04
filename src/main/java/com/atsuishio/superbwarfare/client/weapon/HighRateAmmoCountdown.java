package com.atsuishio.superbwarfare.client.weapon;

import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class HighRateAmmoCountdown {
   @NotNull
   public static final HighRateAmmoCountdown.Companion Companion = new HighRateAmmoCountdown.Companion(null);
   @Nullable
   private Object source;
   private int mode = -1;
   private int ammoType = -1;
   private int balance = -1;
   private int displayed = -1;
   private long previousFrame = Long.MIN_VALUE;
   private long interval;
   private long nextDigit;

   public final int readFeed(@NotNull Object id, int fireMode, int selectedAmmo, int raw, long now, boolean reset, @NotNull Function0<Long> rateOnDebit) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(rateOnDebit, "rateOnDebit");
      boolean changed = !Intrinsics.areEqual(this.source, id) || this.mode != fireMode || this.ammoType != selectedAmmo;
      this.source = id;
      this.mode = fireMode;
      this.ammoType = selectedAmmo;
      return this.read(raw, now, changed || reset, rateOnDebit);
   }

   public final int read(int raw, long now, boolean reset, @NotNull Function0<Long> rateOnDebit) {
      Intrinsics.checkNotNullParameter(rateOnDebit, "rateOnDebit");
      long elapsed = this.previousFrame == Long.MIN_VALUE ? Long.MAX_VALUE : now - this.previousFrame;
      this.previousFrame = now;
      if (!reset
         && raw >= 0
         && raw != Integer.MAX_VALUE
         && this.balance != Integer.MAX_VALUE
         && this.balance >= 0
         && raw <= this.balance
         && (0L <= elapsed ? elapsed < 500000001L : false)) {
         if (raw < this.balance) {
            long rate = ((Number)rateOnDebit.invoke()).longValue();
            if (rate <= 1800L) {
               return this.snap(raw, now);
            }

            this.interval = RangesKt.coerceAtLeast(60000000000L / rate, 1L);
            if (((long)this.displayed - raw) * this.interval > 1000000000L) {
               return this.snap(raw, now);
            }

            if (this.displayed == this.balance && this.nextDigit < now - elapsed) {
               this.nextDigit = now;
            }

            this.balance = raw;
         }

         if (this.displayed > raw && now >= this.nextDigit && elapsed > 0L) {
            long due = 1L + (now - this.nextDigit) / this.interval;
            long frameCapacity = Math.max(1L, (elapsed + this.interval - 1L) / this.interval);
            long steps = Math.min(due, Math.min(frameCapacity, (long)(this.displayed - raw)));
            this.displayed -= (int)steps;
            this.nextDigit = this.nextDigit + steps * this.interval;
         }

         return this.displayed;
      } else {
         return this.snap(raw, now);
      }
   }

   private final int snap(int raw, long now) {
      this.balance = raw;
      this.displayed = raw;
      this.nextDigit = now;
      return raw;
   }

      public static final class Companion {
      private Companion() {
      }

      public final long debitRate(long logicalRpm, int unitsPerShot) {
         return logicalRpm > 1800L ? this.unitsPerMinute(logicalRpm, unitsPerShot) : 0L;
      }

      public final long unitsPerMinute(long logicalRpm, int unitsPerShot) {
         return RangesKt.coerceAtMost(RangesKt.coerceAtLeast(logicalRpm, 0L) * RangesKt.coerceAtLeast(unitsPerShot, 0), 60000000000L);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
