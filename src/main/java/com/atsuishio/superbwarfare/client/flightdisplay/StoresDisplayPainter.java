package com.atsuishio.superbwarfare.client.flightdisplay;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.math.MathKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;

public final class StoresDisplayPainter {
   @NotNull
   public static final StoresDisplayPainter INSTANCE = new StoresDisplayPainter();
   public static final int SIZE = 512;
   private static final float L = 44.0F;
   private static final float R = 468.0F;
   private static final float T = 58.0F;
   private static final float B = 398.0F;

   private StoresDisplayPainter() {
   }

   public final void paint(@NotNull GuiGraphics g, @NotNull StoresDisplayState s, int scale, @NotNull DisplayPalette p, @NotNull DisplayTheme theme) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(p, "p");
      Intrinsics.checkNotNullParameter(theme, "theme");
      g.fill(0, 0, 512, 512, p.getBackground());
      this.legends(g, s, p, theme);
      if (!s.getLive()) {
         DisplayDraw.INSTANCE.text(g, theme.getStoresHeader(), 256.0F, 236.0F, 3.0F, p.getDim(), DisplayDraw.Align.CENTER);
         DisplayDraw.INSTANCE.text(g, theme.getCyrillic() ? "ОЖИД" : "STBY", 256.0F, 274.0F, 2.0F, p.getDim(), DisplayDraw.Align.CENTER);
      } else {
         this.diagram(g, s, p);
         this.footer(g, s, p, theme);
      }

      DisplayDraw.INSTANCE.outline(g, 2, 2, 510, 510, 2, p.getBezelLine());
      p.finish(g, 512);
   }

   // $VF: synthetic method
   public static void paint$default(
      StoresDisplayPainter var0, GuiGraphics var1, StoresDisplayState var2, int var3, DisplayPalette var4, DisplayTheme var5, int var6, Object var7
   ) {
      if ((var6 & 16) != 0) {
         var5 = DisplayTheme.US_LEGACY;
      }

      var0.paint(var1, var2, var3, var4, var5);
   }

   private final void legends(GuiGraphics g, StoresDisplayState s, DisplayPalette p, DisplayTheme theme) {
      String[] var10000;
      if (theme.getCyrillic()) {
         String[] bottom = new String[]{"СБР", "ВЗ", "ВВ", "ВООР", "МЕНЮ"};
         var10000 = bottom;
      } else if (theme.getFrench()) {
         String[] var11 = new String[]{"JET", "A-S", "A-A", "ARM", "MENU"};
         var10000 = var11;
      } else if (theme.getHelicopter()) {
         String[] var12 = new String[]{"JET", "MSL", "RKT", "WPN", "MENU"};
         var10000 = var12;
      } else if (theme == DisplayTheme.US_A10) {
         String[] var13 = new String[]{"S-J", "PROF", "STAT", "DSMS", "INV"};
         var10000 = var13;
      } else {
         String[] var14 = new String[]{"S-J", "A-G", "A-A", "INV", "MENU"};
         var10000 = var14;
      }

      String[] top = var10000;
      int var15 = 0;

      for (int var7 = top.length; var15 < var7; var15++) {
         String label = top[var15];
         float x = RadarDisplayPainter.INSTANCE.buttonX(var15);
         DisplayDraw.INSTANCE.text(g, label, x, 18.0F, 1.55F, var15 == 3 ? p.getWhite() : p.getCyan(), DisplayDraw.Align.CENTER);
         if (var15 == 3) {
            DisplayDraw.INSTANCE.outline(g, MathKt.roundToInt(x - 24), 8, MathKt.roundToInt(x + 24), 29, 2, p.getWhite());
         }
      }

      if (theme.getCyrillic()) {
         String[] var17 = new String[]{"РЕЖ", "НП", "ВООР", "РЛС", "СПО"};
         var10000 = var17;
      } else if (theme.getFrench()) {
         String[] var18 = new String[]{"MOD", "HSI", "ARM", "VTB", "EW"};
         var10000 = var18;
      } else if (theme.getHelicopter()) {
         String[] var19 = new String[]{"SWAP", "HSI", "WPN", "FCR", "ASE"};
         var10000 = var19;
      } else {
         String[] var20 = new String[]{"SWAP", "HSI", theme.getStoresHeader(), theme.getRadarHeader(), theme.getEwHeader()};
         var10000 = var20;
      }

      String[] bottom = var10000;
      int var21 = 0;

      for (int k = bottom.length; var21 < k; var21++) {
         String label = bottom[var21];
         DisplayDraw.INSTANCE
            .text(g, label, RadarDisplayPainter.INSTANCE.buttonX(var21), 495.0F, 1.55F, var21 == 2 ? p.getWhite() : p.getCyan(), DisplayDraw.Align.CENTER);
      }
   }

   private final void diagram(GuiGraphics g, StoresDisplayState s, DisplayPalette p) {
      DoubleRef minX = new DoubleRef();
      minX.element = Double.MAX_VALUE;
      DoubleRef maxX = new DoubleRef();
      maxX.element = -Double.MAX_VALUE;
      DoubleRef minZ = new DoubleRef();
      minZ.element = Double.MAX_VALUE;
      DoubleRef maxZ = new DoubleRef();
      maxZ.element = -Double.MAX_VALUE;
      double[][] span = s.getPlanform();
      int st = 0;

      for (int length = ((Object[])span).length; st < length; st++) {
         double[] pl = span[st];

         for (int i = 0; i + 1 < pl.length; i += 2) {
            diagram$include(minX, maxX, minZ, maxZ, pl[i], pl[i + 1]);
         }
      }

      for (StoresDisplayState.Station stx : s.getStations()) {
         diagram$include(minX, maxX, minZ, maxZ, stx.getX(), stx.getZ());
      }

      if (minX.element > maxX.element) {
         minX.element = -1.0;
         maxX.element = 1.0;
         minZ.element = -1.0;
         maxZ.element = 1.0;
      }

      double spanx = Math.max(maxX.element - minX.element, 0.5);
      double length = Math.max(maxZ.element - minZ.element, 0.5);
      float k = (float)Math.min(424.0F / spanx, 340.0F / length) * 0.94F;
      float cx = 256.0F;
      float cy = 228.0F;
      double mx = (minX.element + maxX.element) / 2;
      double mz = (minZ.element + maxZ.element) / 2;
      Iterable $this$sortedBy$iv = CollectionsKt.withIndex(s.getStations());
      int $i$f$sortedBy = 0;
      List<IndexedValue<StoresDisplayState.Station>> ordered = CollectionsKt.sortedWith(
         (Iterable<IndexedValue<StoresDisplayState.Station>>)$this$sortedBy$iv,
         java.util.Comparator.comparing(it -> it.getValue().getX())
      );
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      $i$f$sortedBy = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$diagram_u24lambda_u241 = s$iv;
      int $i$a$_shapes_StoresDisplayPainter$diagram$1 = 0;
      double[][] x = s.getPlanform();
      int y = 0;

      for (int color = ((Object[])x).length; y < color; y++) {
         double[] pl = x[y];

         for (int i = 0; i + 3 < pl.length; i += 2) {
            $this$diagram_u24lambda_u241.line(
               diagram$sx(cx, mx, k, pl[i]),
               diagram$sy(cy, mz, k, pl[i + 1]),
               diagram$sx(cx, mx, k, pl[i + 2]),
               diagram$sy(cy, mz, k, pl[i + 3]),
               2.2F,
               p.getGreen()
            );
         }

         if (pl.length >= 4) {
            $this$diagram_u24lambda_u241.line(
               diagram$sx(cx, mx, k, pl[pl.length - 2]),
               diagram$sy(cy, mz, k, pl[pl.length - 1]),
               diagram$sx(cx, mx, k, pl[0]),
               diagram$sy(cy, mz, k, pl[1]),
               2.2F,
               p.getGreen()
            );
         }
      }

      for (float yx = 58.0F; yx < 398.0F; yx += 16.0F) {
         $this$diagram_u24lambda_u241.line(cx - (float)((0 - mx) * k), yx, cx - (float)((0 - mx) * k), Math.min(yx + 8.0F, 398.0F), 1.2F, p.getDim());
      }

      for (IndexedValue<StoresDisplayState.Station> iv : ordered) {
         StoresDisplayState.Station stx = (StoresDisplayState.Station)iv.getValue();
         float xx = diagram$sx(cx, mx, k, stx.getX());
         float yy = diagram$sy(cy, mz, k, stx.getZ());
         int color = stx.getSelected() ? p.getAmber() : (stx.getLoaded() ? p.getWhite() : p.getDim());
         if (!stx.getLoaded()) {
            $this$diagram_u24lambda_u241.outline(xx - 7.0F, yy - 7.0F, xx + 7.0F, yy + 7.0F, 2.0F, color);
         } else {
            label136: {
               label135: {
                  label134: {
                     String t = stx.getCategory();
                     if (t != null) {
                        switch (t.hashCode()) {
                           case -1150626692:
                              if (t.equals("COMMAND_GUIDED")) {
                                 break label135;
                              }
                              break;
                           case -912900581:
                              if (t.equals("AIR_TO_AIR")) {
                                 break label135;
                              }
                              break;
                           case -682735377:
                              if (t.equals("GUN_TURRET")) {
                                 break label134;
                              }
                              break;
                           case -308208906:
                              if (t.equals("AIR_TO_GROUND")) {
                                 break label135;
                              }
                              break;
                           case 327883716:
                              if (t.equals("ANTI_RADIATION")) {
                                 break label135;
                              }
                              break;
                           case 626485945:
                              if (t.equals("MISSILE_LAUNCHER")) {
                                 break label135;
                              }
                              break;
                           case 714151482:
                              if (t.equals("ROCKET_POD")) {
                                 break label134;
                              }
                              break;
                           case 1096673926:
                              if (t.equals("GUN_POD")) {
                                 break label134;
                              }
                              break;
                           case 1407399287:
                              if (t.equals("TARGETING_POD")) {
                                 $this$diagram_u24lambda_u241.rect(xx - 4.0F, yy - 6.0F, xx + 4.0F, yy + 13.0F, color);
                                 $this$diagram_u24lambda_u241.disc(xx, yy - 9.0F, 6.0F, 0.0F, color, 16);
                                 break label136;
                              }
                              break;
                           case 1996486869:
                              if (t.equals("CRUISE")) {
                                 break label135;
                              }
                        }
                     }

                     $this$diagram_u24lambda_u241.disc(xx, yy - 1.0F, 7.5F, 0.0F, color, 20);
                     float[] var33 = new float[]{xx - 3.0F, yy + 5.0F, xx + 3.0F, yy + 5.0F, xx + 6.0F, yy + 13.0F, xx - 6.0F, yy + 13.0F};
                     $this$diagram_u24lambda_u241.poly(var33, color);
                     break label136;
                  }

                  $this$diagram_u24lambda_u241.rect(xx - 6.0F, yy - 12.0F, xx + 6.0F, yy + 12.0F, color);
                  break label136;
               }

               $this$diagram_u24lambda_u241.rect(xx - 3.0F, yy - 12.0F, xx + 3.0F, yy + 13.0F, color);
               $this$diagram_u24lambda_u241.tri(xx - 3.0F, yy - 12.0F, xx + 3.0F, yy - 12.0F, xx, yy - 18.0F, color);
               $this$diagram_u24lambda_u241.tri(xx - 3.0F, yy + 7.0F, xx - 9.0F, yy + 14.0F, xx - 3.0F, yy + 13.0F, color);
               $this$diagram_u24lambda_u241.tri(xx + 3.0F, yy + 7.0F, xx + 9.0F, yy + 14.0F, xx + 3.0F, yy + 13.0F, color);
            }

            if (stx.getInternal()) {
               for (float t = -12.0F; t < 12.0F; t += 8.0F) {
                  $this$diagram_u24lambda_u241.rect(xx - 12.0F, yy + t, xx - 10.0F, yy + t + 4.0F, p.getDim());
                  $this$diagram_u24lambda_u241.rect(xx + 10.0F, yy + t, xx + 12.0F, yy + t + 4.0F, p.getDim());
               }
            }
         }
      }

      s$iv.draw();
      Iterator var40 = ordered.iterator();
      $i$f$sortedBy = 0;

      while (var40.hasNext()) {
         int n = $i$f$sortedBy++;
         IndexedValue ivx = (IndexedValue)var40.next();
         StoresDisplayState.Station stx = (StoresDisplayState.Station)ivx.getValue();
         float xx = diagram$sx(cx, mx, k, stx.getX());
         float yx = diagram$sy(cy, mz, k, stx.getZ());
         int color = stx.getSelected() ? p.getAmber() : (stx.getLoaded() ? p.getWhite() : p.getDim());
         String label = stx.getStore() == null
            ? "---"
            : (
               stx.getRemaining() > 1
                  ? this.shortName(stx.getStore()) + " x" + stx.getRemaining()
                  : (stx.getRemaining() == 1 ? this.shortName(stx.getStore()) : this.shortName(stx.getStore()) + " 0")
            );
         boolean below = n % 2 == 0;
         DisplayDraw.INSTANCE.text(g, label, xx, below ? yx + 24.0F : yx - 22.0F, 1.15F, color, DisplayDraw.Align.CENTER);
      }
   }

   private final void footer(GuiGraphics g, StoresDisplayState s, DisplayPalette p, DisplayTheme theme) {
      Object var32 = null;
      String gunTag = theme.getCyrillic() ? "ПШК" : "GUN";
      String gun = s.getGuns().isEmpty()
         ? gunTag + " ---"
         : gunTag + " " + CollectionsKt.joinToString(s.getGuns(), " ", "", "", -1, "...", StoresDisplayPainter::footer$lambda$2);
      DisplayDraw.INSTANCE.text(g, gun, 44.0F, 422.0F, 1.35F, p.getWhite(), DisplayDraw.Align.LEFT);
      String wtTag = theme.getCyrillic() ? "МАС" : "WT";
      DisplayDraw.INSTANCE.text(g, wtTag + " " + MathKt.roundToInt(s.getPayloadKg()) + " KG", 468.0F, 422.0F, 1.35F, p.getCyan(), DisplayDraw.Align.RIGHT);
      var $this$count$iv = s.getStations();
      int $i$f$count = 0;
      int var10000;
      if ($this$count$iv instanceof Collection && ((Collection)$this$count$iv).isEmpty()) {
         var10000 = 0;
      } else {
         int count$iv = 0;

         for (Object element$iv : $this$count$iv) {
            StoresDisplayState.Station it = (StoresDisplayState.Station)element$iv;
            int $i$a$_count_StoresDisplayPainter$footer$loaded$1 = 0;
            if (it.getLoaded()) {
               if (++count$iv < 0) {
                  CollectionsKt.throwCountOverflow();
               }
            }
         }

         var10000 = count$iv;
      }

      int loaded = var10000;
      String staTag = theme.getCyrillic() ? "ТЧК" : "STA";
      DisplayDraw.INSTANCE.text(g, staTag + " " + loaded + "/" + s.getStations().size(), 44.0F, 444.0F, 1.35F, p.getCyan(), DisplayDraw.Align.LEFT);
      Iterable $this$firstOrNull$iv = s.getStations();
      int $i$f$firstOrNull = 0;
      Iterator var26 = $this$firstOrNull$iv.iterator();

      while (true) {
         if (var26.hasNext()) {
            Object element$ivx = var26.next();
            StoresDisplayState.Station it = (StoresDisplayState.Station)element$ivx;
            int $i$a$_firstOrNull_StoresDisplayPainter$footer$selected$1 = 0;
            if (!it.getSelected()) {
               continue;
            }

            var32 = element$ivx;
            break;
         }

         var32 = null;
         break;
      }

      String selected = (StoresDisplayState.Station)var32 != null ? ((StoresDisplayState.Station)var32).getStore() : null;
      if (selected != null) {
         String selTag = theme.getCyrillic() ? "ВЫБ" : "SEL";
         DisplayDraw.INSTANCE.text(g, selTag + " " + this.shortName(selected), 468.0F, 444.0F, 1.35F, p.getAmber(), DisplayDraw.Align.RIGHT);
      }

      if (s.getFlares() != null || s.getChaff() != null) {
         String var34 = null;
         String var36 = null;
         label85: {
            Integer var33 = s.getFlares();
            if (var33 != null) {
               int it = var33.intValue();
               int $i$a$_let_StoresDisplayPainter$footer$fStr$1 = 0;
               var34 = it >= 255 ? "∞" : String.valueOf(it);
               if (var34 != null) {
                  break label85;
               }
            }

            var34 = "--";
         }

         String fStr;
         label79: {
            fStr = var34;
            Integer var35 = s.getChaff();
            if (var35 != null) {
               int it = var35.intValue();
               int $i$a$_let_StoresDisplayPainter$footer$cStr$1 = 0;
               var36 = it >= 255 ? "∞" : String.valueOf(it);
               if (var36 != null) {
                  break label79;
               }
            }

            var36 = "--";
         }

         String cStr = var36;
         String cmText = theme.getCyrillic()
            ? "ЛТЦ " + fStr + "  ДО " + cStr + "  " + s.getCmProgram()
            : "FLR " + fStr + "  CHF " + cStr + "  " + s.getCmProgram();
         DisplayDraw.INSTANCE.text(g, StringsKt.trim(cmText).toString(), 256.0F, 468.0F, 1.35F, p.getGreen(), DisplayDraw.Align.CENTER);
      }
   }

   private final String shortName(String name) {
      CharSequence var3 = name;
      Regex var4 = new Regex("\\s*[·(].*$");
      String var5 = "";
      String var10000 = StringsKt.trim(var4.replace(var3, var5)).toString().toUpperCase(Locale.ROOT);
      Intrinsics.checkNotNullExpressionValue(var10000, "toUpperCase(...)");
      String cleaned = var10000;
      if (cleaned.length() <= 9) {
         var10000 = cleaned;
      } else {
         var10000 = cleaned.substring(0, 9);
         Intrinsics.checkNotNullExpressionValue(var10000, "substring(...)");
      }

      return var10000;
   }

   private final boolean near(float a, float b) {
      return Math.abs(a - b) < 1.0F;
   }

   private static final void diagram$include(DoubleRef minX, DoubleRef maxX, DoubleRef minZ, DoubleRef maxZ, double x, double z) {
      minX.element = Math.min(minX.element, x);
      maxX.element = Math.max(maxX.element, x);
      minZ.element = Math.min(minZ.element, z);
      maxZ.element = Math.max(maxZ.element, z);
   }

   private static final float diagram$sx(float cx, double mx, float k, double x) {
      return cx - (float)((x - mx) * k);
   }

   private static final float diagram$sy(float cy, double mz, float k, double z) {
      return cy - (float)((z - mz) * k);
   }

   private static final CharSequence footer$lambda$2(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return INSTANCE.shortName(it);
   }
}
