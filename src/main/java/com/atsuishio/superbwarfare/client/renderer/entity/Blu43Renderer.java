package com.atsuishio.superbwarfare.client.renderer.entity;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.entity.projectile.Blu43Entity;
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
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class Blu43Renderer extends EntityRenderer<Blu43Entity> {
   @NotNull
   public static final Blu43Renderer.Companion Companion = new Blu43Renderer.Companion(null);
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/bedrock/projectile/blu_43.png");

   public Blu43Renderer(@NotNull Context renderManager) {
      super(renderManager);
      Intrinsics.checkNotNullParameter(renderManager, "renderManager");
   }

   @NotNull
   public ResourceLocation getTextureLocation(@NotNull Blu43Entity pEntity) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      return TEXTURE;
   }

   public void render(
      @NotNull Blu43Entity entityIn, float entityYaw, float pPartialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferIn, int packedLightIn
   ) {
      Intrinsics.checkNotNullParameter(entityIn, "entityIn");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(bufferIn, "bufferIn");
      BedrockModel var10000 = BedrockModelLoader.getModel(BedrockModelLoader.INSTANCE.getBLU_43_MODEL());
      if (var10000 != null) {
         BedrockModel model = var10000;
         poseStack.pushPose();
         poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw + 180.0F));
         RenderType renderType = RenderType.entityTranslucent(this.getTextureLocation(entityIn));
         VertexConsumer vertexConsumer = bufferIn.getBuffer(renderType);
         model.renderToBuffer(poseStack, vertexConsumer, packedLightIn, OverlayTexture.NO_OVERLAY);
         poseStack.popPose();
      }
   }

   // $VF: synthetic method
   // $VF: bridge method
   public ResourceLocation getTextureLocation(Entity p0) {
      return this.getTextureLocation((Blu43Entity)p0);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void render(Entity p0, float p1, float p2, PoseStack p3, MultiBufferSource p4, int p5) {
      this.render((Blu43Entity)p0, p1, p2, p3, p4, p5);
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getTEXTURE() {
         return Blu43Renderer.TEXTURE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
