package com.atsuishio.superbwarfare.client.flightdisplay

import com.atsuishio.superbwarfare.client.flightdisplay.HudPainter.Alerts
import com.atsuishio.superbwarfare.client.flightdisplay.HudPainter.Frame
import com.atsuishio.superbwarfare.client.flightdisplay.HudStyleCatalog.CockpitHudStyle
import java.util.Arrays
import java.util.Locale
import kotlin.enums.EnumEntries
import kotlin.math.MathKt
import net.minecraft.client.gui.GuiGraphics

internal object CockpitHudPainter {
   private const val ALTITUDE_SCALE: Double = 10.0

   public fun paint(
      g: GuiGraphics,
      s: FlightDisplayState,
      f: Frame,
      alerts: Alerts,
      rgb: Int,
      style: CockpitHudStyle,
      target: com.atsuishio.superbwarfare.client.flightdisplay.CockpitHudPainter.TargetCue? = null
   ) {
      val canvas: GuiGraphicsHudCanvas = GuiGraphicsHudCanvas(g)
      paintCanvas$default(this, canvas, s, f, alerts, rgb, style, target, false, 128, null)
      canvas.flush()
   }

   public fun paintCanvas(
      c: HudCanvas,
      s: FlightDisplayState,
      f: Frame,
      alerts: Alerts,
      rgb: Int,
      style: CockpitHudStyle,
      target: com.atsuishio.superbwarfare.client.flightdisplay.CockpitHudPainter.TargetCue? = null,
      blinkOn: Boolean = System.currentTimeMillis() / 300L % 2L == 0L
   ) {
      val col: Int = -16777216 or rgb and 16777215
      val dim: Int = this.dimColor(-16777216 or rgb and 16777215, 0.65F)
      c.clear(-16777216)
      val st: HudPainter.StrokeStyle = f.getStrokeStyle()
      val wMain: Float = st.width(2.5F)
      val wThin: Float = st.width(1.8F)
      val wBold: Float = st.width(3.4F)
      val l: Float = f.getLeft()
      val r: Float = f.getRight()
      val t: Float = f.getTop()
      val b: Float = f.getBottom()
      val w: Float = RangesKt.coerceAtLeast(r - l, 80.0F)
      val h: Float = RangesKt.coerceAtLeast(b - t, 80.0F)
      val cx: Float = (l + r) / 2.0F
      val cy: Float = (t + b) / 2.0F
      val bx: Float = RangesKt.coerceIn(f.getBoreX(), l + w * 0.2F, r - w * 0.2F)
      val by: Float = RangesKt.coerceIn(f.getBoreY(), t + h * 0.2F, b - h * 0.2F)
      val k: Float = f.getPxPerDeg()
      var var10000: Float = f.getBoreX()
      var var10001: java.lang.Double = s.getPathRight()
      val fpmX: Float = RangesKt.coerceIn(var10000 + (float)((var10001 ?: 0.0) * k.toDouble()), l + w * 0.16F, r - w * 0.16F)
      var10000 = f.getBoreY()
      var10001 = s.getPathUp()
      val fpmY: Float = RangesKt.coerceIn(var10000 - (float)((var10001 ?: 0.0) * k.toDouble()), t + h * 0.16F, b - h * 0.18F)
      val tScale: Float = RangesKt.coerceIn(Math.min(w, h) / 360.0F, 0.85F, 1.3F)
      switch (CockpitHudPainter.WhenMappings.$EnumSwitchMapping$0[style.ordinal()]) {
         case 1:
            this.paintUsEarly(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, fpmX, fpmY, tScale)
            break
         case 2:
            this.paintUsLegacy(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, fpmX, fpmY, tScale)
            break
         case 3:
            this.paintUsNavy(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, fpmX, fpmY, tScale)
            break
         case 4:
            this.paintUs5thGen(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, fpmX, fpmY, tScale)
            break
         case 5:
            this.paintUkEuro(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, fpmX, fpmY, tScale)
            break
         case 6:
            this.paintFrench(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, fpmX, fpmY, tScale)
            break
         case 7:
            this.paintSwedish(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, fpmX, fpmY, tScale)
            break
         case 8:
            this.paintRuIls31(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, cy, bx, by, tScale)
            break
         case 9:
            this.paintRuIksh(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, fpmX, fpmY, tScale)
            break
         case 10:
            this.paintCnModern(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, fpmX, fpmY, tScale)
            break
         case 11:
            this.paintHeliUs(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, tScale)
            break
         case 12:
            this.paintHeliRu(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, tScale)
            break
         case 13:
            this.paintHeliEu(c, s, f, alerts, target, blinkOn, col, dim, wMain, wThin, wBold, l, r, t, b, w, h, cx, bx, by, tScale)
            break
         default:
            throw NoWhenBranchMatchedException()
      }
   }

   private fun paintUsEarly(
      c: HudCanvas,
      s: FlightDisplayState,
      f: Frame,
      alerts: Alerts,
      target: com.atsuishio.superbwarfare.client.flightdisplay.CockpitHudPainter.TargetCue?,
      blink: Boolean,
      col: Int,
      dim: Int,
      wMain: Float,
      wThin: Float,
      wBold: Float,
      l: Float,
      r: Float,
      t: Float,
      b: Float,
      w: Float,
      h: Float,
      cx: Float,
      bx: Float,
      by: Float,
      fpmX: Float,
      fpmY: Float,
      ts: Float
   ) {
      this.headingTape(c, s.getHeading(), cx, b - h * 0.11F, w * 0.56F, wMain, wThin, col, ts, false, true, true)
      pitchLadder$default(this, c, s, f, fpmX, by, w * 0.44F, wMain, wThin, col, ts, false, false, true, 15, false, 16384, null)
      this.waterlineW(c, bx, by, 14.0F * ts, wMain, col)
      this.fpmSymbol(c, fpmX, fpmY, 8.5F * ts, wMain, col, true)
      val boxY: Float = by - h * 0.04F
      this.digitalBox(c, l + w * 0.14F, by - h * 0.04F, 54.0F * ts, 24.0F * ts, this.fmtInt(s.getSpeedKmh()), wMain, col, 1.65F * ts)
      this.digitalBox(c, r - w * 0.14F, boxY, 58.0F * ts, 24.0F * ts, this.fmtInt(s.getAltitude() * 10.0), wMain, col, 1.65F * ts)
      val lx: Float = l + w * 0.06F
      val rx: Float = r - w * 0.06F
      val line: Float = 19.0F * ts
      var var37: Float = boxY + 26.0F * ts
      var var10000: java.lang.Double = s.getMach()
      if (var10000 != null) {
         val it: Double = var10000.doubleValue()
         val var33: Locale = Locale.ROOT
         val var35: Array<Any> = new Object[]{it}
         val var10001: java.lang.String = java.lang.String.format(var33, "M%.2f", Arrays.copyOf(var35, var35.length))
         c.text(var10001, lx, var37, 1.35F * ts, col, DisplayDraw.Align.LEFT)
         var37 += line
      }

      var10000 = s.getLiftG()
      if (var10000 != null) {
         val var40: Double = var10000.doubleValue()
         val var48: Locale = Locale.ROOT
         val var56: Array<Any> = new Object[]{var40}
         val var65: java.lang.String = java.lang.String.format(var48, "G%.1f", Arrays.copyOf(var56, var56.length))
         c.text(var65, lx, var37, 1.35F * ts, col, DisplayDraw.Align.LEFT)
         var37 += line
      }

      var10000 = s.getAngleOfAttack()
      if (var10000 != null) {
         val var41: Double = var10000.doubleValue()
         val var49: Locale = Locale.ROOT
         val var57: Array<Any> = new Object[]{var41}
         val var66: java.lang.String = java.lang.String.format(var49, "A%.1f", Arrays.copyOf(var57, var57.length))
         c.text(var66, lx, var37, 1.35F * ts, col, DisplayDraw.Align.LEFT)
      }

      var var38: Float = boxY + 26.0F * ts
      val var42: Locale = Locale.ROOT
      val var47: Array<Any> = new Object[]{MathKt.roundToInt(s.getVerticalSpeed())}
      var var67: java.lang.String = java.lang.String.format(var42, "%+d VS", Arrays.copyOf(var47, var47.length))
      c.text(var67, rx, var38, 1.3F * ts, col, DisplayDraw.Align.RIGHT)
      var38 = var38 + line
      var10000 = s.getWingSweepDegrees()
      if (var10000 != null) {
         val var43: Double = var10000.doubleValue()
         val var54: Locale = Locale.ROOT
         val var36: Array<Any> = new Object[]{MathKt.roundToInt(var43)}
         var67 = java.lang.String.format(var54, "SWP %d", Arrays.copyOf(var36, var36.length))
         c.text(var67, rx, var38, 1.3F * ts, col, DisplayDraw.Align.RIGHT)
         var38 += line
      }

      var10000 = s.getThrottle()
      if (var10000 != null) {
         val var44: Double = var10000.doubleValue()
         val var55: Locale = Locale.ROOT
         val var60: Array<Any> = new Object[]{MathKt.roundToInt(var44 * 100.toDouble())}
         var67 = java.lang.String.format(var55, "THR %d", Arrays.copyOf(var60, var60.length))
         c.text(var67, rx, var38, 1.3F * ts, col, DisplayDraw.Align.RIGHT)
      }

      this.targetCue(c, f, target, wMain, col, ts, CockpitHudPainter.TargetShape.BOX)
      this.alertsBanner(c, alerts, blink, cx, t + h * 0.15F, ts, col, "BREAK", "LOCK")
   }

   private fun paintUsLegacy(
      c: HudCanvas,
      s: FlightDisplayState,
      f: Frame,
      alerts: Alerts,
      target: com.atsuishio.superbwarfare.client.flightdisplay.CockpitHudPainter.TargetCue?,
      blink: Boolean,
      col: Int,
      dim: Int,
      wMain: Float,
      wThin: Float,
      wBold: Float,
      l: Float,
      r: Float,
      t: Float,
      b: Float,
      w: Float,
      h: Float,
      cx: Float,
      bx: Float,
      by: Float,
      fpmX: Float,
      fpmY: Float,
      ts: Float
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.11F, w * 0.56F, wMain, wThin, col, ts, true, true, false)
      pitchLadder$default(this, c, s, f, fpmX, by, w * 0.44F, wMain, wThin, col, ts, false, true, true, 20, false, 16384, null)
      this.gunCross(c, bx, by, 7.5F * ts, wMain, col)
      this.fpmSymbol(c, fpmX, fpmY, 9.0F * ts, wMain, col, true)
      this.bankArc(c, s.getRollRight(), cx, by + h * 0.08F, Math.min(w, h) * 0.29F, wMain, wThin, col, true)
      val tapeY: Float = RangesKt.coerceIn(by, t + h * 0.34F, b - h * 0.34F)
      this.verticalTape(
         c, s.getSpeedKmh(), l + w * 0.15F, tapeY, h * 0.42F, 10.0, 50.0, 1.4F * ts, false, wMain, wThin, col, ts, CockpitHudPainter.TapeBox.CLOSED
      )
      this.verticalTape(
         c, s.getAltitude() * 10.0, r - w * 0.15F, tapeY, h * 0.42F, 100.0, 500.0, 0.14F * ts, true, wMain, wThin, col, ts, CockpitHudPainter.TapeBox.CLOSED
      )
      val lx: Float = l + w * 0.05F
      val rx: Float = r - w * 0.05F
      val line: Float = 18.0F * ts
      var var38: Float = tapeY + h * 0.25F
      var var10000: java.lang.Double = s.getMach()
      if (var10000 != null) {
         val it: Double = var10000.doubleValue()
         val var34: Locale = Locale.ROOT
         val var36: Array<Any> = new Object[]{it}
         val var10001: java.lang.String = java.lang.String.format(var34, "M %.2f", Arrays.copyOf(var36, var36.length))
         c.text(var10001, lx, var38, 1.35F * ts, col, DisplayDraw.Align.LEFT)
         var38 += line
      }

      var10000 = s.getLiftG()
      if (var10000 != null) {
         val var41: Double = var10000.doubleValue()
         val var52: Locale = Locale.ROOT
         val var59: Array<Any> = new Object[]{var41}
         val var68: java.lang.String = java.lang.String.format(var52, "%.1f G", Arrays.copyOf(var59, var59.length))
         c.text(var68, lx, var38, 1.35F * ts, col, DisplayDraw.Align.LEFT)
         var38 += line
      }

      var10000 = s.getAngleOfAttack()
      if (var10000 != null) {
         val var42: Double = var10000.doubleValue()
         val var53: Locale = Locale.ROOT
         val var60: Array<Any> = new Object[]{var42}
         val var69: java.lang.String = java.lang.String.format(var53, "AOA %.1f", Arrays.copyOf(var60, var60.length))
         c.text(var69, lx, var38, 1.35F * ts, col, DisplayDraw.Align.LEFT)
         var38 += line
      }

      val var64: java.lang.String = this.ammoLabel(s)
      if (var64 != null) {
         c.text("GUN $var64", lx, var38, 1.3F * ts, col, DisplayDraw.Align.LEFT)
      }

      var var39: Float = tapeY + h * 0.25F
      var10000 = s.getRadarAltitude()
      if (var10000 != null) {
         val var45: Double = var10000.doubleValue()
         val var57: Locale = Locale.ROOT
         val var37: Array<Any> = new Object[]{MathKt.roundToInt(var45 * 10.0)}
         val var70: java.lang.String = java.lang.String.format(var57, "R %d", Arrays.copyOf(var37, var37.length))
         c.text(var70, rx, var39, 1.35F * ts, col, DisplayDraw.Align.RIGHT)
         var39 += line
      }

      val var44: Locale = Locale.ROOT
      val var49: Array<Any> = new Object[]{MathKt.roundToInt(s.getVerticalSpeed())}
      val var71: java.lang.String = java.lang.String.format(var44, "%+d VS", Arrays.copyOf(var49, var49.length))
      c.text(var71, rx, var39, 1.3F * ts, col, DisplayDraw.Align.RIGHT)
      var39 = var39 + line
      val var66: java.lang.String
      if (s.getAfterburner()) {
         var66 = "A/B"
      } else {
         var10000 = s.getThrottle()
         var66 = if (var10000 != null) "THR ${MathKt.roundToInt(var10000.doubleValue() * 100.toDouble())}" else null
      }

      if (var66 != null) {
         c.text(var66, rx, var39, 1.3F * ts, col, DisplayDraw.Align.RIGHT)
      }

      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.BOX)
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.16F, ts, col, "BREAK", "LOCK")
   }

   private fun paintUsNavy(
      c: HudCanvas,
      s: FlightDisplayState,
      f: Frame,
      alerts: Alerts,
      target: com.atsuishio.superbwarfare.client.flightdisplay.CockpitHudPainter.TargetCue?,
      blink: Boolean,
      col: Int,
      dim: Int,
      wMain: Float,
      wThin: Float,
      wBold: Float,
      l: Float,
      r: Float,
      t: Float,
      b: Float,
      w: Float,
      h: Float,
      cx: Float,
      bx: Float,
      by: Float,
      fpmX: Float,
      fpmY: Float,
      ts: Float
   ) {
      var var72: Boolean
      label70: {
         this.headingTape(c, s.getHeading(), cx, t + h * 0.11F, w * 0.58F, wMain, wThin, col, ts, true, true, false)
         pitchLadder$default(this, c, s, f, fpmX, by, w * 0.46F, wMain, wThin, col, ts, false, true, true, 20, false, 16384, null)
         this.waterlineW(c, bx, by, 13.0F * ts, wMain, col)
         this.fpmSymbol(c, fpmX, fpmY, 9.0F * ts, wMain, col, true)
         val var10000: java.lang.Double = s.getGear()
         if (!((var10000 ?: 0.0) > 0.2)) {
            val var71: java.lang.Double = s.getAngleOfAttack()
            if (!((var71 ?: 0.0) > 6.5) && !(s.getSpeedKmh() < 160.0)) {
               var72 = false
               break label70
            }
         }

         var72 = true
      }

      if (var72) {
         val boxY: Float = fpmX - 24.0F * ts
         val var73: java.lang.Double = s.getAngleOfAttack()
         val rx: Float = fpmY + RangesKt.coerceIn((float)(((var73 ?: 8.1) - 8.1) * f.getPxPerDeg().toDouble() * 0.6), -36.0F * ts, 36.0F * ts)
         val line: Float = 13.0F * ts
         val ly: Float = 7.0F * ts
         c.line(boxY, rx - line, boxY, rx + line, wMain, col)
         c.line(boxY, rx - line, boxY + ly, rx - line, wMain, col)
         c.line(boxY, rx, boxY + ly * 0.85F, rx, wMain, col)
         c.line(boxY, rx + line, boxY + ly, rx + line, wMain, col)
      }

      this.bankArc(c, s.getRollRight(), cx, by + h * 0.09F, Math.min(w, h) * 0.28F, wMain, wThin, col, true)
      val var38: Float = t + h * 0.34F
      this.digitalBox(c, l + w * 0.13F, t + h * 0.34F, 54.0F * ts, 24.0F * ts, this.fmtInt(s.getSpeedKmh()), wMain, col, 1.7F * ts)
      this.digitalBox(c, r - w * 0.14F, var38, 62.0F * ts, 24.0F * ts, this.fmtInt(s.getAltitude() * 10.0), wMain, col, 1.7F * ts)
      val var39: Float = l + w * 0.06F
      val var40: Float = r - w * 0.06F
      val var41: Float = 19.0F * ts
      var var43: Float = var38 + 30.0F * ts
      val var74: java.lang.Double = s.getAngleOfAttack()
      if (var74 != null) {
         val it: Double = var74.doubleValue()
         val var34: Locale = Locale.ROOT
         val var36: Array<Any> = new Object[]{it}
         val var10001: java.lang.String = java.lang.String.format(var34, "α %.1f", Arrays.copyOf(var36, var36.length))
         c.text(var10001, var39, var43, 1.4F * ts, col, DisplayDraw.Align.LEFT)
         var43 += var41
      }

      val var75: java.lang.Double = s.getMach()
      if (var75 != null) {
         val var46: Double = var75.doubleValue()
         val var57: Locale = Locale.ROOT
         val var66: Array<Any> = new Object[]{var46}
         val var81: java.lang.String = java.lang.String.format(var57, "M %.2f", Arrays.copyOf(var66, var66.length))
         c.text(var81, var39, var43, 1.4F * ts, col, DisplayDraw.Align.LEFT)
         var43 += var41
      }

      val var76: java.lang.Double = s.getLiftG()
      if (var76 != null) {
         val var47: Double = var76.doubleValue()
         val var58: Locale = Locale.ROOT
         val var67: Array<Any> = new Object[]{var47}
         val var82: java.lang.String = java.lang.String.format(var58, "G %.1f", Arrays.copyOf(var67, var67.length))
         c.text(var82, var39, var43, 1.4F * ts, col, DisplayDraw.Align.LEFT)
         var43 += var41
      }

      val var77: java.lang.String = this.ammoLabel(s)
      if (var77 != null) {
         c.text("GUN $var77", var39, var43, 1.35F * ts, col, DisplayDraw.Align.LEFT)
      }

      var var44: Float = var38 + 30.0F * ts
      val var78: java.lang.Double = s.getRadarAltitude()
      if (var78 != null) {
         val var50: Double = var78.doubleValue()
         val var64: Locale = Locale.ROOT
         val var37: Array<Any> = new Object[]{MathKt.roundToInt(var50 * 10.0)}
         val var83: java.lang.String = java.lang.String.format(var64, "%d R", Arrays.copyOf(var37, var37.length))
         c.text(var83, var40, var44, 1.4F * ts, col, DisplayDraw.Align.RIGHT)
         var44 += var41
      }

      val var49: Locale = Locale.ROOT
      val var56: Array<Any> = new Object[]{MathKt.roundToInt(s.getVerticalSpeed())}
      var var84: java.lang.String = java.lang.String.format(var49, "%+d", Arrays.copyOf(var56, var56.length))
      c.text(var84, var40, var44, 1.35F * ts, col, DisplayDraw.Align.RIGHT)
      var44 = var44 + var41
      val var79: java.lang.Double = s.getWingSweepDegrees()
      if (var79 != null) {
         val var52: Double = var79.doubleValue()
         val var65: Locale = Locale.ROOT
         val var70: Array<Any> = new Object[]{MathKt.roundToInt(var52)}
         var84 = java.lang.String.format(var65, "SWP %d°", Arrays.copyOf(var70, var70.length))
         c.text(var84, var40, var44, 1.35F * ts, col, DisplayDraw.Align.RIGHT)
         var44 += var41
      }

      if (s.getAfterburner()) {
         c.text("A/B", var40, var44, 1.35F * ts, col, DisplayDraw.Align.RIGHT)
      } else {
         val var80: java.lang.Double = s.getThrottle()
         if (var80 != null) {
            c.text("THR ${MathKt.roundToInt(var80.doubleValue() * 100.toDouble())}", var40, var44, 1.35F * ts, col, DisplayDraw.Align.RIGHT)
         }
      }

      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.DIAMOND)
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.16F, ts, col, "BREAK", "LOCK")
   }

   private fun paintUs5thGen(
      c: HudCanvas,
      s: FlightDisplayState,
      f: Frame,
      alerts: Alerts,
      target: com.atsuishio.superbwarfare.client.flightdisplay.CockpitHudPainter.TargetCue?,
      blink: Boolean,
      col: Int,
      dim: Int,
      wMain: Float,
      wThin: Float,
      wBold: Float,
      l: Float,
      r: Float,
      t: Float,
      b: Float,
      w: Float,
      h: Float,
      cx: Float,
      bx: Float,
      by: Float,
      fpmX: Float,
      fpmY: Float,
      ts: Float
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.1F, w * 0.62F, wMain, wThin, col, ts, true, false, false)
      pitchLadder$default(this, c, s, f, fpmX, by, w * 0.5F, wMain, wThin, col, ts, false, true, true, 20, false, 16384, null)
      this.gunCross(c, bx, by, 6.5F * ts, wThin, dim)
      this.fpmSymbol(c, fpmX, fpmY, 9.5F * ts, wMain, col, true)
      var var10000: java.lang.Double = s.getThrottle()
      val accelShift: Float = (float)(((var10000 ?: 0.5) - 0.5) * 18.0F * ts)
      val ex: Float = fpmX - 20.0F * ts
      val ey: Float = fpmY - accelShift
      c.line(ex - 6.0F * ts, fpmY - accelShift - 4.5F * ts, ex, fpmY - accelShift, wMain, col)
      c.line(ex - 6.0F * ts, ey + 4.5F * ts, ex, ey, wMain, col)
      val tapeY: Float = RangesKt.coerceIn(by, t + h * 0.34F, b - h * 0.34F)
      this.verticalTape(
         c, s.getSpeedKmh(), l + w * 0.14F, tapeY, h * 0.44F, 10.0, 50.0, 1.4F * ts, false, wMain, wThin, col, ts, CockpitHudPainter.TapeBox.POINTER
      )
      this.verticalTape(
         c, s.getAltitude() * 10.0, r - w * 0.14F, tapeY, h * 0.44F, 100.0, 500.0, 0.14F * ts, true, wMain, wThin, col, ts, CockpitHudPainter.TapeBox.POINTER
      )
      val lx: Float = l + w * 0.05F
      val rx: Float = r - w * 0.05F
      val line: Float = 17.5F * ts
      var var40: Float = tapeY + h * 0.26F
      var10000 = s.getMach()
      if (var10000 != null) {
         val it: Double = var10000.doubleValue()
         val var36: Locale = Locale.ROOT
         val var38: Array<Any> = new Object[]{it}
         val var10001: java.lang.String = java.lang.String.format(var36, "M %.2f", Arrays.copyOf(var38, var38.length))
         c.text(var10001, lx, var40, 1.35F * ts, col, DisplayDraw.Align.LEFT)
         var40 += line
      }

      var10000 = s.getLiftG()
      if (var10000 != null) {
         val var43: Double = var10000.doubleValue()
         val var49: Locale = Locale.ROOT
         val var55: Array<Any> = new Object[]{var43}
         val var63: java.lang.String = java.lang.String.format(var49, "%.1fG", Arrays.copyOf(var55, var55.length))
         c.text(var63, lx, var40, 1.35F * ts, col, DisplayDraw.Align.LEFT)
         var40 += line
      }

      var10000 = s.getAngleOfAttack()
      if (var10000 != null) {
         val var44: Double = var10000.doubleValue()
         val var50: Locale = Locale.ROOT
         val var56: Array<Any> = new Object[]{var44}
         val var64: java.lang.String = java.lang.String.format(var50, "α %.1f", Arrays.copyOf(var56, var56.length))
         c.text(var64, lx, var40, 1.35F * ts, col, DisplayDraw.Align.LEFT)
      }

      var var41: Float = tapeY + h * 0.26F
      var10000 = s.getRadarAltitude()
      if (var10000 != null) {
         val it: Double = var10000.doubleValue()
         val var54: Locale = Locale.ROOT
         val var39: Array<Any> = new Object[]{MathKt.roundToInt(it * 10.0)}
         val var65: java.lang.String = java.lang.String.format(var54, "R %d", Arrays.copyOf(var39, var39.length))
         c.text(var65, rx, var41, 1.35F * ts, col, DisplayDraw.Align.RIGHT)
         var41 += line
      }

      val var66: java.lang.String
      if (s.getAfterburner()) {
         var66 = "AB MAX"
      } else {
         val var67: java.lang.Double = s.getThrottle()
         var66 = "THR ${MathKt.roundToInt((var67 ?: 0.0) * 100.toDouble())}%"
      }

      c.text(var66, rx, var41, 1.3F * ts, col, DisplayDraw.Align.RIGHT)
      var41 = var41 + line
      val var62: java.lang.String = this.ammoLabel(s)
      if (var62 != null) {
         c.text("M61 $var62", rx, var41, 1.3F * ts, col, DisplayDraw.Align.RIGHT)
      }

      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.OCTAGON)
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.16F, ts, col, "MISSILE", "LOCK")
   }

   private fun paintUkEuro(
      c: HudCanvas,
      s: FlightDisplayState,
      f: Frame,
      alerts: Alerts,
      target: com.atsuishio.superbwarfare.client.flightdisplay.CockpitHudPainter.TargetCue?,
      blink: Boolean,
      col: Int,
      dim: Int,
      wMain: Float,
      wThin: Float,
      wBold: Float,
      l: Float,
      r: Float,
      t: Float,
      b: Float,
      w: Float,
      h: Float,
      cx: Float,
      bx: Float,
      by: Float,
      fpmX: Float,
      fpmY: Float,
      ts: Float
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.11F, w * 0.56F, wMain, wThin, col, ts, true, true, false)
      pitchLadder$default(this, c, s, f, fpmX, by, w * 0.45F, wMain, wThin, col, ts, true, true, true, 20, false, 16384, null)
      this.gunCross(c, bx, by, 7.5F * ts, wMain, col)
      this.fpmSymbol(c, fpmX, fpmY, 9.0F * ts, wMain, col, true)
      this.bankArc(c, s.getRollRight(), cx, by + h * 0.09F, Math.min(w, h) * 0.28F, wMain, wThin, col, true)
      val tapeY: Float = RangesKt.coerceIn(by, t + h * 0.34F, b - h * 0.34F)
      this.verticalTape(
         c, s.getSpeedKmh(), l + w * 0.15F, tapeY, h * 0.4F, 10.0, 50.0, 1.4F * ts, false, wMain, wThin, col, ts, CockpitHudPainter.TapeBox.OPEN_BRACKET
      )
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
      )
      val lx: Float = l + w * 0.05F
      val rx: Float = r - w * 0.05F
      val line: Float = 18.0F * ts
      var var37: Float = tapeY + h * 0.25F
      var var10000: java.lang.Double = s.getMach()
      if (var10000 != null) {
         val it: Double = var10000.doubleValue()
         val var33: Locale = Locale.ROOT
         val var35: Array<Any> = new Object[]{it}
         val var10001: java.lang.String = java.lang.String.format(var33, "M %.2f", Arrays.copyOf(var35, var35.length))
         c.text(var10001, lx, var37, 1.35F * ts, col, DisplayDraw.Align.LEFT)
         var37 += line
      }

      var10000 = s.getLiftG()
      if (var10000 != null) {
         val var39: Double = var10000.doubleValue()
         val var44: Locale = Locale.ROOT
         val var52: Array<Any> = new Object[]{var39}
         val var61: java.lang.String = java.lang.String.format(var44, "G %.1f", Arrays.copyOf(var52, var52.length))
         c.text(var61, lx, var37, 1.35F * ts, col, DisplayDraw.Align.LEFT)
         var37 += line
      }

      var10000 = s.getAngleOfAttack()
      if (var10000 != null) {
         val var40: Double = var10000.doubleValue()
         val var45: Locale = Locale.ROOT
         val var53: Array<Any> = new Object[]{var40}
         val var62: java.lang.String = java.lang.String.format(var45, "α %.1f", Arrays.copyOf(var53, var53.length))
         c.text(var62, lx, var37, 1.35F * ts, col, DisplayDraw.Align.LEFT)
      }

      var var38: Float = tapeY + h * 0.25F
      var10000 = s.getRadarAltitude()
      if (var10000 != null) {
         val it: Double = var10000.doubleValue()
         val var50: Locale = Locale.ROOT
         val var36: Array<Any> = new Object[]{MathKt.roundToInt(it * 10.0)}
         val var63: java.lang.String = java.lang.String.format(var50, "RAD %d", Arrays.copyOf(var36, var36.length))
         c.text(var63, rx, var38, 1.3F * ts, col, DisplayDraw.Align.RIGHT)
         var38 += line
      }

      var10000 = s.getWingSweepDegrees()
      if (var10000 != null) {
         val var41: Double = var10000.doubleValue()
         val var51: Locale = Locale.ROOT
         val var56: Array<Any> = new Object[]{MathKt.roundToInt(var41)}
         val var64: java.lang.String = java.lang.String.format(var51, "SWP %d°", Arrays.copyOf(var56, var56.length))
         c.text(var64, rx, var38, 1.3F * ts, col, DisplayDraw.Align.RIGHT)
         var38 += line
      }

      val var65: java.lang.String
      if (s.getAfterburner()) {
         var65 = "REHEAT"
      } else {
         val var66: java.lang.Double = s.getThrottle()
         var65 = "THR ${MathKt.roundToInt((var66 ?: 0.0) * 100.toDouble())}"
      }

      c.text(var65, rx, var38, 1.3F * ts, col, DisplayDraw.Align.RIGHT)
      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.BOX)
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.16F, ts, col, "BREAK", "LOCK")
   }

   private fun paintFrench(
      c: HudCanvas,
      s: FlightDisplayState,
      f: Frame,
      alerts: Alerts,
      target: com.atsuishio.superbwarfare.client.flightdisplay.CockpitHudPainter.TargetCue?,
      blink: Boolean,
      col: Int,
      dim: Int,
      wMain: Float,
      wThin: Float,
      wBold: Float,
      l: Float,
      r: Float,
      t: Float,
      b: Float,
      w: Float,
      h: Float,
      cx: Float,
      bx: Float,
      by: Float,
      fpmX: Float,
      fpmY: Float,
      ts: Float
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.1F, w * 0.56F, wMain, wThin, col, ts, false, true, false)
      pitchLadder$default(this, c, s, f, fpmX, by, w * 0.46F, wMain, wThin, col, ts, false, false, true, 15, false, 16384, null)
      this.gunCross(c, bx, by, 7.0F * ts, wMain, col)
      this.fpmSymbol(c, fpmX, fpmY, 9.0F * ts, wMain, col, true)
      var var10000: java.lang.Double = s.getThrottle()
      val eOff: Float = (float)(((var10000 ?: 0.5) - 0.5) * 16.0F * ts)
      val chX: Float = 24.0F * ts
      val chS: Float = 5.5F * ts
      c.line(fpmX - chX - 5.5F * ts, fpmY - eOff - 5.5F * ts, fpmX - chX, fpmY - eOff, wMain, col)
      c.line(fpmX - chX - chS, fpmY - eOff + chS, fpmX - chX, fpmY - eOff, wMain, col)
      c.line(fpmX + chX + chS, fpmY - eOff - chS, fpmX + chX, fpmY - eOff, wMain, col)
      c.line(fpmX + chX + chS, fpmY - eOff + chS, fpmX + chX, fpmY - eOff, wMain, col)
      val topY: Float = t + h * 0.24F
      c.text(this.fmtInt(s.getSpeedKmh()), l + w * 0.12F, t + h * 0.24F, 2.0F * ts, col, DisplayDraw.Align.LEFT)
      var10000 = s.getMach()
      if (var10000 != null) {
         val botY: Double = var10000.doubleValue()
         val var33: Locale = Locale.ROOT
         val var35: Array<Any> = new Object[]{botY}
         val var10001: java.lang.String = java.lang.String.format(var33, "%.2f", Arrays.copyOf(var35, var35.length))
         c.text(var10001, l + w * 0.12F, topY + 22.0F * ts, 1.45F * ts, col, DisplayDraw.Align.LEFT)
      }

      c.text(this.fmtInt(s.getAltitude() * 10.0), r - w * 0.1F, topY, 2.0F * ts, col, DisplayDraw.Align.RIGHT)
      var10000 = s.getRadarAltitude()
      if (var10000 != null) {
         val var40: Double = var10000.doubleValue()
         val var43: Locale = Locale.ROOT
         val var48: Array<Any> = new Object[]{MathKt.roundToInt(var40 * 10.0)}
         val var59: java.lang.String = java.lang.String.format(var43, "%d H", Arrays.copyOf(var48, var48.length))
         c.text(var59, r - w * 0.1F, topY + 22.0F * ts, 1.4F * ts, col, DisplayDraw.Align.RIGHT)
      }

      val lx: Float = l + w * 0.08F
      val rx: Float = r - w * 0.08F
      val var41: Float = b - h * 0.14F
      val line: Float = 18.0F * ts
      var10000 = s.getAngleOfAttack()
      if (var10000 != null) {
         val var45: Double = var10000.doubleValue()
         val var37: Locale = Locale.ROOT
         val var39: Array<Any> = new Object[]{var45}
         val var60: java.lang.String = java.lang.String.format(var37, "α %.1f", Arrays.copyOf(var39, var39.length))
         c.text(var60, lx, var41 - line, 1.35F * ts, col, DisplayDraw.Align.LEFT)
      }

      var10000 = s.getLiftG()
      if (var10000 != null) {
         val var46: Double = var10000.doubleValue()
         val var51: Locale = Locale.ROOT
         val var53: Array<Any> = new Object[]{var46}
         val var61: java.lang.String = java.lang.String.format(var51, "%.1fG", Arrays.copyOf(var53, var53.length))
         c.text(var61, lx, var41, 1.35F * ts, col, DisplayDraw.Align.LEFT)
      }

      val var58: java.lang.String = this.ammoLabel(s)
      if (var58 != null) {
         c.text("CAN $var58", rx, var41 - line, 1.35F * ts, col, DisplayDraw.Align.RIGHT)
      }

      val var62: java.lang.String
      if (s.getAfterburner()) {
         var62 = "PC"
      } else {
         val var63: java.lang.Double = s.getThrottle()
         var62 = "GAZ ${MathKt.roundToInt((var63 ?: 0.0) * 100.toDouble())}"
      }

      c.text(var62, rx, var41, 1.35F * ts, col, DisplayDraw.Align.RIGHT)
      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.DIAMOND)
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.18F, ts, col, "ALERTE", "TIR")
   }

   private fun paintSwedish(
      c: HudCanvas,
      s: FlightDisplayState,
      f: Frame,
      alerts: Alerts,
      target: com.atsuishio.superbwarfare.client.flightdisplay.CockpitHudPainter.TargetCue?,
      blink: Boolean,
      col: Int,
      dim: Int,
      wMain: Float,
      wThin: Float,
      wBold: Float,
      l: Float,
      r: Float,
      t: Float,
      b: Float,
      w: Float,
      h: Float,
      cx: Float,
      bx: Float,
      by: Float,
      fpmX: Float,
      fpmY: Float,
      ts: Float
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.11F, w * 0.54F, wMain, wThin, col, ts, false, true, false)
      val poleX: Float = r - w * 0.14F
      val poleTop: Float = t + h * 0.24F
      val poleBot: Float = b - h * 0.24F
      c.line(poleX, poleTop, poleX, b - h * 0.24F, wMain, col)

      for (int i = -3; i < 4; i++) {
         c.line(
            poleX - (if (midY == 0) 15.0F * ts else 8.0F * ts),
            (poleTop + poleBot) / 2.0F + midY.toFloat() * (poleBot - poleTop) / 7.0F,
            poleX,
            (poleTop + poleBot) / 2.0F + midY.toFloat() * (poleBot - poleTop) / 7.0F,
            if (midY == 0) wBold else wThin,
            col
         )
      }

      val var39: Float = (poleTop + poleBot) / 2.0F
      c.tri(
         poleX + 2.0F,
         (poleTop + poleBot) / 2.0F,
         poleX + 11.0F * ts,
         (poleTop + poleBot) / 2.0F - 5.0F * ts,
         poleX + 11.0F * ts,
         (poleTop + poleBot) / 2.0F + 5.0F * ts,
         col
      )
      c.text(this.fmtInt(s.getAltitude() * 10.0), poleX - 18.0F * ts, var39, 1.65F * ts, col, DisplayDraw.Align.RIGHT)
      this.pitchLadder(c, s, f, fpmX, by, w * 0.42F, wMain, wThin, col, ts, false, false, false, 15, true)
      c.disc(fpmX, fpmY, 3.8F * ts, 0.0F, col, 16)
      c.line(fpmX - 18.0F * ts, fpmY + 2.0F * ts, fpmX - 7.0F * ts, fpmY, wBold, col)
      c.line(fpmX + 7.0F * ts, fpmY, fpmX + 18.0F * ts, fpmY + 2.0F * ts, wBold, col)
      c.line(fpmX, fpmY - 6.0F * ts, fpmX, fpmY - 14.0F * ts, wMain, col)
      c.disc(bx, by, 2.5F * ts, 0.0F, dim, 12)
      val var40: Float = l + w * 0.1F
      val var41: Float = 19.0F * ts
      c.text(this.fmtInt(s.getSpeedKmh()), var40, var39, 1.85F * ts, col, DisplayDraw.Align.LEFT)
      var var42: Float = var39 + 28.0F * ts
      var var10000: java.lang.Double = s.getMach()
      if (var10000 != null) {
         val it: Double = var10000.doubleValue()
         val var36: Locale = Locale.ROOT
         val var38: Array<Any> = new Object[]{it}
         val var10001: java.lang.String = java.lang.String.format(var36, "M%.2f", Arrays.copyOf(var38, var38.length))
         c.text(var10001, var40, var42, 1.35F * ts, col, DisplayDraw.Align.LEFT)
         var42 += var41
      }

      var10000 = s.getLiftG()
      if (var10000 != null) {
         val var43: Double = var10000.doubleValue()
         val var47: Locale = Locale.ROOT
         val var51: Array<Any> = new Object[]{var43}
         val var55: java.lang.String = java.lang.String.format(var47, "G%.1f", Arrays.copyOf(var51, var51.length))
         c.text(var55, var40, var42, 1.35F * ts, col, DisplayDraw.Align.LEFT)
         var42 += var41
      }

      var10000 = s.getAngleOfAttack()
      if (var10000 != null) {
         val var44: Double = var10000.doubleValue()
         val var48: Locale = Locale.ROOT
         val var52: Array<Any> = new Object[]{var44}
         val var56: java.lang.String = java.lang.String.format(var48, "α%.1f", Arrays.copyOf(var52, var52.length))
         c.text(var56, var40, var42, 1.35F * ts, col, DisplayDraw.Align.LEFT)
      }

      val var57: java.lang.String
      if (s.getAfterburner()) {
         var57 = "EBK"
      } else {
         val var58: java.lang.Double = s.getThrottle()
         var57 = "THR ${MathKt.roundToInt((var58 ?: 0.0) * 100.toDouble())}"
      }

      c.text(var57, poleX, poleBot + 18.0F * ts, 1.3F * ts, col, DisplayDraw.Align.RIGHT)
      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.CIRCLE)
      this.alertsBanner(c, alerts, blink, cx, b - h * 0.14F, ts, col, "VARN", "LÅS")
   }

   private fun paintRuIls31(
      c: HudCanvas,
      s: FlightDisplayState,
      f: Frame,
      alerts: Alerts,
      target: com.atsuishio.superbwarfare.client.flightdisplay.CockpitHudPainter.TargetCue?,
      blink: Boolean,
      col: Int,
      dim: Int,
      wMain: Float,
      wThin: Float,
      wBold: Float,
      l: Float,
      r: Float,
      t: Float,
      b: Float,
      w: Float,
      h: Float,
      cx: Float,
      cy: Float,
      bx: Float,
      by: Float,
      ts: Float
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.11F, w * 0.56F, wMain, wThin, col, ts, false, true, false)
      val topY: Float = t + h * 0.22F
      val lx: Float = l + w * 0.15F
      val rx: Float = r - w * 0.15F
      this.digitalBox(c, lx, topY, 58.0F * ts, 24.0F * ts, this.fmtInt(s.getSpeedKmh()), wMain, col, 1.65F * ts)
      var var10000: java.lang.Double = s.getMach()
      if (var10000 != null) {
         val it: Double = var10000.doubleValue()
         val horSpan: Locale = Locale.ROOT
         val pitchOff: Array<Any> = new Object[]{it}
         val var10001: java.lang.String = java.lang.String.format(horSpan, "M %.2f", Arrays.copyOf(pitchOff, pitchOff.length))
         c.text(var10001, lx - 28.0F * ts, topY + 22.0F * ts, 1.3F * ts, col, DisplayDraw.Align.LEFT)
      }

      this.digitalBox(c, rx, topY, 62.0F * ts, 24.0F * ts, this.fmtInt(s.getAltitude() * 10.0), wMain, col, 1.65F * ts)
      val var62: Locale = Locale.ROOT
      val var64: Array<Any> = new Object[]{MathKt.roundToInt(s.getVerticalSpeed())}
      val var91: java.lang.String = java.lang.String.format(var62, "%+d", Arrays.copyOf(var64, var64.length))
      c.text(var91, rx + 30.0F * ts, topY + 22.0F * ts, 1.3F * ts, col, DisplayDraw.Align.RIGHT)
      this.russianBird(c, bx, by, 18.0F * ts, wBold, col)
      val rollRad: Double = Math.toRadians(f.ladderRotationDegrees(s.getRollRight()))
      val var63: Float = Math.cos(rollRad).toFloat()
      val var65: Float = Math.sin(rollRad).toFloat()
      val var66: Float = w * 0.26F
      val var67: Float = 24.0F * ts
      val var68: Float = RangesKt.coerceIn((float)(s.getPitchUp() * f.getPxPerDeg().toDouble()), -h * 0.25F, h * 0.25F)
      val var34: Pair = paintRuIls31$rotPt(bx, var63, var65, by, -var66, var68)
      val hl0: Float = (var34.component1() as java.lang.Number).floatValue()
      val hl1: Float = (var34.component2() as java.lang.Number).floatValue()
      val var37: Pair = paintRuIls31$rotPt(bx, var63, var65, by, -var67, var68)
      val hl2: Float = (var37.component1() as java.lang.Number).floatValue()
      val hl3: Float = (var37.component2() as java.lang.Number).floatValue()
      val var40: Pair = paintRuIls31$rotPt(bx, var63, var65, by, var67, var68)
      val hr0: Float = (var40.component1() as java.lang.Number).floatValue()
      val hr1: Float = (var40.component2() as java.lang.Number).floatValue()
      val var43: Pair = paintRuIls31$rotPt(bx, var63, var65, by, var66, var68)
      val hr2: Float = (var43.component1() as java.lang.Number).floatValue()
      val hr3: Float = (var43.component2() as java.lang.Number).floatValue()
      c.line(hl0, hl1, hl2, hl3, wMain, col)
      c.line(hr0, hr1, hr2, hr3, wMain, col)
      val psX: Float = r - w * 0.14F
      c.line(r - w * 0.14F, by - h * 0.14F, r - w * 0.14F, by + h * 0.16F, wThin, col)

      val blx: IntArray
      for (int deg : blx) {
         c.line(
            psX - (if (line == 0) 14.0F * ts else 8.0F * ts),
            by + h * 0.01F - line.toFloat() / 30.0F * (h * 0.14F),
            psX,
            by + h * 0.01F - line.toFloat() / 30.0F * (h * 0.14F),
            if (line == 0) wMain else wThin,
            col
         )
      }

      val var69: Float = by + h * 0.01F - (float)(RangesKt.coerceIn(s.getPitchUp(), -30.0, 30.0) / 30.0) * (h * 0.14F)
      c.tri(psX + 2.0F, var69, psX + 10.0F * ts, var69 - 4.5F * ts, psX + 10.0F * ts, var69 + 4.5F * ts, col)
      this.bankArc(c, s.getRollRight(), bx, by + h * 0.04F, Math.min(w, h) * 0.27F, wMain, wThin, col, true)
      val var71: Float = l + w * 0.06F
      val var72: Float = b - h * 0.12F
      val var73: Float = 17.5F * ts
      var10000 = s.getAngleOfAttack()
      if (var10000 != null) {
         val it: Double = var10000.doubleValue()
         val var58: Locale = Locale.ROOT
         val var60: Array<Any> = new Object[]{it}
         val var104: java.lang.String = java.lang.String.format(var58, "УА %.0f", Arrays.copyOf(var60, var60.length))
         c.text(var104, var71, var72 - var73 * 2.0F, 1.3F * ts, col, DisplayDraw.Align.LEFT)
      }

      var10000 = s.getLiftG()
      if (var10000 != null) {
         val var75: Double = var10000.doubleValue()
         val var80: Locale = Locale.ROOT
         val var86: Array<Any> = new Object[]{var75}
         val var105: java.lang.String = java.lang.String.format(var80, "ny %.1f", Arrays.copyOf(var86, var86.length))
         c.text(var105, var71, var72 - var73, 1.3F * ts, col, DisplayDraw.Align.LEFT)
      }

      val var96: java.lang.String
      if (s.getAfterburner()) {
         var96 = "Ф  100"
      } else {
         var10000 = s.getThrottle()
         var96 = "ОБ ${MathKt.roundToInt((var10000 ?: 0.0) * 100.toDouble())}"
      }

      c.text(var96, var71, var72, 1.3F * ts, col, DisplayDraw.Align.LEFT)
      var10000 = s.getRadarAltitude()
      if (var10000 != null) {
         val it: Double = var10000.doubleValue()
         if (it < 150.0) {
            val var84: Locale = Locale.ROOT
            val var61: Array<Any> = new Object[]{MathKt.roundToInt(it * 10.0)}
            val var106: java.lang.String = java.lang.String.format(var84, "РВ %d", Arrays.copyOf(var61, var61.length))
            c.text(var106, r - w * 0.06F, var72 - var73 * 2.0F, 1.3F * ts, col, DisplayDraw.Align.RIGHT)
         }
      }

      var10000 = s.getWingSweepDegrees()
      if (var10000 != null) {
         val var76: Double = var10000.doubleValue()
         val var85: Locale = Locale.ROOT
         val var89: Array<Any> = new Object[]{MathKt.roundToInt(var76)}
         val var107: java.lang.String = java.lang.String.format(var85, "КР %d°", Arrays.copyOf(var89, var89.length))
         c.text(var107, r - w * 0.06F, var72 - var73, 1.3F * ts, col, DisplayDraw.Align.RIGHT)
      }

      val var102: java.lang.String = this.ammoLabel(s)
      if (var102 != null) {
         c.text("БП $var102", r - w * 0.06F, var72, 1.3F * ts, col, DisplayDraw.Align.RIGHT)
      }

      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.CIRCLE)
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.14F, ts, col, "АТАКА", "ПР")
   }

   private fun paintRuIksh(
      c: HudCanvas,
      s: FlightDisplayState,
      f: Frame,
      alerts: Alerts,
      target: com.atsuishio.superbwarfare.client.flightdisplay.CockpitHudPainter.TargetCue?,
      blink: Boolean,
      col: Int,
      dim: Int,
      wMain: Float,
      wThin: Float,
      wBold: Float,
      l: Float,
      r: Float,
      t: Float,
      b: Float,
      w: Float,
      h: Float,
      cx: Float,
      bx: Float,
      by: Float,
      fpmX: Float,
      fpmY: Float,
      ts: Float
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.1F, w * 0.6F, wMain, wThin, col, ts, true, true, false)
      pitchLadder$default(this, c, s, f, fpmX, by, w * 0.48F, wMain, wThin, col, ts, false, true, true, 20, false, 16384, null)
      this.russianBird(c, bx, by, 14.0F * ts, wMain, dim)
      this.fpmSymbol(c, fpmX, fpmY, 8.5F * ts, wMain, col, true)
      this.bankArc(c, s.getRollRight(), cx, by + h * 0.08F, Math.min(w, h) * 0.29F, wMain, wThin, col, true)
      val topY: Float = t + h * 0.25F
      this.digitalBox(c, l + w * 0.14F, t + h * 0.25F, 58.0F * ts, 24.0F * ts, this.fmtInt(s.getSpeedKmh()), wMain, col, 1.65F * ts)
      this.digitalBox(c, r - w * 0.15F, topY, 62.0F * ts, 24.0F * ts, this.fmtInt(s.getAltitude() * 10.0), wMain, col, 1.65F * ts)
      this.vsiMiniBar(c, s.getVerticalSpeed(), r - w * 0.07F, by, h * 0.28F, wMain, wThin, col, ts)
      val lx: Float = l + w * 0.06F
      val rx: Float = r - w * 0.06F
      val botY: Float = b - h * 0.12F
      val line: Float = 17.5F * ts
      var var10000: java.lang.Double = s.getMach()
      if (var10000 != null) {
         val it: Double = var10000.doubleValue()
         val var32: Locale = Locale.ROOT
         val var34: Array<Any> = new Object[]{it}
         val var10001: java.lang.String = java.lang.String.format(var32, "M %.2f", Arrays.copyOf(var34, var34.length))
         c.text(var10001, lx, topY + 24.0F * ts, 1.35F * ts, col, DisplayDraw.Align.LEFT)
      }

      var10000 = s.getAngleOfAttack()
      if (var10000 != null) {
         val var35: Double = var10000.doubleValue()
         val var42: Locale = Locale.ROOT
         val var48: Array<Any> = new Object[]{var35}
         val var55: java.lang.String = java.lang.String.format(var42, "УА %.1f", Arrays.copyOf(var48, var48.length))
         c.text(var55, lx, botY - line * 2.0F, 1.3F * ts, col, DisplayDraw.Align.LEFT)
      }

      var10000 = s.getLiftG()
      if (var10000 != null) {
         val var36: Double = var10000.doubleValue()
         val var43: Locale = Locale.ROOT
         val var49: Array<Any> = new Object[]{var36}
         val var56: java.lang.String = java.lang.String.format(var43, "ny %.1f", Arrays.copyOf(var49, var49.length))
         c.text(var56, lx, botY - line, 1.3F * ts, col, DisplayDraw.Align.LEFT)
      }

      var var57: java.lang.String
      if (s.getAfterburner()) {
         var57 = "Ф MAX"
      } else {
         val var58: java.lang.Double = s.getThrottle()
         var57 = "ОБ ${MathKt.roundToInt((var58 ?: 0.0) * 100.toDouble())}"
      }

      c.text(var57, lx, botY, 1.3F * ts, col, DisplayDraw.Align.LEFT)
      var10000 = s.getRadarAltitude()
      if (var10000 != null) {
         val var37: Double = var10000.doubleValue()
         val var44: Locale = Locale.ROOT
         val var50: Array<Any> = new Object[]{MathKt.roundToInt(var37 * 10.0)}
         var57 = java.lang.String.format(var44, "РВ %d", Arrays.copyOf(var50, var50.length))
         c.text(var57, rx, botY - line, 1.3F * ts, col, DisplayDraw.Align.RIGHT)
      }

      val var54: java.lang.String = this.ammoLabel(s)
      if (var54 != null) {
         c.text("БП $var54", rx, botY, 1.3F * ts, col, DisplayDraw.Align.RIGHT)
      }

      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.CIRCLE)
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.16F, ts, col, "АТАКА", "ПР")
   }

   private fun paintCnModern(
      c: HudCanvas,
      s: FlightDisplayState,
      f: Frame,
      alerts: Alerts,
      target: com.atsuishio.superbwarfare.client.flightdisplay.CockpitHudPainter.TargetCue?,
      blink: Boolean,
      col: Int,
      dim: Int,
      wMain: Float,
      wThin: Float,
      wBold: Float,
      l: Float,
      r: Float,
      t: Float,
      b: Float,
      w: Float,
      h: Float,
      cx: Float,
      bx: Float,
      by: Float,
      fpmX: Float,
      fpmY: Float,
      ts: Float
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.11F, w * 0.58F, wMain, wThin, col, ts, true, true, false)
      pitchLadder$default(this, c, s, f, fpmX, by, w * 0.45F, wMain, wThin, col, ts, true, true, true, 20, false, 16384, null)
      this.gunCross(c, bx, by, 7.0F * ts, wMain, col)
      this.fpmSymbol(c, fpmX, fpmY, 9.0F * ts, wMain, col, true)
      this.bankArc(c, s.getRollRight(), cx, by + h * 0.09F, Math.min(w, h) * 0.28F, wMain, wThin, col, true)
      val tapeY: Float = RangesKt.coerceIn(by, t + h * 0.34F, b - h * 0.34F)
      this.verticalTape(
         c, s.getSpeedKmh(), l + w * 0.15F, tapeY, h * 0.4F, 10.0, 50.0, 1.4F * ts, false, wMain, wThin, col, ts, CockpitHudPainter.TapeBox.POINTER
      )
      this.verticalTape(
         c, s.getAltitude() * 10.0, r - w * 0.15F, tapeY, h * 0.4F, 100.0, 500.0, 0.14F * ts, true, wMain, wThin, col, ts, CockpitHudPainter.TapeBox.POINTER
      )
      val lx: Float = l + w * 0.05F
      val rx: Float = r - w * 0.05F
      val line: Float = 18.0F * ts
      var var37: Float = tapeY + h * 0.25F
      var var10000: java.lang.Double = s.getMach()
      if (var10000 != null) {
         val it: Double = var10000.doubleValue()
         val var33: Locale = Locale.ROOT
         val var35: Array<Any> = new Object[]{it}
         val var10001: java.lang.String = java.lang.String.format(var33, "M %.2f", Arrays.copyOf(var35, var35.length))
         c.text(var10001, lx, var37, 1.35F * ts, col, DisplayDraw.Align.LEFT)
         var37 += line
      }

      var10000 = s.getLiftG()
      if (var10000 != null) {
         val var40: Double = var10000.doubleValue()
         val var46: Locale = Locale.ROOT
         val var52: Array<Any> = new Object[]{var40}
         val var59: java.lang.String = java.lang.String.format(var46, "G %.1f", Arrays.copyOf(var52, var52.length))
         c.text(var59, lx, var37, 1.35F * ts, col, DisplayDraw.Align.LEFT)
         var37 += line
      }

      var10000 = s.getAngleOfAttack()
      if (var10000 != null) {
         val var41: Double = var10000.doubleValue()
         val var47: Locale = Locale.ROOT
         val var53: Array<Any> = new Object[]{var41}
         val var60: java.lang.String = java.lang.String.format(var47, "α %.1f", Arrays.copyOf(var53, var53.length))
         c.text(var60, lx, var37, 1.35F * ts, col, DisplayDraw.Align.LEFT)
      }

      var var38: Float = tapeY + h * 0.25F
      var10000 = s.getRadarAltitude()
      if (var10000 != null) {
         val it: Double = var10000.doubleValue()
         val var51: Locale = Locale.ROOT
         val var36: Array<Any> = new Object[]{MathKt.roundToInt(it * 10.0)}
         val var61: java.lang.String = java.lang.String.format(var51, "R %d", Arrays.copyOf(var36, var36.length))
         c.text(var61, rx, var38, 1.35F * ts, col, DisplayDraw.Align.RIGHT)
         var38 += line
      }

      val var62: java.lang.String
      if (s.getAfterburner()) {
         var62 = "A/B"
      } else {
         val var63: java.lang.Double = s.getThrottle()
         var62 = "THR ${MathKt.roundToInt((var63 ?: 0.0) * 100.toDouble())}"
      }

      c.text(var62, rx, var38, 1.3F * ts, col, DisplayDraw.Align.RIGHT)
      var38 = var38 + line
      val var58: java.lang.String = this.ammoLabel(s)
      if (var58 != null) {
         c.text("GUN $var58", rx, var38, 1.3F * ts, col, DisplayDraw.Align.RIGHT)
      }

      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.DIAMOND)
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.16F, ts, col, "WARN", "LOCK")
   }

   private fun paintHeliUs(
      c: HudCanvas,
      s: FlightDisplayState,
      f: Frame,
      alerts: Alerts,
      target: com.atsuishio.superbwarfare.client.flightdisplay.CockpitHudPainter.TargetCue?,
      blink: Boolean,
      col: Int,
      dim: Int,
      wMain: Float,
      wThin: Float,
      wBold: Float,
      l: Float,
      r: Float,
      t: Float,
      b: Float,
      w: Float,
      h: Float,
      cx: Float,
      bx: Float,
      by: Float,
      ts: Float
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.11F, w * 0.58F, wMain, wThin, col, ts, true, true, false)
      pitchLadder$default(this, c, s, f, bx, by, w * 0.4F, wMain, wThin, col, ts, false, false, false, 10, false, 16384, null)
      val g0: Float = 7.0F * ts
      val g1: Float = 18.0F * ts
      c.line(bx - 18.0F * ts, by, bx - g0, by, wBold, col)
      c.line(bx + g0, by, bx + g1, by, wBold, col)
      c.line(bx, by - g1, bx, by - g0, wBold, col)
      c.line(bx, by + g0, bx, by + g1, wBold, col)
      this.hoverVelocityVector(c, s, bx, by, Math.min(w, h) * 0.22F, wBold, col, ts)
      val var10000: java.lang.Double = s.getTorque()
      val var32: Double
      if (var10000 != null) {
         var32 = var10000
      } else {
         val var33: java.lang.Double = s.getThrottle()
         var32 = var33 ?: 0.0
      }

      val trqPct: Int = RangesKt.coerceIn(MathKt.roundToInt(var32 * 100.0), 0, 125)
      val lx: Float = l + w * 0.14F
      this.digitalBox(c, l + w * 0.14F, by - h * 0.1F, 52.0F * ts, 24.0F * ts, "$trqPct%", wMain, col, 1.55F * ts)
      c.text("TRQ", lx, by - h * 0.1F - 20.0F * ts, 1.25F * ts, col, DisplayDraw.Align.CENTER)
      val ralt: Locale = Locale.ROOT
      val rx: Array<Any> = new Object[]{MathKt.roundToInt(s.getSpeedKmh())}
      val var10001: java.lang.String = java.lang.String.format(ralt, "%d KM", Arrays.copyOf(rx, rx.length))
      c.text(var10001, lx, by + h * 0.12F, 1.45F * ts, col, DisplayDraw.Align.CENTER)
      var var34: java.lang.Double = s.getRotorRpm()
      c.text(
         "NR ${RangesKt.coerceIn(MathKt.roundToInt((var34 ?: (if (s.getEngineRunning()) 1.0 else 0.0)) * 100.0), 0, 125)}%",
         lx,
         b - h * 0.12F,
         1.3F * ts,
         col,
         DisplayDraw.Align.CENTER
      )
      var34 = s.getRadarAltitude()
      val var30: Double = RangesKt.coerceAtLeast(var34 ?: s.getAltitude(), 0.0)
      val var31: Float = r - w * 0.13F
      this.digitalBox(c, r - w * 0.13F, by - h * 0.1F, 54.0F * ts, 24.0F * ts, this.fmtInt(var30 * 10.0), wMain, col, 1.55F * ts)
      c.text("R-ALT", var31, by - h * 0.1F - 20.0F * ts, 1.2F * ts, col, DisplayDraw.Align.CENTER)
      this.vsiMiniBar(c, s.getVerticalSpeed(), r - w * 0.06F, by + h * 0.08F, h * 0.28F, wMain, wThin, col, ts)
      if (s.getHoverMode()) {
         c.text("HVR", var31, b - h * 0.12F, 1.4F * ts, col, DisplayDraw.Align.CENTER)
      }

      this.slipBall(c, s, cx, b - h * 0.11F, w * 0.24F, wMain, col, ts)
      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.BOX)
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.19F, ts, col, "MSL WARN", "LOCK")
   }

   private fun paintHeliRu(
      c: HudCanvas,
      s: FlightDisplayState,
      f: Frame,
      alerts: Alerts,
      target: com.atsuishio.superbwarfare.client.flightdisplay.CockpitHudPainter.TargetCue?,
      blink: Boolean,
      col: Int,
      dim: Int,
      wMain: Float,
      wThin: Float,
      wBold: Float,
      l: Float,
      r: Float,
      t: Float,
      b: Float,
      w: Float,
      h: Float,
      cx: Float,
      bx: Float,
      by: Float,
      ts: Float
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.11F, w * 0.56F, wMain, wThin, col, ts, false, true, false)
      pitchLadder$default(this, c, s, f, bx, by, w * 0.38F, wMain, wThin, col, ts, false, false, false, 10, false, 16384, null)
      this.russianBird(c, bx, by, 16.0F * ts, wBold, col)
      this.hoverVelocityVector(c, s, bx, by, Math.min(w, h) * 0.22F, wMain, col, ts)
      val lx: Float = l + w * 0.14F
      val rx: Float = r - w * 0.14F
      val topY: Float = t + h * 0.24F
      val line: Float = 19.0F * ts
      this.digitalBox(c, lx, topY, 54.0F * ts, 24.0F * ts, this.fmtInt(s.getSpeedKmh()), wMain, col, 1.6F * ts)
      val var10000: java.lang.Double = s.getTorque()
      val var30: Double
      if (var10000 != null) {
         var30 = var10000
      } else {
         val var31: java.lang.Double = s.getThrottle()
         var30 = var31 ?: 0.0
      }

      val collPct: Int = RangesKt.coerceIn(MathKt.roundToInt(var30 * 100.0), 0, 125)
      var var32: java.lang.Double = s.getRotorRpm()
      val nrPct: Int = RangesKt.coerceIn(MathKt.roundToInt((var32 ?: (if (s.getEngineRunning()) 1.0 else 0.0)) * 100.0), 0, 125)
      c.text("ОШ $collPct%", lx - 24.0F * ts, topY + 26.0F * ts, 1.3F * ts, col, DisplayDraw.Align.LEFT)
      c.text("НВ $nrPct%", lx - 24.0F * ts, topY + 26.0F * ts + line, 1.3F * ts, col, DisplayDraw.Align.LEFT)
      var32 = s.getRadarAltitude()
      this.digitalBox(c, rx, topY, 58.0F * ts, 24.0F * ts, this.fmtInt(RangesKt.coerceAtLeast(var32 ?: s.getAltitude(), 0.0) * 10.0), wMain, col, 1.6F * ts)
      c.text("РВ", rx + 26.0F * ts, topY - 18.0F * ts, 1.25F * ts, col, DisplayDraw.Align.RIGHT)
      this.vsiMiniBar(c, s.getVerticalSpeed(), r - w * 0.06F, by + h * 0.06F, h * 0.28F, wMain, wThin, col, ts)
      if (s.getHoverMode()) {
         c.text("ВИС", rx, b - h * 0.12F, 1.35F * ts, col, DisplayDraw.Align.CENTER)
      }

      this.slipBall(c, s, cx, b - h * 0.11F, w * 0.22F, wMain, col, ts)
      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.CIRCLE)
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.19F, ts, col, "АТАКА", "ПР")
   }

   private fun paintHeliEu(
      c: HudCanvas,
      s: FlightDisplayState,
      f: Frame,
      alerts: Alerts,
      target: com.atsuishio.superbwarfare.client.flightdisplay.CockpitHudPainter.TargetCue?,
      blink: Boolean,
      col: Int,
      dim: Int,
      wMain: Float,
      wThin: Float,
      wBold: Float,
      l: Float,
      r: Float,
      t: Float,
      b: Float,
      w: Float,
      h: Float,
      cx: Float,
      bx: Float,
      by: Float,
      ts: Float
   ) {
      this.headingTape(c, s.getHeading(), cx, t + h * 0.11F, w * 0.56F, wMain, wThin, col, ts, true, true, false)
      pitchLadder$default(this, c, s, f, bx, by, w * 0.4F, wMain, wThin, col, ts, true, false, false, 10, false, 16384, null)
      c.ring(bx, by, 11.0F * ts, wThin, col, 32)
      this.gunCross(c, bx, by, 16.0F * ts, wMain, col)
      this.hoverVelocityVector(c, s, bx, by, Math.min(w, h) * 0.22F, wBold, col, ts)
      val lx: Float = l + w * 0.13F
      val rx: Float = r - w * 0.13F
      val var10000: java.lang.Double = s.getTorque()
      val var28: Double
      if (var10000 != null) {
         var28 = var10000
      } else {
         val var29: java.lang.Double = s.getThrottle()
         var28 = var29 ?: 0.0
      }

      val trqPct: Int = RangesKt.coerceIn(MathKt.roundToInt(var28 * 100.0), 0, 125)
      var var30: java.lang.Double = s.getRotorRpm()
      val nrPct: Int = RangesKt.coerceIn(MathKt.roundToInt((var30 ?: (if (s.getEngineRunning()) 1.0 else 0.0)) * 100.0), 0, 125)
      c.text("TRQ $trqPct%", lx, by - h * 0.12F, 1.35F * ts, col, DisplayDraw.Align.CENTER)
      c.text("SPD ${MathKt.roundToInt(s.getSpeedKmh())}", lx, by + h * 0.08F, 1.45F * ts, col, DisplayDraw.Align.CENTER)
      c.text("NR $nrPct%", lx, b - h * 0.12F, 1.3F * ts, col, DisplayDraw.Align.CENTER)
      var30 = s.getRadarAltitude()
      c.text("R ${this.fmtInt(RangesKt.coerceAtLeast(var30 ?: s.getAltitude(), 0.0) * 10.0)}", rx, by - h * 0.12F, 1.45F * ts, col, DisplayDraw.Align.CENTER)
      this.vsiMiniBar(c, s.getVerticalSpeed(), r - w * 0.06F, by + h * 0.06F, h * 0.28F, wMain, wThin, col, ts)
      if (s.getHoverMode()) {
         c.text("HVR", rx, b - h * 0.12F, 1.35F * ts, col, DisplayDraw.Align.CENTER)
      }

      this.slipBall(c, s, cx, b - h * 0.11F, w * 0.22F, wMain, col, ts)
      this.targetCue(c, f, target, wBold, col, ts, CockpitHudPainter.TargetShape.DIAMOND)
      this.alertsBanner(c, alerts, blink, cx, by + h * 0.19F, ts, col, "BREAK", "LOCK")
   }

   private fun headingTape(
      c: HudCanvas,
      headingDeg: Double,
      cx: Float,
      y: Float,
      spanW: Float,
      wMain: Float,
      wThin: Float,
      col: Int,
      ts: Float,
      boxed: Boolean,
      tensOnly: Boolean,
      ticksUp: Boolean
   ) {
      val half: Float = spanW / 2.0F
      val pxPerDeg: Float = spanW / 34.0F
      val dir: Float = if (ticksUp) -1.0F else 1.0F
      c.line(cx - half, y, cx + half, y, wThin, col)

      for (int deg = (int)(Math.floor((headingDeg - 18.0) / 5.0) * 5.0); deg <= headingDeg + 18.0; deg += 5) {
         val caretY: Float = cx + (float)((deg - headingDeg) * pxPerDeg)
         if (cx + (float)((deg - headingDeg) * pxPerDeg) >= cx - half && cx + (float)((deg - headingDeg) * pxPerDeg) <= cx + half) {
            val hdgInt: Int = (deg % 360 + 360) % 360
            val txt: Boolean = (deg % 360 + 360) % 360 % 10 == 0
            c.line(
               caretY,
               y,
               caretY,
               y + dir * ((if ((deg % 360 + 360) % 360 % 10 == 0) 9.0F else 5.0F) * ts),
               if ((deg % 360 + 360) % 360 % 10 == 0) wMain else wThin,
               col
            )
            if (txt) {
               var var10000: java.lang.String
               switch (norm) {
                  case 0:
                     var10000 = if (tensOnly) "36" else "N"
                     break
                  case 90:
                     var10000 = if (tensOnly) "09" else "E"
                     break
                  case 180:
                     var10000 = if (tensOnly) "18" else "S"
                     break
                  case 270:
                     var10000 = if (tensOnly) "27" else "W"
                     break
                  default:
                     val var25: Locale = Locale.ROOT
                     val var27: Array<Any> = new Object[]{hdgInt / 10}
                     var10000 = java.lang.String.format(var25, "%02d", Arrays.copyOf(var27, var27.length))
               }

               c.text(var10000, caretY, y + dir * (17.0F * ts), 1.25F * ts, col, DisplayDraw.Align.CENTER)
            }
         }
      }

      c.tri(cx, y - dir * 2.0F, cx - 5.5F * ts, y - dir * 2.0F - dir * 8.0F * ts, cx + 5.5F * ts, y - dir * 2.0F - dir * 8.0F * ts, col)
      if (boxed) {
         val var29: Int = (MathKt.roundToInt(headingDeg) % 360 + 360) % 360
         val var31: Locale = Locale.ROOT
         val var32: Array<Any> = new Object[]{if (var29 == 0) 360 else var29}
         val var33: java.lang.String = java.lang.String.format(var31, "%03d", Arrays.copyOf(var32, var32.length))
         this.digitalBox(c, cx, y - dir * 20.0F * ts, 40.0F * ts, 18.0F * ts, var33, wThin, col, 1.3F * ts)
      }
   }

   private fun pitchLadder(
      c: HudCanvas,
      s: FlightDisplayState,
      f: Frame,
      anchorX: Float,
      anchorY: Float,
      maxW: Float,
      wMain: Float,
      wThin: Float,
      col: Int,
      ts: Float,
      slantDive: Boolean,
      bentTips: Boolean,
      showNumerals: Boolean,
      maxSpan: Int,
      swedishDots: Boolean = false
   ) {
      val k: Float = f.getPxPerDeg()
      val rollRad: Double = Math.toRadians(f.ladderRotationDegrees(s.getRollRight()))
      val cr: Float = Math.cos(rollRad).toFloat()
      val sr: Float = Math.sin(rollRad).toFloat()
      val horHalf: Float = RangesKt.coerceAtMost(maxW * 0.45F, (f.getRight() - f.getLeft()) * 0.24F)
      val rungHalf: Float = horHalf * 0.72F
      val gap: Float = RangesKt.coerceAtMost(20.0F * ts, horHalf * 0.72F * 0.45F)
      val clipY: Float = (f.getBottom() - f.getTop()) * 0.36F

      for (int deg = -85; deg <= 85; deg += 5) {
         val dy: Float = (float)((s.getPitchUp() - deg) * k)
         if (Math.abs(dy) <= clipY && Math.abs(deg.toDouble() - s.getPitchUp()) <= maxSpan + 5) {
            if (deg == 0) {
               val sign: Pair = pitchLadder$pt(anchorX, cr, sr, anchorY, -horHalf, dy)
               val slant: Float = (sign.component1() as java.lang.Number).floatValue()
               val tipLen: Float = (sign.component2() as java.lang.Number).floatValue()
               val var30: Pair = pitchLadder$pt(anchorX, cr, sr, anchorY, -gap, dy)
               val lOutX: Float = (var30.component1() as java.lang.Number).floatValue()
               val lOutY: Float = (var30.component2() as java.lang.Number).floatValue()
               val var33: Pair = pitchLadder$pt(anchorX, cr, sr, anchorY, gap, dy)
               val lInX: Float = (var33.component1() as java.lang.Number).floatValue()
               val lInY: Float = (var33.component2() as java.lang.Number).floatValue()
               val var36: Pair = pitchLadder$pt(anchorX, cr, sr, anchorY, horHalf, dy)
               val rInX: Float = (var36.component1() as java.lang.Number).floatValue()
               val rInY: Float = (var36.component2() as java.lang.Number).floatValue()
               c.line(slant, tipLen, lOutX, lOutY, wMain, col)
               c.line(lInX, lInY, rInX, rInY, wMain, col)
            } else {
               val var49: Float = if (deg > 0) 1.0F else -1.0F
               val var50: Float = if (slantDive && deg < 0) RangesKt.coerceAtMost(Math.abs(deg), 35) * 0.28F * ts else 0.0F
               val var51: Float = if (bentTips) 7.0F * ts * var49 else 0.0F
               val var52: Pair = pitchLadder$pt(anchorX, cr, sr, anchorY, -rungHalf, dy - var50)
               val var53: Float = (var52.component1() as java.lang.Number).floatValue()
               val var54: Float = (var52.component2() as java.lang.Number).floatValue()
               val var55: Pair = pitchLadder$pt(anchorX, cr, sr, anchorY, -gap, dy)
               val var56: Float = (var55.component1() as java.lang.Number).floatValue()
               val var57: Float = (var55.component2() as java.lang.Number).floatValue()
               val var58: Pair = pitchLadder$pt(anchorX, cr, sr, anchorY, gap, dy)
               val var59: Float = (var58.component1() as java.lang.Number).floatValue()
               val var60: Float = (var58.component2() as java.lang.Number).floatValue()
               val var39: Pair = pitchLadder$pt(anchorX, cr, sr, anchorY, rungHalf, dy - var50)
               val rOutX: Float = (var39.component1() as java.lang.Number).floatValue()
               val rOutY: Float = (var39.component2() as java.lang.Number).floatValue()
               if (deg > 0) {
                  c.line(var53, var54, var56, var57, wThin, col)
                  c.line(var59, var60, rOutX, rOutY, wThin, col)
               } else {
                  c.dashedLine(var53, var54, var56, var57, wThin, 7.0F * ts, 5.0F * ts, col)
                  c.dashedLine(var59, var60, rOutX, rOutY, wThin, 7.0F * ts, 5.0F * ts, col)
               }

               if (bentTips) {
                  val lbl: Pair = pitchLadder$pt(anchorX, cr, sr, anchorY, -gap, dy + var51)
                  val dlX: Float = (lbl.component1() as java.lang.Number).floatValue()
                  val nlX: Float = (lbl.component2() as java.lang.Number).floatValue()
                  val nlY: Pair = pitchLadder$pt(anchorX, cr, sr, anchorY, gap, dy + var51)
                  val drX: Float = (nlY.component1() as java.lang.Number).floatValue()
                  val nrX: Float = (nlY.component2() as java.lang.Number).floatValue()
                  c.line(var56, var57, dlX, nlX, wThin, col)
                  c.line(var59, var60, drX, nrX, wThin, col)
               }

               if (swedishDots && deg < 0) {
                  val var61: Pair = pitchLadder$pt(anchorX, cr, sr, anchorY, -rungHalf - 7.0F * ts, dy)
                  val var63: Float = (var61.component1() as java.lang.Number).floatValue()
                  val var65: Float = (var61.component2() as java.lang.Number).floatValue()
                  val var67: Pair = pitchLadder$pt(anchorX, cr, sr, anchorY, rungHalf + 7.0F * ts, dy)
                  val var69: Float = (var67.component1() as java.lang.Number).floatValue()
                  val var71: Float = (var67.component2() as java.lang.Number).floatValue()
                  c.disc(var63, var65, 2.5F * ts, 0.0F, col, 10)
                  c.disc(var69, var71, 2.5F * ts, 0.0F, col, 10)
               }

               if (showNumerals && deg % 10 == 0) {
                  val var62: java.lang.String = java.lang.String.valueOf(Math.abs(deg))
                  val var64: Pair = pitchLadder$pt(anchorX, cr, sr, anchorY, -rungHalf - 11.0F * ts, dy - var50)
                  val var66: Float = (var64.component1() as java.lang.Number).floatValue()
                  val var68: Float = (var64.component2() as java.lang.Number).floatValue()
                  val var70: Pair = pitchLadder$pt(anchorX, cr, sr, anchorY, rungHalf + 11.0F * ts, dy - var50)
                  val var72: Float = (var70.component1() as java.lang.Number).floatValue()
                  val nrY: Float = (var70.component2() as java.lang.Number).floatValue()
                  c.text(var62, var66, var68, 1.15F * ts, col, DisplayDraw.Align.CENTER)
                  c.text(var62, var72, nrY, 1.15F * ts, col, DisplayDraw.Align.CENTER)
               }
            }
         }
      }
   }

   private fun verticalTape(
      c: HudCanvas,
      value: Double,
      x: Float,
      y: Float,
      totalH: Float,
      step: Double,
      labelEvery: Double,
      pxPerUnit: Float,
      rightSide: Boolean,
      wMain: Float,
      wThin: Float,
      col: Int,
      ts: Float,
      boxStyle: com.atsuishio.superbwarfare.client.flightdisplay.CockpitHudPainter.TapeBox
   ) {
      val half: Float = totalH / 2.0F
      val dir: Float = if (rightSide) 1.0F else -1.0F
      c.line(x, y - half, x, y + half, wThin, col)

      for (double v = Math.floor((value - half / pxPerUnit) / step) * step; v <= value + half / pxPerUnit; v += step) {
         val bw: Float = y - (float)((v - value) * pxPerUnit)
         if (Math.abs(y - (float)((v - value) * pxPerUnit.toDouble()) - y) > 15.0F * ts
            && Math.abs(y - (float)((v - value) * pxPerUnit.toDouble()) - y) <= half
            && v >= 0.0) {
            val bh: Boolean = Math.abs(v / labelEvery - MathKt.roundToInt(v / labelEvery).toDouble()) < 1.0E-6
            c.line(x, bw, x - dir * ((if (bh) 10.0F else 5.5F) * ts), bw, if (bh) wMain else wThin, col)
            if (bh) {
               c.text(
                  java.lang.String.valueOf(MathKt.roundToInt(v)),
                  x - dir * (14.0F * ts),
                  bw,
                  1.15F * ts,
                  col,
                  if (rightSide) DisplayDraw.Align.RIGHT else DisplayDraw.Align.LEFT
               )
            }
         }
      }

      val var29: Float = 46.0F * ts
      val var30: Float = 21.0F * ts
      val var31: Float = x + dir * (var29 / 2.0F + 4.0F * ts)
      val x0: Float = x + dir * (var29 / 2.0F + 4.0F * ts) - var29 / 2.0F
      val x1: Float = x + dir * (var29 / 2.0F + 4.0F * ts) + var29 / 2.0F
      val y0: Float = y - var30 / 2.0F
      val y1: Float = y + var30 / 2.0F
      switch (CockpitHudPainter.WhenMappings.$EnumSwitchMapping$1[boxStyle.ordinal()]) {
         case 1:
            c.rectOutline(x0, y0, x1, y1, wThin, col)
            break
         case 2:
            c.rectOutline(x0, y0, x1, y1, wThin, col)
            c.tri(x, y, x + dir * 5.0F * ts, y - 4.0F * ts, x + dir * 5.0F * ts, y + 4.0F * ts, col)
            break
         case 3:
            c.line(x0, y0, x1, y0, wMain, col)
            c.line(x0, y1, x1, y1, wMain, col)
            if (rightSide) {
               c.line(x0, y0, x0, y1, wMain, col)
            } else {
               c.line(x1, y0, x1, y1, wMain, col)
            }
            break
         default:
            throw NoWhenBranchMatchedException()
      }

      c.text(this.fmtInt(value), var31, y, 1.45F * ts, col, DisplayDraw.Align.CENTER)
   }

   private fun fpmSymbol(c: HudCanvas, x: Float, y: Float, r: Float, w: Float, col: Int, hasTail: Boolean) {
      c.ring(x, y, r, w, col, 28)
      c.line(x - r * 2.3F, y, x - r, y, w, col)
      c.line(x + r, y, x + r * 2.3F, y, w, col)
      if (hasTail) {
         c.line(x, y - r, x, y - r * 2.0F, w, col)
      }
   }

   private fun waterlineW(c: HudCanvas, x: Float, y: Float, s: Float, w: Float, col: Int) {
      c.line(x - s * 1.4F, y, x - s * 0.65F, y, w, col)
      c.line(x - s * 0.65F, y, x - s * 0.3F, y + s * 0.55F, w, col)
      c.line(x - s * 0.3F, y + s * 0.55F, x, y, w, col)
      c.line(x, y, x + s * 0.3F, y + s * 0.55F, w, col)
      c.line(x + s * 0.3F, y + s * 0.55F, x + s * 0.65F, y, w, col)
      c.line(x + s * 0.65F, y, x + s * 1.4F, y, w, col)
   }

   private fun russianBird(c: HudCanvas, x: Float, y: Float, s: Float, w: Float, col: Int) {
      c.line(x - s * 1.35F, y, x - s * 0.45F, y, w, col)
      c.line(x - s * 0.45F, y, x, y + s * 0.45F, w, col)
      c.line(x, y + s * 0.45F, x + s * 0.45F, y, w, col)
      c.line(x + s * 0.45F, y, x + s * 1.35F, y, w, col)
      c.disc(x, y, w * 0.9F, 0.0F, col, 12)
   }

   private fun gunCross(c: HudCanvas, x: Float, y: Float, r: Float, w: Float, col: Int) {
      val g: Float = r * 0.35F
      c.line(x - r, y, x - r * 0.35F, y, w, col)
      c.line(x + g, y, x + r, y, w, col)
      c.line(x, y - r, x, y - g, w, col)
      c.line(x, y + g, x, y + r, w, col)
   }

   private fun bankArc(c: HudCanvas, rollRight: Double, cx: Float, cy: Float, radius: Float, wMain: Float, wThin: Float, col: Int, bottom: Boolean) {
      val base: Double = if (bottom) 180.0 else 0.0

      val var14: IntArray
      for (int a : var14) {
         c.tick(
            cx,
            cy,
            base + a.toDouble(),
            radius,
            radius + (if (a != 0 && Math.abs(a) != 30 && Math.abs(a) != 60) 6.0F else 10.0F),
            if (a == 0) wMain else wThin,
            col
         )
      }

      val var27: Double = Math.toRadians(base - RangesKt.coerceIn(rollRight, -60.0, 60.0))
      val var28: Float = Math.sin(var27).toFloat()
      val sy: Float = -(Math.cos(var27).toFloat())
      c.tri(
         cx + var28 * (radius - 1.0F),
         cy + sy * (radius - 1.0F),
         cx + var28 * (radius - 10.0F) + -sy * 5.0F,
         cy + sy * (radius - 10.0F) + var28 * 5.0F,
         cx + var28 * (radius - 10.0F) - -sy * 5.0F,
         cy + sy * (radius - 10.0F) - var28 * 5.0F,
         col
      )
   }

   private fun hoverVelocityVector(c: HudCanvas, s: FlightDisplayState, bx: Float, by: Float, maxLen: Float, w: Float, col: Int, ts: Float) {
      var var10000: java.lang.Double = s.getVelRightMps()
      if (var10000 != null) {
         val vx: Double = var10000
         var10000 = s.getVelForwardMps()
         if (var10000 != null) {
            val vz: Double = var10000
            if (!(Math.hypot(vx, vz) < 0.25)) {
               val dx: Float = RangesKt.coerceIn((float)(vx * (double)((float)(maxLen.toDouble() / 20.0))), -maxLen, maxLen)
               val dy: Float = RangesKt.coerceIn((float)(-vz * (double)((float)(maxLen.toDouble() / 20.0))), -maxLen, maxLen)
               c.line(bx, by, bx + dx, by + dy, w, col)
               c.disc(bx + dx, by + dy, 3.8F * ts, 0.0F, col, 14)
            }
         }
      }
   }

   private fun vsiMiniBar(c: HudCanvas, vs: Double, x: Float, cy: Float, totalH: Float, wMain: Float, wThin: Float, col: Int, ts: Float) {
      val half: Float = totalH / 2.0F
      c.line(x, cy - totalH / 2.0F, x, cy + totalH / 2.0F, wThin, col)

      for (int k = -2; k < 3; k++) {
         c.line(
            x - (if (frac == 0) 9.0F else 5.0F) * ts, cy + frac.toFloat() * half / 2.0F, x, cy + frac.toFloat() * half / 2.0F, if (frac == 0) wMain else wThin, col
         )
      }

      c.diamond(x - 6.0F * ts, cy - RangesKt.coerceIn(vs / 15.0, -1.0, 1.0).toFloat() * half, 4.5F * ts, col)
   }

   private fun slipBall(c: HudCanvas, s: FlightDisplayState, cx: Float, y: Float, width: Float, w: Float, col: Int, ts: Float) {
      val half: Float = width / 2.0F
      c.line(cx - width / 2.0F, y, cx + width / 2.0F, y, w * 0.8F, col)
      c.line(cx - 8.0F * ts, y - 7.0F * ts, cx - 8.0F * ts, y + 7.0F * ts, w, col)
      c.line(cx + 8.0F * ts, y - 7.0F * ts, cx + 8.0F * ts, y + 7.0F * ts, w, col)
      val var10000: java.lang.Double = s.getPathRight()
      c.disc(cx + RangesKt.coerceIn.toFloat()((var10000 ?: s.getYawRate() * 0.15) / 18.0, -1.0, 1.0) * (half - 6.0F * ts), y, 5.0F * ts, 0.0F, col, 18)
   }

   private fun targetCue(
      c: HudCanvas,
      f: Frame,
      target: com.atsuishio.superbwarfare.client.flightdisplay.CockpitHudPainter.TargetCue?,
      w: Float,
      col: Int,
      ts: Float,
      shape: com.atsuishio.superbwarfare.client.flightdisplay.CockpitHudPainter.TargetShape
   ) {
      if (target != null) {
         val tx: Float = RangesKt.coerceIn(f.getBoreX() + (float)(target.getAzDeg() * f.getPxPerDeg().toDouble()), f.getLeft() + 20.0F, f.getRight() - 20.0F)
         val ty: Float = RangesKt.coerceIn(f.getBoreY() - (float)(target.getElDeg() * f.getPxPerDeg().toDouble()), f.getTop() + 20.0F, f.getBottom() - 20.0F)
         val r: Float = 13.0F * ts
         switch (CockpitHudPainter.WhenMappings.$EnumSwitchMapping$2[shape.ordinal()]) {
            case 1:
               c.rectOutline(tx - r, ty - r, tx + r, ty + r, w, col)
               break
            case 2:
               c.diamondOutline(tx, ty, r * 1.15F, w, col)
               break
            case 3:
               c.ring(tx, ty, r, w, col, 28)
               c.disc(tx, ty, 2.5F * ts, 0.0F, col, 12)
               break
            case 4:
               val it: Float = r * 0.55F
               c.line(tx - r * 0.55F, ty - r, tx + r * 0.55F, ty - r, w, col)
               c.line(tx + it, ty - r, tx + r, ty - it, w, col)
               c.line(tx + r, ty - it, tx + r, ty + it, w, col)
               c.line(tx + r, ty + it, tx + it, ty + r, w, col)
               c.line(tx + it, ty + r, tx - it, ty + r, w, col)
               c.line(tx - it, ty + r, tx - r, ty + it, w, col)
               c.line(tx - r, ty + it, tx - r, ty - it, w, col)
               c.line(tx - r, ty - it, tx - it, ty - r, w, col)
               break
            default:
               throw NoWhenBranchMatchedException()
         }

         val var10000: java.lang.Double = target.getRangeMeters()
         if (var10000 != null) {
            val var20: Double = var10000.doubleValue()
            val km: Double = var20 / 1000.0
            val var24: java.lang.String
            if (var20 / 1000.0 >= 1.0) {
               val var16: Locale = Locale.ROOT
               val var18: Array<Any> = new Object[]{km}
               var24 = java.lang.String.format(var16, "%.1f", Arrays.copyOf(var18, var18.length))
            } else {
               val var21: Locale = Locale.ROOT
               val var23: Array<Any> = new Object[]{MathKt.roundToInt(var20)}
               var24 = java.lang.String.format(var21, "%dM", Arrays.copyOf(var23, var23.length))
            }

            c.text(var24, tx, ty + r + 11.0F * ts, 1.1F * ts, col, DisplayDraw.Align.CENTER)
         }
      }
   }

   private fun digitalBox(c: HudCanvas, cx: Float, cy: Float, bw: Float, bh: Float, txt: String, w: Float, col: Int, textSize: Float) {
      c.rectOutline(cx - bw / 2.0F, cy - bh / 2.0F, cx + bw / 2.0F, cy + bh / 2.0F, w, col)
      c.text(txt, cx, cy, textSize, col, DisplayDraw.Align.CENTER)
   }

   private fun alertsBanner(c: HudCanvas, alerts: Alerts, blink: Boolean, cx: Float, y: Float, ts: Float, col: Int, launchText: String, lockText: String) {
      if (alerts.getLaunch() && blink) {
         c.text(launchText, cx, y, 2.3F * ts, col, DisplayDraw.Align.CENTER)
      } else if (alerts.getLocked()) {
         c.text(lockText, cx, y, 1.75F * ts, col, DisplayDraw.Align.CENTER)
      }
   }

   private fun ammoLabel(s: FlightDisplayState): String? {
      var var10000: Int = s.getAmmo()
      if (var10000 != null) {
         val it: Int = var10000.intValue()
         var10000 = if (it >= 0 && it != Integer.MAX_VALUE) var10000 else null
         if ((if (it >= 0 && it != Integer.MAX_VALUE) var10000 else null) != null) {
            return var10000.toString()
         }
      }

      return null
   }

   private fun fmtInt(v: Double): String {
      return java.lang.String.valueOf(MathKt.roundToInt(RangesKt.coerceAtLeast(v, 0.0)))
   }

   private fun dimColor(argb: Int, factor: Float): Int {
      return (argb ushr 24 and 255) shl 24 or RangesKt.coerceIn((int)((argb shr 16 and 255).toFloat() * factor), 0, 255) shl 16 or RangesKt.coerceIn(
         (int)((argb shr 8 and 255).toFloat() * factor), 0, 255
      ) shl 8 or RangesKt.coerceIn((int)((argb and 255).toFloat() * factor), 0, 255)
   }

   @JvmStatic
   fun `paintRuIls31$rotPt`(`$bx`: Float, cr: Float, sr: Float, `$by`: Float, dx: Float, dy: Float): Pair<java.lang.Float, java.lang.Float> {
      return TuplesKt.to(`$bx` + dx * cr - dy * sr, `$by` + dx * sr + dy * cr)
   }

   @JvmStatic
   fun `pitchLadder$pt`(`$anchorX`: Float, cr: Float, sr: Float, `$anchorY`: Float, dx: Float, dy: Float): Pair<java.lang.Float, java.lang.Float> {
      return TuplesKt.to(`$anchorX` + dx * cr - dy * sr, `$anchorY` + dx * sr + dy * cr)
   }

   private enum class TapeBox {
      CLOSED,
      POINTER,
      OPEN_BRACKET
      @JvmStatic
      fun getEntries(): EnumEntries<CockpitHudPainter.TapeBox> {
         return $ENTRIES;
      }
   }

   public data class TargetCue(azDeg: Double, elDeg: Double, rangeMeters: Double? = null) {
      public final val azDeg: Double
      public final val elDeg: Double
      public final val rangeMeters: Double?

      init {
         this.azDeg = azDeg
         this.elDeg = elDeg
         this.rangeMeters = rangeMeters
      }

      public operator fun component1(): Double {
         return this.azDeg
      }

      public operator fun component2(): Double {
         return this.elDeg
      }

      public operator fun component3(): Double? {
         return this.rangeMeters
      }

      public fun copy(azDeg: Double = this.azDeg, elDeg: Double = this.elDeg, rangeMeters: Double? = this.rangeMeters): com.atsuishio.superbwarfare.client.flightdisplay.CockpitHudPainter.TargetCue {
         return CockpitHudPainter.TargetCue(azDeg, elDeg, rangeMeters)
      }

      public override fun toString(): String {
         return "TargetCue(azDeg=${this.azDeg}, elDeg=${this.elDeg}, rangeMeters=${this.rangeMeters})"
      }

      public override fun hashCode(): Int {
         return (java.lang.Double.hashCode(this.azDeg) * 31 + java.lang.Double.hashCode(this.elDeg)) * 31
            + (if (this.rangeMeters == null) 0 else this.rangeMeters.hashCode())
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is CockpitHudPainter.TargetCue) {
            return false
         } else {
            val var2: CockpitHudPainter.TargetCue = other as CockpitHudPainter.TargetCue
            if (java.lang.Double.compare(this.azDeg, (other as CockpitHudPainter.TargetCue).azDeg) != 0) {
               return false
            } else if (java.lang.Double.compare(this.elDeg, var2.elDeg) != 0) {
               return false
            } else {
               return this.rangeMeters == var2.rangeMeters
            }
         }
      }
   }

   private enum class TargetShape {
      BOX,
      DIAMOND,
      CIRCLE,
      OCTAGON
      @JvmStatic
      fun getEntries(): EnumEntries<CockpitHudPainter.TargetShape> {
         return $ENTRIES;
      }
   }
}
