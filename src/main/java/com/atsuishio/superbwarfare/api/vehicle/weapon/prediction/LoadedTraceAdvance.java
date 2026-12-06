package com.atsuishio.superbwarfare.api.vehicle.weapon.prediction;

import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class LoadedTraceAdvance {
   @Nullable
   private final LoadedTraceCursor cursor;
   @Nullable
   private final LoadedBlockTrace result;
   private final int visited;

   public LoadedTraceAdvance(@Nullable LoadedTraceCursor cursor, @Nullable LoadedBlockTrace result, int visited) {
      this.cursor = cursor;
      this.result = result;
      this.visited = visited;
   }

   @Nullable
   public final LoadedTraceCursor getCursor() {
      return this.cursor;
   }

   @Nullable
   public final LoadedBlockTrace getResult() {
      return this.result;
   }

   public final int getVisited() {
      return this.visited;
   }

   @Nullable
   public final LoadedTraceCursor component1() {
      return this.cursor;
   }

   @Nullable
   public final LoadedBlockTrace component2() {
      return this.result;
   }

   public final int component3() {
      return this.visited;
   }

   @NotNull
   public final LoadedTraceAdvance copy(@Nullable LoadedTraceCursor cursor, @Nullable LoadedBlockTrace result, int visited) {
      return new LoadedTraceAdvance(cursor, result, visited);
   }

   // $VF: synthetic method
   public static LoadedTraceAdvance copy$default(LoadedTraceAdvance var0, LoadedTraceCursor var1, LoadedBlockTrace var2, int var3, int var4, Object var5) {
      if ((var4 & 1) != 0) {
         var1 = var0.cursor;
      }

      if ((var4 & 2) != 0) {
         var2 = var0.result;
      }

      if ((var4 & 4) != 0) {
         var3 = var0.visited;
      }

      return var0.copy(var1, var2, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "LoadedTraceAdvance(cursor=" + this.cursor + ", result=" + this.result + ", visited=" + this.visited + ")";
   }

   @Override
   public int hashCode() {
      int result = this.cursor == null ? 0 : this.cursor.hashCode();
      result = result * 31 + (this.result == null ? 0 : this.result.hashCode());
      return result * 31 + Integer.hashCode(this.visited);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof LoadedTraceAdvance var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.cursor, var2.cursor)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.result, var2.result) ? false : this.visited == var2.visited;
      }
   }
}
