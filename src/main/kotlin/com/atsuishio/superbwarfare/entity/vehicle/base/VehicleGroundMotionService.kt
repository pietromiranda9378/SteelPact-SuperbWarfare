package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.vehicle.control.VehicleExternalDriver
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Track
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Wheel
import com.atsuishio.superbwarfare.entity.vehicle.utils.GroundRestPolicy
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import org.joml.Vector4d

internal class VehicleGroundMotionService(vehicle: VehicleEntity) {
   private final val vehicle: VehicleEntity

   init {
      this.vehicle = vehicle
   }

   private fun hullAimRotation(energyCost: Int): Float? {
      val `$this$hullAimRotation_u24lambda_u240`: VehicleEntity = this.vehicle
      val rate: Float = this.vehicle.computed().getHullAimTraverseSpeed()
      if (!(rate <= 0.0F)
         && !`$this$hullAimRotation_u24lambda_u240`.leftInputDown()
         && !`$this$hullAimRotation_u24lambda_u240`.rightInputDown()
         && `$this$hullAimRotation_u24lambda_u240`.hasOperationalPower(energyCost)) {
         val inWaterOnly: Boolean = `$this$hullAimRotation_u24lambda_u240`.isInFluidType() && !`$this$hullAimRotation_u24lambda_u240`.onGround()
         if (!`$this$hullAimRotation_u24lambda_u240`.onGround() && !`$this$hullAimRotation_u24lambda_u240`.isInFluidType()) {
            return null
         } else {
            val var6: Entity = `$this$hullAimRotation_u24lambda_u240`.getNthEntity(`$this$hullAimRotation_u24lambda_u240`.getTurretControllerIndex())
            val var10000: Player = var6 as? Player
            if ((var6 as? Player) == null) {
               return null
            } else {
               val var17: Vec3 = `$this$hullAimRotation_u24lambda_u240`.getViewVector(1.0F)
               val hullYaw: Double = -VehicleVecUtils.getYRotFromVector(var17)
               val var18: Vec3 = var10000.getViewVector(1.0F)
               val error: Float = Mth.wrapDegrees.toFloat()(-VehicleVecUtils.getYRotFromVector(var18) - hullYaw)
               val reach: Float = Math.min(
                  Math.abs(`$this$hullAimRotation_u24lambda_u240`.getTurretMinYaw()), Math.abs(`$this$hullAimRotation_u24lambda_u240`.getTurretMaxYaw())
               )
               return -Mth.clamp((error - Mth.clamp(error, -reach, reach)) * 0.5F, -(rate / 20.0F), rate / 20.0F) / (if (inWaterOnly) 2.5F else 8.0F)
            }
         }
      } else {
         return null
      }
   }

   public fun stepTrack(engineInfo: Track) {
      val `$this$stepTrack_u24lambda_u2410`: VehicleEntity = this.vehicle
      val buoyancy: Double = engineInfo.getBuoyancy()
      val energyCost: Int = (int)(engineInfo.getEnergyCostRate() * Mth.abs(`$this$stepTrack_u24lambda_u2410`.getPower()))
      val wheelRotSpeed: Double = engineInfo.getWheelRotSpeed()
      val wheelDifferential: Double = engineInfo.getWheelDifferential()
      val trackSpeed: Double = engineInfo.getTrackRotSpeed()
      val trackDifferential: Double = engineInfo.getTrackDifferential()
      val maxForwardSpeedRate: Float = engineInfo.getMaxForwardSpeedRate()
      val maxBackwardSpeedRate: Float = engineInfo.getMaxBackwardSpeedRate()
      var var35: Float = engineInfo.getIncrement()
      var var36: Float = engineInfo.getDecrement()
      var var37: Float = engineInfo.getSteeringSpeed()
      if (buoyancy != 0.0) {
         `$this$stepTrack_u24lambda_u2410`.setDeltaMovement(
            `$this$stepTrack_u24lambda_u2410`.getDeltaMovement()
               .add(0.0, buoyancy * VehicleVecUtils.getSubmergedHeight(`$this$stepTrack_u24lambda_u2410`), 0.0)
         )
      }

      val rightDrift: Float = if (`$this$stepTrack_u24lambda_u2410`.drift() && `$this$stepTrack_u24lambda_u2410`.rightInputDown()) 0.0F else 1.0F
      val leftDrift: Float = if (`$this$stepTrack_u24lambda_u2410`.drift() && `$this$stepTrack_u24lambda_u2410`.leftInputDown()) 0.0F else 1.0F
      if (`$this$stepTrack_u24lambda_u2410`.onGround()) {
         var `this_$iv`: Float = if (`$this$stepTrack_u24lambda_u2410`.drift())
            0.95F
            else
            0.54F
               + 0.25F
                  * Mth.abs((float)`$this$stepTrack_u24lambda_u2410`.getDeltaMovement().normalize().dot(`$this$stepTrack_u24lambda_u2410`.getViewVector(1.0F)))
         if (`$this$stepTrack_u24lambda_u2410`.isInFluidType()) {
            `this_$iv` -= 3.0F
               * VehicleVecUtils.getSubmergedHeight(`$this$stepTrack_u24lambda_u2410`).toFloat()
               * (float)`$this$stepTrack_u24lambda_u2410`.getDeltaMovement().lengthSqr()
         }

         `$this$stepTrack_u24lambda_u2410`.setDeltaMovement(
            `$this$stepTrack_u24lambda_u2410`.getDeltaMovement()
               .add(
                  `$this$stepTrack_u24lambda_u2410`.getViewVector(1.0F)
                     .normalize()
                     .scale(
                        (if (`$this$stepTrack_u24lambda_u2410`.drift()) 0.001 else 0.05)
                           * `$this$stepTrack_u24lambda_u2410`.getDeltaMovement().dot(`$this$stepTrack_u24lambda_u2410`.getViewVector(1.0F))
                     )
               )
         )
         `$this$stepTrack_u24lambda_u2410`.setDeltaMovement(
            `$this$stepTrack_u24lambda_u2410`.getDeltaMovement().multiply((double)`this_$iv`, 0.99, (double)`this_$iv`)
         )
      } else if (`$this$stepTrack_u24lambda_u2410`.isInFluidType()) {
         var35 *= 0.1F
         var36 *= 0.1F
         val var39: Float = Mth.clamp(
            0.9F
               + 0.09F
                  * Mth.abs((float)`$this$stepTrack_u24lambda_u2410`.getDeltaMovement().normalize().dot(`$this$stepTrack_u24lambda_u2410`.getViewVector(1.0F)))
               - 4.0F * (float)`$this$stepTrack_u24lambda_u2410`.getDeltaMovement().lengthSqr()
               - VehicleVecUtils.getSubmergedHeight(`$this$stepTrack_u24lambda_u2410`).toFloat() * 0.02F,
            0.0F,
            0.99F
         )
         `$this$stepTrack_u24lambda_u2410`.setDeltaMovement(
            `$this$stepTrack_u24lambda_u2410`.getDeltaMovement()
               .add(
                  `$this$stepTrack_u24lambda_u2410`.getViewVector(1.0F)
                     .normalize()
                     .scale(0.04 * `$this$stepTrack_u24lambda_u2410`.getDeltaMovement().dot(`$this$stepTrack_u24lambda_u2410`.getViewVector(1.0F)))
               )
         )
         `$this$stepTrack_u24lambda_u2410`.setDeltaMovement(`$this$stepTrack_u24lambda_u2410`.getDeltaMovement().multiply(var39.toDouble(), 0.85, var39.toDouble()))
      } else {
         `$this$stepTrack_u24lambda_u2410`.setDeltaMovement(`$this$stepTrack_u24lambda_u2410`.getDeltaMovement().multiply(0.99, 0.99, 0.99))
      }

      if (`$this$stepTrack_u24lambda_u2410`.level().isClientSide
         && `$this$stepTrack_u24lambda_u2410`.isInFluidType()
         && `$this$stepTrack_u24lambda_u2410`.getDeltaMovement().horizontalDistanceSqr() > 0.3162) {
         var var10001: SimpleParticleType = ParticleTypes.CLOUD
         val var51: ParticleOptions = var10001 as ParticleOptions
         var var10002: Vec3 = `$this$stepTrack_u24lambda_u2410`.position()
            .add(0.0, VehicleVecUtils.getSubmergedHeight(`$this$stepTrack_u24lambda_u2410`) - 0.2, 0.0)
         var var10004: Level = `$this$stepTrack_u24lambda_u2410`.level()
         `$this$stepTrack_u24lambda_u2410`.addRandomParticle(
            var51, var10002, 1.0F, var10004, 0.0F, (int)(2.toDouble() + 4.toDouble() * `$this$stepTrack_u24lambda_u2410`.getDeltaMovement().length())
         )
         var10001 = ParticleTypes.BUBBLE_COLUMN_UP
         val var53: ParticleOptions = var10001 as ParticleOptions
         var10002 = `$this$stepTrack_u24lambda_u2410`.position().add(0.0, VehicleVecUtils.getSubmergedHeight(`$this$stepTrack_u24lambda_u2410`) - 0.2, 0.0)
         var10004 = `$this$stepTrack_u24lambda_u2410`.level()
         `$this$stepTrack_u24lambda_u2410`.addRandomParticle(
            var53, var10002, 1.0F, var10004, 0.0F, (int)(2.toDouble() + 10.toDouble() * `$this$stepTrack_u24lambda_u2410`.getDeltaMovement().length())
         )
      }

      val var40: GroundDrivePhases = GroundDrivePhases.INSTANCE
      val var41: GroundDriveControlResult = GroundDriveCalculator.INSTANCE
         .advanceTrackControls(
            GroundDriveControlInput(
               GroundDriveControls(
                  `$this$stepTrack_u24lambda_u2410`.forwardInputDown(),
                  `$this$stepTrack_u24lambda_u2410`.backInputDown(),
                  `$this$stepTrack_u24lambda_u2410`.leftInputDown(),
                  `$this$stepTrack_u24lambda_u2410`.rightInputDown(),
                  `$this$stepTrack_u24lambda_u2410`.sprintInputDown(),
                  `$this$stepTrack_u24lambda_u2410`.upInputDown()
               ),
               `$this$stepTrack_u24lambda_u2410`.getPower(),
               `$this$stepTrack_u24lambda_u2410`.getDeltaRot(),
               `$this$stepTrack_u24lambda_u2410`.getHoldTick(),
               `$this$stepTrack_u24lambda_u2410`.getXRot(),
               `$this$stepTrack_u24lambda_u2410`.isInFluidType(),
               `$this$stepTrack_u24lambda_u2410`.getFirstPassenger() != null || VehicleExternalDriver.Companion.of(`$this$stepTrack_u24lambda_u2410`) != null,
               `$this$stepTrack_u24lambda_u2410`.hasOperationalPower(energyCost),
               var35,
               var36,
               var37,
               maxForwardSpeedRate,
               maxBackwardSpeedRate
            )
         )
      `$this$stepTrack_u24lambda_u2410`.setForwardInputDown(var41.getControls().getForward())
      `$this$stepTrack_u24lambda_u2410`.setBackInputDown(var41.getControls().getBackward())
      `$this$stepTrack_u24lambda_u2410`.setLeftInputDown(var41.getControls().getLeft())
      `$this$stepTrack_u24lambda_u2410`.setRightInputDown(var41.getControls().getRight())
      `$this$stepTrack_u24lambda_u2410`.setPower(var41.getPower())
      `$this$stepTrack_u24lambda_u2410`.setDeltaRot(var41.getRotation())
      `$this$stepTrack_u24lambda_u2410`.setHoldTick(var41.getHoldTicks())
      `$this$stepTrack_u24lambda_u2410`.setTargetSpeed(var41.getTargetSpeed())
      if (`$this$stepTrack_u24lambda_u2410`.level() is ServerLevel) {
         `$this$stepTrack_u24lambda_u2410`.consumeOperationalPower(energyCost)
      }

      if (`$this$stepTrack_u24lambda_u2410`.drift()) {
         var37 = var37 * 3.4F
      }

      val `steering$iv`: Float = GroundDriveCalculator.INSTANCE
         .trackRotation(`$this$stepTrack_u24lambda_u2410`.getDeltaRot(), `$this$stepTrack_u24lambda_u2410`.getDeltaMovement().horizontalDistance())
      val var54: java.lang.Float = this.hullAimRotation(energyCost)
      `$this$stepTrack_u24lambda_u2410`.setDeltaRot(
         var54 ?: GroundRestPolicy.INSTANCE
            .settleSteering(
               `steering$iv`,
               GroundRestPolicy.INSTANCE
                  .isAtRest(
                     `$this$stepTrack_u24lambda_u2410`.onGround(),
                     `$this$stepTrack_u24lambda_u2410`.isInFluidType(),
                     `$this$stepTrack_u24lambda_u2410`.getDeltaMovement().horizontalDistanceSqr(),
                     `$this$stepTrack_u24lambda_u2410`.forwardInputDown()
                        || `$this$stepTrack_u24lambda_u2410`.backInputDown()
                        || `$this$stepTrack_u24lambda_u2410`.leftInputDown()
                        || `$this$stepTrack_u24lambda_u2410`.rightInputDown()
                  )
            )
      )
      val nextx: GroundDriveFinishResult = GroundDriveCalculator.INSTANCE
         .finishTrack(
            GroundDriveFinishInput(
               `$this$stepTrack_u24lambda_u2410`.getPower(),
               `$this$stepTrack_u24lambda_u2410`.getDeltaRot(),
               `$this$stepTrack_u24lambda_u2410`.getYRot(),
               `$this$stepTrack_u24lambda_u2410`.getLeftWheelRot(),
               `$this$stepTrack_u24lambda_u2410`.getRightWheelRot(),
               `$this$stepTrack_u24lambda_u2410`.getLeftTrack(),
               `$this$stepTrack_u24lambda_u2410`.getRightTrack(),
               `$this$stepTrack_u24lambda_u2410`.getRudderRot(),
               wheelRotSpeed,
               wheelDifferential,
               trackSpeed,
               trackDifferential,
               leftDrift,
               rightDrift,
               `$this$stepTrack_u24lambda_u2410`.getDeltaMovement().dot(`$this$stepTrack_u24lambda_u2410`.getViewVector(1.0F)),
               `$this$stepTrack_u24lambda_u2410`.getDeltaMovement().length(),
               `$this$stepTrack_u24lambda_u2410`.getDeltaMovement().horizontalDistance(),
               `$this$stepTrack_u24lambda_u2410`.isInFluidType(),
               `$this$stepTrack_u24lambda_u2410`.onGround(),
               `$this$stepTrack_u24lambda_u2410`.getLeftWheelDamaged(),
               `$this$stepTrack_u24lambda_u2410`.getRightWheelDamaged(),
               `$this$stepTrack_u24lambda_u2410`.getMainEngineDamaged(),
               0,
               0.0,
               0.0
            )
         )
      `$this$stepTrack_u24lambda_u2410`.setLeftWheelRot(nextx.getLeftWheelRot())
      `$this$stepTrack_u24lambda_u2410`.setRightWheelRot(nextx.getRightWheelRot())
      `$this$stepTrack_u24lambda_u2410`.setLeftTrack(nextx.getLeftTrack())
      `$this$stepTrack_u24lambda_u2410`.setRightTrack(nextx.getRightTrack())
      `$this$stepTrack_u24lambda_u2410`.setPower(nextx.getPower())
      `$this$stepTrack_u24lambda_u2410`.setYRot(nextx.getYawDegrees())
      if (`$this$stepTrack_u24lambda_u2410`.isInFluidType() || `$this$stepTrack_u24lambda_u2410`.onGround()) {
         `$this$stepTrack_u24lambda_u2410`.setDeltaMovement(
            `$this$stepTrack_u24lambda_u2410`.getDeltaMovement()
               .add(
                  `$this$stepTrack_u24lambda_u2410`.getViewVector(1.0F)
                     .scale(
                        (if (`$this$stepTrack_u24lambda_u2410`.drift()) 0.03 else 0.15)
                           * `$this$stepTrack_u24lambda_u2410`.getTargetSpeed()
                           * (double)`$this$stepTrack_u24lambda_u2410`.getPower()
                     )
               )
         )
      }
   }

   public fun stepWheel(engineInfo: Wheel) {
      val `$this$stepWheel_u24lambda_u2420`: VehicleEntity = this.vehicle
      val buoyancy: Double = engineInfo.getBuoyancy()
      val energyCost: Int = (int)(engineInfo.getEnergyCostRate() * Mth.abs(`$this$stepWheel_u24lambda_u2420`.getPower()))
      val wheelRotSpeed: Double = engineInfo.getWheelRotSpeed()
      val wheelDifferential: Double = engineInfo.getWheelDifferential()
      val maxForwardSpeedRate: Float = engineInfo.getMaxForwardSpeedRate()
      val maxBackwardSpeedRate: Float = engineInfo.getMaxBackwardSpeedRate()
      var var32: Float = engineInfo.getIncrement()
      var var33: Float = engineInfo.getDecrement()
      val var34: Float = engineInfo.getSteeringSpeed()
      val level: Level = `$this$stepWheel_u24lambda_u2420`.level()
      if (buoyancy != 0.0) {
         `$this$stepWheel_u24lambda_u2420`.setDeltaMovement(
            `$this$stepWheel_u24lambda_u2420`.getDeltaMovement()
               .add(0.0, buoyancy * VehicleVecUtils.getSubmergedHeight(`$this$stepWheel_u24lambda_u2420`), 0.0)
         )
      }

      var groundDamping: Double = 0.0
      if (`$this$stepWheel_u24lambda_u2420`.onGround()) {
         var `this_$iv`: Float = if (`$this$stepWheel_u24lambda_u2420`.drift())
            0.96F
            else
            0.54F
               + 0.25F
                  * Mth.abs((float)`$this$stepWheel_u24lambda_u2420`.getDeltaMovement().normalize().dot(`$this$stepWheel_u24lambda_u2420`.getViewVector(1.0F)))
         if (`$this$stepWheel_u24lambda_u2420`.isInFluidType()) {
            `this_$iv` -= 3.0F
               * VehicleVecUtils.getSubmergedHeight(`$this$stepWheel_u24lambda_u2420`).toFloat()
               * (float)`$this$stepWheel_u24lambda_u2420`.getDeltaMovement().lengthSqr()
         }

         `$this$stepWheel_u24lambda_u2420`.setDeltaMovement(
            `$this$stepWheel_u24lambda_u2420`.getDeltaMovement()
               .add(
                  `$this$stepWheel_u24lambda_u2420`.getViewVector(1.0F)
                     .normalize()
                     .scale(
                        (if (`$this$stepWheel_u24lambda_u2420`.drift()) 0.001 else 0.05)
                           * `$this$stepWheel_u24lambda_u2420`.getDeltaMovement().dot(`$this$stepWheel_u24lambda_u2420`.getViewVector(1.0F))
                     )
               )
         )
         `$this$stepWheel_u24lambda_u2420`.setDeltaMovement(
            `$this$stepWheel_u24lambda_u2420`.getDeltaMovement().multiply((double)`this_$iv`, 0.99, (double)`this_$iv`)
         )
         groundDamping = `this_$iv`
      } else if (`$this$stepWheel_u24lambda_u2420`.isInFluidType()) {
         var32 *= 0.1F
         var33 *= 0.1F
         val var35: Float = Mth.clamp(
            0.9F
               + 0.09F
                  * Mth.abs((float)`$this$stepWheel_u24lambda_u2420`.getDeltaMovement().normalize().dot(`$this$stepWheel_u24lambda_u2420`.getViewVector(1.0F)))
               - 4.0F * (float)`$this$stepWheel_u24lambda_u2420`.getDeltaMovement().lengthSqr()
               - VehicleVecUtils.getSubmergedHeight(`$this$stepWheel_u24lambda_u2420`).toFloat() * 0.02F,
            0.0F,
            0.99F
         )
         `$this$stepWheel_u24lambda_u2420`.setDeltaMovement(
            `$this$stepWheel_u24lambda_u2420`.getDeltaMovement()
               .add(
                  `$this$stepWheel_u24lambda_u2420`.getViewVector(1.0F)
                     .normalize()
                     .scale(0.04 * `$this$stepWheel_u24lambda_u2420`.getDeltaMovement().dot(`$this$stepWheel_u24lambda_u2420`.getViewVector(1.0F)))
               )
         )
         `$this$stepWheel_u24lambda_u2420`.setDeltaMovement(`$this$stepWheel_u24lambda_u2420`.getDeltaMovement().multiply(var35.toDouble(), 0.85, var35.toDouble()))
      } else {
         `$this$stepWheel_u24lambda_u2420`.setDeltaMovement(`$this$stepWheel_u24lambda_u2420`.getDeltaMovement().multiply(0.99, 0.99, 0.99))
      }

      if (level.isClientSide) {
         if (`$this$stepWheel_u24lambda_u2420`.isInFluidType() && `$this$stepWheel_u24lambda_u2420`.getDeltaMovement().horizontalDistanceSqr() > 0.3162) {
            var var10001: SimpleParticleType = ParticleTypes.CLOUD
            val var51: ParticleOptions = var10001 as ParticleOptions
            var var10002: Vec3 = `$this$stepWheel_u24lambda_u2420`.position()
               .add(0.0, VehicleVecUtils.getSubmergedHeight(`$this$stepWheel_u24lambda_u2420`) - 0.2, 0.0)
            var var10004: Level = `$this$stepWheel_u24lambda_u2420`.level()
            `$this$stepWheel_u24lambda_u2420`.addRandomParticle(
               var51, var10002, 1.0F, var10004, 0.0F, (int)(2.toDouble() + 4.toDouble() * `$this$stepWheel_u24lambda_u2420`.getDeltaMovement().length())
            )
            var10001 = ParticleTypes.BUBBLE_COLUMN_UP
            val var53: ParticleOptions = var10001 as ParticleOptions
            var10002 = `$this$stepWheel_u24lambda_u2420`.position().add(0.0, VehicleVecUtils.getSubmergedHeight(`$this$stepWheel_u24lambda_u2420`) - 0.2, 0.0)
            var10004 = `$this$stepWheel_u24lambda_u2420`.level()
            `$this$stepWheel_u24lambda_u2420`.addRandomParticle(
               var53, var10002, 1.0F, var10004, 0.0F, (int)(2.toDouble() + 10.toDouble() * `$this$stepWheel_u24lambda_u2420`.getDeltaMovement().length())
            )
         }

         if (`$this$stepWheel_u24lambda_u2420`.upInputDown()
            && `$this$stepWheel_u24lambda_u2420`.onGround()
            && `$this$stepWheel_u24lambda_u2420`.getDeltaMovement().horizontalDistanceSqr() > 0.01) {
            for (Vec3 pos : $this$stepWheel_u24lambda_u2420.computed().getTerrainCompat()) {
               val var21: Vector4d = `$this$stepWheel_u24lambda_u2420`.transformPosition(
                  `$this$stepWheel_u24lambda_u2420`.getVehicleTransform(1.0F), `$i$f$execute`.x, `$i$f$execute`.y, `$i$f$execute`.z
               )
               `$this$stepWheel_u24lambda_u2420`.level()
                  .addParticle(CustomCloudOption(0, 200, 1.5F, 0.0F, false, false), var21.x, var21.y, var21.z, 0.0, 0.0, 0.0)
            }
         }
      }

      val var37: GroundDrivePhases = GroundDrivePhases.INSTANCE
      val var40: GroundDriveControlResult = GroundDriveCalculator.INSTANCE
         .advanceWheelControls(
            GroundDriveControlInput(
               GroundDriveControls(
                  `$this$stepWheel_u24lambda_u2420`.forwardInputDown(),
                  `$this$stepWheel_u24lambda_u2420`.backInputDown(),
                  `$this$stepWheel_u24lambda_u2420`.leftInputDown(),
                  `$this$stepWheel_u24lambda_u2420`.rightInputDown(),
                  `$this$stepWheel_u24lambda_u2420`.sprintInputDown(),
                  `$this$stepWheel_u24lambda_u2420`.upInputDown()
               ),
               `$this$stepWheel_u24lambda_u2420`.getPower(),
               `$this$stepWheel_u24lambda_u2420`.getDeltaRot(),
               `$this$stepWheel_u24lambda_u2420`.getHoldTick(),
               `$this$stepWheel_u24lambda_u2420`.getXRot(),
               `$this$stepWheel_u24lambda_u2420`.isInFluidType(),
               `$this$stepWheel_u24lambda_u2420`.getFirstPassenger() != null || VehicleExternalDriver.Companion.of(`$this$stepWheel_u24lambda_u2420`) != null,
               `$this$stepWheel_u24lambda_u2420`.hasOperationalPower(energyCost),
               var32,
               var33,
               var34,
               maxForwardSpeedRate,
               maxBackwardSpeedRate
            )
         )
      `$this$stepWheel_u24lambda_u2420`.setForwardInputDown(var40.getControls().getForward())
      `$this$stepWheel_u24lambda_u2420`.setBackInputDown(var40.getControls().getBackward())
      `$this$stepWheel_u24lambda_u2420`.setLeftInputDown(var40.getControls().getLeft())
      `$this$stepWheel_u24lambda_u2420`.setRightInputDown(var40.getControls().getRight())
      `$this$stepWheel_u24lambda_u2420`.setPower(var40.getPower())
      `$this$stepWheel_u24lambda_u2420`.setDeltaRot(var40.getRotation())
      `$this$stepWheel_u24lambda_u2420`.setHoldTick(var40.getHoldTicks())
      `$this$stepWheel_u24lambda_u2420`.setTargetSpeed(var40.getTargetSpeed())
      if (level is ServerLevel) {
         `$this$stepWheel_u24lambda_u2420`.consumeOperationalPower(energyCost)
      }

      val `steering$iv`: Any = GroundDriveCalculator.INSTANCE
         .prepareWheelSteering(
            GroundDriveSteeringInput(
               GroundDriveControls(
                  `$this$stepWheel_u24lambda_u2420`.forwardInputDown(),
                  `$this$stepWheel_u24lambda_u2420`.backInputDown(),
                  `$this$stepWheel_u24lambda_u2420`.leftInputDown(),
                  `$this$stepWheel_u24lambda_u2420`.rightInputDown(),
                  `$this$stepWheel_u24lambda_u2420`.sprintInputDown(),
                  `$this$stepWheel_u24lambda_u2420`.upInputDown()
               ),
               `$this$stepWheel_u24lambda_u2420`.getPower(),
               `$this$stepWheel_u24lambda_u2420`.getDeltaRot(),
               `$this$stepWheel_u24lambda_u2420`.getHoldTick(),
               var34,
               `$this$stepWheel_u24lambda_u2420`.getDeltaMovement().horizontalDistance(),
               `$this$stepWheel_u24lambda_u2420`.getLeftWheelDamaged(),
               `$this$stepWheel_u24lambda_u2420`.getRightWheelDamaged(),
               `$this$stepWheel_u24lambda_u2420`.getMainEngineDamaged()
            )
         )
      `$this$stepWheel_u24lambda_u2420`.setPower(((GroundDriveSteeringResult)`steering$iv`).getPower())
      `$this$stepWheel_u24lambda_u2420`.setHoldTick(((GroundDriveSteeringResult)`steering$iv`).getHoldTicks())
      `$this$stepWheel_u24lambda_u2420`.setDeltaRot(
         GroundRestPolicy.INSTANCE
            .settleSteering(
               ((GroundDriveSteeringResult)`steering$iv`).getRotation(),
               GroundRestPolicy.INSTANCE
                  .isAtRest(
                     `$this$stepWheel_u24lambda_u2420`.onGround(),
                     `$this$stepWheel_u24lambda_u2420`.isInFluidType(),
                     `$this$stepWheel_u24lambda_u2420`.getDeltaMovement().horizontalDistanceSqr(),
                     `$this$stepWheel_u24lambda_u2420`.forwardInputDown()
                        || `$this$stepWheel_u24lambda_u2420`.backInputDown()
                        || `$this$stepWheel_u24lambda_u2420`.leftInputDown()
                        || `$this$stepWheel_u24lambda_u2420`.rightInputDown()
                  )
            )
      )
      val nextx: GroundDriveFinishResult = GroundDriveCalculator.INSTANCE
         .finishWheel(
            GroundDriveFinishInput(
               `$this$stepWheel_u24lambda_u2420`.getPower(),
               `$this$stepWheel_u24lambda_u2420`.getDeltaRot(),
               `$this$stepWheel_u24lambda_u2420`.getYRot(),
               `$this$stepWheel_u24lambda_u2420`.getLeftWheelRot(),
               `$this$stepWheel_u24lambda_u2420`.getRightWheelRot(),
               `$this$stepWheel_u24lambda_u2420`.getLeftTrack(),
               `$this$stepWheel_u24lambda_u2420`.getRightTrack(),
               `$this$stepWheel_u24lambda_u2420`.getRudderRot(),
               wheelRotSpeed,
               wheelDifferential,
               0.0,
               0.0,
               1.0F,
               1.0F,
               `$this$stepWheel_u24lambda_u2420`.getDeltaMovement().dot(`$this$stepWheel_u24lambda_u2420`.getViewVector(1.0F)),
               `$this$stepWheel_u24lambda_u2420`.getDeltaMovement().length(),
               `$this$stepWheel_u24lambda_u2420`.getDeltaMovement().horizontalDistance(),
               `$this$stepWheel_u24lambda_u2420`.isInFluidType(),
               `$this$stepWheel_u24lambda_u2420`.onGround(),
               `$this$stepWheel_u24lambda_u2420`.getLeftWheelDamaged(),
               `$this$stepWheel_u24lambda_u2420`.getRightWheelDamaged(),
               `$this$stepWheel_u24lambda_u2420`.getMainEngineDamaged(),
               ((GroundDriveSteeringResult)`steering$iv`).getDamageBias(),
               groundDamping,
               if (`$this$stepWheel_u24lambda_u2420`.onGround() && !`$this$stepWheel_u24lambda_u2420`.isInFluidType())
                  `$this$stepWheel_u24lambda_u2420`.computed().getGravity()
                  else
                  0.0
            )
         )
      `$this$stepWheel_u24lambda_u2420`.setLeftWheelRot(nextx.getLeftWheelRot())
      `$this$stepWheel_u24lambda_u2420`.setRightWheelRot(nextx.getRightWheelRot())
      `$this$stepWheel_u24lambda_u2420`.setRudderRot(nextx.getRudderRot())
      `$this$stepWheel_u24lambda_u2420`.setYRot(nextx.getYawDegrees())
      if (`$this$stepWheel_u24lambda_u2420`.isInFluidType() || `$this$stepWheel_u24lambda_u2420`.onGround()) {
         `$this$stepWheel_u24lambda_u2420`.setDeltaMovement(
            `$this$stepWheel_u24lambda_u2420`.getDeltaMovement()
               .add(
                  `$this$stepWheel_u24lambda_u2420`.getViewVector(1.0F)
                     .scale(
                        (if (`$this$stepWheel_u24lambda_u2420`.drift()) 0.02 else 0.15)
                           * `$this$stepWheel_u24lambda_u2420`.getTargetSpeed()
                           * (double)`$this$stepWheel_u24lambda_u2420`.getPower()
                     )
               )
         )
      }
   }
}
