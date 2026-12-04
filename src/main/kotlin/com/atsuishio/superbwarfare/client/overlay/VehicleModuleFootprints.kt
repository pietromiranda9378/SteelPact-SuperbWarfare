package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleModuleHudMarker
import com.atsuishio.superbwarfare.client.overlay.VehicleHullRaster.Image
import com.mojang.blaze3d.vertex.PoseStack
import java.util.Locale
import kotlin.internal.ProgressionUtilKt
import kotlin.math.MathKt
import net.minecraft.client.gui.GuiGraphics

internal object VehicleModuleFootprints {
   private const val SUB: Int = 2

   public fun hasFootprint(marker: VehicleModuleHudMarker): Boolean {
      val `$this$any$iv`: java.lang.Iterable = marker.getFootprints()
      var var20: Boolean
      if (`$this$any$iv` is java.util.Collection && (`$this$any$iv` as java.util.Collection).isEmpty()) {
         var20 = false
      } else {
         val var4: java.util.Iterator = `$this$any$iv`.iterator()

         while (true) {
            if (!var4.hasNext()) {
               var20 = false
               break
            }

            run label47@{
               val it: DoubleArray = var4.next() as DoubleArray
               if (it.length >= 6) {
                  val `$this$all$iv`: DoubleArray = it
                  var var10: Int = 0
                  val var11: Int = it.length

                  while (true) {
                     if (var10 >= var11) {
                        var20 = true
                        break
                     }

                     if (java.lang.Double.isInfinite(`$this$all$iv`[var10]) || java.lang.Double.isNaN(`$this$all$iv`[var10])) {
                        var20 = false
                        break
                     }

                     var10++
                  }

                  if (var20) {
                     var20 = true
                     return@label47
                  }
               }

               var20 = false
            }

            if (var20) {
               var20 = true
               break
            }
         }
      }

      return var20
   }

   public fun area(marker: VehicleModuleHudMarker, hull: Image): Double {
      val var3: java.lang.Iterable = marker.getFootprints()
      var var4: Double = 0.0

      for (Object var7 : var3) {
         val p: DoubleArray = INSTANCE.project(var7 as DoubleArray, hull)
         var a: Double = 0.0
         val var13: Int = p.length + -1
         var i: Int = 0
         val var15: Int = ProgressionUtilKt.getProgressionLastElement(0, var13, 2)
         if (0 <= var15) {
            while (true) {
               a += p[i] * p[(i + 2) % p.length + 1] - p[(i + 2) % p.length] * p[i + 1]
               if (i == var15) {
                  break
               }

               i += 2
            }
         }

         var4 += Math.abs(a) / 2
      }

      return var4
   }

   public fun project(flat: DoubleArray, hull: Image): DoubleArray {
      var var3: Int = 0
      val var4: Int = flat.length

      val var5: DoubleArray
      for (var5 = new double[flat.length]; var3 < var4; var3++) {
         var5[var3] = if (var3 % 2 == 0) hull.hudX(flat[var3]) else hull.hudY(flat[var3])
      }

      return var5
   }

   public fun centre(marker: VehicleModuleHudMarker, hull: Image): Pair<Double, Double> {
      var sx: Double = 0.0
      var sy: Double = 0.0
      var n: Int = 0

      for (double[] flat : marker.getFootprints()) {
         val p: DoubleArray = this.project(flat, hull)
         val var11: Int = p.length + -1
         var i: Int = 0
         val var13: Int = ProgressionUtilKt.getProgressionLastElement(0, var11, 2)
         if (0 <= var13) {
            while (true) {
               sx += p[i]
               sy += p[i + 1]
               n++
               if (i == var13) {
                  break
               }

               i += 2
            }
         }
      }

      return if (n == 0) TuplesKt.to(hull.hudX(marker.getModelX()), hull.hudY(marker.getModelZ())) else TuplesKt.to(sx / n.toDouble(), sy / n.toDouble())
   }

   public fun draw(g: GuiGraphics, marker: VehicleModuleHudMarker, hull: Image, fill: Int, outline: Int, destroyed: Boolean) {
      val pose: PoseStack = g.pose()
      pose.pushPose()
      pose.scale(0.5F, 0.5F, 1.0F)

      for (double[] flat : marker.getFootprints()) {
         if (flat.length >= 6) {
            var p: DoubleArray = flat
            var var12: Int = 0
            val var13: Int = flat.length

            var var10000: Boolean
            while (true) {
               if (var12 >= var13) {
                  var10000 = true
                  break
               }

               if (java.lang.Double.isInfinite(p[var12]) || java.lang.Double.isNaN(p[var12])) {
                  var10000 = false
                  break
               }

               var12++
            }

            if (var10000) {
               p = this.project(flat, hull)
               var var22: Int = 0

               for (int var24 = $this$all$iv.length; i < var24; i++) {
                  p[var22] *= 2.0
               }

               this.scanFill(g, p, outline and 16777215 or -536870912)
               val var23: DoubleArray = this.inset(p, 1.0)
               if (var23 != null) {
                  this.scanFill(g, var23, if (destroyed) -536344052 else fill and 16777215 or -1879048192)
               }
            }
         }
      }

      pose.popPose()
   }

   public fun label(marker: VehicleModuleHudMarker): String {
      var var10000: java.lang.String = marker.getId().toLowerCase(Locale.ROOT)
      switch (VehicleModuleFootprints.WhenMappings.$EnumSwitchMapping$0[marker.getKind().ordinal()]) {
         case 1:
            var10000 = "ENG"
            break
         case 2:
            var10000 = "AMMO"
            break
         case 3:
            var10000 = "GUN"
            break
         case 4:
            var10000 = if (StringsKt.startsWith$default(var10000, "left", false, 2, null))
               "L TRK"
               else
               (if (StringsKt.startsWith$default(var10000, "right", false, 2, null)) "R TRK" else "TRK")
            break
         case 5:
            var10000 = "WHL"
            break
         case 6:
            if (StringsKt.contains$default(var10000, "fuel", false, 2, null)) {
               var10000 = "FUEL"
            } else if (StringsKt.contains$default(var10000, "optic", false, 2, null) || StringsKt.contains$default(var10000, "sight", false, 2, null)) {
               var10000 = "OPT"
            } else if (StringsKt.contains$default(var10000, "radio", false, 2, null)) {
               var10000 = "RAD"
            } else if (StringsKt.contains$default(var10000, "crew", false, 2, null)
               || StringsKt.contains$default(var10000, "driver", false, 2, null)
               || StringsKt.contains$default(var10000, "gunner", false, 2, null)
               || StringsKt.contains$default(var10000, "commander", false, 2, null)) {
               var10000 = "CREW"
            } else if (StringsKt.contains$default(var10000, "trans", false, 2, null) || StringsKt.contains$default(var10000, "gearbox", false, 2, null)) {
               var10000 = "TRANS"
            } else if (StringsKt.contains$default(var10000, "turret", false, 2, null) || StringsKt.contains$default(var10000, "drive", false, 2, null)) {
               var10000 = "TUR"
            } else if (StringsKt.contains$default(var10000, "rotor", false, 2, null)) {
               var10000 = "ROTOR"
            } else {
               val `$this$filterTo$iv$iv`: java.lang.CharSequence = StringsKt.substringBefore$default(var10000, ':', null, 2, null)
               val `destination$iv$iv`: Appendable = StringBuilder()
               var `index$iv$iv`: Int = 0

               for (int var9 = $this$filterTo$iv$iv.length(); index$iv$iv < var9; index$iv$iv++) {
                  val `element$iv$iv`: Char = `$this$filterTo$iv$iv`.charAt(`index$iv$iv`)
                  if (Character.isLetter(`element$iv$iv`)) {
                     `destination$iv$iv`.append(`element$iv$iv`)
                  }
               }

               val var14: java.lang.String = (`destination$iv$iv` as StringBuilder).toString()
               var10000 = StringsKt.take(var14, 4).toUpperCase(Locale.ROOT)
            }
            break
         default:
            throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   private fun inset(p: DoubleArray, by: Double): DoubleArray? {
      var cx: Double = 0.0
      var cy: Double = 0.0
      val n: Int = p.length / 2

      for (int i = 0; i < n; i++) {
         cx += p[2 * extent]
         cy += p[2 * extent + 1]
      }

      cx = cx / n
      cy = cy / n
      var var19: Double = 0.0

      for (int i = 0; i < n; i++) {
         var19 = Math.max(var19, Math.max(Math.abs(p[2 * k] - cx), Math.abs(p[2 * k + 1] - cy)))
      }

      if (var19 <= by * 1.5) {
         return null
      } else {
         val var20: Double = (var19 - by) / var19
         var var13: Int = 0
         val var14: Int = p.length

         val var15: DoubleArray
         for (var15 = new double[p.length]; var13 < var14; var13++) {
            var15[var13] = if (var13 % 2 == 0) cx + (p[var13] - cx) * var20 else cy + (p[var13] - cy) * var20
         }

         return var15
      }
   }

   private fun scanFill(g: GuiGraphics, p: DoubleArray, color: Int) {
      val n: Int = p.length / 2
      var y0: Double = java.lang.Double.POSITIVE_INFINITY
      var y1: Double = java.lang.Double.NEGATIVE_INFINITY

      for (int i = 0; i < n; i++) {
         y0 = Math.min(y0, p[2 * xs + 1])
         y1 = Math.max(y1, p[2 * xs + 1])
      }

      if (!(y1 - y0 > 400.0)) {
         val var24: DoubleArray = new double[n]
         var y: Int = Math.floor(y0).toInt()
         val last: Int = Math.ceil(y1).toInt()
         if (last <= y) {
            var var25: Double = java.lang.Double.POSITIVE_INFINITY
            var var26: Double = java.lang.Double.NEGATIVE_INFINITY

            for (int i = 0; i < n; i++) {
               var25 = Math.min(var25, p[2 * var29])
               var26 = Math.max(var26, p[2 * var29])
            }

            g.fill(MathKt.roundToInt(var25), y, Math.max(MathKt.roundToInt(var26), MathKt.roundToInt(var25) + 1), y + 1, color)
         } else {
            while (y < last) {
               val yc: Double = y + 0.5
               var count: Int = 0

               for (int i = 0; i < n; i++) {
                  val a: Double = p[2 * k]
                  val ay: Double = p[2 * k + 1]
                  val bx: Double = p[(2 * k + 2) % p.length]
                  val by: Double = p[(2 * k + 3) % p.length]
                  if (ay <= yc && p[(2 * k + 3) % p.length] > yc || p[(2 * k + 3) % p.length] <= yc && ay > yc) {
                     var24[count++] = a + (yc - ay) / (by - ay) * (bx - a)
                  }
               }

               ArraysKt.sort(var24, 0, count)

               for (int k = 0; k + 1 < count; k += 2) {
                  val var28: Int = MathKt.roundToInt(var24[var27])
                  g.fill(var28, y, Math.max(MathKt.roundToInt(var24[var27 + 1]), var28 + 1), y + 1, color)
               }

               y++
            }
         }
      }
   }
}
