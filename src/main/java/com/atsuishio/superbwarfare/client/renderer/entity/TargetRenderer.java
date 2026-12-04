package com.atsuishio.superbwarfare.client.renderer.entity;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.animation.entity.TargetAnimationInstance;
import com.atsuishio.superbwarfare.entity.living.TargetEntity;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockBone;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockModel;
import com.maydaymemory.mae.basic.ArrayPoseBuilder;
import com.maydaymemory.mae.basic.BoneTransformFactory;
import com.maydaymemory.mae.basic.PoseBuilder;
import com.maydaymemory.mae.basic.ZYXBoneTransformFactory;
import com.maydaymemory.mae.blend.EulerAdditiveBlender;
import com.maydaymemory.mae.blend.SimpleEulerAdditiveBlender;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class TargetRenderer extends EntityRenderer<TargetEntity> {
   @NotNull
   public static final TargetRenderer.Companion Companion = new TargetRenderer.Companion(null);
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/bedrock/entity/target.png");
   @NotNull
   private static final ResourceLocation TEXTURE_E = Mod.Companion.loc("textures/bedrock/entity/target_e.png");
   @NotNull
   private static final EulerAdditiveBlender BLENDER = (EulerAdditiveBlender)(
      new SimpleEulerAdditiveBlender((BoneTransformFactory)(new ZYXBoneTransformFactory()), TargetRenderer::BLENDER$lambda$0)
   );

   public TargetRenderer(@NotNull Context renderManager) {
      super(renderManager);
      Intrinsics.checkNotNullParameter(renderManager, "renderManager");
   }

   @NotNull
   public ResourceLocation getTextureLocation(@NotNull TargetEntity pEntity) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      return TEXTURE;
   }

   public void render(
      @NotNull TargetEntity entity, float entityYaw, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight
   ) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      BedrockModel var10000 = BedrockModelLoader.getModel((ResourceLocation)BedrockModelLoader.INSTANCE.getTARGET_MA().getFirst());
      if (var10000 != null) {
         BedrockModel model = var10000;
         TargetAnimationInstance var13 = entity.getAnimationInstance();
         if (var13 != null) {
            TargetAnimationInstance ani = var13;
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getViewYRot(partialTick)));
            RenderType renderType = RenderType.entityTranslucent(this.getTextureLocation(entity));
            VertexConsumer vertexConsumer = buffer.getBuffer(renderType);
            ani.getContext().setPartialTick(partialTick);
            ani.tick();
            model.applyPose(BLENDER.blend(model.getBindPose(), ani.getPose()));
            model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.pack(0.0F, entity.hurtTime > 0 || entity.deathTime > 0));
            poseStack.pushPose();
            BedrockBone bone = model.getBone("ba");
            VertexConsumer boneConsumer = buffer.getBuffer(RenderType.eyes(TEXTURE_E));
            bone.render(poseStack, boneConsumer, packedLight, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
            poseStack.popPose();
         }
      }
   }

   private static final PoseBuilder BLENDER$lambda$0() {
      return (PoseBuilder)(new ArrayPoseBuilder());
   }

   // $VF: synthetic method
   // $VF: bridge method
   public ResourceLocation getTextureLocation(Entity p0) {
      return this.getTextureLocation((TargetEntity)p0);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void render(Entity p0, float p1, float p2, PoseStack p3, MultiBufferSource p4, int p5) {
      this.render((TargetEntity)p0, p1, p2, p3, p4, p5);
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getTEXTURE() {
         return TargetRenderer.TEXTURE;
      }

      @NotNull
      public final ResourceLocation getTEXTURE_E() {
         return TargetRenderer.TEXTURE_E;
      }

      @NotNull
      public final EulerAdditiveBlender getBLENDER() {
         return TargetRenderer.BLENDER;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
