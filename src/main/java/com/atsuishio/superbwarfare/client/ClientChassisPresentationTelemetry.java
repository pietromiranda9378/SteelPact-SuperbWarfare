package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentation;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleTransformSnapshot;
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.WeakHashMap;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4d;
import org.joml.Vector4d;

public final class ClientChassisPresentationTelemetry {
   @NotNull
   public static final ClientChassisPresentationTelemetry INSTANCE = new ClientChassisPresentationTelemetry();
   @NotNull
   private static final WeakHashMap<VehicleEntity, Integer> lastTick = new WeakHashMap<>();

   private ClientChassisPresentationTelemetry() {
   }

   @JvmStatic
   public static final void recordRender(@NotNull VehicleEntity vehicle, @NotNull VehicleChassisPresentation p, float partialTick) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(p, "p");
      if (EliteDiagnostics.isClientEnabled()) {
         Integer var10000 = lastTick.put(vehicle, vehicle.tickCount);
         int attachment = vehicle.tickCount;
         if (var10000 == null || var10000 != attachment) {
            VehicleTransformSnapshot obbOrigin = vehicle.getVehicleAttachmentSnapshot(partialTick).transform("Vehicle");
            Vec3 var12;
            if (obbOrigin != null) {
               Vec3 var10001 = Vec3.ZERO;
               Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
               var12 = obbOrigin.localToWorld(var10001);
            } else {
               var12 = null;
            }

            Vec3 attachmentx = var12;
            OBBInfo var13 = (OBBInfo)CollectionsKt.firstOrNull(vehicle.getObb());
            Vec3 var14;
            if (var13 != null) {
               OBBInfo info = var13;
               int $i$a$_let_ClientChassisPresentationTelemetry$recordRender$obbOrigin$1 = 0;
               Matrix4d transform = vehicle.getTransformFromString(info.getTransform(), partialTick);
               Vector4d v = vehicle.transformPosition(transform, info.getPosition().x, info.getPosition().y, info.getPosition().z);
               var14 = new Vec3(v.x, v.y, v.z);
            } else {
               var14 = null;
            }

            Vec3 obbOriginx = var14;
            Entity var15 = vehicle;
            Object[] var5 = new Object[]{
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
               new Vec3(vehicle.xo, vehicle.yo, vehicle.zo),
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
               attachmentx,
               "obb_origin",
               obbOriginx,
               "camera_origin",
               Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()
            };
            EliteDiagnostics.record(var15, "presentation", "chassis", var5);
         }
      }
   }
}
