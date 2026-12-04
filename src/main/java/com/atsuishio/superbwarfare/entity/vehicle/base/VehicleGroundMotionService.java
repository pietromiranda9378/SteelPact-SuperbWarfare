package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.control.VehicleExternalDriver;
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo;
import com.atsuishio.superbwarfare.entity.vehicle.utils.GroundRestPolicy;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector4d;

public final class VehicleGroundMotionService {
   @NotNull
   private final VehicleEntity vehicle;

   public VehicleGroundMotionService(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      super();
      this.vehicle = vehicle;
   }

   private final Float hullAimRotation(int energyCost) {
      VehicleEntity $this$hullAimRotation_u24lambda_u240 = this.vehicle;
      int $i$a$-with-VehicleGroundMotionService$hullAimRotation$1 = 0;
      float rate = $this$hullAimRotation_u24lambda_u240.computed().getHullAimTraverseSpeed();
      if (!(rate <= 0.0F)
         && !$this$hullAimRotation_u24lambda_u240.leftInputDown()
         && !$this$hullAimRotation_u24lambda_u240.rightInputDown()
         && $this$hullAimRotation_u24lambda_u240.hasOperationalPower(energyCost)) {
         boolean inWaterOnly = $this$hullAimRotation_u24lambda_u240.isInFluidType() && !$this$hullAimRotation_u24lambda_u240.onGround();
         if (!$this$hullAimRotation_u24lambda_u240.onGround() && !$this$hullAimRotation_u24lambda_u240.isInFluidType()) {
            return null;
         } else {
            Entity var6 = $this$hullAimRotation_u24lambda_u240.getNthEntity($this$hullAimRotation_u24lambda_u240.getTurretControllerIndex());
            Player var10000 = var6 instanceof Player ? (Player)var6 : null;
            if ((var6 instanceof Player ? (Player)var6 : null) == null) {
               return null;
            } else {
               Player gunner = var10000;
               Vec3 var17 = $this$hullAimRotation_u24lambda_u240.getViewVector(1.0F);
               Intrinsics.checkNotNullExpressionValue(var17, "getViewVector(...)");
               double hullYaw = -VehicleVecUtils.getYRotFromVector(var17);
               Vec3 var18 = gunner.getViewVector(1.0F);
               Intrinsics.checkNotNullExpressionValue(var18, "getViewVector(...)");
               double aimYaw = -VehicleVecUtils.getYRotFromVector(var18);
               float error = (float)Mth.wrapDegrees(aimYaw - hullYaw);
               float reach = Math.min(
                  Math.abs($this$hullAimRotation_u24lambda_u240.getTurretMinYaw()), Math.abs($this$hullAimRotation_u24lambda_u240.getTurretMaxYaw())
               );
               float overflow = error - Mth.clamp(error, -reach, reach);
               float maxStep = rate / 20.0F;
               float step = Mth.clamp(overflow * 0.5F, -maxStep, maxStep);
               return -step / (inWaterOnly ? 2.5F : 8.0F);
            }
         }
      } else {
         return null;
      }
   }

   public final void stepTrack(@NotNull EngineInfo.Track engineInfo) {
      Intrinsics.checkNotNullParameter(engineInfo, "engineInfo");
      VehicleEntity $this$stepTrack_u24lambda_u2410 = this.vehicle;
      int $i$a$-with-VehicleGroundMotionService$stepTrack$1 = 0;
      double buoyancy = engineInfo.getBuoyancy();
      int energyCost = (int)(engineInfo.getEnergyCostRate() * Mth.abs($this$stepTrack_u24lambda_u2410.getPower()));
      double wheelRotSpeed = engineInfo.getWheelRotSpeed();
      double wheelDifferential = engineInfo.getWheelDifferential();
      double trackSpeed = engineInfo.getTrackRotSpeed();
      double trackDifferential = engineInfo.getTrackDifferential();
      float maxForwardSpeedRate = engineInfo.getMaxForwardSpeedRate();
      float maxBackwardSpeedRate = engineInfo.getMaxBackwardSpeedRate();
      float powerAdd = 0.0F;
      powerAdd = engineInfo.getIncrement();
      float powerReduce = 0.0F;
      powerReduce = engineInfo.getDecrement();
      float steeringSpeed = 0.0F;
      steeringSpeed = engineInfo.getSteeringSpeed();
      if (buoyancy != 0.0) {
         double fluidFloat = buoyancy * VehicleVecUtils.getSubmergedHeight($this$stepTrack_u24lambda_u2410);
         $this$stepTrack_u24lambda_u2410.setDeltaMovement($this$stepTrack_u24lambda_u2410.getDeltaMovement().add(0.0, fluidFloat, 0.0));
      }

      float rightDrift = $this$stepTrack_u24lambda_u2410.drift() && $this$stepTrack_u24lambda_u2410.rightInputDown() ? 0.0F : 1.0F;
      float leftDrift = $this$stepTrack_u24lambda_u2410.drift() && $this$stepTrack_u24lambda_u2410.leftInputDown() ? 0.0F : 1.0F;
      if ($this$stepTrack_u24lambda_u2410.onGround()) {
         float f0 = $this$stepTrack_u24lambda_u2410.drift()
            ? 0.95F
            : 0.54F
               + 0.25F
                  * Mth.abs((float)$this$stepTrack_u24lambda_u2410.getDeltaMovement().normalize().dot($this$stepTrack_u24lambda_u2410.getViewVector(1.0F)));
         if ($this$stepTrack_u24lambda_u2410.isInFluidType()) {
            f0 -= 3.0F
               * (float)VehicleVecUtils.getSubmergedHeight($this$stepTrack_u24lambda_u2410)
               * (float)$this$stepTrack_u24lambda_u2410.getDeltaMovement().lengthSqr();
         }

         $this$stepTrack_u24lambda_u2410.setDeltaMovement(
            $this$stepTrack_u24lambda_u2410.getDeltaMovement()
               .add(
                  $this$stepTrack_u24lambda_u2410.getViewVector(1.0F)
                     .normalize()
                     .scale(
                        ($this$stepTrack_u24lambda_u2410.drift() ? 0.001 : 0.05)
                           * $this$stepTrack_u24lambda_u2410.getDeltaMovement().dot($this$stepTrack_u24lambda_u2410.getViewVector(1.0F))
                     )
               )
         );
         $this$stepTrack_u24lambda_u2410.setDeltaMovement($this$stepTrack_u24lambda_u2410.getDeltaMovement().multiply(f0, 0.99, f0));
      } else if ($this$stepTrack_u24lambda_u2410.isInFluidType()) {
         powerAdd *= 0.1F;
         powerReduce *= 0.1F;
         float f1 = Mth.clamp(
            0.9F
               + 0.09F
                  * Mth.abs((float)$this$stepTrack_u24lambda_u2410.getDeltaMovement().normalize().dot($this$stepTrack_u24lambda_u2410.getViewVector(1.0F)))
               - 4.0F * (float)$this$stepTrack_u24lambda_u2410.getDeltaMovement().lengthSqr()
               - (float)VehicleVecUtils.getSubmergedHeight($this$stepTrack_u24lambda_u2410) * 0.02F,
            0.0F,
            0.99F
         );
         $this$stepTrack_u24lambda_u2410.setDeltaMovement(
            $this$stepTrack_u24lambda_u2410.getDeltaMovement()
               .add(
                  $this$stepTrack_u24lambda_u2410.getViewVector(1.0F)
                     .normalize()
                     .scale(0.04 * $this$stepTrack_u24lambda_u2410.getDeltaMovement().dot($this$stepTrack_u24lambda_u2410.getViewVector(1.0F)))
               )
         );
         $this$stepTrack_u24lambda_u2410.setDeltaMovement($this$stepTrack_u24lambda_u2410.getDeltaMovement().multiply(f1, 0.85, f1));
      } else {
         $this$stepTrack_u24lambda_u2410.setDeltaMovement($this$stepTrack_u24lambda_u2410.getDeltaMovement().multiply(0.99, 0.99, 0.99));
      }

      if ($this$stepTrack_u24lambda_u2410.level().isClientSide
         && $this$stepTrack_u24lambda_u2410.isInFluidType()
         && $this$stepTrack_u24lambda_u2410.getDeltaMovement().horizontalDistanceSqr() > 0.3162) {
         SimpleParticleType var10001 = ParticleTypes.CLOUD;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.CLOUD, "CLOUD");
         ParticleOptions var51 = (ParticleOptions)var10001;
         Vec3 var10002 = $this$stepTrack_u24lambda_u2410.position().add(0.0, VehicleVecUtils.getSubmergedHeight($this$stepTrack_u24lambda_u2410) - 0.2, 0.0);
         Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
         Level var10004 = $this$stepTrack_u24lambda_u2410.level();
         Intrinsics.checkNotNullExpressionValue(var10004, "level(...)");
         $this$stepTrack_u24lambda_u2410.addRandomParticle(
            var51, var10002, 1.0F, var10004, 0.0F, (int)(2 + 4 * $this$stepTrack_u24lambda_u2410.getDeltaMovement().length())
         );
         var10001 = ParticleTypes.BUBBLE_COLUMN_UP;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.BUBBLE_COLUMN_UP, "BUBBLE_COLUMN_UP");
         ParticleOptions var53 = (ParticleOptions)var10001;
         var10002 = $this$stepTrack_u24lambda_u2410.position().add(0.0, VehicleVecUtils.getSubmergedHeight($this$stepTrack_u24lambda_u2410) - 0.2, 0.0);
         Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
         var10004 = $this$stepTrack_u24lambda_u2410.level();
         Intrinsics.checkNotNullExpressionValue(var10004, "level(...)");
         $this$stepTrack_u24lambda_u2410.addRandomParticle(
            var53, var10002, 1.0F, var10004, 0.0F, (int)(2 + 10 * $this$stepTrack_u24lambda_u2410.getDeltaMovement().length())
         );
      }

      GroundDrivePhases this_$iv = GroundDrivePhases.INSTANCE;
      int $i$f$execute = 0;
      int $i$a$-execute-VehicleGroundMotionService$stepTrack$1$1 = 0;
      Entity passenger = $this$stepTrack_u24lambda_u2410.getFirstPassenger();
      boolean occupied = passenger != null || VehicleExternalDriver.Companion.of($this$stepTrack_u24lambda_u2410) != null;
      boolean operationalPower = $this$stepTrack_u24lambda_u2410.hasOperationalPower(energyCost);
      GroundDriveControlResult next = GroundDriveCalculator.INSTANCE
         .advanceTrackControls(
            new GroundDriveControlInput(
               new GroundDriveControls(
                  $this$stepTrack_u24lambda_u2410.forwardInputDown(),
                  $this$stepTrack_u24lambda_u2410.backInputDown(),
                  $this$stepTrack_u24lambda_u2410.leftInputDown(),
                  $this$stepTrack_u24lambda_u2410.rightInputDown(),
                  $this$stepTrack_u24lambda_u2410.sprintInputDown(),
                  $this$stepTrack_u24lambda_u2410.upInputDown()
               ),
               $this$stepTrack_u24lambda_u2410.getPower(),
               $this$stepTrack_u24lambda_u2410.getDeltaRot(),
               $this$stepTrack_u24lambda_u2410.getHoldTick(),
               $this$stepTrack_u24lambda_u2410.getXRot(),
               $this$stepTrack_u24lambda_u2410.isInFluidType(),
               occupied,
               operationalPower,
               powerAdd,
               powerReduce,
               steeringSpeed,
               maxForwardSpeedRate,
               maxBackwardSpeedRate
            )
         );
      int $i$a$-execute-VehicleGroundMotionService$stepTrack$1$2 = 0;
      $this$stepTrack_u24lambda_u2410.setForwardInputDown(next.getControls().getForward());
      $this$stepTrack_u24lambda_u2410.setBackInputDown(next.getControls().getBackward());
      $this$stepTrack_u24lambda_u2410.setLeftInputDown(next.getControls().getLeft());
      $this$stepTrack_u24lambda_u2410.setRightInputDown(next.getControls().getRight());
      $this$stepTrack_u24lambda_u2410.setPower(next.getPower());
      $this$stepTrack_u24lambda_u2410.setDeltaRot(next.getRotation());
      $this$stepTrack_u24lambda_u2410.setHoldTick(next.getHoldTicks());
      $this$stepTrack_u24lambda_u2410.setTargetSpeed(next.getTargetSpeed());
      $i$a$-execute-VehicleGroundMotionService$stepTrack$1$1 = 0;
      if ($this$stepTrack_u24lambda_u2410.level() instanceof ServerLevel) {
         $this$stepTrack_u24lambda_u2410.consumeOperationalPower(energyCost);
      }

      $i$a$-execute-VehicleGroundMotionService$stepTrack$1$1 = 0;
      if ($this$stepTrack_u24lambda_u2410.drift()) {
         steeringSpeed *= 3.4F;
      }

      float steering$iv = GroundDriveCalculator.INSTANCE
         .trackRotation($this$stepTrack_u24lambda_u2410.getDeltaRot(), $this$stepTrack_u24lambda_u2410.getDeltaMovement().horizontalDistance());
      int $i$a$-execute-VehicleGroundMotionService$stepTrack$1$5 = 0;
      Float var54 = this.hullAimRotation(energyCost);
      $this$stepTrack_u24lambda_u2410.setDeltaRot(
         var54 != null
            ? var54
            : GroundRestPolicy.INSTANCE
               .settleSteering(
                  steering$iv,
                  GroundRestPolicy.INSTANCE
                     .isAtRest(
                        $this$stepTrack_u24lambda_u2410.onGround(),
                        $this$stepTrack_u24lambda_u2410.isInFluidType(),
                        $this$stepTrack_u24lambda_u2410.getDeltaMovement().horizontalDistanceSqr(),
                        $this$stepTrack_u24lambda_u2410.forwardInputDown()
                           || $this$stepTrack_u24lambda_u2410.backInputDown()
                           || $this$stepTrack_u24lambda_u2410.leftInputDown()
                           || $this$stepTrack_u24lambda_u2410.rightInputDown()
                     )
               )
      );
      $i$a$-execute-VehicleGroundMotionService$stepTrack$1$1 = 0;
      double longitudinal$iv = $this$stepTrack_u24lambda_u2410.getDeltaMovement().dot($this$stepTrack_u24lambda_u2410.getViewVector(1.0F));
      operationalPower = (boolean)0;
      GroundDriveFinishResult nextx = GroundDriveCalculator.INSTANCE
         .finishTrack(
            new GroundDriveFinishInput(
               $this$stepTrack_u24lambda_u2410.getPower(),
               $this$stepTrack_u24lambda_u2410.getDeltaRot(),
               $this$stepTrack_u24lambda_u2410.getYRot(),
               $this$stepTrack_u24lambda_u2410.getLeftWheelRot(),
               $this$stepTrack_u24lambda_u2410.getRightWheelRot(),
               $this$stepTrack_u24lambda_u2410.getLeftTrack(),
               $this$stepTrack_u24lambda_u2410.getRightTrack(),
               $this$stepTrack_u24lambda_u2410.getRudderRot(),
               wheelRotSpeed,
               wheelDifferential,
               trackSpeed,
               trackDifferential,
               leftDrift,
               rightDrift,
               longitudinal$iv,
               $this$stepTrack_u24lambda_u2410.getDeltaMovement().length(),
               $this$stepTrack_u24lambda_u2410.getDeltaMovement().horizontalDistance(),
               $this$stepTrack_u24lambda_u2410.isInFluidType(),
               $this$stepTrack_u24lambda_u2410.onGround(),
               $this$stepTrack_u24lambda_u2410.getLeftWheelDamaged(),
               $this$stepTrack_u24lambda_u2410.getRightWheelDamaged(),
               $this$stepTrack_u24lambda_u2410.getMainEngineDamaged(),
               0,
               0.0,
               0.0
            )
         );
      int $i$a$-execute-VehicleGroundMotionService$stepTrack$1$8 = 0;
      $this$stepTrack_u24lambda_u2410.setLeftWheelRot(nextx.getLeftWheelRot());
      $this$stepTrack_u24lambda_u2410.setRightWheelRot(nextx.getRightWheelRot());
      $this$stepTrack_u24lambda_u2410.setLeftTrack(nextx.getLeftTrack());
      $this$stepTrack_u24lambda_u2410.setRightTrack(nextx.getRightTrack());
      $this$stepTrack_u24lambda_u2410.setPower(nextx.getPower());
      $this$stepTrack_u24lambda_u2410.setYRot(nextx.getYawDegrees());
      $i$a$-execute-VehicleGroundMotionService$stepTrack$1$1 = 0;
      if ($this$stepTrack_u24lambda_u2410.isInFluidType() || $this$stepTrack_u24lambda_u2410.onGround()) {
         $this$stepTrack_u24lambda_u2410.setDeltaMovement(
            $this$stepTrack_u24lambda_u2410.getDeltaMovement()
               .add(
                  $this$stepTrack_u24lambda_u2410.getViewVector(1.0F)
                     .scale(
                        ($this$stepTrack_u24lambda_u2410.drift() ? 0.03 : 0.15)
                           * $this$stepTrack_u24lambda_u2410.getTargetSpeed()
                           * $this$stepTrack_u24lambda_u2410.getPower()
                     )
               )
         );
      }
   }

   public final void stepWheel(@NotNull EngineInfo.Wheel engineInfo) {
      Intrinsics.checkNotNullParameter(engineInfo, "engineInfo");
      VehicleEntity $this$stepWheel_u24lambda_u2420 = this.vehicle;
      int $i$a$-with-VehicleGroundMotionService$stepWheel$1 = 0;
      double buoyancy = engineInfo.getBuoyancy();
      int energyCost = (int)(engineInfo.getEnergyCostRate() * Mth.abs($this$stepWheel_u24lambda_u2420.getPower()));
      double wheelRotSpeed = engineInfo.getWheelRotSpeed();
      double wheelDifferential = engineInfo.getWheelDifferential();
      float maxForwardSpeedRate = engineInfo.getMaxForwardSpeedRate();
      float maxBackwardSpeedRate = engineInfo.getMaxBackwardSpeedRate();
      float powerAdd = 0.0F;
      powerAdd = engineInfo.getIncrement();
      float powerReduce = 0.0F;
      powerReduce = engineInfo.getDecrement();
      float steeringSpeed = 0.0F;
      steeringSpeed = engineInfo.getSteeringSpeed();
      Level level = $this$stepWheel_u24lambda_u2420.level();
      if (buoyancy != 0.0) {
         double fluidFloat = buoyancy * VehicleVecUtils.getSubmergedHeight($this$stepWheel_u24lambda_u2420);
         $this$stepWheel_u24lambda_u2420.setDeltaMovement($this$stepWheel_u24lambda_u2420.getDeltaMovement().add(0.0, fluidFloat, 0.0));
      }

      double groundDamping = 0.0;
      if ($this$stepWheel_u24lambda_u2420.onGround()) {
         float f0 = $this$stepWheel_u24lambda_u2420.drift()
            ? 0.96F
            : 0.54F
               + 0.25F
                  * Mth.abs((float)$this$stepWheel_u24lambda_u2420.getDeltaMovement().normalize().dot($this$stepWheel_u24lambda_u2420.getViewVector(1.0F)));
         if ($this$stepWheel_u24lambda_u2420.isInFluidType()) {
            f0 -= 3.0F
               * (float)VehicleVecUtils.getSubmergedHeight($this$stepWheel_u24lambda_u2420)
               * (float)$this$stepWheel_u24lambda_u2420.getDeltaMovement().lengthSqr();
         }

         $this$stepWheel_u24lambda_u2420.setDeltaMovement(
            $this$stepWheel_u24lambda_u2420.getDeltaMovement()
               .add(
                  $this$stepWheel_u24lambda_u2420.getViewVector(1.0F)
                     .normalize()
                     .scale(
                        ($this$stepWheel_u24lambda_u2420.drift() ? 0.001 : 0.05)
                           * $this$stepWheel_u24lambda_u2420.getDeltaMovement().dot($this$stepWheel_u24lambda_u2420.getViewVector(1.0F))
                     )
               )
         );
         $this$stepWheel_u24lambda_u2420.setDeltaMovement($this$stepWheel_u24lambda_u2420.getDeltaMovement().multiply(f0, 0.99, f0));
         groundDamping = f0;
      } else if ($this$stepWheel_u24lambda_u2420.isInFluidType()) {
         powerAdd *= 0.1F;
         powerReduce *= 0.1F;
         float f1 = Mth.clamp(
            0.9F
               + 0.09F
                  * Mth.abs((float)$this$stepWheel_u24lambda_u2420.getDeltaMovement().normalize().dot($this$stepWheel_u24lambda_u2420.getViewVector(1.0F)))
               - 4.0F * (float)$this$stepWheel_u24lambda_u2420.getDeltaMovement().lengthSqr()
               - (float)VehicleVecUtils.getSubmergedHeight($this$stepWheel_u24lambda_u2420) * 0.02F,
            0.0F,
            0.99F
         );
         $this$stepWheel_u24lambda_u2420.setDeltaMovement(
            $this$stepWheel_u24lambda_u2420.getDeltaMovement()
               .add(
                  $this$stepWheel_u24lambda_u2420.getViewVector(1.0F)
                     .normalize()
                     .scale(0.04 * $this$stepWheel_u24lambda_u2420.getDeltaMovement().dot($this$stepWheel_u24lambda_u2420.getViewVector(1.0F)))
               )
         );
         $this$stepWheel_u24lambda_u2420.setDeltaMovement($this$stepWheel_u24lambda_u2420.getDeltaMovement().multiply(f1, 0.85, f1));
      } else {
         $this$stepWheel_u24lambda_u2420.setDeltaMovement($this$stepWheel_u24lambda_u2420.getDeltaMovement().multiply(0.99, 0.99, 0.99));
      }

      if (level.isClientSide) {
         if ($this$stepWheel_u24lambda_u2420.isInFluidType() && $this$stepWheel_u24lambda_u2420.getDeltaMovement().horizontalDistanceSqr() > 0.3162) {
            SimpleParticleType var10001 = ParticleTypes.CLOUD;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.CLOUD, "CLOUD");
            ParticleOptions var51 = (ParticleOptions)var10001;
            Vec3 var10002 = $this$stepWheel_u24lambda_u2420.position().add(0.0, VehicleVecUtils.getSubmergedHeight($this$stepWheel_u24lambda_u2420) - 0.2, 0.0);
            Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
            Level var10004 = $this$stepWheel_u24lambda_u2420.level();
            Intrinsics.checkNotNullExpressionValue(var10004, "level(...)");
            $this$stepWheel_u24lambda_u2420.addRandomParticle(
               var51, var10002, 1.0F, var10004, 0.0F, (int)(2 + 4 * $this$stepWheel_u24lambda_u2420.getDeltaMovement().length())
            );
            var10001 = ParticleTypes.BUBBLE_COLUMN_UP;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.BUBBLE_COLUMN_UP, "BUBBLE_COLUMN_UP");
            ParticleOptions var53 = (ParticleOptions)var10001;
            var10002 = $this$stepWheel_u24lambda_u2420.position().add(0.0, VehicleVecUtils.getSubmergedHeight($this$stepWheel_u24lambda_u2420) - 0.2, 0.0);
            Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
            var10004 = $this$stepWheel_u24lambda_u2420.level();
            Intrinsics.checkNotNullExpressionValue(var10004, "level(...)");
            $this$stepWheel_u24lambda_u2420.addRandomParticle(
               var53, var10002, 1.0F, var10004, 0.0F, (int)(2 + 10 * $this$stepWheel_u24lambda_u2420.getDeltaMovement().length())
            );
         }

         if ($this$stepWheel_u24lambda_u2420.upInputDown()
            && $this$stepWheel_u24lambda_u2420.onGround()
            && $this$stepWheel_u24lambda_u2420.getDeltaMovement().horizontalDistanceSqr() > 0.01) {
            for (Vec3 pos : $this$stepWheel_u24lambda_u2420.computed().getTerrainCompat()) {
               Vector4d worldPosition = $this$stepWheel_u24lambda_u2420.transformPosition(
                  $this$stepWheel_u24lambda_u2420.getVehicleTransform(1.0F), pos.x, pos.y, pos.z
               );
               CustomCloudOption option = new CustomCloudOption(0, 200, 1.5F, 0.0F, false, false);
               $this$stepWheel_u24lambda_u2420.level().addParticle(option, worldPosition.x, worldPosition.y, worldPosition.z, 0.0, 0.0, 0.0);
            }
         }
      }

      GroundDrivePhases this_$iv = GroundDrivePhases.INSTANCE;
      int $i$f$execute = 0;
      int $i$a$-execute-VehicleGroundMotionService$stepWheel$1$1 = 0;
      Entity passenger = $this$stepWheel_u24lambda_u2420.getFirstPassenger();
      boolean occupied = passenger != null || VehicleExternalDriver.Companion.of($this$stepWheel_u24lambda_u2420) != null;
      boolean operationalPower = $this$stepWheel_u24lambda_u2420.hasOperationalPower(energyCost);
      GroundDriveControlResult next = GroundDriveCalculator.INSTANCE
         .advanceWheelControls(
            new GroundDriveControlInput(
               new GroundDriveControls(
                  $this$stepWheel_u24lambda_u2420.forwardInputDown(),
                  $this$stepWheel_u24lambda_u2420.backInputDown(),
                  $this$stepWheel_u24lambda_u2420.leftInputDown(),
                  $this$stepWheel_u24lambda_u2420.rightInputDown(),
                  $this$stepWheel_u24lambda_u2420.sprintInputDown(),
                  $this$stepWheel_u24lambda_u2420.upInputDown()
               ),
               $this$stepWheel_u24lambda_u2420.getPower(),
               $this$stepWheel_u24lambda_u2420.getDeltaRot(),
               $this$stepWheel_u24lambda_u2420.getHoldTick(),
               $this$stepWheel_u24lambda_u2420.getXRot(),
               $this$stepWheel_u24lambda_u2420.isInFluidType(),
               occupied,
               operationalPower,
               powerAdd,
               powerReduce,
               steeringSpeed,
               maxForwardSpeedRate,
               maxBackwardSpeedRate
            )
         );
      int $i$a$-execute-VehicleGroundMotionService$stepWheel$1$2 = 0;
      $this$stepWheel_u24lambda_u2420.setForwardInputDown(next.getControls().getForward());
      $this$stepWheel_u24lambda_u2420.setBackInputDown(next.getControls().getBackward());
      $this$stepWheel_u24lambda_u2420.setLeftInputDown(next.getControls().getLeft());
      $this$stepWheel_u24lambda_u2420.setRightInputDown(next.getControls().getRight());
      $this$stepWheel_u24lambda_u2420.setPower(next.getPower());
      $this$stepWheel_u24lambda_u2420.setDeltaRot(next.getRotation());
      $this$stepWheel_u24lambda_u2420.setHoldTick(next.getHoldTicks());
      $this$stepWheel_u24lambda_u2420.setTargetSpeed(next.getTargetSpeed());
      $i$a$-execute-VehicleGroundMotionService$stepWheel$1$1 = 0;
      if (level instanceof ServerLevel) {
         $this$stepWheel_u24lambda_u2420.consumeOperationalPower(energyCost);
      }

      $i$a$-execute-VehicleGroundMotionService$stepWheel$1$1 = 0;
      Object steering$iv = GroundDriveCalculator.INSTANCE
         .prepareWheelSteering(
            new GroundDriveSteeringInput(
               new GroundDriveControls(
                  $this$stepWheel_u24lambda_u2420.forwardInputDown(),
                  $this$stepWheel_u24lambda_u2420.backInputDown(),
                  $this$stepWheel_u24lambda_u2420.leftInputDown(),
                  $this$stepWheel_u24lambda_u2420.rightInputDown(),
                  $this$stepWheel_u24lambda_u2420.sprintInputDown(),
                  $this$stepWheel_u24lambda_u2420.upInputDown()
               ),
               $this$stepWheel_u24lambda_u2420.getPower(),
               $this$stepWheel_u24lambda_u2420.getDeltaRot(),
               $this$stepWheel_u24lambda_u2420.getHoldTick(),
               steeringSpeed,
               $this$stepWheel_u24lambda_u2420.getDeltaMovement().horizontalDistance(),
               $this$stepWheel_u24lambda_u2420.getLeftWheelDamaged(),
               $this$stepWheel_u24lambda_u2420.getRightWheelDamaged(),
               $this$stepWheel_u24lambda_u2420.getMainEngineDamaged()
            )
         );
      int $i$a$-execute-VehicleGroundMotionService$stepWheel$1$5 = 0;
      $this$stepWheel_u24lambda_u2420.setPower(((GroundDriveSteeringResult)steering$iv).getPower());
      $this$stepWheel_u24lambda_u2420.setHoldTick(((GroundDriveSteeringResult)steering$iv).getHoldTicks());
      $this$stepWheel_u24lambda_u2420.setDeltaRot(
         GroundRestPolicy.INSTANCE
            .settleSteering(
               ((GroundDriveSteeringResult)steering$iv).getRotation(),
               GroundRestPolicy.INSTANCE
                  .isAtRest(
                     $this$stepWheel_u24lambda_u2420.onGround(),
                     $this$stepWheel_u24lambda_u2420.isInFluidType(),
                     $this$stepWheel_u24lambda_u2420.getDeltaMovement().horizontalDistanceSqr(),
                     $this$stepWheel_u24lambda_u2420.forwardInputDown()
                        || $this$stepWheel_u24lambda_u2420.backInputDown()
                        || $this$stepWheel_u24lambda_u2420.leftInputDown()
                        || $this$stepWheel_u24lambda_u2420.rightInputDown()
                  )
            )
      );
      $i$a$-execute-VehicleGroundMotionService$stepWheel$1$1 = 0;
      double longitudinal$iv = $this$stepWheel_u24lambda_u2420.getDeltaMovement().dot($this$stepWheel_u24lambda_u2420.getViewVector(1.0F));
      operationalPower = (boolean)0;
      GroundDriveFinishResult nextx = GroundDriveCalculator.INSTANCE
         .finishWheel(
            new GroundDriveFinishInput(
               $this$stepWheel_u24lambda_u2420.getPower(),
               $this$stepWheel_u24lambda_u2420.getDeltaRot(),
               $this$stepWheel_u24lambda_u2420.getYRot(),
               $this$stepWheel_u24lambda_u2420.getLeftWheelRot(),
               $this$stepWheel_u24lambda_u2420.getRightWheelRot(),
               $this$stepWheel_u24lambda_u2420.getLeftTrack(),
               $this$stepWheel_u24lambda_u2420.getRightTrack(),
               $this$stepWheel_u24lambda_u2420.getRudderRot(),
               wheelRotSpeed,
               wheelDifferential,
               0.0,
               0.0,
               1.0F,
               1.0F,
               longitudinal$iv,
               $this$stepWheel_u24lambda_u2420.getDeltaMovement().length(),
               $this$stepWheel_u24lambda_u2420.getDeltaMovement().horizontalDistance(),
               $this$stepWheel_u24lambda_u2420.isInFluidType(),
               $this$stepWheel_u24lambda_u2420.onGround(),
               $this$stepWheel_u24lambda_u2420.getLeftWheelDamaged(),
               $this$stepWheel_u24lambda_u2420.getRightWheelDamaged(),
               $this$stepWheel_u24lambda_u2420.getMainEngineDamaged(),
               ((GroundDriveSteeringResult)steering$iv).getDamageBias(),
               groundDamping,
               $this$stepWheel_u24lambda_u2420.onGround() && !$this$stepWheel_u24lambda_u2420.isInFluidType()
                  ? $this$stepWheel_u24lambda_u2420.computed().getGravity()
                  : 0.0
            )
         );
      int $i$a$-execute-VehicleGroundMotionService$stepWheel$1$8 = 0;
      $this$stepWheel_u24lambda_u2420.setLeftWheelRot(nextx.getLeftWheelRot());
      $this$stepWheel_u24lambda_u2420.setRightWheelRot(nextx.getRightWheelRot());
      $this$stepWheel_u24lambda_u2420.setRudderRot(nextx.getRudderRot());
      $this$stepWheel_u24lambda_u2420.setYRot(nextx.getYawDegrees());
      $i$a$-execute-VehicleGroundMotionService$stepWheel$1$1 = 0;
      if ($this$stepWheel_u24lambda_u2420.isInFluidType() || $this$stepWheel_u24lambda_u2420.onGround()) {
         $this$stepWheel_u24lambda_u2420.setDeltaMovement(
            $this$stepWheel_u24lambda_u2420.getDeltaMovement()
               .add(
                  $this$stepWheel_u24lambda_u2420.getViewVector(1.0F)
                     .scale(
                        ($this$stepWheel_u24lambda_u2420.drift() ? 0.02 : 0.15)
                           * $this$stepWheel_u24lambda_u2420.getTargetSpeed()
                           * $this$stepWheel_u24lambda_u2420.getPower()
                     )
               )
         );
      }
   }
}
