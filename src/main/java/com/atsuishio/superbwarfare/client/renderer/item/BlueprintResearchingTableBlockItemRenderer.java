package com.atsuishio.superbwarfare.client.renderer.item;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.item.blockitem.BlueprintResearchTableBlockItem;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class BlueprintResearchingTableBlockItemRenderer extends BlockEntityWithoutLevelRenderer {
   @NotNull
   public static final BlueprintResearchingTableBlockItemRenderer.Companion Companion = new BlueprintResearchingTableBlockItemRenderer.Companion(null);
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/bedrock/block/blueprint_research_table.png");

   public BlueprintResearchingTableBlockItemRenderer(@NotNull BlockEntityRenderDispatcher dispatcher, @NotNull EntityModelSet set) {
      Intrinsics.checkNotNullParameter(dispatcher, "dispatcher");
      Intrinsics.checkNotNullParameter(set, "set");
      super(dispatcher, set);
   }

   public void renderByItem(
      @NotNull ItemStack stack,
      @NotNull ItemDisplayContext displayContext,
      @NotNull PoseStack poseStack,
      @NotNull MultiBufferSource buffer,
      int packedLight,
      int packedOverlay
   ) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(displayContext, "displayContext");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      if (stack.getItem() instanceof BlueprintResearchTableBlockItem) {
         BedrockModel var10000 = BedrockModelLoader.getModel(BedrockModelLoader.INSTANCE.getBLUEPRINT_RESEARCH_TABLE_MODEL());
         if (var10000 != null) {
            BedrockModel model = var10000;
            poseStack.pushPose();
            poseStack.translate(0.5F, 0.15F, 0.5F);
            if (displayContext == ItemDisplayContext.GUI) {
               poseStack.scale(0.365F, 0.365F, 0.365F);
               poseStack.translate(-0.3F, 0.0F, 0.5F);
               poseStack.mulPose(Axis.XP.rotationDegrees(30.0F));
               poseStack.mulPose(Axis.YN.rotationDegrees(45.0F));
            } else {
               poseStack.scale(0.35F, 0.35F, 0.35F);
               poseStack.mulPose(Axis.YN.rotationDegrees(180.0F));
               if (displayContext == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || displayContext == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) {
                  poseStack.translate(0.0F, 0.0F, 1.0F);
               }
            }

            model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityCutout(TEXTURE)), packedLight, packedOverlay);
            poseStack.popPose();
         }
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getTEXTURE() {
         return BlueprintResearchingTableBlockItemRenderer.TEXTURE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
