package com.atsuishio.superbwarfare.client.flightdisplay

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import java.util.Arrays
import java.util.Locale
import kotlin.math.MathKt
import net.minecraft.client.gui.GuiGraphics

internal object AvionicsPagesPainter {
   private const val SIZE: Int = 512
   internal final val SPO15_SECTORS: DoubleArray = new double[]{-150.0, -90.0, -50.0, -30.0, -10.0, 10.0, 30.0, 50.0, 90.0, 150.0}
   internal final val SPO15_TYPE_LAMPS: Array<String>

   @JvmStatic
   internal fun spo15SectorIndex(bearingDeg: Double): Int {
      var b: Double = bearingDeg % 360.0
      if (bearingDeg % 360.0 > 180.0) {
         b -= 360.0
      }

      if (b < -180.0) {
         b += 360.0
      }

      var bestIdx: Int = 0
      var bestDiff: Double = java.lang.Double.MAX_VALUE
      var i: Int = 0

      for (int var8 = SPO15_SECTORS.length; i < var8; i++) {
         var d: Double = Math.abs(b - SPO15_SECTORS[i])
         if (d > 180.0) {
            d = 360.0 - d
         }

         if (d < bestDiff) {
            bestDiff = d
            bestIdx = i
         }
      }

      return bestIdx
   }

   public fun paintRwr(g: GuiGraphics, r: RwrDisplayState, p: DisplayPalette, theme: DisplayTheme, ewMode: Boolean) {
      g.fill(0, 0, 512, 512, p.getBackground())
      if (theme.getSpo15()) {
         this.paintSpo15Mfd(g, r, p, theme)
      } else {
         this.paintWesternRwrMfd(g, r, p, theme, ewMode)
      }

      DisplayDraw.INSTANCE.outline(g, 2, 2, 510, 510, 2, p.getBezelLine())
      p.finish(g, 512)
   }

   public fun paintSpo15Gauge(g: GuiGraphics, r: RwrDisplayState, cx: Float, cy: Float, radius: Float) {
      val scale: Float = radius / 120.0F
      val blink: Boolean = System.currentTimeMillis() / 220L % 2L == 0L
      val dimLed: Int = -14146532
      val amberLed: Int = -19932
      val greenLed: Int = -12651928
      val redLed: Int = -54492
      val primary: RwrDisplayState.Threat = CollectionsKt.firstOrNull(r.getThreats()) as RwrDisplayState.Threat
      val primarySector: Int = if (primary != null) spo15SectorIndex$superbwarfare(primary.getBearing()) else -1
      val secondarySectors: BooleanArray = new boolean[10]

      for (RwrDisplayState.Threat t : r.getThreats()) {
         secondarySectors[spo15SectorIndex$superbwarfare(textScale.getBearing())] = true
      }

      val var43: Int = if (primary != null) RangesKt.coerceIn(MathKt.roundToInt(primary.getProximity() * 15.0), 1, 15) else 0
      val var44: DisplayDraw = DisplayDraw.INSTANCE
      val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val tx: DisplayDraw.Shapes = `s$iv`
      `s$iv`.disc(cx, cy, radius, 0.0F, -16117747, 48)
      `s$iv`.disc(cx, cy, radius - 3.0F * scale, radius - 5.5F * scale, -13614018, 48)
      val arcR: Float = radius * 0.78F
      var sigR: Int = 0

      for (int hasAir = SPO15_SECTORS.length; i < hasAir; i++) {
         val deg: Double = Math.toRadians(SPO15_SECTORS[sigR])
         tx.disc(
            cx + Math.sin(deg).toFloat() * arcR,
            cy - Math.cos(deg).toFloat() * arcR,
            7.2F * scale,
            0.0F,
            if (sigR != primarySector || !r.getLaunch() && (if (primary != null) primary.getType() else null) != RwrDisplayState.Type.MISSILE)
               (if (sigR == primarySector) amberLed else (if (secondarySectors[sigR]) greenLed else dimLed))
               else
               redLed,
            16
         )
      }

      val var51: Float = radius * 0.5F

      for (int k = 0; k < 15; k++) {
         val a: Double = Math.toRadians(-115.0 + var52.toDouble() * 16.428571428571427)
         tx.disc(
            cx + Math.sin(a).toFloat() * var51,
            cy - Math.cos(a).toFloat() * var51,
            4.0F * scale,
            0.0F,
            if (var52 >= var43) dimLed else (if (var52 >= 11) redLed else (if (var52 >= 6) amberLed else greenLed)),
            10
         )
      }

      tx.line(cx, cy - 26.0F * scale, cx, cy + 20.0F * scale, 4.0F * scale, -4205364)
      tx.tri(cx, cy - 10.0F * scale, cx - 24.0F * scale, cy + 8.0F * scale, cx + 24.0F * scale, cy + 8.0F * scale, -4205364)
      tx.line(cx - 12.0F * scale, cy + 18.0F * scale, cx + 12.0F * scale, cy + 18.0F * scale, 3.0F * scale, -4205364)
      val hasGround: java.lang.Iterable = r.getThreats()
      var var101: Boolean
      if (hasGround is java.util.Collection && (hasGround as java.util.Collection).isEmpty()) {
         var101 = false
      } else {
         val var55: java.util.Iterator = hasGround.iterator()

         while (true) {
            if (!var55.hasNext()) {
               var101 = false
               break
            }

            val var63: RwrDisplayState.Threat = var55.next() as RwrDisplayState.Threat
            if (var63.getType() === RwrDisplayState.Type.AIR || var63.getType() === RwrDisplayState.Type.MISSILE) {
               var101 = true
               break
            }
         }
      }

      val `$this$any$ivx`: java.lang.Iterable = r.getThreats()
      if (`$this$any$ivx` is java.util.Collection && (`$this$any$ivx` as java.util.Collection).isEmpty()) {
         var101 = false
      } else {
         run label364@{
            for (Object element$iv : $this$any$ivx) {
               if ((var64 as RwrDisplayState.Threat).getType() === RwrDisplayState.Type.GROUND) {
                  var101 = true
                  return@label364
               }
            }

            var101 = false
         }
      }

      tx.disc(cx - 26.0F * scale, cy - 12.0F * scale, 5.0F * scale, 0.0F, if (var101) amberLed else dimLed, 12)
      tx.disc(cx + 26.0F * scale, cy - 12.0F * scale, 5.0F * scale, 0.0F, if (var101) amberLed else dimLed, 12)
      tx.disc(cx, cy + 36.0F * scale, 10.0F * scale, 0.0F, if (r.getLaunch() && blink) redLed else (if (r.getLocked()) amberLed else -12971504), 20)
      val var60: BooleanArray = new boolean[6]
      var var65: java.lang.Iterable = r.getThreats()
      if (var65 is java.util.Collection && (var65 as java.util.Collection).isEmpty()) {
         var101 = false
      } else {
         run label367@{
            for (Object element$ivx : var65) {
               if ((`element$ivx` as RwrDisplayState.Threat).getType() === RwrDisplayState.Type.AIR) {
                  var101 = true
                  return@label367
               }
            }

            var101 = false
         }
      }

      var60[0] = var101
      var65 = r.getThreats()
      if (var65 is java.util.Collection && (var65 as java.util.Collection).isEmpty()) {
         var101 = false
      } else {
         val var79: java.util.Iterator = var65.iterator()

         while (true) {
            if (!var79.hasNext()) {
               var101 = false
               break
            }

            val var92: RwrDisplayState.Threat = var79.next() as RwrDisplayState.Threat
            if (var92.getType() === RwrDisplayState.Type.GROUND && var92.getTracking()) {
               var101 = true
               break
            }
         }
      }

      var60[1] = var101
      var65 = r.getThreats()
      if (var65 is java.util.Collection && (var65 as java.util.Collection).isEmpty()) {
         var101 = false
      } else {
         val var80: java.util.Iterator = var65.iterator()

         while (true) {
            if (!var80.hasNext()) {
               var101 = false
               break
            }

            val var93: RwrDisplayState.Threat = var80.next() as RwrDisplayState.Threat
            if (var93.getType() === RwrDisplayState.Type.GROUND && !var93.getTracking()) {
               var101 = true
               break
            }
         }
      }

      var60[2] = var101
      var65 = r.getThreats()
      if (var65 is java.util.Collection && (var65 as java.util.Collection).isEmpty()) {
         var101 = false
      } else {
         run label372@{
            for (Object element$ivxx : var65) {
               if ((`element$ivxx` as RwrDisplayState.Threat).getType() === RwrDisplayState.Type.MISSILE) {
                  var101 = true
                  return@label372
               }
            }

            var101 = false
         }
      }

      var60[3] = var101
      var60[4] = r.getLocked()
      var60[5] = r.getLive() && !r.getThreats().isEmpty()
      val var57: BooleanArray = var60

      for (int k = 0; k < 6; k++) {
         tx.rect(
            cx + (var61.toFloat() - 2.5F) * 26.0F * scale - 9.0F * scale,
            cy + 68.0F * scale - 7.0F * scale,
            cx + (var61.toFloat() - 2.5F) * 26.0F * scale + 9.0F * scale,
            cy + 68.0F * scale + 7.0F * scale,
            if (var57[var61]) amberLed else dimLed
         )
      }

      `s$iv`.draw()
      val var45: Float = 1.25F * scale
      DisplayDraw.INSTANCE.text(g, "В", cx - 26.0F * scale, cy - 23.0F * scale, 1.25F * scale * 0.9F, -4205364, DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(g, "Н", cx + 26.0F * scale, cy - 23.0F * scale, var45 * 0.9F, -4205364, DisplayDraw.Align.CENTER)
      var var47: Int = 0

      for (int var48 = SPO15_TYPE_LAMPS.length; k < var48; k++) {
         DisplayDraw.INSTANCE
            .text(g, SPO15_TYPE_LAMPS[var47], cx + (var47.toFloat() - 2.5F) * 26.0F * scale, cy + 68.0F * scale, var45, -16119286, DisplayDraw.Align.CENTER)
      }

      if (r.getLaunch() && blink) {
         DisplayDraw.INSTANCE.text(g, "ПУСК", cx, cy + 52.0F * scale, var45 * 1.15F, redLed, DisplayDraw.Align.CENTER)
      } else if (r.getLocked()) {
         DisplayDraw.INSTANCE.text(g, "ЗАХВ", cx, cy + 52.0F * scale, var45, amberLed, DisplayDraw.Align.CENTER)
      } else if (!r.getLive()) {
         DisplayDraw.INSTANCE.text(g, "СПО-15", cx, cy + 52.0F * scale, var45, -11112346, DisplayDraw.Align.CENTER)
      }
   }

   private fun paintSpo15Mfd(g: GuiGraphics, r: RwrDisplayState, p: DisplayPalette, theme: DisplayTheme) {
      var bottom: Array<java.lang.String> = new java.lang.String[]{"СПО-15", "ОБЗ", "ЗАХВ", "ПУСК", "МЕНЮ"}
      val top: Array<java.lang.String> = bottom
      var var14: Int = 0

      for (int fStr = bottom.length; var14 < fStr; var14++) {
         DisplayDraw.INSTANCE
            .text(
               g,
               top[var14],
               RadarDisplayPainter.INSTANCE.buttonX(var14),
               18.0F,
               1.55F,
               if (var14 == 0) p.getWhite() else p.getCyan(),
               DisplayDraw.Align.CENTER
            )
      }

      val var16: Array<java.lang.String> = new java.lang.String[]{"РЕЖ", "НП", "СПО", "РЛС", "ВООР"}
      bottom = var16
      var var17: Int = 0

      for (int cStr = var16.length; var17 < cStr; var17++) {
         DisplayDraw.INSTANCE
            .text(
               g,
               bottom[var17],
               RadarDisplayPainter.INSTANCE.buttonX(var17),
               495.0F,
               1.5F,
               if (var17 == 2) p.getWhite() else p.getCyan(),
               DisplayDraw.Align.CENTER
            )
      }

      var var22: java.lang.String
      run label55@{
         this.paintSpo15Gauge(g, r, 256.0F, 240.0F, 168.0F)
         val var10000: Int = r.getFlares()
         if (var10000 != null) {
            val it: Int = var10000.toInt()
            var22 = if (it >= 255) "∞" else java.lang.String.valueOf(it)
            if (var22 != null) {
               return@label55
            }
         }

         var22 = "--"
      }

      run label49@{
         val var23: Int = r.getChaff()
         if (var23 != null) {
            val var21: Int = var23.toInt()
            var22 = if (var21 >= 255) "∞" else java.lang.String.valueOf(var21)
            if (var22 != null) {
               return@label49
            }
         }

         var22 = "--"
      }

      val var20: java.lang.String = if (r.getEcmActive()) "РЭБ ВКЛ" else "РЭБ ОТКЛ"
      DisplayDraw.INSTANCE.text(g, "ЛТЦ $var22  ДО $var22", 28.0F, 444.0F, 1.45F, p.getGreen(), DisplayDraw.Align.LEFT)
      DisplayDraw.INSTANCE
         .text(
            g,
            StringsKt.trim("$var20  ${r.getCmProgram()}").toString(),
            484.0F,
            444.0F,
            1.45F,
            if (r.getEcmActive()) p.getAmber() else p.getCyan(),
            DisplayDraw.Align.RIGHT
         )
   }

   private fun paintWesternRwrMfd(g: GuiGraphics, r: RwrDisplayState, p: DisplayPalette, theme: DisplayTheme, ewMode: Boolean) {
      val blink: Boolean = System.currentTimeMillis() / 240L % 2L == 0L
      val cx: Float = 256.0F
      val cy: Float = 246.0F
      val outer: Float = 166.0F
      var bottom: Array<java.lang.String> = new java.lang.String[]{theme.getEwHeader(), if (ewMode) "EW" else "RWR", "PRTY", "SEP", "MENU"}
      val top: Array<java.lang.String> = bottom
      var var31: Int = 0

      for (int fStr = bottom.length; var31 < fStr; var31++) {
         DisplayDraw.INSTANCE
            .text(
               g,
               top[var31],
               RadarDisplayPainter.INSTANCE.buttonX(var31),
               18.0F,
               1.55F,
               if (var31 == 1) p.getWhite() else p.getCyan(),
               DisplayDraw.Align.CENTER
            )
         if (var31 == 1) {
            DisplayDraw.INSTANCE
               .outline(
                  g,
                  MathKt.roundToInt(RadarDisplayPainter.INSTANCE.buttonX(var31) - 24.toFloat()),
                  8,
                  MathKt.roundToInt(RadarDisplayPainter.INSTANCE.buttonX(var31) + 24.toFloat()),
                  29,
                  2,
                  p.getWhite()
               )
         }
      }

      val var33: Array<java.lang.String> = new java.lang.String[]{"SWAP", "HSI", theme.getEwHeader(), theme.getRadarHeader(), theme.getStoresHeader()}
      bottom = var33
      var var34: Int = 0

      for (int cStr = var33.length; var34 < cStr; var34++) {
         DisplayDraw.INSTANCE
            .text(
               g,
               bottom[var34],
               RadarDisplayPainter.INSTANCE.buttonX(var34),
               495.0F,
               1.5F,
               if (var34 == 2) p.getWhite() else p.getCyan(),
               DisplayDraw.Align.CENTER
            )
      }

      val var35: DisplayDraw = DisplayDraw.INSTANCE
      val var41: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val var44: DisplayDraw.Shapes = var41
      var41.disc(256.0F, 246.0F, 166.0F + 4.0F, 0.0F, p.getBlack(), 64)
      var41.disc(256.0F, 246.0F, 166.0F, 166.0F - 2.5F, p.getFrame(), 64)
      var41.disc(256.0F, 246.0F, 166.0F * 0.64F, 166.0F * 0.64F - 2.0F, p.getDim(), 64)
      var41.disc(256.0F, 246.0F, 166.0F * 0.3F, 166.0F * 0.3F - 2.0F, p.getDim(), 64)
      val it: IntProgression = RangesKt.step(RangesKt.until(0, 360) as IntProgression, 30)
      var var18: Int = it.getFirst()
      var color: Int = it.getLast()
      val tag: Int = it.getStep()
      if (tag > 0 && var18 <= color || tag < 0 && color <= var18) {
         while (true) {
            var44.tick(cx, cy, var18.toDouble(), outer - (if (var18 % 90 == 0) 16.0F else 9.0F), outer, if (var18 % 90 == 0) 3.0F else 2.0F, p.getFrame())
            if (var18 == color) {
               break
            }

            var18 += tag
         }
      }

      var44.line(cx, cy - 16.0F, cx, cy + 14.0F, 3.0F, p.getGreen())
      var44.line(cx - 14.0F, cy - 1.0F, cx + 14.0F, cy - 1.0F, 3.0F, p.getGreen())
      var44.line(cx - 7.0F, cy + 12.0F, cx + 7.0F, cy + 12.0F, 2.5F, p.getGreen())

      for (RwrDisplayState.Threat t : r.getThreats()) {
         if (var52.getType() != RwrDisplayState.Type.MISSILE || blink) {
            val ax: Double = Math.toRadians(var52.getBearing())
            val var57: Float = RangesKt.coerceIn((float)(outer.toDouble() * (0.9 - 0.58 * var52.getProximity())), outer * 0.32F, outer * 0.9F)
            val x: Float = cx + Math.sin(ax).toFloat() * var57
            val y: Float = cy - Math.cos(ax).toFloat() * var57
            val colorx: Int = if (var52.getType() === RwrDisplayState.Type.MISSILE) p.getRed() else (if (var52.getTracking()) p.getAmber() else p.getGreen())
            switch (AvionicsPagesPainter.WhenMappings.$EnumSwitchMapping$0[t.getType().ordinal()]) {
               case 1:
                  var44.line(x - 14.0F, y - 6.0F, x, y - 18.0F, 3.0F, colorx)
                  var44.line(x, y - 18.0F, x + 14.0F, y - 6.0F, 3.0F, colorx)
                  break
               case 2:
                  var44.line(x, y - 17.0F, x + 17.0F, y, 3.2F, colorx)
                  var44.line(x + 17.0F, y, x, y + 17.0F, 3.2F, colorx)
                  var44.line(x, y + 17.0F, x - 17.0F, y, 3.2F, colorx)
                  var44.line(x - 17.0F, y, x, y - 17.0F, 3.2F, colorx)
                  break
               case 3:
                  var44.outline(x - 13.0F, y - 13.0F, x + 13.0F, y + 13.0F, 2.2F, colorx)
                  break
               default:
                  throw NoWhenBranchMatchedException()
            }

            if (var52.getTracking() && var52.getType() != RwrDisplayState.Type.MISSILE) {
               var44.disc(x, y, 20.0F, 17.0F, colorx, 28)
            }
         }
      }

      var41.draw()

      for (RwrDisplayState.Threat tx : r.getThreats()) {
         if (tx.getType() != RwrDisplayState.Type.MISSILE || blink) {
            val ax: Double = Math.toRadians(tx.getBearing())
            val var46: Float = RangesKt.coerceIn((float)(outer.toDouble() * (0.9 - 0.58 * tx.getProximity())), outer * 0.32F, outer * 0.9F)
            val var49: Float = cx + Math.sin(ax).toFloat() * var46
            val var53: Float = cy - Math.cos(ax).toFloat() * var46
            color = if (tx.getType() === RwrDisplayState.Type.MISSILE) p.getRed() else (if (tx.getTracking()) p.getAmber() else p.getGreen())
            var var10000: java.lang.String
            switch (AvionicsPagesPainter.WhenMappings.$EnumSwitchMapping$0[tx.getType().ordinal()]) {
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

            DisplayDraw.INSTANCE.text(g, var10000, var49, var53 + 1.0F, 2.0F, color, DisplayDraw.Align.CENTER)
         }
      }

      if (r.getLocked()) {
         DisplayDraw.INSTANCE.text(g, "LOCK", cx, cy - outer * 0.48F, 1.9F, p.getAmber(), DisplayDraw.Align.CENTER)
      }

      if (r.getLaunch() && blink) {
         DisplayDraw.INSTANCE.text(g, "MISSILE LAUNCH", cx, cy + outer * 0.48F, 2.0F, p.getRed(), DisplayDraw.Align.CENTER)
      }

      if (!r.getLive()) {
         DisplayDraw.INSTANCE.text(g, "${theme.getEwHeader()} STBY", cx, cy + outer * 0.48F, 1.7F, p.getDim(), DisplayDraw.Align.CENTER)
      }

      var var59: java.lang.String
      run label148@{
         val var58: Int = r.getFlares()
         if (var58 != null) {
            val var47: Int = var58.toInt()
            var59 = if (var47 >= 255) "∞" else java.lang.String.valueOf(var47)
            if (var59 != null) {
               return@label148
            }
         }

         var59 = "--"
      }

      run label142@{
         val var60: Int = r.getChaff()
         if (var60 != null) {
            val var51: Int = var60.toInt()
            var59 = if (var51 >= 255) "∞" else java.lang.String.valueOf(var51)
            if (var59 != null) {
               return@label142
            }
         }

         var59 = "--"
      }

      DisplayDraw.INSTANCE.text(g, "FLR $var59", 28.0F, 440.0F, 1.55F, p.getGreen(), DisplayDraw.Align.LEFT)
      DisplayDraw.INSTANCE.text(g, "CHF $var59", 160.0F, 440.0F, 1.55F, p.getGreen(), DisplayDraw.Align.LEFT)
      val var62: DisplayDraw = DisplayDraw.INSTANCE
      var var10001: GuiGraphics = g
      val var43: java.lang.CharSequence = r.getCmProgram()
      val var10002: Any
      if (StringsKt.isBlank(var43)) {
         var10001 = g
         var10002 = "1x"
      } else {
         var10002 = var43
      }

      var62.text(var10001, "PRG $var10002", 310.0F, 440.0F, 1.5F, p.getCyan(), DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE
         .text(
            g,
            if (r.getEcmActive()) "ECM XMIT" else "ECM STBY",
            484.0F,
            440.0F,
            1.5F,
            if (r.getEcmActive()) p.getAmber() else p.getDim(),
            DisplayDraw.Align.RIGHT
         )
   }

   public fun paintHeliPfd(g: GuiGraphics, s: FlightDisplayState, scale: Int, p: DisplayPalette, theme: DisplayTheme) {
      g.fill(0, 0, 512, 512, p.getBackground())
      DisplayDraw.INSTANCE.scissor(512, 112, 64, 400, 380, scale)
      val pose: PoseStack = g.pose()
      pose.pushPose()
      pose.translate(256.0F, 228.0F, 0.0F)
      pose.mulPose(Axis.ZP.rotationDegrees(-(s.getRollRight().toFloat())))
      pose.translate(0.0F, (float)(s.getPitchUp() * 5.2), 0.0F)
      val vx: DisplayDraw = DisplayDraw.INSTANCE
      val vz: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val `$this$paintHeliPfd_u24lambda_u2414`: DisplayDraw.Shapes = vz
      vz.rect(-500.0F, -1200.0F, 500.0F, 0.0F, p.getSky())
      vz.rect(-500.0F, 0.0F, 500.0F, 1200.0F, p.getGround())
      vz.rect(-500.0F, -2.0F, 500.0F, 2.0F, p.getWhite())

      val vecY: IntArray
      for (int deg : vecY) {
         `$this$paintHeliPfd_u24lambda_u2414`.rect(-46.0F, (-tqT).toFloat() * 5.2F - 1.2F, 46.0F, (-tqT).toFloat() * 5.2F + 1.5F, p.getWhite())
      }

      vz.draw()
      pose.popPose()
      var var10000: java.lang.Double = s.getVelRightMps()
      val var46: Double = RangesKt.coerceIn(var10000 ?: 0.0, -25.0, 25.0)
      var10000 = s.getVelForwardMps()
      val var47: Double = RangesKt.coerceIn(var10000 ?: 0.0, -25.0, 25.0)
      val var48: Float = RangesKt.coerceIn((float)(256.0F.toDouble() + var46 * 4.5), 112.toFloat() + 18.0F, 400.toFloat() - 18.0F)
      val var50: Float = RangesKt.coerceIn((float)(228.0F.toDouble() - var47 * 4.5), 64.toFloat() + 18.0F, 380.toFloat() - 18.0F)
      val `this_$ivx`: DisplayDraw = DisplayDraw.INSTANCE
      val `s$ivx`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      `s$ivx`.outline(256.0F - 22.0F, 228.0F - 22.0F, 256.0F + 22.0F, 228.0F + 22.0F, 1.8F, p.getDim())
      `s$ivx`.line(256.0F, 228.0F, var48, var50, 3.2F, p.getGreen())
      `s$ivx`.disc(var48, var50, 7.0F, 0.0F, p.getGreen(), 16)
      `s$ivx`.line(256.0F - 30.0F, 228.0F, 256.0F - 10.0F, 228.0F, 3.5F, p.getAmber())
      `s$ivx`.line(256.0F + 10.0F, 228.0F, 256.0F + 30.0F, 228.0F, 3.5F, p.getAmber())
      `s$ivx`.disc(256.0F, 228.0F, 4.5F, 0.0F, p.getAmber(), 14)
      `s$ivx`.draw()
      RenderSystem.disableScissor()
      var10000 = s.getTorque()
      val var58: Double = RangesKt.coerceIn(var10000 ?: 0.0, 0.0, 1.2)
      val fillTop: Float = 372.0F - (372.0F - 72.0F) * (var58 / 1.2).toFloat()
      val tqColor: Int = if (var58 > 1.0) p.getRed() else (if (var58 > 0.88) p.getAmber() else p.getGreen())
      var10000 = s.getRadarAltitude()
      val raltM: Double = RangesKt.coerceAtLeast(var10000 ?: 0.0, 0.0)
      val raFillTop: Float = 372.0F - (372.0F - 72.0F) * RangesKt.coerceIn(raltM / 120.0, 0.0, 1.0).toFloat()
      val slip: Float = GaugePainter.INSTANCE.slipFraction.toFloat()$superbwarfare(s.getPathRight())
      val `this_$ivxx`: DisplayDraw = DisplayDraw.INSTANCE
      val `s$ivxx`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      `s$ivxx`.outline(112.toFloat(), 64.toFloat(), 400.toFloat(), 380.toFloat(), 2.0F, p.getFrame())
      `s$ivxx`.rect(22.0F, 72.0F, 88.0F, 372.0F, p.getTapeDark())
      `s$ivxx`.rect(22.0F + 6.0F, fillTop, 88.0F - 6.0F, 372.0F, tqColor)
      `s$ivxx`.rect(22.0F, 372.0F - (372.0F - 72.0F) * 0.8333333F - 2.0F, 88.0F, 372.0F - (372.0F - 72.0F) * 0.8333333F + 2.0F, p.getRed())
      `s$ivxx`.outline(22.0F, 72.0F, 88.0F, 372.0F, 2.0F, p.getFrame())
      `s$ivxx`.rect(424.0F, 72.0F, 490.0F, 372.0F, p.getTapeDark())
      `s$ivxx`.rect(424.0F + 10.0F, raFillTop, 490.0F - 10.0F, 372.0F, if (raltM < 15.0) p.getAmber() else p.getCyan())
      `s$ivxx`.outline(424.0F, 72.0F, 490.0F, 372.0F, 2.0F, p.getFrame())
      `s$ivxx`.rect(256.0F - 86.0F, 408.0F - 14.0F, 256.0F + 86.0F, 408.0F + 14.0F, p.getBlack())
      `s$ivxx`.outline(256.0F - 86.0F, 408.0F - 14.0F, 256.0F + 86.0F, 408.0F + 14.0F, 2.0F, p.getFrame())
      `s$ivxx`.line(256.0F - 16.0F, 408.0F - 14.0F, 256.0F - 16.0F, 408.0F + 14.0F, 2.0F, p.getWhite())
      `s$ivxx`.line(256.0F + 16.0F, 408.0F - 14.0F, 256.0F + 16.0F, 408.0F + 14.0F, 2.0F, p.getWhite())
      `s$ivxx`.disc(256.0F + slip * 62.0F, 408.0F, 10.0F, 0.0F, p.getWhite(), 18)
      if (s.getHoverMode()) {
         `s$ivxx`.rect(256.0F - 50.0F, 14.0F, 256.0F + 50.0F, 48.0F, p.getGreen())
      } else {
         `s$ivxx`.outline(256.0F - 50.0F, 14.0F, 256.0F + 50.0F, 48.0F, 2.0F, p.getDim())
      }

      `s$ivxx`.draw()
      DisplayDraw.INSTANCE
         .text(g, if (theme.getCyrillic()) "ВИС" else "HOV", 256.0F, 32.0F, 2.0F, if (s.getHoverMode()) p.getBlack() else p.getDim(), DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(g, if (theme.getCyrillic()) "МОМ" else "TQ%", (22.0F + 88.0F) / 2.0F, 54.0F, 1.55F, p.getCyan(), DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(g, "${MathKt.roundToInt(var58 * 100.0)}%", (22.0F + 88.0F) / 2.0F, 392.0F, 1.7F, tqColor, DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(g, if (theme.getCyrillic()) "РВ" else "RALT", (424.0F + 490.0F) / 2.0F, 54.0F, 1.55F, p.getCyan(), DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE
         .text(
            g,
            "${MathKt.roundToInt(theme.formatRadarAlt(raltM))}${theme.getAltUnit()}",
            (424.0F + 490.0F) / 2.0F,
            392.0F,
            1.55F,
            p.getWhite(),
            DisplayDraw.Align.CENTER
         )
      val var61: Int = MathKt.roundToInt(theme.formatSpeed(s.getSpeedKmh()))
      val var63: Int = MathKt.roundToInt(s.getHeading()) % 360
      val hdg: Int = if (var63 == 0) 360 else var63
      DisplayDraw.INSTANCE
         .text(g, "${if (theme.getCyrillic()) "СКР" else "IAS"} $var61 ${theme.getSpeedUnit()}", 26.0F, 464.0F, 1.55F, p.getWhite(), DisplayDraw.Align.LEFT)
      val var70: DisplayDraw = DisplayDraw.INSTANCE
      val var62: java.lang.String = "${if (theme.getCyrillic()) "КРС" else "HDG"} %03d"
      val var64: Array<Any> = new Object[]{hdg}
      var var10002: java.lang.String = java.lang.String.format(var62, Arrays.copyOf(var64, var64.length))
      var70.text(g, var10002, 256.0F, 464.0F, 1.75F, p.getCyan(), DisplayDraw.Align.CENTER)
      val var71: DisplayDraw = DisplayDraw.INSTANCE
      val var65: Locale = Locale.ROOT
      val var45: Array<Any> = new Object[]{s.getVerticalSpeed()}
      var10002 = java.lang.String.format(var65, "%+.1f", Arrays.copyOf(var45, var45.length))
      var71.text(g, "VS $var10002", 486.0F, 464.0F, 1.55F, p.getGreen(), DisplayDraw.Align.RIGHT)
      DisplayDraw.INSTANCE.outline(g, 2, 2, 510, 510, 2, p.getBezelLine())
      p.finish(g, 512)
   }

   public fun paintEngine(g: GuiGraphics, s: FlightDisplayState, p: DisplayPalette, theme: DisplayTheme) {
      g.fill(0, 0, 512, 512, p.getBackground())
      val run: Boolean = s.getEngineRunning()
      val var32: Double
      if (run) {
         val var10000: java.lang.Double = s.getThrottle()
         var32 = RangesKt.coerceIn(var10000 ?: 0.0, 0.0, 1.0)
      } else {
         var32 = 0.0
      }

      val rpmPct: Double = if (run) 58.0 + 42.0 * var32 + (if (s.getAfterburner()) 3.0 else 0.0) else 0.0
      val egtC: Double = if (run) 340.0 + 460.0 * var32 + (if (s.getAfterburner()) 180.0 else 0.0) else 25.0
      val var33: java.lang.Double = s.getFuel()
      val fuel: Double = RangesKt.coerceIn(var33 ?: 0.85, 0.0, 1.0)
      val hyd: Double = RangesKt.coerceIn(s.getHealth(), 0.0, 1.0)
      DisplayDraw.INSTANCE.text(g, if (theme.getCyrillic()) "ДВИГАТЕЛЬ" else "ENGINE", 256.0F, 24.0F, 2.0F, p.getCyan(), DisplayDraw.Align.CENTER)
      paintEngine$bar(
         g,
         p,
         48.0F,
         82.0F,
         82.0F,
         240.0F,
         rpmPct / 110.0,
         if (rpmPct > 100.0) p.getAmber() else p.getGreen(),
         if (theme.getCyrillic()) "ОБ%" else "N1%",
         "${MathKt.roundToInt(rpmPct)}%"
      )
      paintEngine$bar(
         g,
         p,
         162.0F,
         82.0F,
         82.0F,
         240.0F,
         egtC / 1050.0,
         if (egtC > 880.0) p.getRed() else (if (egtC > 760.0) p.getAmber() else p.getGreen()),
         if (theme.getCyrillic()) "Т ГАЗ" else "EGT",
         "${MathKt.roundToInt(egtC)}°"
      )
      paintEngine$bar(
         g,
         p,
         276.0F,
         82.0F,
         82.0F,
         240.0F,
         fuel,
         if (fuel < 0.2) p.getRed() else (if (fuel < 0.35) p.getAmber() else p.getGreen()),
         if (theme.getCyrillic()) "ТОПЛ" else "FUEL",
         "${MathKt.roundToInt(fuel * 100.toDouble())}%"
      )
      paintEngine$bar(
         g,
         p,
         390.0F,
         82.0F,
         82.0F,
         240.0F,
         hyd,
         if (hyd < 0.4) p.getRed() else (if (hyd < 0.7) p.getAmber() else p.getCyan()),
         if (theme.getCyrillic()) "ГИДРО" else "HYD",
         "${MathKt.roundToInt(hyd * 100.toDouble())}%"
      )
      val abText: java.lang.String = if (s.getAfterburner() && theme.getCyrillic())
         "ФОРСАЖ ВКЛ"
         else
         (
            if (s.getAfterburner())
               "AFTERBURNER MAX"
               else
               (
                  if (run && theme.getCyrillic())
                     "БЕСФОРС ${MathKt.roundToInt(var32 * 100.toDouble())}%"
                     else
                     (if (run) "MIL / DRY ${MathKt.roundToInt(var32 * 100.toDouble())}%" else (if (theme.getCyrillic()) "ДВИГ ОТКЛ" else "ENGINE OFF"))
               )
         )
      val abCol: Int = if (s.getAfterburner()) p.getAmber() else (if (run) p.getGreen() else p.getRed())
      val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
      val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      `s$iv`.rect(48.0F, 384.0F, 464.0F, 434.0F, p.getBlack())
      `s$iv`.outline(48.0F, 384.0F, 464.0F, 434.0F, 2.0F, abCol)
      `s$iv`.draw()
      DisplayDraw.INSTANCE.text(g, abText, 256.0F, 409.0F, 1.9F, abCol, DisplayDraw.Align.CENTER)
      var var34: java.lang.Double = s.getWingSweepDegrees()
      if (var34 != null) {
         val `$this$paintEngine_u24lambda_u2422`: Double = var34.toDouble()
         DisplayDraw.INSTANCE
            .text(
               g,
               if (theme.getCyrillic())
                  "СТРЕЛОВИДНОСТЬ: ${MathKt.roundToInt(`$this$paintEngine_u24lambda_u2422`)}°"
                  else
                  "WING SWEEP: ${MathKt.roundToInt(`$this$paintEngine_u24lambda_u2422`)}°",
               256.0F,
               466.0F,
               1.6F,
               p.getCyan(),
               DisplayDraw.Align.CENTER
            )
      } else {
         val var29: AvionicsPagesPainter = this
         var34 = s.getGear()
         val var36: java.lang.String
         if (var34 != null) {
            val dn: Boolean = var34.toDouble() > 0.85
            var36 = if (theme.getCyrillic()) (if (dn) "ШАССИ ВЫП" else "ШАССИ УБР") else (if (dn) "GEAR DOWN" else "GEAR UP")
         } else {
            var36 = ""
         }

         if (var36.length() > 0) {
            DisplayDraw.INSTANCE.text(g, var36, 256.0F, 466.0F, 1.6F, p.getCyan(), DisplayDraw.Align.CENTER)
         }
      }

      DisplayDraw.INSTANCE.outline(g, 2, 2, 510, 510, 2, p.getBezelLine())
      p.finish(g, 512)
   }

   public fun paintRotor(g: GuiGraphics, s: FlightDisplayState, p: DisplayPalette, theme: DisplayTheme) {
      g.fill(0, 0, 512, 512, p.getBackground())
      val run: Boolean = s.getEngineRunning()
      var var10000: java.lang.Double = s.getTorque()
      val tq: Double = RangesKt.coerceIn(var10000 ?: 0.0, 0.0, 1.25)
      var10000 = s.getRotorRpm()
      val nr: Double = RangesKt.coerceIn(var10000 ?: (if (run) 0.98 else 0.0), 0.0, 1.15)
      val np: Double = RangesKt.coerceIn(nr * 1.01, 0.0, 1.15)
      val tgt: Double = if (run) 420.0 + 380.0 * RangesKt.coerceIn(tq, 0.0, 1.0) else 25.0
      var10000 = s.getFuel()
      val fuel: Double = RangesKt.coerceIn(var10000 ?: 0.85, 0.0, 1.0)
      val mgb: Double = if (run) (65.0 + 30.0 * RangesKt.coerceIn(tq, 0.0, 1.0)) * RangesKt.coerceIn(s.getHealth(), 0.2, 1.0) else 0.0
      DisplayDraw.INSTANCE.text(g, if (theme.getCyrillic()) "СИЛОВАЯ УСТ." else "ROTOR / XMSN", 256.0F, 24.0F, 2.0F, p.getCyan(), DisplayDraw.Align.CENTER)
      paintRotor$bar$24(
         g,
         p,
         34.0F,
         82.0F,
         70.0F,
         236.0F,
         tq / 1.2,
         if (tq > 1.0) p.getRed() else (if (tq > 0.88) p.getAmber() else p.getGreen()),
         if (theme.getCyrillic()) "МОМ" else "TQ%",
         "${MathKt.roundToInt(tq * 100.toDouble())}%"
      )
      paintRotor$bar$24(
         g,
         p,
         124.0F,
         82.0F,
         70.0F,
         236.0F,
         nr / 1.15,
         if (0.9 <= nr && nr <= 1.05) p.getGreen() else p.getAmber(),
         if (theme.getCyrillic()) "НВ%" else "Nr%",
         "${MathKt.roundToInt(nr * 100.toDouble())}%"
      )
      paintRotor$bar$24(
         g,
         p,
         214.0F,
         82.0F,
         70.0F,
         236.0F,
         np / 1.15,
         if (0.9 <= np && np <= 1.05) p.getGreen() else p.getAmber(),
         if (theme.getCyrillic()) "СТ%" else "Np%",
         "${MathKt.roundToInt(np * 100.toDouble())}%"
      )
      paintRotor$bar$24(
         g,
         p,
         304.0F,
         82.0F,
         70.0F,
         236.0F,
         tgt / 950.0,
         if (tgt > 820.0) p.getRed() else (if (tgt > 720.0) p.getAmber() else p.getGreen()),
         if (theme.getCyrillic()) "Т ГАЗ" else "TGT",
         "${MathKt.roundToInt(tgt)}°"
      )
      paintRotor$bar$24(
         g,
         p,
         394.0F,
         82.0F,
         84.0F,
         236.0F,
         fuel,
         if (fuel < 0.2) p.getRed() else (if (fuel < 0.35) p.getAmber() else p.getGreen()),
         if (theme.getCyrillic()) "ТОПЛ" else "FUEL",
         "${MathKt.roundToInt(fuel * 100.toDouble())}%"
      )
      val mgbLabel: java.lang.String = if (theme.getCyrillic()) "ГЛ. РЕДУКТОР (MGB)" else "MGB OIL PRESS"
      val mgbCol: Int = if (s.getHealth() < 0.4) p.getRed() else p.getGreen()
      val modeStr: DisplayDraw = DisplayDraw.INSTANCE
      val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      `s$iv`.rect(34.0F, 382.0F, 478.0F, 434.0F, p.getBlack())
      `s$iv`.outline(34.0F, 382.0F, 478.0F, 434.0F, 2.0F, mgbCol)
      `s$iv`.draw()
      DisplayDraw.INSTANCE.text(g, "$mgbLabel  ${MathKt.roundToInt(mgb)} PSI", 256.0F, 408.0F, 1.75F, mgbCol, DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE
         .text(
            g,
            if (s.getHoverMode())
               (if (theme.getCyrillic()) "АВТОВИСЕНИЕ ВКЛ" else "AUTO-HOVER ENGAGED")
               else
               (if (theme.getCyrillic()) "РУЧНОЕ УПР." else "MANUAL FLIGHT"),
            256.0F,
            466.0F,
            1.55F,
            if (s.getHoverMode()) p.getGreen() else p.getCyan(),
            DisplayDraw.Align.CENTER
         )
      DisplayDraw.INSTANCE.outline(g, 2, 2, 510, 510, 2, p.getBezelLine())
      p.finish(g, 512)
   }

   public fun paintHsi(g: GuiGraphics, s: FlightDisplayState, rwr: RwrDisplayState, scale: Int, p: DisplayPalette, theme: DisplayTheme) {
      g.fill(0, 0, 512, 512, p.getBackground())
      val cx: Float = 256.0F
      val cy: Float = 264.0F
      val rad: Float = 166.0F
      val hdg: Double = s.getHeading()
      var var10000: java.lang.Double = s.getPathRight()
      val track: Double = var10000 ?: 0.0
      val topThreat: RwrDisplayState.Threat = CollectionsKt.firstOrNull(rwr.getThreats()) as RwrDisplayState.Threat
      val hInt: DisplayDraw = DisplayDraw.INSTANCE
      val threatTag: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val var18: DisplayDraw.Shapes = threatTag
      threatTag.disc(256.0F, 264.0F, 166.0F + 2.0F, 0.0F, p.getBlack(), 64)
      threatTag.disc(256.0F, 264.0F, 166.0F, 166.0F - 2.0F, p.getFrame(), 64)
      threatTag.disc(256.0F, 264.0F, 166.0F * 0.5F, 166.0F * 0.5F - 1.5F, p.getDim(), 48)

      for (int d = 0; d < 360; d += 5) {
         var18.tick(cx, cy, d.toDouble() - hdg, rad - (if (d % 10 == 0) 18.0F else 10.0F), rad, if (d % 10 == 0) 2.8F else 1.6F, p.getWhite())
      }

      var18.tri(cx - 9.0F, cy - rad - 16.0F, cx + 9.0F, cy - rad - 16.0F, cx, cy - rad - 2.0F, p.getAmber())
      var18.tick(cx, cy, track, 20.0F, rad - 20.0F, 2.8F, p.getGreen())
      var18.line(cx, cy - 18.0F, cx, cy + 16.0F, 3.2F, p.getWhite())
      var18.line(cx - 16.0F, cy - 2.0F, cx + 16.0F, cy - 2.0F, 3.2F, p.getWhite())
      var18.line(cx - 8.0F, cy + 14.0F, cx + 8.0F, cy + 14.0F, 2.6F, p.getWhite())
      if (topThreat != null) {
         val var43: Double = Math.toRadians(topThreat.getBearing())
         val var47: Float = cx + Math.sin(var43).toFloat() * (rad + 14.0F)
         val ty: Float = cy - Math.cos(var43).toFloat() * (rad + 14.0F)
         val tc: Int = if (topThreat.getType() === RwrDisplayState.Type.MISSILE) p.getRed() else p.getAmber()
         var18.disc(var47, ty, 7.5F, 0.0F, tc, 16)
         var18.tick(cx, cy, topThreat.getBearing(), rad - 8.0F, rad + 10.0F, 3.0F, tc)
      }

      var18.rect(cx - 46.0F, 22.0F, cx + 46.0F, 64.0F, p.getBlack())
      var18.outline(cx - 46.0F, 22.0F, cx + 46.0F, 64.0F, 2.5F, p.getWhite())
      threatTag.draw()
      val var26: IntProgression = RangesKt.step(RangesKt.until(0, 360) as IntProgression, 30)
      var var28: Int = var26.getFirst()
      val var31: Int = var26.getLast()
      val var35: Int = var26.getStep()
      if (var35 > 0 && var28 <= var31 || var35 < 0 && var31 <= var28) {
         while (true) {
            val var39: Double = Math.toRadians(var28.toDouble() - hdg)
            var var49: java.lang.String
            switch (d) {
               case 0:
                  var49 = if (theme.getCyrillic()) "С" else "N"
                  break
               case 90:
                  var49 = if (theme.getCyrillic()) "В" else "E"
                  break
               case 180:
                  var49 = if (theme.getCyrillic()) "Ю" else "S"
                  break
               case 270:
                  var49 = if (theme.getCyrillic()) "З" else "W"
                  break
               default:
                  var49 = java.lang.String.valueOf(var28 / 10)
            }

            DisplayDraw.INSTANCE
               .text(
                  g,
                  var49,
                  cx + Math.sin(var39).toFloat() * (rad - 34.0F),
                  cy - Math.cos(var39).toFloat() * (rad - 34.0F),
                  if (var28 % 90 == 0) 2.0F else 1.65F,
                  if (var28 % 90 == 0) p.getCyan() else p.getWhite(),
                  DisplayDraw.Align.CENTER
               )
            if (var28 == var31) {
               break
            }

            var28 += var35
         }
      }

      val var32: Int = MathKt.roundToInt(hdg) % 360
      val var27: Int = if (var32 == 0) 360 else var32
      val var50: DisplayDraw = DisplayDraw.INSTANCE
      val var33: Array<Any> = new Object[]{var27}
      val var10002: java.lang.String = java.lang.String.format("%03d", Arrays.copyOf(var33, var33.length))
      var50.text(g, var10002, cx, 44.0F, 2.5F, p.getWhite(), DisplayDraw.Align.CENTER)
      var28 = MathKt.roundToInt(theme.formatSpeed(s.getSpeedKmh()))
      DisplayDraw.INSTANCE.text(g, "${if (theme.getCyrillic()) "СКР" else "IAS"} $var28", 22.0F, 36.0F, 1.65F, p.getWhite(), DisplayDraw.Align.LEFT)
      DisplayDraw.INSTANCE.text(g, "GS $var28", 22.0F, 62.0F, 1.55F, p.getGreen(), DisplayDraw.Align.LEFT)
      var10000 = s.getRadarAltitude()
      if (var10000 != null) {
         DisplayDraw.INSTANCE
            .text(
               g,
               "${if (theme.getCyrillic()) "РВ" else "RALT"} ${MathKt.roundToInt(theme.formatRadarAlt(var10000.toDouble()))}",
               490.0F,
               36.0F,
               1.6F,
               p.getCyan(),
               DisplayDraw.Align.RIGHT
            )
      }

      DisplayDraw.INSTANCE.text(g, if (theme.getCyrillic()) "НП / КРС" else "HSI / NAV", 22.0F, 476.0F, 1.65F, p.getCyan(), DisplayDraw.Align.LEFT)
      if (topThreat != null) {
         val var52: java.lang.String
         if (theme.getCyrillic()) {
            val var41: Array<Any> = new Object[]{(MathKt.roundToInt(hdg + topThreat.getBearing()) % 360 + 360) % 360}
            var52 = java.lang.String.format("УГРОЗА %03d°", Arrays.copyOf(var41, var41.length))
         } else {
            val var42: Array<Any> = new Object[]{(MathKt.roundToInt(hdg + topThreat.getBearing()) % 360 + 360) % 360}
            var52 = java.lang.String.format("THREAT %03d°", Arrays.copyOf(var42, var42.length))
         }

         DisplayDraw.INSTANCE
            .text(
               g, var52, 490.0F, 476.0F, 1.55F, if (topThreat.getType() === RwrDisplayState.Type.MISSILE) p.getRed() else p.getAmber(), DisplayDraw.Align.RIGHT
            )
      }

      DisplayDraw.INSTANCE.outline(g, 2, 2, 510, 510, 2, p.getBezelLine())
      p.finish(g, 512)
   }

   @JvmStatic
   fun `paintEngine$bar`(
      `$g`: GuiGraphics,
      `$p`: DisplayPalette,
      x: Float,
      y: Float,
      w: Float,
      h: Float,
      frac: Double,
      col: Int,
      label: java.lang.String,
      valueText: java.lang.String
   ) {
      val fillH: Float = (float)(h * RangesKt.coerceIn(frac, 0.0, 1.0))
      val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
      val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(`$g`)
      `s$iv`.rect(x, y, x + w, y + h, `$p`.getTapeDark())
      `s$iv`.rect(x + 4.0F, y + h - fillH, x + w - 4.0F, y + h, col)
      `s$iv`.outline(x, y, x + w, y + h, 2.0F, `$p`.getFrame())
      `s$iv`.draw()
      DisplayDraw.INSTANCE.text(`$g`, label, x + w / 2.0F, y - 16.0F, 1.55F, `$p`.getCyan(), DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(`$g`, valueText, x + w / 2.0F, y + h + 18.0F, 1.65F, col, DisplayDraw.Align.CENTER)
   }

   @JvmStatic
   fun `paintRotor$bar$24`(
      `$g`: GuiGraphics,
      `$p`: DisplayPalette,
      x: Float,
      y: Float,
      w: Float,
      h: Float,
      frac: Double,
      col: Int,
      label: java.lang.String,
      valText: java.lang.String
   ) {
      val fillH: Float = (float)(h * RangesKt.coerceIn(frac, 0.0, 1.0))
      val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
      val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(`$g`)
      `s$iv`.rect(x, y, x + w, y + h, `$p`.getTapeDark())
      `s$iv`.rect(x + 4.0F, y + h - fillH, x + w - 4.0F, y + h, col)
      `s$iv`.outline(x, y, x + w, y + h, 2.0F, `$p`.getFrame())
      `s$iv`.draw()
      DisplayDraw.INSTANCE.text(`$g`, label, x + w / 2.0F, y - 16.0F, 1.45F, `$p`.getCyan(), DisplayDraw.Align.CENTER)
      DisplayDraw.INSTANCE.text(`$g`, valText, x + w / 2.0F, y + h + 18.0F, 1.5F, col, DisplayDraw.Align.CENTER)
   }
}
