package com.atsuishio.superbwarfare.client.renderer.item;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.item.projectile.Tm62Item;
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

public final class Tm62ItemRenderer extends BlockEntityWithoutLevelRenderer {
   @NotNull
   public static final Tm62ItemRenderer.Companion Companion = new Tm62ItemRenderer.Companion(null);
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/bedrock/projectile/tm_62.png");

   public Tm62ItemRenderer(@NotNull BlockEntityRenderDispatcher dispatcher, @NotNull EntityModelSet set) {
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
      if (stack.getItem() instanceof Tm62Item) {
         BedrockModel var10000 = BedrockModelLoader.getModel(BedrockModelLoader.INSTANCE.getTM_62_MODEL());
         if (var10000 != null) {
            BedrockModel model = var10000;
            poseStack.pushPose();
            if (displayContext == ItemDisplayContext.GUI) {
               poseStack.translate(0.45F, 0.45F, 0.0F);
               poseStack.mulPose(Axis.XP.rotationDegrees(55.0F));
               poseStack.mulPose(Axis.YP.rotationDegrees(30.0F));
               poseStack.mulPose(Axis.ZP.rotationDegrees(-35.0F));
               poseStack.scale(1.9F, 1.9F, 1.9F);
            } else if (!displayContext.firstPerson() && displayContext != ItemDisplayContext.GROUND) {
               poseStack.translate(0.5F, 0.35F, 0.35F);
            } else {
               poseStack.translate(0.5F, 0.5F, 0.45F);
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
         return Tm62ItemRenderer.TEXTURE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
