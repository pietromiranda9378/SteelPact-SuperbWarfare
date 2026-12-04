package com.atsuishio.superbwarfare.client.renderer.entity;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.animation.entity.SenpaiAnimationInstance;
import com.atsuishio.superbwarfare.entity.living.SenpaiEntity;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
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

public final class SenpaiRenderer extends EntityRenderer<SenpaiEntity> {
   @NotNull
   public static final SenpaiRenderer.Companion Companion = new SenpaiRenderer.Companion(null);
   @NotNull
   private static ResourceLocation TEXTURE = Mod.Companion.loc("textures/bedrock/entity/senpai.png");
   @NotNull
   private static final EulerAdditiveBlender BLENDER = (EulerAdditiveBlender)(
      new SimpleEulerAdditiveBlender((BoneTransformFactory)(new ZYXBoneTransformFactory()), SenpaiRenderer::BLENDER$lambda$0)
   );

   public SenpaiRenderer(@NotNull Context renderManager) {
      Intrinsics.checkNotNullParameter(renderManager, "renderManager");
      super(renderManager);
      super.shadowRadius = 0.5F;
   }

   @NotNull
   public ResourceLocation getTextureLocation(@NotNull SenpaiEntity pEntity) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      return TEXTURE;
   }

   public void render(
      @NotNull SenpaiEntity pEntity, float pEntityYaw, float pPartialTick, @NotNull PoseStack pPoseStack, @NotNull MultiBufferSource pBuffer, int pPackedLight
   ) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      Intrinsics.checkNotNullParameter(pPoseStack, "pPoseStack");
      Intrinsics.checkNotNullParameter(pBuffer, "pBuffer");
      BedrockModel var10000 = BedrockModelLoader.getModel((ResourceLocation)BedrockModelLoader.INSTANCE.getSENPAI_MA().getFirst());
      if (var10000 != null) {
         BedrockModel model = var10000;
         SenpaiAnimationInstance var11 = pEntity.getAnimationInstance();
         if (var11 != null) {
            SenpaiAnimationInstance ani = var11;
            pPoseStack.pushPose();
            pPoseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            pPoseStack.mulPose(Axis.YP.rotationDegrees(-pEntity.getViewYRot(pPartialTick)));
            RenderType renderType = RenderType.entityCutout(this.getTextureLocation(pEntity));
            VertexConsumer vertexConsumer = pBuffer.getBuffer(renderType);
            ani.getContext().setPartialTick(pPartialTick);
            ani.tick();
            model.applyPose(BLENDER.blend(model.getBindPose(), ani.getPose()));
            model.renderToBuffer(pPoseStack, vertexConsumer, pPackedLight, OverlayTexture.pack(0.0F, pEntity.hurtTime > 0 || pEntity.deathTime > 0));
            pPoseStack.popPose();
         }
      }
   }

   private static final PoseBuilder BLENDER$lambda$0() {
      return (PoseBuilder)(new ArrayPoseBuilder());
   }

   // $VF: synthetic method
   // $VF: bridge method
   public ResourceLocation getTextureLocation(Entity p0) {
      return this.getTextureLocation((SenpaiEntity)p0);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void render(Entity p0, float p1, float p2, PoseStack p3, MultiBufferSource p4, int p5) {
      this.render((SenpaiEntity)p0, p1, p2, p3, p4, p5);
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getTEXTURE() {
         return SenpaiRenderer.TEXTURE;
      }

      public final void setTEXTURE(@NotNull ResourceLocation var1) {
         Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
         SenpaiRenderer.TEXTURE = <set-?>;
      }

      @NotNull
      public final EulerAdditiveBlender getBLENDER() {
         return SenpaiRenderer.BLENDER;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
