package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel
import com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import java.util.Optional
import kotlin.jvm.functions.Function1
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.phys.Vec3
import org.joml.Matrix3f
import org.joml.Matrix4f
import org.joml.Quaternionf
import org.joml.Quaternionfc
import software.bernie.geckolib.cache.object.BakedGeoModel
import software.bernie.geckolib.cache.object.GeoBone
import software.bernie.geckolib.core.animatable.GeoAnimatable
import software.bernie.geckolib.model.GeoModel
import software.bernie.geckolib.renderer.GeoEntityRenderer

public class TurretWreckRenderer(renderManager: Context) : EntityRenderer(renderManager) {
   private final val visualHost: TurretWreckVisualHost = TurretWreckVisualHost()

   init {
      this.shadowRadius = 1.0F
   }

   public fun renderWreck(
      poseStack: PoseStack,
      wreckEntity: TurretWreckEntity,
      bufferSource: MultiBufferSource,
      partialTick: Float,
      packedLight: Int,
      packedOverlay: Int
   ) {
      val type: Optional = EntityType.byString(wreckEntity.getVehicleName())
      if (!type.isEmpty()) {
         val var10000: Entity = (type.get() as EntityType).create(wreckEntity.level())
         if (var10000 != null) {
            val renderer: EntityRenderer = MinecraftUtil.getMc().getEntityRenderDispatcher().getRenderer(var10000)
            if (var10000 is VehicleEntity && var10000 is GeoAnimatable && renderer is GeoEntityRenderer) {
               val model: GeoModel = (renderer as GeoEntityRenderer).getGeoModel()
               if (model !is VehicleModel) {
                  return
               }

               val var22: ResourceLocation = (model as VehicleModel).getPreciseModelResource(var10000 as VehicleEntity)
               if (var22 == null) {
                  return
               }

               val var23: ResourceLocation = (model as VehicleModel).getPreciseTextureResource(var10000 as VehicleEntity)
               if (var23 == null) {
                  return
               }

               val bakedModel: BakedGeoModel = (model as VehicleModel).getBakedModel(var22)
               val optionalBone: Optional = bakedModel.getBone("turret")
               if (optionalBone.isEmpty()) {
                  return
               }

               bakedModel.getBone("barrel").ifPresent(TurretWreckRenderer::renderWreck$lambda$1)
               bakedModel.getBone("passengerWeaponStationPitch").ifPresent(TurretWreckRenderer::renderWreck$lambda$3)
               bakedModel.getBone("passengerWeaponStationYaw").ifPresent(TurretWreckRenderer::renderWreck$lambda$5)
               (optionalBone.get() as GeoBone).setHidden(false)
               val turretPos: Vec3 = (var10000 as VehicleEntity).getTurretPos()
               poseStack.pushPose()
               if (turretPos != null) {
                  poseStack.translate(turretPos.x, -turretPos.y, turretPos.z)
               }

               val var24: Any = optionalBone.get()
               val tBone: GeoBone = var24 as GeoBone
               val renderType: RenderType = RenderType.entityTranslucent(var23)
               val source: VertexConsumer = bufferSource.getBuffer(renderType)
               (renderer as GeoEntityRenderer).renderCubesOfBone(poseStack, tBone, source, packedLight, packedOverlay, 0.3F, 0.3F, 0.3F, 1.0F)
               (renderer as GeoEntityRenderer)
                  .renderChildBones(
                     poseStack,
                     var10000 as GeoAnimatable,
                     tBone,
                     renderType,
                     bufferSource,
                     source,
                     false,
                     partialTick,
                     packedLight,
                     packedOverlay,
                     0.3F,
                     0.3F,
                     0.3F,
                     1.0F
                  )
               poseStack.popPose()
            }
         }
      }
   }

   public open fun render(
      entityIn: TurretWreckEntity,
      entityYaw: Float,
      partialTicks: Float,
      poseStack: PoseStack,
      bufferIn: MultiBufferSource,
      packedLightIn: Int
   ) {
      poseStack.pushPose()
      poseStack.rotateAround(Quaternionf(entityIn.getQuaternion(partialTicks) as Quaternionfc), 0.0F, 0.6F, 0.0F)
      val visualId: ResourceLocation = ResourceLocation.tryParse(entityIn.getWreckVisualId())
      if (visualId == null
         || !this.visualHost
            .render(TurretWreckVisualContext(visualId, entityIn, poseStack, bufferIn, partialTicks, packedLightIn, OverlayTexture.NO_OVERLAY))) {
         this.renderWreck(poseStack, entityIn, bufferIn, partialTicks, packedLightIn, OverlayTexture.NO_OVERLAY)
      }

      poseStack.popPose()
      if (this.entityRenderDispatcher.shouldRenderHitBoxes() && !entityIn.isInvisible() && !MinecraftUtil.getMc().showOnlyReducedInfo()) {
         val matrix4f: Matrix4f = poseStack.last().pose()
         val matrix3f: Matrix3f = poseStack.last().normal()
         val buffer: VertexConsumer = bufferIn.getBuffer(RenderType.lines())
         val frontVec: Vec3 = entityIn.getFrontVec(partialTicks)
         this.renderAxis(entityIn, matrix3f, matrix4f, frontVec, buffer, 0, 0, 255)
         this.renderAxis(entityIn, matrix3f, matrix4f, entityIn.getUpVec(partialTicks), buffer, 0, 255, 0)
         this.renderAxis(entityIn, matrix3f, matrix4f, entityIn.getRightVec(partialTicks), buffer, 255, 0, 0)
      }
   }

   public open fun getTextureLocation(pEntity: TurretWreckEntity): ResourceLocation {
      return TEXTURE
   }

   public fun renderAxis(entityIn: TurretWreckEntity, matrix3f: Matrix3f, matrix4f: Matrix4f, vec3: Vec3, buffer: VertexConsumer, r: Int, g: Int, b: Int) {
      buffer.vertex(matrix4f, 0.0F, 0.6F, 0.0F).color(r, g, b, 255).normal(matrix3f, vec3.x.toFloat(), vec3.y.toFloat(), vec3.z.toFloat()).endVertex()
      buffer.vertex(matrix4f, (vec3.x * 4.0).toFloat(), (float)(entityIn.getEyeHeight().toDouble() + vec3.y * 4.0), (vec3.z * 4.0).toFloat())
         .color(r, g, b, 255)
         .normal(matrix3f, vec3.x.toFloat(), vec3.y.toFloat(), vec3.z.toFloat())
         .endVertex()
   }

   @JvmStatic
   fun `renderWreck$lambda$0`(`$wreckEntity`: TurretWreckEntity, it: GeoBone): Unit {
      it.setRotX(-`$wreckEntity`.xRotO * (Math.PI / 180.0).toFloat())
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `renderWreck$lambda$1`(`$tmp0`: Function1, p0: Any) {
      `$tmp0`.invoke(p0)
   }

   @JvmStatic
   fun `renderWreck$lambda$2`(it: GeoBone): Unit {
      it.setRotX(0.0F)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `renderWreck$lambda$3`(`$tmp0`: Function1, p0: Any) {
      `$tmp0`.invoke(p0)
   }

   @JvmStatic
   fun `renderWreck$lambda$4`(it: GeoBone): Unit {
      it.setRotY(0.0F)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `renderWreck$lambda$5`(`$tmp0`: Function1, p0: Any) {
      `$tmp0`.invoke(p0)
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
   }
}
