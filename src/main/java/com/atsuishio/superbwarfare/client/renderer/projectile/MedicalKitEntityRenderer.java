package com.atsuishio.superbwarfare.client.renderer.projectile;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.entity.projectile.MedicalKitEntity;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockModel;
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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class MedicalKitEntityRenderer extends EntityRenderer<MedicalKitEntity> {
   @NotNull
   public static final MedicalKitEntityRenderer.Companion Companion = new MedicalKitEntityRenderer.Companion(null);
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/bedrock/projectile/medical_kit.png");

   public MedicalKitEntityRenderer(@NotNull Context renderManager) {
      super(renderManager);
      Intrinsics.checkNotNullParameter(renderManager, "renderManager");
      super.shadowRadius = 0.0F;
   }

   protected boolean shouldShowName(@NotNull MedicalKitEntity pEntity) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      return false;
   }

   public void render(
      @NotNull MedicalKitEntity entityIn,
      float entityYaw,
      float partialTicks,
      @NotNull PoseStack poseStack,
      @NotNull MultiBufferSource bufferIn,
      int packedLightIn
   ) {
      Intrinsics.checkNotNullParameter(entityIn, "entityIn");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(bufferIn, "bufferIn");
      BedrockModel var10000 = BedrockModelLoader.getModel(BedrockModelLoader.INSTANCE.getMEDICAL_KIT_MODEL());
      if (var10000 != null) {
         BedrockModel model = var10000;
         poseStack.pushPose();
         if (entityIn.getDeltaMovement().lengthSqr() > 0.0) {
            poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw + 180.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, entityIn.xRotO, entityIn.getXRot()) + 90));
         }

         RenderType renderType = RenderType.entityTranslucent(this.getTextureLocation(entityIn));
         VertexConsumer vertexConsumer = bufferIn.getBuffer(renderType);
         model.renderToBuffer(poseStack, vertexConsumer, packedLightIn, OverlayTexture.NO_OVERLAY);
         poseStack.popPose();
      }
   }

   @NotNull
   public ResourceLocation getTextureLocation(@NotNull MedicalKitEntity pEntity) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      return TEXTURE;
   }

   // $VF: synthetic method
   // $VF: bridge method
   public boolean shouldShowName(Entity p0) {
      return this.shouldShowName((MedicalKitEntity)p0);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void render(Entity p0, float p1, float p2, PoseStack p3, MultiBufferSource p4, int p5) {
      this.render((MedicalKitEntity)p0, p1, p2, p3, p4, p5);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public ResourceLocation getTextureLocation(Entity p0) {
      return this.getTextureLocation((MedicalKitEntity)p0);
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getTEXTURE() {
         return MedicalKitEntityRenderer.TEXTURE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
