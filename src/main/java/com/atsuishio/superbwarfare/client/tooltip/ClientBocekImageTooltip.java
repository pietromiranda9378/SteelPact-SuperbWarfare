package com.atsuishio.superbwarfare.client.tooltip;

import com.atsuishio.superbwarfare.client.tooltip.component.GunImageComponent;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.perk.AmmoPerk;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.tools.FormatTool;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.NotNull;

public final class ClientBocekImageTooltip extends ClientGunImageTooltip {
   public ClientBocekImageTooltip(@NotNull GunImageComponent tooltip) {
      super(tooltip);
      Intrinsics.checkNotNullParameter(tooltip, "tooltip");
   }

   @NotNull
   @Override
   protected Component getDamageComponent() {
      boolean slug = false;
      GunData data = GunData.Companion.from$default(GunData.Companion, this.getStack(), null, 2, null);
      Perk perk = data.perk.get(Perk.Type.AMMO);
      if (perk instanceof AmmoPerk && ((AmmoPerk)perk).getSlug()) {
         slug = true;
      }

      double damage = data.get(GunProp.DAMAGE).doubleValue();
      if (slug) {
         return super.getDamageComponent();
      } else {
         double shotDamage = damage * 0.1;
         double explosionDamage = data.get(GunProp.EXPLOSION_DAMAGE).doubleValue() * 0.1;
         MutableComponent var10000 = Component.translatable("des.superbwarfare.guns.damage")
            .withStyle(ChatFormatting.GRAY)
            .append((Component)Component.empty().withStyle(ChatFormatting.RESET))
            .append(
               (Component)Component.literal(
                     explosionDamage > 0.0
                        ? "( "
                           + FormatTool.format1D$default(shotDamage, null, 2, null)
                           + " + "
                           + FormatTool.format1D$default(explosionDamage, null, 2, null)
                           + ") * 10"
                        : FormatTool.format1D(shotDamage, " * 10")
                  )
                  .withStyle(ChatFormatting.GREEN)
            )
            .append((Component)Component.literal(" / ").withStyle(ChatFormatting.RESET))
            .append((Component)Component.literal(FormatTool.format1D$default(damage, null, 2, null)).withStyle(ChatFormatting.GREEN));
         Intrinsics.checkNotNullExpressionValue(var10000, "append(...)");
         return (Component)var10000;
      }
   }
}
