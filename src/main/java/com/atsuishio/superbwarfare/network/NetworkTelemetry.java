package com.atsuishio.superbwarfare.network;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.LongAdder;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(modid = "superbwarfare")
public final class NetworkTelemetry {
   @NotNull
   public static final NetworkTelemetry INSTANCE = new NetworkTelemetry();
   private static final int MAX_PENDING_HANDLERS = 4096;
   private static final int MAX_CHASSIS_TRACE_SAMPLES = 4096;
   private static final int MAX_AIM_PRESENTATION_TRACE_SAMPLES = 8192;
   @NotNull
   private static final AtomicReference<TelemetryState> state = new AtomicReference<>(new TelemetryState());
   @NotNull
   private static final AtomicInteger pendingHandlers = new AtomicInteger();
   private static long lastFlushNanos;
   @NotNull
   private static final AtomicLong lastDelayWarningNanos = new AtomicLong(Long.MIN_VALUE);
   @NotNull
   private static final Regex SYSTEM_NAME = new Regex("[a-z0-9_.-]{1,64}");
   @NotNull
   private static final Regex TRACE_STAGE = new Regex("[A-Z_]{1,32}");
   @NotNull
   private static final Regex TRACE_REASON = new Regex("[A-Z0-9_]{1,40}");

   private NetworkTelemetry() {
   }

   public final boolean isEnabled() {
      return EliteDiagnostics.isServerEnabled() || EliteDiagnostics.isClientEnabled();
   }

   public final boolean isAimPresentationTraceAuthorized() {
      return true;
   }

   public final boolean isAimPresentationTraceEnabled() {
      return this.isEnabled();
   }

   public final void resetElite() {
      state.set(new TelemetryState());
      lastFlushNanos = 0L;
   }

   public final boolean tryEnqueue(@NotNull RegisteredPacketSchema registered) {
      Intrinsics.checkNotNullParameter(registered, "registered");
      int depth = pendingHandlers.incrementAndGet();
      if (depth > 4096) {
         pendingHandlers.decrementAndGet();
         this.recordReject(registered, PacketRejectReason.QUEUE_LIMIT);
         return false;
      } else {
         if (this.isEnabled()) {
            state.get().getQueueHighWater().updateAndGet(_a0 -> NetworkTelemetry.tryEnqueue$lambda$0(depth, _a0));
         }

         return true;
      }
   }

   public final void recordHandled(@NotNull RegisteredPacketSchema registered, long queuedAtNanos, long startedAtNanos) {
      Intrinsics.checkNotNullParameter(registered, "registered");
      pendingHandlers.updateAndGet(NetworkTelemetry::recordHandled$lambda$1);
      long now = System.nanoTime();
      long queueNanos = RangesKt.coerceAtLeast(startedAtNanos - queuedAtNanos, 0L);
      long handlerNanos = RangesKt.coerceAtLeast(now - startedAtNanos, 0L);
      String owner = registered.getSchema().getHandlerOwner();
      if ((queueNanos >= 250000000L || handlerNanos >= 250000000L)
         && (
            StringsKt.startsWith(owner, "projectile.", false)
               || StringsKt.startsWith(owner, "weapon.", false)
               || Intrinsics.areEqual(owner, "gun.fire")
               || Intrinsics.areEqual(owner, "gun.input")
               || Intrinsics.areEqual(owner, "vehicle.input")
               || Intrinsics.areEqual(owner, "combat.feedback")
         )) {
         long previous = lastDelayWarningNanos.get();
         if ((previous == Long.MIN_VALUE || now - previous >= 5000000000L) && lastDelayWarningNanos.compareAndSet(previous, now)) {
            Mod.LOGGER
               .warn(
                  "[SBW HITDELAY] packet={} direction={} queue_ms={} handler_ms={} pending={}",
                  registered.getType().getSimpleName(),
                  registered.getSchema().getDirection(),
                  queueNanos / 1000000L,
                  handlerNanos / 1000000L,
                  pendingHandlers.get()
               );
         }
      }

      if (this.isEnabled()) {
         this.metric(registered).getQueueDelayNanos().add(queueNanos);
         this.metric(registered).getHandlerNanos().add(handlerNanos);
      }
   }

   public final void recordEncode(@NotNull RegisteredPacketSchema registered, int bytes, long nanos) {
      Intrinsics.checkNotNullParameter(registered, "registered");
      if (this.isEnabled()) {
         PacketMetric var5 = this.metric(registered);
         int $i$a$_apply_NetworkTelemetry$recordEncode$1 = 0;
         var5.getEncodedPackets().increment();
         var5.getEncodedBytes().add(RangesKt.coerceAtLeast(bytes, 0L));
         var5.getEncodeNanos().add(RangesKt.coerceAtLeast(nanos, 0L));
      }
   }

   public final void recordDecode(@NotNull RegisteredPacketSchema registered, int bytes, long nanos) {
      Intrinsics.checkNotNullParameter(registered, "registered");
      if (this.isEnabled()) {
         PacketMetric var5 = this.metric(registered);
         int $i$a$_apply_NetworkTelemetry$recordDecode$1 = 0;
         var5.getDecodedPackets().increment();
         var5.getDecodedBytes().add(RangesKt.coerceAtLeast(bytes, 0L));
         var5.getDecodeNanos().add(RangesKt.coerceAtLeast(nanos, 0L));
      }
   }

   public final void recordReject(@NotNull RegisteredPacketSchema registered, @NotNull PacketRejectReason reason) {
      Intrinsics.checkNotNullParameter(registered, "registered");
      Intrinsics.checkNotNullParameter(reason, "reason");
      if (this.isEnabled()) {
         this.metric(registered).getRejects().increment();
         state.get().getRejectReasons().computeIfAbsent(reason, _a0 -> NetworkTelemetry.recordReject$lambda$4((PacketRejectReason)_a0)).increment();
      }
   }

   public final void recordEntityDataDirty(@NotNull String accessor, int payloadBytes) {
      Intrinsics.checkNotNullParameter(accessor, "accessor");
      if (this.isEnabled()) {
         Object var3 = state.get().getEntityData().computeIfAbsent(accessor, _a0 -> NetworkTelemetry.recordEntityDataDirty$lambda$6((String)_a0));
         EntityDataMetric $this$recordEntityDataDirty_u24lambda_u248 = (EntityDataMetric)var3;
         int $i$a$_apply_NetworkTelemetry$recordEntityDataDirty$2 = 0;
         $this$recordEntityDataDirty_u24lambda_u248.getDirtyWrites().increment();
         $this$recordEntityDataDirty_u24lambda_u248.getPayloadBytes().add(RangesKt.coerceAtLeast(payloadBytes, 0L));
      }
   }

   public final void recordEntityDataSuppressed(@NotNull String accessor) {
      Intrinsics.checkNotNullParameter(accessor, "accessor");
      if (this.isEnabled()) {
         state.get().getEntityData().computeIfAbsent(accessor, _a0 -> NetworkTelemetry.recordEntityDataSuppressed$lambda$9((String)_a0)).getUnchangedSuppressions().increment();
      }
   }

   public final void recordSystemWork(@NotNull String name, int items, int recipients, int serializedTags, int losChecks, long workNanos) {
      Intrinsics.checkNotNullParameter(name, "name");
      if (this.isEnabled()) {
         if (!SYSTEM_NAME.matches(name)) {
            int $i$a$_require_NetworkTelemetry$recordSystemWork$1 = 0;
            String var12 = "Invalid low-cardinality telemetry name: " + name;
            throw new IllegalArgumentException(var12.toString());
         } else {
            Object var8 = state.get().getSystems().computeIfAbsent(name, _a0 -> NetworkTelemetry.recordSystemWork$lambda$12((String)_a0));
            SystemMetric $this$recordSystemWork_u24lambda_u2414 = (SystemMetric)var8;
            int $i$a$_apply_NetworkTelemetry$recordSystemWork$3 = 0;
            $this$recordSystemWork_u24lambda_u2414.getInvocations().increment();
            $this$recordSystemWork_u24lambda_u2414.getItems().add(RangesKt.coerceAtLeast(items, 0L));
            $this$recordSystemWork_u24lambda_u2414.getRecipients().add(RangesKt.coerceAtLeast(recipients, 0L));
            $this$recordSystemWork_u24lambda_u2414.getSerializedTags().add(RangesKt.coerceAtLeast(serializedTags, 0L));
            $this$recordSystemWork_u24lambda_u2414.getLosChecks().add(RangesKt.coerceAtLeast(losChecks, 0L));
            $this$recordSystemWork_u24lambda_u2414.getWorkNanos().add(RangesKt.coerceAtLeast(workNanos, 0L));
         }
      }
   }

   // $VF: synthetic method
   public static void recordSystemWork$default(NetworkTelemetry var0, String var1, int var2, int var3, int var4, int var5, long var6, int var8, Object var9) {
      if ((var8 & 2) != 0) {
         var2 = 0;
      }

      if ((var8 & 4) != 0) {
         var3 = 0;
      }

      if ((var8 & 8) != 0) {
         var4 = 0;
      }

      if ((var8 & 16) != 0) {
         var5 = 0;
      }

      if ((var8 & 32) != 0) {
         var6 = 0L;
      }

      var0.recordSystemWork(var1, var2, var3, var4, var5, var6);
   }

   public final void recordSystemGauge(@NotNull String name, long current) {
      Intrinsics.checkNotNullParameter(name, "name");
      if (this.isEnabled()) {
         if (!SYSTEM_NAME.matches(name)) {
            int $i$a$_require_NetworkTelemetry$recordSystemGauge$1 = 0;
            String var9 = "Invalid low-cardinality telemetry name: " + name;
            throw new IllegalArgumentException(var9.toString());
         } else {
            long nonNegative = RangesKt.coerceAtLeast(current, 0L);
            Object var6 = state.get().getSystems().computeIfAbsent(name, _a0 -> NetworkTelemetry.recordSystemGauge$lambda$16((String)_a0));
            SystemMetric $this$recordSystemGauge_u24lambda_u2419 = (SystemMetric)var6;
            int $i$a$_apply_NetworkTelemetry$recordSystemGauge$3 = 0;
            $this$recordSystemGauge_u24lambda_u2419.getInvocations().increment();
            $this$recordSystemGauge_u24lambda_u2419.getHighWater().updateAndGet(_a0 -> NetworkTelemetry.recordSystemGauge$lambda$19$lambda$18(nonNegative, _a0));
         }
      }
   }

   public final void recordChassisTrace(
      int entityId,
      long serverTick,
      int sequence,
      double requestedMovementY,
      double resolvedMovementY,
      double collisionStepCandidateDeltaY,
      double collisionStepAppliedDeltaY,
      @NotNull Vec3 anchor,
      float chassisYawDegrees,
      double groundBias,
      double collisionStepOffset,
      double collisionStepVelocity,
      double resolvedChassisWorldY
   ) {
      Intrinsics.checkNotNullParameter(anchor, "anchor");
      if (this.isEnabled()) {
         if (!Double.isInfinite(requestedMovementY)
            && !Double.isNaN(requestedMovementY)
            && !Double.isInfinite(resolvedMovementY)
            && !Double.isNaN(resolvedMovementY)
            && !Double.isInfinite(collisionStepCandidateDeltaY)
            && !Double.isNaN(collisionStepCandidateDeltaY)
            && !Double.isInfinite(collisionStepAppliedDeltaY)
            && !Double.isNaN(collisionStepAppliedDeltaY)) {
            double captureState = anchor.x;
            if (!Double.isInfinite(captureState) && !Double.isNaN(captureState)) {
               captureState = anchor.y;
               if (!Double.isInfinite(captureState) && !Double.isNaN(captureState)) {
                  captureState = anchor.z;
                  if (!Double.isInfinite(captureState)
                     && !Double.isNaN(captureState)
                     && !Float.isInfinite(chassisYawDegrees)
                     && !Float.isNaN(chassisYawDegrees)
                     && !Double.isInfinite(groundBias)
                     && !Double.isNaN(groundBias)
                     && !Double.isInfinite(collisionStepOffset)
                     && !Double.isNaN(collisionStepOffset)
                     && !Double.isInfinite(collisionStepVelocity)
                     && !Double.isNaN(collisionStepVelocity)
                     && !Double.isInfinite(resolvedChassisWorldY)
                     && !Double.isNaN(resolvedChassisWorldY)) {
                     TelemetryState captureStatex = state.get();
                     int sampleIndex = captureStatex.getChassisTraceCount().incrementAndGet();
                     if (sampleIndex > 4096) {
                        captureStatex.getChassisTraceCount().decrementAndGet();
                        captureStatex.getChassisTraceDrops().increment();
                        return;
                     }

                     captureStatex.getChassisTrace()
                        .add(
                           new ChassisTraceSample(
                              entityId,
                              serverTick,
                              sequence,
                              requestedMovementY,
                              resolvedMovementY,
                              collisionStepCandidateDeltaY,
                              collisionStepAppliedDeltaY,
                              anchor.x,
                              anchor.y,
                              anchor.z,
                              chassisYawDegrees,
                              groundBias,
                              collisionStepOffset,
                              collisionStepVelocity,
                              resolvedChassisWorldY
                           )
                        );
                     return;
                  }
               }
            }
         }
      }
   }

   public final void recordAimPresentationTrace(@NotNull AimPresentationTraceSample sample) {
      Intrinsics.checkNotNullParameter(sample, "sample");
      if (this.isAimPresentationTraceEnabled()) {
         if (TRACE_STAGE.matches(sample.getStage()) && TRACE_REASON.matches(sample.getReason())) {
            if (sample.getAxesValid()) {
               float captureState = sample.getActualYaw();
               if (Float.isInfinite(captureState) || Float.isNaN(captureState)) {
                  return;
               }

               captureState = sample.getActualPitch();
               if (Float.isInfinite(captureState) || Float.isNaN(captureState)) {
                  return;
               }

               captureState = sample.getPresentedYaw();
               if (Float.isInfinite(captureState) || Float.isNaN(captureState)) {
                  return;
               }

               captureState = sample.getPresentedPitch();
               if (Float.isInfinite(captureState) || Float.isNaN(captureState)) {
                  return;
               }
            }

            double var7 = sample.getSourceServerTick();
            if (!Double.isInfinite(var7) && !Double.isNaN(var7)) {
               float var8 = sample.getAlpha();
               if (!Float.isInfinite(var8) && !Float.isNaN(var8)) {
                  TelemetryState captureStatex = state.get();
                  if (Intrinsics.areEqual(sample.getStage(), "RESOLVED") || Intrinsics.areEqual(sample.getStage(), "RENDERED")) {
                     AimTraceDedupKey dedupKey = new AimTraceDedupKey(sample.getEntityId(), sample.getChannel(), sample.getStage(), sample.getClientTick());
                     if (captureStatex.getAimPresentationTraceDedup().size() >= 8192 && !captureStatex.getAimPresentationTraceDedup().containsKey(dedupKey)) {
                        return;
                     }

                     if (captureStatex.getAimPresentationTraceDedup().putIfAbsent(dedupKey, true) != null) {
                        return;
                     }
                  }

                  int sampleIndex = captureStatex.getAimPresentationTraceCount().incrementAndGet();
                  if (sampleIndex > 8192) {
                     captureStatex.getAimPresentationTraceCount().decrementAndGet();
                     captureStatex.getAimPresentationTraceDrops().increment();
                     return;
                  }

                  captureStatex.getAimPresentationTrace().add(sample);
                  return;
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onServerTick_1(@NotNull ServerTickEvent event) {
      INSTANCE.onServerTick(event);
   }

   public final void onServerTick(@NotNull ServerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         flushElite$default(this, false, 1, null);
      }
   }

   public final void tickClient() {
      flushElite$default(this, false, 1, null);
   }

   public final synchronized void flushElite(boolean force) {
      if (this.isEnabled()) {
         long now = System.nanoTime();
         if (force || now - lastFlushNanos >= 1000000000L) {
            lastFlushNanos = now;
            TelemetryState captured = state.get();
            EliteDiagnostics var10000 = EliteDiagnostics.INSTANCE;
            Pair[] s = new Pair[]{
               TuplesKt.to("pending", pendingHandlers.get()),
               TuplesKt.to("high_water", captured.getQueueHighWater().get()),
               TuplesKt.to("chassis_drops", captured.getChassisTraceDrops().sum()),
               TuplesKt.to("aim_drops", captured.getAimPresentationTraceDrops().sum())
            };
            var10000.recordProcess$superbwarfare("network", "queue", s);
            Iterable $this$forEach$iv = NetworkPacketManifest.INSTANCE.entries();
            int $i$f$forEach = 0;

            for (Object element$iv : $this$forEach$iv) {
               RegisteredPacketSchema registered = (RegisteredPacketSchema)element$iv;
               int $i$a$_forEach_NetworkTelemetry$flushElite$1 = 0;
               PacketMetric var42 = captured.getPackets().get(registered.getSchema().getId());
               if (var42 != null) {
                  PacketMetric m = var42;
                  var10000 = EliteDiagnostics.INSTANCE;
                  Pair[] count = new Pair[]{
                     TuplesKt.to("id", registered.getSchema().getId()),
                     TuplesKt.to("type", registered.getType().getSimpleName()),
                     TuplesKt.to("direction", registered.getSchema().getDirection().name()),
                     TuplesKt.to("encoded", m.getEncodedPackets().sum()),
                     TuplesKt.to("decoded", m.getDecodedPackets().sum()),
                     TuplesKt.to("encoded_bytes", m.getEncodedBytes().sum()),
                     TuplesKt.to("decoded_bytes", m.getDecodedBytes().sum()),
                     TuplesKt.to("encode_ns", m.getEncodeNanos().sum()),
                     TuplesKt.to("decode_ns", m.getDecodeNanos().sum()),
                     TuplesKt.to("handler_ns", m.getHandlerNanos().sum()),
                     TuplesKt.to("queue_ns", m.getQueueDelayNanos().sum()),
                     TuplesKt.to("rejects", m.getRejects().sum())
                  };
                  var10000.recordProcess$superbwarfare("network", "packet_cumulative", count);
               }
            }

            Map $this$forEach$ivx = captured.getSystems();
            $i$f$forEach = 0;

            for (Entry element$ivx : (java.util.Set<Entry>)(java.util.Set)$this$forEach$ivx.entrySet()) {
               int $i$a$_forEach_NetworkTelemetry$flushElite$2 = 0;
               String name = (String)element$ivx.getKey();
               SystemMetric m = (SystemMetric)element$ivx.getValue();
               var10000 = EliteDiagnostics.INSTANCE;
               Pair[] var13 = new Pair[]{
                  TuplesKt.to("name", name),
                  TuplesKt.to("invocations", m.getInvocations().sum()),
                  TuplesKt.to("items", m.getItems().sum()),
                  TuplesKt.to("recipients", m.getRecipients().sum()),
                  TuplesKt.to("serialized_tags", m.getSerializedTags().sum()),
                  TuplesKt.to("los_checks", m.getLosChecks().sum()),
                  TuplesKt.to("work_ns", m.getWorkNanos().sum()),
                  TuplesKt.to("high_water", m.getHighWater().get())
               };
               var10000.recordProcess$superbwarfare("network", "system_cumulative", var13);
            }

            Map $this$forEach$ivxx = captured.getEntityData();
            $i$f$forEach = 0;

            for (Entry element$ivx : (java.util.Set<Entry>)(java.util.Set)$this$forEach$ivxx.entrySet()) {
               int $i$a$_forEach_NetworkTelemetry$flushElite$3 = 0;
               String name = (String)element$ivx.getKey();
               EntityDataMetric m = (EntityDataMetric)element$ivx.getValue();
               var10000 = EliteDiagnostics.INSTANCE;
               Pair[] var40 = new Pair[]{
                  TuplesKt.to("accessor", name),
                  TuplesKt.to("writes", m.getDirtyWrites().sum()),
                  TuplesKt.to("bytes", m.getPayloadBytes().sum()),
                  TuplesKt.to("suppressed", m.getUnchangedSuppressions().sum())
               };
               var10000.recordProcess$superbwarfare("network", "entity_data_cumulative", var40);
            }

            Map $this$forEach$ivxxx = captured.getRejectReasons();
            $i$f$forEach = 0;

            for (Entry element$ivx : (java.util.Set<Entry>)(java.util.Set)$this$forEach$ivxxx.entrySet()) {
               int $i$a$_forEach_NetworkTelemetry$flushElite$4 = 0;
               PacketRejectReason reason = (PacketRejectReason)element$ivx.getKey();
               LongAdder count = (LongAdder)element$ivx.getValue();
               var10000 = EliteDiagnostics.INSTANCE;
               Pair[] var41 = new Pair[]{TuplesKt.to("reason", reason.name()), TuplesKt.to("count", count.sum())};
               var10000.recordProcess$superbwarfare("network", "reject_cumulative", var41);
            }

            while (true) {
               ChassisTraceSample var47 = captured.getChassisTrace().poll();
               if (var47 == null) {
                  while (true) {
                     AimPresentationTraceSample var49 = captured.getAimPresentationTrace().poll();
                     if (var49 == null) {
                        captured.getAimPresentationTraceDedup().clear();
                        return;
                     }

                     AimPresentationTraceSample sx = var49;
                     captured.getAimPresentationTraceCount().decrementAndGet();
                     var10000 = EliteDiagnostics.INSTANCE;
                     Pair[] var24 = new Pair[]{
                        TuplesKt.to("stage", sx.getStage()),
                        TuplesKt.to("entity_id", sx.getEntityId()),
                        TuplesKt.to("client_tick", sx.getClientTick()),
                        TuplesKt.to("partial_bits", sx.getPartialBits()),
                        TuplesKt.to("channel", sx.getChannel()),
                        TuplesKt.to("seat", sx.getSeatIndex()),
                        TuplesKt.to("weapon", sx.getWeaponIndex()),
                        TuplesKt.to("sequence", sx.getSequence()),
                        TuplesKt.to("upper_sequence", sx.getUpperSequence()),
                        TuplesKt.to("server_tick", sx.getServerTick()),
                        TuplesKt.to("source_server_tick", sx.getSourceServerTick()),
                        TuplesKt.to("epoch", sx.getEpoch()),
                        TuplesKt.to("reason", sx.getReason()),
                        TuplesKt.to("cache_hit", sx.getCacheHit()),
                        TuplesKt.to("direct", sx.getDirect()),
                        TuplesKt.to("continuity", sx.getContinuity()),
                        TuplesKt.to("tail_held", sx.getTailHeld()),
                        TuplesKt.to("alpha", sx.getAlpha()),
                        TuplesKt.to("axes_valid", sx.getAxesValid()),
                        TuplesKt.to("actual_yaw", sx.getActualYaw()),
                        TuplesKt.to("actual_pitch", sx.getActualPitch()),
                        TuplesKt.to("presented_yaw", sx.getPresentedYaw()),
                        TuplesKt.to("presented_pitch", sx.getPresentedPitch())
                     };
                     var10000.recordProcess$superbwarfare("network", "aim", var24);
                  }
               }

               ChassisTraceSample sx = var47;
               captured.getChassisTraceCount().decrementAndGet();
               var10000 = EliteDiagnostics.INSTANCE;
               Pair[] var23 = new Pair[]{
                  TuplesKt.to("entity_id", sx.getEntityId()),
                  TuplesKt.to("server_tick", sx.getServerTick()),
                  TuplesKt.to("sequence", sx.getSequence()),
                  TuplesKt.to("requested_y", sx.getRequestedMovementY()),
                  TuplesKt.to("resolved_y", sx.getResolvedMovementY()),
                  TuplesKt.to("candidate_step_y", sx.getCollisionStepCandidateDeltaY()),
                  TuplesKt.to("applied_step_y", sx.getCollisionStepAppliedDeltaY()),
                  TuplesKt.to("anchor_x", sx.getAnchorX()),
                  TuplesKt.to("anchor_y", sx.getAnchorY()),
                  TuplesKt.to("anchor_z", sx.getAnchorZ()),
                  TuplesKt.to("yaw", sx.getChassisYawDegrees()),
                  TuplesKt.to("ground_bias", sx.getGroundBias()),
                  TuplesKt.to("step_offset", sx.getCollisionStepOffset()),
                  TuplesKt.to("step_velocity", sx.getCollisionStepVelocity()),
                  TuplesKt.to("world_y", sx.getResolvedChassisWorldY())
               };
               var10000.recordProcess$superbwarfare("network", "chassis", var23);
            }
         }
      }
   }

   // $VF: synthetic method
   public static void flushElite$default(NetworkTelemetry var0, boolean var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = false;
      }

      var0.flushElite(var1);
   }

   private final PacketMetric metric(RegisteredPacketSchema registered) {
      Object var10000 = state.get().getPackets().computeIfAbsent(registered.getSchema().getId(), _a0 -> NetworkTelemetry.metric$lambda$24((Integer)_a0));
      Intrinsics.checkNotNullExpressionValue(var10000, "computeIfAbsent(...)");
      return (PacketMetric)var10000;
   }

   private static final int tryEnqueue$lambda$0(int $depth, int previous) {
      return Math.max(previous, $depth);
   }

   private static final int recordHandled$lambda$1(int value) {
      return RangesKt.coerceAtLeast(value - 1, 0);
   }

   private static final LongAdder recordReject$lambda$4(PacketRejectReason it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return new LongAdder();
   }

   private static final LongAdder recordReject$lambda$5(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (LongAdder)$tmp0.invoke(p0);
   }

   private static final EntityDataMetric recordEntityDataDirty$lambda$6(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return new EntityDataMetric();
   }

   private static final EntityDataMetric recordEntityDataDirty$lambda$7(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (EntityDataMetric)$tmp0.invoke(p0);
   }

   private static final EntityDataMetric recordEntityDataSuppressed$lambda$9(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return new EntityDataMetric();
   }

   private static final EntityDataMetric recordEntityDataSuppressed$lambda$10(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (EntityDataMetric)$tmp0.invoke(p0);
   }

   private static final SystemMetric recordSystemWork$lambda$12(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return new SystemMetric();
   }

   private static final SystemMetric recordSystemWork$lambda$13(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (SystemMetric)$tmp0.invoke(p0);
   }

   private static final SystemMetric recordSystemGauge$lambda$16(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return new SystemMetric();
   }

   private static final SystemMetric recordSystemGauge$lambda$17(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (SystemMetric)$tmp0.invoke(p0);
   }

   private static final long recordSystemGauge$lambda$19$lambda$18(long $nonNegative, long previous) {
      return Math.max(previous, $nonNegative);
   }

   private static final PacketMetric metric$lambda$24(Integer it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return new PacketMetric();
   }

   private static final PacketMetric metric$lambda$25(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (PacketMetric)$tmp0.invoke(p0);
   }
}
