package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingSweepProfile
import com.atsuishio.superbwarfare.client.input.VehicleWeaponSelectionGesture
import com.atsuishio.superbwarfare.client.overlay.weapon.VehicleShellTypeHud
import com.atsuishio.superbwarfare.client.weapon.VehicleWeaponHudSnapshot
import com.atsuishio.superbwarfare.client.weapon.VehicleWeaponHudSystem
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.FormatTool
import java.util.Arrays
import java.util.Locale
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.entity.player.Player

public object VehicleSystemsHud {
   private const val PRIMARY: Int = -7347201
   private const val SECONDARY: Int = -12443
   private const val WHITE: Int = -1380364

   private fun ammo(s: VehicleWeaponHudSystem): String {
      var var5: java.lang.String
      if (s.getLoadedAmmo() != null) {
         val var10000: Int = s.getLoadedAmmo()
         var var7: java.lang.String
         if (s.getInfiniteAmmo()) {
            var7 = " / ∞"
         } else {
            label32: {
               val var10001: Int = s.getReserveAmmo()
               if (var10001 != null) {
                  var7 = " / ${var10001.intValue()}"
                  if (var7 != null) {
                     break label32
                  }
               }

               var7 = ""
            }
         }

         var5 = "$var10000$var7"
      } else if (s.getInfiniteAmmo()) {
         var5 = "∞"
      } else {
         val var6: Int = s.getReserveAmmo()
         if (var6 != null) {
            var5 = var6.toString()
            if (var5 != null) {
               return var5
            }
         }

         var5 = "—"
      }

      return var5
   }

   public fun ground(g: GuiGraphics, v: VehicleEntity, p: Player, w: Int, h: Int, aircraft: Boolean = false) {
      val var10000: VehicleWeaponHudSnapshot = VehicleWeaponHudSnapshot.Companion.capture(v, p)
      if (var10000 != null) {
         val snapshot: VehicleWeaponHudSnapshot = var10000
         if (!var10000.getSystems().isEmpty()) {
            val font: Font = Minecraft.getInstance().font
            val layout: GroundHudLayout = GroundHudLayout(w, h, var10000.getSystems().size())
            if (!aircraft) {
               VehicleShellTypeHud.INSTANCE.render(g, p, v, w, h, layout.getAmberLineY())
            }

            val var10: java.util.Iterator = var10000.getSystems().iterator()
            var var11: Int = 0

            while (var10.hasNext()) {
               val i: Int = var11++
               val system: VehicleWeaponHudSystem = var10.next() as VehicleWeaponHudSystem
               val x: Int = layout.slotLeft(i)
               val y: Int = layout.slotTop(i)
               val color: Int = if (system.getPrimary()) -7347201 else (if (system.getSecondary()) -12443 else -1380364)
               g.fill(x, y, x + layout.getSlotWidth(), y + layout.getSlotHeight(), -1524947920)
               if (system.getPrimary() || system.getSecondary()) {
                  g.fill(x, y, x + 40, y + 1, color)
                  g.fill(x, y + layout.getSlotHeight() - 1, x + 40, y + layout.getSlotHeight(), color)
                  g.fill(x, y, x + 1, y + layout.getSlotHeight(), color)
                  g.fill(x + 39, y, x + 40, y + layout.getSlotHeight(), color)
               }

               val assignment: java.lang.String = if (system.getPrimary() && system.getSecondary())
                  "1 / 2"
                  else
                  (if (system.getPrimary()) "1" else (if (system.getSecondary()) "2" else ""))
               if (system.getMultiplier() > 1) {
                  val progress: java.lang.String = "x${system.getMultiplier()}"
                  g.drawString(font, progress, x + layout.getSlotWidth() - 1 - font.width(progress), y - 11, -1380364, true)
                  g.drawString(font, assignment, x + 1, y - 11, color, true)
               } else {
                  g.drawCenteredString(font, assignment, x + 20, y - 11, color)
               }

               val var27: java.lang.Float = snapshot.getSecondaryHoldProgress()
               label109:
               if (VehicleWeaponSelectionGesture.Companion.feedbackProgress(var27) != null && var27 != null) {
                  if (!system.getSecondary()) {
                     val label: java.lang.Iterable = snapshot.getSystems()
                     var var38: Boolean
                     if (label is java.util.Collection && (label as java.util.Collection).isEmpty()) {
                        var38 = true
                     } else {
                        val shown: java.util.Iterator = label.iterator()

                        while (true) {
                           if (!shown.hasNext()) {
                              var38 = true
                              break
                           }

                           if ((shown.next() as VehicleWeaponHudSystem).getSecondary()) {
                              var38 = false
                              break
                           }
                        }
                     }

                     if (!var38 || !system.getPrimary()) {
                        break label109
                     }
                  }

                  val var28: Int = RangesKt.coerceAtLeast((int)(Math.ceil.toFloat()((double)((1.0F - var27) * 400L.toFloat()))), 0)
                  val var30: java.lang.String = if (var28 == 0) "SELECTED" else "HOLD $var28ms"
                  g.drawString(
                     font,
                     var30,
                     RangesKt.coerceIn(x + 20 - font.width(var30) / 2, 124, RangesKt.coerceAtLeast(w - 12 - font.width(var30), 124)),
                     y - 23,
                     -12443,
                     true
                  )
               }

               var var39: java.lang.String = system.getCategoryLabel()
               if (var39 == null) {
                  switch (VehicleSystemsHud.WhenMappings.$EnumSwitchMapping$0[system.getKind().ordinal()]) {
                     case 1:
                     case 2:
                        var39 = "CNN"
                        break
                     case 3:
                        var39 = "HMG"
                        break
                     case 4:
                        var39 = "LMG"
                        break
                     case 5:
                        var39 = "MSL"
                        break
                     case 6:
                        var39 = "GRN"
                        break
                     default:
                        var39 = "WPN"
                  }
               }

               g.drawCenteredString(font, "${system.getDisplayNumber()} $var39", x + 20, y + 4, color)
               val var33: java.lang.String = font.plainSubstrByWidth(this.ammo(system), 34)
               g.drawString(font, var33, x + 37 - font.width(var33), y + 16, -1380364, true)
               if (system.getReloadRemainingTicks() > 0) {
                  val var37: Locale = Locale.ROOT
                  val var26: Array<Any> = new Object[]{system.getReloadRemainingTicks().toDouble() / 20.0}
                  val var40: java.lang.String = java.lang.String.format(var37, "%.1fs", Arrays.copyOf(var26, var26.length))
                  g.drawCenteredString(font, var40, x + 20, y + 27, -12443)
               }

               if (!StringsKt.isBlank(system.getGuidance())) {
                  g.drawCenteredString(font, system.getGuidance(), x + 20, y + layout.getSlotHeight() + 3, -1380364)
               }

               if (system.getPrimary() && system.getSupportsAmmoCycle()) {
                  g.drawCenteredString(
                     font, font.plainSubstrByWidth("[${snapshot.getAmmoCycleKeyLabel().getString()}]", 40), x + 20, y + layout.getSlotHeight() + 3, -7347201
                  )
               }
            }
         }
      }
   }

   public fun aircraft(g: GuiGraphics, v: VehicleEntity, p: Player, w: Int, throttle: Double?, speed: Double?) {
      var font: Font
      var width: Int
      var x: Int
      var top: Int
      var var65: java.lang.String
      var var10000: GuiGraphics
      var var10001: Font
      var var10002: Int
      var var10003: Int
      var var10004: java.lang.String
      label128: {
         font = Minecraft.getInstance().font
         width = Math.min(260, (int)(w.toDouble() * 0.45))
         x = w - width - 10
         top = Math.max(12, IncomingMissileOverlay.INSTANCE.panelBottom(v) + 6)
         var10000 = g
         var10001 = font
         var10002 = x
         var10003 = width
         var10004 = "THR"
         if (throttle != null) {
            val it: Double = throttle.doubleValue()
            val var33: Boolean = !java.lang.Double.isInfinite(it) && !java.lang.Double.isNaN(it)
            var10000 = g
            var10001 = font
            var10002 = x
            var10003 = width
            var10004 = "THR"
            val var10005: java.lang.Double = if (var33) throttle else null
            if ((if (var33) throttle else null) != null) {
               val var49: java.lang.String = "${(int)(var10005.doubleValue() * 100)} %"
               var10000 = g
               var10001 = font
               var10002 = x
               var10003 = width
               var10004 = "THR"
               var65 = var49
               if (var49 != null) {
                  break label128
               }
            }
         }

         var65 = "—"
      }

      label116: {
         aircraft$line$default(var10000, var10001, var10002, var10003, var10004, var65, "", top, 0, 256, null)
         var10000 = g
         var10001 = font
         var10002 = x
         var10003 = width
         var10004 = "SPD"
         if (speed != null) {
            val var34: Double = speed.doubleValue()
            val var50: Boolean = !java.lang.Double.isInfinite(var34) && !java.lang.Double.isNaN(var34)
            var10000 = g
            var10001 = font
            var10002 = x
            var10003 = width
            var10004 = "SPD"
            val var66: java.lang.Double = if (var50) speed else null
            if ((if (var50) speed else null) != null) {
               val var51: java.lang.String = FormatTool.format0D$default(var66.doubleValue(), null, 2, null)
               var10000 = g
               var10001 = font
               var10002 = x
               var10003 = width
               var10004 = "SPD"
               var65 = var51
               if (var51 != null) {
                  break label116
               }
            }
         }

         var65 = "—"
      }

      label98: {
         aircraft$line$default(var10000, var10001, var10002, var10003, var10004, var65, "km/h", top + 12, 0, 256, null)
         val var36: java.lang.Double = v.getResolvedChassisWorldY(Minecraft.getInstance().getFrameTime())
         val var38: Double = var36.doubleValue()
         val var52: Boolean = !java.lang.Double.isInfinite(var38) && !java.lang.Double.isNaN(var38)
         var10000 = g
         var10001 = font
         var10002 = x
         var10003 = width
         var10004 = "ALT"
         val var68: java.lang.Double = if (var52) var36 else null
         if ((if (var52) var36 else null) != null) {
            val var53: java.lang.String = FormatTool.format0D$default(var68.doubleValue(), null, 2, null)
            var10000 = g
            var10001 = font
            var10002 = x
            var10003 = width
            var10004 = "ALT"
            var65 = var53
            if (var53 != null) {
               break label98
            }
         }

         var65 = "—"
      }

      aircraft$line$default(var10000, var10001, var10002, var10003, var10004, var65, "m", top + 24, 0, 256, null)
      val var56: FixedWingSweepProfile = v.fixedWingSweepProfile()
      if (var56 != null) {
         val var43: java.lang.Double = v.wingSweep.toDouble()(Minecraft.getInstance().getFrameTime())
         val var45: Double = var43.doubleValue()
         val swept: java.lang.Double = if (!java.lang.Double.isInfinite(var45) && !java.lang.Double.isNaN(var45)) var43 else null
         val sweep: Double = if (swept != null) RangesKt.coerceIn(swept, 0.0, 1.0) else 0.0
         val var46: Boolean = v.isWingSweepSwept()
         aircraft$line(
            g,
            font,
            x,
            width,
            "WING",
            if ((!(sweep <= 0.01) || var46) && (!(sweep >= 0.99) || !var46)) "MOVING" else (if (var46) "SWEPT" else "EXTENDED"),
            "${Math.rint.toInt()(var56.angleDegrees(sweep))}°",
            top + 36,
            if ((!(sweep <= 0.01) || var46) && (!(sweep >= 0.99) || !var46)) -12443 else -1380364
         )
      }
   }

   @JvmStatic
   fun `aircraft$line`(
      `$g`: GuiGraphics, font: Font, x: Int, width: Int, label: java.lang.String, value: java.lang.String, detail: java.lang.String, y: Int, color: Int
   ) {
      `$g`.drawString(font, label, x, y, color, true)
      `$g`.drawString(font, value, x + 34, y, color, true)
      `$g`.drawString(font, font.plainSubstrByWidth(detail, RangesKt.coerceAtLeast(width - 92, 1)), x + 92, y, color, true)
   }
}
