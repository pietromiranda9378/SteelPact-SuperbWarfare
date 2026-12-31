package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingSweepProfile;
import com.atsuishio.superbwarfare.client.input.VehicleWeaponSelectionGesture;
import com.atsuishio.superbwarfare.client.overlay.weapon.VehicleShellTypeHud;
import com.atsuishio.superbwarfare.client.weapon.VehicleWeaponHudKind;
import com.atsuishio.superbwarfare.client.weapon.VehicleWeaponHudSnapshot;
import com.atsuishio.superbwarfare.client.weapon.VehicleWeaponHudSystem;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.FormatTool;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.Locale;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleSystemsHud {
   @NotNull
   public static final VehicleSystemsHud INSTANCE = new VehicleSystemsHud();
   private static final int PRIMARY = -7347201;
   private static final int SECONDARY = -12443;
   private static final int WHITE = -1380364;

   private VehicleSystemsHud() {
   }

   private final String ammo(VehicleWeaponHudSystem s) {
      String var5;
      if (s.getLoadedAmmo() != null) {
         Integer var10000 = s.getLoadedAmmo();
         Object var7;
         if (s.getInfiniteAmmo()) {
            var7 = " / ∞";
         } else {
            label32: {
               var7 = s.getReserveAmmo();
               if (var7 != null) {
                  int it = ((Number)var7).intValue();
                  Integer var4 = var10000;
                  int $i$a$_let_VehicleSystemsHud$ammo$1 = 0;
                  var7 = " / " + it;
                  var10000 = var4;
                  if (var7 != null) {
                     break label32;
                  }
               }

               var7 = "";
            }
         }

         var5 = String.valueOf(var10000) + var7;
      } else if (s.getInfiniteAmmo()) {
         var5 = "∞";
      } else {
         Integer var6 = s.getReserveAmmo();
         if (var6 != null) {
            var5 = var6.toString();
            if (var5 != null) {
               return var5;
            }
         }

         var5 = "—";
      }

      return var5;
   }

   public final void ground(@NotNull GuiGraphics g, @NotNull VehicleEntity v, @NotNull Player p, int w, int h, boolean aircraft) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(v, "v");
      Intrinsics.checkNotNullParameter(p, "p");
      VehicleWeaponHudSnapshot var10000 = VehicleWeaponHudSnapshot.Companion.capture(v, p);
      if (var10000 != null) {
         VehicleWeaponHudSnapshot snapshot = var10000;
         if (!snapshot.getSystems().isEmpty()) {
            Font font = Minecraft.getInstance().font;
            GroundHudLayout layout = new GroundHudLayout(w, h, snapshot.getSystems().size());
            if (!aircraft) {
               VehicleShellTypeHud.INSTANCE.render(g, p, v, w, h, layout.getAmberLineY());
            }

            Iterator var10 = snapshot.getSystems().iterator();
            int var11 = 0;

            while (var10.hasNext()) {
               int i = var11++;
               VehicleWeaponHudSystem system = (VehicleWeaponHudSystem)var10.next();
               int x = layout.slotLeft(i);
               int y = layout.slotTop(i);
               int color = system.getPrimary() ? -7347201 : -1380364;
               g.fill(x, y, x + layout.getSlotWidth(), y + layout.getSlotHeight(), -1524947920);
               if (system.getPrimary()) {
                  g.fill(x, y, x + 40, y + 1, color);
                  g.fill(x, y + layout.getSlotHeight() - 1, x + 40, y + layout.getSlotHeight(), color);
                  g.fill(x, y, x + 1, y + layout.getSlotHeight(), color);
                  g.fill(x + 39, y, x + 40, y + layout.getSlotHeight(), color);
               }

               String assignment = String.valueOf(system.getDisplayNumber());
               if (system.getMultiplier() > 1) {
                  String count = "x" + system.getMultiplier();
                  g.drawString(font, count, x + layout.getSlotWidth() - 1 - font.width(count), y - 11, -1380364, true);
                  g.drawString(font, assignment, x + 1, y - 11, color, true);
               } else {
                  g.drawCenteredString(font, assignment, x + 20, y - 11, color);
               }

               Float progress = snapshot.getSecondaryHoldProgress();
               label109:
               if (VehicleWeaponSelectionGesture.Companion.feedbackProgress(progress) != null && progress != null) {
                  if (!system.getSecondary()) {
                     var $this$none$iv = snapshot.getSystems();
                     int $i$f$none = 0;
                     boolean var38;
                     if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                        var38 = true;
                     } else {
                        Iterator shown = $this$none$iv.iterator();

                        while (true) {
                           if (!shown.hasNext()) {
                              var38 = true;
                              break;
                           }

                           Object element$iv = shown.next();
                           VehicleWeaponHudSystem it = (VehicleWeaponHudSystem)element$iv;
                           int $i$a$_none_VehicleSystemsHud$ground$1 = 0;
                           if (it.getSecondary()) {
                              var38 = false;
                              break;
                           }
                        }
                     }

                     if (!var38 || !system.getPrimary()) {
                        break label109;
                     }
                  }

                  int remaining = RangesKt.coerceAtLeast((int)((float)Math.ceil((1.0F - progress) * (float)400L)), 0);
                  String text = remaining == 0 ? "SELECTED" : "HOLD " + remaining + "ms";
                  int textX = RangesKt.coerceIn(x + 20 - font.width(text) / 2, 124, RangesKt.coerceAtLeast(w - 12 - font.width(text), 124));
                  g.drawString(font, text, textX, y - 23, -12443, true);
               }

               String var39 = system.getCategoryLabel();
               if (var39 == null) {
                  switch (system.getKind()) {
                     case TANK_CANNON:
                     case AUTOCANNON:
                        var39 = "CNN";
                        break;
                     case HMG:
                        var39 = "HMG";
                        break;
                     case LMG:
                        var39 = "LMG";
                        break;
                     case ATGM:
                        var39 = "MSL";
                        break;
                     case GRENADE_LAUNCHER:
                        var39 = "GRN";
                        break;
                     default:
                        var39 = "WPN";
                  }
               }

               String label = var39;
               g.drawCenteredString(font, system.getDisplayNumber() + " " + label, x + 20, y + 4, color);
               String countText = this.ammo(system);
               String shown = font.plainSubstrByWidth(countText, 34);
               g.drawString(font, shown, x + 37 - font.width(shown), y + 16, -1380364, true);
               if (system.getReloadRemainingTicks() > 0) {
                  Locale var37 = Locale.ROOT;
                  String var25 = "%.1fs";
                  Object[] var26 = new Object[]{system.getReloadRemainingTicks() / 20.0};
                  String var40 = String.format(var37, var25, Arrays.copyOf(var26, var26.length));
                  Intrinsics.checkNotNullExpressionValue(var40, "format(...)");
                  String reload = var40;
                  g.drawCenteredString(font, reload, x + 20, y + 27, -12443);
               }

               if (!StringsKt.isBlank(system.getGuidance())) {
                  g.drawCenteredString(font, system.getGuidance(), x + 20, y + layout.getSlotHeight() + 3, -1380364);
               }

               if (system.getPrimary() && system.getSupportsAmmoCycle()) {
                  String key = "[" + snapshot.getAmmoCycleKeyLabel().getString() + "]";
                  String shownKey = font.plainSubstrByWidth(key, 40);
                  g.drawCenteredString(font, shownKey, x + 20, y + layout.getSlotHeight() + 3, -7347201);
               }
            }
         }
      }
   }

   // $VF: synthetic method
   public static void ground$default(
      VehicleSystemsHud var0, GuiGraphics var1, VehicleEntity var2, Player var3, int var4, int var5, boolean var6, int var7, Object var8
   ) {
      if ((var7 & 32) != 0) {
         var6 = false;
      }

      var0.ground(var1, var2, var3, var4, var5, var6);
   }

   public final void aircraft(@NotNull GuiGraphics g, @NotNull VehicleEntity v, @NotNull Player p, int w, @Nullable Double throttle, @Nullable Double speed) {
      Font font;
      int width;
      int x;
      int top;
      String var65;
      GuiGraphics var10000;
      Font var10001;
      int var10002;
      int var10003;
      String var10004;
      label128: {
         Intrinsics.checkNotNullParameter(g, "g");
         Intrinsics.checkNotNullParameter(v, "v");
         Intrinsics.checkNotNullParameter(p, "p");
         font = Minecraft.getInstance().font;
         width = Math.min(260, (int)(w * 0.45));
         x = w - width - 10;
         top = Math.max(12, IncomingMissileOverlay.INSTANCE.panelBottom(v) + 6);
         var10000 = g;
         var10001 = font;
         var10002 = x;
         var10003 = width;
         var10004 = "THR";
         if (throttle != null) {
            double it = throttle.doubleValue();
            String var32 = "THR";
            int $i$a$_takeIf_VehicleSystemsHud$aircraft$1 = 0;
            boolean var33 = !Double.isInfinite(it) && !Double.isNaN(it);
            var10000 = g;
            var10001 = font;
            var10002 = x;
            var10003 = width;
            var10004 = var32;
            Double var10005 = var33 ? throttle : null;
            if ((var33 ? throttle : null) != null) {
               double itx = var10005.doubleValue();
               int $i$a$_let_VehicleSystemsHud$aircraft$2 = 0;
               String var49 = (int)(itx * 100) + " %";
               var10000 = g;
               var10001 = font;
               var10002 = x;
               var10003 = width;
               var10004 = var32;
               var65 = var49;
               if (var49 != null) {
                  break label128;
               }
            }
         }

         var65 = "—";
      }

      label116: {
         aircraft$line$default(var10000, var10001, var10002, var10003, var10004, var65, "", top, 0, 256, null);
         var10000 = g;
         var10001 = font;
         var10002 = x;
         var10003 = width;
         var10004 = "SPD";
         if (speed != null) {
            double var34 = speed.doubleValue();
            String var47 = "SPD";
            int $i$a$_takeIf_VehicleSystemsHud$aircraft$3 = 0;
            boolean var50 = !Double.isInfinite(var34) && !Double.isNaN(var34);
            var10000 = g;
            var10001 = font;
            var10002 = x;
            var10003 = width;
            var10004 = var47;
            Double var66 = var50 ? speed : null;
            if ((var50 ? speed : null) != null) {
               double var35 = var66.doubleValue();
               int $i$a$_let_VehicleSystemsHud$aircraft$4 = 0;
               String var51 = FormatTool.format0D(var35);
               var10000 = g;
               var10001 = font;
               var10002 = x;
               var10003 = width;
               var10004 = var47;
               var65 = var51;
               if (var51 != null) {
                  break label116;
               }
            }
         }

         var65 = "—";
      }

      label98: {
         aircraft$line$default(var10000, var10001, var10002, var10003, var10004, var65, "km/h", top + 12, 0, 256, null);
         double altitude = v.getResolvedChassisWorldY(Minecraft.getInstance().getFrameTime());
         Double var36 = altitude;
         double var38 = var36.doubleValue();
         String var48 = "ALT";
         int $i$a$_takeIf_VehicleSystemsHud$aircraft$5 = 0;
         boolean var52 = !Double.isInfinite(var38) && !Double.isNaN(var38);
         var10000 = g;
         var10001 = font;
         var10002 = x;
         var10003 = width;
         var10004 = var48;
         Double var68 = var52 ? var36 : null;
         if ((var52 ? var36 : null) != null) {
            double var41 = var68.doubleValue();
            int $i$a$_let_VehicleSystemsHud$aircraft$6 = 0;
            String var53 = FormatTool.format0D(var41);
            var10000 = g;
            var10001 = font;
            var10002 = x;
            var10003 = width;
            var10004 = var48;
            var65 = var53;
            if (var53 != null) {
               break label98;
            }
         }

         var65 = "—";
      }

      aircraft$line$default(var10000, var10001, var10002, var10003, var10004, var65, "m", top + 24, 0, 256, null);
      FixedWingSweepProfile var56 = v.fixedWingSweepProfile();
      if (var56 != null) {
         FixedWingSweepProfile profile = var56;
         int $i$a$_let_VehicleSystemsHud$aircraft$7 = 0;
         Double var43 = (double)v.wingSweep(Minecraft.getInstance().getFrameTime());
         double it = var43.doubleValue();
         int $i$a$_takeIf_VehicleSystemsHud$aircraft$7$sweep$1 = 0;
         Double swept = !Double.isInfinite(it) && !Double.isNaN(it) ? var43 : null;
         double sweep = swept != null ? RangesKt.coerceIn((double)(swept), (double)(0.0), (double)(1.0)) : 0.0;
         boolean sweptx = v.isWingSweepSwept();
         boolean moving = (!(sweep <= 0.01) || sweptx) && (!(sweep >= 0.99) || !sweptx);
         String status = moving ? "MOVING" : (sweptx ? "SWEPT" : "EXTENDED");
         String deg = (int)Math.rint(profile.angleDegrees(sweep)) + "°";
         aircraft$line(g, font, x, width, "WING", status, deg, top + 36, moving ? -12443 : -1380364);
      }

      // Compact per-type counter for mixed aircraft/heli belts (Option 2)
      int seatIdx = v.getSeatIndex((net.minecraft.world.entity.Entity)p);
      if (seatIdx >= 0) {
         com.atsuishio.superbwarfare.data.gun.GunData pData = v.getGunData(seatIdx, v.getPrimaryWeaponIndex(seatIdx));
         if (pData != null) {
            java.util.List<com.atsuishio.superbwarfare.data.gun.MixedBeltAmmoPool.HudEntry> mixEntries =
               com.atsuishio.superbwarfare.data.gun.MixedBeltAmmoPool.getHudEntries(pData);
            if (!mixEntries.isEmpty()) {
               int mixY = top + (var56 != null ? 50 : 38);
               int cx = x;
               g.fill(x - 3, mixY - 1, x + Math.min(width, 190), mixY + font.lineHeight, 0xA012161E);
               for (int mi = 0; mi < mixEntries.size(); mi++) {
                  var me = mixEntries.get(mi);
                  if (mi > 0) {
                     g.drawString(font, "|", cx, mixY, 0xFF64748B, false);
                     cx += font.width("|") + 3;
                  }
                  String txt = me.shortLabel + " " + me.loaded;
                  int col = me.loaded > 0 ? 0xFFF1F5F9 : 0xFFEF4444;
                  g.drawString(font, txt, cx, mixY, col, true);
                  cx += font.width(txt) + 4;
               }
            }
         }
      }
   }

   private static final void aircraft$line(GuiGraphics $g, Font font, int x, int width, String label, String value, String detail, int y, int color) {
      $g.drawString(font, label, x, y, color, true);
      $g.drawString(font, value, x + 34, y, color, true);
      $g.drawString(font, font.plainSubstrByWidth(detail, RangesKt.coerceAtLeast(width - 92, 1)), x + 92, y, color, true);
   }

   // $VF: synthetic method
   static void aircraft$line$default(
      GuiGraphics var0, Font var1, int var2, int var3, String var4, String var5, String var6, int var7, int var8, int var9, Object var10
   ) {
      if ((var9 & 256) != 0) {
         var8 = -1380364;
      }

      aircraft$line(var0, var1, var2, var3, var4, var5, var6, var7, var8);
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[VehicleWeaponHudKind.values().length];

         try {
            var0[VehicleWeaponHudKind.TANK_CANNON.ordinal()] = 1;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[VehicleWeaponHudKind.AUTOCANNON.ordinal()] = 2;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[VehicleWeaponHudKind.HMG.ordinal()] = 3;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[VehicleWeaponHudKind.LMG.ordinal()] = 4;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[VehicleWeaponHudKind.ATGM.ordinal()] = 5;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleWeaponHudKind.GRENADE_LAUNCHER.ordinal()] = 6;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
