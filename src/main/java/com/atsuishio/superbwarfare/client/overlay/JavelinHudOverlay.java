package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.TraceTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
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
public final class JavelinHudOverlay extends CommonOverlay {
   @NotNull
   public static final JavelinHudOverlay INSTANCE = new JavelinHudOverlay();
   @NotNull
   private static final ResourceLocation FRAME = Mod.Companion.loc("textures/overlay/frame/frame.png");
   @NotNull
   private static final ResourceLocation FRAME_TARGET = Mod.Companion.loc("textures/overlay/frame/frame_target_triangle.png");
   @NotNull
   private static final ResourceLocation FRAME_LOCK = Mod.Companion.loc("textures/overlay/frame/frame_lock.png");
   @NotNull
   private static final ResourceLocation JAVELIN_HUD = Mod.Companion.loc("textures/overlay/javelin/javelin_hud.png");
   @NotNull
   private static final ResourceLocation TOP = Mod.Companion.loc("textures/overlay/javelin/top.png");
   @NotNull
   private static final ResourceLocation DIR = Mod.Companion.loc("textures/overlay/javelin/dir.png");
   @NotNull
   private static final ResourceLocation MISSILE_GREEN = Mod.Companion.loc("textures/overlay/javelin/missile_green.png");
   @NotNull
   private static final ResourceLocation MISSILE_RED = Mod.Companion.loc("textures/overlay/javelin/missile_red.png");
   @NotNull
   private static final ResourceLocation SEEK = Mod.Companion.loc("textures/overlay/javelin/seek.png");
   private static float scopeScale = 1.0F;

   private JavelinHudOverlay() {
      super("javelin_hud");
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
         if (stack.getItem() == ModItems.JAVELIN.get() && ClientEventHandler.zoomPos > 0.8 && $this$render.isFirstPerson() && ClientEventHandler.zoom) {
            GunData.Companion var10000 = GunData.Companion;
            Intrinsics.checkNotNull(stack);
            GunData data = GunData.Companion.from$default(var10000, stack, null, 2, null);
            poseStack.pushPose();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.setShader(JavelinHudOverlay::render$lambda$0);
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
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
            float k = ($this$render.getScreenWidth() - i) / 2 + moveX;
            float l = ($this$render.getScreenHeight() - j) / 2 + moveY;
            float i1 = k + i;
            float j1 = l + j;
            RenderHelper.preciseBlit($this$render.getGuiGraphics(), JAVELIN_HUD, k, l, 0.0F, 0.0F, i, j, i, j);
            RenderHelper.preciseBlit(
               $this$render.getGuiGraphics(),
               Intrinsics.areEqual(GunData.selectedFireModeInfo$default(data, null, 1, null).name, "Top") ? TOP : DIR,
               k,
               l,
               0.0F,
               0.0F,
               i,
               j,
               i,
               j
            );
            RenderHelper.preciseBlit(
               $this$render.getGuiGraphics(),
               data.hasEnoughAmmoToShoot((Entity)$this$render.getPlayer()) ? MISSILE_GREEN : MISSILE_RED,
               k,
               l,
               0.0F,
               0.0F,
               i,
               j,
               i,
               j
            );
            int decoy = stack.getOrCreateTag().getInt("SeekTime");
            if (2 <= decoy ? decoy < 20 : false) {
               RenderHelper.preciseBlit($this$render.getGuiGraphics(), SEEK, k, l, 0.0F, 0.0F, i, j, i, j);
            }

            $this$render.getGuiGraphics().fill(RenderType.guiOverlay(), 0, (int)l, (int)k + 3, (int)j1, -90, -16777216);
            $this$render.getGuiGraphics().fill(RenderType.guiOverlay(), (int)i1, (int)l, $this$render.getScreenWidth(), (int)j1, -90, -16777216);
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            Entity decoyx = TraceTool.findLookDecoy(
               (Player)$this$render.getPlayer(), $this$render.getCameraPos(), $this$render.getPlayer().getViewVector($this$render.getPartialTick()), 512.0
            );
            if (decoyx == null) {
               Entity targetEntity = ClientEventHandler.lockingEntity;
               List entities = new SeekTool.Builder((Entity)$this$render.getPlayer())
                  .withinRangeSeekWeapon(
                     data.get(GunProp.SEEK_RANGE).doubleValue(),
                     data.get(GunProp.MAX_GUIDED_RANGE).doubleValue(),
                     data.get(GunProp.AFFECTED_BY_STEALTH_TARGET),
                     data.get(GunProp.CAN_GUIDED_BY_RADAR)
                  )
                  .withinAngle(data.get(GunProp.SEEK_ANGLE).doubleValue())
                  .baseFilter()
                  .heightRange(data.get(GunProp.MIN_TARGET_HEIGHT).doubleValue(), data.get(GunProp.MAX_TARGET_HEIGHT).doubleValue())
                  .smokeFilter()
                  .noVehicle()
                  .noClip()
                  .notFriendly()
                  .buildSeekWeapon(data.get(GunProp.CAN_GUIDED_BY_RADAR));
               Entity nearestEntity = ClientEventHandler.nearestEntity;
               if (ClientEventHandler.guideType == 0) {
                  for (Entity e : (java.lang.Iterable<Entity>)(entities)) {
                     Intrinsics.checkNotNull(e);
                     Vec3 pos = VectorTool.lerpGetEntityBoundingBoxCenter(e, $this$render.getPartialTick());
                     Vec3 point = VectorToolKt.worldToScreen(pos);
                     boolean lockOn = ClientEventHandler.lockOn && (targetEntity != null ? e.getId() == targetEntity.getId() : false);
                     boolean nearest = e == nearestEntity;
                     poseStack.pushPose();
                     float x = (float)point.x;
                     float y = (float)point.y;
                     RenderHelper.blit(
                        poseStack, lockOn ? FRAME_LOCK : (nearest ? FRAME_TARGET : FRAME), x - 12, y - 12, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F
                     );
                     poseStack.popPose();
                  }
               } else {
                  Vec3 pos = ClientEventHandler.lockingPos;
                  boolean lockOn = ClientEventHandler.lockOn;
                  if (pos != null) {
                     Vec3 point = VectorToolKt.worldToScreen(pos);
                     if (VectorToolKt.canSee(pos)) {
                        poseStack.pushPose();
                        float x = (float)point.x;
                        float y = (float)point.y;
                        RenderHelper.blit(poseStack, lockOn ? FRAME_LOCK : FRAME_TARGET, x - 12, y - 12, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F);
                        poseStack.popPose();
                     }
                  }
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
}
