package com.atsuishio.superbwarfare.client.flightdisplay;

import java.util.Arrays;
import java.util.Locale;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class HudPainter {
   @NotNull
   public static final HudPainter INSTANCE = new HudPainter();
   public static final int SIZE = 512;
   private static int color = -11731094;
   @NotNull
   private static HudPainter.StrokeStyle stroke = new HudPainter.StrokeStyle(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 31, null);
   private static final float POINT_GUI_PX = 5.0F;
   private static final float POINT_TEXELS = 10.0F;
   private static final float POINT_RING_GUI_PX = 1.0F;
   private static final float POINT_RING_TEXELS = 3.0F;
   private static final double ALTITUDE_SCALE = 10.0;

   private HudPainter() {
   }

   public final void paint(
      @NotNull GuiGraphics g, @NotNull FlightDisplayState s, @NotNull HudPainter.Frame f, @NotNull HudPainter.Alerts alerts, int rgb, boolean clearBackground
   ) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(f, "f");
      Intrinsics.checkNotNullParameter(alerts, "alerts");
      color = 0xFF000000 | rgb & 16777215;
      stroke = f.getStrokeStyle();
      if (clearBackground) {
         g.fill(0, 0, 512, 512, -16777216);
      }

      float cx = (f.getLeft() + f.getRight()) / 2;
      float w = f.getRight() - f.getLeft();
      float h = f.getBottom() - f.getTop();
      this.horizonLine(g, s, f);
      this.boresightPoint(g, f.getBoreX(), f.getBoreY(), !clearBackground);
      float tapeY = RangesKt.coerceIn(f.getBoreY(), f.getTop() + h * 0.3F, f.getBottom() - h * 0.3F);
      this.speedTape(g, s.getSpeedKmh(), f.getLeft() + w * 0.1F, tapeY, h);
      this.altitudeTape(g, s.getAltitude(), f.getRight() - w * 0.1F, tapeY, h);
      float lx = f.getLeft() + w * 0.03F;
      float ly = 0.0F;
      ly = tapeY + h * 0.28F;
      float line = h * 0.055F;
      Double var10000 = s.getMach();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-HudPainter$paint$1 = 0;
         HudPainter var45 = INSTANCE;
         Locale var19 = Locale.ROOT;
         String var20 = "M %.2f";
         Object[] var21 = new Object[]{it};
         String var10002 = String.format(var19, var20, Arrays.copyOf(var21, var21.length));
         Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
         var45.text(g, var10002, lx, ly, 1.5F, DisplayDraw.Align.LEFT);
         ly += line;
      }

      var10000 = s.getLiftG();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-HudPainter$paint$2 = 0;
         HudPainter var47 = INSTANCE;
         Locale var32 = Locale.ROOT;
         String var36 = "G %.1f";
         Object[] var40 = new Object[]{it};
         String var54 = String.format(var32, var36, Arrays.copyOf(var40, var40.length));
         Intrinsics.checkNotNullExpressionValue(var54, "format(...)");
         var47.text(g, var54, lx, ly, 1.5F, DisplayDraw.Align.LEFT);
         ly += line;
      }

      var10000 = s.getAngleOfAttack();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-HudPainter$paint$3 = 0;
         HudPainter var49 = INSTANCE;
         Locale var33 = Locale.ROOT;
         String var37 = "α %.1f";
         Object[] var41 = new Object[]{it};
         String var55 = String.format(var33, var37, Arrays.copyOf(var41, var41.length));
         Intrinsics.checkNotNullExpressionValue(var55, "format(...)");
         var49.text(g, var55, lx, ly, 1.5F, DisplayDraw.Align.LEFT);
      }

      float rx = f.getRight() - w * 0.03F;
      Locale var26 = Locale.ROOT;
      String it = "%+d VS";
      Object[] var31 = new Object[]{MathKt.roundToInt(s.getVerticalSpeed())};
      String var56 = String.format(var26, it, Arrays.copyOf(var31, var31.length));
      Intrinsics.checkNotNullExpressionValue(var56, "format(...)");
      this.text(g, var56, rx, tapeY + h * 0.28F, 1.5F, DisplayDraw.Align.RIGHT);
      var10000 = s.getThrottle();
      if (var10000 != null) {
         double itx = var10000.doubleValue();
         int $i$a$-let-HudPainter$paint$4 = 0;
         HudPainter var51 = INSTANCE;
         Locale var38 = Locale.ROOT;
         String var42 = "THR %d";
         Object[] var22 = new Object[]{MathKt.roundToInt(itx * 100)};
         var56 = String.format(var38, var42, Arrays.copyOf(var22, var22.length));
         Intrinsics.checkNotNullExpressionValue(var56, "format(...)");
         var51.text(g, var56, rx, tapeY + h * 0.28F + line, 1.5F, DisplayDraw.Align.RIGHT);
      }

      var10000 = s.getWingSweepDegrees();
      if (var10000 != null) {
         double itx = var10000.doubleValue();
         int $i$a$-let-HudPainter$paint$5 = 0;
         HudPainter var53 = INSTANCE;
         Locale var39 = Locale.ROOT;
         String var43 = "SWP %d°";
         Object[] var44 = new Object[]{MathKt.roundToInt(itx)};
         var56 = String.format(var39, var43, Arrays.copyOf(var44, var44.length));
         Intrinsics.checkNotNullExpressionValue(var56, "format(...)");
         var53.text(g, var56, rx, tapeY + h * 0.28F + line * 2.0F, 1.5F, DisplayDraw.Align.RIGHT);
      }

      boolean blink = System.currentTimeMillis() / 300L % 2L == 0L;
      if (alerts.getLaunch() && blink) {
         this.text(g, "BREAK", cx, f.getBoreY() + h * 0.18F, 3.0F, DisplayDraw.Align.CENTER);
      } else if (alerts.getLocked()) {
         this.text(g, "LOCK", cx, f.getBoreY() + h * 0.18F, 2.0F, DisplayDraw.Align.CENTER);
      }
   }

   // $VF: synthetic method
   public static void paint$default(
      HudPainter var0, GuiGraphics var1, FlightDisplayState var2, HudPainter.Frame var3, HudPainter.Alerts var4, int var5, boolean var6, int var7, Object var8
   ) {
      if ((var7 & 32) != 0) {
         var6 = true;
      }

      var0.paint(var1, var2, var3, var4, var5, var6);
   }

   private final void text(GuiGraphics g, String s, float x, float y, float size, DisplayDraw.Align align) {
      DisplayDraw.INSTANCE.text(g, s, x, y, size, color, align);
   }

   private final void boresightPoint(GuiGraphics g, float x, float y, boolean outlined) {
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      int $i$a$-shapes-HudPainter$boresightPoint$1 = 0;
      Pair var10 = INSTANCE.pointRing$superbwarfare(stroke);
      float radius = ((Number)var10.component1()).floatValue();
      float inner = ((Number)var10.component2()).floatValue();
      if (outlined) {
         float rim = stroke.ringSize(1.0F, 2.0F);
         int dark = color & 0xFF000000 | ((color & 16579836) >>> 2) + ((color & 16316664) >>> 3);
         s$iv.disc(x, y, radius + rim, RangesKt.coerceAtLeast(inner - rim, 0.0F), dark, stroke.circleSegments(radius + rim));
      }

      s$iv.disc(x, y, radius, inner, color, stroke.circleSegments(radius));
      s$iv.draw();
   }

   @NotNull
   public final Pair<Float, Float> pointRing$superbwarfare(@NotNull HudPainter.StrokeStyle style) {
      Intrinsics.checkNotNullParameter(style, "style");
      float radius = style.guiSize(5.0F, 10.0F) / 2;
      return TuplesKt.to(radius, RangesKt.coerceAtLeast(radius - style.ringSize(1.0F, 3.0F), 0.0F));
   }

   private final void horizonLine(GuiGraphics g, FlightDisplayState s, HudPainter.Frame f) {
      float k = f.getPxPerDeg();
      if (!(Math.abs(s.getPitchUp()) > (f.getBottom() - f.getTop()) / k * 0.75)) {
         double roll = Math.toRadians(f.ladderRotationDegrees(s.getRollRight()));
         float cr = (float)Math.cos(roll);
         float sr = (float)Math.sin(roll);
         float gap = RangesKt.coerceIn(0.8F * k, 18.0F, 40.0F) * 1.6F;
         float horizon = RangesKt.coerceAtMost(RangesKt.coerceIn(7.0F * k, 140.0F, 220.0F), (f.getRight() - f.getLeft()) * 0.36F);
         float y = (float)(s.getPitchUp() * k);
         DisplayDraw this_$iv = DisplayDraw.INSTANCE;
         int $i$f$shapes = 0;
         DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
         int $i$a$-shapes-HudPainter$horizonLine$1 = 0;
         float[] a = horizonLine$at(f, cr, sr, -horizon, y);
         float[] b = horizonLine$at(f, cr, sr, -gap, y);
         float[] c = horizonLine$at(f, cr, sr, gap, y);
         float[] d = horizonLine$at(f, cr, sr, horizon, y);
         s$iv.line(a[0], a[1], b[0], b[1], stroke.width(3.0F), color);
         s$iv.line(c[0], c[1], d[0], d[1], stroke.width(3.0F), color);
         s$iv.draw();
      }
   }

   private final void tape(
      GuiGraphics g,
      double value,
      float x,
      float y,
      float height,
      double step,
      double labelEvery,
      float pxPerUnit,
      boolean rightSide,
      Function1<? super Double, String> label,
      String box
   ) {
      float span = height * 0.22F;
      float dir = rightSide ? 1.0F : -1.0F;
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$tape_u24lambda_u247 = s$iv;
      int $i$a$-shapes-HudPainter$tape$1 = 0;

      for (double v = Math.floor((value - span / pxPerUnit) / step) * step; v <= value + span / pxPerUnit; v += step) {
         float ty = y - (float)((v - value) * pxPerUnit);
         if (Math.abs(ty - y) > 16.0F && Math.abs(ty - y) <= span) {
            boolean major = Math.abs(v / labelEvery - MathKt.roundToInt(v / labelEvery)) < 1.0E-6;
            $this$tape_u24lambda_u247.line(x, ty, x + dir * (major ? 14.0F : 8.0F), ty, stroke.width(3.0F), color);
         }
      }

      $this$tape_u24lambda_u247.line(x, y - span, x, y + span, stroke.width(2.0F), color);
      s$iv.draw();

      for (double vx = Math.floor((value - span / pxPerUnit) / labelEvery) * labelEvery; vx <= value + span / pxPerUnit; vx += labelEvery) {
         float ty = y - (float)((vx - value) * pxPerUnit);
         if (Math.abs(ty - y) > 22.0F && Math.abs(ty - y) <= span - 6.0F && vx >= 0.0) {
            this.text(g, (String)label.invoke(vx), x + dir * 20.0F, ty, 1.4F, rightSide ? DisplayDraw.Align.LEFT : DisplayDraw.Align.RIGHT);
         }
      }

      float bw = 46.0F;
      float bx = x - dir * 6.0F;
      DisplayDraw this_$ivx = DisplayDraw.INSTANCE;
      int $i$f$shapesx = 0;
      DisplayDraw.Shapes s$ivx = new DisplayDraw.Shapes(g);
      int $i$a$-shapes-HudPainter$tape$2 = 0;
      float x0 = rightSide ? bx : bx - bw;
      float x1 = rightSide ? bx + bw : bx;
      s$ivx.line(x0, y - 13.0F, x1, y - 13.0F, stroke.width(2.0F), color);
      s$ivx.line(x0, y + 13.0F, x1, y + 13.0F, stroke.width(2.0F), color);
      s$ivx.line(x0, y - 13.0F, x0, y + 13.0F, stroke.width(2.0F), color);
      s$ivx.line(x1, y - 13.0F, x1, y + 13.0F, stroke.width(2.0F), color);
      s$ivx.draw();
      this.text(g, box, rightSide ? bx + bw / 2 : bx - bw / 2, y, 1.8F, DisplayDraw.Align.CENTER);
   }

   private final void speedTape(GuiGraphics g, double kmh, float x, float y, float height) {
      this.tape(
         g, kmh, x, y, height, 10.0, 50.0, 1.6F, false, HudPainter::speedTape$lambda$9, String.valueOf(MathKt.roundToInt(RangesKt.coerceAtLeast(kmh, 0.0)))
      );
   }

   private final void altitudeTape(GuiGraphics g, double blocks, float x, float y, float height) {
      double alt = blocks * 10.0;
      this.tape(g, alt, x, y, height, 100.0, 500.0, 0.16F, true, HudPainter::altitudeTape$lambda$10, String.valueOf(MathKt.roundToInt(alt)));
   }

   private static final float[] horizonLine$at(HudPainter.Frame $f, float cr, float sr, float x, float y) {
      return new float[]{$f.getBoreX() + x * cr - y * sr, $f.getBoreY() + x * sr + y * cr};
   }

   private static final String speedTape$lambda$9(double it) {
      return String.valueOf(MathKt.roundToInt(it));
   }

   private static final String altitudeTape$lambda$10(double it) {
      return String.valueOf(MathKt.roundToInt(it));
   }

      public static final class Alerts {
      private final boolean locked;
      private final boolean launch;

      public Alerts(boolean locked, boolean launch) {
         this.locked = locked;
         this.launch = launch;
      }

      public final boolean getLocked() {
         return this.locked;
      }

      public final boolean getLaunch() {
         return this.launch;
      }
   }

      public static final class Frame {
      private final float pxPerDeg;
      private final float boreX;
      private final float boreY;
      private final float left;
      private final float top;
      private final float right;
      private final float bottom;
      @NotNull
      private final HudPainter.StrokeStyle strokeStyle;
      @Nullable
      private final Double screenBankDegrees;

      public Frame(
         float pxPerDeg,
         float boreX,
         float boreY,
         float left,
         float top,
         float right,
         float bottom,
         @NotNull HudPainter.StrokeStyle strokeStyle,
         @Nullable Double screenBankDegrees
      ) {
         Intrinsics.checkNotNullParameter(strokeStyle, "strokeStyle");
         super();
         this.pxPerDeg = pxPerDeg;
         this.boreX = boreX;
         this.boreY = boreY;
         this.left = left;
         this.top = top;
         this.right = right;
         this.bottom = bottom;
         this.strokeStyle = strokeStyle;
         this.screenBankDegrees = screenBankDegrees;
      }

      // $VF: synthetic method
      public Frame(
         float var1,
         float var2,
         float var3,
         float var4,
         float var5,
         float var6,
         float var7,
         HudPainter.StrokeStyle var8,
         Double var9,
         int var10,
         DefaultConstructorMarker var11
      ) {
         if ((var10 & 128) != 0) {
            var8 = new HudPainter.StrokeStyle(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 31, null);
         }

         if ((var10 & 256) != 0) {
            var9 = null;
         }

         this(var1, var2, var3, var4, var5, var6, var7, var8, var9);
      }

      public final float getPxPerDeg() {
         return this.pxPerDeg;
      }

      public final float getBoreX() {
         return this.boreX;
      }

      public final float getBoreY() {
         return this.boreY;
      }

      public final float getLeft() {
         return this.left;
      }

      public final float getTop() {
         return this.top;
      }

      public final float getRight() {
         return this.right;
      }

      public final float getBottom() {
         return this.bottom;
      }

      @NotNull
      public final HudPainter.StrokeStyle getStrokeStyle() {
         return this.strokeStyle;
      }

      @Nullable
      public final Double getScreenBankDegrees() {
         return this.screenBankDegrees;
      }

      public final double ladderRotationDegrees(double rollRight) {
         return this.screenBankDegrees != null ? this.screenBankDegrees : -rollRight;
      }
   }

      public static final class StrokeStyle {
      private final float scale;
      private final float minimumTexels;
      private final float rasterPixelsPerTexel;
      private final float guiPixelTexels;
      private final float ringWeight;

      public StrokeStyle(float scale, float minimumTexels, float rasterPixelsPerTexel, float guiPixelTexels, float ringWeight) {
         this.scale = scale;
         this.minimumTexels = minimumTexels;
         this.rasterPixelsPerTexel = rasterPixelsPerTexel;
         this.guiPixelTexels = guiPixelTexels;
         this.ringWeight = ringWeight;
      }

      // $VF: synthetic method
      public StrokeStyle(float var1, float var2, float var3, float var4, float var5, int var6, DefaultConstructorMarker var7) {
         if ((var6 & 1) != 0) {
            var1 = 1.0F;
         }

         if ((var6 & 2) != 0) {
            var2 = 0.0F;
         }

         if ((var6 & 4) != 0) {
            var3 = 1.0F;
         }

         if ((var6 & 8) != 0) {
            var4 = 0.0F;
         }

         if ((var6 & 16) != 0) {
            var5 = 1.0F;
         }

         this(var1, var2, var3, var4, var5);
      }

      public final float getScale() {
         return this.scale;
      }

      public final float getMinimumTexels() {
         return this.minimumTexels;
      }

      public final float getRasterPixelsPerTexel() {
         return this.rasterPixelsPerTexel;
      }

      public final float getGuiPixelTexels() {
         return this.guiPixelTexels;
      }

      public final float getRingWeight() {
         return this.ringWeight;
      }

      public final float ringSize(float guiPixels, float authored) {
         float size = this.guiSize(guiPixels * this.ringWeight, authored);
         return this.ringWeight < 1.0F ? Math.max(size, this.minimumTexels / 2) : size;
      }

      public final float width(float authored) {
         return Math.max(authored * this.scale, this.minimumTexels);
      }

      public final float guiSize(float guiPixels, float authored) {
         if (this.guiPixelTexels > 0.0F) {
            float var3 = this.guiPixelTexels;
            if (!Float.isInfinite(var3) && !Float.isNaN(var3)) {
               return guiPixels * this.guiPixelTexels;
            }
         }

         return authored;
      }

      public final int circleSegments(float radius) {
         return RangesKt.coerceIn((int)Math.ceil(Math.PI * Math.sqrt(radius * this.rasterPixelsPerTexel / 0.5)), 28, 1024);
      }

      public StrokeStyle() {
         this(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 31, null);
      }
   }
}
