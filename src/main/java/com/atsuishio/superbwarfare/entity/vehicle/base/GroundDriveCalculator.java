package com.atsuishio.superbwarfare.entity.vehicle.base;

import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.ranges.RangesKt;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Math;

public final class GroundDriveCalculator {
   @NotNull
   public static final GroundDriveCalculator INSTANCE = new GroundDriveCalculator();

   private GroundDriveCalculator() {
   }

   @NotNull
   public final GroundDriveControlResult advanceTrackControls(@NotNull GroundDriveControlInput input) {
      Intrinsics.checkNotNullParameter(input, "input");
      boolean forwardInputDown = input.getControls().getForward();
      boolean backInputDown = input.getControls().getBackward();
      BooleanRef leftInputDown = new BooleanRef();
      leftInputDown.element = input.getControls().getLeft();
      BooleanRef rightInputDown = new BooleanRef();
      rightInputDown.element = input.getControls().getRight();
      boolean sprintInputDown = input.getControls().getSprint();
      boolean upInputDown = input.getControls().getBrake();
      boolean isInFluidType = input.getInFluid();
      float power = input.getPower();
      float deltaRot = input.getRotation();
      int holdTick = input.getHoldTicks();
      double targetSpeed = 0.0;
      float xRot = input.getPitchDegrees();
      float powerAdd = input.getIncrement();
      float powerReduce = input.getDecrement();
      float steeringSpeed = input.getSteeringSpeed();
      float maxForwardSpeedRate = input.getMaxForwardSpeedRate();
      float maxBackwardSpeedRate = input.getMaxBackwardSpeedRate();
      if (!input.getOperationalPower()) {
         forwardInputDown = false;
         backInputDown = false;
         leftInputDown.element = false;
         rightInputDown.element = false;
         power *= 0.95F;
      }

      if (!input.getOccupied()) {
         leftInputDown.element = false;
         rightInputDown.element = false;
         forwardInputDown = false;
         backInputDown = false;
         power = 0.0F;
      }

      float maxPower = sprintInputDown ? 1.25F : (power > 1.0F ? power - 0.002F : 1.0F);
      if (forwardInputDown && !backInputDown) {
         power = Math.min(power + (power < 0.0F ? powerAdd * 2.0F : powerAdd) * (maxPower - Mth.abs(power) / 1.02F), maxPower);
      }

      if (backInputDown) {
         power = Math.max(power - (power > 0.0F ? powerReduce * 4.0F : powerReduce) * (maxPower - Mth.abs(power) / 1.02F), -1.0F);
         if (rightInputDown.element) {
            deltaRot += steeringSpeed * 0.12F * Math.min(++holdTick, 10);
         } else if (leftInputDown.element) {
            holdTick++;
            deltaRot -= steeringSpeed * 0.12F * Math.min(holdTick, 10);
         } else {
            holdTick = 0;
         }
      } else if (rightInputDown.element) {
         holdTick++;
         deltaRot -= steeringSpeed * 0.12F * Math.min(holdTick, 10);
      } else if (leftInputDown.element) {
         deltaRot += steeringSpeed * 0.12F * Math.min(++holdTick, 10);
      } else {
         holdTick = 0;
      }

      targetSpeed = power > 0.0F ? maxForwardSpeedRate * (1 + xRot / 40) : maxBackwardSpeedRate * (1 - xRot / 40);
      if (!forwardInputDown && !backInputDown) {
         power *= 0.96F;
      }

      if (upInputDown) {
         power *= isInFluidType ? 0.97F : (advanceTrackControls$drift(upInputDown, rightInputDown, leftInputDown) ? 0.96F : 0.6F);
      }

      if (rightInputDown.element || leftInputDown.element) {
         power *= 0.995F;
      }

      return new GroundDriveControlResult(
         new GroundDriveControls(forwardInputDown, backInputDown, leftInputDown.element, rightInputDown.element, sprintInputDown, upInputDown),
         power,
         deltaRot,
         holdTick,
         targetSpeed
      );
   }

   @NotNull
   public final GroundDriveControlResult advanceWheelControls(@NotNull GroundDriveControlInput input) {
      Intrinsics.checkNotNullParameter(input, "input");
      boolean forwardInputDown = input.getControls().getForward();
      boolean backInputDown = input.getControls().getBackward();
      BooleanRef leftInputDown = new BooleanRef();
      leftInputDown.element = input.getControls().getLeft();
      BooleanRef rightInputDown = new BooleanRef();
      rightInputDown.element = input.getControls().getRight();
      boolean sprintInputDown = input.getControls().getSprint();
      boolean upInputDown = input.getControls().getBrake();
      boolean isInFluidType = input.getInFluid();
      float power = input.getPower();
      float deltaRot = input.getRotation();
      int holdTick = input.getHoldTicks();
      double targetSpeed = 0.0;
      float xRot = input.getPitchDegrees();
      float powerAdd = input.getIncrement();
      float powerReduce = input.getDecrement();
      float steeringSpeed = input.getSteeringSpeed();
      float maxForwardSpeedRate = input.getMaxForwardSpeedRate();
      float maxBackwardSpeedRate = input.getMaxBackwardSpeedRate();
      if (!input.getOperationalPower()) {
         forwardInputDown = false;
         backInputDown = false;
         leftInputDown.element = false;
         rightInputDown.element = false;
         power *= 0.95F;
         deltaRot *= 0.5F;
      }

      if (!input.getOccupied()) {
         leftInputDown.element = false;
         rightInputDown.element = false;
         forwardInputDown = false;
         backInputDown = false;
         power = 0.0F;
      }

      float maxPower = sprintInputDown ? 1.3F : (power > 1.0F ? power - 0.002F : 1.0F);
      if (forwardInputDown && !backInputDown) {
         power = Math.min(power + (power < 0.0F ? powerAdd * 2.0F : powerAdd) * (maxPower - Mth.abs(power) / 1.02F), maxPower);
      }

      if (backInputDown) {
         power = Math.max(power - (power > 0.0F ? powerReduce * 4.0F : powerReduce) * (maxPower - Mth.abs(power) / 1.02F), -1.0F);
      }

      targetSpeed = power > 0.0F ? maxForwardSpeedRate * (1 + xRot / 40) : maxBackwardSpeedRate * (1 - xRot / 40);
      if (!forwardInputDown && !backInputDown) {
         power *= 0.97F;
      }

      if (upInputDown) {
         power *= isInFluidType ? 0.97F : (advanceWheelControls$drift$0(upInputDown, rightInputDown, leftInputDown) ? 0.93F : 0.6F);
      }

      if (rightInputDown.element || leftInputDown.element) {
         power *= 0.995F;
      }

      return new GroundDriveControlResult(
         new GroundDriveControls(forwardInputDown, backInputDown, leftInputDown.element, rightInputDown.element, sprintInputDown, upInputDown),
         power,
         deltaRot,
         holdTick,
         targetSpeed
      );
   }

   public final float trackRotation(float rotation, double horizontalSpeed) {
      return rotation * (float)Math.max(0.76F - 0.1F * horizontalSpeed, 0.3);
   }

   @NotNull
   public final GroundDriveSteeringResult prepareWheelSteering(@NotNull GroundDriveSteeringInput input) {
      Intrinsics.checkNotNullParameter(input, "input");
      float power = input.getPower();
      float deltaRot = input.getRotation();
      int holdTick = input.getHoldTicks();
      float steeringSpeed = input.getSteeringSpeed();
      boolean leftWheelDamaged = input.getLeftDamaged();
      boolean rightWheelDamaged = input.getRightDamaged();
      boolean mainEngineDamaged = input.getEngineDamaged();
      boolean rightInputDown = input.getControls().getRight();
      boolean leftInputDown = input.getControls().getLeft();
      int i = 0;
      byte var14;
      if (leftWheelDamaged && rightWheelDamaged) {
         power *= 0.93F;
         var14 = 0;
      } else if (leftWheelDamaged) {
         power *= 0.975F;
         var14 = 3;
      } else if (rightWheelDamaged) {
         power *= 0.975F;
         var14 = -3;
      } else {
         var14 = 0;
      }

      if (mainEngineDamaged) {
         power *= 0.875F;
      }

      if (prepareWheelSteering$drift$1(input)) {
         steeringSpeed *= 1.5F;
      }

      if (rightInputDown) {
         deltaRot += steeringSpeed * 0.12F * Math.min(++holdTick, 10);
      } else if (leftInputDown) {
         holdTick++;
         deltaRot -= steeringSpeed * 0.12F * Math.min(holdTick, 10);
      } else {
         holdTick = 0;
      }

      deltaRot *= (float)Math.max(0.78F - 0.25F * input.getHorizontalSpeed(), 0.1);
      return new GroundDriveSteeringResult(power, deltaRot, holdTick, var14);
   }

   @NotNull
   public final GroundDriveFinishResult finishTrack(@NotNull GroundDriveFinishInput input) {
      Intrinsics.checkNotNullParameter(input, "input");
      float leftWheelRot = input.getLeftWheelRot();
      float rightWheelRot = input.getRightWheelRot();
      float leftTrack = input.getLeftTrack();
      float rightTrack = input.getRightTrack();
      float rudderRot = input.getRudderRot();
      float power = input.getPower();
      float yRot = input.getYawDegrees();
      float deltaRot = input.getRotation();
      double wheelRotSpeed = input.getWheelRotSpeed();
      double wheelDifferential = input.getWheelDifferential();
      double trackSpeed = input.getTrackSpeed();
      double trackDifferential = input.getTrackDifferential();
      float leftDrift = input.getLeftDrift();
      float rightDrift = input.getRightDrift();
      double s0 = input.getLongitudinalMotion();
      boolean isInFluidType = input.getInFluid();
      boolean leftWheelDamaged = input.getLeftDamaged();
      boolean rightWheelDamaged = input.getRightDamaged();
      boolean mainEngineDamaged = input.getEngineDamaged();
      leftWheelRot = (float)(leftWheelRot - wheelRotSpeed * s0 * leftDrift + Mth.clamp(wheelDifferential * deltaRot * leftDrift, -5.0, 5.0));
      rightWheelRot = (float)(rightWheelRot - wheelRotSpeed * s0 * rightDrift - Mth.clamp(wheelDifferential * deltaRot * rightDrift, -5.0, 5.0));
      leftTrack = (float)(
         leftTrack - trackSpeed * java.lang.Math.PI * s0 * leftDrift + Mth.clamp(trackDifferential * java.lang.Math.PI * deltaRot * leftDrift, -5.0, 5.0)
      );
      rightTrack = (float)(
         rightTrack - trackSpeed * java.lang.Math.PI * s0 * rightDrift - Mth.clamp(trackDifferential * java.lang.Math.PI * deltaRot * rightDrift, -5.0, 5.0)
      );
      int i = 0;
      byte var32;
      if (leftWheelDamaged && rightWheelDamaged) {
         power *= 0.93F;
         var32 = 0;
      } else if (leftWheelDamaged) {
         power *= 0.975F;
         var32 = 3;
      } else if (rightWheelDamaged) {
         power *= 0.975F;
         var32 = -3;
      } else {
         var32 = 0;
      }

      if (mainEngineDamaged) {
         power *= 0.96F;
      }

      yRot = (float)(yRot - (isInFluidType && !finishTrack$onGround(input) ? 2.5 : 8.0) * deltaRot - var32 * s0);
      return new GroundDriveFinishResult(power, yRot, leftWheelRot, rightWheelRot, leftTrack, rightTrack, rudderRot);
   }

   @NotNull
   public final GroundDriveFinishResult finishWheel(@NotNull GroundDriveFinishInput input) {
      Intrinsics.checkNotNullParameter(input, "input");
      float leftWheelRot = input.getLeftWheelRot();
      float rightWheelRot = input.getRightWheelRot();
      float leftTrack = input.getLeftTrack();
      float rightTrack = input.getRightTrack();
      float rudderRot = input.getRudderRot();
      float power = input.getPower();
      float yRot = input.getYawDegrees();
      float deltaRot = input.getRotation();
      double wheelRotSpeed = input.getWheelRotSpeed();
      double wheelDifferential = input.getWheelDifferential();
      double trackSpeed = input.getTrackSpeed();
      double trackDifferential = input.getTrackDifferential();
      float leftDrift = input.getLeftDrift();
      float rightDrift = input.getRightDrift();
      double s0 = input.getLongitudinalMotion();
      boolean isInFluidType = input.getInFluid();
      boolean leftWheelDamaged = input.getLeftDamaged();
      boolean rightWheelDamaged = input.getRightDamaged();
      boolean mainEngineDamaged = input.getEngineDamaged();
      int i = input.getDamageBias();
      leftWheelRot = (float)(leftWheelRot - wheelRotSpeed * s0 - Mth.clamp(wheelDifferential * deltaRot, -5.0, 5.0) * input.getMotionLength());
      rightWheelRot = (float)(rightWheelRot - wheelRotSpeed * s0 + Mth.clamp(wheelDifferential * deltaRot, -5.0, 5.0) * input.getMotionLength());
      rudderRot = Mth.clamp(rudderRot - deltaRot, -0.8F, 0.8F) * 0.75F;
      double steeringYaw = Math.max((isInFluidType && !finishWheel$onGround$2(input) ? 6 : 12) * input.getHorizontalSpeed(), 0.0)
         * rudderRot
         * (power > 0.0F ? 1 : -1);
      if (finishWheel$onGround$2(input) && !isInFluidType) {
         steeringYaw = 12.0 * s0 * rudderRot;
         steeringYaw = this.limitGroundWheelYaw(steeringYaw, input.getHorizontalSpeed(), input.getGroundDamping(), input.getGravity());
      }

      yRot = (float)(yRot - steeringYaw - i * s0);
      return new GroundDriveFinishResult(power, yRot, leftWheelRot, rightWheelRot, leftTrack, rightTrack, rudderRot);
   }

   public final double limitGroundWheelYaw(double rawYawDegrees, double speed, double groundDamping, double gravity) {
      if (!Double.isInfinite(rawYawDegrees)
         && !Double.isNaN(rawYawDegrees)
         && !Double.isInfinite(speed)
         && !Double.isNaN(speed)
         && !(speed <= 1.0E-4)
         && !Double.isInfinite(groundDamping)
         && !Double.isNaN(groundDamping)
         && !Double.isInfinite(gravity)
         && !Double.isNaN(gravity)
         && !(gravity <= 0.0)) {
         double lateralGrip = RangesKt.coerceIn(1.0 - groundDamping, 0.0, 1.0);
         double yawLimit = java.lang.Math.toDegrees(java.lang.Math.atan2(lateralGrip * gravity, speed));
         return !Double.isInfinite(yawLimit) && !Double.isNaN(yawLimit) ? RangesKt.coerceIn(rawYawDegrees, -yawLimit, yawLimit) : rawYawDegrees;
      } else {
         return rawYawDegrees;
      }
   }

   private static final boolean advanceTrackControls$drift(boolean upInputDown, BooleanRef rightInputDown, BooleanRef leftInputDown) {
      return upInputDown && (rightInputDown.element || leftInputDown.element);
   }

   private static final boolean advanceWheelControls$drift$0(boolean upInputDown, BooleanRef rightInputDown, BooleanRef leftInputDown) {
      return upInputDown && (rightInputDown.element || leftInputDown.element);
   }

   private static final boolean prepareWheelSteering$drift$1(GroundDriveSteeringInput $input) {
      return $input.getControls().getDrifting();
   }

   private static final boolean finishTrack$onGround(GroundDriveFinishInput $input) {
      return $input.getOnGround();
   }

   private static final boolean finishWheel$onGround$2(GroundDriveFinishInput $input) {
      return $input.getOnGround();
   }
}
