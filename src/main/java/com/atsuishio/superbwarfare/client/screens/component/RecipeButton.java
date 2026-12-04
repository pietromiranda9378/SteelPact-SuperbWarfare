package com.atsuishio.superbwarfare.client.screens.component;

import com.atsuishio.superbwarfare.block.ContainerBlock;
import com.atsuishio.superbwarfare.client.screens.VehicleAssemblingScreen;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class RecipeButton extends Button {
   @NotNull
   private final ItemStack stack;
   private boolean isSelected;

   public RecipeButton(int x, int y, @NotNull ItemStack stack, @NotNull OnPress onPress) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(onPress, "onPress");
      super(x, y, 80, 18, (Component)Component.empty(), onPress, Button.DEFAULT_NARRATION);
      this.stack = stack;
   }

   protected void renderWidget(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
      pGuiGraphics.pose().pushPose();
      RenderSystem.enableDepthTest();
      if (this.isSelected) {
         if (this.isHoveredOrFocused()) {
            pGuiGraphics.blit(VehicleAssemblingScreen.Companion.getTEXTURE(), this.getX(), this.getY(), 6.0F, 239.0F, super.width, super.height, 356, 356);
         } else {
            pGuiGraphics.blit(VehicleAssemblingScreen.Companion.getTEXTURE(), this.getX(), this.getY(), 6.0F, 220.0F, super.width, super.height, 356, 356);
         }
      } else if (this.isHoveredOrFocused()) {
         pGuiGraphics.blit(VehicleAssemblingScreen.Companion.getTEXTURE(), this.getX(), this.getY(), 6.0F, 201.0F, super.width, super.height, 356, 356);
      } else {
         pGuiGraphics.blit(VehicleAssemblingScreen.Companion.getTEXTURE(), this.getX(), this.getY(), 6.0F, 182.0F, super.width, super.height, 356, 356);
      }

      pGuiGraphics.renderItem(this.stack, this.getX() + 2, this.getY() + 1);
      Component hoverName = null;
      if (this.stack.is((Item)ModItems.CONTAINER.get())) {
         CompoundTag tag = BlockItem.getBlockEntityData(this.stack);
         if (tag != null && tag.contains("EntityType")) {
            ContainerBlock.Companion var10000 = ContainerBlock.Companion;
            String var10001 = tag.getString("EntityType");
            Intrinsics.checkNotNullExpressionValue(var10001, "getString(...)");
            String key = var10000.getEntityTranslationKey(var10001);
            String var9 = key;
            if (key == null) {
               var9 = "des.superbwarfare.container.empty";
            }

            hoverName = (Component)Component.translatable(var9);
         } else {
            hoverName = this.stack.getHoverName();
         }
      } else {
         hoverName = this.stack.getHoverName();
      }

      Button.renderScrollingString(
         pGuiGraphics, MinecraftUtil.getMc().font, hoverName, this.getX() + 20, this.getY() + 4, this.getX() + 78, this.getY() + 13, 16777215
      );
      pGuiGraphics.pose().popPose();
   }

   public void onPress() {
      this.isSelected = true;
      super.onPress.onPress(this);
   }

   public final void setSelected(boolean selected) {
      this.isSelected = selected;
   }

   public final void renderTooltips(@NotNull GuiGraphics pGuiGraphics, int mouseX, int mouseY) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
      if (this.isHoveredOrFocused()
         && !this.stack.isEmpty()
         && mouseX > this.getX() + 1
         && mouseY > this.getY() + 1
         && mouseX < this.getX() + super.width - 1
         && mouseY < this.getY() + super.height - 1) {
         pGuiGraphics.renderTooltip(MinecraftUtil.getMc().font, this.stack, mouseX, mouseY);
      }
   }
}
