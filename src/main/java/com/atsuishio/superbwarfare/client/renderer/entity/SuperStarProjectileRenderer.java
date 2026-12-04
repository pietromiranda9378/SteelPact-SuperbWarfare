package com.atsuishio.superbwarfare.client.renderer.entity;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.entity.projectile.SuperStarProjectileEntity;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public final class SuperStarProjectileRenderer extends EntityRenderer<SuperStarProjectileEntity> {
   @NotNull
   public static final SuperStarProjectileRenderer.Companion Companion = new SuperStarProjectileRenderer.Companion(null);
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/particle/white_star.png");

   public SuperStarProjectileRenderer(@NotNull Context pContext) {
      super(pContext);
      Intrinsics.checkNotNullParameter(pContext, "pContext");
   }

   protected int getBlockLightLevel(@NotNull SuperStarProjectileEntity pEntity, @NotNull BlockPos pPos) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      Intrinsics.checkNotNullParameter(pPos, "pPos");
      return 15;
   }

   public void render(
      @NotNull SuperStarProjectileEntity pEntity,
      float pEntityYaw,
      float pPartialTicks,
      @NotNull PoseStack pMatrixStack,
      @NotNull MultiBufferSource pBuffer,
      int pPackedLight
   ) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      Intrinsics.checkNotNullParameter(pMatrixStack, "pMatrixStack");
      Intrinsics.checkNotNullParameter(pBuffer, "pBuffer");
      pMatrixStack.pushPose();
      pMatrixStack.translate(0.0, Math.min(-0.75 + pEntity.tickCount * 0.05, 0.0), 0.0);
      boolean viewXRot = MinecraftUtil.getMc().gameRenderer.getMainCamera().getXRot() > 0.0F;
      pMatrixStack.mulPose(super.entityRenderDispatcher.cameraOrientation());
      pMatrixStack.mulPose(Axis.XP.rotationDegrees(viewXRot ? -90.0F : 90.0F));
      pMatrixStack.translate(0.0F, -1.0F, 0.0F);
      pMatrixStack.mulPose(Axis.YP.rotationDegrees(pEntity.getLerpTick(pPartialTicks) * (viewXRot ? 18 : -18)));
      Pose lastPose = pMatrixStack.last();
      Matrix4f pose = lastPose.pose();
      Matrix3f normal = lastPose.normal();
      VertexConsumer consumer = pBuffer.getBuffer(RenderType.entityCutoutNoCull(this.getTextureLocation(pEntity)));
      SuperStarProjectileRenderer.Companion var10000 = Companion;
      Intrinsics.checkNotNull(consumer);
      Intrinsics.checkNotNull(pose);
      Intrinsics.checkNotNull(normal);
      var10000.vertex(consumer, pose, normal, pPackedLight, -0.5F, -0.5F, 0, 1);
      Companion.vertex(consumer, pose, normal, pPackedLight, 0.5F, -0.5F, 1, 1);
      Companion.vertex(consumer, pose, normal, pPackedLight, 0.5F, 0.5F, 1, 0);
      Companion.vertex(consumer, pose, normal, pPackedLight, -0.5F, 0.5F, 0, 0);
      pMatrixStack.popPose();
      super.render((Entity)pEntity, pEntityYaw, pPartialTicks, pMatrixStack, pBuffer, pPackedLight);
   }

   @NotNull
   public ResourceLocation getTextureLocation(@NotNull SuperStarProjectileEntity pEntity) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      return TEXTURE;
   }

   // $VF: synthetic method
   // $VF: bridge method
   public int getBlockLightLevel(Entity p0, BlockPos p1) {
      return this.getBlockLightLevel((SuperStarProjectileEntity)p0, p1);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void render(Entity p0, float p1, float p2, PoseStack p3, MultiBufferSource p4, int p5) {
      this.render((SuperStarProjectileEntity)p0, p1, p2, p3, p4, p5);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public ResourceLocation getTextureLocation(Entity p0) {
      return this.getTextureLocation((SuperStarProjectileEntity)p0);
   }

      public static final class Companion {
      private Companion() {
      }

      private final void vertex(VertexConsumer pConsumer, Matrix4f pPose, Matrix3f pNormal, int pLightmapUV, float pX, float pZ, int pU, int pV) {
         pConsumer.vertex(pPose, pX, 0.0F, pZ)
            .color(255, 255, 0, 255)
            .uv(pU, pV)
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(pLightmapUV)
            .normal(pNormal, 0.0F, 1.0F, 0.0F)
            .endVertex();
      }

      @NotNull
      public final ResourceLocation getTEXTURE() {
         return SuperStarProjectileRenderer.TEXTURE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
