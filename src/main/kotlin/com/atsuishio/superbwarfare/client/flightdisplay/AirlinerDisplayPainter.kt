package com.atsuishio.superbwarfare.client.flightdisplay

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import java.util.ArrayList
import java.util.Arrays
import kotlin.enums.EnumEntries
import kotlin.math.MathKt
import net.minecraft.client.gui.GuiGraphics

internal object AirlinerDisplayPainter {
   private const val SIZE: Int = 512
   private const val SPEED_SCALE: Double = 0.3265
   private const val HELI_SPEED_SCALE: Double = 0.62
   private const val SEA_LEVEL: Double = 63.0
   private final var p: DisplayPalette = DisplayPalette.CRT
   private final var lastKnots: Double = java.lang.Double.NaN
   private final var lastNanos: Long
   private final var trend: Double
   private const val ADI_L: Int = 128
   private const val ADI_R: Int = 392
   private const val ADI_T: Int = 96
   private const val ADI_B: Int = 420
   private const val ADI_CX: Float = 260.0F
   private const val ADI_CY: Float = 250.0F
   private const val PX_PER_DEG: Float = 7.2F

   public fun resetState() {
      lastKnots = java.lang.Double.NaN
      lastNanos = 0L
      trend = 0.0
   }

   public fun paint(
      g: GuiGraphics,
      page: com.atsuishio.superbwarfare.client.flightdisplay.AirlinerDisplayPainter.Page,
      s: FlightDisplayState,
      scale: Int,
      palette: DisplayPalette,
      airlinerFailures: Boolean = false,
      engineCount: Int = 2
   ) {
      p = palette
      g.fill(0, 0, 512, 512, p.getBlack())
      val engines: Int = RangesKt.coerceIn(engineCount, 2, 4)
      switch (AirlinerDisplayPainter.WhenMappings.$EnumSwitchMapping$0[page.ordinal()]) {
         case 1:
            this.eadi(g, s, scale)
            break
         case 2:
            this.ehsi(g, s, scale)
            break
         case 3:
            this.eicasUpper(g, s, airlinerFailures, engines)
            break
         case 4:
            this.eicasLower(g, s, airlinerFailures, engines)
            break
         default:
            throw NoWhenBranchMatchedException()
      }

      palette.finish(g, 512)
   }

   internal fun speedScale(s: FlightDisplayState): Double {
      return if (s.isHelicopter()) 0.62 else 0.3265
   }

   internal fun knots(s: FlightDisplayState): Double {
      return s.getSpeedKmh() / this.speedScale$superbwarfare(s) / 1.852
   }

   private fun airborne(s: FlightDisplayState): Boolean {
      val var10000: java.lang.Double = s.getRadarAltitude()
      return (var10000 ?: 99.0) > 1.5
   }

   private fun spool(s: FlightDisplayState): Double {
      val var2: Double
      if (s.getEngineRunning()) {
         val var10000: java.lang.Double = s.getThrottle()
         var2 = RangesKt.coerceIn(var10000 ?: 0.0, 0.0, 1.0)
      } else {
         var2 = 0.0
      }

      return var2
   }

   private fun eadi(g: GuiGraphics, s: FlightDisplayState, scale: Int) {
      DisplayDraw.INSTANCE.scissor(512, 128, 96, 392, 420, scale)
      val pose: PoseStack = g.pose()
      pose.pushPose()
      pose.translate(260.0F, 250.0F, 0.0F)
      pose.mulPose(Axis.ZP.rotationDegrees(-(s.getRollRight().toFloat())))
      pose.translate(0.0F, (float)(s.getPitchUp() * 7.2F.toDouble()), 0.0F)
      val deg: DisplayDraw = DisplayDraw.INSTANCE
      val r: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val fdRoll: DisplayDraw.Shapes = r
      r.rect(-700.0F, -1600.0F, 700.0F, 0.0F, p.getSky())
      r.rect(-700.0F, 0.0F, 700.0F, 1600.0F, p.getGround())
      r.rect(-700.0F, -2.0F, 700.0F, 2.0F, p.getWhite())

      for (double degx = -30.0; degx <= 30.0; degx += 2.5) {
         if (degx != 0.0 && Math.abs(degx - s.getPitchUp()) < 22.0) {
            fdRoll.rect(
               -(if (degx % 10.0 == 0.0) 62.0F else (if (degx % 5.0 == 0.0) 30.0F else 14.0F)),
               (float)(-degx * 7.2F.toDouble()) - 1.5F,
               if (degx % 10.0 == 0.0) 62.0F else (if (degx % 5.0 == 0.0) 30.0F else 14.0F),
               (float)(-degx * 7.2F.toDouble()) + 1.5F,
               p.getWhite()
            )
         }
      }

      r.draw()

      for (double degxx = -30.0; degxx <= 30.0; degxx += 10.0) {
         if (degxx != 0.0 && degxx % 10.0 == 0.0 && Math.abs(degxx - s.getPitchUp()) < 22.0) {
            val var25: Float = (-degxx * 7.2F).toFloat()
            val var28: java.lang.String = java.lang.String.valueOf(MathKt.roundToInt(Math.abs(degxx)))
            DisplayDraw.INSTANCE.text(g, var28, -70.0F, var25, 1.7F, p.getWhite(), DisplayDraw.Align.RIGHT)
            DisplayDraw.INSTANCE.text(g, var28, 70.0F, var25, 1.7F, p.getWhite(), DisplayDraw.Align.LEFT)
         }
      }

      pose.popPose()
      val `this_$ivx`: DisplayDraw = DisplayDraw.INSTANCE
      val `s$ivx`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      `s$ivx`.disc(260.0F, 250.0F, 400.0F, 196.0F, p.getBlack(), 72)
      `s$ivx`.draw()
      RenderSystem.disableScissor()
      val var27: Float = 186.0F
      val var30: Float = RangesKt.coerceIn.toFloat()(-s.getRollRight() * 3.0, -90.0, 90.0)
      val var10001: java.lang.Double = s.getPathUp()
      val var32: Float = RangesKt.coerceIn.toFloat()((s.getPitchUp() - (var10001 ?: s.getPitchUp())) * 7.2F.toDouble(), -90.0, 90.0)
      var `this_$ivxx`: DisplayDraw = DisplayDraw.INSTANCE
      var `s$ivxx`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val var41: DisplayDraw.Shapes = `s$ivxx`

      val ra: IntArray
      for (int a : ra) {
         var41.tick(260.0F, 250.0F, it.toDouble(), var27, var27 + (if (Math.abs(it) != 30 && Math.abs(it) != 60) 10.0F else 18.0F), 3.0F, p.getWhite())
      }

      var41.tri(250.0F, 250.0F - var27 - 20.0F, 270.0F, 250.0F - var27 - 20.0F, 260.0F, 250.0F - var27 - 2.0F, p.getWhite())
      var41.line(260.0F + var30, 150.0F, 260.0F + var30, 350.0F, 4.0F, p.getMagenta())
      var41.line(160.0F, 250.0F + var32, 360.0F, 250.0F + var32, 4.0F, p.getMagenta())

      for (float side : var47) {
         val var62: Float = 260.0F + var59 * 40.0F
         val l: Float = Math.min(260.0F + var59 * 40.0F, 260.0F + var59 * 110.0F)
         val rr: Float = Math.max(260.0F + var59 * 40.0F, 260.0F + var59 * 110.0F)
         var41.rect(l - 3.0F, 243.0F, rr + 3.0F, 257.0F, p.getWhite())
         var41.rect(l, 246.0F, rr, 254.0F, p.getBlack())
         val leg: Float = if (var59 < 0.0F) var62 - 10.0F else var62
         var41.rect((if (var59 < 0.0F) var62 - 10.0F else var62) - 3.0F, 243.0F, (if (var59 < 0.0F) var62 - 10.0F else var62) + 13.0F, 280.0F, p.getWhite())
         var41.rect(leg, 246.0F, leg + 10.0F, 277.0F, p.getBlack())
      }

      var41.rect(253.0F, 243.0F, 267.0F, 257.0F, p.getWhite())
      var41.rect(256.0F, 246.0F, 264.0F, 254.0F, p.getBlack())

      for (int k = -2; k < 3; k++) {
         if (var52 == 0) {
            var41.rect(258.0F, 470.0F, 262.0F, 486.0F, p.getWhite())
         } else {
            var41.disc(260.0F + var52.toFloat() * 42.0F, 478.0F, 6.0F, 3.5F, p.getWhite(), 16)
         }
      }

      for (int kx = -2; kx < 3; kx++) {
         if (kx == 0) {
            var41.rect(444.0F, 248.0F, 460.0F, 252.0F, p.getWhite())
         } else {
            var41.disc(452.0F, 250.0F + kx.toFloat() * 42.0F, 6.0F, 3.5F, p.getWhite(), 16)
         }
      }

      `s$ivxx`.draw()
      pose.pushPose()
      pose.translate(260.0F, 250.0F, 0.0F)
      pose.mulPose(Axis.ZP.rotationDegrees(-(s.getRollRight().toFloat())))
      `this_$ivxx` = DisplayDraw.INSTANCE
      `s$ivxx` = DisplayDraw.Shapes(g)
      `s$ivxx`.tri(-10.0F, -var27 + 18.0F, 10.0F, -var27 + 18.0F, 0.0F, -var27 + 2.0F, p.getWhite())
      `s$ivxx`.draw()
      pose.popPose()
      this.speedTape(g, s, scale)
      val var35: Double = s.getVerticalSpeed()
      val var10000: java.lang.String
      if (!this.airborne(s)) {
         var10000 = "TO"
      } else {
         val var64: java.lang.Double = s.getThrottle()
         var10000 = if ((var64 ?: 0.0) > 0.97) "THR" else "SPD"
      }

      val var49: java.util.Iterator = CollectionsKt.listOf(
            new java.lang.String[]{
               var10000,
               if (!this.airborne(s)) "TO" else (if (Math.abs(s.getRollRight()) > 3.0) "HDG SEL" else "HDG HOLD"),
               if (!this.airborne(s)) "TO" else (if (Math.abs(var35) < 1.0) "ALT HOLD" else "V/S")
            }
         )
         .iterator()
      var var55: Int = 0

      while (var49.hasNext()) {
         val var58: Int = var55++
         DisplayDraw.INSTANCE.text(g, var49.next() as java.lang.String, 150.0F + var58.toFloat() * 112.0F, 38.0F, 1.9F, p.getGreen(), DisplayDraw.Align.CENTER)
         if (var58 > 0) {
            g.fill(150 + var58 * 112 - 56, 22, 150 + var58 * 112 - 54, 54, p.getWhite())
         }
      }

      DisplayDraw.INSTANCE.text(g, "FD", 470.0F, 38.0F, 1.9F, p.getGreen(), DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(g, "GS", 30.0F, 470.0F, 1.9F, p.getWhite(), DisplayDraw.Align.LEFT)
      DisplayDraw.INSTANCE
         .text(g, java.lang.String.valueOf(MathKt.roundToInt(this.knots$superbwarfare(s))), 30.0F, 494.0F, 2.2F, p.getWhite(), DisplayDraw.Align.LEFT)
      DisplayDraw.INSTANCE.text(g, "DH200", 488.0F, 418.0F, 1.8F, p.getGreen(), DisplayDraw.Align.RIGHT)
      val var65: java.lang.Double = s.getRadarAltitude()
      val var66: java.lang.Double = if (var65 != null) var65.doubleValue() * 3.2808 else null
      if (var66 != null && var66 < 2500.0) {
         DisplayDraw.INSTANCE
            .text(
               g,
               java.lang.String.valueOf(MathKt.roundToInt(Math.floor(var66 / 10.0) * 10.toDouble())),
               488.0F,
               446.0F,
               2.4F,
               if (var66 < 200.0) p.getAmber() else p.getWhite(),
               DisplayDraw.Align.RIGHT
            )
      }
   }

   private fun speedTape(g: GuiGraphics, s: FlightDisplayState, scale: Int) {
      val kt: Double = this.knots$superbwarfare(s)
      val var10000: Double
      if (s != FlightDisplayState.STILL) {
         var x0: Long
         x0 = System.nanoTime()
         val cy: Double = lastKnots
         label48:
         if (!java.lang.Double.isInfinite(lastKnots) && !java.lang.Double.isNaN(cy) && 1L <= x0 - lastNanos && x0 - lastNanos < 1000000001L) {
            trend = trend + ((kt - lastKnots) / ((x0 - lastNanos) / 1.0E9) * 10.0 - trend) * 0.15
            break label48
         } else {
            trend = 0.0
         }

         lastKnots = kt
         lastNanos = x0
         var10000 = trend
      } else {
         var10000 = 0.0
      }

      val x1: Int = 98
      val var19: Float = 250.0F
      val pxPerKt: Float = 3.0F
      DisplayDraw.INSTANCE.scissor(512, 22, 96, 98 + 30, 420, scale)
      g.fill(98, 96, 98 + 3, 420, p.getWhite())

      for (int v = Math.floor.toInt()((kt - 60) / 10.0) * 10; v <= kt + 60; v += 10) {
         if (v >= 30) {
            val tip: Float = var19 - (float)((v - kt) * pxPerKt)
            g.fill(
               x1 - 14,
               (int)(var19 - (float)((v.toDouble() - kt) * pxPerKt.toDouble()) - 1.5F),
               x1,
               (int)(var19 - (float)((v.toDouble() - kt) * pxPerKt.toDouble()) + 1.5F),
               p.getWhite()
            )
            if (v % 20 == 0) {
               DisplayDraw.INSTANCE.text(g, java.lang.String.valueOf(v), x1.toFloat() - 20.0F, tip, 2.0F, p.getWhite(), DisplayDraw.Align.RIGHT)
            }
         }
      }

      if (Math.abs(var10000) > 2.0) {
         val var20: Float = var19 - RangesKt.coerceIn((float)(var10000 * pxPerKt.toDouble()), -150.0F, 150.0F)
         DisplayDraw.INSTANCE.line(g, x1.toFloat() + 12.0F, var19, x1.toFloat() + 12.0F, var20, 3.0F, p.getGreen())
         DisplayDraw.INSTANCE
            .triangle(
               g,
               x1.toFloat() + 4.0F,
               var20 + (if (var10000 > 0.0) 1.0F else -1.0F) * 12.0F,
               x1.toFloat() + 20.0F,
               var20 + (if (var10000 > 0.0) 1.0F else -1.0F) * 12.0F,
               x1.toFloat() + 12.0F,
               var20,
               p.getGreen()
            )
      }

      RenderSystem.disableScissor()
      g.fill(22 - 2, (int)(var19 - 22.toFloat()), x1 + 2, (int)(var19 + 22.toFloat()), p.getWhite())
      g.fill(22 + 1, (int)(var19 - 19.toFloat()), x1 - 1, (int)(var19 + 19.toFloat()), p.getBlack())
      DisplayDraw.INSTANCE
         .text(
            g,
            java.lang.String.valueOf(RangesKt.coerceAtLeast(MathKt.roundToInt(kt), 30)),
            x1.toFloat() - 6.0F,
            var19,
            2.4F,
            p.getWhite(),
            DisplayDraw.Align.RIGHT
         )
   }

   private fun ehsi(g: GuiGraphics, s: FlightDisplayState, scale: Int) {
      val cx: Float = 256.0F
      val cy: Float = 440.0F
      val r: Float = 360.0F
      val hdg: Double = s.getHeading()
      DisplayDraw.INSTANCE.scissor(512, 8, 60, 504, 504, scale)
      val track: DisplayDraw = DisplayDraw.INSTANCE
      val ta: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val `$this$ehsi_u24lambda_u245`: DisplayDraw.Shapes = ta

      for (int d = 0; d < 360; d += 5) {
         val a: Double = INSTANCE.Mth_wrap(gs.toDouble() - hdg)
         if (Math.abs(a) <= 60.0) {
            `$this$ehsi_u24lambda_u245`.tick(cx, cy, a, r - (if (gs % 10 == 0) 20.0F else 11.0F), r, 3.0F, p.getWhite())
         }
      }

      for (double a = -60.0; a < 60.0; a += 0.5) {
         `$this$ehsi_u24lambda_u245`.tick(cx, cy, var32, r - 1.0F, r + 1.0F, 3.0F, p.getWhite())
      }

      for (double b = -50.0; b < 50.0; b += 3.0) {
         `$this$ehsi_u24lambda_u245`.tick(cx, cy, ty, r / 2.toFloat() - 1.5F, r / 2.toFloat() + 1.5F, 3.0F, p.getDim())
      }

      var var10000: java.lang.Double = s.getPathRight()
      `$this$ehsi_u24lambda_u245`.tick(cx, cy, var10000 ?: 0.0, 24.0F, r - 22.0F, 3.0F, p.getWhite())
      ta.draw()
      val var22: IntProgression = RangesKt.step(RangesKt.until(0, 360) as IntProgression, 30)
      var dx: Int = var22.getFirst()
      val var25: Int = var22.getLast()
      val var27: Int = var22.getStep()
      if (var27 > 0 && dx <= var25 || var27 < 0 && var25 <= dx) {
         while (true) {
            val var28: Double = this.Mth_wrap(dx.toDouble() - hdg)
            if (Math.abs(var28) <= 50.0) {
               val var33: Double = Math.toRadians(var28)
               DisplayDraw.INSTANCE
                  .text(
                     g,
                     java.lang.String.valueOf(dx / 10),
                     cx + Math.sin(var33).toFloat() * (r - 40.0F),
                     cy - Math.cos(var33).toFloat() * (r - 40.0F),
                     2.1F,
                     p.getWhite(),
                     DisplayDraw.Align.CENTER
                  )
            }

            if (dx == var25) {
               break
            }

            dx += var27
         }
      }

      var10000 = s.getPathRight()
      val var26: Double = Math.toRadians(var10000 ?: 0.0)
      DisplayDraw.INSTANCE
         .line(
            g,
            cx + Math.sin(var26).toFloat() * (r / 2.toFloat()) - Math.cos(var26).toFloat() * 10.0F,
            cy - Math.cos(var26).toFloat() * (r / 2.toFloat()) - Math.sin(var26).toFloat() * 10.0F,
            cx + Math.sin(var26).toFloat() * (r / 2.toFloat()) + Math.cos(var26).toFloat() * 10.0F,
            cy - Math.cos(var26).toFloat() * (r / 2.toFloat()) + Math.sin(var26).toFloat() * 10.0F,
            3.0F,
            p.getWhite()
         )
      DisplayDraw.INSTANCE
         .text(
            g,
            "10",
            cx + Math.sin(var26).toFloat() * (r / 2.toFloat()) - 22.0F,
            cy - Math.cos(var26).toFloat() * (r / 2.toFloat()),
            1.8F,
            p.getWhite(),
            DisplayDraw.Align.RIGHT
         )
      RenderSystem.disableScissor()
      DisplayDraw.INSTANCE.triangle(g, cx, cy - 26.0F, cx - 16.0F, cy + 10.0F, cx + 16.0F, cy + 10.0F, p.getWhite())
      DisplayDraw.INSTANCE.triangle(g, cx, cy - 18.0F, cx - 10.0F, cy + 5.0F, cx + 10.0F, cy + 5.0F, p.getBlack())
      val var29: Int = MathKt.roundToInt((hdg % 360.0 + 360.0) % 360.0) % 360
      DisplayDraw.INSTANCE.outline(g, 206, 22, 306, 66, 3, p.getWhite())
      val var41: DisplayDraw = DisplayDraw.INSTANCE
      val var34: Array<Any> = new Object[]{if (var29 == 0) 360 else var29}
      var var10002: java.lang.String = java.lang.String.format("%03d", Arrays.copyOf(var34, var34.length))
      var41.text(g, var10002, 256.0F, 46.0F, 2.8F, p.getWhite(), DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(g, "HDG", 198.0F, 46.0F, 2.0F, p.getGreen(), DisplayDraw.Align.RIGHT)
      DisplayDraw.INSTANCE.text(g, "M", 316.0F, 46.0F, 2.0F, p.getGreen(), DisplayDraw.Align.LEFT)
      DisplayDraw.INSTANCE.triangle(g, 248.0F, 68.0F, 264.0F, 68.0F, 256.0F, 80.0F, p.getWhite())
      val var31: Double = this.knots$superbwarfare(s)
      val var42: DisplayDraw = DisplayDraw.INSTANCE
      var var19: Array<Any> = new Object[]{MathKt.roundToInt(var31)}
      var10002 = java.lang.String.format("GS%d", Arrays.copyOf(var19, var19.length))
      var42.text(g, var10002, 18.0F, 30.0F, 1.8F, p.getWhite(), DisplayDraw.Align.LEFT)
      val var43: DisplayDraw = DisplayDraw.INSTANCE
      var19 = new Object[]{MathKt.roundToInt(var31)}
      var10002 = java.lang.String.format("TAS%d", Arrays.copyOf(var19, var19.length))
      var43.text(g, var10002, 18.0F, 56.0F, 1.8F, p.getWhite(), DisplayDraw.Align.LEFT)
      DisplayDraw.INSTANCE.text(g, "MAP", 18.0F, 490.0F, 2.0F, p.getGreen(), DisplayDraw.Align.LEFT)
      DisplayDraw.INSTANCE.text(g, "20", 494.0F, 490.0F, 2.0F, p.getWhite(), DisplayDraw.Align.RIGHT)
   }

   private fun Mth_wrap(d: Double): Double {
      var x: Double = d % 360.0
      if (d % 360.0 >= 180.0) {
         x -= 360.0
      }

      if (x < -180.0) {
         x += 360.0
      }

      return x
   }

   private fun dial(g: GuiGraphics, cx: Float, cy: Float, r: Float, f: Double, limit: Double, text: String, color: Int) {
      val start: Double = 100.0
      val sweep: Double = 210.0
      val boxW: Float = RangesKt.coerceIn(r * 1.85F, 58.0F, 92.0F)
      val boxH: Float = RangesKt.coerceIn(r * 0.7F, 24.0F, 34.0F)
      val bx: Float = cx + r * 0.05F
      val by: Float = cy - r * 0.95F
      val textSize: DisplayDraw = DisplayDraw.INSTANCE
      val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val `$this$dial_u24lambda_u246`: DisplayDraw.Shapes = `s$iv`

      for (double a = 0.0; a < sweep; a += 4.0) {
         `$this$dial_u24lambda_u246`.tick(cx, cy, start + a, r - 1.5F, r + 1.5F, 3.2F, p.getWhite())
      }

      `$this$dial_u24lambda_u246`.tick(cx, cy, start + sweep * limit, r - 4.0F, r + 10.0F, 3.6F, p.getRed())
      `$this$dial_u24lambda_u246`.tick(cx, cy, start + sweep * RangesKt.coerceIn(f, 0.0, 1.05), 0.0F, r - 2.0F, 3.6F, color)
      `$this$dial_u24lambda_u246`.outline(bx, by, bx + boxW, by + boxH, 2.5F, p.getWhite())
      `s$iv`.draw()
      DisplayDraw.INSTANCE.text(g, text, bx + boxW - 5.0F, by + boxH * 0.54F, RangesKt.coerceIn(r / 21.0F, 1.55F, 2.3F), color, DisplayDraw.Align.RIGHT)
   }

   private fun epr(t: Double): Double {
      return 1.0 + 0.62 * Math.pow(t, 1.3)
   }

   private fun n1(t: Double, run: Boolean): Double {
      return if (run) 22.0 + 76.0 * t else 0.0
   }

   private fun egt(t: Double, run: Boolean): Double {
      return if (run) 390.0 + 255.0 * Math.pow(t, 1.2) else 25.0
   }

   internal fun engineColumnXs(engineCount: Int, startX: Float, endX: Float): FloatArray {
      val n: Int = RangesKt.coerceIn(engineCount, 2, 4)
      var var5: Int = 0

      val var6: FloatArray
      for (var6 = new float[n]; var5 < n; var5++) {
         var6[var5] = startX + (endX - startX) * var5 / RangesKt.coerceAtLeast(n - 1, 1)
      }

      return var6
   }

   private fun eicasUpper(g: GuiGraphics, s: FlightDisplayState, airlinerFailures: Boolean, engineCount: Int) {
      val t: Double = this.spool(s)
      val run: Boolean = s.getEngineRunning()
      val altM: Double = s.getAltitude() - 63.0
      val vReal: Double = s.getSpeedKmh() / this.speedScale$superbwarfare(s) / 3.6
      val tat: Double = 15.0 - 0.0065 * altM + vReal * vReal / 2010.0
      val compact: Boolean = engineCount >= 3
      DisplayDraw.INSTANCE.text(g, "TAT", if (engineCount >= 3) 180.0F else 230.0F, 26.0F, 1.75F, p.getCyan(), DisplayDraw.Align.LEFT)
      var var10000: DisplayDraw = DisplayDraw.INSTANCE
      val msgScale: Array<Any> = new Object[]{MathKt.roundToInt(tat)}
      var var10002: java.lang.String = java.lang.String.format("%+dc", Arrays.copyOf(msgScale, msgScale.length))
      var10000.text(g, var10002, if (compact) 224.0F else 274.0F, 26.0F, 1.75F, p.getWhite(), DisplayDraw.Align.LEFT)
      val var28: ArrayList = ArrayList()
      if (airlinerFailures && s != FlightDisplayState.STILL) {
         for (AirlinerFailures.Message m : AirlinerFailures.shown$default(AirlinerFailures.INSTANCE, 0L, 1, null)) {
            val var18: java.util.Collection = var28
            val var45: java.lang.String = tgt.getText()
            var var10001: Int
            switch (AirlinerDisplayPainter.WhenMappings.$EnumSwitchMapping$1[m.getLevel().ordinal()]) {
               case 1:
                  var10001 = p.getRed()
                  break
               case 2:
                  var10001 = p.getAmber()
                  break
               case 3:
                  var10001 = p.getAmber()
                  break
               default:
                  throw NoWhenBranchMatchedException()
            }

            var18.add(TuplesKt.to(var45, var10001))
         }
      }

      if (!run) {
         var var30: Int = 1
         if (1 <= engineCount) {
            while (true) {
               var28.add(TuplesKt.to("ENG $var30 SHUTDOWN", p.getAmber()))
               if (var30 == engineCount) {
                  break
               }

               var30++
            }
         }
      }

      if (s.getHealth() < 0.35) {
         var28.add(TuplesKt.to("FIRE WARN", p.getRed()))
      }

      if (s.getAirbrake() > 0.05 && this.airborne(s)) {
         var28.add(TuplesKt.to("SPEEDBRAKE EXT", p.getAmber()))
      }

      val var46: java.lang.Double = s.getGear()
      val var31: Double = var46 ?: 1.0
      if (0.01 <= var31 && var31 <= 0.99) {
         var28.add(TuplesKt.to("GEAR DISAGREE", p.getAmber()))
      }

      val var47: java.lang.Double = s.getRadarAltitude()
      if ((var47 ?: 9.0E9) * 3.2808 < 800.0 && this.airborne(s)) {
         val var48: java.lang.Double = s.getGear()
         if ((var48 ?: 1.0) < 0.99) {
            var28.add(TuplesKt.to("GEAR NOT DOWN", p.getRed()))
         }
      }

      val var32: Float = if (compact) 1.45F else 1.75F
      val var33: java.util.Iterator = CollectionsKt.take(var28, if (compact) 9 else 11).iterator()
      var var35: Int = 0

      while (var33.hasNext()) {
         val xs: Int = var35++
         val dialR: Pair = var33.next() as Pair
         DisplayDraw.INSTANCE
            .text(
               g,
               dialR.getFirst() as java.lang.String,
               14.0F,
               30.0F + xs.toFloat() * 24.0F,
               var32,
               (dialR.getSecond() as java.lang.Number).intValue(),
               DisplayDraw.Align.LEFT
            )
      }

      val var34: Double = this.epr(0.97)
      var var49: FloatArray
      switch (engineCount) {
         case 3:
            var49 = new float[]{238.0F, 340.0F, 442.0F}
            break
         case 4:
            var49 = new float[]{212.0F, 290.0F, 368.0F, 446.0F}
            break
         default:
            var49 = new float[]{300.0F, 430.0F}
      }

      val var36: FloatArray = var49
      var var50: Float
      switch (engineCount) {
         case 3:
            var50 = 39.0F
            break
         case 4:
            var50 = 32.0F
            break
         default:
            var50 = 48.0F
      }

      val var37: Float = var50
      val var40: Float = (ArraysKt.first(var49) + ArraysKt.last(var49)) * 0.5F
      var var22: Int = 0

      for (int var23 = var49.length; var22 < var23; var22++) {
         val cx: Float = var36[var22]
         var10000 = DisplayDraw.INSTANCE
         var var27: Array<Any> = new Object[]{var34}
         var10002 = java.lang.String.format("%.2f", Arrays.copyOf(var27, var27.length))
         var10000.text(g, var10002, cx + var37 * 0.62F, 62.0F, if (compact) 1.5F else 1.9F, p.getGreen(), DisplayDraw.Align.CENTER)
         var var10005: Double = (this.epr(t) - 1.0) / 0.7
         var27 = new Object[]{this.epr(t)}
         var var10007: java.lang.String = java.lang.String.format("%.2f", Arrays.copyOf(var27, var27.length))
         this.dial(g, cx, 140.0F, var37, var10005, 0.92, var10007, p.getWhite())
         var10005 = this.n1(t, run) / 110.0
         var27 = new Object[]{this.n1(t, run)}
         var10007 = java.lang.String.format("%.1f", Arrays.copyOf(var27, var27.length))
         this.dial(g, cx, 284.0F, var37, var10005, 0.95, var10007, p.getWhite())
         this.dial(g, cx, 428.0F, var37, this.egt(t, run) / 700.0, 0.93, java.lang.String.valueOf(MathKt.roundToInt(this.egt(t, run))), p.getWhite())
         if (var22 == 0) {
            DisplayDraw.INSTANCE.text(g, "EPR", var40, 198.0F, 1.75F, p.getCyan(), DisplayDraw.Align.CENTER)
            DisplayDraw.INSTANCE.text(g, "N1", var40, 342.0F, 1.75F, p.getCyan(), DisplayDraw.Align.CENTER)
            DisplayDraw.INSTANCE.text(g, "EGT", var40, 486.0F, 1.75F, p.getCyan(), DisplayDraw.Align.CENTER)
         }
      }
   }

   private fun eicasLower(g: GuiGraphics, s: FlightDisplayState, airlinerFailures: Boolean, engineCount: Int) {
      val t: Double = this.spool(s)
      val run: Boolean = s.getEngineRunning()
      val n2: Double = if (run) 58.0 + 41.0 * t else 0.0
      val ff: Double = if (run) 0.55 + 4.2 * Math.pow(t, 1.4) else 0.0
      val press: Double = if (run) 40.0 + 58.0 * t else 0.0
      val temp: Double = if (run) 82.0 + 24.0 * t else 30.0
      val vib: Double = if (run) 0.3 + 0.9 * t else 0.0
      var var10000: FloatArray
      switch (engineCount) {
         case 3:
            var10000 = new float[]{244.0F, 346.0F, 448.0F}
            break
         case 4:
            var10000 = new float[]{216.0F, 294.0F, 372.0F, 450.0F}
            break
         default:
            var10000 = new float[]{330.0F, 450.0F}
      }

      val xs: FloatArray = var10000
      var var101: Float
      switch (engineCount) {
         case 3:
            var101 = 38.0F
            break
         case 4:
            var101 = 32.0F
            break
         default:
            var101 = 46.0F
      }

      val dialR: Float = var101
      val var52: Float = (ArraysKt.first(var10000) + ArraysKt.last(var10000)) * 0.5F
      var rows: Int = 0

      for (int compact = var10000.length; rows < compact; rows++) {
         val leftX: Float = xs[rows]
         var var10005: Double = n2 / 110.0
         var divX: Array<Any> = new Object[]{n2}
         var var10007: java.lang.String = java.lang.String.format("%.1f", Arrays.copyOf(divX, divX.length))
         this.dial(g, leftX, 150.0F, dialR, var10005, 0.95, var10007, p.getWhite())
         var10005 = ff / 6.0
         divX = new Object[]{ff}
         var10007 = java.lang.String.format("%.1f", Arrays.copyOf(divX, divX.length))
         this.dial(g, leftX, 326.0F, dialR, var10005, 0.99, var10007, p.getWhite())
         if (rows == 0) {
            DisplayDraw.INSTANCE.text(g, "N2", var52, 206.0F, 1.75F, p.getCyan(), DisplayDraw.Align.CENTER)
            DisplayDraw.INSTANCE.text(g, "FF", var52, 382.0F, 1.75F, p.getCyan(), DisplayDraw.Align.CENTER)
         }
      }

      val var53: java.util.List = CollectionsKt.listOf(
         new Triple[]{
            Triple("OIL PRESS", press, "%.0f"), Triple("OIL TEMP", temp, "%.0f"), Triple("OIL QTY", 18.0, "%.0f"), Triple("VIB", vib, "%.1f")
         }
      )
      val var55: Boolean = engineCount >= 3
      val boxW: Float = if (engineCount >= 3) 46.0F else 74.0F
      val var56: Float = if (engineCount >= 3) 16.0F else 30.0F
      val var58: Float = if (var55) 114.0F else 140.0F
      val var60: Float = (var56 + boxW + (if (var55) 114.0F else 140.0F)) * 0.5F
      val liveFailures: DisplayDraw = DisplayDraw.INSTANCE
      val k: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val hyd: DisplayDraw.Shapes = k
      var valScale: Int = 0

      for (int var33 = rows.size(); k < var33; k++) {
         val row: Float = 70.0F + valScale * 110.0F
         hyd.rect(var60 - 1.5F, 70.0F + valScale.toFloat() * 110.0F - 40.0F, var60 + 1.5F, 70.0F + valScale.toFloat() * 110.0F + 30.0F, p.getWhite())
         hyd.outline(var56, row - 16.0F, var56 + boxW, row + 16.0F, 2.5F, p.getWhite())
         hyd.outline(var58, row - 16.0F, var58 + boxW, row + 16.0F, 2.5F, p.getWhite())
      }

      k.draw()
      val var61: java.util.Iterator = var53.iterator()
      var var63: Int = 0

      while (var61.hasNext()) {
         val kx: Int = var63++
         val var66: Triple = var61.next() as Triple
         val var68: Float = 70.0F + kx * 110.0F
         val var71: Float = if (var55) 1.65F else 2.1F
         val var102: DisplayDraw = DisplayDraw.INSTANCE
         var var74: java.lang.String = var66.getThird() as java.lang.String
         var var78: Array<Any> = new Object[]{var66.getSecond()}
         var var10002: java.lang.String = java.lang.String.format(var74, Arrays.copyOf(var78, var78.length))
         var102.text(g, var10002, var56 + boxW - 5.0F, var68, var71, p.getWhite(), DisplayDraw.Align.RIGHT)
         val var103: DisplayDraw = DisplayDraw.INSTANCE
         var74 = var66.getThird() as java.lang.String
         var78 = new Object[]{var66.getSecond()}
         var10002 = java.lang.String.format(var74, Arrays.copyOf(var78, var78.length))
         var103.text(g, var10002, var58 + boxW - 5.0F, var68, var71, p.getWhite(), DisplayDraw.Align.RIGHT)
         DisplayDraw.INSTANCE
            .text(g, var66.getFirst() as java.lang.String, var60, var68 + 42.0F, if (var55) 1.35F else 1.6F, p.getCyan(), DisplayDraw.Align.CENTER)
      }

      DisplayDraw.INSTANCE.text(g, "x1000 KG/H", var52, 408.0F, 1.45F, p.getCyan(), DisplayDraw.Align.CENTER)
      val var62: Boolean = airlinerFailures && s != FlightDisplayState.STILL
      val var10001: java.lang.Double = s.getFuel()
      val var64: Double = 33.5 * (var10001 ?: 0.8)
      val var67: java.util.List = CollectionsKt.listOf(
         new java.lang.Double[]{
            if (var62) AirlinerFailures.hydQuantity$default(AirlinerFailures.INSTANCE, 0, 0L, 2, null) else 1.0,
            1.0,
            if (var62) AirlinerFailures.hydQuantity$default(AirlinerFailures.INSTANCE, 1, 0L, 2, null) else 1.0
         }
      )
      val var70: java.util.List = CollectionsKt.listOf(
         new java.lang.Double[]{
            var64 * 0.39 * (if (var62) AirlinerFailures.fuelLeft$default(AirlinerFailures.INSTANCE, 0, 0L, 2, null) else 1.0),
            var64 * 0.22,
            var64 * 0.39 * (if (var62) AirlinerFailures.fuelLeft$default(AirlinerFailures.INSTANCE, 1, 0L, 2, null) else 1.0)
         }
      )
      val var76: Array<Pair> = new Pair[2]
      var var80: java.lang.Iterable = var67
      var `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var67, 10))

      for (Object item$iv$iv : var80) {
         val var45: Array<Any> = new Object[]{(v as java.lang.Number).doubleValue()}
         val var104: java.lang.String = java.lang.String.format("%.2f", Arrays.copyOf(var45, var45.length))
         `destination$iv$iv`.add(var104)
      }

      var76[0] = TuplesKt.to("HYD QTY", `destination$iv$iv` as java.util.List)
      var80 = var70
      `destination$iv$iv` = ArrayList(CollectionsKt.collectionSizeOrDefault(var70, 10))

      for (Object item$iv$iv : var80) {
         val var97: Array<Any> = new Object[]{(var91 as java.lang.Number).doubleValue()}
         val var105: java.lang.String = java.lang.String.format("%.1f", Arrays.copyOf(var97, var97.length))
         `destination$iv$iv`.add(var105)
      }

      var76[1] = TuplesKt.to("FUEL", `destination$iv$iv` as java.util.List)
      val var73: java.util.Iterator = CollectionsKt.listOf(var76).iterator()
      var var77: Int = 0

      while (var73.hasNext()) {
         val var82: Int = var77++
         val var84: Pair = var73.next() as Pair
         val y: Float = 450.0F + var82 * 34.0F
         DisplayDraw.INSTANCE.text(g, var84.getFirst() as java.lang.String, 290.0F, 450.0F + var82.toFloat() * 34.0F, 1.6F, p.getCyan(), DisplayDraw.Align.RIGHT)
         val var86: java.util.Iterator = (var84.getSecond() as java.lang.Iterable).iterator()
         var var88: Int = 0

         while (var86.hasNext()) {
            val kx: Int = var88++
            DisplayDraw.INSTANCE
               .text(
                  g,
                  var86.next() as java.lang.String,
                  356.0F + kx.toFloat() * 66.0F,
                  y,
                  1.9F,
                  if ((if (var82 == 0) (var67.get(kx) as java.lang.Number).doubleValue() < 0.3 else (var70.get(kx) as java.lang.Number).doubleValue() < 1.0))
                     p.getAmber()
                     else
                     p.getWhite(),
                  DisplayDraw.Align.RIGHT
               )
         }
      }
   }

   public enum class Page {
      EADI,
      EHSI,
      EICAS_UPPER,
      EICAS_LOWER
      @JvmStatic
      fun getEntries(): EnumEntries<AirlinerDisplayPainter.Page> {
         return $ENTRIES;
      }
   }
}
