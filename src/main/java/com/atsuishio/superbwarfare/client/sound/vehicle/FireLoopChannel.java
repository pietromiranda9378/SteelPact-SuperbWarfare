package com.atsuishio.superbwarfare.client.sound.vehicle;

import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FireLoopChannel<L> {
   private final int seat;
   private final L loop;

   public FireLoopChannel(int seat, L loop) {
      this.seat = seat;
      this.loop = (L)loop;
   }

   public final int getSeat() {
      return this.seat;
   }

   public final L getLoop() {
      return this.loop;
   }

   public final int component1() {
      return this.seat;
   }

   public final L component2() {
      return this.loop;
   }

   @NotNull
   public final FireLoopChannel<L> copy(int seat, L loop) {
      return new FireLoopChannel<>(seat, (L)loop);
   }

   // $VF: synthetic method
   public static FireLoopChannel copy$default(FireLoopChannel var0, int var1, Object var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.seat;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.loop;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "FireLoopChannel(seat=" + this.seat + ", loop=" + this.loop + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.seat);
      return result * 31 + (this.loop == null ? 0 : this.loop.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FireLoopChannel var2)) {
         return false;
      } else {
         return this.seat != var2.seat ? false : Intrinsics.areEqual(this.loop, var2.loop);
      }
   }
}
