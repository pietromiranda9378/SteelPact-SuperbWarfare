package com.atsuishio.superbwarfare.client.tooltip;

import com.atsuishio.superbwarfare.client.tooltip.component.GunImageComponent;
import com.atsuishio.superbwarfare.data.gun.FireMode;
import com.atsuishio.superbwarfare.data.gun.FireModeInfo;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.perk.PerkInstance;
import com.atsuishio.superbwarfare.tools.FormatTool;
import java.util.ArrayList;
import java.util.List;
import kotlin._Assertions;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;

public class ClientGunImageTooltip implements ClientTooltipComponent {
   @NotNull
   public static final ClientGunImageTooltip.Companion Companion = new ClientGunImageTooltip.Companion(null);
   private final int tipWidth;
   private final int tipHeight;
   @NotNull
   private final ItemStack stack;
   @NotNull
   private final GunData data;
   public static final int PAGE_SIZE = 4;

   public ClientGunImageTooltip(@NotNull GunImageComponent tooltip) {
      super();
      Intrinsics.checkNotNullParameter(tooltip, "tooltip");
      this.tipWidth = tooltip.getWidth();
      this.tipHeight = tooltip.getHeight();
      this.stack = tooltip.getStack();
      this.data = GunData.Companion.from$default(GunData.Companion, this.stack, null, 2, null);
   }

   protected final int getTipWidth() {
      return this.tipWidth;
   }

   protected final int getTipHeight() {
      return this.tipHeight;
   }

   @NotNull
   protected final ItemStack getStack() {
      return this.stack;
   }

   @NotNull
   protected final GunData getData() {
      return this.data;
   }

   public void renderImage(@NotNull Font font, int x, int y, @NotNull GuiGraphics guiGraphics) {
      Intrinsics.checkNotNullParameter(font, "font");
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      guiGraphics.pose().pushPose();
      this.renderDamageAndRpmTooltip(font, guiGraphics, x, y);
      this.renderLevelAndUpgradePointTooltip(font, guiGraphics, x, y + 10);
      int yo = 20;
      if (this.shouldRenderBypassAndHeadshotTooltip()) {
         this.renderBypassAndHeadshotTooltip(font, guiGraphics, x, y + yo);
         yo += 10;
      }

      if (this.shouldRenderEnergyTooltip()) {
         yo += 10;
         this.renderEnergyTooltip(font, guiGraphics, x, y + yo);
         yo += 10;
      }

      if (this.shouldRenderEditTooltip()) {
         this.renderWeaponEditTooltip(font, guiGraphics, x, y + yo);
         yo += 20;
      }

      if (this.shouldRenderPerks()) {
         if (!Screen.hasShiftDown()) {
            this.renderPerksShortcut(font, guiGraphics, x, y + yo);
         } else {
            this.renderPerks(font, guiGraphics, x, y + yo);
         }
      }

      guiGraphics.pose().popPose();
   }

   protected final boolean shouldRenderBypassAndHeadshotTooltip() {
      return this.data.get(GunProp.BYPASSES_ARMOR).doubleValue() > 0.0 || this.data.get(GunProp.HEADSHOT).doubleValue() > 0.0;
   }

   protected final boolean shouldRenderPerks() {
      return this.data.perk.get(Perk.Type.AMMO) != null || this.data.perk.get(Perk.Type.DAMAGE) != null || this.data.perk.get(Perk.Type.FUNCTIONAL) != null;
   }

   protected final boolean shouldRenderEnergyTooltip() {
      Object var1 = this.stack.getCapability(ForgeCapabilities.ENERGY).map(_a0 -> ClientGunImageTooltip.shouldRenderEnergyTooltip$lambda$0((IEnergyStorage)_a0)).orElse(false);
      Intrinsics.checkNotNullExpressionValue(var1, "orElse(...)");
      return (Boolean)var1;
   }

   protected final boolean shouldRenderEditTooltip() {
      Item item = this.stack.getItem();
      return item instanceof GunItem ? ((GunItem)item).canEditAttachments(GunData.Companion.from$default(GunData.Companion, this.stack, null, 2, null)) : false;
   }

   protected final void renderDamageAndRpmTooltip(@NotNull Font font, @NotNull GuiGraphics guiGraphics, int x, int y) {
      Intrinsics.checkNotNullParameter(font, "font");
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      guiGraphics.drawString(font, this.getDamageComponent(), x, y, 16777215);
      int xo = font.width(this.getDamageComponent().getVisualOrderText());
      guiGraphics.drawString(font, this.getRpmComponent(), x + xo + 16, y, 16777215);
   }

   @NotNull
   protected Component getDamageComponent() {
      double damage = this.data.get(GunProp.DAMAGE).doubleValue();
      double explosionDamage = this.data.get(GunProp.EXPLOSION_DAMAGE).doubleValue();
      String dmgStr = FormatTool.format1D(damage);
      if (this.data.get(GunProp.PROJECTILE_AMOUNT).intValue() > 1) {
         dmgStr = dmgStr + " * " + this.data.get(GunProp.PROJECTILE_AMOUNT);
      }

      MutableComponent component = Component.translatable("des.superbwarfare.guns.damage")
         .withStyle(ChatFormatting.GRAY)
         .append((Component)Component.empty().withStyle(ChatFormatting.RESET))
         .append((Component)Component.literal(dmgStr).withStyle(ChatFormatting.GREEN));
      if (explosionDamage > 0.0) {
         String expDmgStr = FormatTool.format1D(explosionDamage);
         if (this.data.get(GunProp.PROJECTILE_AMOUNT).intValue() > 1) {
            expDmgStr = expDmgStr + " * " + this.data.get(GunProp.PROJECTILE_AMOUNT);
         }

         component = component.append((Component)Component.empty().withStyle(ChatFormatting.RESET))
            .append((Component)Component.literal(" + " + expDmgStr).withStyle(ChatFormatting.GOLD));
      }

      Intrinsics.checkNotNull(component);
      return (Component)component;
   }

   @NotNull
   protected final Component getRpmComponent() {
      if (!(this.stack.getItem() instanceof GunItem)) {
         MutableComponent var4 = Component.empty();
         Intrinsics.checkNotNullExpressionValue(var4, "empty(...)");
         return (Component)var4;
      } else {
         GunData data = GunData.Companion.from$default(GunData.Companion, this.stack, null, 2, null);
         FireModeInfo info = GunData.selectedFireModeInfo$default(data, null, 1, null);
         if (info.mode != FireMode.AUTO && info.mode != FireMode.BURST) {
            MutableComponent var3 = Component.empty();
            Intrinsics.checkNotNullExpressionValue(var3, "empty(...)");
            return (Component)var3;
         } else {
            MutableComponent var10000 = Component.translatable("des.superbwarfare.guns.rpm")
               .withStyle(ChatFormatting.GRAY)
               .append((Component)Component.empty().withStyle(ChatFormatting.RESET))
               .append(
                  (Component)Component.literal(FormatTool.format0D(data.get(GunProp.RPM).intValue())).withStyle(ChatFormatting.GREEN)
               );
            Intrinsics.checkNotNullExpressionValue(var10000, "append(...)");
            return (Component)var10000;
         }
      }
   }

   protected final void renderLevelAndUpgradePointTooltip(@NotNull Font font, @NotNull GuiGraphics guiGraphics, int x, int y) {
      Intrinsics.checkNotNullParameter(font, "font");
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      guiGraphics.drawString(font, this.getLevelComponent(), x, y, 16777215);
      int xo = font.width(this.getLevelComponent().getVisualOrderText());
      guiGraphics.drawString(font, this.getUpgradePointComponent(), x + xo + 16, y, 16777215);
   }

   @NotNull
   protected final Component getLevelComponent() {
      int level = this.data.level.get();
      double rate = this.data.exp.get() / (20 * Math.pow(level, 2.0) + 160 * level + 20);
      ChatFormatting formatting = level < 10
         ? ChatFormatting.WHITE
         : (level < 20 ? ChatFormatting.AQUA : (level < 30 ? ChatFormatting.LIGHT_PURPLE : (level < 40 ? ChatFormatting.GOLD : ChatFormatting.RED)));
      MutableComponent var10000 = Component.translatable("des.superbwarfare.guns.level")
         .withStyle(ChatFormatting.GRAY)
         .append((Component)Component.empty().withStyle(ChatFormatting.RESET))
         .append((Component)Component.literal(level + "").withStyle(formatting).withStyle(ChatFormatting.BOLD))
         .append((Component)Component.empty().withStyle(ChatFormatting.RESET))
         .append((Component)Component.literal(" (" + FormatTool.DECIMAL_FORMAT_2ZZZ.format(rate * 100) + "%)").withStyle(ChatFormatting.GRAY));
      Intrinsics.checkNotNullExpressionValue(var10000, "append(...)");
      return (Component)var10000;
   }

   @NotNull
   protected final Component getUpgradePointComponent() {
      int upgradePoint = this.data.level.get();

      for (Perk.Type type : Perk.Type.getEntries()) {
         List list = this.data.perk.getInstances(type);
         if (!list.isEmpty()) {
            for (PerkInstance perkInstance : (java.lang.Iterable<PerkInstance>)(list)) {
               upgradePoint -= perkInstance.level() - 1;
            }
         }
      }

      upgradePoint = Math.max(upgradePoint, 0);
      MutableComponent var10000 = Component.translatable("des.superbwarfare.guns.upgrade_point")
         .withStyle(ChatFormatting.GRAY)
         .append((Component)Component.empty().withStyle(ChatFormatting.RESET))
         .append((Component)Component.literal(String.valueOf(upgradePoint)).withStyle(ChatFormatting.WHITE).withStyle(ChatFormatting.BOLD));
      Intrinsics.checkNotNullExpressionValue(var10000, "append(...)");
      return (Component)var10000;
   }

   protected final void renderBypassAndHeadshotTooltip(@NotNull Font font, @NotNull GuiGraphics guiGraphics, int x, int y) {
      Intrinsics.checkNotNullParameter(font, "font");
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      guiGraphics.drawString(font, this.getBypassComponent(), x, y, 16777215);
      int xo = font.width(this.getBypassComponent().getVisualOrderText());
      guiGraphics.drawString(font, this.getHeadshotComponent(), x + xo + 16, y, 16777215);
   }

   @NotNull
   protected final Component getBypassComponent() {
      double bypassRate = Math.max(this.data.get(GunProp.BYPASSES_ARMOR).doubleValue(), 0.0);
      MutableComponent var10000 = Component.translatable("des.superbwarfare.guns.bypass")
         .withStyle(ChatFormatting.GRAY)
         .append((Component)Component.empty().withStyle(ChatFormatting.RESET))
         .append((Component)Component.literal(FormatTool.format2D(bypassRate * 100, "%")).withStyle(ChatFormatting.GOLD));
      Intrinsics.checkNotNullExpressionValue(var10000, "append(...)");
      return (Component)var10000;
   }

   @NotNull
   protected final Component getHeadshotComponent() {
      double headshot = this.data.get(GunProp.HEADSHOT).doubleValue();
      MutableComponent var10000 = Component.translatable("des.superbwarfare.guns.headshot")
         .withStyle(ChatFormatting.GRAY)
         .append((Component)Component.empty().withStyle(ChatFormatting.RESET))
         .append((Component)Component.literal(FormatTool.format1D(headshot, "x")).withStyle(ChatFormatting.AQUA));
      Intrinsics.checkNotNullExpressionValue(var10000, "append(...)");
      return (Component)var10000;
   }

   protected final void renderEnergyTooltip(@NotNull Font font, @NotNull GuiGraphics guiGraphics, int x, int y) {
      Intrinsics.checkNotNullParameter(font, "font");
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      guiGraphics.drawString(font, this.getEnergyComponent(), x, y, 16777215);
   }

   @NotNull
   protected final Component getEnergyComponent() {
      boolean storage = this.stack.getCapability(ForgeCapabilities.ENERGY).resolve().isPresent();
      if (_Assertions.ENABLED && !storage) {
         String var13 = "Assertion failed";
         throw new AssertionError(var13);
      } else {
         Object var10000 = this.stack.getCapability(ForgeCapabilities.ENERGY).resolve().get();
         Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
         IEnergyStorage storagex = (IEnergyStorage)var10000;
         int energy = storagex.getEnergyStored();
         int maxEnergy = storagex.getMaxEnergyStored();
         float percentage = RangesKt.coerceIn((float)energy / maxEnergy, 0.0F, 1.0F);
         MutableComponent component = Component.empty();
         ChatFormatting format = percentage <= 0.2F ? ChatFormatting.RED : (percentage <= 0.6F ? ChatFormatting.YELLOW : ChatFormatting.GREEN);
         int count = (int)(percentage * 50);

         for (int var8 = 0; var8 < count; var8++) {
            int $i$a$_repeat_ClientGunImageTooltip$energyComponent$1 = 0;
            component.append((Component)Component.literal("|").withStyle(format));
         }

         component.append((Component)Component.empty().withStyle(ChatFormatting.RESET));
         int var14 = 50 - count;

         for (int it = 0; it < var14; it++) {
            int $i$a$_repeat_ClientGunImageTooltip$energyComponent$2 = 0;
            component.append((Component)Component.literal("|").withStyle(ChatFormatting.GRAY));
         }

         component.append((Component)Component.literal(" " + energy + "/" + maxEnergy + " FE").withStyle(ChatFormatting.GRAY));
         Intrinsics.checkNotNull(component);
         return (Component)component;
      }
   }

   protected final void renderWeaponEditTooltip(@NotNull Font font, @NotNull GuiGraphics guiGraphics, int x, int y) {
      Intrinsics.checkNotNullParameter(font, "font");
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      guiGraphics.drawString(font, this.getEditComponent(), x, y + 10, 16777215);
   }

   @NotNull
   protected final Component getEditComponent() {
      Object[] var1 = new Object[]{"[" + ModKeyMappings.EDIT_MODE.getKey().getDisplayName().getString() + "]"};
      MutableComponent var10000 = Component.translatable("des.superbwarfare.guns.edit", var1)
         .withStyle(ChatFormatting.LIGHT_PURPLE)
         .withStyle(ChatFormatting.ITALIC);
      Intrinsics.checkNotNullExpressionValue(var10000, "withStyle(...)");
      return (Component)var10000;
   }

   protected final void renderPerksShortcut(@NotNull Font font, @NotNull GuiGraphics guiGraphics, int x, int y) {
      Intrinsics.checkNotNullParameter(font, "font");
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      guiGraphics.pose().pushPose();
      int xOffset = -20;
      int count = 0;

      for (Perk.Type type : Perk.Type.getEntries()) {
         List list = this.data.perk.getInstances(type);
         if (!list.isEmpty()) {
            for (PerkInstance perkInstance : (java.lang.Iterable<PerkInstance>)(list)) {
               if (++count <= 5) {
                  xOffset += 20;
                  Object var10000 = perkInstance.perk().getItem().get();
                  Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
                  Item ammoItem = (Item)var10000;
                  ItemStack perkStack = ammoItem.getDefaultInstance();
                  int level = perkInstance.level();
                  perkStack.setCount(level);
                  guiGraphics.renderItem(perkStack, x + xOffset, y + 2);
                  guiGraphics.renderItemDecorations(font, perkStack, x + xOffset, y + 2);
               }
            }
         }
      }

      if (count > 5) {
         guiGraphics.drawString(font, "(+" + (count - 5) + ")", x + xOffset + 20, y + 8, 11184810);
      }

      guiGraphics.pose().popPose();
   }

   protected final void renderPerks(@NotNull Font font, @NotNull GuiGraphics guiGraphics, int x, int y) {
      Intrinsics.checkNotNullParameter(font, "font");
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      guiGraphics.pose().pushPose();
      MutableComponent tip = Component.empty()
         .append((Component)Component.translatable("perk.superbwarfare.tips").withStyle(ChatFormatting.GOLD).withStyle(ChatFormatting.UNDERLINE));
      int yOffset = -5;
      List list = new ArrayList();

      for (Perk.Type type : Perk.Type.getEntries()) {
         list.addAll(this.data.perk.getInstances(type));
      }

      int page = Companion.getCurrentPage(list.size()) - 1;
      int count = page * 4;
      int maxPage = (int)Math.ceil(list.size() / 4.0);
      if (maxPage > 1) {
         tip = tip.append(
            (Component)Component.empty()
               .withStyle(ChatFormatting.RESET)
               .append((Component)Component.literal(" (" + (page + 1) + " / " + maxPage + ")").withStyle(ChatFormatting.GRAY))
         );
      }

      guiGraphics.drawString(font, (Component)tip, x, y + 10, 16777215);
      int i = count;

      for (int var12 = Math.min(list.size(), count + 4); i < var12; i++) {
         yOffset += 25;
         PerkInstance perkInstance = (PerkInstance)list.get(i);
         Object var10000 = perkInstance.perk().getItem().get();
         Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
         Item ammoItem = (Item)var10000;
         guiGraphics.renderItem(ammoItem.getDefaultInstance(), x, y + 4 + yOffset);
         String id = perkInstance.perk().getDescriptionId();
         MutableComponent component = Component.translatable("item.superbwarfare." + id)
            .withStyle(perkInstance.perk().getType().getColor())
            .append((Component)Component.literal(" ").withStyle(ChatFormatting.RESET))
            .append((Component)Component.literal(" Lvl. " + perkInstance.level()).withStyle(ChatFormatting.WHITE));
         MutableComponent descComponent = Component.translatable("des.superbwarfare." + id).withStyle(ChatFormatting.GRAY);
         guiGraphics.drawString(font, (Component)component, x + 20, y + yOffset + 2, 16777215);
         guiGraphics.drawString(font, (Component)descComponent, x + 20, y + yOffset + 12, 16777215);
      }

      guiGraphics.pose().popPose();
   }

   protected final int getDefaultMaxWidth(@NotNull Font font) {
      Intrinsics.checkNotNullParameter(font, "font");
      int width = font.width(this.getDamageComponent().getVisualOrderText()) + font.width(this.getRpmComponent().getVisualOrderText()) + 16;
      width = Math.max(width, font.width(this.getLevelComponent().getVisualOrderText()) + font.width(this.getUpgradePointComponent().getVisualOrderText()) + 16);
      if (this.shouldRenderBypassAndHeadshotTooltip()) {
         width = Math.max(width, font.width(this.getBypassComponent().getVisualOrderText()) + font.width(this.getHeadshotComponent().getVisualOrderText()) + 16);
      }

      if (this.shouldRenderEditTooltip()) {
         width = Math.max(width, font.width(this.getEditComponent().getVisualOrderText()) + 16);
      }

      return width + 4;
   }

   protected final int getMaxPerkDesWidth(@NotNull Font font) {
      Intrinsics.checkNotNullParameter(font, "font");
      if (!this.shouldRenderPerks()) {
         return 0;
      } else {
         int width = 0;

         for (Perk.Type type : Perk.Type.getEntries()) {
            List list = this.data.perk.getInstances(type);
            if (!list.isEmpty()) {
               for (PerkInstance perkInstance : (java.lang.Iterable<PerkInstance>)(list)) {
                  String id = perkInstance.perk().getDescriptionId();
                  MutableComponent ammoDesComponent = Component.translatable("des.superbwarfare." + id).withStyle(ChatFormatting.GRAY);
                  width = Math.max(width, font.width((FormattedText)ammoDesComponent));
               }
            }
         }

         return width + 25;
      }
   }

   public int getHeight() {
      int height = Math.max(20, this.tipHeight);
      if (this.shouldRenderBypassAndHeadshotTooltip()) {
         height += 10;
      }

      if (this.shouldRenderEnergyTooltip()) {
         height += 20;
      }

      if (this.shouldRenderEditTooltip()) {
         height += 20;
      }

      if (this.shouldRenderPerks()) {
         height += 16;
         if (Screen.hasShiftDown()) {
            int count = 0;

            for (Perk.Type type : Perk.Type.getEntries()) {
               count += this.data.perk.getInstances(type).size();
               if (count >= 4) {
                  break;
               }
            }

            height += 25 * Math.min(count, 4);
         }
      }

      return height;
   }

   public int getWidth(@NotNull Font font) {
      Intrinsics.checkNotNullParameter(font, "font");
      int width = this.getMaxPerkDesWidth(font);
      width = Screen.hasShiftDown()
         ? (width == 0 ? Math.max(this.tipWidth, this.getDefaultMaxWidth(font)) : Math.max(width, this.getDefaultMaxWidth(font)))
         : this.getDefaultMaxWidth(font);
      if (this.shouldRenderEnergyTooltip()) {
         width = Math.max(width, font.width(this.getEnergyComponent().getVisualOrderText()) + 10);
      }

      return width;
   }

   private static final Boolean shouldRenderEnergyTooltip$lambda$0(IEnergyStorage it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getMaxEnergyStored() > 0;
   }

   private static final Boolean shouldRenderEnergyTooltip$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      return (Boolean)$tmp0.invoke(p0);
   }

      public static final class Companion {
      private Companion() {
      }

      public final int getCurrentPage(int size) {
         if (size <= 4) {
            return 1;
         } else {
            int totalPages = (int)Math.ceil(size / 4.0);
            return totalPages <= 1 ? 1 : (int)(System.currentTimeMillis() / 5000 % totalPages) + 1;
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
