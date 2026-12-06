package com.atsuishio.superbwarfare.client.flightdisplay;

import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;

public interface HudCanvas {
   void clear(int var1);

   void line(float var1, float var2, float var3, float var4, float var5, int var6);

   void tri(float var1, float var2, float var3, float var4, float var5, float var6, int var7);

   void poly(@NotNull float[] var1, int var2);

   void disc(float var1, float var2, float var3, float var4, int var5, int var6);

   void text(@NotNull String var1, float var2, float var3, float var4, int var5, @NotNull DisplayDraw.Align var6);

   void flush();

   void tick(float var1, float var2, double var3, float var5, float var6, float var7, int var8);

   void arc(float var1, float var2, float var3, float var4, double var5, double var7, int var9, int var10);

   void dashedLine(float var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8);

   void rectOutline(float var1, float var2, float var3, float var4, float var5, int var6);

   void diamond(float var1, float var2, float var3, int var4);

   void diamondOutline(float var1, float var2, float var3, float var4, int var5);

   void ring(float var1, float var2, float var3, float var4, int var5, int var6);

      public static final class DefaultImpls {
      // $VF: synthetic method
      public static void disc$default(HudCanvas var0, float var1, float var2, float var3, float var4, int var5, int var6, int var7, Object var8) {
         if (var8 != null) {
            throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: disc");
         } else {
            if ((var7 & 32) != 0) {
               var6 = 64;
            }

            var0.disc(var1, var2, var3, var4, var5, var6);
         }
      }

      // $VF: synthetic method
      public static void text$default(HudCanvas var0, String var1, float var2, float var3, float var4, int var5, DisplayDraw.Align var6, int var7, Object var8) {
         if (var8 != null) {
            throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: text");
         } else {
            if ((var7 & 32) != 0) {
               var6 = DisplayDraw.Align.CENTER;
            }

            var0.text(var1, var2, var3, var4, var5, var6);
         }
      }

      public static void flush(@NotNull HudCanvas $this) {
      }

      public static void tick(@NotNull HudCanvas $this, float cx, float cy, double deg, float r0, float r1, float w, int color) {
         double a = Math.toRadians(deg);
         float sx = (float)Math.sin(a);
         float sy = -((float)Math.cos(a));
         $this.line(cx + sx * r0, cy + sy * r0, cx + sx * r1, cy + sy * r1, w, color);
      }

      public static void arc(@NotNull HudCanvas $this, float cx, float cy, float outer, float inner, double startDeg, double endDeg, int color, int segments) {
         double span = endDeg - startDeg;
         if (!(Math.abs(span) < 1.0E-4)) {
            int n = Math.max(2, segments);
            float inR = RangesKt.coerceAtLeast(inner, 0.0F);

            for (int k = 0; k < n; k++) {
               double a0 = Math.toRadians(startDeg + span * k / n);
               double a1 = Math.toRadians(startDeg + span * (k + 1) / n);
               float sx0 = (float)Math.sin(a0);
               float sy0 = -((float)Math.cos(a0));
               float sx1 = (float)Math.sin(a1);
               float sy1 = -((float)Math.cos(a1));
               if (inR <= 0.0F) {
                  $this.tri(cx, cy, cx + sx0 * outer, cy + sy0 * outer, cx + sx1 * outer, cy + sy1 * outer, color);
               } else {
                  $this.tri(cx + sx0 * inR, cy + sy0 * inR, cx + sx0 * outer, cy + sy0 * outer, cx + sx1 * outer, cy + sy1 * outer, color);
                  $this.tri(cx + sx0 * inR, cy + sy0 * inR, cx + sx1 * outer, cy + sy1 * outer, cx + sx1 * inR, cy + sy1 * inR, color);
               }
            }
         }
      }

      // $VF: synthetic method
      public static void arc$default(
         HudCanvas var0, float var1, float var2, float var3, float var4, double var5, double var7, int var9, int var10, int var11, Object var12
      ) {
         if (var12 != null) {
            throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: arc");
         } else {
            if ((var11 & 128) != 0) {
               var10 = 48;
            }

            var0.arc(var1, var2, var3, var4, var5, var7, var9, var10);
         }
      }

      public static void dashedLine(@NotNull HudCanvas $this, float x0, float y0, float x1, float y1, float w, float dash, float gap, int color) {
         float dx = x1 - x0;
         float dy = y1 - y0;
         float len = (float)Math.hypot(dx, dy);
         if (!(len < 1.0E-4F) && !(dash <= 0.0F)) {
            float ux = dx / len;
            float uy = dy / len;
            float pos = 0.0F;

            for (float step = dash + RangesKt.coerceAtLeast(gap, 1.0F); pos < len; pos += step) {
               float end = Math.min(pos + dash, len);
               $this.line(x0 + ux * pos, y0 + uy * pos, x0 + ux * end, y0 + uy * end, w, color);
            }
         }
      }

      public static void rectOutline(@NotNull HudCanvas $this, float x0, float y0, float x1, float y1, float w, int color) {
         $this.line(x0, y0, x1, y0, w, color);
         $this.line(x0, y1, x1, y1, w, color);
         $this.line(x0, y0, x0, y1, w, color);
         $this.line(x1, y0, x1, y1, w, color);
      }

      public static void diamond(@NotNull HudCanvas $this, float cx, float cy, float half, int color) {
         float[] var5 = new float[]{cx, cy - half, cx + half, cy, cx, cy + half, cx - half, cy};
         $this.poly(var5, color);
      }

      public static void diamondOutline(@NotNull HudCanvas $this, float cx, float cy, float half, float w, int color) {
         $this.line(cx, cy - half, cx + half, cy, w, color);
         $this.line(cx + half, cy, cx, cy + half, w, color);
         $this.line(cx, cy + half, cx - half, cy, w, color);
         $this.line(cx - half, cy, cx, cy - half, w, color);
      }

      public static void ring(@NotNull HudCanvas $this, float cx, float cy, float radius, float w, int color, int segments) {
         $this.disc(cx, cy, radius + w / 2.0F, RangesKt.coerceAtLeast(radius - w / 2.0F, 0.0F), color, segments);
      }

      // $VF: synthetic method
      public static void ring$default(HudCanvas var0, float var1, float var2, float var3, float var4, int var5, int var6, int var7, Object var8) {
         if (var8 != null) {
            throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: ring");
         } else {
            if ((var7 & 32) != 0) {
               var6 = 64;
            }

            var0.ring(var1, var2, var3, var4, var5, var6);
         }
      }
   }
}
