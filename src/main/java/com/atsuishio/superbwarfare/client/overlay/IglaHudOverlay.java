package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.TraceTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public final class IglaHudOverlay extends CommonOverlay {
   @NotNull
   public static final IglaHudOverlay INSTANCE = new IglaHudOverlay();
   @NotNull
   private static final ResourceLocation FRAME = Mod.Companion.loc("textures/overlay/frame/frame_diamond.png");
   @NotNull
   private static final ResourceLocation PART_1 = Mod.Companion.loc("textures/overlay/igla_9k38/part_1.png");
   @NotNull
   private static final ResourceLocation PART_2 = Mod.Companion.loc("textures/overlay/igla_9k38/part_2.png");
   @NotNull
   private static final ResourceLocation PART_3 = Mod.Companion.loc("textures/overlay/igla_9k38/part_3.png");
   @NotNull
   private static final ResourceLocation PART_4 = Mod.Companion.loc("textures/overlay/igla_9k38/part_4.png");
   @NotNull
   private static final ResourceLocation HOLD = Mod.Companion.loc("textures/overlay/igla_9k38/hold.png");
   @NotNull
   private static final ResourceLocation SHOOT = Mod.Companion.loc("textures/overlay/igla_9k38/shoot.png");
   @NotNull
   private static final ResourceLocation IGLA_SCOPE = Mod.Companion.loc("textures/overlay/igla_9k38/igla_scope.png");
   private static float scopeScale = 1.0F;
   private static float lerpSeeking = 1.0F;

   private IglaHudOverlay() {
      super("igla_9k38_hud");
   }

   @Override
   public boolean shouldRender() {
      return super.shouldRender() && !ClientEventHandler.isEditing;
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "this");
      PoseStack poseStack = $this$render.getGuiGraphics().pose();
      ItemStack stack = $this$render.getPlayer().getMainHandItem();
      Entity vehicle = $this$render.getPlayer().getVehicle();
      if (!(vehicle instanceof VehicleEntity) || !((VehicleEntity)vehicle).banHand((LivingEntity)$this$render.getPlayer())) {
         if (stack.getItem() == ModItems.IGLA_9K38.get() && ClientEventHandler.zoomPos > 0.83 && $this$render.isFirstPerson() && ClientEventHandler.zoom) {
            GunData.Companion var10000 = GunData.Companion;
            Intrinsics.checkNotNull(stack);
            GunData data = GunData.Companion.from$default(var10000, stack, null, 2, null);
            poseStack.pushPose();
            float moveX = (float)(
               -32 * ClientEventHandler.turnRot[1]
                  - ($this$render.getPlayer().isSprinting() ? 100 : 67) * ClientEventHandler.movePosX
                  + 3 * ClientEventHandler.cameraRot[2]
            );
            float moveY = (float)(
               -32 * ClientEventHandler.turnRot[0]
                  + 100 * (float)ClientEventHandler.velocityY
                  - ($this$render.getPlayer().isSprinting() ? 100 : 67) * ClientEventHandler.movePosY
                  - 12 * ClientEventHandler.boltMove
                  + 3 * ClientEventHandler.cameraRot[1]
            );
            scopeScale = (float)Mth.lerp(0.5F * $this$render.getDeltaFrame(), scopeScale, 1.35F + 0.2F * ClientEventHandler.boltMove);
            float f = Math.min($this$render.getScreenWidth(), $this$render.getScreenHeight());
            float f1 = Math.min($this$render.getScreenWidth() / f, $this$render.getScreenHeight() / f) * scopeScale;
            float i = Mth.floor(f * f1);
            float j = Mth.floor(f * f1);
            Vec3 var26 = $this$render.getCamera().getPosition().add(new Vec3($this$render.getCamera().getLookVector()));
            Intrinsics.checkNotNullExpressionValue(var26, "add(...)");
            Vec3 pCross = VectorToolKt.worldToScreen(var26);
            float x0 = (float)pCross.x + 4 * moveX;
            float y0 = (float)pCross.y + 4 * moveY;
            BlockPos blockPos = $this$render.getPlayer().blockPosition();
            int combinedLightLevel = $this$render.getPlayer().level().getMaxLocalRawBrightness(blockPos);
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.setShader(IglaHudOverlay::render$lambda$0);
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
            RenderSystem.setShaderColor((float)combinedLightLevel / 15, (float)combinedLightLevel / 15, (float)combinedLightLevel / 15, 1.0F);
            RenderHelper.preciseBlit($this$render.getGuiGraphics(), IGLA_SCOPE, x0 - 1.5F * i, y0 - 1.5F * j, 0.0F, 0.0F, 3 * i, 3 * j, 3 * i, 3 * j);
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.setShader(IglaHudOverlay::render$lambda$1);
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            Entity decoy = TraceTool.findLookDecoy(
               (Player)$this$render.getPlayer(), $this$render.getCameraPos(), $this$render.getPlayer().getViewVector($this$render.getDeltaFrame()), 512.0
            );
            int cx = $this$render.getScreenWidth() / 2;
            int cy = $this$render.getScreenHeight() / 2;
            var font = Minecraft.getInstance().font;
            String header = "[MANPADS]";
            Entity targetEntity = decoy == null ? (ClientEventHandler.lockOn ? ClientEventHandler.lockingEntity : ClientEventHandler.seekingEntity) : null;
            int seekTotal = Math.max(1, data.get(GunProp.SEEK_TIME).intValue());
            int seekingTime = ClientEventHandler.seekingTime;

            if (targetEntity == null) {
               String msg = header + " SEEKING...";
               int w = font.width(msg);
               $this$render.getGuiGraphics().drawString(font, msg, cx - w / 2, cy + 28, 0xFFAAAAAA, true);
            } else {
               String targetName = targetEntity.getDisplayName().getString();
               String distStr = FormatTool.format0D($this$render.getPlayer().distanceTo(targetEntity)) + "m";
               if (seekingTime >= seekTotal && data.ammo.get() > 0) {
                  String msg = header + " LOCKED [" + targetName + "] " + distStr;
                  int w = font.width(msg);
                  $this$render.getGuiGraphics().drawString(font, msg, cx - w / 2, cy + 28, 0xFF33FF55, true);
               } else {
                  int pct = Math.min(100, (int)Math.round((seekingTime * 100.0) / seekTotal));
                  String msg = header + " LOCKING " + pct + "% [" + targetName + "] " + distStr;
                  int w = font.width(msg);
                  $this$render.getGuiGraphics().drawString(font, msg, cx - w / 2, cy + 28, 0xFFFFAA00, true);
               }
            }

            poseStack.popPose();
         } else {
            scopeScale = 1.0F;
         }
      }
   }

   private static final ShaderInstance render$lambda$0() {
      return GameRenderer.getPositionTexShader();
   }

   private static final ShaderInstance render$lambda$1() {
      return GameRenderer.getPositionTexShader();
   }
}
