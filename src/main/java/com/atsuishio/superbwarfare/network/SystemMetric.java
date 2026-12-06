package com.atsuishio.superbwarfare.network;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;
import org.jetbrains.annotations.NotNull;

final class SystemMetric {
   @NotNull
   private final LongAdder invocations = new LongAdder();
   @NotNull
   private final LongAdder items = new LongAdder();
   @NotNull
   private final LongAdder recipients = new LongAdder();
   @NotNull
   private final LongAdder serializedTags = new LongAdder();
   @NotNull
   private final LongAdder losChecks = new LongAdder();
   @NotNull
   private final LongAdder workNanos = new LongAdder();
   @NotNull
   private final AtomicLong highWater = new AtomicLong();

   public SystemMetric() {
   }

   @NotNull
   public final LongAdder getInvocations() {
      return this.invocations;
   }

   @NotNull
   public final LongAdder getItems() {
      return this.items;
   }

   @NotNull
   public final LongAdder getRecipients() {
      return this.recipients;
   }

   @NotNull
   public final LongAdder getSerializedTags() {
      return this.serializedTags;
   }

   @NotNull
   public final LongAdder getLosChecks() {
      return this.losChecks;
   }

   @NotNull
   public final LongAdder getWorkNanos() {
      return this.workNanos;
   }

   @NotNull
   public final AtomicLong getHighWater() {
      return this.highWater;
   }
}
