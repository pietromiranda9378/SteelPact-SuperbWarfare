package com.atsuishio.superbwarfare.client.flightdisplay

import java.util.Locale
import kotlin.jvm.internal.Ref.DoubleRef
import kotlin.math.MathKt
import net.minecraft.client.gui.GuiGraphics

internal object StoresDisplayPainter {
   public const val SIZE: Int = 512
   private const val L: Float = 44.0F
   private const val R: Float = 468.0F
   private const val T: Float = 58.0F
   private const val B: Float = 398.0F

   public fun paint(g: GuiGraphics, s: StoresDisplayState, scale: Int, p: DisplayPalette, theme: DisplayTheme = DisplayTheme.US_LEGACY) {
      g.fill(0, 0, 512, 512, p.getBackground())
      this.legends(g, s, p, theme)
      if (!s.getLive()) {
         DisplayDraw.INSTANCE.text(g, theme.getStoresHeader(), 256.0F, 236.0F, 3.0F, p.getDim(), DisplayDraw.Align.CENTER)
         DisplayDraw.INSTANCE.text(g, if (theme.getCyrillic()) "ОЖИД" else "STBY", 256.0F, 274.0F, 2.0F, p.getDim(), DisplayDraw.Align.CENTER)
      } else {
         this.diagram(g, s, p)
         this.footer(g, s, p, theme)
      }

      DisplayDraw.INSTANCE.outline(g, 2, 2, 510, 510, 2, p.getBezelLine())
      p.finish(g, 512)
   }

   private fun legends(g: GuiGraphics, s: StoresDisplayState, p: DisplayPalette, theme: DisplayTheme) {
      val top: Array<java.lang.String>
      var var10000: Array<java.lang.String> = top = if (theme.getCyrillic())
         new java.lang.String[]{"СБР", "ВЗ", "ВВ", "ВООР", "МЕНЮ"}
         else
         (
            if (theme.getFrench())
               new java.lang.String[]{"JET", "A-S", "A-A", "ARM", "MENU"}
               else
               (
                  if (theme.getHelicopter())
                     new java.lang.String[]{"JET", "MSL", "RKT", "WPN", "MENU"}
                     else
                     (
                        if (theme === DisplayTheme.US_A10)
                           new java.lang.String[]{"S-J", "PROF", "STAT", "DSMS", "INV"}
                           else
                           new java.lang.String[]{"S-J", "A-G", "A-A", "INV", "MENU"}
                     )
               )
         )
      var var15: Int = 0

      for (int var7 = var10000.length; var15 < var7; var15++) {
         val k: java.lang.String = top[var15]
         val label: Float = RadarDisplayPainter.INSTANCE.buttonX(var15)
         DisplayDraw.INSTANCE.text(g, k, label, 18.0F, 1.55F, if (var15 == 3) p.getWhite() else p.getCyan(), DisplayDraw.Align.CENTER)
         if (var15 == 3) {
            DisplayDraw.INSTANCE.outline(g, MathKt.roundToInt(label - 24.toFloat()), 8, MathKt.roundToInt(label + 24.toFloat()), 29, 2, p.getWhite())
         }
      }

      val var16: Array<java.lang.String>
      var10000 = var16 = if (theme.getCyrillic())
         new java.lang.String[]{"РЕЖ", "НП", "ВООР", "РЛС", "СПО"}
         else
         (
            if (theme.getFrench())
               new java.lang.String[]{"MOD", "HSI", "ARM", "VTB", "EW"}
               else
               (
                  if (theme.getHelicopter())
                     new java.lang.String[]{"SWAP", "HSI", "WPN", "FCR", "ASE"}
                     else
                     new java.lang.String[]{"SWAP", "HSI", theme.getStoresHeader(), theme.getRadarHeader(), theme.getEwHeader()}
               )
         )
      var var21: Int = 0

      for (int k = var10000.length; var21 < k; var21++) {
         DisplayDraw.INSTANCE
            .text(
               g,
               var16[var21],
               RadarDisplayPainter.INSTANCE.buttonX(var21),
               495.0F,
               1.55F,
               if (var21 == 2) p.getWhite() else p.getCyan(),
               DisplayDraw.Align.CENTER
            )
      }
   }

   private fun diagram(g: GuiGraphics, s: StoresDisplayState, p: DisplayPalette) {
      val minX: DoubleRef = DoubleRef()
      minX.element = java.lang.Double.MAX_VALUE
      val maxX: DoubleRef = DoubleRef()
      maxX.element = -java.lang.Double.MAX_VALUE
      val minZ: DoubleRef = DoubleRef()
      minZ.element = java.lang.Double.MAX_VALUE
      val maxZ: DoubleRef = DoubleRef()
      maxZ.element = -java.lang.Double.MAX_VALUE

      for (double[] pl : s.getPlanform()) {
         for (int i = 0; i + 1 < pl.length; i += 2) {
            diagram$include(minX, maxX, minZ, maxZ, pl[k], pl[k + 1])
         }
      }

      for (StoresDisplayState.Station st : s.getStations()) {
         diagram$include(minX, maxX, minZ, maxZ, var36.getX(), var36.getZ())
      }

      if (minX.element > maxX.element) {
         minX.element = -1.0
         maxX.element = 1.0
         minZ.element = -1.0
         maxZ.element = 1.0
      }

      val var38: Float = Math.min.toFloat()(
            424.0F.toDouble() / Math.max(maxX.element - minX.element, 0.5), 340.0F.toDouble() / Math.max(maxZ.element - minZ.element, 0.5)
         )
         * 0.94F
      val cx: Float = 256.0F
      val cy: Float = 228.0F
      val mx: Double = (minX.element + maxX.element) / 2
      val mz: Double = (minZ.element + maxZ.element) / 2
      val ordered: java.util.List = CollectionsKt.sortedWith(CollectionsKt.withIndex(s.getStations()), new StoresDisplayPainter$diagram$$inlined$sortedBy$1())
      val var39: DisplayDraw = DisplayDraw.INSTANCE
      val n: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      val iv: DisplayDraw.Shapes = n

      for (double[] pl : s.getPlanform()) {
         for (int i = 0; i + 3 < pl.length; i += 2) {
            iv.line(
               diagram$sx(cx, mx, var38, label[below]),
               diagram$sy(cy, mz, var38, label[below + 1]),
               diagram$sx(cx, mx, var38, label[below + 2]),
               diagram$sy(cy, mz, var38, label[below + 3]),
               2.2F,
               p.getGreen()
            )
         }

         if (label.length >= 4) {
            iv.line(
               diagram$sx(cx, mx, var38, label[label.length - 2]),
               diagram$sy(cy, mz, var38, label[label.length - 1]),
               diagram$sx(cx, mx, var38, label[0]),
               diagram$sy(cy, mz, var38, label[1]),
               2.2F,
               p.getGreen()
            )
         }
      }

      for (float y = 58.0F; y < 398.0F; y += 16.0F) {
         iv.line(
            cx - (float)((0.toDouble() - mx) * var38.toDouble()),
            var46,
            cx - (float)((0.toDouble() - mx) * var38.toDouble()),
            Math.min(var46 + 8.0F, 398.0F),
            1.2F,
            p.getDim()
         )
      }

      for (IndexedValue ivx : ordered) {
         val var52: StoresDisplayState.Station = ivx.getValue() as StoresDisplayState.Station
         val var54: Float = diagram$sx(cx, mx, var38, var52.getX())
         val yy: Float = diagram$sy(cy, mz, var38, var52.getZ())
         val color: Int = if (var52.getSelected()) p.getAmber() else (if (var52.getLoaded()) p.getWhite() else p.getDim())
         if (!var52.getLoaded()) {
            iv.outline(var54 - 7.0F, yy - 7.0F, var54 + 7.0F, yy + 7.0F, 2.0F, color)
         } else {
            run label136@{
               run label135@{
                  run label134@{
                     val t: java.lang.String = var52.getCategory()
                     if (t != null) {
                        switch (t.hashCode()) {
                           case -1150626692:
                              if (t.equals("COMMAND_GUIDED")) {
                                 return@label135
                              }
                              break
                           case -912900581:
                              if (t.equals("AIR_TO_AIR")) {
                                 return@label135
                              }
                              break
                           case -682735377:
                              if (t.equals("GUN_TURRET")) {
                                 return@label134
                              }
                              break
                           case -308208906:
                              if (t.equals("AIR_TO_GROUND")) {
                                 return@label135
                              }
                              break
                           case 327883716:
                              if (t.equals("ANTI_RADIATION")) {
                                 return@label135
                              }
                              break
                           case 626485945:
                              if (t.equals("MISSILE_LAUNCHER")) {
                                 return@label135
                              }
                              break
                           case 714151482:
                              if (t.equals("ROCKET_POD")) {
                                 return@label134
                              }
                              break
                           case 1096673926:
                              if (t.equals("GUN_POD")) {
                                 return@label134
                              }
                              break
                           case 1407399287:
                              if (t.equals("TARGETING_POD")) {
                                 iv.rect(var54 - 4.0F, yy - 6.0F, var54 + 4.0F, yy + 13.0F, color)
                                 iv.disc(var54, yy - 9.0F, 6.0F, 0.0F, color, 16)
                                 return@label136
                              }
                              break
                           case 1996486869:
                              if (t.equals("CRUISE")) {
                                 return@label135
                              }
                           default:
                        }
                     }

                     iv.disc(var54, yy - 1.0F, 7.5F, 0.0F, color, 20)
                     iv.poly(new float[]{var54 - 3.0F, yy + 5.0F, var54 + 3.0F, yy + 5.0F, var54 + 6.0F, yy + 13.0F, var54 - 6.0F, yy + 13.0F}, color)
                     return@label136
                  }

                  iv.rect(var54 - 6.0F, yy - 12.0F, var54 + 6.0F, yy + 12.0F, color)
                  return@label136
               }

               iv.rect(var54 - 3.0F, yy - 12.0F, var54 + 3.0F, yy + 13.0F, color)
               iv.tri(var54 - 3.0F, yy - 12.0F, var54 + 3.0F, yy - 12.0F, var54, yy - 18.0F, color)
               iv.tri(var54 - 3.0F, yy + 7.0F, var54 - 9.0F, yy + 14.0F, var54 - 3.0F, yy + 13.0F, color)
               iv.tri(var54 + 3.0F, yy + 7.0F, var54 + 9.0F, yy + 14.0F, var54 + 3.0F, yy + 13.0F, color)
            }

            if (var52.getInternal()) {
               for (float t = -12.0F; t < 12.0F; t += 8.0F) {
                  iv.rect(var54 - 12.0F, yy + var56, var54 - 10.0F, yy + var56 + 4.0F, p.getDim())
                  iv.rect(var54 + 10.0F, yy + var56, var54 + 12.0F, yy + var56 + 4.0F, p.getDim())
               }
            }
         }
      }

      n.draw()
      val var40: java.util.Iterator = ordered.iterator()
      var var42: Int = 0

      while (var40.hasNext()) {
         val var43: Int = var42++
         val var45: StoresDisplayState.Station = (var40.next() as IndexedValue).getValue() as StoresDisplayState.Station
         val var47: Float = diagram$sx(cx, mx, var38, var45.getX())
         val var49: Float = diagram$sy(cy, mz, var38, var45.getZ())
         DisplayDraw.INSTANCE
            .text(
               g,
               if (var45.getStore() == null)
                  "---"
                  else
                  (
                     if (var45.getRemaining() > 1)
                        "${this.short(var45.getStore())} x${var45.getRemaining()}"
                        else
                        (if (var45.getRemaining() == 1) this.short(var45.getStore()) else "${this.short(var45.getStore())} 0")
                  ),
               var47,
               if (var43 % 2 == 0) var49 + 24.0F else var49 - 22.0F,
               1.15F,
               if (var45.getSelected()) p.getAmber() else (if (var45.getLoaded()) p.getWhite() else p.getDim()),
               DisplayDraw.Align.CENTER
            )
      }
   }

   private fun footer(g: GuiGraphics, s: StoresDisplayState, p: DisplayPalette, theme: DisplayTheme) {
      val gunTag: java.lang.String = if (theme.getCyrillic()) "ПШК" else "GUN"
      DisplayDraw.INSTANCE
         .text(
            g,
            if (s.getGuns().isEmpty())
               "$gunTag ---"
               else
               "$gunTag ${CollectionsKt.joinToString$default(s.getGuns(), " ", null, null, 0, null, StoresDisplayPainter::footer$lambda$2, 30, null)}",
            44.0F,
            422.0F,
            1.35F,
            p.getWhite(),
            DisplayDraw.Align.LEFT
         )
      DisplayDraw.INSTANCE
         .text(
            g,
            "${if (theme.getCyrillic()) "МАС" else "WT"} ${MathKt.roundToInt(s.getPayloadKg())} KG",
            468.0F,
            422.0F,
            1.35F,
            p.getCyan(),
            DisplayDraw.Align.RIGHT
         )
      val staTag: java.lang.Iterable = s.getStations()
      val var10000: Int
      if (staTag is java.util.Collection && (staTag as java.util.Collection).isEmpty()) {
         var10000 = 0
      } else {
         val fStr: Int = 0

         for (Object element$iv : $this$count$iv) {
            if ((cmText as StoresDisplayState.Station).getLoaded()) {
               if (++fStr < 0) {
                  CollectionsKt.throwCountOverflow()
               }
            }
         }

         var10000 = fStr
      }

      DisplayDraw.INSTANCE
         .text(g, "${if (theme.getCyrillic()) "ТЧК" else "STA"} $var10000/${s.getStations().size()}", 44.0F, 444.0F, 1.35F, p.getCyan(), DisplayDraw.Align.LEFT)
      val var26: java.util.Iterator = s.getStations().iterator()

      while (true) {
         if (var26.hasNext()) {
            val `element$ivx`: Any = var26.next()
            if (!(`element$ivx` as StoresDisplayState.Station).getSelected()) {
               continue
            }

            var32 = `element$ivx`
            break
         }

         var32 = null
         break
      }

      val var19: java.lang.String = if (var32 as StoresDisplayState.Station != null) (var32 as StoresDisplayState.Station).getStore() else null
      if (var19 != null) {
         DisplayDraw.INSTANCE
            .text(g, "${if (theme.getCyrillic()) "ВЫБ" else "SEL"} ${this.short(var19)}", 468.0F, 444.0F, 1.35F, p.getAmber(), DisplayDraw.Align.RIGHT)
      }

      if (s.getFlares() != null || s.getChaff() != null) {
         run label85@{
            val var33: Int = s.getFlares()
            if (var33 != null) {
               val var28: Int = var33.toInt()
               var34 = if (var28 >= 255) "∞" else java.lang.String.valueOf(var28)
               if (var34 != null) {
                  return@label85
               }
            }

            var34 = "--"
         }

         run label79@{
            val var35: Int = s.getChaff()
            if (var35 != null) {
               val var30: Int = var35.toInt()
               var36 = if (var30 >= 255) "∞" else java.lang.String.valueOf(var30)
               if (var36 != null) {
                  return@label79
               }
            }

            var36 = "--"
         }

         DisplayDraw.INSTANCE
            .text(
               g,
               StringsKt.trim(if (theme.getCyrillic()) "ЛТЦ $var34  ДО $var36  ${s.getCmProgram()}" else "FLR $var34  CHF $var36  ${s.getCmProgram()}")
                  .toString(),
               256.0F,
               468.0F,
               1.35F,
               p.getGreen(),
               DisplayDraw.Align.CENTER
            )
      }
   }

   private fun short(name: String): String {
      var var10000: java.lang.String = StringsKt.trim(Regex("\\s*[·(].*$").replace(name, "")).toString().toUpperCase(Locale.ROOT)
      if (var10000.length() <= 9) {
         var10000 = var10000
      } else {
         var10000 = var10000.substring(0, 9)
      }

      return var10000
   }

   private fun near(a: Float, b: Float): Boolean {
      return Math.abs(a - b) < 1.0F
   }

   @JvmStatic
   fun `diagram$include`(minX: DoubleRef, maxX: DoubleRef, minZ: DoubleRef, maxZ: DoubleRef, x: Double, z: Double) {
      minX.element = Math.min(minX.element, x)
      maxX.element = Math.max(maxX.element, x)
      minZ.element = Math.min(minZ.element, z)
      maxZ.element = Math.max(maxZ.element, z)
   }

   @JvmStatic
   fun `diagram$sx`(cx: Float, mx: Double, k: Float, x: Double): Float {
      return cx - (float)((x - mx) * k)
   }

   @JvmStatic
   fun `diagram$sy`(cy: Float, mz: Double, k: Float, z: Double): Float {
      return cy - (float)((z - mz) * k)
   }

   @JvmStatic
   fun `footer$lambda$2`(it: java.lang.String): java.lang.CharSequence {
      return INSTANCE.short(it)
   }
}
