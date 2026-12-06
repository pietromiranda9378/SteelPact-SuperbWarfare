package com.atsuishio.superbwarfare.client.flightdisplay;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Locale;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.IntProgression;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;

public final class RadarDisplayPainter {
   @NotNull
   public static final RadarDisplayPainter INSTANCE = new RadarDisplayPainter();
   public static final int SIZE = 512;
   private static final int L = 70;
   private static final int R = 442;
   private static final int T = 70;
   private static final int B = 432;
   private static final int CX = 256;

   private RadarDisplayPainter() {
   }

   public final float buttonX(int k) {
      return 512 * (k + 1) / 6.0F;
   }

   public final float buttonY(int k) {
      return 512 * (k + 1) / 7.0F;
   }

   public final void paint(@NotNull GuiGraphics g, @NotNull RadarDisplayState s, int scale, @NotNull DisplayPalette p, @NotNull DisplayTheme theme) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(p, "p");
      Intrinsics.checkNotNullParameter(theme, "theme");
      g.fill(0, 0, 512, 512, p.getBackground());
      this.legends(g, s, p, theme, false);
      this.grid(g, s, p, theme);
      DisplayDraw.INSTANCE.scissor(512, 70, 70, 442, 432, scale);
      if (s.getStatus() == RadarDisplayState.Status.ACTIVE) {
         float x = this.xOf(s.getSweep());
         DisplayDraw this_$iv = DisplayDraw.INSTANCE;
         int $i$f$shapes = 0;
         DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
         int $i$a$_shapes_RadarDisplayPainter$paint$1 = 0;
         s$iv.rect(x - 1.5F, 70.0F, x + 1.5F, 432.0F, p.getGreen() & 16777215 | -1610612736);
         s$iv.rect(x - 9.0F, 70.0F, x + 9.0F, 432.0F, p.getGreen() & 16777215 | 570425344);
         s$iv.draw();
         Iterable<RadarDisplayState.Contact> $this$sortedBy$iv = s.getContacts();
         int $i$f$sortedBy = 0;

         for (RadarDisplayState.Contact c : CollectionsKt.sortedWith($this$sortedBy$iv, java.util.Comparator.comparing(RadarDisplayState.Contact::getLocked))) {
            this.contactBScope(g, c, s, p, theme);
         }
      }

      RenderSystem.disableScissor();
      DisplayDraw.INSTANCE.outline(g, 70, 70, 442, 432, 2, p.getFrame());
      this.drawStatusBanner(g, s, p, theme, 256.0F, 251.0F);
      this.lockedData(g, s, p, theme);
      DisplayDraw.INSTANCE.outline(g, 2, 2, 510, 510, 2, p.getBezelLine());
      p.finish(g, 512);
   }

   // $VF: synthetic method
   public static void paint$default(
      RadarDisplayPainter var0, GuiGraphics var1, RadarDisplayState var2, int var3, DisplayPalette var4, DisplayTheme var5, int var6, Object var7
   ) {
      if ((var6 & 16) != 0) {
         var5 = DisplayTheme.US_LEGACY;
      }

      var0.paint(var1, var2, var3, var4, var5);
   }

   public final void paintPpi(@NotNull GuiGraphics g, @NotNull RadarDisplayState s, int scale, @NotNull DisplayPalette p, @NotNull DisplayTheme theme) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(p, "p");
      Intrinsics.checkNotNullParameter(theme, "theme");
      g.fill(0, 0, 512, 512, p.getBackground());
      this.legends(g, s, p, theme, true);
      float cx = 256.0F;
      float cy = 256.0F;
      float rad = 180.0F;
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$paintPpi_u24lambda_u242 = s$iv;
      int $i$a$_shapes_RadarDisplayPainter$paintPpi$1 = 0;
      s$iv.disc(cx, cy, rad + 3.0F, 0.0F, p.getBlack(), 64);
      s$iv.disc(cx, cy, rad, rad - 2.2F, p.getFrame(), 64);
      s$iv.disc(cx, cy, rad * 0.75F, rad * 0.75F - 1.6F, p.getDim(), 64);
      s$iv.disc(cx, cy, rad * 0.5F, rad * 0.5F - 1.6F, p.getDim(), 64);
      s$iv.disc(cx, cy, rad * 0.25F, rad * 0.25F - 1.6F, p.getDim(), 64);
      IntProgression x = RangesKt.step((IntProgression)RangesKt.until(0, 360), 30);
      int deg = x.getFirst();
      int wedges = x.getLast();
      int var17 = x.getStep();
      if (var17 > 0 && deg <= wedges || var17 < 0 && wedges <= deg) {
         while (true) {
            boolean major = deg % 90 == 0;
            $this$paintPpi_u24lambda_u242.tick(cx, cy, deg, rad - (major ? 14.0F : 8.0F), rad, major ? 2.5F : 1.6F, p.getFrame());
            if (major) {
               $this$paintPpi_u24lambda_u242.tick(cx, cy, deg, 14.0F, rad - 16.0F, 1.2F, p.getDim());
            }

            if (deg == wedges) {
               break;
            }

            deg += var17;
         }
      }

      if (s.getStatus() == RadarDisplayState.Status.ACTIVE) {
         double sweepDeg = s.getPpiSweepDeg();
         wedges = 12;
         double trailDeg = 42.0;

         for (int w = 0; w < wedges; w++) {
            double a0 = Math.toRadians(sweepDeg - (w + 1) * trailDeg / wedges);
            double a1 = Math.toRadians(sweepDeg - w * trailDeg / wedges);
            int alpha = RangesKt.coerceIn((int)((1.0F - (float)w / wedges) * 88), 4, 88);
            int col = p.getGreen() & 16777215 | alpha << 24;
            $this$paintPpi_u24lambda_u242.tri(
               cx,
               cy,
               cx + (float)Math.sin(a0) * (rad - 2.0F),
               cy - (float)Math.cos(a0) * (rad - 2.0F),
               cx + (float)Math.sin(a1) * (rad - 2.0F),
               cy - (float)Math.cos(a1) * (rad - 2.0F),
               col
            );
         }

         $this$paintPpi_u24lambda_u242.tick(cx, cy, sweepDeg, 0.0F, rad - 2.0F, 2.8F, p.getGreen());
      }

      $this$paintPpi_u24lambda_u242.line(cx, cy - 10.0F, cx, cy + 8.0F, 2.4F, p.getWhite());
      $this$paintPpi_u24lambda_u242.line(cx - 9.0F, cy, cx + 9.0F, cy, 2.4F, p.getWhite());
      s$iv.draw();

      for (int q = 1; q < 4; q++) {
         String dist = this.formatRangeValue(s.getRangeScale() * q / 4.0, theme);
         DisplayDraw.INSTANCE.text(g, dist, cx + 6.0F, cy - rad * q / 4.0F + 10.0F, 1.15F, p.getDim(), DisplayDraw.Align.LEFT);
      }

      if (s.getStatus() == RadarDisplayState.Status.ACTIVE) {
         Iterable<RadarDisplayState.Contact> $this$sortedBy$iv = s.getContacts();
         int $i$f$sortedBy = 0;

         for (RadarDisplayState.Contact c : CollectionsKt.sortedWith($this$sortedBy$iv, java.util.Comparator.comparing(RadarDisplayState.Contact::getLocked))) {
            double a = Math.toRadians(c.getBearing());
            float rr = RangesKt.coerceIn((float)(c.getRange() / s.getRangeScale() * (rad - 8.0F)), 10.0F, rad - 8.0F);
            float xx = cx + (float)Math.sin(a) * rr;
            float y = cy - (float)Math.cos(a) * rr;
            this.drawContactSymbol(g, xx, y, c, p);
         }
      }

      this.drawStatusBanner(g, s, p, theme, cx, cy);
      this.lockedData(g, s, p, theme);
      DisplayDraw.INSTANCE.outline(g, 2, 2, 510, 510, 2, p.getBezelLine());
      p.finish(g, 512);
   }

   // $VF: synthetic method
   public static void paintPpi$default(
      RadarDisplayPainter var0, GuiGraphics var1, RadarDisplayState var2, int var3, DisplayPalette var4, DisplayTheme var5, int var6, Object var7
   ) {
      if ((var6 & 16) != 0) {
         var5 = DisplayTheme.US_LEGACY;
      }

      var0.paintPpi(var1, var2, var3, var4, var5);
   }

   private final void drawStatusBanner(GuiGraphics g, RadarDisplayState s, DisplayPalette p, DisplayTheme theme, float cx, float cy) {
      if (s.getStatus() != RadarDisplayState.Status.ACTIVE) {
         String var10000;
         switch (s.getStatus()) {
            case NO_RADAR:
               var10000 = theme.getCyrillic() ? "НЕТ РЛС" : "NO RADAR";
               break;
            case STANDBY:
               var10000 = theme.getCyrillic() ? "РЛС ОТКЛ" : "RADAR STBY";
               break;
            case ACTIVE:
               return;
            default:
               throw new NoWhenBranchMatchedException();
         }

         String label = var10000;
         int color = s.getStatus() == RadarDisplayState.Status.NO_RADAR ? p.getAmber() : p.getDim();
         DisplayDraw this_$iv = DisplayDraw.INSTANCE;
         int $i$f$shapes = 0;
         DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
         int $i$a$_shapes_RadarDisplayPainter$drawStatusBanner$1 = 0;
         s$iv.rect(cx - 88.0F, cy - 20.0F, cx + 88.0F, cy + 20.0F, p.getBlack());
         s$iv.outline(cx - 88.0F, cy - 20.0F, cx + 88.0F, cy + 20.0F, 2.0F, color);
         s$iv.draw();
         DisplayDraw.INSTANCE.text(g, label, cx, cy, 2.0F, color, DisplayDraw.Align.CENTER);
      }
   }

   private final float xOf(double bearing) {
      return (float)(256 + bearing / 60.0 * 186);
   }

   private final float yOf(double range, double scale) {
      return (float)(432 - range / scale * 362);
   }

   @NotNull
   public final String formatRangeLabel$superbwarfare(double rangeBlocks, @NotNull DisplayTheme theme) {
      Intrinsics.checkNotNullParameter(theme, "theme");
      return theme.getCyrillic()
         ? "Д=" + this.formatRangeValue(rangeBlocks, theme) + theme.getRangeUnit()
         : (
            theme.getMetric()
               ? this.formatRangeValue(rangeBlocks, theme) + " " + theme.getRangeUnit()
               : this.formatRangeValue(rangeBlocks, theme) + " " + theme.getRangeUnit()
         );
   }

   private final String formatRangeValue(double rangeBlocks, DisplayTheme theme) {
      String var10000;
      if (theme.getMetric()) {
         double km = rangeBlocks / 100.0;
         if (km >= 10.0) {
            var10000 = String.valueOf(MathKt.roundToInt(km));
         } else {
            Locale var6 = Locale.ROOT;
            String var7 = "%.1f";
            Object[] var8 = new Object[]{km};
            var10000 = String.format(var6, var7, Arrays.copyOf(var8, var8.length));
            Intrinsics.checkNotNullExpressionValue(var10000, "format(...)");
         }
      } else {
         var10000 = String.valueOf(RangesKt.coerceAtLeast(MathKt.roundToInt(rangeBlocks / 50.0), 5));
      }

      return var10000;
   }

   private final void legends(GuiGraphics g, RadarDisplayState s, DisplayPalette p, DisplayTheme theme, boolean ppi) {
      String[] var10000;
      if (theme.getCyrillic()) {
         String[] activeIdx = new String[]{"РЛС", "ОБЗ", "СНП", ppi ? "КРУГ" : "СЕКТ", "МЕНЮ"};
         var10000 = activeIdx;
      } else if (theme.getFrench()) {
         String[] var13 = new String[]{"VTB", "RDI", "RDY", ppi ? "PPI" : "BAL", "MENU"};
         var10000 = var13;
      } else if (theme.getSwedish()) {
         String[] var14 = new String[]{"PS-46", "TI", "TWS", ppi ? "PPI" : "SÖK", "MENY"};
         var10000 = var14;
      } else if (theme.getChinese()) {
         String[] var15 = new String[]{"PLAAF", "RWS", "TWS", ppi ? "PPI" : "SCAN", "MENU"};
         var10000 = var15;
      } else {
         String[] var16 = new String[]{theme.getRadarHeader(), "RWS", "TWS", ppi ? "PPI" : "SCAN", "MENU"};
         var10000 = var16;
      }

      String[] top = var10000;
      int activeIdx = ppi ? 3 : (StringsKt.equals(s.getMode(), "TWS", true) ? 2 : 1);
      int bottom = 0;

      for (int hdg = top.length; bottom < hdg; bottom++) {
         String label = top[bottom];
         boolean active = bottom == activeIdx && s.getStatus() == RadarDisplayState.Status.ACTIVE;
         DisplayDraw.INSTANCE.text(g, label, this.buttonX(bottom), 18.0F, 1.55F, active ? p.getWhite() : p.getCyan(), DisplayDraw.Align.CENTER);
         if (active) {
            DisplayDraw.INSTANCE.outline(g, MathKt.roundToInt(this.buttonX(bottom) - 26), 8, MathKt.roundToInt(this.buttonX(bottom) + 26), 29, 2, p.getWhite());
         }
      }

      if (theme.getCyrillic()) {
         String[] var19 = new String[]{"РЕЖ", "НП", "РЛС", "ВВ/ВЗ", "СПО"};
         var10000 = var19;
      } else if (theme.getFrench()) {
         String[] var20 = new String[]{"MOD", "HSI", "VTB", "ARM", "EW"};
         var10000 = var20;
      } else if (theme.getSwedish()) {
         String[] var21 = new String[]{"BYT", "HSI", "PS46", "VAP", "EW"};
         var10000 = var21;
      } else {
         String[] var22 = new String[]{"SWAP", "HSI", "FCR", theme.getStoresHeader(), theme.getEwHeader()};
         var10000 = var22;
      }

      String[] bottomx = var10000;
      int hdgx = 0;

      for (int k = bottomx.length; hdgx < k; hdgx++) {
         String label = bottomx[hdgx];
         DisplayDraw.INSTANCE.text(g, label, this.buttonX(hdgx), 495.0F, 1.5F, hdgx == 2 ? p.getWhite() : p.getCyan(), DisplayDraw.Align.CENTER);
      }

      DisplayDraw.INSTANCE.text(g, "▲", 14.0F, this.buttonY(0), 1.5F, p.getCyan(), DisplayDraw.Align.LEFT);
      DisplayDraw.INSTANCE
         .text(g, this.formatRangeLabel$superbwarfare(s.getRangeScale(), theme), 10.0F, this.buttonY(1), 1.35F, p.getWhite(), DisplayDraw.Align.LEFT);
      DisplayDraw.INSTANCE.text(g, "▼", 14.0F, this.buttonY(2), 1.5F, p.getCyan(), DisplayDraw.Align.LEFT);
      DisplayDraw.INSTANCE.text(g, ppi ? "360°" : "A6", 14.0F, this.buttonY(4), 1.45F, p.getCyan(), DisplayDraw.Align.LEFT);
      DisplayDraw.INSTANCE.text(g, "4B", 14.0F, this.buttonY(5), 1.45F, p.getCyan(), DisplayDraw.Align.LEFT);
      DisplayDraw.INSTANCE.text(g, theme.getCyrillic() ? "КРС" : "HDG", 498.0F, this.buttonY(0), 1.4F, p.getCyan(), DisplayDraw.Align.RIGHT);
      int it = MathKt.roundToInt(s.getHeading()) % 360;
      int $i$a$_let_RadarDisplayPainter$legends$hdg$1 = 0;
      hdgx = it == 0 ? 360 : it;
      DisplayDraw.INSTANCE.text(g, StringsKt.padStart(String.valueOf(hdgx), 3, '0'), 498.0F, this.buttonY(1), 1.55F, p.getWhite(), DisplayDraw.Align.RIGHT);
      DisplayDraw.INSTANCE.text(g, theme.getCyrillic() ? "ЦЕЛ" : "TGT", 498.0F, this.buttonY(3), 1.4F, p.getCyan(), DisplayDraw.Align.RIGHT);
      DisplayDraw.INSTANCE.text(g, String.valueOf(s.getContacts().size()), 498.0F, this.buttonY(4), 1.55F, p.getWhite(), DisplayDraw.Align.RIGHT);
   }

   private final void grid(GuiGraphics g, RadarDisplayState s, DisplayPalette p, DisplayTheme theme) {
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$grid_u24lambda_u246 = s$iv;
      int $i$a$_shapes_RadarDisplayPainter$grid$1 = 0;
      s$iv.rect(70.0F, 70.0F, 442.0F, 432.0F, p.getBlack());

      for (int q = 1; q < 4; q++) {
         float y = 70 + 362 * q / 4.0F;

         for (float x = 74.0F; x < 442.0F; x += 22.0F) {
            $this$grid_u24lambda_u246.rect(x, y, Math.min(x + 10.0F, 442.0F), y + 2.0F, p.getDim());
         }
      }

      for (int a = -60; a <= 60; a += 10) {
         float x = INSTANCE.xOf(a);
         boolean major = a % 30 == 0;
         $this$grid_u24lambda_u246.rect(x - 1.0F, 432 - (major ? 14.0F : 7.0F), x + 1.0F, 432.0F, p.getFrame());
         if (major && a != -60 && a != 60) {
            for (float y = 74.0F; y < 416.0F; y += 18.0F) {
               $this$grid_u24lambda_u246.rect(x, y, x + 2.0F, Math.min(y + 6.0F, 416.0F), p.getDim());
            }
         }
      }

      $this$grid_u24lambda_u246.tri(247.0F, 448.0F, 265.0F, 448.0F, 256.0F, 436.0F, p.getWhite());
      s$iv.draw();

      for (int q = 1; q < 4; q++) {
         float y = 70 + 362 * q / 4.0F;
         String label = this.formatRangeValue(s.getRangeScale() * (4 - q) / 4.0, theme);
         DisplayDraw.INSTANCE.text(g, label, 76.0F, y - 9.0F, 1.2F, p.getDim(), DisplayDraw.Align.LEFT);
      }
   }

   private final void contactBScope(GuiGraphics g, RadarDisplayState.Contact c, RadarDisplayState s, DisplayPalette p, DisplayTheme theme) {
      float x = this.xOf(c.getBearing());
      float y = this.yOf(c.getRange(), s.getRangeScale());
      this.drawContactSymbol(g, x, y, c, p);
      if (c.getAir()) {
         int alt = theme.getMetric() ? MathKt.roundToInt(c.getRelativeAltitude() / 10.0) : MathKt.roundToInt(c.getRelativeAltitude() * 3.28084 / 100.0);
         int color = c.getLocked() ? p.getAmber() : (c.getFriendly() ? p.getGreen() : p.getWhite());
         DisplayDraw.INSTANCE.text(g, (alt > 0 ? "+" : "") + alt, x, y + 16.0F, 1.25F, color, DisplayDraw.Align.CENTER);
      }
   }

   private final void drawContactSymbol(GuiGraphics g, float x, float y, RadarDisplayState.Contact c, DisplayPalette p) {
      float half = 8.5F;
      int color = c.getLocked() ? p.getAmber() : (c.getFriendly() ? p.getGreen() : (c.getAir() ? p.getWhite() : p.getCyan()));
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      int $i$a$_shapes_RadarDisplayPainter$drawContactSymbol$1 = 0;
      if (c.getFriendly()) {
         s$iv.disc(x, y, 9.5F, 7.0F, color, 20);
      } else if (c.getAir()) {
         s$iv.rect(x - half, y - half, x + half, y + half, color);
      } else {
         s$iv.outline(x - half + 1.0F, y - half + 1.0F, x + half - 1.0F, y + half - 1.0F, 2.2F, color);
      }

      if (c.getLocked()) {
         s$iv.disc(x, y, 16.5F, 13.5F, p.getAmber(), 32);
         s$iv.line(x, y - 16.5F, x, y - 28.0F, 2.8F, p.getAmber());
      }

      s$iv.draw();
   }

   private final void lockedData(GuiGraphics g, RadarDisplayState s, DisplayPalette p, DisplayTheme theme) {
      Iterable $this$firstOrNull$iv = s.getContacts();
      int $i$f$firstOrNull = 0;
      Iterator it = $this$firstOrNull$iv.iterator();

      Object var10000;
      while (true) {
         if (it.hasNext()) {
            Object element$iv = it.next();
            RadarDisplayState.Contact itx = (RadarDisplayState.Contact)element$iv;
            int $i$a$_firstOrNull_RadarDisplayPainter$lockedData$c$1 = 0;
            if (!itx.getLocked()) {
               continue;
            }

            var10000 = element$iv;
            break;
         }

         var10000 = null;
         break;
      }

      var10000 = (RadarDisplayState.Contact)var10000;
      if ((RadarDisplayState.Contact)var10000 != null) {
         RadarDisplayState.Contact c = (RadarDisplayState.Contact)var10000;
         String dist = this.formatRangeValue(c.getRange(), theme);
         if (theme.getCyrillic()) {
            int itx = MathKt.roundToInt(c.getBearing());
            int $i$a$_let_RadarDisplayPainter$lockedData$text$1 = 0;
            var10000 = "П" + (itx >= 0 ? "+" + itx : String.valueOf(itx)) + "  Д" + dist + "  V" + MathKt.roundToInt(c.getClosing());
         } else {
            int itx = MathKt.roundToInt(c.getBearing());
            int $i$a$_let_RadarDisplayPainter$lockedData$text$2 = 0;
            var10000 = "B" + (itx >= 0 ? "R" + itx : "L" + Math.abs(itx)) + "  R" + dist + "  Vc" + MathKt.roundToInt(c.getClosing());
         }

         String text = (String)var10000;
         DisplayDraw.INSTANCE.text(g, text, 256.0F, 54.0F, 1.5F, p.getAmber(), DisplayDraw.Align.CENTER);
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[RadarDisplayState.Status.values().length];

         try {
            var0[RadarDisplayState.Status.NO_RADAR.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[RadarDisplayState.Status.STANDBY.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[RadarDisplayState.Status.ACTIVE.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
