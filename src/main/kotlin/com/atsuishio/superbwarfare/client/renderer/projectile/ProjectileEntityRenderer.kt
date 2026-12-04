package com.atsuishio.superbwarfare.client.renderer.projectile

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.api.projectile.ProjectileTrailProviders
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile
import com.atsuishio.superbwarfare.api.weapon.FlightRoundClientSample
import com.atsuishio.superbwarfare.api.weapon.FlightRoundSampleStatus
import com.atsuishio.superbwarfare.client.ClientRenderHandler
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.resource.BedrockModelLoader
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockModel
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.math.Axis
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3

public class ProjectileEntityRenderer(manager: Context) : EntityRenderer(manager) {
   private final val visualHost: ProjectileVisualRenderHost

   init {
      this.visualHost = ProjectileVisualRenderHost(manager)
   }

   public open fun getTextureLocation(pEntity: ProjectileEntity): ResourceLocation {
      return Mod.Companion.loc("textures/entity/empty.png")
   }

   public open fun shouldRender(pLivingEntity: ProjectileEntity, pCamera: Frustum, pCamX: Double, pCamY: Double, pCamZ: Double): Boolean {
      return true
   }

   public open fun render(entity: ProjectileEntity, entityYaw: Float, partialTick: Float, poseStack: PoseStack, buffer: MultiBufferSource, packedLight: Int) {
      val sample: FlightRoundClientSample = ClientRenderHandler.projectileRenderSample(entity as Entity, partialTick)
      if (!ClientRenderHandler.hideProjectileModel(sample)) {
         val historical: Boolean = sample.getStatus() === FlightRoundSampleStatus.ACTIVE
         val renderMotion: Vec3 = if (historical) sample.getVelocity() else entity.getDeltaMovement()
         val renderAge: Double = if (historical) sample.getSimulationAge() else entity.tickCount
         if (!this.visualHost.render(entity as Entity, entityYaw, partialTick, poseStack, buffer, packedLight)) {
            if (!ProjectileTrailProviders.suppressesNativeLaunchFx(entity as Entity)) {
               val var10000: BedrockModel = BedrockModelLoader.getModel(BedrockModelLoader.INSTANCE.getPROJECTILE_MODEL())
               if (var10000 != null) {
                  label116: {
                     val model: BedrockModel = var10000
                     val var24: LocalPlayer = MinecraftUtil.getLocalPlayer()
                     if (var24 != null) {
                        val var25: Vec3 = var24.getEyePosition()
                        if (var25 != null) {
                           val var26: ResolvedProjectileProfile = ProjectileProfiles.resolve(entity as Entity)
                           val width: Float = 0.3F * (if (var26 != null) var26.getRenderScale() else 1.0F)
                           if (renderAge < 5.0 && (if (historical) sample.getPosition() else entity.getPosition(partialTick)).distanceTo(var25) <= 6.0) {
                              return
                           }

                           val length: Double = 0.7 * renderMotion.length()
                           poseStack.pushPose()

                           try {
                              if (!historical) {
                                 ClientRenderHandler.markBulletRenderVisible(entity, partialTick)
                              }

                              ClientRenderHandler.transformProjectileModel(poseStack, entity as Entity, partialTick, sample)
                              val var10001: Axis = Axis.YP
                              poseStack.mulPose(var10001.rotationDegrees(VehicleVecUtils.getYRotFromVector(renderMotion).toFloat()))
                              poseStack.mulPose(Axis.XP.rotationDegrees(-(VehicleVecUtils.getXRotFromVector(renderMotion).toFloat())))
                              poseStack.scale(width, width, length.toFloat())
                              val var10002: VertexConsumer = buffer.getBuffer(ProjectileEntityRenderer.Companion.access$getRENDER_TYPE(Companion))
                              val var10004: Int = OverlayTexture.NO_OVERLAY
                              val var10005: Any = entity.getEntityData().get(ProjectileEntity.COLOR_R)
                              val var27: Float = (var10005 as java.lang.Number).floatValue()
                              val var10006: Any = entity.getEntityData().get(ProjectileEntity.COLOR_G)
                              val var28: Float = (var10006 as java.lang.Number).floatValue()
                              val var10007: Any = entity.getEntityData().get(ProjectileEntity.COLOR_B)
                              model.renderToBuffer(poseStack, var10002, packedLight, var10004, var27, var28, (var10007 as java.lang.Number).floatValue(), 1.0F)
                           } catch (var22: java.lang.Throwable) {
                              poseStack.popPose()
                           }

                           poseStack.popPose()
                        }
                     }
                  }
               }
            }
         }
      }
   }

   protected open fun getBlockLightLevel(pEntity: ProjectileEntity, pPos: BlockPos): Int {
      return 15
   }

   @JvmStatic
   fun `RENDER_TYPE_delegate$lambda$0`(): RenderType {
      return RenderType.energySwirl(TEXTURE, 15.0F, 15.0F)
   }

   public companion object {
      public final val TEXTURE: ResourceLocation

      private final val RENDER_TYPE: RenderType
         private final get() {
            val var10000: Any = ProjectileEntityRenderer.access$getRENDER_TYPE$delegate$cp().getValue()
            return var10000 as RenderType
         }

   }
}
