package com.atsuishio.superbwarfare.client.renderer;

import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleCopies;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleDiagnostics;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleStore;
import com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts;
import com.atsuishio.superbwarfare.client.FarEffectsClient;
import com.atsuishio.superbwarfare.client.FarTerrainClient;
import com.atsuishio.superbwarfare.client.FarVehicleClient;
import com.atsuishio.superbwarfare.compat.dh.DhFarVehicleRenderer;
import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import com.atsuishio.superbwarfare.config.client.FarVehicleRenderConfig;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import kotlin.Triple;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.RenderTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class FarVehicleRenderer {
   @NotNull
   public static final FarVehicleRenderer INSTANCE = new FarVehicleRenderer();
   private static final Logger logger = LoggerFactory.getLogger(FarVehicleRenderer.class);
   private static final Set<VehicleEntity> drawn = Collections.newSetFromMap(new IdentityHashMap<>());
   private static boolean rendering;
   private static float activeVanillaFogStart = Float.NaN;

   private FarVehicleRenderer() {
   }

   @JvmStatic
   @NotNull
   public static final Runnable beginSensorPass() {
      Set var10000 = drawn;
      Intrinsics.checkNotNullExpressionValue(drawn, "drawn");
      List previous = CollectionsKt.toList(var10000);
      boolean wasRendering = rendering;
      float fog = activeVanillaFogStart;
      drawn.clear();
      return () -> FarVehicleRenderer.beginSensorPass$lambda$0(previous, wasRendering, fog);
   }

   @JvmStatic
   public static final float vanillaFogStartForVehicle() {
      return activeVanillaFogStart;
   }

   @Nullable
   public final FarVehicleRenderer.VehicleFog beginVehicleFog(@NotNull VehicleEntity vehicle, @NotNull MultiBufferSource source) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(source, "source");
      if (!rendering && (Boolean)FarVehicleRenderConfig.ENABLED.get() && FarTerrainClient.ready()) {
         Minecraft mc = Minecraft.getInstance();
         if (vehicle.level() == mc.level
            && source == mc.renderBuffers().bufferSource()
            && source instanceof BufferSource
            && mc.gameRenderer.getMainCamera().getFluidInCamera() == FogType.NONE
            && (mc.player != null ? !mc.player.hasEffect(MobEffects.BLINDNESS) : true)
            && (mc.player != null ? !mc.player.hasEffect(MobEffects.DARKNESS) : true)) {
            FarVehicleRenderer.VehicleFog old = new FarVehicleRenderer.VehicleFog(
               RenderSystem.getShaderFogStart(), RenderSystem.getShaderFogEnd(), (BufferSource)source
            );
            ((BufferSource)source).endBatch();
            int range = FarTerrainClient.renderRadius();
            RenderSystem.setShaderFogStart(Math.max(old.getStart(), (float)range));
            RenderSystem.setShaderFogEnd(Math.max(old.getEnd(), range + 512.0F));
            activeVanillaFogStart = old.getStart();
            return old;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public final void endVehicleFog(@Nullable FarVehicleRenderer.VehicleFog state) {
      if (state != null) {
         activeVanillaFogStart = Float.NaN;

         try {
            state.getBuffers().endBatch();
         } finally {
            RenderSystem.setShaderFogStart(state.getStart());
            RenderSystem.setShaderFogEnd(state.getEnd());
         }
      }
   }

   public final void markDrawn(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!rendering) {
         drawn.add(vehicle);
         FarVehicleDiagnostics.INSTANCE.visibility(vehicle, "DRAWN_NATIVE");
      }
   }

   @SubscribeEvent
   public static void __sub_start_1(@NotNull RenderTickEvent event) {
      INSTANCE.start(event);
   }

   public final void start(@NotNull RenderTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.START) {
         drawn.clear();
      }
   }

   @SubscribeEvent
   public static void __sub_render_2(@NotNull RenderLevelStageEvent event) {
      INSTANCE.render(event);
   }

   public final void render(@NotNull RenderLevelStageEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (Intrinsics.areEqual(event.getStage(), Stage.AFTER_ENTITIES)) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null) {
            ClientLevel level = mc.level;
            ClientLevel vehicleLevel = FarVehicleRenderConfig.ENABLED.get() ? FarVehicleClient.INSTANCE.currentLevel() : null;
            boolean vehicles = vehicleLevel == level && (FarTerrainClient.ready() || DhFarVehicleRenderer.isAvailable());
            if (!vehicles && ClientProjectileTerrainImpacts.projectionRadius() == 0) {
               if (vehicleLevel != null) {
                  FarVehicleDiagnostics.renderPass$default(
                     FarVehicleDiagnostics.INSTANCE,
                     level.getGameTime(),
                     FarVehicleClient.INSTANCE.getStore().values().size(),
                     0,
                     0,
                     FarTerrainClient.radius(),
                     "SESSION_PENDING",
                     0,
                     64,
                     null
                  );
               }
            } else {
               Camera camera = event.getCamera();
               if (camera.getFluidInCamera() == FogType.NONE
                  && (mc.player != null ? !mc.player.hasEffect(MobEffects.BLINDNESS) : true)
                  && (mc.player != null ? !mc.player.hasEffect(MobEffects.DARKNESS) : true)) {
                  int range = FarEffectsClient.renderRadius();
                  Vec3 origin = camera.getPosition();
                  List var10000;
                  if (!vehicles) {
                     var10000 = CollectionsKt.emptyList();
                  } else {
                     Sequence<FarVehicleStore.Entry> effects = CollectionsKt.asSequence(FarVehicleClient.INSTANCE.getStore().values());
                     int $i$f$sortedBy = 0;
                     var10000 = SequencesKt.toList(SequencesKt.sortedWith(effects, java.util.Comparator.comparingDouble(it -> it.getCurrent().distanceSquared(origin.x, origin.y, origin.z))));
                  }

                  List entries = var10000;
                  FarEffectsClient.Frame effects = FarEffectsClient.INSTANCE.frame();
                  if (entries.isEmpty() && effects.isEmpty()) {
                     if (vehicles) {
                        FarTerrainClient.INSTANCE.prioritize(CollectionsKt.emptyList());
                     }

                     FarVehicleDiagnostics.renderPass$default(FarVehicleDiagnostics.INSTANCE, level.getGameTime(), 0, 0, 0, range, "EMPTY_FRAME", 0, 64, null);
                  } else {
                     Iterable $this$mapNotNull$iv = entries;
                     int $i$f$mapNotNull = 0;
                     var destination$iv$iv = new ArrayList();
                     int $i$f$mapNotNullTo = 0;
                     int $i$f$forEach = 0;

                     for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
                        int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
                        FarVehicleStore.Entry entry = (FarVehicleStore.Entry)element$iv$iv$iv;
                        int $i$a$_mapNotNull_FarVehicleRenderer$render$resolved$1 = 0;

                        Triple vehicle;
                        try {
                           Object var99 = null;
                           label624: {
                              VehicleEntity var97 = FarVehicleClient.INSTANCE.resolve(entry, event.getPartialTick());
                              if (var97 != null) {
                                 VehicleEntity $i$f$filter = var97;
                                 int $i$a$_takeIf_FarVehicleRenderer$render$resolved$1$1 = 0;
                                 VehicleEntity var98 = !drawn.contains($i$f$filter) ? $i$f$filter : null;
                                 if (var98 != null) {
                                    VehicleEntity it = var98;
                                    $i$a$_takeIf_FarVehicleRenderer$render$resolved$1$1 = 0;
                                    var99 = new Triple(entry, it, FarVehicleClient.INSTANCE.renderBounds(it, event.getPartialTick()));
                                    break label624;
                                 }
                              }

                              var99 = null;
                           }

                           vehicle = ((Triple)var99);
                        } catch (RuntimeException var70) {
                           FarVehicleClient.INSTANCE.renderFailed(entry.getCurrent().getType());
                           logger.warn("Disabling far rendering for vehicle type {} until reload", entry.getCurrent().getType(), var70);
                           vehicle = null;
                        }

                        if (vehicle != null) {
                           int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                           destination$iv$iv.add(vehicle);
                        }
                     }

                     List resolved = (List)destination$iv$iv;
                     Matrix4f oldProjection = new Matrix4f((Matrix4fc)RenderSystem.getProjectionMatrix());
                     Frustum frustum = new Frustum(event.getPoseStack().last().pose(), oldProjection);
                     frustum.prepare(origin.x, origin.y, origin.z);
                     if (vehicles) {
                        FarTerrainClient.INSTANCE.prioritize(CollectionsKt.emptyList());
                     }

                     VertexSorting sorting = RenderSystem.getVertexSorting();
                     Matrix4f projection = oldProjection;
                     float oldFogStart = RenderSystem.getShaderFogStart();
                     float oldFogEnd = RenderSystem.getShaderFogEnd();
                     float previousVehicleFogStart = activeVanillaFogStart;
                     BufferSource buffers = mc.renderBuffers().bufferSource();
                     buffers.endBatch();
                     int count = 0;
                     int copyCount = 0;
                     String drawGate = "DRAW_ATTEMPTED";
                     rendering = true;
                     activeVanillaFogStart = oldFogStart;

                     try {
                        RenderSystem.setProjectionMatrix(projection, sorting);
                        RenderSystem.setShaderFogStart(Math.max(oldFogStart, (float)range));
                        RenderSystem.setShaderFogEnd(Math.max(oldFogEnd, range + 512.0F));
                        Iterable $this$filter$iv = resolved;
                        int $i$f$filter = 0;
                        var destination$iv$ivx = new ArrayList();
                        int $i$f$filterTo = 0;

                        for (Object element$iv$iv : $this$filter$iv) {
                           Triple var94 = (Triple)element$iv$iv;
                           int $i$a$_filter_FarVehicleRenderer$render$visible$1 = 0;
                           FarVehicleStore.Entry entry = (FarVehicleStore.Entry)var94.component1();
                           VehicleEntity vehiclex = (VehicleEntity)var94.component2();
                           AABB bounds = (AABB)var94.component3();

                           boolean renderer;
                           try {
                              boolean var100;
                              if (!drawn.contains(vehiclex) && !DhFarVehicleRenderer.isRenderedInDh(vehiclex) && !vehiclex.isRemoved() && !vehiclex.isInvisible() && frustum.isVisible(bounds.inflate(16.0))) {
                                 EntityRenderer rendererx = mc.getEntityRenderDispatcher().getRenderer(vehiclex);
                                 var100 = FarVehicleCopies.isCopy(vehiclex)
                                    || rendererx instanceof VehicleRenderer
                                    || FarTerrainClient.deferNative(vehiclex)
                                    || !rendererx.shouldRender(vehiclex, event.getFrustum(), origin.x, origin.y, origin.z);
                              } else {
                                 var100 = false;
                              }

                              renderer = var100;
                           } catch (RuntimeException var68) {
                              FarVehicleClient.INSTANCE.renderFailed(entry.getCurrent().getType());
                              logger.warn("Disabling far rendering for vehicle type {} until reload", entry.getCurrent().getType(), var68);
                              renderer = false;
                           }

                           if (renderer) {
                              destination$iv$ivx.add(element$iv$iv);
                           }
                        }

                        List visible = (List)destination$iv$ivx;
                        Collection var10001 = visible;
                        Object var10002 = FarVehicleRenderConfig.MAX_VEHICLES.get();
                        Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");

                        for (Object _ordObj : this.drawOrder$superbwarfare(var10001, ((Number)var10002).intValue(), _a0 -> FarVehicleRenderer.render$lambda$6(origin, ((Triple)_a0)))) {
                           Triple var86 = (Triple)_ordObj;
                           FarVehicleStore.Entry entry = (FarVehicleStore.Entry)var86.component1();
                           VehicleEntity vehiclex = (VehicleEntity)var86.component2();

                           try {
                              Vec3 position = vehiclex.getLegacyInterpolatedPosition(event.getPartialTick());
                              EntityRenderer rendererx = mc.getEntityRenderDispatcher().getRenderer(vehiclex);
                              int light = rendererx.getPackedLightCoords(vehiclex, event.getPartialTick());
                              event.getPoseStack().pushPose();

                              try {
                                 event.getPoseStack().translate(position.x - origin.x, position.y - origin.y, position.z - origin.z);
                                 rendererx.render(
                                    vehiclex,
                                    vehiclex.getYaw(event.getPartialTick()),
                                    event.getPartialTick(),
                                    event.getPoseStack(),
                                    (MultiBufferSource)buffers,
                                    light
                                 );
                                 count++;
                                 FarVehicleDiagnostics.INSTANCE.visibility(vehiclex, "DRAWN_FAR");
                                 if (FarVehicleCopies.isCopy(vehiclex)) {
                                    copyCount++;
                                 }
                              } finally {
                                 event.getPoseStack().popPose();
                              }
                           } catch (RuntimeException var67) {
                              FarVehicleClient.INSTANCE.renderFailed(entry.getCurrent().getType());
                              logger.warn("Disabling far rendering for vehicle type {} until reload", entry.getCurrent().getType(), var67);
                           }
                        }

                        FarEffectsClient.INSTANCE.render(effects, event, projection);
                     } finally {
                        try {
                           buffers.endBatch();
                        } finally {
                           RenderSystem.setProjectionMatrix(oldProjection, sorting);
                           RenderSystem.setShaderFogStart(oldFogStart);
                           RenderSystem.setShaderFogEnd(oldFogEnd);
                           activeVanillaFogStart = previousVehicleFogStart;
                           rendering = false;
                           FarVehicleDiagnostics.INSTANCE.renderPass(level.getGameTime(), entries.size(), count, copyCount, range, drawGate, 0);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @NotNull
   public final <T> List<T> drawOrder$superbwarfare(@NotNull Collection<? extends T> visible, int limit, @NotNull Function1<? super T, Double> distanceSquared) {
      Intrinsics.checkNotNullParameter(visible, "visible");
      Intrinsics.checkNotNullParameter(distanceSquared, "distanceSquared");
      Iterable $this$sortedBy$iv = visible;
      int $i$f$sortedBy = 0;
      return CollectionsKt.asReversed(
         CollectionsKt.take(
            CollectionsKt.sortedWith($this$sortedBy$iv, (java.util.Comparator<T>)(_a, _b) -> kotlin.comparisons.ComparisonsKt.compareValues((Comparable)distanceSquared.invoke(_a), (Comparable)distanceSquared.invoke(_b))),
            RangesKt.coerceAtLeast(limit, 0)
         )
      );
   }

   @Nullable
   public final Matrix4f extendedProjection$superbwarfare(@NotNull Matrix4f original, float far) {
      Intrinsics.checkNotNullParameter(original, "original");
      float near = original.m32() / (original.m22() - 1.0F);
      return !Float.isInfinite(near) && !Float.isNaN(near) && !(near <= 0.0F) && !Float.isInfinite(far) && !Float.isNaN(far) && !(far <= near)
         ? new Matrix4f((Matrix4fc)original).m22(-(far + near) / (far - near)).m32(-(2.0F * far * near) / (far - near))
         : null;
   }

   private static final void beginSensorPass$lambda$0(List $previous, boolean $wasRendering, float $fog) {
      Intrinsics.checkNotNullParameter($previous, "$previous");
      drawn.clear();
      drawn.addAll($previous);
      rendering = $wasRendering;
      activeVanillaFogStart = $fog;
   }

   private static final double render$lambda$6(Vec3 $origin, Triple it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return ((AABB)it.getThird()).getCenter().distanceToSqr($origin);
   }

      public static final class VehicleFog {
      private final float start;
      private final float end;
      @NotNull
      private final BufferSource buffers;

      public VehicleFog(float start, float end, @NotNull BufferSource buffers) {
         super();
         Intrinsics.checkNotNullParameter(buffers, "buffers");
         this.start = start;
         this.end = end;
         this.buffers = buffers;
      }

      public final float getStart() {
         return this.start;
      }

      public final float getEnd() {
         return this.end;
      }

      @NotNull
      public final BufferSource getBuffers() {
         return this.buffers;
      }

      public final float component1() {
         return this.start;
      }

      public final float component2() {
         return this.end;
      }

      @NotNull
      public final BufferSource component3() {
         return this.buffers;
      }

      @NotNull
      public final FarVehicleRenderer.VehicleFog copy(float start, float end, @NotNull BufferSource buffers) {
         Intrinsics.checkNotNullParameter(buffers, "buffers");
         return new FarVehicleRenderer.VehicleFog(start, end, buffers);
      }

      // $VF: synthetic method
      public static FarVehicleRenderer.VehicleFog copy$default(
         FarVehicleRenderer.VehicleFog var0, float var1, float var2, BufferSource var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.start;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.end;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.buffers;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "VehicleFog(start=" + this.start + ", end=" + this.end + ", buffers=" + this.buffers + ")";
      }

      @Override
      public int hashCode() {
         int result = Float.hashCode(this.start);
         result = result * 31 + Float.hashCode(this.end);
         return result * 31 + this.buffers.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FarVehicleRenderer.VehicleFog var2)) {
            return false;
         } else if (Float.compare(this.start, var2.start) != 0) {
            return false;
         } else {
            return Float.compare(this.end, var2.end) != 0 ? false : Intrinsics.areEqual(this.buffers, var2.buffers);
         }
      }
   }
}
