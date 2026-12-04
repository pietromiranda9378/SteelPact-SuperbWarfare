package com.atsuishio.superbwarfare.client.renderer.projectile;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.entity.projectile.ClaymoreEntity;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.UUID;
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

public final class ClaymoreRenderer extends EntityRenderer<ClaymoreEntity> {
   @NotNull
   public static final ClaymoreRenderer.Companion Companion = new ClaymoreRenderer.Companion(null);
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/bedrock/projectile/claymore.png");
   @NotNull
   private static final ResourceLocation TEXTURE_ALTER = Mod.Companion.loc("textures/bedrock/projectile/claymore_alter.png");

   public ClaymoreRenderer(@NotNull Context renderManager) {
      super(renderManager);
      Intrinsics.checkNotNullParameter(renderManager, "renderManager");
      super.shadowRadius = 0.0F;
   }

   public void render(
      @NotNull ClaymoreEntity entityIn,
      float entityYaw,
      float partialTicks,
      @NotNull PoseStack poseStack,
      @NotNull MultiBufferSource bufferIn,
      int packedLightIn
   ) {
      Intrinsics.checkNotNullParameter(entityIn, "entityIn");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(bufferIn, "bufferIn");
      BedrockModel var10000 = BedrockModelLoader.getModel(BedrockModelLoader.INSTANCE.getCLAYMORE_MODEL());
      if (var10000 != null) {
         BedrockModel model = var10000;
         poseStack.pushPose();
         poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw + 180.0F));
         poseStack.scale(0.5F, 0.5F, 0.5F);
         RenderType renderType = RenderType.entityTranslucent(this.getTextureLocation(entityIn));
         VertexConsumer vertexConsumer = bufferIn.getBuffer(renderType);
         model.renderToBuffer(poseStack, vertexConsumer, packedLightIn, OverlayTexture.NO_OVERLAY);
         poseStack.popPose();
      }
   }

   public boolean shouldShowName(@NotNull ClaymoreEntity animatable) {
      Intrinsics.checkNotNullParameter(animatable, "animatable");
      return false;
   }

   @NotNull
   public ResourceLocation getTextureLocation(@NotNull ClaymoreEntity pEntity) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      UUID uuid = pEntity.getUUID();
      return uuid.getLeastSignificantBits() % 514 == 0L ? TEXTURE_ALTER : TEXTURE;
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void render(Entity p0, float p1, float p2, PoseStack p3, MultiBufferSource p4, int p5) {
      this.render((ClaymoreEntity)p0, p1, p2, p3, p4, p5);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public boolean shouldShowName(Entity p0) {
      return this.shouldShowName((ClaymoreEntity)p0);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public ResourceLocation getTextureLocation(Entity p0) {
      return this.getTextureLocation((ClaymoreEntity)p0);
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getTEXTURE() {
         return ClaymoreRenderer.TEXTURE;
      }

      @NotNull
      public final ResourceLocation getTEXTURE_ALTER() {
         return ClaymoreRenderer.TEXTURE_ALTER;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
