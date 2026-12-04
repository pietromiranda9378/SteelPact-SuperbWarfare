package com.atsuishio.superbwarfare.client.flightdisplay;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class GuiGraphicsHudCanvas implements HudCanvas {
   @NotNull
   private final GuiGraphics g;
   @Nullable
   private DisplayDraw.Shapes batch;

   public GuiGraphicsHudCanvas(@NotNull GuiGraphics g) {
      Intrinsics.checkNotNullParameter(g, "g");
      super();
      this.g = g;
   }

   private final DisplayDraw.Shapes shapes() {
      DisplayDraw.Shapes var10000 = this.batch;
      if (this.batch == null) {
         DisplayDraw.Shapes var1 = new DisplayDraw.Shapes(this.g);
         int $i$a$-also-GuiGraphicsHudCanvas$shapes$1 = 0;
         this.batch = var1;
         var10000 = var1;
      }

      return var10000;
   }

   @Override
   public void flush() {
      if (this.batch != null) {
         this.batch.draw();
      }

      this.batch = null;
   }

   @Override
   public void clear(int argb) {
      this.flush();
      this.g.fill(0, 0, 512, 512, argb);
   }

   @Override
   public void line(float x0, float y0, float x1, float y1, float w, int color) {
      this.shapes().line(x0, y0, x1, y1, w, color);
   }

   @Override
   public void tri(float x0, float y0, float x1, float y1, float x2, float y2, int color) {
      this.shapes().tri(x0, y0, x1, y1, x2, y2, color);
   }

   @Override
   public void poly(@NotNull float[] xy, int color) {
      Intrinsics.checkNotNullParameter(xy, "xy");
      this.shapes().poly(xy, color);
   }

   @Override
   public void disc(float cx, float cy, float outer, float inner, int color, int segments) {
      this.shapes().disc(cx, cy, outer, inner, color, segments);
   }

   @Override
   public void text(@NotNull String text, float x, float y, float size, int color, @NotNull DisplayDraw.Align align) {
      Intrinsics.checkNotNullParameter(text, "text");
      Intrinsics.checkNotNullParameter(align, "align");
      this.flush();
      DisplayDraw.INSTANCE.text(this.g, text, x, y, size, color, align);
   }

   @Override
   public void tick(float cx, float cy, double deg, float r0, float r1, float w, int color) {
      HudCanvas.DefaultImpls.tick(this, cx, cy, deg, r0, r1, w, color);
   }

   @Override
   public void arc(float cx, float cy, float outer, float inner, double startDeg, double endDeg, int color, int segments) {
      HudCanvas.DefaultImpls.arc(this, cx, cy, outer, inner, startDeg, endDeg, color, segments);
   }

   @Override
   public void dashedLine(float x0, float y0, float x1, float y1, float w, float dash, float gap, int color) {
      HudCanvas.DefaultImpls.dashedLine(this, x0, y0, x1, y1, w, dash, gap, color);
   }

   @Override
   public void rectOutline(float x0, float y0, float x1, float y1, float w, int color) {
      HudCanvas.DefaultImpls.rectOutline(this, x0, y0, x1, y1, w, color);
   }

   @Override
   public void diamond(float cx, float cy, float half, int color) {
      HudCanvas.DefaultImpls.diamond(this, cx, cy, half, color);
   }

   @Override
   public void diamondOutline(float cx, float cy, float half, float w, int color) {
      HudCanvas.DefaultImpls.diamondOutline(this, cx, cy, half, w, color);
   }

   @Override
   public void ring(float cx, float cy, float radius, float w, int color, int segments) {
      HudCanvas.DefaultImpls.ring(this, cx, cy, radius, w, color, segments);
   }
}
