package com.atsuishio.superbwarfare.diagnostics;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy;
import com.atsuishio.superbwarfare.api.performance.ClientRenderPerformanceDiagnostics;
import com.atsuishio.superbwarfare.client.FarEffectsClient;
import com.atsuishio.superbwarfare.client.particle.FxLights;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.GsonBuilder;
import io.netty.channel.Channel;
import java.io.File;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.RenderTickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class PerfProbe {
   @NotNull
   public static final PerfProbe INSTANCE = new PerfProbe();
   @NotNull
   private static final String REQUEST = "diagnostic-perf.request";
   private static final int POLL_TICKS = 4;
   private static final int PHASES = 8;
   @NotNull
   private static final List<String> PHASE_NAMES;
   @Nullable
   private static PerfProbe.Capture capture;
   private static long fxNanos0;
   private static long farDrawn0;
   private static long farCulled0;
   private static int poll;

   private PerfProbe() {
   }

   @SubscribeEvent
   public static void __sub_onRenderTick_1(@NotNull RenderTickEvent event) {
      INSTANCE.onRenderTick(event);
   }

   public final void onRenderTick(@NotNull RenderTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (capture != null) {
         PerfProbe.Capture active = capture;
         long now = System.nanoTime();
         if (event.phase == Phase.END) {
            FramePhases.renderNanos = FramePhases.renderNanos + (now - FramePhases.renderStart);
         } else {
            if (active.getLastFrame() != Long.MIN_VALUE) {
               active.add((float)(now - active.getLastFrame()) / 1000000.0F);
            }

            FramePhases.INSTANCE.reset();
            active.setLastFrame(now);
            FramePhases.renderStart = now;
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onEntityJoin_2(@NotNull EntityJoinLevelEvent event) {
      INSTANCE.onEntityJoin(event);
   }

   public final void onEntityJoin(@NotNull EntityJoinLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (FramePhases.active && event.getLevel().isClientSide) {
         int var2 = FramePhases.joins++;
      }
   }

   @SubscribeEvent
   public static void __sub_onClientTick_3(@NotNull ClientTickEvent event) {
      INSTANCE.onClientTick(event);
   }

   public final void onClientTick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (FramePhases.active) {
         if (event.phase == Phase.START) {
            FramePhases.tickStart = System.nanoTime();
            return;
         }

         FramePhases.tickNanos = FramePhases.tickNanos + (System.nanoTime() - FramePhases.tickStart);
         int mc = FramePhases.ticks++;
      }

      if (event.phase == Phase.END) {
         if (DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")) {
            Minecraft mc = Minecraft.getInstance();
            PerfProbe.Capture active = capture;
            if (active != null) {
               if ((System.nanoTime() - active.getStartedNanos()) / 1.0E9 >= active.getSeconds()) {
                  Intrinsics.checkNotNull(mc);
                  this.finish(mc, active);
               }
            } else {
               poll++;
               if (poll >= 4) {
                  poll = 0;
                  File file = new File(mc.gameDirectory, "diagnostic-perf.request");
                  if (file.isFile()) {
                     PerfProbe label = this;

                     Object $this$onClientTick_u24lambda_u240;
                     try {
                        $this$onClientTick_u24lambda_u240 = label;
                        int $i$a$_runCatching_PerfProbe$onClientTick$parts$1 = 0;
                        CharSequence batch = StringsKt.trim(FilesKt.readText(file, kotlin.text.Charsets.UTF_8)).toString();
                        Regex $this$none$iv = new Regex("\\s+");
                        byte $i$f$none = 0;
                        $this$onClientTick_u24lambda_u240 = ($this$none$iv.split(batch, $i$f$none));
                     } catch (Throwable var16) {
                        $this$onClientTick_u24lambda_u240 = (ResultKt.createFailure(var16));
                     }

                     List var21 = CollectionsKt.emptyList();
                     List parts = (List)((($this$onClientTick_u24lambda_u240) instanceof kotlin.Result.Failure) ? var21 : $this$onClientTick_u24lambda_u240);
                     file.delete();
                     String var10000 = (String)CollectionsKt.getOrNull(parts, 0);
                     if (var10000 != null) {
                        String var23 = var10000;
                        int $i$a$_takeIf_PerfProbe$onClientTick$label$1 = 0;
                        CharSequence var12 = var23;
                        var10000 = new Regex("[A-Za-z0-9_-]{1,60}").matches(var12) ? var23 : null;
                        if (var10000 != null) {
                           double var63 = 0.0;
                           String _labelStr;
                           label187: {
                              _labelStr = var10000;
                              var10000 = (String)CollectionsKt.getOrNull(parts, 1);
                              if (var10000 != null) {
                                 Double var62 = StringsKt.toDoubleOrNull(var10000);
                                 if (var62 != null) {
                                    var63 = RangesKt.coerceIn((double)(var62), (double)(1.0), (double)(300.0));
                                    break label187;
                                 }
                              }

                              var63 = 10.0;
                           }

                           double seconds = var63;
                           var $this$none$iv = parts;
                           $i$a$_takeIf_PerfProbe$onClientTick$label$1 = 0;
                           boolean var64;
                           if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                              var64 = true;
                           } else {
                              Iterator var39 = $this$none$iv.iterator();

                              while (true) {
                                 if (!var39.hasNext()) {
                                    var64 = true;
                                    break;
                                 }

                                 Object element$iv = var39.next();
                                 String it = (String)element$iv;
                                 int $i$a$_none_PerfProbe$onClientTick$batch$1 = 0;
                                 if (Intrinsics.areEqual(it, "batch=off")) {
                                    var64 = false;
                                    break;
                                 }
                              }
                           }

                           boolean batch = var64;
                           $this$none$iv = parts;
                           $i$a$_takeIf_PerfProbe$onClientTick$label$1 = 0;
                           boolean var65;
                           if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                              var65 = true;
                           } else {
                              Iterator var40 = $this$none$iv.iterator();

                              while (true) {
                                 if (!var40.hasNext()) {
                                    var65 = true;
                                    break;
                                 }

                                 Object element$iv = var40.next();
                                 String it = (String)element$iv;
                                 int $i$a$_none_PerfProbe$onClientTick$1 = 0;
                                 if (Intrinsics.areEqual(it, "fx=off")) {
                                    var65 = false;
                                    break;
                                 }
                              }
                           }

                           FxLights.setEnabled(var65);
                           fxNanos0 = FxLights.getRenderNanos();
                           $this$none$iv = parts;
                           $i$a$_takeIf_PerfProbe$onClientTick$label$1 = 0;
                           boolean var66;
                           if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                              var66 = false;
                           } else {
                              Iterator var41 = $this$none$iv.iterator();

                              while (true) {
                                 if (!var41.hasNext()) {
                                    var66 = false;
                                    break;
                                 }

                                 Object element$iv = var41.next();
                                 String it = (String)element$iv;
                                 int $i$a$_any_PerfProbe$onClientTick$2 = 0;
                                 if (Intrinsics.areEqual(it, "particles=off")) {
                                    var66 = true;
                                    break;
                                 }
                              }
                           }

                           ParticleProbe.hideParticles = var66;
                           $this$none$iv = parts;
                           $i$a$_takeIf_PerfProbe$onClientTick$label$1 = 0;
                           boolean var67;
                           if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                              var67 = false;
                           } else {
                              Iterator var42 = $this$none$iv.iterator();

                              while (true) {
                                 if (!var42.hasNext()) {
                                    var67 = false;
                                    break;
                                 }

                                 Object element$iv = var42.next();
                                 String it = (String)element$iv;
                                 int $i$a$_any_PerfProbe$onClientTick$3 = 0;
                                 if (Intrinsics.areEqual(it, "blasts=off")) {
                                    var67 = true;
                                    break;
                                 }
                              }
                           }

                           ParticleProbe.hideBlasts = var67;
                           ParticleProbe.INSTANCE.start();
                           $this$none$iv = parts;
                           $i$a$_takeIf_PerfProbe$onClientTick$label$1 = 0;
                           boolean var68;
                           if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                              var68 = false;
                           } else {
                              Iterator var43 = $this$none$iv.iterator();

                              while (true) {
                                 if (!var43.hasNext()) {
                                    var68 = false;
                                    break;
                                 }

                                 Object element$iv = var43.next();
                                 String it = (String)element$iv;
                                 int $i$a$_any_PerfProbe$onClientTick$4 = 0;
                                 if (Intrinsics.areEqual(it, "mcprof=on")) {
                                    var68 = true;
                                    break;
                                 }
                              }
                           }

                           if (var68) {
                              boolean started = mc.debugClientMetricsStart(PerfProbe::onClientTick$lambda$7);
                              Mod.LOGGER.info("BVP_PERF mcprof started={}", started);
                           }

                           Channel var72;
                           label124: {
                              ClientRenderPerformanceDiagnostics.setBatchingDisabled(!batch);
                              ClientRenderPerformanceDiagnostics.setProbeActive(true);
                              capture = new PerfProbe.Capture(_labelStr, seconds, batch);
                              ClientPacketListener var10001 = mc.getConnection();
                              if (var10001 != null) {
                                 Connection var71 = var10001.getConnection();
                                 if (var71 != null) {
                                    var72 = var71.channel();
                                    break label124;
                                 }
                              }

                              var72 = null;
                           }

                           NetProbe.INSTANCE.start(var72);
                           $this$none$iv = parts;
                           $i$a$_takeIf_PerfProbe$onClientTick$label$1 = 0;
                           boolean var70;
                           if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                              var70 = true;
                           } else {
                              Iterator var44 = $this$none$iv.iterator();

                              while (true) {
                                 if (!var44.hasNext()) {
                                    var70 = true;
                                    break;
                                 }

                                 Object element$iv = var44.next();
                                 String it = (String)element$iv;
                                 int $i$a$_none_PerfProbe$onClientTick$5 = 0;
                                 if (Intrinsics.areEqual(it, "farcull=off")) {
                                    var70 = false;
                                    break;
                                 }
                              }
                           }

                           FarEffectsClient.cullParticles = var70;
                           farDrawn0 = FarEffectsClient.drawnParticles;
                           farCulled0 = FarEffectsClient.culledParticles;
                           FramePhases.INSTANCE.reset();
                           FramePhases.active = true;
                           Mod.LOGGER.info("BVP_PERF start {} {}s batch={}", label, seconds, batch);
                           return;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private final void finish(Minecraft mc, PerfProbe.Capture active) {
      Object var55 = null;
      Object var53 = null;
      capture = null;
      FramePhases.active = false;
      Map breakdown = this.frameBreakdown(active);
      double wallSeconds = (System.nanoTime() - active.getStartedNanos()) / 1.0E9;
      ClientRenderPerformanceDiagnostics.Snapshot counters = ClientRenderPerformanceDiagnostics.snapshot();
      long passes = ClientRenderPerformanceDiagnostics.batchPasses();
      ClientRenderPerformanceDiagnostics.setProbeActive(false);
      ClientRenderPerformanceDiagnostics.setBatchingDisabled(false);
      boolean fxEnabled = FxLights.getEnabled();
      String[] frames = new String[2];
      String totalMs = "particles";
      byte var25 = 0;
      int $i$a$_takeIf_PerfProbe$finish$hidden$1 = 0;
      boolean var26 = ParticleProbe.hideParticles;
      frames[var25] = var26 ? totalMs : null;
      totalMs = "blasts";
      var25 = 1;
      $i$a$_takeIf_PerfProbe$finish$hidden$1 = 0;
      var26 = ParticleProbe.hideBlasts;
      frames[var25] = var26 ? totalMs : null;
      List hidden = CollectionsKt.listOfNotNull(frames);
      ParticleProbe.hideParticles = false;
      ParticleProbe.hideBlasts = false;
      FxLights.setEnabled(true);
      float[] var10000 = Arrays.copyOf(active.getFrames(), active.getCount());
      Intrinsics.checkNotNullExpressionValue(var10000, "copyOf(...)");
      float[] var33 = var10000;
      $i$a$_takeIf_PerfProbe$finish$hidden$1 = 0;
      ArraysKt.sort(var33);
      double totalMsx = ArraysKt.sum(var33);
      Pair[] failure = new Pair[29];
      failure[0] = TuplesKt.to("schema", 1);
      failure[1] = TuplesKt.to("label", active.getLabel());
      failure[2] = TuplesKt.to("startedUtc", active.getStartedUtc());
      failure[3] = TuplesKt.to("completedUtc", Instant.now().toString());
      failure[4] = TuplesKt.to("wallSeconds", wallSeconds);
      failure[5] = TuplesKt.to("batched", active.getBatch());
      failure[6] = TuplesKt.to("frames", var33.length);
      failure[7] = TuplesKt.to("fps", totalMsx > 0.0 ? var33.length * 1000.0 / totalMsx : 0.0);
      Pair[] $this$count$iv = new Pair[]{
         TuplesKt.to("mean", var33.length == 0 ? 0.0 : totalMsx / var33.length),
         TuplesKt.to("p50", finish$pct(var33, 0.5)),
         TuplesKt.to("p90", finish$pct(var33, 0.9)),
         TuplesKt.to("p95", finish$pct(var33, 0.95)),
         TuplesKt.to("p99", finish$pct(var33, 0.99)),
         TuplesKt.to("p999", finish$pct(var33, 0.999)),
         null
      };
      Float var10006 = ArraysKt.lastOrNull(var33);
      $this$count$iv[6] = TuplesKt.to("max", var10006 != null ? var10006 : 0.0F);
      failure[8] = TuplesKt.to("frameMs", MapsKt.linkedMapOf($this$count$iv));
      float[] var39 = var33;
      String var75 = "framesOver16_7ms";
      var25 = 9;
      int $i$f$count = 0;
      int count$iv = 0;
      int $i$a$_let_PerfProbe$finish$report$3 = 0;

      for (int var20 = var33.length; $i$a$_let_PerfProbe$finish$report$3 < var20; $i$a$_let_PerfProbe$finish$report$3++) {
         float element$iv = var39[$i$a$_let_PerfProbe$finish$report$3];
         int $i$a$_count_PerfProbe$finish$report$1 = 0;
         if (element$iv > 16.7F) {
            count$iv++;
         }
      }

      failure[var25] = TuplesKt.to(var75, count$iv);
      float[] var40 = var33;
      String var76 = "framesOver33ms";
      var25 = 10;
      $i$f$count = 0;
      count$iv = 0;
      $i$a$_let_PerfProbe$finish$report$3 = 0;

      for (int var64 = var33.length; $i$a$_let_PerfProbe$finish$report$3 < var64; $i$a$_let_PerfProbe$finish$report$3++) {
         float element$iv = var40[$i$a$_let_PerfProbe$finish$report$3];
         int $i$a$_count_PerfProbe$finish$report$2 = 0;
         if (element$iv > 33.3F) {
            count$iv++;
         }
      }

      failure[var25] = TuplesKt.to(var76, count$iv);
      $this$count$iv = new Pair[]{
         TuplesKt.to("onePercentLowFps", this.lowFps(var33, 0.01)),
         TuplesKt.to("pointOnePercentLowFps", this.lowFps(var33, 0.001)),
         TuplesKt.to("fivePercentLowFps", this.lowFps(var33, 0.05))
      };
      failure[11] = TuplesKt.to("lows", MapsKt.linkedMapOf($this$count$iv));
      failure[12] = TuplesKt.to("frameBreakdown", breakdown);
      $this$count$iv = new Pair[]{
         TuplesKt.to("vehicleRenders", this.per(counters.vehicleRenders(), var33.length)),
         TuplesKt.to("vehicleRenderMs", this.perMs(counters.vehicleRenderNanos(), var33.length)),
         TuplesKt.to("meshDraws", this.per(counters.polyMeshDrawCalls(), var33.length)),
         TuplesKt.to("batchedPasses", this.per(passes, var33.length)),
         TuplesKt.to("vboUploads", this.per(counters.polyMeshUploads(), var33.length)),
         TuplesKt.to("trackLinkRebuilds", this.per(counters.linksTransformRebuilds(), var33.length)),
         TuplesKt.to("trackLinksEvaluated", this.per(counters.linksEvaluated(), var33.length)),
         TuplesKt.to("trackMs", this.perMs(counters.linksTransformNanos(), var33.length)),
         TuplesKt.to("tracerRenderMs", this.perMs(counters.tracerRenderNanos(), var33.length)),
         TuplesKt.to("tracerDiscoveryMs", this.perMs(counters.tracerDiscoveryNanos(), var33.length)),
         TuplesKt.to("tracerBeams", this.per(counters.tracerBeamsDrawn(), var33.length)),
         TuplesKt.to("ccipMs", this.perMs(counters.ccipSampleNanos(), var33.length)),
         TuplesKt.to("modelLoadMs", this.perMs(counters.vehicleModelLoadNanos(), var33.length)),
         TuplesKt.to("fxLightMs", this.perMs(FxLights.getRenderNanos() - fxNanos0, var33.length))
      };
      failure[13] = TuplesKt.to("perFrame", MapsKt.linkedMapOf($this$count$iv));
      $this$count$iv = new Pair[]{
         TuplesKt.to("enabled", fxEnabled), TuplesKt.to("alive", FxLights.getLastLights()), TuplesKt.to("groundQuads", FxLights.getLastPoolQuads())
      };
      failure[14] = TuplesKt.to("fxLights", MapsKt.linkedMapOf($this$count$iv));
      long var51 = this.allocatedBytes() - active.getAllocated0();
      String var77 = "renderThreadAllocatedMBPerSecond";
      var25 = 15;
      $i$a$_let_PerfProbe$finish$report$3 = 0;
      Double var27 = active.getAllocated0() >= 0L && var51 >= 0L ? var51 / 1048576.0 / wallSeconds : null;
      failure[var25] = TuplesKt.to(var77, var27);
      $this$count$iv = new Pair[]{
         TuplesKt.to("collections", this.gcCount() - active.getGcCount0()), TuplesKt.to("millis", this.gcMillis() - active.getGcMillis0())
      };
      failure[16] = TuplesKt.to("gc", MapsKt.linkedMapOf($this$count$iv));
      Runtime var52 = Runtime.getRuntime();
      String var78 = "heapUsedMB";
      var25 = 17;
      count$iv = 0;
      var27 = (var52.totalMemory() - var52.freeMemory()) / 1048576.0;
      failure[var25] = TuplesKt.to(var78, var27);
      failure[18] = TuplesKt.to("entitiesAtStart", active.getEntities0());
      failure[19] = TuplesKt.to("entitiesAtEnd", this.entityCounts());
      failure[20] = TuplesKt.to("entityTypesAtEnd", this.entityTypes());
      PerfProbe var45 = this;
      String var79 = "levelRenderer";
      var25 = 21;

      try {
         PerfProbe $this$finish_u24lambda_u2416 = var45;
         count$iv = 0;
         var53 = ((Object)(mc.levelRenderer.getEntityStatistics()));
      } catch (Throwable var30) {
         var53 = ((Object)(ResultKt.createFailure(var30)));
      }

      failure[var25] = TuplesKt.to(var79, ((var53) instanceof kotlin.Result.Failure) ? null : var53);
      PerfProbe var46 = this;
      String var80 = "particles";
      var25 = 22;

      try {
         PerfProbe $this$finish_u24lambda_u2417 = var46;
         count$iv = 0;
         var55 = ((Object)(mc.particleEngine.countParticles()));
      } catch (Throwable var29) {
         var55 = ((Object)(ResultKt.createFailure(var29)));
      }

      failure[var25] = TuplesKt.to(var80, ((var55) instanceof kotlin.Result.Failure) ? null : var55);
      failure[23] = TuplesKt.to("hidden", hidden);
      failure[24] = TuplesKt.to("drawnParticlesPerFrame", ParticleProbe.INSTANCE.finish(var33.length));
      failure[25] = TuplesKt.to("window", mc.getWindow().getWidth() + "x" + mc.getWindow().getHeight());
      failure[26] = TuplesKt.to("renderDistance", mc.options.renderDistance().get());
      failure[27] = TuplesKt.to("network", NetProbe.INSTANCE.report(wallSeconds));
      $this$count$iv = new Pair[]{
         TuplesKt.to("culling", FarEffectsClient.cullParticles),
         TuplesKt.to("drawnPerFrame", this.per(FarEffectsClient.drawnParticles - farDrawn0, var33.length)),
         TuplesKt.to("culledPerFrame", this.per(FarEffectsClient.culledParticles - farCulled0, var33.length))
      };
      failure[28] = TuplesKt.to("farParticles", MapsKt.linkedMapOf($this$count$iv));
      LinkedHashMap report = MapsKt.linkedMapOf(failure);
      NetProbe.INSTANCE.stop();
      FarEffectsClient.cullParticles = true;

      try {
         File var48 = new File(mc.gameDirectory, "logs/bvp-perf");
         count$iv = 0;
         var48.mkdirs();
         File var82 = new File(var48, active.getLabel() + ".json");
         String var10001 = new GsonBuilder().setPrettyPrinting().serializeNulls().create().toJson(report);
         Intrinsics.checkNotNullExpressionValue(var10001, "toJson(...)");
         FilesKt.writeText(var82, var10001, kotlin.text.Charsets.UTF_8);
      } catch (Exception var28) {
         Mod.LOGGER.error("BVP_PERF write failed", var28);
      }

      Logger var83 = Mod.LOGGER;
      String var10002 = active.getLabel();
      String var38 = "%.1f";
      Object[] var49 = new Object[1];
      Object var10005 = report.get("fps");
      Intrinsics.checkNotNull(var10005, "null cannot be cast to non-null type kotlin.Double");
      var49[0] = var10005;
      String var10003 = String.format(var38, Arrays.copyOf(var49, var49.length));
      Intrinsics.checkNotNullExpressionValue(var10003, "format(...)");
      var83.info("BVP_PERF done {} fps={} p50={} p99={} frames={}", var10002, var10003, finish$pct(var33, 0.5), finish$pct(var33, 0.99), var33.length);
   }

   private final double lowFps(float[] sorted, double share) {
      if (sorted.length == 0) {
         return 0.0;
      } else {
         int n = RangesKt.coerceAtLeast((int)(sorted.length * share), 1);
         double sum = 0.0;
         int i = sorted.length - n;

         for (int var8 = sorted.length; i < var8; i++) {
            sum += sorted[i];
         }

         return sum > 0.0 ? n * 1000.0 / sum : 0.0;
      }
   }

   private final Map<String, Object> frameBreakdown(PerfProbe.Capture active) {
      int n = active.getCount();
      if (n == 0) {
         return MapsKt.emptyMap();
      } else {
         Iterable $this$sortedBy$iv = (Iterable)RangesKt.until(0, n);
         int $i$f$sortedBy = 0;
         List order = CollectionsKt.sortedWith((Iterable<Integer>)$this$sortedBy$iv, java.util.Comparator.comparingDouble((Integer _idx) -> active.getFrames()[_idx]));
         double uploads = 0.0;
         double uploadMs = 0.0;

         for (int i = 0; i < n; i++) {
            uploads += active.getPhases()[i * 8 + 6];
            uploadMs += active.getPhases()[i * 8 + 7];
         }

         Pair[] var10 = new Pair[]{
            TuplesKt.to("median", frameBreakdown$band(n, order, active, 0.4, 0.6)),
            TuplesKt.to("slowest10pct", frameBreakdown$band(n, order, active, 0.9, 1.0)),
            TuplesKt.to("worst1pct", frameBreakdown$band(n, order, active, 0.99, 1.0)),
            TuplesKt.to("meshPoolUploadsTotal", uploads),
            TuplesKt.to("meshPoolUploadMsTotal", uploadMs)
         };
         return MapsKt.linkedMapOf(var10);
      }
   }

   private final double per(long value, int frames) {
      return frames == 0 ? 0.0 : (double)value / frames;
   }

   private final double perMs(long nanos, int frames) {
      return frames == 0 ? 0.0 : nanos / 1000000.0 / frames;
   }

   private final long gcCount() {
      List var10000 = ManagementFactory.getGarbageCollectorMXBeans();
      Intrinsics.checkNotNullExpressionValue(var10000, "getGarbageCollectorMXBeans(...)");
      Iterable var1 = var10000;
      long var2 = 0L;

      for (Object var5 : var1) {
         GarbageCollectorMXBean it = (GarbageCollectorMXBean)var5;
         int $i$a$_sumOfLong_PerfProbe$gcCount$1 = 0;
         long var10 = RangesKt.coerceAtLeast(it.getCollectionCount(), 0L);
         var2 += var10;
      }

      return var2;
   }

   private final long gcMillis() {
      List var10000 = ManagementFactory.getGarbageCollectorMXBeans();
      Intrinsics.checkNotNullExpressionValue(var10000, "getGarbageCollectorMXBeans(...)");
      Iterable var1 = var10000;
      long var2 = 0L;

      for (Object var5 : var1) {
         GarbageCollectorMXBean it = (GarbageCollectorMXBean)var5;
         int $i$a$_sumOfLong_PerfProbe$gcMillis$1 = 0;
         long var10 = RangesKt.coerceAtLeast(it.getCollectionTime(), 0L);
         var2 += var10;
      }

      return var2;
   }

   private final long allocatedBytes() {
      PerfProbe var1 = this;

      Object $this$allocatedBytes_u24lambda_u2424;
      try {
         $this$allocatedBytes_u24lambda_u2424 = var1;
         int $i$a$_runCatching_PerfProbe$allocatedBytes$1 = 0;
         ThreadMXBean var10000 = ManagementFactory.getThreadMXBean();
         Intrinsics.checkNotNull(var10000, "null cannot be cast to non-null type com.sun.management.ThreadMXBean");
         com.sun.management.ThreadMXBean bean = (com.sun.management.ThreadMXBean)var10000;
         $this$allocatedBytes_u24lambda_u2424 = (bean.isThreadAllocatedMemorySupported() && bean.isThreadAllocatedMemoryEnabled()
               ? bean.getThreadAllocatedBytes(Thread.currentThread().getId())
               : -1L);
      } catch (Throwable var5) {
         $this$allocatedBytes_u24lambda_u2424 = (ResultKt.createFailure(var5));
      }

      Long var8 = -1L;
      return ((Number)((($this$allocatedBytes_u24lambda_u2424) instanceof kotlin.Result.Failure) ? var8 : $this$allocatedBytes_u24lambda_u2424)).longValue();
   }

   private final Map<String, Integer> entityTypes() {
      ClientLevel var10000 = Minecraft.getInstance().level;
      if (var10000 == null) {
         return MapsKt.emptyMap();
      } else {
         ClientLevel level = var10000;
         HashMap counts = new HashMap();

         for (Entity entity : level.entitiesForRendering()) {
            String var20;
            label29: {
               ResourceLocation var10001 = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
               if (var10001 != null) {
                  var20 = var10001.toString();
                  if (var20 != null) {
                     break label29;
                  }
               }

               var20 = "?";
            }

            counts.merge(var20, 1, (_m0, _m1) -> ((Number)_m0).intValue() + ((Number)_m1).intValue());
         }

         Set var19 = counts.entrySet();
         Intrinsics.checkNotNullExpressionValue(var19, "<get-entries>(...)");
         Iterable $this$sortedByDescending$iv = var19;
         int $i$f$sortedByDescending = 0;
         $this$sortedByDescending$iv = CollectionsKt.take(
            CollectionsKt.sortedWith((Iterable<Entry<String, Integer>>)$this$sortedByDescending$iv, (a, b) -> Integer.compare(b.getValue(), a.getValue())), 25
         );
         $i$f$sortedByDescending = 0;
         int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$sortedByDescending$iv, 10)), 16);
         Map destination$iv$iv = new LinkedHashMap(capacity$iv);
         int $i$f$associateTo = 0;

         for (Object element$iv$iv : $this$sortedByDescending$iv) {
            Entry it = (Entry)element$iv$iv;
            int $i$a$_associate_PerfProbe$entityTypes$3 = 0;
            Pair var18 = TuplesKt.to(it.getKey(), it.getValue());
            destination$iv$iv.put(var18.getFirst(), var18.getSecond());
         }

         return destination$iv$iv;
      }
   }

   private final Map<String, Integer> entityCounts() {
      ClientLevel var10000 = Minecraft.getInstance().level;
      if (var10000 == null) {
         return MapsKt.emptyMap();
      } else {
         ClientLevel level = var10000;
         int vehicles = 0;
         int projectiles = 0;
         int other = 0;

         for (Entity entity : level.entitiesForRendering()) {
            if (entity instanceof VehicleEntity) {
               vehicles++;
            } else if (entity instanceof Projectile) {
               projectiles++;
            } else {
               other++;
            }
         }

         Pair[] var8 = new Pair[]{TuplesKt.to("vehicles", vehicles), TuplesKt.to("projectiles", projectiles), TuplesKt.to("other", other)};
         return MapsKt.linkedMapOf(var8);
      }
   }

   private static final void onClientTick$lambda$7(Component it) {
      Mod.LOGGER.info("BVP_PERF mcprof {}", it.getString());
   }

   private static final float finish$pct(float[] frames, double p) {
      return frames.length == 0 ? 0.0F : frames[RangesKt.coerceIn((int)(p * frames.length), 0, frames.length - 1)];
   }

   private static final Map<String, Object> frameBreakdown$band(int n, List<Integer> order, PerfProbe.Capture $active, double from, double to) {
      int a = RangesKt.coerceIn((int)(n * from), 0, n - 1);
      int b = RangesKt.coerceIn((int)(n * to), a + 1, n);
      List idx = order.subList(a, b);
      Pair[] accounted = new Pair[]{TuplesKt.to("frames", idx.size()), null};
      Iterable $this$map$iv = idx;
      String var27 = "frameMs";
      byte var26 = 1;
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         int destination$iv$ivx = ((Number)item$iv$iv).intValue();
         int $i$a$_map_PerfProbe$frameBreakdown$band$out$1 = 0;
         destination$iv$iv.add((double)$active.getFrames()[destination$iv$ivx]);
      }

      List var28 = (List)destination$iv$iv;
      accounted[var26] = TuplesKt.to(var27, CollectionsKt.averageOfDouble(var28));
      LinkedHashMap out = MapsKt.linkedMapOf(accounted);
      double accountedx = 0.0;

      for (int k = 0; k < 8; k++) {
         Iterable $this$map$ivx = idx;
         int $i$f$mapx = 0;
         var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
         int $i$f$mapTox = 0;

         for (Object item$iv$iv : $this$map$ivx) {
            int it = ((Number)item$iv$iv).intValue();
            int $i$a$_map_PerfProbe$frameBreakdown$band$mean$1 = 0;
            destination$iv$ivx.add((double)$active.getPhases()[it * 8 + k]);
         }

         double mean = CollectionsKt.averageOfDouble((List)destination$iv$ivx);
         Double var36 = mean;
         out.put(PHASE_NAMES.get(k), var36);
         switch (k) {
            case 0:
            case 4:
               accountedx += mean;
               break;
         }
      }

      Map var31 = out;
      String var32 = "otherMs";
      Object var10000 = out.get("frameMs");
      Intrinsics.checkNotNull(var10000, "null cannot be cast to non-null type kotlin.Double");
      Double var33 = (Double)var10000 - accountedx;
      var31.put(var32, var33);
      return out;
   }

   private static final Integer entityTypes$lambda$25(Function2 $tmp0, Object p0, Object p1) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Integer)$tmp0.invoke(p0, p1);
   }

   static {
      String[] var0 = new String[]{
         "clientTickMs", "ticks", "entityTickMs", "particleTickMs", "renderMs", "entitiesJoined", "meshPoolUploads", "meshPoolUploadMs"
      };
      PHASE_NAMES = CollectionsKt.listOf(var0);
   }

      private static final class Capture {
      @NotNull
      private final String label;
      private final double seconds;
      private final boolean batch;
      private final long startedNanos;
      @NotNull
      private final String startedUtc;
      @NotNull
      private float[] frames;
      @NotNull
      private float[] phases;
      private int count;
      private long lastFrame;
      private final long gcCount0;
      private final long gcMillis0;
      private final long allocated0;
      @NotNull
      private final Map<String, Integer> entities0;

      public Capture(@NotNull String label, double seconds, boolean batch) {
         super();
         Intrinsics.checkNotNullParameter(label, "label");
         this.label = label;
         this.seconds = seconds;
         this.batch = batch;
         this.startedNanos = System.nanoTime();
         String var10001 = Instant.now().toString();
         Intrinsics.checkNotNullExpressionValue(var10001, "toString(...)");
         this.startedUtc = var10001;
         this.frames = new float[4096];
         this.phases = new float[32768];
         this.lastFrame = Long.MIN_VALUE;
         this.gcCount0 = PerfProbe.INSTANCE.gcCount();
         this.gcMillis0 = PerfProbe.INSTANCE.gcMillis();
         this.allocated0 = PerfProbe.INSTANCE.allocatedBytes();
         this.entities0 = PerfProbe.INSTANCE.entityCounts();
      }

      @NotNull
      public final String getLabel() {
         return this.label;
      }

      public final double getSeconds() {
         return this.seconds;
      }

      public final boolean getBatch() {
         return this.batch;
      }

      public final long getStartedNanos() {
         return this.startedNanos;
      }

      @NotNull
      public final String getStartedUtc() {
         return this.startedUtc;
      }

      @NotNull
      public final float[] getFrames() {
         return this.frames;
      }

      public final void setFrames(@NotNull float[] var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.frames = var1;
      }

      @NotNull
      public final float[] getPhases() {
         return this.phases;
      }

      public final void setPhases(@NotNull float[] var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.phases = var1;
      }

      public final int getCount() {
         return this.count;
      }

      public final void setCount(int var1) {
         this.count = var1;
      }

      public final long getLastFrame() {
         return this.lastFrame;
      }

      public final void setLastFrame(long var1) {
         this.lastFrame = var1;
      }

      public final long getGcCount0() {
         return this.gcCount0;
      }

      public final long getGcMillis0() {
         return this.gcMillis0;
      }

      public final long getAllocated0() {
         return this.allocated0;
      }

      @NotNull
      public final Map<String, Integer> getEntities0() {
         return this.entities0;
      }

      public final void add(float ms) {
         if (this.count == this.frames.length) {
            float[] var10001 = Arrays.copyOf(this.frames, this.frames.length * 2);
            Intrinsics.checkNotNullExpressionValue(var10001, "copyOf(...)");
            this.frames = var10001;
            var10001 = Arrays.copyOf(this.phases, this.frames.length * 8);
            Intrinsics.checkNotNullExpressionValue(var10001, "copyOf(...)");
            this.phases = var10001;
         }

         int at = this.count * 8;
         this.phases[at] = (float)FramePhases.tickNanos / 1000000.0F;
         this.phases[at + 1] = FramePhases.ticks;
         this.phases[at + 2] = (float)FramePhases.entitiesNanos / 1000000.0F;
         this.phases[at + 3] = (float)FramePhases.particlesNanos / 1000000.0F;
         this.phases[at + 4] = (float)FramePhases.renderNanos / 1000000.0F;
         this.phases[at + 5] = FramePhases.joins;
         this.phases[at + 6] = FramePhases.meshUploads;
         this.phases[at + 7] = (float)FramePhases.meshUploadNanos / 1000000.0F;
         float[] var10000 = this.frames;
         int var3 = this.count++;
         var10000[var3] = ms;
      }
   }
}
