package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.config.client.DisplayConfig;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public final class StaminaOverlay extends CommonOverlay {
   @NotNull
   public static final StaminaOverlay INSTANCE = new StaminaOverlay();

   private StaminaOverlay() {
      super("stamina");
   }

   @Override
   public boolean shouldRender() {
      return super.shouldRender() && (Boolean)DisplayConfig.STAMINA_HUD.get() && !ClientEventHandler.isEditing;
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "<this>");
      Entity vehicle = $this$render.getPlayer().getVehicle();
      if (!(vehicle instanceof VehicleEntity) || !((VehicleEntity)vehicle).banHand((LivingEntity)$this$render.getPlayer())) {
         if (!(ClientEventHandler.switchTime <= 0.0)) {
            $this$render.getGuiGraphics().pose().pushPose();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.setShader(StaminaOverlay::render$lambda$0);
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
            if (ClientEventHandler.exhaustion) {
               RenderSystem.setShaderColor(1.0F, 0.0F, 0.0F, (float)Mth.clamp(ClientEventHandler.switchTime, 0.0, 1.0));
            } else {
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, (float)Mth.clamp(ClientEventHandler.switchTime, 0.0, 1.0));
            }

            RenderHelper.fill(
               $this$render.getGuiGraphics(),
               RenderType.guiOverlay(),
               (float)$this$render.getScreenWidth() / 2 - 90,
               $this$render.getScreenHeight() - 23,
               (float)$this$render.getScreenWidth() / 2 + 90,
               $this$render.getScreenHeight() - 24,
               -90.0F,
               -16777216
            );
            RenderHelper.fill(
               $this$render.getGuiGraphics(),
               RenderType.guiOverlay(),
               (float)$this$render.getScreenWidth() / 2 - 90,
               $this$render.getScreenHeight() - 23,
               (float)($this$render.getScreenWidth() / 2 + 90 - 1.8 * ClientEventHandler.stamina),
               $this$render.getScreenHeight() - 24,
               -90.0F,
               -1
            );
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            $this$render.getGuiGraphics().pose().popPose();
         }
      }
   }

   private static final ShaderInstance render$lambda$0() {
      return GameRenderer.getPositionTexShader();
   }
}
