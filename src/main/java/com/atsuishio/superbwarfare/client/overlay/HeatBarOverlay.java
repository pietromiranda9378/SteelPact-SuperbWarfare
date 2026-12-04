package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.client.animation.AnimationCurves;
import com.atsuishio.superbwarfare.client.animation.AnimationTimer;
import com.atsuishio.superbwarfare.config.client.DisplayConfig;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public final class HeatBarOverlay extends CommonOverlay {
   @NotNull
   public static final HeatBarOverlay INSTANCE = new HeatBarOverlay();
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/overlay/heat_bar/heat_bar.png");
   @NotNull
   private static final AnimationTimer ANIMATION_TIMER;

   private HeatBarOverlay() {
      super("heat_bar");
   }

   @Override
   public boolean shouldRender() {
      return super.shouldRender() && (Boolean)DisplayConfig.ENABLE_HEAT_BAR_HUD.get();
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "<this>");
      double heat = 0.0;
      Entity vehicle = $this$render.getPlayer().getVehicle();
      double var10000;
      if (!ClientEventHandler.isEditing
         && $this$render.getPlayer().getMainHandItem().getItem() instanceof GunItem
         && (!(vehicle instanceof VehicleEntity) || !((VehicleEntity)vehicle).banHand((LivingEntity)$this$render.getPlayer()))) {
         GunData.Companion var18 = GunData.Companion;
         ItemStack var10001 = $this$render.getPlayer().getMainHandItem();
         Intrinsics.checkNotNullExpressionValue(var10001, "getMainHandItem(...)");
         var10000 = GunData.Companion.from$default(var18, var10001, null, 2, null).heat.get();
      } else {
         var10000 = 0.0;
      }

      heat = var10000;
      long currentTime = System.currentTimeMillis();
      if (heat <= 0.0) {
         ANIMATION_TIMER.forward(currentTime);
      } else {
         ANIMATION_TIMER.beginForward(currentTime);
      }

      if (!ANIMATION_TIMER.finished(currentTime)) {
         PoseStack poseStack = $this$render.getGuiGraphics().pose();
         poseStack.pushPose();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.enableBlend();
         RenderSystem.setShader(HeatBarOverlay::render$lambda$0);
         RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
         int width = 16;
         int height = 64;
         int i = ($this$render.getScreenWidth() - width) / 2;
         int j = ($this$render.getScreenHeight() - height) / 2;
         int var19 = i + 64;
         Object var21 = DisplayConfig.HEAT_BAR_HUD_X_OFFSET.get();
         Intrinsics.checkNotNullExpressionValue(var21, "get(...)");
         float posX = var19 + ((Number)var21).intValue() + ANIMATION_TIMER.lerp(0.0F, 5.0F, currentTime);
         int var20 = j + 6;
         var21 = DisplayConfig.HEAT_BAR_HUD_Y_OFFSET.get();
         Intrinsics.checkNotNullExpressionValue(var21, "get(...)");
         float posY = var20 + ((Number)var21).intValue();
         float alpha = ANIMATION_TIMER.lerp(1.0F, 0.0F, currentTime);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
         RenderHelper.preciseBlit($this$render.getGuiGraphics(), TEXTURE, posX, posY, 0.0F, 0.0F, 9.25F, 58.25F, width, height);
         float rate = (float)Mth.clamp(heat / 100.0, 0.0, 1.0);
         float barHeight = 56 * rate;
         poseStack.pushPose();
         RenderHelper.blit(
            poseStack,
            TEXTURE,
            posX + 2.5F,
            posY + 1.5F + 56 - barHeight,
            10.5F,
            0.0F,
            2.25F,
            barHeight,
            (float)width,
            (float)height,
            rate >= 0.795F ? this.calculateGradientColor(rate) : 16777215
         );
         poseStack.popPose();
         RenderSystem.depthMask(true);
         RenderSystem.defaultBlendFunc();
         RenderSystem.enableDepthTest();
         RenderSystem.disableBlend();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         poseStack.popPose();
      }
   }

   public final int calculateGradientColor(float rate) {
      float clampedRate = Mth.clamp(rate, 0.795F, 1.0F);
      float normalized = (clampedRate - 0.795F) / 0.20499998F;
      int red = 255;
      int green = (int)(255 * (1 - normalized));
      int blue = (int)(255 * (1 - normalized));
      return red << 16 | green << 8 | blue;
   }

   private static final ShaderInstance render$lambda$0() {
      return GameRenderer.getPositionTexShader();
   }

   static {
      AnimationTimer var10000 = new AnimationTimer(200L).animation(AnimationCurves.EASE_IN_QUART);
      Intrinsics.checkNotNullExpressionValue(var10000, "animation(...)");
      ANIMATION_TIMER = var10000;
   }
}
