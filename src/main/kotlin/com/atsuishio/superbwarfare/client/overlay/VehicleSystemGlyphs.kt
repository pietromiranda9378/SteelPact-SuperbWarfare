package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleModuleHudKind
import com.atsuishio.superbwarfare.client.weapon.VehicleWeaponHudKind
import net.minecraft.client.gui.GuiGraphics

internal object VehicleSystemGlyphs {
   public final val hull: List<String> =
      INSTANCE.pixels("..######..", ".########.", "##########", "##########", "##########", "##########", "##########", ".########.", "..######..")
      public final val track: List<String> = INSTANCE.pixels("###", "#.#", "###", "#.#", "###", "#.#", "###", "#.#", "###", "#.#", "###", "#.#", "###")
   public final val engine: List<String> = INSTANCE.pixels(".#.#.#.", "#######", "#.#.#.#", "#######", "#.#.#.#", "#######")
   public final val barrel: List<String> = INSTANCE.pixels("..##..", "..##..", "..##..", "..##..", "..##..", ".####.", "######", "######", ".####.")
   private final val compactTrack: List<String> = INSTANCE.pixels("###", "#.#", "###", "#.#", "###", "#.#", "###")
   private final val wheel: List<String> = INSTANCE.pixels(".#.", "#.#", ".#.")
   private final val compactEngine: List<String> = INSTANCE.pixels("#.#", "###", "#.#")
   private final val compactWeapon: List<String> = INSTANCE.pixels(".#.", ".#.", "###")
   private final val ammunition: List<String> = INSTANCE.pixels("#.#", "###", "###")
   private final val module: List<String> = INSTANCE.pixels("###", "#.#", "###")
   private final val tankCannon: List<String> =
      INSTANCE.pixels(
         "................",
         "....##..........",
         "...#####........",
         "################",
         "################",
         "...#####........",
         "....##..........",
         "................"
      )
      private final val autocannon: List<String> =
      INSTANCE.pixels(
         "................",
         "....#####.......",
         ".###############",
         "################",
         "...######.......",
         ".....###........",
         ".....###........",
         "................"
      )
      private final val hmg: List<String> =
      INSTANCE.pixels(
         "................",
         ".....#..........",
         ".###############",
         "################",
         "..##.###........",
         ".....##.........",
         "....#..#........",
         "...#....#......."
      )
      private final val lmg: List<String> =
      INSTANCE.pixels(
         "................",
         "................",
         "....############",
         "###########.....",
         "###..##...#.....",
         ".....##..#.#....",
         "........#...#...",
         "................"
      )
      private final val atgm: List<String> =
      INSTANCE.pixels(
         "................",
         "..#############.",
         ".###############",
         "..#############.",
         "......###.......",
         "......###.......",
         ".....#...#......",
         "....#.....#....."
      )
      private final val grenadeLauncher: List<String> =
      INSTANCE.pixels(
         "................",
         "................",
         "....##########..",
         "...###########..",
         "...##.###.......",
         ".....###........",
         "....#...#.......",
         "...#.....#......"
      )
      private final val unknown: List<String> =
      INSTANCE.pixels(
         "................",
         "......####......",
         ".....#....#.....",
         ".........#......",
         ".......##.......",
         "................",
         ".......##.......",
         "................"
      )

   private fun pixels(vararg rows: String): List<String> {
      return ArraysKt.toList(rows)
   }

   public fun module(kind: VehicleModuleHudKind): List<String> {
      var var10000: java.util.List
      switch (VehicleSystemGlyphs.WhenMappings.$EnumSwitchMapping$0[kind.ordinal()]) {
         case 1:
            var10000 = compactEngine
            break
         case 2:
            var10000 = compactTrack
            break
         case 3:
            var10000 = wheel
            break
         case 4:
            var10000 = compactWeapon
            break
         case 5:
            var10000 = ammunition
            break
         case 6:
            var10000 = module
            break
         default:
            throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   public fun drawModule(g: GuiGraphics, rows: List<String>, x: Int, y: Int, fill: Int, outline: Int) {
      g.fill(x, y, x + (rows.get(0) as java.lang.String).length(), y + rows.size(), fill)
   }

   public fun drawTrack(g: GuiGraphics, x: Int, top: Int, bottom: Int, fill: Int, outline: Int) {
      if (bottom > top && bottom - top <= 128) {
         g.fill(x, top, x + 3, bottom, fill)
      }
   }

   public fun weapon(kind: VehicleWeaponHudKind): List<String> {
      var var10000: java.util.List
      switch (VehicleSystemGlyphs.WhenMappings.$EnumSwitchMapping$1[kind.ordinal()]) {
         case 1:
            var10000 = tankCannon
            break
         case 2:
            var10000 = autocannon
            break
         case 3:
            var10000 = hmg
            break
         case 4:
            var10000 = lmg
            break
         case 5:
            var10000 = atgm
            break
         case 6:
            var10000 = grenadeLauncher
            break
         case 7:
            var10000 = unknown
            break
         default:
            throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   public fun draw(g: GuiGraphics, rows: List<String>, x: Int, y: Int, pixel: Int, fill: Int, outline: Int = fill) {
      if (fill != outline) {
         val var8: java.util.Iterator = rows.iterator()
         var var9: Int = 0

         while (var8.hasNext()) {
            val r: Int = var9++
            val row: java.lang.String = var8.next() as java.lang.String
            var var12: Int = 0

            for (int var13 = row.length(); var12 < var13; var12++) {
               if (row.charAt(var12) == '#') {
                  g.fill(x + var12 * pixel - 1, y + r * pixel - 1, x + (var12 + 1) * pixel + 1, y + (r + 1) * pixel + 1, outline)
               }
            }
         }
      }

      val var16: java.util.Iterator = rows.iterator()
      var var17: Int = 0

      while (var16.hasNext()) {
         val var18: Int = var17++
         val var19: java.lang.String = var16.next() as java.lang.String
         var var20: Int = 0

         for (int var21 = row.length(); var20 < var21; var20++) {
            if (var19.charAt(var20) == '#') {
               g.fill(x + var20 * pixel, y + var18 * pixel, x + (var20 + 1) * pixel, y + (var18 + 1) * pixel, fill)
            }
         }
      }
   }
}
