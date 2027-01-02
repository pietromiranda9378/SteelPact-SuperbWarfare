package com.atsuishio.superbwarfare.client.flightdisplay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentSnapshot;
import com.atsuishio.superbwarfare.client.aircraft.AircraftSeekView;
import com.atsuishio.superbwarfare.config.client.BvpSettingsConfig;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource;
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

public final class HeadUpDisplay {
   @NotNull
   public static final HeadUpDisplay INSTANCE = new HeadUpDisplay();
   @NotNull
   private static final Logger LOGGER = Mod.LOGGER;
   @NotNull
   private static final ResourceLocation LIVE_TEXTURE = Mod.Companion.loc("dynamic/head_up_display_live");
   private static final int GRID = 8;
   private static final float LIFT = 0.0015F;
   private static final int MAX_STILLS = 16;
   @Nullable
   private static HudRasterPolicy.Plan liveRaster;
   @Nullable
   private static float[] liveCrop;
   private static double measuredLookRight;
   private static double measuredLookUp;
   private static final double MAX_EYE_SHIFT = 0.6;
   private static final double REFIT_DISTANCE = 0.005;
   private static final int DEFAULT_RGB = 5046122;
   private static final int SIGHT_RGB = 16751164;
   private static final float GUNSIGHT_STROKE_WEIGHT = 1.5F;
   @NotNull
   private static final IdentityFitCache<DefaultVehicleResource.HeadUpDisplayResource, HeadUpDisplay.Combiner> combiners = new IdentityFitCache<>(
      HeadUpDisplay::combiners$lambda$0
   );
   @NotNull
   private static final HudStillSlots<DefaultVehicleResource.HeadUpDisplayResource, Pair<RenderTarget, ResourceLocation>> stills = new HudStillSlots<>(
      16,
      HeadUpDisplay::stills$lambda$1,
      p0 -> {
         Intrinsics.checkNotNullParameter(p0, "p0");
         INSTANCE.disposeTarget(p0);
         return Unit.INSTANCE;
      }
   );
   @NotNull
   private static final LinkedHashSet<DefaultVehicleResource.HeadUpDisplayResource> stillRequested = new LinkedHashSet<>();
   private static final ArrayList<PendingDraw> pendingDraws = new ArrayList<>();

   private static final class PendingDraw {
      final Matrix4f matrix;
      final HeadUpDisplay.Combiner combiner;
      final ResourceLocation texture;
      final float halo;
      final boolean lean;
      final float[] crop;

      PendingDraw(Matrix4f matrix, HeadUpDisplay.Combiner combiner, ResourceLocation texture, float halo, boolean lean, float[] crop) {
         this.matrix = matrix;
         this.combiner = combiner;
         this.texture = texture;
         this.halo = halo;
         this.lean = lean;
         this.crop = crop;
      }
   }

   public final void beginStage() {
      pendingDraws.clear();
   }

   public final void endStage() {
      if (pendingDraws.isEmpty()) {
         return;
      }
      PoseStack modelView = RenderSystem.getModelViewStack();
      modelView.pushPose();
      modelView.setIdentity();
      RenderSystem.applyModelViewMatrix();
      RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ZERO, DestFactor.ONE);
      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.disableCull();
      BufferBuilder builder = Tesselator.getInstance().getBuilder();
      for (int idx = 0; idx < pendingDraws.size(); idx++) {
         PendingDraw d = pendingDraws.get(idx);
         RenderSystem.setShaderTexture(0, d.texture);
         builder.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
         if (!d.lean) {
            float h = d.halo;
            this.emitStage(builder, d.matrix, d.combiner, 40, h, 0.0F, d.crop);
            this.emitStage(builder, d.matrix, d.combiner, 40, -h, 0.0F, d.crop);
            this.emitStage(builder, d.matrix, d.combiner, 40, 0.0F, h, d.crop);
            this.emitStage(builder, d.matrix, d.combiner, 40, 0.0F, -h, d.crop);
         }
         this.emitStage(builder, d.matrix, d.combiner, 255, 0.0F, 0.0F, d.crop);
         BufferUploader.drawWithShader(builder.end());
      }
      RenderSystem.enableCull();
      RenderSystem.depthMask(true);
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableBlend();
      modelView.popPose();
      RenderSystem.applyModelViewMatrix();
      pendingDraws.clear();
   }

   private void emitStage(VertexConsumer consumer, Matrix4f matrix, HeadUpDisplay.Combiner c, int level, float du, float dv, float[] crop) {
      for (int i = 0; i < 8; i++) {
         for (int j = 0; j < 8; j++) {
            int[][] corners = new int[][]{{i, j}, {i, j + 1}, {i + 1, j + 1}, {i + 1, j}};
            int[][] orders = new int[][]{{0, 1, 2, 3}, {3, 2, 1, 0}};
            for (int[] order : orders) {
               for (int k : order) {
                  int[] it = corners[k];
                  Vector3f p = c.getPoints()[it[0]][it[1]];
                  float[] uv = c.getUvs()[it[0]][it[1]];
                  float tu = crop == null ? uv[0] : (uv[0] * 512 - crop[0]) / crop[2];
                  float tv = crop == null ? uv[1] : 1.0F - ((1.0F - uv[1]) * 512 - crop[1]) / crop[2];
                  consumer.vertex(matrix, p.x, p.y, p.z).uv(tu + du, tv + dv).color(level, level, level, 255).endVertex();
               }
            }
         }
      }
   }
   @Nullable
   private static RenderTarget live;
   @Nullable
   private static DefaultVehicleResource.HeadUpDisplayResource liveFor;
   @Nullable
   private static HeadUpDisplay.Combiner livePaintedCombiner;
   private static int liveVehicleId = -1;
   private static boolean failed;
   private static boolean logged;
   @Nullable
   private static HeadUpDisplay.Combiner liveFit;
   @Nullable
   private static DefaultVehicleResource.HeadUpDisplayResource liveFitFor;
   @NotNull
   private static final Vector3d liveFitEye = new Vector3d();
   @NotNull
   private static final Vector3d measuredEye = new Vector3d(Double.NaN, Double.NaN, Double.NaN);
   private static int measuredFor = -1;

   private HeadUpDisplay() {
   }

   private final void disposeTarget(Pair<? extends RenderTarget, ? extends ResourceLocation> entry) {
      RenderSystem.assertOnRenderThread();

      try {
         Minecraft.getInstance().textureManager.release((ResourceLocation)entry.getSecond());
      } finally {
         ((RenderTarget)entry.getFirst()).destroyBuffers();
      }
   }

   public final void resetResources$superbwarfare() {
      RenderSystem.assertOnRenderThread();
      stillRequested.clear();
      combiners.clear();
      stills.clear();
      if (live != null) {
         RenderTarget it = live;
         int $i$a$_let_HeadUpDisplay$resetResources$1 = 0;
         INSTANCE.disposeTarget(TuplesKt.to(it, LIVE_TEXTURE));
      }

      live = null;
      liveRaster = null;
      liveCrop = null;
      liveFor = null;
      livePaintedCombiner = null;
      liveFitFor = null;
      liveFit = null;
      liveVehicleId = -1;
      measuredFor = -1;
      measuredEye.set(Double.NaN, Double.NaN, Double.NaN);
      failed = false;
   }

   private final List<DefaultVehicleResource.HeadUpDisplayResource> resources(VehicleEntity vehicle) {
      DefaultVehicleResource var10000 = VehicleResource.getDefault(vehicle);
      Intrinsics.checkNotNullExpressionValue(var10000, "getDefault(...)");
      return HudSeats.of(var10000);
   }

   private final HeadUpDisplay.Combiner combiner(DefaultVehicleResource.HeadUpDisplayResource r) {
      return combiners.get(r);
   }

   private final HeadUpDisplay.Combiner liveCombiner(VehicleEntity vehicle, DefaultVehicleResource.HeadUpDisplayResource r) {
      Minecraft mc = Minecraft.getInstance();
      Vector3d var10000 = this.vec(r.eye);
      if (var10000 == null) {
         return this.combiner(r);
      } else {
         Vector3d design = var10000;
         Vector3d eye = design;
         if (mc.options.getCameraType().isFirstPerson()
            && measuredFor == vehicle.getId()
            && measuredEye.isFinite()
            && measuredEye.distance((Vector3dc)design) < 0.6) {
            eye = new Vector3d((Vector3dc)measuredEye);
         }

         if (eye == design) {
            return this.combiner(r);
         } else {
            if (liveFitFor != r || liveFit == null || liveFitEye.distance((Vector3dc)eye) > 0.005) {
               HeadUpDisplay.Combiner var6 = this.fit(r, eye);
               if (var6 == null) {
                  return this.combiner(r);
               }

               liveFit = var6;
               if (liveFitFor != r) {
                  LOGGER.info("Head-up display eye refit: camera {} blocks off the design eye", eye.distance((Vector3dc)design));
               }

               liveFitFor = r;
               liveFitEye.set((Vector3dc)eye);
            }

            return liveFit;
         }
      }
   }

   public final void renderTick(float partialTick) {
      if (!failed) {
         try {
            stills.beginFrame();

            try {
               for (DefaultVehicleResource.HeadUpDisplayResource r : CollectionsKt.toList(stillRequested)) {
                  if (this.combiner(r) != null) {
                     stills.prepare(r);
                  }
               }
            } finally {
               stills.endPreparation();
            }

            stillRequested.clear();
            if (BvpSettingsConfig.hudStatic()) {
               liveVehicleId = -1;
               return;
            }

            LocalPlayer var10000 = Minecraft.getInstance().player;
            Entity rx = var10000 != null ? var10000.getVehicle() : null;
            VehicleEntity var31 = rx instanceof VehicleEntity ? (VehicleEntity)rx : null;
            if ((rx instanceof VehicleEntity ? (VehicleEntity)rx : null) == null) {
               HeadUpDisplay $this$renderTick_u24lambda_u243 = this;
               int $i$a$_run_HeadUpDisplay$renderTick$vehicle$1 = 0;
               liveVehicleId = -1;
               return;
            }

            VehicleEntity vehicle = var31;
            int seat = FlightDisplayState.Companion.crewSeat(vehicle);
            DefaultVehicleResource.HeadUpDisplayResource var32 = HudSeats.liveFor(seat, this.resources(vehicle));
            if (var32 == null) {
               HeadUpDisplay $this$renderTick_u24lambda_u244 = this;
               int $i$a$_run_HeadUpDisplay$renderTick$r$1 = 0;
               liveVehicleId = -1;
               return;
            }

            DefaultVehicleResource.HeadUpDisplayResource rxx = var32;
            if (vehicle.isWreck()) {
               liveVehicleId = -1;
               return;
            }

            HeadUpDisplay.Combiner var33 = this.liveCombiner(vehicle, rxx);
            if (var33 == null) {
               HeadUpDisplay $this$renderTick_u24lambda_u245 = this;
               int $i$a$_run_HeadUpDisplay$renderTick$c$1 = 0;
               liveVehicleId = -1;
               return;
            }

            HeadUpDisplay.Combiner c = var33;
            FlightDisplayState var34 = FlightDisplayState.Companion.sample(vehicle, partialTick);
            if (var34 == null) {
               return;
            }

            FlightDisplayState state = var34;
            int flags = vehicle.getIncomingMissileWarning();
            HudPainter.Alerts alerts = new HudPainter.Alerts(vehicle.getAircraftThreatLevel() > 0, (flags & 1) != 0);
            Minecraft mc = Minecraft.getInstance();
            HudRasterPolicy.Plan raster = HudRasterPolicy.INSTANCE
               .plan(
                  mc.getWindow().getHeight(),
                  ClientEventHandler.fov,
                  ((Number)mc.options.fov().get()).intValue(),
                  c.getFrame().getPxPerDeg(),
                  RenderSystem.maxSupportedTextureSize(),
                  mc.getWindow().getWidth()
               );
            if (live != null) {
               RenderTarget var35 = live;
               Intrinsics.checkNotNull(live);
               if (var35.width < raster.getTargetSize()) {
                  RenderTarget var10001 = live;
                  Intrinsics.checkNotNull(live);
                  this.disposeTarget(TuplesKt.to(var10001, LIVE_TEXTURE));
                  live = null;
               }
            }

            RenderTarget var36 = live;
            if (live == null) {
               RenderTarget cx = this.createPixels(LIVE_TEXTURE, raster.getTargetSize());
               int $i$a$_also_HeadUpDisplay$renderTick$target$1 = 0;
               live = cx;
               var36 = cx;
            }

            RenderTarget target = var36;
            liveRaster = raster;
            float span = raster.getLogicalSpan();
            float cx = c.getFrame().getBoreX() + (float)(measuredFor == vehicle.getId() ? measuredLookRight : 0.0) * c.getFrame().getPxPerDeg();
            float cy = c.getFrame().getBoreY() - (float)(measuredFor == vehicle.getId() ? measuredLookUp : 0.0) * c.getFrame().getPxPerDeg();
            float[] var16 = new float[]{span < 512.0F ? cx - span / 2 : 0.0F, span < 512.0F ? cy - span / 2 : 0.0F, span};
            liveCrop = var16;
            this.paint(target, state, c, alerts, raster, var16, this.sampleTargetCue(vehicle, partialTick));
            livePaintedCombiner = c;
            liveFor = rxx;
            liveVehicleId = vehicle.getId();
            if (!logged) {
               logged = true;
               LOGGER.info("Head-up display active for {}: {} deg/texel field", VehicleResource.getDefault(vehicle).getId(), 1.0F / c.getFrame().getPxPerDeg());
            }
         } catch (Throwable var20) {
            failed = true;
            LOGGER.error("Head-up display failed; disabled for this session", var20);
         }
      }
   }

   public final void render(@NotNull VehicleEntity vehicle, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffers) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(buffers, "buffers");
      if (!failed) {
         for (DefaultVehicleResource.HeadUpDisplayResource r : this.resources(vehicle)) {
            this.render(vehicle, r, poseStack, buffers);
         }
      }
   }

   private final void render(VehicleEntity vehicle, DefaultVehicleResource.HeadUpDisplayResource r, PoseStack poseStack, MultiBufferSource buffers) {
      Minecraft mc = Minecraft.getInstance();
      boolean lean = BvpSettingsConfig.hudStatic();
      if (!lean && (mc.player != null ? mc.player.getVehicle() : null) == vehicle && FlightDisplayState.Companion.crewSeat(vehicle) == r.seat) {
         Vec3 var10001 = mc.gameRenderer.getMainCamera().getPosition();
         Intrinsics.checkNotNullExpressionValue(var10001, "getPosition(...)");
         Vec3 cam = vehicle.worldToVehicleLocal(var10001, mc.getFrameTime());
         measuredEye.set(cam.x, cam.y, cam.z);
         measuredFor = vehicle.getId();
         Vector3f look = mc.gameRenderer.getMainCamera().getLookVector();
         var10001 = mc.gameRenderer.getMainCamera().getPosition().add(look.x, look.y, look.z);
         Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
         Vec3 ahead = vehicle.worldToVehicleLocal(var10001, mc.getFrameTime());
         double dx = ahead.x - cam.x;
         double dy = ahead.y - cam.y;
         double dz = ahead.z - cam.z;
         measuredLookRight = Math.toDegrees(Math.atan2(-dx, dz));
         measuredLookUp = Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
      }

      boolean isLive = liveVehicleId == vehicle.getId() && liveFor == r && (mc.player != null ? mc.player.getVehicle() : null) == vehicle;
      HeadUpDisplay.Combiner var10000 = isLive ? livePaintedCombiner : null;
      if ((isLive ? livePaintedCombiner : null) == null) {
         var10000 = this.combiner(r);
         if (var10000 == null) {
            return;
         }
      }

      label88: {
         HeadUpDisplay.Combiner c = var10000;
         ResourceLocation var28;
         if (isLive) {
            var28 = LIVE_TEXTURE;
         } else {
            Pair var29 = stills.lease(r);
            if (var29 == null) {
               break label88;
            }

            var28 = (ResourceLocation)var29.getSecond();
            if (var28 == null) {
               break label88;
            }
         }

         ResourceLocation texture = var28;
         Matrix4f matrix = new Matrix4f(poseStack.last().pose());
         float halo = isLive ? (liveRaster != null ? liveRaster.getHaloUv() : 0.0035F) : 0.0035F;
         pendingDraws.add(new PendingDraw(matrix, c, texture, halo, lean, isLive ? liveCrop : null));
         return;
      }

      HeadUpDisplay $this$render_u24lambda_u247 = this;
      int $i$a$_run_HeadUpDisplay$render$texture$1 = 0;
      stillRequested.add(r);
   }

   private final void emit(VertexConsumer consumer, Matrix4f matrix, HeadUpDisplay.Combiner c, int level, float du, float dv, float[] crop) {
      for (int i = 0; i < 8; i++) {
         for (int j = 0; j < 8; j++) {
            int[][] var11 = new int[4][];
            int[] var12 = new int[]{i, j};
            var11[0] = var12;
            var12 = new int[]{i, j + 1};
            var11[1] = var12;
            var12 = new int[]{i + 1, j + 1};
            var11[2] = var12;
            var12 = new int[]{i + 1, j};
            var11[3] = var12;
            int[][] corners = var11;
            int[][] var29 = new int[2][];
            int[] var13 = new int[]{0, 1, 2, 3};
            var29[0] = var13;
            var13 = new int[]{3, 2, 1, 0};
            var29[1] = var13;
            var11 = var29;
            int var30 = 0;

            for (int var32 = ((Object[])var29).length; var30 < var32; var30++) {
               int[] order = var11[var30];
               int var15 = 0;

               for (int var16 = order.length; var15 < var16; var15++) {
                  int k = order[var15];
                  int[] it = corners[k];
                  int $i$a$_let_HeadUpDisplay$emit$1 = 0;
                  Pair var18 = TuplesKt.to(it[0], it[1]);
                  int a = ((Number)var18.component1()).intValue();
                  int b = ((Number)var18.component2()).intValue();
                  Vector3f p = c.getPoints()[a][b];
                  float[] uv = c.getUvs()[a][b];
                  float tu = crop == null ? uv[0] : (uv[0] * 512 - crop[0]) / crop[2];
                  float tv = crop == null ? uv[1] : 1.0F - ((1.0F - uv[1]) * 512 - crop[1]) / crop[2];
                  consumer.vertex(matrix, p.x, p.y, p.z)
                     .color(level, level, level, 255)
                     .uv(tu + du, tv + dv)
                     .overlayCoords(OverlayTexture.NO_OVERLAY)
                     .uv2(15728880)
                     .normal(0.0F, 1.0F, 0.0F)
                     .endVertex();
               }
            }
         }
      }
   }

   // $VF: synthetic method
   static void emit$default(
      HeadUpDisplay var0,
      VertexConsumer var1,
      Matrix4f var2,
      HeadUpDisplay.Combiner var3,
      int var4,
      float var5,
      float var6,
      float[] var7,
      int var8,
      Object var9
   ) {
      if ((var8 & 64) != 0) {
         var7 = null;
      }

      var0.emit(var1, var2, var3, var4, var5, var6, var7);
   }

   private final HeadUpDisplay.Combiner fit(DefaultVehicleResource.HeadUpDisplayResource r, Vector3d eyeAt) {
      Vector3d var10000 = this.vec(r.center);
      if (var10000 == null) {
         return null;
      } else {
         Vector3d centre = var10000;
         var10000 = eyeAt;
         if (eyeAt == null) {
            var10000 = this.vec(r.eye);
            if (var10000 == null) {
               return null;
            }
         }

         Vector3d eye = var10000;
         var10000 = this.vec(r.normal);
         if (var10000 != null) {
            Vector3d right = var10000;
            int $i$a$_takeIf_HeadUpDisplay$fit$n$1 = 0;
            var10000 = right.lengthSquared() > 1.0E-9 ? right : null;
            if (var10000 != null) {
               var10000 = var10000.normalize();
               if (var10000 != null) {
                  Vector3d n = var10000;
                  var10000 = this.vec(r.up);
                  if (var10000 == null) {
                     return null;
                  }

                  Vector3d u0 = var10000;
                  Vector3d local = new Vector3d((Vector3dc)u0).sub((Vector3dc)new Vector3d((Vector3dc)n).mul(u0.dot((Vector3dc)n)));
                  int $i$a$_takeIf_HeadUpDisplay$fit$up$1 = 0;
                  var10000 = local.lengthSquared() > 1.0E-9 ? local : null;
                  if (var10000 != null) {
                     var10000 = var10000.normalize();
                     if (var10000 != null) {
                        Vector3d up = var10000;
                        if (r.width > 0.01 && r.width < 1.0 && r.height > 0.01 && r.height < 1.0) {
                           right = new Vector3d((Vector3dc)up).cross((Vector3dc)n).normalize();
                           $i$a$_takeIf_HeadUpDisplay$fit$n$1 = 0;

                           Vector3d[][] var44;
                           for (var44 = new Vector3d[9][]; $i$a$_takeIf_HeadUpDisplay$fit$n$1 < 9; $i$a$_takeIf_HeadUpDisplay$fit$n$1++) {
                              int azMin = $i$a$_takeIf_HeadUpDisplay$fit$n$1;
                              int var13 = 0;

                              Vector3d[] azMax;
                              for (azMax = new Vector3d[9]; var13 < 9; var13++) {
                                 azMax[var13] = new Vector3d((Vector3dc)centre)
                                    .add((Vector3dc)new Vector3d((Vector3dc)right).mul(((double)azMin / 8 - 0.5) * r.width))
                                    .add((Vector3dc)new Vector3d((Vector3dc)up).mul(((double)var13 / 8 - 0.5) * r.height));
                              }

                              var44[$i$a$_takeIf_HeadUpDisplay$fit$n$1] = azMax;
                           }

                           Vector3d[][] localx = var44;
                           $i$a$_takeIf_HeadUpDisplay$fit$up$1 = 0;

                           double[][][] var47;
                           for (var47 = new double[9][][]; $i$a$_takeIf_HeadUpDisplay$fit$up$1 < 9; $i$a$_takeIf_HeadUpDisplay$fit$up$1++) {
                              int var49 = $i$a$_takeIf_HeadUpDisplay$fit$up$1;
                              int var50 = 0;

                              double[][] var15;
                              for (var15 = new double[9][]; var50 < 9; var50++) {
                                 Vector3d d = new Vector3d((Vector3dc)localx[var49][var50]).sub((Vector3dc)eye);
                                 if (d.z <= 0.001) {
                                    return null;
                                 }

                                 double[] elMax = new double[]{
                                    Math.toDegrees(Math.atan2(-d.x, d.z)), Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)))
                                 };
                                 var15[var50] = elMax;
                              }

                              var47[$i$a$_takeIf_HeadUpDisplay$fit$up$1] = var15;
                           }

                           double[][][] angles = var47;
                           List all = ArraysKt.flatten((Object[][])var47);
                           Iterator var52 = all.iterator();
                           if (!var52.hasNext()) {
                              throw new NoSuchElementException();
                           }

                           double[] it = (double[])var52.next();
                           int $i$a$_minOf_HeadUpDisplay$fit$azMin$1 = 0;
                           double var56 = it[0];

                           while (var52.hasNext()) {
                              double[] itx = (double[])var52.next();
                              int $i$a$_minOf_HeadUpDisplay$fit$azMin$1x = 0;
                              double azC = itx[0];
                              var56 = Math.min(var56, azC);
                           }

                           Iterator var55 = all.iterator();
                           if (!var55.hasNext()) {
                              throw new NoSuchElementException();
                           }

                           double[] itx = (double[])var55.next();
                           int $i$a$_maxOf_HeadUpDisplay$fit$azMax$1 = 0;
                           double field = itx[0];

                           while (var55.hasNext()) {
                              double[] itxx = (double[])var55.next();
                              int $i$a$_maxOf_HeadUpDisplay$fit$azMax$1x = 0;
                              double elC = itxx[0];
                              field = Math.max(field, elC);
                           }

                           Iterator var59 = all.iterator();
                           if (!var59.hasNext()) {
                              throw new NoSuchElementException();
                           }

                           double[] itxx = (double[])var59.next();
                           int $i$a$_minOf_HeadUpDisplay$fit$elMin$1 = 0;
                           double var66 = itxx[1];

                           while (var59.hasNext()) {
                              double[] itxxx = (double[])var59.next();
                              int $i$a$_minOf_HeadUpDisplay$fit$elMin$1x = 0;
                              double size = itxxx[1];
                              var66 = Math.min(var66, size);
                           }

                           Iterator var64 = all.iterator();
                           if (!var64.hasNext()) {
                              throw new NoSuchElementException();
                           }

                           double[] itxxx = (double[])var64.next();
                           int $i$a$_maxOf_HeadUpDisplay$fit$elMax$1 = 0;
                           double elC = itxxx[1];

                           while (var64.hasNext()) {
                              double[] itxxxx = (double[])var64.next();
                              int $i$a$_maxOf_HeadUpDisplay$fit$elMax$1x = 0;
                              double px = itxxxx[1];
                              elC = Math.max(elC, px);
                           }

                           double azMin = var56;
                           double azMax = field;
                           double elMin = var66;
                           double elMax = elC;
                           double spanDeg = Math.max(azMax - azMin, elMax - elMin) * 1.02;
                           if (spanDeg > 0.5 && spanDeg < 120.0) {
                              double azCenter = (azMin + azMax) / 2.0;
                              double elCenter = (elMin + elMax) / 2.0;
                              float size = 512.0F;
                              int var76 = 0;

                              float[][][] frame;
                              for (frame = new float[9][][]; var76 < 9; var76++) {
                                 int points = var76;
                                 int style = 0;

                                 float[][] var32;
                                 for (var32 = new float[9][]; style < 9; style++) {
                                    double[] a = angles[points][style];
                                    float[] var35 = new float[]{(float)(0.5 + (a[0] - azCenter) / spanDeg), (float)(0.5 + (a[1] - elCenter) / spanDeg)};
                                    var32[style] = var35;
                                 }

                                 frame[var76] = var32;
                              }

                              float px = size / (float)spanDeg;
                              HudPainter.Frame framex = new HudPainter.Frame(
                                 px,
                                 (float)(size * (0.5 - azCenter / spanDeg)),
                                 (float)(size * (0.5 + elCenter / spanDeg)),
                                 (float)(size * (0.5 + (azMin - azCenter) / spanDeg)),
                                 (float)(size * (0.5 - (elMax - elCenter) / spanDeg)),
                                 (float)(size * (0.5 + (azMax - azCenter) / spanDeg)),
                                 (float)(size * (0.5 - (elMin - elCenter) / spanDeg)),
                                 null,
                                 null,
                                 384,
                                 null
                              );
                              int var79 = 0;

                              Vector3f[][] var81;
                              for (var81 = new Vector3f[9][]; var79 < 9; var79++) {
                                 int var33 = var79;
                                 int var82 = 0;

                                 Vector3f[] var83;
                                 for (var83 = new Vector3f[9]; var82 < 9; var82++) {
                                    Vector3d p = new Vector3d((Vector3dc)localx[var33][var82]).add((Vector3dc)new Vector3d((Vector3dc)n).mul(0.0015F));
                                    var83[var82] = new Vector3f(-((float)p.x), (float)p.y, -((float)p.z));
                                 }

                                 var81[var79] = var83;
                              }

                              String var92 = null;
                              label120: {
                                 if (r.style != null) {
                                    String var91 = StringsKt.trim(r.style).toString();
                                    if (var91 != null) {
                                       var92 = var91.toUpperCase(Locale.ROOT);
                                       Intrinsics.checkNotNullExpressionValue(var92, "toUpperCase(...)");
                                       if (var92 != null) {
                                          break label120;
                                       }
                                    }
                                 }

                                 var92 = "HUD";
                              }

                              String style = var92;
                              if (!HudStyleCatalog.isKnownStyle(style)) {
                                 throw new IllegalArgumentException(
                                    "Unknown HeadUpDisplay Style '" + style + "' (valid styles are declared in HudStyleCatalog)"
                                 );
                              }

                              return new HeadUpDisplay.Combiner(var81, frame, framex, r.color != null ? r.color : HudStyleCatalog.defaultRgb(style), style);
                           }

                           return null;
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

   // $VF: synthetic method
   static HeadUpDisplay.Combiner fit$default(HeadUpDisplay var0, DefaultVehicleResource.HeadUpDisplayResource var1, Vector3d var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = null;
      }

      return var0.fit(var1, var2);
   }

   private final CockpitHudPainter.TargetCue sampleTargetCue(VehicleEntity vehicle, float partialTick) {
      AircraftArmamentSnapshot var10000 = AircraftArmamentClient.getVehicleSnapshot(vehicle);
      if (var10000 == null) {
         return null;
      } else {
         AircraftArmamentSnapshot snap = var10000;
         AircraftSeekView var17 = snap.getSeek();
         if (var17 == null) {
            return null;
         } else {
            AircraftSeekView seek = var17;
            if (seek.getTarget() == null) {
               return null;
            } else {
               Vec3 var18 = seek.getPosition();
               if (var18 == null) {
                  return null;
               } else {
                  Vec3 worldPos = var18;
                  Vec3 selfPos = vehicle.getPosition(partialTick);
                  Vec3 delta = worldPos.subtract(selfPos);
                  double dist = delta.length();
                  if (!Double.isInfinite(dist) && !Double.isNaN(dist) && !(dist < 2.0)) {
                     Intrinsics.checkNotNull(delta);
                     Vec3 local = vehicle.worldDirectionToVehicleLocal(delta, partialTick);
                     if (local.z <= 0.1) {
                        return null;
                     } else {
                        double az = Math.toDegrees(Math.atan2(-local.x, local.z));
                        double el = Math.toDegrees(Math.atan2(local.y, Math.sqrt(local.x * local.x + local.z * local.z)));
                        return !Double.isInfinite(az) && !Double.isNaN(az) && !Double.isInfinite(el) && !Double.isNaN(el)
                           ? new CockpitHudPainter.TargetCue(az, el, dist)
                           : null;
                     }
                  } else {
                     return null;
                  }
               }
            }
         }
      }
   }

   private final Vector3d vec(double[] a) {
      if (a != null) {
         boolean var17;
         label47: {
            int $i$a$_takeIf_HeadUpDisplay$vec$1 = 0;
            if (a.length == 3) {
               double[] $this$all$iv = a;
               int $i$f$all = 0;
               int var7 = 0;
               int var8 = a.length;

               while (true) {
                  if (var7 >= var8) {
                     var17 = true;
                     break;
                  }

                  double element$iv = $this$all$iv[var7];
                  int $i$a$_all_HeadUpDisplay$vec$1$1 = 0;
                  if (Double.isInfinite(element$iv) || Double.isNaN(element$iv)) {
                     var17 = false;
                     break;
                  }

                  var7++;
               }

               if (var17) {
                  var17 = true;
                  break label47;
               }
            }

            var17 = false;
         }

         double[] var18 = var17 ? a : null;
         if ((var17 ? a : null) != null) {
            double[] it = var18;
            int $i$a$_let_HeadUpDisplay$vec$2 = 0;
            return new Vector3d(it[0], it[1], it[2]);
         }
      }

      return null;
   }

   private final RenderTarget create(ResourceLocation location, int scale) {
      return this.createPixels(location, 512 * scale);
   }

   // $VF: synthetic method
   static RenderTarget create$default(HeadUpDisplay var0, ResourceLocation var1, int var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = 1;
      }

      return var0.create(var1, var2);
   }

   private final RenderTarget createPixels(ResourceLocation location, int pixels) {
      TextureTarget target = new TextureTarget(pixels, pixels, false, Minecraft.ON_OSX);
      target.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
      target.setFilterMode(9729);
      GlStateManager._bindTexture(target.getColorTextureId());
      GL11.glTexParameteri(3553, 10242, 33069);
      GL11.glTexParameteri(3553, 10243, 33069);
      float[] var4 = new float[]{0.0F, 0.0F, 0.0F, 0.0F};
      GL11.glTexParameterfv(3553, 4100, var4);
      Minecraft.getInstance().textureManager.register(location, new HeadUpDisplay.TargetTexture((RenderTarget)target));
      return (RenderTarget)target;
   }

   private final void paint(
      RenderTarget target,
      FlightDisplayState state,
      HeadUpDisplay.Combiner c,
      HudPainter.Alerts alerts,
      HudRasterPolicy.Plan raster,
      float[] crop,
      CockpitHudPainter.TargetCue targetCue
   ) {
      Minecraft mc = Minecraft.getInstance();
      RenderSystem.assertOnRenderThread();
      float size = 512.0F;
      RenderSystem.backupProjectionMatrix();
      PoseStack modelView = RenderSystem.getModelViewStack();
      modelView.pushPose();
      boolean previousScissor = GL11.glIsEnabled(3089);

      try {
         float span;
         GuiGraphics graphics;
         HudPainter.Frame f;
         float var30;
         label141: {
            target.clear(Minecraft.ON_OSX);
            target.bindWrite(true);
            float left = crop != null ? crop[0] : 0.0F;
            float top = crop != null ? crop[1] : 0.0F;
            span = crop != null ? crop[2] : size;
            RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(left, left + span, top + span, top, 1000.0F, 3000.0F), VertexSorting.ORTHOGRAPHIC_Z);
            modelView.setIdentity();
            modelView.translate(0.0F, 0.0F, -2000.0F);
            RenderSystem.applyModelViewMatrix();
            RenderSystem.disableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            BufferSource buffers = MultiBufferSource.immediate(Tesselator.getInstance().getBuilder());
            graphics = new GuiGraphics(mc, buffers);
            f = c.getFrame();
            if (raster != null) {
               int $i$a$_let_HeadUpDisplay$paint$guiPixelTexels$1 = 0;
               Float gunsight = (float)(mc.getWindow().getGuiScale() / raster.getScreenPixelsPerTexel());
               float it = gunsight.floatValue();
               int $i$a$_takeIf_HeadUpDisplay$paint$guiPixelTexels$2 = 0;
               Float var10000 = !Float.isInfinite(it) && !Float.isNaN(it) && it > 0.0F ? gunsight : null;
               if (var10000 != null) {
                  var30 = var10000;
                  break label141;
               }
            }

            var30 = 0.0F;
         }

         float guiPixelTexels = var30;
         HudStyleCatalog.GunsightStyle gunsightStyle = HudStyleCatalog.GunsightStyle.Companion.find(c.getStyle());
         HudStyleCatalog.CockpitHudStyle cockpitHudStyle = HudStyleCatalog.CockpitHudStyle.Companion.find(c.getStyle());
         boolean gunsight = gunsightStyle != null;
         HudPainter.Frame frame = raster == null
            ? f
            : new HudPainter.Frame(
               f.getPxPerDeg(),
               f.getBoreX(),
               f.getBoreY(),
               f.getLeft(),
               f.getTop(),
               f.getRight(),
               f.getBottom(),
               new HudPainter.StrokeStyle(0.0F, raster.getStrokeTexels() * (gunsight ? 1.5F : 1.0F), target.width / span, guiPixelTexels, 0.0F, 16, null),
               null,
               256,
               null
            );
         if (gunsightStyle != null) {
            GunsightPainter.INSTANCE
               .paint(graphics, state, frame, c.getRgb(), gunsightStyle, state != FlightDisplayState.STILL, target.width, span, alerts.getLocked());
         } else if (cockpitHudStyle != null) {
            CockpitHudPainter.INSTANCE.paint(graphics, state, frame, alerts, c.getRgb(), cockpitHudStyle, targetCue);
         } else {
            HudPainter.paint$default(HudPainter.INSTANCE, graphics, state, frame, alerts, c.getRgb(), false, 32, null);
         }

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

   // $VF: synthetic method
   static void paint$default(
      HeadUpDisplay var0,
      RenderTarget var1,
      FlightDisplayState var2,
      HeadUpDisplay.Combiner var3,
      HudPainter.Alerts var4,
      HudRasterPolicy.Plan var5,
      float[] var6,
      CockpitHudPainter.TargetCue var7,
      int var8,
      Object var9
   ) {
      if ((var8 & 16) != 0) {
         var5 = null;
      }

      if ((var8 & 32) != 0) {
         var6 = null;
      }

      if ((var8 & 64) != 0) {
         var7 = null;
      }

      var0.paint(var1, var2, var3, var4, var5, var6, var7);
   }

   private static final HeadUpDisplay.Combiner combiners$lambda$0(DefaultVehicleResource.HeadUpDisplayResource it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return fit$default(INSTANCE, it, null, 2, null);
   }

   private static final Pair stills$lambda$1(DefaultVehicleResource.HeadUpDisplayResource resource, int slot) {
      Intrinsics.checkNotNullParameter(resource, "resource");
      ResourceLocation location = Mod.Companion.loc("dynamic/head_up_display_still_" + slot);
      RenderTarget target = create$default(INSTANCE, location, 0, 2, null);

      try {
         HeadUpDisplay var10000 = INSTANCE;
         FlightDisplayState var10002 = FlightDisplayState.STILL;
         HeadUpDisplay.Combiner var10003 = INSTANCE.combiner(resource);
         if (var10003 == null) {
            String failure = "Required value was null.";
            throw new IllegalStateException(failure.toString());
         } else {
            paint$default(var10000, target, var10002, var10003, new HudPainter.Alerts(false, false), null, null, null, 112, null);
            return TuplesKt.to(target, location);
         }
      } catch (Throwable var6) {
         INSTANCE.disposeTarget(TuplesKt.to(target, location));
         throw var6;
      }
   }

      private static final class Combiner {
      @NotNull
      private final Vector3f[][] points;
      @NotNull
      private final float[][][] uvs;
      @NotNull
      private final HudPainter.Frame frame;
      private final int rgb;
      @NotNull
      private final String style;

      public Combiner(@NotNull Vector3f[][] points, @NotNull float[][][] uvs, @NotNull HudPainter.Frame frame, int rgb, @NotNull String style) {
         super();
         Intrinsics.checkNotNullParameter(points, "points");
         Intrinsics.checkNotNullParameter(uvs, "uvs");
         Intrinsics.checkNotNullParameter(frame, "frame");
         Intrinsics.checkNotNullParameter(style, "style");
         this.points = points;
         this.uvs = uvs;
         this.frame = frame;
         this.rgb = rgb;
         this.style = style;
      }

      @NotNull
      public final Vector3f[][] getPoints() {
         return this.points;
      }

      @NotNull
      public final float[][][] getUvs() {
         return this.uvs;
      }

      @NotNull
      public final HudPainter.Frame getFrame() {
         return this.frame;
      }

      public final int getRgb() {
         return this.rgb;
      }

      @NotNull
      public final String getStyle() {
         return this.style;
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
