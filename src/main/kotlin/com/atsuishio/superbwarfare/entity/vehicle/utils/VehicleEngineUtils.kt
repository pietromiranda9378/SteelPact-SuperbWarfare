package com.atsuishio.superbwarfare.entity.vehicle.utils

import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterPedals
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Aircraft
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Helicopter
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Ship
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Tom6
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Track
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Wheel
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.WheelChair
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.VectorTool
import net.minecraft.core.RegistryAccess
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

public object VehicleEngineUtils {
   @JvmStatic
   public fun VehicleEntity.trackEngine(engineInfo: Track) {
      `$this$trackEngine`.applyTrackGroundMotion$superbwarfare(engineInfo)
   }

   @JvmStatic
   public fun VehicleEntity.wheelEngine(engineInfo: Wheel) {
      `$this$wheelEngine`.applyWheelGroundMotion$superbwarfare(engineInfo)
   }

   @JvmStatic
   public fun VehicleEntity.shipEngine(engineInfo: Ship) {
      val buoyancy: Double = engineInfo.getBuoyancy()
      val energyCost: Int = (int)(engineInfo.getEnergyCostRate() * Mth.abs(`$this$shipEngine`.getPower()))
      val maxForwardSpeedRate: Float = engineInfo.getMaxForwardSpeedRate()
      val maxBackwardSpeedRate: Float = engineInfo.getMaxBackwardSpeedRate()
      val powerAdd: Float = engineInfo.getIncrement()
      val powerReduce: Float = engineInfo.getDecrement()
      val steeringSpeed: Float = engineInfo.getSteeringSpeed()
      val bodyPitchRate: Double = engineInfo.getBodyPitchRate()
      if (buoyancy != 0.0) {
         `$this$shipEngine`.setDeltaMovement(
            `$this$shipEngine`.getDeltaMovement().add(0.0, buoyancy * VehicleVecUtils.getSubmergedHeight(`$this$shipEngine`), 0.0)
         )
      }

      if (`$this$shipEngine`.onGround()) {
         `$this$shipEngine`.setDeltaMovement(`$this$shipEngine`.getDeltaMovement().multiply(0.2, 0.99, 0.2))
      } else if (`$this$shipEngine`.isInFluidType()) {
         val var15: Double = 0.835F
            - 0.04F * Math.min(VehicleVecUtils.getSubmergedHeight(`$this$shipEngine`), (double)`$this$shipEngine`.getBbHeight())
            + 0.005F * Mth.abs((float)`$this$shipEngine`.getDeltaMovement().normalize().dot(`$this$shipEngine`.getViewVector(1.0F)))
         `$this$shipEngine`.setDeltaMovement(
            `$this$shipEngine`.getDeltaMovement()
               .add(
                  `$this$shipEngine`.getViewVector(1.0F)
                     .normalize()
                     .scale(0.04 * `$this$shipEngine`.getDeltaMovement().dot(`$this$shipEngine`.getViewVector(1.0F)))
               )
         )
         `$this$shipEngine`.setDeltaMovement(`$this$shipEngine`.getDeltaMovement().multiply(var15, 0.85, var15))
      } else {
         `$this$shipEngine`.setDeltaMovement(`$this$shipEngine`.getDeltaMovement().multiply(0.99, 0.99, 0.99))
      }

      if (`$this$shipEngine`.level().isClientSide
         && `$this$shipEngine`.isInFluidType()
         && `$this$shipEngine`.getDeltaMovement().horizontalDistanceSqr() > 0.3162) {
         val var16: Double = `$this$shipEngine`.getY() + VehicleVecUtils.getSubmergedHeight(`$this$shipEngine`) - 0.2
         var var10001: SimpleParticleType = ParticleTypes.CLOUD
         val var20: ParticleOptions = var10001 as ParticleOptions
         var var10002: Vec3 = `$this$shipEngine`.position().add(0.0, var16, 0.0)
         var var10004: Level = `$this$shipEngine`.level()
         `$this$shipEngine`.addRandomParticle(
            var20, var10002, 1.2F, var10004, 0.0F, (int)(2.toDouble() + 4.toDouble() * `$this$shipEngine`.getDeltaMovement().length())
         )
         var10001 = ParticleTypes.BUBBLE_COLUMN_UP
         val var22: ParticleOptions = var10001 as ParticleOptions
         var10002 = `$this$shipEngine`.position().add(0.0, var16, 0.0)
         var10004 = `$this$shipEngine`.level()
         `$this$shipEngine`.addRandomParticle(
            var22, var10002, 1.2F, var10004, 0.0F, (int)(2.toDouble() + 10.toDouble() * `$this$shipEngine`.getDeltaMovement().length())
         )
         var10001 = ParticleTypes.BUBBLE_COLUMN_UP
         val var24: ParticleOptions = var10001 as ParticleOptions
         var10002 = `$this$shipEngine`.position().add(-4.5 * `$this$shipEngine`.getLookAngle().x, -0.25, -4.5 * `$this$shipEngine`.getLookAngle().z)
         var10004 = `$this$shipEngine`.level()
         `$this$shipEngine`.addRandomParticle(var24, var10002, 0.3F, var10004, 0.0F, (int)(40.toFloat() * Mth.abs(`$this$shipEngine`.getPower())))
      }

      val var17: Entity = `$this$shipEngine`.getFirstPassenger()
      if (!`$this$shipEngine`.hasOperationalPower(energyCost)) {
         `$this$shipEngine`.setForwardInputDown(false)
         `$this$shipEngine`.setBackInputDown(false)
         `$this$shipEngine`.setPower(`$this$shipEngine`.getPower() * 0.95F)
      }

      if (var17 == null) {
         `$this$shipEngine`.setLeftInputDown(false)
         `$this$shipEngine`.setRightInputDown(false)
         `$this$shipEngine`.setForwardInputDown(false)
         `$this$shipEngine`.setBackInputDown(false)
      }

      val maxPower: Float = if (`$this$shipEngine`.sprintInputDown())
         1.3F
         else
         (if (`$this$shipEngine`.getPower() > 1.0F) `$this$shipEngine`.getPower() - 0.002F else 1.0F)
      if (`$this$shipEngine`.forwardInputDown() && !`$this$shipEngine`.backInputDown()) {
         `$this$shipEngine`.setPower(
            org.joml.Math.min(
               `$this$shipEngine`.getPower()
                  + (if (`$this$shipEngine`.getPower() < 0.0F) powerAdd * 2.0F else powerAdd) * (maxPower - Mth.abs(`$this$shipEngine`.getPower()) / 1.02F),
               maxPower
            )
         )
      }

      if (`$this$shipEngine`.backInputDown()) {
         `$this$shipEngine`.setPower(
            org.joml.Math.max(
               `$this$shipEngine`.getPower()
                  - (if (`$this$shipEngine`.getPower() > 0.0F) powerReduce * 4.0F else powerReduce)
                     * (maxPower - Mth.abs(`$this$shipEngine`.getPower()) / 1.02F),
               -1.0F
            )
         )
      }

      `$this$shipEngine`.setTargetSpeed(if (`$this$shipEngine`.getPower() > 0.0F) maxForwardSpeedRate.toDouble() else maxBackwardSpeedRate.toDouble())
      if (!`$this$shipEngine`.forwardInputDown() && !`$this$shipEngine`.backInputDown()) {
         `$this$shipEngine`.setPower(`$this$shipEngine`.getPower() * 0.97F)
      }

      if (`$this$shipEngine`.rightInputDown() || `$this$shipEngine`.leftInputDown()) {
         `$this$shipEngine`.setPower(`$this$shipEngine`.getPower() * 0.98F)
      }

      if (`$this$shipEngine`.getMainEngineDamaged()) {
         `$this$shipEngine`.setPower(`$this$shipEngine`.getPower() * 0.875F)
      }

      if (`$this$shipEngine`.level() is ServerLevel) {
         `$this$shipEngine`.consumeOperationalPower(energyCost)
      }

      if (`$this$shipEngine`.rightInputDown()) {
         `$this$shipEngine`.setHoldTick(`$this$shipEngine`.getHoldTick() + 1)
         `$this$shipEngine`.setDeltaRot(
            `$this$shipEngine`.getDeltaRot() - steeringSpeed * 0.03F * org.joml.Math.min.toFloat()(`$this$shipEngine`.getHoldTick(), 40)
         )
      } else if (`$this$shipEngine`.leftInputDown()) {
         `$this$shipEngine`.setHoldTick(`$this$shipEngine`.getHoldTick() + 1)
         `$this$shipEngine`.setDeltaRot(
            `$this$shipEngine`.getDeltaRot() + steeringSpeed * 0.03F * org.joml.Math.min.toFloat()(`$this$shipEngine`.getHoldTick(), 40)
         )
      } else {
         `$this$shipEngine`.setHoldTick(0)
      }

      `$this$shipEngine`.setDeltaRot(
         `$this$shipEngine`.getDeltaRot()
            * org.joml.Math.max.toFloat()(0.78F.toDouble() - 0.25F.toDouble() * `$this$shipEngine`.getDeltaMovement().horizontalDistance(), 0.1)
      )
      `$this$shipEngine`.setPropellerRot(`$this$shipEngine`.getPropellerRot() + 2.toFloat() * `$this$shipEngine`.getPower())
      `$this$shipEngine`.setRudderRot(Mth.clamp(`$this$shipEngine`.getRudderRot() - `$this$shipEngine`.getDeltaRot(), -0.8F, 0.8F) * 0.75F)
      if (!`$this$shipEngine`.isInFluidType() && !`$this$shipEngine`.isUnderWater()) {
         `$this$shipEngine`.setXRot(`$this$shipEngine`.getXRot() * 0.99F)
      } else {
         `$this$shipEngine`.setXRot(`$this$shipEngine`.getXRot() * 0.85F)
         val var10000: Float = 90
         val var25: Vec3 = `$this$shipEngine`.getDeltaMovement()
         val var28: Vec3 = `$this$shipEngine`.getViewVector(1.0F)
         `$this$shipEngine`.setXRot(
            (float)(
               (double)`$this$shipEngine`.getXRot()
                  - (double)(
                        (var10000 - VehicleVecUtils.calculateAngle(var25, var28).toFloat()) / 90.toFloat() * (float)(if (`$this$shipEngine`.onGround()) 0 else 1)
                     )
                     * bodyPitchRate
                     * `$this$shipEngine`.getDeltaMovement().horizontalDistance()
            )
         )
         `$this$shipEngine`.setYRot(
            (float)(
               (double)`$this$shipEngine`.getYRot()
                  - 20.toDouble()
                     * `$this$shipEngine`.getDeltaMovement().horizontalDistance()
                     * (double)`$this$shipEngine`.getDeltaRot()
                     * (double)(if (`$this$shipEngine`.getPower() > 0.0F) 1 else -1)
            )
         )
         `$this$shipEngine`.setDeltaMovement(
            `$this$shipEngine`.getDeltaMovement()
               .add(
                  `$this$shipEngine`.getViewVector(1.0F)
                     .scale(
                        0.11
                           * `$this$shipEngine`.getTargetSpeed()
                           * (double)`$this$shipEngine`.getPower()
                           * (double)(if (Mth.abs(`$this$shipEngine`.getPower()) <= 1.0F) Mth.abs(`$this$shipEngine`.getPower()) else 1.0F)
                     )
               )
         )
         `$this$shipEngine`.setDeltaMovement(
            `$this$shipEngine`.getDeltaMovement()
               .add(
                  `$this$shipEngine`.getUpVec(1.0F)
                     .scale(
                        `$this$shipEngine`.getDeltaMovement().length()
                           * 0.005
                           * VehicleVecUtils.getSubmergedHeight(`$this$shipEngine`)
                           * Mth.abs.toDouble()(`$this$shipEngine`.getXRot())
                     )
               )
         )
      }

      `$this$shipEngine`.setZRot(`$this$shipEngine`.getRoll() * 0.95F)
   }

   @JvmStatic
   public fun VehicleEntity.helicopterEngine(engineInfo: Helicopter) {
      INSTANCE.runHelicopterEngine(`$this$helicopterEngine`, engineInfo, true)
   }

   @JvmStatic
   public fun VehicleEntity.helicopterControlLifecycle(engineInfo: Helicopter) {
      INSTANCE.runHelicopterEngine(`$this$helicopterControlLifecycle`, engineInfo, false)
   }

   private fun VehicleEntity.runHelicopterEngine(engineInfo: Helicopter, applyMotion: Boolean) {
      val energyCost: Int = engineInfo.getEnergyCostRate().toInt()
      val powerAdd: Float = engineInfo.getIncrement()
      val powerReduce: Float = engineInfo.getDecrement()
      var pitchSpeed: Float = engineInfo.getPitchSpeed()
      var yawSpeed: Float = engineInfo.getYawSpeed()
      var rollSpeed: Float = engineInfo.getRollSpeed()
      val lift: Float = engineInfo.getLiftSpeed()
      val speed: Float = engineInfo.getSpeed()
      if (`$this$runHelicopterEngine`.onGround()) {
         if (applyMotion) {
            `$this$runHelicopterEngine`.setDeltaMovement(`$this$runHelicopterEngine`.getDeltaMovement().multiply(0.8, 1.0, 0.8))
         }
      } else {
         if (!`$this$runHelicopterEngine`.getSympatheticDetonated()) {
            `$this$runHelicopterEngine`.setZRot(`$this$runHelicopterEngine`.getRoll() * (if (`$this$runHelicopterEngine`.backInputDown()) 0.9F else 0.99F))
         }

         if (applyMotion) {
            val pilot: Float = Mth.clamp.toFloat()(
               0.93499F.toDouble()
                  - 0.01 * `$this$runHelicopterEngine`.getDeltaMovement().lengthSqr()
                  + 0.07 * speed.toDouble()
                  + (double)(
                     0.001F * Mth.abs((float)`$this$runHelicopterEngine`.getDeltaMovement().normalize().dot(`$this$runHelicopterEngine`.getViewVector(1.0F)))
                  ),
               0.01,
               0.99
            )
            `$this$runHelicopterEngine`.setDeltaMovement(
               `$this$runHelicopterEngine`.getDeltaMovement()
                  .add(
                     `$this$runHelicopterEngine`.getViewVector(1.0F)
                        .scale(
                           (if (`$this$runHelicopterEngine`.getXRot() < 0.0F) -0.001 else (if (`$this$runHelicopterEngine`.getXRot() > 0.0F) 0.001 else 0.0))
                              * `$this$runHelicopterEngine`.getDeltaMovement().length()
                        )
                  )
            )
            `$this$runHelicopterEngine`.setDeltaMovement(`$this$runHelicopterEngine`.getDeltaMovement().multiply(pilot.toDouble(), 0.95, pilot.toDouble()))
         }
      }

      if (`$this$runHelicopterEngine`.isInFluidType()
         && `$this$runHelicopterEngine`.tickCount % 4 == 0
         && VehicleVecUtils.getSubmergedHeight(`$this$runHelicopterEngine`) > 0.5 * `$this$runHelicopterEngine`.getBbHeight()) {
         if (applyMotion) {
            `$this$runHelicopterEngine`.setDeltaMovement(`$this$runHelicopterEngine`.getDeltaMovement().multiply(0.6, 0.6, 0.6))
         }

         val var10001: RegistryAccess = `$this$runHelicopterEngine`.level().registryAccess()
         `$this$runHelicopterEngine`.hurt(
            ModDamageTypes.causeVehicleStrikeDamage(
               var10001,
               `$this$runHelicopterEngine`.getVehicle(),
               if (`$this$runHelicopterEngine`.getFirstPassenger() == null)
                  `$this$runHelicopterEngine`.getVehicle()
                  else
                  `$this$runHelicopterEngine`.getFirstPassenger()
            ),
            6.toFloat() + (float)(20.toDouble() * ((`$this$runHelicopterEngine`.getLastTickSpeed() - 0.4) * (`$this$runHelicopterEngine`.getLastTickSpeed() - 0.4)))
         )
         `$this$runHelicopterEngine`.setCrash(true)
      }

      val var19: Entity = `$this$runHelicopterEngine`.getFirstPassenger()
      val var10000: java.util.List = `$this$runHelicopterEngine`.getPassengers()
      val hasPassenger: Boolean = !var10000.isEmpty()
      if (`$this$runHelicopterEngine`.getHealth() > 0.1F * `$this$runHelicopterEngine`.getMaxHealth()) {
         if (var19 == null) {
            `$this$runHelicopterEngine`.setLeftInputDown(false)
            `$this$runHelicopterEngine`.setRightInputDown(false)
            `$this$runHelicopterEngine`.setForwardInputDown(false)
            `$this$runHelicopterEngine`.setBackInputDown(false)
            `$this$runHelicopterEngine`.setUpInputDown(false)
            `$this$runHelicopterEngine`.setDownInputDown(false)
            if (!`$this$runHelicopterEngine`.isWreck()) {
               `$this$runHelicopterEngine`.setRoll(`$this$runHelicopterEngine`.getRoll() * 0.99F)
               `$this$runHelicopterEngine`.setXRot(
                  `$this$runHelicopterEngine`.getXRot()
                     - 0.5F * (float)`$this$runHelicopterEngine`.getDeltaMovement().dot(`$this$runHelicopterEngine`.getViewVector(1.0F))
               )
               `$this$runHelicopterEngine`.setRoll(
                  `$this$runHelicopterEngine`.getRoll()
                     - 0.5F * (float)`$this$runHelicopterEngine`.getDeltaMovement().dot(`$this$runHelicopterEngine`.getRightVec(1.0F))
               )
            }

            if (!hasPassenger && `$this$runHelicopterEngine`.getEngineStartOver()) {
               `$this$runHelicopterEngine`.setPower(
                  org.joml.Math.max(`$this$runHelicopterEngine`.getPower() * 0.99F, if (`$this$runHelicopterEngine`.onGround()) 0.0F else 0.048F)
               )
            }
         } else {
            if (`$this$runHelicopterEngine`.getHoverMode()) {
               `$this$runHelicopterEngine`.setRoll(`$this$runHelicopterEngine`.getRoll() * 0.97F)
               `$this$runHelicopterEngine`.setRoll(
                  `$this$runHelicopterEngine`.getRoll()
                     - 0.5F * (float)`$this$runHelicopterEngine`.getDeltaMovement().dot(`$this$runHelicopterEngine`.getRightVec(1.0F))
               )
               `$this$runHelicopterEngine`.setXRot(`$this$runHelicopterEngine`.getXRot() * 0.97F)
               `$this$runHelicopterEngine`.setXRot(
                  `$this$runHelicopterEngine`.getXRot()
                     - 0.5F * (float)`$this$runHelicopterEngine`.getDeltaMovement().dot(`$this$runHelicopterEngine`.getViewVector(1.0F))
               )
               rollSpeed *= 0.05F
               yawSpeed *= 0.5F
               pitchSpeed *= 0.2F
               if (applyMotion) {
                  `$this$runHelicopterEngine`.setDeltaMovement(`$this$runHelicopterEngine`.getDeltaMovement().multiply(0.95, 1.0, 0.95))
               }
            }

            if (`$this$runHelicopterEngine`.rightInputDown()) {
               `$this$runHelicopterEngine`.setHoldTick(`$this$runHelicopterEngine`.getHoldTick() + 1)
               `$this$runHelicopterEngine`.setDeltaRot(
                  `$this$runHelicopterEngine`.getDeltaRot()
                     - 1.0F * org.joml.Math.min.toFloat()(`$this$runHelicopterEngine`.getHoldTick(), 7) * `$this$runHelicopterEngine`.getPower()
               )
            } else if (`$this$runHelicopterEngine`.leftInputDown()) {
               `$this$runHelicopterEngine`.setHoldTick(`$this$runHelicopterEngine`.getHoldTick() + 1)
               `$this$runHelicopterEngine`.setDeltaRot(
                  `$this$runHelicopterEngine`.getDeltaRot()
                     + 1.0F * org.joml.Math.min.toFloat()(`$this$runHelicopterEngine`.getHoldTick(), 7) * `$this$runHelicopterEngine`.getPower()
               )
            } else {
               `$this$runHelicopterEngine`.setHoldTick(0)
            }

            `$this$runHelicopterEngine`.setXRot(
               `$this$runHelicopterEngine`.getXRot()
                  + (if (`$this$runHelicopterEngine`.onGround()) 0.0F else 1.5F)
                     * pitchSpeed
                     * `$this$runHelicopterEngine`.getMouseMoveSpeedY()
                     * `$this$runHelicopterEngine`.getSynchedPropellerRot()
            )
            `$this$runHelicopterEngine`.setZRot(
               `$this$runHelicopterEngine`.getRoll()
                  - rollSpeed
                     * (
                        `$this$runHelicopterEngine`.getDeltaRot()
                           + (if (`$this$runHelicopterEngine`.onGround()) 0.0F else 0.25F)
                              * `$this$runHelicopterEngine`.getMouseMoveSpeedX()
                              * `$this$runHelicopterEngine`.getSynchedPropellerRot()
                     )
            )
            `$this$runHelicopterEngine`.setYRot(
               `$this$runHelicopterEngine`.getYRot()
                  + yawSpeed
                     * Mth.clamp(
                        (if (`$this$runHelicopterEngine`.onGround()) 0.1F else 2.0F)
                              * `$this$runHelicopterEngine`.getMouseMoveSpeedX()
                              * `$this$runHelicopterEngine`.getSynchedPropellerRot()
                           + (float)(if (`$this$runHelicopterEngine`.getSubEngineDamaged()) 25 else 0) * `$this$runHelicopterEngine`.getSynchedPropellerRot(),
                        -10.0F,
                        10.0F
                     )
            )
            `$this$runHelicopterEngine`.setYRot(
               `$this$runHelicopterEngine`.getYRot()
                  + BaseHelicopterTailRotor.step(
                     `$this$runHelicopterEngine`,
                     engineInfo,
                     HelicopterPedals.direction(`$this$runHelicopterEngine`.getVehicleFlightControlBits()),
                     `$this$runHelicopterEngine`.getSubEngineDamaged()
                  )
            )
            if (`$this$runHelicopterEngine`.onGround()) {
               `$this$runHelicopterEngine`.setHoverMode(false)
               `$this$runHelicopterEngine`.setZRot(`$this$runHelicopterEngine`.getRoll() * 0.98F)
               `$this$runHelicopterEngine`.setXRot(`$this$runHelicopterEngine`.getXRot() * 0.98F)
            }
         }

         if (!`$this$runHelicopterEngine`.hasOperationalPower(energyCost)) {
            `$this$runHelicopterEngine`.setPower(`$this$runHelicopterEngine`.getPower() * 0.995F)
            `$this$runHelicopterEngine`.setForwardInputDown(false)
            `$this$runHelicopterEngine`.setBackInputDown(false)
            `$this$runHelicopterEngine`.setEngineStart(false)
            `$this$runHelicopterEngine`.setEngineStartOver(false)
         } else if (applyMotion && var19 != null && !`$this$runHelicopterEngine`.level().isClientSide) {
            if (`$this$runHelicopterEngine`.upInputDown()) {
               `$this$runHelicopterEngine`.setUpInputDown(false)
               `$this$runHelicopterEngine`.setHoverMode(!`$this$runHelicopterEngine`.getHoverMode())
            }

            if (!`$this$runHelicopterEngine`.getEngineStart() && BaseHelicopterLevers.move(`$this$runHelicopterEngine`, var19) > 0.0) {
               `$this$runHelicopterEngine`.setEngineStart(true)
               `$this$runHelicopterEngine`.level()
                  .playSound(null, `$this$runHelicopterEngine`, engineInfo.getEngineStartSound(), `$this$runHelicopterEngine`.getSoundSource(), 3.0F, 1.0F)
            }

            if (`$this$runHelicopterEngine`.getEngineStart() && !`$this$runHelicopterEngine`.getEngineStartOver()) {
               `$this$runHelicopterEngine`.setPower(org.joml.Math.min(`$this$runHelicopterEngine`.getPower() + 0.0012F * powerAdd, 0.045F))
            } else if (`$this$runHelicopterEngine`.getEngineStartOver()) {
               `$this$runHelicopterEngine`.setPower(BaseHelicopterLevers.power(`$this$runHelicopterEngine`, engineInfo, `$this$runHelicopterEngine`.getPower()))
            }

            `$this$runHelicopterEngine`.setHoldPowerTick(0)
         } else {
            val var23: Boolean = `$this$runHelicopterEngine`.forwardInputDown()
            val down: Boolean = `$this$runHelicopterEngine`.downInputDown()
            if (`$this$runHelicopterEngine`.upInputDown()) {
               `$this$runHelicopterEngine`.setUpInputDown(false)
               `$this$runHelicopterEngine`.setHoverMode(!`$this$runHelicopterEngine`.getHoverMode())
            }

            if (!`$this$runHelicopterEngine`.getEngineStart() && var23) {
               `$this$runHelicopterEngine`.setEngineStart(true)
               `$this$runHelicopterEngine`.level()
                  .playSound(null, `$this$runHelicopterEngine`, engineInfo.getEngineStartSound(), `$this$runHelicopterEngine`.getSoundSource(), 3.0F, 1.0F)
            }

            if (var23 && `$this$runHelicopterEngine`.getEngineStartOver()) {
               `$this$runHelicopterEngine`.setHoldPowerTick(`$this$runHelicopterEngine`.getHoldPowerTick() + 1)
               `$this$runHelicopterEngine`.setPower(
                  org.joml.Math.min(
                     `$this$runHelicopterEngine`.getPower() + 7.0E-4F * powerAdd * org.joml.Math.min.toFloat()(`$this$runHelicopterEngine`.getHoldPowerTick(), 10),
                     0.12F
                  )
               )
            }

            if (`$this$runHelicopterEngine`.getEngineStartOver()) {
               if (down) {
                  `$this$runHelicopterEngine`.setHoldPowerTick(`$this$runHelicopterEngine`.getHoldPowerTick() + 1)
                  `$this$runHelicopterEngine`.setPower(
                     org.joml.Math.max(
                        `$this$runHelicopterEngine`.getPower()
                           - 0.001F * powerReduce * org.joml.Math.min.toFloat()(`$this$runHelicopterEngine`.getHoldPowerTick(), 5),
                        if (`$this$runHelicopterEngine`.onGround()) 0.0F else 0.035F / lift
                     )
                  )
               } else if (`$this$runHelicopterEngine`.backInputDown()) {
                  `$this$runHelicopterEngine`.setHoldPowerTick(`$this$runHelicopterEngine`.getHoldPowerTick() + 1)
                  `$this$runHelicopterEngine`.setPower(
                     org.joml.Math.max(
                        `$this$runHelicopterEngine`.getPower()
                           - 0.001F * powerReduce * org.joml.Math.min.toFloat()(`$this$runHelicopterEngine`.getHoldPowerTick(), 5),
                        if (`$this$runHelicopterEngine`.onGround()) 0.0F else 0.058F / lift
                     )
                  )
               }
            }

            if (`$this$runHelicopterEngine`.getEngineStart() && !`$this$runHelicopterEngine`.getEngineStartOver()) {
               `$this$runHelicopterEngine`.setPower(org.joml.Math.min(`$this$runHelicopterEngine`.getPower() + 0.0012F * powerAdd, 0.045F))
            }

            if (!var23 && !down && !`$this$runHelicopterEngine`.backInputDown() && `$this$runHelicopterEngine`.getEngineStartOver()) {
               val var27: Float = (if (`$this$runHelicopterEngine`.getHoverMode()) 0.01F else 0.002F)
                  * (float)`$this$runHelicopterEngine`.getDeltaMovement().y()
               `$this$runHelicopterEngine`.setPower(
                  if (`$this$runHelicopterEngine`.getDeltaMovement().y() < 0.0)
                     org.joml.Math.min(`$this$runHelicopterEngine`.getPower() - var27, 0.12F)
                     else
                     org.joml.Math.max(`$this$runHelicopterEngine`.getPower() - (if (`$this$runHelicopterEngine`.onGround()) 0.25F * var27 else var27), 0.0F)
               )
               `$this$runHelicopterEngine`.setHoldPowerTick(0)
            }
         }
      } else if (`$this$runHelicopterEngine`.getEngineStartOver()) {
         `$this$runHelicopterEngine`.setPower(
            org.joml.Math.max(
               `$this$runHelicopterEngine`.getPower() - (if (`$this$runHelicopterEngine`.isWreck()) 6.0E-4F else 3.0E-4F),
               if (`$this$runHelicopterEngine`.onGround()) 0.0F else 0.04F
            )
         )
         if (!`$this$runHelicopterEngine`.onGround()) {
            `$this$runHelicopterEngine`.setDestroyRot(
               `$this$runHelicopterEngine`.getDestroyRot() + (if (`$this$runHelicopterEngine`.isWreck()) 0.2F else 0.06F)
            )
         }

         `$this$runHelicopterEngine`.setDestroyRot(
            `$this$runHelicopterEngine`.getDestroyRot() * (if (`$this$runHelicopterEngine`.onGround()) 0.99F else 0.994F)
         )
         val var20: Float = -15 - `$this$runHelicopterEngine`.getXRot()
         val var21: Float = -35 - `$this$runHelicopterEngine`.getRoll()
         `$this$runHelicopterEngine`.setXRot(`$this$runHelicopterEngine`.getXRot() + var20 * 0.2F * `$this$runHelicopterEngine`.getSynchedPropellerRot())
         `$this$runHelicopterEngine`.setYRot(`$this$runHelicopterEngine`.getYRot() + `$this$runHelicopterEngine`.getDestroyRot())
         `$this$runHelicopterEngine`.setZRot(`$this$runHelicopterEngine`.getRoll() + var21 * 0.75F * `$this$runHelicopterEngine`.getSynchedPropellerRot())
         if (applyMotion) {
            `$this$runHelicopterEngine`.setDeltaMovement(
               `$this$runHelicopterEngine`.getDeltaMovement()
                  .add(`$this$runHelicopterEngine`.getViewVector(1.0F).scale((double)-0.006F * (double)`$this$runHelicopterEngine`.getDestroyRot()))
            )
         }
      }

      if (`$this$runHelicopterEngine`.getMainEngineDamaged()) {
         `$this$runHelicopterEngine`.setPower(`$this$runHelicopterEngine`.getPower() * 0.98F)
      }

      `$this$runHelicopterEngine`.setDeltaRot(`$this$runHelicopterEngine`.getDeltaRot() * 0.9F)
      `$this$runHelicopterEngine`.setSynchedPropellerRot(
         Mth.lerp(0.18F, `$this$runHelicopterEngine`.getSynchedPropellerRot(), `$this$runHelicopterEngine`.getPower())
      )
      `$this$runHelicopterEngine`.advanceHelicopterRotorDegrees(225.0F * `$this$runHelicopterEngine`.getSynchedPropellerRot())
      `$this$runHelicopterEngine`.setSynchedPropellerRot(`$this$runHelicopterEngine`.getSynchedPropellerRot() * 0.9995F)
      if (`$this$runHelicopterEngine`.getEngineStart()) {
         `$this$runHelicopterEngine`.consumeOperationalPower((int)(energyCost.toFloat() * 8.3333F * Mth.abs(`$this$runHelicopterEngine`.getPower())))
      }

      if (applyMotion) {
         `$this$runHelicopterEngine`.setDeltaMovement(
            `$this$runHelicopterEngine`.getDeltaMovement()
               .add(`$this$runHelicopterEngine`.getUpVec(1.0F).scale((double)(`$this$runHelicopterEngine`.getSynchedPropellerRot() * lift * 0.66F)))
         )
      }

      if (`$this$runHelicopterEngine`.getPower() > 0.04F) {
         `$this$runHelicopterEngine`.setEngineStart(true)
         `$this$runHelicopterEngine`.setEngineStartOver(true)
      }

      if (`$this$runHelicopterEngine`.getPower() < 4.0E-4F) {
         `$this$runHelicopterEngine`.setEngineStart(false)
         `$this$runHelicopterEngine`.setEngineStartOver(false)
      }
   }

   @JvmStatic
   public fun VehicleEntity.aircraftEngine(engineInfo: Aircraft) {
      var powerAdd: Float = engineInfo.getIncrement()
      val powerReduce: Float = engineInfo.getDecrement()
      val pitchSpeed: Float = engineInfo.getPitchSpeed()
      val yawSpeed: Float = engineInfo.getYawSpeed()
      val rollSpeed: Float = engineInfo.getRollSpeed()
      val lift: Float = engineInfo.getLiftSpeed()
      val speedRate: Float = engineInfo.getSpeedRate()
      val resistance: Double = engineInfo.getResistance() * (if (`$this$aircraftEngine`.downInputDown()) 1.5 else 1.0)
      val gearRotateAngle: Float = engineInfo.getGearRotateAngle()
      val energyCost: Int = (int)(engineInfo.getEnergyCostRate() * Mth.abs(`$this$aircraftEngine`.getPower()))
      val speedSqr: Double = `$this$aircraftEngine`.getDeltaMovement().lengthSqr()
      val speed: Double = `$this$aircraftEngine`.getDeltaMovement().length()
      val dotViewVector: Double = `$this$aircraftEngine`.getDeltaMovement().dot(`$this$aircraftEngine`.getViewVector(1.0F))
      val normalizeDotViewVector: Double = `$this$aircraftEngine`.getDeltaMovement().normalize().dot(`$this$aircraftEngine`.getViewVector(1.0F))
      var f: Float = Mth.clamp.toFloat()(0.96 - 0.0017 * resistance * speedSqr - 1.0E-5 * (double)(1.toFloat() - Mth.abs(normalizeDotViewVector.toFloat())), 0.01, 0.99)
      if (`$this$aircraftEngine`.onGround()) {
         if (`$this$aircraftEngine`.isWreck()) {
            `$this$aircraftEngine`.setDeltaMovement(`$this$aircraftEngine`.getDeltaMovement().multiply(0.9, 1.0, 0.9))
         }

         f = 0.497F + 0.45F * Mth.abs(normalizeDotViewVector.toFloat())
         `$this$aircraftEngine`.setDeltaMovement(
            `$this$aircraftEngine`.getDeltaMovement().add(`$this$aircraftEngine`.getViewVector(1.0F).normalize().scale(0.05 * dotViewVector))
         )
      } else {
         `$this$aircraftEngine`.setDeltaMovement(
            `$this$aircraftEngine`.getDeltaMovement()
               .add(`$this$aircraftEngine`.getViewVector(1.0F).scale((if (dotViewVector > 0.0) 0.04 else -0.04) * dotViewVector))
         )
      }

      `$this$aircraftEngine`.setDeltaMovement(`$this$aircraftEngine`.getDeltaMovement().multiply(f.toDouble(), f.toDouble(), f.toDouble()))
      if (`$this$aircraftEngine`.isInFluidType() && `$this$aircraftEngine`.tickCount % 4 == 0) {
         `$this$aircraftEngine`.setDeltaMovement(`$this$aircraftEngine`.getDeltaMovement().multiply(0.6, 0.6, 0.6))
         if (`$this$aircraftEngine`.getLastTickSpeed() > 0.4) {
            val var10001: RegistryAccess = `$this$aircraftEngine`.level().registryAccess()
            `$this$aircraftEngine`.hurt(
               ModDamageTypes.causeVehicleStrikeDamage(
                  var10001,
                  `$this$aircraftEngine`,
                  if (`$this$aircraftEngine`.getFirstPassenger() == null) `$this$aircraftEngine` else `$this$aircraftEngine`.getFirstPassenger()
               ),
               (float)(20.toDouble() * ((`$this$aircraftEngine`.getLastTickSpeed() - 0.4) * (`$this$aircraftEngine`.getLastTickSpeed() - 0.4)))
            )
         }

         `$this$aircraftEngine`.setCrash(true)
      }

      if (!`$this$aircraftEngine`.hasOperationalPower(energyCost)) {
         `$this$aircraftEngine`.setForwardInputDown(false)
         `$this$aircraftEngine`.setBackInputDown(false)
         `$this$aircraftEngine`.setEngineStart(false)
         `$this$aircraftEngine`.setEngineStartOver(false)
         `$this$aircraftEngine`.setPower(`$this$aircraftEngine`.getPower() * 0.996F)
         `$this$aircraftEngine`.setDeltaMovement(`$this$aircraftEngine`.getDeltaMovement().multiply(0.998, 1.0, 0.998))
      } else {
         `$this$aircraftEngine`.consumeOperationalPower(energyCost)
      }

      if (`$this$aircraftEngine`.getHealth() > 0.1F * `$this$aircraftEngine`.getMaxHealth()) {
         if (`$this$aircraftEngine`.getPassengers().isEmpty() || `$this$aircraftEngine`.isInFluidType()) {
            `$this$aircraftEngine`.setLeftInputDown(false)
            `$this$aircraftEngine`.setRightInputDown(false)
            `$this$aircraftEngine`.setForwardInputDown(false)
            `$this$aircraftEngine`.setBackInputDown(false)
            if (`$this$aircraftEngine`.onGround()) {
               `$this$aircraftEngine`.setPower(`$this$aircraftEngine`.getPower() * 0.95F)
               `$this$aircraftEngine`.setDeltaMovement(`$this$aircraftEngine`.getDeltaMovement().multiply(0.94, 1.0, 0.94))
            } else {
               `$this$aircraftEngine`.setPower(`$this$aircraftEngine`.getPower() * 0.995F)
               `$this$aircraftEngine`.setXRot(Mth.clamp(`$this$aircraftEngine`.getXRot() + 0.1F, -89.0F, 89.0F))
            }
         }

         if (`$this$aircraftEngine`.getFirstPassenger() != null) {
            if (!`$this$aircraftEngine`.getEngineStart() && `$this$aircraftEngine`.forwardInputDown() && `$this$aircraftEngine`.getPower() > 0.01F) {
               `$this$aircraftEngine`.setEngineStart(true)
               `$this$aircraftEngine`.level()
                  .playSound(null, `$this$aircraftEngine`, engineInfo.getEngineStartSound(), `$this$aircraftEngine`.getSoundSource(), 3.0F, 1.0F)
            }

            if (`$this$aircraftEngine`.sprintInputDown() || `$this$aircraftEngine`.onGround()) {
               powerAdd *= 1.6F
            }

            if (`$this$aircraftEngine`.hasOperationalPower(energyCost)) {
               val var28: Any = if (!`$this$aircraftEngine`.sprintInputDown() && !`$this$aircraftEngine`.onGround())
                  (if (`$this$aircraftEngine`.getPower() > 1.0F) (double)`$this$aircraftEngine`.getPower() - 0.012 else 1)
                  else
                  3
               if (`$this$aircraftEngine`.forwardInputDown()) {
                  `$this$aircraftEngine`.setPower(
                     Mth.clamp.toFloat()((double)(`$this$aircraftEngine`.getPower() + 0.006F * powerAdd), -0.1, (var28 as java.lang.Number).doubleValue())
                  )
               }

               if (`$this$aircraftEngine`.backInputDown()) {
                  `$this$aircraftEngine`.setPower(
                     org.joml.Math.max(`$this$aircraftEngine`.getPower() - 0.006F * powerReduce, if (`$this$aircraftEngine`.onGround()) -0.2F else 0.025F)
                  )
               }
            }

            if (!`$this$aircraftEngine`.onGround()) {
               if (`$this$aircraftEngine`.rightInputDown()) {
                  `$this$aircraftEngine`.setHoldTick(`$this$aircraftEngine`.getHoldTick() + 1)
                  `$this$aircraftEngine`.setDeltaRot(
                     `$this$aircraftEngine`.getDeltaRot() - 0.05F * org.joml.Math.min.toFloat()(`$this$aircraftEngine`.getHoldTick(), 12)
                  )
               } else if (`$this$aircraftEngine`.leftInputDown()) {
                  `$this$aircraftEngine`.setHoldTick(`$this$aircraftEngine`.getHoldTick() + 1)
                  `$this$aircraftEngine`.setDeltaRot(
                     `$this$aircraftEngine`.getDeltaRot() + 0.05F * org.joml.Math.min.toFloat()(`$this$aircraftEngine`.getHoldTick(), 12)
                  )
               } else {
                  `$this$aircraftEngine`.setHoldTick(0)
               }
            } else {
               `$this$aircraftEngine`.setHoldTick(0)
            }

            if (`$this$aircraftEngine`.downInputDown()) {
               if (`$this$aircraftEngine`.onGround()) {
                  `$this$aircraftEngine`.setPower(`$this$aircraftEngine`.getPower() * 0.92F)
                  `$this$aircraftEngine`.setDeltaMovement(`$this$aircraftEngine`.getDeltaMovement().multiply(0.97, 1.0, 0.97))
               } else {
                  `$this$aircraftEngine`.setPower(
                     org.joml.Math.max(`$this$aircraftEngine`.getPower() * 0.97F, if (`$this$aircraftEngine`.onGround()) -0.3F else 0.025F)
                  )
               }

               `$this$aircraftEngine`.setPlaneBreak(org.joml.Math.min(`$this$aircraftEngine`.getPlaneBreak() + 10.toFloat(), 60.0F))
            }
         }

         val var31: Float = 0.3F + 3.2F * Mth.abs(VectorTool.calculateY(`$this$aircraftEngine`.getRoll()))
         var addY: Float = Mth.clamp(org.joml.Math.max(0.24F * speed.toFloat(), 0.0F) * `$this$aircraftEngine`.getMouseMoveSpeedX(), -var31, var31)
         if (`$this$aircraftEngine`.onGround()) {
            addY = Mth.clamp(Mth.clamp(0.6F * speed.toFloat(), 0.0F, 0.75F) * `$this$aircraftEngine`.getMouseMoveSpeedX(), -1.0F, 1.0F)
         }

         val force: Float = Mth.clamp(Mth.clamp(dotViewVector - 0.24, 0.1, 0.2).toFloat() * `$this$aircraftEngine`.getMouseMoveSpeedY(), -3.5F, 3.5F)
         val addZ: Float = `$this$aircraftEngine`.getDeltaRot()
            - (
                  if (!`$this$aircraftEngine`.onGround() && !(Mth.abs(`$this$aircraftEngine`.getRoll()) > 60.0F))
                     0.02F * (60 - Mth.abs(`$this$aircraftEngine`.getRoll())) / 60
                     else
                     0.0F
               )
               * `$this$aircraftEngine`.getMouseMoveSpeedX()
               * dotViewVector.toFloat()
         `$this$aircraftEngine`.setYRot(`$this$aircraftEngine`.getYRot() + yawSpeed * addY)
         if (!`$this$aircraftEngine`.onGround()) {
            `$this$aircraftEngine`.setXRot(`$this$aircraftEngine`.getXRot() + pitchSpeed * force)
            if (`$this$aircraftEngine`.tickCount > 5) {
               INSTANCE.updateRotation(`$this$aircraftEngine`)
            }

            if (`$this$aircraftEngine`.getRoll() > 0.0F && addY < 0.0F || `$this$aircraftEngine`.getRoll() < 0.0F && addY > 0.0F) {
               addY = addY * Mth.clamp(1.0F - Mth.abs(`$this$aircraftEngine`.getRoll()) / 45.toFloat(), 0.0F, 1.0F)
            }

            `$this$aircraftEngine`.setZRot(`$this$aircraftEngine`.getRoll() - rollSpeed * addZ)
         }

         if (!`$this$aircraftEngine`.onGround()) {
            val vd: Float = 1 - Mth.clamp((Mth.abs(`$this$aircraftEngine`.getXRot()) - 60.toFloat()) / 90.toFloat(), 0.0F, 1.0F)
            val flapY: Float = Mth.clamp(Mth.abs(`$this$aircraftEngine`.getRoll()) / 90.toFloat(), 0.0F, 1.0F)
            if (`$this$aircraftEngine`.getRoll() > 0.0F) {
               `$this$aircraftEngine`.setZRot(`$this$aircraftEngine`.getRoll() - org.joml.Math.min(flapY, `$this$aircraftEngine`.getRoll()))
            } else if (`$this$aircraftEngine`.getRoll() < 0.0F) {
               `$this$aircraftEngine`.setZRot(`$this$aircraftEngine`.getRoll() + org.joml.Math.min(flapY, -`$this$aircraftEngine`.getRoll()))
            }

            `$this$aircraftEngine`.setRoll(`$this$aircraftEngine`.getRoll() * vd)
         }

         `$this$aircraftEngine`.setPropellerRot(`$this$aircraftEngine`.getPropellerRot() + 30.toFloat() * `$this$aircraftEngine`.getPower())
         if (engineInfo.getHasGear()) {
            if (`$this$aircraftEngine`.upInputDown()) {
               `$this$aircraftEngine`.setUpInputDown(false)
               if (`$this$aircraftEngine`.getSynchedGearRot() == 0.0F && !`$this$aircraftEngine`.onGround()) {
                  `$this$aircraftEngine`.setGearUp(true)
               } else if (`$this$aircraftEngine`.getSynchedGearRot() == 1.0F) {
                  `$this$aircraftEngine`.setGearUp(false)
               }
            }

            `$this$aircraftEngine`.setSynchedGearRot(
               if (`$this$aircraftEngine`.getGearUp())
                  org.joml.Math.min(`$this$aircraftEngine`.getSynchedGearRot() + 0.05F, 1.0F)
                  else
                  org.joml.Math.max(`$this$aircraftEngine`.getSynchedGearRot() - 0.05F, 0.0F)
            )
            `$this$aircraftEngine`.setGearRot(`$this$aircraftEngine`.getSynchedGearRot() * gearRotateAngle)
         }

         val var36: Float = (1 - Mth.abs(`$this$aircraftEngine`.getRoll()) / 90)
               * Mth.clamp(`$this$aircraftEngine`.getMouseMoveSpeedY() * 3.toFloat(), -15.0F, 15.0F)
            - VectorTool.calculateY(`$this$aircraftEngine`.getRoll()) * Mth.clamp(`$this$aircraftEngine`.getMouseMoveSpeedX() * 3.toFloat(), -15.0F, 15.0F)
         `$this$aircraftEngine`.setFlap1LRot(Mth.clamp(-var36 - 15.toFloat() * addZ - `$this$aircraftEngine`.getPlaneBreak(), -15.0F, 15.0F))
         `$this$aircraftEngine`.setFlap1RRot(Mth.clamp(-var36 + 15.toFloat() * addZ - `$this$aircraftEngine`.getPlaneBreak(), -15.0F, 15.0F))
         `$this$aircraftEngine`.setFlap1L2Rot(Mth.clamp(-var36 - 15.toFloat() * addZ + `$this$aircraftEngine`.getPlaneBreak(), -15.0F, 15.0F))
         `$this$aircraftEngine`.setFlap1R2Rot(Mth.clamp(-var36 + 15.toFloat() * addZ + `$this$aircraftEngine`.getPlaneBreak(), -15.0F, 15.0F))
         `$this$aircraftEngine`.setFlap2LRot(Mth.clamp(var36 - 15.toFloat() * addZ, -15.0F, 15.0F))
         `$this$aircraftEngine`.setFlap2RRot(Mth.clamp(var36 + 15.toFloat() * addZ, -15.0F, 15.0F))
         `$this$aircraftEngine`.setFlap3Rot(
            (
                  (1.toFloat() - Mth.abs(`$this$aircraftEngine`.getRoll()) / 90.toFloat())
                        * Mth.clamp(`$this$aircraftEngine`.getMouseMoveSpeedX() * 3.toFloat(), -15.0F, 15.0F)
                     + VectorTool.calculateY(`$this$aircraftEngine`.getRoll())
                        * Mth.clamp(`$this$aircraftEngine`.getMouseMoveSpeedY() * 3.toFloat(), -15.0F, 15.0F)
               )
               * 5.toFloat()
         )
      } else {
         `$this$aircraftEngine`.setPower(
            org.joml.Math.max(
               `$this$aircraftEngine`.getPower() - (if (`$this$aircraftEngine`.onGround()) 0.03F else 3.0E-4F),
               if (`$this$aircraftEngine`.onGround()) 0.0F else 0.02F
            )
         )
         if (`$this$aircraftEngine`.onGround()) {
            `$this$aircraftEngine`.setDestroyRot(`$this$aircraftEngine`.getDestroyRot() * 0.95F)
         } else {
            `$this$aircraftEngine`.setDestroyRot(`$this$aircraftEngine`.getDestroyRot() + 0.1F)
         }

         `$this$aircraftEngine`.setXRot(
            `$this$aircraftEngine`.getXRot() + (90.toFloat() - `$this$aircraftEngine`.getXRot()) * 0.001F * `$this$aircraftEngine`.getDestroyRot()
         )
         `$this$aircraftEngine`.setZRot(`$this$aircraftEngine`.getRoll() - `$this$aircraftEngine`.getDestroyRot())
         `$this$aircraftEngine`.setDeltaMovement(`$this$aircraftEngine`.getDeltaMovement().add(0.0, -0.03, 0.0))
         `$this$aircraftEngine`.setDeltaMovement(
            `$this$aircraftEngine`.getDeltaMovement().add(0.0, (double)(-`$this$aircraftEngine`.getDestroyRot()) * 0.005, 0.0)
         )
      }

      `$this$aircraftEngine`.setDeltaRot(`$this$aircraftEngine`.getDeltaRot() * 0.9F)
      `$this$aircraftEngine`.setPlaneBreak(`$this$aircraftEngine`.getPlaneBreak() * 0.8F)
      if (`$this$aircraftEngine`.onGround()) {
         `$this$aircraftEngine`.setPower(`$this$aircraftEngine`.getPower() * 0.995F)
      }

      if (`$this$aircraftEngine`.getMainEngineDamaged()) {
         `$this$aircraftEngine`.setPower(`$this$aircraftEngine`.getPower() * 0.96F)
      }

      if (`$this$aircraftEngine`.getSubEngineDamaged()) {
         `$this$aircraftEngine`.setPower(`$this$aircraftEngine`.getPower() * 0.96F)
      }

      `$this$aircraftEngine`.setDeltaMovement(
         `$this$aircraftEngine`.getDeltaMovement()
            .add(
               `$this$aircraftEngine`.getUpVec(1.0F)
                  .scale(
                     (double)(1.toFloat() - Mth.abs((float)`$this$aircraftEngine`.getDeltaMovement().normalize().dot(`$this$aircraftEngine`.getUpVec(1.0F))))
                        * speed
                        * 0.008
                        * lift.toDouble()
                        * (
                           (double)(
                                 (
                                       `$this$aircraftEngine`.getFlap1LRot()
                                          + `$this$aircraftEngine`.getFlap1RRot()
                                          + `$this$aircraftEngine`.getFlap1L2Rot()
                                          + `$this$aircraftEngine`.getFlap1R2Rot()
                                    )
                                    / 50.toFloat()
                              )
                              + Mth.clamp(4.toDouble() - 0.25 * Mth.abs.toDouble()(dotViewVector.toFloat()), 1.0, 4.0)
                        )
                  )
            )
      )
      `$this$aircraftEngine`.setDeltaMovement(
         `$this$aircraftEngine`.getDeltaMovement()
            .add(`$this$aircraftEngine`.getViewVector(1.0F).scale(0.047 * (double)`$this$aircraftEngine`.getPower() * speedRate.toDouble()))
      )
      val var37: Double = 0.05 * `$this$aircraftEngine`.getDeltaMovement().dot(`$this$aircraftEngine`.getUpVec(1.0F).scale(-1.0))
      if (!`$this$aircraftEngine`.onGround() && `$this$aircraftEngine`.tickCount > 10 && var37 > 0.05 && Mth.abs(`$this$aircraftEngine`.getXRot()) < 25.0F) {
         `$this$aircraftEngine`.setDeltaMovement(`$this$aircraftEngine`.getDeltaMovement().add(`$this$aircraftEngine`.getViewVector(1.0F).scale(var37)))
      }

      if (`$this$aircraftEngine`.getPower() > 0.2F) {
         `$this$aircraftEngine`.setEngineStart(true)
         `$this$aircraftEngine`.setEngineStartOver(true)
      }

      if (`$this$aircraftEngine`.getPower() < 4.0E-4F) {
         `$this$aircraftEngine`.setEngineStart(false)
         `$this$aircraftEngine`.setEngineStartOver(false)
      }
   }

   private fun updateRotation(entity: VehicleEntity) {
      val d0: Vec3 = entity.getDeltaMovement().add(0.0, -0.36, 0.0)
      if (Mth.abs(entity.getXRot()) < 60.0F) {
         entity.setYRot(entity.getYRot() + 0.01F * Mth.wrapDegrees.toFloat()(-VehicleVecUtils.getYRotFromVector(d0) - entity.getYRot().toDouble()))
      }

      if (Mth.abs(entity.getXRot()) < 90.0F) {
         entity.setXRot(entity.getXRot() + 0.01F * Mth.wrapDegrees.toFloat()(-VehicleVecUtils.getXRotFromVector(d0) - entity.getXRot().toDouble()))
      }
   }

   @JvmStatic
   public fun VehicleEntity.tomEngine(engineInfo: Tom6) {
      val powerAdd: Float = engineInfo.getIncrement()
      val powerReduce: Float = engineInfo.getDecrement()
      val pitchSpeed: Float = engineInfo.getPitchSpeed()
      val yawSpeed: Float = engineInfo.getYawSpeed()
      val rollSpeed: Float = engineInfo.getRollSpeed()
      val lift: Float = engineInfo.getLiftSpeed()
      val speedRate: Float = engineInfo.getSpeedRate()
      val energyCost: Int = (int)(engineInfo.getEnergyCostRate() * Mth.abs(`$this$tomEngine`.getPower()))
      val f: Float = Mth.clamp.toFloat()(
         org.joml.Math.max((double)(if (`$this$tomEngine`.onGround()) 0.96F else 1.0F) - 0.015 * `$this$tomEngine`.getDeltaMovement().lengthSqr(), 0.5)
            + (double)(1.0E-4F * Mth.abs((float)`$this$tomEngine`.getDeltaMovement().normalize().dot(`$this$tomEngine`.getViewVector(1.0F)))),
         0.01,
         0.99
      )
      `$this$tomEngine`.setDeltaMovement(
         `$this$tomEngine`.getDeltaMovement()
            .add(
               `$this$tomEngine`.getDeltaMovement()
                  .normalize()
                  .vectorTo(`$this$tomEngine`.getViewVector(1.0F))
                  .normalize()
                  .scale(`$this$tomEngine`.getDeltaMovement().length() * 0.05)
            )
      )
      `$this$tomEngine`.setDeltaMovement(`$this$tomEngine`.getDeltaMovement().multiply(f.toDouble(), f.toDouble(), f.toDouble()))
      if (`$this$tomEngine`.isInFluidType() && `$this$tomEngine`.tickCount % 4 == 0) {
         `$this$tomEngine`.setDeltaMovement(`$this$tomEngine`.getDeltaMovement().multiply(0.6, 0.6, 0.6))
         if (`$this$tomEngine`.getLastTickSpeed() > 0.4) {
            val var10001: RegistryAccess = `$this$tomEngine`.level().registryAccess()
            `$this$tomEngine`.hurt(
               ModDamageTypes.causeVehicleStrikeDamage(
                  var10001, `$this$tomEngine`, if (`$this$tomEngine`.getFirstPassenger() == null) `$this$tomEngine` else `$this$tomEngine`.getFirstPassenger()
               ),
               (float)(20.toDouble() * ((`$this$tomEngine`.getLastTickSpeed() - 0.4) * (`$this$tomEngine`.getLastTickSpeed() - 0.4)))
            )
         }
      }

      val passenger: Entity = `$this$tomEngine`.getFirstPassenger()
      if (!`$this$tomEngine`.hasOperationalPower(energyCost)) {
         `$this$tomEngine`.setForwardInputDown(false)
         `$this$tomEngine`.setBackInputDown(false)
         `$this$tomEngine`.setEngineStart(false)
         `$this$tomEngine`.setEngineStartOver(false)
         `$this$tomEngine`.setPower(`$this$tomEngine`.getPower() * 0.996F)
      } else {
         `$this$tomEngine`.consumeOperationalPower(energyCost)
      }

      if (passenger == null || `$this$tomEngine`.isInFluidType()) {
         `$this$tomEngine`.setLeftInputDown(false)
         `$this$tomEngine`.setRightInputDown(false)
         `$this$tomEngine`.setForwardInputDown(false)
         `$this$tomEngine`.setBackInputDown(false)
         `$this$tomEngine`.setPower(`$this$tomEngine`.getPower() * 0.95F)
         if (`$this$tomEngine`.onGround()) {
            `$this$tomEngine`.setDeltaMovement(`$this$tomEngine`.getDeltaMovement().multiply(0.94, 1.0, 0.94))
         } else {
            `$this$tomEngine`.setXRot(Mth.clamp(`$this$tomEngine`.getXRot() + 0.1F, -89.0F, 89.0F))
         }
      } else if (passenger is Player) {
         val xSpeed: Float = if (!`$this$tomEngine`.sprintInputDown() && !`$this$tomEngine`.onGround())
            (if (`$this$tomEngine`.getPower() > 1.0F) `$this$tomEngine`.getPower() - 0.012F else 1.0F)
            else
            2.2F
         if (`$this$tomEngine`.forwardInputDown()) {
            `$this$tomEngine`.setPower(Mth.clamp(`$this$tomEngine`.getPower() + 0.02F * powerAdd, -0.1F, xSpeed))
         }

         if (`$this$tomEngine`.backInputDown()) {
            if (`$this$tomEngine`.onGround()) {
               `$this$tomEngine`.setDeltaMovement(`$this$tomEngine`.getDeltaMovement().scale(0.97))
            }

            `$this$tomEngine`.setPower(
               org.joml.Math.max(`$this$tomEngine`.getPower() - 0.01F * powerReduce, if (`$this$tomEngine`.onGround()) -0.1F else 0.05F)
            )
         }

         val speed: Float = org.joml.Math.clamp(-90.0F, 90.0F, Mth.wrapDegrees((passenger as Player).getYHeadRot() - `$this$tomEngine`.getYRot()))
         val diffX: Float = org.joml.Math.clamp(-60.0F, 60.0F, Mth.wrapDegrees((passenger as Player).getXRot() - `$this$tomEngine`.getXRot()))
         val deltaRoll: Float = Mth.abs(Mth.clamp(`$this$tomEngine`.getRoll() / 60.toFloat(), -1.5F, 1.5F))
         val addY: Float = Mth.clamp(
            org.joml.Math.min(
                     (if (`$this$tomEngine`.onGround()) 1.5F else 0.9F) * org.joml.Math.max.toFloat()(`$this$tomEngine`.getDeltaMovement().length() - 0.06, 0.1),
                     0.9F
                  )
                  * speed
               - 0.5F * `$this$tomEngine`.getDeltaRot(),
            (float)-3 * (deltaRoll + 1.toFloat()),
            3.toFloat() * (deltaRoll + 1.toFloat())
         )
         val addX: Float = Mth.clamp(
            org.joml.Math.min(org.joml.Math.max.toFloat()(`$this$tomEngine`.getDeltaMovement().length() - 0.1, 0.01), 0.9F) * diffX, -4.0F, 4.0F
         )
         val addZ: Float = `$this$tomEngine`.getDeltaRot()
            - (if (`$this$tomEngine`.onGround()) 0.0F else 0.01F) * speed * (float)`$this$tomEngine`.getDeltaMovement().length()
         val i: Float = `$this$tomEngine`.getXRot() / 90
         `$this$tomEngine`.setYRot(`$this$tomEngine`.getYRot() + (addY * (1.toFloat() - Mth.abs(i)) + addZ * i) * yawSpeed)
         `$this$tomEngine`.setXRot(
            Mth.clamp(
               `$this$tomEngine`.getXRot() + addX * pitchSpeed,
               (float)(if (`$this$tomEngine`.onGround()) -12 else -120),
               (float)(if (`$this$tomEngine`.onGround()) 3 else 120)
            )
         )
         `$this$tomEngine`.setZRot(`$this$tomEngine`.getRoll() - addZ * (1.toFloat() - Mth.abs(i)) * rollSpeed)
         if (!`$this$tomEngine`.forwardInputDown() && !`$this$tomEngine`.backInputDown()) {
            `$this$tomEngine`.setPower(`$this$tomEngine`.getPower() * 0.995F)
         }

         if (!`$this$tomEngine`.onGround()) {
            if (`$this$tomEngine`.rightInputDown()) {
               `$this$tomEngine`.setHoldTick(`$this$tomEngine`.getHoldTick() + 1)
               `$this$tomEngine`.setDeltaRot(`$this$tomEngine`.getDeltaRot() - 0.04F * org.joml.Math.min.toFloat()(`$this$tomEngine`.getHoldTick(), 20))
            } else if (`$this$tomEngine`.leftInputDown()) {
               `$this$tomEngine`.setDeltaRot(`$this$tomEngine`.getDeltaRot() + 0.04F * org.joml.Math.min.toFloat()(`$this$tomEngine`.getHoldTick(), 20))
            }
         }
      }

      if (!`$this$tomEngine`.onGround()) {
         val var24: Float = Mth.clamp(
            Mth.abs(`$this$tomEngine`.getRoll()) / (90.toFloat() / (1.toFloat() + 20.toFloat() * Mth.abs(`$this$tomEngine`.getXRot() / 180.toFloat()))), 0.0F, 1.0F
         )
         if (`$this$tomEngine`.getRoll() > 0.0F) {
            `$this$tomEngine`.setZRot(`$this$tomEngine`.getRoll() - org.joml.Math.min(var24, `$this$tomEngine`.getRoll()))
         } else if (`$this$tomEngine`.getRoll() < 0.0F) {
            `$this$tomEngine`.setZRot(`$this$tomEngine`.getRoll() + org.joml.Math.min(var24, -`$this$tomEngine`.getRoll()))
         }
      }

      `$this$tomEngine`.setDeltaRot(`$this$tomEngine`.getDeltaRot() * 0.85F)
      if (`$this$tomEngine`.onGround()) {
         `$this$tomEngine`.setPower(`$this$tomEngine`.getPower() * 0.995F)
      }

      `$this$tomEngine`.setDeltaMovement(
         `$this$tomEngine`.getDeltaMovement()
            .add(
               `$this$tomEngine`.getUpVec(1.0F)
                  .scale(
                     `$this$tomEngine`.getDeltaMovement().dot(`$this$tomEngine`.getViewVector(1.0F))
                        * 0.022
                        * lift.toDouble()
                        * (double)(1.toFloat() + org.joml.Math.sin((float)(if (`$this$tomEngine`.onGround()) 25 else 30) * (Math.PI / 180.0).toFloat()))
                  )
            )
      )
      `$this$tomEngine`.setDeltaMovement(
         `$this$tomEngine`.getDeltaMovement()
            .add(`$this$tomEngine`.getViewVector(1.0F).scale(0.061 * speedRate.toDouble() * (double)`$this$tomEngine`.getPower()))
      )
   }

   @JvmStatic
   public fun VehicleEntity.wheelChairEngine(engineInfo: WheelChair) {
      val buoyancy: Double = engineInfo.getBuoyancy()
      val energyCost: Int = (int)(engineInfo.getEnergyCostRate() * Mth.abs(`$this$wheelChairEngine`.getPower()))
      val wheelRotSpeed: Double = engineInfo.getWheelRotSpeed()
      val wheelDifferential: Float = engineInfo.getWheelDifferential().toFloat()
      val maxForwardSpeedRate: Float = engineInfo.getMaxForwardSpeedRate()
      val maxBackwardSpeedRate: Float = engineInfo.getMaxBackwardSpeedRate()
      val powerAdd: Float = engineInfo.getIncrement()
      val powerReduce: Float = engineInfo.getDecrement()
      val steeringSpeed: Float = engineInfo.getSteeringSpeed()
      val jumpEnergyCost: Int = engineInfo.getJumpEnergyCost()
      if (buoyancy != 0.0) {
         `$this$wheelChairEngine`.setDeltaMovement(
            `$this$wheelChairEngine`.getDeltaMovement().add(0.0, buoyancy * VehicleVecUtils.getSubmergedHeight(`$this$wheelChairEngine`), 0.0)
         )
      }

      if (`$this$wheelChairEngine`.onGround()) {
         val var20: Float = 0.63F
            + 0.25F * Mth.abs((float)`$this$wheelChairEngine`.getDeltaMovement().normalize().dot(`$this$wheelChairEngine`.getViewVector(1.0F)))
         `$this$wheelChairEngine`.setDeltaMovement(
            `$this$wheelChairEngine`.getDeltaMovement()
               .add(
                  `$this$wheelChairEngine`.getViewVector(1.0F)
                     .normalize()
                     .scale(0.05 * `$this$wheelChairEngine`.getDeltaMovement().dot(`$this$wheelChairEngine`.getViewVector(1.0F)))
               )
         )
         `$this$wheelChairEngine`.setDeltaMovement(`$this$wheelChairEngine`.getDeltaMovement().multiply(var20.toDouble(), 0.99, var20.toDouble()))
      } else if (`$this$wheelChairEngine`.isInFluidType()) {
         val var21: Float = 0.74F
            + 0.09F * Mth.abs((float)`$this$wheelChairEngine`.getDeltaMovement().normalize().dot(`$this$wheelChairEngine`.getViewVector(1.0F)))
         `$this$wheelChairEngine`.setDeltaMovement(
            `$this$wheelChairEngine`.getDeltaMovement()
               .add(
                  `$this$wheelChairEngine`.getViewVector(1.0F)
                     .normalize()
                     .scale(0.04 * `$this$wheelChairEngine`.getDeltaMovement().dot(`$this$wheelChairEngine`.getViewVector(1.0F)))
               )
         )
         `$this$wheelChairEngine`.setDeltaMovement(`$this$wheelChairEngine`.getDeltaMovement().multiply(var21.toDouble(), 0.85, var21.toDouble()))
      } else {
         `$this$wheelChairEngine`.setDeltaMovement(`$this$wheelChairEngine`.getDeltaMovement().multiply(0.99, 0.99, 0.99))
      }

      `$this$wheelChairEngine`.setSprinting(`$this$wheelChairEngine`.getDeltaMovement().horizontalDistance() > 0.15)
      val var22: Entity = `$this$wheelChairEngine`.getFirstPassenger()
      var diffY: Float = 0.0F
      if (var22 == null) {
         `$this$wheelChairEngine`.setLeftInputDown(false)
         `$this$wheelChairEngine`.setRightInputDown(false)
         `$this$wheelChairEngine`.setForwardInputDown(false)
         `$this$wheelChairEngine`.setBackInputDown(false)
         `$this$wheelChairEngine`.setPower(0.0F)
      } else {
         diffY = org.joml.Math.clamp(-90.0F, 90.0F, Mth.wrapDegrees(var22.getYHeadRot() - `$this$wheelChairEngine`.getYRot()))
         `$this$wheelChairEngine`.setYRot(`$this$wheelChairEngine`.getYRot() + Mth.clamp(0.4F * diffY, -5.0F * steeringSpeed, 5.0F * steeringSpeed))
      }

      if (`$this$wheelChairEngine`.forwardInputDown()) {
         if (!`$this$wheelChairEngine`.hasOperationalPower(energyCost) && var22 is Player) {
            INSTANCE.moveWithOutPower(`$this$wheelChairEngine`, var22 as Player, true)
         } else {
            `$this$wheelChairEngine`.setPower(
               org.joml.Math.min(
                  `$this$wheelChairEngine`.getPower()
                     + (if (`$this$wheelChairEngine`.getPower() < 0.0F) powerAdd * 2.0F else powerAdd)
                        * (1.toFloat() - `$this$wheelChairEngine`.getPower() / 1.02F),
                  if (`$this$wheelChairEngine`.sprintInputDown()) 2.0F else 1.0F
               )
            )
         }
      }

      if (`$this$wheelChairEngine`.backInputDown()) {
         if (!`$this$wheelChairEngine`.hasOperationalPower(energyCost) && var22 is Player) {
            INSTANCE.moveWithOutPower(`$this$wheelChairEngine`, var22 as Player, false)
         } else {
            `$this$wheelChairEngine`.setPower(
               org.joml.Math.max(
                  `$this$wheelChairEngine`.getPower()
                     - (if (`$this$wheelChairEngine`.getPower() > 0.0F) powerReduce * 2.0F else powerReduce)
                        * (1.toFloat() - `$this$wheelChairEngine`.getPower() / 1.02F),
                  -1.0F
               )
            )
         }
      }

      `$this$wheelChairEngine`.setTargetSpeed(
         if (`$this$wheelChairEngine`.getPower() > 0.0F)
            (double)(maxForwardSpeedRate * (1.toFloat() + `$this$wheelChairEngine`.getXRot() / 60.toFloat()))
            else
            (double)(maxBackwardSpeedRate * (1.toFloat() - `$this$wheelChairEngine`.getXRot() / 60.toFloat()))
      )
      `$this$wheelChairEngine`.setPower(
         `$this$wheelChairEngine`.getPower()
            * (
               if (`$this$wheelChairEngine`.getPower() > 0.0F)
                  1.toFloat() + `$this$wheelChairEngine`.getXRot() / 514.toFloat()
                  else
                  1.toFloat() - `$this$wheelChairEngine`.getXRot() / 514.toFloat()
            )
      )
      if (!`$this$wheelChairEngine`.forwardInputDown() && !`$this$wheelChairEngine`.backInputDown()) {
         `$this$wheelChairEngine`.setPower(`$this$wheelChairEngine`.getPower() * 0.96F)
      }

      if (`$this$wheelChairEngine`.upInputDown()
         && `$this$wheelChairEngine`.onGround()
         && `$this$wheelChairEngine`.hasOperationalPower(jumpEnergyCost)
         && `$this$wheelChairEngine`.getJumpCoolDown() == 0
         && engineInfo.getCanJump()) {
         if (var22 is ServerPlayer) {
            (var22 as ServerPlayer)
               .level()
               .playSound(null, (var22 as ServerPlayer).getOnPos(), ModSounds.WHEEL_CHAIR_JUMP.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
         }

         `$this$wheelChairEngine`.consumeOperationalPower(jumpEnergyCost)
         `$this$wheelChairEngine`.setDeltaMovement(
            `$this$wheelChairEngine`.getDeltaMovement().add(`$this$wheelChairEngine`.getUpVec(1.0F).scale(engineInfo.getJumpForce()))
         )
         `$this$wheelChairEngine`.setJumpCoolDown(engineInfo.getJumpCoolDown())
      }

      if (`$this$wheelChairEngine`.level() is ServerLevel) {
         `$this$wheelChairEngine`.consumeOperationalPower(energyCost)
      }

      val s0: Double = `$this$wheelChairEngine`.getDeltaMovement().dot(`$this$wheelChairEngine`.getViewVector(1.0F))
      `$this$wheelChairEngine`.setLeftWheelRot(
         (float)((double)`$this$wheelChairEngine`.getLeftWheelRot() - 1.25 * wheelRotSpeed * s0)
            - 0.015F * wheelDifferential * Mth.clamp(0.4F * diffY, -5.0F, 5.0F)
      )
      `$this$wheelChairEngine`.setRightWheelRot(
         (float)((double)`$this$wheelChairEngine`.getRightWheelRot() - 1.25 * wheelRotSpeed * s0)
            + 0.015F * wheelDifferential * Mth.clamp(0.4F * diffY, -5.0F, 5.0F)
      )
      if (`$this$wheelChairEngine`.isInFluidType() || `$this$wheelChairEngine`.onGround()) {
         `$this$wheelChairEngine`.setDeltaMovement(
            `$this$wheelChairEngine`.getDeltaMovement()
               .add(
                  `$this$wheelChairEngine`.getViewVector(1.0F)
                     .scale(
                        0.15
                           * (double)(
                              if (!`$this$wheelChairEngine`.isInFluidType() && !`$this$wheelChairEngine`.onGround())
                                 0.05F
                                 else
                                 (if (`$this$wheelChairEngine`.isInFluidType() && !`$this$wheelChairEngine`.onGround()) 0.3F else 1.0F)
                           )
                           * `$this$wheelChairEngine`.getTargetSpeed()
                           * (double)`$this$wheelChairEngine`.getPower()
                     )
               )
         )
      }
   }

   public fun VehicleEntity.moveWithOutPower(player: Player, forward: Boolean) {
      `$this$moveWithOutPower`.setDeltaMovement(
         `$this$moveWithOutPower`.getDeltaMovement().add(`$this$moveWithOutPower`.getViewVector(1.0F).scale((double)(if (forward) 0.1F else -0.1F)))
      )
      if (player is ServerPlayer) {
         player.level().playSound(null, (player as ServerPlayer).getOnPos(), SoundEvents.BOAT_PADDLE_LAND, SoundSource.PLAYERS, 1.0F, 1.0F)
      }

      player.causeFoodExhaustion(0.03F)
      `$this$moveWithOutPower`.setForwardInputDown(false)
      `$this$moveWithOutPower`.setBackInputDown(false)
   }

   @JvmStatic
   public fun lerpAngle(current: Float, target: Float, factor: Float): Float {
      var diff: Float = target - current

      while (diff < -180.0F) {
         diff += 360.0F
      }

      while (diff > 180.0F) {
         diff -= 360.0F
      }

      return current + diff * factor
   }
}
