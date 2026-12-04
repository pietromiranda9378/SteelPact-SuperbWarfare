package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.api.aircraft.KinematicCountermeasureState
import com.atsuishio.superbwarfare.client.renderer.ModRenderTypes
import com.atsuishio.superbwarfare.entity.projectile.FlareDecoyEntity
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.PoseStack.Pose
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import org.joml.Matrix3f
import org.joml.Matrix4f

public class FlareDecoyEntityRenderer(pContext: Context) : EntityRenderer(pContext) {
   protected open fun getBlockLightLevel(pEntity: FlareDecoyEntity, pPos: BlockPos): Int {
      return 15
   }

   public open fun render(
      pEntity: FlareDecoyEntity,
      pEntityYaw: Float,
      pPartialTicks: Float,
      pMatrixStack: PoseStack,
      pBuffer: MultiBufferSource,
      pPackedLight: Int
   ) {
      val age: Float = pEntity.tickCount + pPartialTicks
      val brightness: Float = RangesKt.coerceIn(KinematicCountermeasureState.Companion.flareBrightness(pEntity.tickCount).toFloat(), 0.15F, 1.0F)
      val flicker: Float = 0.92F + 0.08F * Math.sin.toFloat()((double)(age * 2.3F + pEntity.getId().toFloat() * 1.7F))
      val renderScale: Float = RangesKt.coerceAtMost(
         Math.max(
            (0.55F + 0.65F * brightness) * flicker,
            Math.sqrt.toFloat()(pEntity.distanceToSqr(this.entityRenderDispatcher.camera.getPosition())) * 0.0085F * brightness
         ),
         14.0F
      )
      pMatrixStack.pushPose()
      pMatrixStack.mulPose(this.entityRenderDispatcher.cameraOrientation())
      pMatrixStack.mulPose(Axis.YP.rotationDegrees(180.0F))
      pMatrixStack.pushPose()
      pMatrixStack.scale(renderScale * 1.55F, renderScale * 1.55F, renderScale * 1.55F)
      val haloPose: Pose = pMatrixStack.last()
      val consumer: VertexConsumer = pBuffer.getBuffer(ModRenderTypes.TAP_FLARE.apply(this.getTextureLocation(pEntity)))
      val haloAlpha: Int = RangesKt.coerceIn((185.0F * brightness * flicker).toInt(), 30, 220)
      var var10000: FlareDecoyEntityRenderer.Companion = Companion
      var var10002: Matrix4f = haloPose.pose()
      var var10003: Matrix3f = haloPose.normal()
      FlareDecoyEntityRenderer.Companion.access$vertex(var10000, consumer, var10002, var10003, 15728880, 0.0F, 0.0F, 0, 1, 255, 195, 95, haloAlpha)
      var10000 = Companion
      var10002 = haloPose.pose()
      var10003 = haloPose.normal()
      FlareDecoyEntityRenderer.Companion.access$vertex(var10000, consumer, var10002, var10003, 15728880, 1.0F, 0.0F, 1, 1, 255, 195, 95, haloAlpha)
      var10000 = Companion
      var10002 = haloPose.pose()
      var10003 = haloPose.normal()
      FlareDecoyEntityRenderer.Companion.access$vertex(var10000, consumer, var10002, var10003, 15728880, 1.0F, 1.0F, 1, 0, 255, 195, 95, haloAlpha)
      var10000 = Companion
      var10002 = haloPose.pose()
      var10003 = haloPose.normal()
      FlareDecoyEntityRenderer.Companion.access$vertex(var10000, consumer, var10002, var10003, 15728880, 0.0F, 1.0F, 0, 0, 255, 195, 95, haloAlpha)
      pMatrixStack.popPose()
      pMatrixStack.scale(renderScale, renderScale, renderScale)
      val lastPose: Pose = pMatrixStack.last()
      val pose: Matrix4f = lastPose.pose()
      val normal: Matrix3f = lastPose.normal()
      val coreAlpha: Int = RangesKt.coerceIn((255.0F * brightness).toInt(), 60, 255)
      var10000 = Companion
      FlareDecoyEntityRenderer.Companion.access$vertex(var10000, consumer, pose, normal, 15728880, 0.0F, 0.0F, 0, 1, 255, 252, 232, coreAlpha)
      FlareDecoyEntityRenderer.Companion.access$vertex(Companion, consumer, pose, normal, 15728880, 1.0F, 0.0F, 1, 1, 255, 252, 232, coreAlpha)
      FlareDecoyEntityRenderer.Companion.access$vertex(Companion, consumer, pose, normal, 15728880, 1.0F, 1.0F, 1, 0, 255, 252, 232, coreAlpha)
      FlareDecoyEntityRenderer.Companion.access$vertex(Companion, consumer, pose, normal, 15728880, 0.0F, 1.0F, 0, 0, 255, 252, 232, coreAlpha)
      pMatrixStack.popPose()
      super.render(pEntity, pEntityYaw, pPartialTicks, pMatrixStack, pBuffer, pPackedLight)
   }

   public open fun getTextureLocation(entity: FlareDecoyEntity): ResourceLocation {
      return TEXTURE
   }

   public companion object {
      public final val TEXTURE: ResourceLocation

      private fun vertex(
         pConsumer: VertexConsumer,
         pPose: Matrix4f,
         pNormal: Matrix3f,
         pLightmapUV: Int,
         pX: Float,
         pY: Float,
         pU: Int,
         pV: Int,
         r: Int = 255,
         g: Int = 255,
         b: Int = 255,
         a: Int = 255
      ) {
         pConsumer.vertex(pPose, pX - 0.5F, pY - 0.5F, 0.0F)
            .color(r, g, b, a)
            .uv(pU.toFloat(), pV.toFloat())
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(pLightmapUV)
            .normal(pNormal, 0.0F, 1.0F, 0.0F)
            .endVertex()
      }
   }
}
