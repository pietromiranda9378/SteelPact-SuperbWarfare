package com.atsuishio.superbwarfare.client.flightdisplay

import com.atsuishio.superbwarfare.client.flightdisplay.DisplayDraw.Align
import java.util.Arrays
import java.util.Locale
import kotlin.math.MathKt
import net.minecraft.client.gui.GuiGraphics

internal object HudPainter {
   public const val SIZE: Int = 512
   private final var color: Int = -11731094
   private final var stroke: com.atsuishio.superbwarfare.client.flightdisplay.HudPainter.StrokeStyle =
      HudPainter.StrokeStyle(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 31, null)
      private const val POINT_GUI_PX: Float = 5.0F
   private const val POINT_TEXELS: Float = 10.0F
   private const val POINT_RING_GUI_PX: Float = 1.0F
   private const val POINT_RING_TEXELS: Float = 3.0F
   private const val ALTITUDE_SCALE: Double = 10.0

   public fun paint(
      g: GuiGraphics,
      s: FlightDisplayState,
      f: com.atsuishio.superbwarfare.client.flightdisplay.HudPainter.Frame,
      alerts: com.atsuishio.superbwarfare.client.flightdisplay.HudPainter.Alerts,
      rgb: Int,
      clearBackground: Boolean = true
   ) {
      color = -16777216 or rgb and 16777215
      stroke = f.getStrokeStyle()
      if (clearBackground) {
         g.fill(0, 0, 512, 512, -16777216)
      }

      val cx: Float = (f.getLeft() + f.getRight()) / 2
      val w: Float = f.getRight() - f.getLeft()
      val h: Float = f.getBottom() - f.getTop()
      this.horizonLine(g, s, f)
      this.boresightPoint(g, f.getBoreX(), f.getBoreY(), !clearBackground)
      val tapeY: Float = RangesKt.coerceIn(f.getBoreY(), f.getTop() + h * 0.3F, f.getBottom() - h * 0.3F)
      this.speedTape(g, s.getSpeedKmh(), f.getLeft() + w * 0.1F, tapeY, h)
      this.altitudeTape(g, s.getAltitude(), f.getRight() - w * 0.1F, tapeY, h)
      val lx: Float = f.getLeft() + w * 0.03F
      var var23: Float = tapeY + h * 0.28F
      val line: Float = h * 0.055F
      var var10000: java.lang.Double = s.getMach()
      if (var10000 != null) {
         val it: Double = var10000.doubleValue()
         val var45: HudPainter = INSTANCE
         val var19: Locale = Locale.ROOT
         val var21: Array<Any> = new Object[]{it}
         val var10002: java.lang.String = java.lang.String.format(var19, "M %.2f", Arrays.copyOf(var21, var21.length))
         var45.text(g, var10002, lx, var23, 1.5F, DisplayDraw.Align.LEFT)
         var23 += line
      }

      var10000 = s.getLiftG()
      if (var10000 != null) {
         val var24: Double = var10000.doubleValue()
         val var47: HudPainter = INSTANCE
         val var32: Locale = Locale.ROOT
         val var40: Array<Any> = new Object[]{var24}
         val var54: java.lang.String = java.lang.String.format(var32, "G %.1f", Arrays.copyOf(var40, var40.length))
         var47.text(g, var54, lx, var23, 1.5F, DisplayDraw.Align.LEFT)
         var23 += line
      }

      var10000 = s.getAngleOfAttack()
      if (var10000 != null) {
         val var25: Double = var10000.doubleValue()
         val var49: HudPainter = INSTANCE
         val var33: Locale = Locale.ROOT
         val var41: Array<Any> = new Object[]{var25}
         val var55: java.lang.String = java.lang.String.format(var33, "α %.1f", Arrays.copyOf(var41, var41.length))
         var49.text(g, var55, lx, var23, 1.5F, DisplayDraw.Align.LEFT)
      }

      val rx: Float = f.getRight() - w * 0.03F
      val var26: Locale = Locale.ROOT
      val var31: Array<Any> = new Object[]{MathKt.roundToInt(s.getVerticalSpeed())}
      var var56: java.lang.String = java.lang.String.format(var26, "%+d VS", Arrays.copyOf(var31, var31.length))
      this.text(g, var56, rx, tapeY + h * 0.28F, 1.5F, DisplayDraw.Align.RIGHT)
      var10000 = s.getThrottle()
      if (var10000 != null) {
         val var27: Double = var10000.doubleValue()
         val var51: HudPainter = INSTANCE
         val var38: Locale = Locale.ROOT
         val var22: Array<Any> = new Object[]{MathKt.roundToInt(var27 * 100.toDouble())}
         var56 = java.lang.String.format(var38, "THR %d", Arrays.copyOf(var22, var22.length))
         var51.text(g, var56, rx, tapeY + h * 0.28F + line, 1.5F, DisplayDraw.Align.RIGHT)
      }

      var10000 = s.getWingSweepDegrees()
      if (var10000 != null) {
         val var28: Double = var10000.doubleValue()
         val var53: HudPainter = INSTANCE
         val var39: Locale = Locale.ROOT
         val var44: Array<Any> = new Object[]{MathKt.roundToInt(var28)}
         var56 = java.lang.String.format(var39, "SWP %d°", Arrays.copyOf(var44, var44.length))
         var53.text(g, var56, rx, tapeY + h * 0.28F + line * 2.0F, 1.5F, DisplayDraw.Align.RIGHT)
      }

      if (alerts.getLaunch() && System.currentTimeMillis() / 300L % 2L == 0L) {
         this.text(g, "BREAK", cx, f.getBoreY() + h * 0.18F, 3.0F, DisplayDraw.Align.CENTER)
      } else if (alerts.getLocked()) {
         this.text(g, "LOCK", cx, f.getBoreY() + h * 0.18F, 2.0F, DisplayDraw.Align.CENTER)
      }
   }

   private fun text(g: GuiGraphics, s: String, x: Float, y: Float, size: Float, align: Align) {
      DisplayDraw.INSTANCE.text(g, s, x, y, size, color, align)
   }

   private fun boresightPoint(g: GuiGraphics, x: Float, y: Float, outlined: Boolean) {
      val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
      val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val var10: Pair = INSTANCE.pointRing$superbwarfare(stroke)
      val radius: Float = (var10.component1() as java.lang.Number).floatValue()
      val inner: Float = (var10.component2() as java.lang.Number).floatValue()
      if (outlined) {
         val rim: Float = stroke.ringSize(1.0F, 2.0F)
         val dark: Int = color and -16777216 or ((color and 16579836) ushr 2) + ((color and 16316664) ushr 3)
         `s$iv`.disc(x, y, radius + rim, RangesKt.coerceAtLeast(inner - rim, 0.0F), dark, stroke.circleSegments(radius + rim))
      }

      `s$iv`.disc(x, y, radius, inner, color, stroke.circleSegments(radius))
      `s$iv`.draw()
   }

   internal fun pointRing(style: com.atsuishio.superbwarfare.client.flightdisplay.HudPainter.StrokeStyle): Pair<Float, Float> {
      val radius: Float = style.guiSize(5.0F, 10.0F) / 2
      return TuplesKt.to(radius, RangesKt.coerceAtLeast(radius - style.ringSize(1.0F, 3.0F), 0.0F))
   }

   private fun horizonLine(g: GuiGraphics, s: FlightDisplayState, f: com.atsuishio.superbwarfare.client.flightdisplay.HudPainter.Frame) {
      val k: Float = f.getPxPerDeg()
      if (!(Math.abs(s.getPitchUp()) > (f.getBottom() - f.getTop()) / k * 0.75)) {
         val roll: Double = Math.toRadians(f.ladderRotationDegrees(s.getRollRight()))
         val cr: Float = Math.cos(roll).toFloat()
         val sr: Float = Math.sin(roll).toFloat()
         val gap: Float = RangesKt.coerceIn(0.8F * k, 18.0F, 40.0F) * 1.6F
         val horizon: Float = RangesKt.coerceAtMost(RangesKt.coerceIn(7.0F * k, 140.0F, 220.0F), (f.getRight() - f.getLeft()) * 0.36F)
         val y: Float = (float)(s.getPitchUp() * k)
         val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
         val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
         val a: FloatArray = horizonLine$at(f, cr, sr, -horizon, y)
         val b: FloatArray = horizonLine$at(f, cr, sr, -gap, y)
         val c: FloatArray = horizonLine$at(f, cr, sr, gap, y)
         val d: FloatArray = horizonLine$at(f, cr, sr, horizon, y)
         `s$iv`.line(a[0], a[1], b[0], b[1], stroke.width(3.0F), color)
         `s$iv`.line(c[0], c[1], d[0], d[1], stroke.width(3.0F), color)
         `s$iv`.draw()
      }
   }

   private fun tape(
      g: GuiGraphics,
      value: Double,
      x: Float,
      y: Float,
      height: Float,
      step: Double,
      labelEvery: Double,
      pxPerUnit: Float,
      rightSide: Boolean,
      label: (Double) -> String,
      box: String
   ) {
      val span: Float = height * 0.22F
      val dir: Float = if (rightSide) 1.0F else -1.0F
      val v: DisplayDraw = DisplayDraw.INSTANCE
      val bw: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val bx: DisplayDraw.Shapes = bw

      for (double vx = Math.floor((value - span / pxPerUnit) / step) * step; vx <= value + span / pxPerUnit; vx += step) {
         val `$this$tape_u24lambda_u248`: Float = y - (float)((vx - value) * pxPerUnit)
         if (Math.abs(y - (float)((vx - value) * pxPerUnit.toDouble()) - y) > 16.0F && Math.abs(y - (float)((vx - value) * pxPerUnit.toDouble()) - y) <= span) {
            bx.line(
               x,
               `$this$tape_u24lambda_u248`,
               x + dir * (if (Math.abs(vx / labelEvery - MathKt.roundToInt(vx / labelEvery).toDouble()) < 1.0E-6) 14.0F else 8.0F),
               `$this$tape_u24lambda_u248`,
               stroke.width(3.0F),
               color
            )
         }
      }

      bx.line(x, y - span, x, y + span, stroke.width(2.0F), color)
      bw.draw()

      for (double vxx = Math.floor((value - span / pxPerUnit) / labelEvery) * labelEvery; vxx <= value + span / pxPerUnit; vxx += labelEvery) {
         val var29: Float = y - (float)((vxx - value) * pxPerUnit)
         if (Math.abs(y - (float)((vxx - value) * pxPerUnit.toDouble()) - y) > 22.0F
            && Math.abs(y - (float)((vxx - value) * pxPerUnit.toDouble()) - y) <= span - 6.0F
            && vxx >= 0.0) {
            this.text(
               g, label.invoke(vxx) as java.lang.String, x + dir * 20.0F, var29, 1.4F, if (rightSide) DisplayDraw.Align.LEFT else DisplayDraw.Align.RIGHT
            )
         }
      }

      val var31: Float = x - dir * 6.0F
      val `this_$ivx`: DisplayDraw = DisplayDraw.INSTANCE
      val `s$ivx`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val x0: Float = if (rightSide) var31 else var31 - 46.0F
      val x1: Float = if (rightSide) var31 + 46.0F else var31
      `s$ivx`.line(x0, y - 13.0F, if (rightSide) var31 + 46.0F else var31, y - 13.0F, stroke.width(2.0F), color)
      `s$ivx`.line(x0, y + 13.0F, x1, y + 13.0F, stroke.width(2.0F), color)
      `s$ivx`.line(x0, y - 13.0F, x0, y + 13.0F, stroke.width(2.0F), color)
      `s$ivx`.line(x1, y - 13.0F, x1, y + 13.0F, stroke.width(2.0F), color)
      `s$ivx`.draw()
      this.text(g, box, if (rightSide) var31 + 46.0F / 2.toFloat() else var31 - 46.0F / 2.toFloat(), y, 1.8F, DisplayDraw.Align.CENTER)
   }

   private fun speedTape(g: GuiGraphics, kmh: Double, x: Float, y: Float, height: Float) {
      this.tape(
         g,
         kmh,
         x,
         y,
         height,
         10.0,
         50.0,
         1.6F,
         false,
         HudPainter::speedTape$lambda$9,
         java.lang.String.valueOf(MathKt.roundToInt(RangesKt.coerceAtLeast(kmh, 0.0)))
      )
   }

   private fun altitudeTape(g: GuiGraphics, blocks: Double, x: Float, y: Float, height: Float) {
      this.tape(
         g,
         blocks * 10.0,
         x,
         y,
         height,
         100.0,
         500.0,
         0.16F,
         true,
         HudPainter::altitudeTape$lambda$10,
         java.lang.String.valueOf(MathKt.roundToInt(blocks * 10.0))
      )
   }

   @JvmStatic
   fun `horizonLine$at`(`$f`: HudPainter.Frame, cr: Float, sr: Float, x: Float, y: Float): FloatArray {
      return new float[]{`$f`.getBoreX() + x * cr - y * sr, `$f`.getBoreY() + x * sr + y * cr}
   }

   @JvmStatic
   fun `speedTape$lambda$9`(it: Double): java.lang.String {
      return java.lang.String.valueOf(MathKt.roundToInt(it))
   }

   @JvmStatic
   fun `altitudeTape$lambda$10`(it: Double): java.lang.String {
      return java.lang.String.valueOf(MathKt.roundToInt(it))
   }

   public class Alerts(locked: Boolean, launch: Boolean) {
      public final val locked: Boolean
      public final val launch: Boolean

      init {
         this.locked = locked
         this.launch = launch
      }
   }

   public class Frame(pxPerDeg: Float,
      boreX: Float,
      boreY: Float,
      left: Float,
      top: Float,
      right: Float,
      bottom: Float,
      strokeStyle: com.atsuishio.superbwarfare.client.flightdisplay.HudPainter.StrokeStyle = HudPainter.StrokeStyle(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 31, null),
      screenBankDegrees: Double? = null
   ) {
      public final val pxPerDeg: Float
      public final val boreX: Float
      public final val boreY: Float
      public final val left: Float
      public final val top: Float
      public final val right: Float
      public final val bottom: Float
      public final val strokeStyle: com.atsuishio.superbwarfare.client.flightdisplay.HudPainter.StrokeStyle
      public final val screenBankDegrees: Double?

      init {
         this.pxPerDeg = pxPerDeg
         this.boreX = boreX
         this.boreY = boreY
         this.left = left
         this.top = top
         this.right = right
         this.bottom = bottom
         this.strokeStyle = strokeStyle
         this.screenBankDegrees = screenBankDegrees
      }

      public fun ladderRotationDegrees(rollRight: Double): Double {
         return if (this.screenBankDegrees != null) this.screenBankDegrees else -rollRight
      }
   }

   public class StrokeStyle(scale: Float = 1.0F,
      minimumTexels: Float = 0.0F,
      rasterPixelsPerTexel: Float = 1.0F,
      guiPixelTexels: Float = 0.0F,
      ringWeight: Float = 1.0F
   ) {
      public final val scale: Float
      public final val minimumTexels: Float
      public final val rasterPixelsPerTexel: Float
      public final val guiPixelTexels: Float
      public final val ringWeight: Float

      init {
         this.scale = scale
         this.minimumTexels = minimumTexels
         this.rasterPixelsPerTexel = rasterPixelsPerTexel
         this.guiPixelTexels = guiPixelTexels
         this.ringWeight = ringWeight
      }

      public fun ringSize(guiPixels: Float, authored: Float): Float {
         val size: Float = this.guiSize(guiPixels * this.ringWeight, authored)
         return if (this.ringWeight < 1.0F) Math.max(size, this.minimumTexels / 2.toFloat()) else size
      }

      public fun width(authored: Float): Float {
         return Math.max(authored * this.scale, this.minimumTexels)
      }

      public fun guiSize(guiPixels: Float, authored: Float): Float {
         if (this.guiPixelTexels > 0.0F) {
            val var3: Float = this.guiPixelTexels
            if (!java.lang.Float.isInfinite(this.guiPixelTexels) && !java.lang.Float.isNaN(var3)) {
               return guiPixels * this.guiPixelTexels
            }
         }

         return authored
      }

      public fun circleSegments(radius: Float): Int {
         return RangesKt.coerceIn(Math.ceil.toInt()(Math.PI * Math.sqrt((radius * this.rasterPixelsPerTexel).toDouble() / 0.5)), 28, 1024)
      }

      fun StrokeStyle() {
         this(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 31, null)
      }
   }
}
