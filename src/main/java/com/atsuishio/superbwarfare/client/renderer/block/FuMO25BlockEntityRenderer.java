package com.atsuishio.superbwarfare.client.renderer.block;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.block.entity.FuMO25BlockEntity;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockBone;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionfc;

public final class FuMO25BlockEntityRenderer implements BlockEntityRenderer<FuMO25BlockEntity> {
   @NotNull
   public static final FuMO25BlockEntityRenderer.Companion Companion = new FuMO25BlockEntityRenderer.Companion(null);
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/bedrock/block/fumo_25.png");

   public void render(
      @NotNull FuMO25BlockEntity blockEntity,
      float partialTick,
      @NotNull PoseStack poseStack,
      @NotNull MultiBufferSource buffer,
      int packedLight,
      int packedOverlay
   ) {
      Intrinsics.checkNotNullParameter(blockEntity, "blockEntity");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      BedrockModel var10000 = BedrockModelLoader.getModel(BedrockModelLoader.INSTANCE.getFUMO_25_MODEL());
      if (var10000 != null) {
         BedrockModel model = var10000;
         BedrockBone var9 = model.getBone("rolling");
         if (var9 != null) {
            BedrockBone bone = var9;
            poseStack.pushPose();
            poseStack.translate(0.5, 0.0, 0.5);
            bone.rotation.mul((Quaternionfc)Axis.YN.rotationDegrees(Mth.lerp(partialTick, blockEntity.getTickO(), blockEntity.getTick())));
            model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityTranslucent(TEXTURE)), packedLight, packedOverlay);
            model.applyPose(model.getBindPose());
            poseStack.popPose();
         }
      }
   }

   public int getViewDistance() {
      return 256;
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void render(BlockEntity p0, float p1, PoseStack p2, MultiBufferSource p3, int p4, int p5) {
      this.render((FuMO25BlockEntity)p0, p1, p2, p3, p4, p5);
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getTEXTURE() {
         return FuMO25BlockEntityRenderer.TEXTURE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
