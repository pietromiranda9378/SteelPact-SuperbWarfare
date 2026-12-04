package com.atsuishio.superbwarfare.network;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;
import org.jetbrains.annotations.NotNull;

final class TelemetryState {
   @NotNull
   private final ConcurrentHashMap<Integer, PacketMetric> packets = new ConcurrentHashMap<>();
   @NotNull
   private final ConcurrentHashMap<String, EntityDataMetric> entityData = new ConcurrentHashMap<>();
   @NotNull
   private final ConcurrentHashMap<String, SystemMetric> systems = new ConcurrentHashMap<>();
   @NotNull
   private final ConcurrentHashMap<PacketRejectReason, LongAdder> rejectReasons = new ConcurrentHashMap<>();
   @NotNull
   private final AtomicInteger queueHighWater = new AtomicInteger();
   @NotNull
   private final ConcurrentLinkedQueue<ChassisTraceSample> chassisTrace = new ConcurrentLinkedQueue<>();
   @NotNull
   private final AtomicInteger chassisTraceCount = new AtomicInteger();
   @NotNull
   private final LongAdder chassisTraceDrops = new LongAdder();
   @NotNull
   private final ConcurrentLinkedQueue<AimPresentationTraceSample> aimPresentationTrace = new ConcurrentLinkedQueue<>();
   @NotNull
   private final AtomicInteger aimPresentationTraceCount = new AtomicInteger();
   @NotNull
   private final LongAdder aimPresentationTraceDrops = new LongAdder();
   @NotNull
   private final ConcurrentHashMap<AimTraceDedupKey, Boolean> aimPresentationTraceDedup = new ConcurrentHashMap<>();

   public TelemetryState() {
   }

   @NotNull
   public final ConcurrentHashMap<Integer, PacketMetric> getPackets() {
      return this.packets;
   }

   @NotNull
   public final ConcurrentHashMap<String, EntityDataMetric> getEntityData() {
      return this.entityData;
   }

   @NotNull
   public final ConcurrentHashMap<String, SystemMetric> getSystems() {
      return this.systems;
   }

   @NotNull
   public final ConcurrentHashMap<PacketRejectReason, LongAdder> getRejectReasons() {
      return this.rejectReasons;
   }

   @NotNull
   public final AtomicInteger getQueueHighWater() {
      return this.queueHighWater;
   }

   @NotNull
   public final ConcurrentLinkedQueue<ChassisTraceSample> getChassisTrace() {
      return this.chassisTrace;
   }

   @NotNull
   public final AtomicInteger getChassisTraceCount() {
      return this.chassisTraceCount;
   }

   @NotNull
   public final LongAdder getChassisTraceDrops() {
      return this.chassisTraceDrops;
   }

   @NotNull
   public final ConcurrentLinkedQueue<AimPresentationTraceSample> getAimPresentationTrace() {
      return this.aimPresentationTrace;
   }

   @NotNull
   public final AtomicInteger getAimPresentationTraceCount() {
      return this.aimPresentationTraceCount;
   }

   @NotNull
   public final LongAdder getAimPresentationTraceDrops() {
      return this.aimPresentationTraceDrops;
   }

   @NotNull
   public final ConcurrentHashMap<AimTraceDedupKey, Boolean> getAimPresentationTraceDedup() {
      return this.aimPresentationTraceDedup;
   }
}
