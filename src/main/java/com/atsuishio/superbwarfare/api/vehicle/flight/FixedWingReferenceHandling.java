package com.atsuishio.superbwarfare.api.vehicle.flight;

import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public final class FixedWingReferenceHandling {
   @NotNull
   public static final FixedWingReferenceHandling INSTANCE = new FixedWingReferenceHandling();

   private FixedWingReferenceHandling() {
   }

   @JvmStatic
   @NotNull
   public static final FixedWingHandlingProfile scale(@NotNull FixedWingHandlingProfile reference, double lengthScale) {
      Intrinsics.checkNotNullParameter(reference, "reference");
      if (Double.isInfinite(lengthScale) || Double.isNaN(lengthScale) || !(lengthScale > 0.0)) {
         String var4 = "Failed requirement.";
         throw new IllegalArgumentException(var4.toString());
      } else {
         double var5 = reference.getSimulationLengthScale() * lengthScale;
         double var7 = reference.getGravityMps2() * lengthScale;
         double var9 = reference.getLiftReferenceSpeedMps() * lengthScale;
         double var11 = reference.getTrimSpeedMps() * lengthScale;
         double var13 = reference.getMinimumControlSpeedMps() * lengthScale;
         double var15 = reference.getMaximumSpeedMps() * lengthScale;
         double var17 = reference.getMaximumIndicatedSpeedMps() * lengthScale;
         double var19 = reference.getRecoverySpeedMps() * lengthScale;
         double var21 = reference.getDryAccelerationMps2() * lengthScale;
         double var23 = reference.getParasiteDragPerMetre() / lengthScale;
         double var25 = reference.getInducedDragMps2() * lengthScale;
         double var27 = reference.getStallDragPerMetre() / lengthScale;
         double var29 = reference.getAirbrakeDragPerMetre() / lengthScale;
         double var31 = reference.getRollingResistanceMps2() * lengthScale;
         double var33 = reference.getGroundBrakingMps2() * lengthScale;
         double var35 = reference.getOverspeedDragPerMetre() / lengthScale;
         double var37 = reference.getSideDragPerMetre() / lengthScale;
         double var39 = reference.getTaxiFullSteeringSpeedMps() * lengthScale;
         double var41 = reference.getMinimumStallStateSpeedMps() * lengthScale;
         double var43 = reference.getPropellerPowerReferenceSpeedMps() * lengthScale;
         double var45 = reference.getWaveDragPerMetre() / lengthScale;
         FixedWingTakeoffHandling var10000 = reference.getTakeoffHandling();
         if (var10000 != null) {
            FixedWingTakeoffHandling it = var10000;
            int $i$a$_let_FixedWingReferenceHandling$scale$1 = 0;
            var10000 = FixedWingTakeoffHandling.copy$default(it, it.getReferenceSpeedMps() * lengthScale, 0.0, 2, null);
         } else {
            var10000 = null;
         }

         FixedWingTakeoffHandling var47 = var10000;
         return reference.copy(var7, var9, var11, var13, var15, reference.getStallAngleDegrees(), reference.getRecoveryAngleDegrees(), var19, reference.getRecoveryTicks(), var21, reference.getAfterburnerMultiplier(), reference.getSpoolUpPerSecond(), reference.getSpoolDownPerSecond(), var23, var25, var29, var31, var33, reference.getGroundLateralResponsePerSecond(), reference.getPitchRateDegreesPerSecond(), reference.getRollRateDegreesPerSecond(), reference.getRudderRateDegreesPerSecond(), reference.getAngularResponsePerSecond(), reference.getPitchStabilityPerSecond(), reference.getHeadingStabilityPerSecond(), reference.getWingDropDegreesPerSecond(), reference.getOverspeedResponsePerSecond(), reference.getStickSensitivity(), reference.getStickDeadzone(), reference.getStickResponsePerSecond(), reference.getRecenterResponsePerSecond(), reference.getOperationalEnergyPerTick(), reference.getAfterburnerEnergyMultiplier(), reference.getAutomaticReturnPerSecond(), var35, var37, reference.getMaximumLoadFactor(), reference.getPitchResponseLinearFraction(), reference.getPitchProtectionAngleDegrees(), reference.getPitchAoAResponsePerSecond(), var5, var17, reference.getMaximumNegativeLoadFactor(), reference.getNormalizedLiftSlopePerDegree(), var27, var39, var41, var43, reference.getJetThrustDensityExponent(), reference.getJetThrustDensityKneeRatio(), reference.getJetDryMachFactor(), reference.getJetAfterburnerMachFactor(), reference.getWaveDragOnsetMach(), reference.getWaveDragWidthMach(), var45, var47, reference.getFirstSoftSpeedLimitMps(), reference.getLowSpeedSurplusBoost(), reference.getGroundBrakeGain(), reference.getThrustVectoring(), reference.getSpeedTuning(), reference.getHighAlphaAuthority(), reference.getWingSweep());
      }
   }

   @JvmStatic
   @NotNull
   public static final FixedWingHandlingProfile fromReference(
      @NotNull FixedWingFlightProfile reference, @NotNull FixedWingHandlingProfile controls, double lengthScale
   ) {
      Intrinsics.checkNotNullParameter(reference, "reference");
      Intrinsics.checkNotNullParameter(controls, "controls");
      double g = 9.80665;
      double forcePerSpeedSquared = 0.6125 * reference.getReferenceWingAreaM2() / reference.getMassKg();
      double liftReference = Math.sqrt(g / (forcePerSpeedSquared * reference.getMaxLiftCoefficient()));
      if (!(controls.getTrimSpeedMps() > liftReference)) {
         String var37 = "Failed requirement.";
         throw new IllegalArgumentException(var37.toString());
      } else {
         double var11 = reference.getMaxEngineSpeedMps();
         double var13 = reference.getMaxStructuralSpeedMps();
         double var15 = reference.getStallAoADegrees();
         double var17 = reference.getStallRecoveryAoADegrees();
         int var19 = reference.getStallRecoveryTicks();
         double var20 = reference.getStallRecoverySpeedMps();
         double var22 = reference.getLiftSlopePerRadian() * Math.PI / 180.0 / reference.getMaxLiftCoefficient();
         double var24 = reference.getDryThrustNewtons() / reference.getMassKg();
         double var26 = reference.getAfterburnerEnabled() ? reference.getAfterburnerMultiplier() : 1.0;
         double var28 = forcePerSpeedSquared * reference.getZeroLiftDragCoefficient();
         double var30 = g * reference.getInducedDragFactor() * reference.getMaxLiftCoefficient();
         double var32 = forcePerSpeedSquared * reference.getStallDragCoefficient();
         double var34 = reference.getMassKg() <= 40000.0 ? 4.0 : 2.5;
         FixedWingSweepProfile var36 = controls.getWingSweep();
         FixedWingHandlingProfile fullScale = controls.copy(g, liftReference, controls.getTrimSpeedMps(), controls.getMinimumControlSpeedMps(), var11, var15, var17, var20, var19, var24, var26, controls.getSpoolUpPerSecond(), controls.getSpoolDownPerSecond(), var28, var30, controls.getAirbrakeDragPerMetre(), controls.getRollingResistanceMps2(), controls.getGroundBrakingMps2(), controls.getGroundLateralResponsePerSecond(), controls.getPitchRateDegreesPerSecond(), controls.getRollRateDegreesPerSecond(), controls.getRudderRateDegreesPerSecond(), controls.getAngularResponsePerSecond(), controls.getPitchStabilityPerSecond(), controls.getHeadingStabilityPerSecond(), controls.getWingDropDegreesPerSecond(), controls.getOverspeedResponsePerSecond(), controls.getStickSensitivity(), controls.getStickDeadzone(), controls.getStickResponsePerSecond(), controls.getRecenterResponsePerSecond(), controls.getOperationalEnergyPerTick(), controls.getAfterburnerEnergyMultiplier(), controls.getAutomaticReturnPerSecond(), controls.getOverspeedDragPerMetre(), controls.getSideDragPerMetre(), controls.getMaximumLoadFactor(), controls.getPitchResponseLinearFraction(), controls.getPitchProtectionAngleDegrees(), controls.getPitchAoAResponsePerSecond(), 1.0, var13, controls.getMaximumNegativeLoadFactor(), var22, var32, controls.getTaxiFullSteeringSpeedMps(), controls.getMinimumStallStateSpeedMps(), controls.getPropellerPowerReferenceSpeedMps(), controls.getJetThrustDensityExponent(), controls.getJetThrustDensityKneeRatio(), controls.getJetDryMachFactor(), controls.getJetAfterburnerMachFactor(), controls.getWaveDragOnsetMach(), controls.getWaveDragWidthMach(), controls.getWaveDragPerMetre(), controls.getTakeoffHandling(), controls.getFirstSoftSpeedLimitMps(), controls.getLowSpeedSurplusBoost(), var34, controls.getThrustVectoring(), controls.getSpeedTuning(), controls.getHighAlphaAuthority(), var36);
         return scale(fullScale, lengthScale);
      }
   }
}
