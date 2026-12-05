package com.atsuishio.superbwarfare.client.flightdisplay;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.Locale;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.IntProgression;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;

public final class AvionicsPagesPainter {
   @NotNull
   public static final AvionicsPagesPainter INSTANCE = new AvionicsPagesPainter();
   private static final int SIZE = 512;
   @NotNull
   private static final double[] SPO15_SECTORS;
   @NotNull
   private static final String[] SPO15_TYPE_LAMPS;

   private AvionicsPagesPainter() {
   }

   @NotNull
   public final double[] getSPO15_SECTORS$superbwarfare() {
      return SPO15_SECTORS;
   }

   @NotNull
   public final String[] getSPO15_TYPE_LAMPS$superbwarfare() {
      return SPO15_TYPE_LAMPS;
   }

   @JvmStatic
   public static final int spo15SectorIndex$superbwarfare(double bearingDeg) {
      double b = bearingDeg % 360.0;
      if (b > 180.0) {
         b -= 360.0;
      }

      if (b < -180.0) {
         b += 360.0;
      }

      int bestIdx = 0;
      double bestDiff = Double.MAX_VALUE;
      int i = 0;

      for (int var8 = SPO15_SECTORS.length; i < var8; i++) {
         double d = Math.abs(b - SPO15_SECTORS[i]);
         if (d > 180.0) {
            d = 360.0 - d;
         }

         if (d < bestDiff) {
            bestDiff = d;
            bestIdx = i;
         }
      }

      return bestIdx;
   }

   public final void paintRwr(@NotNull GuiGraphics g, @NotNull RwrDisplayState r, @NotNull DisplayPalette p, @NotNull DisplayTheme theme, boolean ewMode) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(r, "r");
      Intrinsics.checkNotNullParameter(p, "p");
      Intrinsics.checkNotNullParameter(theme, "theme");
      g.fill(0, 0, 512, 512, p.getBackground());
      if (theme.getSpo15()) {
         this.paintSpo15Mfd(g, r, p, theme);
      } else {
         this.paintWesternRwrMfd(g, r, p, theme, ewMode);
      }

      DisplayDraw.INSTANCE.outline(g, 2, 2, 510, 510, 2, p.getBezelLine());
      p.finish(g, 512);
   }

   public final void paintSpo15Gauge(@NotNull GuiGraphics g, @NotNull RwrDisplayState r, float cx, float cy, float radius) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(r, "r");
      float scale = radius / 120.0F;
      boolean blink = System.currentTimeMillis() / 220L % 2L == 0L;
      int bg = -16117747;
      int dimLed = -14146532;
      int amberLed = -19932;
      int greenLed = -12651928;
      int redLed = -54492;
      int sil = -4205364;
      RwrDisplayState.Threat primary = (RwrDisplayState.Threat)CollectionsKt.firstOrNull(r.getThreats());
      int var10000;
      if (primary != null) {
         int $i$a$_let_AvionicsPagesPainter$paintSpo15Gauge$primarySector$1 = 0;
         var10000 = spo15SectorIndex$superbwarfare(primary.getBearing());
      } else {
         var10000 = -1;
      }

      int primarySector = var10000;
      boolean[] secondarySectors = new boolean[10];

      for (RwrDisplayState.Threat t : r.getThreats()) {
         secondarySectors[spo15SectorIndex$superbwarfare(t.getBearing())] = true;
      }

      int strengthLeds = primary != null ? RangesKt.coerceIn(MathKt.roundToInt(primary.getProximity() * 15.0), 1, 15) : 0;
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$paintSpo15Gauge_u24lambda_u247 = s$iv;
      int $i$a$_shapes_AvionicsPagesPainter$paintSpo15Gauge$1 = 0;
      s$iv.disc(cx, cy, radius, 0.0F, bg, 48);
      s$iv.disc(cx, cy, radius - 3.0F * scale, radius - 5.5F * scale, -13614018, 48);
      float arcR = radius * 0.78F;
      int i = 0;

      for (int hasAir = SPO15_SECTORS.length; i < hasAir; i++) {
         double a = Math.toRadians(SPO15_SECTORS[i]);
         float lx = cx + (float)Math.sin(a) * arcR;
         float ly = cy - (float)Math.cos(a) * arcR;
         int col = i != primarySector || !r.getLaunch() && (primary != null ? primary.getType() : null) != RwrDisplayState.Type.MISSILE
            ? (i == primarySector ? amberLed : (secondarySectors[i] ? greenLed : dimLed))
            : redLed;
         $this$paintSpo15Gauge_u24lambda_u247.disc(lx, ly, 7.2F * scale, 0.0F, col, 16);
      }

      float sigR = radius * 0.5F;

      for (int k = 0; k < 15; k++) {
         double deg = -115.0 + k * 16.428571428571427;
         double a = Math.toRadians(deg);
         float sx = cx + (float)Math.sin(a) * sigR;
         float sy = cy - (float)Math.cos(a) * sigR;
         boolean lit = k < strengthLeds;
         int col = !lit ? dimLed : (k >= 11 ? redLed : (k >= 6 ? amberLed : greenLed));
         $this$paintSpo15Gauge_u24lambda_u247.disc(sx, sy, 4.0F * scale, 0.0F, col, 10);
      }

      $this$paintSpo15Gauge_u24lambda_u247.line(cx, cy - 26.0F * scale, cx, cy + 20.0F * scale, 4.0F * scale, sil);
      $this$paintSpo15Gauge_u24lambda_u247.tri(cx, cy - 10.0F * scale, cx - 24.0F * scale, cy + 8.0F * scale, cx + 24.0F * scale, cy + 8.0F * scale, sil);
      $this$paintSpo15Gauge_u24lambda_u247.line(cx - 12.0F * scale, cy + 18.0F * scale, cx + 12.0F * scale, cy + 18.0F * scale, 3.0F * scale, sil);
      var $this$any$iv = r.getThreats();
      int $i$f$any = 0;
      boolean var101;
      if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
         var101 = false;
      } else {
         Iterator var55 = $this$any$iv.iterator();

         while (true) {
            if (!var55.hasNext()) {
               var101 = false;
               break;
            }

            Object element$iv = var55.next();
            RwrDisplayState.Threat it = (RwrDisplayState.Threat)element$iv;
            int $i$a$_any_AvionicsPagesPainter$paintSpo15Gauge$1$hasAir$1 = 0;
            if (it.getType() == RwrDisplayState.Type.AIR || it.getType() == RwrDisplayState.Type.MISSILE) {
               var101 = true;
               break;
            }
         }
      }

      boolean hasAir = var101;
      var $this$any$ivx = r.getThreats();
      int $i$f$anyx = 0;
      if ($this$any$ivx instanceof Collection && ((Collection)$this$any$ivx).isEmpty()) {
         var101 = false;
      } else {
         label364: {
            for (Object element$iv : $this$any$ivx) {
               RwrDisplayState.Threat it = (RwrDisplayState.Threat)element$iv;
               int $i$a$_any_AvionicsPagesPainter$paintSpo15Gauge$1$hasGround$1 = 0;
               if (it.getType() == RwrDisplayState.Type.GROUND) {
                  var101 = true;
                  break label364;
               }
            }

            var101 = false;
         }
      }

      boolean hasGround = var101;
      $this$paintSpo15Gauge_u24lambda_u247.disc(cx - 26.0F * scale, cy - 12.0F * scale, 5.0F * scale, 0.0F, hasAir ? amberLed : dimLed, 12);
      $this$paintSpo15Gauge_u24lambda_u247.disc(cx + 26.0F * scale, cy - 12.0F * scale, 5.0F * scale, 0.0F, hasGround ? amberLed : dimLed, 12);
      boolean launchLit = r.getLaunch() && blink;
      $this$paintSpo15Gauge_u24lambda_u247.disc(cx, cy + 36.0F * scale, 10.0F * scale, 0.0F, launchLit ? redLed : (r.getLocked() ? amberLed : -12971504), 20);
      boolean[] var60 = new boolean[6];
      var var65 = r.getThreats();
      byte var38 = 0;
      int $i$f$anyxx = 0;
      if (var65 instanceof Collection && ((Collection)var65).isEmpty()) {
         var101 = false;
      } else {
         label367: {
            for (Object element$ivx : var65) {
               RwrDisplayState.Threat it = (RwrDisplayState.Threat)element$ivx;
               int $i$a$_any_AvionicsPagesPainter$paintSpo15Gauge$1$litTypes$1 = 0;
               if (it.getType() == RwrDisplayState.Type.AIR) {
                  var101 = true;
                  break label367;
               }
            }

            var101 = false;
         }
      }

      boolean var42 = var101;
      var60[var38] = var42;
      var65 = r.getThreats();
      var38 = 1;
      $i$f$anyxx = 0;
      if (var65 instanceof Collection && ((Collection)var65).isEmpty()) {
         var101 = false;
      } else {
         Iterator var79 = var65.iterator();

         while (true) {
            if (!var79.hasNext()) {
               var101 = false;
               break;
            }

            Object element$ivxx = var79.next();
            RwrDisplayState.Threat it = (RwrDisplayState.Threat)element$ivxx;
            int $i$a$_any_AvionicsPagesPainter$paintSpo15Gauge$1$litTypes$2 = 0;
            if (it.getType() == RwrDisplayState.Type.GROUND && it.getTracking()) {
               var101 = true;
               break;
            }
         }
      }

      var42 = var101;
      var60[var38] = var42;
      var65 = r.getThreats();
      var38 = 2;
      $i$f$anyxx = 0;
      if (var65 instanceof Collection && ((Collection)var65).isEmpty()) {
         var101 = false;
      } else {
         Iterator var80 = var65.iterator();

         while (true) {
            if (!var80.hasNext()) {
               var101 = false;
               break;
            }

            Object element$ivxx = var80.next();
            RwrDisplayState.Threat it = (RwrDisplayState.Threat)element$ivxx;
            int $i$a$_any_AvionicsPagesPainter$paintSpo15Gauge$1$litTypes$3 = 0;
            if (it.getType() == RwrDisplayState.Type.GROUND && !it.getTracking()) {
               var101 = true;
               break;
            }
         }
      }

      var42 = var101;
      var60[var38] = var42;
      var65 = r.getThreats();
      var38 = 3;
      $i$f$anyxx = 0;
      if (var65 instanceof Collection && ((Collection)var65).isEmpty()) {
         var101 = false;
      } else {
         label372: {
            for (Object element$ivxx : var65) {
               RwrDisplayState.Threat it = (RwrDisplayState.Threat)element$ivxx;
               int $i$a$_any_AvionicsPagesPainter$paintSpo15Gauge$1$litTypes$4 = 0;
               if (it.getType() == RwrDisplayState.Type.MISSILE) {
                  var101 = true;
                  break label372;
               }
            }

            var101 = false;
         }
      }

      var42 = var101;
      var60[var38] = var42;
      var60[4] = r.getLocked();
      var60[5] = r.getLive() && !r.getThreats().isEmpty();
      boolean[] litTypes = var60;

      for (int k = 0; k < 6; k++) {
         float tx = cx + (k - 2.5F) * 26.0F * scale;
         float ty = cy + 68.0F * scale;
         $this$paintSpo15Gauge_u24lambda_u247.rect(tx - 9.0F * scale, ty - 7.0F * scale, tx + 9.0F * scale, ty + 7.0F * scale, litTypes[k] ? amberLed : dimLed);
      }

      s$iv.draw();
      float textScale = 1.25F * scale;
      DisplayDraw.INSTANCE.text(g, "В", cx - 26.0F * scale, cy - 23.0F * scale, textScale * 0.9F, sil, DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text(g, "Н", cx + 26.0F * scale, cy - 23.0F * scale, textScale * 0.9F, sil, DisplayDraw.Align.CENTER);
      $i$f$shapes = 0;

      for (int var48 = SPO15_TYPE_LAMPS.length; $i$f$shapes < var48; $i$f$shapes++) {
         float tx = cx + ($i$f$shapes - 2.5F) * 26.0F * scale;
         float ty = cy + 68.0F * scale;
         DisplayDraw.INSTANCE.text(g, SPO15_TYPE_LAMPS[$i$f$shapes], tx, ty, textScale, -16119286, DisplayDraw.Align.CENTER);
      }

      if (r.getLaunch() && blink) {
         DisplayDraw.INSTANCE.text(g, "ПУСК", cx, cy + 52.0F * scale, textScale * 1.15F, redLed, DisplayDraw.Align.CENTER);
      } else if (r.getLocked()) {
         DisplayDraw.INSTANCE.text(g, "ЗАХВ", cx, cy + 52.0F * scale, textScale, amberLed, DisplayDraw.Align.CENTER);
      } else if (!r.getLive()) {
         DisplayDraw.INSTANCE.text(g, "СПО-15", cx, cy + 52.0F * scale, textScale, -11112346, DisplayDraw.Align.CENTER);
      }
   }

   private final void paintSpo15Mfd(GuiGraphics g, RwrDisplayState r, DisplayPalette p, DisplayTheme theme) {
      String[] bottom = new String[]{"СПО-15", "ОБЗ", "ЗАХВ", "ПУСК", "МЕНЮ"};
      String[] top = bottom;
      int var14 = 0;

      for (int fStr = bottom.length; var14 < fStr; var14++) {
         String label = top[var14];
         DisplayDraw.INSTANCE
            .text(g, label, RadarDisplayPainter.INSTANCE.buttonX(var14), 18.0F, 1.55F, var14 == 0 ? p.getWhite() : p.getCyan(), DisplayDraw.Align.CENTER);
      }

      String[] bottomArr = new String[]{"РЕЖ", "НП", "СПО", "РЛС", "ВООР"};
      bottom = bottomArr;
      int var17 = 0;

      for (int cStr = bottomArr.length; var17 < cStr; var17++) {
         String label = bottom[var17];
         DisplayDraw.INSTANCE
            .text(g, label, RadarDisplayPainter.INSTANCE.buttonX(var17), 495.0F, 1.5F, var17 == 2 ? p.getWhite() : p.getCyan(), DisplayDraw.Align.CENTER);
      }

      String var22;
      label55: {
         this.paintSpo15Gauge(g, r, 256.0F, 240.0F, 168.0F);
         Integer var10000 = r.getFlares();
         if (var10000 != null) {
            int it = var10000.intValue();
            int $i$a$_let_AvionicsPagesPainter$paintSpo15Mfd$fStr$1 = 0;
            var22 = it >= 255 ? "∞" : String.valueOf(it);
            if (var22 != null) {
               break label55;
            }
         }

         var22 = "--";
      }

      String fStr = var22;
      label49: {
         Integer var23 = r.getChaff();
         if (var23 != null) {
            int it = var23.intValue();
            int $i$a$_let_AvionicsPagesPainter$paintSpo15Mfd$cStr$1 = 0;
            var22 = it >= 255 ? "∞" : String.valueOf(it);
            if (var22 != null) {
               break label49;
            }
         }

         var22 = "--";
      }

      String cStr = var22;
      String ecm = r.getEcmActive() ? "РЭБ ВКЛ" : "РЭБ ОТКЛ";
      DisplayDraw.INSTANCE.text(g, "ЛТЦ " + fStr + "  ДО " + cStr, 28.0F, 444.0F, 1.45F, p.getGreen(), DisplayDraw.Align.LEFT);
      DisplayDraw.INSTANCE
         .text(
            g,
            StringsKt.trim(ecm + "  " + r.getCmProgram()).toString(),
            484.0F,
            444.0F,
            1.45F,
            r.getEcmActive() ? p.getAmber() : p.getCyan(),
            DisplayDraw.Align.RIGHT
         );
   }

   private final void paintWesternRwrMfd(GuiGraphics g, RwrDisplayState r, DisplayPalette p, DisplayTheme theme, boolean ewMode) {
      boolean blink = System.currentTimeMillis() / 240L % 2L == 0L;
      float cx = 256.0F;
      float cy = 246.0F;
      float outer = 166.0F;
      String[] bottom = new String[]{theme.getEwHeader(), ewMode ? "EW" : "RWR", "PRTY", "SEP", "MENU"};
      String[] top = bottom;
      int var31 = 0;

      for (int fStr = bottom.length; var31 < fStr; var31++) {
         String label = top[var31];
         DisplayDraw.INSTANCE
            .text(g, label, RadarDisplayPainter.INSTANCE.buttonX(var31), 18.0F, 1.55F, var31 == 1 ? p.getWhite() : p.getCyan(), DisplayDraw.Align.CENTER);
         if (var31 == 1) {
            DisplayDraw.INSTANCE
               .outline(
                  g,
                  MathKt.roundToInt(RadarDisplayPainter.INSTANCE.buttonX(var31) - 24),
                  8,
                  MathKt.roundToInt(RadarDisplayPainter.INSTANCE.buttonX(var31) + 24),
                  29,
                  2,
                  p.getWhite()
               );
         }
      }

      String[] bottomArr2 = new String[]{"SWAP", "HSI", theme.getEwHeader(), theme.getRadarHeader(), theme.getStoresHeader()};
      bottom = bottomArr2;
      int var34 = 0;

      for (int cStr = bottomArr2.length; var34 < cStr; var34++) {
         String label = bottom[var34];
         DisplayDraw.INSTANCE
            .text(g, label, RadarDisplayPainter.INSTANCE.buttonX(var34), 495.0F, 1.5F, var34 == 2 ? p.getWhite() : p.getCyan(), DisplayDraw.Align.CENTER);
      }

      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$paintWesternRwrMfd_u24lambda_u2410 = s$iv;
      int $i$a$_shapes_AvionicsPagesPainter$paintWesternRwrMfd$1 = 0;
      s$iv.disc(cx, cy, outer + 4.0F, 0.0F, p.getBlack(), 64);
      s$iv.disc(cx, cy, outer, outer - 2.5F, p.getFrame(), 64);
      s$iv.disc(cx, cy, outer * 0.64F, outer * 0.64F - 2.0F, p.getDim(), 64);
      s$iv.disc(cx, cy, outer * 0.3F, outer * 0.3F - 2.0F, p.getDim(), 64);
      IntProgression it = RangesKt.step((IntProgression)RangesKt.until(0, 360), 30);
      int a = it.getFirst();
      int color = it.getLast();
      int tag = it.getStep();
      if (tag > 0 && a <= color || tag < 0 && color <= a) {
         while (true) {
            boolean major = a % 90 == 0;
            $this$paintWesternRwrMfd_u24lambda_u2410.tick(cx, cy, a, outer - (major ? 16.0F : 9.0F), outer, major ? 3.0F : 2.0F, p.getFrame());
            if (a == color) {
               break;
            }

            a += tag;
         }
      }

      $this$paintWesternRwrMfd_u24lambda_u2410.line(cx, cy - 16.0F, cx, cy + 14.0F, 3.0F, p.getGreen());
      $this$paintWesternRwrMfd_u24lambda_u2410.line(cx - 14.0F, cy - 1.0F, cx + 14.0F, cy - 1.0F, 3.0F, p.getGreen());
      $this$paintWesternRwrMfd_u24lambda_u2410.line(cx - 7.0F, cy + 12.0F, cx + 7.0F, cy + 12.0F, 2.5F, p.getGreen());

      for (RwrDisplayState.Threat t : r.getThreats()) {
         if (t.getType() != RwrDisplayState.Type.MISSILE || blink) {
            double ax = Math.toRadians(t.getBearing());
            float rad = RangesKt.coerceIn((float)(outer * (0.9 - 0.58 * t.getProximity())), outer * 0.32F, outer * 0.9F);
            float x = cx + (float)Math.sin(ax) * rad;
            float y = cy - (float)Math.cos(ax) * rad;
            int colorx = t.getType() == RwrDisplayState.Type.MISSILE ? p.getRed() : (t.getTracking() ? p.getAmber() : p.getGreen());
            switch (t.getType()) {
               case AIR:
                  $this$paintWesternRwrMfd_u24lambda_u2410.line(x - 14.0F, y - 6.0F, x, y - 18.0F, 3.0F, colorx);
                  $this$paintWesternRwrMfd_u24lambda_u2410.line(x, y - 18.0F, x + 14.0F, y - 6.0F, 3.0F, colorx);
                  break;
               case MISSILE:
                  float d = 17.0F;
                  $this$paintWesternRwrMfd_u24lambda_u2410.line(x, y - d, x + d, y, 3.2F, colorx);
                  $this$paintWesternRwrMfd_u24lambda_u2410.line(x + d, y, x, y + d, 3.2F, colorx);
                  $this$paintWesternRwrMfd_u24lambda_u2410.line(x, y + d, x - d, y, 3.2F, colorx);
                  $this$paintWesternRwrMfd_u24lambda_u2410.line(x - d, y, x, y - d, 3.2F, colorx);
                  break;
               case GROUND:
                  $this$paintWesternRwrMfd_u24lambda_u2410.outline(x - 13.0F, y - 13.0F, x + 13.0F, y + 13.0F, 2.2F, colorx);
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }

            if (t.getTracking() && t.getType() != RwrDisplayState.Type.MISSILE) {
               $this$paintWesternRwrMfd_u24lambda_u2410.disc(x, y, 20.0F, 17.0F, colorx, 28);
            }
         }
      }

      s$iv.draw();

      for (RwrDisplayState.Threat tx : r.getThreats()) {
         if (tx.getType() != RwrDisplayState.Type.MISSILE || blink) {
            double _brgRad = Math.toRadians(tx.getBearing());
            float rad = RangesKt.coerceIn((float)(outer * (0.9 - 0.58 * tx.getProximity())), outer * 0.32F, outer * 0.9F);
            float x = cx + (float)Math.sin(_brgRad) * rad;
            float y = cy - (float)Math.cos(_brgRad) * rad;
            color = tx.getType() == RwrDisplayState.Type.MISSILE ? p.getRed() : (tx.getTracking() ? p.getAmber() : p.getGreen());

            String tagx = switch (tx.getType()) {
               case AIR -> "F";
               case MISSILE -> "M";
               case GROUND -> "S";
               default -> throw new NoWhenBranchMatchedException();
            };
            DisplayDraw.INSTANCE.text(g, tagx, x, y + 1.0F, 2.0F, color, DisplayDraw.Align.CENTER);
         }
      }

      if (r.getLocked()) {
         DisplayDraw.INSTANCE.text(g, "LOCK", cx, cy - outer * 0.48F, 1.9F, p.getAmber(), DisplayDraw.Align.CENTER);
      }

      if (r.getLaunch() && blink) {
         DisplayDraw.INSTANCE.text(g, "MISSILE LAUNCH", cx, cy + outer * 0.48F, 2.0F, p.getRed(), DisplayDraw.Align.CENTER);
      }

      if (!r.getLive()) {
         DisplayDraw.INSTANCE.text(g, theme.getEwHeader() + " STBY", cx, cy + outer * 0.48F, 1.7F, p.getDim(), DisplayDraw.Align.CENTER);
      }

      String var59;
      label148: {
         Integer var58 = r.getFlares();
         if (var58 != null) {
            $i$a$_shapes_AvionicsPagesPainter$paintWesternRwrMfd$1 = var58.intValue();
            int $i$a$_let_AvionicsPagesPainter$paintWesternRwrMfd$fStr$1 = 0;
            var59 = $i$a$_shapes_AvionicsPagesPainter$paintWesternRwrMfd$1 >= 255
               ? "∞"
               : String.valueOf($i$a$_shapes_AvionicsPagesPainter$paintWesternRwrMfd$1);
            if (var59 != null) {
               break label148;
            }
         }

         var59 = "--";
      }

      String fStrx = var59;
      label142: {
         Integer var60 = r.getChaff();
         if (var60 != null) {
            int itx = var60.intValue();
            a = 0;
            var59 = itx >= 255 ? "∞" : String.valueOf(itx);
            if (var59 != null) {
               break label142;
            }
         }

         var59 = "--";
      }

      String cStr = var59;
      DisplayDraw.INSTANCE.text(g, "FLR " + fStrx, 28.0F, 440.0F, 1.55F, p.getGreen(), DisplayDraw.Align.LEFT);
      DisplayDraw.INSTANCE.text(g, "CHF " + cStr, 160.0F, 440.0F, 1.55F, p.getGreen(), DisplayDraw.Align.LEFT);
      DisplayDraw var62 = DisplayDraw.INSTANCE;
      GuiGraphics var10001 = g;
      CharSequence var43 = r.getCmProgram();
      Object var10002;
      if (StringsKt.isBlank(var43)) {
         DisplayDraw var28 = var62;
         int $i$a$_ifBlank_AvionicsPagesPainter$paintWesternRwrMfd$2 = 0;
         String var30 = "1x";
         var62 = var28;
         var10001 = g;
         var10002 = var30;
      } else {
         var10002 = var43;
      }

      var62.text(var10001, "PRG " + var10002, 310.0F, 440.0F, 1.5F, p.getCyan(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE
         .text(g, r.getEcmActive() ? "ECM XMIT" : "ECM STBY", 484.0F, 440.0F, 1.5F, r.getEcmActive() ? p.getAmber() : p.getDim(), DisplayDraw.Align.RIGHT);
   }

   public final void paintHeliPfd(@NotNull GuiGraphics g, @NotNull FlightDisplayState s, int scale, @NotNull DisplayPalette p, @NotNull DisplayTheme theme) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(p, "p");
      Intrinsics.checkNotNullParameter(theme, "theme");
      g.fill(0, 0, 512, 512, p.getBackground());
      float cx = 256.0F;
      float cy = 228.0F;
      int adiL = 112;
      int adiR = 400;
      int adiT = 64;
      int adiB = 380;
      DisplayDraw.INSTANCE.scissor(512, adiL, adiT, adiR, adiB, scale);
      PoseStack pose = g.pose();
      pose.pushPose();
      pose.translate(cx, cy, 0.0F);
      pose.mulPose(Axis.ZP.rotationDegrees(-((float)s.getRollRight())));
      pose.translate(0.0F, (float)(s.getPitchUp() * 5.2), 0.0F);
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$paintHeliPfd_u24lambda_u2414 = s$iv;
      int $i$a$_shapes_AvionicsPagesPainter$paintHeliPfd$1 = 0;
      s$iv.rect(-500.0F, -1200.0F, 500.0F, 0.0F, p.getSky());
      s$iv.rect(-500.0F, 0.0F, 500.0F, 1200.0F, p.getGround());
      s$iv.rect(-500.0F, -2.0F, 500.0F, 2.0F, p.getWhite());
      int[] vecY = new int[]{-20, -10, 10, 20};
      int[] tqL = vecY;
      int var49 = 0;

      for (int tqR = vecY.length; var49 < tqR; var49++) {
         int deg = tqL[var49];
         float y = -deg * 5.2F;
         $this$paintHeliPfd_u24lambda_u2414.rect(-46.0F, y - 1.2F, 46.0F, y + 1.5F, p.getWhite());
      }

      s$iv.draw();
      pose.popPose();
      Double var10000 = s.getVelRightMps();
      double vx = RangesKt.coerceIn(var10000 != null ? var10000 : 0.0, -25.0, 25.0);
      var10000 = s.getVelForwardMps();
      double vz = RangesKt.coerceIn(var10000 != null ? var10000 : 0.0, -25.0, 25.0);
      float vecX = RangesKt.coerceIn((float)(cx + vx * 4.5), adiL + 18.0F, adiR - 18.0F);
      float vecYx = RangesKt.coerceIn((float)(cy - vz * 4.5), adiT + 18.0F, adiB - 18.0F);
      DisplayDraw this_$ivx = DisplayDraw.INSTANCE;
      int $i$f$shapesx = 0;
      DisplayDraw.Shapes s$ivx = new DisplayDraw.Shapes(g);
      int $i$a$_shapes_AvionicsPagesPainter$paintHeliPfd$2 = 0;
      s$ivx.outline(cx - 22.0F, cy - 22.0F, cx + 22.0F, cy + 22.0F, 1.8F, p.getDim());
      s$ivx.line(cx, cy, vecX, vecYx, 3.2F, p.getGreen());
      s$ivx.disc(vecX, vecYx, 7.0F, 0.0F, p.getGreen(), 16);
      s$ivx.line(cx - 30.0F, cy, cx - 10.0F, cy, 3.5F, p.getAmber());
      s$ivx.line(cx + 10.0F, cy, cx + 30.0F, cy, 3.5F, p.getAmber());
      s$ivx.disc(cx, cy, 4.5F, 0.0F, p.getAmber(), 14);
      s$ivx.draw();
      RenderSystem.disableScissor();
      float tqLx = 22.0F;
      float tqR = 88.0F;
      float tqT = 72.0F;
      float tqB = 372.0F;
      var10000 = s.getTorque();
      double tqFrac = RangesKt.coerceIn(var10000 != null ? var10000 : 0.0, 0.0, 1.2);
      float fillTop = tqB - (tqB - tqT) * (float)(tqFrac / 1.2);
      int tqColor = tqFrac > 1.0 ? p.getRed() : (tqFrac > 0.88 ? p.getAmber() : p.getGreen());
      float raL = 424.0F;
      float raR = 490.0F;
      float raT = 72.0F;
      float raB = 372.0F;
      var10000 = s.getRadarAltitude();
      double raltM = RangesKt.coerceAtLeast(var10000 != null ? var10000 : 0.0, 0.0);
      double raltFrac = RangesKt.coerceIn(raltM / 120.0, 0.0, 1.0);
      float raFillTop = raB - (raB - raT) * (float)raltFrac;
      float slip = (float)GaugePainter.INSTANCE.slipFraction$superbwarfare(s.getPathRight());
      float slipY = 408.0F;
      DisplayDraw this_$ivxx = DisplayDraw.INSTANCE;
      int $i$f$shapesxx = 0;
      DisplayDraw.Shapes s$ivxx = new DisplayDraw.Shapes(g);
      int $i$a$_shapes_AvionicsPagesPainter$paintHeliPfd$3 = 0;
      s$ivxx.outline(adiL, adiT, adiR, adiB, 2.0F, p.getFrame());
      s$ivxx.rect(tqLx, tqT, tqR, tqB, p.getTapeDark());
      s$ivxx.rect(tqLx + 6.0F, fillTop, tqR - 6.0F, tqB, tqColor);
      float limitY = tqB - (tqB - tqT) * 0.8333333F;
      s$ivxx.rect(tqLx, limitY - 2.0F, tqR, limitY + 2.0F, p.getRed());
      s$ivxx.outline(tqLx, tqT, tqR, tqB, 2.0F, p.getFrame());
      s$ivxx.rect(raL, raT, raR, raB, p.getTapeDark());
      s$ivxx.rect(raL + 10.0F, raFillTop, raR - 10.0F, raB, raltM < 15.0 ? p.getAmber() : p.getCyan());
      s$ivxx.outline(raL, raT, raR, raB, 2.0F, p.getFrame());
      s$ivxx.rect(cx - 86.0F, slipY - 14.0F, cx + 86.0F, slipY + 14.0F, p.getBlack());
      s$ivxx.outline(cx - 86.0F, slipY - 14.0F, cx + 86.0F, slipY + 14.0F, 2.0F, p.getFrame());
      s$ivxx.line(cx - 16.0F, slipY - 14.0F, cx - 16.0F, slipY + 14.0F, 2.0F, p.getWhite());
      s$ivxx.line(cx + 16.0F, slipY - 14.0F, cx + 16.0F, slipY + 14.0F, 2.0F, p.getWhite());
      s$ivxx.disc(cx + slip * 62.0F, slipY, 10.0F, 0.0F, p.getWhite(), 18);
      if (s.getHoverMode()) {
         s$ivxx.rect(cx - 50.0F, 14.0F, cx + 50.0F, 48.0F, p.getGreen());
      } else {
         s$ivxx.outline(cx - 50.0F, 14.0F, cx + 50.0F, 48.0F, 2.0F, p.getDim());
      }

      s$ivxx.draw();
      String hovLabel = theme.getCyrillic() ? "ВИС" : "HOV";
      DisplayDraw.INSTANCE.text(g, hovLabel, cx, 32.0F, 2.0F, s.getHoverMode() ? p.getBlack() : p.getDim(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text(g, theme.getCyrillic() ? "МОМ" : "TQ%", (tqLx + tqR) / 2.0F, 54.0F, 1.55F, p.getCyan(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text(g, MathKt.roundToInt(tqFrac * 100.0) + "%", (tqLx + tqR) / 2.0F, 392.0F, 1.7F, tqColor, DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text(g, theme.getCyrillic() ? "РВ" : "RALT", (raL + raR) / 2.0F, 54.0F, 1.55F, p.getCyan(), DisplayDraw.Align.CENTER);
      $i$f$shapesxx = MathKt.roundToInt(theme.formatRadarAlt(raltM));
      DisplayDraw.INSTANCE.text(g, $i$f$shapesxx + theme.getAltUnit(), (raL + raR) / 2.0F, 392.0F, 1.55F, p.getWhite(), DisplayDraw.Align.CENTER);
      int spd = MathKt.roundToInt(theme.formatSpeed(s.getSpeedKmh()));
      int it = MathKt.roundToInt(s.getHeading()) % 360;
      int $i$a$_let_AvionicsPagesPainter$paintHeliPfd$hdg$1 = 0;
      int hdg = it == 0 ? 360 : it;
      DisplayDraw.INSTANCE
         .text(g, (theme.getCyrillic() ? "СКР" : "IAS") + " " + spd + " " + theme.getSpeedUnit(), 26.0F, 464.0F, 1.55F, p.getWhite(), DisplayDraw.Align.LEFT);
      DisplayDraw var70 = DisplayDraw.INSTANCE;
      String var62 = (theme.getCyrillic() ? "КРС" : "HDG") + " %03d";
      Object[] var64 = new Object[]{hdg};
      String var10002 = String.format(var62, Arrays.copyOf(var64, var64.length));
      Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
      var70.text(g, var10002, cx, 464.0F, 1.75F, p.getCyan(), DisplayDraw.Align.CENTER);
      DisplayDraw var71 = DisplayDraw.INSTANCE;
      Locale var65 = Locale.ROOT;
      String var66 = "%+.1f";
      Object[] var45 = new Object[]{s.getVerticalSpeed()};
      var10002 = String.format(var65, var66, Arrays.copyOf(var45, var45.length));
      Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
      var71.text(g, "VS " + var10002, 486.0F, 464.0F, 1.55F, p.getGreen(), DisplayDraw.Align.RIGHT);
      DisplayDraw.INSTANCE.outline(g, 2, 2, 510, 510, 2, p.getBezelLine());
      p.finish(g, 512);
   }

   public final void paintEngine(@NotNull GuiGraphics g, @NotNull FlightDisplayState s, @NotNull DisplayPalette p, @NotNull DisplayTheme theme) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(p, "p");
      Intrinsics.checkNotNullParameter(theme, "theme");
      g.fill(0, 0, 512, 512, p.getBackground());
      boolean run = s.getEngineRunning();
      double var32;
      if (run) {
         Double var10000 = s.getThrottle();
         var32 = RangesKt.coerceIn(var10000 != null ? var10000 : 0.0, 0.0, 1.0);
      } else {
         var32 = 0.0;
      }

      double thr = var32;
      double rpmPct = run ? 58.0 + 42.0 * thr + (s.getAfterburner() ? 3.0 : 0.0) : 0.0;
      double egtC = run ? 340.0 + 460.0 * thr + (s.getAfterburner() ? 180.0 : 0.0) : 25.0;
      Double var33 = s.getFuel();
      double fuel = RangesKt.coerceIn(var33 != null ? var33 : 0.85, 0.0, 1.0);
      double hyd = RangesKt.coerceIn(s.getHealth(), 0.0, 1.0);
      String title = theme.getCyrillic() ? "ДВИГАТЕЛЬ" : "ENGINE";
      DisplayDraw.INSTANCE.text(g, title, 256.0F, 24.0F, 2.0F, p.getCyan(), DisplayDraw.Align.CENTER);
      paintEngine$bar(
         g,
         p,
         48.0F,
         82.0F,
         82.0F,
         240.0F,
         rpmPct / 110.0,
         rpmPct > 100.0 ? p.getAmber() : p.getGreen(),
         theme.getCyrillic() ? "ОБ%" : "N1%",
         MathKt.roundToInt(rpmPct) + "%"
      );
      paintEngine$bar(
         g,
         p,
         162.0F,
         82.0F,
         82.0F,
         240.0F,
         egtC / 1050.0,
         egtC > 880.0 ? p.getRed() : (egtC > 760.0 ? p.getAmber() : p.getGreen()),
         theme.getCyrillic() ? "Т ГАЗ" : "EGT",
         MathKt.roundToInt(egtC) + "°"
      );
      paintEngine$bar(
         g,
         p,
         276.0F,
         82.0F,
         82.0F,
         240.0F,
         fuel,
         fuel < 0.2 ? p.getRed() : (fuel < 0.35 ? p.getAmber() : p.getGreen()),
         theme.getCyrillic() ? "ТОПЛ" : "FUEL",
         MathKt.roundToInt(fuel * 100) + "%"
      );
      paintEngine$bar(
         g,
         p,
         390.0F,
         82.0F,
         82.0F,
         240.0F,
         hyd,
         hyd < 0.4 ? p.getRed() : (hyd < 0.7 ? p.getAmber() : p.getCyan()),
         theme.getCyrillic() ? "ГИДРО" : "HYD",
         MathKt.roundToInt(hyd * 100) + "%"
      );
      String abText = s.getAfterburner() && theme.getCyrillic()
         ? "ФОРСАЖ ВКЛ"
         : (
            s.getAfterburner()
               ? "AFTERBURNER MAX"
               : (
                  run && theme.getCyrillic()
                     ? "БЕСФОРС " + MathKt.roundToInt(thr * 100) + "%"
                     : (run ? "MIL / DRY " + MathKt.roundToInt(thr * 100) + "%" : (theme.getCyrillic() ? "ДВИГ ОТКЛ" : "ENGINE OFF"))
               )
         );
      int abCol = s.getAfterburner() ? p.getAmber() : (run ? p.getGreen() : p.getRed());
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      int $i$a$_shapes_AvionicsPagesPainter$paintEngine$1 = 0;
      s$iv.rect(48.0F, 384.0F, 464.0F, 434.0F, p.getBlack());
      s$iv.outline(48.0F, 384.0F, 464.0F, 434.0F, 2.0F, abCol);
      s$iv.draw();
      DisplayDraw.INSTANCE.text(g, abText, 256.0F, 409.0F, 1.9F, abCol, DisplayDraw.Align.CENTER);
      var33 = s.getWingSweepDegrees();
      if (var33 != null) {
         double deg = var33.doubleValue();
         int $i$a$_let_AvionicsPagesPainter$paintEngine$2 = 0;
         String swText = theme.getCyrillic() ? "СТРЕЛОВИДНОСТЬ: " + MathKt.roundToInt(deg) + "°" : "WING SWEEP: " + MathKt.roundToInt(deg) + "°";
         DisplayDraw.INSTANCE.text(g, swText, 256.0F, 466.0F, 1.6F, p.getCyan(), DisplayDraw.Align.CENTER);
      } else {
         AvionicsPagesPainter $this$paintEngine_u24lambda_u2422 = this;
         $i$a$_shapes_AvionicsPagesPainter$paintEngine$1 = 0;
         var33 = s.getGear();
         String var36;
         if (var33 != null) {
            double it = var33.doubleValue();
            int $i$a$_let_AvionicsPagesPainter$paintEngine$3$gearText$1 = 0;
            boolean dn = it > 0.85;
            var36 = theme.getCyrillic() ? (dn ? "ШАССИ ВЫП" : "ШАССИ УБР") : (dn ? "GEAR DOWN" : "GEAR UP");
         } else {
            var36 = "";
         }

         String gearText = var36;
         if (gearText.length() > 0) {
            DisplayDraw.INSTANCE.text(g, gearText, 256.0F, 466.0F, 1.6F, p.getCyan(), DisplayDraw.Align.CENTER);
         }
      }

      DisplayDraw.INSTANCE.outline(g, 2, 2, 510, 510, 2, p.getBezelLine());
      p.finish(g, 512);
   }

   public final void paintRotor(@NotNull GuiGraphics g, @NotNull FlightDisplayState s, @NotNull DisplayPalette p, @NotNull DisplayTheme theme) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(p, "p");
      Intrinsics.checkNotNullParameter(theme, "theme");
      g.fill(0, 0, 512, 512, p.getBackground());
      boolean run = s.getEngineRunning();
      Double var10000 = s.getTorque();
      double tq = RangesKt.coerceIn(var10000 != null ? var10000 : 0.0, 0.0, 1.25);
      var10000 = s.getRotorRpm();
      double nr = RangesKt.coerceIn(var10000 != null ? var10000 : (run ? 0.98 : 0.0), 0.0, 1.15);
      double np = RangesKt.coerceIn(nr * 1.01, 0.0, 1.15);
      double tgt = run ? 420.0 + 380.0 * RangesKt.coerceIn(tq, 0.0, 1.0) : 25.0;
      var10000 = s.getFuel();
      double fuel = RangesKt.coerceIn(var10000 != null ? var10000 : 0.85, 0.0, 1.0);
      double mgb = run ? (65.0 + 30.0 * RangesKt.coerceIn(tq, 0.0, 1.0)) * RangesKt.coerceIn(s.getHealth(), 0.2, 1.0) : 0.0;
      DisplayDraw.INSTANCE.text(g, theme.getCyrillic() ? "СИЛОВАЯ УСТ." : "ROTOR / XMSN", 256.0F, 24.0F, 2.0F, p.getCyan(), DisplayDraw.Align.CENTER);
      paintRotor$bar$24(
         g,
         p,
         34.0F,
         82.0F,
         70.0F,
         236.0F,
         tq / 1.2,
         tq > 1.0 ? p.getRed() : (tq > 0.88 ? p.getAmber() : p.getGreen()),
         theme.getCyrillic() ? "МОМ" : "TQ%",
         MathKt.roundToInt(tq * 100) + "%"
      );
      paintRotor$bar$24(
         g,
         p,
         124.0F,
         82.0F,
         70.0F,
         236.0F,
         nr / 1.15,
         (0.9 <= nr ? nr <= 1.05 : false) ? p.getGreen() : p.getAmber(),
         theme.getCyrillic() ? "НВ%" : "Nr%",
         MathKt.roundToInt(nr * 100) + "%"
      );
      paintRotor$bar$24(
         g,
         p,
         214.0F,
         82.0F,
         70.0F,
         236.0F,
         np / 1.15,
         (0.9 <= np ? np <= 1.05 : false) ? p.getGreen() : p.getAmber(),
         theme.getCyrillic() ? "СТ%" : "Np%",
         MathKt.roundToInt(np * 100) + "%"
      );
      paintRotor$bar$24(
         g,
         p,
         304.0F,
         82.0F,
         70.0F,
         236.0F,
         tgt / 950.0,
         tgt > 820.0 ? p.getRed() : (tgt > 720.0 ? p.getAmber() : p.getGreen()),
         theme.getCyrillic() ? "Т ГАЗ" : "TGT",
         MathKt.roundToInt(tgt) + "°"
      );
      paintRotor$bar$24(
         g,
         p,
         394.0F,
         82.0F,
         84.0F,
         236.0F,
         fuel,
         fuel < 0.2 ? p.getRed() : (fuel < 0.35 ? p.getAmber() : p.getGreen()),
         theme.getCyrillic() ? "ТОПЛ" : "FUEL",
         MathKt.roundToInt(fuel * 100) + "%"
      );
      String mgbLabel = theme.getCyrillic() ? "ГЛ. РЕДУКТОР (MGB)" : "MGB OIL PRESS";
      int mgbCol = s.getHealth() < 0.4 ? p.getRed() : p.getGreen();
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      int $i$a$_shapes_AvionicsPagesPainter$paintRotor$1 = 0;
      s$iv.rect(34.0F, 382.0F, 478.0F, 434.0F, p.getBlack());
      s$iv.outline(34.0F, 382.0F, 478.0F, 434.0F, 2.0F, mgbCol);
      s$iv.draw();
      DisplayDraw.INSTANCE.text(g, mgbLabel + "  " + MathKt.roundToInt(mgb) + " PSI", 256.0F, 408.0F, 1.75F, mgbCol, DisplayDraw.Align.CENTER);
      String modeStr = s.getHoverMode()
         ? (theme.getCyrillic() ? "АВТОВИСЕНИЕ ВКЛ" : "AUTO-HOVER ENGAGED")
         : (theme.getCyrillic() ? "РУЧНОЕ УПР." : "MANUAL FLIGHT");
      DisplayDraw.INSTANCE.text(g, modeStr, 256.0F, 466.0F, 1.55F, s.getHoverMode() ? p.getGreen() : p.getCyan(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.outline(g, 2, 2, 510, 510, 2, p.getBezelLine());
      p.finish(g, 512);
   }

   public final void paintHsi(
      @NotNull GuiGraphics g, @NotNull FlightDisplayState s, @NotNull RwrDisplayState rwr, int scale, @NotNull DisplayPalette p, @NotNull DisplayTheme theme
   ) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(rwr, "rwr");
      Intrinsics.checkNotNullParameter(p, "p");
      Intrinsics.checkNotNullParameter(theme, "theme");
      g.fill(0, 0, 512, 512, p.getBackground());
      float cx = 256.0F;
      float cy = 264.0F;
      float rad = 166.0F;
      double hdg = s.getHeading();
      Double var10000 = s.getPathRight();
      double track = var10000 != null ? var10000 : 0.0;
      RwrDisplayState.Threat topThreat = (RwrDisplayState.Threat)CollectionsKt.firstOrNull(rwr.getThreats());
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$paintHsi_u24lambda_u2426 = s$iv;
      int $i$a$_shapes_AvionicsPagesPainter$paintHsi$1 = 0;
      s$iv.disc(cx, cy, rad + 2.0F, 0.0F, p.getBlack(), 64);
      s$iv.disc(cx, cy, rad, rad - 2.0F, p.getFrame(), 64);
      s$iv.disc(cx, cy, rad * 0.5F, rad * 0.5F - 1.5F, p.getDim(), 48);

      for (int d = 0; d < 360; d += 5) {
         double rel = d - hdg;
         boolean major = d % 10 == 0;
         $this$paintHsi_u24lambda_u2426.tick(cx, cy, rel, rad - (major ? 18.0F : 10.0F), rad, major ? 2.8F : 1.6F, p.getWhite());
      }

      $this$paintHsi_u24lambda_u2426.tri(cx - 9.0F, cy - rad - 16.0F, cx + 9.0F, cy - rad - 16.0F, cx, cy - rad - 2.0F, p.getAmber());
      $this$paintHsi_u24lambda_u2426.tick(cx, cy, track, 20.0F, rad - 20.0F, 2.8F, p.getGreen());
      $this$paintHsi_u24lambda_u2426.line(cx, cy - 18.0F, cx, cy + 16.0F, 3.2F, p.getWhite());
      $this$paintHsi_u24lambda_u2426.line(cx - 16.0F, cy - 2.0F, cx + 16.0F, cy - 2.0F, 3.2F, p.getWhite());
      $this$paintHsi_u24lambda_u2426.line(cx - 8.0F, cy + 14.0F, cx + 8.0F, cy + 14.0F, 2.6F, p.getWhite());
      if (topThreat != null) {
         double ta = Math.toRadians(topThreat.getBearing());
         float tx = cx + (float)Math.sin(ta) * (rad + 14.0F);
         float ty = cy - (float)Math.cos(ta) * (rad + 14.0F);
         int tc = topThreat.getType() == RwrDisplayState.Type.MISSILE ? p.getRed() : p.getAmber();
         $this$paintHsi_u24lambda_u2426.disc(tx, ty, 7.5F, 0.0F, tc, 16);
         $this$paintHsi_u24lambda_u2426.tick(cx, cy, topThreat.getBearing(), rad - 8.0F, rad + 10.0F, 3.0F, tc);
      }

      $this$paintHsi_u24lambda_u2426.rect(cx - 46.0F, 22.0F, cx + 46.0F, 64.0F, p.getBlack());
      $this$paintHsi_u24lambda_u2426.outline(cx - 46.0F, 22.0F, cx + 46.0F, 64.0F, 2.5F, p.getWhite());
      s$iv.draw();
      IntProgression var26 = RangesKt.step((IntProgression)RangesKt.until(0, 360), 30);
      $i$f$shapes = var26.getFirst();
      int var31 = var26.getLast();
      int var35 = var26.getStep();
      if (var35 > 0 && $i$f$shapes <= var31 || var35 < 0 && var31 <= $i$f$shapes) {
         while (true) {
            double a = Math.toRadians($i$f$shapes - hdg);

            String label = switch ($i$f$shapes) {
               case 0 -> theme.getCyrillic() ? "С" : "N";
               case 90 -> theme.getCyrillic() ? "В" : "E";
               case 180 -> theme.getCyrillic() ? "Ю" : "S";
               case 270 -> theme.getCyrillic() ? "З" : "W";
               default -> String.valueOf($i$f$shapes / 10);
            };
            float lx = cx + (float)Math.sin(a) * (rad - 34.0F);
            float ly = cy - (float)Math.cos(a) * (rad - 34.0F);
            DisplayDraw.INSTANCE
               .text(g, label, lx, ly, $i$f$shapes % 90 == 0 ? 2.0F : 1.65F, $i$f$shapes % 90 == 0 ? p.getCyan() : p.getWhite(), DisplayDraw.Align.CENTER);
            if ($i$f$shapes == var31) {
               break;
            }

            $i$f$shapes += var35;
         }
      }

      int it = MathKt.roundToInt(hdg) % 360;
      int $i$a$_let_AvionicsPagesPainter$paintHsi$hInt$1 = 0;
      int hInt = it == 0 ? 360 : it;
      DisplayDraw var50 = DisplayDraw.INSTANCE;
      String var29 = "%03d";
      Object[] var33 = new Object[]{hInt};
      String var10002 = String.format(var29, Arrays.copyOf(var33, var33.length));
      Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
      var50.text(g, var10002, cx, 44.0F, 2.5F, p.getWhite(), DisplayDraw.Align.CENTER);
      $i$f$shapes = MathKt.roundToInt(theme.formatSpeed(s.getSpeedKmh()));
      DisplayDraw.INSTANCE.text(g, (theme.getCyrillic() ? "СКР" : "IAS") + " " + $i$f$shapes, 22.0F, 36.0F, 1.65F, p.getWhite(), DisplayDraw.Align.LEFT);
      DisplayDraw.INSTANCE.text(g, "GS " + $i$f$shapes, 22.0F, 62.0F, 1.55F, p.getGreen(), DisplayDraw.Align.LEFT);
      var10000 = s.getRadarAltitude();
      if (var10000 != null) {
         double ra = var10000.doubleValue();
         int $i$a$_let_AvionicsPagesPainter$paintHsi$2 = 0;
         int raltShown = MathKt.roundToInt(theme.formatRadarAlt(ra));
         DisplayDraw.INSTANCE.text(g, (theme.getCyrillic() ? "РВ" : "RALT") + " " + raltShown, 490.0F, 36.0F, 1.6F, p.getCyan(), DisplayDraw.Align.RIGHT);
      }

      DisplayDraw.INSTANCE.text(g, theme.getCyrillic() ? "НП / КРС" : "HSI / NAV", 22.0F, 476.0F, 1.65F, p.getCyan(), DisplayDraw.Align.LEFT);
      if (topThreat != null) {
         String var52;
         if (theme.getCyrillic()) {
            String var37 = "УГРОЗА %03d°";
            Object[] var41 = new Object[]{(MathKt.roundToInt(hdg + topThreat.getBearing()) % 360 + 360) % 360};
            var52 = String.format(var37, Arrays.copyOf(var41, var41.length));
            Intrinsics.checkNotNullExpressionValue(var52, "format(...)");
         } else {
            String var38 = "THREAT %03d°";
            Object[] var42 = new Object[]{(MathKt.roundToInt(hdg + topThreat.getBearing()) % 360 + 360) % 360};
            var52 = String.format(var38, Arrays.copyOf(var42, var42.length));
            Intrinsics.checkNotNullExpressionValue(var52, "format(...)");
         }

         String threatTag = var52;
         DisplayDraw.INSTANCE
            .text(g, threatTag, 490.0F, 476.0F, 1.55F, topThreat.getType() == RwrDisplayState.Type.MISSILE ? p.getRed() : p.getAmber(), DisplayDraw.Align.RIGHT);
      }

      DisplayDraw.INSTANCE.outline(g, 2, 2, 510, 510, 2, p.getBezelLine());
      p.finish(g, 512);
   }

   private static final void paintEngine$bar(
      GuiGraphics $g, DisplayPalette $p, float x, float y, float w, float h, double frac, int col, String label, String valueText
   ) {
      float fillH = (float)(h * RangesKt.coerceIn(frac, 0.0, 1.0));
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes($g);
      int $i$a$_shapes_AvionicsPagesPainter$paintEngine$bar$1 = 0;
      s$iv.rect(x, y, x + w, y + h, $p.getTapeDark());
      s$iv.rect(x + 4.0F, y + h - fillH, x + w - 4.0F, y + h, col);
      s$iv.outline(x, y, x + w, y + h, 2.0F, $p.getFrame());
      s$iv.draw();
      DisplayDraw.INSTANCE.text($g, label, x + w / 2.0F, y - 16.0F, 1.55F, $p.getCyan(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text($g, valueText, x + w / 2.0F, y + h + 18.0F, 1.65F, col, DisplayDraw.Align.CENTER);
   }

   private static final void paintRotor$bar$24(
      GuiGraphics $g, DisplayPalette $p, float x, float y, float w, float h, double frac, int col, String label, String valText
   ) {
      float fillH = (float)(h * RangesKt.coerceIn(frac, 0.0, 1.0));
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes($g);
      int $i$a$_shapes_AvionicsPagesPainter$paintRotor$bar$1 = 0;
      s$iv.rect(x, y, x + w, y + h, $p.getTapeDark());
      s$iv.rect(x + 4.0F, y + h - fillH, x + w - 4.0F, y + h, col);
      s$iv.outline(x, y, x + w, y + h, 2.0F, $p.getFrame());
      s$iv.draw();
      DisplayDraw.INSTANCE.text($g, label, x + w / 2.0F, y - 16.0F, 1.45F, $p.getCyan(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text($g, valText, x + w / 2.0F, y + h + 18.0F, 1.5F, col, DisplayDraw.Align.CENTER);
   }

   static {
      double[] var0 = new double[]{-150.0, -90.0, -50.0, -30.0, -10.0, 10.0, 30.0, 50.0, 90.0, 150.0};
      SPO15_SECTORS = var0;
      String[] var1 = new String[]{"П", "З", "Х", "Н", "F", "С"};
      SPO15_TYPE_LAMPS = var1;
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[RwrDisplayState.Type.values().length];

         try {
            var0[RwrDisplayState.Type.AIR.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[RwrDisplayState.Type.MISSILE.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[RwrDisplayState.Type.GROUND.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
