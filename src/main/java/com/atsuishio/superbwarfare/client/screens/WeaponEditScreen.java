package com.atsuishio.superbwarfare.client.screens;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.network.message.send.EditMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public final class WeaponEditScreen extends Screen {
   @NotNull
   public static final WeaponEditScreen.Companion Companion = new WeaponEditScreen.Companion(null);
   @NotNull
   private final ItemStack stack;
   @NotNull
   private static final ResourceLocation BARREL = Mod.Companion.loc("textures/gui/attachment/barrel.png");
   @NotNull
   private static final ResourceLocation SCOPE = Mod.Companion.loc("textures/gui/attachment/scope.png");
   @NotNull
   private static final ResourceLocation GRIP = Mod.Companion.loc("textures/gui/attachment/grip.png");
   @NotNull
   private static final ResourceLocation STOCK = Mod.Companion.loc("textures/gui/attachment/stock.png");
   @NotNull
   private static final ResourceLocation MAGAZINE = Mod.Companion.loc("textures/gui/attachment/magazine.png");
   @NotNull
   private static final ResourceLocation AMMO_TYPE = Mod.Companion.loc("textures/gui/attachment/ammo_type.png");
   @NotNull
   private static final ResourceLocation INVALID = Mod.Companion.loc("textures/gui/attachment/invalid.png");
   @NotNull
   private static final ResourceLocation BUTTON_LEFT = Mod.Companion.loc("textures/gui/attachment/button_left.png");
   @NotNull
   private static final ResourceLocation BUTTON_RIGHT = Mod.Companion.loc("textures/gui/attachment/button_right.png");
   @NotNull
   private static final ResourceLocation BUTTON_LEFT_HOVERED = Mod.Companion.loc("textures/gui/attachment/button_left_hovered.png");
   @NotNull
   private static final ResourceLocation BUTTON_RIGHT_HOVERED = Mod.Companion.loc("textures/gui/attachment/button_right_hovered.png");
   @NotNull
   private static final ResourceLocation CHOSEN = Mod.Companion.loc("textures/gui/attachment/chosen.png");
   @NotNull
   private static final ResourceLocation NOT_CHOSEN = Mod.Companion.loc("textures/gui/attachment/not_chosen.png");

   public WeaponEditScreen(@NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      super((Component)Component.empty());
      this.stack = stack;
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void render(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
      this.renderEdit(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
      super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
   }

   public final void renderEdit(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
      if (this.stack.getItem() instanceof GunItem) {
         LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
         if (var10000 != null) {
            LocalPlayer player = var10000;
            ItemStack itemStack = player.getMainHandItem();
            Item item = itemStack.getItem();
            if (item instanceof GunItem) {
               if (item == this.stack.getItem()) {
                  PoseStack pose = pGuiGraphics.pose();
                  pose.pushPose();
                  pGuiGraphics.fill(super.width - 165, 4, super.width - 4, 110, Integer.MIN_VALUE);
                  pGuiGraphics.drawString(super.font, this.stack.getHoverName(), super.width - 161, 6, 16777215, false);
                  pGuiGraphics.fill(
                     super.width - 163, 16, Math.min(super.width + super.font.width((FormattedText)this.stack.getHoverName()) - 159, super.width - 6), 17, -1
                  );
                  int posX1 = super.width - 163;
                  int posX2 = super.width - 85;
                  int posY1 = 20;
                  int posY2 = 50;
                  int posY3 = 80;
                  RenderSystem.disableDepthTest();
                  RenderSystem.depthMask(false);
                  RenderSystem.enableBlend();
                  RenderSystem.setShader(WeaponEditScreen::renderEdit$lambda$0);
                  RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
                  GunData data = GunData.Companion.from$default(GunData.Companion, this.stack, null, 2, null);
                  RenderHelper.preciseBlit(pGuiGraphics, BARREL, posX1, posY1, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F);
                  if (!((GunItem)item).hasCustomBarrel(data)) {
                     RenderHelper.preciseBlit(pGuiGraphics, INVALID, posX1, posY1, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F);
                  }

                  RenderHelper.preciseBlit(pGuiGraphics, SCOPE, posX2, posY1, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F);
                  if (!((GunItem)item).hasCustomScope(data)) {
                     RenderHelper.preciseBlit(pGuiGraphics, INVALID, posX2, posY1, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F);
                  }

                  RenderHelper.preciseBlit(pGuiGraphics, GRIP, posX1, posY2, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F);
                  if (!((GunItem)item).hasCustomGrip(data)) {
                     RenderHelper.preciseBlit(pGuiGraphics, INVALID, posX1, posY2, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F);
                  }

                  RenderHelper.preciseBlit(pGuiGraphics, STOCK, posX2, posY2, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F);
                  if (!((GunItem)item).hasCustomStock(data)) {
                     RenderHelper.preciseBlit(pGuiGraphics, INVALID, posX2, posY2, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F);
                  }

                  RenderHelper.preciseBlit(pGuiGraphics, MAGAZINE, posX1, posY3, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F);
                  if (!((GunItem)item).hasCustomMagazine(data)) {
                     RenderHelper.preciseBlit(pGuiGraphics, INVALID, posX1, posY3, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F);
                  }

                  GunData.Companion var21 = GunData.Companion;
                  Intrinsics.checkNotNull(itemStack);
                  GunData currentData = GunData.Companion.from$default(var21, itemStack, null, 2, null);
                  RenderHelper.preciseBlit(pGuiGraphics, AMMO_TYPE, posX2, posY3, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F);
                  if (currentData.get(GunProp.AMMO_CONSUMER).size() <= 1) {
                     RenderHelper.preciseBlit(pGuiGraphics, INVALID, posX2, posY3, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F);
                  } else {
                     int size = currentData.get(GunProp.AMMO_CONSUMER).size();
                     float offset = 35.0F;
                     int count = size / 2;
                     float tempPos = size % 2 == 0 ? super.width - count * 6 + 1 : super.width - count * 6 - 2;

                     for (int i = 0; i < size; i++) {
                        RenderHelper.preciseBlit(
                           pGuiGraphics,
                           i == currentData.selectedAmmoType.get() ? CHOSEN : NOT_CHOSEN,
                           tempPos - offset + 6 * i,
                           posY3,
                           0.0F,
                           0.0F,
                           4.0F,
                           4.0F,
                           4.0F,
                           4.0F
                        );
                     }
                  }

                  RenderSystem.depthMask(true);
                  RenderSystem.defaultBlendFunc();
                  RenderSystem.enableDepthTest();
                  RenderSystem.disableBlend();
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                  pose.popPose();
               }
            }
         }
      }
   }

   protected void init() {
      super.init();
      int posX1 = super.width - 133;
      int posX2 = super.width - 55;
      int posY1 = 26;
      int posY2 = 56;
      int posY3 = 86;
      this.addRenderableWidget((GuiEventListener)(new WeaponEditScreen.EditButton(posX1, posY1, 16, 16, 0, true)));
      this.addRenderableWidget((GuiEventListener)(new WeaponEditScreen.EditButton(posX1 + 24, posY1, 16, 16, 0, false)));
      this.addRenderableWidget((GuiEventListener)(new WeaponEditScreen.EditButton(posX2, posY1, 16, 16, 1, true)));
      this.addRenderableWidget((GuiEventListener)(new WeaponEditScreen.EditButton(posX2 + 24, posY1, 16, 16, 1, false)));
      this.addRenderableWidget((GuiEventListener)(new WeaponEditScreen.EditButton(posX1, posY2, 16, 16, 2, true)));
      this.addRenderableWidget((GuiEventListener)(new WeaponEditScreen.EditButton(posX1 + 24, posY2, 16, 16, 2, false)));
      this.addRenderableWidget((GuiEventListener)(new WeaponEditScreen.EditButton(posX2, posY2, 16, 16, 3, true)));
      this.addRenderableWidget((GuiEventListener)(new WeaponEditScreen.EditButton(posX2 + 24, posY2, 16, 16, 3, false)));
      this.addRenderableWidget((GuiEventListener)(new WeaponEditScreen.EditButton(posX1, posY3, 16, 16, 4, true)));
      this.addRenderableWidget((GuiEventListener)(new WeaponEditScreen.EditButton(posX1 + 24, posY3, 16, 16, 4, false)));
      this.addRenderableWidget((GuiEventListener)(new WeaponEditScreen.EditButton(posX2, posY3, 16, 16, 5, true)));
      this.addRenderableWidget((GuiEventListener)(new WeaponEditScreen.EditButton(posX2 + 24, posY3, 16, 16, 5, false)));
   }

   public boolean mouseClicked(double pMouseX, double pMouseY, int pButton) {
      if (pMouseX < super.width - 165 || pMouseY < 4.0 || pMouseX > super.width - 4 || pMouseY > 110.0) {
         this.onClose();
      }

      return super.mouseClicked(pMouseX, pMouseY, pButton);
   }

   public void onClose() {
      super.onClose();
      ClientEventHandler.onCloseEditScreen();
   }

   public boolean keyPressed(int pKeyCode, int pScanCode, int pModifiers) {
      if (pKeyCode == ModKeyMappings.EDIT_MODE.getKey().getValue()) {
         this.onClose();
         return true;
      } else {
         return super.keyPressed(pKeyCode, pScanCode, pModifiers);
      }
   }

   private static final ShaderInstance renderEdit$lambda$0() {
      return GameRenderer.getPositionTexShader();
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

   @OnlyIn(Dist.CLIENT)
      public final class EditButton extends AbstractButton {
      private int type;
      private boolean left;

      public EditButton(int pX, int pY, int pWidth, int pHeight, int type, boolean left) {
         super(pX, pY, pWidth, pHeight, (Component)Component.empty());
         this.type = type;
         this.left = left;
      }

      public final int getType() {
         return this.type;
      }

      public final void setType(int var1) {
         this.type = <set-?>;
      }

      public final boolean getLeft() {
         return this.left;
      }

      public final void setLeft(boolean var1) {
         this.left = <set-?>;
      }

      protected void renderWidget(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
         Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
         pGuiGraphics.pose().pushPose();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.enableBlend();
         RenderSystem.setShader(WeaponEditScreen.EditButton::renderWidget$lambda$0);
         RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
         if (super.isHovered && this.isActive()) {
            pGuiGraphics.blit(
               this.left ? WeaponEditScreen.BUTTON_LEFT_HOVERED : WeaponEditScreen.BUTTON_RIGHT_HOVERED, this.getX(), this.getY(), 0.0F, 0.0F, 16, 16, 16, 16
            );
         } else {
            pGuiGraphics.blit(this.left ? WeaponEditScreen.BUTTON_LEFT : WeaponEditScreen.BUTTON_RIGHT, this.getX(), this.getY(), 0.0F, 0.0F, 16, 16, 16, 16);
         }

         RenderSystem.depthMask(true);
         RenderSystem.defaultBlendFunc();
         RenderSystem.enableDepthTest();
         RenderSystem.disableBlend();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         pGuiGraphics.pose().popPose();
      }

      public void onPress() {
         if (this.isActive()) {
            MinecraftUtil.sendPacketToServer(new EditMessage(this.type, !this.left, false));
            ClientEventHandler.editModelShake();
         }
      }

      public boolean isActive() {
         ItemStack stack = WeaponEditScreen.this.stack;
         Item item = stack.getItem();
         if (!(item instanceof GunItem)) {
            return false;
         } else {
            GunData data = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null);

            return switch (this.type) {
               case 0 -> ((GunItem)item).hasCustomBarrel(data);
               case 1 -> ((GunItem)item).hasCustomScope(data);
               case 2 -> ((GunItem)item).hasCustomGrip(data);
               case 3 -> ((GunItem)item).hasCustomStock(data);
               case 4 -> ((GunItem)item).hasCustomMagazine(data);
               case 5 -> data.get(GunProp.AMMO_CONSUMER).size() > 1;
               default -> false;
            };
         }
      }

      protected void updateWidgetNarration(@NotNull NarrationElementOutput pNarrationElementOutput) {
         Intrinsics.checkNotNullParameter(pNarrationElementOutput, "pNarrationElementOutput");
      }

      private static final ShaderInstance renderWidget$lambda$0() {
         return GameRenderer.getPositionTexShader();
      }
   }
}
