package com.atsuishio.superbwarfare.client.renderer.vehicle;

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationFrame;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleOperatorPoseInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class VehicleOperatorPose {
   private static final double MODEL_UNITS_PER_BLOCK = 17.066666666666666;
   private static final double MODEL_ORIGIN_Y = 24.016;

   private VehicleOperatorPose() {
   }

   public static void apply(
      LivingEntity entity,
      VehicleEntity vehicle,
      SeatInfo seat,
      float partialTicks,
      ModelPart body,
      ModelPart head,
      ModelPart hat,
      ModelPart leftArm,
      ModelPart rightArm,
      VehicleOperatorPose.State state
   ) {
      VehicleOperatorPoseInfo policy = seat.getOperatorPose();
      if (policy != null
         && "MachineGunStand".equals(seat.pose)
         && entity instanceof AbstractClientPlayer player
         && !vehicle.isRemoved()
         && !vehicle.isWreck()
         && !policy.getLeftHandAttachment().isBlank()
         && !policy.getRightHandAttachment().isBlank()) {
         int seatIndex = vehicle.getSeatIndex(entity);
         if (seatIndex >= 0 && vehicle.isPassengerWeaponStationWeapon(seatIndex, vehicle.getSelectedWeapon(seatIndex))) {
            float partial = Float.isFinite(partialTicks) ? Mth.clamp(partialTicks, 0.0F, 1.0F) : 0.0F;
            int epoch = vehicle.getAimPresentationEpoch();
            VehicleAimPresentationFrame frame = vehicle.resolveAimPresentationFrame(entity, partial);
            if (frame != null && frame.getPresentationEpoch() == epoch) {
               Vec3 left = frame.getAttachments().point(policy.getLeftHandAttachment(), Vec3.ZERO);
               Vec3 right = frame.getAttachments().point(policy.getRightHandAttachment(), Vec3.ZERO);
               if (left != null && right != null) {
                  double x = Mth.lerp(partial, entity.xo, entity.getX());
                  double y = Mth.lerp(partial, entity.yo, entity.getY());
                  double z = Mth.lerp(partial, entity.zo, entity.getZ());
                  double yaw = Math.toRadians(Mth.rotLerp(partial, entity.yBodyRotO, entity.yBodyRot));
                  double cosine = Math.cos(yaw);
                  double sine = Math.sin(yaw);
                  double lx = left.x - x;
                  double ly = left.y - y;
                  double lz = left.z - z;
                  double rx = right.x - x;
                  double ry = right.y - y;
                  double rz = right.z - z;
                  VehicleOperatorPoseMath.Result result = state.result;
                  double palmOffset = "slim".equals(player.getModelName()) ? 0.5 : 1.0;
                  if (VehicleOperatorPoseMath.solve(
                     (cosine * lx + sine * lz) * 17.066666666666666,
                     24.016 - ly * 17.066666666666666,
                     (sine * lx - cosine * lz) * 17.066666666666666,
                     (cosine * rx + sine * rz) * 17.066666666666666,
                     24.016 - ry * 17.066666666666666,
                     (sine * rx - cosine * rz) * 17.066666666666666,
                     palmOffset,
                     policy.getMaxForwardLeanDegrees(),
                     policy.getMaxBackwardLeanDegrees(),
                     result
                  )) {
                     state.capture(body, 0);
                     state.capture(head, 6);
                     state.capture(hat, 12);
                     state.capture(leftArm, 18);
                     state.capture(rightArm, 24);
                     state.applied = true;
                     body.setPos(0.0F, result.bodyY, result.bodyZ);
                     body.xRot = result.leanRadians;
                     body.yRot = 0.0F;
                     body.zRot = 0.0F;
                     head.setPos(0.0F, result.bodyY, result.bodyZ);
                     hat.setPos(0.0F, result.bodyY, result.bodyZ);
                     leftArm.setPos(5.0F, result.shoulderY, result.shoulderZ);
                     rightArm.setPos(-5.0F, result.shoulderY, result.shoulderZ);
                     leftArm.xRot = result.leftXRot;
                     leftArm.yRot = result.leftYRot;
                     leftArm.zRot = result.leftZRot;
                     rightArm.xRot = result.rightXRot;
                     rightArm.yRot = result.rightYRot;
                     rightArm.zRot = result.rightZRot;
                  }
               }
            }
         }
      }
   }

   public static final class State {
      private final VehicleOperatorPoseMath.Result result = new VehicleOperatorPoseMath.Result();
      private final float[] original = new float[30];
      private boolean applied;

      public void restore(ModelPart body, ModelPart head, ModelPart hat, ModelPart leftArm, ModelPart rightArm) {
         if (this.applied) {
            this.restore(body, 0);
            this.restore(head, 6);
            this.restore(hat, 12);
            this.restore(leftArm, 18);
            this.restore(rightArm, 24);
            this.applied = false;
         }
      }

      private void capture(ModelPart part, int offset) {
         this.original[offset] = part.x;
         this.original[offset + 1] = part.y;
         this.original[offset + 2] = part.z;
         this.original[offset + 3] = part.xRot;
         this.original[offset + 4] = part.yRot;
         this.original[offset + 5] = part.zRot;
      }

      private void restore(ModelPart part, int offset) {
         part.setPos(this.original[offset], this.original[offset + 1], this.original[offset + 2]);
         part.xRot = this.original[offset + 3];
         part.yRot = this.original[offset + 4];
         part.zRot = this.original[offset + 5];
      }
   }
}
