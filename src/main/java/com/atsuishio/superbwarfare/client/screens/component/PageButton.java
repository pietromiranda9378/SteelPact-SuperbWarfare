package com.atsuishio.superbwarfare.client.screens.component;

import com.atsuishio.superbwarfare.client.screens.VehicleAssemblingScreen;
import com.mojang.blaze3d.systems.RenderSystem;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

public final class PageButton extends Button {
   private final boolean left;

   public PageButton(int x, int y, boolean left, @NotNull OnPress onPress) {
      super(x, y, 10, 15, (Component)Component.empty(), onPress, Button.DEFAULT_NARRATION);
      Intrinsics.checkNotNullParameter(onPress, "onPress");
      this.left = left;
   }

   protected void renderWidget(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
      pGuiGraphics.pose().pushPose();
      RenderSystem.enableDepthTest();
      int vOffset = this.left ? 212 : 196;
      pGuiGraphics.pose().translate(0.0F, 0.25F, 0.0F);
      if (!super.active) {
         pGuiGraphics.blit(VehicleAssemblingScreen.Companion.getTEXTURE(), this.getX(), this.getY(), 109.0F, vOffset, super.width, super.height, 356, 356);
      } else if (this.isHoveredOrFocused()) {
         pGuiGraphics.blit(VehicleAssemblingScreen.Companion.getTEXTURE(), this.getX(), this.getY(), 98.0F, vOffset, super.width, super.height, 356, 356);
      } else {
         pGuiGraphics.blit(VehicleAssemblingScreen.Companion.getTEXTURE(), this.getX(), this.getY(), 87.0F, vOffset, super.width, super.height, 356, 356);
      }

      pGuiGraphics.pose().popPose();
   }
}
