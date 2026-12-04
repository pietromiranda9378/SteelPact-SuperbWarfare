package com.atsuishio.superbwarfare.client.flightdisplay;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Arrays;
import java.util.Locale;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;

public final class PrimaryFlightDisplayPainter {
   @NotNull
   public static final PrimaryFlightDisplayPainter INSTANCE = new PrimaryFlightDisplayPainter();
   public static final int SIZE = 512;
   private static final int ADI_L = 128;
   private static final int ADI_R = 384;
   private static final int ADI_T = 70;
   private static final int ADI_B = 390;
   private static final int ADI_CX = 256;
   private static final int ADI_CY = 230;
   private static final double PX_PER_DEG = 6.0;
   private static final int SPD_L = 22;
   private static final int SPD_R = 112;
   private static final int ALT_L = 400;
   private static final int ALT_R = 470;
   private static final int VSI_L = 478;
   private static final int VSI_R = 506;
   private static final int HDG_T = 448;
   private static final int HDG_B = 504;
   private static final double HDG_PX = 4.0;

   private PrimaryFlightDisplayPainter() {
   }

   public final void paint(@NotNull GuiGraphics g, @NotNull FlightDisplayState state, int scale, @NotNull DisplayPalette palette, @NotNull DisplayTheme theme) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(palette, "palette");
      Intrinsics.checkNotNullParameter(theme, "theme");
      g.fill(0, 0, 512, 512, palette.getBackground());
      this.attitude(g, state, scale, palette, theme);
      this.speedTape(g, state, scale, palette, theme);
      this.altitudeTape(g, state, scale, palette, theme);
      this.verticalSpeed(g, state, palette);
      this.headingTape(g, state, scale, palette, theme);
      this.headerAndStatus(g, state, palette, theme);
      DisplayDraw.INSTANCE.outline(g, 2, 2, 510, 510, 2, palette.getBezelLine());
      palette.finish(g, 512);
   }

   // $VF: synthetic method
   public static void paint$default(
      PrimaryFlightDisplayPainter var0, GuiGraphics var1, FlightDisplayState var2, int var3, DisplayPalette var4, DisplayTheme var5, int var6, Object var7
   ) {
      if ((var6 & 8) != 0) {
         var4 = DisplayPalette.LCD;
      }

      if ((var6 & 16) != 0) {
         var5 = DisplayTheme.US_LEGACY;
      }

      var0.paint(var1, var2, var3, var4, var5);
   }

   private final void attitude(GuiGraphics g, FlightDisplayState s, int scale, DisplayPalette p, DisplayTheme theme) {
      DisplayDraw.INSTANCE.scissor(512, 128, 70, 384, 390, scale);
      PoseStack pose = g.pose();
      pose.pushPose();
      pose.translate(256.0F, 230.0F, 0.0F);
      pose.mulPose(Axis.ZP.rotationDegrees(-((float)s.getRollRight())));
      float shift = (float)(s.getPitchUp() * 6.0);
      pose.translate(0.0F, shift, 0.0F);
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$attitude_u24lambda_u240 = s$iv;
      int $i$a$_shapes_PrimaryFlightDisplayPainter$attitude$1 = 0;
      s$iv.rect(-600.0F, -1400.0F, 600.0F, 0.0F, p.getSky());
      s$iv.rect(-600.0F, -1400.0F, 600.0F, -160.0F, p.getSkyDeep());
      s$iv.rect(-600.0F, 0.0F, 600.0F, 1400.0F, p.getGround());
      s$iv.rect(-600.0F, 160.0F, 600.0F, 1400.0F, p.getGroundDeep());
      s$iv.rect(-600.0F, -2.0F, 600.0F, 2.0F, p.getWhite());

      for (double deg = -90.0; deg <= 90.0; deg += 2.5) {
         if (deg != 0.0 && Math.abs(deg - s.getPitchUp()) < 26.0) {
            float y = (float)(-deg * 6.0);
            boolean major = deg % 10.0 == 0.0;
            float half = major ? 62.0F : (deg % 5.0 == 0.0 ? 34.0F : 14.0F);
            if (major && deg < 0.0) {
               for (float x = -half; x < half; x += 20.0F) {
                  $this$attitude_u24lambda_u240.rect(x, y - 1.2F, Math.min(x + 12.0F, half), y + 1.8F, p.getWhite());
               }
            } else {
               $this$attitude_u24lambda_u240.rect(-half, y - 1.2F, half, y + 1.8F, p.getWhite());
            }

            if (major) {
               float tick = deg > 0.0 ? 8.0F : -8.0F;
               $this$attitude_u24lambda_u240.rect(-half, y, -half + 3.0F, y + tick, p.getWhite());
               $this$attitude_u24lambda_u240.rect(half - 3.0F, y, half, y + tick, p.getWhite());
            }
         }
      }

      s$iv.draw();

      for (double degx = -90.0; degx <= 90.0; degx += 10.0) {
         if (degx != 0.0 && degx % 10.0 == 0.0 && Math.abs(degx - s.getPitchUp()) < 26.0) {
            float yx = (float)(-degx * 6.0);
            String label = String.valueOf(MathKt.roundToInt(Math.abs(degx)));
            DisplayDraw.INSTANCE.text(g, label, -72.0F, yx, 1.55F, p.getWhite(), DisplayDraw.Align.RIGHT);
            DisplayDraw.INSTANCE.text(g, label, 72.0F, yx, 1.55F, p.getWhite(), DisplayDraw.Align.LEFT);
         }
      }

      pose.popPose();
      float radius = 142.0F;
      DisplayDraw this_$ivx = DisplayDraw.INSTANCE;
      $i$a$_shapes_PrimaryFlightDisplayPainter$attitude$1 = 0;
      DisplayDraw.Shapes s$ivx = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$attitude_u24lambda_u241 = s$ivx;
      int $i$a$_shapes_PrimaryFlightDisplayPainter$attitude$2 = 0;
      int[] var47 = new int[]{-60, -45, -30, -20, -10, 10, 20, 30, 45, 60};
      int[] var51 = var47;
      int var48 = 0;

      for (int var55 = var47.length; var48 < var55; var48++) {
         int a = var51[var48];
         float len = Math.abs(a) != 30 && Math.abs(a) != 60 ? 9.0F : 16.0F;
         $this$attitude_u24lambda_u241.tick(256.0F, 230.0F, a, radius, radius + len, 3.0F, p.getWhite());
      }

      $this$attitude_u24lambda_u241.tri(247.0F, 230 - radius - 14.0F, 265.0F, 230 - radius - 14.0F, 256.0F, 230 - radius - 1.0F, p.getWhite());
      s$ivx.draw();
      pose.pushPose();
      pose.translate(256.0F, 230.0F, 0.0F);
      pose.mulPose(Axis.ZP.rotationDegrees(-((float)s.getRollRight())));
      DisplayDraw this_$ivxx = DisplayDraw.INSTANCE;
      $i$a$_shapes_PrimaryFlightDisplayPainter$attitude$1 = 0;
      s$ivx = new DisplayDraw.Shapes(g);
      $i$a$_shapes_PrimaryFlightDisplayPainter$attitude$2 = 0;
      s$ivx.tri(-9.0F, -radius + 15.0F, 9.0F, -radius + 15.0F, 0.0F, -radius + 1.0F, p.getWhite());
      s$ivx.draw();
      pose.popPose();
      if (s.getPathUp() != null && s.getPathRight() != null) {
         float fx = (float)(256 + RangesKt.coerceIn(s.getPathRight() * 6.0, -105.0, 105.0));
         float fy = (float)(230 - RangesKt.coerceIn(s.getPathUp() * 6.0, -120.0, 120.0));
         DisplayDraw this_$ivxxx = DisplayDraw.INSTANCE;
         int $i$f$shapesx = 0;
         DisplayDraw.Shapes s$ivxx = new DisplayDraw.Shapes(g);
         int $i$a$_shapes_PrimaryFlightDisplayPainter$attitude$4 = 0;
         s$ivxx.disc(fx, fy, 11.0F, 8.2F, p.getGreen(), 24);
         s$ivxx.line(fx - 26.0F, fy, fx - 11.0F, fy, 2.8F, p.getGreen());
         s$ivxx.line(fx + 11.0F, fy, fx + 26.0F, fy, 2.8F, p.getGreen());
         s$ivxx.line(fx, fy - 11.0F, fx, fy - 22.0F, 2.8F, p.getGreen());
         s$ivxx.draw();
      }

      RenderSystem.disableScissor();
      DisplayDraw this_$ivxxx = DisplayDraw.INSTANCE;
      $i$a$_shapes_PrimaryFlightDisplayPainter$attitude$1 = 0;
      s$ivx = new DisplayDraw.Shapes(g);
      $i$a$_shapes_PrimaryFlightDisplayPainter$attitude$2 = 0;
      attitude$lambda$4$bar(s$ivx, p, 148.0F, 218.0F, true);
      attitude$lambda$4$bar(s$ivx, p, 294.0F, 364.0F, false);
      s$ivx.rect(250.0F, 224.0F, 262.0F, 236.0F, p.getBlack());
      s$ivx.rect(252.0F, 226.0F, 260.0F, 234.0F, p.getAmber());
      s$ivx.outline(128.0F, 70.0F, 384.0F, 390.0F, 2.0F, p.getFrame());
      s$ivx.draw();
      Double var10000 = s.getAngleOfAttack();
      if (var10000 != null) {
         double aoa = var10000.doubleValue();
         $i$a$_shapes_PrimaryFlightDisplayPainter$attitude$2 = 0;
         String aoaLabel = theme.getCyrillic() ? "УА" : "α";
         int aoaColor = Math.abs(aoa) > 20.0 ? p.getRed() : (Math.abs(aoa) > 14.0 ? p.getAmber() : p.getGreen());
         DisplayDraw var61 = DisplayDraw.INSTANCE;
         Locale var56 = Locale.ROOT;
         String var58 = "%.1f";
         Object[] var59 = new Object[]{aoa};
         String var10003 = String.format(var56, var58, Arrays.copyOf(var59, var59.length));
         Intrinsics.checkNotNullExpressionValue(var10003, "format(...)");
         var61.text(g, aoaLabel + " " + var10003, 136.0F, 376.0F, 1.35F, aoaColor, DisplayDraw.Align.LEFT);
      }

      var10000 = s.getRadarAltitude();
      if (var10000 != null) {
         double raltBlocks = var10000.doubleValue();
         $i$a$_shapes_PrimaryFlightDisplayPainter$attitude$2 = 0;
         double shown = theme.formatRadarAlt(raltBlocks);
         double limit = theme.getMetric() ? 1500.0 : 5000.0;
         if (shown < limit) {
            String raltTag = theme.getCyrillic() ? "РВ" : "R";
            boolean low = raltBlocks < 30.0;
            DisplayDraw.INSTANCE
               .text(g, raltTag + " " + MathKt.roundToInt(shown), 376.0F, 376.0F, 1.35F, low ? p.getAmber() : p.getGreen(), DisplayDraw.Align.RIGHT);
         }
      }
   }

   private final void speedTape(GuiGraphics g, FlightDisplayState s, int scale, DisplayPalette p, DisplayTheme theme) {
      g.fill(22, 70, 112, 390, p.getTape());
      DisplayDraw.INSTANCE.scissor(512, 22, 70, 112, 390, scale);
      double v = theme.formatSpeed(s.getSpeedKmh());
      int step = 10;
      int majorMod = 50;
      double pxPerUnit = theme.getMetric() ? 2.4 : 3.2;
      int span = (int)(170.0 / pxPerUnit) + 10;
      int first = (int)(Math.floor((v - span) / step) * step);
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$speedTape_u24lambda_u247 = s$iv;
      int $i$a$_shapes_PrimaryFlightDisplayPainter$speedTape$1 = 0;

      for (int mark = Math.max(0, first); mark <= v + span; mark += step) {
         float y = (float)(230 - (mark - v) * pxPerUnit);
         boolean major = mark % majorMod == 0;
         $this$speedTape_u24lambda_u247.rect(112 - (major ? 16.0F : 9.0F), y - 1.0F, 112.0F, y + 2.0F, p.getWhite());
      }

      s$iv.draw();

      for (int mark = Math.max(0, first); mark <= v + span; mark += step) {
         if (mark % majorMod == 0) {
            float y = (float)(230 - (mark - v) * pxPerUnit);
            DisplayDraw.INSTANCE.text(g, String.valueOf(mark), 91.0F, y, 1.6F, p.getWhite(), DisplayDraw.Align.RIGHT);
         }
      }

      RenderSystem.disableScissor();
      this.readout(g, 16, 116, this.formatInt(v), true, p);
      String spdHeader = theme.getCyrillic() ? "СКР" : (theme.getFrench() ? "VIT" : (theme.getSwedish() ? "FART" : theme.getSpeedUnit()));
      DisplayDraw.INSTANCE.text(g, spdHeader, 67.0F, 56.0F, 1.55F, p.getCyan(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.outline(g, 22, 70, 112, 390, 2, p.getFrame());
   }

   private final void altitudeTape(GuiGraphics g, FlightDisplayState s, int scale, DisplayPalette p, DisplayTheme theme) {
      g.fill(400, 70, 470, 390, p.getTape());
      DisplayDraw.INSTANCE.scissor(512, 400, 70, 470, 390, scale);
      double a = theme.formatAlt(s.getAltitude());
      int step = theme.getMetric() ? 100 : 200;
      int majorMod = theme.getMetric() ? 500 : 1000;
      double pxPerUnit = theme.getMetric() ? 0.16 : 0.08;
      int span = (int)(170.0 / pxPerUnit) + step;
      int mark = (int)(Math.floor((a - span) / step) * step);
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$altitudeTape_u24lambda_u248 = s$iv;
      int $i$a$_shapes_PrimaryFlightDisplayPainter$altitudeTape$1 = 0;

      for (int m = mark; m <= a + span; m += step) {
         float y = (float)(230 - (m - a) * pxPerUnit);
         boolean major = m % majorMod == 0;
         $this$altitudeTape_u24lambda_u248.rect(400.0F, y - 1.0F, 400 + (major ? 16.0F : 9.0F), y + 2.0F, p.getWhite());
      }

      s$iv.draw();

      for (; mark <= a + span; mark += step) {
         if (mark % majorMod == 0) {
            float y = (float)(230 - (mark - a) * pxPerUnit);
            DisplayDraw.INSTANCE.text(g, String.valueOf(mark), 420.0F, y, 1.45F, p.getWhite(), DisplayDraw.Align.LEFT);
         }
      }

      RenderSystem.disableScissor();
      this.readout(g, 396, 474, this.formatInt(a), false, p);
      String altHeader = theme.getCyrillic() ? "ВЫС" : (theme.getSwedish() ? "HÖJD" : "ALT " + theme.getAltUnit());
      DisplayDraw.INSTANCE.text(g, altHeader, 435.0F, 56.0F, 1.45F, p.getCyan(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.outline(g, 400, 70, 470, 390, 2, p.getFrame());
   }

   private final void verticalSpeed(GuiGraphics g, FlightDisplayState s, DisplayPalette p) {
      int top = 110;
      int bottom = 350;
      int half = (bottom - top) / 2;
      float y = 230 - verticalSpeed$offset(half, s.getVerticalSpeed());
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$verticalSpeed_u24lambda_u249 = s$iv;
      int $i$a$_shapes_PrimaryFlightDisplayPainter$verticalSpeed$1 = 0;
      s$iv.rect(478.0F, top, 506.0F, bottom, p.getTapeDark());
      double[] var13 = new double[]{-40.0, -20.0, -10.0, -5.0, 0.0, 5.0, 10.0, 20.0, 40.0};
      double[] var14 = var13;
      int var21 = 0;

      for (int var15 = var13.length; var21 < var15; var21++) {
         double mark = var14[var21];
         float my = 230 - verticalSpeed$offset(half, mark);
         $this$verticalSpeed_u24lambda_u249.rect(478.0F, my - 1.0F, 478 + (mark == 0.0 ? 14.0F : 7.0F), my + 1.0F, p.getWhite());
      }

      $this$verticalSpeed_u24lambda_u249.line(506.0F, 230.0F, 478.0F, y, 3.0F, p.getGreen());
      s$iv.draw();
      double vs = s.getVerticalSpeed();
      if (Math.abs(vs) >= 0.5) {
         String label = this.formatInt(Math.abs(vs));
         DisplayDraw.INSTANCE.text(g, label, 492.0F, vs > 0.0 ? top - 12.0F : bottom + 12.0F, 1.4F, p.getGreen(), DisplayDraw.Align.CENTER);
      }
   }

   private final void headingTape(GuiGraphics g, FlightDisplayState s, int scale, DisplayPalette p, DisplayTheme theme) {
      g.fill(128, 448, 384, 504, p.getTape());
      DisplayDraw.INSTANCE.scissor(512, 128, 448, 384, 504, scale);
      double h = s.getHeading();
      int start = (int)(Math.floor((h - 40) / 5.0) * 5);
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$headingTape_u24lambda_u2410 = s$iv;
      int $i$a$_shapes_PrimaryFlightDisplayPainter$headingTape$1 = 0;

      for (int mark = start; mark <= h + 40; mark += 5) {
         float x = (float)(256 + (mark - h) * 4.0);
         int norm = (mark % 360 + 360) % 360;
         boolean major = norm % 10 == 0;
         $this$headingTape_u24lambda_u2410.rect(x - 1.0F, 448.0F, x + 2.0F, 448 + (major ? 14.0F : 8.0F), p.getWhite());
      }

      s$iv.draw();

      for (int mark = start; mark <= h + 40; mark += 5) {
         $i$f$shapes = (mark % 360 + 360) % 360;
         if ($i$f$shapes % 10 == 0) {
            float x = (float)(256 + (mark - h) * 4.0);

            String label = switch ($i$f$shapes) {
               case 0 -> theme.getCyrillic() ? "С" : "N";
               case 90 -> theme.getCyrillic() ? "В" : "E";
               case 180 -> theme.getCyrillic() ? "Ю" : "S";
               case 270 -> theme.getCyrillic() ? "З" : "W";
               default -> StringsKt.padStart(String.valueOf($i$f$shapes / 10), 2, '0');
            };
            DisplayDraw.INSTANCE.text(g, label, x, 480.0F, 1.6F, $i$f$shapes % 90 == 0 ? p.getCyan() : p.getWhite(), DisplayDraw.Align.CENTER);
         }
      }

      RenderSystem.disableScissor();
      DisplayDraw this_$ivx = DisplayDraw.INSTANCE;
      int $i$f$shapesx = 0;
      $this$headingTape_u24lambda_u2410 = new DisplayDraw.Shapes(g);
      int $i$a$_shapes_PrimaryFlightDisplayPainter$headingTape$2 = 0;
      $this$headingTape_u24lambda_u2410.tri(248.0F, 436.0F, 264.0F, 436.0F, 256.0F, 450.0F, p.getWhite());
      $this$headingTape_u24lambda_u2410.rect(226.0F, 418.0F, 286.0F, 438.0F, p.getBlack());
      $this$headingTape_u24lambda_u2410.outline(226.0F, 418.0F, 286.0F, 438.0F, 2.0F, p.getWhite());
      $this$headingTape_u24lambda_u2410.outline(128.0F, 448.0F, 384.0F, 504.0F, 2.0F, p.getFrame());
      $this$headingTape_u24lambda_u2410.draw();
      int it = MathKt.roundToInt(h) % 360;
      $i$a$_shapes_PrimaryFlightDisplayPainter$headingTape$1 = 0;
      $i$f$shapes = it == 0 ? 360 : it;
      DisplayDraw.INSTANCE.text(g, StringsKt.padStart(String.valueOf($i$f$shapes), 3, '0'), 256.0F, 428.0F, 1.7F, p.getWhite(), DisplayDraw.Align.CENTER);
   }

   private final void headerAndStatus(GuiGraphics g, FlightDisplayState s, DisplayPalette p, DisplayTheme theme) {
      Double mach = s.getMach();
      String var10000;
      if (mach == null) {
         var10000 = "---";
      } else if (mach < 1.0) {
         var10000 = "." + StringsKt.padStart(String.valueOf(RangesKt.coerceIn(MathKt.roundToInt(mach * 1000), 0, 999)), 3, '0');
      } else {
         Locale deg = Locale.ROOT;
         String it = "%.2f";
         Object[] fuel = new Object[]{mach};
         var10000 = String.format(deg, it, Arrays.copyOf(fuel, fuel.length));
         Intrinsics.checkNotNullExpressionValue(var10000, "format(...)");
      }

      String machText = var10000;
      DisplayDraw.INSTANCE.text(g, machText, 256.0F, 403.0F, 2.0F, p.getGreen(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text(g, "M", 216.0F, 404.0F, 1.4F, p.getGreen(), DisplayDraw.Align.RIGHT);
      Double var29 = s.getThrottle();
      if (var29 != null) {
         double it = var29.doubleValue();
         int $i$a$_let_PrimaryFlightDisplayPainter$headerAndStatus$1 = 0;
         String thrTag = s.getAfterburner() && theme.getCyrillic()
            ? "ФОРСАЖ"
            : (s.getAfterburner() ? "AB" : (theme.getCyrillic() ? "ТЯГА" : (theme.getFrench() ? "GAZ" : "THR")));
         String text = s.getAfterburner() ? thrTag : thrTag + " " + RangesKt.coerceIn(MathKt.roundToInt(it * 100), 0, 999) + "%";
         DisplayDraw.INSTANCE.text(g, text, 22.0F, 22.0F, 1.5F, s.getAfterburner() ? p.getAmber() : p.getCyan(), DisplayDraw.Align.LEFT);
      }

      Double var30 = s.getLiftG();
      if (var30 != null) {
         double it = var30.doubleValue();
         int $i$a$_let_PrimaryFlightDisplayPainter$headerAndStatus$2 = 0;
         String gTag = theme.getCyrillic() ? "ny" : "G";
         DisplayDraw var31 = DisplayDraw.INSTANCE;
         Locale var26 = Locale.ROOT;
         String pct = "%.1f";
         Object[] var15 = new Object[]{it};
         String var10003 = String.format(var26, pct, Arrays.copyOf(var15, var15.length));
         Intrinsics.checkNotNullExpressionValue(var10003, "format(...)");
         var31.text(g, gTag + " " + var10003, 500.0F, 22.0F, 1.5F, p.getCyan(), DisplayDraw.Align.RIGHT);
      }

      Pair var32;
      if (s.getAirbrake() > 0.1) {
         var32 = TuplesKt.to(theme.getCyrillic() ? "ТОРМОЗ" : "SPD BRK", p.getAmber());
      } else if (s.getGear() != null && s.getGear() > 0.85) {
         var32 = TuplesKt.to(theme.getCyrillic() ? "ШАССИ" : "GEAR DN", p.getGreen());
      } else if (s.getGear() != null && RangesKt.rangeTo(0.05, 0.85).contains(s.getGear())) {
         var32 = TuplesKt.to(theme.getCyrillic() ? "ШАССИ!" : "GEAR TRN", p.getAmber());
      } else if (s.getWingSweepDegrees() != null) {
         int deg = MathKt.roundToInt(s.getWingSweepDegrees());
         var32 = TuplesKt.to(theme.getCyrillic() ? "КРЫЛО " + deg + "°" : "SWP " + deg + "°", p.getCyan());
      } else {
         var32 = null;
      }

      Pair cue = var32;
      if (cue != null) {
         int $i$a$_let_PrimaryFlightDisplayPainter$headerAndStatus$3 = 0;
         String label = (String)cue.component1();
         int color = ((Number)cue.component2()).intValue();
         DisplayDraw.INSTANCE.text(g, label, 256.0F, 22.0F, 1.5F, color, DisplayDraw.Align.CENTER);
      }

      Double var33 = s.getFuel();
      if (var33 != null) {
         double fuel = var33.doubleValue();
         int $i$a$_let_PrimaryFlightDisplayPainter$headerAndStatus$4 = 0;
         String fTag = theme.getCyrillic() ? "ТОПЛ" : "FUEL";
         int pct = RangesKt.coerceIn(MathKt.roundToInt(fuel * 100.0), 0, 100);
         DisplayDraw.INSTANCE.text(g, fTag + " " + pct + "%", 22.0F, 470.0F, 1.3F, pct < 20 ? p.getAmber() : p.getGreen(), DisplayDraw.Align.LEFT);
      }

      if (s.getWingSweepDegrees() != null && s.getAirbrake() <= 0.1 && (s.getGear() == null || s.getGear() < 0.05)) {
         DisplayDraw.INSTANCE.text(g, MathKt.roundToInt(s.getWingSweepDegrees()) + "°", 498.0F, 470.0F, 1.35F, p.getCyan(), DisplayDraw.Align.RIGHT);
      }
   }

   private final void readout(GuiGraphics g, int x0, int x1, String value, boolean pointRight, DisplayPalette p) {
      float y0 = 210.0F;
      float y1 = 250.0F;
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      int $i$a$_shapes_PrimaryFlightDisplayPainter$readout$1 = 0;
      s$iv.rect(x0, y0, x1, y1, p.getBlack());
      s$iv.outline(x0, y0, x1, y1, 2.0F, p.getWhite());
      if (pointRight) {
         s$iv.tri(x1, 221.0F, x1, 239.0F, x1 + 10.0F, 230.0F, p.getWhite());
      } else {
         s$iv.tri(x0, 239.0F, x0, 221.0F, x0 - 10.0F, 230.0F, p.getWhite());
      }

      s$iv.draw();
      DisplayDraw.INSTANCE
         .text(g, value, (x0 + x1) / 2.0F, 230.0F, value.length() <= 4 ? 2.25F : 10.125F / value.length(), p.getWhite(), DisplayDraw.Align.CENTER);
   }

   private final String formatInt(double v) {
      return !Double.isInfinite(v) && !Double.isNaN(v) ? String.valueOf(MathKt.roundToInt(v)) : "---";
   }

   private static final void attitude$lambda$4$bar(DisplayDraw.Shapes $this_shapes, DisplayPalette $p, float x0, float x1, boolean left) {
      $this_shapes.rect(x0 - 2.0F, 225.0F, x1 + 2.0F, 235.0F, $p.getBlack());
      float legX = left ? x1 - 8.0F : x0;
      $this_shapes.rect(legX - 2.0F, 225.0F, legX + 10.0F, 252.0F, $p.getBlack());
      $this_shapes.rect(x0, 227.0F, x1, 233.0F, $p.getAmber());
      $this_shapes.rect(legX, 227.0F, legX + 8.0F, 250.0F, $p.getAmber());
   }

   private static final float verticalSpeed$offset(int half, double vs) {
      return (float)(Math.signum(vs) * Math.sqrt(Math.min(Math.abs(vs), 40.0) / 40.0) * half);
   }
}
