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
            int $i$a$-let-FixedWingReferenceHandling$scale$1 = 0;
            var10000 = FixedWingTakeoffHandling.copy$default(it, it.getReferenceSpeedMps() * lengthScale, 0.0, 2, null);
         } else {
            var10000 = null;
         }

         FixedWingTakeoffHandling var47 = var10000;
         return FixedWingHandlingProfile.copy$default(
            reference,
            var7,
            var9,
            var11,
            var13,
            var15,
            0.0,
            0.0,
            var19,
            0,
            var21,
            0.0,
            0.0,
            0.0,
            var23,
            var25,
            var29,
            var31,
            var33,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0,
            0,
            0.0,
            var35,
            var37,
            0.0,
            0.0,
            0.0,
            0.0,
            var5,
            var17,
            0.0,
            0.0,
            var27,
            var39,
            var41,
            var43,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            var45,
            var47,
            0.0,
            0.0,
            0.0,
            null,
            null,
            0.0,
            null,
            -254624,
            2134838515,
            null
         );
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
         FixedWingHandlingProfile fullScale = FixedWingHandlingProfile.copy$default(
            controls,
            g,
            liftReference,
            0.0,
            0.0,
            var11,
            var15,
            var17,
            var20,
            var19,
            var24,
            var26,
            0.0,
            0.0,
            var28,
            var30,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0,
            0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            1.0,
            var13,
            0.0,
            var22,
            var32,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            0.0,
            null,
            0.0,
            0.0,
            var34,
            null,
            null,
            0.0,
            var36,
            -26612,
            1006626047,
            null
         );
         return scale(fullScale, lengthScale);
      }
   }
}
