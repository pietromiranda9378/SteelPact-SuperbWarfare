package com.atsuishio.superbwarfare.client.flightdisplay;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.IntProgression;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class GaugePainter {
   @NotNull
   public static final GaugePainter INSTANCE = new GaugePainter();
   public static final int CELL = 256;
   private static final float C = 128.0F;
   private static final float R = 120.0F;
   @NotNull
   private static GaugePainter.Style style = GaugePainter.Style.AMERICAN;
   private static final int OUTLINE = -16777216;
   private static final int ORANGE = -30180;
   private static final int RED = -2083798;
   private static final int GREEN = -12601008;
   private static final int YELLOW = -867792;
   private static double peakHigh = 1.0;
   private static double peakLow = 1.0;

   private GaugePainter() {
   }

   private final boolean getRu() {
      return style == GaugePainter.Style.SOVIET;
   }

   private final String words(String american, String soviet) {
      return this.getRu() ? soviet : american;
   }

   private final int getFACE() {
      return this.getRu() ? -15722982 : -15527149;
   }

   private final int getMARK() {
      return this.getRu() ? -2692894 : -723728;
   }

   private final int getLABEL() {
      return this.getRu() ? -3875626 : -1513246;
   }

   private final int getNEEDLE() {
      return this.getRu() ? -1641748 : -460556;
   }

   private final int getSKY() {
      return this.getRu() ? -11824184 : -6644062;
   }

   private final int getGROUND() {
      return this.getRu() ? -9549272 : -15329770;
   }

   private final int getSYMBOL() {
      return this.getRu() ? -986904 : -863714;
   }

   public final void paint(
      @NotNull GuiGraphics g, @NotNull GaugePainter.Kind kind, @NotNull FlightDisplayState s, @NotNull RwrDisplayState rwr, @NotNull GaugePainter.Style faces
   ) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(kind, "kind");
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(rwr, "rwr");
      Intrinsics.checkNotNullParameter(faces, "faces");
      style = faces;
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      int $i$a$_shapes_GaugePainter$paint$1 = 0;
      DisplayDraw.Shapes.disc$default(s$iv, 128.0F, 128.0F, 128.0F, 0.0F, -16448251, 0, 32, null);
      DisplayDraw.Shapes.disc$default(s$iv, 128.0F, 128.0F, 120.0F, 0.0F, INSTANCE.getFACE(), 0, 32, null);
      if (INSTANCE.getRu()) {
         DisplayDraw.Shapes.disc$default(s$iv, 128.0F, 128.0F, 120.0F, 117.5F, -12823472, 0, 32, null);
      }

      s$iv.draw();
      switch (kind) {
         case ALTIMETER:
            this.altimeter(g, s);
            break;
         case ATTITUDE:
            this.attitude(g, s);
            break;
         case HEADING:
            this.heading(g, s);
            break;
         case THROTTLE:
            String var22 = this.words("THROTTLE", "РУД");
            Double var24 = s.getThrottle();
            dial$default(this, g, var22, "%", 0.0, 100.0, 10.0, 20.0, (var24 != null ? var24 : 0.0) * 100.0, null, null, 95.0, null, null, null, 0, 31488, null);
            break;
         case AIRSPEED:
            this.airspeed(g, s);
            break;
         case MACH:
            String var21 = this.words("MACH", "ЧИСЛО М");
            Double var23 = s.getMach();
            dial$default(this, g, var21, "M", 0.0, 2.0, 0.05, 0.5, var23 != null ? var23 : 0.0, null, null, 1.85, null, null, null, 1, 15104, null);
            break;
         case AOA:
            String var14 = this.words("AOA", "УГОЛ АТАКИ");
            String $this$paint_u24lambda_u240 = this.words("DEG", "ГРАД");
            Double var17 = s.getAngleOfAttack();
            double var15 = var17 != null ? var17 : 0.0;
            dial$default(this, g, var14, $this$paint_u24lambda_u240, -10.0, 40.0, 1.0, 10.0, var15, 0.0, 15.0, 25.0, null, 15.0, 25.0, 0, 18432, null);
            break;
         case VVI:
            this.vvi(g, s);
            break;
         case G_METER:
            this.gMeter(g, s);
            break;
         case RWR:
            this.rwr(g, rwr);
            break;
         case ROTOR_RPM:
            this.rotorRpm(g, s);
            break;
         case TORQUE:
            String var20 = this.words("TORQUE", "МОМЕНТ");
            Double var10008 = s.getTorque();
            dial$default(
               this, g, var20, "%", 0.0, 120.0, 5.0, 20.0, (var10008 != null ? var10008 : 0.0) * 100.0, 0.0, 100.0, 100.0, null, null, null, 0, 30720, null
            );
            break;
         case FUEL_QTY:
            Double var19 = s.getFuel();
            this.fuel(g, var19 != null ? var19 : 0.72);
            break;
         case RADAR_ALT:
            this.radarAlt(g, s);
            break;
         case CLOCK:
            this.clock(g, s.getDayTime());
            break;
         case TURN_SLIP:
            this.turnSlip(g, s);
            break;
         case ENGINE_RPM:
            double var16;
            if (!s.getEngineRunning()) {
               var16 = 0.0;
            } else {
               Double var18 = s.getThrottle();
               var16 = 58.0 + 42.0 * RangesKt.coerceIn(var18 != null ? var18 : 0.0, 0.0, 1.0) + (s.getAfterburner() ? 2.0 : 0.0);
            }

            double rpm = var16;
            dial$default(
               this,
               g,
               this.words("TACH", "ОБОРОТЫ"),
               this.words("% RPM", "%"),
               0.0,
               110.0,
               2.0,
               20.0,
               rpm,
               60.0,
               100.0,
               103.0,
               null,
               null,
               null,
               0,
               30720,
               null
            );
            break;
         case EGT:
            double var10000;
            if (!s.getEngineRunning()) {
               var10000 = 20.0;
            } else {
               Double var10002 = s.getThrottle();
               var10000 = 320.0 + 480.0 * RangesKt.coerceIn(var10002 != null ? var10002 : 0.0, 0.0, 1.0) + (s.getAfterburner() ? 140.0 : 0.0);
            }

            double egt = var10000;
            dial$default(this, g, this.words("FTIT", "Т ГАЗОВ"), "°C", 0.0, 1000.0, 50.0, 200.0, egt, 300.0, 850.0, 900.0, null, null, null, 0, 30720, null);
            break;
         case AMMO:
            this.ammo(g, s.getAmmo());
            break;
         case FILLER_FUEL:
            this.fuel(g, 0.72);
            break;
         case FILLER_OIL:
            dial$default(
               this,
               g,
               this.words("OIL PRESS", "МАСЛО"),
               this.words("PSI", "КГ/СМ2"),
               0.0,
               100.0,
               5.0,
               20.0,
               62.0,
               40.0,
               80.0,
               null,
               null,
               null,
               null,
               0,
               31744,
               null
            );
            break;
         case FILLER_RPM:
            dial$default(this, g, this.words("TACH", "ОБОРОТЫ"), "x100", 0.0, 35.0, 1.0, 5.0, 23.5, null, null, 31.0, null, null, null, 0, 31488, null);
            break;
         case FILLER_CLOCK:
            this.clock(g, null);
            break;
         case FILLER_TEMP:
            dial$default(this, g, this.words("OIL TEMP", "Т МАСЛА"), "°C", 0.0, 150.0, 5.0, 25.0, 74.0, 60.0, 95.0, 120.0, null, null, null, 0, 30720, null);
            break;
         case FILLER_VOLTS:
            dial$default(
               this, g, this.words("VOLTS", "ВОЛЬТ"), this.words("DC", "В"), 0.0, 30.0, 1.0, 5.0, 27.5, 24.0, 29.0, null, null, null, null, 0, 31744, null
            );
            break;
         case FILLER_HYDRAULIC:
            dial$default(this, g, this.words("HYD PRESS", "ГИДРО"), "x100", 0.0, 40.0, 1.0, 10.0, 30.0, 25.0, 34.0, null, null, null, null, 0, 31744, null);
            break;
         case FILLER_OXYGEN:
            dial$default(this, g, this.words("OXYGEN", "КИСЛОРОД"), "x100", 0.0, 20.0, 1.0, 5.0, 16.0, null, null, 0.0, 3.0, null, null, 0, 29440, null);
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }

      this.glass(g);
   }

   // $VF: synthetic method
   public static void paint$default(
      GaugePainter var0,
      GuiGraphics var1,
      GaugePainter.Kind var2,
      FlightDisplayState var3,
      RwrDisplayState var4,
      GaugePainter.Style var5,
      int var6,
      Object var7
   ) {
      if ((var6 & 8) != 0) {
         var4 = RwrDisplayState.STILL;
      }

      if ((var6 & 16) != 0) {
         var5 = GaugePainter.Style.AMERICAN;
      }

      var0.paint(var1, var2, var3, var4, var5);
   }

   private final double sweep(double v, double lo, double hi) {
      return -135.0 + (RangesKt.coerceIn(v, lo, hi) - lo) / (hi - lo) * 270.0;
   }

   private final void dial(
      GuiGraphics g,
      String title,
      String unit,
      double lo,
      double hi,
      double minor,
      double major,
      double value,
      Double greenFrom,
      Double greenTo,
      Double redFrom,
      Double redTo,
      Double amberFrom,
      Double amberTo,
      int digits
   ) {
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$dial_u24lambda_u241 = s$iv;
      int $i$a$_shapes_GaugePainter$dial$1 = 0;
      if (greenFrom != null) {
         dial$lambda$1$arc(hi, lo, s$iv, greenFrom, greenTo != null ? greenTo : hi, -12601008);
      }

      if (amberFrom != null) {
         dial$lambda$1$arc(hi, lo, s$iv, amberFrom, amberTo != null ? amberTo : hi, -867792);
      }

      if (redFrom != null) {
         dial$lambda$1$arc(hi, lo, s$iv, redFrom, redTo != null ? redTo : hi, -2083798);
      }

      double v = lo;

      while (v <= hi + 1.0E-6) {
         boolean isMajor = Math.abs(v / major - MathKt.roundToInt(v / major)) < 1.0E-6;
         $this$dial_u24lambda_u241.tick(
            128.0F, 128.0F, INSTANCE.sweep(v, lo, hi), 120.0F - (isMajor ? 26 : 14), 118.0F, isMajor ? 5.0F : 2.5F, INSTANCE.getMARK()
         );
         v += minor;
      }

      s$iv.draw();

      for (double vx = lo; vx <= hi + 1.0E-6; vx += major) {
         double a = Math.toRadians(this.sweep(vx, lo, hi));
         String var10000;
         if (digits > 0) {
            Locale var27 = Locale.ROOT;
            String var33 = "%." + digits + "f";
            Object[] var29 = new Object[]{vx};
            var10000 = String.format(var27, var33, Arrays.copyOf(var29, var29.length));
            Intrinsics.checkNotNullExpressionValue(var10000, "format(...)");
         } else {
            var10000 = vx == Math.floor(vx) ? String.valueOf((int)vx) : String.valueOf(vx);
         }

         String label = var10000;
         DisplayDraw.INSTANCE
            .text(g, label, 128.0F + (float)Math.sin(a) * 76.0F, 128.0F - (float)Math.cos(a) * 76.0F, 1.9F, this.getLABEL(), DisplayDraw.Align.CENTER);
      }

      DisplayDraw.INSTANCE.text(g, title, 128.0F, 170.0F, 1.5F, this.getLABEL(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text(g, unit, 128.0F, 90.0F, 1.4F, this.getLABEL(), DisplayDraw.Align.CENTER);
      needle$default(this, g, this.sweep(value, lo, hi), 102.0F, 7.0F, 0, 0.0F, 48, null);
   }

   // $VF: synthetic method
   static void dial$default(
      GaugePainter var0,
      GuiGraphics var1,
      String var2,
      String var3,
      double var4,
      double var6,
      double var8,
      double var10,
      double var12,
      Double var14,
      Double var15,
      Double var16,
      Double var17,
      Double var18,
      Double var19,
      int var20,
      int var21,
      Object var22
   ) {
      if ((var21 & 256) != 0) {
         var14 = null;
      }

      if ((var21 & 512) != 0) {
         var15 = null;
      }

      if ((var21 & 1024) != 0) {
         var16 = null;
      }

      if ((var21 & 2048) != 0) {
         var17 = null;
      }

      if ((var21 & 4096) != 0) {
         var18 = null;
      }

      if ((var21 & 8192) != 0) {
         var19 = null;
      }

      if ((var21 & 16384) != 0) {
         var20 = 0;
      }

      var0.dial(var1, var2, var3, var4, var6, var8, var10, var12, var14, var15, var16, var17, var18, var19, var20);
   }

   private final void needle(GuiGraphics g, double deg, float length, float width, int color, float tail) {
      double a = Math.toRadians(deg);
      float sx = (float)Math.sin(a);
      float sy = -((float)Math.cos(a));
      float px = -sy;
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      int $i$a$_shapes_GaugePainter$needle$1 = 0;
      float w = width / 2;
      float tipX = 128.0F + sx * length;
      float tipY = 128.0F + sy * length;
      float bx = 128.0F - sx * tail;
      float by = 128.0F - sy * tail;
      float[] k = new float[]{bx + px * (w + 2), by + sx * (w + 2), tipX + sx * 2, tipY + sy * 2, bx - px * (w + 2), by - sx * (w + 2)};
      s$iv.poly(k, -16777216);
      k = new float[]{bx + px * w, by + sx * w, tipX, tipY, bx - px * w, by - sx * w};
      s$iv.poly(k, color);
      if (INSTANCE.getRu() && color == INSTANCE.getNEEDLE()) {
         float kx = 0.72F;
         float mx = bx + (tipX - bx) * kx;
         float my = by + (tipY - by) * kx;
         float[] var27 = new float[]{mx + px * w * (1 - kx), my + sx * w * (1 - kx), tipX, tipY, mx - px * w * (1 - kx), my - sx * w * (1 - kx)};
         s$iv.poly(var27, -2083798);
      }

      s$iv.disc(128.0F, 128.0F, 11.0F, 0.0F, -14013910, 24);
      s$iv.disc(128.0F, 128.0F, 6.0F, 0.0F, -7697782, 24);
      s$iv.draw();
   }

   // $VF: synthetic method
   static void needle$default(GaugePainter var0, GuiGraphics var1, double var2, float var4, float var5, int var6, float var7, int var8, Object var9) {
      if ((var8 & 16) != 0) {
         var6 = var0.getNEEDLE();
      }

      if ((var8 & 32) != 0) {
         var7 = 22.0F;
      }

      var0.needle(var1, var2, var4, var5, var6, var7);
   }

   private final void altimeter(GuiGraphics g, FlightDisplayState s) {
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$altimeter_u24lambda_u243 = s$iv;
      int $i$a$_shapes_GaugePainter$altimeter$1 = 0;

      for (int k = 0; k < 50; k++) {
         $this$altimeter_u24lambda_u243.tick(128.0F, 128.0F, k * 7.2, k % 5 == 0 ? 96.0F : 108.0F, 118.0F, k % 5 == 0 ? 5.0F : 2.5F, INSTANCE.getMARK());
      }

      s$iv.draw();

      for (int k = 0; k < 10; k++) {
         double a = Math.toRadians(k * 36.0);
         DisplayDraw.INSTANCE
            .text(
               g, String.valueOf(k), 128.0F + (float)Math.sin(a) * 76.0F, 128.0F - (float)Math.cos(a) * 76.0F, 2.4F, this.getLABEL(), DisplayDraw.Align.CENTER
            );
      }

      if (this.getRu()) {
         DisplayDraw.INSTANCE.text(g, "Н", 128.0F, 92.0F, 1.8F, this.getLABEL(), DisplayDraw.Align.CENTER);
         DisplayDraw.INSTANCE.text(g, "x100 М", 128.0F, 166.0F, 1.3F, this.getLABEL(), DisplayDraw.Align.CENTER);
         needle$default(this, g, altimeter$frac(s.getAltitude(), 10000.0), 66.0F, 13.0F, 0, 14.0F, 16, null);
         needle$default(this, g, altimeter$frac(s.getAltitude(), 1000.0), 106.0F, 7.0F, 0, 0.0F, 48, null);
      } else {
         double feet = s.getAltitude() * 3.28084;
         DisplayDraw.INSTANCE.text(g, "ALT", 128.0F, 84.0F, 1.5F, this.getLABEL(), DisplayDraw.Align.CENTER);
         DisplayDraw.INSTANCE.text(g, "100 FEET", 128.0F, 102.0F, 1.2F, this.getLABEL(), DisplayDraw.Align.CENTER);
         Locale var12 = Locale.ROOT;
         String var13 = "%5d";
         Object[] var14 = new Object[]{(int)RangesKt.coerceIn(feet, 0.0, 99999.0) / 10 * 10};
         String var10002 = String.format(var12, var13, Arrays.copyOf(var14, var14.length));
         Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
         this.drum(g, var10002);
         needle$default(this, g, altimeter$frac(feet, 1000.0), 106.0F, 7.0F, 0, 0.0F, 48, null);
      }
   }

   private final void attitude(GuiGraphics g, FlightDisplayState s) {
      float inner = 104.0F;
      double bank = Math.toRadians(s.getRollRight());
      double roll = this.getRu() ? 0.0 : bank;
      float pitchPx = (float)(RangesKt.coerceIn(s.getPitchUp(), -40.0, 40.0) * 2.4);
      float cr = (float)Math.cos(-roll);
      float sr = (float)Math.sin(-roll);
      int nx = 0;

      float[] ny;
      for (ny = new float[128]; nx < 128; nx++) {
         int k = nx / 2;
         double a = k * 2 * Math.PI / 64;
         ny[nx] = nx % 2 == 0 ? 128.0F + (float)Math.cos(a) * inner : 128.0F + (float)Math.sin(a) * inner;
      }

      float nxx = -sr;
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$attitude_u24lambda_u244 = s$iv;
      int $i$a$_shapes_GaugePainter$attitude$1 = 0;
      DisplayDraw.Shapes.disc$default(s$iv, 128.0F, 128.0F, 120.0F, inner, -14803426, 0, 32, null);
      float[] sky = attitude$clip(ny, nxx, cr, pitchPx, true);
      if (sky.length >= 6) {
         s$iv.poly(sky, INSTANCE.getSKY());
      }

      float[] ground = attitude$clip(ny, nxx, cr, pitchPx, false);
      if (ground.length >= 6) {
         s$iv.poly(ground, INSTANCE.getGROUND());
      }

      float[] hl = attitude$rot(cr, sr, -inner, pitchPx);
      float[] hr = attitude$rot(cr, sr, inner, pitchPx);
      s$iv.line(hl[0], hl[1], hr[0], hr[1], 3.0F, INSTANCE.getMARK());
      int[] sb = new int[]{-20, -10, 10, 20};
      int[] cb = sb;
      int var34 = 0;

      for (int p0 = sb.length; var34 < p0; var34++) {
         int deg = cb[var34];
         float y = pitchPx - deg * 2.4F;
         if (!(Math.abs(y) > inner - 20)) {
            float half = Math.abs(deg) == 20 ? 30.0F : 20.0F;
            float[] a = attitude$rot(cr, sr, -half, y);
            float[] b = attitude$rot(cr, sr, half, y);
            $this$attitude_u24lambda_u244.line(a[0], a[1], b[0], b[1], 2.5F, INSTANCE.getMARK());
         }
      }

      sb = new int[]{-60, -30, -20, -10, 0, 10, 20, 30, 60};
      cb = sb;
      int var36 = 0;

      for (int var40 = sb.length; var36 < var40; var36++) {
         int a = cb[var36];
         $this$attitude_u24lambda_u244.tick(128.0F, 128.0F, a, 120.0F - (a % 30 == 0 ? 16 : 9), 119.0F, a % 30 == 0 ? 4.0F : 2.5F, INSTANCE.getMARK());
      }

      float cbx = (float)Math.cos(INSTANCE.getRu() ? bank : 0.0);
      float sbx = (float)Math.sin(INSTANCE.getRu() ? bank : 0.0);
      float[] p0x = INSTANCE.getRu() ? attitude$lambda$4$sym(cbx, sbx, 0.0F, -(inner - 2)) : attitude$rot(cr, sr, 0.0F, -(inner - 2));
      float[] p1 = INSTANCE.getRu() ? attitude$lambda$4$sym(cbx, sbx, -8.0F, -(inner - 16)) : attitude$rot(cr, sr, -8.0F, -(inner - 16));
      float[] p2 = INSTANCE.getRu() ? attitude$lambda$4$sym(cbx, sbx, 8.0F, -(inner - 16)) : attitude$rot(cr, sr, 8.0F, -(inner - 16));
      float[] var45 = new float[]{p0x[0], p0x[1], p1[0], p1[1], p2[0], p2[1]};
      $this$attitude_u24lambda_u244.poly(var45, -30180);
      if (INSTANCE.getRu()) {
         attitude$lambda$4$bar($this$attitude_u24lambda_u244, cbx, sbx, -58.0F, 0.0F, 58.0F, 0.0F, 5.0F);
         attitude$lambda$4$bar($this$attitude_u24lambda_u244, cbx, sbx, 0.0F, 0.0F, 0.0F, -16.0F, 5.0F);
         $this$attitude_u24lambda_u244.disc(128.0F, 128.0F, 7.0F, 0.0F, -2083798, 16);
      } else {
         $this$attitude_u24lambda_u244.line(62.0F, 128.0F, 102.0F, 128.0F, 7.0F, INSTANCE.getSYMBOL());
         $this$attitude_u24lambda_u244.line(154.0F, 128.0F, 194.0F, 128.0F, 7.0F, INSTANCE.getSYMBOL());
         $this$attitude_u24lambda_u244.line(102.0F, 125.0F, 102.0F, 140.0F, 5.0F, INSTANCE.getSYMBOL());
         $this$attitude_u24lambda_u244.line(154.0F, 125.0F, 154.0F, 140.0F, 5.0F, INSTANCE.getSYMBOL());
         $this$attitude_u24lambda_u244.disc(128.0F, 128.0F, 5.0F, 0.0F, INSTANCE.getSYMBOL(), 16);
      }

      s$iv.draw();
   }

   private final void heading(GuiGraphics g, FlightDisplayState s) {
      double h = s.getHeading();
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$heading_u24lambda_u245 = s$iv;
      int $i$a$_shapes_GaugePainter$heading$1 = 0;

      for (int d = 0; d < 360; d += 5) {
         boolean major = d % 10 == 0;
         $this$heading_u24lambda_u245.tick(128.0F, 128.0F, d - h, major ? 98.0F : 108.0F, 118.0F, major ? 4.5F : 2.5F, INSTANCE.getMARK());
      }

      float[] var20 = new float[]{120.0F, 4.0F, 136.0F, 4.0F, 128.0F, 20.0F};
      $this$heading_u24lambda_u245.poly(var20, -30180);
      int[] var12 = new int[]{45, 90, 135, 180, 225, 270, 315};
      int[] var21 = var12;
      int var23 = 0;

      for (int var13 = var12.length; var23 < var13; var23++) {
         int a = var21[var23];
         $this$heading_u24lambda_u245.tick(128.0F, 128.0F, a, 121.0F, 127.0F, 3.0F, -30180);
      }

      $this$heading_u24lambda_u245.line(128.0F, 94.0F, 128.0F, 158.0F, 6.0F, -30180);
      $this$heading_u24lambda_u245.line(98.0F, 124.0F, 158.0F, 124.0F, 6.0F, -30180);
      $this$heading_u24lambda_u245.line(115.0F, 154.0F, 141.0F, 154.0F, 5.0F, -30180);
      s$iv.draw();
      IntProgression var15 = RangesKt.step((IntProgression)RangesKt.until(0, 360), 30);
      $i$f$shapes = var15.getFirst();
      int var17 = var15.getLast();
      int var18 = var15.getStep();
      if (var18 > 0 && $i$f$shapes <= var17 || var18 < 0 && var17 <= $i$f$shapes) {
         while (true) {
            double a = Math.toRadians($i$f$shapes - h);

            String label = switch ($i$f$shapes) {
               case 0 -> this.words("N", "С");
               case 90 -> this.words("E", "В");
               case 180 -> this.words("S", "Ю");
               case 270 -> this.words("W", "З");
               default -> String.valueOf($i$f$shapes / 10);
            };
            DisplayDraw.INSTANCE
               .text(
                  g,
                  label,
                  128.0F + (float)Math.sin(a) * 80.0F,
                  128.0F - (float)Math.cos(a) * 80.0F,
                  $i$f$shapes % 90 == 0 ? 2.4F : 1.9F,
                  $i$f$shapes % 90 == 0 ? -867792 : this.getLABEL(),
                  DisplayDraw.Align.CENTER
               );
            if ($i$f$shapes == var17) {
               break;
            }

            $i$f$shapes += var18;
         }
      }
   }

   private final void fuel(GuiGraphics g, double fraction) {
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$fuel_u24lambda_u246 = s$iv;
      int $i$a$_shapes_GaugePainter$fuel$1 = 0;

      for (int k = 0; k < 17; k++) {
         $this$fuel_u24lambda_u246.tick(
            128.0F, 128.0F, -90.0 + k * 11.25, k % 4 == 0 ? 94.0F : 107.0F, 118.0F, k % 4 == 0 ? 5.0F : 2.5F, k < 2 ? -2083798 : INSTANCE.getMARK()
         );
      }

      s$iv.draw();
      String[] var10000;
      if (this.getRu()) {
         String[] var12 = new String[]{"0", "1", "2", "3", "4"};
         var10000 = var12;
      } else {
         String[] var13 = new String[]{"0", "3", "6", "9", "12"};
         var10000 = var13;
      }

      String[] var11 = var10000;
      $i$f$shapes = 0;

      for (int var15 = var11.length; $i$f$shapes < var15; $i$f$shapes++) {
         String label = var11[$i$f$shapes];
         double a = Math.toRadians(-90.0 + $i$f$shapes * 45.0);
         DisplayDraw.INSTANCE
            .text(g, label, 128.0F + (float)Math.sin(a) * 74.0F, 128.0F - (float)Math.cos(a) * 74.0F, 1.9F, this.getLABEL(), DisplayDraw.Align.CENTER);
      }

      DisplayDraw.INSTANCE.text(g, this.words("FUEL QTY", "ТОПЛИВО"), 128.0F, 168.0F, 1.5F, this.getLABEL(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text(g, this.words("LBS x1000", "Т"), 128.0F, 188.0F, 1.2F, this.getLABEL(), DisplayDraw.Align.CENTER);
      needle$default(this, g, -90.0 + RangesKt.coerceIn(fraction, 0.0, 1.0) * 180.0, 102.0F, 7.0F, 0, 0.0F, 48, null);
   }

   private final void clock(GuiGraphics g, Long dayTime) {
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$clock_u24lambda_u247 = s$iv;
      int $i$a$_shapes_GaugePainter$clock$1 = 0;

      for (int k = 0; k < 60; k++) {
         $this$clock_u24lambda_u247.tick(128.0F, 128.0F, k * 6.0, k % 5 == 0 ? 100.0F : 110.0F, 118.0F, k % 5 == 0 ? 5.0F : 2.0F, INSTANCE.getMARK());
      }

      s$iv.draw();

      for (int k = 1; k < 13; k++) {
         double a = Math.toRadians(k * 30.0);
         DisplayDraw.INSTANCE
            .text(
               g, String.valueOf(k), 128.0F + (float)Math.sin(a) * 80.0F, 128.0F - (float)Math.cos(a) * 80.0F, 2.0F, this.getLABEL(), DisplayDraw.Align.CENTER
            );
      }

      if (dayTime == null) {
         needle$default(this, g, 305.0, 66.0F, 10.0F, 0, 12.0F, 16, null);
         needle$default(this, g, 60.0, 104.0F, 6.0F, 0, 0.0F, 48, null);
      } else {
         double minutes = (dayTime % 24000L + 24000L) % 24000L / 1000.0 * 60.0 + 360.0;
         double seconds = dayTime % 1000L * 3.6 % 60.0;
         needle$default(this, g, minutes / 60.0 * 30.0, 66.0F, 10.0F, 0, 12.0F, 16, null);
         needle$default(this, g, minutes % 60.0 * 6.0, 104.0F, 6.0F, 0, 0.0F, 48, null);
         double a = Math.toRadians(seconds * 6.0);
         DisplayDraw this_$ivx = DisplayDraw.INSTANCE;
         int $i$f$shapesx = 0;
         DisplayDraw.Shapes s$ivx = new DisplayDraw.Shapes(g);
         int $i$a$_shapes_GaugePainter$clock$2 = 0;
         s$ivx.line(
            128.0F - (float)Math.sin(a) * 20,
            128.0F + (float)Math.cos(a) * 20,
            128.0F + (float)Math.sin(a) * 106.0F,
            128.0F - (float)Math.cos(a) * 106.0F,
            2.0F,
            -30180
         );
         s$ivx.draw();
      }
   }

   private final double raltAngle(double h) {
      double c = RangesKt.coerceIn(h, 0.0, 1000.0);
      return c <= 100.0 ? -150.0 + c / 100.0 * 150.0 : 0.0 + (c - 100.0) / 900.0 * 150.0;
   }

   private final void radarAlt(GuiGraphics g, FlightDisplayState s) {
      double[] h = new double[]{
         0.0, 10.0, 20.0, 30.0, 40.0, 50.0, 60.0, 70.0, 80.0, 90.0, 100.0, 200.0, 300.0, 400.0, 500.0, 600.0, 700.0, 800.0, 900.0, 1000.0
      };
      double[] marks = h;
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$radarAlt_u24lambda_u249 = s$iv;
      int $i$a$_shapes_GaugePainter$radarAlt$1 = 0;
      int $i$a$_let_GaugePainter$radarAlt$h$1 = 0;

      for (int var10 = h.length; $i$a$_let_GaugePainter$radarAlt$h$1 < var10; $i$a$_let_GaugePainter$radarAlt$h$1++) {
         double m = marks[$i$a$_let_GaugePainter$radarAlt$h$1];
         boolean major = m % 20.0 == 0.0 && m <= 100.0 || m % 200.0 == 0.0;
         $this$radarAlt_u24lambda_u249.tick(128.0F, 128.0F, INSTANCE.raltAngle(m), 120.0F - (major ? 26 : 13), 118.0F, major ? 5.0F : 2.5F, INSTANCE.getMARK());
      }

      double[] var37 = new double[]{5.0, 15.0, 25.0, 35.0, 45.0, 150.0, 250.0, 350.0, 450.0};
      double[] var33 = var37;
      int var38 = 0;

      for (int var14 = var37.length; var38 < var14; var38++) {
         double m = var33[var38];
         $this$radarAlt_u24lambda_u249.tick(128.0F, 128.0F, INSTANCE.raltAngle(m), 110.0F, 118.0F, 2.0F, INSTANCE.getMARK());
      }

      double a = Math.toRadians(INSTANCE.raltAngle(60.0));
      float[] var41 = new float[]{
         128.0F + (float)Math.sin(a) * 118.0F,
         128.0F - (float)Math.cos(a) * 118.0F,
         128.0F + (float)Math.sin(a - 0.06) * 96.0F,
         128.0F - (float)Math.cos(a - 0.06) * 96.0F,
         128.0F + (float)Math.sin(a + 0.06) * 96.0F,
         128.0F - (float)Math.cos(a + 0.06) * 96.0F
      };
      $this$radarAlt_u24lambda_u249.poly(var41, -867792);
      s$iv.draw();
      double[] var22 = new double[]{0.0, 20.0, 40.0, 60.0, 80.0, 100.0, 200.0, 400.0, 600.0, 800.0, 1000.0};
      h = var22;
      $i$f$shapes = 0;

      for (int var25 = var22.length; $i$f$shapes < var25; $i$f$shapes++) {
         double m = h[$i$f$shapes];
         double ax = Math.toRadians(this.raltAngle(m));
         double shown = this.getRu() ? m : m * 5;
         DisplayDraw.INSTANCE
            .text(
               g,
               shown >= 1000.0 ? StringsKt.removeSuffix(String.valueOf(shown / 1000), ".0") + "k" : String.valueOf((int)shown),
               128.0F + (float)Math.sin(ax) * 76.0F,
               128.0F - (float)Math.cos(ax) * 76.0F,
               1.8F,
               this.getLABEL(),
               DisplayDraw.Align.CENTER
            );
      }

      DisplayDraw.INSTANCE.text(g, this.words("RAD ALT", "РВ"), 128.0F, 84.0F, 1.5F, this.getLABEL(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text(g, this.words("FEET", "М"), 128.0F, 102.0F, 1.3F, this.getLABEL(), DisplayDraw.Align.CENTER);
      Double var10000 = s.getRadarAltitude();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         $i$a$_let_GaugePainter$radarAlt$h$1 = 0;
         var10000 = INSTANCE.getRu() ? it : it * 3.28084 / 5;
      } else {
         var10000 = null;
      }

      Double hx = var10000;
      if (hx != null && !(hx > 1000.0)) {
         Locale var27 = Locale.ROOT;
         String var31 = "%4d";
         Object[] var32 = new Object[]{this.getRu() ? (int)hx.doubleValue() : (int)(hx * 5)};
         String var10002 = String.format(var27, var31, Arrays.copyOf(var32, var32.length));
         Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
         this.drum(g, var10002);
         needle$default(this, g, this.raltAngle(hx), 102.0F, 7.0F, 0, 0.0F, 48, null);
      } else {
         DisplayDraw this_$ivx = DisplayDraw.INSTANCE;
         int $i$f$shapesx = 0;
         $this$radarAlt_u24lambda_u249 = new DisplayDraw.Shapes(g);
         $i$a$_let_GaugePainter$radarAlt$h$1 = 0;
         float[] var39 = new float[]{102.0F, 156.0F, 154.0F, 156.0F, 154.0F, 180.0F, 102.0F, 180.0F};
         $this$radarAlt_u24lambda_u249.poly(var39, -2083798);
         $this$radarAlt_u24lambda_u249.draw();
         DisplayDraw.INSTANCE.text(g, this.words("OFF", "ОТКЛ"), 128.0F, 169.0F, 1.8F, this.getNEEDLE(), DisplayDraw.Align.CENTER);
         needle$default(this, g, 165.0, 102.0F, 7.0F, 0, 0.0F, 48, null);
      }
   }

   public final double slipFraction$superbwarfare(@Nullable Double pathRight) {
      return RangesKt.coerceIn((pathRight != null ? pathRight : 0.0) / 10.0, -1.0, 1.0);
   }

   private final void turnSlip(GuiGraphics g, FlightDisplayState s) {
      double rate = 25.0 * RangesKt.coerceIn(s.getYawRate() / 9.0, -1.6, 1.6);
      double slip = this.slipFraction$superbwarfare(s.getPathRight());
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$turnSlip_u24lambda_u2412 = s$iv;
      int $i$a$_shapes_GaugePainter$turnSlip$1 = 0;
      int[] bx = new int[]{-25, 0, 25};
      int[] cy = bx;
      int var16 = 0;

      for (int var14 = bx.length; var16 < var14; var16++) {
         int a = cy[var16];
         $this$turnSlip_u24lambda_u2412.tick(128.0F, 128.0F, a, 90.0F, 116.0F, 6.0F, INSTANCE.getMARK());
      }

      bx = new int[]{-50, 50};
      cy = bx;
      int var18 = 0;

      for (int var25 = bx.length; var18 < var25; var18++) {
         int a = cy[var18];
         $this$turnSlip_u24lambda_u2412.tick(128.0F, 128.0F, a, 98.0F, 116.0F, 3.0F, INSTANCE.getMARK());
      }

      float cyx = 180.0F;
      float[] var19 = new float[]{62.0F, cyx - 15, 194.0F, cyx - 15, 194.0F, cyx + 15, 62.0F, cyx + 15};
      $this$turnSlip_u24lambda_u2412.poly(var19, -16119286);
      float[] var20 = new float[]{62.0F, cyx - 15, 194.0F, cyx - 15, 194.0F, cyx - 12, 62.0F, cyx - 12};
      $this$turnSlip_u24lambda_u2412.poly(var20, -12961222);
      float[] var21 = new float[]{62.0F, cyx + 12, 194.0F, cyx + 12, 194.0F, cyx + 15, 62.0F, cyx + 15};
      $this$turnSlip_u24lambda_u2412.poly(var21, -12961222);
      $this$turnSlip_u24lambda_u2412.line(115.0F, cyx - 15, 115.0F, cyx + 15, 2.5F, INSTANCE.getMARK());
      $this$turnSlip_u24lambda_u2412.line(141.0F, cyx - 15, 141.0F, cyx + 15, 2.5F, INSTANCE.getMARK());
      float bxx = 128.0F + (float)slip * 46.0F;
      $this$turnSlip_u24lambda_u2412.disc(bxx, cyx + (float)Math.abs(slip) * 3.0F, 11.0F, 0.0F, -15066598, 24);
      $this$turnSlip_u24lambda_u2412.disc(bxx, cyx + (float)Math.abs(slip) * 3.0F, 9.0F, 0.0F, -1513248, 24);
      s$iv.draw();
      DisplayDraw.INSTANCE.text(g, this.words("TURN", "ПОВОРОТ"), 128.0F, 84.0F, 1.5F, this.getLABEL(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text(g, this.words("L", "Л"), 78.0F, 118.0F, 1.6F, this.getLABEL(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text(g, this.words("R", "П"), 178.0F, 118.0F, 1.6F, this.getLABEL(), DisplayDraw.Align.CENTER);
      needle$default(this, g, rate, 94.0F, 9.0F, 0, 10.0F, 16, null);
   }

   private final void ammo(GuiGraphics g, Integer rounds) {
      DisplayDraw.Shapes s$iv;
      boolean var10000;
      label37: {
         DisplayDraw this_$iv = DisplayDraw.INSTANCE;
         int $i$f$shapes = 0;
         s$iv = new DisplayDraw.Shapes(g);
         int $i$a$_shapes_GaugePainter$ammo$1 = 0;
         float[] low = new float[]{54.0F, 94.0F, 202.0F, 94.0F, 202.0F, 162.0F, 54.0F, 162.0F};
         s$iv.poly(low, -12961222);
         low = new float[]{58.0F, 98.0F, 198.0F, 98.0F, 198.0F, 158.0F, 58.0F, 158.0F};
         s$iv.poly(low, -16448251);
         if (rounds != null) {
            int var9 = Integer.MAX_VALUE;
            if (rounds != var9 && new IntRange(1, 49).contains(rounds)) {
               var10000 = true;
               break label37;
            }
         }

         var10000 = false;
      }

      boolean low = var10000;
      s$iv.disc(128.0F, 190.0F, 12.0F, 0.0F, low ? -2083798 : -12578800, 24);
      s$iv.draw();
      String var16;
      if (rounds == null) {
         var16 = "----";
      } else {
         int var11 = Integer.MAX_VALUE;
         if (rounds == var11) {
            var16 = "∞";
         } else {
            Locale var12 = Locale.ROOT;
            String $this$ammo_u24lambda_u2413 = "%4d";
            Object[] var13 = new Object[]{RangesKt.coerceIn((int)((int)(rounds)), (int)((int)(0)), (int)((int)(9999)))};
            var16 = String.format(var12, $this$ammo_u24lambda_u2413, Arrays.copyOf(var13, var13.length));
            Intrinsics.checkNotNullExpressionValue(var16, "format(...)");
         }
      }

      String text = var16;
      DisplayDraw.INSTANCE.text(g, text, 128.0F, 130.0F, 4.2F, rounds != null && rounds == 0 ? -2083798 : this.getNEEDLE(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text(g, this.words("ROUNDS", "СНАРЯДЫ"), 128.0F, 68.0F, 1.7F, this.getLABEL(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text(g, this.words("LOW", "МАЛО"), 128.0F, 212.0F, 1.2F, this.getLABEL(), DisplayDraw.Align.CENTER);
   }

   private final double asiAngle(double v) {
      double top = this.getRu() ? 1600.0 : 850.0;
      double knee = this.getRu() ? 400.0 : 250.0;
      double c = RangesKt.coerceIn(v, 0.0, top);
      return c <= knee ? -150.0 + c / knee * 130.0 : -20.0 + (c - knee) / (top - knee) * 170.0;
   }

   private final void airspeed(GuiGraphics g, FlightDisplayState s) {
      double top = this.getRu() ? 1600.0 : 850.0;
      double minor = this.getRu() ? 20.0 : 10.0;
      double major = this.getRu() ? 200.0 : 100.0;
      double value = this.getRu() ? s.getSpeedKmh() : s.getSpeedKmh() / 1.852;
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$airspeed_u24lambda_u2414 = s$iv;
      int $i$a$_shapes_GaugePainter$airspeed$1 = 0;

      for (double v = 0.0; v <= top + 1.0E-6; v += minor) {
         boolean isMajor = v % major == 0.0;
         if (v <= (INSTANCE.getRu() ? 400.0 : 250.0) || v % (minor * 5) == 0.0) {
            $this$airspeed_u24lambda_u2414.tick(
               128.0F, 128.0F, INSTANCE.asiAngle(v), 120.0F - (isMajor ? 26 : 13), 118.0F, isMajor ? 5.0F : 2.5F, INSTANCE.getMARK()
            );
         }
      }

      s$iv.draw();

      for (double vx = 0.0; vx <= top + 1.0E-6; vx += major) {
         double a = Math.toRadians(this.asiAngle(vx));
         DisplayDraw.INSTANCE
            .text(
               g,
               String.valueOf((int)(vx / 100)),
               128.0F + (float)Math.sin(a) * 76.0F,
               128.0F - (float)Math.cos(a) * 76.0F,
               2.1F,
               this.getLABEL(),
               DisplayDraw.Align.CENTER
            );
      }

      DisplayDraw.INSTANCE.text(g, this.words("AIRSPEED", "УС"), 128.0F, 84.0F, 1.5F, this.getLABEL(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text(g, this.words("KNOTS x100", "КМ/Ч x100"), 128.0F, 102.0F, 1.2F, this.getLABEL(), DisplayDraw.Align.CENTER);
      if (!this.getRu()) {
         Locale var28 = Locale.ROOT;
         String var29 = "%3d";
         Object[] var31 = new Object[]{(int)RangesKt.coerceIn(value, 0.0, 999.0)};
         String var10002 = String.format(var28, var29, Arrays.copyOf(var31, var31.length));
         Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
         this.drum(g, var10002);
         double a = this.asiAngle(750.0);
         DisplayDraw this_$ivx = DisplayDraw.INSTANCE;
         int $i$f$shapesx = 0;
         DisplayDraw.Shapes s$ivx = new DisplayDraw.Shapes(g);
         DisplayDraw.Shapes $this$airspeed_u24lambda_u2415 = s$ivx;
         int $i$a$_shapes_GaugePainter$airspeed$2 = 0;

         for (int k = 0; k < 6; k++) {
            double t0 = Math.toRadians(a);
            float r0 = 30.0F + k * 14.0F;
            float r1 = r0 + 14.0F;
            $this$airspeed_u24lambda_u2415.line(
               128.0F + (float)Math.sin(t0) * r0,
               128.0F - (float)Math.cos(t0) * r0,
               128.0F + (float)Math.sin(t0) * r1,
               128.0F - (float)Math.cos(t0) * r1,
               5.0F,
               k % 2 == 0 ? -2083798 : INSTANCE.getMARK()
            );
         }

         s$ivx.draw();
      }

      needle$default(this, g, this.asiAngle(value), 102.0F, 7.0F, 0, 0.0F, 48, null);
   }

   private final void drum(GuiGraphics g, String text) {
      float w = 62.0F;
      float h = 26.0F;
      float y = 168.0F;
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      int $i$a$_shapes_GaugePainter$drum$1 = 0;
      float[] var11 = new float[]{
         128.0F - w / 2 - 3, y - h / 2 - 3, 128.0F + w / 2 + 3, y - h / 2 - 3, 128.0F + w / 2 + 3, y + h / 2 + 3, 128.0F - w / 2 - 3, y + h / 2 + 3
      };
      s$iv.poly(var11, -12961222);
      var11 = new float[]{128.0F - w / 2, y - h / 2, 128.0F + w / 2, y - h / 2, 128.0F + w / 2, y + h / 2, 128.0F - w / 2, y + h / 2};
      s$iv.poly(var11, -16448251);
      s$iv.draw();
      DisplayDraw.INSTANCE.text(g, text, 128.0F, y + 1.0F, 2.2F, this.getNEEDLE(), DisplayDraw.Align.CENTER);
   }

   private final double vviAngle(double v) {
      double top = this.getRu() ? 100.0 : 6.0;
      double c = RangesKt.coerceIn(v, -top, top);
      return -90.0 + Math.signum(c) * 180.0 * Math.sqrt(Math.abs(c) / top);
   }

   private final void vvi(GuiGraphics g, FlightDisplayState s) {
      double[] var10000;
      if (this.getRu()) {
         double[] small = new double[]{0.0, 5.0, 10.0, 20.0, 30.0, 50.0, 70.0, 100.0};
         var10000 = small;
      } else {
         double[] var22 = new double[]{0.0, 0.5, 1.0, 2.0, 3.0, 4.0, 6.0};
         var10000 = var22;
      }

      double[] marks = var10000;
      if (this.getRu()) {
         double[] shown = new double[]{1.0, 2.0, 3.0, 4.0, 6.0, 7.0, 8.0, 9.0, 15.0, 25.0, 40.0, 60.0, 80.0, 90.0};
         var10000 = shown;
      } else {
         double[] var24 = new double[]{0.1, 0.2, 0.3, 0.4, 0.6, 0.7, 0.8, 0.9, 1.5, 2.5, 3.5, 5.0};
         var10000 = var24;
      }

      double[] small = var10000;
      if (this.getRu()) {
         double[] top = new double[]{0.0, 5.0, 10.0, 20.0, 50.0, 100.0};
         var10000 = top;
      } else {
         double[] var26 = new double[]{0.0, 0.5, 1.0, 2.0, 4.0, 6.0};
         var10000 = var26;
      }

      double[] shown = var10000;
      double top = this.getRu() ? 100.0 : 6.0;
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$vvi_u24lambda_u2417 = s$iv;
      int $i$a$_shapes_GaugePainter$vvi$1 = 0;
      int var13 = 0;

      for (int var14 = marks.length; var13 < var14; var13++) {
         double m = marks[var13];
         double[] a = new double[]{1.0, -1.0};
         double[] var18 = a;
         int var39 = 0;

         for (int var19 = a.length; var39 < var19; var39++) {
            double sign = var18[var39];
            if (m != 0.0 || !(sign < 0.0)) {
               $this$vvi_u24lambda_u2417.tick(128.0F, 128.0F, INSTANCE.vviAngle(m * sign), 94.0F, 118.0F, 5.0F, INSTANCE.getMARK());
            }
         }
      }

      var13 = 0;

      for (int var35 = small.length; var13 < var35; var13++) {
         double m = small[var13];
         double[] var40 = new double[]{1.0, -1.0};
         double[] var43 = var40;
         int var41 = 0;

         for (int var44 = var40.length; var41 < var44; var41++) {
            double sign = var43[var41];
            $this$vvi_u24lambda_u2417.tick(128.0F, 128.0F, INSTANCE.vviAngle(m * sign), 107.0F, 118.0F, 2.5F, INSTANCE.getMARK());
         }
      }

      s$iv.draw();
      int var28 = 0;

      for (int var29 = shown.length; var28 < var29; var28++) {
         double m = shown[var28];
         double[] var33 = new double[]{1.0, -1.0};
         double[] var31 = var33;
         var13 = 0;

         for (int var36 = var33.length; var13 < var36; var13++) {
            double sign = var31[var13];
            if (m != 0.0 && m != top || !(sign < 0.0)) {
               double a = Math.toRadians(this.vviAngle(m * sign));
               DisplayDraw.INSTANCE
                  .text(
                     g,
                     m == Math.floor(m) ? String.valueOf((int)m) : ".5",
                     128.0F + (float)Math.sin(a) * 76.0F,
                     128.0F - (float)Math.cos(a) * 76.0F,
                     1.9F,
                     this.getLABEL(),
                     DisplayDraw.Align.CENTER
                  );
            }
         }
      }

      DisplayDraw.INSTANCE.text(g, this.words("UP", "ВВЕРХ"), 98.0F, 102.0F, 1.3F, this.getLABEL(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text(g, this.words("DN", "ВНИЗ"), 98.0F, 154.0F, 1.3F, this.getLABEL(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text(g, this.words("VERT", "ВАР"), 156.0F, 104.0F, 1.5F, this.getLABEL(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text(g, this.words("1000 FPM", "М/С"), 156.0F, 152.0F, 1.1F, this.getLABEL(), DisplayDraw.Align.CENTER);
      needle$default(this, g, this.vviAngle(this.getRu() ? s.getVerticalSpeed() : s.getVerticalSpeed() * 196.85 / 1000.0), 102.0F, 7.0F, 0, 0.0F, 48, null);
   }

   public final void resetPeaks() {
      peakHigh = 1.0;
      peakLow = 1.0;
   }

   private final void gMeter(GuiGraphics g, FlightDisplayState s) {
      Double var10000 = s.getLiftG();
      double load = var10000 != null ? var10000 : 1.0;
      if (s.getLiftG() != null) {
         peakHigh = Math.max(peakHigh, load);
         peakLow = Math.min(peakLow, load);
      }

      dial$default(
         this, g, this.words("ACCEL", "ПЕРЕГРУЗКА"), this.words("G UNITS", "n"), -3.0, 9.0, 0.5, 1.0, load, null, null, 7.5, 9.0, null, null, 0, 29440, null
      );
      double hi = Math.toRadians(this.sweep(peakHigh, -3.0, 9.0));
      double lo = Math.toRadians(this.sweep(peakLow, -3.0, 9.0));
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      int $i$a$_shapes_GaugePainter$gMeter$1 = 0;
      s$iv.line(128.0F, 128.0F, 128.0F + (float)Math.sin(hi) * 90.0F, 128.0F - (float)Math.cos(hi) * 90.0F, 3.0F, -30180);
      s$iv.line(128.0F, 128.0F, 128.0F + (float)Math.sin(lo) * 90.0F, 128.0F - (float)Math.cos(lo) * 90.0F, 3.0F, -30180);
      s$iv.draw();
      needle$default(this, g, this.sweep(load, -3.0, 9.0), 102.0F, 7.0F, 0, 0.0F, 48, null);
   }

   private final void rwr(GuiGraphics g, RwrDisplayState r) {
      if (this.getRu()) {
         AvionicsPagesPainter.INSTANCE.paintSpo15Gauge(g, r, 128.0F, 128.0F, 120.0F);
      } else {
         float outer = 110.0F;
         boolean blink = System.currentTimeMillis() / 250L % 2L == 0L;
         int green = -12128150;
         int dimGreen = -14783954;
         DisplayDraw this_$iv = DisplayDraw.INSTANCE;
         int $i$f$shapes = 0;
         DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
         DisplayDraw.Shapes $this$rwr_u24lambda_u2419 = s$iv;
         int $i$a$_shapes_GaugePainter$rwr$1 = 0;
         DisplayDraw.Shapes.disc$default(s$iv, 128.0F, 128.0F, 120.0F, 0.0F, -16381433, 0, 32, null);
         DisplayDraw.Shapes.disc$default(s$iv, 128.0F, 128.0F, outer, outer - 2.5F, dimGreen, 0, 32, null);
         DisplayDraw.Shapes.disc$default(s$iv, 128.0F, 128.0F, outer * 0.62F, outer * 0.62F - 2.0F, dimGreen, 0, 32, null);
         DisplayDraw.Shapes.disc$default(s$iv, 128.0F, 128.0F, outer * 0.28F, outer * 0.28F - 2.0F, dimGreen, 0, 32, null);
         IntProgression x = RangesKt.step((IntProgression)RangesKt.until(0, 360), 30);
         int a = x.getFirst();
         int color = x.getLast();
         int label = x.getStep();
         if (label > 0 && a <= color || label < 0 && color <= a) {
            while (true) {
               $this$rwr_u24lambda_u2419.tick(128.0F, 128.0F, a, outer - (a % 90 == 0 ? 14 : 8), outer, 3.0F, dimGreen);
               if (a == color) {
                  break;
               }

               a += label;
            }
         }

         $this$rwr_u24lambda_u2419.line(128.0F, 114.0F, 128.0F, 140.0F, 3.0F, green);
         $this$rwr_u24lambda_u2419.line(116.0F, 127.0F, 140.0F, 127.0F, 3.0F, green);
         $this$rwr_u24lambda_u2419.line(122.0F, 139.0F, 134.0F, 139.0F, 3.0F, green);
         s$iv.draw();

         for (RwrDisplayState.Threat t : r.getThreats()) {
            double ax = Math.toRadians(t.getBearing());
            float rad = RangesKt.coerceIn((float)(outer * (0.92 - 0.62 * t.getProximity())), outer * 0.3F, outer * 0.92F);
            float xx = 128.0F + (float)Math.sin(ax) * rad;
            float y = 128.0F - (float)Math.cos(ax) * rad;
            color = t.getType() == RwrDisplayState.Type.MISSILE ? -2083798 : (t.getTracking() ? -867792 : green);
            if (t.getType() != RwrDisplayState.Type.MISSILE || blink) {
               DisplayDraw this_$ivx = DisplayDraw.INSTANCE;
               int $i$f$shapesx = 0;
               DisplayDraw.Shapes s$ivx = new DisplayDraw.Shapes(g);
               int $i$a$_shapes_GaugePainter$rwr$2 = 0;
               switch (t.getType()) {
                  case AIR:
                     s$ivx.line(xx - 14, y - 6, xx, y - 18, 3.0F, color);
                     s$ivx.line(xx, y - 18, xx + 14, y - 6, 3.0F, color);
                     break;
                  case MISSILE:
                     float d = 15.0F;
                     s$ivx.line(xx, y - d, xx + d, y, 3.0F, color);
                     s$ivx.line(xx + d, y, xx, y + d, 3.0F, color);
                     s$ivx.line(xx, y + d, xx - d, y, 3.0F, color);
                     s$ivx.line(xx - d, y, xx, y - d, 3.0F, color);
                  case GROUND:
                     break;
                  default:
                     throw new NoWhenBranchMatchedException();
               }

               if (t.getTracking() && t.getType() != RwrDisplayState.Type.MISSILE) {
                  s$ivx.disc(xx, y, 19.0F, 16.0F, color, 32);
               }

               s$ivx.draw();

               String labelx = switch (t.getType()) {
                  case AIR -> "F";
                  case MISSILE -> "M";
                  case GROUND -> "S";
                  default -> throw new NoWhenBranchMatchedException();
               };
               DisplayDraw.INSTANCE.text(g, labelx, xx, y + 1.0F, 2.0F, color, DisplayDraw.Align.CENTER);
            }
         }

         if (r.getLocked()) {
            DisplayDraw.INSTANCE.text(g, "LOCK", 128.0F, 128.0F - outer * 0.45F, 1.7F, -867792, DisplayDraw.Align.CENTER);
         }

         if (r.getLaunch() && blink) {
            DisplayDraw.INSTANCE.text(g, "LAUNCH", 128.0F, 128.0F + outer * 0.45F, 1.9F, -2083798, DisplayDraw.Align.CENTER);
         }

         if (!r.getLive()) {
            DisplayDraw.INSTANCE.text(g, this.words("RWR", "СПО"), 128.0F, 128.0F + outer * 0.45F, 1.5F, dimGreen, DisplayDraw.Align.CENTER);
         }
      }
   }

   private final void rotorRpm(GuiGraphics g, FlightDisplayState s) {
      Double var10000 = s.getRotorRpm();
      double n2 = (var10000 != null ? var10000 : 0.0) * 100.0;
      double nr = RangesKt.coerceAtLeast(n2 - 1.0, 0.0);
      dial$default(
         this, g, this.words("ROTOR", "НЕСУЩИЙ"), this.words("% RPM", "% ОБ"), 0.0, 110.0, 5.0, 10.0, n2, 95.0, 105.0, 105.0, null, null, null, 0, 30720, null
      );
      this.needle(g, this.sweep(nr, 0.0, 110.0), 90.0F, 6.0F, -30180, 14.0F);
      DisplayDraw.INSTANCE.text(g, "N2", 88.0F, 194.0F, 1.3F, this.getNEEDLE(), DisplayDraw.Align.CENTER);
      DisplayDraw.INSTANCE.text(g, "NR", 168.0F, 194.0F, 1.3F, -30180, DisplayDraw.Align.CENTER);
   }

   private final void glass(GuiGraphics g) {
      DisplayDraw this_$iv = DisplayDraw.INSTANCE;
      int $i$f$shapes = 0;
      DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
      DisplayDraw.Shapes $this$glass_u24lambda_u2421 = s$iv;
      int $i$a$_shapes_GaugePainter$glass$1 = 0;
      int steps = 24;

      for (int k = 0; k < steps; k++) {
         double a0 = Math.toRadians(-70.0 + k * 50.0 / steps);
         double a1 = Math.toRadians(-70.0 + (k + 1) * 50.0 / steps);
         float r0 = 110.0F;
         float r1 = 94.0F;
         float[] var15 = new float[]{
            128.0F + (float)Math.sin(a0) * r0,
            128.0F - (float)Math.cos(a0) * r0,
            128.0F + (float)Math.sin(a1) * r0,
            128.0F - (float)Math.cos(a1) * r0,
            128.0F + (float)Math.sin(a1) * r1,
            128.0F - (float)Math.cos(a1) * r1,
            128.0F + (float)Math.sin(a0) * r1,
            128.0F - (float)Math.cos(a0) * r1
         };
         $this$glass_u24lambda_u2421.poly(var15, 419430399);
      }

      s$iv.draw();
   }

   private static final void dial$lambda$1$arc(double $hi, double $lo, DisplayDraw.Shapes $this_shapes, double a, double b, int color) {
      double v = a;
      double step = ($hi - $lo) / 90;

      while (v < b) {
         double n = Math.min(v + step, b);
         double t0 = Math.toRadians(INSTANCE.sweep(v, $lo, $hi));
         double t1 = Math.toRadians(INSTANCE.sweep(n, $lo, $hi));
         float r0 = 108.0F;
         float r1 = 118.0F;
         float[] var22 = new float[]{
            128.0F + (float)Math.sin(t0) * r0,
            128.0F - (float)Math.cos(t0) * r0,
            128.0F + (float)Math.sin(t0) * r1,
            128.0F - (float)Math.cos(t0) * r1,
            128.0F + (float)Math.sin(t1) * r1,
            128.0F - (float)Math.cos(t1) * r1,
            128.0F + (float)Math.sin(t1) * r0,
            128.0F - (float)Math.cos(t1) * r0
         };
         $this_shapes.poly(var22, color);
         v = n;
      }
   }

   private static final double altimeter$frac(double alt, double period) {
      return (alt % period + period) % period / period * 360.0;
   }

   private static final float[] attitude$rot(float cr, float sr, float x, float y) {
      return new float[]{128.0F + x * cr - y * sr, 128.0F + x * sr + y * cr};
   }

   private static final float attitude$side(float nx, float ny, float pitchPx, float x, float y) {
      return -((x - 128.0F) * nx + (y - 128.0F) * ny - pitchPx);
   }

   private static final float[] attitude$clip(float[] circle, float nx, float ny, float pitchPx, boolean keepSky) {
      ArrayList out = new ArrayList();
      int n = circle.length / 2;

      for (int k = 0; k < n; k++) {
         float ax = circle[2 * k];
         float ay = circle[2 * k + 1];
         float bx = circle[(2 * k + 2) % circle.length];
         float by = circle[(2 * k + 3) % circle.length];
         float da = attitude$side(nx, ny, pitchPx, ax, ay) * (keepSky ? 1 : -1);
         float db = attitude$side(nx, ny, pitchPx, bx, by) * (keepSky ? 1 : -1);
         if (da >= 0.0F) {
            out.add(ax);
            out.add(ay);
         }

         if (da >= 0.0F != db >= 0.0F) {
            float t = da / (da - db);
            out.add(ax + (bx - ax) * t);
            out.add(ay + (by - ay) * t);
         }
      }

      return CollectionsKt.toFloatArray(out);
   }

   private static final float[] attitude$lambda$4$sym(float cb, float sb, float x, float y) {
      return new float[]{128.0F + x * cb - y * sb, 128.0F + x * sb + y * cb};
   }

   private static final void attitude$lambda$4$bar(DisplayDraw.Shapes $this_shapes, float cb, float sb, float ax, float ay, float bx, float by, float w) {
      float[] p = attitude$lambda$4$sym(cb, sb, ax, ay);
      float[] q = attitude$lambda$4$sym(cb, sb, bx, by);
      $this_shapes.line(p[0], p[1], q[0], q[1], w, INSTANCE.getSYMBOL());
   }

         public static enum Kind {
      ALTIMETER(true),
      ATTITUDE(true),
      HEADING(true),
      THROTTLE(true),
      AIRSPEED(true),
      MACH(true),
      AOA(true),
      VVI(true),
      G_METER(true),
      RWR(true),
      ROTOR_RPM(true),
      TORQUE(true),
      FUEL_QTY(true),
      RADAR_ALT(true),
      CLOCK(true),
      TURN_SLIP(true),
      ENGINE_RPM(true),
      EGT(true),
      AMMO(true),
      FILLER_FUEL(false),
      FILLER_OIL(false),
      FILLER_RPM(false),
      FILLER_CLOCK(false),
      FILLER_TEMP(false),
      FILLER_VOLTS(false),
      FILLER_HYDRAULIC(false),
      FILLER_OXYGEN(false);

      @NotNull
      public static final GaugePainter.Kind.Companion Companion = new GaugePainter.Kind.Companion(null);
      private final boolean live;
      @NotNull
      private static final Map<String, GaugePainter.Kind> byName;
      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      private Kind(boolean live) {
         this.live = live;
      }

      public final boolean getLive() {
         return this.live;
      }

      @NotNull
      public static EnumEntries<GaugePainter.Kind> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final GaugePainter.Kind[] $values() {
         return new GaugePainter.Kind[]{
            ALTIMETER,
            ATTITUDE,
            HEADING,
            THROTTLE,
            AIRSPEED,
            MACH,
            AOA,
            VVI,
            G_METER,
            RWR,
            ROTOR_RPM,
            TORQUE,
            FUEL_QTY,
            RADAR_ALT,
            CLOCK,
            TURN_SLIP,
            ENGINE_RPM,
            EGT,
            AMMO,
            FILLER_FUEL,
            FILLER_OIL,
            FILLER_RPM,
            FILLER_CLOCK,
            FILLER_TEMP,
            FILLER_VOLTS,
            FILLER_HYDRAULIC,
            FILLER_OXYGEN
         };
      }

      static {
         Object[] $this$associateBy$iv = values();
         int $i$f$associateBy = 0;
         int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity($this$associateBy$iv.length), 16);
         Object $this$associateByTo$iv$iv = $this$associateBy$iv;
         Map destination$iv$iv = new LinkedHashMap(capacity$iv);
         int $i$f$associateByTo = 0;
         int var6 = 0;

         for (int var7 = $this$associateBy$iv.length; var6 < var7; var6++) {
            Object element$iv$iv = ((Object[])$this$associateByTo$iv$iv)[var6];
            int $i$a$_associateBy_GaugePainter$Kind$Companion$byName$1 = 0;
            destination$iv$iv.put(((GaugePainter.Kind)element$iv$iv).name(), element$iv$iv);
         }

         byName = destination$iv$iv;
      }

                  public static final class Companion {
         private Companion() {
         }

         @Nullable
         public final GaugePainter.Kind of(@Nullable String name) {
            if (name != null) {
               String var10000 = name.toUpperCase(Locale.ROOT);
               Intrinsics.checkNotNullExpressionValue(var10000, "toUpperCase(...)");
               if (var10000 != null) {
                  String var2 = var10000;
                  Map var3 = GaugePainter.Kind.byName;
                  int $i$a$_let_GaugePainter$Kind$Companion$of$1 = 0;
                  return (GaugePainter.Kind)var3.get(var2);
               }
            }

            return null;
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

      public static enum Style {
      AMERICAN,
      SOVIET;

      @NotNull
      public static final GaugePainter.Style.Companion Companion = new GaugePainter.Style.Companion(null);
      @NotNull
      private static final Regex SOVIET_LINE = new Regex("(mig|su|yak|il|tu|an|mi|ka|j|h|q|fc)_?\\d.*");
      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<GaugePainter.Style> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final GaugePainter.Style[] $values() {
         return new GaugePainter.Style[]{AMERICAN, SOVIET};
      }

            public static final class Companion {
         private Companion() {
         }

         @NotNull
         public final GaugePainter.Style of(@NotNull String id) {
            Intrinsics.checkNotNullParameter(id, "id");
            String name = StringsKt.removePrefix(StringsKt.substringAfter$default(id, ':', null, 2, null), "heli_");
            if (Intrinsics.areEqual(name, "j_26")) {
               return GaugePainter.Style.AMERICAN;
            } else {
               return !Intrinsics.areEqual(name, "m_50a") && !GaugePainter.Style.SOVIET_LINE.matches(name)
                  ? GaugePainter.Style.AMERICAN
                  : GaugePainter.Style.SOVIET;
            }
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$1;

      static {
         int[] var0 = new int[GaugePainter.Kind.values().length];

         try {
            var0[GaugePainter.Kind.ALTIMETER.ordinal()] = 1;
         } catch (NoSuchFieldError var31) {
         }

         try {
            var0[GaugePainter.Kind.ATTITUDE.ordinal()] = 2;
         } catch (NoSuchFieldError var30) {
         }

         try {
            var0[GaugePainter.Kind.HEADING.ordinal()] = 3;
         } catch (NoSuchFieldError var29) {
         }

         try {
            var0[GaugePainter.Kind.THROTTLE.ordinal()] = 4;
         } catch (NoSuchFieldError var28) {
         }

         try {
            var0[GaugePainter.Kind.AIRSPEED.ordinal()] = 5;
         } catch (NoSuchFieldError var27) {
         }

         try {
            var0[GaugePainter.Kind.MACH.ordinal()] = 6;
         } catch (NoSuchFieldError var26) {
         }

         try {
            var0[GaugePainter.Kind.AOA.ordinal()] = 7;
         } catch (NoSuchFieldError var25) {
         }

         try {
            var0[GaugePainter.Kind.VVI.ordinal()] = 8;
         } catch (NoSuchFieldError var24) {
         }

         try {
            var0[GaugePainter.Kind.G_METER.ordinal()] = 9;
         } catch (NoSuchFieldError var23) {
         }

         try {
            var0[GaugePainter.Kind.RWR.ordinal()] = 10;
         } catch (NoSuchFieldError var22) {
         }

         try {
            var0[GaugePainter.Kind.ROTOR_RPM.ordinal()] = 11;
         } catch (NoSuchFieldError var21) {
         }

         try {
            var0[GaugePainter.Kind.TORQUE.ordinal()] = 12;
         } catch (NoSuchFieldError var20) {
         }

         try {
            var0[GaugePainter.Kind.FUEL_QTY.ordinal()] = 13;
         } catch (NoSuchFieldError var19) {
         }

         try {
            var0[GaugePainter.Kind.RADAR_ALT.ordinal()] = 14;
         } catch (NoSuchFieldError var18) {
         }

         try {
            var0[GaugePainter.Kind.CLOCK.ordinal()] = 15;
         } catch (NoSuchFieldError var17) {
         }

         try {
            var0[GaugePainter.Kind.TURN_SLIP.ordinal()] = 16;
         } catch (NoSuchFieldError var16) {
         }

         try {
            var0[GaugePainter.Kind.ENGINE_RPM.ordinal()] = 17;
         } catch (NoSuchFieldError var15) {
         }

         try {
            var0[GaugePainter.Kind.EGT.ordinal()] = 18;
         } catch (NoSuchFieldError var14) {
         }

         try {
            var0[GaugePainter.Kind.AMMO.ordinal()] = 19;
         } catch (NoSuchFieldError var13) {
         }

         try {
            var0[GaugePainter.Kind.FILLER_FUEL.ordinal()] = 20;
         } catch (NoSuchFieldError var12) {
         }

         try {
            var0[GaugePainter.Kind.FILLER_OIL.ordinal()] = 21;
         } catch (NoSuchFieldError var11) {
         }

         try {
            var0[GaugePainter.Kind.FILLER_RPM.ordinal()] = 22;
         } catch (NoSuchFieldError var10) {
         }

         try {
            var0[GaugePainter.Kind.FILLER_CLOCK.ordinal()] = 23;
         } catch (NoSuchFieldError var9) {
         }

         try {
            var0[GaugePainter.Kind.FILLER_TEMP.ordinal()] = 24;
         } catch (NoSuchFieldError var8) {
         }

         try {
            var0[GaugePainter.Kind.FILLER_VOLTS.ordinal()] = 25;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[GaugePainter.Kind.FILLER_HYDRAULIC.ordinal()] = 26;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[GaugePainter.Kind.FILLER_OXYGEN.ordinal()] = 27;
         } catch (NoSuchFieldError var5) {
         }

         $EnumSwitchMapping$0 = var0;
         var0 = new int[RwrDisplayState.Type.values().length];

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

         $EnumSwitchMapping$1 = var0;
      }
   }
}
