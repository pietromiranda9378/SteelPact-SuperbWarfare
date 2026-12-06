package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleModuleHudKind;
import com.atsuishio.superbwarfare.client.weapon.VehicleWeaponHudKind;
import java.util.Iterator;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.ArraysKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;

public final class VehicleSystemGlyphs {
   @NotNull
   public static final VehicleSystemGlyphs INSTANCE = new VehicleSystemGlyphs();
   @NotNull
   private static final List<String> hull;
   @NotNull
   private static final List<String> track;
   @NotNull
   private static final List<String> engine;
   @NotNull
   private static final List<String> barrel;
   @NotNull
   private static final List<String> compactTrack;
   @NotNull
   private static final List<String> wheel;
   @NotNull
   private static final List<String> compactEngine;
   @NotNull
   private static final List<String> compactWeapon;
   @NotNull
   private static final List<String> ammunition;
   @NotNull
   private static final List<String> module;
   @NotNull
   private static final List<String> tankCannon;
   @NotNull
   private static final List<String> autocannon;
   @NotNull
   private static final List<String> hmg;
   @NotNull
   private static final List<String> lmg;
   @NotNull
   private static final List<String> atgm;
   @NotNull
   private static final List<String> grenadeLauncher;
   @NotNull
   private static final List<String> unknown;

   private VehicleSystemGlyphs() {
   }

   private final List<String> pixels(String... rows) {
      return ArraysKt.toList(rows);
   }

   @NotNull
   public final List<String> getHull() {
      return hull;
   }

   @NotNull
   public final List<String> getTrack() {
      return track;
   }

   @NotNull
   public final List<String> getEngine() {
      return engine;
   }

   @NotNull
   public final List<String> getBarrel() {
      return barrel;
   }

   @NotNull
   public final List<String> module(@NotNull VehicleModuleHudKind kind) {
      Intrinsics.checkNotNullParameter(kind, "kind");

      return switch (kind) {
         case ENGINE -> compactEngine;
         case TRACK -> compactTrack;
         case WHEEL -> wheel;
         case WEAPON -> compactWeapon;
         case AMMO -> ammunition;
         case MODULE -> module;
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public final void drawModule(@NotNull GuiGraphics g, @NotNull List<String> rows, int x, int y, int fill, int outline) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(rows, "rows");
      g.fill(x, y, x + ((String)rows.get(0)).length(), y + rows.size(), fill);
   }

   public final void drawTrack(@NotNull GuiGraphics g, int x, int top, int bottom, int fill, int outline) {
      Intrinsics.checkNotNullParameter(g, "g");
      if (bottom > top && bottom - top <= 128) {
         g.fill(x, top, x + 3, bottom, fill);
      }
   }

   @NotNull
   public final List<String> weapon(@NotNull VehicleWeaponHudKind kind) {
      Intrinsics.checkNotNullParameter(kind, "kind");

      return switch (kind) {
         case TANK_CANNON -> tankCannon;
         case AUTOCANNON -> autocannon;
         case HMG -> hmg;
         case LMG -> lmg;
         case ATGM -> atgm;
         case GRENADE_LAUNCHER -> grenadeLauncher;
         case UNKNOWN -> unknown;
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public final void draw(@NotNull GuiGraphics g, @NotNull List<String> rows, int x, int y, int pixel, int fill, int outline) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(rows, "rows");
      if (fill != outline) {
         Iterator var8 = rows.iterator();
         int var9 = 0;

         while (var8.hasNext()) {
            int r = var9++;
            String row = (String)var8.next();
            int var12 = 0;

            for (int var13 = row.length(); var12 < var13; var12++) {
               char p = row.charAt(var12);
               if (p == '#') {
                  g.fill(x + var12 * pixel - 1, y + r * pixel - 1, x + (var12 + 1) * pixel + 1, y + (r + 1) * pixel + 1, outline);
               }
            }
         }
      }

      Iterator var16 = rows.iterator();
      int var17 = 0;

      while (var16.hasNext()) {
         int r = var17++;
         String row = (String)var16.next();
         int var20 = 0;

         for (int var21 = row.length(); var20 < var21; var20++) {
            char p = row.charAt(var20);
            if (p == '#') {
               g.fill(x + var20 * pixel, y + r * pixel, x + (var20 + 1) * pixel, y + (r + 1) * pixel, fill);
            }
         }
      }
   }

   // $VF: synthetic method
   public static void draw$default(
      VehicleSystemGlyphs var0, GuiGraphics var1, List var2, int var3, int var4, int var5, int var6, int var7, int var8, Object var9
   ) {
      if ((var8 & 64) != 0) {
         var7 = var6;
      }

      var0.draw(var1, var2, var3, var4, var5, var6, var7);
   }

   static {
      VehicleSystemGlyphs var10000 = INSTANCE;
      String[] var0 = new String[]{
         "..######..", ".########.", "##########", "##########", "##########", "##########", "##########", ".########.", "..######.."
      };
      hull = var10000.pixels(var0);
      var10000 = INSTANCE;
      var0 = new String[]{"###", "#.#", "###", "#.#", "###", "#.#", "###", "#.#", "###", "#.#", "###", "#.#", "###"};
      track = var10000.pixels(var0);
      var10000 = INSTANCE;
      var0 = new String[]{".#.#.#.", "#######", "#.#.#.#", "#######", "#.#.#.#", "#######"};
      engine = var10000.pixels(var0);
      var10000 = INSTANCE;
      var0 = new String[]{"..##..", "..##..", "..##..", "..##..", "..##..", ".####.", "######", "######", ".####."};
      barrel = var10000.pixels(var0);
      var10000 = INSTANCE;
      var0 = new String[]{"###", "#.#", "###", "#.#", "###", "#.#", "###"};
      compactTrack = var10000.pixels(var0);
      var10000 = INSTANCE;
      var0 = new String[]{".#.", "#.#", ".#."};
      wheel = var10000.pixels(var0);
      var10000 = INSTANCE;
      var0 = new String[]{"#.#", "###", "#.#"};
      compactEngine = var10000.pixels(var0);
      var10000 = INSTANCE;
      var0 = new String[]{".#.", ".#.", "###"};
      compactWeapon = var10000.pixels(var0);
      var10000 = INSTANCE;
      var0 = new String[]{"#.#", "###", "###"};
      ammunition = var10000.pixels(var0);
      var10000 = INSTANCE;
      var0 = new String[]{"###", "#.#", "###"};
      module = var10000.pixels(var0);
      var10000 = INSTANCE;
      var0 = new String[]{
         "................",
         "....##..........",
         "...#####........",
         "################",
         "################",
         "...#####........",
         "....##..........",
         "................"
      };
      tankCannon = var10000.pixels(var0);
      var10000 = INSTANCE;
      var0 = new String[]{
         "................",
         "....#####.......",
         ".###############",
         "################",
         "...######.......",
         ".....###........",
         ".....###........",
         "................"
      };
      autocannon = var10000.pixels(var0);
      var10000 = INSTANCE;
      var0 = new String[]{
         "................",
         ".....#..........",
         ".###############",
         "################",
         "..##.###........",
         ".....##.........",
         "....#..#........",
         "...#....#......."
      };
      hmg = var10000.pixels(var0);
      var10000 = INSTANCE;
      var0 = new String[]{
         "................",
         "................",
         "....############",
         "###########.....",
         "###..##...#.....",
         ".....##..#.#....",
         "........#...#...",
         "................"
      };
      lmg = var10000.pixels(var0);
      var10000 = INSTANCE;
      var0 = new String[]{
         "................",
         "..#############.",
         ".###############",
         "..#############.",
         "......###.......",
         "......###.......",
         ".....#...#......",
         "....#.....#....."
      };
      atgm = var10000.pixels(var0);
      var10000 = INSTANCE;
      var0 = new String[]{
         "................",
         "................",
         "....##########..",
         "...###########..",
         "...##.###.......",
         ".....###........",
         "....#...#.......",
         "...#.....#......"
      };
      grenadeLauncher = var10000.pixels(var0);
      var10000 = INSTANCE;
      var0 = new String[]{
         "................",
         "......####......",
         ".....#....#.....",
         ".........#......",
         ".......##.......",
         "................",
         ".......##.......",
         "................"
      };
      unknown = var10000.pixels(var0);
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$1;

      static {
         int[] var0 = new int[VehicleModuleHudKind.values().length];

         try {
            var0[VehicleModuleHudKind.ENGINE.ordinal()] = 1;
         } catch (NoSuchFieldError var14) {
         }

         try {
            var0[VehicleModuleHudKind.TRACK.ordinal()] = 2;
         } catch (NoSuchFieldError var13) {
         }

         try {
            var0[VehicleModuleHudKind.WHEEL.ordinal()] = 3;
         } catch (NoSuchFieldError var12) {
         }

         try {
            var0[VehicleModuleHudKind.WEAPON.ordinal()] = 4;
         } catch (NoSuchFieldError var11) {
         }

         try {
            var0[VehicleModuleHudKind.AMMO.ordinal()] = 5;
         } catch (NoSuchFieldError var10) {
         }

         try {
            var0[VehicleModuleHudKind.MODULE.ordinal()] = 6;
         } catch (NoSuchFieldError var9) {
         }

         $EnumSwitchMapping$0 = var0;
         var0 = new int[VehicleWeaponHudKind.values().length];

         try {
            var0[VehicleWeaponHudKind.TANK_CANNON.ordinal()] = 1;
         } catch (NoSuchFieldError var8) {
         }

         try {
            var0[VehicleWeaponHudKind.AUTOCANNON.ordinal()] = 2;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[VehicleWeaponHudKind.HMG.ordinal()] = 3;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[VehicleWeaponHudKind.LMG.ordinal()] = 4;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[VehicleWeaponHudKind.ATGM.ordinal()] = 5;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[VehicleWeaponHudKind.GRENADE_LAUNCHER.ordinal()] = 6;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleWeaponHudKind.UNKNOWN.ordinal()] = 7;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$1 = var0;
      }
   }
}
