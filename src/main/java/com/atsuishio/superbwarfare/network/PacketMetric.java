package com.atsuishio.superbwarfare.network;

import java.util.concurrent.atomic.LongAdder;
import org.jetbrains.annotations.NotNull;

final class PacketMetric {
   @NotNull
   private final LongAdder encodedPackets = new LongAdder();
   @NotNull
   private final LongAdder decodedPackets = new LongAdder();
   @NotNull
   private final LongAdder encodedBytes = new LongAdder();
   @NotNull
   private final LongAdder decodedBytes = new LongAdder();
   @NotNull
   private final LongAdder encodeNanos = new LongAdder();
   @NotNull
   private final LongAdder decodeNanos = new LongAdder();
   @NotNull
   private final LongAdder handlerNanos = new LongAdder();
   @NotNull
   private final LongAdder queueDelayNanos = new LongAdder();
   @NotNull
   private final LongAdder rejects = new LongAdder();

   public PacketMetric() {
   }

   @NotNull
   public final LongAdder getEncodedPackets() {
      return this.encodedPackets;
   }

   @NotNull
   public final LongAdder getDecodedPackets() {
      return this.decodedPackets;
   }

   @NotNull
   public final LongAdder getEncodedBytes() {
      return this.encodedBytes;
   }

   @NotNull
   public final LongAdder getDecodedBytes() {
      return this.decodedBytes;
   }

   @NotNull
   public final LongAdder getEncodeNanos() {
      return this.encodeNanos;
   }

   @NotNull
   public final LongAdder getDecodeNanos() {
      return this.decodeNanos;
   }

   @NotNull
   public final LongAdder getHandlerNanos() {
      return this.handlerNanos;
   }

   @NotNull
   public final LongAdder getQueueDelayNanos() {
      return this.queueDelayNanos;
   }

   @NotNull
   public final LongAdder getRejects() {
      return this.rejects;
   }
}
