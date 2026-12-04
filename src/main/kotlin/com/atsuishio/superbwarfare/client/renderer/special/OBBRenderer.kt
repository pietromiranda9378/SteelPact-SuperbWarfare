package com.atsuishio.superbwarfare.client.renderer.special

import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.OBB
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import java.util.ArrayList
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4d
import org.joml.Quaterniond
import org.joml.Quaternionf
import org.joml.Vector3d
import org.joml.Vector3dc
import org.joml.Vector4d

public object OBBRenderer {
   public fun render(
      entity: VehicleEntity,
      obbList: MutableList<OBB>,
      poseStack: PoseStack,
      buffer: VertexConsumer,
      red: Float,
      green: Float,
      blue: Float,
      alpha: Float,
      pPartialTicks: Float
   ) {
      if (entity.resolveVehiclePoseProvider() != null && !entity.getFlightStrategyOwnsAttitudeThisTick()) {
         val position: java.lang.Iterable = entity.getObb()
         val center: java.util.Collection = ArrayList()
         var `index$iv$iv$iv`: Int = 0

         for (Object item$iv$iv$iv : $this$mapIndexedNotNull$iv) {
            val var22: Int = `index$iv$iv$iv`++
            if (var22 < 0) {
               CollectionsKt.throwIndexOverflow()
            }

            val info: OBBInfo = `item$iv$iv$iv` as OBBInfo
            var var38: OBB = CollectionsKt.getOrNull(obbList, var22) as OBB
            if (var38 == null) {
               var38 = null
            } else {
               val transform: Matrix4d = entity.getTransformFromString(info.getTransform(), pPartialTicks)
               val world: Vector4d = entity.transformPosition(transform, info.getPosition().x, info.getPosition().y, info.getPosition().z)
               val var10002: Vector3d = Vector3d(world.x, world.y, world.z)
               val var10003: Vector3d = Vector3d(var38.extents() as Vector3dc)
               val var10004: Quaterniond = transform.getNormalizedRotation(Quaterniond())
               var38 = OBB(var10002, var10003, var10004, var38.part)
            }

            if (var38 != null) {
               center.add(var38)
            }
         }
      }

      val var34: Vec3 = entity.getLegacyInterpolatedPosition(pPartialTicks)

      val renderedObbs: java.util.List
      for (OBB obb : renderedObbs) {
         val var36: Vector3d = obb.center
         val var37: Vector3d = obb.extents()
         val rotation: Quaterniond = obb.rotation()
         if (obb.part === OBB.Part.INTERACTIVE) {
            this.renderOBB(
               poseStack,
               buffer,
               var36.x() - var34.x(),
               var36.y() - var34.y(),
               var36.z() - var34.z(),
               rotation,
               var37.x(),
               var37.y(),
               var37.z(),
               1.0F,
               0.8F,
               0.0F,
               1.0F
            )
         } else {
            this.renderOBB(
               poseStack,
               buffer,
               var36.x() - var34.x(),
               var36.y() - var34.y(),
               var36.z() - var34.z(),
               rotation,
               var37.x(),
               var37.y(),
               var37.z(),
               red,
               green,
               blue,
               alpha
            )
         }
      }
   }

   public fun renderOBB(
      poseStack: PoseStack,
      buffer: VertexConsumer,
      centerX: Double,
      centerY: Double,
      centerZ: Double,
      rotation: Quaterniond,
      halfX: Double,
      halfY: Double,
      halfZ: Double,
      red: Float,
      green: Float,
      blue: Float,
      alpha: Float
   ) {
      poseStack.pushPose()
      poseStack.translate(centerX, centerY, centerZ)
      poseStack.mulPose(Quaternionf(rotation.x, rotation.y, rotation.z, rotation.w))
      LevelRenderer.renderLineBox(poseStack, buffer, -halfX, -halfY, -halfZ, halfX, halfY, halfZ, red, green, blue, alpha)
      poseStack.popPose()
   }
}
