package com.atsuishio.superbwarfare.client.renderer.entity;

import com.atsuishio.superbwarfare.client.model.entity.VehicleAssemblingTableVehicleModel;
import com.atsuishio.superbwarfare.entity.vehicle.VehicleAssemblingTableVehicleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class VehicleAssemblingTableVehicleRenderer extends GeoEntityRenderer<VehicleAssemblingTableVehicleEntity> {
   public VehicleAssemblingTableVehicleRenderer(@NotNull Context renderManager) {
      Intrinsics.checkNotNullParameter(renderManager, "renderManager");
      super(renderManager, new VehicleAssemblingTableVehicleModel());
      super.f_114477_ = 0.5F;
   }

   @NotNull
   public RenderType getRenderType(
      @NotNull VehicleAssemblingTableVehicleEntity animatable, @Nullable ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick
   ) {
      Intrinsics.checkNotNullParameter(animatable, "animatable");
      RenderType var10000 = RenderType.entityTranslucent(this.m_5478_(animatable));
      Intrinsics.checkNotNullExpressionValue(var10000, "entityTranslucent(...)");
      return var10000;
   }

   public void preRender(
      @NotNull PoseStack poseStack,
      @NotNull VehicleAssemblingTableVehicleEntity entity,
      @NotNull BakedGeoModel model,
      @Nullable MultiBufferSource bufferSource,
      @Nullable VertexConsumer buffer,
      boolean isReRender,
      float partialTick,
      int packedLight,
      int packedOverlay,
      float r,
      float g,
      float b,
      float a
   ) {
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(model, "model");
      float scale = 1.0F;
      super.scaleHeight = scale;
      super.scaleWidth = scale;
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, r, g, b, a);
   }

   public void render(
      @NotNull VehicleAssemblingTableVehicleEntity entityIn,
      float entityYaw,
      float partialTicks,
      @NotNull PoseStack poseStack,
      @NotNull MultiBufferSource bufferIn,
      int packedLightIn
   ) {
      Intrinsics.checkNotNullParameter(entityIn, "entityIn");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(bufferIn, "bufferIn");
      poseStack.pushPose();
      poseStack.translate(-0.5, 0.0, 0.5);
      Vec3 root = new Vec3(0.5, 0.5, -0.5);
      poseStack.rotateAround(Axis.YP.rotationDegrees(-entityYaw), (float)root.x, (float)root.y, (float)root.z);
      poseStack.rotateAround(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, entityIn.xRotO, entityIn.getXRot())), (float)root.x, (float)root.y, (float)root.z);
      poseStack.rotateAround(
         Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, entityIn.getPrevRoll(), entityIn.getRoll())), (float)root.x, (float)root.y, (float)root.z
      );
      super.m_7392_(entityIn, entityYaw, partialTicks, poseStack, bufferIn, packedLightIn);
      poseStack.popPose();
   }

   // $VF: synthetic method
   // $VF: bridge method
   public RenderType getRenderType(GeoAnimatable p0, ResourceLocation p1, MultiBufferSource p2, float p3) {
      return this.getRenderType((VehicleAssemblingTableVehicleEntity)p0, p1, p2, p3);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void preRender(
      PoseStack p0,
      Entity p1,
      BakedGeoModel p2,
      MultiBufferSource p3,
      VertexConsumer p4,
      boolean p5,
      float p6,
      int p7,
      int p8,
      float p9,
      float p10,
      float p11,
      float p12
   ) {
      this.preRender(p0, (VehicleAssemblingTableVehicleEntity)p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void preRender(
      PoseStack p0,
      GeoAnimatable p1,
      BakedGeoModel p2,
      MultiBufferSource p3,
      VertexConsumer p4,
      boolean p5,
      float p6,
      int p7,
      int p8,
      float p9,
      float p10,
      float p11,
      float p12
   ) {
      this.preRender(p0, (VehicleAssemblingTableVehicleEntity)p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void m_7392_(Entity p0, float p1, float p2, PoseStack p3, MultiBufferSource p4, int p5) {
      this.render((VehicleAssemblingTableVehicleEntity)p0, p1, p2, p3, p4, p5);
   }
}
