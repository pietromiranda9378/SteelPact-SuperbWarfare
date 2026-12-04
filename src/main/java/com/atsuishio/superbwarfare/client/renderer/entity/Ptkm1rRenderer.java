package com.atsuishio.superbwarfare.client.renderer.entity;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.animation.entity.Ptkm1rAnimationInstance;
import com.atsuishio.superbwarfare.entity.projectile.Ptkm1rEntity;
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
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class Ptkm1rRenderer extends EntityRenderer<Ptkm1rEntity> {
   @NotNull
   public static final Ptkm1rRenderer.Companion Companion = new Ptkm1rRenderer.Companion(null);
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/bedrock/projectile/ptkm_1r.png");
   @NotNull
   private static final EulerAdditiveBlender BLENDER = (EulerAdditiveBlender)(
      new SimpleEulerAdditiveBlender((BoneTransformFactory)(new ZYXBoneTransformFactory()), Ptkm1rRenderer::BLENDER$lambda$0)
   );

   public Ptkm1rRenderer(@NotNull Context renderManager) {
      Intrinsics.checkNotNullParameter(renderManager, "renderManager");
      super(renderManager);
   }

   protected boolean shouldShowName(@NotNull Ptkm1rEntity pEntity) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      return false;
   }

   @NotNull
   public ResourceLocation getTextureLocation(@NotNull Ptkm1rEntity pEntity) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      return TEXTURE;
   }

   public void render(
      @NotNull Ptkm1rEntity entity, float entityYaw, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight
   ) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      BedrockModel var10000 = BedrockModelLoader.getModel((ResourceLocation)BedrockModelLoader.INSTANCE.getPTKM_1R_MA().getFirst());
      if (var10000 != null) {
         BedrockModel model = var10000;
         Ptkm1rAnimationInstance var13 = entity.getAnimationInstance();
         if (var13 != null) {
            Ptkm1rAnimationInstance ani = var13;
            poseStack.pushPose();
            RenderType renderType = RenderType.entityTranslucent(this.getTextureLocation(entity));
            VertexConsumer vertexConsumer = buffer.getBuffer(renderType);
            ani.getContext().setPartialTick(partialTick);
            ani.tick();
            model.applyPose(BLENDER.blend(model.getBindPose(), ani.getPose()));
            BedrockBone bodyBone = model.getBone("body");
            if (bodyBone != null && bodyBone.rotation != null) {
               bodyBone.rotation.rotationY(-entityYaw * (float) (Math.PI / 180.0));
            }

            BedrockBone zhuBone = model.getBone("zhu2");
            if (zhuBone != null && zhuBone.rotation != null) {
               zhuBone.rotation.rotationX(-0.5F * Mth.lerp(partialTick, entity.xRotO, entity.getXRot()) * (float) (Math.PI / 180.0));
            }

            model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
         }
      }
   }

   private static final PoseBuilder BLENDER$lambda$0() {
      return (PoseBuilder)(new ArrayPoseBuilder());
   }

   // $VF: synthetic method
   // $VF: bridge method
   public boolean shouldShowName(Entity p0) {
      return this.shouldShowName((Ptkm1rEntity)p0);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public ResourceLocation getTextureLocation(Entity p0) {
      return this.getTextureLocation((Ptkm1rEntity)p0);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void render(Entity p0, float p1, float p2, PoseStack p3, MultiBufferSource p4, int p5) {
      this.render((Ptkm1rEntity)p0, p1, p2, p3, p4, p5);
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getTEXTURE() {
         return Ptkm1rRenderer.TEXTURE;
      }

      @NotNull
      public final EulerAdditiveBlender getBLENDER() {
         return Ptkm1rRenderer.BLENDER;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
