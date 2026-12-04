package com.atsuishio.superbwarfare.client.flightdisplay

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import java.util.Arrays
import java.util.Locale
import kotlin.math.MathKt
import net.minecraft.client.gui.GuiGraphics

internal object PrimaryFlightDisplayPainter {
   public const val SIZE: Int = 512
   private const val ADI_L: Int = 128
   private const val ADI_R: Int = 384
   private const val ADI_T: Int = 70
   private const val ADI_B: Int = 390
   private const val ADI_CX: Int = 256
   private const val ADI_CY: Int = 230
   private const val PX_PER_DEG: Double = 6.0
   private const val SPD_L: Int = 22
   private const val SPD_R: Int = 112
   private const val ALT_L: Int = 400
   private const val ALT_R: Int = 470
   private const val VSI_L: Int = 478
   private const val VSI_R: Int = 506
   private const val HDG_T: Int = 448
   private const val HDG_B: Int = 504
   private const val HDG_PX: Double = 4.0

   public fun paint(
      g: GuiGraphics,
      state: FlightDisplayState,
      scale: Int,
      palette: DisplayPalette = DisplayPalette.LCD,
      theme: DisplayTheme = DisplayTheme.US_LEGACY
   ) {
      g.fill(0, 0, 512, 512, palette.getBackground())
      this.attitude(g, state, scale, palette, theme)
      this.speedTape(g, state, scale, palette, theme)
      this.altitudeTape(g, state, scale, palette, theme)
      this.verticalSpeed(g, state, palette)
      this.headingTape(g, state, scale, palette, theme)
      this.headerAndStatus(g, state, palette, theme)
      DisplayDraw.INSTANCE.outline(g, 2, 2, 510, 510, 2, palette.getBezelLine())
      palette.finish(g, 512)
   }

   private fun attitude(g: GuiGraphics, s: FlightDisplayState, scale: Int, p: DisplayPalette, theme: DisplayTheme) {
      DisplayDraw.INSTANCE.scissor(512, 128, 70, 384, 390, scale)
      val pose: PoseStack = g.pose()
      pose.pushPose()
      pose.translate(256.0F, 230.0F, 0.0F)
      pose.mulPose(Axis.ZP.rotationDegrees(-(s.getRollRight().toFloat())))
      pose.translate(0.0F, (float)(s.getPitchUp() * 6.0), 0.0F)
      val deg: DisplayDraw = DisplayDraw.INSTANCE
      val radius: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val `this_$iv`: DisplayDraw.Shapes = radius
      radius.rect(-600.0F, -1400.0F, 600.0F, 0.0F, p.getSky())
      radius.rect(-600.0F, -1400.0F, 600.0F, -160.0F, p.getSkyDeep())
      radius.rect(-600.0F, 0.0F, 600.0F, 1400.0F, p.getGround())
      radius.rect(-600.0F, 160.0F, 600.0F, 1400.0F, p.getGroundDeep())
      radius.rect(-600.0F, -2.0F, 600.0F, 2.0F, p.getWhite())

      for (double degx = -90.0; degx <= 90.0; degx += 2.5) {
         if (degx != 0.0 && Math.abs(degx - s.getPitchUp()) < 26.0) {
            val var15: Float = (-degx * 6.0).toFloat()
            val shown: Boolean = degx % 10.0 == 0.0
            val aoaColor: Float = if (degx % 10.0 == 0.0) 62.0F else (if (degx % 5.0 == 0.0) 34.0F else 14.0F)
            if (shown && degx < 0.0) {
               for (float x = -half; x < half; x += 20.0F) {
                  `this_$iv`.rect(limit, var15 - 1.2F, Math.min(limit + 12.0F, aoaColor), var15 + 1.8F, p.getWhite())
               }
            } else {
               `this_$iv`.rect(-aoaColor, var15 - 1.2F, aoaColor, var15 + 1.8F, p.getWhite())
            }

            if (shown) {
               val var54: Float = if (degx > 0.0) 8.0F else -8.0F
               `this_$iv`.rect(-aoaColor, var15, -aoaColor + 3.0F, var15 + (if (degx > 0.0) 8.0F else -8.0F), p.getWhite())
               `this_$iv`.rect(aoaColor - 3.0F, var15, aoaColor, var15 + var54, p.getWhite())
            }
         }
      }

      radius.draw()

      for (double degxx = -90.0; degxx <= 90.0; degxx += 10.0) {
         if (degxx != 0.0 && degxx % 10.0 == 0.0 && Math.abs(degxx - s.getPitchUp()) < 26.0) {
            val yx: Float = (-degxx * 6.0).toFloat()
            val var25: java.lang.String = java.lang.String.valueOf(MathKt.roundToInt(Math.abs(degxx)))
            DisplayDraw.INSTANCE.text(g, var25, -72.0F, yx, 1.55F, p.getWhite(), DisplayDraw.Align.RIGHT)
            DisplayDraw.INSTANCE.text(g, var25, 72.0F, yx, 1.55F, p.getWhite(), DisplayDraw.Align.LEFT)
         }
      }

      pose.popPose()
      val var24: Float = 142.0F
      val `this_$ivx`: DisplayDraw = DisplayDraw.INSTANCE
      var `s$ivx`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val `$this$attitude_u24lambda_u244`: DisplayDraw.Shapes = `s$ivx`

      val var47: IntArray
      for (int a : var47) {
         `$this$attitude_u24lambda_u244`.tick(
            256.0F, 230.0F, a.toDouble(), var24, var24 + (if (Math.abs(a) != 30 && Math.abs(a) != 60) 9.0F else 16.0F), 3.0F, p.getWhite()
         )
      }

      `$this$attitude_u24lambda_u244`.tri(
         247.0F, 230.toFloat() - var24 - 14.0F, 265.0F, 230.toFloat() - var24 - 14.0F, 256.0F, 230.toFloat() - var24 - 1.0F, p.getWhite()
      )
      `s$ivx`.draw()
      pose.pushPose()
      pose.translate(256.0F, 230.0F, 0.0F)
      pose.mulPose(Axis.ZP.rotationDegrees(-(s.getRollRight().toFloat())))
      val `this_$ivxx`: DisplayDraw = DisplayDraw.INSTANCE
      `s$ivx` = DisplayDraw.Shapes(g)
      `s$ivx`.tri(-9.0F, -var24 + 15.0F, 9.0F, -var24 + 15.0F, 0.0F, -var24 + 1.0F, p.getWhite())
      `s$ivx`.draw()
      pose.popPose()
      if (s.getPathUp() != null && s.getPathRight() != null) {
         val var28: Float = (float)(256 + RangesKt.coerceIn(s.getPathRight() * 6.0, -105.0, 105.0))
         val var32: Float = (float)(230 - RangesKt.coerceIn(s.getPathUp() * 6.0, -120.0, 120.0))
         val `this_$ivxxx`: DisplayDraw = DisplayDraw.INSTANCE
         val `s$ivxx`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
         `s$ivxx`.disc(var28, var32, 11.0F, 8.2F, p.getGreen(), 24)
         `s$ivxx`.line(var28 - 26.0F, var32, var28 - 11.0F, var32, 2.8F, p.getGreen())
         `s$ivxx`.line(var28 + 11.0F, var32, var28 + 26.0F, var32, 2.8F, p.getGreen())
         `s$ivxx`.line(var28, var32 - 11.0F, var28, var32 - 22.0F, 2.8F, p.getGreen())
         `s$ivxx`.draw()
      }

      RenderSystem.disableScissor()
      val `this_$ivxxx`: DisplayDraw = DisplayDraw.INSTANCE
      `s$ivx` = DisplayDraw.Shapes(g)
      attitude$lambda$4$bar(`s$ivx`, p, 148.0F, 218.0F, true)
      attitude$lambda$4$bar(`s$ivx`, p, 294.0F, 364.0F, false)
      `s$ivx`.rect(250.0F, 224.0F, 262.0F, 236.0F, p.getBlack())
      `s$ivx`.rect(252.0F, 226.0F, 260.0F, 234.0F, p.getAmber())
      `s$ivx`.outline(128.0F, 70.0F, 384.0F, 390.0F, 2.0F, p.getFrame())
      `s$ivx`.draw()
      var var10000: java.lang.Double = s.getAngleOfAttack()
      if (var10000 != null) {
         val var38: Double = var10000.doubleValue()
         val var49: java.lang.String = if (theme.getCyrillic()) "УА" else "α"
         val var53: Int = if (Math.abs(var38) > 20.0) p.getRed() else (if (Math.abs(var38) > 14.0) p.getAmber() else p.getGreen())
         val var61: DisplayDraw = DisplayDraw.INSTANCE
         val var56: Locale = Locale.ROOT
         val var59: Array<Any> = new Object[]{var38}
         val var10003: java.lang.String = java.lang.String.format(var56, "%.1f", Arrays.copyOf(var59, var59.length))
         var61.text(g, "$var49 $var10003", 136.0F, 376.0F, 1.35F, var53, DisplayDraw.Align.LEFT)
      }

      var10000 = s.getRadarAltitude()
      if (var10000 != null) {
         val var39: Double = var10000.doubleValue()
         val var50: Double = theme.formatRadarAlt(var39)
         if (var50 < (if (theme.getMetric()) 1500.0 else 5000.0)) {
            DisplayDraw.INSTANCE
               .text(
                  g,
                  "${if (theme.getCyrillic()) "РВ" else "R"} ${MathKt.roundToInt(var50)}",
                  376.0F,
                  376.0F,
                  1.35F,
                  if (var39 < 30.0) p.getAmber() else p.getGreen(),
                  DisplayDraw.Align.RIGHT
               )
         }
      }
   }

   private fun speedTape(g: GuiGraphics, s: FlightDisplayState, scale: Int, p: DisplayPalette, theme: DisplayTheme) {
      g.fill(22, 70, 112, 390, p.getTape())
      DisplayDraw.INSTANCE.scissor(512, 22, 70, 112, 390, scale)
      val v: Double = theme.formatSpeed(s.getSpeedKmh())
      val step: Int = 10
      val majorMod: Int = 50
      val pxPerUnit: Double = if (theme.getMetric()) 2.4 else 3.2
      val span: Int = (170.0 / pxPerUnit).toInt() + 10
      val first: Int = (int)(Math.floor((v - (double)((170.0 / pxPerUnit).toInt() + 10)) / 10.toDouble()) * 10)
      val mark: DisplayDraw = DisplayDraw.INSTANCE
      val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val `$this$speedTape_u24lambda_u247`: DisplayDraw.Shapes = `s$iv`

      for (int markx = Math.max(0, first); markx <= v + span; markx += step) {
         `$this$speedTape_u24lambda_u247`.rect(
            112.toFloat() - (if (markx % majorMod == 0) 16.0F else 9.0F),
            (float)(230.toDouble() - (markx.toDouble() - v) * pxPerUnit) - 1.0F,
            112.0F,
            (float)(230.toDouble() - (markx.toDouble() - v) * pxPerUnit) + 2.0F,
            p.getWhite()
         )
      }

      `s$iv`.draw()

      for (int markx = Math.max(0, first); markx <= v + span; markx += step) {
         if (markx % majorMod == 0) {
            DisplayDraw.INSTANCE
               .text(
                  g,
                  java.lang.String.valueOf(markx),
                  91.0F,
                  (float)(230.toDouble() - (markx.toDouble() - v) * pxPerUnit),
                  1.6F,
                  p.getWhite(),
                  DisplayDraw.Align.RIGHT
               )
         }
      }

      RenderSystem.disableScissor()
      this.readout(g, 16, 116, this.formatInt(v), true, p)
      DisplayDraw.INSTANCE
         .text(
            g,
            if (theme.getCyrillic()) "СКР" else (if (theme.getFrench()) "VIT" else (if (theme.getSwedish()) "FART" else theme.getSpeedUnit())),
            67.0F,
            56.0F,
            1.55F,
            p.getCyan(),
            DisplayDraw.Align.CENTER
         )
      DisplayDraw.INSTANCE.outline(g, 22, 70, 112, 390, 2, p.getFrame())
   }

   private fun altitudeTape(g: GuiGraphics, s: FlightDisplayState, scale: Int, p: DisplayPalette, theme: DisplayTheme) {
      g.fill(400, 70, 470, 390, p.getTape())
      DisplayDraw.INSTANCE.scissor(512, 400, 70, 470, 390, scale)
      val a: Double = theme.formatAlt(s.getAltitude())
      val step: Int = if (theme.getMetric()) 100 else 200
      val majorMod: Int = if (theme.getMetric()) 500 else 1000
      val pxPerUnit: Double = if (theme.getMetric()) 0.16 else 0.08
      val span: Int = (170.0 / pxPerUnit).toInt() + step
      var mark: Int = (int)(Math.floor((a - (double)((170.0 / pxPerUnit).toInt() + step)) / step.toDouble()) * step)
      val altHeader: DisplayDraw = DisplayDraw.INSTANCE
      val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val `$this$altitudeTape_u24lambda_u248`: DisplayDraw.Shapes = `s$iv`

      for (int m = mark; m <= a + span; m += step) {
         `$this$altitudeTape_u24lambda_u248`.rect(
            400.0F,
            (float)(230.toDouble() - (m.toDouble() - a) * pxPerUnit) - 1.0F,
            400.toFloat() + (if (m % majorMod == 0) 16.0F else 9.0F),
            (float)(230.toDouble() - (m.toDouble() - a) * pxPerUnit) + 2.0F,
            p.getWhite()
         )
      }

      `s$iv`.draw()

      for (; mark <= a + span; mark += step) {
         if (mark % majorMod == 0) {
            DisplayDraw.INSTANCE
               .text(
                  g, java.lang.String.valueOf(mark), 420.0F, (float)(230.toDouble() - (mark.toDouble() - a) * pxPerUnit), 1.45F, p.getWhite(), DisplayDraw.Align.LEFT
               )
         }
      }

      RenderSystem.disableScissor()
      this.readout(g, 396, 474, this.formatInt(a), false, p)
      DisplayDraw.INSTANCE
         .text(
            g,
            if (theme.getCyrillic()) "ВЫС" else (if (theme.getSwedish()) "HÖJD" else "ALT ${theme.getAltUnit()}"),
            435.0F,
            56.0F,
            1.45F,
            p.getCyan(),
            DisplayDraw.Align.CENTER
         )
      DisplayDraw.INSTANCE.outline(g, 400, 70, 470, 390, 2, p.getFrame())
   }

   private fun verticalSpeed(g: GuiGraphics, s: FlightDisplayState, p: DisplayPalette) {
      val half: Int = (350 - 110) / 2
      val y: Float = 230 - verticalSpeed$offset((350 - 110) / 2, s.getVerticalSpeed())
      val vs: DisplayDraw = DisplayDraw.INSTANCE
      val label: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val `$this$verticalSpeed_u24lambda_u249`: DisplayDraw.Shapes = label
      label.rect(478.0F, 110.toFloat(), 506.0F, 350.toFloat(), p.getTapeDark())

      val var13: DoubleArray
      for (double mark : var13) {
         val my: Float = 230 - verticalSpeed$offset(half, mark)
         `$this$verticalSpeed_u24lambda_u249`.rect(478.0F, my - 1.0F, 478.toFloat() + (if (mark == 0.0) 14.0F else 7.0F), my + 1.0F, p.getWhite())
      }

      `$this$verticalSpeed_u24lambda_u249`.line(506.0F, 230.0F, 478.0F, y, 3.0F, p.getGreen())
      label.draw()
      val var19: Double = s.getVerticalSpeed()
      if (Math.abs(var19) >= 0.5) {
         DisplayDraw.INSTANCE
            .text(
               g,
               this.formatInt(Math.abs(var19)),
               492.0F,
               if (var19 > 0.0) 110.toFloat() - 12.0F else 350.toFloat() + 12.0F,
               1.4F,
               p.getGreen(),
               DisplayDraw.Align.CENTER
            )
      }
   }

   private fun headingTape(g: GuiGraphics, s: FlightDisplayState, scale: Int, p: DisplayPalette, theme: DisplayTheme) {
      g.fill(128, 448, 384, 504, p.getTape())
      DisplayDraw.INSTANCE.scissor(512, 128, 448, 384, 504, scale)
      val h: Double = s.getHeading()
      val start: Int = (int)(Math.floor((h - 40.toDouble()) / 5.0) * 5)
      val mark: DisplayDraw = DisplayDraw.INSTANCE
      val `$i$f$shapes`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      var it: DisplayDraw.Shapes = `$i$f$shapes`

      for (int markx = start; markx <= h + 40; markx += 5) {
         it.rect(
            (float)(256.toDouble() + (markx.toDouble() - h) * 4.0) - 1.0F,
            448.0F,
            (float)(256.toDouble() + (markx.toDouble() - h) * 4.0) + 2.0F,
            448.toFloat() + (if ((markx % 360 + 360) % 360 % 10 == 0) 14.0F else 8.0F),
            p.getWhite()
         )
      }

      `$i$f$shapes`.draw()

      for (int markx = start; markx <= h + 40; markx += 5) {
         val var19: Int = (markx % 360 + 360) % 360
         if ((markx % 360 + 360) % 360 % 10 == 0) {
            val var22: Float = (float)(256 + (markx - h) * 4.0)
            var var10000: java.lang.String
            switch (norm) {
               case 0:
                  var10000 = if (theme.getCyrillic()) "С" else "N"
                  break
               case 90:
                  var10000 = if (theme.getCyrillic()) "В" else "E"
                  break
               case 180:
                  var10000 = if (theme.getCyrillic()) "Ю" else "S"
                  break
               case 270:
                  var10000 = if (theme.getCyrillic()) "З" else "W"
                  break
               default:
                  var10000 = StringsKt.padStart(java.lang.String.valueOf(var19 / 10), 2, '0')
            }

            DisplayDraw.INSTANCE.text(g, var10000, var22, 480.0F, 1.6F, if (var19 % 90 == 0) p.getCyan() else p.getWhite(), DisplayDraw.Align.CENTER)
         }
      }

      RenderSystem.disableScissor()
      val `this_$ivx`: DisplayDraw = DisplayDraw.INSTANCE
      it = DisplayDraw.Shapes(g)
      it.tri(248.0F, 436.0F, 264.0F, 436.0F, 256.0F, 450.0F, p.getWhite())
      it.rect(226.0F, 418.0F, 286.0F, 438.0F, p.getBlack())
      it.outline(226.0F, 418.0F, 286.0F, 438.0F, 2.0F, p.getWhite())
      it.outline(128.0F, 448.0F, 384.0F, 504.0F, 2.0F, p.getFrame())
      it.draw()
      val var26: Int = MathKt.roundToInt(h) % 360
      DisplayDraw.INSTANCE
         .text(
            g,
            StringsKt.padStart(java.lang.String.valueOf(if (var26 == 0) 360 else var26), 3, '0'),
            256.0F,
            428.0F,
            1.7F,
            p.getWhite(),
            DisplayDraw.Align.CENTER
         )
   }

   private fun headerAndStatus(g: GuiGraphics, s: FlightDisplayState, p: DisplayPalette, theme: DisplayTheme) {
      val mach: java.lang.Double = s.getMach()
      val var10000: java.lang.String
      if (mach == null) {
         var10000 = "---"
      } else if (mach < 1.0) {
         var10000 = ".${StringsKt.padStart(java.lang.String.valueOf(RangesKt.coerceIn(MathKt.roundToInt(mach * 1000.toDouble()), 0, 999)), 3, '0')}"
      } else {
         val deg: Locale = Locale.ROOT
         val fuel: Array<Any> = new Object[]{mach}
         var10000 = java.lang.String.format(deg, "%.2f", Arrays.copyOf(fuel, fuel.length))
      }

      DisplayDraw.INSTANCE.text(g, var10000, 256.0F, 403.0F, 2.0F, p.getGreen(), DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(g, "M", 216.0F, 404.0F, 1.4F, p.getGreen(), DisplayDraw.Align.RIGHT)
      val var29: java.lang.Double = s.getThrottle()
      if (var29 != null) {
         val var17: Double = var29.doubleValue()
         val var12: java.lang.String = if (s.getAfterburner() && theme.getCyrillic())
            "ФОРСАЖ"
            else
            (if (s.getAfterburner()) "AB" else (if (theme.getCyrillic()) "ТЯГА" else (if (theme.getFrench()) "GAZ" else "THR")))
         DisplayDraw.INSTANCE
            .text(
               g,
               if (s.getAfterburner()) var12 else "$var12 ${RangesKt.coerceIn(MathKt.roundToInt(var17 * 100.toDouble()), 0, 999)}%",
               22.0F,
               22.0F,
               1.5F,
               if (s.getAfterburner()) p.getAmber() else p.getCyan(),
               DisplayDraw.Align.LEFT
            )
      }

      val var30: java.lang.Double = s.getLiftG()
      if (var30 != null) {
         val var18: Double = var30.doubleValue()
         val var23: java.lang.String = if (theme.getCyrillic()) "ny" else "G"
         val var31: DisplayDraw = DisplayDraw.INSTANCE
         val var26: Locale = Locale.ROOT
         val var15: Array<Any> = new Object[]{var18}
         val var10003: java.lang.String = java.lang.String.format(var26, "%.1f", Arrays.copyOf(var15, var15.length))
         var31.text(g, "$var23 $var10003", 500.0F, 22.0F, 1.5F, p.getCyan(), DisplayDraw.Align.RIGHT)
      }

      val var32: Pair
      if (s.getAirbrake() > 0.1) {
         var32 = TuplesKt.to(if (theme.getCyrillic()) "ТОРМОЗ" else "SPD BRK", p.getAmber())
      } else if (s.getGear() != null && s.getGear() > 0.85) {
         var32 = TuplesKt.to(if (theme.getCyrillic()) "ШАССИ" else "GEAR DN", p.getGreen())
      } else if (s.getGear() != null && RangesKt.rangeTo(0.05, 0.85).contains(s.getGear())) {
         var32 = TuplesKt.to(if (theme.getCyrillic()) "ШАССИ!" else "GEAR TRN", p.getAmber())
      } else if (s.getWingSweepDegrees() != null) {
         val var16: Int = MathKt.roundToInt(s.getWingSweepDegrees())
         var32 = TuplesKt.to(if (theme.getCyrillic()) "КРЫЛО $var16°" else "SWP $var16°", p.getCyan())
      } else {
         var32 = null
      }

      if (var32 != null) {
         DisplayDraw.INSTANCE
            .text(g, var32.component1() as java.lang.String, 256.0F, 22.0F, 1.5F, (var32.component2() as java.lang.Number).intValue(), DisplayDraw.Align.CENTER)
      }

      val var33: java.lang.Double = s.getFuel()
      if (var33 != null) {
         val var20: Double = var33.doubleValue()
         val var27: java.lang.String = if (theme.getCyrillic()) "ТОПЛ" else "FUEL"
         val var28: Int = RangesKt.coerceIn(MathKt.roundToInt(var20 * 100.0), 0, 100)
         DisplayDraw.INSTANCE.text(g, "$var27 $var28%", 22.0F, 470.0F, 1.3F, if (var28 < 20) p.getAmber() else p.getGreen(), DisplayDraw.Align.LEFT)
      }

      if (s.getWingSweepDegrees() != null && s.getAirbrake() <= 0.1 && (s.getGear() == null || s.getGear() < 0.05)) {
         DisplayDraw.INSTANCE.text(g, "${MathKt.roundToInt(s.getWingSweepDegrees())}°", 498.0F, 470.0F, 1.35F, p.getCyan(), DisplayDraw.Align.RIGHT)
      }
   }

   private fun readout(g: GuiGraphics, x0: Int, x1: Int, value: String, pointRight: Boolean, p: DisplayPalette) {
      val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
      val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      `s$iv`.rect(x0.toFloat(), 210.0F, x1.toFloat(), 250.0F, p.getBlack())
      `s$iv`.outline(x0.toFloat(), 210.0F, x1.toFloat(), 250.0F, 2.0F, p.getWhite())
      if (pointRight) {
         `s$iv`.tri(x1.toFloat(), 221.0F, x1.toFloat(), 239.0F, x1.toFloat() + 10.0F, 230.0F, p.getWhite())
      } else {
         `s$iv`.tri(x0.toFloat(), 239.0F, x0.toFloat(), 221.0F, x0.toFloat() - 10.0F, 230.0F, p.getWhite())
      }

      `s$iv`.draw()
      DisplayDraw.INSTANCE
         .text(
            g,
            value,
            (x0 + x1).toFloat() / 2.0F,
            230.0F,
            if (value.length() <= 4) 2.25F else 10.125F / value.length().toFloat(),
            p.getWhite(),
            DisplayDraw.Align.CENTER
         )
   }

   private fun formatInt(v: Double): String {
      return if (!java.lang.Double.isInfinite(v) && !java.lang.Double.isNaN(v)) java.lang.String.valueOf(MathKt.roundToInt(v)) else "---"
   }

   @JvmStatic
   fun `attitude$lambda$4$bar`(`$this_shapes`: DisplayDraw.Shapes, `$p`: DisplayPalette, x0: Float, x1: Float, left: Boolean) {
      `$this_shapes`.rect(x0 - 2.0F, 225.0F, x1 + 2.0F, 235.0F, `$p`.getBlack())
      val legX: Float = if (left) x1 - 8.0F else x0
      `$this_shapes`.rect((if (left) x1 - 8.0F else x0) - 2.0F, 225.0F, (if (left) x1 - 8.0F else x0) + 10.0F, 252.0F, `$p`.getBlack())
      `$this_shapes`.rect(x0, 227.0F, x1, 233.0F, `$p`.getAmber())
      `$this_shapes`.rect(legX, 227.0F, legX + 8.0F, 250.0F, `$p`.getAmber())
   }

   @JvmStatic
   fun `verticalSpeed$offset`(half: Int, vs: Double): Float {
      return (float)(Math.signum(vs) * Math.sqrt(Math.min(Math.abs(vs), 40.0) / 40.0) * half)
   }
}
