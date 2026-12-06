package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModPerks;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public final class HandsomeFrameOverlay extends CommonOverlay {
   @NotNull
   public static final HandsomeFrameOverlay INSTANCE = new HandsomeFrameOverlay();
   @NotNull
   private static final ResourceLocation FRAME = Mod.Companion.loc("textures/overlay/frame/frame.png");
   @NotNull
   private static final ResourceLocation FRAME_WEAK = Mod.Companion.loc("textures/overlay/frame/frame_weak.png");
   @NotNull
   private static final ResourceLocation FRAME_TARGET = Mod.Companion.loc("textures/overlay/frame/frame_target_triangle.png");
   @NotNull
   private static final ResourceLocation FRAME_LOCK = Mod.Companion.loc("textures/overlay/frame/frame_lock.png");

   private HandsomeFrameOverlay() {
      super("handsome_frame");
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "this");
      PoseStack poseStack = $this$render.getGuiGraphics().pose();
      ItemStack stack = $this$render.getPlayer().getMainHandItem();
      if (!ClientEventHandler.isEditing) {
         Entity vehicle = $this$render.getPlayer().getVehicle();
         if (!(vehicle instanceof VehicleEntity) || !((VehicleEntity)vehicle).banHand((LivingEntity)$this$render.getPlayer())) {
            if (stack.getItem() instanceof GunItem && $this$render.isFirstPerson()) {
               GunData.Companion var10000 = GunData.Companion;
               Intrinsics.checkNotNull(stack);
               GunData data = GunData.Companion.from$default(var10000, stack, null, 2, null);
               int level = data.perk.getLevel(ModPerks.INTELLIGENT_CHIP);
               if (level == 0) {
                  return;
               }

               RenderSystem.disableDepthTest();
               RenderSystem.depthMask(false);
               RenderSystem.enableBlend();
               RenderSystem.setShader(HandsomeFrameOverlay::render$lambda$0);
               RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               List allEntities = SeekTool.seekLivingEntitiesThroughWall((Entity)$this$render.getPlayer(), 32 + 8 * (level - 1), 30.0);
               List visibleEntities = SeekTool.seekLivingEntities((Entity)$this$render.getPlayer(), 32 + 8 * (level - 1), 30.0);
               Entity nearestEntity = SeekTool.seekLivingEntity((Entity)$this$render.getPlayer(), 32 + 8 * (level - 1), 30.0);
               Entity targetEntity = ClientEventHandler.lockedEntity;

               for (Entity e : (java.lang.Iterable<Entity>)(allEntities)) {
                  Vec3 pos = new Vec3(
                     Mth.lerp($this$render.getPartialTick(), e.xo, e.getX()),
                     Mth.lerp($this$render.getPartialTick(), e.yo + e.getEyeHeight(), e.getEyeY()),
                     Mth.lerp($this$render.getPartialTick(), e.zo, e.getZ())
                  );
                  Vec3 point = VectorToolKt.worldToScreen(pos);
                  boolean lockOn = e == targetEntity;
                  boolean isNearestEntity = e == nearestEntity;
                  poseStack.pushPose();
                  float x = (float)point.x;
                  float y = (float)point.y;
                  boolean canBeSeen = visibleEntities.contains(e);
                  ResourceLocation icon = lockOn ? FRAME_LOCK : (canBeSeen ? (isNearestEntity ? FRAME_TARGET : FRAME) : FRAME_WEAK);
                  RenderHelper.blit(poseStack, icon, x - 12, y - 12, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F);
                  poseStack.popPose();
               }
            }
         }
      }
   }

   private static final ShaderInstance render$lambda$0() {
      return GameRenderer.getPositionTexShader();
   }
}
