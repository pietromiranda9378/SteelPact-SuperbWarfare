package com.atsuishio.superbwarfare.diagnostics;

import com.atsuishio.superbwarfare.api.performance.ClientRenderPerformanceDiagnostics;
import com.atsuishio.superbwarfare.client.sound.AttributedVehicleSound;
import com.atsuishio.superbwarfare.network.NetworkTelemetry;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class EliteAudioPlayback {
   @NotNull
   public static final EliteAudioPlayback INSTANCE = new EliteAudioPlayback();
   @NotNull
   private static final IdentityHashMap<SoundInstance, EliteAudioPlayback.Playback> playing = new IdentityHashMap<>();
   @Nullable
   private static UUID observedSession;
   @Nullable
   private static UUID seededSession;
   private static long lastPerformanceTick = Long.MIN_VALUE;

   private EliteAudioPlayback() {
   }

   @JvmStatic
   public static final void observeExisting(@NotNull Collection<? extends SoundInstance> instances) {
      Intrinsics.checkNotNullParameter(instances, "instances");
      UUID var10000 = EliteDiagnostics.clientSessionId();
      if (var10000 != null) {
         UUID session = var10000;
         INSTANCE.prepareSession(session);
         if (!Intrinsics.areEqual(seededSession, session)) {
            seededSession = session;
            ClientLevel var11 = Minecraft.getInstance().level;
            long tick = var11 != null ? var11.getGameTime() : 0L;
            Sequence $this$forEach$iv = SequencesKt.take(
               SequencesKt.filterNot(CollectionsKt.asSequence(instances), (Function1)(new Function1<SoundInstance, Boolean>(playing) {
                  public final Boolean invoke(SoundInstance p0) {
                     return ((IdentityHashMap)this.receiver).containsKey(p0);
                  }

                  // $VF: synthetic method
                  // $VF: bridge method
                  public Object invoke(Object p1) {
                     return this.invoke((SoundInstance)p1);
                  }
               })), RangesKt.coerceAtLeast(2048 - playing.size(), 0)
            );
            int $i$f$forEach = 0;

            for (Object element$iv : $this$forEach$iv) {
               SoundInstance instance = (SoundInstance)element$iv;
               int $i$a$_forEach_EliteAudioPlayback$observeExisting$2 = 0;
               UUID var10002 = UUID.randomUUID();
               Intrinsics.checkNotNullExpressionValue(var10002, "randomUUID(...)");
               EliteAudioPlayback.Playback playback = new EliteAudioPlayback.Playback(var10002, tick, System.nanoTime(), true, true);
               playing.put(instance, playback);
               INSTANCE.record(instance, playback, "already_active_at_capture_start", tick);
            }
         }
      }
   }

   @JvmStatic
   public static final void resolved(@NotNull SoundInstance instance) {
      Intrinsics.checkNotNullParameter(instance, "instance");
      UUID var10000 = EliteDiagnostics.clientSessionId();
      if (var10000 != null) {
         UUID session = var10000;
         INSTANCE.prepareSession(session);
         ClientLevel var6 = Minecraft.getInstance().level;
         long tick = var6 != null ? var6.getGameTime() : 0L;
         if (playing.size() >= 2048) {
            Set var7 = playing.entrySet();
            Intrinsics.checkNotNullExpressionValue(var7, "<get-entries>(...)");
            var10000 = (UUID)CollectionsKt.first(var7);
            Intrinsics.checkNotNullExpressionValue(var10000, "first(...)");
            Entry oldest = (Entry)var10000;
            EliteAudioPlayback var9 = INSTANCE;
            Object var10001 = oldest.getKey();
            Intrinsics.checkNotNullExpressionValue(var10001, "<get-key>(...)");
            var10001 = (SoundInstance)var10001;
            Object var10002 = oldest.getValue();
            Intrinsics.checkNotNullExpressionValue(var10002, "<get-value>(...)");
            var9.record((SoundInstance)var10001, (EliteAudioPlayback.Playback)var10002, "trace_capacity_evicted", tick);
            playing.remove(oldest.getKey());
         }

         UUID var11 = UUID.randomUUID();
         Intrinsics.checkNotNullExpressionValue(var11, "randomUUID(...)");
         EliteAudioPlayback.Playback playback = new EliteAudioPlayback.Playback(var11, tick, System.nanoTime(), false, false, 24, null);
         playing.put(instance, playback);
         INSTANCE.record(instance, playback, "resolved_play_request", tick);
      }
   }

   private final void prepareSession(UUID session) {
      if (!Intrinsics.areEqual(observedSession, session)) {
         playing.clear();
         observedSession = session;
         seededSession = null;
         lastPerformanceTick = Long.MIN_VALUE;
      }
   }

   @JvmStatic
   public static final void stopped(@NotNull SoundInstance instance, @NotNull String reason) {
      Intrinsics.checkNotNullParameter(instance, "instance");
      Intrinsics.checkNotNullParameter(reason, "reason");
      EliteAudioPlayback.Playback var10000 = playing.remove(instance);
      if (var10000 != null) {
         EliteAudioPlayback.Playback playback = var10000;
         if (EliteDiagnostics.isClientEnabled()) {
            EliteAudioPlayback var3 = INSTANCE;
            ClientLevel var10004 = Minecraft.getInstance().level;
            var3.record(instance, playback, reason, var10004 != null ? var10004.getGameTime() : 0L);
         }
      }
   }

   @SubscribeEvent
   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         if (!EliteDiagnostics.isClientEnabled()) {
            playing.clear();
            observedSession = null;
            seededSession = null;
            lastPerformanceTick = Long.MIN_VALUE;
            if (!ClientRenderPerformanceDiagnostics.isProbeActive()) {
               ClientRenderPerformanceDiagnostics.setEnabled(false);
            }
         } else {
            NetworkTelemetry.INSTANCE.tickClient();
            Minecraft client = Minecraft.getInstance();
            long now = client.level != null ? client.level.getGameTime() : 0L;
            if (now % 20L == 0L && lastPerformanceTick != now) {
               lastPerformanceTick = now;
               ClientRenderPerformanceDiagnostics.Snapshot s = ClientRenderPerformanceDiagnostics.snapshot();
               Runtime runtime = Runtime.getRuntime();
               Object[] instance = new Object[]{
                  "heap_used_bytes",
                  runtime.totalMemory() - runtime.freeMemory(),
                  "heap_committed_bytes",
                  runtime.totalMemory(),
                  "frames",
                  s.frameIntervals(),
                  "frame_ns",
                  s.frameIntervalNanos(),
                  "max_frame_ns",
                  s.maxFrameIntervalNanos(),
                  "vehicle_renders",
                  s.vehicleRenders(),
                  "vehicle_render_ns",
                  s.vehicleRenderNanos(),
                  "model_loads",
                  s.vehicleModelLoads(),
                  "model_failures",
                  s.vehicleModelLoadFailures(),
                  "model_load_ns",
                  s.vehicleModelLoadNanos(),
                  "vbo_hits",
                  s.polyMeshVboHits(),
                  "vbo_misses",
                  s.polyMeshVboMisses(),
                  "uploads",
                  s.polyMeshUploads(),
                  "upload_bytes",
                  s.polyMeshUploadBytes(),
                  "draw_calls",
                  s.polyMeshDrawCalls(),
                  "track_rebuilds",
                  s.linksTransformRebuilds(),
                  "track_links",
                  s.linksEvaluated(),
                  "track_ns",
                  s.linksTransformNanos(),
                  "tracer_candidates",
                  s.tracerCandidatesVisited(),
                  "tracer_discovery_ns",
                  s.tracerDiscoveryNanos(),
                  "tracer_render_ns",
                  s.tracerRenderNanos(),
                  "tracer_beams",
                  s.tracerBeamsDrawn(),
                  "ccip_samples",
                  s.ccipSamples(),
                  "ccip_steps",
                  s.ccipCollisionSteps(),
                  "ccip_ns",
                  s.ccipSampleNanos()
               };
               EliteDiagnostics.recordClient(now, "performance", "render_cumulative", instance);
            }

            Iterator iterator = playing.entrySet().iterator();

            while (iterator.hasNext()) {
               Object var10000 = iterator.next();
               Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
               Entry var11 = (Entry)var10000;
               SoundInstance instance = (SoundInstance)var11.getKey();
               EliteAudioPlayback.Playback playback = (EliteAudioPlayback.Playback)var11.getValue();
               boolean active = client.getSoundManager().isActive(instance);
               if (active && !playback.getActive()) {
                  playback.setActive(true);
                  Intrinsics.checkNotNull(instance);
                  Intrinsics.checkNotNull(playback);
                  this.record(instance, playback, "engine_active", now);
               } else if (!active && (playback.getActive() || now - playback.getStartTick() >= 10L)) {
                  Intrinsics.checkNotNull(instance);
                  Intrinsics.checkNotNull(playback);
                  this.record(instance, playback, playback.getActive() ? "engine_finished" : "not_started_or_short_clip", now);
                  iterator.remove();
               } else if (active && instance.isLooping() && now % 20L == 0L) {
                  Intrinsics.checkNotNull(instance);
                  Intrinsics.checkNotNull(playback);
                  this.record(instance, playback, "loop_sample", now);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public final void logout(@NotNull LoggingOut event) {
      Intrinsics.checkNotNullParameter(event, "event");
      playing.clear();
      EliteDiagnostics.setClientSession(new UUID(0L, 0L), false);
   }

   private final void record(SoundInstance instance, EliteAudioPlayback.Playback playback, String event, long tick) {
      AttributedVehicleSound source;
      ResourceLocation var13;
      label56: {
         source = instance instanceof AttributedVehicleSound ? (AttributedVehicleSound)instance : null;
         Sound var10000 = instance.getSound();
         if (var10000 != null) {
            Sound var9 = var10000;
            int $i$a$_takeUnless_EliteAudioPlayback$record$resolved$1 = 0;
            Sound var12 = !Intrinsics.areEqual(var9, SoundManager.EMPTY_SOUND) ? var9 : null;
            if (var12 != null) {
               var13 = var12.getPath();
               break label56;
            }
         }

         var13 = null;
      }

      ResourceLocation resolved = var13;
      Object[] var8 = new Object[]{
         "playback",
         playback.getId(),
         "source_entity",
         source != null ? source.eliteSourceEntity() : null,
         "attribution",
         source == null ? "position_only" : "instance_origin",
         "weapon",
         source != null ? source.eliteWeapon() : null,
         "channel",
         source != null ? source.eliteChannel() : null,
         "reload_cycle",
         source != null ? source.eliteCycle() : null,
         "reload_revision",
         source != null ? source.eliteReloadRevision() : null,
         "event_id",
         instance.getLocation(),
         "ogg",
         resolved,
         "sound_source",
         instance.getSource().name(),
         "volume",
         instance.getVolume(),
         "pitch",
         instance.getPitch(),
         "looping",
         instance.isLooping(),
         "x",
         instance.getX(),
         "y",
         instance.getY(),
         "z",
         instance.getZ(),
         "elapsed_ticks",
         tick - playback.getStartTick(),
         "elapsed_scope",
         playback.getPreexisting() ? "capture_observation" : "play_request",
         "elapsed_ms",
         (System.nanoTime() - playback.getStartedNs()) / 1000000.0
      };
      EliteDiagnostics.recordClient(tick, "audio", event, var8);
   }

      private static final class Playback {
      @NotNull
      private final UUID id;
      private final long startTick;
      private final long startedNs;
      private boolean active;
      private final boolean preexisting;

      public Playback(@NotNull UUID id, long startTick, long startedNs, boolean active, boolean preexisting) {
         Intrinsics.checkNotNullParameter(id, "id");
         super();
         this.id = id;
         this.startTick = startTick;
         this.startedNs = startedNs;
         this.active = active;
         this.preexisting = preexisting;
      }

      // $VF: synthetic method
      public Playback(UUID var1, long var2, long var4, boolean var6, boolean var7, int var8, DefaultConstructorMarker var9) {
         if ((var8 & 8) != 0) {
            var6 = false;
         }

         if ((var8 & 16) != 0) {
            var7 = false;
         }

         this(var1, var2, var4, var6, var7);
      }

      @NotNull
      public final UUID getId() {
         return this.id;
      }

      public final long getStartTick() {
         return this.startTick;
      }

      public final long getStartedNs() {
         return this.startedNs;
      }

      public final boolean getActive() {
         return this.active;
      }

      public final void setActive(boolean var1) {
         this.active = <set-?>;
      }

      public final boolean getPreexisting() {
         return this.preexisting;
      }

      @NotNull
      public final UUID component1() {
         return this.id;
      }

      public final long component2() {
         return this.startTick;
      }

      public final long component3() {
         return this.startedNs;
      }

      public final boolean component4() {
         return this.active;
      }

      public final boolean component5() {
         return this.preexisting;
      }

      @NotNull
      public final EliteAudioPlayback.Playback copy(@NotNull UUID id, long startTick, long startedNs, boolean active, boolean preexisting) {
         Intrinsics.checkNotNullParameter(id, "id");
         return new EliteAudioPlayback.Playback(id, startTick, startedNs, active, preexisting);
      }

      // $VF: synthetic method
      public static EliteAudioPlayback.Playback copy$default(
         EliteAudioPlayback.Playback var0, UUID var1, long var2, long var4, boolean var6, boolean var7, int var8, Object var9
      ) {
         if ((var8 & 1) != 0) {
            var1 = var0.id;
         }

         if ((var8 & 2) != 0) {
            var2 = var0.startTick;
         }

         if ((var8 & 4) != 0) {
            var4 = var0.startedNs;
         }

         if ((var8 & 8) != 0) {
            var6 = var0.active;
         }

         if ((var8 & 16) != 0) {
            var7 = var0.preexisting;
         }

         return var0.copy(var1, var2, var4, var6, var7);
      }

      @NotNull
      @Override
      public String toString() {
         return "Playback(id="
            + this.id
            + ", startTick="
            + this.startTick
            + ", startedNs="
            + this.startedNs
            + ", active="
            + this.active
            + ", preexisting="
            + this.preexisting
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.id.hashCode();
         result = result * 31 + Long.hashCode(this.startTick);
         result = result * 31 + Long.hashCode(this.startedNs);
         result = result * 31 + Boolean.hashCode(this.active);
         return result * 31 + Boolean.hashCode(this.preexisting);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof EliteAudioPlayback.Playback var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.id, var2.id)) {
            return false;
         } else if (this.startTick != var2.startTick) {
            return false;
         } else if (this.startedNs != var2.startedNs) {
            return false;
         } else {
            return this.active != var2.active ? false : this.preexisting == var2.preexisting;
         }
      }
   }
}
