package com.atsuishio.superbwarfare.client.screens.component;

import com.atsuishio.superbwarfare.client.screens.VehicleAssemblingScreen;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.NotNull;

public final class AssembleButton extends Button {
   public AssembleButton(int x, int y, @NotNull OnPress onPress) {
      Intrinsics.checkNotNullParameter(onPress, "onPress");
      super(x, y, 56, 13, (Component)Component.empty(), onPress, Button.DEFAULT_NARRATION);
   }

   protected void renderWidget(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
      pGuiGraphics.pose().pushPose();
      RenderSystem.enableDepthTest();
      if (this.isHovered()) {
         pGuiGraphics.blit(VehicleAssemblingScreen.Companion.getTEXTURE(), this.getX(), this.getY(), 295.0F, 196.0F, super.width, super.height, 356, 356);
      } else {
         pGuiGraphics.blit(VehicleAssemblingScreen.Companion.getTEXTURE(), this.getX(), this.getY(), 295.0F, 182.0F, super.width, super.height, 356, 356);
      }

      MutableComponent var10000 = Component.translatable("container.superbwarfare.vehicle_assembling_table.assemble");
      Intrinsics.checkNotNullExpressionValue(var10000, "translatable(...)");
      Component name = (Component)var10000;
      Button.renderScrollingString(pGuiGraphics, MinecraftUtil.getMc().font, name, this.getX() + 13, this.getY() + 3, this.getX() + 56, this.getY() + 10, -1);
      pGuiGraphics.pose().popPose();
   }
}
