package com.atsuishio.superbwarfare.client.flightdisplay;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

public final class DisplayDraw {
   @NotNull
   public static final DisplayDraw INSTANCE = new DisplayDraw();
   private static float scissorScaleX = 1.0F;
   private static float scissorScaleY = 1.0F;
   private static float scissorOffsetX;
   private static float scissorOffsetY;

   private DisplayDraw() {
   }

   @NotNull
   public final Font getFont() {
      Font var10000 = Minecraft.getInstance().font;
      Intrinsics.checkNotNullExpressionValue(var10000, "font");
      return var10000;
   }

   public final void text(@NotNull GuiGraphics g, @NotNull String text, float x, float y, float size, int color, @NotNull DisplayDraw.Align align) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(text, "text");
      Intrinsics.checkNotNullParameter(align, "align");
      Font f = this.getFont();
      int w = f.width(text);
      PoseStack pose = g.pose();
      pose.pushPose();
      pose.translate(x, y, 0.0F);
      pose.scale(size, size, 1.0F);

      float dx = switch (align) {
         case LEFT -> 0.0F;
         case CENTER -> -w / 2.0F;
         case RIGHT -> -w;
         default -> throw new NoWhenBranchMatchedException();
      };
      pose.translate(dx, -4.0F, 0.0F);
      g.drawString(f, text, 0, 0, color, false);
      pose.popPose();
   }

   public final void outline(@NotNull GuiGraphics g, int x0, int y0, int x1, int y1, int t, int color) {
      Intrinsics.checkNotNullParameter(g, "g");
      g.fill(x0, y0, x1, y0 + t, color);
      g.fill(x0, y1 - t, x1, y1, color);
      g.fill(x0, y0, x0 + t, y1, color);
      g.fill(x1 - t, y0, x1, y1, color);
   }

   public final void radialTick(@NotNull GuiGraphics g, float cx, float cy, float deg, float r0, float r1, float w, int color) {
      Intrinsics.checkNotNullParameter(g, "g");
      double a = Math.toRadians(deg);
      float sx = (float)Math.sin(a);
      float sy = -((float)Math.cos(a));
      this.line(g, cx + sx * r0, cy + sy * r0, cx + sx * r1, cy + sy * r1, w, color);
   }

   public final void line(@NotNull GuiGraphics g, float x0, float y0, float x1, float y1, float w, int color) {
      Intrinsics.checkNotNullParameter(g, "g");
      float dx = x1 - x0;
      float dy = y1 - y0;
      Float ny = (float)Math.sqrt(dx * dx + dy * dy);
      float it = ny.floatValue();
      int $i$a$_takeIf_DisplayDraw$line$len$1 = 0;
      Float var10000 = it > 1.0E-4F ? ny : null;
      if ((it > 1.0E-4F ? ny : null) != null) {
         float len = var10000;
         float nx = -dy / len * w / 2;
         float var15 = dx / len * w / 2;
         this.quad(g, x0 + nx, y0 + var15, x1 + nx, y1 + var15, x1 - nx, y1 - var15, x0 - nx, y0 - var15, color);
      }
   }

   public final void triangle(@NotNull GuiGraphics g, float x0, float y0, float x1, float y1, float x2, float y2, int color) {
      Intrinsics.checkNotNullParameter(g, "g");
      float[] var9 = new float[]{x0, y0, x1, y1, x2, y2};
      this.polygon(g, var9, color);
   }

   public final void quad(@NotNull GuiGraphics g, float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3, int color) {
      Intrinsics.checkNotNullParameter(g, "g");
      float[] var11 = new float[]{x0, y0, x1, y1, x2, y2, x3, y3};
      this.polygon(g, var11, color);
   }

   public final void polygon(@NotNull GuiGraphics g, @NotNull float[] xy, int color) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(xy, "xy");
      int n = xy.length / 2;
      if (n >= 3) {
         g.flush();
         Matrix4f matrix = g.pose().last().pose();
         float a = (color >>> 24 & 0xFF) / 255.0F;
         float r = (color >> 16 & 0xFF) / 255.0F;
         float gg = (color >> 8 & 0xFF) / 255.0F;
         float b = (color & 0xFF) / 255.0F;
         RenderSystem.setShader(DisplayDraw::polygon$lambda$1);
         RenderSystem.disableCull();
         BufferBuilder buffer = Tesselator.getInstance().getBuilder();
         buffer.begin(Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
         int k = 1;

         for (int var12 = n - 1; k < var12; k++) {
            buffer.vertex(matrix, xy[0], xy[1], 0.0F).color(r, gg, b, a).endVertex();
            buffer.vertex(matrix, xy[2 * k], xy[2 * k + 1], 0.0F).color(r, gg, b, a).endVertex();
            buffer.vertex(matrix, xy[2 * k + 2], xy[2 * k + 3], 0.0F).color(r, gg, b, a).endVertex();
         }

         BufferUploader.drawWithShader(buffer.end());
         RenderSystem.enableCull();
      }
   }

   public final void disc(@NotNull GuiGraphics g, float cx, float cy, float outer, float inner, int color, int segments) {
      Intrinsics.checkNotNullParameter(g, "g");
      g.flush();
      Matrix4f matrix = g.pose().last().pose();
      float a = (color >>> 24 & 0xFF) / 255.0F;
      float r = (color >> 16 & 0xFF) / 255.0F;
      float gg = (color >> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      RenderSystem.setShader(DisplayDraw::disc$lambda$2);
      RenderSystem.disableCull();
      BufferBuilder buffer = Tesselator.getInstance().getBuilder();
      buffer.begin(Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);

      for (int k = 0; k < segments; k++) {
         double a0 = k * 2 * Math.PI / segments;
         double a1 = (k + 1) * 2 * Math.PI / segments;
         float c0 = (float)Math.cos(a0);
         float s0 = (float)Math.sin(a0);
         float c1 = (float)Math.cos(a1);
         float s1 = (float)Math.sin(a1);
         if (inner <= 0.0F) {
            buffer.vertex(matrix, cx, cy, 0.0F).color(r, gg, b, a).endVertex();
            buffer.vertex(matrix, cx + c0 * outer, cy + s0 * outer, 0.0F).color(r, gg, b, a).endVertex();
            buffer.vertex(matrix, cx + c1 * outer, cy + s1 * outer, 0.0F).color(r, gg, b, a).endVertex();
         } else {
            buffer.vertex(matrix, cx + c0 * inner, cy + s0 * inner, 0.0F).color(r, gg, b, a).endVertex();
            buffer.vertex(matrix, cx + c0 * outer, cy + s0 * outer, 0.0F).color(r, gg, b, a).endVertex();
            buffer.vertex(matrix, cx + c1 * outer, cy + s1 * outer, 0.0F).color(r, gg, b, a).endVertex();
            buffer.vertex(matrix, cx + c0 * inner, cy + s0 * inner, 0.0F).color(r, gg, b, a).endVertex();
            buffer.vertex(matrix, cx + c1 * outer, cy + s1 * outer, 0.0F).color(r, gg, b, a).endVertex();
            buffer.vertex(matrix, cx + c1 * inner, cy + s1 * inner, 0.0F).color(r, gg, b, a).endVertex();
         }
      }

      BufferUploader.drawWithShader(buffer.end());
      RenderSystem.enableCull();
   }

   // $VF: synthetic method
   public static void disc$default(
      DisplayDraw var0, GuiGraphics var1, float var2, float var3, float var4, float var5, int var6, int var7, int var8, Object var9
   ) {
      if ((var8 & 64) != 0) {
         var7 = 64;
      }

      var0.disc(var1, var2, var3, var4, var5, var6, var7);
   }

   public final void shapes(@NotNull GuiGraphics g, @NotNull Function1<? super DisplayDraw.Shapes, Unit> body) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(body, "body");
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s = new DisplayDraw.Shapes(g);
      body.invoke(s);
      s.draw();
   }

   public final void setScissorTransform(float scaleX, float scaleY, float offsetX, float offsetY) {
      scissorScaleX = scaleX;
      scissorScaleY = scaleY;
      scissorOffsetX = offsetX;
      scissorOffsetY = offsetY;
   }

   public final void resetScissorTransform() {
      scissorScaleX = 1.0F;
      scissorScaleY = 1.0F;
      scissorOffsetX = 0.0F;
      scissorOffsetY = 0.0F;
   }

   public final void scissor(int size, int x0, int y0, int x1, int y1, int scale) {
      int sx0 = RangesKt.coerceIn((int)((x0 * scissorScaleX + scissorOffsetX) * scale), 0, size * scale);
      int sx1 = RangesKt.coerceIn((int)((x1 * scissorScaleX + scissorOffsetX) * scale), sx0, size * scale);
      int sy0 = RangesKt.coerceIn((int)((y0 * scissorScaleY + scissorOffsetY) * scale), 0, size * scale);
      int sy1 = RangesKt.coerceIn((int)((y1 * scissorScaleY + scissorOffsetY) * scale), sy0, size * scale);
      RenderSystem.enableScissor(sx0, RangesKt.coerceAtLeast(size * scale - sy1, 0), RangesKt.coerceAtLeast(sx1 - sx0, 0), RangesKt.coerceAtLeast(sy1 - sy0, 0));
   }

   private static final ShaderInstance polygon$lambda$1() {
      return GameRenderer.getPositionColorShader();
   }

   private static final ShaderInstance disc$lambda$2() {
      return GameRenderer.getPositionColorShader();
   }

      public static enum Align {
      LEFT,
      CENTER,
      RIGHT;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<DisplayDraw.Align> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final DisplayDraw.Align[] $values() {
         return new DisplayDraw.Align[]{LEFT, CENTER, RIGHT};
      }
   }

         public static final class Shapes {
      @NotNull
      private final GuiGraphics g;
      private final BufferBuilder buffer;
      private final Matrix4f matrix;

      public Shapes(@NotNull GuiGraphics g) {
         super();
         Intrinsics.checkNotNullParameter(g, "g");
         this.g = g;
         this.buffer = Tesselator.getInstance().getBuilder();
         this.matrix = this.g.pose().last().pose();
         this.g.flush();
         this.buffer.begin(Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
      }

      public final void tri(float x0, float y0, float x1, float y1, float x2, float y2, int color) {
         float a = (color >>> 24 & 0xFF) / 255.0F;
         float r = (color >> 16 & 0xFF) / 255.0F;
         float gg = (color >> 8 & 0xFF) / 255.0F;
         float b = (color & 0xFF) / 255.0F;
         this.buffer.vertex(this.matrix, x0, y0, 0.0F).color(r, gg, b, a).endVertex();
         this.buffer.vertex(this.matrix, x1, y1, 0.0F).color(r, gg, b, a).endVertex();
         this.buffer.vertex(this.matrix, x2, y2, 0.0F).color(r, gg, b, a).endVertex();
      }

      public final void rect(float x0, float y0, float x1, float y1, int color) {
         this.tri(x0, y0, x0, y1, x1, y1, color);
         this.tri(x0, y0, x1, y1, x1, y0, color);
      }

      public final void outline(float x0, float y0, float x1, float y1, float t, int color) {
         this.rect(x0, y0, x1, y0 + t, color);
         this.rect(x0, y1 - t, x1, y1, color);
         this.rect(x0, y0, x0 + t, y1, color);
         this.rect(x1 - t, y0, x1, y1, color);
      }

      public final void poly(@NotNull float[] xy, int color) {
         Intrinsics.checkNotNullParameter(xy, "xy");
         int k = 1;

         for (int var4 = xy.length / 2 - 1; k < var4; k++) {
            this.tri(xy[0], xy[1], xy[2 * k], xy[2 * k + 1], xy[2 * k + 2], xy[2 * k + 3], color);
         }
      }

      public final void line(float x0, float y0, float x1, float y1, float w, int color) {
         float dx = x1 - x0;
         float dy = y1 - y0;
         Float ny = (float)Math.sqrt(dx * dx + dy * dy);
         float it = ny.floatValue();
         int $i$a$_takeIf_DisplayDraw$Shapes$line$len$1 = 0;
         Float var10000 = it > 1.0E-4F ? ny : null;
         if ((it > 1.0E-4F ? ny : null) != null) {
            float len = var10000;
            float nx = -dy / len * w / 2;
            float var14 = dx / len * w / 2;
            this.tri(x0 + nx, y0 + var14, x1 + nx, y1 + var14, x1 - nx, y1 - var14, color);
            this.tri(x0 + nx, y0 + var14, x1 - nx, y1 - var14, x0 - nx, y0 - var14, color);
         }
      }

      public final void tick(float cx, float cy, double deg, float r0, float r1, float w, int color) {
         double a = Math.toRadians(deg);
         float sx = (float)Math.sin(a);
         float sy = -((float)Math.cos(a));
         this.line(cx + sx * r0, cy + sy * r0, cx + sx * r1, cy + sy * r1, w, color);
      }

      public final void disc(float cx, float cy, float outer, float inner, int color, int segments) {
         for (int k = 0; k < segments; k++) {
            double a0 = k * 2 * Math.PI / segments;
            double a1 = (k + 1) * 2 * Math.PI / segments;
            float c0 = (float)Math.cos(a0);
            float s0 = (float)Math.sin(a0);
            float c1 = (float)Math.cos(a1);
            float s1 = (float)Math.sin(a1);
            if (inner <= 0.0F) {
               this.tri(cx, cy, cx + c0 * outer, cy + s0 * outer, cx + c1 * outer, cy + s1 * outer, color);
            } else {
               this.tri(cx + c0 * inner, cy + s0 * inner, cx + c0 * outer, cy + s0 * outer, cx + c1 * outer, cy + s1 * outer, color);
               this.tri(cx + c0 * inner, cy + s0 * inner, cx + c1 * outer, cy + s1 * outer, cx + c1 * inner, cy + s1 * inner, color);
            }
         }
      }

      // $VF: synthetic method
      public static void disc$default(DisplayDraw.Shapes var0, float var1, float var2, float var3, float var4, int var5, int var6, int var7, Object var8) {
         if ((var7 & 32) != 0) {
            var6 = 64;
         }

         var0.disc(var1, var2, var3, var4, var5, var6);
      }

      public final void draw() {
         RenderSystem.setShader(DisplayDraw.Shapes::draw$lambda$1);
         RenderSystem.disableCull();
         BufferUploader.drawWithShader(this.buffer.end());
         RenderSystem.enableCull();
      }

      private static final ShaderInstance draw$lambda$1() {
         return GameRenderer.getPositionColorShader();
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[DisplayDraw.Align.values().length];

         try {
            var0[DisplayDraw.Align.LEFT.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[DisplayDraw.Align.CENTER.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[DisplayDraw.Align.RIGHT.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
