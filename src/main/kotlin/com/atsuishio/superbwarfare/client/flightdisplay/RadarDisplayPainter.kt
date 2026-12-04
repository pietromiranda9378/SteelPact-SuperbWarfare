package com.atsuishio.superbwarfare.client.flightdisplay

import com.atsuishio.superbwarfare.client.flightdisplay.RadarDisplayState.Contact
import com.mojang.blaze3d.systems.RenderSystem
import java.util.Arrays
import java.util.Locale
import kotlin.math.MathKt
import net.minecraft.client.gui.GuiGraphics

internal object RadarDisplayPainter {
   public const val SIZE: Int = 512
   private const val L: Int = 70
   private const val R: Int = 442
   private const val T: Int = 70
   private const val B: Int = 432
   private const val CX: Int = 256

   public fun buttonX(k: Int): Float {
      return 512 * (k + 1) / 6.0F
   }

   public fun buttonY(k: Int): Float {
      return 512 * (k + 1) / 7.0F
   }

   public fun paint(g: GuiGraphics, s: RadarDisplayState, scale: Int, p: DisplayPalette, theme: DisplayTheme = DisplayTheme.US_LEGACY) {
      g.fill(0, 0, 512, 512, p.getBackground())
      this.legends(g, s, p, theme, false)
      this.grid(g, s, p, theme)
      DisplayDraw.INSTANCE.scissor(512, 70, 70, 442, 432, scale)
      if (s.getStatus() === RadarDisplayState.Status.ACTIVE) {
         val x: Float = this.xOf(s.getSweep())
         val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
         val `$i$f$sortedBy`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
         `$i$f$sortedBy`.rect(x - 1.5F, 70.0F, x + 1.5F, 432.0F, p.getGreen() and 16777215 or -1610612736)
         `$i$f$sortedBy`.rect(x - 9.0F, 70.0F, x + 9.0F, 432.0F, p.getGreen() and 16777215 or 570425344)
         `$i$f$sortedBy`.draw()

         for (RadarDisplayState.Contact c : CollectionsKt.sortedWith(s.getContacts(), new RadarDisplayPainter$paint$$inlined$sortedBy$1())) {
            this.contactBScope(g, var14, s, p, theme)
         }
      }

      RenderSystem.disableScissor()
      DisplayDraw.INSTANCE.outline(g, 70, 70, 442, 432, 2, p.getFrame())
      this.drawStatusBanner(g, s, p, theme, 256.0F, 251.0F)
      this.lockedData(g, s, p, theme)
      DisplayDraw.INSTANCE.outline(g, 2, 2, 510, 510, 2, p.getBezelLine())
      p.finish(g, 512)
   }

   public fun paintPpi(g: GuiGraphics, s: RadarDisplayState, scale: Int, p: DisplayPalette, theme: DisplayTheme = DisplayTheme.US_LEGACY) {
      g.fill(0, 0, 512, 512, p.getBackground())
      this.legends(g, s, p, theme, true)
      val cx: Float = 256.0F
      val cy: Float = 256.0F
      val rad: Float = 180.0F
      val q: DisplayDraw = DisplayDraw.INSTANCE
      val a: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val `$this$paintPpi_u24lambda_u242`: DisplayDraw.Shapes = a
      a.disc(256.0F, 256.0F, 180.0F + 3.0F, 0.0F, p.getBlack(), 64)
      a.disc(256.0F, 256.0F, 180.0F, 180.0F - 2.2F, p.getFrame(), 64)
      a.disc(256.0F, 256.0F, 180.0F * 0.75F, 180.0F * 0.75F - 1.6F, p.getDim(), 64)
      a.disc(256.0F, 256.0F, 180.0F * 0.5F, 180.0F * 0.5F - 1.6F, p.getDim(), 64)
      a.disc(256.0F, 256.0F, 180.0F * 0.25F, 180.0F * 0.25F - 1.6F, p.getDim(), 64)
      val x: IntProgression = RangesKt.step(RangesKt.until(0, 360) as IntProgression, 30)
      var y: Int = x.getFirst()
      var wedges: Int = x.getLast()
      val var17: Int = x.getStep()
      if (var17 > 0 && y <= wedges || var17 < 0 && wedges <= y) {
         while (true) {
            val major: Boolean = y % 90 == 0
            `$this$paintPpi_u24lambda_u242`.tick(
               cx, cy, y.toDouble(), rad - (if (y % 90 == 0) 14.0F else 8.0F), rad, if (y % 90 == 0) 2.5F else 1.6F, p.getFrame()
            )
            if (major) {
               `$this$paintPpi_u24lambda_u242`.tick(cx, cy, y.toDouble(), 14.0F, rad - 16.0F, 1.2F, p.getDim())
            }

            if (y == wedges) {
               break
            }

            y += var17
         }
      }

      if (s.getStatus() === RadarDisplayState.Status.ACTIVE) {
         val sweepDeg: Double = s.getPpiSweepDeg()
         wedges = 12
         val trailDeg: Double = 42.0

         for (int w = 0; w < wedges; w++) {
            val a0: Double = Math.toRadians(sweepDeg - (w + 1).toDouble() * trailDeg / wedges.toDouble())
            val a1: Double = Math.toRadians(sweepDeg - w.toDouble() * trailDeg / wedges.toDouble())
            `$this$paintPpi_u24lambda_u242`.tri(
               cx,
               cy,
               cx + Math.sin(a0).toFloat() * (rad - 2.0F),
               cy - Math.cos(a0).toFloat() * (rad - 2.0F),
               cx + Math.sin(a1).toFloat() * (rad - 2.0F),
               cy - Math.cos(a1).toFloat() * (rad - 2.0F),
               p.getGreen() and 16777215 or RangesKt.coerceIn((int)((1.0F - w.toFloat() / wedges.toFloat()) * 88.toFloat()), 4, 88) shl 24
            )
         }

         `$this$paintPpi_u24lambda_u242`.tick(cx, cy, sweepDeg, 0.0F, rad - 2.0F, 2.8F, p.getGreen())
      }

      `$this$paintPpi_u24lambda_u242`.line(cx, cy - 10.0F, cx, cy + 8.0F, 2.4F, p.getWhite())
      `$this$paintPpi_u24lambda_u242`.line(cx - 9.0F, cy, cx + 9.0F, cy, 2.4F, p.getWhite())
      a.draw()

      for (int qx = 1; qx < 4; qx++) {
         DisplayDraw.INSTANCE
            .text(
               g,
               this.formatRangeValue(s.getRangeScale() * qx.toDouble() / 4.0, theme),
               cx + 6.0F,
               cy - rad * qx.toFloat() / 4.0F + 10.0F,
               1.15F,
               p.getDim(),
               DisplayDraw.Align.LEFT
            )
      }

      if (s.getStatus() === RadarDisplayState.Status.ACTIVE) {
         for (RadarDisplayState.Contact c : CollectionsKt.sortedWith(s.getContacts(), new RadarDisplayPainter$paintPpi$$inlined$sortedBy$1())) {
            val var36: Double = Math.toRadians(var34.getBearing())
            val var37: Float = RangesKt.coerceIn((float)(var34.getRange() / s.getRangeScale() * (rad - 8.0F).toDouble()), 10.0F, rad - 8.0F)
            this.drawContactSymbol(g, cx + Math.sin(var36).toFloat() * var37, cy - Math.cos(var36).toFloat() * var37, var34, p)
         }
      }

      this.drawStatusBanner(g, s, p, theme, cx, cy)
      this.lockedData(g, s, p, theme)
      DisplayDraw.INSTANCE.outline(g, 2, 2, 510, 510, 2, p.getBezelLine())
      p.finish(g, 512)
   }

   private fun drawStatusBanner(g: GuiGraphics, s: RadarDisplayState, p: DisplayPalette, theme: DisplayTheme, cx: Float, cy: Float) {
      if (s.getStatus() != RadarDisplayState.Status.ACTIVE) {
         var var10000: java.lang.String
         switch (RadarDisplayPainter.WhenMappings.$EnumSwitchMapping$0[s.getStatus().ordinal()]) {
            case 1:
               var10000 = if (theme.getCyrillic()) "НЕТ РЛС" else "NO RADAR"
               break
            case 2:
               var10000 = if (theme.getCyrillic()) "РЛС ОТКЛ" else "RADAR STBY"
               break
            case 3:
               return
            default:
               throw NoWhenBranchMatchedException()
         }

         val color: Int = if (s.getStatus() === RadarDisplayState.Status.NO_RADAR) p.getAmber() else p.getDim()
         val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
         val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
         `s$iv`.rect(cx - 88.0F, cy - 20.0F, cx + 88.0F, cy + 20.0F, p.getBlack())
         `s$iv`.outline(cx - 88.0F, cy - 20.0F, cx + 88.0F, cy + 20.0F, 2.0F, color)
         `s$iv`.draw()
         DisplayDraw.INSTANCE.text(g, var10000, cx, cy, 2.0F, color, DisplayDraw.Align.CENTER)
      }
   }

   private fun xOf(bearing: Double): Float {
      return (256 + bearing / 60.0 * 186).toFloat()
   }

   private fun yOf(range: Double, scale: Double): Float {
      return (432 - range / scale * 362).toFloat()
   }

   internal fun formatRangeLabel(rangeBlocks: Double, theme: DisplayTheme): String {
      return if (theme.getCyrillic())
         "Д=${this.formatRangeValue(rangeBlocks, theme)}${theme.getRangeUnit()}"
         else
         (
            if (theme.getMetric())
               "${this.formatRangeValue(rangeBlocks, theme)} ${theme.getRangeUnit()}"
               else
               "${this.formatRangeValue(rangeBlocks, theme)} ${theme.getRangeUnit()}"
         )
   }

   private fun formatRangeValue(rangeBlocks: Double, theme: DisplayTheme): String {
      val var10000: java.lang.String
      if (theme.getMetric()) {
         val km: Double = rangeBlocks / 100.0
         if (rangeBlocks / 100.0 >= 10.0) {
            var10000 = java.lang.String.valueOf(MathKt.roundToInt(km))
         } else {
            val var6: Locale = Locale.ROOT
            val var8: Array<Any> = new Object[]{km}
            var10000 = java.lang.String.format(var6, "%.1f", Arrays.copyOf(var8, var8.length))
         }
      } else {
         var10000 = java.lang.String.valueOf(RangesKt.coerceAtLeast(MathKt.roundToInt(rangeBlocks / 50.0), 5))
      }

      return var10000
   }

   private fun legends(g: GuiGraphics, s: RadarDisplayState, p: DisplayPalette, theme: DisplayTheme, ppi: Boolean) {
      val top: Array<java.lang.String>
      var var10000: Array<java.lang.String> = top = if (theme.getCyrillic())
         new java.lang.String[]{"РЛС", "ОБЗ", "СНП", if (ppi) "КРУГ" else "СЕКТ", "МЕНЮ"}
         else
         (
            if (theme.getFrench())
               new java.lang.String[]{"VTB", "RDI", "RDY", if (ppi) "PPI" else "BAL", "MENU"}
               else
               (
                  if (theme.getSwedish())
                     new java.lang.String[]{"PS-46", "TI", "TWS", if (ppi) "PPI" else "SÖK", "MENY"}
                     else
                     (
                        if (theme.getChinese())
                           new java.lang.String[]{"PLAAF", "RWS", "TWS", if (ppi) "PPI" else "SCAN", "MENU"}
                           else
                           new java.lang.String[]{theme.getRadarHeader(), "RWS", "TWS", if (ppi) "PPI" else "SCAN", "MENU"}
                     )
               )
         )
      val var17: Int = if (ppi) 3 else (if (StringsKt.equals(s.getMode(), "TWS", true)) 2 else 1)
      var bottom: Int = 0

      for (int hdg = var10000.length; bottom < hdg; bottom++) {
         val it: java.lang.String = top[bottom]
         val var12: Boolean = bottom == var17 && s.getStatus() === RadarDisplayState.Status.ACTIVE
         DisplayDraw.INSTANCE.text(g, it, this.buttonX(bottom), 18.0F, 1.55F, if (var12) p.getWhite() else p.getCyan(), DisplayDraw.Align.CENTER)
         if (var12) {
            DisplayDraw.INSTANCE
               .outline(g, MathKt.roundToInt(this.buttonX(bottom) - 26.toFloat()), 8, MathKt.roundToInt(this.buttonX(bottom) + 26.toFloat()), 29, 2, p.getWhite())
         }
      }

      val var18: Array<java.lang.String>
      var10000 = var18 = if (theme.getCyrillic())
         new java.lang.String[]{"РЕЖ", "НП", "РЛС", "ВВ/ВЗ", "СПО"}
         else
         (
            if (theme.getFrench())
               new java.lang.String[]{"MOD", "HSI", "VTB", "ARM", "EW"}
               else
               (
                  if (theme.getSwedish())
                     new java.lang.String[]{"BYT", "HSI", "PS46", "VAP", "EW"}
                     else
                     new java.lang.String[]{"SWAP", "HSI", "FCR", theme.getStoresHeader(), theme.getEwHeader()}
               )
         )
      var var23: Int = 0

      for (int k = var10000.length; var23 < k; var23++) {
         DisplayDraw.INSTANCE.text(g, var18[var23], this.buttonX(var23), 495.0F, 1.5F, if (var23 == 2) p.getWhite() else p.getCyan(), DisplayDraw.Align.CENTER)
      }

      DisplayDraw.INSTANCE.text(g, "▲", 14.0F, this.buttonY(0), 1.5F, p.getCyan(), DisplayDraw.Align.LEFT)
      DisplayDraw.INSTANCE
         .text(g, this.formatRangeLabel$superbwarfare(s.getRangeScale(), theme), 10.0F, this.buttonY(1), 1.35F, p.getWhite(), DisplayDraw.Align.LEFT)
      DisplayDraw.INSTANCE.text(g, "▼", 14.0F, this.buttonY(2), 1.5F, p.getCyan(), DisplayDraw.Align.LEFT)
      DisplayDraw.INSTANCE.text(g, if (ppi) "360°" else "A6", 14.0F, this.buttonY(4), 1.45F, p.getCyan(), DisplayDraw.Align.LEFT)
      DisplayDraw.INSTANCE.text(g, "4B", 14.0F, this.buttonY(5), 1.45F, p.getCyan(), DisplayDraw.Align.LEFT)
      DisplayDraw.INSTANCE.text(g, if (theme.getCyrillic()) "КРС" else "HDG", 498.0F, this.buttonY(0), 1.4F, p.getCyan(), DisplayDraw.Align.RIGHT)
      val var25: Int = MathKt.roundToInt(s.getHeading()) % 360
      DisplayDraw.INSTANCE
         .text(
            g,
            StringsKt.padStart(java.lang.String.valueOf(if (var25 == 0) 360 else var25), 3, '0'),
            498.0F,
            this.buttonY(1),
            1.55F,
            p.getWhite(),
            DisplayDraw.Align.RIGHT
         )
      DisplayDraw.INSTANCE.text(g, if (theme.getCyrillic()) "ЦЕЛ" else "TGT", 498.0F, this.buttonY(3), 1.4F, p.getCyan(), DisplayDraw.Align.RIGHT)
      DisplayDraw.INSTANCE.text(g, java.lang.String.valueOf(s.getContacts().size()), 498.0F, this.buttonY(4), 1.55F, p.getWhite(), DisplayDraw.Align.RIGHT)
   }

   private fun grid(g: GuiGraphics, s: RadarDisplayState, p: DisplayPalette, theme: DisplayTheme) {
      val q: DisplayDraw = DisplayDraw.INSTANCE
      val label: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val `$this$grid_u24lambda_u246`: DisplayDraw.Shapes = label
      label.rect(70.0F, 70.0F, 442.0F, 432.0F, p.getBlack())

      for (int qx = 1; qx < 4; qx++) {
         val x: Float = 70 + 362 * qx / 4.0F

         for (float xx = 74.0F; xx < 442.0F; xx += 22.0F) {
            `$this$grid_u24lambda_u246`.rect(xx, x, Math.min(xx + 10.0F, 442.0F), x + 2.0F, p.getDim())
         }
      }

      for (int a = -60; a <= 60; a += 10) {
         val var18: Float = INSTANCE.xOf(var17.toDouble())
         val var19: Boolean = var17 % 30 == 0
         `$this$grid_u24lambda_u246`.rect(var18 - 1.0F, 432.toFloat() - (if (var17 % 30 == 0) 14.0F else 7.0F), var18 + 1.0F, 432.0F, p.getFrame())
         if (var19 && var17 != -60 && var17 != 60) {
            for (float y = 74.0F; y < 416.0F; y += 18.0F) {
               `$this$grid_u24lambda_u246`.rect(var18, y, var18 + 2.0F, Math.min(y + 6.0F, 416.0F), p.getDim())
            }
         }
      }

      `$this$grid_u24lambda_u246`.tri(247.0F, 448.0F, 265.0F, 448.0F, 256.0F, 436.0F, p.getWhite())
      label.draw()

      for (int qx = 1; qx < 4; qx++) {
         DisplayDraw.INSTANCE
            .text(
               g,
               this.formatRangeValue(s.getRangeScale() * (4 - qx).toDouble() / 4.0, theme),
               76.0F,
               70.toFloat() + (362 * qx).toFloat() / 4.0F - 9.0F,
               1.2F,
               p.getDim(),
               DisplayDraw.Align.LEFT
            )
      }
   }

   private fun contactBScope(g: GuiGraphics, c: Contact, s: RadarDisplayState, p: DisplayPalette, theme: DisplayTheme) {
      val x: Float = this.xOf(c.getBearing())
      val y: Float = this.yOf(c.getRange(), s.getRangeScale())
      this.drawContactSymbol(g, x, y, c, p)
      if (c.getAir()) {
         val alt: Int = if (theme.getMetric())
            MathKt.roundToInt(c.getRelativeAltitude() / 10.0)
            else
            MathKt.roundToInt(c.getRelativeAltitude() * 3.28084 / 100.0)
         DisplayDraw.INSTANCE
            .text(
               g,
               "${if (alt > 0) "+" else ""}$alt",
               x,
               y + 16.0F,
               1.25F,
               if (c.getLocked()) p.getAmber() else (if (c.getFriendly()) p.getGreen() else p.getWhite()),
               DisplayDraw.Align.CENTER
            )
      }
   }

   private fun drawContactSymbol(g: GuiGraphics, x: Float, y: Float, c: Contact, p: DisplayPalette) {
      val color: Int = if (c.getLocked()) p.getAmber() else (if (c.getFriendly()) p.getGreen() else (if (c.getAir()) p.getWhite() else p.getCyan()))
      val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
      val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      if (c.getFriendly()) {
         `s$iv`.disc(x, y, 9.5F, 7.0F, color, 20)
      } else if (c.getAir()) {
         `s$iv`.rect(x - 8.5F, y - 8.5F, x + 8.5F, y + 8.5F, color)
      } else {
         `s$iv`.outline(x - 8.5F + 1.0F, y - 8.5F + 1.0F, x + 8.5F - 1.0F, y + 8.5F - 1.0F, 2.2F, color)
      }

      if (c.getLocked()) {
         `s$iv`.disc(x, y, 16.5F, 13.5F, p.getAmber(), 32)
         `s$iv`.line(x, y - 16.5F, x, y - 28.0F, 2.8F, p.getAmber())
      }

      `s$iv`.draw()
   }

   private fun lockedData(g: GuiGraphics, s: RadarDisplayState, p: DisplayPalette, theme: DisplayTheme) {
      val it: java.util.Iterator = s.getContacts().iterator()

      var var10000: Any
      while (true) {
         if (it.hasNext()) {
            val var10: Any = it.next()
            if (!(var10 as RadarDisplayState.Contact).getLocked()) {
               continue
            }

            var10000 = var10
            break
         }

         var10000 = null
         break
      }

      var10000 = var10000 as RadarDisplayState.Contact
      if (var10000 as RadarDisplayState.Contact != null) {
         val dist: java.lang.String = this.formatRangeValue(((RadarDisplayState.Contact)var10000).getRange(), theme)
         if (theme.getCyrillic()) {
            val var14: Int = MathKt.roundToInt(((RadarDisplayState.Contact)var10000).getBearing())
            var10000 = "П${if (var14 >= 0) "+$var14" else java.lang.String.valueOf(var14)}  Д$dist  V${MathKt.roundToInt(
               ((RadarDisplayState.Contact)var10000).getClosing()
            )}"
         } else {
            val var15: Int = MathKt.roundToInt(((RadarDisplayState.Contact)var10000).getBearing())
            var10000 = "B${if (var15 >= 0) "R$var15" else "L${Math.abs(var15)}"}  R$dist  Vc${MathKt.roundToInt(
               ((RadarDisplayState.Contact)var10000).getClosing()
            )}"
         }

         DisplayDraw.INSTANCE.text(g, (java.lang.String)var10000, 256.0F, 54.0F, 1.5F, p.getAmber(), DisplayDraw.Align.CENTER)
      }
   }
}
