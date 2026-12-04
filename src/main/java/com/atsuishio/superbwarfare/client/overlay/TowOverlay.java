package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.entity.vehicle.SodayoPickUpTowEntity;
import com.atsuishio.superbwarfare.entity.vehicle.TowEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.CameraType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public final class TowOverlay extends CommonOverlay {
   @NotNull
   public static final TowOverlay INSTANCE = new TowOverlay();
   @NotNull
   private static final ResourceLocation SPYGLASS = Mod.Companion.loc("textures/overlay/spyglass/spyglass.png");
   private static float scopeScale = 1.0F;

   private TowOverlay() {
      super("tow");
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "<this>");
      PoseStack poseStack = $this$render.getGuiGraphics().pose();
      Entity vehicle = $this$render.getPlayer().getVehicle();
      if (!(vehicle instanceof TowEntity)
            && (
               !(vehicle instanceof SodayoPickUpTowEntity)
                  || ((SodayoPickUpTowEntity)vehicle).getTurretControllerIndex()
                     != ((SodayoPickUpTowEntity)vehicle).getSeatIndex((Entity)$this$render.getPlayer())
            )
         || !ClientEventHandler.zoomVehicle && $this$render.getMc().options.getCameraType() != CameraType.FIRST_PERSON) {
         scopeScale = 1.0F;
      } else {
         poseStack.pushPose();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.enableBlend();
         RenderSystem.setShader(TowOverlay::render$lambda$0);
         RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         scopeScale = (float)Mth.lerp(0.5F * $this$render.getDeltaFrame(), scopeScale, 1.35F + 0.2F * ClientEventHandler.boltMove);
         float f = Math.min($this$render.getScreenWidth(), $this$render.getScreenHeight());
         float f1 = Math.min($this$render.getScreenWidth() / f, $this$render.getScreenHeight() / f) * scopeScale;
         float i = Mth.floor(f * f1);
         float j = Mth.floor(f * f1);
         float k = ($this$render.getScreenWidth() - i) / 2;
         float l = ($this$render.getScreenHeight() - j) / 2;
         float w = i * 21 / 9;
         RenderHelper.preciseBlit($this$render.getGuiGraphics(), SPYGLASS, k - 2 * w / 7, l, 0.0F, 0.0F, w, j, w, j);
         poseStack.popPose();
      }
   }

   private static final ShaderInstance render$lambda$0() {
      return GameRenderer.getPositionTexShader();
   }
}
