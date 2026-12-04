package com.atsuishio.superbwarfare.client.flightdisplay

import com.atsuishio.superbwarfare.client.flightdisplay.HudPainter.Frame
import com.atsuishio.superbwarfare.client.flightdisplay.HudStyleCatalog.GunsightStyle
import net.minecraft.client.gui.GuiGraphics
import org.joml.Quaterniond
import org.joml.Quaterniondc

internal object GunsightPainter {
   private const val TIME_OF_FLIGHT: Double = 0.7
   private const val GRAVITY_DROP: Double = 0.6
   private const val MAX_LEAD: Double = 9.0
   private const val LAG: Double = 0.25
   private const val MIL: Double = 0.0573
   private const val MAX_GAP: Double = 0.2
   private final var lastNanos: Long
   private final val lastPose: Quaterniond = Quaterniond()
   private final var leadRight: Double
   private final var leadUp: Double = -0.6

   public fun paint(
      g: GuiGraphics,
      s: FlightDisplayState,
      f: Frame,
      rgb: Int,
      style: GunsightStyle,
      live: Boolean,
      targetSize: Int = 512,
      logicalSpan: Float = 512.0F,
      locked: Boolean = false
   ) {
      val stroke: HudPainter.StrokeStyle = f.getStrokeStyle()
      val point: Pair = HudPainter.INSTANCE.pointRing$superbwarfare(stroke)
      val baseStroke: Float = stroke.width(3.5F)
      val baseSegs: Int = HudRasterPolicy.INSTANCE.ringSegments((float)(2.8649999999999998 * f.getPxPerDeg().toDouble()), targetSize, logicalSpan)
      val canvas: GuiGraphicsHudCanvas = GuiGraphicsHudCanvas(g)
      paintCanvas$default(this, canvas, s, f, rgb, style, live, targetSize, logicalSpan, locked, point, baseStroke, baseSegs, null, 4096, null)
      canvas.flush()
   }

   public fun paintCanvas(
      c: HudCanvas,
      s: FlightDisplayState,
      f: Frame,
      rgb: Int,
      style: GunsightStyle,
      live: Boolean,
      targetSize: Int = 512,
      logicalSpan: Float = 512.0F,
      locked: Boolean = false,
      pointRing: Pair<Float, Float> = HudPainter.INSTANCE.pointRing$superbwarfare(f.getStrokeStyle()),
      baseStroke: Float = f.getStrokeStyle().width(3.5F),
      baseSegs: Int = HudRasterPolicy.INSTANCE.ringSegments((float)(2.8649999999999998 * f.getPxPerDeg().toDouble()), targetSize, logicalSpan),
      overrideLeadDeg: Pair<Double, Double>? = null
   ) {
      val color: Int = -16777216 or rgb and 16777215
      val dimColor: Int = this.scaleBrightness(-16777216 or rgb and 16777215, 0.58F)
      c.clear(-16777216)
      val stroke: HudPainter.StrokeStyle = f.getStrokeStyle()
      val k: Float = f.getPxPerDeg()
      val bx: Float = f.getBoreX()
      val by: Float = f.getBoreY()
      val wMain: Float = baseStroke
      val wThin: Float = stroke.width(2.3F)
      val wBold: Float = stroke.width(4.8F)
      val pipR: Float = Math.max(stroke.width(8.5F), stroke.guiSize(3.6F, 8.5F)) / 2.0F
      val dotOut: Float = (pointRing.component1() as java.lang.Number).floatValue()
      val dotIn: Float = (pointRing.component2() as java.lang.Number).floatValue()
      var px: Float = bx
      var py: Float = by
      if (style.getGyro()) {
         var var10000: Pair = overrideLeadDeg
         if (overrideLeadDeg == null) {
            var10000 = this.updateGyroLead(s, live)
         }

         val clampR: Float = paintCanvas$mil(k, 52.0)
         px = this.keepOn(
            if (!live && overrideLeadDeg == null) bx else (float)(bx.toDouble() + (var10000.getFirst() as java.lang.Number).doubleValue() * k.toDouble()),
            f.getLeft() + clampR + 4.0F,
            f.getRight() - clampR - 4.0F
         )
         py = this.keepOn(
            if (!live && overrideLeadDeg == null)
               (float)(by.toDouble() + 0.6 * k.toDouble())
               else
               (float)(by.toDouble() - (var10000.getSecond() as java.lang.Number).doubleValue() * k.toDouble()),
            f.getTop() + clampR + 4.0F,
            f.getBottom() - clampR - 4.0F
         )
      }

      switch (GunsightPainter.WhenMappings.$EnumSwitchMapping$0[style.ordinal()]) {
         case 1:
            c.ring(bx, by, paintCanvas$mil(k, 50.0), wBold, color, baseSegs)
            paintCanvas$hollowDot(c, dotOut, dotIn, color, bx, by)
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 8.0), paintCanvas$mil(k, 40.0), baseStroke, color)
            break
         case 2:
         case 3: {
            c.ring(bx, by, paintCanvas$mil(k, 50.0), wBold, color, baseSegs)
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 8.0), paintCanvas$mil(k, 95.0), baseStroke, color)
            val var66: Float = paintCanvas$mil(k, 3.6)

            for (int i = 1; i < 8; i++) {
               val var152: Float = paintCanvas$mil(k, var102.toDouble() * 12.5)
               c.line(bx - var152, by - var66, bx - var152, by + var66, wThin, color)
               c.line(bx + var152, by - var66, bx + var152, by + var66, wThin, color)
               c.line(bx - var66, by - var152, bx + var66, by - var152, wThin, color)
               c.line(bx - var66, by + var152, bx + var66, by + var152, wThin, color)
            }
            break
         }
         case 4:
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 6.0), paintCanvas$mil(k, 18.0), baseStroke, dimColor)
            paintCanvas$solidPipper$default(c, pipR, color, px, py, 0.0F, 32, null)
            diamondRing$default(
               this, c, px, py, paintCanvas$mil(k, 50.0), 8, Math.max(stroke.width(16.0F), stroke.guiSize(5.5F, 16.0F)) / 2.0F, color, 0.0, 128, null
            )
            break
         case 5:
            c.ring(bx, by, paintCanvas$mil(k, 50.0), baseStroke, color, baseSegs)
            val var65: Float = paintCanvas$mil(k, 10.0)
            val var101: Float = paintCanvas$mil(k, 110.0)
            val var151: Float = paintCanvas$mil(k, 78.0)
            val var189: Float = paintCanvas$mil(k, 122.0)
            c.line(bx - var101, by, bx - var65, by, wThin, color)
            c.line(bx + var65, by, bx + var101, by, wThin, color)
            c.line(bx, by - var151, bx, by - var65, wThin, color)
            c.line(bx, by + var65, bx, by + var189, wThin, color)

            val var234: DoubleArray
            for (double m : var234) {
               val d: Float = paintCanvas$mil(k, var253)
               val w: Float = paintCanvas$mil(k, if (var253 != 50.0 && var253 != 100.0) 3.5 else 6.0)
               c.line(bx - d, by - w, bx - d, by + w, wThin, color)
               c.line(bx + d, by - w, bx + d, by + w, wThin, color)
            }

            for (double m : var234) {
               val var257: Float = paintCanvas$mil(k, var254)
               val var258: Float = paintCanvas$mil(k, if (var254 != 50.0 && var254 != 100.0) 4.5 else 8.0)
               c.line(bx - var258, by + var257, bx + var258, by + var257, wThin, color)
            }

            c.line(bx - paintCanvas$mil(k, 4.5), by - paintCanvas$mil(k, 25.0), bx + paintCanvas$mil(k, 4.5), by - paintCanvas$mil(k, 25.0), wThin, color)
            break
         case 6:
            c.ring(bx, by, paintCanvas$mil(k, 50.0), baseStroke, color, baseSegs)
            paintCanvas$hollowDot(c, dotOut, dotIn, color, bx, by)
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 9.0), paintCanvas$mil(k, 46.0), wThin, color)
            val var64: Float = paintCanvas$mil(k, 56.0)
            val var100: Float = paintCanvas$mil(k, 102.0)
            c.line(bx - var100, by, bx - var64, by, wBold, color)
            c.line(bx + var64, by, bx + var100, by, wBold, color)
            c.line(bx, by - var100, bx, by - var64, wBold, color)
            c.line(bx, by + var64, bx, by + var100, wBold, color)

            val var187: DoubleArray
            for (double m : var187) {
               val var252: Float = paintCanvas$mil(k, var233)
               val var256: Float = paintCanvas$mil(k, 4.5)
               c.line(bx - var252, by - var256, bx - var252, by + var256, wThin, color)
               c.line(bx + var252, by - var256, bx + var252, by + var256, wThin, color)
            }
            break
         case 7:
            this.fixedTopCross(c, bx, by, paintCanvas$mil(k, 6.0), paintCanvas$mil(k, 16.0), wThin, dimColor)
            val var63: Float = paintCanvas$mil(k, 48.0)
            c.ring(px, py, var63, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, var63))
            paintCanvas$solidPipper$default(c, pipR, color, px, py, 0.0F, 32, null)

            for (int i = 0; i < 6; i++) {
               c.tick(px, py, var98.toDouble() * 60.0, var63 - paintCanvas$mil(k, 11.0), var63, wMain, color)
            }

            val var148: DoubleArray
            for (double deg : var148) {
               c.tick(px, py, var219, var63, var63 + paintCanvas$mil(k, 8.0), wThin, color)
            }
            break
         case 8:
            this.fixedTopCross(c, bx, by, paintCanvas$mil(k, 5.0), paintCanvas$mil(k, 15.0), wThin, dimColor)
            val var62: Float = paintCanvas$mil(k, 50.0)

            for (int i = 0; i < 6; i++) {
               c.arc(
                  px,
                  py,
                  var62 + wMain / 2.0F,
                  RangesKt.coerceAtLeast(var62 - wMain / 2.0F, 0.0F),
                  var96.toDouble() * 60.0 + 10.0,
                  var96.toDouble() * 60.0 + 10.0 + 40.0,
                  color,
                  16
               )
            }

            val var146: DoubleArray
            for (double deg : var146) {
               c.tick(px, py, var218, var62 + paintCanvas$mil(k, 4.0), var62 + paintCanvas$mil(k, 16.0), wMain, color)
            }

            paintCanvas$solidPipper(c, pipR, color, px, py, 1.1F)
            break
         case 9: {
            val var61: Float = paintCanvas$mil(k, 25.0)
            val var95: Float = paintCanvas$mil(k, 50.0)
            val var144: Float = paintCanvas$mil(k, 100.0)
            c.ring(bx, by, var95, baseStroke, color, baseSegs)
            c.ring(bx, by, var144, wThin, color, paintCanvas$segs(targetSize, logicalSpan, var144))
            paintCanvas$hollowDot(c, dotOut, dotIn, color, bx, by)
            val var217: Float = paintCanvas$mil(k, 118.0)
            c.line(bx - var217, by, bx - var95, by, baseStroke, color)
            c.line(bx + var95, by, bx + var217, by, baseStroke, color)
            c.line(bx, by - var217, bx, by - var95, baseStroke, color)
            c.line(bx, by + var95, bx, by + var217, baseStroke, color)
            val var232: Float = paintCanvas$mil(k, 4.0)
            c.line(bx - var61, by - var232, bx - var61, by + var232, wThin, color)
            c.line(bx + var61, by - var232, bx + var61, by + var232, wThin, color)
            c.line(bx - var232, by - var61, bx + var232, by - var61, wThin, color)
            c.line(bx - var232, by + var61, bx + var232, by + var61, wThin, color)
            break
         }
         case 10:
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 6.0), paintCanvas$mil(k, 22.0), wThin, dimColor)
            paintCanvas$solidPipper$default(c, pipR, color, px, py, 0.0F, 32, null)
            this.diamondRing(c, px, py, paintCanvas$mil(k, 46.0), 6, Math.max(stroke.width(15.0F), stroke.guiSize(5.5F, 15.0F)) / 2.0F, color, 30.0)
            break
         case 11:
            c.line(bx - paintCanvas$mil(k, 18.0), by, bx + paintCanvas$mil(k, 18.0), by, wThin, dimColor)
            c.line(bx, by - paintCanvas$mil(k, 16.0), bx, by + paintCanvas$mil(k, 6.0), wThin, dimColor)
            paintCanvas$solidPipper$default(c, pipR, color, px, py, 0.0F, 32, null)
            this.diamondRing(c, px, py, paintCanvas$mil(k, 46.0), 6, Math.max(stroke.width(13.0F), stroke.guiSize(4.8F, 13.0F)) / 2.0F, color, 0.0)
            val var143: Float = paintCanvas$mil(k, 60.0)
            c.arc(px, py, var143 + wThin / 2.0F, RangesKt.coerceAtLeast(var143 - wThin / 2.0F, 0.0F), 125.0, 235.0, dimColor, 24)

            val var215: DoubleArray
            for (double deg : var215) {
               c.tick(px, py, var244, var143, var143 + paintCanvas$mil(k, 5.0), wThin, color)
            }
            break
         case 12:
            val var58: Float = paintCanvas$mil(k, 55.0)
            c.ring(bx, by, var58, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, var58))
            paintCanvas$hollowDot(c, dotOut, dotIn, color, bx, by)
            c.line(bx - paintCanvas$mil(k, 95.0), by, bx - var58 - paintCanvas$mil(k, 6.0), by, wBold, color)
            c.line(bx + var58 + paintCanvas$mil(k, 6.0), by, bx + paintCanvas$mil(k, 95.0), by, wBold, color)
            c.line(bx, by - paintCanvas$mil(k, 72.0), bx, by - var58 - paintCanvas$mil(k, 4.0), baseStroke, color)
            c.line(bx, by + var58 + paintCanvas$mil(k, 4.0), bx, by + paintCanvas$mil(k, 72.0), baseStroke, color)

            val var141: DoubleArray
            for (double m : var141) {
               val var243: Float = paintCanvas$mil(k, var214)
               val var251: Float = paintCanvas$mil(k, 5.0)
               c.line(bx - var251, by - var243, bx + var251, by - var243, wThin, color)
               c.line(bx - var251, by + var243, bx + var251, by + var243, wThin, color)
            }
            break
         case 13:
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 5.0), paintCanvas$mil(k, 16.0), wThin, dimColor)
            val var57: Float = paintCanvas$mil(k, 50.0)

            for (int q = 0; q < 4; q++) {
               c.arc(
                  px,
                  py,
                  var57 + wMain / 2.0F,
                  RangesKt.coerceAtLeast(var57 - wMain / 2.0F, 0.0F),
                  var91.toDouble() * 90.0 - 32.0,
                  var91.toDouble() * 90.0 + 32.0,
                  color,
                  20
               )
            }

            for (int i = 0; i < 12; i++) {
               c.tick(
                  px,
                  py,
                  var92.toDouble() * 30.0,
                  var57,
                  var57 + (if (var92 % 3 == 0) paintCanvas$mil(k, 10.0) else paintCanvas$mil(k, 5.5)),
                  if (var92 % 3 == 0) wMain else wThin,
                  color
               )
            }

            paintCanvas$solidPipper(c, pipR, color, px, py, 1.15F)
            c.line(bx - paintCanvas$mil(k, 8.0), by + paintCanvas$mil(k, 68.0), bx + paintCanvas$mil(k, 8.0), by + paintCanvas$mil(k, 68.0), wThin, dimColor)
            if (locked) {
               c.diamondOutline(px, py, paintCanvas$mil(k, 16.0), wThin, color)
            }
            break
         case 14:
            val var56: Float = paintCanvas$mil(k, 8.0)
            c.line(bx - var56, by + var56 * 0.6F, bx, by, wThin, dimColor)
            c.line(bx + var56, by + var56 * 0.6F, bx, by, wThin, dimColor)
            val var90: Float = paintCanvas$mil(k, 40.0)
            c.ring(px, py, var90, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, var90))

            val var179: DoubleArray
            for (double deg : var179) {
               c.tick(px, py, var229, var90 - paintCanvas$mil(k, 10.0), var90, wMain, color)
            }

            paintCanvas$solidPipper$default(c, pipR, color, px, py, 0.0F, 32, null)
            c.line(bx, by + paintCanvas$mil(k, 16.0), bx, by + paintCanvas$mil(k, 88.0), wThin, dimColor)

            for (double m : var179) {
               val var250: Float = paintCanvas$mil(k, if (var230 != 40.0 && var230 != 80.0) 6.0 else 10.0)
               c.line(bx - var250, by + paintCanvas$mil(k, var230), bx + var250, by + paintCanvas$mil(k, var230), wThin, dimColor)
            }
            break
         case 15:
            c.line(bx - paintCanvas$mil(k, 32.0), by, bx - paintCanvas$mil(k, 8.0), by, wThin, dimColor)
            c.line(bx + paintCanvas$mil(k, 8.0), by, bx + paintCanvas$mil(k, 32.0), by, wThin, dimColor)
            c.line(bx, by - paintCanvas$mil(k, 22.0), bx, by - paintCanvas$mil(k, 6.0), wThin, dimColor)
            c.line(bx, by + paintCanvas$mil(k, 6.0), bx, by + paintCanvas$mil(k, 22.0), wThin, dimColor)
            paintCanvas$solidPipper$default(c, pipR, color, px, py, 0.0F, 32, null)
            this.diamondRing(c, px, py, paintCanvas$mil(k, 44.0), 6, Math.max(stroke.width(13.0F), stroke.guiSize(4.8F, 13.0F)) / 2.0F, color, 0.0)
            break
         case 16:
            c.ring(bx, by, paintCanvas$mil(k, 7.0), wThin, dimColor, 24)
            val var54: Float = paintCanvas$mil(k, 48.0)
            paintCanvas$solidPipper$default(c, pipR, color, px, py, 0.0F, 32, null)

            for (int i = 0; i < 6; i++) {
               val var134: Double = var88 * 60.0
               c.tick(px, py, var88.toDouble() * 60.0, var54 - paintCanvas$mil(k, 14.0), var54 + paintCanvas$mil(k, 4.0), wMain, color)
               c.arc(px, py, var54 + wThin / 2.0F, RangesKt.coerceAtLeast(var54 - wThin / 2.0F, 0.0F), var134 + 12.0, var134 + 48.0, dimColor, 12)
            }

            val var135: DoubleArray
            for (double deg : var135) {
               c.tick(px, py, var210, var54 + paintCanvas$mil(k, 6.0), var54 + paintCanvas$mil(k, 13.0), wThin, color)
            }
            break
         case 17:
            val var53: Float = paintCanvas$mil(k, 45.0)
            c.ring(bx, by, var53, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, var53))
            paintCanvas$hollowDot(c, dotOut, dotIn, color, bx, by)

            val var130: DoubleArray
            for (double deg : var130) {
               c.tick(bx, by, var208, var53 - paintCanvas$mil(k, 15.0), var53 + paintCanvas$mil(k, 12.0), wMain, color)
            }

            c.line(bx, by + var53 + paintCanvas$mil(k, 12.0), bx, by + paintCanvas$mil(k, 92.0), wThin, color)

            for (double m : var130) {
               val var242: Float = paintCanvas$mil(k, if (var209 == 80.0) 9.0 else 5.5)
               c.line(bx - var242, by + paintCanvas$mil(k, var209), bx + var242, by + paintCanvas$mil(k, var209), wThin, color)
            }
            break
         case 18:
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 5.0), paintCanvas$mil(k, 16.0), wThin, dimColor)
            val var52: Float = paintCanvas$mil(k, 48.0)

            for (int i = 0; i < 8; i++) {
               c.arc(
                  px,
                  py,
                  var52 + wThin / 2.0F,
                  RangesKt.coerceAtLeast(var52 - wThin / 2.0F, 0.0F),
                  var84.toDouble() * 45.0 + 8.0,
                  var84.toDouble() * 45.0 + 37.0,
                  color,
                  10
               )
            }

            this.diamondRing(c, px, py, var52, 4, Math.max(stroke.width(14.0F), stroke.guiSize(5.0F, 14.0F)) / 2.0F, color, 0.0)
            paintCanvas$solidPipper$default(c, pipR, color, px, py, 0.0F, 32, null)
            break
         case 19:
         case 20:
            val var51: Float = if (style.getGyro()) px else bx
            val var83: Float = if (style.getGyro()) py else by
            if (style.getGyro()) {
               val var128: Float = paintCanvas$mil(k, 9.0)
               c.line(bx - var128, by + var128 * 0.6F, bx, by, wThin, dimColor)
               c.line(bx + var128, by + var128 * 0.6F, bx, by, wThin, dimColor)
            }

            val var129: Float = paintCanvas$mil(k, 52.0)

            for (int i = 0; i < 4; i++) {
               c.arc(
                  var51,
                  var83,
                  var129 + wMain / 2.0F,
                  RangesKt.coerceAtLeast(var129 - wMain / 2.0F, 0.0F),
                  var173.toDouble() * 90.0 + 12.0,
                  var173.toDouble() * 90.0 + 12.0 + 66.0,
                  color,
                  18
               )
            }

            for (int i = 0; i < 8; i++) {
               c.tick(
                  var51,
                  var83,
                  var174.toDouble() * 45.0,
                  var129,
                  var129 + (if (var174 % 2 == 0) paintCanvas$mil(k, 10.0) else paintCanvas$mil(k, 5.5)),
                  wThin,
                  color
               )
            }

            c.line(var51 - paintCanvas$mil(k, 92.0), var83, var51 - var129 - paintCanvas$mil(k, 10.0), var83, wBold, color)
            c.line(var51 + var129 + paintCanvas$mil(k, 10.0), var83, var51 + paintCanvas$mil(k, 92.0), var83, wBold, color)
            if (style.getGyro()) {
               paintCanvas$solidPipper(c, pipR, color, var51, var83, 1.1F)
            } else {
               paintCanvas$hollowDot(c, dotOut, dotIn, color, var51, var83)
            }

            c.line(bx, by + paintCanvas$mil(k, 20.0), bx, by + paintCanvas$mil(k, 92.0), wThin, dimColor)

            val var206: DoubleArray
            for (double m : var206) {
               c.line(
                  bx - paintCanvas$mil(k, 6.5), by + paintCanvas$mil(k, var241), bx + paintCanvas$mil(k, 6.5), by + paintCanvas$mil(k, var241), wThin, dimColor
               )
            }
            break
         case 21:
            val var50: Float = paintCanvas$mil(k, 30.0)
            val var82: Float = paintCanvas$mil(k, 60.0)
            c.ring(bx, by, var50, wThin, color, paintCanvas$segs(targetSize, logicalSpan, var50))
            c.ring(bx, by, var82, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, var82))
            paintCanvas$hollowDot(c, dotOut, dotIn, color, bx, by)
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 7.0), paintCanvas$mil(k, 96.0), wThin, color)

            val var169: DoubleArray
            for (double m : var169) {
               val var248: Float = paintCanvas$mil(k, var226)
               val w: Float = paintCanvas$mil(k, if (var226 != 45.0 && var226 != 90.0) 3.2 else 5.5)
               c.line(bx - var248, by - w, bx - var248, by + w, wThin, color)
               c.line(bx + var248, by - w, bx + var248, by + w, wThin, color)
            }

            for (double m : var169) {
               val var249: Float = paintCanvas$mil(k, var227)
               val var255: Float = paintCanvas$mil(k, 4.5)
               c.line(bx - var255, by + var249, bx + var255, by + var249, wThin, color)
               c.line(bx - var255, by - var249, bx + var255, by - var249, wThin, color)
            }
            break
         case 22: {
            val var49: Float = paintCanvas$mil(k, 50.0)
            c.ring(bx, by, var49, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, var49))
            paintCanvas$hollowDot(c, dotOut, dotIn, color, bx, by)
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 10.0), paintCanvas$mil(k, 44.0), wThin, color)

            val var124: DoubleArray
            for (double deg : var124) {
               c.tick(bx, by, var201, var49, var49 + paintCanvas$mil(k, 20.0), wBold, color)
            }

            val var81: Float = paintCanvas$mil(k, 4.5)
            c.line(bx - paintCanvas$mil(k, 25.0), by - var81, bx - paintCanvas$mil(k, 25.0), by + var81, wThin, color)
            c.line(bx + paintCanvas$mil(k, 25.0), by - var81, bx + paintCanvas$mil(k, 25.0), by + var81, wThin, color)
            break
         }
         case 23: {
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 5.0), paintCanvas$mil(k, 18.0), wThin, dimColor)
            paintCanvas$solidPipper$default(c, pipR, color, px, py, 0.0F, 32, null)
            val var48: Float = paintCanvas$mil(k, 26.0)
            val var79: Float = paintCanvas$mil(k, 50.0)

            for (int i = 0; i < 6; i++) {
               c.tick(px, py, var122.toDouble() * 60.0 + 30.0, var48, var79, wBold, color)
            }

            for (int i = 0; i < 6; i++) {
               val var167: Double = Math.toRadians(var123.toDouble() * 60.0)
               c.disc(px + (float)(var79.toDouble() * Math.sin(var167)), py - (float)(var79.toDouble() * Math.cos(var167)), wMain * 0.7F, 0.0F, color, 12)
            }
            break
         }
         case 24:
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 5.0), paintCanvas$mil(k, 16.0), wThin, dimColor)
            paintCanvas$solidPipper$default(c, pipR, color, px, py, 0.0F, 32, null)
            val var47: Float = paintCanvas$mil(k, 48.0)

            for (int i = 0; i < 6; i++) {
               c.arc(
                  px,
                  py,
                  var47 + wMain / 2.0F,
                  RangesKt.coerceAtLeast(var47 - wMain / 2.0F, 0.0F),
                  var77.toDouble() * 60.0 + 10.0,
                  var77.toDouble() * 60.0 + 50.0,
                  color,
                  14
               )
            }

            for (int i = 0; i < 12; i++) {
               c.tick(
                  px,
                  py,
                  var78.toDouble() * 30.0,
                  if (var78 % 2 == 0) var47 - paintCanvas$mil(k, 11.0) else var47,
                  var47 + paintCanvas$mil(k, if (var78 % 3 == 0) 9.0 else 5.0),
                  if (var78 % 3 == 0) wMain else wThin,
                  color
               )
            }

            c.line(px - paintCanvas$mil(k, 78.0), py, px - var47 - paintCanvas$mil(k, 12.0), py, wThin, color)
            c.line(px + var47 + paintCanvas$mil(k, 12.0), py, px + paintCanvas$mil(k, 78.0), py, wThin, color)
            break
         case 25:
            val var46: Float = paintCanvas$mil(k, 8.0)
            c.line(bx - var46, by + var46 * 0.6F, bx, by, wThin, dimColor)
            c.line(bx + var46, by + var46 * 0.6F, bx, by, wThin, dimColor)
            val var76: Float = paintCanvas$mil(k, 48.0)
            c.ring(px, py, var76, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, var76))
            c.arc(px, py, var76 - paintCanvas$mil(k, 4.0), RangesKt.coerceAtLeast(var76 - paintCanvas$mil(k, 4.0) - wBold, 0.0F), 0.0, 225.0, color, 40)

            val var162: DoubleArray
            for (double deg : var162) {
               c.tick(px, py, var223, var76, var76 + paintCanvas$mil(k, 12.0), wMain, color)
            }

            paintCanvas$solidPipper(c, pipR, color, px, py, 1.1F)
            c.line(bx, by + paintCanvas$mil(k, 22.0), bx, by + paintCanvas$mil(k, 96.0), wThin, dimColor)

            for (double m : var162) {
               c.line(
                  bx - paintCanvas$mil(k, 6.0), by + paintCanvas$mil(k, var224), bx + paintCanvas$mil(k, 6.0), by + paintCanvas$mil(k, var224), wThin, dimColor
               )
            }
            break
         case 26:
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 5.0), paintCanvas$mil(k, 15.0), wThin, dimColor)
            val var45: Float = paintCanvas$mil(k, 50.0)
            c.ring(px, py, var45, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, var45))

            for (int i = 0; i < 9; i++) {
               c.arc(
                  px,
                  py,
                  var45 - paintCanvas$mil(k, 4.5),
                  RangesKt.coerceAtLeast(var45 - paintCanvas$mil(k, 4.5) - wMain, 0.0F),
                  var73.toDouble() * 30.0 + 4.0,
                  var73.toDouble() * 30.0 + 26.0,
                  color,
                  8
               )
            }

            c.line(px - paintCanvas$mil(k, 84.0), py, px - var45 - paintCanvas$mil(k, 6.0), py, wBold, color)
            c.line(px + var45 + paintCanvas$mil(k, 6.0), py, px + paintCanvas$mil(k, 84.0), py, wBold, color)

            val var115: DoubleArray
            for (double deg : var115) {
               c.tick(px, py, var196, var45, var45 + paintCanvas$mil(k, 10.0), wMain, color)
            }

            paintCanvas$solidPipper(c, pipR, color, px, py, 1.2F)
            c.line(bx, by + paintCanvas$mil(k, 20.0), bx, by + paintCanvas$mil(k, 102.0), wThin, dimColor)

            for (double m : var115) {
               val var240: Float = paintCanvas$mil(k, if (var197 != 50.0 && var197 != 90.0) 5.5 else 10.0)
               c.line(bx - var240, by + paintCanvas$mil(k, var197), bx + var240, by + paintCanvas$mil(k, var197), wThin, dimColor)
            }

            if (locked) {
               c.text("ПР", px + var45 + paintCanvas$mil(k, 16.0), py - paintCanvas$mil(k, 24.0), 2.3F, color, DisplayDraw.Align.LEFT)
            }
            break
         case 27:
            val var44: Float = paintCanvas$mil(k, 40.0)
            val var72: Float = paintCanvas$mil(k, 80.0)
            c.ring(bx, by, var44, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, var44))
            c.ring(bx, by, var72, wThin, color, paintCanvas$segs(targetSize, logicalSpan, var72))
            paintCanvas$hollowDot(c, dotOut, dotIn, color, bx, by)
            c.line(bx - paintCanvas$mil(k, 96.0), by, bx - paintCanvas$mil(k, 8.0), by, wThin, color)
            c.line(bx + paintCanvas$mil(k, 8.0), by, bx + paintCanvas$mil(k, 96.0), by, wThin, color)
            c.line(bx, by - paintCanvas$mil(k, 88.0), bx, by - paintCanvas$mil(k, 8.0), wThin, color)
            c.line(bx, by + paintCanvas$mil(k, 8.0), bx, by + paintCanvas$mil(k, 108.0), wThin, color)

            val var158: DoubleArray
            for (double m : var158) {
               val var247: Float = paintCanvas$mil(k, if (m != 40.0 && m != 80.0) 6.5 else 12.0)
               c.line(bx - var247, by + paintCanvas$mil(k, m), bx + var247, by + paintCanvas$mil(k, m), wThin, color)
            }
            break
         case 28:
            val var43: Float = paintCanvas$mil(k, 45.0)
            c.ring(bx, by, var43, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, var43))
            paintCanvas$hollowDot(c, dotOut, dotIn, color, bx, by)
            c.line(bx - paintCanvas$mil(k, 82.0), by, bx - paintCanvas$mil(k, 7.0), by, baseStroke, color)
            c.line(bx + paintCanvas$mil(k, 7.0), by, bx + paintCanvas$mil(k, 82.0), by, baseStroke, color)
            c.line(bx, by - paintCanvas$mil(k, 56.0), bx, by - paintCanvas$mil(k, 7.0), wThin, color)
            c.line(bx, by + paintCanvas$mil(k, 7.0), bx, by + paintCanvas$mil(k, 102.0), baseStroke, color)

            val var110: DoubleArray
            for (double m : var110) {
               val var238: Float = paintCanvas$mil(k, var193)
               val h: Float = paintCanvas$mil(k, if (var193 != 30.0 && var193 != 60.0) 3.8 else 6.5)
               c.line(bx - var238, by - h, bx - var238, by + h, wThin, color)
               c.line(bx + var238, by - h, bx + var238, by + h, wThin, color)
            }

            for (double m : var110) {
               val var239: Float = paintCanvas$mil(k, if (var194 != 30.0 && var194 != 60.0 && var194 != 90.0) 6.0 else 11.0)
               c.line(bx - var239, by + paintCanvas$mil(k, var194), bx + var239, by + paintCanvas$mil(k, var194), wThin, color)
            }
            break
         case 29:
            this.brokenCross(c, bx, by, paintCanvas$mil(k, 5.0), paintCanvas$mil(k, 15.0), wThin, dimColor)
            val var42: Float = paintCanvas$mil(k, 45.0)
            c.ring(px, py, var42, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, var42))
            c.arc(px, py, var42 - paintCanvas$mil(k, 4.0), RangesKt.coerceAtLeast(var42 - paintCanvas$mil(k, 4.0) - baseStroke, 0.0F), 0.0, 240.0, color, 32)
            c.line(px - paintCanvas$mil(k, 78.0), py, px - var42 - paintCanvas$mil(k, 5.0), py, wBold, color)
            c.line(px + var42 + paintCanvas$mil(k, 5.0), py, px + paintCanvas$mil(k, 78.0), py, wBold, color)

            val var106: DoubleArray
            for (double deg : var106) {
               c.tick(px, py, var191, var42, var42 + paintCanvas$mil(k, 9.0), wMain, color)
            }

            paintCanvas$solidPipper(c, pipR, color, px, py, 1.15F)
            c.line(bx, by + paintCanvas$mil(k, 18.0), bx, by + paintCanvas$mil(k, 94.0), wThin, dimColor)

            for (double m : var106) {
               c.line(
                  bx - paintCanvas$mil(k, 8.0), by + paintCanvas$mil(k, var192), bx + paintCanvas$mil(k, 8.0), by + paintCanvas$mil(k, var192), wThin, dimColor
               )
            }
            break
         case 30: {
            val r: Float = paintCanvas$mil(k, 50.0)
            c.ring(bx, by, r, baseStroke, color, paintCanvas$segs(targetSize, logicalSpan, r))
            paintCanvas$hollowDot(c, dotOut, dotIn, color, bx, by)

            val deg: DoubleArray
            for (double deg : deg) {
               c.tick(bx, by, m, r - paintCanvas$mil(k, 14.0), r + paintCanvas$mil(k, 10.0), wMain, color)
            }

            c.line(bx, by + r + paintCanvas$mil(k, 10.0), bx, by + paintCanvas$mil(k, 94.0), wThin, color)

            for (double m : deg) {
               val w: Float = paintCanvas$mil(k, if (var190 == 80.0) 10.0 else 6.0)
               c.line(bx - w, by + paintCanvas$mil(k, var190), bx + w, by + paintCanvas$mil(k, var190), wThin, color)
            }
            break
         }
         default:
            throw NoWhenBranchMatchedException()
      }
   }

   private fun updateGyroLead(s: FlightDisplayState, live: Boolean): Pair<Double, Double> {
      val now: Long = System.nanoTime()
      val pose: DoubleArray = s.getPose()
      if (live && pose != null) {
         val q: Quaterniond = FlightDisplayState.Companion.orientation(pose[0], pose[1], pose[2])
         val dt: Double = if (lastNanos == 0L) 0.0 else (now - lastNanos) / 1.0E9
         if ((if (lastNanos == 0L) 0.0 else (now - lastNanos) / 1.0E9) > 1.0E-4 && (if (lastNanos == 0L) 0.0 else (now - lastNanos) / 1.0E9) < 0.2) {
            val d: Quaterniond = Quaterniond(lastPose as Quaterniondc).conjugate().mul(q as Quaterniondc)
            if (d.w < 0.0) {
               d.set(-d.x, -d.y, -d.z, -d.w)
            }

            val degPerSec: Double = Math.toDegrees(2.0) / dt
            val pitchUpRate: Double = -d.x * degPerSec
            val wantRight: Double = RangesKt.coerceIn(-(-d.y * degPerSec) * 0.7, -9.0, 9.0)
            val wantUp: Double = RangesKt.coerceIn(-pitchUpRate * 0.7 - 0.6, -9.0, 9.0)
            leadRight = leadRight + (wantRight - leadRight) * (dt / (0.25 + dt))
            leadUp = leadUp + (wantUp - leadUp) * (dt / (0.25 + dt))
            val l: Double = Math.sqrt(leadRight * leadRight + leadUp * leadUp)
            if (l > 9.0) {
               leadRight *= 9.0 / l
               leadUp *= 9.0 / l
            }
         }

         lastNanos = now
         lastPose.set(q as Quaterniondc)
      } else {
         lastNanos = 0L
      }

      return TuplesKt.to(leadRight, leadUp)
   }

   private fun brokenCross(c: HudCanvas, cx: Float, cy: Float, r0: Float, r1: Float, w: Float, color: Int) {
      c.line(cx - r1, cy, cx - r0, cy, w, color)
      c.line(cx + r0, cy, cx + r1, cy, w, color)
      c.line(cx, cy - r1, cx, cy - r0, w, color)
      c.line(cx, cy + r0, cx, cy + r1, w, color)
   }

   private fun fixedTopCross(c: HudCanvas, bx: Float, by: Float, r0: Float, r1: Float, w: Float, color: Int) {
      this.brokenCross(c, bx, by, r0, r1, w, color)
   }

   private fun diamondRing(c: HudCanvas, cx: Float, cy: Float, radius: Float, count: Int, halfSize: Float, color: Int, startDeg: Double = 0.0) {
      for (int i = 0; i < count; i++) {
         val a: Double = Math.toRadians(startDeg + i.toDouble() * 360.0 / count.toDouble())
         c.diamond(cx + (float)(radius.toDouble() * Math.sin(a)), cy - (float)(radius.toDouble() * Math.cos(a)), halfSize, color)
      }
   }

   private fun scaleBrightness(argb: Int, factor: Float): Int {
      return (argb ushr 24 and 255) shl 24 or RangesKt.coerceIn((int)((argb shr 16 and 255).toFloat() * factor), 0, 255) shl 16 or RangesKt.coerceIn(
         (int)((argb shr 8 and 255).toFloat() * factor), 0, 255
      ) shl 8 or RangesKt.coerceIn((int)((argb and 255).toFloat() * factor), 0, 255)
   }

   private fun keepOn(v: Float, lo: Float, hi: Float): Float {
      return if (lo <= hi) RangesKt.coerceIn(v, lo, hi) else (lo + hi) / 2.0F
   }

   @JvmStatic
   fun `paintCanvas$mil`(k: Float, m: Double): Float {
      return (m * 0.0573 * k).toFloat()
   }

   @JvmStatic
   fun `paintCanvas$segs`(`$targetSize`: Int, `$logicalSpan`: Float, r: Float): Int {
      return Math.max(24, HudRasterPolicy.INSTANCE.ringSegments(r, `$targetSize`, `$logicalSpan`))
   }

   @JvmStatic
   fun `paintCanvas$hollowDot`(`$c`: HudCanvas, dotOut: Float, dotIn: Float, color: Int, x: Float, y: Float) {
      `$c`.disc(x, y, dotOut, dotIn, color, 32)
   }

   @JvmStatic
   fun `paintCanvas$solidPipper`(`$c`: HudCanvas, pipR: Float, color: Int, x: Float, y: Float, scale: Float) {
      `$c`.disc(x, y, pipR * scale, 0.0F, color, 32)
   }
}
