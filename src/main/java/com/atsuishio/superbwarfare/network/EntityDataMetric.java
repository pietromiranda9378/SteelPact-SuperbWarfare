package com.atsuishio.superbwarfare.network;

import java.util.concurrent.atomic.LongAdder;
import org.jetbrains.annotations.NotNull;

final class EntityDataMetric {
   @NotNull
   private final LongAdder dirtyWrites = new LongAdder();
   @NotNull
   private final LongAdder payloadBytes = new LongAdder();
   @NotNull
   private final LongAdder unchangedSuppressions = new LongAdder();

   public EntityDataMetric() {
   }

   @NotNull
   public final LongAdder getDirtyWrites() {
      return this.dirtyWrites;
   }

   @NotNull
   public final LongAdder getPayloadBytes() {
      return this.payloadBytes;
   }

   @NotNull
   public final LongAdder getUnchangedSuppressions() {
      return this.unchangedSuppressions;
   }
}
