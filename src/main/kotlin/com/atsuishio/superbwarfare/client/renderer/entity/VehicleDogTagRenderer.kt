package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.SpritePixelHelper
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.PoseStack.Pose
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import org.joml.Matrix3f
import org.joml.Matrix4f
import org.joml.Quaternionf
import software.bernie.geckolib.cache.object.GeoBone
import software.bernie.geckolib.cache.object.GeoCube
import software.bernie.geckolib.core.animatable.model.CoreGeoBone
import software.bernie.geckolib.util.RenderUtils

internal object VehicleDogTagRenderer {
   public fun render(
      poseStack: PoseStack,
      vehicle: VehicleEntity,
      bone: GeoBone,
      bufferSource: MultiBufferSource,
      packedLight: Int,
      vehicleTexture: ResourceLocation
   ) {
      run label67@{
         val icon: java.util.List = vehicle.getDogTagIcon()
         if (DisplayConfig.DOG_TAG_ICON_VISIBLE.get() as java.lang.Boolean) {
            val cube: java.lang.Iterable = icon
            var var27: Boolean
            if (icon is java.util.Collection && (icon as java.util.Collection).isEmpty()) {
               var27 = true
            } else {
               val consumer: java.util.Iterator = cube.iterator()

               while (true) {
                  if (!consumer.hasNext()) {
                     var27 = true
                     break
                  }

                  val `$this$all$ivx`: java.lang.Iterable = consumer.next() as java.util.List
                  if (`$this$all$ivx` is java.util.Collection && (`$this$all$ivx` as java.util.Collection).isEmpty()) {
                     var27 = true
                  } else {
                     run label113@{
                        for (Object element$iv : $this$all$ivx) {
                           if ((`element$iv` as java.lang.Number).shortValue() != -1) {
                              var27 = false
                              return@label113
                           }
                        }

                        var27 = true
                     }
                  }

                  if (!var27) {
                     var27 = false
                     break
                  }
               }
            }

            if (!var27) {
               val var28: java.util.List = bone.getCubes()
               val var29: GeoCube = CollectionsKt.firstOrNull(var28) as GeoCube
               if (var29 == null) {
                  return
               }

               val var22: GeoCube = var29
               poseStack.pushPose()

               try {
                  RenderUtils.translateMatrixToBone(poseStack, bone as CoreGeoBone)
                  RenderUtils.translateToPivotPoint(poseStack, bone as CoreGeoBone)
                  this.rotateAroundBone(poseStack, bone as CoreGeoBone)
                  RenderUtils.scaleMatrixForBone(poseStack, bone as CoreGeoBone)
                  RenderUtils.translateAwayFromPivotPoint(poseStack, bone as CoreGeoBone)
                  poseStack.translate(bone.getPivotX() / 16.toFloat(), bone.getPivotY() / 16.toFloat(), bone.getPivotZ() / 16.toFloat())
                  poseStack.mulPose(Axis.YP.rotationDegrees(180.0F))
                  poseStack.mulPose(Axis.XP.rotationDegrees(90.0F))
                  val var23: Pose = poseStack.last()
                  val var10001: SpritePixelHelper = SpritePixelHelper.INSTANCE
                  val var10003: java.lang.String = vehicle.getUUID().toString()
                  val var24: VertexConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(var10001.getDogTagIcon(icon, var10003)))
                  val var25: Float = var22.size().x.toFloat() / 16
                  val var26: Float = var22.size().y.toFloat() / 16
                  var var10002: Matrix4f = var23.pose()
                  val var33: Matrix3f = var23.normal()
                  this.vertex(var24, var10002, var33, packedLight, -0.5F * var25, -0.5F * var26, 0, 1)
                  var10002 = var23.pose()
                  val var34: Matrix3f = var23.normal()
                  this.vertex(var24, var10002, var34, packedLight, 0.5F * var25, -0.5F * var26, 1, 1)
                  var10002 = var23.pose()
                  val var35: Matrix3f = var23.normal()
                  this.vertex(var24, var10002, var35, packedLight, 0.5F * var25, 0.5F * var26, 1, 0)
                  var10002 = var23.pose()
                  val var36: Matrix3f = var23.normal()
                  this.vertex(var24, var10002, var36, packedLight, -0.5F * var25, 0.5F * var26, 0, 0)
               } catch (var20: java.lang.Throwable) {
                  poseStack.popPose()
               }

               poseStack.popPose()
            }
         }
      }
   }

   private fun rotateAroundBone(poseStack: PoseStack, bone: CoreGeoBone) {
      if (bone.getRotZ() != 0.0F || bone.getRotY() != 0.0F || bone.getRotX() != 0.0F) {
         poseStack.mulPose(Quaternionf().rotationZYX(bone.getRotZ(), bone.getRotY(), bone.getRotX()))
      }
   }

   private fun vertex(consumer: VertexConsumer, pose: Matrix4f, normal: Matrix3f, light: Int, x: Float, z: Float, u: Int, v: Int) {
      consumer.vertex(pose, x, 0.0F, -z)
         .color(255, 255, 255, 255)
         .uv(u.toFloat(), v.toFloat())
         .overlayCoords(OverlayTexture.NO_OVERLAY)
         .uv2(light)
         .normal(normal, 0.0F, 1.0F, 0.0F)
         .endVertex()
   }
}
