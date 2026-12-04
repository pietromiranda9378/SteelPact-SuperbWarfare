package com.atsuishio.superbwarfare.client.tooltip;

import com.atsuishio.superbwarfare.client.tooltip.component.GunImageComponent;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.tools.FormatTool;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;

public final class ClientSentinelImageTooltip extends ClientGunImageTooltip {
   public ClientSentinelImageTooltip(@NotNull GunImageComponent tooltip) {
      super(tooltip);
      Intrinsics.checkNotNullParameter(tooltip, "tooltip");
   }

   @NotNull
   @Override
   protected Component getDamageComponent() {
      Integer energy = this.getStack().getCapability(ForgeCapabilities.ENERGY).map(_a0 -> ClientSentinelImageTooltip._get_damageComponent_$lambda$1(tmp0, _a0)).orElse(0);
      if (energy > 0) {
         double damage = this.getData().get(GunProp.DAMAGE).doubleValue();
         double explosionDamage = this.getData().get(GunProp.EXPLOSION_DAMAGE).doubleValue();
         String dmgStr = FormatTool.format1D$default(damage, null, 2, null);
         if (this.getData().get(GunProp.PROJECTILE_AMOUNT).intValue() > 1) {
            dmgStr = dmgStr + " * " + this.getData().get(GunProp.PROJECTILE_AMOUNT);
         }

         MutableComponent component = Component.translatable("des.superbwarfare.guns.damage")
            .withStyle(ChatFormatting.GRAY)
            .append((Component)Component.empty().withStyle(ChatFormatting.RESET))
            .append((Component)Component.literal(dmgStr).withStyle(ChatFormatting.AQUA).withStyle(ChatFormatting.BOLD));
         if (explosionDamage > 0.0) {
            String expDmgStr = FormatTool.format1D$default(explosionDamage, null, 2, null);
            if (this.getData().get(GunProp.PROJECTILE_AMOUNT).intValue() > 1) {
               expDmgStr = expDmgStr + " * " + this.getData().get(GunProp.PROJECTILE_AMOUNT);
            }

            component = component.append((Component)Component.empty().withStyle(ChatFormatting.RESET))
               .append((Component)Component.literal(" + " + expDmgStr).withStyle(ChatFormatting.AQUA).withStyle(ChatFormatting.BOLD));
         }

         Intrinsics.checkNotNull(component);
         return (Component)component;
      } else {
         return super.getDamageComponent();
      }
   }

   private static final Integer _get_damageComponent_$lambda$0(IEnergyStorage it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getEnergyStored();
   }

   private static final Integer _get_damageComponent_$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      return (Integer)$tmp0.invoke(p0);
   }
}
