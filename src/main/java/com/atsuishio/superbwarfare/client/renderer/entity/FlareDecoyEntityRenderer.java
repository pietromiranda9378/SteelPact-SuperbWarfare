package com.atsuishio.superbwarfare.client.renderer.entity;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.aircraft.KinematicCountermeasureState;
import com.atsuishio.superbwarfare.client.renderer.ModRenderTypes;
import com.atsuishio.superbwarfare.entity.projectile.FlareDecoyEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public final class FlareDecoyEntityRenderer extends EntityRenderer<FlareDecoyEntity> {
   @NotNull
   public static final FlareDecoyEntityRenderer.Companion Companion = new FlareDecoyEntityRenderer.Companion(null);
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/particle/tap_flare.png");

   public FlareDecoyEntityRenderer(@NotNull Context pContext) {
      super(pContext);
      Intrinsics.checkNotNullParameter(pContext, "pContext");
   }

   protected int getBlockLightLevel(@NotNull FlareDecoyEntity pEntity, @NotNull BlockPos pPos) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      Intrinsics.checkNotNullParameter(pPos, "pPos");
      return 15;
   }

   public void render(
      @NotNull FlareDecoyEntity pEntity,
      float pEntityYaw,
      float pPartialTicks,
      @NotNull PoseStack pMatrixStack,
      @NotNull MultiBufferSource pBuffer,
      int pPackedLight
   ) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      Intrinsics.checkNotNullParameter(pMatrixStack, "pMatrixStack");
      Intrinsics.checkNotNullParameter(pBuffer, "pBuffer");
      float age = pEntity.tickCount + pPartialTicks;
      float brightness = RangesKt.coerceIn((float)KinematicCountermeasureState.Companion.flareBrightness(pEntity.tickCount), 0.15F, 1.0F);
      float flicker = 0.92F + 0.08F * (float)Math.sin(age * 2.3F + pEntity.getId() * 1.7F);
      Vec3 camPos = super.entityRenderDispatcher.camera.getPosition();
      float dist = (float)Math.sqrt(pEntity.distanceToSqr(camPos));
      float baseScale = (0.55F + 0.65F * brightness) * flicker;
      float renderScale = RangesKt.coerceAtMost(Math.max(baseScale, dist * 0.0085F * brightness), 14.0F);
      pMatrixStack.pushPose();
      pMatrixStack.mulPose(super.entityRenderDispatcher.cameraOrientation());
      pMatrixStack.mulPose(Axis.YP.rotationDegrees(180.0F));
      pMatrixStack.pushPose();
      float haloScale = renderScale * 1.55F;
      pMatrixStack.scale(haloScale, haloScale, haloScale);
      Pose haloPose = pMatrixStack.last();
      VertexConsumer consumer = pBuffer.getBuffer(ModRenderTypes.TAP_FLARE.apply(this.getTextureLocation(pEntity)));
      int haloAlpha = RangesKt.coerceIn((int)(185.0F * brightness * flicker), 30, 220);
      FlareDecoyEntityRenderer.Companion var10000 = Companion;
      Intrinsics.checkNotNull(consumer);
      Matrix4f var10002 = haloPose.pose();
      Intrinsics.checkNotNullExpressionValue(var10002, "pose(...)");
      Matrix3f var10003 = haloPose.normal();
      Intrinsics.checkNotNullExpressionValue(var10003, "normal(...)");
      var10000.vertex(consumer, var10002, var10003, 15728880, 0.0F, 0.0F, 0, 1, 255, 195, 95, haloAlpha);
      var10000 = Companion;
      var10002 = haloPose.pose();
      Intrinsics.checkNotNullExpressionValue(var10002, "pose(...)");
      var10003 = haloPose.normal();
      Intrinsics.checkNotNullExpressionValue(var10003, "normal(...)");
      var10000.vertex(consumer, var10002, var10003, 15728880, 1.0F, 0.0F, 1, 1, 255, 195, 95, haloAlpha);
      var10000 = Companion;
      var10002 = haloPose.pose();
      Intrinsics.checkNotNullExpressionValue(var10002, "pose(...)");
      var10003 = haloPose.normal();
      Intrinsics.checkNotNullExpressionValue(var10003, "normal(...)");
      var10000.vertex(consumer, var10002, var10003, 15728880, 1.0F, 1.0F, 1, 0, 255, 195, 95, haloAlpha);
      var10000 = Companion;
      var10002 = haloPose.pose();
      Intrinsics.checkNotNullExpressionValue(var10002, "pose(...)");
      var10003 = haloPose.normal();
      Intrinsics.checkNotNullExpressionValue(var10003, "normal(...)");
      var10000.vertex(consumer, var10002, var10003, 15728880, 0.0F, 1.0F, 0, 0, 255, 195, 95, haloAlpha);
      pMatrixStack.popPose();
      pMatrixStack.scale(renderScale, renderScale, renderScale);
      Pose lastPose = pMatrixStack.last();
      Matrix4f pose = lastPose.pose();
      Matrix3f normal = lastPose.normal();
      int coreAlpha = RangesKt.coerceIn((int)(255.0F * brightness), 60, 255);
      var10000 = Companion;
      Intrinsics.checkNotNull(pose);
      Intrinsics.checkNotNull(normal);
      var10000.vertex(consumer, pose, normal, 15728880, 0.0F, 0.0F, 0, 1, 255, 252, 232, coreAlpha);
      Companion.vertex(consumer, pose, normal, 15728880, 1.0F, 0.0F, 1, 1, 255, 252, 232, coreAlpha);
      Companion.vertex(consumer, pose, normal, 15728880, 1.0F, 1.0F, 1, 0, 255, 252, 232, coreAlpha);
      Companion.vertex(consumer, pose, normal, 15728880, 0.0F, 1.0F, 0, 0, 255, 252, 232, coreAlpha);
      pMatrixStack.popPose();
      super.render(pEntity, pEntityYaw, pPartialTicks, pMatrixStack, pBuffer, pPackedLight);
   }

   @NotNull
   public ResourceLocation getTextureLocation(@NotNull FlareDecoyEntity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return TEXTURE;
   }

   // $VF: synthetic method
   // $VF: bridge method
   public int getBlockLightLevel(Entity p0, BlockPos p1) {
      return this.getBlockLightLevel((FlareDecoyEntity)p0, p1);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void render(Entity p0, float p1, float p2, PoseStack p3, MultiBufferSource p4, int p5) {
      this.render((FlareDecoyEntity)p0, p1, p2, p3, p4, p5);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public ResourceLocation getTextureLocation(Entity p0) {
      return this.getTextureLocation((FlareDecoyEntity)p0);
   }

      public static final class Companion {
      private Companion() {
      }

      private final void vertex(
         VertexConsumer pConsumer, Matrix4f pPose, Matrix3f pNormal, int pLightmapUV, float pX, float pY, int pU, int pV, int r, int g, int b, int a
      ) {
         pConsumer.vertex(pPose, pX - 0.5F, pY - 0.5F, 0.0F)
            .color(r, g, b, a)
            .uv(pU, pV)
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(pLightmapUV)
            .normal(pNormal, 0.0F, 1.0F, 0.0F)
            .endVertex();
      }

      // $VF: synthetic method
      static void vertex$default(
         FlareDecoyEntityRenderer.Companion var0,
         VertexConsumer var1,
         Matrix4f var2,
         Matrix3f var3,
         int var4,
         float var5,
         float var6,
         int var7,
         int var8,
         int var9,
         int var10,
         int var11,
         int var12,
         int var13,
         Object var14
      ) {
         if ((var13 & 256) != 0) {
            var9 = 255;
         }

         if ((var13 & 512) != 0) {
            var10 = 255;
         }

         if ((var13 & 1024) != 0) {
            var11 = 255;
         }

         if ((var13 & 2048) != 0) {
            var12 = 255;
         }

         var0.vertex(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12);
      }

      @NotNull
      public final ResourceLocation getTEXTURE() {
         return FlareDecoyEntityRenderer.TEXTURE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
