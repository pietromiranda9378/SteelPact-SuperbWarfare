package com.atsuishio.superbwarfare.entity.vehicle.base

import kotlin.jvm.internal.Ref.BooleanRef
import net.minecraft.util.Mth
import org.joml.Math

internal object GroundDriveCalculator {
   public fun advanceTrackControls(input: GroundDriveControlInput): GroundDriveControlResult {
      var forwardInputDown: Boolean = input.getControls().getForward()
      var backInputDown: Boolean = input.getControls().getBackward()
      val leftInputDown: BooleanRef = BooleanRef()
      leftInputDown.element = input.getControls().getLeft()
      val rightInputDown: BooleanRef = BooleanRef()
      rightInputDown.element = input.getControls().getRight()
      val sprintInputDown: Boolean = input.getControls().getSprint()
      val upInputDown: Boolean = input.getControls().getBrake()
      val isInFluidType: Boolean = input.getInFluid()
      var power: Float = input.getPower()
      var deltaRot: Float = input.getRotation()
      var holdTick: Int = input.getHoldTicks()
      val xRot: Float = input.getPitchDegrees()
      val powerAdd: Float = input.getIncrement()
      val powerReduce: Float = input.getDecrement()
      val steeringSpeed: Float = input.getSteeringSpeed()
      val maxForwardSpeedRate: Float = input.getMaxForwardSpeedRate()
      val maxBackwardSpeedRate: Float = input.getMaxBackwardSpeedRate()
      if (!input.getOperationalPower()) {
         forwardInputDown = false
         backInputDown = false
         leftInputDown.element = false
         rightInputDown.element = false
         power *= 0.95F
      }

      if (!input.getOccupied()) {
         leftInputDown.element = false
         rightInputDown.element = false
         forwardInputDown = false
         backInputDown = false
         power = 0.0F
      }

      val maxPower: Float = if (sprintInputDown) 1.25F else (if (power > 1.0F) power - 0.002F else 1.0F)
      if (forwardInputDown && !backInputDown) {
         power = Math.min(power + (if (power < 0.0F) powerAdd * 2.0F else powerAdd) * (maxPower - Mth.abs(power) / 1.02F), maxPower)
      }

      if (backInputDown) {
         power = Math.max(power - (if (power > 0.0F) powerReduce * 4.0F else powerReduce) * (maxPower - Mth.abs(power) / 1.02F), -1.0F)
         if (rightInputDown.element) {
            deltaRot += steeringSpeed * 0.12F * Math.min(++holdTick, 10)
         } else if (leftInputDown.element) {
            holdTick++
            deltaRot -= steeringSpeed * 0.12F * Math.min(holdTick, 10)
         } else {
            holdTick = 0
         }
      } else if (rightInputDown.element) {
         holdTick++
         deltaRot -= steeringSpeed * 0.12F * Math.min(holdTick, 10)
      } else if (leftInputDown.element) {
         deltaRot += steeringSpeed * 0.12F * Math.min(++holdTick, 10)
      } else {
         holdTick = 0
      }

      val var22: Double = if (power > 0.0F) maxForwardSpeedRate * (1 + xRot / 40) else maxBackwardSpeedRate * (1 - xRot / 40)
      if (!forwardInputDown && !backInputDown) {
         power *= 0.96F
      }

      if (upInputDown) {
         power *= if (isInFluidType) 0.97F else (if (advanceTrackControls$drift(upInputDown, rightInputDown, leftInputDown)) 0.96F else 0.6F)
      }

      if (rightInputDown.element || leftInputDown.element) {
         power *= 0.995F
      }

      return GroundDriveControlResult(
         GroundDriveControls(forwardInputDown, backInputDown, leftInputDown.element, rightInputDown.element, sprintInputDown, upInputDown),
         power,
         deltaRot,
         holdTick,
         var22
      )
   }

   public fun advanceWheelControls(input: GroundDriveControlInput): GroundDriveControlResult {
      var forwardInputDown: Boolean = input.getControls().getForward()
      var backInputDown: Boolean = input.getControls().getBackward()
      val leftInputDown: BooleanRef = BooleanRef()
      leftInputDown.element = input.getControls().getLeft()
      val rightInputDown: BooleanRef = BooleanRef()
      rightInputDown.element = input.getControls().getRight()
      val sprintInputDown: Boolean = input.getControls().getSprint()
      val upInputDown: Boolean = input.getControls().getBrake()
      val isInFluidType: Boolean = input.getInFluid()
      var power: Float = input.getPower()
      var deltaRot: Float = input.getRotation()
      val holdTick: Int = input.getHoldTicks()
      val xRot: Float = input.getPitchDegrees()
      val powerAdd: Float = input.getIncrement()
      val powerReduce: Float = input.getDecrement()
      val steeringSpeed: Float = input.getSteeringSpeed()
      val maxForwardSpeedRate: Float = input.getMaxForwardSpeedRate()
      val maxBackwardSpeedRate: Float = input.getMaxBackwardSpeedRate()
      if (!input.getOperationalPower()) {
         forwardInputDown = false
         backInputDown = false
         leftInputDown.element = false
         rightInputDown.element = false
         power *= 0.95F
         deltaRot *= 0.5F
      }

      if (!input.getOccupied()) {
         leftInputDown.element = false
         rightInputDown.element = false
         forwardInputDown = false
         backInputDown = false
         power = 0.0F
      }

      val maxPower: Float = if (sprintInputDown) 1.3F else (if (power > 1.0F) power - 0.002F else 1.0F)
      if (forwardInputDown && !backInputDown) {
         power = Math.min(power + (if (power < 0.0F) powerAdd * 2.0F else powerAdd) * (maxPower - Mth.abs(power) / 1.02F), maxPower)
      }

      if (backInputDown) {
         power = Math.max(power - (if (power > 0.0F) powerReduce * 4.0F else powerReduce) * (maxPower - Mth.abs(power) / 1.02F), -1.0F)
      }

      val var21: Double = if (power > 0.0F) maxForwardSpeedRate * (1 + xRot / 40) else maxBackwardSpeedRate * (1 - xRot / 40)
      if (!forwardInputDown && !backInputDown) {
         power *= 0.97F
      }

      if (upInputDown) {
         power *= if (isInFluidType) 0.97F else (if (advanceWheelControls$drift$0(upInputDown, rightInputDown, leftInputDown)) 0.93F else 0.6F)
      }

      if (rightInputDown.element || leftInputDown.element) {
         power *= 0.995F
      }

      return GroundDriveControlResult(
         GroundDriveControls(forwardInputDown, backInputDown, leftInputDown.element, rightInputDown.element, sprintInputDown, upInputDown),
         power,
         deltaRot,
         holdTick,
         var21
      )
   }

   public fun trackRotation(rotation: Float, horizontalSpeed: Double): Float {
      return rotation * Math.max.toFloat()(0.76F.toDouble() - 0.1F.toDouble() * horizontalSpeed, 0.3)
   }

   public fun prepareWheelSteering(input: GroundDriveSteeringInput): GroundDriveSteeringResult {
      var power: Float = input.getPower()
      var deltaRot: Float = input.getRotation()
      var holdTick: Int = input.getHoldTicks()
      var steeringSpeed: Float = input.getSteeringSpeed()
      val leftWheelDamaged: Boolean = input.getLeftDamaged()
      val rightWheelDamaged: Boolean = input.getRightDamaged()
      val mainEngineDamaged: Boolean = input.getEngineDamaged()
      val rightInputDown: Boolean = input.getControls().getRight()
      val leftInputDown: Boolean = input.getControls().getLeft()
      val var14: Byte
      if (leftWheelDamaged && rightWheelDamaged) {
         power *= 0.93F
         var14 = 0
      } else if (leftWheelDamaged) {
         power *= 0.975F
         var14 = 3
      } else if (rightWheelDamaged) {
         power *= 0.975F
         var14 = -3
      } else {
         var14 = 0
      }

      if (mainEngineDamaged) {
         power *= 0.875F
      }

      if (prepareWheelSteering$drift$1(input)) {
         steeringSpeed *= 1.5F
      }

      if (rightInputDown) {
         deltaRot += steeringSpeed * 0.12F * Math.min(++holdTick, 10)
      } else if (leftInputDown) {
         holdTick++
         deltaRot -= steeringSpeed * 0.12F * Math.min(holdTick, 10)
      } else {
         holdTick = 0
      }

      return GroundDriveSteeringResult(power, deltaRot * Math.max.toFloat()(0.78F.toDouble() - 0.25F.toDouble() * input.getHorizontalSpeed(), 0.1), holdTick, var14)
   }

   public fun finishTrack(input: GroundDriveFinishInput): GroundDriveFinishResult {
      var leftWheelRot: Float = input.getLeftWheelRot()
      var rightWheelRot: Float = input.getRightWheelRot()
      var leftTrack: Float = input.getLeftTrack()
      var rightTrack: Float = input.getRightTrack()
      val rudderRot: Float = input.getRudderRot()
      var power: Float = input.getPower()
      val yRot: Float = input.getYawDegrees()
      val deltaRot: Float = input.getRotation()
      val wheelRotSpeed: Double = input.getWheelRotSpeed()
      val wheelDifferential: Double = input.getWheelDifferential()
      val trackSpeed: Double = input.getTrackSpeed()
      val trackDifferential: Double = input.getTrackDifferential()
      val leftDrift: Float = input.getLeftDrift()
      val rightDrift: Float = input.getRightDrift()
      val s0: Double = input.getLongitudinalMotion()
      val isInFluidType: Boolean = input.getInFluid()
      val leftWheelDamaged: Boolean = input.getLeftDamaged()
      val rightWheelDamaged: Boolean = input.getRightDamaged()
      val mainEngineDamaged: Boolean = input.getEngineDamaged()
      leftWheelRot = (float)(leftWheelRot - wheelRotSpeed * s0 * leftDrift + Mth.clamp(wheelDifferential * deltaRot.toDouble() * leftDrift.toDouble(), -5.0, 5.0))
      rightWheelRot = (float)(rightWheelRot - wheelRotSpeed * s0 * rightDrift - Mth.clamp(wheelDifferential * deltaRot.toDouble() * rightDrift.toDouble(), -5.0, 5.0))
      leftTrack = (float)(
         leftTrack
            - trackSpeed * java.lang.Math.PI * s0 * leftDrift
            + Mth.clamp(trackDifferential * java.lang.Math.PI * deltaRot.toDouble() * leftDrift.toDouble(), -5.0, 5.0)
      )
      rightTrack = (float)(
         rightTrack
            - trackSpeed * java.lang.Math.PI * s0 * rightDrift
            - Mth.clamp(trackDifferential * java.lang.Math.PI * deltaRot.toDouble() * rightDrift.toDouble(), -5.0, 5.0)
      )
      val var32: Byte
      if (leftWheelDamaged && rightWheelDamaged) {
         power *= 0.93F
         var32 = 0
      } else if (leftWheelDamaged) {
         power *= 0.975F
         var32 = 3
      } else if (rightWheelDamaged) {
         power *= 0.975F
         var32 = -3
      } else {
         var32 = 0
      }

      if (mainEngineDamaged) {
         power *= 0.96F
      }

      return GroundDriveFinishResult(
         power,
         (float)(yRot - (if (isInFluidType && !finishTrack$onGround(input)) 2.5 else 8.0) * deltaRot - var32 * s0),
         leftWheelRot,
         rightWheelRot,
         leftTrack,
         rightTrack,
         rudderRot
      )
   }

   public fun finishWheel(input: GroundDriveFinishInput): GroundDriveFinishResult {
      var leftWheelRot: Float = input.getLeftWheelRot()
      var rightWheelRot: Float = input.getRightWheelRot()
      val leftTrack: Float = input.getLeftTrack()
      val rightTrack: Float = input.getRightTrack()
      var rudderRot: Float = input.getRudderRot()
      val power: Float = input.getPower()
      val yRot: Float = input.getYawDegrees()
      val deltaRot: Float = input.getRotation()
      val wheelRotSpeed: Double = input.getWheelRotSpeed()
      val wheelDifferential: Double = input.getWheelDifferential()
      val trackSpeed: Double = input.getTrackSpeed()
      val trackDifferential: Double = input.getTrackDifferential()
      val leftDrift: Float = input.getLeftDrift()
      val rightDrift: Float = input.getRightDrift()
      val s0: Double = input.getLongitudinalMotion()
      val isInFluidType: Boolean = input.getInFluid()
      val leftWheelDamaged: Boolean = input.getLeftDamaged()
      val rightWheelDamaged: Boolean = input.getRightDamaged()
      val mainEngineDamaged: Boolean = input.getEngineDamaged()
      val i: Int = input.getDamageBias()
      leftWheelRot = (float)(leftWheelRot - wheelRotSpeed * s0 - Mth.clamp(wheelDifferential * deltaRot.toDouble(), -5.0, 5.0) * input.getMotionLength())
      rightWheelRot = (float)(rightWheelRot - wheelRotSpeed * s0 + Mth.clamp(wheelDifferential * deltaRot.toDouble(), -5.0, 5.0) * input.getMotionLength())
      rudderRot = Mth.clamp(rudderRot - deltaRot, -0.8F, 0.8F) * 0.75F
      var steeringYaw: Double = Math.max((double)(if (isInFluidType && !finishWheel$onGround$2(input)) 6 else 12) * input.getHorizontalSpeed(), 0.0)
         * rudderRot
         * (if (power > 0.0F) 1 else -1)
      if (finishWheel$onGround$2(input) && !isInFluidType) {
         steeringYaw = this.limitGroundWheelYaw(12.0 * s0 * rudderRot.toDouble(), input.getHorizontalSpeed(), input.getGroundDamping(), input.getGravity())
      }

      return GroundDriveFinishResult(power, (yRot - steeringYaw - i * s0).toFloat(), leftWheelRot, rightWheelRot, leftTrack, rightTrack, rudderRot)
   }

   public fun limitGroundWheelYaw(rawYawDegrees: Double, speed: Double, groundDamping: Double, gravity: Double): Double {
      if (!java.lang.Double.isInfinite(rawYawDegrees)
         && !java.lang.Double.isNaN(rawYawDegrees)
         && !java.lang.Double.isInfinite(speed)
         && !java.lang.Double.isNaN(speed)
         && !(speed <= 1.0E-4)
         && !java.lang.Double.isInfinite(groundDamping)
         && !java.lang.Double.isNaN(groundDamping)
         && !java.lang.Double.isInfinite(gravity)
         && !java.lang.Double.isNaN(gravity)
         && !(gravity <= 0.0)) {
         val yawLimit: Double = java.lang.Math.toDegrees(java.lang.Math.atan2(RangesKt.coerceIn(1.0 - groundDamping, 0.0, 1.0) * gravity, speed))
         return if (!java.lang.Double.isInfinite(yawLimit) && !java.lang.Double.isNaN(yawLimit))
            RangesKt.coerceIn(rawYawDegrees, -yawLimit, yawLimit)
            else
            rawYawDegrees
      } else {
         return rawYawDegrees
      }
   }

   @JvmStatic
   fun `advanceTrackControls$drift`(upInputDown: Boolean, rightInputDown: BooleanRef, leftInputDown: BooleanRef): Boolean {
      return upInputDown && (rightInputDown.element || leftInputDown.element)
   }

   @JvmStatic
   fun `advanceWheelControls$drift$0`(upInputDown: Boolean, rightInputDown: BooleanRef, leftInputDown: BooleanRef): Boolean {
      return upInputDown && (rightInputDown.element || leftInputDown.element)
   }

   @JvmStatic
   fun `prepareWheelSteering$drift$1`(`$input`: GroundDriveSteeringInput): Boolean {
      return `$input`.getControls().getDrifting()
   }

   @JvmStatic
   fun `finishTrack$onGround`(`$input`: GroundDriveFinishInput): Boolean {
      return `$input`.getOnGround()
   }

   @JvmStatic
   fun `finishWheel$onGround$2`(`$input`: GroundDriveFinishInput): Boolean {
      return `$input`.getOnGround()
   }
}
