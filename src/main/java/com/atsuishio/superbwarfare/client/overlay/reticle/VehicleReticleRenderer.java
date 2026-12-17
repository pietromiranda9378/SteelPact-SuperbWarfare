package com.atsuishio.superbwarfare.client.overlay.reticle;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

public final class VehicleReticleRenderer {
   @NotNull
   public static final VehicleReticleRenderer INSTANCE = new VehicleReticleRenderer();
   private static final float FONT_CAP = 7.0F;
   @NotNull
   private static final List<Pair<Integer, Integer>> HALO_OFFSETS;
   private static final int UNASSIGNED_RED = -53200;
   private static final int UNASSIGNED_EDGE = -1073741824;
   private static String lastBlurFamily;
   private static double lastBlurX;
   private static double lastBlurY;
   private static long lastBlurTimeNs;
   public static volatile float bloomMultiplier = 1.0F;
   public static volatile float motionBlurMultiplier = 1.0F;

   private VehicleReticleRenderer() {
   }

   public final void draw(
      @NotNull GuiGraphics g,
      @NotNull VehicleReticleFamily family,
      @NotNull ReticleChannel channel,
      double x,
      double y,
      double pixelsPerUnit,
      double guiScale,
      @NotNull String rangeText,
      @NotNull String zoomText,
      double sightX,
      double sightY,
      double boreRiseUnits
   ) {
      this.draw(g, family, channel, x, y, pixelsPerUnit, guiScale, rangeText, zoomText, sightX, sightY, boreRiseUnits, false);
   }

   public final void draw(
      @NotNull GuiGraphics g,
      @NotNull VehicleReticleFamily family,
      @NotNull ReticleChannel channel,
      double x,
      double y,
      double pixelsPerUnit,
      double guiScale,
      @NotNull String rangeText,
      @NotNull String zoomText,
      double sightX,
      double sightY,
      double boreRiseUnits,
      boolean nightVision
   ) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(family, "family");
      Intrinsics.checkNotNullParameter(channel, "channel");
      Intrinsics.checkNotNullParameter(rangeText, "rangeText");
      Intrinsics.checkNotNullParameter(zoomText, "zoomText");
      VehicleReticleGeometry.Frame frame = new VehicleReticleGeometry.Frame(x, y, pixelsPerUnit, guiScale, boreRiseUnits);
      ReticleColors colors = family.colors(channel);
      int inkColor = nightVision ? 0xFFFCFEF9 : colors.getInk();
      boolean backlit = Math.max((inkColor >>> 16) & 0xFF, Math.max((inkColor >>> 8) & 0xFF, inkColor & 0xFF)) > 0x20;
      int haloColor = !backlit ? 0x00000000 : (nightVision ? 0xFFD1EE90 : colors.getHalo());
      long nowNs = System.nanoTime();
      String familyId = family.getId().toString();
      double dx = x - lastBlurX;
      double dy = y - lastBlurY;
      double moveDist = Math.hypot(dx, dy);
      boolean drawBlur = backlit
         && motionBlurMultiplier > 0.01F
         && familyId.equals(lastBlurFamily)
         && (nowNs - lastBlurTimeNs) < 120_000_000L
         && moveDist > 0.25
         && moveDist < 220.0;
      lastBlurFamily = familyId;
      lastBlurX = x;
      lastBlurY = y;
      lastBlurTimeNs = nowNs;

      g.flush();
      Matrix4f matrix = g.pose().last().pose();
      BufferBuilder buffer = Tesselator.getInstance().getBuilder();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShader(VehicleReticleRenderer::draw$lambda$0);
      RenderSystem.disableCull();
      buffer.begin(Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
      if (drawBlur) {
         double[] offsets = new double[]{0.90, 0.72, 0.54, 0.36, 0.18};
         float[] alphas = new float[]{0.07F, 0.12F, 0.18F, 0.25F, 0.34F};
         for (int i = 0; i < offsets.length; i++) {
            double bx = x - dx * offsets[i];
            double by = y - dy * offsets[i];
            float alphaScale = Math.min(1.0F, alphas[i] * motionBlurMultiplier);
            VehicleReticleGeometry.Frame blurFrame = new VehicleReticleGeometry.Frame(bx, by, pixelsPerUnit, guiScale, boreRiseUnits);
            VehicleReticleGeometry.INSTANCE.emit(family, channel, blurFrame, nightVision, (_a0, _a1, _a2) -> {
               int a = Math.round(((_a2 >>> 24) & 0xFF) * alphaScale);
               int faded = (a << 24) | (_a2 & 0x00FFFFFF);
               VehicleReticleRenderer.draw$lambda$1(buffer, matrix, _a0, _a1, faded);
            });
         }
      }
      VehicleReticleGeometry.INSTANCE.emit(family, channel, frame, nightVision, (_a0, _a1, _a2) -> VehicleReticleRenderer.draw$lambda$1(buffer, matrix, _a0, _a1, _a2));
      BufferUploader.drawWithShader(buffer.end());

      if (backlit && bloomMultiplier > 0.01F) {
         double px = 1.0 / Math.max(guiScale, 1.0);
         double[][] bloomOffsets = new double[][]{
            {0.85 * px, 0.0, 0.11},
            {-0.85 * px, 0.0, 0.11},
            {0.0, 0.85 * px, 0.11},
            {0.0, -0.85 * px, 0.11},
            {1.1 * px, 1.1 * px, 0.05},
            {-1.1 * px, 1.1 * px, 0.05},
            {1.1 * px, -1.1 * px, 0.05},
            {-1.1 * px, -1.1 * px, 0.05},
            {1.85 * px, 0.0, 0.03},
            {-1.85 * px, 0.0, 0.03},
            {0.0, 1.85 * px, 0.03},
            {0.0, -1.85 * px, 0.03}
         };
         RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
         buffer.begin(Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
         for (double[] bo : bloomOffsets) {
            float bloomScale = Math.min(1.0F, (float)bo[2] * bloomMultiplier);
            VehicleReticleGeometry.Frame bloomFrame = new VehicleReticleGeometry.Frame(x + bo[0], y + bo[1], pixelsPerUnit, guiScale, boreRiseUnits);
            VehicleReticleGeometry.INSTANCE.emit(family, channel, bloomFrame, nightVision, (_a0, _a1, _a2) -> {
               int a = Math.round(((_a2 >>> 24) & 0xFF) * bloomScale);
               int glow = (a << 24) | (_a2 & 0x00FFFFFF);
               VehicleReticleRenderer.draw$lambda$1(buffer, matrix, _a0, _a1, glow);
            });
         }
         BufferUploader.drawWithShader(buffer.end());
         RenderSystem.defaultBlendFunc();
      }

      RenderSystem.enableCull();
      RenderSystem.setShader(VehicleReticleRenderer::draw$lambda$2);

      for (ReticleMark mark : family.marks(channel)) {
         if (mark instanceof ReticleMark.Text) {
            String var10002 = ((ReticleMark.Text)mark).getText();
            double var10003 = frame.x(((ReticleMark.Text)mark).getX());
            double var10004 = frame.y(((ReticleMark.Text)mark).getY(), ((ReticleMark.Text)mark).getAnchor());
            Integer var10009 = ((ReticleMark.Text)mark).getInk();
            this.text(
               g,
               var10002,
               var10003,
               var10004,
               ((ReticleMark.Text)mark).getSize(),
               ((ReticleMark.Text)mark).getAlign(),
               pixelsPerUnit,
               guiScale,
               nightVision ? inkColor : (var10009 != null ? var10009 : inkColor),
               haloColor
            );
         }
      }

      for (ReticleReadout readout : family.getReadouts()) {
         String var28 = readout.text(rangeText, zoomText);
         double var29 = sightX + readout.getX() * pixelsPerUnit;
         double var30 = sightY + readout.getY() * pixelsPerUnit;
         Integer var31 = readout.getInk();
         this.text(
            g, var28, var29, var30, readout.getSize(), readout.getAlign(), pixelsPerUnit, guiScale, nightVision ? inkColor : (var31 != null ? var31 : inkColor), haloColor
         );
      }

      g.flush();
   }

   private final void text(
      GuiGraphics g,
      String value,
      double anchorX,
      double anchorY,
      double size,
      ReticleTextAlign align,
      double pixelsPerUnit,
      double guiScale,
      int ink,
      int halo
   ) {
      Font font = Minecraft.getInstance().font;
      VehicleReticleGeometry.TextPlacement place = VehicleReticleGeometry.INSTANCE
         .placeText(anchorX, anchorY, size, align, pixelsPerUnit, _a0 -> VehicleReticleRenderer.text$lambda$3(font, value, _a0));
      float s = (float)(place.getCapHeight() / 7.0F);
      PoseStack pose = g.pose();
      pose.pushPose();
      pose.translate(place.getLeft(), place.getMiddleY() - place.getCapHeight() / 2.0, 0.0);
      pose.scale(s, s, 1.0F);
      float step = (float)(1.0 / guiScale / s);

      if ((halo >>> 24) != 0) {
         for (Pair var22 : HALO_OFFSETS) {
            int dx = ((Number)var22.component1()).intValue();
            int dy = ((Number)var22.component2()).intValue();
            g.drawString(font, value, dx * step, dy * step, halo, false);
         }
      }

      g.drawString(font, value, 0.0F, 0.0F, ink, false);
      pose.popPose();
   }

   public final void drawUnassigned(@NotNull GuiGraphics g, float x, float y, @NotNull String vehicleId) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(vehicleId, "vehicleId");
      int xi = Math.round(x);
      int yi = Math.round(y);
      Pair[] label = new Pair[]{TuplesKt.to(1, -1073741824), TuplesKt.to(0, -53200)};

      for (Pair var12 : CollectionsKt.listOf(label)) {
         int edge = ((Number)var12.component1()).intValue();
         int color = ((Number)var12.component2()).intValue();
         g.fill(xi - 12 - edge, yi - 1 - edge, xi - 3 + edge, yi + 1 + edge, color);
         g.fill(xi + 3 - edge, yi - 1 - edge, xi + 12 + edge, yi + 1 + edge, color);
         g.fill(xi - 1 - edge, yi - 12 - edge, xi + 1 + edge, yi - 3 + edge, color);
         g.fill(xi - 1 - edge, yi + 3 - edge, xi + 1 + edge, yi + 12 + edge, color);
      }

      Font font = Minecraft.getInstance().font;
      String labelx = "NO RETICLE: " + vehicleId;
      g.drawString(font, labelx, xi - font.width(labelx) / 2, yi + 16, -53200, true);
   }

   private static final ShaderInstance draw$lambda$0() {
      return GameRenderer.getPositionColorShader();
   }

   private static final void draw$lambda$1(BufferBuilder $buffer, Matrix4f $matrix, double vx, double vy, int color) {
      $buffer.vertex($matrix, (float)vx, (float)vy, 0.0F).color(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, color >>> 24 & 0xFF).endVertex();
   }

   private static final ShaderInstance draw$lambda$2() {
      return GameRenderer.getPositionTexShader();
   }

   private static final double text$lambda$3(Font $font, String $value, double cap) {
      Intrinsics.checkNotNullParameter($value, "$value");
      return $font.width($value) * cap / 7.0F;
   }

   static {
      Pair[] var0 = new Pair[]{
         TuplesKt.to(-1, -1),
         TuplesKt.to(0, -1),
         TuplesKt.to(1, -1),
         TuplesKt.to(-1, 0),
         TuplesKt.to(1, 0),
         TuplesKt.to(-1, 1),
         TuplesKt.to(0, 1),
         TuplesKt.to(1, 1)
      };
      HALO_OFFSETS = CollectionsKt.listOf(var0);
   }
}
