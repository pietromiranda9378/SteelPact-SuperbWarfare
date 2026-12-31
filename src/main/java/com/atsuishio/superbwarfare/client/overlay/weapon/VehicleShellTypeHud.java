package com.atsuishio.superbwarfare.client.overlay.weapon;

import com.atsuishio.superbwarfare.api.projectile.ProjectileCombatDescriptor;
import com.atsuishio.superbwarfare.api.projectile.ProjectileHullDamageClass;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.client.overlay.GroundHudLayout;
import com.atsuishio.superbwarfare.client.weapon.VehicleSelectedRoundMetadata;
import com.atsuishio.superbwarfare.client.weapon.VehicleSelectedRoundSnapshot;
import com.atsuishio.superbwarfare.client.weapon.VehicleWeaponHudSnapshot;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.NominalBallisticsDescriptor;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleShellTypeHud {
   @NotNull
   public static final VehicleShellTypeHud INSTANCE = new VehicleShellTypeHud();

   private VehicleShellTypeHud() {
   }

   public final void render(@NotNull GuiGraphics graphics, @NotNull Player player, @NotNull VehicleEntity vehicle, int width, int height, int amberLineY) {
      Intrinsics.checkNotNullParameter(graphics, "graphics");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      int seat = vehicle.getSeatIndex((Entity)player);
      if (seat >= 0 && vehicle.banHand((LivingEntity)player)) {
         int weapon = vehicle.getPrimaryWeaponIndex(seat);
         GunData var10000 = vehicle.getGunData(seat, weapon);
         if (var10000 != null) {
            GunData data = var10000;
            VehicleSelectedRoundSnapshot var42 = VehicleSelectedRoundSnapshot.Companion.capture(data);
            if (var42 != null) {
               VehicleSelectedRoundSnapshot selected = var42;
               String var43 = this.typeKey$superbwarfare(selected.getType());
               String var44;
               if (var43 != null) {
                  String it = var43;
                  int $i$a$_let_VehicleShellTypeHud$render$type$1 = 0;
                  var44 = Component.translatable(it).getString();
               } else {
                  var44 = null;
               }

               String type = var44;
               VehicleSelectedRoundMetadata var45 = VehicleSelectedRoundMetadata.INSTANCE;
               Component var10001 = selected.getDesignation();
               String designation = var45.separateDesignation(var10001 != null ? var10001.getString() : null, type);
               String[] var30 = new String[]{type, designation};
               String var31 = CollectionsKt.joinToString(CollectionsKt.listOfNotNull(var30), " | ", "", "", -1, "...", null);
               int $i$a$_takeIf_VehicleShellTypeHud$render$text$1 = 0;
               String var46 = !StringsKt.isBlank(var31) ? var31 : null;
               if (var46 != null) {
                  int var49 = 0;
                  String text;
                  Font font;
                  label82: {
                     text = var46;
                     font = Minecraft.getInstance().font;
                     VehicleWeaponHudSnapshot var47 = VehicleWeaponHudSnapshot.Companion.capture(vehicle, player);
                     if (var47 != null) {
                        List var48 = var47.getSystems();
                        if (var48 != null) {
                           var49 = var48.size();
                           break label82;
                        }
                     }

                     var49 = 0;
                  }

                  int count = var49;
                  GroundHudLayout layout = new GroundHudLayout(width, height, count);
                  Integer var50 = this.labelTop$superbwarfare(amberLineY, 0, layout.getFirstRowTop() - 23, height, font.lineHeight);
                  if (var50 != null) {
                     $i$a$_takeIf_VehicleShellTypeHud$render$text$1 = var50;
                     int available = layout.getShellWidth();
                     String first = font.plainSubstrByWidth(text, available);
                     String var51 = text.substring(first.length());
                     Intrinsics.checkNotNullExpressionValue(var51, "substring(...)");
                     String rest = StringsKt.trim(var51).toString();
                     List var52;
                     if (StringsKt.isBlank(rest)) {
                        var52 = CollectionsKt.listOf(first);
                     } else {
                        String[] textWidth = new String[]{
                           first, font.width(rest) <= available ? rest : font.plainSubstrByWidth(rest, available - font.width("…")) + "…"
                        };
                        var52 = CollectionsKt.listOf(textWidth);
                     }

                     List lines = var52;
                     Iterator left = lines.iterator();
                     if (!left.hasNext()) {
                        throw new NoSuchElementException();
                     } else {
                        String it = (String)left.next();
                        int $i$a$_maxOf_VehicleShellTypeHud$render$textWidth$1 = 0;
                        int var36 = font.width(it);

                        while (left.hasNext()) {
                           String itx = (String)left.next();
                           int $i$a$_maxOf_VehicleShellTypeHud$render$textWidth$1x = 0;
                           $i$a$_maxOf_VehicleShellTypeHud$render$textWidth$1 = font.width(itx);
                           if (var36 < $i$a$_maxOf_VehicleShellTypeHud$render$textWidth$1) {
                              var36 = $i$a$_maxOf_VehicleShellTypeHud$render$textWidth$1;
                           }
                        }

                        int textWidth = var36;
                        int right = layout.getPanelRight();
                        int leftx = right - var36;
                        graphics.fill(leftx, amberLineY, right, amberLineY + 1, -21184);
                        graphics.fill(
                           leftx - 2,
                           $i$a$_takeIf_VehicleShellTypeHud$render$text$1 - 2,
                           right + 2,
                           $i$a$_takeIf_VehicleShellTypeHud$render$text$1 + lines.size() * font.lineHeight + 1,
                           -1876940234
                        );
                        Iterator var37 = lines.iterator();
                        $i$a$_maxOf_VehicleShellTypeHud$render$textWidth$1 = 0;

                        while (var37.hasNext()) {
                           int row = $i$a$_maxOf_VehicleShellTypeHud$render$textWidth$1++;
                           String line = (String)var37.next();
                           graphics.drawString(
                              font,
                              line,
                              leftx + (textWidth - font.width(line)) / 2,
                              $i$a$_takeIf_VehicleShellTypeHud$render$text$1 + row * font.lineHeight,
                              -920329,
                              true
                           );
                        }

                        // Compact per-type counter for mixed belts (Option 2)
                        List<com.atsuishio.superbwarfare.data.gun.MixedBeltAmmoPool.HudEntry> mixEntries =
                           com.atsuishio.superbwarfare.data.gun.MixedBeltAmmoPool.getHudEntries(data);
                        if (!mixEntries.isEmpty()) {
                           int pillY = $i$a$_takeIf_VehicleShellTypeHud$render$text$1 + lines.size() * font.lineHeight + 3;
                           int totalW = 0;
                           for (int mi = 0; mi < mixEntries.size(); mi++) {
                              var me = mixEntries.get(mi);
                              String txt = me.shortLabel + " " + me.loaded;
                              totalW += font.width(txt) + (mi > 0 ? 7 : 0);
                           }
                           int cx = right - totalW;
                           graphics.fill(cx - 3, pillY - 1, right + 2, pillY + font.lineHeight, 0xA012161E);
                           for (int mi = 0; mi < mixEntries.size(); mi++) {
                              var me = mixEntries.get(mi);
                              if (mi > 0) {
                                 graphics.drawString(font, "|", cx, pillY, 0xFF64748B, false);
                                 cx += font.width("|") + 3;
                              }
                              String txt = me.shortLabel + " " + me.loaded;
                              int col = me.loaded > 0 ? 0xFFF1F5F9 : 0xFFEF4444;
                              graphics.drawString(font, txt, cx, pillY, col, true);
                              cx += font.width(txt) + 4;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Nullable
   public final String selectedTypeKey$superbwarfare(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      List consumers = data.get(GunProp.AMMO_CONSUMER);
      int profileName = consumers.size();
      int profileId = data.selectedAmmoType.get();
      if (0 <= profileId ? profileId >= profileName : true) {
         return null;
      } else {
         NominalBallisticsDescriptor var10000 = data.get(GunProp.NOMINAL_BALLISTICS);
         if (var10000 != null) {
            String var8 = var10000.getProjectileProfile();
            if (var8 != null) {
               String profileNamex = var8;
               ResourceLocation var9 = ResourceLocation.tryParse(profileNamex);
               if (var9 == null) {
                  return null;
               }

               ResourceLocation profileIdx = var9;
               ResolvedProjectileProfile var10 = ProjectileProfiles.resolve(profileIdx);
               if (var10 == null) {
                  return null;
               }

               ResolvedProjectileProfile profile = var10;
               ProjectileCombatDescriptor var10001 = profile.getCombat();
               return this.typeKey$superbwarfare(var10001 != null ? var10001.getHullDamageClass() : null);
            }
         }

         return null;
      }
   }

   @Nullable
   public final String typeKey$superbwarfare(@Nullable ProjectileHullDamageClass type) {
      return switch (type == null ? -1 : VehicleShellTypeHud.WhenMappings.$EnumSwitchMapping$0[((Enum<?>)type).ordinal()]) {
         case -1, 9 -> null;
         default -> throw new NoWhenBranchMatchedException();
         case 1 -> "hud.superbwarfare.shell_type.atgm";
         case 2 -> "hud.superbwarfare.shell_type.heat";
         case 3 -> "hud.superbwarfare.shell_type.heat_fs";
         case 4 -> "hud.superbwarfare.shell_type.he";
         case 5 -> "hud.superbwarfare.shell_type.aphe";
         case 6 -> "hud.superbwarfare.shell_type.apcr";
         case 7 -> "hud.superbwarfare.shell_type.apds";
         case 8 -> "hud.superbwarfare.shell_type.apfsds";
      };
   }

   @Nullable
   public final Integer labelTop$superbwarfare(int lineY, int zoneTop, int zoneBottom, int screenHeight, int fontHeight) {
      int top = lineY + 4;
      Integer var7 = top;
      int it = var7.intValue();
      int $i$a$_takeIf_VehicleShellTypeHud$labelTop$1 = 0;
      return fontHeight > 0 && it >= zoneTop && it + fontHeight <= Math.min(zoneBottom, screenHeight - 24) ? var7 : null;
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[ProjectileHullDamageClass.values().length];

         try {
            var0[ProjectileHullDamageClass.ATGM.ordinal()] = 1;
         } catch (NoSuchFieldError var10) {
         }

         try {
            var0[ProjectileHullDamageClass.HEAT.ordinal()] = 2;
         } catch (NoSuchFieldError var9) {
         }

         try {
            var0[ProjectileHullDamageClass.HEAT_FS.ordinal()] = 3;
         } catch (NoSuchFieldError var8) {
         }

         try {
            var0[ProjectileHullDamageClass.HE.ordinal()] = 4;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[ProjectileHullDamageClass.APHE.ordinal()] = 5;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[ProjectileHullDamageClass.APCR.ordinal()] = 6;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[ProjectileHullDamageClass.APDS.ordinal()] = 7;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[ProjectileHullDamageClass.APFSDS.ordinal()] = 8;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[ProjectileHullDamageClass.DEFAULT.ordinal()] = 9;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
