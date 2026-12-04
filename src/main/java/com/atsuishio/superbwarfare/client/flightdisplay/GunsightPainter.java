package com.atsuishio.superbwarfare.client.flightdisplay;

import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;

public final class GunsightPainter {
   @NotNull
   public static final GunsightPainter INSTANCE = new GunsightPainter();
   private static final double TIME_OF_FLIGHT = 0.7;
   private static final double GRAVITY_DROP = 0.6;
   private static final double MAX_LEAD = 9.0;
   private static final double LAG = 0.25;
   private static final double MIL = 0.0573;
   private static final double MAX_GAP = 0.2;
   private static long lastNanos;
   @NotNull
   private static final Quaterniond lastPose = new Quaterniond();
   private static double leadRight;
   private static double leadUp = -0.6;

   private GunsightPainter() {
   }

   public final void paint(
      @NotNull GuiGraphics g,
      @NotNull FlightDisplayState s,
      @NotNull HudPainter.Frame f,
      int rgb,
      @NotNull HudStyleCatalog.GunsightStyle style,
      boolean live,
      int targetSize,
      float logicalSpan,
      boolean locked
   ) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(f, "f");
      Intrinsics.checkNotNullParameter(style, "style");
      HudPainter.StrokeStyle stroke = f.getStrokeStyle();
      Pair point = HudPainter.INSTANCE.pointRing$superbwarfare(stroke);
      float baseStroke = stroke.width(3.5F);
      int baseSegs = HudRasterPolicy.INSTANCE.ringSegments((float)(2.8649999999999998 * f.getPxPerDeg()), targetSize, logicalSpan);
      GuiGraphicsHudCanvas canvas = new GuiGraphicsHudCanvas(g);
      paintCanvas$default(this, canvas, s, f, rgb, style, live, targetSize, logicalSpan, locked, point, baseStroke, baseSegs, null, 4096, null);
      canvas.flush();
   }

   // $VF: synthetic method
   public static void paint$default(
      GunsightPainter var0,
      GuiGraphics var1,
      FlightDisplayState var2,
      HudPainter.Frame var3,
      int var4,
      HudStyleCatalog.GunsightStyle var5,
      boolean var6,
      int var7,
      float var8,
      boolean var9,
      int var10,
      Object var11
   ) {
      if ((var10 & 64) != 0) {
         var7 = 512;
      }

      if ((var10 & 128) != 0) {
         var8 = 512.0F;
      }

      if ((var10 & 256) != 0) {
         var9 = false;
      }

      var0.paint(var1, var2, var3, var4, var5, var6, var7, var8, var9);
   }

   public final void paintCanvas(
      @NotNull HudCanvas c,
      @NotNull FlightDisplayState s,
      @NotNull HudPainter.Frame f,
      int rgb,
      @NotNull HudStyleCatalog.GunsightStyle style,
      boolean live,
      int targetSize,
      float logicalSpan,
      boolean locked,
      @NotNull Pair<Float, Float> pointRing,
      float baseStroke,
      int baseSegs,
      @Nullable Pair<Double, Double> overrideLeadDeg
   ) {
      Intrinsics.checkNotNullParameter(c, "c");
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(f, "f");
      Intrinsics.checkNotNullParameter(style, "style");
      Intrinsics.checkNotNullParameter(pointRing, "pointRing");
      int color = 0xFF000000 | rgb & 16777215;
      int dimColor = this.scaleBrightness(color, 0.58F);
      c.clear(-16777216);
      HudPainter.StrokeStyle stroke = f.getStrokeStyle();
      float k = f.getPxPerDeg();
      float bx = f.getBoreX();
      float by = f.getBoreY();
      float wMain = baseStroke;
      float wThin = stroke.width(2.3F);
      float wBold = stroke.width(4.8F);
      float pipR = Math.max(stroke.width(8.5F), stroke.guiSize(3.6F, 8.5F)) / 2.0F;
      float dotOut = ((Number)pointRing.component1()).floatValue();
      float dotIn = ((Number)pointRing.component2()).floatValue();
      float px = bx;
      float py = by;
      if (style.getGyro()) {
         Pair var10000 = overrideLeadDeg;
         if (overrideLeadDeg == null) {
            var10000 = this.updateGyroLead(s, live);
         }

         Pair lead = var10000;
         float clampR = paintCanvas$mil(k, 52.0);
         px = this.keepOn(
            !live && overrideLeadDeg == null ? bx : (float)(bx + ((Number)lead.getFirst()).doubleValue() * k),
            f.getLeft() + clampR + 4.0F,
            f.getRight() - clampR - 4.0F
         );
         py = this.keepOn(
            !live && overrideLeadDeg == null ? (float)(by + 0.6 * k) : (float)(by - ((Number)lead.getSecond()).doubleValue() * k),
            f.getTop() + clampR + 4.0F,
            f.getBottom() - clampR - 4.0F
         );
      }

      switch (style) {
         case REFLECTOR:
            c.ring(bx, by, paintCanvas$mil(k, 50.0), wBold, color, baseSegs);
            paintCanvas$hollowDot(c, dotOut, dotIn, color, bx, by);
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 8.0), paintCanvas$mil(k, 40.0), baseStroke, color);
            break;
         case REVI:
         case REVI_16B: {
            c.ring(bx, by, paintCanvas$mil(k, 50.0), wBold, color, baseSegs);
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 8.0), paintCanvas$mil(k, 95.0), baseStroke, color);
            float tk = paintCanvas$mil(k, 3.6);

            for (int i = 1; i < 8; i++) {
               float d = paintCanvas$mil(k, i * 12.5);
               c.line(bx - d, by - tk, bx - d, by + tk, wThin, color);
               c.line(bx + d, by - tk, bx + d, by + tk, wThin, color);
               c.line(bx - tk, by - d, bx + tk, by - d, wThin, color);
               c.line(bx - tk, by + d, bx + tk, by + d, wThin, color);
            }
            break;
         }
         case GYRO:
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 6.0), paintCanvas$mil(k, 18.0), baseStroke, dimColor);
            paintCanvas$solidPipper$default(c, pipR, color, px, py, 0.0F, 32, null);
            diamondRing$default(
               this, c, px, py, paintCanvas$mil(k, 50.0), 8, Math.max(stroke.width(16.0F), stroke.guiSize(5.5F, 16.0F)) / 2.0F, color, 0.0, 128, null
            );
            break;
         case REVI_C12:
            c.ring(bx, by, paintCanvas$mil(k, 50.0), baseStroke, color, baseSegs);
            float r0 = paintCanvas$mil(k, 10.0);
            float rH = paintCanvas$mil(k, 110.0);
            float rU = paintCanvas$mil(k, 78.0);
            float rD = paintCanvas$mil(k, 122.0);
            c.line(bx - rH, by, bx - r0, by, wThin, color);
            c.line(bx + r0, by, bx + rH, by, wThin, color);
            c.line(bx, by - rU, bx, by - r0, wThin, color);
            c.line(bx, by + r0, bx, by + rD, wThin, color);
            double[] var234 = new double[]{25.0, 50.0, 75.0, 100.0};
            double[] var221 = var234;
            int var235 = 0;

            for (int var245 = var234.length; var235 < var245; var235++) {
               double m = var221[var235];
               float d = paintCanvas$mil(k, m);
               float h = paintCanvas$mil(k, m != 50.0 && m != 100.0 ? 3.5 : 6.0);
               c.line(bx - d, by - h, bx - d, by + h, wThin, color);
               c.line(bx + d, by - h, bx + d, by + h, wThin, color);
            }

            var234 = new double[]{25.0, 50.0, 75.0, 100.0};
            var221 = var234;
            int var237 = 0;

            for (int var246 = var234.length; var237 < var246; var237++) {
               double m = var221[var237];
               float d = paintCanvas$mil(k, m);
               float w = paintCanvas$mil(k, m != 50.0 && m != 100.0 ? 4.5 : 8.0);
               c.line(bx - w, by + d, bx + w, by + d, wThin, color);
            }

            c.line(bx - paintCanvas$mil(k, 4.5), by - paintCanvas$mil(k, 25.0), bx + paintCanvas$mil(k, 4.5), by - paintCanvas$mil(k, 25.0), wThin, color);
            break;
         case REVI_3B:
            c.ring(bx, by, paintCanvas$mil(k, 50.0), baseStroke, color, baseSegs);
            paintCanvas$hollowDot(c, dotOut, dotIn, color, bx, by);
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 9.0), paintCanvas$mil(k, 46.0), wThin, color);
            float o0 = paintCanvas$mil(k, 56.0);
            float o1 = paintCanvas$mil(k, 102.0);
            c.line(bx - o1, by, bx - o0, by, wBold, color);
            c.line(bx + o0, by, bx + o1, by, wBold, color);
            c.line(bx, by - o1, bx, by - o0, wBold, color);
            c.line(bx, by + o0, bx, by + o1, wBold, color);
            double[] var187 = new double[]{25.0, 75.0};
            double[] var150 = var187;
            int var188 = 0;

            for (int var220 = var187.length; var188 < var220; var188++) {
               double m = var150[var188];
               float d = paintCanvas$mil(k, m);
               float h = paintCanvas$mil(k, 4.5);
               c.line(bx - d, by - h, bx - d, by + h, wThin, color);
               c.line(bx + d, by - h, bx + d, by + h, wThin, color);
            }
            break;
         case SIKTE_4R:
            this.fixedTopCross(c, bx, by, paintCanvas$mil(k, 6.0), paintCanvas$mil(k, 16.0), wThin, dimColor);
            float r = paintCanvas$mil(k, 48.0);
            c.ring(px, py, r, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, r));
            paintCanvas$solidPipper$default(c, pipR, color, px, py, 0.0F, 32, null);

            for (int i = 0; i < 6; i++) {
               c.tick(px, py, i * 60.0, r - paintCanvas$mil(k, 11.0), r, wMain, color);
            }

            double[] var148 = new double[]{0.0, 90.0, 180.0, 270.0};
            double[] var99 = var148;
            int var149 = 0;

            for (int var186 = var148.length; var149 < var186; var149++) {
               double deg = var99[var149];
               c.tick(px, py, deg, r, r + paintCanvas$mil(k, 8.0), wThin, color);
            }
            break;
         case SIKTE_S6:
            this.fixedTopCross(c, bx, by, paintCanvas$mil(k, 5.0), paintCanvas$mil(k, 15.0), wThin, dimColor);
            float r = paintCanvas$mil(k, 50.0);

            for (int i = 0; i < 6; i++) {
               double start = i * 60.0 + 10.0;
               c.arc(px, py, r + wMain / 2.0F, RangesKt.coerceAtLeast(r - wMain / 2.0F, 0.0F), start, start + 40.0, color, 16);
            }

            double[] var146 = new double[]{0.0, 90.0, 180.0, 270.0};
            double[] var97 = var146;
            int var147 = 0;

            for (int var185 = var146.length; var147 < var185; var147++) {
               double deg = var97[var147];
               c.tick(px, py, deg, r + paintCanvas$mil(k, 4.0), r + paintCanvas$mil(k, 16.0), wMain, color);
            }

            paintCanvas$solidPipper(c, pipR, color, px, py, 1.1F);
            break;
         case US_MK8: {
            float rIn = paintCanvas$mil(k, 25.0);
            float rMid = paintCanvas$mil(k, 50.0);
            float rOut = paintCanvas$mil(k, 100.0);
            c.ring(bx, by, rMid, baseStroke, color, baseSegs);
            c.ring(bx, by, rOut, wThin, color, paintCanvas$segs(targetSize, logicalSpan, rOut));
            paintCanvas$hollowDot(c, dotOut, dotIn, color, bx, by);
            float b1 = paintCanvas$mil(k, 118.0);
            c.line(bx - b1, by, bx - rMid, by, baseStroke, color);
            c.line(bx + rMid, by, bx + b1, by, baseStroke, color);
            c.line(bx, by - b1, bx, by - rMid, baseStroke, color);
            c.line(bx, by + rMid, bx, by + b1, baseStroke, color);
            float tk = paintCanvas$mil(k, 4.0);
            c.line(bx - rIn, by - tk, bx - rIn, by + tk, wThin, color);
            c.line(bx + rIn, by - tk, bx + rIn, by + tk, wThin, color);
            c.line(bx - tk, by - rIn, bx + tk, by - rIn, wThin, color);
            c.line(bx - tk, by + rIn, bx + tk, by + rIn, wThin, color);
            break;
         }
         case US_K14: {
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 6.0), paintCanvas$mil(k, 22.0), wThin, dimColor);
            paintCanvas$solidPipper$default(c, pipR, color, px, py, 0.0F, 32, null);
            float dHalf = Math.max(stroke.width(15.0F), stroke.guiSize(5.5F, 15.0F)) / 2.0F;
            this.diamondRing(c, px, py, paintCanvas$mil(k, 46.0), 6, dHalf, color, 30.0);
            break;
         }
         case US_A4: {
            c.line(bx - paintCanvas$mil(k, 18.0), by, bx + paintCanvas$mil(k, 18.0), by, wThin, dimColor);
            c.line(bx, by - paintCanvas$mil(k, 16.0), bx, by + paintCanvas$mil(k, 6.0), wThin, dimColor);
            paintCanvas$solidPipper$default(c, pipR, color, px, py, 0.0F, 32, null);
            float r = paintCanvas$mil(k, 46.0);
            float dHalf = Math.max(stroke.width(13.0F), stroke.guiSize(4.8F, 13.0F)) / 2.0F;
            this.diamondRing(c, px, py, r, 6, dHalf, color, 0.0);
            float rArc = paintCanvas$mil(k, 60.0);
            c.arc(px, py, rArc + wThin / 2.0F, RangesKt.coerceAtLeast(rArc - wThin / 2.0F, 0.0F), 125.0, 235.0, dimColor, 24);
            double[] var215 = new double[]{135.0, 157.5, 180.0, 202.5, 225.0};
            double[] var184 = var215;
            int var216 = 0;

            for (int var231 = var215.length; var216 < var231; var216++) {
               double deg = var184[var216];
               c.tick(px, py, deg, rArc, rArc + paintCanvas$mil(k, 5.0), wThin, color);
            }
            break;
         }
         case US_MG10:
            float r = paintCanvas$mil(k, 55.0);
            c.ring(bx, by, r, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, r));
            paintCanvas$hollowDot(c, dotOut, dotIn, color, bx, by);
            c.line(bx - paintCanvas$mil(k, 95.0), by, bx - r - paintCanvas$mil(k, 6.0), by, wBold, color);
            c.line(bx + r + paintCanvas$mil(k, 6.0), by, bx + paintCanvas$mil(k, 95.0), by, wBold, color);
            c.line(bx, by - paintCanvas$mil(k, 72.0), bx, by - r - paintCanvas$mil(k, 4.0), baseStroke, color);
            c.line(bx, by + r + paintCanvas$mil(k, 4.0), bx, by + paintCanvas$mil(k, 72.0), baseStroke, color);
            double[] var141 = new double[]{18.0, 36.0};
            double[] var93 = var141;
            int var142 = 0;

            for (int var183 = var141.length; var142 < var183; var142++) {
               double m = var93[var142];
               float d = paintCanvas$mil(k, m);
               float w = paintCanvas$mil(k, 5.0);
               c.line(bx - w, by - d, bx + w, by - d, wThin, color);
               c.line(bx - w, by + d, bx + w, by + d, wThin, color);
            }
            break;
         case US_ASG14:
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 5.0), paintCanvas$mil(k, 16.0), wThin, dimColor);
            float r = paintCanvas$mil(k, 50.0);

            for (int q = 0; q < 4; q++) {
               double base = q * 90.0;
               c.arc(px, py, r + wMain / 2.0F, RangesKt.coerceAtLeast(r - wMain / 2.0F, 0.0F), base - 32.0, base + 32.0, color, 20);
            }

            for (int i = 0; i < 12; i++) {
               double deg = i * 30.0;
               float len = i % 3 == 0 ? paintCanvas$mil(k, 10.0) : paintCanvas$mil(k, 5.5);
               c.tick(px, py, deg, r, r + len, i % 3 == 0 ? wMain : wThin, color);
            }

            paintCanvas$solidPipper(c, pipR, color, px, py, 1.15F);
            c.line(bx - paintCanvas$mil(k, 8.0), by + paintCanvas$mil(k, 68.0), bx + paintCanvas$mil(k, 8.0), by + paintCanvas$mil(k, 68.0), wThin, dimColor);
            if (locked) {
               c.diamondOutline(px, py, paintCanvas$mil(k, 16.0), wThin, color);
            }
            break;
         case US_NORSIGHT:
            float ch = paintCanvas$mil(k, 8.0);
            c.line(bx - ch, by + ch * 0.6F, bx, by, wThin, dimColor);
            c.line(bx + ch, by + ch * 0.6F, bx, by, wThin, dimColor);
            float r = paintCanvas$mil(k, 40.0);
            c.ring(px, py, r, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, r));
            double[] var179 = new double[]{0.0, 90.0, 180.0, 270.0};
            double[] var137 = var179;
            int var180 = 0;

            for (int var211 = var179.length; var180 < var211; var180++) {
               double deg = var137[var180];
               c.tick(px, py, deg, r - paintCanvas$mil(k, 10.0), r, wMain, color);
            }

            paintCanvas$solidPipper$default(c, pipR, color, px, py, 0.0F, 32, null);
            c.line(bx, by + paintCanvas$mil(k, 16.0), bx, by + paintCanvas$mil(k, 88.0), wThin, dimColor);
            var179 = new double[]{20.0, 40.0, 60.0, 80.0};
            var137 = var179;
            int var182 = 0;

            for (int var212 = var179.length; var182 < var212; var182++) {
               double m = var137[var182];
               float w = paintCanvas$mil(k, m != 40.0 && m != 80.0 ? 6.0 : 10.0);
               c.line(bx - w, by + paintCanvas$mil(k, m), bx + w, by + paintCanvas$mil(k, m), wThin, dimColor);
            }
            break;
         case UK_MK2_GGS: {
            c.line(bx - paintCanvas$mil(k, 32.0), by, bx - paintCanvas$mil(k, 8.0), by, wThin, dimColor);
            c.line(bx + paintCanvas$mil(k, 8.0), by, bx + paintCanvas$mil(k, 32.0), by, wThin, dimColor);
            c.line(bx, by - paintCanvas$mil(k, 22.0), bx, by - paintCanvas$mil(k, 6.0), wThin, dimColor);
            c.line(bx, by + paintCanvas$mil(k, 6.0), bx, by + paintCanvas$mil(k, 22.0), wThin, dimColor);
            paintCanvas$solidPipper$default(c, pipR, color, px, py, 0.0F, 32, null);
            float dHalf = Math.max(stroke.width(13.0F), stroke.guiSize(4.8F, 13.0F)) / 2.0F;
            this.diamondRing(c, px, py, paintCanvas$mil(k, 44.0), 6, dHalf, color, 0.0);
            break;
         }
         case UK_FERRANTI:
            c.ring(bx, by, paintCanvas$mil(k, 7.0), wThin, dimColor, 24);
            float r = paintCanvas$mil(k, 48.0);
            paintCanvas$solidPipper$default(c, pipR, color, px, py, 0.0F, 32, null);

            for (int i = 0; i < 6; i++) {
               double deg = i * 60.0;
               c.tick(px, py, deg, r - paintCanvas$mil(k, 14.0), r + paintCanvas$mil(k, 4.0), wMain, color);
               c.arc(px, py, r + wThin / 2.0F, RangesKt.coerceAtLeast(r - wThin / 2.0F, 0.0F), deg + 12.0, deg + 48.0, dimColor, 12);
            }

            double[] var135 = new double[]{150.0, 180.0, 210.0};
            double[] var89 = var135;
            int var136 = 0;

            for (int var178 = var135.length; var136 < var178; var136++) {
               double deg = var89[var136];
               c.tick(px, py, deg, r + paintCanvas$mil(k, 6.0), r + paintCanvas$mil(k, 13.0), wThin, color);
            }
            break;
         case FR_TYPE83:
            float r = paintCanvas$mil(k, 45.0);
            c.ring(bx, by, r, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, r));
            paintCanvas$hollowDot(c, dotOut, dotIn, color, bx, by);
            double[] var130 = new double[]{0.0, 90.0, 180.0, 270.0};
            double[] var86 = var130;
            int var131 = 0;

            for (int var176 = var130.length; var131 < var176; var131++) {
               double deg = var86[var131];
               c.tick(bx, by, deg, r - paintCanvas$mil(k, 15.0), r + paintCanvas$mil(k, 12.0), wMain, color);
            }

            c.line(bx, by + r + paintCanvas$mil(k, 12.0), bx, by + paintCanvas$mil(k, 92.0), wThin, color);
            var130 = new double[]{65.0, 80.0, 92.0};
            var86 = var130;
            int var133 = 0;

            for (int var177 = var130.length; var133 < var177; var133++) {
               double m = var86[var133];
               float w = paintCanvas$mil(k, m == 80.0 ? 9.0 : 5.5);
               c.line(bx - w, by + paintCanvas$mil(k, m), bx + w, by + paintCanvas$mil(k, m), wThin, color);
            }
            break;
         case FR_T100: {
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 5.0), paintCanvas$mil(k, 16.0), wThin, dimColor);
            float r = paintCanvas$mil(k, 48.0);

            for (int i = 0; i < 8; i++) {
               c.arc(px, py, r + wThin / 2.0F, RangesKt.coerceAtLeast(r - wThin / 2.0F, 0.0F), i * 45.0 + 8.0, i * 45.0 + 37.0, color, 10);
            }

            float dHalf = Math.max(stroke.width(14.0F), stroke.guiSize(5.0F, 14.0F)) / 2.0F;
            this.diamondRing(c, px, py, r, 4, dHalf, color, 0.0);
            paintCanvas$solidPipper$default(c, pipR, color, px, py, 0.0F, 32, null);
            break;
         }
         case FR_CSF97:
         case FR_CSF97_FIXED:
            float cx = style.getGyro() ? px : bx;
            float cy = style.getGyro() ? py : by;
            if (style.getGyro()) {
               float ch = paintCanvas$mil(k, 9.0);
               c.line(bx - ch, by + ch * 0.6F, bx, by, wThin, dimColor);
               c.line(bx + ch, by + ch * 0.6F, bx, by, wThin, dimColor);
            }

            float r = paintCanvas$mil(k, 52.0);

            for (int i = 0; i < 4; i++) {
               double start = i * 90.0 + 12.0;
               c.arc(cx, cy, r + wMain / 2.0F, RangesKt.coerceAtLeast(r - wMain / 2.0F, 0.0F), start, start + 66.0, color, 18);
            }

            for (int i = 0; i < 8; i++) {
               float len = i % 2 == 0 ? paintCanvas$mil(k, 10.0) : paintCanvas$mil(k, 5.5);
               c.tick(cx, cy, i * 45.0, r, r + len, wThin, color);
            }

            c.line(cx - paintCanvas$mil(k, 92.0), cy, cx - r - paintCanvas$mil(k, 10.0), cy, wBold, color);
            c.line(cx + r + paintCanvas$mil(k, 10.0), cy, cx + paintCanvas$mil(k, 92.0), cy, wBold, color);
            if (style.getGyro()) {
               paintCanvas$solidPipper(c, pipR, color, cx, cy, 1.1F);
            } else {
               paintCanvas$hollowDot(c, dotOut, dotIn, color, cx, cy);
            }

            c.line(bx, by + paintCanvas$mil(k, 20.0), bx, by + paintCanvas$mil(k, 92.0), wThin, dimColor);
            double[] var206 = new double[]{30.0, 50.0, 70.0, 90.0};
            double[] var175 = var206;
            int var207 = 0;

            for (int var228 = var206.length; var207 < var228; var207++) {
               double m = var175[var207];
               c.line(bx - paintCanvas$mil(k, 6.5), by + paintCanvas$mil(k, m), bx + paintCanvas$mil(k, 6.5), by + paintCanvas$mil(k, m), wThin, dimColor);
            }
            break;
         case RU_PBP1:
            float r1 = paintCanvas$mil(k, 30.0);
            float r2 = paintCanvas$mil(k, 60.0);
            c.ring(bx, by, r1, wThin, color, paintCanvas$segs(targetSize, logicalSpan, r1));
            c.ring(bx, by, r2, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, r2));
            paintCanvas$hollowDot(c, dotOut, dotIn, color, bx, by);
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 7.0), paintCanvas$mil(k, 96.0), wThin, color);
            double[] var169 = new double[]{15.0, 45.0, 75.0, 90.0};
            double[] var126 = var169;
            int var170 = 0;

            for (int var202 = var169.length; var170 < var202; var170++) {
               double m = var126[var170];
               float d = paintCanvas$mil(k, m);
               float h = paintCanvas$mil(k, m != 45.0 && m != 90.0 ? 3.2 : 5.5);
               c.line(bx - d, by - h, bx - d, by + h, wThin, color);
               c.line(bx + d, by - h, bx + d, by + h, wThin, color);
            }

            var169 = new double[]{20.0, 40.0, 80.0};
            var126 = var169;
            int var172 = 0;

            for (int var203 = var169.length; var172 < var203; var172++) {
               double m = var126[var172];
               float d = paintCanvas$mil(k, m);
               float w = paintCanvas$mil(k, 4.5);
               c.line(bx - w, by + d, bx + w, by + d, wThin, color);
               c.line(bx - w, by - d, bx + w, by - d, wThin, color);
            }
            break;
         case RU_PKI: {
            float r = paintCanvas$mil(k, 50.0);
            c.ring(bx, by, r, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, r));
            paintCanvas$hollowDot(c, dotOut, dotIn, color, bx, by);
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 10.0), paintCanvas$mil(k, 44.0), wThin, color);
            double[] var124 = new double[]{0.0, 90.0, 180.0, 270.0};
            double[] var80 = var124;
            int var125 = 0;

            for (int var168 = var124.length; var125 < var168; var125++) {
               double deg = var80[var125];
               c.tick(bx, by, deg, r, r + paintCanvas$mil(k, 20.0), wBold, color);
            }

            float tk = paintCanvas$mil(k, 4.5);
            c.line(bx - paintCanvas$mil(k, 25.0), by - tk, bx - paintCanvas$mil(k, 25.0), by + tk, wThin, color);
            c.line(bx + paintCanvas$mil(k, 25.0), by - tk, bx + paintCanvas$mil(k, 25.0), by + tk, wThin, color);
            break;
         }
         case RU_ASP3N: {
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 5.0), paintCanvas$mil(k, 18.0), wThin, dimColor);
            paintCanvas$solidPipper$default(c, pipR, color, px, py, 0.0F, 32, null);
            float rIn = paintCanvas$mil(k, 26.0);
            float rOut = paintCanvas$mil(k, 50.0);

            for (int i = 0; i < 6; i++) {
               double deg = i * 60.0 + 30.0;
               c.tick(px, py, deg, rIn, rOut, wBold, color);
            }

            for (int i = 0; i < 6; i++) {
               double a = Math.toRadians(i * 60.0);
               c.disc(px + (float)(rOut * Math.sin(a)), py - (float)(rOut * Math.cos(a)), wMain * 0.7F, 0.0F, color, 12);
            }
            break;
         }
         case RU_ASP5N:
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 5.0), paintCanvas$mil(k, 16.0), wThin, dimColor);
            paintCanvas$solidPipper$default(c, pipR, color, px, py, 0.0F, 32, null);
            float r = paintCanvas$mil(k, 48.0);

            for (int i = 0; i < 6; i++) {
               c.arc(px, py, r + wMain / 2.0F, RangesKt.coerceAtLeast(r - wMain / 2.0F, 0.0F), i * 60.0 + 10.0, i * 60.0 + 50.0, color, 14);
            }

            for (int i = 0; i < 12; i++) {
               double deg = i * 30.0;
               float inner = i % 2 == 0 ? r - paintCanvas$mil(k, 11.0) : r;
               float outer = r + paintCanvas$mil(k, i % 3 == 0 ? 9.0 : 5.0);
               c.tick(px, py, deg, inner, outer, i % 3 == 0 ? wMain : wThin, color);
            }

            c.line(px - paintCanvas$mil(k, 78.0), py, px - r - paintCanvas$mil(k, 12.0), py, wThin, color);
            c.line(px + r + paintCanvas$mil(k, 12.0), py, px + paintCanvas$mil(k, 78.0), py, wThin, color);
            break;
         case RU_ASP_PFD21:
            float ch = paintCanvas$mil(k, 8.0);
            c.line(bx - ch, by + ch * 0.6F, bx, by, wThin, dimColor);
            c.line(bx + ch, by + ch * 0.6F, bx, by, wThin, dimColor);
            float r = paintCanvas$mil(k, 48.0);
            c.ring(px, py, r, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, r));
            c.arc(px, py, r - paintCanvas$mil(k, 4.0), RangesKt.coerceAtLeast(r - paintCanvas$mil(k, 4.0) - wBold, 0.0F), 0.0, 225.0, color, 40);
            double[] var162 = new double[]{0.0, 90.0, 180.0, 270.0};
            double[] var119 = var162;
            int var163 = 0;

            for (int var198 = var162.length; var163 < var198; var163++) {
               double deg = var119[var163];
               c.tick(px, py, deg, r, r + paintCanvas$mil(k, 12.0), wMain, color);
            }

            paintCanvas$solidPipper(c, pipR, color, px, py, 1.1F);
            c.line(bx, by + paintCanvas$mil(k, 22.0), bx, by + paintCanvas$mil(k, 96.0), wThin, dimColor);
            var162 = new double[]{35.0, 55.0, 75.0, 95.0};
            var119 = var162;
            int var165 = 0;

            for (int var199 = var162.length; var165 < var199; var165++) {
               double m = var119[var165];
               c.line(bx - paintCanvas$mil(k, 6.0), by + paintCanvas$mil(k, m), bx + paintCanvas$mil(k, 6.0), by + paintCanvas$mil(k, m), wThin, dimColor);
            }
            break;
         case RU_ASP17:
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 5.0), paintCanvas$mil(k, 15.0), wThin, dimColor);
            float r = paintCanvas$mil(k, 50.0);
            c.ring(px, py, r, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, r));

            for (int i = 0; i < 9; i++) {
               c.arc(
                  px,
                  py,
                  r - paintCanvas$mil(k, 4.5),
                  RangesKt.coerceAtLeast(r - paintCanvas$mil(k, 4.5) - wMain, 0.0F),
                  i * 30.0 + 4.0,
                  i * 30.0 + 26.0,
                  color,
                  8
               );
            }

            c.line(px - paintCanvas$mil(k, 84.0), py, px - r - paintCanvas$mil(k, 6.0), py, wBold, color);
            c.line(px + r + paintCanvas$mil(k, 6.0), py, px + paintCanvas$mil(k, 84.0), py, wBold, color);
            double[] var115 = new double[]{0.0, 90.0, 180.0, 270.0};
            double[] var74 = var115;
            int var116 = 0;

            for (int var160 = var115.length; var116 < var160; var116++) {
               double deg = var74[var116];
               c.tick(px, py, deg, r, r + paintCanvas$mil(k, 10.0), wMain, color);
            }

            paintCanvas$solidPipper(c, pipR, color, px, py, 1.2F);
            c.line(bx, by + paintCanvas$mil(k, 20.0), bx, by + paintCanvas$mil(k, 102.0), wThin, dimColor);
            var115 = new double[]{30.0, 50.0, 70.0, 90.0};
            var74 = var115;
            int var118 = 0;

            for (int var161 = var115.length; var118 < var161; var118++) {
               double m = var74[var118];
               float w = paintCanvas$mil(k, m != 50.0 && m != 90.0 ? 5.5 : 10.0);
               c.line(bx - w, by + paintCanvas$mil(k, m), bx + w, by + paintCanvas$mil(k, m), wThin, dimColor);
            }

            if (locked) {
               c.text("ПР", px + r + paintCanvas$mil(k, 16.0), py - paintCanvas$mil(k, 24.0), 2.3F, color, DisplayDraw.Align.LEFT);
            }
            break;
         case HELI_M73:
            float r1 = paintCanvas$mil(k, 40.0);
            float r2 = paintCanvas$mil(k, 80.0);
            c.ring(bx, by, r1, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, r1));
            c.ring(bx, by, r2, wThin, color, paintCanvas$segs(targetSize, logicalSpan, r2));
            paintCanvas$hollowDot(c, dotOut, dotIn, color, bx, by);
            c.line(bx - paintCanvas$mil(k, 96.0), by, bx - paintCanvas$mil(k, 8.0), by, wThin, color);
            c.line(bx + paintCanvas$mil(k, 8.0), by, bx + paintCanvas$mil(k, 96.0), by, wThin, color);
            c.line(bx, by - paintCanvas$mil(k, 88.0), bx, by - paintCanvas$mil(k, 8.0), wThin, color);
            c.line(bx, by + paintCanvas$mil(k, 8.0), bx, by + paintCanvas$mil(k, 108.0), wThin, color);
            double[] var158 = new double[]{20.0, 40.0, 60.0, 80.0, 100.0};
            double[] var114 = var158;
            int var159 = 0;

            for (int var195 = var158.length; var159 < var195; var159++) {
               double m = var114[var159];
               float w = paintCanvas$mil(k, m != 40.0 && m != 80.0 ? 6.5 : 12.0);
               c.line(bx - w, by + paintCanvas$mil(k, m), bx + w, by + paintCanvas$mil(k, m), wThin, color);
            }
            break;
         case HELI_PKV:
            float r = paintCanvas$mil(k, 45.0);
            c.ring(bx, by, r, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, r));
            paintCanvas$hollowDot(c, dotOut, dotIn, color, bx, by);
            c.line(bx - paintCanvas$mil(k, 82.0), by, bx - paintCanvas$mil(k, 7.0), by, baseStroke, color);
            c.line(bx + paintCanvas$mil(k, 7.0), by, bx + paintCanvas$mil(k, 82.0), by, baseStroke, color);
            c.line(bx, by - paintCanvas$mil(k, 56.0), bx, by - paintCanvas$mil(k, 7.0), wThin, color);
            c.line(bx, by + paintCanvas$mil(k, 7.0), bx, by + paintCanvas$mil(k, 102.0), baseStroke, color);
            double[] var110 = new double[]{15.0, 30.0, 45.0, 60.0, 75.0};
            double[] var70 = var110;
            int var111 = 0;

            for (int var156 = var110.length; var111 < var156; var111++) {
               double m = var70[var111];
               float d = paintCanvas$mil(k, m);
               float h = paintCanvas$mil(k, m != 30.0 && m != 60.0 ? 3.8 : 6.5);
               c.line(bx - d, by - h, bx - d, by + h, wThin, color);
               c.line(bx + d, by - h, bx + d, by + h, wThin, color);
            }

            var110 = new double[]{15.0, 30.0, 45.0, 60.0, 75.0, 90.0};
            var70 = var110;
            int var113 = 0;

            for (int var157 = var110.length; var113 < var157; var113++) {
               double m = var70[var113];
               float w = paintCanvas$mil(k, m != 30.0 && m != 60.0 && m != 90.0 ? 6.0 : 11.0);
               c.line(bx - w, by + paintCanvas$mil(k, m), bx + w, by + paintCanvas$mil(k, m), wThin, color);
            }
            break;
         case HELI_ASP17V:
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 5.0), paintCanvas$mil(k, 15.0), wThin, dimColor);
            float r = paintCanvas$mil(k, 45.0);
            c.ring(px, py, r, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, r));
            c.arc(px, py, r - paintCanvas$mil(k, 4.0), RangesKt.coerceAtLeast(r - paintCanvas$mil(k, 4.0) - baseStroke, 0.0F), 0.0, 240.0, color, 32);
            c.line(px - paintCanvas$mil(k, 78.0), py, px - r - paintCanvas$mil(k, 5.0), py, wBold, color);
            c.line(px + r + paintCanvas$mil(k, 5.0), py, px + paintCanvas$mil(k, 78.0), py, wBold, color);
            double[] var106 = new double[]{0.0, 90.0, 180.0, 270.0};
            double[] var68 = var106;
            int var107 = 0;

            for (int var154 = var106.length; var107 < var154; var107++) {
               double deg = var68[var107];
               c.tick(px, py, deg, r, r + paintCanvas$mil(k, 9.0), wMain, color);
            }

            paintCanvas$solidPipper(c, pipR, color, px, py, 1.15F);
            c.line(bx, by + paintCanvas$mil(k, 18.0), bx, by + paintCanvas$mil(k, 94.0), wThin, dimColor);
            var106 = new double[]{25.0, 50.0, 75.0};
            var68 = var106;
            int var109 = 0;

            for (int var155 = var106.length; var109 < var155; var109++) {
               double m = var68[var109];
               c.line(bx - paintCanvas$mil(k, 8.0), by + paintCanvas$mil(k, m), bx + paintCanvas$mil(k, 8.0), by + paintCanvas$mil(k, m), wThin, dimColor);
            }
            break;
         case HELI_Z9:
            float r = paintCanvas$mil(k, 50.0);
            c.ring(bx, by, r, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, r));
            paintCanvas$hollowDot(c, dotOut, dotIn, color, bx, by);
            double[] deg = new double[]{0.0, 90.0, 180.0, 270.0};
            double[] r2 = deg;
            int var103 = 0;

            for (int a = deg.length; var103 < a; var103++) {
               double degx = r2[var103];
               c.tick(bx, by, degx, r - paintCanvas$mil(k, 14.0), r + paintCanvas$mil(k, 10.0), wMain, color);
            }

            c.line(bx, by + r + paintCanvas$mil(k, 10.0), bx, by + paintCanvas$mil(k, 94.0), wThin, color);
            deg = new double[]{65.0, 80.0, 94.0};
            r2 = deg;
            int var105 = 0;

            for (int var153 = deg.length; var105 < var153; var105++) {
               double m = r2[var105];
               float w = paintCanvas$mil(k, m == 80.0 ? 10.0 : 6.0);
               c.line(bx - w, by + paintCanvas$mil(k, m), bx + w, by + paintCanvas$mil(k, m), wThin, color);
            }
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   // $VF: synthetic method
   public static void paintCanvas$default(
      GunsightPainter var0,
      HudCanvas var1,
      FlightDisplayState var2,
      HudPainter.Frame var3,
      int var4,
      HudStyleCatalog.GunsightStyle var5,
      boolean var6,
      int var7,
      float var8,
      boolean var9,
      Pair var10,
      float var11,
      int var12,
      Pair var13,
      int var14,
      Object var15
   ) {
      if ((var14 & 64) != 0) {
         var7 = 512;
      }

      if ((var14 & 128) != 0) {
         var8 = 512.0F;
      }

      if ((var14 & 256) != 0) {
         var9 = false;
      }

      if ((var14 & 512) != 0) {
         var10 = HudPainter.INSTANCE.pointRing$superbwarfare(var3.getStrokeStyle());
      }

      if ((var14 & 1024) != 0) {
         var11 = var3.getStrokeStyle().width(3.5F);
      }

      if ((var14 & 2048) != 0) {
         var12 = HudRasterPolicy.INSTANCE.ringSegments((float)(2.8649999999999998 * var3.getPxPerDeg()), var7, var8);
      }

      if ((var14 & 4096) != 0) {
         var13 = null;
      }

      var0.paintCanvas(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13);
   }

   private final Pair<Double, Double> updateGyroLead(FlightDisplayState s, boolean live) {
      long now = System.nanoTime();
      double[] pose = s.getPose();
      if (live && pose != null) {
         Quaterniond q = FlightDisplayState.Companion.orientation(pose[0], pose[1], pose[2]);
         double dt = lastNanos == 0L ? 0.0 : (now - lastNanos) / 1.0E9;
         if (dt > 1.0E-4 && dt < 0.2) {
            Quaterniond d = new Quaterniond((Quaterniondc)lastPose).conjugate().mul((Quaterniondc)q);
            if (d.w < 0.0) {
               d.set(-d.x, -d.y, -d.z, -d.w);
            }

            double degPerSec = Math.toDegrees(2.0) / dt;
            double pitchUpRate = -d.x * degPerSec;
            double yawRightRate = -d.y * degPerSec;
            double wantRight = RangesKt.coerceIn(-yawRightRate * 0.7, -9.0, 9.0);
            double wantUp = RangesKt.coerceIn(-pitchUpRate * 0.7 - 0.6, -9.0, 9.0);
            double a = dt / (0.25 + dt);
            leadRight = leadRight + (wantRight - leadRight) * a;
            leadUp = leadUp + (wantUp - leadUp) * a;
            double l = Math.sqrt(leadRight * leadRight + leadUp * leadUp);
            if (l > 9.0) {
               leadRight *= 9.0 / l;
               leadUp *= 9.0 / l;
            }
         }

         lastNanos = now;
         lastPose.set((Quaterniondc)q);
      } else {
         lastNanos = 0L;
      }

      return TuplesKt.to(leadRight, leadUp);
   }

   private final void brokenCross(HudCanvas c, float cx, float cy, float r0, float r1, float w, int color) {
      c.line(cx - r1, cy, cx - r0, cy, w, color);
      c.line(cx + r0, cy, cx + r1, cy, w, color);
      c.line(cx, cy - r1, cx, cy - r0, w, color);
      c.line(cx, cy + r0, cx, cy + r1, w, color);
   }

   private final void fixedTopCross(HudCanvas c, float bx, float by, float r0, float r1, float w, int color) {
      this.brokenCross(c, bx, by, r0, r1, w, color);
   }

   private final void diamondRing(HudCanvas c, float cx, float cy, float radius, int count, float halfSize, int color, double startDeg) {
      for (int i = 0; i < count; i++) {
         double a = Math.toRadians(startDeg + i * 360.0 / count);
         float x = cx + (float)(radius * Math.sin(a));
         float y = cy - (float)(radius * Math.cos(a));
         c.diamond(x, y, halfSize, color);
      }
   }

   // $VF: synthetic method
   static void diamondRing$default(
      GunsightPainter var0, HudCanvas var1, float var2, float var3, float var4, int var5, float var6, int var7, double var8, int var10, Object var11
   ) {
      if ((var10 & 128) != 0) {
         var8 = 0.0;
      }

      var0.diamondRing(var1, var2, var3, var4, var5, var6, var7, var8);
   }

   private final int scaleBrightness(int argb, float factor) {
      int a = argb >>> 24 & 0xFF;
      int r = RangesKt.coerceIn((int)((argb >> 16 & 0xFF) * factor), 0, 255);
      int g = RangesKt.coerceIn((int)((argb >> 8 & 0xFF) * factor), 0, 255);
      int b = RangesKt.coerceIn((int)((argb & 0xFF) * factor), 0, 255);
      return a << 24 | r << 16 | g << 8 | b;
   }

   private final float keepOn(float v, float lo, float hi) {
      return lo <= hi ? RangesKt.coerceIn(v, lo, hi) : (lo + hi) / 2.0F;
   }

   private static final float paintCanvas$mil(float k, double m) {
      return (float)(m * 0.0573 * k);
   }

   private static final int paintCanvas$segs(int $targetSize, float $logicalSpan, float r) {
      return Math.max(24, HudRasterPolicy.INSTANCE.ringSegments(r, $targetSize, $logicalSpan));
   }

   private static final void paintCanvas$hollowDot(HudCanvas $c, float dotOut, float dotIn, int color, float x, float y) {
      $c.disc(x, y, dotOut, dotIn, color, 32);
   }

   private static final void paintCanvas$solidPipper(HudCanvas $c, float pipR, int color, float x, float y, float scale) {
      $c.disc(x, y, pipR * scale, 0.0F, color, 32);
   }

   // $VF: synthetic method
   static void paintCanvas$solidPipper$default(HudCanvas var0, float var1, int var2, float var3, float var4, float var5, int var6, Object var7) {
      if ((var6 & 32) != 0) {
         var5 = 1.0F;
      }

      paintCanvas$solidPipper(var0, var1, var2, var3, var4, var5);
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[HudStyleCatalog.GunsightStyle.values().length];

         try {
            var0[HudStyleCatalog.GunsightStyle.REFLECTOR.ordinal()] = 1;
         } catch (NoSuchFieldError var31) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.REVI.ordinal()] = 2;
         } catch (NoSuchFieldError var30) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.REVI_16B.ordinal()] = 3;
         } catch (NoSuchFieldError var29) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.GYRO.ordinal()] = 4;
         } catch (NoSuchFieldError var28) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.REVI_C12.ordinal()] = 5;
         } catch (NoSuchFieldError var27) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.REVI_3B.ordinal()] = 6;
         } catch (NoSuchFieldError var26) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.SIKTE_4R.ordinal()] = 7;
         } catch (NoSuchFieldError var25) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.SIKTE_S6.ordinal()] = 8;
         } catch (NoSuchFieldError var24) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.US_MK8.ordinal()] = 9;
         } catch (NoSuchFieldError var23) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.US_K14.ordinal()] = 10;
         } catch (NoSuchFieldError var22) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.US_A4.ordinal()] = 11;
         } catch (NoSuchFieldError var21) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.US_MG10.ordinal()] = 12;
         } catch (NoSuchFieldError var20) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.US_ASG14.ordinal()] = 13;
         } catch (NoSuchFieldError var19) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.US_NORSIGHT.ordinal()] = 14;
         } catch (NoSuchFieldError var18) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.UK_MK2_GGS.ordinal()] = 15;
         } catch (NoSuchFieldError var17) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.UK_FERRANTI.ordinal()] = 16;
         } catch (NoSuchFieldError var16) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.FR_TYPE83.ordinal()] = 17;
         } catch (NoSuchFieldError var15) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.FR_T100.ordinal()] = 18;
         } catch (NoSuchFieldError var14) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.FR_CSF97.ordinal()] = 19;
         } catch (NoSuchFieldError var13) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.FR_CSF97_FIXED.ordinal()] = 20;
         } catch (NoSuchFieldError var12) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.RU_PBP1.ordinal()] = 21;
         } catch (NoSuchFieldError var11) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.RU_PKI.ordinal()] = 22;
         } catch (NoSuchFieldError var10) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.RU_ASP3N.ordinal()] = 23;
         } catch (NoSuchFieldError var9) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.RU_ASP5N.ordinal()] = 24;
         } catch (NoSuchFieldError var8) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.RU_ASP_PFD21.ordinal()] = 25;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.RU_ASP17.ordinal()] = 26;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.HELI_M73.ordinal()] = 27;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.HELI_PKV.ordinal()] = 28;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.HELI_ASP17V.ordinal()] = 29;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[HudStyleCatalog.GunsightStyle.HELI_Z9.ordinal()] = 30;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
