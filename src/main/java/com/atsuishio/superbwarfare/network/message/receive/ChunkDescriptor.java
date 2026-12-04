package com.atsuishio.superbwarfare.network.message.receive;

import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

final class ChunkDescriptor {
   @NotNull
   private final String directory;
   private final long syncId;
   private final int index;
   private final int total;

   public ChunkDescriptor(@NotNull String directory, long syncId, int index, int total) {
      Intrinsics.checkNotNullParameter(directory, "directory");
      super();
      this.directory = directory;
      this.syncId = syncId;
      this.index = index;
      this.total = total;
   }

   @NotNull
   public final String getDirectory() {
      return this.directory;
   }

   public final long getSyncId() {
      return this.syncId;
   }

   public final int getIndex() {
      return this.index;
   }

   public final int getTotal() {
      return this.total;
   }

   @NotNull
   public final String component1() {
      return this.directory;
   }

   public final long component2() {
      return this.syncId;
   }

   public final int component3() {
      return this.index;
   }

   public final int component4() {
      return this.total;
   }

   @NotNull
   public final ChunkDescriptor copy(@NotNull String directory, long syncId, int index, int total) {
      Intrinsics.checkNotNullParameter(directory, "directory");
      return new ChunkDescriptor(directory, syncId, index, total);
   }

   // $VF: synthetic method
   public static ChunkDescriptor copy$default(ChunkDescriptor var0, String var1, long var2, int var4, int var5, int var6, Object var7) {
      if ((var6 & 1) != 0) {
         var1 = var0.directory;
      }

      if ((var6 & 2) != 0) {
         var2 = var0.syncId;
      }

      if ((var6 & 4) != 0) {
         var4 = var0.index;
      }

      if ((var6 & 8) != 0) {
         var5 = var0.total;
      }

      return var0.copy(var1, var2, var4, var5);
   }

   @NotNull
   @Override
   public String toString() {
      return "ChunkDescriptor(directory=" + this.directory + ", syncId=" + this.syncId + ", index=" + this.index + ", total=" + this.total + ")";
   }

   @Override
   public int hashCode() {
      int result = this.directory.hashCode();
      result = result * 31 + Long.hashCode(this.syncId);
      result = result * 31 + Integer.hashCode(this.index);
      return result * 31 + Integer.hashCode(this.total);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ChunkDescriptor var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.directory, var2.directory)) {
         return false;
      } else if (this.syncId != var2.syncId) {
         return false;
      } else {
         return this.index != var2.index ? false : this.total == var2.total;
      }
   }
}
