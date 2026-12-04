package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItemKt;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.TraceTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collection;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public final class SpyglassRangeOverlay extends CommonOverlay {
   @NotNull
   public static final SpyglassRangeOverlay INSTANCE = new SpyglassRangeOverlay();
   @NotNull
   private static final ResourceLocation INDICATOR = Mod.Companion.loc("textures/overlay/spyglass/indicator.png");
   @NotNull
   private static final ResourceLocation SPYGLASS = Mod.Companion.loc("textures/overlay/spyglass/spyglass.png");
   private static float scopeScale = 1.0F;
   private static float lerpHoldArtilleryIndicator;

   private SpyglassRangeOverlay() {
      super("spyglass_range");
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "<this>");
      PoseStack poseStack = $this$render.getGuiGraphics().pose();
      ItemStack stack = $this$render.getPlayer().getUseItem();
      if ((
            $this$render.getPlayer().isUsingItem() && $this$render.getPlayer().getUseItem().is((Item)ModItems.ARTILLERY_INDICATOR.get())
               || $this$render.getPlayer().isScoping()
         )
         && $this$render.getMc().options.getCameraType() == CameraType.FIRST_PERSON) {
         if ($this$render.getPlayer().getUseItem().is((Item)ModItems.ARTILLERY_INDICATOR.get())) {
            poseStack.pushPose();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.setShader(SpyglassRangeOverlay::render$lambda$0);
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
            Intrinsics.checkNotNull(stack);
            FiringParametersItem.Parameters parameters = FiringParametersItemKt.getFiringParameters(stack);
            Vec3 pos = parameters.pos().getCenter();
            Intrinsics.checkNotNull(pos);
            Vec3 point = VectorToolKt.worldToScreen(pos);
            if (VectorToolKt.canSee(pos)) {
               float x = (float)point.x;
               float y = (float)point.y;
               RenderHelper.preciseBlit(
                  $this$render.getGuiGraphics(),
                  INDICATOR,
                  Mth.clamp(x - 6, 0.0F, $this$render.getScreenWidth() - 12),
                  Mth.clamp(y - 6, 0.0F, $this$render.getScreenHeight() - 12),
                  0.0F,
                  0.0F,
                  12.0F,
                  12.0F,
                  12.0F,
                  12.0F
               );
            }

            ListTag tags = stack.getOrCreateTag().getList("Cannons", 10);
            int m = 0;

            for (int var16 = ((Collection)tags).size(); m < var16; m++) {
               CompoundTag tag = tags.getCompound(m);
               Level var10000 = $this$render.getPlayer().level();
               Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
               Entity entity = EntityFindUtil.findEntity(var10000, tag.getString("UUID"));
               if (entity != null) {
                  Vec3 posF = VectorTool.lerpGetEntityBoundingBoxCenter(entity, $this$render.getPartialTick());
                  Vec3 pointF = VectorToolKt.worldToScreen(posF);
                  if (VectorToolKt.canSee(posF)) {
                     float xf = (float)pointF.x;
                     float yf = (float)pointF.y;
                     RenderHelper.preciseBlit(
                        $this$render.getGuiGraphics(),
                        IFFOverlay.INSTANCE.getFRIENDLY_ARTILLERY(),
                        Mth.clamp(xf - 6, 0.0F, $this$render.getScreenWidth() - 12),
                        Mth.clamp(yf - 6, 0.0F, $this$render.getScreenHeight() - 12),
                        0.0F,
                        0.0F,
                        12.0F,
                        12.0F,
                        12.0F,
                        12.0F
                     );
                  }
               }
            }

            poseStack.popPose();
            lerpHoldArtilleryIndicator = Mth.lerp($this$render.getPartialTick(), lerpHoldArtilleryIndicator, 0.05F * ClientEventHandler.holdArtilleryIndicator);
            if (lerpHoldArtilleryIndicator > 0.0F) {
               float alpha = Mth.clamp(lerpHoldArtilleryIndicator * 20, 0.0F, 5.0F) * 0.2F;
               GuiGraphics var34 = $this$render.getGuiGraphics();
               float var10001 = $this$render.getScreenWidth() / 2.0F;
               float var10002 = $this$render.getScreenHeight() / 2.0F;
               float[] var32 = new float[]{0.0F, 0.0F, 0.0F, 0.4F * alpha};
               float[] var33 = new float[]{1.0F, 1.0F, 1.0F, 0.8F * alpha};
               RenderHelper.renderCircularRing(var34, var10001, var10002, 0.07F, 0.052F, var32, var33, lerpHoldArtilleryIndicator, true);
            }
         }

         boolean lookAtEntity = false;
         BlockHitResult result = $this$render.getPlayer()
            .level()
            .clip(
               new ClipContext(
                  $this$render.getPlayer().getEyePosition(),
                  $this$render.getPlayer().getEyePosition().add($this$render.getPlayer().getViewVector(1.0F).scale(512.0)),
                  Block.OUTLINE,
                  Fluid.NONE,
                  (Entity)$this$render.getPlayer()
               )
            );
         Vec3 hitPos = result.getLocation();
         double blockRange = $this$render.getPlayer().getEyePosition(1.0F).distanceTo(hitPos);
         double entityRange = 0.0;
         Entity lookingEntity = TraceTool.findLookingEntity((Entity)$this$render.getPlayer(), 520.0);
         if (lookingEntity instanceof VehicleEntity) {
            return;
         }

         if (lookingEntity != null) {
            lookAtEntity = true;
            entityRange = $this$render.getPlayer().distanceTo(lookingEntity);
         }

         if (lookAtEntity) {
            GuiGraphics var35 = $this$render.getGuiGraphics();
            Font var36 = Minecraft.getInstance().font;
            MutableComponent var37 = Component.translatable("tips.superbwarfare.drone.range");
            String var10003 = FormatTool.format1D(entityRange, "M ");
            Intrinsics.checkNotNull(lookingEntity);
            var35.drawString(
               var36,
               (Component)var37.append((Component)Component.literal(var10003 + lookingEntity.getDisplayName().getString())),
               $this$render.getScreenWidth() / 2 + 12,
               $this$render.getScreenHeight() / 2 - 28,
               -1,
               false
            );
         } else if (blockRange > 500.0) {
            $this$render.getGuiGraphics()
               .drawString(
                  Minecraft.getInstance().font,
                  (Component)Component.translatable("tips.superbwarfare.drone.range").append((Component)Component.literal("---M")),
                  $this$render.getScreenWidth() / 2 + 12,
                  $this$render.getScreenHeight() / 2 - 28,
                  -1,
                  false
               );
         } else {
            $this$render.getGuiGraphics()
               .drawString(
                  Minecraft.getInstance().font,
                  (Component)Component.translatable("tips.superbwarfare.drone.range")
                     .append((Component)Component.literal(FormatTool.format1D(blockRange, "M"))),
                  $this$render.getScreenWidth() / 2 + 12,
                  $this$render.getScreenHeight() / 2 - 28,
                  -1,
                  false
               );
         }
      } else {
         scopeScale = 1.0F;
      }
   }

   private static final ShaderInstance render$lambda$0() {
      return GameRenderer.getPositionTexShader();
   }
}
