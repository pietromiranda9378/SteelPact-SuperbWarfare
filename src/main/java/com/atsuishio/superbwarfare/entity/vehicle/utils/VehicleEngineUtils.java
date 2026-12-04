package com.atsuishio.superbwarfare.entity.vehicle.utils;

import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterPedals;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.tools.VectorTool;
import java.util.List;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class VehicleEngineUtils {
   @NotNull
   public static final VehicleEngineUtils INSTANCE = new VehicleEngineUtils();

   private VehicleEngineUtils() {
   }

   @JvmStatic
   public static final void trackEngine(@NotNull VehicleEntity $this$trackEngine, @NotNull EngineInfo.Track engineInfo) {
      Intrinsics.checkNotNullParameter($this$trackEngine, "<this>");
      Intrinsics.checkNotNullParameter(engineInfo, "engineInfo");
      $this$trackEngine.applyTrackGroundMotion$superbwarfare(engineInfo);
   }

   @JvmStatic
   public static final void wheelEngine(@NotNull VehicleEntity $this$wheelEngine, @NotNull EngineInfo.Wheel engineInfo) {
      Intrinsics.checkNotNullParameter($this$wheelEngine, "<this>");
      Intrinsics.checkNotNullParameter(engineInfo, "engineInfo");
      $this$wheelEngine.applyWheelGroundMotion$superbwarfare(engineInfo);
   }

   @JvmStatic
   public static final void shipEngine(@NotNull VehicleEntity $this$shipEngine, @NotNull EngineInfo.Ship engineInfo) {
      Intrinsics.checkNotNullParameter($this$shipEngine, "<this>");
      Intrinsics.checkNotNullParameter(engineInfo, "engineInfo");
      double buoyancy = engineInfo.getBuoyancy();
      int energyCost = (int)(engineInfo.getEnergyCostRate() * Mth.abs($this$shipEngine.getPower()));
      float maxForwardSpeedRate = engineInfo.getMaxForwardSpeedRate();
      float maxBackwardSpeedRate = engineInfo.getMaxBackwardSpeedRate();
      float powerAdd = engineInfo.getIncrement();
      float powerReduce = engineInfo.getDecrement();
      float steeringSpeed = engineInfo.getSteeringSpeed();
      double bodyPitchRate = engineInfo.getBodyPitchRate();
      if (buoyancy != 0.0) {
         double fluidFloat = buoyancy * VehicleVecUtils.getSubmergedHeight($this$shipEngine);
         $this$shipEngine.setDeltaMovement($this$shipEngine.getDeltaMovement().add(0.0, fluidFloat, 0.0));
      }

      if ($this$shipEngine.onGround()) {
         $this$shipEngine.setDeltaMovement($this$shipEngine.getDeltaMovement().multiply(0.2, 0.99, 0.2));
      } else if ($this$shipEngine.isInFluidType()) {
         double f = 0.835F
            - 0.04F * Math.min(VehicleVecUtils.getSubmergedHeight($this$shipEngine), (double)$this$shipEngine.getBbHeight())
            + 0.005F * Mth.abs((float)$this$shipEngine.getDeltaMovement().normalize().dot($this$shipEngine.getViewVector(1.0F)));
         $this$shipEngine.setDeltaMovement(
            $this$shipEngine.getDeltaMovement()
               .add(
                  $this$shipEngine.getViewVector(1.0F).normalize().scale(0.04 * $this$shipEngine.getDeltaMovement().dot($this$shipEngine.getViewVector(1.0F)))
               )
         );
         $this$shipEngine.setDeltaMovement($this$shipEngine.getDeltaMovement().multiply(f, 0.85, f));
      } else {
         $this$shipEngine.setDeltaMovement($this$shipEngine.getDeltaMovement().multiply(0.99, 0.99, 0.99));
      }

      if ($this$shipEngine.level().isClientSide && $this$shipEngine.isInFluidType() && $this$shipEngine.getDeltaMovement().horizontalDistanceSqr() > 0.3162) {
         double y = $this$shipEngine.getY() + VehicleVecUtils.getSubmergedHeight($this$shipEngine) - 0.2;
         SimpleParticleType var10001 = ParticleTypes.CLOUD;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.CLOUD, "CLOUD");
         ParticleOptions var20 = (ParticleOptions)var10001;
         Vec3 var10002 = $this$shipEngine.position().add(0.0, y, 0.0);
         Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
         Level var10004 = $this$shipEngine.level();
         Intrinsics.checkNotNullExpressionValue(var10004, "level(...)");
         $this$shipEngine.addRandomParticle(var20, var10002, 1.2F, var10004, 0.0F, (int)(2 + 4 * $this$shipEngine.getDeltaMovement().length()));
         var10001 = ParticleTypes.BUBBLE_COLUMN_UP;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.BUBBLE_COLUMN_UP, "BUBBLE_COLUMN_UP");
         ParticleOptions var22 = (ParticleOptions)var10001;
         var10002 = $this$shipEngine.position().add(0.0, y, 0.0);
         Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
         var10004 = $this$shipEngine.level();
         Intrinsics.checkNotNullExpressionValue(var10004, "level(...)");
         $this$shipEngine.addRandomParticle(var22, var10002, 1.2F, var10004, 0.0F, (int)(2 + 10 * $this$shipEngine.getDeltaMovement().length()));
         var10001 = ParticleTypes.BUBBLE_COLUMN_UP;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.BUBBLE_COLUMN_UP, "BUBBLE_COLUMN_UP");
         ParticleOptions var24 = (ParticleOptions)var10001;
         var10002 = $this$shipEngine.position().add(-4.5 * $this$shipEngine.getLookAngle().x, -0.25, -4.5 * $this$shipEngine.getLookAngle().z);
         Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
         var10004 = $this$shipEngine.level();
         Intrinsics.checkNotNullExpressionValue(var10004, "level(...)");
         $this$shipEngine.addRandomParticle(var24, var10002, 0.3F, var10004, 0.0F, (int)(40 * Mth.abs($this$shipEngine.getPower())));
      }

      Entity passenger0 = $this$shipEngine.getFirstPassenger();
      if (!$this$shipEngine.hasOperationalPower(energyCost)) {
         $this$shipEngine.setForwardInputDown(false);
         $this$shipEngine.setBackInputDown(false);
         $this$shipEngine.setPower($this$shipEngine.getPower() * 0.95F);
      }

      if (passenger0 == null) {
         $this$shipEngine.setLeftInputDown(false);
         $this$shipEngine.setRightInputDown(false);
         $this$shipEngine.setForwardInputDown(false);
         $this$shipEngine.setBackInputDown(false);
      }

      float maxPower = $this$shipEngine.sprintInputDown() ? 1.3F : ($this$shipEngine.getPower() > 1.0F ? $this$shipEngine.getPower() - 0.002F : 1.0F);
      if ($this$shipEngine.forwardInputDown() && !$this$shipEngine.backInputDown()) {
         $this$shipEngine.setPower(
            org.joml.Math.min(
               $this$shipEngine.getPower()
                  + ($this$shipEngine.getPower() < 0.0F ? powerAdd * 2.0F : powerAdd) * (maxPower - Mth.abs($this$shipEngine.getPower()) / 1.02F),
               maxPower
            )
         );
      }

      if ($this$shipEngine.backInputDown()) {
         $this$shipEngine.setPower(
            org.joml.Math.max(
               $this$shipEngine.getPower()
                  - ($this$shipEngine.getPower() > 0.0F ? powerReduce * 4.0F : powerReduce) * (maxPower - Mth.abs($this$shipEngine.getPower()) / 1.02F),
               -1.0F
            )
         );
      }

      $this$shipEngine.setTargetSpeed($this$shipEngine.getPower() > 0.0F ? maxForwardSpeedRate : maxBackwardSpeedRate);
      if (!$this$shipEngine.forwardInputDown() && !$this$shipEngine.backInputDown()) {
         $this$shipEngine.setPower($this$shipEngine.getPower() * 0.97F);
      }

      if ($this$shipEngine.rightInputDown() || $this$shipEngine.leftInputDown()) {
         $this$shipEngine.setPower($this$shipEngine.getPower() * 0.98F);
      }

      if ($this$shipEngine.getMainEngineDamaged()) {
         $this$shipEngine.setPower($this$shipEngine.getPower() * 0.875F);
      }

      if ($this$shipEngine.level() instanceof ServerLevel) {
         $this$shipEngine.consumeOperationalPower(energyCost);
      }

      if ($this$shipEngine.rightInputDown()) {
         int direct = $this$shipEngine.getHoldTick();
         $this$shipEngine.setHoldTick(direct + 1);
         $this$shipEngine.setDeltaRot($this$shipEngine.getDeltaRot() - steeringSpeed * 0.03F * org.joml.Math.min($this$shipEngine.getHoldTick(), 40));
      } else if ($this$shipEngine.leftInputDown()) {
         int var18 = $this$shipEngine.getHoldTick();
         $this$shipEngine.setHoldTick(var18 + 1);
         $this$shipEngine.setDeltaRot($this$shipEngine.getDeltaRot() + steeringSpeed * 0.03F * org.joml.Math.min($this$shipEngine.getHoldTick(), 40));
      } else {
         $this$shipEngine.setHoldTick(0);
      }

      $this$shipEngine.setDeltaRot(
         $this$shipEngine.getDeltaRot() * (float)org.joml.Math.max(0.78F - 0.25F * $this$shipEngine.getDeltaMovement().horizontalDistance(), 0.1)
      );
      $this$shipEngine.setPropellerRot($this$shipEngine.getPropellerRot() + 2 * $this$shipEngine.getPower());
      $this$shipEngine.setRudderRot(Mth.clamp($this$shipEngine.getRudderRot() - $this$shipEngine.getDeltaRot(), -0.8F, 0.8F) * 0.75F);
      if (!$this$shipEngine.isInFluidType() && !$this$shipEngine.isUnderWater()) {
         $this$shipEngine.setXRot($this$shipEngine.getXRot() * 0.99F);
      } else {
         $this$shipEngine.setXRot($this$shipEngine.getXRot() * 0.85F);
         float var10000 = 90;
         Vec3 var25 = $this$shipEngine.getDeltaMovement();
         Intrinsics.checkNotNullExpressionValue(var25, "getDeltaMovement(...)");
         Vec3 var28 = $this$shipEngine.getViewVector(1.0F);
         Intrinsics.checkNotNullExpressionValue(var28, "getViewVector(...)");
         float direct = (var10000 - (float)VehicleVecUtils.calculateAngle(var25, var28)) / 90;
         $this$shipEngine.setXRot(
            (float)(
               $this$shipEngine.getXRot()
                  - direct * ($this$shipEngine.onGround() ? 0 : 1) * bodyPitchRate * $this$shipEngine.getDeltaMovement().horizontalDistance()
            )
         );
         $this$shipEngine.setYRot(
            (float)(
               $this$shipEngine.getYRot()
                  - 20
                     * $this$shipEngine.getDeltaMovement().horizontalDistance()
                     * $this$shipEngine.getDeltaRot()
                     * ($this$shipEngine.getPower() > 0.0F ? 1 : -1)
            )
         );
         $this$shipEngine.setDeltaMovement(
            $this$shipEngine.getDeltaMovement()
               .add(
                  $this$shipEngine.getViewVector(1.0F)
                     .scale(
                        0.11
                           * $this$shipEngine.getTargetSpeed()
                           * $this$shipEngine.getPower()
                           * (Mth.abs($this$shipEngine.getPower()) <= 1.0F ? Mth.abs($this$shipEngine.getPower()) : 1.0F)
                     )
               )
         );
         $this$shipEngine.setDeltaMovement(
            $this$shipEngine.getDeltaMovement()
               .add(
                  $this$shipEngine.getUpVec(1.0F)
                     .scale(
                        $this$shipEngine.getDeltaMovement().length()
                           * 0.005
                           * VehicleVecUtils.getSubmergedHeight($this$shipEngine)
                           * Mth.abs($this$shipEngine.getXRot())
                     )
               )
         );
      }

      $this$shipEngine.setZRot($this$shipEngine.getRoll() * 0.95F);
   }

   @JvmStatic
   public static final void helicopterEngine(@NotNull VehicleEntity $this$helicopterEngine, @NotNull EngineInfo.Helicopter engineInfo) {
      Intrinsics.checkNotNullParameter($this$helicopterEngine, "<this>");
      Intrinsics.checkNotNullParameter(engineInfo, "engineInfo");
      INSTANCE.runHelicopterEngine($this$helicopterEngine, engineInfo, true);
   }

   @JvmStatic
   public static final void helicopterControlLifecycle(@NotNull VehicleEntity $this$helicopterControlLifecycle, @NotNull EngineInfo.Helicopter engineInfo) {
      Intrinsics.checkNotNullParameter($this$helicopterControlLifecycle, "<this>");
      Intrinsics.checkNotNullParameter(engineInfo, "engineInfo");
      INSTANCE.runHelicopterEngine($this$helicopterControlLifecycle, engineInfo, false);
   }

   private final void runHelicopterEngine(VehicleEntity $this$runHelicopterEngine, EngineInfo.Helicopter engineInfo, boolean applyMotion) {
      int energyCost = (int)engineInfo.getEnergyCostRate();
      float powerAdd = engineInfo.getIncrement();
      float powerReduce = engineInfo.getDecrement();
      float pitchSpeed = engineInfo.getPitchSpeed();
      float yawSpeed = engineInfo.getYawSpeed();
      float rollSpeed = engineInfo.getRollSpeed();
      float lift = engineInfo.getLiftSpeed();
      float speed = engineInfo.getSpeed();
      if ($this$runHelicopterEngine.onGround()) {
         if (applyMotion) {
            $this$runHelicopterEngine.setDeltaMovement($this$runHelicopterEngine.getDeltaMovement().multiply(0.8, 1.0, 0.8));
         }
      } else {
         if (!$this$runHelicopterEngine.getSympatheticDetonated()) {
            $this$runHelicopterEngine.setZRot($this$runHelicopterEngine.getRoll() * ($this$runHelicopterEngine.backInputDown() ? 0.9F : 0.99F));
         }

         if (applyMotion) {
            float f = (float)Mth.clamp(
               0.93499F
                  - 0.01 * $this$runHelicopterEngine.getDeltaMovement().lengthSqr()
                  + 0.07 * speed
                  + 0.001F * Mth.abs((float)$this$runHelicopterEngine.getDeltaMovement().normalize().dot($this$runHelicopterEngine.getViewVector(1.0F))),
               0.01,
               0.99
            );
            $this$runHelicopterEngine.setDeltaMovement(
               $this$runHelicopterEngine.getDeltaMovement()
                  .add(
                     $this$runHelicopterEngine.getViewVector(1.0F)
                        .scale(
                           ($this$runHelicopterEngine.getXRot() < 0.0F ? -0.001 : ($this$runHelicopterEngine.getXRot() > 0.0F ? 0.001 : 0.0))
                              * $this$runHelicopterEngine.getDeltaMovement().length()
                        )
                  )
            );
            $this$runHelicopterEngine.setDeltaMovement($this$runHelicopterEngine.getDeltaMovement().multiply(f, 0.95, f));
         }
      }

      if ($this$runHelicopterEngine.isInFluidType()
         && $this$runHelicopterEngine.tickCount % 4 == 0
         && VehicleVecUtils.getSubmergedHeight($this$runHelicopterEngine) > 0.5 * $this$runHelicopterEngine.getBbHeight()) {
         if (applyMotion) {
            $this$runHelicopterEngine.setDeltaMovement($this$runHelicopterEngine.getDeltaMovement().multiply(0.6, 0.6, 0.6));
         }

         RegistryAccess var10001 = $this$runHelicopterEngine.level().registryAccess();
         Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
         $this$runHelicopterEngine.hurt(
            ModDamageTypes.causeVehicleStrikeDamage(
               var10001,
               $this$runHelicopterEngine.getVehicle(),
               $this$runHelicopterEngine.getFirstPassenger() == null ? $this$runHelicopterEngine.getVehicle() : $this$runHelicopterEngine.getFirstPassenger()
            ),
            6 + (float)(20 * (($this$runHelicopterEngine.getLastTickSpeed() - 0.4) * ($this$runHelicopterEngine.getLastTickSpeed() - 0.4)))
         );
         $this$runHelicopterEngine.setCrash(true);
      }

      Entity pilot = $this$runHelicopterEngine.getFirstPassenger();
      List var10000 = $this$runHelicopterEngine.getPassengers();
      Intrinsics.checkNotNullExpressionValue(var10000, "getPassengers(...)");
      boolean hasPassenger = !var10000.isEmpty();
      float diffX = 0.0F;
      float diffZ = 0.0F;
      if ($this$runHelicopterEngine.getHealth() > 0.1F * $this$runHelicopterEngine.getMaxHealth()) {
         if (pilot == null) {
            $this$runHelicopterEngine.setLeftInputDown(false);
            $this$runHelicopterEngine.setRightInputDown(false);
            $this$runHelicopterEngine.setForwardInputDown(false);
            $this$runHelicopterEngine.setBackInputDown(false);
            $this$runHelicopterEngine.setUpInputDown(false);
            $this$runHelicopterEngine.setDownInputDown(false);
            if (!$this$runHelicopterEngine.isWreck()) {
               $this$runHelicopterEngine.setRoll($this$runHelicopterEngine.getRoll() * 0.99F);
               $this$runHelicopterEngine.setXRot(
                  $this$runHelicopterEngine.getXRot()
                     - 0.5F * (float)$this$runHelicopterEngine.getDeltaMovement().dot($this$runHelicopterEngine.getViewVector(1.0F))
               );
               $this$runHelicopterEngine.setRoll(
                  $this$runHelicopterEngine.getRoll()
                     - 0.5F * (float)$this$runHelicopterEngine.getDeltaMovement().dot($this$runHelicopterEngine.getRightVec(1.0F))
               );
            }

            if (!hasPassenger && $this$runHelicopterEngine.getEngineStartOver()) {
               $this$runHelicopterEngine.setPower(
                  org.joml.Math.max($this$runHelicopterEngine.getPower() * 0.99F, $this$runHelicopterEngine.onGround() ? 0.0F : 0.048F)
               );
            }
         } else {
            if ($this$runHelicopterEngine.getHoverMode()) {
               $this$runHelicopterEngine.setRoll($this$runHelicopterEngine.getRoll() * 0.97F);
               $this$runHelicopterEngine.setRoll(
                  $this$runHelicopterEngine.getRoll()
                     - 0.5F * (float)$this$runHelicopterEngine.getDeltaMovement().dot($this$runHelicopterEngine.getRightVec(1.0F))
               );
               $this$runHelicopterEngine.setXRot($this$runHelicopterEngine.getXRot() * 0.97F);
               $this$runHelicopterEngine.setXRot(
                  $this$runHelicopterEngine.getXRot()
                     - 0.5F * (float)$this$runHelicopterEngine.getDeltaMovement().dot($this$runHelicopterEngine.getViewVector(1.0F))
               );
               rollSpeed *= 0.05F;
               yawSpeed *= 0.5F;
               pitchSpeed *= 0.2F;
               if (applyMotion) {
                  $this$runHelicopterEngine.setDeltaMovement($this$runHelicopterEngine.getDeltaMovement().multiply(0.95, 1.0, 0.95));
               }
            }

            if ($this$runHelicopterEngine.rightInputDown()) {
               int up = $this$runHelicopterEngine.getHoldTick();
               $this$runHelicopterEngine.setHoldTick(up + 1);
               $this$runHelicopterEngine.setDeltaRot(
                  $this$runHelicopterEngine.getDeltaRot()
                     - 1.0F * org.joml.Math.min($this$runHelicopterEngine.getHoldTick(), 7) * $this$runHelicopterEngine.getPower()
               );
            } else if ($this$runHelicopterEngine.leftInputDown()) {
               int var22 = $this$runHelicopterEngine.getHoldTick();
               $this$runHelicopterEngine.setHoldTick(var22 + 1);
               $this$runHelicopterEngine.setDeltaRot(
                  $this$runHelicopterEngine.getDeltaRot()
                     + 1.0F * org.joml.Math.min($this$runHelicopterEngine.getHoldTick(), 7) * $this$runHelicopterEngine.getPower()
               );
            } else {
               $this$runHelicopterEngine.setHoldTick(0);
            }

            $this$runHelicopterEngine.setXRot(
               $this$runHelicopterEngine.getXRot()
                  + ($this$runHelicopterEngine.onGround() ? 0.0F : 1.5F)
                     * pitchSpeed
                     * $this$runHelicopterEngine.getMouseMoveSpeedY()
                     * $this$runHelicopterEngine.getSynchedPropellerRot()
            );
            $this$runHelicopterEngine.setZRot(
               $this$runHelicopterEngine.getRoll()
                  - rollSpeed
                     * (
                        $this$runHelicopterEngine.getDeltaRot()
                           + ($this$runHelicopterEngine.onGround() ? 0.0F : 0.25F)
                              * $this$runHelicopterEngine.getMouseMoveSpeedX()
                              * $this$runHelicopterEngine.getSynchedPropellerRot()
                     )
            );
            $this$runHelicopterEngine.setYRot(
               $this$runHelicopterEngine.getYRot()
                  + yawSpeed
                     * Mth.clamp(
                        ($this$runHelicopterEngine.onGround() ? 0.1F : 2.0F)
                              * $this$runHelicopterEngine.getMouseMoveSpeedX()
                              * $this$runHelicopterEngine.getSynchedPropellerRot()
                           + ($this$runHelicopterEngine.getSubEngineDamaged() ? 25 : 0) * $this$runHelicopterEngine.getSynchedPropellerRot(),
                        -10.0F,
                        10.0F
                     )
            );
            $this$runHelicopterEngine.setYRot(
               $this$runHelicopterEngine.getYRot()
                  + BaseHelicopterTailRotor.step(
                     $this$runHelicopterEngine,
                     engineInfo,
                     HelicopterPedals.direction($this$runHelicopterEngine.getVehicleFlightControlBits()),
                     $this$runHelicopterEngine.getSubEngineDamaged()
                  )
            );
            if ($this$runHelicopterEngine.onGround()) {
               $this$runHelicopterEngine.setHoverMode(false);
               $this$runHelicopterEngine.setZRot($this$runHelicopterEngine.getRoll() * 0.98F);
               $this$runHelicopterEngine.setXRot($this$runHelicopterEngine.getXRot() * 0.98F);
            }
         }

         if (!$this$runHelicopterEngine.hasOperationalPower(energyCost)) {
            $this$runHelicopterEngine.setPower($this$runHelicopterEngine.getPower() * 0.995F);
            $this$runHelicopterEngine.setForwardInputDown(false);
            $this$runHelicopterEngine.setBackInputDown(false);
            $this$runHelicopterEngine.setEngineStart(false);
            $this$runHelicopterEngine.setEngineStartOver(false);
         } else if (applyMotion && pilot != null && !$this$runHelicopterEngine.level().isClientSide) {
            if ($this$runHelicopterEngine.upInputDown()) {
               $this$runHelicopterEngine.setUpInputDown(false);
               $this$runHelicopterEngine.setHoverMode(!$this$runHelicopterEngine.getHoverMode());
            }

            double throttle = BaseHelicopterLevers.move($this$runHelicopterEngine, pilot);
            if (!$this$runHelicopterEngine.getEngineStart() && throttle > 0.0) {
               $this$runHelicopterEngine.setEngineStart(true);
               $this$runHelicopterEngine.level()
                  .playSound(null, $this$runHelicopterEngine, engineInfo.getEngineStartSound(), $this$runHelicopterEngine.getSoundSource(), 3.0F, 1.0F);
            }

            if ($this$runHelicopterEngine.getEngineStart() && !$this$runHelicopterEngine.getEngineStartOver()) {
               $this$runHelicopterEngine.setPower(org.joml.Math.min($this$runHelicopterEngine.getPower() + 0.0012F * powerAdd, 0.045F));
            } else if ($this$runHelicopterEngine.getEngineStartOver()) {
               $this$runHelicopterEngine.setPower(BaseHelicopterLevers.power($this$runHelicopterEngine, engineInfo, $this$runHelicopterEngine.getPower()));
            }

            $this$runHelicopterEngine.setHoldPowerTick(0);
         } else {
            boolean up = $this$runHelicopterEngine.forwardInputDown();
            boolean down = $this$runHelicopterEngine.downInputDown();
            if ($this$runHelicopterEngine.upInputDown()) {
               $this$runHelicopterEngine.setUpInputDown(false);
               $this$runHelicopterEngine.setHoverMode(!$this$runHelicopterEngine.getHoverMode());
            }

            if (!$this$runHelicopterEngine.getEngineStart() && up) {
               $this$runHelicopterEngine.setEngineStart(true);
               $this$runHelicopterEngine.level()
                  .playSound(null, $this$runHelicopterEngine, engineInfo.getEngineStartSound(), $this$runHelicopterEngine.getSoundSource(), 3.0F, 1.0F);
            }

            if (up && $this$runHelicopterEngine.getEngineStartOver()) {
               int force = $this$runHelicopterEngine.getHoldPowerTick();
               $this$runHelicopterEngine.setHoldPowerTick(force + 1);
               $this$runHelicopterEngine.setPower(
                  org.joml.Math.min(
                     $this$runHelicopterEngine.getPower() + 7.0E-4F * powerAdd * org.joml.Math.min($this$runHelicopterEngine.getHoldPowerTick(), 10), 0.12F
                  )
               );
            }

            if ($this$runHelicopterEngine.getEngineStartOver()) {
               if (down) {
                  int var25 = $this$runHelicopterEngine.getHoldPowerTick();
                  $this$runHelicopterEngine.setHoldPowerTick(var25 + 1);
                  $this$runHelicopterEngine.setPower(
                     org.joml.Math.max(
                        $this$runHelicopterEngine.getPower() - 0.001F * powerReduce * org.joml.Math.min($this$runHelicopterEngine.getHoldPowerTick(), 5),
                        $this$runHelicopterEngine.onGround() ? 0.0F : 0.035F / lift
                     )
                  );
               } else if ($this$runHelicopterEngine.backInputDown()) {
                  int var26 = $this$runHelicopterEngine.getHoldPowerTick();
                  $this$runHelicopterEngine.setHoldPowerTick(var26 + 1);
                  $this$runHelicopterEngine.setPower(
                     org.joml.Math.max(
                        $this$runHelicopterEngine.getPower() - 0.001F * powerReduce * org.joml.Math.min($this$runHelicopterEngine.getHoldPowerTick(), 5),
                        $this$runHelicopterEngine.onGround() ? 0.0F : 0.058F / lift
                     )
                  );
               }
            }

            if ($this$runHelicopterEngine.getEngineStart() && !$this$runHelicopterEngine.getEngineStartOver()) {
               $this$runHelicopterEngine.setPower(org.joml.Math.min($this$runHelicopterEngine.getPower() + 0.0012F * powerAdd, 0.045F));
            }

            if (!up && !down && !$this$runHelicopterEngine.backInputDown() && $this$runHelicopterEngine.getEngineStartOver()) {
               float force = ($this$runHelicopterEngine.getHoverMode() ? 0.01F : 0.002F) * (float)$this$runHelicopterEngine.getDeltaMovement().y();
               $this$runHelicopterEngine.setPower(
                  $this$runHelicopterEngine.getDeltaMovement().y() < 0.0
                     ? org.joml.Math.min($this$runHelicopterEngine.getPower() - force, 0.12F)
                     : org.joml.Math.max($this$runHelicopterEngine.getPower() - ($this$runHelicopterEngine.onGround() ? 0.25F * force : force), 0.0F)
               );
               $this$runHelicopterEngine.setHoldPowerTick(0);
            }
         }
      } else if ($this$runHelicopterEngine.getEngineStartOver()) {
         $this$runHelicopterEngine.setPower(
            org.joml.Math.max(
               $this$runHelicopterEngine.getPower() - ($this$runHelicopterEngine.isWreck() ? 6.0E-4F : 3.0E-4F),
               $this$runHelicopterEngine.onGround() ? 0.0F : 0.04F
            )
         );
         if (!$this$runHelicopterEngine.onGround()) {
            $this$runHelicopterEngine.setDestroyRot($this$runHelicopterEngine.getDestroyRot() + ($this$runHelicopterEngine.isWreck() ? 0.2F : 0.06F));
         }

         $this$runHelicopterEngine.setDestroyRot($this$runHelicopterEngine.getDestroyRot() * ($this$runHelicopterEngine.onGround() ? 0.99F : 0.994F));
         diffX = -15 - $this$runHelicopterEngine.getXRot();
         diffZ = -35 - $this$runHelicopterEngine.getRoll();
         $this$runHelicopterEngine.setXRot($this$runHelicopterEngine.getXRot() + diffX * 0.2F * $this$runHelicopterEngine.getSynchedPropellerRot());
         $this$runHelicopterEngine.setYRot($this$runHelicopterEngine.getYRot() + $this$runHelicopterEngine.getDestroyRot());
         $this$runHelicopterEngine.setZRot($this$runHelicopterEngine.getRoll() + diffZ * 0.75F * $this$runHelicopterEngine.getSynchedPropellerRot());
         if (applyMotion) {
            $this$runHelicopterEngine.setDeltaMovement(
               $this$runHelicopterEngine.getDeltaMovement()
                  .add($this$runHelicopterEngine.getViewVector(1.0F).scale((double)-0.006F * $this$runHelicopterEngine.getDestroyRot()))
            );
         }
      }

      if ($this$runHelicopterEngine.getMainEngineDamaged()) {
         $this$runHelicopterEngine.setPower($this$runHelicopterEngine.getPower() * 0.98F);
      }

      $this$runHelicopterEngine.setDeltaRot($this$runHelicopterEngine.getDeltaRot() * 0.9F);
      $this$runHelicopterEngine.setSynchedPropellerRot(
         Mth.lerp(0.18F, $this$runHelicopterEngine.getSynchedPropellerRot(), $this$runHelicopterEngine.getPower())
      );
      $this$runHelicopterEngine.advanceHelicopterRotorDegrees(225.0F * $this$runHelicopterEngine.getSynchedPropellerRot());
      $this$runHelicopterEngine.setSynchedPropellerRot($this$runHelicopterEngine.getSynchedPropellerRot() * 0.9995F);
      if ($this$runHelicopterEngine.getEngineStart()) {
         $this$runHelicopterEngine.consumeOperationalPower((int)(energyCost * 8.3333F * Mth.abs($this$runHelicopterEngine.getPower())));
      }

      if (applyMotion) {
         $this$runHelicopterEngine.setDeltaMovement(
            $this$runHelicopterEngine.getDeltaMovement()
               .add($this$runHelicopterEngine.getUpVec(1.0F).scale($this$runHelicopterEngine.getSynchedPropellerRot() * lift * 0.66F))
         );
      }

      if ($this$runHelicopterEngine.getPower() > 0.04F) {
         $this$runHelicopterEngine.setEngineStart(true);
         $this$runHelicopterEngine.setEngineStartOver(true);
      }

      if ($this$runHelicopterEngine.getPower() < 4.0E-4F) {
         $this$runHelicopterEngine.setEngineStart(false);
         $this$runHelicopterEngine.setEngineStartOver(false);
      }
   }

   @JvmStatic
   public static final void aircraftEngine(@NotNull VehicleEntity $this$aircraftEngine, @NotNull EngineInfo.Aircraft engineInfo) {
      Intrinsics.checkNotNullParameter($this$aircraftEngine, "<this>");
      Intrinsics.checkNotNullParameter(engineInfo, "engineInfo");
      float powerAdd = engineInfo.getIncrement();
      float powerReduce = engineInfo.getDecrement();
      float pitchSpeed = engineInfo.getPitchSpeed();
      float yawSpeed = engineInfo.getYawSpeed();
      float rollSpeed = engineInfo.getRollSpeed();
      float lift = engineInfo.getLiftSpeed();
      float speedRate = engineInfo.getSpeedRate();
      double resistance = engineInfo.getResistance() * ($this$aircraftEngine.downInputDown() ? 1.5 : 1.0);
      float gearRotateAngle = engineInfo.getGearRotateAngle();
      int energyCost = (int)(engineInfo.getEnergyCostRate() * Mth.abs($this$aircraftEngine.getPower()));
      double speedSqr = $this$aircraftEngine.getDeltaMovement().lengthSqr();
      double speed = $this$aircraftEngine.getDeltaMovement().length();
      double dotViewVector = $this$aircraftEngine.getDeltaMovement().dot($this$aircraftEngine.getViewVector(1.0F));
      double normalizeDotViewVector = $this$aircraftEngine.getDeltaMovement().normalize().dot($this$aircraftEngine.getViewVector(1.0F));
      float f = (float)Mth.clamp(0.96 - 0.0017 * resistance * speedSqr - 1.0E-5 * (1 - Mth.abs((float)normalizeDotViewVector)), 0.01, 0.99);
      if ($this$aircraftEngine.onGround()) {
         if ($this$aircraftEngine.isWreck()) {
            $this$aircraftEngine.setDeltaMovement($this$aircraftEngine.getDeltaMovement().multiply(0.9, 1.0, 0.9));
         }

         f = 0.497F + 0.45F * Mth.abs((float)normalizeDotViewVector);
         $this$aircraftEngine.setDeltaMovement(
            $this$aircraftEngine.getDeltaMovement().add($this$aircraftEngine.getViewVector(1.0F).normalize().scale(0.05 * dotViewVector))
         );
      } else {
         boolean forward = dotViewVector > 0.0;
         $this$aircraftEngine.setDeltaMovement(
            $this$aircraftEngine.getDeltaMovement().add($this$aircraftEngine.getViewVector(1.0F).scale((forward ? 0.04 : -0.04) * dotViewVector))
         );
      }

      $this$aircraftEngine.setDeltaMovement($this$aircraftEngine.getDeltaMovement().multiply(f, f, f));
      if ($this$aircraftEngine.isInFluidType() && $this$aircraftEngine.tickCount % 4 == 0) {
         $this$aircraftEngine.setDeltaMovement($this$aircraftEngine.getDeltaMovement().multiply(0.6, 0.6, 0.6));
         if ($this$aircraftEngine.getLastTickSpeed() > 0.4) {
            RegistryAccess var10001 = $this$aircraftEngine.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
            $this$aircraftEngine.hurt(
               ModDamageTypes.causeVehicleStrikeDamage(
                  var10001,
                  $this$aircraftEngine,
                  $this$aircraftEngine.getFirstPassenger() == null ? $this$aircraftEngine : $this$aircraftEngine.getFirstPassenger()
               ),
               (float)(20 * (($this$aircraftEngine.getLastTickSpeed() - 0.4) * ($this$aircraftEngine.getLastTickSpeed() - 0.4)))
            );
         }

         $this$aircraftEngine.setCrash(true);
      }

      if (!$this$aircraftEngine.hasOperationalPower(energyCost)) {
         $this$aircraftEngine.setForwardInputDown(false);
         $this$aircraftEngine.setBackInputDown(false);
         $this$aircraftEngine.setEngineStart(false);
         $this$aircraftEngine.setEngineStartOver(false);
         $this$aircraftEngine.setPower($this$aircraftEngine.getPower() * 0.996F);
         $this$aircraftEngine.setDeltaMovement($this$aircraftEngine.getDeltaMovement().multiply(0.998, 1.0, 0.998));
      } else {
         $this$aircraftEngine.consumeOperationalPower(energyCost);
      }

      if ($this$aircraftEngine.getHealth() > 0.1F * $this$aircraftEngine.getMaxHealth()) {
         if ($this$aircraftEngine.getPassengers().isEmpty() || $this$aircraftEngine.isInFluidType()) {
            $this$aircraftEngine.setLeftInputDown(false);
            $this$aircraftEngine.setRightInputDown(false);
            $this$aircraftEngine.setForwardInputDown(false);
            $this$aircraftEngine.setBackInputDown(false);
            if ($this$aircraftEngine.onGround()) {
               $this$aircraftEngine.setPower($this$aircraftEngine.getPower() * 0.95F);
               $this$aircraftEngine.setDeltaMovement($this$aircraftEngine.getDeltaMovement().multiply(0.94, 1.0, 0.94));
            } else {
               $this$aircraftEngine.setPower($this$aircraftEngine.getPower() * 0.995F);
               $this$aircraftEngine.setXRot(Mth.clamp($this$aircraftEngine.getXRot() + 0.1F, -89.0F, 89.0F));
            }
         }

         if ($this$aircraftEngine.getFirstPassenger() != null) {
            if (!$this$aircraftEngine.getEngineStart() && $this$aircraftEngine.forwardInputDown() && $this$aircraftEngine.getPower() > 0.01F) {
               $this$aircraftEngine.setEngineStart(true);
               $this$aircraftEngine.level()
                  .playSound(null, $this$aircraftEngine, engineInfo.getEngineStartSound(), $this$aircraftEngine.getSoundSource(), 3.0F, 1.0F);
            }

            if ($this$aircraftEngine.sprintInputDown() || $this$aircraftEngine.onGround()) {
               powerAdd *= 1.6F;
            }

            if ($this$aircraftEngine.hasOperationalPower(energyCost)) {
               Object maxPower = !$this$aircraftEngine.sprintInputDown() && !$this$aircraftEngine.onGround()
                  ? ($this$aircraftEngine.getPower() > 1.0F ? $this$aircraftEngine.getPower() - 0.012 : 1)
                  : 3;
               if ($this$aircraftEngine.forwardInputDown()) {
                  $this$aircraftEngine.setPower((float)Mth.clamp($this$aircraftEngine.getPower() + 0.006F * powerAdd, -0.1, ((Number)maxPower).doubleValue()));
               }

               if ($this$aircraftEngine.backInputDown()) {
                  $this$aircraftEngine.setPower(
                     org.joml.Math.max($this$aircraftEngine.getPower() - 0.006F * powerReduce, $this$aircraftEngine.onGround() ? -0.2F : 0.025F)
                  );
               }
            }

            if (!$this$aircraftEngine.onGround()) {
               if ($this$aircraftEngine.rightInputDown()) {
                  int var29 = $this$aircraftEngine.getHoldTick();
                  $this$aircraftEngine.setHoldTick(var29 + 1);
                  $this$aircraftEngine.setDeltaRot($this$aircraftEngine.getDeltaRot() - 0.05F * org.joml.Math.min($this$aircraftEngine.getHoldTick(), 12));
               } else if ($this$aircraftEngine.leftInputDown()) {
                  int var30 = $this$aircraftEngine.getHoldTick();
                  $this$aircraftEngine.setHoldTick(var30 + 1);
                  $this$aircraftEngine.setDeltaRot($this$aircraftEngine.getDeltaRot() + 0.05F * org.joml.Math.min($this$aircraftEngine.getHoldTick(), 12));
               } else {
                  $this$aircraftEngine.setHoldTick(0);
               }
            } else {
               $this$aircraftEngine.setHoldTick(0);
            }

            if ($this$aircraftEngine.downInputDown()) {
               if ($this$aircraftEngine.onGround()) {
                  $this$aircraftEngine.setPower($this$aircraftEngine.getPower() * 0.92F);
                  $this$aircraftEngine.setDeltaMovement($this$aircraftEngine.getDeltaMovement().multiply(0.97, 1.0, 0.97));
               } else {
                  $this$aircraftEngine.setPower(org.joml.Math.max($this$aircraftEngine.getPower() * 0.97F, $this$aircraftEngine.onGround() ? -0.3F : 0.025F));
               }

               $this$aircraftEngine.setPlaneBreak(org.joml.Math.min($this$aircraftEngine.getPlaneBreak() + 10, 60.0F));
            }
         }

         float rotSpeed = 0.3F + 3.2F * Mth.abs(VectorTool.calculateY($this$aircraftEngine.getRoll()));
         float addY = Mth.clamp(org.joml.Math.max(0.24F * (float)speed, 0.0F) * $this$aircraftEngine.getMouseMoveSpeedX(), -rotSpeed, rotSpeed);
         if ($this$aircraftEngine.onGround()) {
            addY = Mth.clamp(Mth.clamp(0.6F * (float)speed, 0.0F, 0.75F) * $this$aircraftEngine.getMouseMoveSpeedX(), -1.0F, 1.0F);
         }

         float addX = Mth.clamp((float)Mth.clamp(dotViewVector - 0.24, 0.1, 0.2) * $this$aircraftEngine.getMouseMoveSpeedY(), -3.5F, 3.5F);
         float addZ = $this$aircraftEngine.getDeltaRot()
            - (
                  !$this$aircraftEngine.onGround() && !(Mth.abs($this$aircraftEngine.getRoll()) > 60.0F)
                     ? 0.02F * (60 - Mth.abs($this$aircraftEngine.getRoll())) / 60
                     : 0.0F
               )
               * $this$aircraftEngine.getMouseMoveSpeedX()
               * (float)dotViewVector;
         $this$aircraftEngine.setYRot($this$aircraftEngine.getYRot() + yawSpeed * addY);
         if (!$this$aircraftEngine.onGround()) {
            $this$aircraftEngine.setXRot($this$aircraftEngine.getXRot() + pitchSpeed * addX);
            if ($this$aircraftEngine.tickCount > 5) {
               INSTANCE.updateRotation($this$aircraftEngine);
            }

            if ($this$aircraftEngine.getRoll() > 0.0F && addY < 0.0F || $this$aircraftEngine.getRoll() < 0.0F && addY > 0.0F) {
               addY *= Mth.clamp(1.0F - Mth.abs($this$aircraftEngine.getRoll()) / 45, 0.0F, 1.0F);
            }

            $this$aircraftEngine.setZRot($this$aircraftEngine.getRoll() - rollSpeed * addZ);
         }

         if (!$this$aircraftEngine.onGround()) {
            float xSpeed = 1 - Mth.clamp((Mth.abs($this$aircraftEngine.getXRot()) - 60) / 90, 0.0F, 1.0F);
            float zSpeed = Mth.clamp(Mth.abs($this$aircraftEngine.getRoll()) / 90, 0.0F, 1.0F);
            if ($this$aircraftEngine.getRoll() > 0.0F) {
               $this$aircraftEngine.setZRot($this$aircraftEngine.getRoll() - org.joml.Math.min(zSpeed, $this$aircraftEngine.getRoll()));
            } else if ($this$aircraftEngine.getRoll() < 0.0F) {
               $this$aircraftEngine.setZRot($this$aircraftEngine.getRoll() + org.joml.Math.min(zSpeed, -$this$aircraftEngine.getRoll()));
            }

            $this$aircraftEngine.setRoll($this$aircraftEngine.getRoll() * xSpeed);
         }

         $this$aircraftEngine.setPropellerRot($this$aircraftEngine.getPropellerRot() + 30 * $this$aircraftEngine.getPower());
         if (engineInfo.getHasGear()) {
            if ($this$aircraftEngine.upInputDown()) {
               $this$aircraftEngine.setUpInputDown(false);
               if ($this$aircraftEngine.getSynchedGearRot() == 0.0F && !$this$aircraftEngine.onGround()) {
                  $this$aircraftEngine.setGearUp(true);
               } else if ($this$aircraftEngine.getSynchedGearRot() == 1.0F) {
                  $this$aircraftEngine.setGearUp(false);
               }
            }

            $this$aircraftEngine.setSynchedGearRot(
               $this$aircraftEngine.getGearUp()
                  ? org.joml.Math.min($this$aircraftEngine.getSynchedGearRot() + 0.05F, 1.0F)
                  : org.joml.Math.max($this$aircraftEngine.getSynchedGearRot() - 0.05F, 0.0F)
            );
            $this$aircraftEngine.setGearRot($this$aircraftEngine.getSynchedGearRot() * gearRotateAngle);
         }

         float flapX = (1 - Mth.abs($this$aircraftEngine.getRoll()) / 90) * Mth.clamp($this$aircraftEngine.getMouseMoveSpeedY() * 3, -15.0F, 15.0F)
            - VectorTool.calculateY($this$aircraftEngine.getRoll()) * Mth.clamp($this$aircraftEngine.getMouseMoveSpeedX() * 3, -15.0F, 15.0F);
         $this$aircraftEngine.setFlap1LRot(Mth.clamp(-flapX - 15 * addZ - $this$aircraftEngine.getPlaneBreak(), -15.0F, 15.0F));
         $this$aircraftEngine.setFlap1RRot(Mth.clamp(-flapX + 15 * addZ - $this$aircraftEngine.getPlaneBreak(), -15.0F, 15.0F));
         $this$aircraftEngine.setFlap1L2Rot(Mth.clamp(-flapX - 15 * addZ + $this$aircraftEngine.getPlaneBreak(), -15.0F, 15.0F));
         $this$aircraftEngine.setFlap1R2Rot(Mth.clamp(-flapX + 15 * addZ + $this$aircraftEngine.getPlaneBreak(), -15.0F, 15.0F));
         $this$aircraftEngine.setFlap2LRot(Mth.clamp(flapX - 15 * addZ, -15.0F, 15.0F));
         $this$aircraftEngine.setFlap2RRot(Mth.clamp(flapX + 15 * addZ, -15.0F, 15.0F));
         float flapY = (1 - Mth.abs($this$aircraftEngine.getRoll()) / 90) * Mth.clamp($this$aircraftEngine.getMouseMoveSpeedX() * 3, -15.0F, 15.0F)
            + VectorTool.calculateY($this$aircraftEngine.getRoll()) * Mth.clamp($this$aircraftEngine.getMouseMoveSpeedY() * 3, -15.0F, 15.0F);
         $this$aircraftEngine.setFlap3Rot(flapY * 5);
      } else {
         $this$aircraftEngine.setPower(
            org.joml.Math.max(
               $this$aircraftEngine.getPower() - ($this$aircraftEngine.onGround() ? 0.03F : 3.0E-4F), $this$aircraftEngine.onGround() ? 0.0F : 0.02F
            )
         );
         if ($this$aircraftEngine.onGround()) {
            $this$aircraftEngine.setDestroyRot($this$aircraftEngine.getDestroyRot() * 0.95F);
         } else {
            $this$aircraftEngine.setDestroyRot($this$aircraftEngine.getDestroyRot() + 0.1F);
         }

         float diffX = 90 - $this$aircraftEngine.getXRot();
         $this$aircraftEngine.setXRot($this$aircraftEngine.getXRot() + diffX * 0.001F * $this$aircraftEngine.getDestroyRot());
         $this$aircraftEngine.setZRot($this$aircraftEngine.getRoll() - $this$aircraftEngine.getDestroyRot());
         $this$aircraftEngine.setDeltaMovement($this$aircraftEngine.getDeltaMovement().add(0.0, -0.03, 0.0));
         $this$aircraftEngine.setDeltaMovement($this$aircraftEngine.getDeltaMovement().add(0.0, -$this$aircraftEngine.getDestroyRot() * 0.005, 0.0));
      }

      $this$aircraftEngine.setDeltaRot($this$aircraftEngine.getDeltaRot() * 0.9F);
      $this$aircraftEngine.setPlaneBreak($this$aircraftEngine.getPlaneBreak() * 0.8F);
      if ($this$aircraftEngine.onGround()) {
         $this$aircraftEngine.setPower($this$aircraftEngine.getPower() * 0.995F);
      }

      if ($this$aircraftEngine.getMainEngineDamaged()) {
         $this$aircraftEngine.setPower($this$aircraftEngine.getPower() * 0.96F);
      }

      if ($this$aircraftEngine.getSubEngineDamaged()) {
         $this$aircraftEngine.setPower($this$aircraftEngine.getPower() * 0.96F);
      }

      double flapAngle = (
            $this$aircraftEngine.getFlap1LRot()
               + $this$aircraftEngine.getFlap1RRot()
               + $this$aircraftEngine.getFlap1L2Rot()
               + $this$aircraftEngine.getFlap1R2Rot()
         )
         / 50;
      $this$aircraftEngine.setDeltaMovement(
         $this$aircraftEngine.getDeltaMovement()
            .add(
               $this$aircraftEngine.getUpVec(1.0F)
                  .scale(
                     (1 - Mth.abs((float)$this$aircraftEngine.getDeltaMovement().normalize().dot($this$aircraftEngine.getUpVec(1.0F))))
                        * speed
                        * 0.008
                        * lift
                        * (flapAngle + Mth.clamp(4 - 0.25 * Mth.abs((float)dotViewVector), 1.0, 4.0))
                  )
            )
      );
      double force = 0.047 * $this$aircraftEngine.getPower();
      $this$aircraftEngine.setDeltaMovement($this$aircraftEngine.getDeltaMovement().add($this$aircraftEngine.getViewVector(1.0F).scale(force * speedRate)));
      double vd = 0.05 * $this$aircraftEngine.getDeltaMovement().dot($this$aircraftEngine.getUpVec(1.0F).scale(-1.0));
      if (!$this$aircraftEngine.onGround() && $this$aircraftEngine.tickCount > 10 && vd > 0.05 && Mth.abs($this$aircraftEngine.getXRot()) < 25.0F) {
         $this$aircraftEngine.setDeltaMovement($this$aircraftEngine.getDeltaMovement().add($this$aircraftEngine.getViewVector(1.0F).scale(vd)));
      }

      if ($this$aircraftEngine.getPower() > 0.2F) {
         $this$aircraftEngine.setEngineStart(true);
         $this$aircraftEngine.setEngineStartOver(true);
      }

      if ($this$aircraftEngine.getPower() < 4.0E-4F) {
         $this$aircraftEngine.setEngineStart(false);
         $this$aircraftEngine.setEngineStartOver(false);
      }
   }

   private final void updateRotation(VehicleEntity entity) {
      Vec3 d0 = entity.getDeltaMovement().add(0.0, -0.36, 0.0);
      if (Mth.abs(entity.getXRot()) < 60.0F) {
         Intrinsics.checkNotNull(d0);
         float diffY = (float)Mth.wrapDegrees(-VehicleVecUtils.getYRotFromVector(d0) - entity.getYRot());
         entity.setYRot(entity.getYRot() + 0.01F * diffY);
      }

      if (Mth.abs(entity.getXRot()) < 90.0F) {
         Intrinsics.checkNotNull(d0);
         float diffX = (float)Mth.wrapDegrees(-VehicleVecUtils.getXRotFromVector(d0) - entity.getXRot());
         entity.setXRot(entity.getXRot() + 0.01F * diffX);
      }
   }

   @JvmStatic
   public static final void tomEngine(@NotNull VehicleEntity $this$tomEngine, @NotNull EngineInfo.Tom6 engineInfo) {
      Intrinsics.checkNotNullParameter($this$tomEngine, "<this>");
      Intrinsics.checkNotNullParameter(engineInfo, "engineInfo");
      float powerAdd = engineInfo.getIncrement();
      float powerReduce = engineInfo.getDecrement();
      float pitchSpeed = engineInfo.getPitchSpeed();
      float yawSpeed = engineInfo.getYawSpeed();
      float rollSpeed = engineInfo.getRollSpeed();
      float lift = engineInfo.getLiftSpeed();
      float speedRate = engineInfo.getSpeedRate();
      int energyCost = (int)(engineInfo.getEnergyCostRate() * Mth.abs($this$tomEngine.getPower()));
      float f = (float)Mth.clamp(
         org.joml.Math.max(($this$tomEngine.onGround() ? 0.96F : 1.0F) - 0.015 * $this$tomEngine.getDeltaMovement().lengthSqr(), 0.5)
            + 1.0E-4F * Mth.abs((float)$this$tomEngine.getDeltaMovement().normalize().dot($this$tomEngine.getViewVector(1.0F))),
         0.01,
         0.99
      );
      Vec3 v0 = $this$tomEngine.getDeltaMovement().normalize().vectorTo($this$tomEngine.getViewVector(1.0F));
      $this$tomEngine.setDeltaMovement($this$tomEngine.getDeltaMovement().add(v0.normalize().scale($this$tomEngine.getDeltaMovement().length() * 0.05)));
      $this$tomEngine.setDeltaMovement($this$tomEngine.getDeltaMovement().multiply(f, f, f));
      if ($this$tomEngine.isInFluidType() && $this$tomEngine.tickCount % 4 == 0) {
         $this$tomEngine.setDeltaMovement($this$tomEngine.getDeltaMovement().multiply(0.6, 0.6, 0.6));
         if ($this$tomEngine.getLastTickSpeed() > 0.4) {
            RegistryAccess var10001 = $this$tomEngine.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
            $this$tomEngine.hurt(
               ModDamageTypes.causeVehicleStrikeDamage(
                  var10001, $this$tomEngine, $this$tomEngine.getFirstPassenger() == null ? $this$tomEngine : $this$tomEngine.getFirstPassenger()
               ),
               (float)(20 * (($this$tomEngine.getLastTickSpeed() - 0.4) * ($this$tomEngine.getLastTickSpeed() - 0.4)))
            );
         }
      }

      Entity passenger = $this$tomEngine.getFirstPassenger();
      if (!$this$tomEngine.hasOperationalPower(energyCost)) {
         $this$tomEngine.setForwardInputDown(false);
         $this$tomEngine.setBackInputDown(false);
         $this$tomEngine.setEngineStart(false);
         $this$tomEngine.setEngineStartOver(false);
         $this$tomEngine.setPower($this$tomEngine.getPower() * 0.996F);
      } else {
         $this$tomEngine.consumeOperationalPower(energyCost);
      }

      if (passenger == null || $this$tomEngine.isInFluidType()) {
         $this$tomEngine.setLeftInputDown(false);
         $this$tomEngine.setRightInputDown(false);
         $this$tomEngine.setForwardInputDown(false);
         $this$tomEngine.setBackInputDown(false);
         $this$tomEngine.setPower($this$tomEngine.getPower() * 0.95F);
         if ($this$tomEngine.onGround()) {
            $this$tomEngine.setDeltaMovement($this$tomEngine.getDeltaMovement().multiply(0.94, 1.0, 0.94));
         } else {
            $this$tomEngine.setXRot(Mth.clamp($this$tomEngine.getXRot() + 0.1F, -89.0F, 89.0F));
         }
      } else if (passenger instanceof Player) {
         float maxPower = !$this$tomEngine.sprintInputDown() && !$this$tomEngine.onGround()
            ? ($this$tomEngine.getPower() > 1.0F ? $this$tomEngine.getPower() - 0.012F : 1.0F)
            : 2.2F;
         if ($this$tomEngine.forwardInputDown()) {
            $this$tomEngine.setPower(Mth.clamp($this$tomEngine.getPower() + 0.02F * powerAdd, -0.1F, maxPower));
         }

         if ($this$tomEngine.backInputDown()) {
            if ($this$tomEngine.onGround()) {
               $this$tomEngine.setDeltaMovement($this$tomEngine.getDeltaMovement().scale(0.97));
            }

            $this$tomEngine.setPower(org.joml.Math.max($this$tomEngine.getPower() - 0.01F * powerReduce, $this$tomEngine.onGround() ? -0.1F : 0.05F));
         }

         float diffY = org.joml.Math.clamp(-90.0F, 90.0F, Mth.wrapDegrees(((Player)passenger).getYHeadRot() - $this$tomEngine.getYRot()));
         float diffX = org.joml.Math.clamp(-60.0F, 60.0F, Mth.wrapDegrees(((Player)passenger).getXRot() - $this$tomEngine.getXRot()));
         float deltaRoll = Mth.abs(Mth.clamp($this$tomEngine.getRoll() / 60, -1.5F, 1.5F));
         float addY = Mth.clamp(
            org.joml.Math.min(
                     ($this$tomEngine.onGround() ? 1.5F : 0.9F) * (float)org.joml.Math.max($this$tomEngine.getDeltaMovement().length() - 0.06, 0.1), 0.9F
                  )
                  * diffY
               - 0.5F * $this$tomEngine.getDeltaRot(),
            -3 * (deltaRoll + 1),
            3 * (deltaRoll + 1)
         );
         float addX = Mth.clamp(org.joml.Math.min((float)org.joml.Math.max($this$tomEngine.getDeltaMovement().length() - 0.1, 0.01), 0.9F) * diffX, -4.0F, 4.0F);
         float addZ = $this$tomEngine.getDeltaRot() - ($this$tomEngine.onGround() ? 0.0F : 0.01F) * diffY * (float)$this$tomEngine.getDeltaMovement().length();
         float i = $this$tomEngine.getXRot() / 90;
         float yRotSync = addY * (1 - Mth.abs(i)) + addZ * i;
         $this$tomEngine.setYRot($this$tomEngine.getYRot() + yRotSync * yawSpeed);
         $this$tomEngine.setXRot(
            Mth.clamp($this$tomEngine.getXRot() + addX * pitchSpeed, $this$tomEngine.onGround() ? -12 : -120, $this$tomEngine.onGround() ? 3 : 120)
         );
         $this$tomEngine.setZRot($this$tomEngine.getRoll() - addZ * (1 - Mth.abs(i)) * rollSpeed);
         if (!$this$tomEngine.forwardInputDown() && !$this$tomEngine.backInputDown()) {
            $this$tomEngine.setPower($this$tomEngine.getPower() * 0.995F);
         }

         if (!$this$tomEngine.onGround()) {
            if ($this$tomEngine.rightInputDown()) {
               int var22 = $this$tomEngine.getHoldTick();
               $this$tomEngine.setHoldTick(var22 + 1);
               $this$tomEngine.setDeltaRot($this$tomEngine.getDeltaRot() - 0.04F * org.joml.Math.min($this$tomEngine.getHoldTick(), 20));
            } else if ($this$tomEngine.leftInputDown()) {
               $this$tomEngine.setDeltaRot($this$tomEngine.getDeltaRot() + 0.04F * org.joml.Math.min($this$tomEngine.getHoldTick(), 20));
            }
         }
      }

      if (!$this$tomEngine.onGround()) {
         float xSpeed = 1 + 20 * Mth.abs($this$tomEngine.getXRot() / 180);
         float speed = Mth.clamp(Mth.abs($this$tomEngine.getRoll()) / (90 / xSpeed), 0.0F, 1.0F);
         if ($this$tomEngine.getRoll() > 0.0F) {
            $this$tomEngine.setZRot($this$tomEngine.getRoll() - org.joml.Math.min(speed, $this$tomEngine.getRoll()));
         } else if ($this$tomEngine.getRoll() < 0.0F) {
            $this$tomEngine.setZRot($this$tomEngine.getRoll() + org.joml.Math.min(speed, -$this$tomEngine.getRoll()));
         }
      }

      $this$tomEngine.setDeltaRot($this$tomEngine.getDeltaRot() * 0.85F);
      if ($this$tomEngine.onGround()) {
         $this$tomEngine.setPower($this$tomEngine.getPower() * 0.995F);
      }

      $this$tomEngine.setDeltaMovement(
         $this$tomEngine.getDeltaMovement()
            .add(
               $this$tomEngine.getUpVec(1.0F)
                  .scale(
                     $this$tomEngine.getDeltaMovement().dot($this$tomEngine.getViewVector(1.0F))
                        * 0.022
                        * lift
                        * (1 + org.joml.Math.sin(($this$tomEngine.onGround() ? 25 : 30) * (float) (Math.PI / 180.0)))
                  )
            )
      );
      $this$tomEngine.setDeltaMovement(
         $this$tomEngine.getDeltaMovement().add($this$tomEngine.getViewVector(1.0F).scale(0.061 * speedRate * $this$tomEngine.getPower()))
      );
   }

   @JvmStatic
   public static final void wheelChairEngine(@NotNull VehicleEntity $this$wheelChairEngine, @NotNull EngineInfo.WheelChair engineInfo) {
      Intrinsics.checkNotNullParameter($this$wheelChairEngine, "<this>");
      Intrinsics.checkNotNullParameter(engineInfo, "engineInfo");
      double buoyancy = engineInfo.getBuoyancy();
      int energyCost = (int)(engineInfo.getEnergyCostRate() * Mth.abs($this$wheelChairEngine.getPower()));
      double wheelRotSpeed = engineInfo.getWheelRotSpeed();
      float wheelDifferential = (float)engineInfo.getWheelDifferential();
      float maxForwardSpeedRate = engineInfo.getMaxForwardSpeedRate();
      float maxBackwardSpeedRate = engineInfo.getMaxBackwardSpeedRate();
      float powerAdd = engineInfo.getIncrement();
      float powerReduce = engineInfo.getDecrement();
      float steeringSpeed = engineInfo.getSteeringSpeed();
      int jumpEnergyCost = engineInfo.getJumpEnergyCost();
      if (buoyancy != 0.0) {
         double fluidFloat = buoyancy * VehicleVecUtils.getSubmergedHeight($this$wheelChairEngine);
         $this$wheelChairEngine.setDeltaMovement($this$wheelChairEngine.getDeltaMovement().add(0.0, fluidFloat, 0.0));
      }

      if ($this$wheelChairEngine.onGround()) {
         float f0 = 0.63F + 0.25F * Mth.abs((float)$this$wheelChairEngine.getDeltaMovement().normalize().dot($this$wheelChairEngine.getViewVector(1.0F)));
         $this$wheelChairEngine.setDeltaMovement(
            $this$wheelChairEngine.getDeltaMovement()
               .add(
                  $this$wheelChairEngine.getViewVector(1.0F)
                     .normalize()
                     .scale(0.05 * $this$wheelChairEngine.getDeltaMovement().dot($this$wheelChairEngine.getViewVector(1.0F)))
               )
         );
         $this$wheelChairEngine.setDeltaMovement($this$wheelChairEngine.getDeltaMovement().multiply(f0, 0.99, f0));
      } else if ($this$wheelChairEngine.isInFluidType()) {
         float f1 = 0.74F + 0.09F * Mth.abs((float)$this$wheelChairEngine.getDeltaMovement().normalize().dot($this$wheelChairEngine.getViewVector(1.0F)));
         $this$wheelChairEngine.setDeltaMovement(
            $this$wheelChairEngine.getDeltaMovement()
               .add(
                  $this$wheelChairEngine.getViewVector(1.0F)
                     .normalize()
                     .scale(0.04 * $this$wheelChairEngine.getDeltaMovement().dot($this$wheelChairEngine.getViewVector(1.0F)))
               )
         );
         $this$wheelChairEngine.setDeltaMovement($this$wheelChairEngine.getDeltaMovement().multiply(f1, 0.85, f1));
      } else {
         $this$wheelChairEngine.setDeltaMovement($this$wheelChairEngine.getDeltaMovement().multiply(0.99, 0.99, 0.99));
      }

      $this$wheelChairEngine.setSprinting($this$wheelChairEngine.getDeltaMovement().horizontalDistance() > 0.15);
      Entity passenger0 = $this$wheelChairEngine.getFirstPassenger();
      float diffY = 0.0F;
      if (passenger0 == null) {
         $this$wheelChairEngine.setLeftInputDown(false);
         $this$wheelChairEngine.setRightInputDown(false);
         $this$wheelChairEngine.setForwardInputDown(false);
         $this$wheelChairEngine.setBackInputDown(false);
         $this$wheelChairEngine.setPower(0.0F);
      } else {
         diffY = org.joml.Math.clamp(-90.0F, 90.0F, Mth.wrapDegrees(passenger0.getYHeadRot() - $this$wheelChairEngine.getYRot()));
         $this$wheelChairEngine.setYRot($this$wheelChairEngine.getYRot() + Mth.clamp(0.4F * diffY, -5.0F * steeringSpeed, 5.0F * steeringSpeed));
      }

      if ($this$wheelChairEngine.forwardInputDown()) {
         if (!$this$wheelChairEngine.hasOperationalPower(energyCost) && passenger0 instanceof Player) {
            INSTANCE.moveWithOutPower($this$wheelChairEngine, (Player)passenger0, true);
         } else {
            $this$wheelChairEngine.setPower(
               org.joml.Math.min(
                  $this$wheelChairEngine.getPower()
                     + ($this$wheelChairEngine.getPower() < 0.0F ? powerAdd * 2.0F : powerAdd) * (1 - $this$wheelChairEngine.getPower() / 1.02F),
                  $this$wheelChairEngine.sprintInputDown() ? 2.0F : 1.0F
               )
            );
         }
      }

      if ($this$wheelChairEngine.backInputDown()) {
         if (!$this$wheelChairEngine.hasOperationalPower(energyCost) && passenger0 instanceof Player) {
            INSTANCE.moveWithOutPower($this$wheelChairEngine, (Player)passenger0, false);
         } else {
            $this$wheelChairEngine.setPower(
               org.joml.Math.max(
                  $this$wheelChairEngine.getPower()
                     - ($this$wheelChairEngine.getPower() > 0.0F ? powerReduce * 2.0F : powerReduce) * (1 - $this$wheelChairEngine.getPower() / 1.02F),
                  -1.0F
               )
            );
         }
      }

      $this$wheelChairEngine.setTargetSpeed(
         $this$wheelChairEngine.getPower() > 0.0F
            ? maxForwardSpeedRate * (1 + $this$wheelChairEngine.getXRot() / 60)
            : maxBackwardSpeedRate * (1 - $this$wheelChairEngine.getXRot() / 60)
      );
      $this$wheelChairEngine.setPower(
         $this$wheelChairEngine.getPower()
            * ($this$wheelChairEngine.getPower() > 0.0F ? 1 + $this$wheelChairEngine.getXRot() / 514 : 1 - $this$wheelChairEngine.getXRot() / 514)
      );
      if (!$this$wheelChairEngine.forwardInputDown() && !$this$wheelChairEngine.backInputDown()) {
         $this$wheelChairEngine.setPower($this$wheelChairEngine.getPower() * 0.96F);
      }

      if ($this$wheelChairEngine.upInputDown()
         && $this$wheelChairEngine.onGround()
         && $this$wheelChairEngine.hasOperationalPower(jumpEnergyCost)
         && $this$wheelChairEngine.getJumpCoolDown() == 0
         && engineInfo.getCanJump()) {
         if (passenger0 instanceof ServerPlayer) {
            ((ServerPlayer)passenger0)
               .level()
               .playSound(null, ((ServerPlayer)passenger0).getOnPos(), (SoundEvent)ModSounds.WHEEL_CHAIR_JUMP.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
         }

         $this$wheelChairEngine.consumeOperationalPower(jumpEnergyCost);
         $this$wheelChairEngine.setDeltaMovement(
            $this$wheelChairEngine.getDeltaMovement().add($this$wheelChairEngine.getUpVec(1.0F).scale(engineInfo.getJumpForce()))
         );
         $this$wheelChairEngine.setJumpCoolDown(engineInfo.getJumpCoolDown());
      }

      if ($this$wheelChairEngine.level() instanceof ServerLevel) {
         $this$wheelChairEngine.consumeOperationalPower(energyCost);
      }

      double s0 = $this$wheelChairEngine.getDeltaMovement().dot($this$wheelChairEngine.getViewVector(1.0F));
      $this$wheelChairEngine.setLeftWheelRot(
         (float)($this$wheelChairEngine.getLeftWheelRot() - 1.25 * wheelRotSpeed * s0) - 0.015F * wheelDifferential * Mth.clamp(0.4F * diffY, -5.0F, 5.0F)
      );
      $this$wheelChairEngine.setRightWheelRot(
         (float)($this$wheelChairEngine.getRightWheelRot() - 1.25 * wheelRotSpeed * s0) + 0.015F * wheelDifferential * Mth.clamp(0.4F * diffY, -5.0F, 5.0F)
      );
      if ($this$wheelChairEngine.isInFluidType() || $this$wheelChairEngine.onGround()) {
         double water = !$this$wheelChairEngine.isInFluidType() && !$this$wheelChairEngine.onGround()
            ? 0.05F
            : ($this$wheelChairEngine.isInFluidType() && !$this$wheelChairEngine.onGround() ? 0.3F : 1.0F);
         $this$wheelChairEngine.setDeltaMovement(
            $this$wheelChairEngine.getDeltaMovement()
               .add(
                  $this$wheelChairEngine.getViewVector(1.0F).scale(0.15 * water * $this$wheelChairEngine.getTargetSpeed() * $this$wheelChairEngine.getPower())
               )
         );
      }
   }

   public final void moveWithOutPower(@NotNull VehicleEntity $this$moveWithOutPower, @NotNull Player player, boolean forward) {
      Intrinsics.checkNotNullParameter($this$moveWithOutPower, "<this>");
      Intrinsics.checkNotNullParameter(player, "player");
      $this$moveWithOutPower.setDeltaMovement(
         $this$moveWithOutPower.getDeltaMovement().add($this$moveWithOutPower.getViewVector(1.0F).scale(forward ? 0.1F : -0.1F))
      );
      if (player instanceof ServerPlayer) {
         player.level().playSound(null, ((ServerPlayer)player).getOnPos(), SoundEvents.BOAT_PADDLE_LAND, SoundSource.PLAYERS, 1.0F, 1.0F);
      }

      player.causeFoodExhaustion(0.03F);
      $this$moveWithOutPower.setForwardInputDown(false);
      $this$moveWithOutPower.setBackInputDown(false);
   }

   @JvmStatic
   public static final float lerpAngle(float current, float target, float factor) {
      float diff = target - current;

      while (diff < -180.0F) {
         diff += 360.0F;
      }

      while (diff > 180.0F) {
         diff -= 360.0F;
      }

      return current + diff * factor;
   }
}
