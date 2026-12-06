package com.atsuishio.superbwarfare.client.flightdisplay;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.IntProgression;
import kotlin.ranges.RangesKt;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;

public final class AirlinerDisplayPainter {
   @NotNull
   public static final AirlinerDisplayPainter INSTANCE = new AirlinerDisplayPainter();
   private static final int SIZE = 512;
   private static final double SPEED_SCALE = 0.3265;
   private static final double HELI_SPEED_SCALE = 0.62;
   private static final double SEA_LEVEL = 63.0;
   @NotNull
   private static DisplayPalette p = DisplayPalette.CRT;
   private static double lastKnots = Double.NaN;
   private static long lastNanos;
   private static double trend;
   private static final int ADI_L = 128;
   private static final int ADI_R = 392;
   private static final int ADI_T = 96;
   private static final int ADI_B = 420;
   private static final float ADI_CX = 260.0F;
   private static final float ADI_CY = 250.0F;
   private static final float PX_PER_DEG = 7.2F;

   private AirlinerDisplayPainter() {
   }

   public final void resetState() {
      lastKnots = Double.NaN;
      lastNanos = 0L;
      trend = 0.0;
   }

   public final void paint(
      @NotNull GuiGraphics g,
      @NotNull AirlinerDisplayPainter.Page page,
      @NotNull FlightDisplayState s,
      int scale,
      @NotNull DisplayPalette palette,
      boolean airlinerFailures,
      int engineCount
   ) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(page, "page");
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(palette, "palette");
      p = palette;
      g.fill(0, 0, 512, 512, p.getBlack());
      int engines = RangesKt.coerceIn(engineCount, 2, 4);
      switch (page) {
         case EADI:
            this.eadi(g, s, scale);
            break;
         case EHSI:
            this.ehsi(g, s, scale);
            break;
         case EICAS_UPPER:
            this.eicasUpper(g, s, airlinerFailures, engines);
            break;
         case EICAS_LOWER:
            this.eicasLower(g, s, airlinerFailures, engines);
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }

      palette.finish(g, 512);
   }

   // $VF: synthetic method
   public static void paint$default(
      AirlinerDisplayPainter var0,
      GuiGraphics var1,
      AirlinerDisplayPainter.Page var2,
      FlightDisplayState var3,
      int var4,
      DisplayPalette var5,
      boolean var6,
      int var7,
      int var8,
      Object var9
   ) {
      if ((var8 & 32) != 0) {
         var6 = false;
      }

      if ((var8 & 64) != 0) {
         var7 = 2;
      }

      var0.paint(var1, var2, var3, var4, var5, var6, var7);
   }

   public final double speedScale$superbwarfare(@NotNull FlightDisplayState s) {
      Intrinsics.checkNotNullParameter(s, "s");
      return s.isHelicopter() ? 0.62 : 0.3265;
   }

   public final double knots$superbwarfare(@NotNull FlightDisplayState s) {
      Intrinsics.checkNotNullParameter(s, "s");
      return s.getSpeedKmh() / this.speedScale$superbwarfare(s) / 1.852;
   }

   private final boolean airborne(FlightDisplayState s) {
      Double var10000 = s.getRadarAltitude();
      return (var10000 != null ? var10000 : 99.0) > 1.5;
   }

   private final double spool(FlightDisplayState s) {
      double var2;
      if (s.getEngineRunning()) {
         Double var10000 = s.getThrottle();
         var2 = RangesKt.coerceIn(var10000 != null ? var10000 : 0.0, 0.0, 1.0);
      } else {
         var2 = 0.0;
      }

      return var2;
   }

   private final void eadi(GuiGraphics g, FlightDisplayState s, int scale) {
      DisplayDraw.INSTANCE.scissor(512, 128, 96, 392, 420, scale);
      PoseStack pose = g.pose();
      pose.pushPose();
      pose.translate(260.0F, 250.0F, 0.0F);
      pose.mulPose(Axis.ZP.rotationDegrees(-((float)s.getRollRight())));
      pose.translate(0.0F, (float)(s.getPitchUp() * 7.2F), 0.0F);
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$eadi_u24lambda_u240 = s$iv;
      int $i$a$_shapes_AirlinerDisplayPainter$eadi$1 = 0;
      s$iv.rect(-700.0F, -1600.0F, 700.0F, 0.0F, p.getSky());
      s$iv.rect(-700.0F, 0.0F, 700.0F, 1600.0F, p.getGround());
      s$iv.rect(-700.0F, -2.0F, 700.0F, 2.0F, p.getWhite());

      for (double deg = -30.0; deg <= 30.0; deg += 2.5) {
         if (deg != 0.0 && Math.abs(deg - s.getPitchUp()) < 22.0) {
            float y = (float)(-deg * 7.2F);
            boolean major = deg % 10.0 == 0.0;
            float half = major ? 62.0F : (deg % 5.0 == 0.0 ? 30.0F : 14.0F);
            $this$eadi_u24lambda_u240.rect(-half, y - 1.5F, half, y + 1.5F, p.getWhite());
         }
      }

      s$iv.draw();

      for (double degx = -30.0; degx <= 30.0; degx += 10.0) {
         if (degx != 0.0 && degx % 10.0 == 0.0 && Math.abs(degx - s.getPitchUp()) < 22.0) {
            float y = (float)(-degx * 7.2F);
            String label = String.valueOf(MathKt.roundToInt(Math.abs(degx)));
            DisplayDraw.INSTANCE.text(g, label, -70.0F, y, 1.7F, p.getWhite(), DisplayDraw.Align.RIGHT);
            DisplayDraw.INSTANCE.text(g, label, 70.0F, y, 1.7F, p.getWhite(), DisplayDraw.Align.LEFT);
         }
      }

      pose.popPose();
      DisplayDraw this_$ivx = DisplayDraw.INSTANCE;
      int $i$f$shapesx = 0;
      DisplayDraw.Shapes s$ivx = new DisplayDraw.Shapes(g);
      int $i$a$_shapes_AirlinerDisplayPainter$eadi$2 = 0;
      s$ivx.disc(260.0F, 250.0F, 400.0F, 196.0F, p.getBlack(), 72);
      s$ivx.draw();
      RenderSystem.disableScissor();
      float r = 186.0F;
      float fdRoll = (float)RangesKt.coerceIn(-s.getRollRight() * 3.0, -90.0, 90.0);
      Double var10001 = s.getPathUp();
      float fdPitch = (float)RangesKt.coerceIn((s.getPitchUp() - (var10001 != null ? var10001 : s.getPitchUp())) * 7.2F, -90.0, 90.0);
      DisplayDraw this_$ivxx = DisplayDraw.INSTANCE;
      $i$a$_shapes_AirlinerDisplayPainter$eadi$2 = 0;
      DisplayDraw.Shapes s$ivxx = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$eadi_u24lambda_u242 = s$ivxx;
      int $i$a$_shapes_AirlinerDisplayPainter$eadi$3 = 0;
      int[] ra = new int[]{-60, -45, -30, -20, -10, 10, 20, 30, 45, 60};
      int[] color = ra;
      int var46 = 0;

      for (int i = ra.length; var46 < i; var46++) {
         int a = color[var46];
         float len = Math.abs(a) != 30 && Math.abs(a) != 60 ? 10.0F : 18.0F;
         $this$eadi_u24lambda_u242.tick(260.0F, 250.0F, a, r, r + len, 3.0F, p.getWhite());
      }

      $this$eadi_u24lambda_u242.tri(250.0F, 250.0F - r - 20.0F, 270.0F, 250.0F - r - 20.0F, 260.0F, 250.0F - r - 2.0F, p.getWhite());
      $this$eadi_u24lambda_u242.line(260.0F + fdRoll, 150.0F, 260.0F + fdRoll, 350.0F, 4.0F, p.getMagenta());
      $this$eadi_u24lambda_u242.line(160.0F, 250.0F + fdPitch, 360.0F, 250.0F + fdPitch, 4.0F, p.getMagenta());
      float[] var47 = new float[]{-1.0F, 1.0F};
      float[] var51 = var47;
      int var48 = 0;

      for (int var57 = var47.length; var48 < var57; var48++) {
         float side = var51[var48];
         float x0 = 260.0F + side * 40.0F;
         float x1 = 260.0F + side * 110.0F;
         float l = Math.min(x0, x1);
         float rr = Math.max(x0, x1);
         $this$eadi_u24lambda_u242.rect(l - 3.0F, 243.0F, rr + 3.0F, 257.0F, p.getWhite());
         $this$eadi_u24lambda_u242.rect(l, 246.0F, rr, 254.0F, p.getBlack());
         float leg = side < 0.0F ? x0 - 10.0F : x0;
         $this$eadi_u24lambda_u242.rect(leg - 3.0F, 243.0F, leg + 13.0F, 280.0F, p.getWhite());
         $this$eadi_u24lambda_u242.rect(leg, 246.0F, leg + 10.0F, 277.0F, p.getBlack());
      }

      $this$eadi_u24lambda_u242.rect(253.0F, 243.0F, 267.0F, 257.0F, p.getWhite());
      $this$eadi_u24lambda_u242.rect(256.0F, 246.0F, 264.0F, 254.0F, p.getBlack());

      for (int k = -2; k < 3; k++) {
         if (k == 0) {
            $this$eadi_u24lambda_u242.rect(258.0F, 470.0F, 262.0F, 486.0F, p.getWhite());
         } else {
            $this$eadi_u24lambda_u242.disc(260.0F + k * 42.0F, 478.0F, 6.0F, 3.5F, p.getWhite(), 16);
         }
      }

      for (int kx = -2; kx < 3; kx++) {
         if (kx == 0) {
            $this$eadi_u24lambda_u242.rect(444.0F, 248.0F, 460.0F, 252.0F, p.getWhite());
         } else {
            $this$eadi_u24lambda_u242.disc(452.0F, 250.0F + kx * 42.0F, 6.0F, 3.5F, p.getWhite(), 16);
         }
      }

      s$ivxx.draw();
      pose.pushPose();
      pose.translate(260.0F, 250.0F, 0.0F);
      pose.mulPose(Axis.ZP.rotationDegrees(-((float)s.getRollRight())));
      this_$ivxx = DisplayDraw.INSTANCE;
      $i$a$_shapes_AirlinerDisplayPainter$eadi$2 = 0;
      s$ivxx = new DisplayDraw.Shapes(g);
      $i$a$_shapes_AirlinerDisplayPainter$eadi$3 = 0;
      s$ivxx.tri(-10.0F, -r + 18.0F, 10.0F, -r + 18.0F, 0.0F, -r + 2.0F, p.getWhite());
      s$ivxx.draw();
      pose.popPose();
      this.speedTape(g, s, scale);
      double vs = s.getVerticalSpeed();
      String var10000;
      if (!this.airborne(s)) {
         var10000 = "TO";
      } else {
         Double var64 = s.getThrottle();
         var10000 = (var64 != null ? var64 : 0.0) > 0.97 ? "THR" : "SPD";
      }

      String thr = var10000;
      String roll = !this.airborne(s) ? "TO" : (Math.abs(s.getRollRight()) > 3.0 ? "HDG SEL" : "HDG HOLD");
      String pitch = !this.airborne(s) ? "TO" : (Math.abs(vs) < 1.0 ? "ALT HOLD" : "V/S");
      String[] var54 = new String[]{thr, roll, pitch};
      Iterator var49 = CollectionsKt.listOf(var54).iterator();
      int var55 = 0;

      while (var49.hasNext()) {
         int i = var55++;
         String t = (String)var49.next();
         DisplayDraw.INSTANCE.text(g, t, 150.0F + i * 112.0F, 38.0F, 1.9F, p.getGreen(), DisplayDraw.Align.CENTER);
         if (i > 0) {
            g.fill(150 + i * 112 - 56, 22, 150 + i * 112 - 54, 54, p.getWhite());
         }
      }

      DisplayDraw.INSTANCE.text(g, "FD", 470.0F, 38.0F, 1.9F, p.getGreen(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text(g, "GS", 30.0F, 470.0F, 1.9F, p.getWhite(), DisplayDraw.Align.LEFT);
      DisplayDraw.INSTANCE.text(g, String.valueOf(MathKt.roundToInt(this.knots$superbwarfare(s))), 30.0F, 494.0F, 2.2F, p.getWhite(), DisplayDraw.Align.LEFT);
      DisplayDraw.INSTANCE.text(g, "DH200", 488.0F, 418.0F, 1.8F, p.getGreen(), DisplayDraw.Align.RIGHT);
      Double var65 = s.getRadarAltitude();
      Double var66;
      if (var65 != null) {
         double it = var65.doubleValue();
         int $i$a$_let_AirlinerDisplayPainter$eadi$ra$1 = 0;
         var66 = it * 3.2808;
      } else {
         var66 = null;
      }

      Double rax = var66;
      if (rax != null && rax < 2500.0) {
         int colorx = rax < 200.0 ? p.getAmber() : p.getWhite();
         DisplayDraw.INSTANCE.text(g, String.valueOf(MathKt.roundToInt(Math.floor(rax / 10.0) * 10)), 488.0F, 446.0F, 2.4F, colorx, DisplayDraw.Align.RIGHT);
      }
   }

   private final void speedTape(GuiGraphics g, FlightDisplayState s, int scale) {
      double kt = this.knots$superbwarfare(s);
      double var10000;
      if (s != FlightDisplayState.STILL) {
         long now;
         label49: {
            now = System.nanoTime();
            double rate = lastKnots;
            if (!Double.isInfinite(rate) && !Double.isNaN(rate)) {
               long var17 = now - lastNanos;
               if (1L <= var17 ? var17 < 1000000001L : false) {
                  rate = (kt - lastKnots) / ((now - lastNanos) / 1.0E9) * 10.0;
                  trend = trend + (rate - trend) * 0.15;
                  break label49;
               }
            }

            trend = 0.0;
         }

         lastKnots = kt;
         lastNanos = now;
         var10000 = trend;
      } else {
         var10000 = 0.0;
      }

      double shownTrend = var10000;
      int x0 = 22;
      int x1 = 98;
      float cy = 250.0F;
      float pxPerKt = 3.0F;
      DisplayDraw.INSTANCE.scissor(512, x0, 96, x1 + 30, 420, scale);
      g.fill(x1, 96, x1 + 3, 420, p.getWhite());
      int lo = (int)Math.floor((kt - 60) / 10.0) * 10;

      for (int v = lo; v <= kt + 60; v += 10) {
         if (v >= 30) {
            float y = cy - (float)((v - kt) * pxPerKt);
            g.fill(x1 - 14, (int)(y - 1.5F), x1, (int)(y + 1.5F), p.getWhite());
            if (v % 20 == 0) {
               DisplayDraw.INSTANCE.text(g, String.valueOf(v), x1 - 20.0F, y, 2.0F, p.getWhite(), DisplayDraw.Align.RIGHT);
            }
         }
      }

      if (Math.abs(shownTrend) > 2.0) {
         float tip = cy - RangesKt.coerceIn((float)(shownTrend * pxPerKt), -150.0F, 150.0F);
         DisplayDraw.INSTANCE.line(g, x1 + 12.0F, cy, x1 + 12.0F, tip, 3.0F, p.getGreen());
         float dir = shownTrend > 0.0 ? 1.0F : -1.0F;
         DisplayDraw.INSTANCE.triangle(g, x1 + 4.0F, tip + dir * 12.0F, x1 + 20.0F, tip + dir * 12.0F, x1 + 12.0F, tip, p.getGreen());
      }

      RenderSystem.disableScissor();
      g.fill(x0 - 2, (int)(cy - 22), x1 + 2, (int)(cy + 22), p.getWhite());
      g.fill(x0 + 1, (int)(cy - 19), x1 - 1, (int)(cy + 19), p.getBlack());
      DisplayDraw.INSTANCE
         .text(g, String.valueOf(RangesKt.coerceAtLeast(MathKt.roundToInt(kt), 30)), x1 - 6.0F, cy, 2.4F, p.getWhite(), DisplayDraw.Align.RIGHT);
   }

   private final void ehsi(GuiGraphics g, FlightDisplayState s, int scale) {
      float cx = 256.0F;
      float cy = 440.0F;
      float r = 360.0F;
      double hdg = s.getHeading();
      DisplayDraw.INSTANCE.scissor(512, 8, 60, 504, 504, scale);
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$ehsi_u24lambda_u245 = s$iv;
      int $i$a$_shapes_AirlinerDisplayPainter$ehsi$1 = 0;

      for (int d = 0; d < 360; d += 5) {
         double rel = INSTANCE.Mth_wrap(d - hdg);
         if (Math.abs(rel) <= 60.0) {
            float len = d % 10 == 0 ? 20.0F : 11.0F;
            $this$ehsi_u24lambda_u245.tick(cx, cy, rel, r - len, r, 3.0F, p.getWhite());
         }
      }

      for (double a = -60.0; a < 60.0; a += 0.5) {
         $this$ehsi_u24lambda_u245.tick(cx, cy, a, r - 1.0F, r + 1.0F, 3.0F, p.getWhite());
      }

      for (double b = -50.0; b < 50.0; b += 3.0) {
         $this$ehsi_u24lambda_u245.tick(cx, cy, b, r / 2 - 1.5F, r / 2 + 1.5F, 3.0F, p.getDim());
      }

      Double var10000 = s.getPathRight();
      double track = var10000 != null ? var10000 : 0.0;
      $this$ehsi_u24lambda_u245.tick(cx, cy, track, 24.0F, r - 22.0F, 3.0F, p.getWhite());
      s$iv.draw();
      IntProgression var22 = RangesKt.step((IntProgression)RangesKt.until(0, 360), 30);
      $i$f$shapes = var22.getFirst();
      int var25 = var22.getLast();
      int var27 = var22.getStep();
      if (var27 > 0 && $i$f$shapes <= var25 || var27 < 0 && var25 <= $i$f$shapes) {
         while (true) {
            double rel = this.Mth_wrap($i$f$shapes - hdg);
            if (Math.abs(rel) <= 50.0) {
               double a = Math.toRadians(rel);
               float tx = cx + (float)Math.sin(a) * (r - 40.0F);
               float ty = cy - (float)Math.cos(a) * (r - 40.0F);
               DisplayDraw.INSTANCE.text(g, String.valueOf($i$f$shapes / 10), tx, ty, 2.1F, p.getWhite(), DisplayDraw.Align.CENTER);
            }

            if ($i$f$shapes == var25) {
               break;
            }

            $i$f$shapes += var27;
         }
      }

      var10000 = s.getPathRight();
      double trackx = var10000 != null ? var10000 : 0.0;
      double ta = Math.toRadians(trackx);
      DisplayDraw.INSTANCE
         .line(
            g,
            cx + (float)Math.sin(ta) * (r / 2) - (float)Math.cos(ta) * 10.0F,
            cy - (float)Math.cos(ta) * (r / 2) - (float)Math.sin(ta) * 10.0F,
            cx + (float)Math.sin(ta) * (r / 2) + (float)Math.cos(ta) * 10.0F,
            cy - (float)Math.cos(ta) * (r / 2) + (float)Math.sin(ta) * 10.0F,
            3.0F,
            p.getWhite()
         );
      DisplayDraw.INSTANCE
         .text(g, "10", cx + (float)Math.sin(ta) * (r / 2) - 22.0F, cy - (float)Math.cos(ta) * (r / 2), 1.8F, p.getWhite(), DisplayDraw.Align.RIGHT);
      RenderSystem.disableScissor();
      DisplayDraw.INSTANCE.triangle(g, cx, cy - 26.0F, cx - 16.0F, cy + 10.0F, cx + 16.0F, cy + 10.0F, p.getWhite());
      DisplayDraw.INSTANCE.triangle(g, cx, cy - 18.0F, cx - 10.0F, cy + 5.0F, cx + 10.0F, cy + 5.0F, p.getBlack());
      $i$a$_shapes_AirlinerDisplayPainter$ehsi$1 = MathKt.roundToInt((hdg % 360.0 + 360.0) % 360.0) % 360;
      DisplayDraw.INSTANCE.outline(g, 206, 22, 306, 66, 3, p.getWhite());
      DisplayDraw var41 = DisplayDraw.INSTANCE;
      String var30 = "%03d";
      Object[] var34 = new Object[]{$i$a$_shapes_AirlinerDisplayPainter$ehsi$1 == 0 ? 360 : $i$a$_shapes_AirlinerDisplayPainter$ehsi$1};
      String var10002 = String.format(var30, Arrays.copyOf(var34, var34.length));
      Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
      var41.text(g, var10002, 256.0F, 46.0F, 2.8F, p.getWhite(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text(g, "HDG", 198.0F, 46.0F, 2.0F, p.getGreen(), DisplayDraw.Align.RIGHT);
      DisplayDraw.INSTANCE.text(g, "M", 316.0F, 46.0F, 2.0F, p.getGreen(), DisplayDraw.Align.LEFT);
      DisplayDraw.INSTANCE.triangle(g, 248.0F, 68.0F, 264.0F, 68.0F, 256.0F, 80.0F, p.getWhite());
      double gs = this.knots$superbwarfare(s);
      DisplayDraw var42 = DisplayDraw.INSTANCE;
      String var37 = "GS%d";
      Object[] var19 = new Object[]{MathKt.roundToInt(gs)};
      var10002 = String.format(var37, Arrays.copyOf(var19, var19.length));
      Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
      var42.text(g, var10002, 18.0F, 30.0F, 1.8F, p.getWhite(), DisplayDraw.Align.LEFT);
      DisplayDraw var43 = DisplayDraw.INSTANCE;
      var37 = "TAS%d";
      var19 = new Object[]{MathKt.roundToInt(gs)};
      var10002 = String.format(var37, Arrays.copyOf(var19, var19.length));
      Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
      var43.text(g, var10002, 18.0F, 56.0F, 1.8F, p.getWhite(), DisplayDraw.Align.LEFT);
      DisplayDraw.INSTANCE.text(g, "MAP", 18.0F, 490.0F, 2.0F, p.getGreen(), DisplayDraw.Align.LEFT);
      DisplayDraw.INSTANCE.text(g, "20", 494.0F, 490.0F, 2.0F, p.getWhite(), DisplayDraw.Align.RIGHT);
   }

   private final double Mth_wrap(double d) {
      double x = d % 360.0;
      if (x >= 180.0) {
         x -= 360.0;
      }

      if (x < -180.0) {
         x += 360.0;
      }

      return x;
   }

   private final void dial(GuiGraphics g, float cx, float cy, float r, double f, double limit, String text, int color) {
      double start = 100.0;
      double sweep = 210.0;
      float boxW = RangesKt.coerceIn(r * 1.85F, 58.0F, 92.0F);
      float boxH = RangesKt.coerceIn(r * 0.7F, 24.0F, 34.0F);
      float bx = cx + r * 0.05F;
      float by = cy - r * 0.95F;
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$dial_u24lambda_u246 = s$iv;
      int $i$a$_shapes_AirlinerDisplayPainter$dial$1 = 0;

      for (double a = 0.0; a < sweep; a += 4.0) {
         $this$dial_u24lambda_u246.tick(cx, cy, start + a, r - 1.5F, r + 1.5F, 3.2F, p.getWhite());
      }

      $this$dial_u24lambda_u246.tick(cx, cy, start + sweep * limit, r - 4.0F, r + 10.0F, 3.6F, p.getRed());
      $this$dial_u24lambda_u246.tick(cx, cy, start + sweep * RangesKt.coerceIn(f, 0.0, 1.05), 0.0F, r - 2.0F, 3.6F, color);
      $this$dial_u24lambda_u246.outline(bx, by, bx + boxW, by + boxH, 2.5F, p.getWhite());
      s$iv.draw();
      float textSize = RangesKt.coerceIn(r / 21.0F, 1.55F, 2.3F);
      DisplayDraw.INSTANCE.text(g, text, bx + boxW - 5.0F, by + boxH * 0.54F, textSize, color, DisplayDraw.Align.RIGHT);
   }

   private final double epr(double t) {
      return 1.0 + 0.62 * Math.pow(t, 1.3);
   }

   private final double n1(double t, boolean run) {
      return run ? 22.0 + 76.0 * t : 0.0;
   }

   private final double egt(double t, boolean run) {
      return run ? 390.0 + 255.0 * Math.pow(t, 1.2) : 25.0;
   }

   @NotNull
   public final float[] engineColumnXs$superbwarfare(int engineCount, float startX, float endX) {
      int n = RangesKt.coerceIn(engineCount, 2, 4);
      int var5 = 0;

      float[] var6;
      for (var6 = new float[n]; var5 < n; var5++) {
         var6[var5] = startX + (endX - startX) * var5 / RangesKt.coerceAtLeast(n - 1, 1);
      }

      return var6;
   }

   private final void eicasUpper(GuiGraphics g, FlightDisplayState s, boolean airlinerFailures, int engineCount) {
      double t = this.spool(s);
      boolean run = s.getEngineRunning();
      double altM = s.getAltitude() - 63.0;
      double vReal = s.getSpeedKmh() / this.speedScale$superbwarfare(s) / 3.6;
      double tat = 15.0 - 0.0065 * altM + vReal * vReal / 2010.0;
      boolean compact = engineCount >= 3;
      DisplayDraw.INSTANCE.text(g, "TAT", compact ? 180.0F : 230.0F, 26.0F, 1.75F, p.getCyan(), DisplayDraw.Align.LEFT);
      DisplayDraw var10000 = DisplayDraw.INSTANCE;
      String msgs = "%+dc";
      Object[] msgScale = new Object[]{MathKt.roundToInt(tat)};
      String var10002 = String.format(msgs, Arrays.copyOf(msgScale, msgScale.length));
      Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
      var10000.text(g, var10002, compact ? 224.0F : 274.0F, 26.0F, 1.75F, p.getWhite(), DisplayDraw.Align.LEFT);
      ArrayList msgsx = new ArrayList();
      if (airlinerFailures && s != FlightDisplayState.STILL) {
         for (Object _mObj : AirlinerFailures.shown$default(AirlinerFailures.INSTANCE, 0L, 1, null)) {
            AirlinerFailures.Message m = (AirlinerFailures.Message)_mObj;
            Collection var18 = msgsx;

            var18.add(TuplesKt.to(m.getText(), switch (m.getLevel()) {
               case WARNING -> p.getRed();
               case CAUTION -> p.getAmber();
               case ADVISORY -> p.getAmber();
               default -> throw new NoWhenBranchMatchedException();
            }));
         }
      }

      if (!run) {
         int e = 1;
         if (e <= engineCount) {
            while (true) {
               msgsx.add(TuplesKt.to("ENG " + e + " SHUTDOWN", p.getAmber()));
               if (e == engineCount) {
                  break;
               }

               e++;
            }
         }
      }

      if (s.getHealth() < 0.35) {
         msgsx.add(TuplesKt.to("FIRE WARN", p.getRed()));
      }

      if (s.getAirbrake() > 0.05 && this.airborne(s)) {
         msgsx.add(TuplesKt.to("SPEEDBRAKE EXT", p.getAmber()));
      }

      Double var46 = s.getGear();
      double var31 = var46 != null ? var46 : 1.0;
      if (0.01 <= var31 ? var31 <= 0.99 : false) {
         msgsx.add(TuplesKt.to("GEAR DISAGREE", p.getAmber()));
      }

      Double var47 = s.getRadarAltitude();
      if ((var47 != null ? var47 : 9.0E9) * 3.2808 < 800.0 && this.airborne(s)) {
         Double var48 = s.getGear();
         if ((var48 != null ? var48 : 1.0) < 0.99) {
            msgsx.add(TuplesKt.to("GEAR NOT DOWN", p.getRed()));
         }
      }

      float msgScalex = compact ? 1.45F : 1.75F;
      Iterator var33 = CollectionsKt.take(msgsx, compact ? 9 : 11).iterator();
      int var35 = 0;

      while (var33.hasNext()) {
         int i = var35++;
         Pair m = (Pair)var33.next();
         DisplayDraw.INSTANCE.text(g, (String)m.getFirst(), 14.0F, 30.0F + i * 24.0F, msgScalex, ((Number)m.getSecond()).intValue(), DisplayDraw.Align.LEFT);
      }

      double tgt = this.epr(0.97);
      float[] var49;
      switch (engineCount) {
         case 3:
            float[] var39 = new float[]{238.0F, 340.0F, 442.0F};
            var49 = var39;
            break;
         case 4:
            float[] var38 = new float[]{212.0F, 290.0F, 368.0F, 446.0F};
            var49 = var38;
            break;
         default:
            float[] labelX = new float[]{300.0F, 430.0F};
            var49 = labelX;
      }

      float[] xs = var49;

      float dialR = switch (engineCount) {
         case 3 -> 39.0F;
         case 4 -> 32.0F;
         default -> 48.0F;
      };
      float labelX = (ArraysKt.first(xs) + ArraysKt.last(xs)) * 0.5F;
      int var22 = 0;

      for (int var23 = xs.length; var22 < var23; var22++) {
         float cx = xs[var22];
         var10000 = DisplayDraw.INSTANCE;
         String var26 = "%.2f";
         Object[] var27 = new Object[]{tgt};
         var10002 = String.format(var26, Arrays.copyOf(var27, var27.length));
         Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
         var10000.text(g, var10002, cx + dialR * 0.62F, 62.0F, compact ? 1.5F : 1.9F, p.getGreen(), DisplayDraw.Align.CENTER);
         double var10005 = (this.epr(t) - 1.0) / 0.7;
         var26 = "%.2f";
         var27 = new Object[]{this.epr(t)};
         String var10007 = String.format(var26, Arrays.copyOf(var27, var27.length));
         Intrinsics.checkNotNullExpressionValue(var10007, "format(...)");
         this.dial(g, cx, 140.0F, dialR, var10005, 0.92, var10007, p.getWhite());
         var10005 = this.n1(t, run) / 110.0;
         var26 = "%.1f";
         var27 = new Object[]{this.n1(t, run)};
         var10007 = String.format(var26, Arrays.copyOf(var27, var27.length));
         Intrinsics.checkNotNullExpressionValue(var10007, "format(...)");
         this.dial(g, cx, 284.0F, dialR, var10005, 0.95, var10007, p.getWhite());
         this.dial(g, cx, 428.0F, dialR, this.egt(t, run) / 700.0, 0.93, String.valueOf(MathKt.roundToInt(this.egt(t, run))), p.getWhite());
         if (var22 == 0) {
            DisplayDraw.INSTANCE.text(g, "EPR", labelX, 198.0F, 1.75F, p.getCyan(), DisplayDraw.Align.CENTER);
            DisplayDraw.INSTANCE.text(g, "N1", labelX, 342.0F, 1.75F, p.getCyan(), DisplayDraw.Align.CENTER);
            DisplayDraw.INSTANCE.text(g, "EGT", labelX, 486.0F, 1.75F, p.getCyan(), DisplayDraw.Align.CENTER);
         }
      }
   }

   private final void eicasLower(GuiGraphics g, FlightDisplayState s, boolean airlinerFailures, int engineCount) {
      double t = this.spool(s);
      boolean run = s.getEngineRunning();
      double n2 = run ? 58.0 + 41.0 * t : 0.0;
      double ff = run ? 0.55 + 4.2 * Math.pow(t, 1.4) : 0.0;
      double press = run ? 40.0 + 58.0 * t : 0.0;
      double temp = run ? 82.0 + 24.0 * t : 30.0;
      double vib = run ? 0.3 + 0.9 * t : 0.0;

      float[] xs = switch (engineCount) {
         case 3 -> {
            float[] var51 = new float[]{244.0F, 346.0F, 448.0F};
            yield var51;
         }
         case 4 -> {
            float[] var50 = new float[]{216.0F, 294.0F, 372.0F, 450.0F};
            yield var50;
         }
         default -> {
            float[] labelX = new float[]{330.0F, 450.0F};
            yield labelX;
         }
      };

      float dialR = switch (engineCount) {
         case 3 -> 38.0F;
         case 4 -> 32.0F;
         default -> 46.0F;
      };
      float labelX = (ArraysKt.first(xs) + ArraysKt.last(xs)) * 0.5F;
      int rows = 0;

      for (int compact = xs.length; rows < compact; rows++) {
         float cx = xs[rows];
         double var10005 = n2 / 110.0;
         String rightX = "%.1f";
         Object[] divX = new Object[]{n2};
         String var10007 = String.format(rightX, Arrays.copyOf(divX, divX.length));
         Intrinsics.checkNotNullExpressionValue(var10007, "format(...)");
         this.dial(g, cx, 150.0F, dialR, var10005, 0.95, var10007, p.getWhite());
         var10005 = ff / 6.0;
         rightX = "%.1f";
         divX = new Object[]{ff};
         var10007 = String.format(rightX, Arrays.copyOf(divX, divX.length));
         Intrinsics.checkNotNullExpressionValue(var10007, "format(...)");
         this.dial(g, cx, 326.0F, dialR, var10005, 0.99, var10007, p.getWhite());
         if (rows == 0) {
            DisplayDraw.INSTANCE.text(g, "N2", labelX, 206.0F, 1.75F, p.getCyan(), DisplayDraw.Align.CENTER);
            DisplayDraw.INSTANCE.text(g, "FF", labelX, 382.0F, 1.75F, p.getCyan(), DisplayDraw.Align.CENTER);
         }
      }

      Triple[] var54 = new Triple[]{
         new Triple("OIL PRESS", press, "%.0f"), new Triple("OIL TEMP", temp, "%.0f"), new Triple("OIL QTY", 18.0, "%.0f"), new Triple("VIB", vib, "%.1f")
      };
      List rowsx = CollectionsKt.listOf(var54);
      boolean compactx = engineCount >= 3;
      float boxW = compactx ? 46.0F : 74.0F;
      float leftX = compactx ? 16.0F : 30.0F;
      float rightX = compactx ? 114.0F : 140.0F;
      float divX = (leftX + boxW + rightX) * 0.5F;
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$eicasLower_u24lambda_u247 = s$iv;
      int $i$a$_shapes_AirlinerDisplayPainter$eicasLower$1 = 0;
      int k = 0;

      for (int var33 = rowsx.size(); k < var33; k++) {
         float y = 70.0F + k * 110.0F;
         $this$eicasLower_u24lambda_u247.rect(divX - 1.5F, y - 40.0F, divX + 1.5F, y + 30.0F, p.getWhite());
         $this$eicasLower_u24lambda_u247.outline(leftX, y - 16.0F, leftX + boxW, y + 16.0F, 2.5F, p.getWhite());
         $this$eicasLower_u24lambda_u247.outline(rightX, y - 16.0F, rightX + boxW, y + 16.0F, 2.5F, p.getWhite());
      }

      s$iv.draw();
      Iterator var61 = rowsx.iterator();
      $i$f$shapes = 0;

      while (var61.hasNext()) {
         int kx = $i$f$shapes++;
         Triple row = (Triple)var61.next();
         float y = 70.0F + kx * 110.0F;
         float valScale = compactx ? 1.65F : 2.1F;
         DisplayDraw var102 = DisplayDraw.INSTANCE;
         String var74 = (String)row.getThird();
         Object[] var78 = new Object[]{row.getSecond()};
         String var10002 = String.format(var74, Arrays.copyOf(var78, var78.length));
         Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
         var102.text(g, var10002, leftX + boxW - 5.0F, y, valScale, p.getWhite(), DisplayDraw.Align.RIGHT);
         var102 = DisplayDraw.INSTANCE;
         var74 = (String)row.getThird();
         var78 = new Object[]{row.getSecond()};
         var10002 = String.format(var74, Arrays.copyOf(var78, var78.length));
         Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
         var102.text(g, var10002, rightX + boxW - 5.0F, y, valScale, p.getWhite(), DisplayDraw.Align.RIGHT);
         DisplayDraw.INSTANCE.text(g, (String)row.getFirst(), divX, y + 42.0F, compactx ? 1.35F : 1.6F, p.getCyan(), DisplayDraw.Align.CENTER);
      }

      DisplayDraw.INSTANCE.text(g, "x1000 KG/H", labelX, 408.0F, 1.45F, p.getCyan(), DisplayDraw.Align.CENTER);
      boolean liveFailures = airlinerFailures && s != FlightDisplayState.STILL;
      Double var10001 = s.getFuel();
      double fuelTotal = 33.5 * (var10001 != null ? var10001 : 0.8);
      Double[] var69 = new Double[]{
         liveFailures ? AirlinerFailures.hydQuantity$default(AirlinerFailures.INSTANCE, 0, 0L, 2, null) : 1.0,
         1.0,
         liveFailures ? AirlinerFailures.hydQuantity$default(AirlinerFailures.INSTANCE, 1, 0L, 2, null) : 1.0
      };
      List hyd = CollectionsKt.listOf(var69);
      Double[] var72 = new Double[]{
         fuelTotal * 0.39 * (liveFailures ? AirlinerFailures.fuelLeft$default(AirlinerFailures.INSTANCE, 0, 0L, 2, null) : 1.0),
         fuelTotal * 0.22,
         fuelTotal * 0.39 * (liveFailures ? AirlinerFailures.fuelLeft$default(AirlinerFailures.INSTANCE, 1, 0L, 2, null) : 1.0)
      };
      List fuel = CollectionsKt.listOf(var72);
      Pair[] var76 = new Pair[2];
      Iterable var80 = hyd;
      String var48 = "HYD QTY";
      byte var47 = 0;
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault(var80, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : var80) {
         double low = ((Number)item$iv$iv).doubleValue();
         int $i$a$_map_AirlinerDisplayPainter$eicasLower$2 = 0;
         String var44 = "%.2f";
         Object[] var45 = new Object[]{low};
         String var104 = String.format(var44, Arrays.copyOf(var45, var45.length));
         Intrinsics.checkNotNullExpressionValue(var104, "format(...)");
         destination$iv$iv.add(var104);
      }

      List var49 = (List)destination$iv$iv;
      var76[var47] = TuplesKt.to(var48, var49);
      var80 = fuel;
      var48 = "FUEL";
      var47 = 1;
      $i$f$map = 0;
      destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault(var80, 10));
      $i$f$mapTo = 0;

      for (Object item$iv$iv : var80) {
         double var93 = ((Number)item$iv$iv).doubleValue();
         int $i$a$_map_AirlinerDisplayPainter$eicasLower$3 = 0;
         String var96 = "%.1f";
         Object[] var97 = new Object[]{var93};
         String var105 = String.format(var96, Arrays.copyOf(var97, var97.length));
         Intrinsics.checkNotNullExpressionValue(var105, "format(...)");
         destination$iv$iv.add(var105);
      }

      var49 = (List)destination$iv$iv;
      var76[var47] = TuplesKt.to(var48, var49);
      Iterator var73 = CollectionsKt.listOf(var76).iterator();
      int var77 = 0;

      while (var73.hasNext()) {
         int row = var77++;
         Pair pair = (Pair)var73.next();
         float y = 450.0F + row * 34.0F;
         DisplayDraw.INSTANCE.text(g, (String)pair.getFirst(), 290.0F, y, 1.6F, p.getCyan(), DisplayDraw.Align.RIGHT);
         Iterator var86 = ((Iterable)pair.getSecond()).iterator();
         $i$f$mapTo = 0;

         while (var86.hasNext()) {
            int kx = $i$f$mapTo++;
            String v = (String)var86.next();
            boolean low = row == 0 ? ((Number)hyd.get(kx)).doubleValue() < 0.3 : ((Number)fuel.get(kx)).doubleValue() < 1.0;
            DisplayDraw.INSTANCE.text(g, v, 356.0F + kx * 66.0F, y, 1.9F, low ? p.getAmber() : p.getWhite(), DisplayDraw.Align.RIGHT);
         }
      }
   }

      public static enum Page {
      EADI,
      EHSI,
      EICAS_UPPER,
      EICAS_LOWER;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<AirlinerDisplayPainter.Page> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final AirlinerDisplayPainter.Page[] $values() {
         return new AirlinerDisplayPainter.Page[]{EADI, EHSI, EICAS_UPPER, EICAS_LOWER};
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$1;

      static {
         int[] var0 = new int[AirlinerDisplayPainter.Page.values().length];

         try {
            var0[AirlinerDisplayPainter.Page.EADI.ordinal()] = 1;
         } catch (NoSuchFieldError var8) {
         }

         try {
            var0[AirlinerDisplayPainter.Page.EHSI.ordinal()] = 2;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[AirlinerDisplayPainter.Page.EICAS_UPPER.ordinal()] = 3;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[AirlinerDisplayPainter.Page.EICAS_LOWER.ordinal()] = 4;
         } catch (NoSuchFieldError var5) {
         }

         $EnumSwitchMapping$0 = var0;
         var0 = new int[AirlinerFailures.Level.values().length];

         try {
            var0[AirlinerFailures.Level.WARNING.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[AirlinerFailures.Level.CAUTION.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[AirlinerFailures.Level.ADVISORY.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$1 = var0;
      }
   }
}
