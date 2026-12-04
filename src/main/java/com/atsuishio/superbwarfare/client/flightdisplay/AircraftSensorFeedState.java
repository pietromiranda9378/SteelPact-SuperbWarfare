package com.atsuishio.superbwarfare.client.flightdisplay;

import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftSensorFeedState<T> {
   private long sequence = -1L;
   private long tick = -1L;
   private long previousTick = -1L;
   @Nullable
   private T previous;
   @Nullable
   private T current;
   private long receivedAt;

   public final void reset() {
      this.sequence = -1L;
      this.tick = -1L;
      this.previousTick = -1L;
      this.previous = null;
      this.current = null;
      this.receivedAt = 0L;
   }

   public final boolean accept(long sequence, long tick, @Nullable T value, long now) {
      if (sequence >= 0L && tick >= 0L && sequence >= this.sequence && (sequence != this.sequence || tick > this.tick)) {
         Object var10001;
         if (sequence == this.sequence) {
            var10001 = this.current;
            if (this.current == null) {
               var10001 = value;
            }
         } else {
            var10001 = value;
         }

         this.previous = (T)var10001;
         this.previousTick = sequence == this.sequence && this.current != null ? this.tick : tick;
         this.sequence = sequence;
         this.tick = tick;
         this.current = (T)value;
         this.receivedAt = now;
         if (value == null) {
            this.previous = null;
         }

         return true;
      } else {
         return false;
      }
   }

   @Nullable
   public final AircraftSensorFeedState.Sample<T> sample(long now) {
      if (this.current == null) {
         return null;
      } else {
         Object value = this.current;
         long elapsed = now - this.receivedAt;
         if (elapsed >= 0L && elapsed < 1000000000L) {
            double interval = RangesKt.coerceIn(this.tick - this.previousTick, 1L, 10L) * 5.0E7;
            AircraftSensorFeedState.Sample var10000 = new AircraftSensorFeedState.Sample;
            Object var10002 = this.previous;
            if (this.previous == null) {
               var10002 = value;
            }

            var10000./* $VF: Unable to resugar constructor */<init>(var10002, value, RangesKt.coerceIn(elapsed / interval, 0.0, 1.0));
            return var10000;
         } else {
            return null;
         }
      }
   }

      public static final class Sample<T> {
      private final T previous;
      private final T current;
      private final double fraction;

      public Sample(T previous, T current, double fraction) {
         this.previous = (T)previous;
         this.current = (T)current;
         this.fraction = fraction;
      }

      public final T getPrevious() {
         return this.previous;
      }

      public final T getCurrent() {
         return this.current;
      }

      public final double getFraction() {
         return this.fraction;
      }

      public final T component1() {
         return this.previous;
      }

      public final T component2() {
         return this.current;
      }

      public final double component3() {
         return this.fraction;
      }

      @NotNull
      public final AircraftSensorFeedState.Sample<T> copy(T previous, T current, double fraction) {
         return new AircraftSensorFeedState.Sample<>((T)previous, (T)current, fraction);
      }

      // $VF: synthetic method
      public static AircraftSensorFeedState.Sample copy$default(
         AircraftSensorFeedState.Sample var0, Object var1, Object var2, double var3, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.previous;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.current;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.fraction;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Sample(previous=" + this.previous + ", current=" + this.current + ", fraction=" + this.fraction + ")";
      }

      @Override
      public int hashCode() {
         int result = this.previous == null ? 0 : this.previous.hashCode();
         result = result * 31 + (this.current == null ? 0 : this.current.hashCode());
         return result * 31 + Double.hashCode(this.fraction);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftSensorFeedState.Sample var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.previous, var2.previous)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.current, var2.current) ? false : Double.compare(this.fraction, var2.fraction) == 0;
         }
      }
   }
}
