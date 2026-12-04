package com.atsuishio.superbwarfare.client.flightdisplay

import java.util.ArrayList
import java.util.Arrays
import java.util.LinkedHashMap
import java.util.Locale
import kotlin.enums.EnumEntries
import kotlin.math.MathKt
import net.minecraft.client.gui.GuiGraphics

internal object GaugePainter {
   public const val CELL: Int = 256
   private const val C: Float = 128.0F
   private const val R: Float = 120.0F
   private final var style: com.atsuishio.superbwarfare.client.flightdisplay.GaugePainter.Style = GaugePainter.Style.AMERICAN

   private final val ru: Boolean
      private final get() {
         return style === GaugePainter.Style.SOVIET
      }


   private final val FACE: Int
      private final get() {
         return if (this.getRu()) -15722982 else -15527149
      }


   private final val MARK: Int
      private final get() {
         return if (this.getRu()) -2692894 else -723728
      }


   private final val LABEL: Int
      private final get() {
         return if (this.getRu()) -3875626 else -1513246
      }


   private final val NEEDLE: Int
      private final get() {
         return if (this.getRu()) -1641748 else -460556
      }


   private const val OUTLINE: Int = -16777216
   private const val ORANGE: Int = -30180
   private const val RED: Int = -2083798
   private const val GREEN: Int = -12601008
   private const val YELLOW: Int = -867792

   private final val SKY: Int
      private final get() {
         return if (this.getRu()) -11824184 else -6644062
      }


   private final val GROUND: Int
      private final get() {
         return if (this.getRu()) -9549272 else -15329770
      }


   private final val SYMBOL: Int
      private final get() {
         return if (this.getRu()) -986904 else -863714
      }


   private final var peakHigh: Double = 1.0
   private final var peakLow: Double = 1.0

   private fun words(american: String, soviet: String): String {
      return if (this.getRu()) soviet else american
   }

   public fun paint(
      g: GuiGraphics,
      kind: com.atsuishio.superbwarfare.client.flightdisplay.GaugePainter.Kind,
      s: FlightDisplayState,
      rwr: RwrDisplayState = RwrDisplayState.STILL,
      faces: com.atsuishio.superbwarfare.client.flightdisplay.GaugePainter.Style = GaugePainter.Style.AMERICAN
   ) {
      style = faces
      val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
      val egt: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      DisplayDraw.Shapes.disc$default(egt, 128.0F, 128.0F, 128.0F, 0.0F, -16448251, 0, 32, null)
      DisplayDraw.Shapes.disc$default(egt, 128.0F, 128.0F, 120.0F, 0.0F, INSTANCE.getFACE(), 0, 32, null)
      if (INSTANCE.getRu()) {
         DisplayDraw.Shapes.disc$default(egt, 128.0F, 128.0F, 120.0F, 117.5F, -12823472, 0, 32, null)
      }

      egt.draw()
      switch (GaugePainter.WhenMappings.$EnumSwitchMapping$0[kind.ordinal()]) {
         case 1:
            this.altimeter(g, s)
            break
         case 2:
            this.attitude(g, s)
            break
         case 3:
            this.heading(g, s)
            break
         case 4:
            val var22: java.lang.String = this.words("THROTTLE", "РУД")
            val var24: java.lang.Double = s.getThrottle()
            dial$default(this, g, var22, "%", 0.0, 100.0, 10.0, 20.0, (var24 ?: 0.0) * 100.0, null, null, 95.0, null, null, null, 0, 31488, null)
            break
         case 5:
            this.airspeed(g, s)
            break
         case 6:
            val var21: java.lang.String = this.words("MACH", "ЧИСЛО М")
            val var23: java.lang.Double = s.getMach()
            dial$default(this, g, var21, "M", 0.0, 2.0, 0.05, 0.5, var23 ?: 0.0, null, null, 1.85, null, null, null, 1, 15104, null)
            break
         case 7:
            val var14: java.lang.String = this.words("AOA", "УГОЛ АТАКИ")
            val `$this$paint_u24lambda_u240`: java.lang.String = this.words("DEG", "ГРАД")
            val var17: java.lang.Double = s.getAngleOfAttack()
            dial$default(this, g, var14, `$this$paint_u24lambda_u240`, -10.0, 40.0, 1.0, 10.0, var17 ?: 0.0, 0.0, 15.0, 25.0, null, 15.0, 25.0, 0, 18432, null)
            break
         case 8:
            this.vvi(g, s)
            break
         case 9:
            this.gMeter(g, s)
            break
         case 10:
            this.rwr(g, rwr)
            break
         case 11:
            this.rotorRpm(g, s)
            break
         case 12:
            val var20: java.lang.String = this.words("TORQUE", "МОМЕНТ")
            val var10008: java.lang.Double = s.getTorque()
            dial$default(this, g, var20, "%", 0.0, 120.0, 5.0, 20.0, (var10008 ?: 0.0) * 100.0, 0.0, 100.0, 100.0, null, null, null, 0, 30720, null)
            break
         case 13:
            val var19: java.lang.Double = s.getFuel()
            this.fuel(g, var19 ?: 0.72)
            break
         case 14:
            this.radarAlt(g, s)
            break
         case 15:
            this.clock(g, s.getDayTime())
            break
         case 16:
            this.turnSlip(g, s)
            break
         case 17:
            val var16: Double
            if (!s.getEngineRunning()) {
               var16 = 0.0
            } else {
               val var18: java.lang.Double = s.getThrottle()
               var16 = 58.0 + 42.0 * RangesKt.coerceIn(var18 ?: 0.0, 0.0, 1.0) + (if (s.getAfterburner()) 2.0 else 0.0)
            }

            dial$default(
               this,
               g,
               this.words("TACH", "ОБОРОТЫ"),
               this.words("% RPM", "%"),
               0.0,
               110.0,
               2.0,
               20.0,
               var16,
               60.0,
               100.0,
               103.0,
               null,
               null,
               null,
               0,
               30720,
               null
            )
            break
         case 18:
            val var10000: Double
            if (!s.getEngineRunning()) {
               var10000 = 20.0
            } else {
               val var10002: java.lang.Double = s.getThrottle()
               var10000 = 320.0 + 480.0 * RangesKt.coerceIn(var10002 ?: 0.0, 0.0, 1.0) + (if (s.getAfterburner()) 140.0 else 0.0)
            }

            dial$default(
               this, g, this.words("FTIT", "Т ГАЗОВ"), "°C", 0.0, 1000.0, 50.0, 200.0, var10000, 300.0, 850.0, 900.0, null, null, null, 0, 30720, null
            )
            break
         case 19:
            this.ammo(g, s.getAmmo())
            break
         case 20:
            this.fuel(g, 0.72)
            break
         case 21:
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
            )
            break
         case 22:
            dial$default(this, g, this.words("TACH", "ОБОРОТЫ"), "x100", 0.0, 35.0, 1.0, 5.0, 23.5, null, null, 31.0, null, null, null, 0, 31488, null)
            break
         case 23:
            this.clock(g, null)
            break
         case 24:
            dial$default(this, g, this.words("OIL TEMP", "Т МАСЛА"), "°C", 0.0, 150.0, 5.0, 25.0, 74.0, 60.0, 95.0, 120.0, null, null, null, 0, 30720, null)
            break
         case 25:
            dial$default(
               this, g, this.words("VOLTS", "ВОЛЬТ"), this.words("DC", "В"), 0.0, 30.0, 1.0, 5.0, 27.5, 24.0, 29.0, null, null, null, null, 0, 31744, null
            )
            break
         case 26:
            dial$default(this, g, this.words("HYD PRESS", "ГИДРО"), "x100", 0.0, 40.0, 1.0, 10.0, 30.0, 25.0, 34.0, null, null, null, null, 0, 31744, null)
            break
         case 27:
            dial$default(this, g, this.words("OXYGEN", "КИСЛОРОД"), "x100", 0.0, 20.0, 1.0, 5.0, 16.0, null, null, 0.0, 3.0, null, null, 0, 29440, null)
            break
         default:
            throw NoWhenBranchMatchedException()
      }

      this.glass(g)
   }

   private fun sweep(v: Double, lo: Double, hi: Double): Double {
      return -135.0 + (RangesKt.coerceIn(v, lo, hi) - lo) / (hi - lo) * 270.0
   }

   private fun dial(
      g: GuiGraphics,
      title: String,
      unit: String,
      lo: Double,
      hi: Double,
      minor: Double,
      major: Double,
      value: Double,
      greenFrom: Double? = null,
      greenTo: Double? = null,
      redFrom: Double? = null,
      redTo: Double? = null,
      amberFrom: Double? = null,
      amberTo: Double? = null,
      digits: Int = 0
   ) {
      val v: DisplayDraw = DisplayDraw.INSTANCE
      val a: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val `$this$dial_u24lambda_u241`: DisplayDraw.Shapes = a
      if (greenFrom != null) {
         dial$lambda$1$arc(hi, lo, a, greenFrom, greenTo ?: hi, -12601008)
      }

      if (amberFrom != null) {
         dial$lambda$1$arc(hi, lo, a, amberFrom, amberTo ?: hi, -867792)
      }

      if (redFrom != null) {
         dial$lambda$1$arc(hi, lo, a, redFrom, redTo ?: hi, -2083798)
      }

      var vx: Double = lo

      while (vx <= hi + 1.0E-6) {
         val isMajor: Boolean = Math.abs(vx / major - MathKt.roundToInt(vx / major).toDouble()) < 1.0E-6
         `$this$dial_u24lambda_u241`.tick(
            128.0F, 128.0F, INSTANCE.sweep(vx, lo, hi), 120.0F - (float)(if (isMajor) 26 else 14), 118.0F, if (isMajor) 5.0F else 2.5F, INSTANCE.getMARK()
         )
         vx += minor
      }

      a.draw()

      for (double vxx = lo; vxx <= hi + 1.0E-6; vxx += major) {
         val var31: Double = Math.toRadians(this.sweep(vxx, lo, hi))
         val var10000: java.lang.String
         if (digits > 0) {
            val var27: Locale = Locale.ROOT
            val var33: java.lang.String = "%.$digitsf"
            val var29: Array<Any> = new Object[]{vxx}
            var10000 = java.lang.String.format(var27, var33, Arrays.copyOf(var29, var29.length))
         } else {
            var10000 = if (vxx == Math.floor(vxx)) java.lang.String.valueOf(vxx.toInt()) else java.lang.String.valueOf(vxx)
         }

         DisplayDraw.INSTANCE
            .text(
               g, var10000, 128.0F + Math.sin(var31).toFloat() * 76.0F, 128.0F - Math.cos(var31).toFloat() * 76.0F, 1.9F, this.getLABEL(), DisplayDraw.Align.CENTER
            )
      }

      DisplayDraw.INSTANCE.text(g, title, 128.0F, 170.0F, 1.5F, this.getLABEL(), DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(g, unit, 128.0F, 90.0F, 1.4F, this.getLABEL(), DisplayDraw.Align.CENTER)
      needle$default(this, g, this.sweep(value, lo, hi), 102.0F, 7.0F, 0, 0.0F, 48, null)
   }

   private fun needle(g: GuiGraphics, deg: Double, length: Float, width: Float, color: Int = this.getNEEDLE(), tail: Float = 22.0F) {
      val a: Double = Math.toRadians(deg)
      val sx: Float = Math.sin(a).toFloat()
      val sy: Float = -(Math.cos(a).toFloat())
      val px: Float = -sy
      val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
      val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val w: Float = width / 2
      val tipX: Float = 128.0F + sx * length
      val tipY: Float = 128.0F + sy * length
      val bx: Float = 128.0F - sx * tail
      val by: Float = 128.0F - sy * tail
      `s$iv`.poly(
         new float[]{
            bx + px * (w + 2.toFloat()),
            128.0F - sy * tail + sx * (w + 2.toFloat()),
            tipX + sx * 2.toFloat(),
            tipY + sy * 2.toFloat(),
            bx - px * (w + 2.toFloat()),
            128.0F - sy * tail - sx * (w + 2.toFloat())
         },
         -16777216
      )
      `s$iv`.poly(new float[]{bx + px * w, by + sx * w, tipX, tipY, bx - px * w, by - sx * w}, color)
      if (INSTANCE.getRu() && color == INSTANCE.getNEEDLE()) {
         `s$iv`.poly(
            new float[]{
               bx + (tipX - bx) * 0.72F + px * w * (1.toFloat() - 0.72F),
               by + (tipY - by) * 0.72F + sx * w * (1.toFloat() - 0.72F),
               tipX,
               tipY,
               bx + (tipX - bx) * 0.72F - px * w * (1.toFloat() - 0.72F),
               by + (tipY - by) * 0.72F - sx * w * (1.toFloat() - 0.72F)
            },
            -2083798
         )
      }

      `s$iv`.disc(128.0F, 128.0F, 11.0F, 0.0F, -14013910, 24)
      `s$iv`.disc(128.0F, 128.0F, 6.0F, 0.0F, -7697782, 24)
      `s$iv`.draw()
   }

   private fun altimeter(g: GuiGraphics, s: FlightDisplayState) {
      val feet: DisplayDraw = DisplayDraw.INSTANCE
      val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val `$this$altimeter_u24lambda_u243`: DisplayDraw.Shapes = `s$iv`

      for (int k = 0; k < 50; k++) {
         `$this$altimeter_u24lambda_u243`.tick(
            128.0F, 128.0F, k.toDouble() * 7.2, if (k % 5 == 0) 96.0F else 108.0F, 118.0F, if (k % 5 == 0) 5.0F else 2.5F, INSTANCE.getMARK()
         )
      }

      `s$iv`.draw()

      for (int k = 0; k < 10; k++) {
         val var11: Double = Math.toRadians(var9.toDouble() * 36.0)
         DisplayDraw.INSTANCE
            .text(
               g,
               java.lang.String.valueOf(var9),
               128.0F + Math.sin(var11).toFloat() * 76.0F,
               128.0F - Math.cos(var11).toFloat() * 76.0F,
               2.4F,
               this.getLABEL(),
               DisplayDraw.Align.CENTER
            )
      }

      if (this.getRu()) {
         DisplayDraw.INSTANCE.text(g, "Н", 128.0F, 92.0F, 1.8F, this.getLABEL(), DisplayDraw.Align.CENTER)
         DisplayDraw.INSTANCE.text(g, "x100 М", 128.0F, 166.0F, 1.3F, this.getLABEL(), DisplayDraw.Align.CENTER)
         needle$default(this, g, altimeter$frac(s.getAltitude(), 10000.0), 66.0F, 13.0F, 0, 14.0F, 16, null)
         needle$default(this, g, altimeter$frac(s.getAltitude(), 1000.0), 106.0F, 7.0F, 0, 0.0F, 48, null)
      } else {
         val var10: Double = s.getAltitude() * 3.28084
         DisplayDraw.INSTANCE.text(g, "ALT", 128.0F, 84.0F, 1.5F, this.getLABEL(), DisplayDraw.Align.CENTER)
         DisplayDraw.INSTANCE.text(g, "100 FEET", 128.0F, 102.0F, 1.2F, this.getLABEL(), DisplayDraw.Align.CENTER)
         val var12: Locale = Locale.ROOT
         val var14: Array<Any> = new Object[]{RangesKt.coerceIn(var10, 0.0, 99999.0).toInt() / 10 * 10}
         val var10002: java.lang.String = java.lang.String.format(var12, "%5d", Arrays.copyOf(var14, var14.length))
         this.drum(g, var10002)
         needle$default(this, g, altimeter$frac(var10, 1000.0), 106.0F, 7.0F, 0, 0.0F, 48, null)
      }
   }

   private fun attitude(g: GuiGraphics, s: FlightDisplayState) {
      val inner: Float = 104.0F
      val bank: Double = Math.toRadians(s.getRollRight())
      val roll: Double = if (this.getRu()) 0.0 else bank
      val pitchPx: Float = (float)(RangesKt.coerceIn(s.getPitchUp(), -40.0, 40.0) * 2.4)
      val cr: Float = Math.cos(-roll).toFloat()
      val sr: Float = Math.sin(-roll).toFloat()
      var nx: Int = 0

      val ny: FloatArray
      for (ny = new float[128]; nx < 128; nx++) {
         ny[nx] = if (nx % 2 == 0)
            128.0F + Math.cos.toFloat()((nx / 2 * 2).toDouble() * Math.PI / 64.toDouble()) * inner
            else
            128.0F + Math.sin.toFloat()((nx / 2 * 2).toDouble() * Math.PI / 64.toDouble()) * inner
      }

      val var31: Float = -sr
      val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
      val var33: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val `$this$attitude_u24lambda_u244`: DisplayDraw.Shapes = var33
      DisplayDraw.Shapes.disc$default(var33, 128.0F, 128.0F, 120.0F, inner, -14803426, 0, 32, null)
      val sky: FloatArray = attitude$clip(ny, var31, cr, pitchPx, true)
      if (sky.length >= 6) {
         var33.poly(sky, INSTANCE.getSKY())
      }

      val ground: FloatArray = attitude$clip(ny, var31, cr, pitchPx, false)
      if (ground.length >= 6) {
         var33.poly(ground, INSTANCE.getGROUND())
      }

      val hl: FloatArray = attitude$rot(cr, sr, -inner, pitchPx)
      val hr: FloatArray = attitude$rot(cr, sr, inner, pitchPx)
      var33.line(hl[0], hl[1], hr[0], hr[1], 3.0F, INSTANCE.getMARK())

      val sb: IntArray
      for (int deg : sb) {
         val p2: Float = pitchPx - p1 * 2.4F
         if (!(Math.abs(pitchPx - p1.toFloat() * 2.4F) > inner - 20)) {
            val half: Float = if (Math.abs(p1) == 20) 30.0F else 20.0F
            val a: FloatArray = attitude$rot(cr, sr, -half, p2)
            val b: FloatArray = attitude$rot(cr, sr, half, p2)
            `$this$attitude_u24lambda_u244`.line(a[0], a[1], b[0], b[1], 2.5F, INSTANCE.getMARK())
         }
      }

      for (int a : sb) {
         `$this$attitude_u24lambda_u244`.tick(
            128.0F, 128.0F, var42.toDouble(), 120.0F - (float)(if (var42 % 30 == 0) 16 else 9), 119.0F, if (var42 % 30 == 0) 4.0F else 2.5F, INSTANCE.getMARK()
         )
      }

      val var39: Float = Math.cos.toFloat()(if (INSTANCE.getRu()) bank else 0.0)
      val var37: Float = Math.sin.toFloat()(if (INSTANCE.getRu()) bank else 0.0)
      val var41: FloatArray = if (INSTANCE.getRu())
         attitude$lambda$4$sym(var39, var37, 0.0F, -(inner - 2.toFloat()))
         else
         attitude$rot(cr, sr, 0.0F, -(inner - 2.toFloat()))
      val var43: FloatArray = if (INSTANCE.getRu())
         attitude$lambda$4$sym(var39, var37, -8.0F, -(inner - 16.toFloat()))
         else
         attitude$rot(cr, sr, -8.0F, -(inner - 16.toFloat()))
      val var44: FloatArray = if (INSTANCE.getRu())
         attitude$lambda$4$sym(var39, var37, 8.0F, -(inner - 16.toFloat()))
         else
         attitude$rot(cr, sr, 8.0F, -(inner - 16.toFloat()))
      `$this$attitude_u24lambda_u244`.poly(new float[]{var41[0], var41[1], var43[0], var43[1], var44[0], var44[1]}, -30180)
      if (INSTANCE.getRu()) {
         attitude$lambda$4$bar(`$this$attitude_u24lambda_u244`, var39, var37, -58.0F, 0.0F, 58.0F, 0.0F, 5.0F)
         attitude$lambda$4$bar(`$this$attitude_u24lambda_u244`, var39, var37, 0.0F, 0.0F, 0.0F, -16.0F, 5.0F)
         `$this$attitude_u24lambda_u244`.disc(128.0F, 128.0F, 7.0F, 0.0F, -2083798, 16)
      } else {
         `$this$attitude_u24lambda_u244`.line(62.0F, 128.0F, 102.0F, 128.0F, 7.0F, INSTANCE.getSYMBOL())
         `$this$attitude_u24lambda_u244`.line(154.0F, 128.0F, 194.0F, 128.0F, 7.0F, INSTANCE.getSYMBOL())
         `$this$attitude_u24lambda_u244`.line(102.0F, 125.0F, 102.0F, 140.0F, 5.0F, INSTANCE.getSYMBOL())
         `$this$attitude_u24lambda_u244`.line(154.0F, 125.0F, 154.0F, 140.0F, 5.0F, INSTANCE.getSYMBOL())
         `$this$attitude_u24lambda_u244`.disc(128.0F, 128.0F, 5.0F, 0.0F, INSTANCE.getSYMBOL(), 16)
      }

      var33.draw()
   }

   private fun heading(g: GuiGraphics, s: FlightDisplayState) {
      val h: Double = s.getHeading()
      val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
      val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val `$this$heading_u24lambda_u245`: DisplayDraw.Shapes = `s$iv`

      for (int d = 0; d < 360; d += 5) {
         `$this$heading_u24lambda_u245`.tick(
            128.0F, 128.0F, d.toDouble() - h, if (d % 10 == 0) 98.0F else 108.0F, 118.0F, if (d % 10 == 0) 4.5F else 2.5F, INSTANCE.getMARK()
         )
      }

      `$this$heading_u24lambda_u245`.poly(new float[]{120.0F, 4.0F, 136.0F, 4.0F, 128.0F, 20.0F}, -30180)

      val var12: IntArray
      for (int a : var12) {
         `$this$heading_u24lambda_u245`.tick(128.0F, 128.0F, a.toDouble(), 121.0F, 127.0F, 3.0F, -30180)
      }

      `$this$heading_u24lambda_u245`.line(128.0F, 94.0F, 128.0F, 158.0F, 6.0F, -30180)
      `$this$heading_u24lambda_u245`.line(98.0F, 124.0F, 158.0F, 124.0F, 6.0F, -30180)
      `$this$heading_u24lambda_u245`.line(115.0F, 154.0F, 141.0F, 154.0F, 5.0F, -30180)
      `s$iv`.draw()
      val var15: IntProgression = RangesKt.step(RangesKt.until(0, 360) as IntProgression, 30)
      var var16: Int = var15.getFirst()
      val var17: Int = var15.getLast()
      val var18: Int = var15.getStep()
      if (var18 > 0 && var16 <= var17 || var18 < 0 && var17 <= var16) {
         while (true) {
            val var19: Double = Math.toRadians(var16.toDouble() - h)
            var var10000: java.lang.String
            switch (d) {
               case 0:
                  var10000 = this.words("N", "С")
                  break
               case 90:
                  var10000 = this.words("E", "В")
                  break
               case 180:
                  var10000 = this.words("S", "Ю")
                  break
               case 270:
                  var10000 = this.words("W", "З")
                  break
               default:
                  var10000 = java.lang.String.valueOf(var16 / 10)
            }

            DisplayDraw.INSTANCE
               .text(
                  g,
                  var10000,
                  128.0F + Math.sin(var19).toFloat() * 80.0F,
                  128.0F - Math.cos(var19).toFloat() * 80.0F,
                  if (var16 % 90 == 0) 2.4F else 1.9F,
                  if (var16 % 90 == 0) -867792 else this.getLABEL(),
                  DisplayDraw.Align.CENTER
               )
            if (var16 == var17) {
               break
            }

            var16 += var18
         }
      }
   }

   private fun fuel(g: GuiGraphics, fraction: Double) {
      val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
      val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val k: DisplayDraw.Shapes = `s$iv`

      for (int kx = 0; kx < 17; kx++) {
         k.tick(
            128.0F,
            128.0F,
            -90.0 + kx.toDouble() * 11.25,
            if (kx % 4 == 0) 94.0F else 107.0F,
            118.0F,
            if (kx % 4 == 0) 5.0F else 2.5F,
            if (kx < 2) -2083798 else INSTANCE.getMARK()
         )
      }

      `s$iv`.draw()
      val var11: Array<java.lang.String>
      val var10000: Array<java.lang.String> = var11 = if (this.getRu())
         new java.lang.String[]{"0", "1", "2", "3", "4"}
         else
         new java.lang.String[]{"0", "3", "6", "9", "12"}
      var var14: Int = 0

      for (int var15 = var10000.length; var14 < var15; var14++) {
         val var16: java.lang.String = var11[var14]
         val var17: Double = Math.toRadians(-90.0 + var14.toDouble() * 45.0)
         DisplayDraw.INSTANCE
            .text(g, var16, 128.0F + Math.sin(var17).toFloat() * 74.0F, 128.0F - Math.cos(var17).toFloat() * 74.0F, 1.9F, this.getLABEL(), DisplayDraw.Align.CENTER)
      }

      DisplayDraw.INSTANCE.text(g, this.words("FUEL QTY", "ТОПЛИВО"), 128.0F, 168.0F, 1.5F, this.getLABEL(), DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(g, this.words("LBS x1000", "Т"), 128.0F, 188.0F, 1.2F, this.getLABEL(), DisplayDraw.Align.CENTER)
      needle$default(this, g, -90.0 + RangesKt.coerceIn(fraction, 0.0, 1.0) * 180.0, 102.0F, 7.0F, 0, 0.0F, 48, null)
   }

   private fun clock(g: GuiGraphics, dayTime: Long?) {
      val minutes: DisplayDraw = DisplayDraw.INSTANCE
      val seconds: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val `$this$clock_u24lambda_u247`: DisplayDraw.Shapes = seconds

      for (int k = 0; k < 60; k++) {
         `$this$clock_u24lambda_u247`.tick(
            128.0F, 128.0F, k.toDouble() * 6.0, if (k % 5 == 0) 100.0F else 110.0F, 118.0F, if (k % 5 == 0) 5.0F else 2.0F, INSTANCE.getMARK()
         )
      }

      seconds.draw()

      for (int k = 1; k < 13; k++) {
         val var16: Double = Math.toRadians(var14.toDouble() * 30.0)
         DisplayDraw.INSTANCE
            .text(
               g,
               java.lang.String.valueOf(var14),
               128.0F + Math.sin(var16).toFloat() * 80.0F,
               128.0F - Math.cos(var16).toFloat() * 80.0F,
               2.0F,
               this.getLABEL(),
               DisplayDraw.Align.CENTER
            )
      }

      if (dayTime == null) {
         needle$default(this, g, 305.0, 66.0F, 10.0F, 0, 12.0F, 16, null)
         needle$default(this, g, 60.0, 104.0F, 6.0F, 0, 0.0F, 48, null)
      } else {
         val var15: Double = (dayTime % 24000L + 24000L) % 24000L / 1000.0 * 60.0 + 360.0
         val var17: Double = dayTime % 1000L * 3.6 % 60.0
         needle$default(this, g, var15 / 60.0 * 30.0, 66.0F, 10.0F, 0, 12.0F, 16, null)
         needle$default(this, g, var15 % 60.0 * 6.0, 104.0F, 6.0F, 0, 0.0F, 48, null)
         val var18: Double = Math.toRadians(var17 * 6.0)
         val `this_$ivx`: DisplayDraw = DisplayDraw.INSTANCE
         val `s$ivx`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
         `s$ivx`.line(
            128.0F - Math.sin(var18).toFloat() * 20.toFloat(),
            128.0F + Math.cos(var18).toFloat() * 20.toFloat(),
            128.0F + Math.sin(var18).toFloat() * 106.0F,
            128.0F - Math.cos(var18).toFloat() * 106.0F,
            2.0F,
            -30180
         )
         `s$ivx`.draw()
      }
   }

   private fun raltAngle(h: Double): Double {
      val c: Double = RangesKt.coerceIn(h, 0.0, 1000.0)
      return if (c <= 100.0) -150.0 + c / 100.0 * 150.0 else 0.0 + (c - 100.0) / 900.0 * 150.0
   }

   private fun radarAlt(g: GuiGraphics, s: FlightDisplayState) {
      val h: DoubleArray = new double[]{
         0.0, 10.0, 20.0, 30.0, 40.0, 50.0, 60.0, 70.0, 80.0, 90.0, 100.0, 200.0, 300.0, 400.0, 500.0, 600.0, 700.0, 800.0, 900.0, 1000.0
      }
      val var19: DisplayDraw = DisplayDraw.INSTANCE
      val `$i$f$shapes`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      var `s$iv`: DisplayDraw.Shapes = `$i$f$shapes`

      for (double m : h) {
         `s$iv`.tick(
            128.0F,
            128.0F,
            INSTANCE.raltAngle(shown),
            120.0F - (float)(if (shown % 20.0 == 0.0 && shown <= 100.0 || shown % 200.0 == 0.0) 26 else 13),
            118.0F,
            if (shown % 20.0 == 0.0 && shown <= 100.0 || shown % 200.0 == 0.0) 5.0F else 2.5F,
            INSTANCE.getMARK()
         )
      }

      val var37: DoubleArray
      for (double m : var37) {
         `s$iv`.tick(128.0F, 128.0F, INSTANCE.raltAngle(m), 110.0F, 118.0F, 2.0F, INSTANCE.getMARK())
      }

      val a: Double = Math.toRadians(INSTANCE.raltAngle(60.0))
      `s$iv`.poly(
         new float[]{
            128.0F + Math.sin(a).toFloat() * 118.0F,
            128.0F - Math.cos(a).toFloat() * 118.0F,
            128.0F + Math.sin(a - 0.06).toFloat() * 96.0F,
            128.0F - Math.cos(a - 0.06).toFloat() * 96.0F,
            128.0F + Math.sin(a + 0.06).toFloat() * 96.0F,
            128.0F - Math.cos(a + 0.06).toFloat() * 96.0F
         },
         -867792
      )
      `$i$f$shapes`.draw()

      val var22: DoubleArray
      for (double m : var22) {
         val ax: Double = Math.toRadians(this.raltAngle(var28))
         val var40: Double = if (this.getRu()) var28 else var28 * 5
         DisplayDraw.INSTANCE
            .text(
               g,
               if (var40 >= 1000.0)
                  "${StringsKt.removeSuffix(java.lang.String.valueOf(var40 / 1000.toDouble()), ".0")}k"
                  else
                  java.lang.String.valueOf(var40.toInt()),
               128.0F + Math.sin(ax).toFloat() * 76.0F,
               128.0F - Math.cos(ax).toFloat() * 76.0F,
               1.8F,
               this.getLABEL(),
               DisplayDraw.Align.CENTER
            )
      }

      DisplayDraw.INSTANCE.text(g, this.words("RAD ALT", "РВ"), 128.0F, 84.0F, 1.5F, this.getLABEL(), DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(g, this.words("FEET", "М"), 128.0F, 102.0F, 1.3F, this.getLABEL(), DisplayDraw.Align.CENTER)
      var var10000: java.lang.Double = s.getRadarAltitude()
      if (var10000 != null) {
         val var29: Double = var10000.doubleValue()
         var10000 = if (INSTANCE.getRu()) var29 else var29 * 3.28084 / 5.toDouble()
      } else {
         var10000 = null
      }

      if (var10000 != null && !(var10000 > 1000.0)) {
         val var27: Locale = Locale.ROOT
         val var32: Array<Any> = new Object[]{if (this.getRu()) var10000.doubleValue().toInt() else (int)(var10000 * 5.toDouble())}
         val var10002: java.lang.String = java.lang.String.format(var27, "%4d", Arrays.copyOf(var32, var32.length))
         this.drum(g, var10002)
         needle$default(this, g, this.raltAngle(var10000), 102.0F, 7.0F, 0, 0.0F, 48, null)
      } else {
         val `this_$ivx`: DisplayDraw = DisplayDraw.INSTANCE
         `s$iv` = DisplayDraw.Shapes(g)
         `s$iv`.poly(new float[]{102.0F, 156.0F, 154.0F, 156.0F, 154.0F, 180.0F, 102.0F, 180.0F}, -2083798)
         `s$iv`.draw()
         DisplayDraw.INSTANCE.text(g, this.words("OFF", "ОТКЛ"), 128.0F, 169.0F, 1.8F, this.getNEEDLE(), DisplayDraw.Align.CENTER)
         needle$default(this, g, 165.0, 102.0F, 7.0F, 0, 0.0F, 48, null)
      }
   }

   internal fun slipFraction(pathRight: Double?): Double {
      return RangesKt.coerceIn((pathRight ?: 0.0) / 10.0, -1.0, 1.0)
   }

   private fun turnSlip(g: GuiGraphics, s: FlightDisplayState) {
      val rate: Double = 25.0 * RangesKt.coerceIn(s.getYawRate() / 9.0, -1.6, 1.6)
      val slip: Double = this.slipFraction$superbwarfare(s.getPathRight())
      val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
      val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val `$this$turnSlip_u24lambda_u2412`: DisplayDraw.Shapes = `s$iv`

      val bx: IntArray
      for (int a : bx) {
         `$this$turnSlip_u24lambda_u2412`.tick(128.0F, 128.0F, a.toDouble(), 90.0F, 116.0F, 6.0F, INSTANCE.getMARK())
      }

      for (int a : bx) {
         `$this$turnSlip_u24lambda_u2412`.tick(128.0F, 128.0F, var26.toDouble(), 98.0F, 116.0F, 3.0F, INSTANCE.getMARK())
      }

      `$this$turnSlip_u24lambda_u2412`.poly(
         new float[]{62.0F, 180.0F - 15.toFloat(), 194.0F, 180.0F - 15.toFloat(), 194.0F, 180.0F + 15.toFloat(), 62.0F, 180.0F + 15.toFloat()}, -16119286
      )
      `$this$turnSlip_u24lambda_u2412`.poly(
         new float[]{62.0F, 180.0F - 15.toFloat(), 194.0F, 180.0F - 15.toFloat(), 194.0F, 180.0F - 12.toFloat(), 62.0F, 180.0F - 12.toFloat()}, -12961222
      )
      `$this$turnSlip_u24lambda_u2412`.poly(
         new float[]{62.0F, 180.0F + 12.toFloat(), 194.0F, 180.0F + 12.toFloat(), 194.0F, 180.0F + 15.toFloat(), 62.0F, 180.0F + 15.toFloat()}, -12961222
      )
      `$this$turnSlip_u24lambda_u2412`.line(115.0F, 180.0F - 15.toFloat(), 115.0F, 180.0F + 15.toFloat(), 2.5F, INSTANCE.getMARK())
      `$this$turnSlip_u24lambda_u2412`.line(141.0F, 180.0F - 15.toFloat(), 141.0F, 180.0F + 15.toFloat(), 2.5F, INSTANCE.getMARK())
      val var22: Float = 128.0F + slip.toFloat() * 46.0F
      `$this$turnSlip_u24lambda_u2412`.disc(128.0F + slip.toFloat() * 46.0F, 180.0F + Math.abs(slip).toFloat() * 3.0F, 11.0F, 0.0F, -15066598, 24)
      `$this$turnSlip_u24lambda_u2412`.disc(var22, 180.0F + Math.abs(slip).toFloat() * 3.0F, 9.0F, 0.0F, -1513248, 24)
      `s$iv`.draw()
      DisplayDraw.INSTANCE.text(g, this.words("TURN", "ПОВОРОТ"), 128.0F, 84.0F, 1.5F, this.getLABEL(), DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(g, this.words("L", "Л"), 78.0F, 118.0F, 1.6F, this.getLABEL(), DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(g, this.words("R", "П"), 178.0F, 118.0F, 1.6F, this.getLABEL(), DisplayDraw.Align.CENTER)
      needle$default(this, g, rate, 94.0F, 9.0F, 0, 10.0F, 16, null)
   }

   private fun ammo(g: GuiGraphics, rounds: Int?) {
      val text: DisplayDraw = DisplayDraw.INSTANCE
      val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      `s$iv`.poly(new float[]{54.0F, 94.0F, 202.0F, 94.0F, 202.0F, 162.0F, 54.0F, 162.0F}, -12961222)
      `s$iv`.poly(new float[]{58.0F, 98.0F, 198.0F, 98.0F, 198.0F, 158.0F, 58.0F, 158.0F}, -16448251)
      `s$iv`.disc(
         128.0F, 190.0F, 12.0F, 0.0F, if (rounds != null && rounds != Integer.MAX_VALUE && IntRange(1, 49).contains(rounds)) -2083798 else -12578800, 24
      )
      `s$iv`.draw()
      val var16: java.lang.String
      if (rounds == null) {
         var16 = "----"
      } else if (rounds == Integer.MAX_VALUE) {
         var16 = "∞"
      } else {
         val var12: Locale = Locale.ROOT
         val var13: Array<Any> = new Object[]{RangesKt.coerceIn(rounds, 0, 9999)}
         var16 = java.lang.String.format(var12, "%4d", Arrays.copyOf(var13, var13.length))
      }

      var var10006: Int
      label30: {
         var17 = DisplayDraw.INSTANCE
         if (rounds != null) {
            if (rounds == 0) {
               var10006 = -2083798
               break label30
            }
         }

         var10006 = this.getNEEDLE()
      }

      var17.text(g, var16, 128.0F, 130.0F, 4.2F, var10006, DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(g, this.words("ROUNDS", "СНАРЯДЫ"), 128.0F, 68.0F, 1.7F, this.getLABEL(), DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(g, this.words("LOW", "МАЛО"), 128.0F, 212.0F, 1.2F, this.getLABEL(), DisplayDraw.Align.CENTER)
   }

   private fun asiAngle(v: Double): Double {
      val top: Double = if (this.getRu()) 1600.0 else 850.0
      val knee: Double = if (this.getRu()) 400.0 else 250.0
      val c: Double = RangesKt.coerceIn(v, 0.0, top)
      return if (c <= knee) -150.0 + c / knee * 130.0 else -20.0 + (c - knee) / (top - knee) * 170.0
   }

   private fun airspeed(g: GuiGraphics, s: FlightDisplayState) {
      val top: Double = if (this.getRu()) 1600.0 else 850.0
      val minor: Double = if (this.getRu()) 20.0 else 10.0
      val major: Double = if (this.getRu()) 200.0 else 100.0
      val value: Double = if (this.getRu()) s.getSpeedKmh() else s.getSpeedKmh() / 1.852
      val v: DisplayDraw = DisplayDraw.INSTANCE
      val a: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val `$this$airspeed_u24lambda_u2414`: DisplayDraw.Shapes = a

      for (double vx = 0.0; vx <= top + 1.0E-6; vx += minor) {
         val `$this$airspeed_u24lambda_u2415`: Boolean = vx % major == 0.0
         if (vx <= (if (INSTANCE.getRu()) 400.0 else 250.0) || vx % (minor * 5) == 0.0) {
            `$this$airspeed_u24lambda_u2414`.tick(
               128.0F,
               128.0F,
               INSTANCE.asiAngle(vx),
               120.0F - (float)(if (`$this$airspeed_u24lambda_u2415`) 26 else 13),
               118.0F,
               if (`$this$airspeed_u24lambda_u2415`) 5.0F else 2.5F,
               INSTANCE.getMARK()
            )
         }
      }

      a.draw()

      for (double vxx = 0.0; vxx <= top + 1.0E-6; vxx += major) {
         val var26: Double = Math.toRadians(this.asiAngle(vxx))
         DisplayDraw.INSTANCE
            .text(
               g,
               java.lang.String.valueOf((int)(vxx / 100.toDouble())),
               128.0F + Math.sin(var26).toFloat() * 76.0F,
               128.0F - Math.cos(var26).toFloat() * 76.0F,
               2.1F,
               this.getLABEL(),
               DisplayDraw.Align.CENTER
            )
      }

      DisplayDraw.INSTANCE.text(g, this.words("AIRSPEED", "УС"), 128.0F, 84.0F, 1.5F, this.getLABEL(), DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(g, this.words("KNOTS x100", "КМ/Ч x100"), 128.0F, 102.0F, 1.2F, this.getLABEL(), DisplayDraw.Align.CENTER)
      if (!this.getRu()) {
         val var28: Locale = Locale.ROOT
         val var31: Array<Any> = new Object[]{RangesKt.coerceIn(value, 0.0, 999.0).toInt()}
         val var10002: java.lang.String = java.lang.String.format(var28, "%3d", Arrays.copyOf(var31, var31.length))
         this.drum(g, var10002)
         val var27: Double = this.asiAngle(750.0)
         val `this_$ivx`: DisplayDraw = DisplayDraw.INSTANCE
         val `s$ivx`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
         val var33: DisplayDraw.Shapes = `s$ivx`

         for (int k = 0; k < 6; k++) {
            val t0: Double = Math.toRadians(var27)
            var33.line(
               128.0F + Math.sin(t0).toFloat() * (30.0F + k.toFloat() * 14.0F),
               128.0F - Math.cos(t0).toFloat() * (30.0F + k.toFloat() * 14.0F),
               128.0F + Math.sin(t0).toFloat() * (30.0F + k.toFloat() * 14.0F + 14.0F),
               128.0F - Math.cos(t0).toFloat() * (30.0F + k.toFloat() * 14.0F + 14.0F),
               5.0F,
               if (k % 2 == 0) -2083798 else INSTANCE.getMARK()
            )
         }

         `s$ivx`.draw()
      }

      needle$default(this, g, this.asiAngle(value), 102.0F, 7.0F, 0, 0.0F, 48, null)
   }

   private fun drum(g: GuiGraphics, text: String) {
      val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
      val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      `s$iv`.poly(
         new float[]{
            128.0F - 62.0F / 2.toFloat() - 3.toFloat(),
            168.0F - 26.0F / 2.toFloat() - 3.toFloat(),
            128.0F + 62.0F / 2.toFloat() + 3.toFloat(),
            168.0F - 26.0F / 2.toFloat() - 3.toFloat(),
            128.0F + 62.0F / 2.toFloat() + 3.toFloat(),
            168.0F + 26.0F / 2.toFloat() + 3.toFloat(),
            128.0F - 62.0F / 2.toFloat() - 3.toFloat(),
            168.0F + 26.0F / 2.toFloat() + 3.toFloat()
         },
         -12961222
      )
      `s$iv`.poly(
         new float[]{
            128.0F - 62.0F / 2.toFloat(),
            168.0F - 26.0F / 2.toFloat(),
            128.0F + 62.0F / 2.toFloat(),
            168.0F - 26.0F / 2.toFloat(),
            128.0F + 62.0F / 2.toFloat(),
            168.0F + 26.0F / 2.toFloat(),
            128.0F - 62.0F / 2.toFloat(),
            168.0F + 26.0F / 2.toFloat()
         },
         -16448251
      )
      `s$iv`.draw()
      DisplayDraw.INSTANCE.text(g, text, 128.0F, 168.0F + 1.0F, 2.2F, this.getNEEDLE(), DisplayDraw.Align.CENTER)
   }

   private fun vviAngle(v: Double): Double {
      val top: Double = if (this.getRu()) 100.0 else 6.0
      val c: Double = RangesKt.coerceIn(v, -top, top)
      return -90.0 + Math.signum(c) * 180.0 * Math.sqrt(Math.abs(c) / top)
   }

   private fun vvi(g: GuiGraphics, s: FlightDisplayState) {
      var var10000: DoubleArray
      if (this.getRu()) {
         var10000 = new double[]{0.0, 5.0, 10.0, 20.0, 30.0, 50.0, 70.0, 100.0}
      } else {
         var10000 = new double[]{0.0, 0.5, 1.0, 2.0, 3.0, 4.0, 6.0}
      }

      if (this.getRu()) {
         var10000 = new double[]{1.0, 2.0, 3.0, 4.0, 6.0, 7.0, 8.0, 9.0, 15.0, 25.0, 40.0, 60.0, 80.0, 90.0}
      } else {
         var10000 = new double[]{0.1, 0.2, 0.3, 0.4, 0.6, 0.7, 0.8, 0.9, 1.5, 2.5, 3.5, 5.0}
      }

      if (this.getRu()) {
         var10000 = new double[]{0.0, 5.0, 10.0, 20.0, 50.0, 100.0}
      } else {
         var10000 = new double[]{0.0, 0.5, 1.0, 2.0, 4.0, 6.0}
      }

      val var27: Double = if (this.getRu()) 100.0 else 6.0
      val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
      val m: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val `$this$vvi_u24lambda_u2417`: DisplayDraw.Shapes = m

      val marks: DoubleArray
      for (double mx : marks) {
         val a: DoubleArray
         for (double sign : a) {
            if (mx != 0.0 || !(sign < 0.0)) {
               `$this$vvi_u24lambda_u2417`.tick(128.0F, 128.0F, INSTANCE.vviAngle(mx * sign), 94.0F, 118.0F, 5.0F, INSTANCE.getMARK())
            }
         }
      }

      val var23: DoubleArray
      for (double mxx : var23) {
         val var40: DoubleArray
         for (double signx : var40) {
            `$this$vvi_u24lambda_u2417`.tick(128.0F, 128.0F, INSTANCE.vviAngle(mxx * signx), 107.0F, 118.0F, 2.5F, INSTANCE.getMARK())
         }
      }

      m.draw()

      val var25: DoubleArray
      for (double mxxx : var25) {
         val var33: DoubleArray
         for (double signx : var33) {
            if (mxxx != 0.0 && mxxx != var27 || !(signx < 0.0)) {
               val var42: Double = Math.toRadians(this.vviAngle(mxxx * signx))
               DisplayDraw.INSTANCE
                  .text(
                     g,
                     if (mxxx == Math.floor(mxxx)) java.lang.String.valueOf(mxxx.toInt()) else ".5",
                     128.0F + Math.sin(var42).toFloat() * 76.0F,
                     128.0F - Math.cos(var42).toFloat() * 76.0F,
                     1.9F,
                     this.getLABEL(),
                     DisplayDraw.Align.CENTER
                  )
            }
         }
      }

      DisplayDraw.INSTANCE.text(g, this.words("UP", "ВВЕРХ"), 98.0F, 102.0F, 1.3F, this.getLABEL(), DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(g, this.words("DN", "ВНИЗ"), 98.0F, 154.0F, 1.3F, this.getLABEL(), DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(g, this.words("VERT", "ВАР"), 156.0F, 104.0F, 1.5F, this.getLABEL(), DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(g, this.words("1000 FPM", "М/С"), 156.0F, 152.0F, 1.1F, this.getLABEL(), DisplayDraw.Align.CENTER)
      needle$default(
         this, g, this.vviAngle(if (this.getRu()) s.getVerticalSpeed() else s.getVerticalSpeed() * 196.85 / 1000.0), 102.0F, 7.0F, 0, 0.0F, 48, null
      )
   }

   public fun resetPeaks() {
      peakHigh = 1.0
      peakLow = 1.0
   }

   private fun gMeter(g: GuiGraphics, s: FlightDisplayState) {
      val var10000: java.lang.Double = s.getLiftG()
      val load: Double = var10000 ?: 1.0
      if (s.getLiftG() != null) {
         peakHigh = Math.max(peakHigh, load)
         peakLow = Math.min(peakLow, load)
      }

      dial$default(
         this, g, this.words("ACCEL", "ПЕРЕГРУЗКА"), this.words("G UNITS", "n"), -3.0, 9.0, 0.5, 1.0, load, null, null, 7.5, 9.0, null, null, 0, 29440, null
      )
      val hi: Double = Math.toRadians(this.sweep(peakHigh, -3.0, 9.0))
      val lo: Double = Math.toRadians(this.sweep(peakLow, -3.0, 9.0))
      val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
      val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      `s$iv`.line(128.0F, 128.0F, 128.0F + Math.sin(hi).toFloat() * 90.0F, 128.0F - Math.cos(hi).toFloat() * 90.0F, 3.0F, -30180)
      `s$iv`.line(128.0F, 128.0F, 128.0F + Math.sin(lo).toFloat() * 90.0F, 128.0F - Math.cos(lo).toFloat() * 90.0F, 3.0F, -30180)
      `s$iv`.draw()
      needle$default(this, g, this.sweep(load, -3.0, 9.0), 102.0F, 7.0F, 0, 0.0F, 48, null)
   }

   private fun rwr(g: GuiGraphics, r: RwrDisplayState) {
      if (this.getRu()) {
         AvionicsPagesPainter.INSTANCE.paintSpo15Gauge(g, r, 128.0F, 128.0F, 120.0F)
      } else {
         val outer: Float = 110.0F
         val blink: Boolean = System.currentTimeMillis() / 250L % 2L == 0L
         val green: Int = -12128150
         val dimGreen: Int = -14783954
         val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
         val a: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
         val `$this$rwr_u24lambda_u2419`: DisplayDraw.Shapes = a
         DisplayDraw.Shapes.disc$default(a, 128.0F, 128.0F, 120.0F, 0.0F, -16381433, 0, 32, null)
         DisplayDraw.Shapes.disc$default(a, 128.0F, 128.0F, 110.0F, 110.0F - 2.5F, -14783954, 0, 32, null)
         DisplayDraw.Shapes.disc$default(a, 128.0F, 128.0F, 110.0F * 0.62F, 110.0F * 0.62F - 2.0F, -14783954, 0, 32, null)
         DisplayDraw.Shapes.disc$default(a, 128.0F, 128.0F, 110.0F * 0.28F, 110.0F * 0.28F - 2.0F, -14783954, 0, 32, null)
         val x: IntProgression = RangesKt.step(RangesKt.until(0, 360) as IntProgression, 30)
         var y: Int = x.getFirst()
         var color: Int = x.getLast()
         val label: Int = x.getStep()
         if (label > 0 && y <= color || label < 0 && color <= y) {
            while (true) {
               `$this$rwr_u24lambda_u2419`.tick(128.0F, 128.0F, y.toDouble(), outer - (float)(if (y % 90 == 0) 14 else 8), outer, 3.0F, dimGreen)
               if (y == color) {
                  break
               }

               y += label
            }
         }

         `$this$rwr_u24lambda_u2419`.line(128.0F, 114.0F, 128.0F, 140.0F, 3.0F, -12128150)
         `$this$rwr_u24lambda_u2419`.line(116.0F, 127.0F, 140.0F, 127.0F, 3.0F, -12128150)
         `$this$rwr_u24lambda_u2419`.line(122.0F, 139.0F, 134.0F, 139.0F, 3.0F, -12128150)
         a.draw()

         for (RwrDisplayState.Threat t : r.getThreats()) {
            val ax: Double = Math.toRadians(var22.getBearing())
            val var24: Float = RangesKt.coerceIn((float)(outer.toDouble() * (0.92 - 0.62 * var22.getProximity())), outer * 0.3F, outer * 0.92F)
            val var25: Float = 128.0F + Math.sin(ax).toFloat() * var24
            val var26: Float = 128.0F - Math.cos(ax).toFloat() * var24
            color = if (var22.getType() === RwrDisplayState.Type.MISSILE) -2083798 else (if (var22.getTracking()) -867792 else green)
            if (var22.getType() != RwrDisplayState.Type.MISSILE || blink) {
               val `this_$ivx`: DisplayDraw = DisplayDraw.INSTANCE
               val `s$ivx`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
               switch (GaugePainter.WhenMappings.$EnumSwitchMapping$1[t.getType().ordinal()]) {
                  case 1:
                     `s$ivx`.line(var25 - 14.toFloat(), var26 - 6.toFloat(), var25, var26 - 18.toFloat(), 3.0F, color)
                     `s$ivx`.line(var25, var26 - 18.toFloat(), var25 + 14.toFloat(), var26 - 6.toFloat(), 3.0F, color)
                     break
                  case 2:
                     `s$ivx`.line(var25, var26 - 15.0F, var25 + 15.0F, var26, 3.0F, color)
                     `s$ivx`.line(var25 + 15.0F, var26, var25, var26 + 15.0F, 3.0F, color)
                     `s$ivx`.line(var25, var26 + 15.0F, var25 - 15.0F, var26, 3.0F, color)
                     `s$ivx`.line(var25 - 15.0F, var26, var25, var26 - 15.0F, 3.0F, color)
                  case 3:
                     break
                  default:
                     throw NoWhenBranchMatchedException()
               }

               if (var22.getTracking() && var22.getType() != RwrDisplayState.Type.MISSILE) {
                  `s$ivx`.disc(var25, var26, 19.0F, 16.0F, color, 32)
               }

               `s$ivx`.draw()
               var var10000: java.lang.String
               switch (GaugePainter.WhenMappings.$EnumSwitchMapping$1[t.getType().ordinal()]) {
                  case 1:
                     var10000 = "F"
                     break
                  case 2:
                     var10000 = "M"
                     break
                  case 3:
                     var10000 = "S"
                     break
                  default:
                     throw NoWhenBranchMatchedException()
               }

               DisplayDraw.INSTANCE.text(g, var10000, var25, var26 + 1.0F, 2.0F, color, DisplayDraw.Align.CENTER)
            }
         }

         if (r.getLocked()) {
            DisplayDraw.INSTANCE.text(g, "LOCK", 128.0F, 128.0F - outer * 0.45F, 1.7F, -867792, DisplayDraw.Align.CENTER)
         }

         if (r.getLaunch() && blink) {
            DisplayDraw.INSTANCE.text(g, "LAUNCH", 128.0F, 128.0F + outer * 0.45F, 1.9F, -2083798, DisplayDraw.Align.CENTER)
         }

         if (!r.getLive()) {
            DisplayDraw.INSTANCE.text(g, this.words("RWR", "СПО"), 128.0F, 128.0F + outer * 0.45F, 1.5F, dimGreen, DisplayDraw.Align.CENTER)
         }
      }
   }

   private fun rotorRpm(g: GuiGraphics, s: FlightDisplayState) {
      val var10000: java.lang.Double = s.getRotorRpm()
      val n2: Double = (var10000 ?: 0.0) * 100.0
      val nr: Double = RangesKt.coerceAtLeast(n2 - 1.0, 0.0)
      dial$default(
         this, g, this.words("ROTOR", "НЕСУЩИЙ"), this.words("% RPM", "% ОБ"), 0.0, 110.0, 5.0, 10.0, n2, 95.0, 105.0, 105.0, null, null, null, 0, 30720, null
      )
      this.needle(g, this.sweep(nr, 0.0, 110.0), 90.0F, 6.0F, -30180, 14.0F)
      DisplayDraw.INSTANCE.text(g, "N2", 88.0F, 194.0F, 1.3F, this.getNEEDLE(), DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(g, "NR", 168.0F, 194.0F, 1.3F, -30180, DisplayDraw.Align.CENTER)
   }

   private fun glass(g: GuiGraphics) {
      val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
      val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val `$this$glass_u24lambda_u2421`: DisplayDraw.Shapes = `s$iv`
      val steps: Int = 24

      for (int k = 0; k < steps; k++) {
         val a0: Double = Math.toRadians(-70.0 + k.toDouble() * 50.0 / steps.toDouble())
         val a1: Double = Math.toRadians(-70.0 + (k + 1).toDouble() * 50.0 / steps.toDouble())
         `$this$glass_u24lambda_u2421`.poly(
            new float[]{
               128.0F + Math.sin(a0).toFloat() * 110.0F,
               128.0F - Math.cos(a0).toFloat() * 110.0F,
               128.0F + Math.sin(a1).toFloat() * 110.0F,
               128.0F - Math.cos(a1).toFloat() * 110.0F,
               128.0F + Math.sin(a1).toFloat() * 94.0F,
               128.0F - Math.cos(a1).toFloat() * 94.0F,
               128.0F + Math.sin(a0).toFloat() * 94.0F,
               128.0F - Math.cos(a0).toFloat() * 94.0F
            },
            419430399
         )
      }

      `s$iv`.draw()
   }

   @JvmStatic
   fun `dial$lambda$1$arc`(`$hi`: Double, `$lo`: Double, `$this_shapes`: DisplayDraw.Shapes, a: Double, b: Double, color: Int) {
      var v: Double = a
      val step: Double = (`$hi` - `$lo`) / 90

      while (v < b) {
         val n: Double = Math.min(v + step, b)
         val t0: Double = Math.toRadians(INSTANCE.sweep(v, `$lo`, `$hi`))
         val t1: Double = Math.toRadians(INSTANCE.sweep(n, `$lo`, `$hi`))
         `$this_shapes`.poly(
            new float[]{
               128.0F + Math.sin(t0).toFloat() * 108.0F,
               128.0F - Math.cos(t0).toFloat() * 108.0F,
               128.0F + Math.sin(t0).toFloat() * 118.0F,
               128.0F - Math.cos(t0).toFloat() * 118.0F,
               128.0F + Math.sin(t1).toFloat() * 118.0F,
               128.0F - Math.cos(t1).toFloat() * 118.0F,
               128.0F + Math.sin(t1).toFloat() * 108.0F,
               128.0F - Math.cos(t1).toFloat() * 108.0F
            },
            color
         )
         v = n
      }
   }

   @JvmStatic
   fun `altimeter$frac`(alt: Double, period: Double): Double {
      return (alt % period + period) % period / period * 360.0
   }

   @JvmStatic
   fun `attitude$rot`(cr: Float, sr: Float, x: Float, y: Float): FloatArray {
      return new float[]{128.0F + x * cr - y * sr, 128.0F + x * sr + y * cr}
   }

   @JvmStatic
   fun `attitude$side`(nx: Float, ny: Float, pitchPx: Float, x: Float, y: Float): Float {
      return -((x - 128.0F) * nx + (y - 128.0F) * ny - pitchPx)
   }

   @JvmStatic
   fun `attitude$clip`(circle: FloatArray, nx: Float, ny: Float, pitchPx: Float, keepSky: Boolean): FloatArray {
      val out: ArrayList = ArrayList()
      val n: Int = circle.length / 2

      for (int k = 0; k < n; k++) {
         val ax: Float = circle[2 * k]
         val ay: Float = circle[2 * k + 1]
         val bx: Float = circle[(2 * k + 2) % circle.length]
         val by: Float = circle[(2 * k + 3) % circle.length]
         val da: Float = attitude$side(nx, ny, pitchPx, ax, ay) * (if (keepSky) 1 else -1)
         val db: Float = attitude$side(nx, ny, pitchPx, bx, by) * (if (keepSky) 1 else -1)
         if (da >= 0.0F) {
            out.add(ax)
            out.add(ay)
         }

         if (da >= 0.0F != db >= 0.0F) {
            val t: Float = da / (da - db)
            out.add(ax + (bx - ax) * (da / (da - db)))
            out.add(ay + (by - ay) * t)
         }
      }

      return CollectionsKt.toFloatArray(out)
   }

   @JvmStatic
   fun `attitude$lambda$4$sym`(cb: Float, sb: Float, x: Float, y: Float): FloatArray {
      return new float[]{128.0F + x * cb - y * sb, 128.0F + x * sb + y * cb}
   }

   @JvmStatic
   fun `attitude$lambda$4$bar`(`$this_shapes`: DisplayDraw.Shapes, cb: Float, sb: Float, ax: Float, ay: Float, bx: Float, by: Float, w: Float) {
      val p: FloatArray = attitude$lambda$4$sym(cb, sb, ax, ay)
      val q: FloatArray = attitude$lambda$4$sym(cb, sb, bx, by)
      `$this_shapes`.line(p[0], p[1], q[0], q[1], w, INSTANCE.getSYMBOL())
   }

      public enum class Kind(live: Boolean) {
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
      FILLER_OXYGEN(false)
      public final val live: Boolean
      @JvmStatic
      public GaugePainter.Kind.Companion Companion = GaugePainter.Kind.Companion(null);
      @JvmStatic
      private java.util.Map<java.lang.String, GaugePainter.Kind> byName

      init {
         this.live = live
      }

      @JvmStatic
      fun getEntries(): EnumEntries<GaugePainter.Kind> {
         return $ENTRIES
      }

      @JvmStatic
      fun {
         val `$this$associateBy$iv`: Array<Any> = values()
         val `destination$iv$iv`: java.util.Map = LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(`$this$associateBy$iv`.length), 16))

         for (Object element$iv$iv : $this$associateBy$iv) {
            `destination$iv$iv`.put(((GaugePainter.Kind)`element$iv$iv`).name(), `element$iv$iv`)
         }

         byName = `destination$iv$iv`
      }

            public companion object {
         private final val byName: Map<String, com.atsuishio.superbwarfare.client.flightdisplay.GaugePainter.Kind>

         public fun of(name: String?): com.atsuishio.superbwarfare.client.flightdisplay.GaugePainter.Kind? {
            if (name != null) {
               val var10000: java.lang.String = name.toUpperCase(Locale.ROOT)
               if (var10000 != null) {
                  return GaugePainter.Kind.access$getByName$cp().get(var10000) as GaugePainter.Kind
               }
            }

            return null
         }
      }
   }

   public enum class Style {
      AMERICAN,
      SOVIET      @JvmStatic
      public GaugePainter.Style.Companion Companion = GaugePainter.Style.Companion(null);
      @JvmStatic
      private Regex SOVIET_LINE = Regex("(mig|su|yak|il|tu|an|mi|ka|j|h|q|fc)_?\\d.*")

      @JvmStatic
      fun getEntries(): EnumEntries<GaugePainter.Style> {
         return $ENTRIES
      }

      public companion object {
         private final val SOVIET_LINE: Regex

         public fun of(id: String): com.atsuishio.superbwarfare.client.flightdisplay.GaugePainter.Style {
            val name: java.lang.String = StringsKt.removePrefix(StringsKt.substringAfter$default(id, ':', null, 2, null), "heli_")
            if (name == "j_26") {
               return GaugePainter.Style.AMERICAN
            } else {
               return if (!(name == "m_50a") && !GaugePainter.Style.access$getSOVIET_LINE$cp().matches(name))
                  GaugePainter.Style.AMERICAN
                  else
                  GaugePainter.Style.SOVIET
            }
         }
      }
   }
}
