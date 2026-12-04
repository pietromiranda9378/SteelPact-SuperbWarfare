package com.atsuishio.superbwarfare.api.projectile;

import kotlin.jvm.internal.DefaultConstructorMarker;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ServerTimeFilter {
   @NotNull
   public static final ServerTimeFilter.Companion Companion = new ServerTimeFilter.Companion(null);
   @NotNull
   private final long[] games = new long[256];
   @NotNull
   private final long[] arrivals = new long[256];
   private long count;
   private long lastTickNs = Long.MIN_VALUE;
   private double rate = 1.0;
   private boolean rateMeasured;
   private double serverTime = Double.NaN;
   public static final double TICK_NS = 5.0E7;
   public static final long WINDOW_NS = 3000000000L;
   public static final int MIN_POINTS = 20;
   public static final int MIN_FIT_POINTS = 8;
   public static final long MIN_SPAN_NS = 500000000L;
   public static final double NOMINAL_RATE = 1.0;
   public static final long ENVELOPE_NS = 1000000000L;
   public static final double CAP = 1.0;
   public static final double ALPHA = 0.25;
   public static final double JUMP = 2.0;
   public static final int RING = 256;

   public final double getRate() {
      return this.rate;
   }

   public final boolean getRateMeasured() {
      return this.rateMeasured;
   }

   public final double getServerTime() {
      return this.serverTime;
   }

   public final long getNewest() {
      return this.count == 0L ? Long.MIN_VALUE : this.games[this.slot(this.count - 1L)];
   }

   public final void accept(long gameTime, long nowNs) {
      if (this.count > 0L) {
         if (gameTime == this.getNewest()) {
            return;
         }

         if (gameTime < this.getNewest()) {
            this.reset();
         }
      }

      long safeNowNs = this.count > 0L ? Math.max(nowNs, this.arrivals[this.slot(this.count - 1L)]) : nowNs;
      int s = this.slot(this.count);
      this.games[s] = gameTime;
      this.arrivals[s] = safeNowNs;
      int var8 = (int)(this.count++);
      this.fitRate();
   }

   private final void fitRate() {
      long newestNs = this.arrivals[this.slot(this.count - 1L)];
      long newestGame = this.games[this.slot(this.count - 1L)];
      int kept = (int)Math.min(this.count, 256L);

      int n;
      for (n = 0; n < kept; n++) {
         long t = this.arrivals[this.slot(this.count - 1L - n)];
         if (newestNs - t > 3000000000L && n >= 20) {
            break;
         }
      }

      if (n >= 8 && newestNs - this.arrivals[this.slot(this.count - n)] >= 500000000L) {
         double sumT = 0.0;
         double sumG = 0.0;
         int k = 0;

         for (int var12 = n; k < var12; k++) {
            long i = this.count - 1L - k;
            sumT += (this.arrivals[this.slot(i)] - newestNs) / 5.0E7;
            sumG += this.games[this.slot(i)] - newestGame;
         }

         double meanT = sumT / n;
         double meanG = sumG / n;
         double sxy = 0.0;
         double sxx = 0.0;
         int kx = 0;

         for (int var20 = n; kx < var20; kx++) {
            long i = this.count - 1L - kx;
            double dt = (this.arrivals[this.slot(i)] - newestNs) / 5.0E7 - meanT;
            sxy += dt * (this.games[this.slot(i)] - newestGame - meanG);
            sxx += dt * dt;
         }

         double slope = sxy / sxx;
         if (Double.isInfinite(slope) || Double.isNaN(slope) || !(slope > 0.0)) {
            int $i$a$_check_ServerTimeFilter$fitRate$1 = 0;
            String var29 = "Server clock rate fit gave " + slope + " over " + n + " clocks";
            throw new IllegalStateException(var29.toString());
         } else {
            this.rate = slope;
            this.rateMeasured = true;
         }
      }
   }

   @Nullable
   public final Double tick(long nowNs) {
      if (this.count == 0L) {
         return null;
      } else {
         long newestGame = this.getNewest();
         int kept = (int)Math.min(this.count, 256L);
         double envelope = Double.NEGATIVE_INFINITY;

         for (int k = 0; k < kept; k++) {
            long i = this.count - 1L - k;
            long arrivedNs = this.arrivals[this.slot(i)];
            if (k > 0 && nowNs - arrivedNs > 1000000000L) {
               break;
            }

            envelope = Math.max(envelope, this.games[this.slot(i)] + this.rate * (nowNs - arrivedNs) / 5.0E7);
         }

         double cap = newestGame + 1.0;
         envelope = Math.min(envelope, cap);
         double previous = this.serverTime;
         double var10001;
         if (!Double.isNaN(previous) && this.lastTickNs != Long.MIN_VALUE) {
            double predicted = previous + this.rate * (nowNs - this.lastTickNs) / 5.0E7;
            var10001 = envelope - predicted > 2.0 ? envelope : Math.min(predicted + 0.25 * (envelope - predicted), cap);
         } else {
            var10001 = envelope;
         }

         this.serverTime = var10001;
         this.lastTickNs = nowNs;
         return this.serverTime;
      }
   }

   public final void reset() {
      this.count = 0L;
      this.lastTickNs = Long.MIN_VALUE;
      this.rate = 1.0;
      this.rateMeasured = false;
      this.serverTime = Double.NaN;
   }

   private final int slot(long index) {
      return (int)(index % 256);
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
