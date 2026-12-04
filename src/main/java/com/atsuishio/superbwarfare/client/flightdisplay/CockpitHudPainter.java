package com.atsuishio.superbwarfare.client.flightdisplay;

import java.util.Arrays;
import java.util.Locale;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class CockpitHudPainter {
   @NotNull
   public static final CockpitHudPainter INSTANCE = new CockpitHudPainter();
   private static final double ALTITUDE_SCALE = 10.0;

   private CockpitHudPainter() {
   }

   public final void paint(
      @NotNull GuiGraphics g,
      @NotNull FlightDisplayState s,
      @NotNull HudPainter.Frame f,
      @NotNull HudPainter.Alerts alerts,
      int rgb,
      @NotNull HudStyleCatalog.CockpitHudStyle style,
      @Nullable CockpitHudPainter.TargetCue target
   ) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(f, "f");
      Intrinsics.checkNotNullParameter(alerts, "alerts");
      Intrinsics.checkNotNullParameter(style, "style");
      GuiGraphicsHudCanvas canvas = new GuiGraphicsHudCanvas(g);
      paintCanvas$default(this, canvas, s, f, alerts, rgb, style, target, false, 128, null);
      canvas.flush();
   }

   // $VF: synthetic method
   public static void paint$default(
      CockpitHudPainter var0,
      GuiGraphics var1,
      FlightDisplayState var2,
      HudPainter.Frame var3,
      HudPainter.Alerts var4,
      int var5,
      HudStyleCatalog.CockpitHudStyle var6,
      CockpitHudPainter.TargetCue var7,
      int var8,
      Object var9
   ) {
      if ((var8 & 64) != 0) {
         var7 = null;
      }

      var0.paint(var1, var2, var3, var4, var5, var6, var7);
   }

   public final void paintCanvas(
      @NotNull HudCanvas c,
      @NotNull FlightDisplayState s,
      @NotNull HudPainter.Frame f,
      @NotNull HudPainter.Alerts alerts,
      int rgb,
      @NotNull HudStyleCatalog.CockpitHudStyle style,
      @Nullable CockpitHudPainter.TargetCue target,
      boolean blinkOn
   ) {
      Intrinsics.checkNotNullParameter(c, "c");
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(f, "f");
      Intrinsics.checkNotNullParameter(alerts, "alerts");
      Intrinsics.checkNotNullParameter(style, "style");
      int col = 0xFF000000 | rgb & 16777215;
      int dim = this.dimColor(col, 0.65F);
      c.clear(-16777216);
      HudPainter.StrokeStyle st = f.getStrokeStyle();
      float wMain = st.width(2.5F);
      float wThin = st.width(1.8F);
      float wBold = st.width(3.4F);
      float l = f.getLeft();
      float r = f.getRight();
      float t = f.getTop();
      float b = f.getBottom();
      float w = RangesKt.coerceAtLeast(r - l, 80.0F);
      float h = RangesKt.coerceAtLeast(b - t, 80.0F);
      float cx = (l + r) / 2.0F;
      float cy = (t + b) / 2.0F;
      float bx = RangesKt.coerceIn(f.getBoreX(), l + w * 0.2F, r - w * 0.2F);
      float by = RangesKt.coerceIn(f.getBoreY(), t + h * 0.2F, b - h * 0.2F);
      float k = f.getPxPerDeg();
      float var10000 = f.getBoreX();
      Double var10001 = s.getPathRight();
      float fpmX = RangesKt.coerceIn(var10000 + (float)((var10001 != null ? var10001 : 0.0) * k), l + w * 0.16F, r - w * 0.16F);
      var10000 = f.getBoreY();
      var10001 = s.getPathUp();
      float fpmY = RangesKt.coerceIn(var10000 - (float)((var10001 != null ? var10001 : 0.0) * k), t + h * 0.16F, b - h * 0.18F);
      float tScale = RangesKt.coerceIn(Math.min(w, h) / 360.0F, 0.85F, 1.3F);
      switch (style) {
         case HUD_US_EARLY:
            this.paintUsEarly(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, fpmX, fpmY, tScale);
            break;
         case HUD_US_LEGACY:
            this.paintUsLegacy(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, fpmX, fpmY, tScale);
            break;
         case HUD_US_NAVY:
            this.paintUsNavy(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, fpmX, fpmY, tScale);
            break;
         case HUD_US_5THGEN:
            this.paintUs5thGen(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, fpmX, fpmY, tScale);
            break;
         case HUD_UK_EURO:
            this.paintUkEuro(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, fpmX, fpmY, tScale);
            break;
         case HUD_FRENCH:
            this.paintFrench(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, fpmX, fpmY, tScale);
            break;
         case HUD_SWEDISH:
            this.paintSwedish(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, fpmX, fpmY, tScale);
            break;
         case HUD_RU_ILS31:
            this.paintRuIls31(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, cy, bx, by, tScale);
            break;
         case HUD_RU_IKSH:
            this.paintRuIksh(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, fpmX, fpmY, tScale);
            break;
         case HUD_CN_MODERN:
            this.paintCnModern(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, fpmX, fpmY, tScale);
            break;
         case HUD_HELI_US:
            this.paintHeliUs(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, tScale);
            break;
         case HUD_HELI_RU:
            this.paintHeliRu(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, tScale);
            break;
         case HUD_HELI_EU:
            this.paintHeliEu(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, tScale);
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   // $VF: synthetic method
   public static void paintCanvas$default(
      CockpitHudPainter var0,
      HudCanvas var1,
      FlightDisplayState var2,
      HudPainter.Frame var3,
      HudPainter.Alerts var4,
      int var5,
      HudStyleCatalog.CockpitHudStyle var6,
      CockpitHudPainter.TargetCue var7,
      boolean var8,
      int var9,
      Object var10
   ) {
      if ((var9 & 64) != 0) {
         var7 = null;
      }

      if ((var9 & 128) != 0) {
         var8 = System.currentTimeMillis() / 300L % 2L == 0L;
      }

      var0.paintCanvas(var1, var2, var3, var4, var5, var6, var7, var8);
   }

   private final void paintUsEarly(
      HudCanvas c,
      FlightDisplayState s,
      HudPainter.Frame f,
      HudPainter.Alerts alerts,
      CockpitHudPainter.TargetCue target,
      boolean blink,
      int col,
      int dim,
      float wMain,
      float wThin,
      float wBold,
      float l,
      float r,
      float t,
      float b,
      float w,
      float h,
      float cx,
      float bx,
      float by,
      float fpmX,
      float fpmY,
      float ts
   ) {
      this.headingTape(c, s.getHeading(), cx, b - h * 0.11F, w * 0.56F, wMain, wThin, col, ts, false, true, true);
      pitchLadder$default(this, c, s, f, fpmX, by, w * 0.44F, wMain, wThin, col, ts, false, false, true, 15, false, 16384, null);
      this.waterlineW(c, bx, by, 14.0F * ts, wMain, col);
      this.fpmSymbol(c, fpmX, fpmY, 8.5F * ts, wMain, col, true);
      float boxY = by - h * 0.04F;
      this.digitalBox(c, l + w * 0.14F, boxY, 54.0F * ts, 24.0F * ts, this.fmtInt(s.getSpeedKmh()), wMain, col, 1.65F * ts);
      this.digitalBox(c, r - w * 0.14F, boxY, 58.0F * ts, 24.0F * ts, this.fmtInt(s.getAltitude() * 10.0), wMain, col, 1.65F * ts);
      float lx = l + w * 0.06F;
      float rx = r - w * 0.06F;
      float line = 19.0F * ts;
      float ly = 0.0F;
      ly = boxY + 26.0F * ts;
      Double var10000 = s.getMach();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUsEarly$1 = 0;
         Locale var33 = Locale.ROOT;
         String var34 = "M%.2f";
         Object[] var35 = new Object[]{it};
         String var10001 = String.format(var33, var34, Arrays.copyOf(var35, var35.length));
         Intrinsics.checkNotNullExpressionValue(var10001, "format(...)");
         c.text(var10001, lx, ly, 1.35F * ts, col, DisplayDraw.Align.LEFT);
         ly += line;
      }

      var10000 = s.getLiftG();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUsEarly$2 = 0;
         Locale var48 = Locale.ROOT;
         String var52 = "G%.1f";
         Object[] var56 = new Object[]{it};
         String var65 = String.format(var48, var52, Arrays.copyOf(var56, var56.length));
         Intrinsics.checkNotNullExpressionValue(var65, "format(...)");
         c.text(var65, lx, ly, 1.35F * ts, col, DisplayDraw.Align.LEFT);
         ly += line;
      }

      var10000 = s.getAngleOfAttack();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUsEarly$3 = 0;
         Locale var49 = Locale.ROOT;
         String var53 = "A%.1f";
         Object[] var57 = new Object[]{it};
         String var66 = String.format(var49, var53, Arrays.copyOf(var57, var57.length));
         Intrinsics.checkNotNullExpressionValue(var66, "format(...)");
         c.text(var66, lx, ly, 1.35F * ts, col, DisplayDraw.Align.LEFT);
      }

      float ry = 0.0F;
      ry = boxY + 26.0F * ts;
      Locale var42 = Locale.ROOT;
      String it = "%+d VS";
      Object[] var47 = new Object[]{MathKt.roundToInt(s.getVerticalSpeed())};
      String var67 = String.format(var42, it, Arrays.copyOf(var47, var47.length));
      Intrinsics.checkNotNullExpressionValue(var67, "format(...)");
      c.text(var67, rx, ry, 1.3F * ts, col, DisplayDraw.Align.RIGHT);
      ry += line;
      var10000 = s.getWingSweepDegrees();
      if (var10000 != null) {
         double itx = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUsEarly$4 = 0;
         Locale var54 = Locale.ROOT;
         String var58 = "SWP %d";
         Object[] var36 = new Object[]{MathKt.roundToInt(itx)};
         var67 = String.format(var54, var58, Arrays.copyOf(var36, var36.length));
         Intrinsics.checkNotNullExpressionValue(var67, "format(...)");
         c.text(var67, rx, ry, 1.3F * ts, col, DisplayDraw.Align.RIGHT);
         ry += line;
      }

      var10000 = s.getThrottle();
      if (var10000 != null) {
         double itx = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUsEarly$5 = 0;
         Locale var55 = Locale.ROOT;
         String var59 = "THR %d";
         Object[] var60 = new Object[]{MathKt.roundToInt(itx * 100)};
         var67 = String.format(var55, var59, Arrays.copyOf(var60, var60.length));
         Intrinsics.checkNotNullExpressionValue(var67, "format(...)");
         c.text(var67, rx, ry, 1.3F * ts, col, DisplayDraw.Align.RIGHT);
      }

      this.targetCue(c, f, target, wMain, col, ts, CockpitHudPainter.TargetShape.BOX);
      this.alertsBanner(c, alerts, blink, cx, t + h * 0.15F, ts, col, "BREAK", "LOCK");
   }

   private final void paintUsLegacy(
      HudCanvas c,
      FlightDisplayState s,
      HudPainter.Frame f,
      HudPainter.Alerts alerts,
      CockpitHudPainter.TargetCue target,
      boolean blink,
      int col,
      int dim,
      float wMain,
      float wThin,
      float wBold,
      float l,
      float r,
      float t,
      float b,
      float w,
      float h,
      float cx,
      float bx,
      float by,
      float fpmX,
      float fpmY,
      float ts
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.11F, w * 0.56F, wMain, wThin, col, ts, true, true, false);
      pitchLadder$default(this, c, s, f, fpmX, by, w * 0.44F, wMain, wThin, col, ts, false, true, true, 20, false, 16384, null);
      this.gunCross(c, bx, by, 7.5F * ts, wMain, col);
      this.fpmSymbol(c, fpmX, fpmY, 9.0F * ts, wMain, col, true);
      this.bankArc(c, s.getRollRight(), cx, by + h * 0.08F, Math.min(w, h) * 0.29F, wMain, wThin, col, true);
      float tapeY = RangesKt.coerceIn(by, t + h * 0.34F, b - h * 0.34F);
      this.verticalTape(
         c, s.getSpeedKmh(), l + w * 0.15F, tapeY, h * 0.42F, 10.0, 50.0, 1.4F * ts, false, wMain, wThin, col, ts, CockpitHudPainter.TapeBox.CLOSED
      );
      this.verticalTape(
         c, s.getAltitude() * 10.0, r - w * 0.15F, tapeY, h * 0.42F, 100.0, 500.0, 0.14F * ts, true, wMain, wThin, col, ts, CockpitHudPainter.TapeBox.CLOSED
      );
      float lx = l + w * 0.05F;
      float rx = r - w * 0.05F;
      float line = 18.0F * ts;
      float ly = 0.0F;
      ly = tapeY + h * 0.25F;
      Double var10000 = s.getMach();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUsLegacy$1 = 0;
         Locale var34 = Locale.ROOT;
         String var35 = "M %.2f";
         Object[] var36 = new Object[]{it};
         String var10001 = String.format(var34, var35, Arrays.copyOf(var36, var36.length));
         Intrinsics.checkNotNullExpressionValue(var10001, "format(...)");
         c.text(var10001, lx, ly, 1.35F * ts, col, DisplayDraw.Align.LEFT);
         ly += line;
      }

      var10000 = s.getLiftG();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUsLegacy$2 = 0;
         Locale var52 = Locale.ROOT;
         String var55 = "%.1f G";
         Object[] var59 = new Object[]{it};
         String var68 = String.format(var52, var55, Arrays.copyOf(var59, var59.length));
         Intrinsics.checkNotNullExpressionValue(var68, "format(...)");
         c.text(var68, lx, ly, 1.35F * ts, col, DisplayDraw.Align.LEFT);
         ly += line;
      }

      var10000 = s.getAngleOfAttack();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUsLegacy$3 = 0;
         Locale var53 = Locale.ROOT;
         String var56 = "AOA %.1f";
         Object[] var60 = new Object[]{it};
         String var69 = String.format(var53, var56, Arrays.copyOf(var60, var60.length));
         Intrinsics.checkNotNullExpressionValue(var69, "format(...)");
         c.text(var69, lx, ly, 1.35F * ts, col, DisplayDraw.Align.LEFT);
         ly += line;
      }

      String var64 = this.ammoLabel(s);
      if (var64 != null) {
         String it = var64;
         int $i$a$-let-CockpitHudPainter$paintUsLegacy$4 = 0;
         c.text("GUN " + it, lx, ly, 1.3F * ts, col, DisplayDraw.Align.LEFT);
      }

      float ry = 0.0F;
      ry = tapeY + h * 0.25F;
      var10000 = s.getRadarAltitude();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUsLegacy$5 = 0;
         Locale var57 = Locale.ROOT;
         String var61 = "R %d";
         Object[] var37 = new Object[]{MathKt.roundToInt(it * 10.0)};
         String var70 = String.format(var57, var61, Arrays.copyOf(var37, var37.length));
         Intrinsics.checkNotNullExpressionValue(var70, "format(...)");
         c.text(var70, rx, ry, 1.35F * ts, col, DisplayDraw.Align.RIGHT);
         ry += line;
      }

      Locale var44 = Locale.ROOT;
      String var46 = "%+d VS";
      Object[] var49 = new Object[]{MathKt.roundToInt(s.getVerticalSpeed())};
      String var71 = String.format(var44, var46, Arrays.copyOf(var49, var49.length));
      Intrinsics.checkNotNullExpressionValue(var71, "format(...)");
      c.text(var71, rx, ry, 1.3F * ts, col, DisplayDraw.Align.RIGHT);
      ry += line;
      String var66;
      if (s.getAfterburner()) {
         var66 = "A/B";
      } else {
         var10000 = s.getThrottle();
         if (var10000 != null) {
            double it = var10000.doubleValue();
            int $i$a$-let-CockpitHudPainter$paintUsLegacy$thrStr$1 = 0;
            var66 = "THR " + MathKt.roundToInt(it * 100);
         } else {
            var66 = null;
         }
      }

      String thrStr = var66;
      if (thrStr != null) {
         int $i$a$-let-CockpitHudPainter$paintUsLegacy$6 = 0;
         c.text(thrStr, rx, ry, 1.3F * ts, col, DisplayDraw.Align.RIGHT);
      }

      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.BOX);
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.16F, ts, col, "BREAK", "LOCK");
   }

   private final void paintUsNavy(
      HudCanvas c,
      FlightDisplayState s,
      HudPainter.Frame f,
      HudPainter.Alerts alerts,
      CockpitHudPainter.TargetCue target,
      boolean blink,
      int col,
      int dim,
      float wMain,
      float wThin,
      float wBold,
      float l,
      float r,
      float t,
      float b,
      float w,
      float h,
      float cx,
      float bx,
      float by,
      float fpmX,
      float fpmY,
      float ts
   ) {
      boolean var72;
      label70: {
         this.headingTape(c, s.getHeading(), cx, t + h * 0.11F, w * 0.58F, wMain, wThin, col, ts, true, true, false);
         pitchLadder$default(this, c, s, f, fpmX, by, w * 0.46F, wMain, wThin, col, ts, false, true, true, 20, false, 16384, null);
         this.waterlineW(c, bx, by, 13.0F * ts, wMain, col);
         this.fpmSymbol(c, fpmX, fpmY, 9.0F * ts, wMain, col, true);
         Double var10000 = s.getGear();
         if (!((var10000 != null ? var10000 : 0.0) > 0.2)) {
            Double var71 = s.getAngleOfAttack();
            if (!((var71 != null ? var71 : 0.0) > 6.5) && !(s.getSpeedKmh() < 160.0)) {
               var72 = false;
               break label70;
            }
         }

         var72 = true;
      }

      boolean showEBracket = var72;
      if (showEBracket) {
         float ex = fpmX - 24.0F * ts;
         Double var73 = s.getAngleOfAttack();
         float aoaShift = RangesKt.coerceIn((float)(((var73 != null ? var73 : 8.1) - 8.1) * f.getPxPerDeg() * 0.6), -36.0F * ts, 36.0F * ts);
         float ey = fpmY + aoaShift;
         float eh = 13.0F * ts;
         float ew = 7.0F * ts;
         c.line(ex, ey - eh, ex, ey + eh, wMain, col);
         c.line(ex, ey - eh, ex + ew, ey - eh, wMain, col);
         c.line(ex, ey, ex + ew * 0.85F, ey, wMain, col);
         c.line(ex, ey + eh, ex + ew, ey + eh, wMain, col);
      }

      this.bankArc(c, s.getRollRight(), cx, by + h * 0.09F, Math.min(w, h) * 0.28F, wMain, wThin, col, true);
      float boxY = t + h * 0.34F;
      this.digitalBox(c, l + w * 0.13F, boxY, 54.0F * ts, 24.0F * ts, this.fmtInt(s.getSpeedKmh()), wMain, col, 1.7F * ts);
      this.digitalBox(c, r - w * 0.14F, boxY, 62.0F * ts, 24.0F * ts, this.fmtInt(s.getAltitude() * 10.0), wMain, col, 1.7F * ts);
      float lx = l + w * 0.06F;
      float rx = r - w * 0.06F;
      float line = 19.0F * ts;
      float ly = 0.0F;
      ly = boxY + 30.0F * ts;
      Double var74 = s.getAngleOfAttack();
      if (var74 != null) {
         double it = var74.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUsNavy$1 = 0;
         Locale var34 = Locale.ROOT;
         String var35 = "α %.1f";
         Object[] var36 = new Object[]{it};
         String var10001 = String.format(var34, var35, Arrays.copyOf(var36, var36.length));
         Intrinsics.checkNotNullExpressionValue(var10001, "format(...)");
         c.text(var10001, lx, ly, 1.4F * ts, col, DisplayDraw.Align.LEFT);
         ly += line;
      }

      Double var75 = s.getMach();
      if (var75 != null) {
         double it = var75.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUsNavy$2 = 0;
         Locale var57 = Locale.ROOT;
         String var62 = "M %.2f";
         Object[] var66 = new Object[]{it};
         String var81 = String.format(var57, var62, Arrays.copyOf(var66, var66.length));
         Intrinsics.checkNotNullExpressionValue(var81, "format(...)");
         c.text(var81, lx, ly, 1.4F * ts, col, DisplayDraw.Align.LEFT);
         ly += line;
      }

      Double var76 = s.getLiftG();
      if (var76 != null) {
         double it = var76.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUsNavy$3 = 0;
         Locale var58 = Locale.ROOT;
         String var63 = "G %.1f";
         Object[] var67 = new Object[]{it};
         String var82 = String.format(var58, var63, Arrays.copyOf(var67, var67.length));
         Intrinsics.checkNotNullExpressionValue(var82, "format(...)");
         c.text(var82, lx, ly, 1.4F * ts, col, DisplayDraw.Align.LEFT);
         ly += line;
      }

      String var77 = this.ammoLabel(s);
      if (var77 != null) {
         String it = var77;
         int $i$a$-let-CockpitHudPainter$paintUsNavy$4 = 0;
         c.text("GUN " + it, lx, ly, 1.35F * ts, col, DisplayDraw.Align.LEFT);
      }

      float ry = 0.0F;
      ry = boxY + 30.0F * ts;
      Double var78 = s.getRadarAltitude();
      if (var78 != null) {
         double it = var78.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUsNavy$5 = 0;
         Locale var64 = Locale.ROOT;
         String var68 = "%d R";
         Object[] var37 = new Object[]{MathKt.roundToInt(it * 10.0)};
         String var83 = String.format(var64, var68, Arrays.copyOf(var37, var37.length));
         Intrinsics.checkNotNullExpressionValue(var83, "format(...)");
         c.text(var83, rx, ry, 1.4F * ts, col, DisplayDraw.Align.RIGHT);
         ry += line;
      }

      Locale var49 = Locale.ROOT;
      String var51 = "%+d";
      Object[] var56 = new Object[]{MathKt.roundToInt(s.getVerticalSpeed())};
      String var84 = String.format(var49, var51, Arrays.copyOf(var56, var56.length));
      Intrinsics.checkNotNullExpressionValue(var84, "format(...)");
      c.text(var84, rx, ry, 1.35F * ts, col, DisplayDraw.Align.RIGHT);
      ry += line;
      Double var79 = s.getWingSweepDegrees();
      if (var79 != null) {
         double it = var79.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUsNavy$6 = 0;
         Locale var65 = Locale.ROOT;
         String var69 = "SWP %d°";
         Object[] var70 = new Object[]{MathKt.roundToInt(it)};
         var84 = String.format(var65, var69, Arrays.copyOf(var70, var70.length));
         Intrinsics.checkNotNullExpressionValue(var84, "format(...)");
         c.text(var84, rx, ry, 1.35F * ts, col, DisplayDraw.Align.RIGHT);
         ry += line;
      }

      if (s.getAfterburner()) {
         c.text("A/B", rx, ry, 1.35F * ts, col, DisplayDraw.Align.RIGHT);
      } else {
         Double var80 = s.getThrottle();
         if (var80 != null) {
            double it = var80.doubleValue();
            int $i$a$-let-CockpitHudPainter$paintUsNavy$7 = 0;
            c.text("THR " + MathKt.roundToInt(it * 100), rx, ry, 1.35F * ts, col, DisplayDraw.Align.RIGHT);
         }
      }

      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.DIAMOND);
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.16F, ts, col, "BREAK", "LOCK");
   }

   private final void paintUs5thGen(
      HudCanvas c,
      FlightDisplayState s,
      HudPainter.Frame f,
      HudPainter.Alerts alerts,
      CockpitHudPainter.TargetCue target,
      boolean blink,
      int col,
      int dim,
      float wMain,
      float wThin,
      float wBold,
      float l,
      float r,
      float t,
      float b,
      float w,
      float h,
      float cx,
      float bx,
      float by,
      float fpmX,
      float fpmY,
      float ts
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.1F, w * 0.62F, wMain, wThin, col, ts, true, false, false);
      pitchLadder$default(this, c, s, f, fpmX, by, w * 0.5F, wMain, wThin, col, ts, false, true, true, 20, false, 16384, null);
      this.gunCross(c, bx, by, 6.5F * ts, wThin, dim);
      this.fpmSymbol(c, fpmX, fpmY, 9.5F * ts, wMain, col, true);
      Double var10000 = s.getThrottle();
      float accelShift = (float)(((var10000 != null ? var10000 : 0.5) - 0.5) * 18.0F * ts);
      float ex = fpmX - 20.0F * ts;
      float ey = fpmY - accelShift;
      c.line(ex - 6.0F * ts, ey - 4.5F * ts, ex, ey, wMain, col);
      c.line(ex - 6.0F * ts, ey + 4.5F * ts, ex, ey, wMain, col);
      float tapeY = RangesKt.coerceIn(by, t + h * 0.34F, b - h * 0.34F);
      this.verticalTape(
         c, s.getSpeedKmh(), l + w * 0.14F, tapeY, h * 0.44F, 10.0, 50.0, 1.4F * ts, false, wMain, wThin, col, ts, CockpitHudPainter.TapeBox.POINTER
      );
      this.verticalTape(
         c, s.getAltitude() * 10.0, r - w * 0.14F, tapeY, h * 0.44F, 100.0, 500.0, 0.14F * ts, true, wMain, wThin, col, ts, CockpitHudPainter.TapeBox.POINTER
      );
      float lx = l + w * 0.05F;
      float rx = r - w * 0.05F;
      float line = 17.5F * ts;
      float ly = 0.0F;
      ly = tapeY + h * 0.26F;
      var10000 = s.getMach();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUs5thGen$1 = 0;
         Locale var36 = Locale.ROOT;
         String var37 = "M %.2f";
         Object[] var38 = new Object[]{it};
         String var10001 = String.format(var36, var37, Arrays.copyOf(var38, var38.length));
         Intrinsics.checkNotNullExpressionValue(var10001, "format(...)");
         c.text(var10001, lx, ly, 1.35F * ts, col, DisplayDraw.Align.LEFT);
         ly += line;
      }

      var10000 = s.getLiftG();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUs5thGen$2 = 0;
         Locale var49 = Locale.ROOT;
         String var52 = "%.1fG";
         Object[] var55 = new Object[]{it};
         String var63 = String.format(var49, var52, Arrays.copyOf(var55, var55.length));
         Intrinsics.checkNotNullExpressionValue(var63, "format(...)");
         c.text(var63, lx, ly, 1.35F * ts, col, DisplayDraw.Align.LEFT);
         ly += line;
      }

      var10000 = s.getAngleOfAttack();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUs5thGen$3 = 0;
         Locale var50 = Locale.ROOT;
         String var53 = "α %.1f";
         Object[] var56 = new Object[]{it};
         String var64 = String.format(var50, var53, Arrays.copyOf(var56, var56.length));
         Intrinsics.checkNotNullExpressionValue(var64, "format(...)");
         c.text(var64, lx, ly, 1.35F * ts, col, DisplayDraw.Align.LEFT);
      }

      float ry = 0.0F;
      ry = tapeY + h * 0.26F;
      var10000 = s.getRadarAltitude();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUs5thGen$4 = 0;
         Locale var54 = Locale.ROOT;
         String var57 = "R %d";
         Object[] var39 = new Object[]{MathKt.roundToInt(it * 10.0)};
         String var65 = String.format(var54, var57, Arrays.copyOf(var39, var39.length));
         Intrinsics.checkNotNullExpressionValue(var65, "format(...)");
         c.text(var65, rx, ry, 1.35F * ts, col, DisplayDraw.Align.RIGHT);
         ry += line;
      }

      String var66;
      if (s.getAfterburner()) {
         var66 = "AB MAX";
      } else {
         Double var67 = s.getThrottle();
         var66 = "THR " + MathKt.roundToInt((var67 != null ? var67 : 0.0) * 100) + "%";
      }

      c.text(var66, rx, ry, 1.3F * ts, col, DisplayDraw.Align.RIGHT);
      ry += line;
      String var62 = this.ammoLabel(s);
      if (var62 != null) {
         String it = var62;
         int $i$a$-let-CockpitHudPainter$paintUs5thGen$5 = 0;
         c.text("M61 " + it, rx, ry, 1.3F * ts, col, DisplayDraw.Align.RIGHT);
      }

      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.OCTAGON);
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.16F, ts, col, "MISSILE", "LOCK");
   }

   private final void paintUkEuro(
      HudCanvas c,
      FlightDisplayState s,
      HudPainter.Frame f,
      HudPainter.Alerts alerts,
      CockpitHudPainter.TargetCue target,
      boolean blink,
      int col,
      int dim,
      float wMain,
      float wThin,
      float wBold,
      float l,
      float r,
      float t,
      float b,
      float w,
      float h,
      float cx,
      float bx,
      float by,
      float fpmX,
      float fpmY,
      float ts
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.11F, w * 0.56F, wMain, wThin, col, ts, true, true, false);
      pitchLadder$default(this, c, s, f, fpmX, by, w * 0.45F, wMain, wThin, col, ts, true, true, true, 20, false, 16384, null);
      this.gunCross(c, bx, by, 7.5F * ts, wMain, col);
      this.fpmSymbol(c, fpmX, fpmY, 9.0F * ts, wMain, col, true);
      this.bankArc(c, s.getRollRight(), cx, by + h * 0.09F, Math.min(w, h) * 0.28F, wMain, wThin, col, true);
      float tapeY = RangesKt.coerceIn(by, t + h * 0.34F, b - h * 0.34F);
      this.verticalTape(
         c, s.getSpeedKmh(), l + w * 0.15F, tapeY, h * 0.4F, 10.0, 50.0, 1.4F * ts, false, wMain, wThin, col, ts, CockpitHudPainter.TapeBox.OPEN_BRACKET
      );
      this.verticalTape(
         c,
         s.getAltitude() * 10.0,
         r - w * 0.15F,
         tapeY,
         h * 0.4F,
         100.0,
         500.0,
         0.14F * ts,
         true,
         wMain,
         wThin,
         col,
         ts,
         CockpitHudPainter.TapeBox.OPEN_BRACKET
      );
      float lx = l + w * 0.05F;
      float rx = r - w * 0.05F;
      float line = 18.0F * ts;
      float ly = 0.0F;
      ly = tapeY + h * 0.25F;
      Double var10000 = s.getMach();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUkEuro$1 = 0;
         Locale var33 = Locale.ROOT;
         String var34 = "M %.2f";
         Object[] var35 = new Object[]{it};
         String var10001 = String.format(var33, var34, Arrays.copyOf(var35, var35.length));
         Intrinsics.checkNotNullExpressionValue(var10001, "format(...)");
         c.text(var10001, lx, ly, 1.35F * ts, col, DisplayDraw.Align.LEFT);
         ly += line;
      }

      var10000 = s.getLiftG();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUkEuro$2 = 0;
         Locale var44 = Locale.ROOT;
         String var48 = "G %.1f";
         Object[] var52 = new Object[]{it};
         String var61 = String.format(var44, var48, Arrays.copyOf(var52, var52.length));
         Intrinsics.checkNotNullExpressionValue(var61, "format(...)");
         c.text(var61, lx, ly, 1.35F * ts, col, DisplayDraw.Align.LEFT);
         ly += line;
      }

      var10000 = s.getAngleOfAttack();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUkEuro$3 = 0;
         Locale var45 = Locale.ROOT;
         String var49 = "α %.1f";
         Object[] var53 = new Object[]{it};
         String var62 = String.format(var45, var49, Arrays.copyOf(var53, var53.length));
         Intrinsics.checkNotNullExpressionValue(var62, "format(...)");
         c.text(var62, lx, ly, 1.35F * ts, col, DisplayDraw.Align.LEFT);
      }

      float ry = 0.0F;
      ry = tapeY + h * 0.25F;
      var10000 = s.getRadarAltitude();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUkEuro$4 = 0;
         Locale var50 = Locale.ROOT;
         String var54 = "RAD %d";
         Object[] var36 = new Object[]{MathKt.roundToInt(it * 10.0)};
         String var63 = String.format(var50, var54, Arrays.copyOf(var36, var36.length));
         Intrinsics.checkNotNullExpressionValue(var63, "format(...)");
         c.text(var63, rx, ry, 1.3F * ts, col, DisplayDraw.Align.RIGHT);
         ry += line;
      }

      var10000 = s.getWingSweepDegrees();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintUkEuro$5 = 0;
         Locale var51 = Locale.ROOT;
         String var55 = "SWP %d°";
         Object[] var56 = new Object[]{MathKt.roundToInt(it)};
         String var64 = String.format(var51, var55, Arrays.copyOf(var56, var56.length));
         Intrinsics.checkNotNullExpressionValue(var64, "format(...)");
         c.text(var64, rx, ry, 1.3F * ts, col, DisplayDraw.Align.RIGHT);
         ry += line;
      }

      String var65;
      if (s.getAfterburner()) {
         var65 = "REHEAT";
      } else {
         Double var66 = s.getThrottle();
         var65 = "THR " + MathKt.roundToInt((var66 != null ? var66 : 0.0) * 100);
      }

      c.text(var65, rx, ry, 1.3F * ts, col, DisplayDraw.Align.RIGHT);
      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.BOX);
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.16F, ts, col, "BREAK", "LOCK");
   }

   private final void paintFrench(
      HudCanvas c,
      FlightDisplayState s,
      HudPainter.Frame f,
      HudPainter.Alerts alerts,
      CockpitHudPainter.TargetCue target,
      boolean blink,
      int col,
      int dim,
      float wMain,
      float wThin,
      float wBold,
      float l,
      float r,
      float t,
      float b,
      float w,
      float h,
      float cx,
      float bx,
      float by,
      float fpmX,
      float fpmY,
      float ts
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.1F, w * 0.56F, wMain, wThin, col, ts, false, true, false);
      pitchLadder$default(this, c, s, f, fpmX, by, w * 0.46F, wMain, wThin, col, ts, false, false, true, 15, false, 16384, null);
      this.gunCross(c, bx, by, 7.0F * ts, wMain, col);
      this.fpmSymbol(c, fpmX, fpmY, 9.0F * ts, wMain, col, true);
      Double var10000 = s.getThrottle();
      float eOff = (float)(((var10000 != null ? var10000 : 0.5) - 0.5) * 16.0F * ts);
      float chX = 24.0F * ts;
      float chS = 5.5F * ts;
      c.line(fpmX - chX - chS, fpmY - eOff - chS, fpmX - chX, fpmY - eOff, wMain, col);
      c.line(fpmX - chX - chS, fpmY - eOff + chS, fpmX - chX, fpmY - eOff, wMain, col);
      c.line(fpmX + chX + chS, fpmY - eOff - chS, fpmX + chX, fpmY - eOff, wMain, col);
      c.line(fpmX + chX + chS, fpmY - eOff + chS, fpmX + chX, fpmY - eOff, wMain, col);
      float topY = t + h * 0.24F;
      c.text(this.fmtInt(s.getSpeedKmh()), l + w * 0.12F, topY, 2.0F * ts, col, DisplayDraw.Align.LEFT);
      var10000 = s.getMach();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintFrench$1 = 0;
         Locale var33 = Locale.ROOT;
         String itx = "%.2f";
         Object[] var35 = new Object[]{it};
         String var10001 = String.format(var33, itx, Arrays.copyOf(var35, var35.length));
         Intrinsics.checkNotNullExpressionValue(var10001, "format(...)");
         c.text(var10001, l + w * 0.12F, topY + 22.0F * ts, 1.45F * ts, col, DisplayDraw.Align.LEFT);
      }

      c.text(this.fmtInt(s.getAltitude() * 10.0), r - w * 0.1F, topY, 2.0F * ts, col, DisplayDraw.Align.RIGHT);
      var10000 = s.getRadarAltitude();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintFrench$2 = 0;
         Locale var43 = Locale.ROOT;
         String var44 = "%d H";
         Object[] var48 = new Object[]{MathKt.roundToInt(it * 10.0)};
         String var59 = String.format(var43, var44, Arrays.copyOf(var48, var48.length));
         Intrinsics.checkNotNullExpressionValue(var59, "format(...)");
         c.text(var59, r - w * 0.1F, topY + 22.0F * ts, 1.4F * ts, col, DisplayDraw.Align.RIGHT);
      }

      float lx = l + w * 0.08F;
      float rx = r - w * 0.08F;
      float botY = b - h * 0.14F;
      float line = 18.0F * ts;
      var10000 = s.getAngleOfAttack();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintFrench$3 = 0;
         Locale var37 = Locale.ROOT;
         String var38 = "α %.1f";
         Object[] var39 = new Object[]{it};
         String var60 = String.format(var37, var38, Arrays.copyOf(var39, var39.length));
         Intrinsics.checkNotNullExpressionValue(var60, "format(...)");
         c.text(var60, lx, botY - line, 1.35F * ts, col, DisplayDraw.Align.LEFT);
      }

      var10000 = s.getLiftG();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintFrench$4 = 0;
         Locale var51 = Locale.ROOT;
         String var52 = "%.1fG";
         Object[] var53 = new Object[]{it};
         String var61 = String.format(var51, var52, Arrays.copyOf(var53, var53.length));
         Intrinsics.checkNotNullExpressionValue(var61, "format(...)");
         c.text(var61, lx, botY, 1.35F * ts, col, DisplayDraw.Align.LEFT);
      }

      String var58 = this.ammoLabel(s);
      if (var58 != null) {
         String it = var58;
         int $i$a$-let-CockpitHudPainter$paintFrench$5 = 0;
         c.text("CAN " + it, rx, botY - line, 1.35F * ts, col, DisplayDraw.Align.RIGHT);
      }

      String var62;
      if (s.getAfterburner()) {
         var62 = "PC";
      } else {
         Double var63 = s.getThrottle();
         var62 = "GAZ " + MathKt.roundToInt((var63 != null ? var63 : 0.0) * 100);
      }

      c.text(var62, rx, botY, 1.35F * ts, col, DisplayDraw.Align.RIGHT);
      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.DIAMOND);
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.18F, ts, col, "ALERTE", "TIR");
   }

   private final void paintSwedish(
      HudCanvas c,
      FlightDisplayState s,
      HudPainter.Frame f,
      HudPainter.Alerts alerts,
      CockpitHudPainter.TargetCue target,
      boolean blink,
      int col,
      int dim,
      float wMain,
      float wThin,
      float wBold,
      float l,
      float r,
      float t,
      float b,
      float w,
      float h,
      float cx,
      float bx,
      float by,
      float fpmX,
      float fpmY,
      float ts
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.11F, w * 0.54F, wMain, wThin, col, ts, false, true, false);
      float poleX = r - w * 0.14F;
      float poleTop = t + h * 0.24F;
      float poleBot = b - h * 0.24F;
      c.line(poleX, poleTop, poleX, poleBot, wMain, col);
      double altVal = s.getAltitude() * 10.0;

      for (int i = -3; i < 4; i++) {
         float y = (poleTop + poleBot) / 2.0F + i * (poleBot - poleTop) / 7.0F;
         float tickLen = i == 0 ? 15.0F * ts : 8.0F * ts;
         c.line(poleX - tickLen, y, poleX, y, i == 0 ? wBold : wThin, col);
      }

      float midY = (poleTop + poleBot) / 2.0F;
      c.tri(poleX + 2.0F, midY, poleX + 11.0F * ts, midY - 5.0F * ts, poleX + 11.0F * ts, midY + 5.0F * ts, col);
      c.text(this.fmtInt(altVal), poleX - 18.0F * ts, midY, 1.65F * ts, col, DisplayDraw.Align.RIGHT);
      this.pitchLadder(c, s, f, fpmX, by, w * 0.42F, wMain, wThin, col, ts, false, false, false, 15, true);
      c.disc(fpmX, fpmY, 3.8F * ts, 0.0F, col, 16);
      c.line(fpmX - 18.0F * ts, fpmY + 2.0F * ts, fpmX - 7.0F * ts, fpmY, wBold, col);
      c.line(fpmX + 7.0F * ts, fpmY, fpmX + 18.0F * ts, fpmY + 2.0F * ts, wBold, col);
      c.line(fpmX, fpmY - 6.0F * ts, fpmX, fpmY - 14.0F * ts, wMain, col);
      c.disc(bx, by, 2.5F * ts, 0.0F, dim, 12);
      float lx = l + w * 0.1F;
      float line = 19.0F * ts;
      c.text(this.fmtInt(s.getSpeedKmh()), lx, midY, 1.85F * ts, col, DisplayDraw.Align.LEFT);
      float ly = 0.0F;
      ly = midY + 28.0F * ts;
      Double var10000 = s.getMach();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintSwedish$1 = 0;
         Locale var36 = Locale.ROOT;
         String var37 = "M%.2f";
         Object[] var38 = new Object[]{it};
         String var10001 = String.format(var36, var37, Arrays.copyOf(var38, var38.length));
         Intrinsics.checkNotNullExpressionValue(var10001, "format(...)");
         c.text(var10001, lx, ly, 1.35F * ts, col, DisplayDraw.Align.LEFT);
         ly += line;
      }

      var10000 = s.getLiftG();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintSwedish$2 = 0;
         Locale var47 = Locale.ROOT;
         String var49 = "G%.1f";
         Object[] var51 = new Object[]{it};
         String var55 = String.format(var47, var49, Arrays.copyOf(var51, var51.length));
         Intrinsics.checkNotNullExpressionValue(var55, "format(...)");
         c.text(var55, lx, ly, 1.35F * ts, col, DisplayDraw.Align.LEFT);
         ly += line;
      }

      var10000 = s.getAngleOfAttack();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintSwedish$3 = 0;
         Locale var48 = Locale.ROOT;
         String var50 = "α%.1f";
         Object[] var52 = new Object[]{it};
         String var56 = String.format(var48, var50, Arrays.copyOf(var52, var52.length));
         Intrinsics.checkNotNullExpressionValue(var56, "format(...)");
         c.text(var56, lx, ly, 1.35F * ts, col, DisplayDraw.Align.LEFT);
      }

      String var57;
      if (s.getAfterburner()) {
         var57 = "EBK";
      } else {
         Double var58 = s.getThrottle();
         var57 = "THR " + MathKt.roundToInt((var58 != null ? var58 : 0.0) * 100);
      }

      c.text(var57, poleX, poleBot + 18.0F * ts, 1.3F * ts, col, DisplayDraw.Align.RIGHT);
      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.CIRCLE);
      this.alertsBanner(c, alerts, blink, cx, b - h * 0.14F, ts, col, "VARN", "LÅS");
   }

   private final void paintRuIls31(
      HudCanvas c,
      FlightDisplayState s,
      HudPainter.Frame f,
      HudPainter.Alerts alerts,
      CockpitHudPainter.TargetCue target,
      boolean blink,
      int col,
      int dim,
      float wMain,
      float wThin,
      float wBold,
      float l,
      float r,
      float t,
      float b,
      float w,
      float h,
      float cx,
      float cy,
      float bx,
      float by,
      float ts
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.11F, w * 0.56F, wMain, wThin, col, ts, false, true, false);
      float topY = t + h * 0.22F;
      float lx = l + w * 0.15F;
      float rx = r - w * 0.15F;
      this.digitalBox(c, lx, topY, 58.0F * ts, 24.0F * ts, this.fmtInt(s.getSpeedKmh()), wMain, col, 1.65F * ts);
      Double var10000 = s.getMach();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintRuIls31$1 = 0;
         Locale horSpan = Locale.ROOT;
         String gap = "M %.2f";
         Object[] pitchOff = new Object[]{it};
         String var10001 = String.format(horSpan, gap, Arrays.copyOf(pitchOff, pitchOff.length));
         Intrinsics.checkNotNullExpressionValue(var10001, "format(...)");
         c.text(var10001, lx - 28.0F * ts, topY + 22.0F * ts, 1.3F * ts, col, DisplayDraw.Align.LEFT);
      } else {
         var10000 = null;
      }

      this.digitalBox(c, rx, topY, 62.0F * ts, 24.0F * ts, this.fmtInt(s.getAltitude() * 10.0), wMain, col, 1.65F * ts);
      Locale var62 = Locale.ROOT;
      String cr = "%+d";
      Object[] var64 = new Object[]{MathKt.roundToInt(s.getVerticalSpeed())};
      String var91 = String.format(var62, cr, Arrays.copyOf(var64, var64.length));
      Intrinsics.checkNotNullExpressionValue(var91, "format(...)");
      String vsStr = var91;
      c.text(vsStr, rx + 30.0F * ts, topY + 22.0F * ts, 1.3F * ts, col, DisplayDraw.Align.RIGHT);
      this.russianBird(c, bx, by, 18.0F * ts, wBold, col);
      double rollRad = Math.toRadians(f.ladderRotationDegrees(s.getRollRight()));
      float crx = (float)Math.cos(rollRad);
      float sr = (float)Math.sin(rollRad);
      float horSpan = w * 0.26F;
      float gap = 24.0F * ts;
      float pitchOff = RangesKt.coerceIn((float)(s.getPitchUp() * f.getPxPerDeg()), -h * 0.25F, h * 0.25F);
      Pair var34 = paintRuIls31$rotPt(bx, crx, sr, by, -horSpan, pitchOff);
      float hl0 = ((Number)var34.component1()).floatValue();
      float hl1 = ((Number)var34.component2()).floatValue();
      Pair var37 = paintRuIls31$rotPt(bx, crx, sr, by, -gap, pitchOff);
      float hl2 = ((Number)var37.component1()).floatValue();
      float hl3 = ((Number)var37.component2()).floatValue();
      Pair var40 = paintRuIls31$rotPt(bx, crx, sr, by, gap, pitchOff);
      float hr0 = ((Number)var40.component1()).floatValue();
      float hr1 = ((Number)var40.component2()).floatValue();
      Pair var43 = paintRuIls31$rotPt(bx, crx, sr, by, horSpan, pitchOff);
      float hr2 = ((Number)var43.component1()).floatValue();
      float hr3 = ((Number)var43.component2()).floatValue();
      c.line(hl0, hl1, hl2, hl3, wMain, col);
      c.line(hr0, hr1, hr2, hr3, wMain, col);
      float psX = r - w * 0.14F;
      float psTop = by - h * 0.14F;
      float psBot = by + h * 0.16F;
      c.line(psX, psTop, psX, psBot, wThin, col);
      int[] blx = new int[]{-30, -20, -10, 0, 10, 20, 30};
      int[] ptrY = blx;
      int var70 = 0;

      for (int botY = blx.length; var70 < botY; var70++) {
         int deg = ptrY[var70];
         float y = by + h * 0.01F - deg / 30.0F * (h * 0.14F);
         float len = deg == 0 ? 14.0F * ts : 8.0F * ts;
         c.line(psX - len, y, psX, y, deg == 0 ? wMain : wThin, col);
      }

      float ptrYx = by + h * 0.01F - (float)(RangesKt.coerceIn(s.getPitchUp(), -30.0, 30.0) / 30.0) * (h * 0.14F);
      c.tri(psX + 2.0F, ptrYx, psX + 10.0F * ts, ptrYx - 4.5F * ts, psX + 10.0F * ts, ptrYx + 4.5F * ts, col);
      this.bankArc(c, s.getRollRight(), bx, by + h * 0.04F, Math.min(w, h) * 0.27F, wMain, wThin, col, true);
      float blxx = l + w * 0.06F;
      float botY = b - h * 0.12F;
      float line = 17.5F * ts;
      var10000 = s.getAngleOfAttack();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintRuIls31$2 = 0;
         Locale var58 = Locale.ROOT;
         String var59 = "УА %.0f";
         Object[] var60 = new Object[]{it};
         String var104 = String.format(var58, var59, Arrays.copyOf(var60, var60.length));
         Intrinsics.checkNotNullExpressionValue(var104, "format(...)");
         c.text(var104, blxx, botY - line * 2.0F, 1.3F * ts, col, DisplayDraw.Align.LEFT);
      } else {
         var10000 = null;
      }

      var10000 = s.getLiftG();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintRuIls31$3 = 0;
         Locale var80 = Locale.ROOT;
         String var83 = "ny %.1f";
         Object[] var86 = new Object[]{it};
         String var105 = String.format(var80, var83, Arrays.copyOf(var86, var86.length));
         Intrinsics.checkNotNullExpressionValue(var105, "format(...)");
         c.text(var105, blxx, botY - line, 1.3F * ts, col, DisplayDraw.Align.LEFT);
      } else {
         var10000 = null;
      }

      String var96;
      if (s.getAfterburner()) {
         var96 = "Ф  100";
      } else {
         var10000 = s.getThrottle();
         var96 = "ОБ " + MathKt.roundToInt((var10000 != null ? var10000 : 0.0) * 100);
      }

      String thrText = var96;
      c.text(thrText, blxx, botY, 1.3F * ts, col, DisplayDraw.Align.LEFT);
      var10000 = s.getRadarAltitude();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintRuIls31$4 = 0;
         if (it < 150.0) {
            Locale var84 = Locale.ROOT;
            String var87 = "РВ %d";
            Object[] var61 = new Object[]{MathKt.roundToInt(it * 10.0)};
            String var106 = String.format(var84, var87, Arrays.copyOf(var61, var61.length));
            Intrinsics.checkNotNullExpressionValue(var106, "format(...)");
            c.text(var106, r - w * 0.06F, botY - line * 2.0F, 1.3F * ts, col, DisplayDraw.Align.RIGHT);
         }
      } else {
         var10000 = null;
      }

      var10000 = s.getWingSweepDegrees();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintRuIls31$5 = 0;
         Locale var85 = Locale.ROOT;
         String var88 = "КР %d°";
         Object[] var89 = new Object[]{MathKt.roundToInt(it)};
         String var107 = String.format(var85, var88, Arrays.copyOf(var89, var89.length));
         Intrinsics.checkNotNullExpressionValue(var107, "format(...)");
         c.text(var107, r - w * 0.06F, botY - line, 1.3F * ts, col, DisplayDraw.Align.RIGHT);
      } else {
         var10000 = null;
      }

      String var102 = this.ammoLabel(s);
      if (var102 != null) {
         String it = var102;
         int $i$a$-let-CockpitHudPainter$paintRuIls31$6 = 0;
         c.text("БП " + it, r - w * 0.06F, botY, 1.3F * ts, col, DisplayDraw.Align.RIGHT);
      } else {
         var10000 = null;
      }

      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.CIRCLE);
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.14F, ts, col, "АТАКА", "ПР");
   }

   private final void paintRuIksh(
      HudCanvas c,
      FlightDisplayState s,
      HudPainter.Frame f,
      HudPainter.Alerts alerts,
      CockpitHudPainter.TargetCue target,
      boolean blink,
      int col,
      int dim,
      float wMain,
      float wThin,
      float wBold,
      float l,
      float r,
      float t,
      float b,
      float w,
      float h,
      float cx,
      float bx,
      float by,
      float fpmX,
      float fpmY,
      float ts
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.1F, w * 0.6F, wMain, wThin, col, ts, true, true, false);
      pitchLadder$default(this, c, s, f, fpmX, by, w * 0.48F, wMain, wThin, col, ts, false, true, true, 20, false, 16384, null);
      this.russianBird(c, bx, by, 14.0F * ts, wMain, dim);
      this.fpmSymbol(c, fpmX, fpmY, 8.5F * ts, wMain, col, true);
      this.bankArc(c, s.getRollRight(), cx, by + h * 0.08F, Math.min(w, h) * 0.29F, wMain, wThin, col, true);
      float topY = t + h * 0.25F;
      this.digitalBox(c, l + w * 0.14F, topY, 58.0F * ts, 24.0F * ts, this.fmtInt(s.getSpeedKmh()), wMain, col, 1.65F * ts);
      this.digitalBox(c, r - w * 0.15F, topY, 62.0F * ts, 24.0F * ts, this.fmtInt(s.getAltitude() * 10.0), wMain, col, 1.65F * ts);
      this.vsiMiniBar(c, s.getVerticalSpeed(), r - w * 0.07F, by, h * 0.28F, wMain, wThin, col, ts);
      float lx = l + w * 0.06F;
      float rx = r - w * 0.06F;
      float botY = b - h * 0.12F;
      float line = 17.5F * ts;
      Double var10000 = s.getMach();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintRuIksh$1 = 0;
         Locale var32 = Locale.ROOT;
         String var33 = "M %.2f";
         Object[] var34 = new Object[]{it};
         String var10001 = String.format(var32, var33, Arrays.copyOf(var34, var34.length));
         Intrinsics.checkNotNullExpressionValue(var10001, "format(...)");
         c.text(var10001, lx, topY + 24.0F * ts, 1.35F * ts, col, DisplayDraw.Align.LEFT);
      }

      var10000 = s.getAngleOfAttack();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintRuIksh$2 = 0;
         Locale var42 = Locale.ROOT;
         String var45 = "УА %.1f";
         Object[] var48 = new Object[]{it};
         String var55 = String.format(var42, var45, Arrays.copyOf(var48, var48.length));
         Intrinsics.checkNotNullExpressionValue(var55, "format(...)");
         c.text(var55, lx, botY - line * 2.0F, 1.3F * ts, col, DisplayDraw.Align.LEFT);
      }

      var10000 = s.getLiftG();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintRuIksh$3 = 0;
         Locale var43 = Locale.ROOT;
         String var46 = "ny %.1f";
         Object[] var49 = new Object[]{it};
         String var56 = String.format(var43, var46, Arrays.copyOf(var49, var49.length));
         Intrinsics.checkNotNullExpressionValue(var56, "format(...)");
         c.text(var56, lx, botY - line, 1.3F * ts, col, DisplayDraw.Align.LEFT);
      }

      String var57;
      if (s.getAfterburner()) {
         var57 = "Ф MAX";
      } else {
         Double var58 = s.getThrottle();
         var57 = "ОБ " + MathKt.roundToInt((var58 != null ? var58 : 0.0) * 100);
      }

      c.text(var57, lx, botY, 1.3F * ts, col, DisplayDraw.Align.LEFT);
      var10000 = s.getRadarAltitude();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintRuIksh$4 = 0;
         Locale var44 = Locale.ROOT;
         String var47 = "РВ %d";
         Object[] var50 = new Object[]{MathKt.roundToInt(it * 10.0)};
         var57 = String.format(var44, var47, Arrays.copyOf(var50, var50.length));
         Intrinsics.checkNotNullExpressionValue(var57, "format(...)");
         c.text(var57, rx, botY - line, 1.3F * ts, col, DisplayDraw.Align.RIGHT);
      }

      String var54 = this.ammoLabel(s);
      if (var54 != null) {
         String it = var54;
         int $i$a$-let-CockpitHudPainter$paintRuIksh$5 = 0;
         c.text("БП " + it, rx, botY, 1.3F * ts, col, DisplayDraw.Align.RIGHT);
      }

      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.CIRCLE);
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.16F, ts, col, "АТАКА", "ПР");
   }

   private final void paintCnModern(
      HudCanvas c,
      FlightDisplayState s,
      HudPainter.Frame f,
      HudPainter.Alerts alerts,
      CockpitHudPainter.TargetCue target,
      boolean blink,
      int col,
      int dim,
      float wMain,
      float wThin,
      float wBold,
      float l,
      float r,
      float t,
      float b,
      float w,
      float h,
      float cx,
      float bx,
      float by,
      float fpmX,
      float fpmY,
      float ts
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.11F, w * 0.58F, wMain, wThin, col, ts, true, true, false);
      pitchLadder$default(this, c, s, f, fpmX, by, w * 0.45F, wMain, wThin, col, ts, true, true, true, 20, false, 16384, null);
      this.gunCross(c, bx, by, 7.0F * ts, wMain, col);
      this.fpmSymbol(c, fpmX, fpmY, 9.0F * ts, wMain, col, true);
      this.bankArc(c, s.getRollRight(), cx, by + h * 0.09F, Math.min(w, h) * 0.28F, wMain, wThin, col, true);
      float tapeY = RangesKt.coerceIn(by, t + h * 0.34F, b - h * 0.34F);
      this.verticalTape(
         c, s.getSpeedKmh(), l + w * 0.15F, tapeY, h * 0.4F, 10.0, 50.0, 1.4F * ts, false, wMain, wThin, col, ts, CockpitHudPainter.TapeBox.POINTER
      );
      this.verticalTape(
         c, s.getAltitude() * 10.0, r - w * 0.15F, tapeY, h * 0.4F, 100.0, 500.0, 0.14F * ts, true, wMain, wThin, col, ts, CockpitHudPainter.TapeBox.POINTER
      );
      float lx = l + w * 0.05F;
      float rx = r - w * 0.05F;
      float line = 18.0F * ts;
      float ly = 0.0F;
      ly = tapeY + h * 0.25F;
      Double var10000 = s.getMach();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintCnModern$1 = 0;
         Locale var33 = Locale.ROOT;
         String var34 = "M %.2f";
         Object[] var35 = new Object[]{it};
         String var10001 = String.format(var33, var34, Arrays.copyOf(var35, var35.length));
         Intrinsics.checkNotNullExpressionValue(var10001, "format(...)");
         c.text(var10001, lx, ly, 1.35F * ts, col, DisplayDraw.Align.LEFT);
         ly += line;
      }

      var10000 = s.getLiftG();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintCnModern$2 = 0;
         Locale var46 = Locale.ROOT;
         String var49 = "G %.1f";
         Object[] var52 = new Object[]{it};
         String var59 = String.format(var46, var49, Arrays.copyOf(var52, var52.length));
         Intrinsics.checkNotNullExpressionValue(var59, "format(...)");
         c.text(var59, lx, ly, 1.35F * ts, col, DisplayDraw.Align.LEFT);
         ly += line;
      }

      var10000 = s.getAngleOfAttack();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintCnModern$3 = 0;
         Locale var47 = Locale.ROOT;
         String var50 = "α %.1f";
         Object[] var53 = new Object[]{it};
         String var60 = String.format(var47, var50, Arrays.copyOf(var53, var53.length));
         Intrinsics.checkNotNullExpressionValue(var60, "format(...)");
         c.text(var60, lx, ly, 1.35F * ts, col, DisplayDraw.Align.LEFT);
      }

      float ry = 0.0F;
      ry = tapeY + h * 0.25F;
      var10000 = s.getRadarAltitude();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-CockpitHudPainter$paintCnModern$4 = 0;
         Locale var51 = Locale.ROOT;
         String var54 = "R %d";
         Object[] var36 = new Object[]{MathKt.roundToInt(it * 10.0)};
         String var61 = String.format(var51, var54, Arrays.copyOf(var36, var36.length));
         Intrinsics.checkNotNullExpressionValue(var61, "format(...)");
         c.text(var61, rx, ry, 1.35F * ts, col, DisplayDraw.Align.RIGHT);
         ry += line;
      }

      String var62;
      if (s.getAfterburner()) {
         var62 = "A/B";
      } else {
         Double var63 = s.getThrottle();
         var62 = "THR " + MathKt.roundToInt((var63 != null ? var63 : 0.0) * 100);
      }

      c.text(var62, rx, ry, 1.3F * ts, col, DisplayDraw.Align.RIGHT);
      ry += line;
      String var58 = this.ammoLabel(s);
      if (var58 != null) {
         String it = var58;
         int $i$a$-let-CockpitHudPainter$paintCnModern$5 = 0;
         c.text("GUN " + it, rx, ry, 1.3F * ts, col, DisplayDraw.Align.RIGHT);
      }

      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.DIAMOND);
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.16F, ts, col, "WARN", "LOCK");
   }

   private final void paintHeliUs(
      HudCanvas c,
      FlightDisplayState s,
      HudPainter.Frame f,
      HudPainter.Alerts alerts,
      CockpitHudPainter.TargetCue target,
      boolean blink,
      int col,
      int dim,
      float wMain,
      float wThin,
      float wBold,
      float l,
      float r,
      float t,
      float b,
      float w,
      float h,
      float cx,
      float bx,
      float by,
      float ts
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.11F, w * 0.58F, wMain, wThin, col, ts, true, true, false);
      pitchLadder$default(this, c, s, f, bx, by, w * 0.4F, wMain, wThin, col, ts, false, false, false, 10, false, 16384, null);
      float g0 = 7.0F * ts;
      float g1 = 18.0F * ts;
      c.line(bx - g1, by, bx - g0, by, wBold, col);
      c.line(bx + g0, by, bx + g1, by, wBold, col);
      c.line(bx, by - g1, bx, by - g0, wBold, col);
      c.line(bx, by + g0, bx, by + g1, wBold, col);
      this.hoverVelocityVector(c, s, bx, by, Math.min(w, h) * 0.22F, wBold, col, ts);
      Double var10000 = s.getTorque();
      double var32;
      if (var10000 != null) {
         var32 = var10000;
      } else {
         Double var33 = s.getThrottle();
         var32 = var33 != null ? var33 : 0.0;
      }

      int trqPct = RangesKt.coerceIn(MathKt.roundToInt(var32 * 100.0), 0, 125);
      float lx = l + w * 0.14F;
      this.digitalBox(c, lx, by - h * 0.1F, 52.0F * ts, 24.0F * ts, trqPct + "%", wMain, col, 1.55F * ts);
      c.text("TRQ", lx, by - h * 0.1F - 20.0F * ts, 1.25F * ts, col, DisplayDraw.Align.CENTER);
      Locale ralt = Locale.ROOT;
      String var28 = "%d KM";
      Object[] rx = new Object[]{MathKt.roundToInt(s.getSpeedKmh())};
      String var10001 = String.format(ralt, var28, Arrays.copyOf(rx, rx.length));
      Intrinsics.checkNotNullExpressionValue(var10001, "format(...)");
      c.text(var10001, lx, by + h * 0.12F, 1.45F * ts, col, DisplayDraw.Align.CENTER);
      Double var34 = s.getRotorRpm();
      int nrPct = RangesKt.coerceIn(MathKt.roundToInt((var34 != null ? var34 : (s.getEngineRunning() ? 1.0 : 0.0)) * 100.0), 0, 125);
      c.text("NR " + nrPct + "%", lx, b - h * 0.12F, 1.3F * ts, col, DisplayDraw.Align.CENTER);
      var34 = s.getRadarAltitude();
      double raltx = RangesKt.coerceAtLeast(var34 != null ? var34 : s.getAltitude(), 0.0);
      float rxx = r - w * 0.13F;
      this.digitalBox(c, rxx, by - h * 0.1F, 54.0F * ts, 24.0F * ts, this.fmtInt(raltx * 10.0), wMain, col, 1.55F * ts);
      c.text("R-ALT", rxx, by - h * 0.1F - 20.0F * ts, 1.2F * ts, col, DisplayDraw.Align.CENTER);
      this.vsiMiniBar(c, s.getVerticalSpeed(), r - w * 0.06F, by + h * 0.08F, h * 0.28F, wMain, wThin, col, ts);
      if (s.getHoverMode()) {
         c.text("HVR", rxx, b - h * 0.12F, 1.4F * ts, col, DisplayDraw.Align.CENTER);
      }

      this.slipBall(c, s, cx, b - h * 0.11F, w * 0.24F, wMain, col, ts);
      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.BOX);
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.19F, ts, col, "MSL WARN", "LOCK");
   }

   private final void paintHeliRu(
      HudCanvas c,
      FlightDisplayState s,
      HudPainter.Frame f,
      HudPainter.Alerts alerts,
      CockpitHudPainter.TargetCue target,
      boolean blink,
      int col,
      int dim,
      float wMain,
      float wThin,
      float wBold,
      float l,
      float r,
      float t,
      float b,
      float w,
      float h,
      float cx,
      float bx,
      float by,
      float ts
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.11F, w * 0.56F, wMain, wThin, col, ts, false, true, false);
      pitchLadder$default(this, c, s, f, bx, by, w * 0.38F, wMain, wThin, col, ts, false, false, false, 10, false, 16384, null);
      this.russianBird(c, bx, by, 16.0F * ts, wBold, col);
      this.hoverVelocityVector(c, s, bx, by, Math.min(w, h) * 0.22F, wMain, col, ts);
      float lx = l + w * 0.14F;
      float rx = r - w * 0.14F;
      float topY = t + h * 0.24F;
      float line = 19.0F * ts;
      this.digitalBox(c, lx, topY, 54.0F * ts, 24.0F * ts, this.fmtInt(s.getSpeedKmh()), wMain, col, 1.6F * ts);
      Double var10000 = s.getTorque();
      double var30;
      if (var10000 != null) {
         var30 = var10000;
      } else {
         Double var31 = s.getThrottle();
         var30 = var31 != null ? var31 : 0.0;
      }

      int collPct = RangesKt.coerceIn(MathKt.roundToInt(var30 * 100.0), 0, 125);
      Double var32 = s.getRotorRpm();
      int nrPct = RangesKt.coerceIn(MathKt.roundToInt((var32 != null ? var32 : (s.getEngineRunning() ? 1.0 : 0.0)) * 100.0), 0, 125);
      c.text("ОШ " + collPct + "%", lx - 24.0F * ts, topY + 26.0F * ts, 1.3F * ts, col, DisplayDraw.Align.LEFT);
      c.text("НВ " + nrPct + "%", lx - 24.0F * ts, topY + 26.0F * ts + line, 1.3F * ts, col, DisplayDraw.Align.LEFT);
      var32 = s.getRadarAltitude();
      double ralt = RangesKt.coerceAtLeast(var32 != null ? var32 : s.getAltitude(), 0.0);
      this.digitalBox(c, rx, topY, 58.0F * ts, 24.0F * ts, this.fmtInt(ralt * 10.0), wMain, col, 1.6F * ts);
      c.text("РВ", rx + 26.0F * ts, topY - 18.0F * ts, 1.25F * ts, col, DisplayDraw.Align.RIGHT);
      this.vsiMiniBar(c, s.getVerticalSpeed(), r - w * 0.06F, by + h * 0.06F, h * 0.28F, wMain, wThin, col, ts);
      if (s.getHoverMode()) {
         c.text("ВИС", rx, b - h * 0.12F, 1.35F * ts, col, DisplayDraw.Align.CENTER);
      }

      this.slipBall(c, s, cx, b - h * 0.11F, w * 0.22F, wMain, col, ts);
      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.CIRCLE);
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.19F, ts, col, "АТАКА", "ПР");
   }

   private final void paintHeliEu(
      HudCanvas c,
      FlightDisplayState s,
      HudPainter.Frame f,
      HudPainter.Alerts alerts,
      CockpitHudPainter.TargetCue target,
      boolean blink,
      int col,
      int dim,
      float wMain,
      float wThin,
      float wBold,
      float l,
      float r,
      float t,
      float b,
      float w,
      float h,
      float cx,
      float bx,
      float by,
      float ts
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.11F, w * 0.56F, wMain, wThin, col, ts, true, true, false);
      pitchLadder$default(this, c, s, f, bx, by, w * 0.4F, wMain, wThin, col, ts, true, false, false, 10, false, 16384, null);
      c.ring(bx, by, 11.0F * ts, wThin, col, 32);
      this.gunCross(c, bx, by, 16.0F * ts, wMain, col);
      this.hoverVelocityVector(c, s, bx, by, Math.min(w, h) * 0.22F, wBold, col, ts);
      float lx = l + w * 0.13F;
      float rx = r - w * 0.13F;
      Double var10000 = s.getTorque();
      double var28;
      if (var10000 != null) {
         var28 = var10000;
      } else {
         Double var29 = s.getThrottle();
         var28 = var29 != null ? var29 : 0.0;
      }

      int trqPct = RangesKt.coerceIn(MathKt.roundToInt(var28 * 100.0), 0, 125);
      Double var30 = s.getRotorRpm();
      int nrPct = RangesKt.coerceIn(MathKt.roundToInt((var30 != null ? var30 : (s.getEngineRunning() ? 1.0 : 0.0)) * 100.0), 0, 125);
      c.text("TRQ " + trqPct + "%", lx, by - h * 0.12F, 1.35F * ts, col, DisplayDraw.Align.CENTER);
      c.text("SPD " + MathKt.roundToInt(s.getSpeedKmh()), lx, by + h * 0.08F, 1.45F * ts, col, DisplayDraw.Align.CENTER);
      c.text("NR " + nrPct + "%", lx, b - h * 0.12F, 1.3F * ts, col, DisplayDraw.Align.CENTER);
      var30 = s.getRadarAltitude();
      double ralt = RangesKt.coerceAtLeast(var30 != null ? var30 : s.getAltitude(), 0.0);
      c.text("R " + this.fmtInt(ralt * 10.0), rx, by - h * 0.12F, 1.45F * ts, col, DisplayDraw.Align.CENTER);
      this.vsiMiniBar(c, s.getVerticalSpeed(), r - w * 0.06F, by + h * 0.06F, h * 0.28F, wMain, wThin, col, ts);
      if (s.getHoverMode()) {
         c.text("HVR", rx, b - h * 0.12F, 1.35F * ts, col, DisplayDraw.Align.CENTER);
      }

      this.slipBall(c, s, cx, b - h * 0.11F, w * 0.22F, wMain, col, ts);
      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.DIAMOND);
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.19F, ts, col, "BREAK", "LOCK");
   }

   private final void headingTape(
      HudCanvas c,
      double headingDeg,
      float cx,
      float y,
      float spanW,
      float wMain,
      float wThin,
      int col,
      float ts,
      boolean boxed,
      boolean tensOnly,
      boolean ticksUp
   ) {
      float half = spanW / 2.0F;
      float pxPerDeg = spanW / 34.0F;
      float dir = ticksUp ? -1.0F : 1.0F;
      c.line(cx - half, y, cx + half, y, wThin, col);
      int first = (int)(Math.floor((headingDeg - 18.0) / 5.0) * 5.0);

      for (int deg = first; deg <= headingDeg + 18.0; deg += 5) {
         float x = cx + (float)((deg - headingDeg) * pxPerDeg);
         if (x >= cx - half && x <= cx + half) {
            int norm = (deg % 360 + 360) % 360;
            boolean major = norm % 10 == 0;
            float len = (major ? 9.0F : 5.0F) * ts;
            c.line(x, y, x, y + dir * len, major ? wMain : wThin, col);
            if (major) {
               String var10000;
               switch (norm) {
                  case 0:
                     var10000 = tensOnly ? "36" : "N";
                     break;
                  case 90:
                     var10000 = tensOnly ? "09" : "E";
                     break;
                  case 180:
                     var10000 = tensOnly ? "18" : "S";
                     break;
                  case 270:
                     var10000 = tensOnly ? "27" : "W";
                     break;
                  default:
                     Locale var25 = Locale.ROOT;
                     String var26 = "%02d";
                     Object[] var27 = new Object[]{norm / 10};
                     var10000 = String.format(var25, var26, Arrays.copyOf(var27, var27.length));
                     Intrinsics.checkNotNullExpressionValue(var10000, "format(...)");
               }

               String lbl = var10000;
               c.text(lbl, x, y + dir * (17.0F * ts), 1.25F * ts, col, DisplayDraw.Align.CENTER);
            }
         }
      }

      float caretY = y - dir * 2.0F;
      c.tri(cx, caretY, cx - 5.5F * ts, caretY - dir * 8.0F * ts, cx + 5.5F * ts, caretY - dir * 8.0F * ts, col);
      if (boxed) {
         int hdgInt = (MathKt.roundToInt(headingDeg) % 360 + 360) % 360;
         Locale var31 = Locale.ROOT;
         String var24 = "%03d";
         Object[] var32 = new Object[]{hdgInt == 0 ? 360 : hdgInt};
         String var33 = String.format(var31, var24, Arrays.copyOf(var32, var32.length));
         Intrinsics.checkNotNullExpressionValue(var33, "format(...)");
         String txt = var33;
         this.digitalBox(c, cx, y - dir * 20.0F * ts, 40.0F * ts, 18.0F * ts, txt, wThin, col, 1.3F * ts);
      }
   }

   private final void pitchLadder(
      HudCanvas c,
      FlightDisplayState s,
      HudPainter.Frame f,
      float anchorX,
      float anchorY,
      float maxW,
      float wMain,
      float wThin,
      int col,
      float ts,
      boolean slantDive,
      boolean bentTips,
      boolean showNumerals,
      int maxSpan,
      boolean swedishDots
   ) {
      float k = f.getPxPerDeg();
      double rollRad = Math.toRadians(f.ladderRotationDegrees(s.getRollRight()));
      float cr = (float)Math.cos(rollRad);
      float sr = (float)Math.sin(rollRad);
      float horHalf = RangesKt.coerceAtMost(maxW * 0.45F, (f.getRight() - f.getLeft()) * 0.24F);
      float rungHalf = horHalf * 0.72F;
      float gap = RangesKt.coerceAtMost(20.0F * ts, rungHalf * 0.45F);
      float clipY = (f.getBottom() - f.getTop()) * 0.36F;

      for (int deg = -85; deg <= 85; deg += 5) {
         float dy = (float)((s.getPitchUp() - deg) * k);
         if (Math.abs(dy) <= clipY && Math.abs(deg - s.getPitchUp()) <= maxSpan + 5) {
            if (deg == 0) {
               Pair sign = pitchLadder$pt(anchorX, cr, sr, anchorY, -horHalf, dy);
               float a0 = ((Number)sign.component1()).floatValue();
               float a1 = ((Number)sign.component2()).floatValue();
               Pair var30 = pitchLadder$pt(anchorX, cr, sr, anchorY, -gap, dy);
               float a2 = ((Number)var30.component1()).floatValue();
               float a3 = ((Number)var30.component2()).floatValue();
               Pair var33 = pitchLadder$pt(anchorX, cr, sr, anchorY, gap, dy);
               float b0 = ((Number)var33.component1()).floatValue();
               float b1 = ((Number)var33.component2()).floatValue();
               Pair var36 = pitchLadder$pt(anchorX, cr, sr, anchorY, horHalf, dy);
               float b2 = ((Number)var36.component1()).floatValue();
               float b3 = ((Number)var36.component2()).floatValue();
               c.line(a0, a1, a2, a3, wMain, col);
               c.line(b0, b1, b2, b3, wMain, col);
            } else {
               float sign = deg > 0 ? 1.0F : -1.0F;
               float slant = slantDive && deg < 0 ? RangesKt.coerceAtMost(Math.abs(deg), 35) * 0.28F * ts : 0.0F;
               float tipLen = bentTips ? 7.0F * ts * sign : 0.0F;
               Pair var52 = pitchLadder$pt(anchorX, cr, sr, anchorY, -rungHalf, dy - slant);
               float lOutX = ((Number)var52.component1()).floatValue();
               float lOutY = ((Number)var52.component2()).floatValue();
               Pair var55 = pitchLadder$pt(anchorX, cr, sr, anchorY, -gap, dy);
               float lInX = ((Number)var55.component1()).floatValue();
               float lInY = ((Number)var55.component2()).floatValue();
               Pair var58 = pitchLadder$pt(anchorX, cr, sr, anchorY, gap, dy);
               float rInX = ((Number)var58.component1()).floatValue();
               float rInY = ((Number)var58.component2()).floatValue();
               Pair var39 = pitchLadder$pt(anchorX, cr, sr, anchorY, rungHalf, dy - slant);
               float rOutX = ((Number)var39.component1()).floatValue();
               float rOutY = ((Number)var39.component2()).floatValue();
               if (deg > 0) {
                  c.line(lOutX, lOutY, lInX, lInY, wThin, col);
                  c.line(rInX, rInY, rOutX, rOutY, wThin, col);
               } else {
                  c.dashedLine(lOutX, lOutY, lInX, lInY, wThin, 7.0F * ts, 5.0F * ts, col);
                  c.dashedLine(rInX, rInY, rOutX, rOutY, wThin, 7.0F * ts, 5.0F * ts, col);
               }

               if (bentTips) {
                  Pair lbl = pitchLadder$pt(anchorX, cr, sr, anchorY, -gap, dy + tipLen);
                  float ltX = ((Number)lbl.component1()).floatValue();
                  float ltY = ((Number)lbl.component2()).floatValue();
                  Pair nlY = pitchLadder$pt(anchorX, cr, sr, anchorY, gap, dy + tipLen);
                  float rtX = ((Number)nlY.component1()).floatValue();
                  float rtY = ((Number)nlY.component2()).floatValue();
                  c.line(lInX, lInY, ltX, ltY, wThin, col);
                  c.line(rInX, rInY, rtX, rtY, wThin, col);
               }

               if (swedishDots && deg < 0) {
                  Pair var61 = pitchLadder$pt(anchorX, cr, sr, anchorY, -rungHalf - 7.0F * ts, dy);
                  float dlX = ((Number)var61.component1()).floatValue();
                  float dlY = ((Number)var61.component2()).floatValue();
                  Pair var67 = pitchLadder$pt(anchorX, cr, sr, anchorY, rungHalf + 7.0F * ts, dy);
                  float drX = ((Number)var67.component1()).floatValue();
                  float drY = ((Number)var67.component2()).floatValue();
                  c.disc(dlX, dlY, 2.5F * ts, 0.0F, col, 10);
                  c.disc(drX, drY, 2.5F * ts, 0.0F, col, 10);
               }

               if (showNumerals && deg % 10 == 0) {
                  String lbl = String.valueOf(Math.abs(deg));
                  Pair var64 = pitchLadder$pt(anchorX, cr, sr, anchorY, -rungHalf - 11.0F * ts, dy - slant);
                  float nlX = ((Number)var64.component1()).floatValue();
                  float nlY = ((Number)var64.component2()).floatValue();
                  Pair var70 = pitchLadder$pt(anchorX, cr, sr, anchorY, rungHalf + 11.0F * ts, dy - slant);
                  float nrX = ((Number)var70.component1()).floatValue();
                  float nrY = ((Number)var70.component2()).floatValue();
                  c.text(lbl, nlX, nlY, 1.15F * ts, col, DisplayDraw.Align.CENTER);
                  c.text(lbl, nrX, nrY, 1.15F * ts, col, DisplayDraw.Align.CENTER);
               }
            }
         }
      }
   }

   // $VF: synthetic method
   static void pitchLadder$default(
      CockpitHudPainter var0,
      HudCanvas var1,
      FlightDisplayState var2,
      HudPainter.Frame var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      int var9,
      float var10,
      boolean var11,
      boolean var12,
      boolean var13,
      int var14,
      boolean var15,
      int var16,
      Object var17
   ) {
      if ((var16 & 16384) != 0) {
         var15 = false;
      }

      var0.pitchLadder(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15);
   }

   private final void verticalTape(
      HudCanvas c,
      double value,
      float x,
      float y,
      float totalH,
      double step,
      double labelEvery,
      float pxPerUnit,
      boolean rightSide,
      float wMain,
      float wThin,
      int col,
      float ts,
      CockpitHudPainter.TapeBox boxStyle
   ) {
      float half = totalH / 2.0F;
      float dir = rightSide ? 1.0F : -1.0F;
      c.line(x, y - half, x, y + half, wThin, col);

      for (double v = Math.floor((value - half / pxPerUnit) / step) * step; v <= value + half / pxPerUnit; v += step) {
         float ty = y - (float)((v - value) * pxPerUnit);
         if (Math.abs(ty - y) > 15.0F * ts && Math.abs(ty - y) <= half && v >= 0.0) {
            boolean major = Math.abs(v / labelEvery - MathKt.roundToInt(v / labelEvery)) < 1.0E-6;
            float len = (major ? 10.0F : 5.5F) * ts;
            c.line(x, ty, x - dir * len, ty, major ? wMain : wThin, col);
            if (major) {
               c.text(
                  String.valueOf(MathKt.roundToInt(v)),
                  x - dir * (14.0F * ts),
                  ty,
                  1.15F * ts,
                  col,
                  rightSide ? DisplayDraw.Align.RIGHT : DisplayDraw.Align.LEFT
               );
            }
         }
      }

      float bw = 46.0F * ts;
      float bh = 21.0F * ts;
      float boxCx = x + dir * (bw / 2.0F + 4.0F * ts);
      float x0 = boxCx - bw / 2.0F;
      float x1 = boxCx + bw / 2.0F;
      float y0 = y - bh / 2.0F;
      float y1 = y + bh / 2.0F;
      switch (boxStyle) {
         case CLOSED:
            c.rectOutline(x0, y0, x1, y1, wThin, col);
            break;
         case POINTER:
            c.rectOutline(x0, y0, x1, y1, wThin, col);
            c.tri(x, y, x + dir * 5.0F * ts, y - 4.0F * ts, x + dir * 5.0F * ts, y + 4.0F * ts, col);
            break;
         case OPEN_BRACKET:
            c.line(x0, y0, x1, y0, wMain, col);
            c.line(x0, y1, x1, y1, wMain, col);
            if (rightSide) {
               c.line(x0, y0, x0, y1, wMain, col);
            } else {
               c.line(x1, y0, x1, y1, wMain, col);
            }
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }

      c.text(this.fmtInt(value), boxCx, y, 1.45F * ts, col, DisplayDraw.Align.CENTER);
   }

   private final void fpmSymbol(HudCanvas c, float x, float y, float r, float w, int col, boolean hasTail) {
      c.ring(x, y, r, w, col, 28);
      c.line(x - r * 2.3F, y, x - r, y, w, col);
      c.line(x + r, y, x + r * 2.3F, y, w, col);
      if (hasTail) {
         c.line(x, y - r, x, y - r * 2.0F, w, col);
      }
   }

   private final void waterlineW(HudCanvas c, float x, float y, float s, float w, int col) {
      c.line(x - s * 1.4F, y, x - s * 0.65F, y, w, col);
      c.line(x - s * 0.65F, y, x - s * 0.3F, y + s * 0.55F, w, col);
      c.line(x - s * 0.3F, y + s * 0.55F, x, y, w, col);
      c.line(x, y, x + s * 0.3F, y + s * 0.55F, w, col);
      c.line(x + s * 0.3F, y + s * 0.55F, x + s * 0.65F, y, w, col);
      c.line(x + s * 0.65F, y, x + s * 1.4F, y, w, col);
   }

   private final void russianBird(HudCanvas c, float x, float y, float s, float w, int col) {
      c.line(x - s * 1.35F, y, x - s * 0.45F, y, w, col);
      c.line(x - s * 0.45F, y, x, y + s * 0.45F, w, col);
      c.line(x, y + s * 0.45F, x + s * 0.45F, y, w, col);
      c.line(x + s * 0.45F, y, x + s * 1.35F, y, w, col);
      c.disc(x, y, w * 0.9F, 0.0F, col, 12);
   }

   private final void gunCross(HudCanvas c, float x, float y, float r, float w, int col) {
      float g = r * 0.35F;
      c.line(x - r, y, x - g, y, w, col);
      c.line(x + g, y, x + r, y, w, col);
      c.line(x, y - r, x, y - g, w, col);
      c.line(x, y + g, x, y + r, w, col);
   }

   private final void bankArc(HudCanvas c, double rollRight, float cx, float cy, float radius, float wMain, float wThin, int col, boolean bottom) {
      double base = bottom ? 180.0 : 0.0;
      int[] var14 = new int[]{-60, -45, -30, -20, -10, 0, 10, 20, 30, 45, 60};
      int[] clamped = var14;
      int var26 = 0;

      for (int rad = var14.length; var26 < rad; var26++) {
         int a = clamped[var26];
         float len = a != 0 && Math.abs(a) != 30 && Math.abs(a) != 60 ? 6.0F : 10.0F;
         c.tick(cx, cy, base + a, radius, radius + len, a == 0 ? wMain : wThin, col);
      }

      double clampedx = RangesKt.coerceIn(rollRight, -60.0, 60.0);
      double rad = Math.toRadians(base - clampedx);
      float sx = (float)Math.sin(rad);
      float sy = -((float)Math.cos(rad));
      float tipX = cx + sx * (radius - 1.0F);
      float tipY = cy + sy * (radius - 1.0F);
      float bX = cx + sx * (radius - 10.0F);
      float bY = cy + sy * (radius - 10.0F);
      float px = -sy * 5.0F;
      float py = sx * 5.0F;
      c.tri(tipX, tipY, bX + px, bY + py, bX - px, bY - py, col);
   }

   private final void hoverVelocityVector(HudCanvas c, FlightDisplayState s, float bx, float by, float maxLen, float w, int col, float ts) {
      Double var10000 = s.getVelRightMps();
      if (var10000 != null) {
         double vx = var10000;
         var10000 = s.getVelForwardMps();
         if (var10000 != null) {
            double vz = var10000;
            double speed = Math.hypot(vx, vz);
            if (!(speed < 0.25)) {
               float scale = (float)(maxLen / 20.0);
               float dx = RangesKt.coerceIn((float)(vx * scale), -maxLen, maxLen);
               float dy = RangesKt.coerceIn((float)(-vz * scale), -maxLen, maxLen);
               c.line(bx, by, bx + dx, by + dy, w, col);
               c.disc(bx + dx, by + dy, 3.8F * ts, 0.0F, col, 14);
            }
         }
      }
   }

   private final void vsiMiniBar(HudCanvas c, double vs, float x, float cy, float totalH, float wMain, float wThin, int col, float ts) {
      float half = totalH / 2.0F;
      c.line(x, cy - half, x, cy + half, wThin, col);

      for (int k = -2; k < 3; k++) {
         float ty = cy + k * half / 2.0F;
         c.line(x - (k == 0 ? 9.0F : 5.0F) * ts, ty, x, ty, k == 0 ? wMain : wThin, col);
      }

      float frac = (float)RangesKt.coerceIn(vs / 15.0, -1.0, 1.0);
      float vy = cy - frac * half;
      c.diamond(x - 6.0F * ts, vy, 4.5F * ts, col);
   }

   private final void slipBall(HudCanvas c, FlightDisplayState s, float cx, float y, float width, float w, int col, float ts) {
      float half = width / 2.0F;
      c.line(cx - half, y, cx + half, y, w * 0.8F, col);
      c.line(cx - 8.0F * ts, y - 7.0F * ts, cx - 8.0F * ts, y + 7.0F * ts, w, col);
      c.line(cx + 8.0F * ts, y - 7.0F * ts, cx + 8.0F * ts, y + 7.0F * ts, w, col);
      Double var10000 = s.getPathRight();
      float slip = (float)RangesKt.coerceIn((var10000 != null ? var10000 : s.getYawRate() * 0.15) / 18.0, -1.0, 1.0);
      c.disc(cx + slip * (half - 6.0F * ts), y, 5.0F * ts, 0.0F, col, 18);
   }

   private final void targetCue(
      HudCanvas c, HudPainter.Frame f, CockpitHudPainter.TargetCue target, float w, int col, float ts, CockpitHudPainter.TargetShape shape
   ) {
      if (target != null) {
         float tx = RangesKt.coerceIn(f.getBoreX() + (float)(target.getAzDeg() * f.getPxPerDeg()), f.getLeft() + 20.0F, f.getRight() - 20.0F);
         float ty = RangesKt.coerceIn(f.getBoreY() - (float)(target.getElDeg() * f.getPxPerDeg()), f.getTop() + 20.0F, f.getBottom() - 20.0F);
         float r = 13.0F * ts;
         switch (shape) {
            case BOX:
               c.rectOutline(tx - r, ty - r, tx + r, ty + r, w, col);
               break;
            case DIAMOND:
               c.diamondOutline(tx, ty, r * 1.15F, w, col);
               break;
            case CIRCLE:
               c.ring(tx, ty, r, w, col, 28);
               c.disc(tx, ty, 2.5F * ts, 0.0F, col, 12);
               break;
            case OCTAGON:
               float s = r * 0.55F;
               c.line(tx - s, ty - r, tx + s, ty - r, w, col);
               c.line(tx + s, ty - r, tx + r, ty - s, w, col);
               c.line(tx + r, ty - s, tx + r, ty + s, w, col);
               c.line(tx + r, ty + s, tx + s, ty + r, w, col);
               c.line(tx + s, ty + r, tx - s, ty + r, w, col);
               c.line(tx - s, ty + r, tx - r, ty + s, w, col);
               c.line(tx - r, ty + s, tx - r, ty - s, w, col);
               c.line(tx - r, ty - s, tx - s, ty - r, w, col);
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }

         Double var10000 = target.getRangeMeters();
         if (var10000 != null) {
            double it = var10000.doubleValue();
            int $i$a$-let-CockpitHudPainter$targetCue$1 = 0;
            double km = it / 1000.0;
            String var24;
            if (km >= 1.0) {
               Locale var16 = Locale.ROOT;
               String var17 = "%.1f";
               Object[] var18 = new Object[]{km};
               var24 = String.format(var16, var17, Arrays.copyOf(var18, var18.length));
               Intrinsics.checkNotNullExpressionValue(var24, "format(...)");
            } else {
               Locale var21 = Locale.ROOT;
               String var22 = "%dM";
               Object[] var23 = new Object[]{MathKt.roundToInt(it)};
               var24 = String.format(var21, var22, Arrays.copyOf(var23, var23.length));
               Intrinsics.checkNotNullExpressionValue(var24, "format(...)");
            }

            String txt = var24;
            c.text(txt, tx, ty + r + 11.0F * ts, 1.1F * ts, col, DisplayDraw.Align.CENTER);
         }
      }
   }

   private final void digitalBox(HudCanvas c, float cx, float cy, float bw, float bh, String txt, float w, int col, float textSize) {
      c.rectOutline(cx - bw / 2.0F, cy - bh / 2.0F, cx + bw / 2.0F, cy + bh / 2.0F, w, col);
      c.text(txt, cx, cy, textSize, col, DisplayDraw.Align.CENTER);
   }

   private final void alertsBanner(
      HudCanvas c, HudPainter.Alerts alerts, boolean blink, float cx, float y, float ts, int col, String launchText, String lockText
   ) {
      if (alerts.getLaunch() && blink) {
         c.text(launchText, cx, y, 2.3F * ts, col, DisplayDraw.Align.CENTER);
      } else if (alerts.getLocked()) {
         c.text(lockText, cx, y, 1.75F * ts, col, DisplayDraw.Align.CENTER);
      }
   }

   private final String ammoLabel(FlightDisplayState s) {
      Integer var10000 = s.getAmmo();
      if (var10000 != null) {
         Integer var2 = var10000;
         int it = var2.intValue();
         int $i$a$-takeIf-CockpitHudPainter$ammoLabel$1 = 0;
         var10000 = it >= 0 && it != Integer.MAX_VALUE ? var2 : null;
         if ((it >= 0 && it != Integer.MAX_VALUE ? var2 : null) != null) {
            return var10000.toString();
         }
      }

      return null;
   }

   private final String fmtInt(double v) {
      return String.valueOf(MathKt.roundToInt(RangesKt.coerceAtLeast(v, 0.0)));
   }

   private final int dimColor(int argb, float factor) {
      int a = argb >>> 24 & 0xFF;
      int r = RangesKt.coerceIn((int)((argb >> 16 & 0xFF) * factor), 0, 255);
      int g = RangesKt.coerceIn((int)((argb >> 8 & 0xFF) * factor), 0, 255);
      int b = RangesKt.coerceIn((int)((argb & 0xFF) * factor), 0, 255);
      return a << 24 | r << 16 | g << 8 | b;
   }

   private static final Pair<Float, Float> paintRuIls31$rotPt(float $bx, float cr, float sr, float $by, float dx, float dy) {
      return TuplesKt.to($bx + dx * cr - dy * sr, $by + dx * sr + dy * cr);
   }

   private static final Pair<Float, Float> pitchLadder$pt(float $anchorX, float cr, float sr, float $anchorY, float dx, float dy) {
      return TuplesKt.to($anchorX + dx * cr - dy * sr, $anchorY + dx * sr + dy * cr);
   }

      private static enum TapeBox {
      CLOSED,
      POINTER,
      OPEN_BRACKET;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      @NotNull
      public static EnumEntries<CockpitHudPainter.TapeBox> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final CockpitHudPainter.TapeBox[] $values() {
         return new CockpitHudPainter.TapeBox[]{CLOSED, POINTER, OPEN_BRACKET};
      }
   }

      public static final class TargetCue {
      private final double azDeg;
      private final double elDeg;
      @Nullable
      private final Double rangeMeters;

      public TargetCue(double azDeg, double elDeg, @Nullable Double rangeMeters) {
         this.azDeg = azDeg;
         this.elDeg = elDeg;
         this.rangeMeters = rangeMeters;
      }

      // $VF: synthetic method
      public TargetCue(double var1, double var3, Double var5, int var6, DefaultConstructorMarker var7) {
         if ((var6 & 4) != 0) {
            var5 = null;
         }

         this(var1, var3, var5);
      }

      public final double getAzDeg() {
         return this.azDeg;
      }

      public final double getElDeg() {
         return this.elDeg;
      }

      @Nullable
      public final Double getRangeMeters() {
         return this.rangeMeters;
      }

      public final double component1() {
         return this.azDeg;
      }

      public final double component2() {
         return this.elDeg;
      }

      @Nullable
      public final Double component3() {
         return this.rangeMeters;
      }

      @NotNull
      public final CockpitHudPainter.TargetCue copy(double azDeg, double elDeg, @Nullable Double rangeMeters) {
         return new CockpitHudPainter.TargetCue(azDeg, elDeg, rangeMeters);
      }

      // $VF: synthetic method
      public static CockpitHudPainter.TargetCue copy$default(CockpitHudPainter.TargetCue var0, double var1, double var3, Double var5, int var6, Object var7) {
         if ((var6 & 1) != 0) {
            var1 = var0.azDeg;
         }

         if ((var6 & 2) != 0) {
            var3 = var0.elDeg;
         }

         if ((var6 & 4) != 0) {
            var5 = var0.rangeMeters;
         }

         return var0.copy(var1, var3, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "TargetCue(azDeg=" + this.azDeg + ", elDeg=" + this.elDeg + ", rangeMeters=" + this.rangeMeters + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.azDeg);
         result = result * 31 + Double.hashCode(this.elDeg);
         return result * 31 + (this.rangeMeters == null ? 0 : this.rangeMeters.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CockpitHudPainter.TargetCue var2)) {
            return false;
         } else if (Double.compare(this.azDeg, var2.azDeg) != 0) {
            return false;
         } else {
            return Double.compare(this.elDeg, var2.elDeg) != 0 ? false : Intrinsics.areEqual(this.rangeMeters, var2.rangeMeters);
         }
      }
   }

      private static enum TargetShape {
      BOX,
      DIAMOND,
      CIRCLE,
      OCTAGON;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      @NotNull
      public static EnumEntries<CockpitHudPainter.TargetShape> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final CockpitHudPainter.TargetShape[] $values() {
         return new CockpitHudPainter.TargetShape[]{BOX, DIAMOND, CIRCLE, OCTAGON};
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$1;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$2;

      static {
         int[] var0 = new int[HudStyleCatalog.CockpitHudStyle.values().length];

         try {
            var0[HudStyleCatalog.CockpitHudStyle.HUD_US_EARLY.ordinal()] = 1;
         } catch (NoSuchFieldError var21) {
         }

         try {
            var0[HudStyleCatalog.CockpitHudStyle.HUD_US_LEGACY.ordinal()] = 2;
         } catch (NoSuchFieldError var20) {
         }

         try {
            var0[HudStyleCatalog.CockpitHudStyle.HUD_US_NAVY.ordinal()] = 3;
         } catch (NoSuchFieldError var19) {
         }

         try {
            var0[HudStyleCatalog.CockpitHudStyle.HUD_US_5THGEN.ordinal()] = 4;
         } catch (NoSuchFieldError var18) {
         }

         try {
            var0[HudStyleCatalog.CockpitHudStyle.HUD_UK_EURO.ordinal()] = 5;
         } catch (NoSuchFieldError var17) {
         }

         try {
            var0[HudStyleCatalog.CockpitHudStyle.HUD_FRENCH.ordinal()] = 6;
         } catch (NoSuchFieldError var16) {
         }

         try {
            var0[HudStyleCatalog.CockpitHudStyle.HUD_SWEDISH.ordinal()] = 7;
         } catch (NoSuchFieldError var15) {
         }

         try {
            var0[HudStyleCatalog.CockpitHudStyle.HUD_RU_ILS31.ordinal()] = 8;
         } catch (NoSuchFieldError var14) {
         }

         try {
            var0[HudStyleCatalog.CockpitHudStyle.HUD_RU_IKSH.ordinal()] = 9;
         } catch (NoSuchFieldError var13) {
         }

         try {
            var0[HudStyleCatalog.CockpitHudStyle.HUD_CN_MODERN.ordinal()] = 10;
         } catch (NoSuchFieldError var12) {
         }

         try {
            var0[HudStyleCatalog.CockpitHudStyle.HUD_HELI_US.ordinal()] = 11;
         } catch (NoSuchFieldError var11) {
         }

         try {
            var0[HudStyleCatalog.CockpitHudStyle.HUD_HELI_RU.ordinal()] = 12;
         } catch (NoSuchFieldError var10) {
         }

         try {
            var0[HudStyleCatalog.CockpitHudStyle.HUD_HELI_EU.ordinal()] = 13;
         } catch (NoSuchFieldError var9) {
         }

         $EnumSwitchMapping$0 = var0;
         var0 = new int[CockpitHudPainter.TapeBox.values().length];

         try {
            var0[CockpitHudPainter.TapeBox.CLOSED.ordinal()] = 1;
         } catch (NoSuchFieldError var8) {
         }

         try {
            var0[CockpitHudPainter.TapeBox.POINTER.ordinal()] = 2;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[CockpitHudPainter.TapeBox.OPEN_BRACKET.ordinal()] = 3;
         } catch (NoSuchFieldError var6) {
         }

         $EnumSwitchMapping$1 = var0;
         var0 = new int[CockpitHudPainter.TargetShape.values().length];

         try {
            var0[CockpitHudPainter.TargetShape.BOX.ordinal()] = 1;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[CockpitHudPainter.TargetShape.DIAMOND.ordinal()] = 2;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[CockpitHudPainter.TargetShape.CIRCLE.ordinal()] = 3;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[CockpitHudPainter.TargetShape.OCTAGON.ordinal()] = 4;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$2 = var0;
      }
   }
}
