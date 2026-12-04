package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.client.language.ClientLanguageGetter;
import com.atsuishio.superbwarfare.client.weapon.HighRateAmmoHud;
import com.atsuishio.superbwarfare.config.client.DisplayConfig;
import com.atsuishio.superbwarfare.data.gun.Ammo;
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.function.Function;
import java.util.regex.Pattern;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public final class AmmoBarOverlay extends CommonOverlay {
   @NotNull
   public static final AmmoBarOverlay INSTANCE = new AmmoBarOverlay();
   @NotNull
   private static final ResourceLocation LINE = Mod.Companion.loc("textures/overlay/ammo_bar/fire_mode/line.png");
   @NotNull
   private static final ResourceLocation MOUSE = Mod.Companion.loc("textures/overlay/ammo_bar/fire_mode/mouse.png");
   @NotNull
   private static final ResourceLocation CHOSEN = Mod.Companion.loc("textures/gui/attachment/chosen.png");
   @NotNull
   private static final ResourceLocation NOT_CHOSEN = Mod.Companion.loc("textures/gui/attachment/not_chosen.png");
   @NotNull
   private static final ResourceLocation AMMO_STACK = Mod.Companion.loc("textures/gui/attachment/ammo_stack.png");
   private static final Function<String, ResourceLocation> TO_RESOURCE_LOCATION = Util.memoize(AmmoBarOverlay::TO_RESOURCE_LOCATION$lambda$0);
   @NotNull
   private static final Pattern REPLACE_FORMAT_CODE;

   private AmmoBarOverlay() {
      super("ammo_bar");
   }

   @Override
   public boolean shouldRender() {
      return super.shouldRender() && (Boolean)DisplayConfig.AMMO_HUD.get();
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "<this>");
      ItemStack stack = $this$render.getPlayer().getMainHandItem();
      Entity vehicle = $this$render.getPlayer().getVehicle();
      Item item = stack.getItem();
      if (item instanceof GunItem && (!(vehicle instanceof VehicleEntity) || !((VehicleEntity)vehicle).banHand((LivingEntity)$this$render.getPlayer()))) {
         int var10000 = $this$render.getScreenWidth();
         Object var10001 = DisplayConfig.WEAPON_HUD_X_OFFSET.get();
         Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
         int x = var10000 + ((Number)var10001).intValue();
         var10000 = $this$render.getScreenHeight();
         var10001 = DisplayConfig.WEAPON_HUD_Y_OFFSET.get();
         Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
         int y = var10000 + ((Number)var10001).intValue();
         PoseStack poseStack = $this$render.getGuiGraphics().pose();
         GunData.Companion var34 = GunData.Companion;
         Intrinsics.checkNotNull(stack);
         GunData data = GunData.Companion.from$default(var34, stack, null, 2, null);
         $this$render.getGuiGraphics().blit(((GunItem)item).getGunIcon(data), x - 135, y - 40, 0.0F, 0.0F, 64, 16, 64, 16);
         Font font = Minecraft.getInstance().font;
         if (item != ModItems.MINIGUN.get()) {
            String str = "[" + ModKeyMappings.FIRE_MODE.getKey().getDisplayName().getString() + "]";
            $this$render.getGuiGraphics().drawString(font, str, x - 100.0F - font.width(str), y - 20, 16777215, false);
         }

         ResourceLocation fireMode = this.getFireMode(data);
         int selectedFireMode = data.selectedFireMode.get();
         List fireModes = data.get(GunProp.AVAILABLE_FIRE_MODES);
         if ((Boolean)DisplayConfig.ADVANCED_AMMO_HUD.get() && fireModes.size() > 3) {
            $this$render.getGuiGraphics().drawCenteredString(font, selectedFireMode + 1 + "/" + fireModes.size(), x - 75, y - 20, 13421772);
         }

         if (item == ModItems.MINIGUN.get()) {
            fireMode = MOUSE;
            $this$render.getGuiGraphics().drawString(font, data.get(GunProp.RPM) + " RPM", x - 111.0F, y - 20, 16777215, false);
            $this$render.getGuiGraphics().blit(fireMode, x - 126, y - 22, 0.0F, 0.0F, 12, 12, 12, 12);
         } else {
            $this$render.getGuiGraphics().blit(fireMode, x - 95, y - 21, 0.0F, 0.0F, 8, 8, 8, 8);
            $this$render.getGuiGraphics().blit(LINE, x - 95, y - 16, 0.0F, 0.0F, 8, 8, 8, 8);
         }

         int size = data.get(GunProp.AMMO_CONSUMER).size();
         if ((Boolean)DisplayConfig.ADVANCED_AMMO_HUD.get()
            && (size > 1 || size == 1 && GunData.selectedAmmoConsumer$default(data, null, 1, null).getType() != AmmoConsumer.AmmoConsumeType.PLAYER_AMMO)) {
            AmmoConsumer ammoConsumer = GunData.selectedAmmoConsumer$default(data, null, 1, null);
            RenderHelper.preciseBlit($this$render.getGuiGraphics(), AMMO_STACK, x - 62, y - 20.5F, 0.0F, 0.0F, 24.0F, 8.5F, 24.0F, 24.0F);
            poseStack.pushPose();
            poseStack.translate(x - 57, y - 21, 0.0F);
            poseStack.scale(0.75F, 0.75F, 1.0F);
            AmmoConsumer.AmmoConsumeType consumerType = ammoConsumer.getType();
            boolean renderStackCount = consumerType == AmmoConsumer.AmmoConsumeType.ITEM || consumerType == AmmoConsumer.AmmoConsumeType.PLAYER_AMMO;
            if (renderStackCount) {
               ItemStack ammoStack = null;
               if (consumerType == AmmoConsumer.AmmoConsumeType.PLAYER_AMMO) {
                  Object var35;
                  Intrinsics.checkNotNull(var35);
                  Ammo ammoType = (Ammo)var35;

                  ammoConsumer.getPlayerAmmoType();
                  ammoStack = switch (ammoType) {
                     case HANDGUN -> new ItemStack((ItemLike)ModItems.HANDGUN_AMMO.get());
                     case RIFLE -> new ItemStack((ItemLike)ModItems.RIFLE_AMMO.get());
                     case SHOTGUN -> new ItemStack((ItemLike)ModItems.SHOTGUN_AMMO.get());
                     case SNIPER -> new ItemStack((ItemLike)ModItems.SNIPER_AMMO.get());
                     case HEAVY -> new ItemStack((ItemLike)ModItems.HEAVY_AMMO.get());
                     default -> throw new NoWhenBranchMatchedException();
                  };
               } else {
                  ammoStack = ammoConsumer.stack();
               }

               poseStack.translate(1.75F, 0.0F, 0.0F);
               $this$render.getGuiGraphics().renderFakeItem(ammoStack, 3, -1);
               poseStack.translate(-1.75F, 0.0F, 0.0F);
               String text = data.countBackupAmmoItem((Entity)$this$render.getPlayer()) + "";
               $this$render.getGuiGraphics().drawString(font, text, 24, 8, 16777215, true);
            }

            poseStack.popPose();
            if (!renderStackCount) {
               switch (consumerType) {
                  case INVALID:
                     RenderHelper.preciseBlit($this$render.getGuiGraphics(), AMMO_STACK, x - 50, y - 19.5F, 12.0F, 8.5F, 5.0F, 8.0F, 24.0F, 24.0F);
                     break;
                  case ENERGY:
                     RenderHelper.preciseBlit($this$render.getGuiGraphics(), AMMO_STACK, x - 50, y - 19.5F, 12.0F, 16.5F, 5.0F, 8.0F, 24.0F, 24.0F);
                     break;
                  default:
                     RenderHelper.preciseBlit($this$render.getGuiGraphics(), AMMO_STACK, x - 51.0F, y - 20, 0.0F, 8.5F, 7.0F, 8.0F, 24.0F, 24.0F);
               }
            }

            if (size > 1) {
               float offset = 47.0F;
               int count = size / 2;
               float posX = size % 2 == 0 ? x - count * 6 + 1 : x - count * 6 - 2;
               float posY = y - 8;

               for (int i = 0; i < size; i++) {
                  RenderHelper.preciseBlit(
                     $this$render.getGuiGraphics(),
                     i == data.selectedAmmoType.get() ? CHOSEN : NOT_CHOSEN,
                     posX - offset + 6 * i,
                     posY,
                     0.0F,
                     0.0F,
                     4.0F,
                     4.0F,
                     4.0F,
                     4.0F
                  );
               }
            }
         }

         poseStack.pushPose();
         poseStack.scale(1.5F, 1.5F, 1.0F);
         int gunAmmoY = data.useBackpackAmmo() ? y - 38 : y + 5 - 48;
         boolean unifiedReserve = data.useBackpackAmmo()
            && !data.meleeOnly()
            && GunData.selectedAmmoConsumer$default(data, null, 1, null).getType() != AmmoConsumer.AmmoConsumeType.ENERGY
            && HighRateAmmoHud.INSTANCE.handRate(data) > 1800L
            && !data.hasInfiniteBackupAmmo((Entity)$this$render.getPlayer());
         String remainingAmmo = this.getGunAmmoString(data, (Player)$this$render.getPlayer(), unifiedReserve);
         $this$render.getGuiGraphics().drawString(font, remainingAmmo, x / 1.5F - 42.666668F, gunAmmoY / 1.5F, 16777215, true);
         poseStack.popPose();
         if (data.virtualAmmo.get() > 0 && !data.meleeOnly() && !unifiedReserve) {
            $this$render.getGuiGraphics().drawString(font, "+" + data.virtualAmmo.get(), x - 62 + font.width(remainingAmmo) * 1.5F, y - 46, 5636095, true);
         }

         $this$render.getGuiGraphics().drawString(font, this.getBackupAmmoString(data, (Player)$this$render.getPlayer()), x - 64, y - 30, 13421772, true);
         poseStack.pushPose();
         poseStack.scale(0.9F, 0.9F, 1.0F);
         String gunName = this.getGunDisplayName(stack);
         $this$render.getGuiGraphics().drawString(font, gunName, x / 0.9F - (100 + font.width(gunName) / 2.0F) / 0.9F, y / 0.9F - 66.66667F, 16777215, true);
         String var37 = REPLACE_FORMAT_CODE.matcher(this.getAmmoDisplayName(data)).replaceAll("");
         Intrinsics.checkNotNullExpressionValue(var37, "replaceAll(...)");
         String ammoName = var37;
         $this$render.getGuiGraphics().drawString(font, ammoName, x / 0.9F - (100 + font.width(ammoName) / 2.0F) / 0.9F, y / 0.9F - 56.666668F, 13149817, true);
         poseStack.popPose();
      }
   }

   private final ResourceLocation getFireMode(GunData data) {
      Object var10000 = TO_RESOURCE_LOCATION.apply(this.toUnderScores(GunData.selectedFireModeInfo$default(data, null, 1, null).name));
      Intrinsics.checkNotNullExpressionValue(var10000, "apply(...)");
      return (ResourceLocation)var10000;
   }

   private final String toUnderScores(String str) {
      StringBuilder builder = new StringBuilder();
      int i = 0;

      for (int var4 = str.length(); i < var4; i++) {
         char c = str.charAt(i);
         if (Character.isUpperCase(c)) {
            if (i != 0) {
               builder.append('_');
            }

            builder.append(Character.toLowerCase(c));
         } else {
            builder.append(c);
         }
      }

      String var10000 = builder.toString();
      Intrinsics.checkNotNullExpressionValue(var10000, "toString(...)");
      return var10000;
   }

   private final String getGunAmmoString(GunData data, Player player, boolean unifiedReserve) {
      if (GunData.selectedAmmoConsumer$default(data, null, 1, null).getType() == AmmoConsumer.AmmoConsumeType.ENERGY) {
         Double energy = data.stack.getCapability(ForgeCapabilities.ENERGY).map(AmmoBarOverlay::getGunAmmoString$lambda$1).orElse(0.0);
         return FormatTool.format1DZZ$default(energy * 100, null, 2, null) + "%";
      } else if (!data.meleeOnly() && (!data.useBackpackAmmo() || !data.hasInfiniteBackupAmmo((Entity)player))) {
         int balance = !data.useBackpackAmmo()
            ? data.ammo.get()
            : (unifiedReserve ? data.countBackupAmmo((Entity)player) : data.countBackupAmmo((Entity)player) - data.virtualAmmo.get());
         return String.valueOf(HighRateAmmoHud.INSTANCE.hand(data, balance));
      } else {
         return "∞";
      }
   }

   private final String getBackupAmmoString(GunData data, Player player) {
      if (!data.meleeOnly()
         && !data.useBackpackAmmo()
         && GunData.selectedAmmoConsumer$default(data, null, 1, null).getType() != AmmoConsumer.AmmoConsumeType.ENERGY) {
         return data.hasInfiniteBackupAmmo((Entity)player) ? "∞" : data.countBackupAmmo((Entity)player) - data.virtualAmmo.get() + "";
      } else {
         return "";
      }
   }

   private final String getGunDisplayName(ItemStack stack) {
      String var10000;
      if (!stack.isEmpty()) {
         String var2 = ClientLanguageGetter.getEN_US().getOrDefault(stack.getDescriptionId());
         Intrinsics.checkNotNull(var2);
         var10000 = var2;
      } else {
         var10000 = "";
      }

      return var10000;
   }

   private final String getAmmoDisplayName(GunData data) {
      AmmoConsumer consumer = GunData.selectedAmmoConsumer$default(data, null, 1, null);
      if (consumer.getType() != AmmoConsumer.AmmoConsumeType.PLAYER_AMMO) {
         if (consumer.getType() == AmmoConsumer.AmmoConsumeType.INFINITE) {
            return "Infinity";
         } else if (data.meleeOnly()) {
            return "Melee";
         } else if (consumer.getType() == AmmoConsumer.AmmoConsumeType.ENERGY) {
            return "Energy";
         } else if (!consumer.stack().isEmpty()) {
            Component nameComponent = consumer.stack().getHoverName();
            ComponentContents contents = nameComponent.getContents();
            if (contents instanceof TranslatableContents) {
               String var7 = ClientLanguageGetter.getEN_US().getOrDefault(((TranslatableContents)contents).getKey());
               Intrinsics.checkNotNullExpressionValue(var7, "getOrDefault(...)");
               return var7;
            } else {
               String var6 = ClientLanguageGetter.getEN_US().getOrDefault(consumer.stack().getDescriptionId());
               Intrinsics.checkNotNullExpressionValue(var6, "getOrDefault(...)");
               return var6;
            }
         } else {
            return "";
         }
      } else {
         Ammo var10000 = consumer.getPlayerAmmoType();
         return var10000 != null && var10000.displayName != null ? var10000.displayName : "Error";
      }
   }

   private static final ResourceLocation TO_RESOURCE_LOCATION$lambda$0(String str) {
      return Mod.Companion.loc("textures/overlay/ammo_bar/fire_mode/" + str + ".png");
   }

   private static final Double getGunAmmoString$lambda$1(IEnergyStorage storage) {
      Intrinsics.checkNotNullParameter(storage, "storage");
      return Mth.clamp((double)storage.getEnergyStored() / Math.max(1, storage.getMaxEnergyStored()), 0.0, 1.0);
   }

   static {
      Pattern var10000 = Pattern.compile("§.");
      Intrinsics.checkNotNullExpressionValue(var10000, "compile(...)");
      REPLACE_FORMAT_CODE = var10000;
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$1;

      static {
         int[] var0 = new int[Ammo.values().length];

         try {
            var0[Ammo.HANDGUN.ordinal()] = 1;
         } catch (NoSuchFieldError var8) {
         }

         try {
            var0[Ammo.RIFLE.ordinal()] = 2;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[Ammo.SHOTGUN.ordinal()] = 3;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[Ammo.SNIPER.ordinal()] = 4;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[Ammo.HEAVY.ordinal()] = 5;
         } catch (NoSuchFieldError var4) {
         }

         $EnumSwitchMapping$0 = var0;
         var0 = new int[AmmoConsumer.AmmoConsumeType.values().length];

         try {
            var0[AmmoConsumer.AmmoConsumeType.INVALID.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[AmmoConsumer.AmmoConsumeType.ENERGY.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$1 = var0;
      }
   }
}
