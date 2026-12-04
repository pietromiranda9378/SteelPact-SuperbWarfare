package com.atsuishio.superbwarfare.api.vehicle.flight;

import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FixedWingMouseAimController implements FixedWingSurfaceInput {
   @NotNull
   public static final FixedWingMouseAimController.Companion Companion = new FixedWingMouseAimController.Companion(null);
   @NotNull
   private final FixedWingHandlingProfile handling;
   private double elevatorCommand;
   private double aileronCommand;
   private double rudderCommand;
   @NotNull
   private final FixedWingGroundControlGate ground;
   private double angularErrorDegrees;
   private double pitchErrorDegrees;
   private double yawErrorDegrees;
   private boolean positiveTurnPlane;
   private boolean positiveLiftCapture;
   private double manoeuvreRollAuthority;
   private boolean rollout;
   @Nullable
   private FixedWingPilotIntent rolloutAnchor;
   @Nullable
   private FixedWingPilotIntent previousRateIntent;
   private double targetHeadingRate;
   private double targetElevationRate;
   private int targetHeldTicks;
   private boolean previousInversionRequested;
   private double previousTaxiError;
   private boolean captured;
   private double captureWeight;
   private boolean ordinaryCapture;
   private double ordinaryCaptureWeight;
   private boolean screenGuidanceSeen;
   @Nullable
   private FixedWingPilotIntent previousIntent;
   private double captureUpX;
   private double captureUpY;
   private double captureUpZ;
   private boolean pitchWasManual;
   private boolean rollWasManual;
   private int pitchHandover;
   private int rollHandover;
   private static final double DEGREES = 180.0 / Math.PI;

   public FixedWingMouseAimController(@NotNull FixedWingHandlingProfile handling) {
      Intrinsics.checkNotNullParameter(handling, "handling");
      super();
      this.handling = handling;
      this.ground = new FixedWingGroundControlGate(this.handling);
      this.positiveTurnPlane = true;
      this.captureUpY = 1.0;
   }

   @Override
   public double getElevatorCommand() {
      return this.elevatorCommand;
   }

   @Override
   public double getAileronCommand() {
      return this.aileronCommand;
   }

   @Override
   public double getRudderCommand() {
      return this.rudderCommand;
   }

   @Override
   public double getGroundRollAuthority() {
      return this.ground.getRollAuthority();
   }

   @Override
   public boolean getGroundYaw() {
      return this.ground.getGroundYaw();
   }

   public final double getAngularErrorDegrees() {
      return this.angularErrorDegrees;
   }

   public final double getPitchErrorDegrees() {
      return this.pitchErrorDegrees;
   }

   public final double getYawErrorDegrees() {
      return this.yawErrorDegrees;
   }

   public final void reset() {
      this.resetGuidance();
      this.ground.reset();
   }

   public final void resetGuidance() {
      this.elevatorCommand = 0.0;
      this.aileronCommand = 0.0;
      this.rudderCommand = 0.0;
      this.angularErrorDegrees = 0.0;
      this.pitchErrorDegrees = 0.0;
      this.yawErrorDegrees = 0.0;
      this.positiveTurnPlane = true;
      this.positiveLiftCapture = false;
      this.manoeuvreRollAuthority = 0.0;
      this.rollout = false;
      this.rolloutAnchor = null;
      this.previousRateIntent = null;
      this.targetHeadingRate = 0.0;
      this.targetElevationRate = 0.0;
      this.targetHeldTicks = 0;
      this.previousInversionRequested = false;
      this.previousTaxiError = 0.0;
      this.captured = false;
      this.captureWeight = 0.0;
      this.ordinaryCapture = false;
      this.ordinaryCaptureWeight = 0.0;
      this.screenGuidanceSeen = false;
      this.previousIntent = null;
      this.captureUpX = 0.0;
      this.captureUpY = 1.0;
      this.captureUpZ = 0.0;
      this.pitchWasManual = false;
      this.rollWasManual = false;
      this.pitchHandover = 0;
      this.rollHandover = 0;
   }

   public final boolean update(
      @NotNull FixedWingFlightModel model,
      @Nullable FixedWingPilotIntent intent,
      boolean controlsEnabled,
      boolean grounded,
      double velocityX,
      double velocityY,
      double velocityZ,
      double densityRatio
   ) {
      Intrinsics.checkNotNullParameter(model, "model");
      double qx = model.getQuaternionX();
      double qy = model.getQuaternionY();
      double qz = model.getQuaternionZ();
      double qw = model.getQuaternionW();
      if (!Double.isInfinite(qx)
         && !Double.isNaN(qx)
         && !Double.isInfinite(qy)
         && !Double.isNaN(qy)
         && !Double.isInfinite(qz)
         && !Double.isNaN(qz)
         && !Double.isInfinite(qw)
         && !Double.isNaN(qw)
         && !Double.isInfinite(velocityX)
         && !Double.isNaN(velocityX)
         && !Double.isInfinite(velocityY)
         && !Double.isNaN(velocityY)
         && !Double.isInfinite(velocityZ)
         && !Double.isNaN(velocityZ)
         && !Double.isInfinite(densityRatio)
         && !Double.isNaN(densityRatio)
         && (0.02 <= densityRatio ? densityRatio <= 1.5 : false)) {
         double speedSquared = velocityX * velocityX + velocityY * velocityY + velocityZ * velocityZ;
         double limit = Math.max(this.handling.getMaximumSpeedMps(), this.handling.getHardSpeedLimitMps()) * 8.0;
         if (!Double.isInfinite(speedSquared) && !Double.isNaN(speedSquared) && !(speedSquared > limit * limit)) {
            double rx = 1.0 - 2.0 * (qy * qy + qz * qz);
            double ry = 2.0 * (qx * qy + qz * qw);
            double rz = 2.0 * (qx * qz - qy * qw);
            double ux = 2.0 * (qx * qy - qz * qw);
            double uy = 1.0 - 2.0 * (qx * qx + qz * qz);
            double uz = 2.0 * (qy * qz + qx * qw);
            double fx = 2.0 * (qx * qz + qy * qw);
            double fy = 2.0 * (qy * qz - qx * qw);
            double fz = 1.0 - 2.0 * (qx * qx + qy * qy);
            double forwardSpeed = velocityX * fx + velocityY * fy + velocityZ * fz;
            double upSpeed = velocityX * ux + velocityY * uy + velocityZ * uz;
            double lateralSpeed = velocityX * rx + velocityY * ry + velocityZ * rz;
            this.ground.update(grounded, forwardSpeed, densityRatio);
            boolean targetDiscontinuity = this.updateTargetRates(
               intent, controlsEnabled && !this.getGroundYaw(), model.getEffectiveRollRateDegreesPerSecond(), model.getEffectivePitchRateDegreesPerSecond()
            );
            if (targetDiscontinuity || this.getGroundYaw() || (intent != null ? intent.getManualMask() != 0 : true)) {
               this.rollout = false;
            }

            if (controlsEnabled && intent != null) {
               FixedWingPilotIntent previousAim = this.previousIntent;
               boolean newAim = previousAim == null
                  || previousAim.getDirectionX() * intent.getDirectionX()
                        + previousAim.getDirectionY() * intent.getDirectionY()
                        + previousAim.getDirectionZ() * intent.getDirectionZ()
                     < 0.9986295347545738;
               if (newAim) {
                  if (!this.rollout) {
                     this.captured = false;
                  }

                  this.previousIntent = intent;
               }

               Float screenRoll = intent.getScreenRollInput();
               FixedWingPilotIntent rolloutTarget = this.rolloutAnchor;
               boolean renewedLowerAim = this.rollout
                  && rolloutTarget != null
                  && rolloutTarget.getDirectionX() * intent.getDirectionX()
                        + rolloutTarget.getDirectionY() * intent.getDirectionY()
                        + rolloutTarget.getDirectionZ() * intent.getDirectionZ()
                     < 0.9999939076577904;
               boolean inversionEdge = intent.getInversionRequested() && !this.previousInversionRequested;
               this.previousInversionRequested = intent.getInversionRequested();
               if (screenRoll != null) {
                  this.screenGuidanceSeen = true;
               }

               double x = intent.getDirectionX() * rx + intent.getDirectionY() * ry + intent.getDirectionZ() * rz;
               double y = intent.getDirectionX() * ux + intent.getDirectionY() * uy + intent.getDirectionZ() * uz;
               double z = RangesKt.coerceIn(intent.getDirectionX() * fx + intent.getDirectionY() * fy + intent.getDirectionZ() * fz, -1.0, 1.0);
               double radial = Math.sqrt(Math.max(0.0, x * x + y * y));
               this.angularErrorDegrees = Math.atan2(radial, z) * (180.0 / Math.PI);
               if (radial > 1.0E-6) {
                  this.pitchErrorDegrees = this.angularErrorDegrees * y / radial;
                  this.yawErrorDegrees = this.angularErrorDegrees * x / radial;
               } else {
                  this.pitchErrorDegrees = z < 0.0 ? (this.positiveTurnPlane ? 180.0 : -180.0) : 0.0;
                  this.yawErrorDegrees = 0.0;
               }

               double desiredLiftUp = radial > 1.0E-6 ? (intent.getDirectionY() - z * fy) / radial : 0.0;
               double bank = Math.abs(Math.atan2(ry, uy) * (180.0 / Math.PI));
               boolean spatialLowerTurn = this.angularErrorDegrees > 25.0
                  && desiredLiftUp < -0.15
                  && (z < -0.1 || bank > 60.0 || Math.abs(fy) > 0.5 && intent.getInversionRequested());
               boolean continuingLowerTurn = this.positiveLiftCapture
                  && !newAim
                  && this.angularErrorDegrees > 3.0
                  && intent.getDirectionY() < -Math.sin(0.03490658503988659);
               boolean lowerManoeuvre = intent.getInversionRequested() || spatialLowerTurn || continuingLowerTurn;
               if (!this.getGroundYaw() && lowerManoeuvre) {
                  if ((newAim || inversionEdge || renewedLowerAim || !this.positiveLiftCapture && spatialLowerTurn)
                     && screenRoll != null
                     && this.angularErrorDegrees > 2.0
                     && (
                        spatialLowerTurn
                           || (y < -Math.sin(0.03490658503988659) || renewedLowerAim) && (Math.abs(screenRoll) > 0.65 || this.pitchErrorDegrees < -20.0)
                     )) {
                     this.positiveLiftCapture = true;
                     this.manoeuvreRollAuthority = this.smoothUnit((this.angularErrorDegrees - 5.0) / 20.0);
                     this.rollout = false;
                     this.rolloutAnchor = null;
                     this.captured = false;
                     this.captureWeight = 0.0;
                     this.ordinaryCapture = false;
                     this.ordinaryCaptureWeight = 0.0;
                  }
               } else {
                  if (this.positiveLiftCapture && !this.getGroundYaw()) {
                     this.rollout = true;
                     this.rolloutAnchor = intent;
                     this.captured = true;
                     boolean useGravity = 1.0 - intent.getDirectionY() * intent.getDirectionY() > 0.01;
                     this.captureUpX = useGravity ? 0.0 : ux;
                     this.captureUpY = useGravity ? 1.0 : uy;
                     this.captureUpZ = useGravity ? 0.0 : uz;
                  }

                  this.positiveLiftCapture = false;
               }

               double rollError = 0.0;
               if (!this.getGroundYaw() && this.angularErrorDegrees > 2.0 && radial > 1.0E-6) {
                  double positive = Math.atan2(x, y) * (180.0 / Math.PI);
                  double negative = this.wrap(positive + 180.0);
                  double positiveCost = Math.abs(positive);
                  double negativeCost = Math.abs(negative) + 4.0;
                  if (this.positiveLiftCapture || this.handling.getMaximumNegativeLoadFactor() < 1.0) {
                     this.positiveTurnPlane = true;
                  } else if (this.positiveTurnPlane && negativeCost + 8.0 < positiveCost) {
                     this.positiveTurnPlane = false;
                  } else if (!this.positiveTurnPlane && positiveCost + 8.0 < negativeCost) {
                     this.positiveTurnPlane = true;
                  }

                  rollError = this.positiveTurnPlane ? positive : negative;
               }

               boolean lowerTargetMoving = intent.getInversionRequested()
                  && (Math.abs(this.targetHeadingRate) > 0.5 || Math.abs(this.targetElevationRate) > 0.5);
               boolean heldTarget = this.targetHeldTicks >= 5 && Math.abs(this.targetHeadingRate) < 0.5 && Math.abs(this.targetElevationRate) < 0.5;
               if (!heldTarget && !this.rollout) {
                  this.captured = false;
               }

               double captureCone = this.positiveLiftCapture ? 2.0 : 1.0;
               if (!this.captured && heldTarget && this.angularErrorDegrees <= captureCone && (!this.positiveLiftCapture || !lowerTargetMoving)) {
                  this.captured = true;
                  if (this.positiveLiftCapture) {
                     this.positiveLiftCapture = false;
                     this.rollout = true;
                     this.rolloutAnchor = intent;
                  }

                  boolean useGravity = 1.0 - intent.getDirectionY() * intent.getDirectionY() > 0.01;
                  this.captureUpX = useGravity ? 0.0 : ux;
                  this.captureUpY = useGravity ? 1.0 : uy;
                  this.captureUpZ = useGravity ? 0.0 : uz;
               } else if (this.angularErrorDegrees >= 3.0 && !this.rollout) {
                  this.captured = false;
               }

               double captureTarget = this.captured && !this.getGroundYaw() ? 1.0 : 0.0;
               this.captureWeight = this.captureWeight + RangesKt.coerceIn(captureTarget - this.captureWeight, -0.2, 0.2);
               if (this.captureWeight > 0.0) {
                  double along = this.captureUpX * intent.getDirectionX() + this.captureUpY * intent.getDirectionY() + this.captureUpZ * intent.getDirectionZ();
                  double tx = this.captureUpX - along * intent.getDirectionX();
                  double ty = this.captureUpY - along * intent.getDirectionY();
                  double tz = this.captureUpZ - along * intent.getDirectionZ();
                  double length = Math.sqrt(tx * tx + ty * ty + tz * tz);
                  if (length > 1.0E-8) {
                     this.captureUpX = tx / length;
                     this.captureUpY = ty / length;
                     this.captureUpZ = tz / length;
                     double localRight = this.captureUpX * rx + this.captureUpY * ry + this.captureUpZ * rz;
                     double localUp = this.captureUpX * ux + this.captureUpY * uy + this.captureUpZ * uz;
                     double levelError = Math.atan2(localRight, localUp) * (180.0 / Math.PI);
                     rollError = this.blendAngle(rollError, levelError, this.captureWeight);
                  }
               }

               double horizontalNose = Math.max(0.0, 1.0 - fy * fy);
               double horizontalTarget = Math.max(0.0, 1.0 - intent.getDirectionY() * intent.getDirectionY());
               double responseGain = this.getGroundYaw()
                  ? 1.0
                  : 1.0 + (intent.getFirstPerson() ? 1.2 : 0.6) * this.smoothUnit((this.angularErrorDegrees - 2.0) / 6.0);
               double var10000;
               if (screenRoll != null) {
                  float it = screenRoll.floatValue();
                  int $i$a$-let-FixedWingMouseAimController$update$outerTravel$1 = 0;
                  var10000 = this.smoothUnit((Math.abs((double)it) - 0.65) / 0.35);
               } else {
                  var10000 = 0.0;
               }

               double outerTravel = var10000;
               double gain = Math.min(1.25, this.handling.getAngularResponsePerSecond() * 0.25)
                  + (Math.min(4.0, this.handling.getAngularResponsePerSecond() * 0.25) - Math.min(1.25, this.handling.getAngularResponsePerSecond() * 0.25))
                     * outerTravel;
               if (this.rollout && Math.abs(Math.atan2(-ry, uy) * (180.0 / Math.PI)) < 2.0 && Math.abs(model.getRollRateDegreesPerSecond()) < 2.0) {
                  this.rollout = false;
               }

               double targetHorizontalLength = Math.sqrt(horizontalTarget);
               double targetRateX = targetHorizontalLength > 0.24
                  ? (
                        this.targetHeadingRate * intent.getDirectionZ()
                           - this.targetElevationRate * intent.getDirectionY() * intent.getDirectionX() / targetHorizontalLength
                     )
                     / (180.0 / Math.PI)
                  : 0.0;
               double targetRateY = this.targetElevationRate * targetHorizontalLength / (180.0 / Math.PI);
               double targetRateZ = targetHorizontalLength > 0.24
                  ? (
                        -this.targetHeadingRate * intent.getDirectionX()
                           - this.targetElevationRate * intent.getDirectionY() * intent.getDirectionZ() / targetHorizontalLength
                     )
                     / (180.0 / Math.PI)
                  : 0.0;
               double localTargetRateY = targetRateX * ux + targetRateY * uy + targetRateZ * uz;
               double localTargetRateZ = targetRateX * fx + targetRateY * fy + targetRateZ * fz;
               double targetPitchRate = RangesKt.coerceIn(
                  (z * localTargetRateY - y * localTargetRateZ) * (180.0 / Math.PI) / Math.max(1.0E-4, y * y + z * z),
                  -model.getEffectivePitchRateDegreesPerSecond(),
                  model.getEffectivePitchRateDegreesPerSecond()
               );
               double ordinaryPitchRate = 0.0;
               double ordinaryYawRate = 0.0;
               if (!this.ordinaryCapture
                  && !this.positiveLiftCapture
                  && !this.getGroundYaw()
                  && (this.rollout || uy > 0.0 && Math.abs(x) > 1.0E-4)
                  && horizontalNose > 0.5
                  && horizontalTarget > 0.5
                  && z > -0.8) {
                  this.ordinaryCapture = true;
               }

               if (this.positiveLiftCapture || this.getGroundYaw() || horizontalNose < 0.06 || horizontalTarget < 0.06 || z < -0.95) {
                  this.ordinaryCapture = false;
               }

               double ordinaryTarget = this.ordinaryCapture
                  ? this.smoothUnit((horizontalNose - 0.06) / 0.44) * this.smoothUnit((horizontalTarget - 0.06) / 0.44) * this.smoothUnit((z + 0.95) / 0.15)
                  : 0.0;
               this.ordinaryCaptureWeight = this.ordinaryCaptureWeight + RangesKt.coerceIn(ordinaryTarget - this.ordinaryCaptureWeight, -0.2, 0.2);
               if (this.ordinaryCaptureWeight > 0.0 && horizontalNose > 1.0E-8 && horizontalTarget > 1.0E-8) {
                  double horizontalLength = Math.sqrt(horizontalNose);
                  double rightX = fz / horizontalLength;
                  double rightZ = -fx / horizontalLength;
                  double headingError = Math.atan2(
                        intent.getDirectionX() * rightX + intent.getDirectionZ() * rightZ,
                        (intent.getDirectionX() * fx + intent.getDirectionZ() * fz) / horizontalLength
                     )
                     * (180.0 / Math.PI);
                  double wingSpeedSquared = forwardSpeed * forwardSpeed + upSpeed * upSpeed;
                  double normalizedLift = forwardSpeed > 0.0
                     ? RangesKt.coerceIn(
                           model.getEffectiveNormalizedLiftSlopePerDegree()
                              * Math.min(this.handling.getStallAngleDegrees() * 0.95, this.handling.getPitchProtectionAngleDegrees()),
                           0.0,
                           1.0
                        )
                        * (1.0 - 0.8 * model.getStallSeverity())
                     : 0.0;
                  double liftRef = model.getEffectiveLiftReferenceSpeedMps();
                  double availableLoad = this.handling
                     .gameTurnLoadFactor(
                        Math.min(model.getEffectiveMaximumLoadFactor(), densityRatio * wingSpeedSquared / (liftRef * liftRef) * normalizedLift)
                     );
                  double brakingMargin = Math.abs(model.getRollRateDegreesPerSecond()) / this.handling.getAngularResponsePerSecond();
                  double loadBankLimit = Math.min(85.0, Math.acos(1.0 / Math.max(1.0, availableLoad)) * (180.0 / Math.PI));
                  double bankLimit = Math.min(Math.max(0.0, 80.0 - brakingMargin), loadBankLimit);
                  double wingSpeed = Math.max(this.handling.getMinimumControlSpeedMps(), Math.sqrt(wingSpeedSquared));
                  double bankx = RangesKt.coerceIn(Math.atan2(-ry, uy), -1.4835298641951802, 1.4835298641951802);
                  double rollRateAvailable = Math.max(1.0, model.getEffectiveRollRateDegreesPerSecond() * model.getControlEffectiveness()) / (180.0 / Math.PI);
                  double bankStoppingHeading = this.rollout
                     ? 0.0
                     : Math.signum(bankx)
                        * this.handling.getGravityMps2()
                        / wingSpeed
                        / rollRateAvailable
                        * -Math.log(Math.max(0.08, Math.cos(bankx)))
                        * (180.0 / Math.PI);
                  double predictedHeadingError = headingError - bankStoppingHeading;
                  double desiredBank = RangesKt.coerceIn(
                     Math.atan(
                        (gain * predictedHeadingError + this.targetHeadingRate)
                           / (180.0 / Math.PI)
                           * Math.sqrt(wingSpeedSquared)
                           / this.handling.getGravityMps2()
                     ),
                     -bankLimit / (180.0 / Math.PI),
                     bankLimit / (180.0 / Math.PI)
                  );
                  double gravityX = -fy * fx / horizontalLength;
                  double gravityZ = -fy * fz / horizontalLength;
                  double desiredX = gravityX * Math.cos(desiredBank) + rightX * Math.sin(desiredBank);
                  double desiredY = horizontalLength * Math.cos(desiredBank);
                  double desiredZ = gravityZ * Math.cos(desiredBank) + rightZ * Math.sin(desiredBank);
                  double absoluteError = Math.atan2(desiredX * rx + desiredY * ry + desiredZ * rz, desiredX * ux + desiredY * uy + desiredZ * uz)
                     * (180.0 / Math.PI);
                  rollError = this.blendAngle(rollError, absoluteError, this.ordinaryCaptureWeight);
                  double horizontalRightDotBodyRightForRate = rightX * rx + rightZ * rz;
                  double horizontalRightDotBodyUpForRate = rightX * ux + rightZ * uz;
                  double currentHeadingRate = (
                        model.getPitchRateDegreesPerSecond() * horizontalRightDotBodyUpForRate
                           + model.getYawRateDegreesPerSecond() * horizontalRightDotBodyRightForRate
                     )
                     / horizontalLength;
                  double headingRate = forwardSpeed > this.handling.getMinimumControlSpeedMps()
                     ? this.targetHeadingRate + gain * headingError - 0.25 * (currentHeadingRate - this.targetHeadingRate)
                     : 0.0;
                  double elevationError = (Math.asin(RangesKt.coerceIn(intent.getDirectionY(), -1.0, 1.0)) - Math.asin(RangesKt.coerceIn(fy, -1.0, 1.0)))
                     * (180.0 / Math.PI);
                  double elevationRate = this.targetElevationRate
                     + gain * elevationError
                     - 0.25
                        * ((model.getPitchRateDegreesPerSecond() * uy + model.getYawRateDegreesPerSecond() * ry) / horizontalLength - this.targetElevationRate);
                  double horizontalRightDotBodyRight = rightX * rx + rightZ * rz;
                  double horizontalRightDotBodyUp = rightX * ux + rightZ * uz;
                  ordinaryPitchRate = -headingRate * ry + elevationRate * horizontalRightDotBodyRight;
                  ordinaryYawRate = headingRate * uy - elevationRate * horizontalRightDotBodyUp;
               }

               double pressure = RangesKt.coerceIn(
                  (
                        densityRatio * (forwardSpeed * forwardSpeed + upSpeed * upSpeed)
                           - this.handling.getMinimumControlSpeedMps() * this.handling.getMinimumControlSpeedMps()
                     )
                     / (
                        this.handling.getTrimSpeedMps() * this.handling.getTrimSpeedMps()
                           - this.handling.getMinimumControlSpeedMps() * this.handling.getMinimumControlSpeedMps()
                     ),
                  0.0,
                  1.0
               );
               double airflow = pressure * pressure * (3.0 - 2.0 * pressure);
               double effective = airflow * (grounded ? 1.0 : 1.0 - 0.65 * model.getStallSeverity());
               double pitchAirflow = this.handling.pitchAirflowAuthority(forwardSpeed * forwardSpeed + upSpeed * upSpeed, densityRatio);
               double rudderAuthority = this.handling.getRudderRateDegreesPerSecond() * 1.12 * effective;
               double totalPressure = RangesKt.coerceIn(
                  (densityRatio * speedSquared - this.handling.getMinimumControlSpeedMps() * this.handling.getMinimumControlSpeedMps())
                     / (
                        this.handling.getTrimSpeedMps() * this.handling.getTrimSpeedMps()
                           - this.handling.getMinimumControlSpeedMps() * this.handling.getMinimumControlSpeedMps()
                     ),
                  0.0,
                  1.0
               );
               double passiveYawRate = RangesKt.coerceIn(
                     Math.atan2(lateralSpeed, Math.sqrt(forwardSpeed * forwardSpeed + upSpeed * upSpeed))
                        * (180.0 / Math.PI)
                        * this.handling.getHeadingStabilityPerSecond(),
                     -this.handling.getRudderRateDegreesPerSecond(),
                     this.handling.getRudderRateDegreesPerSecond()
                  )
                  * totalPressure
                  * totalPressure
                  * (3.0 - 2.0 * totalPressure);
               if (this.ordinaryCaptureWeight > 0.0) {
                  ordinaryPitchRate *= responseGain;
                  ordinaryYawRate *= responseGain;
                  double scale = Math.abs(ordinaryPitchRate) > 1.0E-6
                     ? Math.min(1.0, model.getEffectivePitchRateDegreesPerSecond() * pitchAirflow / Math.abs(ordinaryPitchRate))
                     : 1.0;
                  if (Math.abs(ordinaryYawRate) > 1.0E-6) {
                     double a = (passiveYawRate - rudderAuthority) / ordinaryYawRate;
                     double b = (passiveYawRate + rudderAuthority) / ordinaryYawRate;
                     double lower = Math.max(0.0, Math.min(a, b));
                     double feasible = RangesKt.coerceAtLeast(Math.min(scale, Math.max(a, b)), 0.0);
                     if (feasible >= lower && Math.max(a, b) >= 0.0) {
                        scale = feasible;
                     }
                  }

                  ordinaryPitchRate *= scale;
                  ordinaryYawRate *= scale;
               }

               double legacyPitchRate = targetPitchRate + gain * this.pitchErrorDegrees - 0.25 * (model.getPitchRateDegreesPerSecond() - targetPitchRate);
               double pitchFraction = this.normalizedRate(
                  legacyPitchRate + (ordinaryPitchRate - legacyPitchRate) * this.ordinaryCaptureWeight,
                  model.getEffectivePitchRateDegreesPerSecond() * pitchAirflow
               );
               double pitchResponseGain = pitchFraction * this.pitchErrorDegrees > 0.0 ? 1.0 + (responseGain - 1.0) * (1.0 - this.ordinaryCaptureWeight) : 1.0;
               double baselinePitchFraction = RangesKt.coerceIn(pitchFraction * pitchResponseGain, -1.0, 1.0);
               double predictionSeconds = RangesKt.coerceIn(
                  1.0 / this.handling.getAngularResponsePerSecond() + 0.5 / this.handling.getElevatorTravelPerSecond(), 0.1, 0.5
               );
               double predictedY = y
                  + localTargetRateY * predictionSeconds
                  + (model.getRollRateDegreesPerSecond() * x - model.getPitchRateDegreesPerSecond() * z) * predictionSeconds / (180.0 / Math.PI);
               double predictedZ = z
                  + localTargetRateZ * predictionSeconds
                  + (model.getPitchRateDegreesPerSecond() * y + model.getYawRateDegreesPerSecond() * x) * predictionSeconds / (180.0 / Math.PI);
               double predictedPitchError = Math.atan2(predictedY, predictedZ) * (180.0 / Math.PI);
               double fullElevatorError = 22.0;
               double predictivePitchFraction = pitchAirflow > 1.0E-6
                  ? RangesKt.coerceIn(
                     targetPitchRate / (model.getEffectivePitchRateDegreesPerSecond() * pitchAirflow) + predictedPitchError / fullElevatorError, -1.0, 1.0
                  )
                  : 0.0;
               double alignedPitchWeight = 1.0 - this.smoothUnit(Math.abs(this.yawErrorDegrees) / 2.0);
               double worldElevationError = Math.abs(
                     Math.asin(RangesKt.coerceIn(intent.getDirectionY(), -1.0, 1.0)) - Math.asin(RangesKt.coerceIn(fy, -1.0, 1.0))
                  )
                  * (180.0 / Math.PI);
               double rudderLimitedRecovery = this.smoothUnit((worldElevationError - 2.0) / 6.0)
                  * this.smoothUnit((Math.abs(passiveYawRate - ordinaryYawRate) / Math.max(1.0E-6, rudderAuthority) - 0.85) / 0.15);
               double predictiveWeight = this.getGroundYaw()
                  ? 0.0
                  : this.smoothUnit((this.angularErrorDegrees - 2.0) / 3.0)
                     * Math.max(rudderLimitedRecovery, 1.0 - this.ordinaryCaptureWeight * (1.0 - alignedPitchWeight));
               double autoPitch = this.inversePitchCurve(baselinePitchFraction + (predictivePitchFraction - baselinePitchFraction) * predictiveWeight);
               double autoRoll = !this.getGroundYaw() && (!this.screenGuidanceSeen || screenRoll != null)
                  ? this.normalizedRate(
                     gain
                        * (
                           rollError
                              - model.getRollRateDegreesPerSecond()
                                 * (
                                    1.0 / this.handling.getAngularResponsePerSecond()
                                       + 0.5 * Math.abs(model.getAileron()) / this.handling.getAileronTravelPerSecond()
                                 )
                        ),
                     model.getEffectiveRollRateDegreesPerSecond() * effective
                  )
                  : 0.0;
               if (screenRoll != null) {
                  float it = screenRoll.floatValue();
                  int $i$a$-let-FixedWingMouseAimController$update$lateralRollGain$1 = 0;
                  var10000 = 1.0 + this.smoothUnit(Math.abs((double)it) / 0.65);
               } else {
                  var10000 = 1.0;
               }

               double lateralRollGain = var10000;
               double rollResponseGain = (1.0 + 0.25 * (responseGain - 1.0)) * lateralRollGain;
               double var10001;
               if (this.getGroundYaw()) {
                  double horizontalAim = intent.getDirectionX() * intent.getDirectionX() + intent.getDirectionZ() * intent.getDirectionZ();
                  double horizontalNosex = fx * fx + fz * fz;
                  if (horizontalAim > 1.0E-8 && horizontalNosex > 1.0E-8) {
                     this.previousTaxiError = Math.atan2(
                           fz * intent.getDirectionX() - fx * intent.getDirectionZ(), fx * intent.getDirectionX() + fz * intent.getDirectionZ()
                        )
                        * (180.0 / Math.PI);
                  }

                  var10001 = this.normalizedRate(
                     gain * this.previousTaxiError - 0.25 * model.getYawRateDegreesPerSecond(), this.handling.taxiTurnRateDegreesPerSecond(forwardSpeed)
                  );
               } else {
                  double legacyYawRate = RangesKt.coerceIn(
                     0.4 * gain * this.yawErrorDegrees - 0.25 * model.getYawRateDegreesPerSecond(), -0.4 * rudderAuthority, 0.4 * rudderAuthority
                  );
                  double activeYawRate = legacyYawRate + (ordinaryYawRate - legacyYawRate) * this.ordinaryCaptureWeight;
                  var10001 = this.normalizedRate(activeYawRate - passiveYawRate, rudderAuthority);
               }

               this.rudderCommand = var10001;
               int mask = intent.getManualMask();
               boolean pitchManual = (mask & 3) != 0;
               boolean rollManual = (mask & 12) != 0;
               if (pitchManual) {
                  this.elevatorCommand = this.bit(mask, 2) - this.bit(mask, 1);
                  this.pitchHandover = 0;
               } else {
                  if (this.pitchWasManual) {
                     this.pitchHandover = 3;
                  }

                  this.elevatorCommand = this.handover(this.getElevatorCommand(), autoPitch, this.pitchHandover);
                  if (this.pitchHandover > 0) {
                     int steeringLimit = this.pitchHandover;
                     this.pitchHandover = steeringLimit + -1;
                  }
               }

               if (rollManual) {
                  this.aileronCommand = this.bit(mask, 4) - this.bit(mask, 8);
                  this.rollHandover = 0;
               } else if (pitchManual) {
                  this.aileronCommand = 0.0;
                  this.rollHandover = 0;
               } else {
                  if (this.rollWasManual || this.pitchWasManual) {
                     this.rollHandover = 3;
                  }

                  if (screenRoll != null) {
                     float it = screenRoll.floatValue();
                     int $i$a$-let-FixedWingMouseAimController$update$steeringLimit$1 = 0;
                     var10000 = 0.08 + 0.92 * this.smoothUnit(Math.abs((double)it) / 0.65);
                  } else {
                     var10000 = 1.0;
                  }

                  double steeringLimit = var10000;
                  double levelError = Math.atan2(ry, uy) * (180.0 / Math.PI);
                  double recoveryLimit = autoRoll * levelError > 0.0 ? this.smoothUnit((Math.abs(levelError) - 15.0) / 45.0) : 0.0;
                  double bankedTurnLimit = this.smoothUnit((Math.abs(levelError) - 30.0) / 45.0)
                     * this.smoothUnit((Math.abs(this.yawErrorDegrees) - 3.0) / 12.0);
                  double manoeuvreLimit = this.positiveLiftCapture ? this.manoeuvreRollAuthority : 0.0;
                  double travelLimit = Math.max(Math.max(steeringLimit, manoeuvreLimit), Math.max(recoveryLimit, bankedTurnLimit));
                  double belowNose = this.smoothUnit(-this.pitchErrorDegrees / 25.0)
                     * Math.abs(this.pitchErrorDegrees)
                     / Math.max(1.0E-6, Math.abs(this.pitchErrorDegrees) + Math.abs(this.yawErrorDegrees));
                  double aileronSensitivity = intent.getInversionRequested() ? 1.0 : 0.85 * (1.0 - 0.75 * belowNose);
                  double rollDemand = RangesKt.coerceIn(autoRoll * rollResponseGain * aileronSensitivity, -travelLimit, travelLimit);
                  this.aileronCommand = this.handover(this.getAileronCommand(), Companion.mouseRollResponse$superbwarfare(rollDemand), this.rollHandover);
                  if (this.rollHandover > 0) {
                     int var180 = this.rollHandover;
                     this.rollHandover = var180 + -1;
                  }
               }

               this.pitchWasManual = pitchManual;
               this.rollWasManual = rollManual;
               return true;
            } else {
               this.elevatorCommand = 0.0;
               this.aileronCommand = 0.0;
               this.rudderCommand = 0.0;
               this.pitchWasManual = false;
               this.rollWasManual = false;
               this.pitchHandover = 0;
               this.rollHandover = 0;
               this.angularErrorDegrees = 0.0;
               this.pitchErrorDegrees = 0.0;
               this.yawErrorDegrees = 0.0;
               return true;
            }
         } else {
            this.reset();
            return false;
         }
      } else {
         this.reset();
         return false;
      }
   }

   private final boolean updateTargetRates(FixedWingPilotIntent intent, boolean enabled, double maxRollRate, double maxPitchRate) {
      FixedWingPilotIntent previous = this.previousRateIntent;
      int $i$a$-takeIf-FixedWingMouseAimController$updateTargetRates$1 = 0;
      boolean var18 = enabled && (intent != null ? intent.getManualMask() == 0 : false);
      this.previousRateIntent = var18 ? intent : null;
      if (enabled && intent != null && intent.getManualMask() == 0 && previous != null) {
         double dot = previous.getDirectionX() * intent.getDirectionX()
            + previous.getDirectionY() * intent.getDirectionY()
            + previous.getDirectionZ() * intent.getDirectionZ();
         this.targetHeldTicks = dot >= 0.9999999657305403 ? RangesKt.coerceAtMost(this.targetHeldTicks + 1, 20) : 0;
         boolean discontinuity = dot < 0.9986295347545738;
         if (!discontinuity
            && !(1.0 - previous.getDirectionY() * previous.getDirectionY() < 0.06)
            && !(1.0 - intent.getDirectionY() * intent.getDirectionY() < 0.06)) {
            double heading = RangesKt.coerceIn(
               Math.atan2(
                     previous.getDirectionZ() * intent.getDirectionX() - previous.getDirectionX() * intent.getDirectionZ(),
                     previous.getDirectionX() * intent.getDirectionX() + previous.getDirectionZ() * intent.getDirectionZ()
                  )
                  * (180.0 / Math.PI)
                  / 0.05,
               -maxRollRate,
               maxRollRate
            );
            double elevation = RangesKt.coerceIn(
               (Math.asin(RangesKt.coerceIn(intent.getDirectionY(), -1.0, 1.0)) - Math.asin(RangesKt.coerceIn(previous.getDirectionY(), -1.0, 1.0)))
                  * (180.0 / Math.PI)
                  / 0.05,
               -maxPitchRate,
               maxPitchRate
            );
            double blend = 1.0 - Math.exp(-this.handling.getAngularResponsePerSecond() * 0.05);
            this.targetHeadingRate = this.targetHeadingRate + (heading - this.targetHeadingRate) * blend;
            this.targetElevationRate = this.targetElevationRate + (elevation - this.targetElevationRate) * blend;
            return false;
         } else {
            this.targetHeadingRate = 0.0;
            this.targetElevationRate = 0.0;
            return discontinuity;
         }
      } else {
         this.targetHeldTicks = 0;
         this.targetHeadingRate = 0.0;
         this.targetElevationRate = 0.0;
         return false;
      }
   }

   private final double inversePitchCurve(double fraction) {
      if (fraction == 0.0) {
         return 0.0;
      } else {
         double linear = this.handling.getPitchResponseLinearFraction();
         double amount = Math.abs(fraction);
         return Math.signum(fraction) * 2.0 * amount / (linear + Math.sqrt(linear * linear + 4.0 * (1.0 - linear) * amount));
      }
   }

   private final double normalizedRate(double rate, double available) {
      return available <= 1.0E-6 ? 0.0 : RangesKt.coerceIn(rate / available, -1.0, 1.0);
   }

   private final double smoothUnit(double value) {
      double t = RangesKt.coerceIn(value, 0.0, 1.0);
      return t * t * (3.0 - 2.0 * t);
   }

   private final double bit(int mask, int bit) {
      return (mask & bit) != 0 ? 1.0 : 0.0;
   }

   private final double handover(double previous, double next, int remaining) {
      return remaining <= 0 ? next : previous + (next - previous) / remaining;
   }

   private final double blendAngle(double from, double to, double weight) {
      return this.wrap(from + this.wrap(to - from) * weight);
   }

   private final double wrap(double angle) {
      return ((angle + 180.0) % 360.0 + 360.0) % 360.0 - 180.0;
   }

      public static final class Companion {
      private Companion() {
      }

      public final double mouseRollResponse$superbwarfare(double command) {
         return command * (0.5 + 0.5 * command * command);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
