package com.atsuishio.superbwarfare.client.screens.component;

import com.atsuishio.superbwarfare.client.screens.VehicleAssemblingScreen;
import com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingRecipe;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

public final class CategoryButton extends Button {
   @NotNull
   private VehicleAssemblingRecipe.Category category;
   private boolean isSelected;

   public CategoryButton(int x, int y, @NotNull VehicleAssemblingRecipe.Category category, @NotNull OnPress onPress) {
      Intrinsics.checkNotNullParameter(category, "category");
      Intrinsics.checkNotNullParameter(onPress, "onPress");
      super(x, y, 20, 22, (Component)Component.empty(), onPress, Button.DEFAULT_NARRATION);
      this.category = category;
   }

   @NotNull
   public final VehicleAssemblingRecipe.Category getCategory() {
      return this.category;
   }

   public final void setCategory(@NotNull VehicleAssemblingRecipe.Category var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.category = <set-?>;
   }

   protected void renderWidget(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
      pGuiGraphics.pose().pushPose();
      RenderSystem.enableDepthTest();
      if (this.isSelected) {
         pGuiGraphics.blit(VehicleAssemblingScreen.Companion.getTEXTURE(), this.getX(), this.getY(), 179.0F, 182.0F, 23, super.height, 356, 356);
      } else {
         pGuiGraphics.blit(VehicleAssemblingScreen.Companion.getTEXTURE(), this.getX(), this.getY(), 179.0F, 205.0F, 20, super.height, 356, 356);
      }

      RenderSystem.depthMask(false);
      RenderSystem.enableBlend();
      RenderSystem.setShader(CategoryButton::renderWidget$lambda$0);
      RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);

      int vOffset = switch (this.category) {
         case LAND -> 182;
         case DEFENSE -> 198;
         case AIRCRAFT -> 214;
         case WATER -> 230;
         case CIVILIAN -> 246;
         default -> 262;
      };
      pGuiGraphics.blit(
         VehicleAssemblingScreen.Companion.getTEXTURE(), this.getX() + 3, this.getY() + 3, this.isSelected ? 203 : 221, vOffset, 16, 16, 356, 356
      );
      RenderSystem.depthMask(true);
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableBlend();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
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
      if (this.isHovered()) {
         pGuiGraphics.renderTooltip(
            MinecraftUtil.getMc().font, (Component)Component.translatable("tips.superbwarfare.category." + this.category.typeName), mouseX, mouseY
         );
      }
   }

   private static final ShaderInstance renderWidget$lambda$0() {
      return GameRenderer.getPositionTexShader();
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[VehicleAssemblingRecipe.Category.values().length];

         try {
            var0[VehicleAssemblingRecipe.Category.LAND.ordinal()] = 1;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[VehicleAssemblingRecipe.Category.DEFENSE.ordinal()] = 2;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[VehicleAssemblingRecipe.Category.AIRCRAFT.ordinal()] = 3;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[VehicleAssemblingRecipe.Category.WATER.ordinal()] = 4;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleAssemblingRecipe.Category.CIVILIAN.ordinal()] = 5;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
