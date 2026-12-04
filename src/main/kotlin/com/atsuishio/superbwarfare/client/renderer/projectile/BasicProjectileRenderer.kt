package com.atsuishio.superbwarfare.client.renderer.projectile

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.weapon.FlightRoundClientSample
import com.atsuishio.superbwarfare.api.weapon.FlightRoundSampleStatus
import com.atsuishio.superbwarfare.client.ClientRenderHandler
import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.data.projectile.ProjectileModelScale
import com.atsuishio.superbwarfare.data.projectile.ProjectileModelScales
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.projectile.BasicGeoProjectileEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.resource.BedrockModelLoader
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockBone
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockModel
import com.maydaymemory.mae.basic.ArrayPoseBuilder
import com.maydaymemory.mae.basic.PoseBuilder
import com.maydaymemory.mae.blend.EulerAdditiveBlender
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.math.Axis
import java.util.IdentityHashMap
import java.util.WeakHashMap
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.phys.Vec3

public open class BasicProjectileRenderer<T>(manager: Context) : EntityRenderer<T>(manager) where T : Entity, T : BasicGeoProjectileEntity {
   private final val visualHost: ProjectileVisualRenderHost
   private final val diagnosticSamples: WeakHashMap<Entity, Double>
   private final val textures: IdentityHashMap<EntityType<*>, ResourceLocation>

   init {
      this.visualHost = ProjectileVisualRenderHost(manager)
      this.diagnosticSamples = new WeakHashMap<>()
      this.textures = new IdentityHashMap<>()
   }

   private fun recordRendered(entity: Any, partialTick: Float) {
      if (DIAGNOSTICS && EliteDiagnostics.isClientEnabled()) {
         val renderTick: Double = entity.level().getGameTime().toDouble() + partialTick
         val var10001: java.lang.Double = this.diagnosticSamples.get(entity)
         if (!(renderTick - (var10001 ?: java.lang.Double.NEGATIVE_INFINITY) < 0.25)) {
            this.diagnosticSamples.put(entity, renderTick)
            EliteDiagnostics.record(
               entity,
               "elite_flight",
               "PROJECTILE_RENDERED",
               "render_tick",
               renderTick,
               "partial_tick",
               partialTick,
               "position",
               entity.getPosition(partialTick)
            )
         }
      }
   }

   public open fun getTextureLocation(entity: Any): ResourceLocation {
      val `$this$getOrPut$iv`: java.util.Map = this.textures
      val `key$iv`: Any = entity.getType()
      val `value$iv`: Any = `$this$getOrPut$iv`.get(`key$iv`)
      var var9: Any
      if (`value$iv` == null) {
         var9 = Mod.Companion
         val var10001: java.lang.String = entity.getType().getDescriptionId()
         val var8: Any = var9.loc("textures/bedrock/projectile/${StringsKt.split$default(var10001, new java.lang.String[]{"."}, false, 0, 6, null).get(2)}.png")
         `$this$getOrPut$iv`.put(`key$iv`, var8)
         var9 = (Mod.Companion)var8
      } else {
         var9 = (Mod.Companion)`value$iv`
      }

      return var9 as ResourceLocation
   }

   protected open fun shouldShowName(pEntity: Any): Boolean {
      return false
   }

   public open fun render(entity: Any, yaw: Float, partialTick: Float, poseStack: PoseStack, buffer: MultiBufferSource, packedLight: Int) {
      val sample: FlightRoundClientSample = ClientRenderHandler.projectileRenderSample(entity, partialTick)
      if (!ClientRenderHandler.hideProjectileModel(sample)) {
         val historical: Boolean = sample.getStatus() === FlightRoundSampleStatus.ACTIVE
         val renderAge: Double = if (historical) sample.getSimulationAge() else entity.tickCount
         if (this.visualHost.render(entity, yaw, partialTick, poseStack, buffer, packedLight)) {
            this.recordRendered((T)entity, partialTick)
         } else if (!(renderAge <= (entity as BasicGeoProjectileEntity).getHiddenTicks())) {
            val var10000: BedrockModel = BedrockModelLoader.getModel((entity as BasicGeoProjectileEntity).getModel())
            if (var10000 != null) {
               poseStack.pushPose()
               if (historical) {
                  ClientRenderHandler.transformProjectileModel(poseStack, entity, partialTick, sample)
               }

               poseStack.translate(0.0F, entity.getBbHeight() / 2.toFloat(), 0.0F)
               var var23: Vec3
               if (historical) {
                  var23 = sample.getVelocity().normalize()
               } else {
                  val vertexConsumer: Vec3 = Vec3.directionFromRotation(
                     Mth.lerp(partialTick, entity.xRotO, entity.getXRot()), Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot())
                  )
                  var23 = if (vertexConsumer.lengthSqr() > 1.0E-6) vertexConsumer else null
                  if (var23 == null) {
                     var23 = entity.getLookAngle()
                  }
               }

               val var10001: Axis = Axis.YP
               poseStack.mulPose(var10001.rotationDegrees(VehicleVecUtils.getYRotFromVector(var23).toFloat()))
               poseStack.mulPose(Axis.XP.rotationDegrees(-(VehicleVecUtils.getXRotFromVector(var23).toFloat()) + 180.0F))
               val var24: java.lang.String = EntityType.getKey(entity.getType()).toString()
               val var25: ProjectileModelScale = ProjectileModelScales.forType(var24)
               if (var25 != null) {
                  poseStack.scale(var25.getDiameterScale(), var25.getDiameterScale(), var25.getLengthScale())
               }

               val var18: VertexConsumer = buffer.getBuffer(RenderType.entityTranslucent(this.getTextureLocation((T)entity)))
               if ((entity as BasicGeoProjectileEntity).getAnimationInstance() != null) {
                  val var26: BasicProjectileAnimationInstance = (entity as BasicGeoProjectileEntity).getAnimationInstance()
                  var26.getContext().setPartialTick(partialTick)
                  var26.tick()
                  var10000.applyPose(BLENDER.blend(var10000.getBindPose(), var26.getPose()))
               }

               val var20: BedrockBone = var10000.getBone("flare")
               val var22: Boolean = var20 != null
               if (var20 != null) {
                  var20.visible = false
               }

               var10000.renderToBuffer(poseStack, var18, packedLight, OverlayTexture.NO_OVERLAY)
               this.recordRendered((T)entity, partialTick)
               val texture: ResourceLocation = (entity as BasicGeoProjectileEntity).getEmissiveTexture()
               if (texture != null) {
                  var10000.renderToBuffer(poseStack, buffer.getBuffer(RenderType.eyes(texture)), packedLight, OverlayTexture.NO_OVERLAY)
               }

               if (var22 && renderAge > (entity as BasicGeoProjectileEntity).getFlareHiddenTicks()) {
                  var20.visible = true
                  var20.rotation.rotationZ(2.5F * (Math.random().toFloat() - 0.5F))
                  var20.xScale = (float)((2 * Math.random() - 1) * 0.4F + 1.6)
                  var20.yScale = (float)((2 * Math.random() - 1) * 0.4F + 1.6)
                  var20.zScale = (float)((2 * Math.random() - 1) * 0.4F + 1.6)
                  var20.render(poseStack, buffer.getBuffer(RenderType.eyes(FLARE_TEXTURE)), packedLight, OverlayTexture.NO_OVERLAY)
               }

               poseStack.popPose()
            }
         }
      }
   }

   @JvmStatic
   fun `BLENDER$lambda$3`(): PoseBuilder {
      return (ArrayPoseBuilder()) as PoseBuilder
   }

   public companion object {
      public final val BLENDER: EulerAdditiveBlender
      public final val FLARE_TEXTURE: ResourceLocation
      private final val DIAGNOSTICS: Boolean
   }
}
