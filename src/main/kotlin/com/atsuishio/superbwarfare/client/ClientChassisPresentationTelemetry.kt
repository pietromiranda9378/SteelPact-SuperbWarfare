package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentation
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleTransformSnapshot
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.WeakHashMap
import net.minecraft.client.Minecraft
import net.minecraft.world.phys.Vec3
import org.joml.Vector4d

public object ClientChassisPresentationTelemetry {
   private final val lastTick: WeakHashMap<VehicleEntity, Int> = WeakHashMap()

   @JvmStatic
   public fun recordRender(vehicle: VehicleEntity, p: VehicleChassisPresentation, partialTick: Float) {
      if (EliteDiagnostics.isClientEnabled()) {
         val var10000: Int = lastTick.put(vehicle, vehicle.tickCount)
         val attachment: Int = vehicle.tickCount
         if (var10000 != null) {
            if (var10000 == attachment) {
               return
            }
         }

         val obbOrigin: VehicleTransformSnapshot = vehicle.getVehicleAttachmentSnapshot(partialTick).transform("Vehicle")
         val var12: Vec3
         if (obbOrigin != null) {
            val var10001: Vec3 = Vec3.ZERO
            var12 = obbOrigin.localToWorld(var10001)
         } else {
            var12 = null
         }

         val var13: OBBInfo = CollectionsKt.firstOrNull(vehicle.getObb()) as OBBInfo
         val var14: Vec3
         if (var13 != null) {
            val v: Vector4d = vehicle.transformPosition(
               vehicle.getTransformFromString(var13.getTransform(), partialTick), var13.getPosition().x, var13.getPosition().y, var13.getPosition().z
            )
            var14 = Vec3(v.x, v.y, v.z)
         } else {
            var14 = null
         }

         EliteDiagnostics.record(
            vehicle,
            "presentation",
            "chassis",
            "partial_tick",
            partialTick,
            "mode",
            p.getMode(),
            "lower_sequence",
            p.getLowerSequence(),
            "upper_sequence",
            p.getUpperSequence(),
            "server_tick",
            p.getPresentationServerTick(),
            "alpha",
            p.getAlpha(),
            "buffer_depth",
            p.getBufferDepth(),
            "entity_position",
            vehicle.position(),
            "old_position",
            Vec3(vehicle.xo, vehicle.yo, vehicle.zo),
            "target_position",
            vehicle.getVehiclePositionTarget(),
            "interpolation_steps",
            vehicle.getVehiclePositionInterpolationSteps(),
            "model_anchor",
            p.getAnchor(),
            "world_y",
            p.getResolvedWorldY(),
            "yaw",
            p.getChassisYawDegrees(),
            "ground_bias",
            p.getPose().getGroundBias(),
            "step_offset",
            p.getPose().getCollisionStepOffset(),
            "step_velocity",
            p.getPose().getCollisionStepVelocity(),
            "horizontal_correction",
            p.getLocalHorizontalCorrection(),
            "y_correction",
            p.getLocalComposedYCorrection(),
            "yaw_correction",
            p.getLocalYawCorrection(),
            "attachment_origin",
            var12,
            "obb_origin",
            var14,
            "camera_origin",
            Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()
         )
      }
   }
}
