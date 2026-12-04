package com.atsuishio.superbwarfare.network.message.receive;

import java.util.HashMap;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

final class PendingChunkSync {
   private final long syncId;
   private final int total;
   private int nextIndex;
   @NotNull
   private final HashMap<String, Object> merged;

   public PendingChunkSync(long syncId, int total, int nextIndex, @NotNull HashMap<String, Object> merged) {
      super();
      Intrinsics.checkNotNullParameter(merged, "merged");
      this.syncId = syncId;
      this.total = total;
      this.nextIndex = nextIndex;
      this.merged = merged;
   }

   public final long getSyncId() {
      return this.syncId;
   }

   public final int getTotal() {
      return this.total;
   }

   public final int getNextIndex() {
      return this.nextIndex;
   }

   public final void setNextIndex(int var1) {
      this.nextIndex = var1;
   }

   @NotNull
   public final HashMap<String, Object> getMerged() {
      return this.merged;
   }
}
