package com.atsuishio.superbwarfare.client.renderer.vehicle;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TrackPathKeyframe {
   private final float phase;
   private final float value;

   public TrackPathKeyframe(float phase, float value) {
      this.phase = phase;
      this.value = value;
   }

   public final float getPhase() {
      return this.phase;
   }

   public final float getValue() {
      return this.value;
   }

   public final float component1() {
      return this.phase;
   }

   public final float component2() {
      return this.value;
   }

   @NotNull
   public final TrackPathKeyframe copy(float phase, float value) {
      return new TrackPathKeyframe(phase, value);
   }

   // $VF: synthetic method
   public static TrackPathKeyframe copy$default(TrackPathKeyframe var0, float var1, float var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.phase;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.value;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "TrackPathKeyframe(phase=" + this.phase + ", value=" + this.value + ")";
   }

   @Override
   public int hashCode() {
      int result = Float.hashCode(this.phase);
      return result * 31 + Float.hashCode(this.value);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TrackPathKeyframe var2)) {
         return false;
      } else {
         return Float.compare(this.phase, var2.phase) != 0 ? false : Float.compare(this.value, var2.value) == 0;
      }
   }
}
