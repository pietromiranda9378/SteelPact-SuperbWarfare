package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleAssemblingTableVehicleModel
import com.atsuishio.superbwarfare.entity.vehicle.VehicleAssemblingTableVehicleEntity
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import software.bernie.geckolib.cache.object.BakedGeoModel
import software.bernie.geckolib.renderer.GeoEntityRenderer

public class VehicleAssemblingTableVehicleRenderer(renderManager: Context) : GeoEntityRenderer(renderManager, VehicleAssemblingTableVehicleModel()) {
   init {
      this.f_114477_ = 0.5F
   }

   public open fun getRenderType(
      animatable: VehicleAssemblingTableVehicleEntity,
      texture: ResourceLocation?,
      bufferSource: MultiBufferSource?,
      partialTick: Float
   ): RenderType {
      val var10000: RenderType = RenderType.entityTranslucent(this.m_5478_(animatable))
      return var10000
   }

   public open fun preRender(
      poseStack: PoseStack,
      entity: VehicleAssemblingTableVehicleEntity,
      model: BakedGeoModel,
      bufferSource: MultiBufferSource?,
      buffer: VertexConsumer?,
      isReRender: Boolean,
      partialTick: Float,
      packedLight: Int,
      packedOverlay: Int,
      r: Float,
      g: Float,
      b: Float,
      a: Float
   ) {
      this.scaleHeight = 1.0F
      this.scaleWidth = 1.0F
      super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, r, g, b, a)
   }

   public open fun render(
      entityIn: VehicleAssemblingTableVehicleEntity,
      entityYaw: Float,
      partialTicks: Float,
      poseStack: PoseStack,
      bufferIn: MultiBufferSource,
      packedLightIn: Int
   ) {
      poseStack.pushPose()
      poseStack.translate(-0.5, 0.0, 0.5)
      val root: Vec3 = Vec3(0.5, 0.5, -0.5)
      poseStack.rotateAround(Axis.YP.rotationDegrees(-entityYaw), root.x.toFloat(), root.y.toFloat(), root.z.toFloat())
      poseStack.rotateAround(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, entityIn.xRotO, entityIn.getXRot())), root.x.toFloat(), root.y.toFloat(), root.z.toFloat())
      poseStack.rotateAround(
         Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, entityIn.getPrevRoll(), entityIn.getRoll())), root.x.toFloat(), root.y.toFloat(), root.z.toFloat()
      )
      super.m_7392_(entityIn, entityYaw, partialTicks, poseStack, bufferIn, packedLightIn)
      poseStack.popPose()
   }
}
