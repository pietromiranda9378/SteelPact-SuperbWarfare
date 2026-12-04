package com.atsuishio.superbwarfare.client.flightdisplay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.config.client.BvpSettingsConfig;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource;
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.lwjgl.opengl.GL11;

public final class CockpitGauges {
   @NotNull
   public static final CockpitGauges INSTANCE = new CockpitGauges();
   @NotNull
   private static final Logger LOGGER = Mod.LOGGER;
   @NotNull
   private static final ResourceLocation ATLAS = Mod.Companion.loc("dynamic/cockpit_gauges");
   @NotNull
   private static final ResourceLocation CASE_TEXTURE = Mod.Companion.loc("textures/misc/flight_display_housing.png");
   private static final int GRID = 9;
   private static final int SIZE = 2304;
   @NotNull
   private static final List<GaugePainter.Kind> LIVE;
   @Nullable
   private static RenderTarget atlas;
   private static boolean staticPainted;
   private static boolean staticRequested;
   private static int liveVehicleId;
   @NotNull
   private static final HashSet<GaugePainter.Kind> liveKinds;
   private static int liveSeat;
   private static boolean failed;
   private static boolean logged;
   private static long lastLivePaint;
   @NotNull
   private static final IdentityFitCache<DefaultVehicleResource.CockpitGaugesResource.Gauge, CockpitGauges.Dial> dials;
   private static final int SEGMENTS = 16;
   private static final int STATIC_SEGMENTS = 12;
   private static final float RIM = 0.16F;
   private static final float PROUD = 0.006F;

   private CockpitGauges() {
   }

   private final int liveCell(GaugePainter.Kind kind) {
      return LIVE.indexOf(kind);
   }

   private final int stillCell(GaugePainter.Kind kind, GaugePainter.Style style) {
      return LIVE.size() + style.ordinal() * GaugePainter.Kind.values().length + kind.ordinal();
   }

   private final GaugePainter.Style styleOf(VehicleEntity vehicle) {
      return GaugePainter.Style.Companion.of(VehicleResource.getDefault(vehicle).getId().toString());
   }

   public final void resetResources() {
      dials.clear();
      RenderTarget old = atlas;
      atlas = null;
      staticPainted = false;
      staticRequested = false;
      liveVehicleId = -1;
      liveSeat = -1;
      liveKinds.clear();
      failed = false;
      lastLivePaint = 0L;
      GaugePainter.INSTANCE.resetPeaks();
      if (old != null) {
         RenderSystem.assertOnRenderThread();

         try {
            Minecraft.getInstance().textureManager.release(ATLAS);
         } finally {
            old.destroyBuffers();
         }
      }
   }

   public final void renderTick(float partialTick) {
      if (!failed) {
         if (staticRequested && !staticPainted) {
            try {
               RenderTarget var10000 = atlas;
               if (atlas == null) {
                  RenderTarget gauges = this.create();
                  int $i$a$_also_CockpitGauges$renderTick$target$1 = 0;
                  atlas = gauges;
                  var10000 = gauges;
               }

               RenderTarget target = var10000;
               this.paint(target, true, CockpitGauges::renderTick$lambda$4);
               staticPainted = true;
               LOGGER.info("Cockpit gauge faces painted");
            } catch (Throwable var23) {
               failed = true;
               LOGGER.error("Cockpit gauges failed; disabled for this session", var23);
               return;
            }
         }

         if (BvpSettingsConfig.instrumentsStatic()) {
            liveVehicleId = -1;
         } else {
            Minecraft mc = Minecraft.getInstance();
            Entity seat = mc.player != null ? mc.player.getVehicle() : null;
            VehicleEntity var48 = seat instanceof VehicleEntity ? (VehicleEntity)seat : null;
            if ((seat instanceof VehicleEntity ? (VehicleEntity)seat : null) == null) {
               CockpitGauges $this$renderTick_u24lambda_u245 = this;
               int $i$a$_run_CockpitGauges$renderTick$vehicle$1 = 0;
               liveVehicleId = -1;
            } else {
               VehicleEntity vehicle = var48;
               DefaultVehicleResource.CockpitGaugesResource.Gauge[] var49 = this.gauges(vehicle);
               if (var49 == null) {
                  CockpitGauges $this$renderTick_u24lambda_u246 = this;
                  int $i$a$_run_CockpitGauges$renderTick$gauges$1 = 0;
                  liveVehicleId = -1;
               } else {
                  DefaultVehicleResource.CockpitGaugesResource.Gauge[] gauges = var49;
                  if (!vehicle.isWreck() && staticPainted) {
                     int seatx = FlightDisplayState.Companion.crewSeat(vehicle);
                     int $i$f$filter = 0;
                     DefaultVehicleResource.CockpitGaugesResource.Gauge[] state = gauges;
                     var destination$iv$iv = new ArrayList();
                     int $i$f$filterTo = 0;
                     int $this$forEach$iv$iv$iv = 0;

                     for (int element$iv$iv = gauges.length; $this$forEach$iv$iv$iv < element$iv$iv; $this$forEach$iv$iv$iv++) {
                        Object element$iv$ivx = state[$this$forEach$iv$iv$iv];
                        int $i$a$_filter_CockpitGauges$renderTick$kinds$1 = 0;
                        if (((DefaultVehicleResource.CockpitGaugesResource.Gauge)element$iv$ivx).seat == seatx) {
                           destination$iv$iv.add(element$iv$ivx);
                        }
                     }

                     var now = (Iterable & List)destination$iv$iv;
                     $i$f$filter = 0;
                     destination$iv$iv = new ArrayList();
                     $i$f$filterTo = 0;
                     int $i$f$forEach = 0;

                     for (Object element$iv$iv$iv : now) {
                        int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
                        DefaultVehicleResource.CockpitGaugesResource.Gauge it = (DefaultVehicleResource.CockpitGaugesResource.Gauge)element$iv$iv$iv;
                        int $i$a$_mapNotNull_CockpitGauges$renderTick$kinds$2 = 0;
                        GaugePainter.Kind var50 = GaugePainter.Kind.Companion.of(it.kind);
                        if (var50 != null) {
                           Object it$iv$iv = var50;
                           int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                           destination$iv$iv.add(it$iv$iv);
                        }
                     }

                     now = (Iterable & List)destination$iv$iv;
                     $i$f$filter = 0;
                     destination$iv$iv = new ArrayList();
                     $i$f$filterTo = 0;

                     for (Object element$iv$ivx : now) {
                        GaugePainter.Kind it = (GaugePainter.Kind)element$iv$ivx;
                        int $i$a$_filter_CockpitGauges$renderTick$kinds$3 = 0;
                        if (it.getLive()) {
                           destination$iv$iv.add(element$iv$ivx);
                        }
                     }

                     Set kinds = CollectionsKt.toSet((Iterable & List)destination$iv$iv);
                     if (kinds.isEmpty()) {
                        liveVehicleId = -1;
                     } else {
                        long nowx = System.nanoTime();
                        if (liveVehicleId != vehicle.getId()
                           || liveSeat != seatx
                           || !Intrinsics.areEqual(kinds, liveKinds)
                           || nowx - lastLivePaint >= 50000000L) {
                           lastLivePaint = nowx;
                           FlightDisplayState var51 = FlightDisplayState.Companion.sample(vehicle, partialTick);
                           if (var51 != null) {
                              FlightDisplayState statex = var51;
                              RwrDisplayState rwr = kinds.contains(GaugePainter.Kind.RWR)
                                 ? RwrDisplayState.Companion.sample(vehicle, partialTick)
                                 : RwrDisplayState.STILL;
                              if (liveVehicleId != vehicle.getId()) {
                                 GaugePainter.INSTANCE.resetPeaks();
                              }

                              try {
                                 if (atlas == null) {
                                    return;
                                 }

                                 this.paint(atlas, false, _a0 -> CockpitGauges.renderTick$lambda$11(vehicle, kinds, state, rwr, _a0));
                                 liveKinds.clear();
                                 liveKinds.addAll(kinds);
                                 liveVehicleId = vehicle.getId();
                                 liveSeat = seatx;
                                 if (!logged) {
                                    logged = true;
                                    LOGGER.info("Live cockpit gauges active for {}: {}", VehicleResource.getDefault(vehicle).getId(), kinds);
                                 }
                              } catch (Throwable var22) {
                                 failed = true;
                                 LOGGER.error("Cockpit gauges failed; disabled for this session", var22);
                              }
                           }
                        }
                     }
                  } else {
                     liveVehicleId = -1;
                  }
               }
            }
         }
      }
   }

   private final DefaultVehicleResource.CockpitGaugesResource.Gauge[] gauges(VehicleEntity vehicle) {
      DefaultVehicleResource.CockpitGaugesResource var10000 = VehicleResource.getDefault(vehicle).getCockpitGauges();
      if (var10000 == null) {
         return null;
      } else {
         DefaultVehicleResource.CockpitGaugesResource resource = var10000;
         if (!Intrinsics.areEqual(resource.frame, "VEHICLE_LOCAL_BLOCKS")) {
            return null;
         } else {
            DefaultVehicleResource.CockpitGaugesResource.Gauge[] var6;
            if (resource.gauges != null) {
               DefaultVehicleResource.CockpitGaugesResource.Gauge[] var3 = resource.gauges;
               int $i$a$_takeIf_CockpitGauges$gauges$1 = 0;
               var6 = var3.length != 0 ? var3 : null;
            } else {
               var6 = null;
            }

            return var6;
         }
      }
   }

   public final void render(@NotNull VehicleEntity vehicle, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffers, int packedLight) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(buffers, "buffers");
      if (!failed) {
         DefaultVehicleResource.CockpitGaugesResource.Gauge[] var10000 = this.gauges(vehicle);
         if (var10000 != null) {
            DefaultVehicleResource.CockpitGaugesResource.Gauge[] list = var10000;
            if (!staticPainted) {
               staticRequested = true;
            } else {
               boolean var24 = false;
               label76: {
                  if (liveVehicleId == vehicle.getId()) {
                     LocalPlayer var23 = Minecraft.getInstance().player;
                     if ((var23 != null ? var23.getVehicle() : null) == vehicle) {
                        var24 = true;
                        break label76;
                     }
                  }

                  var24 = false;
               }

               boolean isLive = var24;
               Pose pose = poseStack.last();
               VertexConsumer faces = buffers.getBuffer(RenderType.text(ATLAS));
               GaugePainter.Style style = this.styleOf(vehicle);
               boolean lean = BvpSettingsConfig.instrumentsStatic();
               int segments = lean ? 12 : 16;
               int var12 = 0;

               for (int var13 = list.length; var12 < var13; var12++) {
                  DefaultVehicleResource.CockpitGaugesResource.Gauge gauge = list[var12];
                  GaugePainter.Kind var25 = GaugePainter.Kind.Companion.of(gauge.kind);
                  if (var25 != null) {
                     GaugePainter.Kind kind = var25;
                     CockpitGauges.Dial var26 = dials.get(gauge);
                     if (var26 != null) {
                        CockpitGauges.Dial dial = var26;
                        int cell = isLive && gauge.seat == liveSeat && liveKinds.contains(kind) ? this.liveCell(kind) : this.stillCell(kind, style);
                        Intrinsics.checkNotNull(faces);
                        Matrix4f var10002 = pose.pose();
                        Intrinsics.checkNotNullExpressionValue(var10002, "pose(...)");
                        this.face(faces, var10002, dial, cell, segments);
                     }
                  }
               }

               VertexConsumer caseConsumer = buffers.getBuffer(RenderType.entityCutoutNoCull(CASE_TEXTURE));
               int var19 = 0;

               for (int var20 = list.length; var19 < var20; var19++) {
                  DefaultVehicleResource.CockpitGaugesResource.Gauge gauge = list[var19];
                  if (GaugePainter.Kind.Companion.of(gauge.kind) != null) {
                     CockpitGauges.Dial var27 = dials.get(gauge);
                     if (var27 != null) {
                        CockpitGauges.Dial dial = var27;
                        Intrinsics.checkNotNull(caseConsumer);
                        Intrinsics.checkNotNull(pose);
                        this.renderCase(caseConsumer, pose, dial, packedLight, segments, !lean);
                     }
                  }
               }
            }
         }
      }
   }

   private final void face(VertexConsumer consumer, Matrix4f matrix, CockpitGauges.Dial d, int cell, int segments) {
      float u0 = (float)(cell % 9) / 9;
      float v0 = (float)(cell / 9) / 9;
      float du = 0.11111111F;
      float r = d.getRadius();
      float lift = 0.001F;

      for (int k = 0; k < segments; k++) {
         double a0 = k * 2 * Math.PI / segments;
         double a1 = (k + 1) * 2 * Math.PI / segments;
         float x0 = (float)(Math.cos(a0) * r);
         float y0 = (float)(Math.sin(a0) * r);
         float x1 = (float)(Math.cos(a1) * r);
         float y1 = (float)(Math.sin(a1) * r);
         face$emit(d, lift, u0, r, du, v0, consumer, matrix, 0.0F, 0.0F);
         face$emit(d, lift, u0, r, du, v0, consumer, matrix, x0, y0);
         face$emit(d, lift, u0, r, du, v0, consumer, matrix, x1, y1);
         face$emit(d, lift, u0, r, du, v0, consumer, matrix, 0.0F, 0.0F);
         face$emit(d, lift, u0, r, du, v0, consumer, matrix, 0.0F, 0.0F);
         face$emit(d, lift, u0, r, du, v0, consumer, matrix, x1, y1);
         face$emit(d, lift, u0, r, du, v0, consumer, matrix, x0, y0);
         face$emit(d, lift, u0, r, du, v0, consumer, matrix, 0.0F, 0.0F);
      }
   }

   private final void renderCase(VertexConsumer consumer, Pose pose, CockpitGauges.Dial d, int light, int segments, boolean walls) {
      float r = d.getRadius();
      float outer = r * 1.16F;

      for (int k = 0; k < segments; k++) {
         double a0 = k * 2 * Math.PI / segments;
         double a1 = (k + 1) * 2 * Math.PI / segments;
         float c0 = (float)Math.cos(a0);
         float s0 = (float)Math.sin(a0);
         float c1 = (float)Math.cos(a1);
         float s1 = (float)Math.sin(a1);
         this.quad(
            consumer,
            pose,
            d.point(c0 * r, s0 * r, -0.006F),
            d.point(c0 * outer, s0 * outer, -0.006F),
            d.point(c1 * outer, s1 * outer, -0.006F),
            d.point(c1 * r, s1 * r, -0.006F),
            new Vector3f((Vector3fc)d.getNormal()),
            light,
            0.1F
         );
         if (walls) {
            Vector3f nIn = new Vector3f((Vector3fc)d.getRight()).mul(-(c0 + c1) / 2).add((Vector3fc)new Vector3f((Vector3fc)d.getUp()).mul(-(s0 + s1) / 2));
            Vector3f var10003 = d.point(c0 * r, s0 * r, -0.006F);
            Vector3f var10004 = d.point(c1 * r, s1 * r, -0.006F);
            Vector3f var10005 = d.point(c1 * r, s1 * r, 0.0F);
            Vector3f var10006 = d.point(c0 * r, s0 * r, 0.0F);
            Intrinsics.checkNotNull(nIn);
            this.quad(consumer, pose, var10003, var10004, var10005, var10006, nIn, light, 0.06F);
            Vector3f nOut = new Vector3f((Vector3fc)nIn).negate();
            var10003 = d.point(c0 * outer, s0 * outer, -0.006F);
            var10004 = d.point(c0 * outer, s0 * outer, d.getDepth());
            var10005 = d.point(c1 * outer, s1 * outer, d.getDepth());
            var10006 = d.point(c1 * outer, s1 * outer, -0.006F);
            Intrinsics.checkNotNull(nOut);
            this.quad(consumer, pose, var10003, var10004, var10005, var10006, nOut, light, 0.09F);
         }
      }
   }

   private final void quad(VertexConsumer consumer, Pose pose, Vector3f a, Vector3f b, Vector3f c, Vector3f e, Vector3f normal, int light, float grey) {
      Vector3f n = pose.normal().transform(new Vector3f((Vector3fc)normal).normalize());
      float[][] g = new float[4][];
      float[] var13 = new float[]{0.0F, 0.0F};
      g[0] = var13;
      var13 = new float[]{0.0F, 1.0F};
      g[1] = var13;
      var13 = new float[]{1.0F, 1.0F};
      g[2] = var13;
      var13 = new float[]{1.0F, 0.0F};
      g[3] = var13;
      float[][] uv = g;
      int gx = RangesKt.coerceIn((int)(grey * 255 / 0.2F), 0, 255);
      Vector3f[] var14 = new Vector3f[]{a, b, c, e};
      Vector3f[] var22 = var14;
      int var23 = 0;

      for (int var15 = var14.length; var23 < var15; var23++) {
         Vector3f p = var22[var23];
         consumer.vertex(pose.pose(), p.x, p.y, p.z)
            .color(gx, gx, gx, 255)
            .uv(uv[var23][0], uv[var23][1])
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(light)
            .normal(n.x, n.y, n.z)
            .endVertex();
      }
   }

   private final RenderTarget create() {
      TextureTarget target = new TextureTarget(2304, 2304, false, Minecraft.ON_OSX);
      target.setClearColor(0.0F, 0.0F, 0.0F, 1.0F);
      target.setFilterMode(9729);
      Minecraft.getInstance().textureManager.register(ATLAS, new CockpitGauges.TargetTexture((RenderTarget)target));
      return (RenderTarget)target;
   }

   private final void cell(GuiGraphics g, int index, Function0<Unit> body) {
      int $i$f$cell = 0;
      int x = index % 9 * 256;
      int y = index / 9 * 256;
      RenderSystem.enableScissor(x, 2304 - y - 256, 256, 256);
      g.pose().pushPose();
      g.pose().translate(x, y, 0.0F);
      g.fill(0, 0, 256, 256, -16777216);
      body.invoke();
      g.flush();
      g.pose().popPose();
      RenderSystem.disableScissor();
   }

   private final void paint(RenderTarget target, boolean clear, Function1<? super GuiGraphics, Unit> body) {
      Minecraft mc = Minecraft.getInstance();
      RenderSystem.assertOnRenderThread();
      RenderSystem.backupProjectionMatrix();
      PoseStack modelView = RenderSystem.getModelViewStack();
      modelView.pushPose();
      boolean previousScissor = GL11.glIsEnabled(3089);

      try {
         if (clear) {
            target.clear(Minecraft.ON_OSX);
         }

         target.bindWrite(true);
         RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0.0F, 2304.0F, 2304.0F, 0.0F, 1000.0F, 3000.0F), VertexSorting.ORTHOGRAPHIC_Z);
         modelView.setIdentity();
         modelView.translate(0.0F, 0.0F, -2000.0F);
         RenderSystem.applyModelViewMatrix();
         RenderSystem.disableDepthTest();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         BufferSource buffers = MultiBufferSource.immediate(Tesselator.getInstance().getBuilder());
         GuiGraphics graphics = new GuiGraphics(mc, buffers);
         body.invoke(graphics);
         graphics.flush();
      } finally {
         RenderSystem.disableScissor();
         if (previousScissor) {
            GL11.glEnable(3089);
         }

         modelView.popPose();
         RenderSystem.applyModelViewMatrix();
         RenderSystem.restoreProjectionMatrix();
         RenderSystem.enableDepthTest();
         mc.getMainRenderTarget().bindWrite(true);
      }
   }

   private static final CockpitGauges.Dial dials$lambda$1(DefaultVehicleResource.CockpitGaugesResource.Gauge it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return CockpitGauges.Dial.Companion.of(it);
   }

   private static final Unit renderTick$lambda$4(GuiGraphics g) {
      Intrinsics.checkNotNullParameter(g, "g");
      GaugePainter.Style[] var1 = GaugePainter.Style.values();
      int var2 = 0;

      for (int var3 = var1.length; var2 < var3; var2++) {
         GaugePainter.Style style = var1[var2];
         GaugePainter.Kind[] var5 = GaugePainter.Kind.values();
         int var6 = 0;

         for (int var7 = var5.length; var6 < var7; var6++) {
            GaugePainter.Kind kind = var5[var6];
            CockpitGauges this_$iv = INSTANCE;
            int index$iv = INSTANCE.stillCell(kind, style);
            int $i$f$cell = 0;
            int x$iv = index$iv % 9 * 256;
            int y$iv = index$iv / 9 * 256;
            RenderSystem.enableScissor(x$iv, 2304 - y$iv - 256, 256, 256);
            g.pose().pushPose();
            g.pose().translate(x$iv, y$iv, 0.0F);
            g.fill(0, 0, 256, 256, -16777216);
            int $i$a$_cell_CockpitGauges$renderTick$1$1 = 0;
            GaugePainter.paint$default(GaugePainter.INSTANCE, g, kind, FlightDisplayState.STILL, null, style, 8, null);
            g.flush();
            g.pose().popPose();
            RenderSystem.disableScissor();
         }
      }

      return Unit.INSTANCE;
   }

   private static final Unit renderTick$lambda$11(VehicleEntity $vehicle, Set $kinds, FlightDisplayState $state, RwrDisplayState $rwr, GuiGraphics g) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter($kinds, "$kinds");
      Intrinsics.checkNotNullParameter($state, "$state");
      Intrinsics.checkNotNullParameter($rwr, "$rwr");
      Intrinsics.checkNotNullParameter(g, "g");
      GaugePainter.Style style = INSTANCE.styleOf($vehicle);

      for (GaugePainter.Kind kind : (java.util.List<GaugePainter.Kind>)($kinds)) {
         CockpitGauges this_$iv = INSTANCE;
         int index$iv = INSTANCE.liveCell(kind);
         int $i$f$cell = 0;
         int x$iv = index$iv % 9 * 256;
         int y$iv = index$iv / 9 * 256;
         RenderSystem.enableScissor(x$iv, 2304 - y$iv - 256, 256, 256);
         g.pose().pushPose();
         g.pose().translate(x$iv, y$iv, 0.0F);
         g.fill(0, 0, 256, 256, -16777216);
         int $i$a$_cell_CockpitGauges$renderTick$2$1 = 0;
         GaugePainter.INSTANCE.paint(g, kind, $state, $rwr, style);
         g.flush();
         g.pose().popPose();
         RenderSystem.disableScissor();
      }

      return Unit.INSTANCE;
   }

   private static final void face$emit(
      CockpitGauges.Dial $d, float lift, float u0, float r, float du, float v0, VertexConsumer $consumer, Matrix4f $matrix, float x, float y
   ) {
      Vector3f p = $d.point(x, y, -lift);
      float cx = u0 + (x / r * 0.5F + 0.5F) * du;
      float cy = 1.0F - (v0 + (0.5F - y / r * 0.5F) * du);
      $consumer.vertex($matrix, p.x, p.y, p.z).color(236, 236, 230, 255).uv(cx, cy).uv2(15728880).endVertex();
   }

   static {
      Object[] $this$filter$iv = GaugePainter.Kind.values();
      int $i$f$filter = 0;
      Object $this$filterTo$iv$iv = $this$filter$iv;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;
      int var5 = 0;

      for (int var6 = $this$filter$iv.length; var5 < var6; var5++) {
         Object element$iv$iv = ((Object[])$this$filterTo$iv$iv)[var5];
         int $i$a$_filter_CockpitGauges$LIVE$1 = 0;
         if (((GaugePainter.Kind)element$iv$iv).getLive()) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      LIVE = (List<GaugePainter.Kind>)destination$iv$iv;
      liveVehicleId = -1;
      liveKinds = new HashSet<>();
      liveSeat = -1;
      dials = new IdentityFitCache<>(CockpitGauges::dials$lambda$1);
   }

      private static final class Dial {
      @NotNull
      public static final CockpitGauges.Dial.Companion Companion = new CockpitGauges.Dial.Companion(null);
      @NotNull
      private final Vector3f centre;
      @NotNull
      private final Vector3f normal;
      @NotNull
      private final Vector3f up;
      @NotNull
      private final Vector3f right;
      private final float radius;
      private final float depth;

      public Dial(@NotNull Vector3f centre, @NotNull Vector3f normal, @NotNull Vector3f up, @NotNull Vector3f right, float radius, float depth) {
         super();
         Intrinsics.checkNotNullParameter(centre, "centre");
         Intrinsics.checkNotNullParameter(normal, "normal");
         Intrinsics.checkNotNullParameter(up, "up");
         Intrinsics.checkNotNullParameter(right, "right");
         this.centre = centre;
         this.normal = normal;
         this.up = up;
         this.right = right;
         this.radius = radius;
         this.depth = depth;
      }

      @NotNull
      public final Vector3f getCentre() {
         return this.centre;
      }

      @NotNull
      public final Vector3f getNormal() {
         return this.normal;
      }

      @NotNull
      public final Vector3f getUp() {
         return this.up;
      }

      @NotNull
      public final Vector3f getRight() {
         return this.right;
      }

      public final float getRadius() {
         return this.radius;
      }

      public final float getDepth() {
         return this.depth;
      }

      @NotNull
      public final Vector3f point(float x, float y, float back) {
         Vector3f var10000 = new Vector3f((Vector3fc)this.centre)
            .add((Vector3fc)new Vector3f((Vector3fc)this.right).mul(x))
            .add((Vector3fc)new Vector3f((Vector3fc)this.up).mul(y))
            .sub((Vector3fc)new Vector3f((Vector3fc)this.normal).mul(back));
         Intrinsics.checkNotNullExpressionValue(var10000, "sub(...)");
         return var10000;
      }

                  public static final class Companion {
         private Companion() {
         }

         @Nullable
         public final CockpitGauges.Dial of(@NotNull DefaultVehicleResource.CockpitGaugesResource.Gauge d) {
            Intrinsics.checkNotNullParameter(d, "d");
            Vector3f var10000 = this.vec(d.center);
            if (var10000 == null) {
               return null;
            } else {
               Vector3f c = var10000;
               var10000 = this.vec(d.normal);
               if (var10000 != null) {
                  Vector3f var6 = var10000;
                  int $i$a$_takeIf_CockpitGauges$Dial$Companion$of$n$1 = 0;
                  var10000 = var6.lengthSquared() > 1.0E-6F ? var6 : null;
                  if (var10000 != null) {
                     var10000 = var10000.normalize();
                     if (var10000 != null) {
                        Vector3f n = var10000;
                        var10000 = this.vec(d.up);
                        if (var10000 == null) {
                           return null;
                        }

                        Vector3f u = var10000;
                        var6 = u.sub((Vector3fc)new Vector3f((Vector3fc)n).mul(u.dot((Vector3fc)n)));
                        $i$a$_takeIf_CockpitGauges$Dial$Companion$of$n$1 = 0;
                        var10000 = var6.lengthSquared() > 1.0E-6F ? var6 : null;
                        if (var10000 != null) {
                           var10000 = var10000.normalize();
                           if (var10000 != null) {
                              u = var10000;
                              if (d.diameter > 0.01 && d.diameter < 0.5) {
                                 Vector3f r = new Vector3f((Vector3fc)u).cross((Vector3fc)n).normalize();
                                 Intrinsics.checkNotNull(r);
                                 return new CockpitGauges.Dial(c, n, u, r, (float)(d.diameter / 2), RangesKt.coerceIn((float)d.depth, 0.004F, 0.1F));
                              }

                              return null;
                           }
                        }

                        return null;
                     }
                  }
               }

               return null;
            }
         }

         private final Vector3f vec(double[] a) {
            if (a != null) {
               boolean var18;
               label47: {
                  int $i$a$_takeIf_CockpitGauges$Dial$Companion$vec$1 = 0;
                  if (a.length == 3) {
                     double[] $this$all$iv = a;
                     int $i$f$all = 0;
                     int var8 = 0;
                     int var9 = a.length;

                     while (true) {
                        if (var8 >= var9) {
                           var18 = true;
                           break;
                        }

                        double element$iv = $this$all$iv[var8];
                        int $i$a$_all_CockpitGauges$Dial$Companion$vec$1$1 = 0;
                        if (Double.isInfinite(element$iv) || Double.isNaN(element$iv)) {
                           var18 = false;
                           break;
                        }

                        var8++;
                     }

                     if (var18) {
                        var18 = true;
                        break label47;
                     }
                  }

                  var18 = false;
               }

               double[] var2 = var18 ? a : null;
               if (var2 != null) {
                  int $i$a$_let_CockpitGauges$Dial$Companion$vec$2 = 0;
                  return new Vector3f(-((float)var2[0]), (float)var2[1], -((float)var2[2]));
               }
            }

            return null;
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

      private static final class TargetTexture extends AbstractTexture {
      @NotNull
      private final RenderTarget target;

      public TargetTexture(@NotNull RenderTarget target) {
         super();
         Intrinsics.checkNotNullParameter(target, "target");
         this.target = target;
      }

      public int getId() {
         return this.target.getColorTextureId();
      }

      public void load(@NotNull ResourceManager manager) {
         Intrinsics.checkNotNullParameter(manager, "manager");
      }

      public void releaseId() {
      }

      public void setFilter(boolean blur, boolean mipmap) {
         GlStateManager._bindTexture(this.getId());
         GlStateManager._texParameter(3553, 10241, 9729);
         GlStateManager._texParameter(3553, 10240, 9729);
      }
   }
}
