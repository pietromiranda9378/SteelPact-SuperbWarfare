package com.atsuishio.superbwarfare.api.vehicle.flight

import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt

class FixedWingMouseAimController(private val handling: FixedWingHandlingProfile) : FixedWingSurfaceInput {
    override var elevatorCommand: Double = 0.0
        private set
    override var aileronCommand: Double = 0.0
        private set
    override var rudderCommand: Double = 0.0
        private set

    private val ground = FixedWingGroundControlGate(handling)
    override val groundRollAuthority: Double
        get() = ground.rollAuthority
    override val groundYaw: Boolean
        get() = ground.groundYaw

    var angularErrorDegrees: Double = 0.0
        private set
    var pitchErrorDegrees: Double = 0.0
        private set
    var yawErrorDegrees: Double = 0.0
        private set

    private var positiveTurnPlane = true
    private var positiveLiftCapture = false
    private var manoeuvreRollAuthority = 0.0
    private var rollout = false
    private var rolloutAnchor: FixedWingPilotIntent? = null
    private var previousRateIntent: FixedWingPilotIntent? = null
    private var targetHeadingRate = 0.0
    private var targetElevationRate = 0.0
    private var targetHeldTicks = 0
    private var previousInversionRequested = false
    private var previousTaxiError = 0.0
    private var captured = false
    private var captureWeight = 0.0
    private var ordinaryCapture = false
    private var ordinaryCaptureWeight = 0.0
    private var screenGuidanceSeen = false
    private var previousIntent: FixedWingPilotIntent? = null
    private var captureUpX = 0.0
    private var captureUpY = 1.0
    private var captureUpZ = 0.0
    private var pitchWasManual = false
    private var rollWasManual = false
    private var pitchHandover = 0
    private var rollHandover = 0

    fun reset() {
        resetGuidance()
        ground.reset()
    }

    fun resetGuidance() {
        elevatorCommand = 0.0
        aileronCommand = 0.0
        rudderCommand = 0.0
        angularErrorDegrees = 0.0
        pitchErrorDegrees = 0.0
        yawErrorDegrees = 0.0
        positiveTurnPlane = true
        positiveLiftCapture = false
        manoeuvreRollAuthority = 0.0
        rollout = false
        rolloutAnchor = null
        previousRateIntent = null
        targetHeadingRate = 0.0
        targetElevationRate = 0.0
        targetHeldTicks = 0
        previousInversionRequested = false
        previousTaxiError = 0.0
        captured = false
        captureWeight = 0.0
        ordinaryCapture = false
        ordinaryCaptureWeight = 0.0
        screenGuidanceSeen = false
        previousIntent = null
        captureUpX = 0.0
        captureUpY = 1.0
        captureUpZ = 0.0
        pitchWasManual = false
        rollWasManual = false
        pitchHandover = 0
        rollHandover = 0
    }

    fun update(
        model: FixedWingFlightModel,
        intent: FixedWingPilotIntent?,
        controlsEnabled: Boolean,
        grounded: Boolean,
        velocityX: Double,
        velocityY: Double,
        velocityZ: Double,
        densityRatio: Double
    ): Boolean {
        val qx = model.quaternionX
        val qy = model.quaternionY
        val qz = model.quaternionZ
        val qw = model.quaternionW
        if (!qx.isFinite() || !qy.isFinite() || !qz.isFinite() || !qw.isFinite() ||
            !velocityX.isFinite() || !velocityY.isFinite() || !velocityZ.isFinite() ||
            !densityRatio.isFinite() || densityRatio !in 0.02..1.5
        ) {
            reset()
            return false
        }

        val speedSquared = velocityX * velocityX + velocityY * velocityY + velocityZ * velocityZ
        val limit = max(handling.maximumSpeedMps, handling.hardSpeedLimitMps) * 8.0
        if (!speedSquared.isFinite() || speedSquared > limit * limit) {
            reset()
            return false
        }

        val rx = 1.0 - 2.0 * (qy * qy + qz * qz)
        val ry = 2.0 * (qx * qy + qz * qw)
        val rz = 2.0 * (qx * qz - qy * qw)
        val ux = 2.0 * (qx * qy - qz * qw)
        val uy = 1.0 - 2.0 * (qx * qx + qz * qz)
        val uz = 2.0 * (qy * qz + qx * qw)
        val fx = 2.0 * (qx * qz + qy * qw)
        val fy = 2.0 * (qy * qz - qx * qw)
        val fz = 1.0 - 2.0 * (qx * qx + qy * qy)

        val forwardSpeed = velocityX * fx + velocityY * fy + velocityZ * fz
        val upSpeed = velocityX * ux + velocityY * uy + velocityZ * uz
        val lateralSpeed = velocityX * rx + velocityY * ry + velocityZ * rz

        ground.update(grounded, forwardSpeed, densityRatio)

        if (updateTargetRates(intent, controlsEnabled && !groundYaw, model.effectiveRollRateDegreesPerSecond, model.effectivePitchRateDegreesPerSecond) ||
            groundYaw ||
            intent == null ||
            intent.manualMask != 0
        ) {
            rollout = false
        }

        if (!controlsEnabled || intent == null) {
            elevatorCommand = 0.0
            aileronCommand = 0.0
            rudderCommand = 0.0
            pitchWasManual = false
            rollWasManual = false
            pitchHandover = 0
            rollHandover = 0
            angularErrorDegrees = 0.0
            pitchErrorDegrees = 0.0
            yawErrorDegrees = 0.0
            return true
        }

        val previousAim = previousIntent
        val newAim = previousAim == null ||
            previousAim.directionX * intent.directionX + previousAim.directionY * intent.directionY + previousAim.directionZ * intent.directionZ < 0.9986295347545738
        if (newAim) {
            if (!rollout) captured = false
            previousIntent = intent
        }

        val screenRoll = intent.screenRollInput
        val rolloutTarget = rolloutAnchor
        val renewedLowerAim = rollout &&
            rolloutTarget != null &&
            rolloutTarget.directionX * intent.directionX + rolloutTarget.directionY * intent.directionY + rolloutTarget.directionZ * intent.directionZ < 0.9999939076577904
        val inversionEdge = intent.inversionRequested && !previousInversionRequested
        previousInversionRequested = intent.inversionRequested
        if (screenRoll != null) {
            screenGuidanceSeen = true
        }

        val x = intent.directionX * rx + intent.directionY * ry + intent.directionZ * rz
        val y = intent.directionX * ux + intent.directionY * uy + intent.directionZ * uz
        val z = (intent.directionX * fx + intent.directionY * fy + intent.directionZ * fz).coerceIn(-1.0, 1.0)
        val radial = sqrt(max(0.0, x * x + y * y))
        angularErrorDegrees = atan2(radial, z) * DEGREES
        if (radial > 1.0E-6) {
            pitchErrorDegrees = angularErrorDegrees * y / radial
            yawErrorDegrees = angularErrorDegrees * x / radial
        } else {
            pitchErrorDegrees = if (z < 0.0) (if (positiveTurnPlane) 180.0 else -180.0) else 0.0
            yawErrorDegrees = 0.0
        }

        val spatialLowerTurn = angularErrorDegrees > 25.0 &&
            (if (radial > 1.0E-6) (intent.directionY - z * fy) / radial else 0.0) < -0.15 &&
            (z < -0.1 || abs(atan2(ry, uy) * DEGREES) > 60.0 || (abs(fy) > 0.5 && intent.inversionRequested))
        val continuingLowerTurn = positiveLiftCapture &&
            !newAim &&
            angularErrorDegrees > 3.0 &&
            intent.directionY < -sin(0.03490658503988659)

        if (!groundYaw && (intent.inversionRequested || spatialLowerTurn || continuingLowerTurn)) {
            if ((newAim || inversionEdge || renewedLowerAim || (!positiveLiftCapture && spatialLowerTurn)) &&
                screenRoll != null &&
                angularErrorDegrees > 2.0 &&
                (spatialLowerTurn || ((y < -sin(0.03490658503988659) || renewedLowerAim) && (abs(screenRoll) > 0.65 || pitchErrorDegrees < -20.0)))
            ) {
                positiveLiftCapture = true
                manoeuvreRollAuthority = smoothUnit((angularErrorDegrees - 5.0) / 20.0)
                rollout = false
                rolloutAnchor = null
                captured = false
                captureWeight = 0.0
                ordinaryCapture = false
                ordinaryCaptureWeight = 0.0
            }
        } else {
            if (positiveLiftCapture && !groundYaw) {
                rollout = true
                rolloutAnchor = intent
                captured = true
                val horizontalTarget = 1.0 - intent.directionY * intent.directionY > 0.01
                captureUpX = if (horizontalTarget) 0.0 else ux
                captureUpY = if (horizontalTarget) 1.0 else uy
                captureUpZ = if (horizontalTarget) 0.0 else uz
            }
            positiveLiftCapture = false
        }

        var rollError = 0.0
        if (!groundYaw && angularErrorDegrees > 2.0 && radial > 1.0E-6) {
            val positivePlaneRoll = atan2(x, y) * DEGREES
            val negativePlaneRoll = wrap(positivePlaneRoll + 180.0)
            val positiveCost = abs(positivePlaneRoll)
            val negativeCost = abs(negativePlaneRoll) + 4.0
            if (positiveLiftCapture || handling.maximumNegativeLoadFactor < 1.0) {
                positiveTurnPlane = true
            } else if (positiveTurnPlane && negativeCost + 8.0 < positiveCost) {
                positiveTurnPlane = false
            } else if (!positiveTurnPlane && positiveCost + 8.0 < negativeCost) {
                positiveTurnPlane = true
            }
            rollError = if (positiveTurnPlane) positivePlaneRoll else negativePlaneRoll
        }

        val lowerTargetMoving = intent.inversionRequested && (abs(targetHeadingRate) > 0.5 || abs(targetElevationRate) > 0.5)
        val heldTarget = targetHeldTicks >= 5 && abs(targetHeadingRate) < 0.5 && abs(targetElevationRate) < 0.5
        if (!heldTarget && !rollout) {
            captured = false
        }
        if (!captured && heldTarget && angularErrorDegrees <= (if (positiveLiftCapture) 2.0 else 1.0) && (!positiveLiftCapture || !lowerTargetMoving)) {
            captured = true
            if (positiveLiftCapture) {
                positiveLiftCapture = false
                rollout = true
                rolloutAnchor = intent
            }
            val horizontalTarget = 1.0 - intent.directionY * intent.directionY > 0.01
            captureUpX = if (horizontalTarget) 0.0 else ux
            captureUpY = if (horizontalTarget) 1.0 else uy
            captureUpZ = if (horizontalTarget) 0.0 else uz
        } else if (angularErrorDegrees >= 3.0 && !rollout) {
            captured = false
        }

        captureWeight += ((if (captured && !groundYaw) 1.0 else 0.0) - captureWeight).coerceIn(-0.2, 0.2)
        if (captureWeight > 0.0) {
            val dot = captureUpX * intent.directionX + captureUpY * intent.directionY + captureUpZ * intent.directionZ
            val px = captureUpX - dot * intent.directionX
            val py = captureUpY - dot * intent.directionY
            val pz = captureUpZ - dot * intent.directionZ
            val norm = sqrt(px * px + py * py + pz * pz)
            if (norm > 1.0E-8) {
                captureUpX = px / norm
                captureUpY = py / norm
                captureUpZ = pz / norm
                val captureRoll = atan2(
                    captureUpX * rx + captureUpY * ry + captureUpZ * rz,
                    captureUpX * ux + captureUpY * uy + captureUpZ * uz
                ) * DEGREES
                rollError = blendAngle(rollError, captureRoll, captureWeight)
            }
        }

        val horizontalNose = max(0.0, 1.0 - fy * fy)
        val horizontalAim = max(0.0, 1.0 - intent.directionY * intent.directionY)
        val outerTravel = if (groundYaw) 1.0 else 1.0 + (if (intent.firstPerson) 1.2 else 0.6) * smoothUnit((angularErrorDegrees - 2.0) / 6.0)
        val baseGain = min(1.25, handling.angularResponsePerSecond * 0.25)
        val maxGain = min(4.0, handling.angularResponsePerSecond * 0.25)
        val responseGain = baseGain + (maxGain - baseGain) * (if (screenRoll != null) smoothUnit((abs(screenRoll.toDouble()) - 0.65) / 0.35) else 0.0)

        if (rollout && abs(atan2(-ry, uy) * DEGREES) < 2.0 && abs(model.rollRateDegreesPerSecond) < 2.0) {
            rollout = false
        }

        val horizontalTargetNorm = sqrt(horizontalAim)
        val targetRateX = if (horizontalTargetNorm > 0.24) {
            (targetHeadingRate * intent.directionZ - targetElevationRate * intent.directionY * intent.directionX / horizontalTargetNorm) / DEGREES
        } else {
            0.0
        }
        val targetRateY = targetElevationRate * horizontalTargetNorm / DEGREES
        val targetRateZ = if (horizontalTargetNorm > 0.24) {
            (-targetHeadingRate * intent.directionX - targetElevationRate * intent.directionY * intent.directionZ / horizontalTargetNorm) / DEGREES
        } else {
            0.0
        }
        val localTargetRateY = targetRateX * ux + targetRateY * uy + targetRateZ * uz
        val localTargetRateZ = targetRateX * fx + targetRateY * fy + targetRateZ * fz
        val targetPitchRate = ((z * localTargetRateY - y * localTargetRateZ) * DEGREES / max(1.0E-4, y * y + z * z))
            .coerceIn(-model.effectivePitchRateDegreesPerSecond, model.effectivePitchRateDegreesPerSecond)

        var ordinaryPitchRate = 0.0
        var ordinaryYawRate = 0.0
        if (!ordinaryCapture && !positiveLiftCapture && !groundYaw && (rollout || (uy > 0.0 && abs(x) > 1.0E-4)) && horizontalNose > 0.5 && horizontalAim > 0.5 && z > -0.8) {
            ordinaryCapture = true
        }
        if (positiveLiftCapture || groundYaw || horizontalNose < 0.06 || horizontalAim < 0.06 || z < -0.95) {
            ordinaryCapture = false
        }
        val targetOrdinaryWeight = if (ordinaryCapture) {
            smoothUnit((horizontalNose - 0.06) / 0.44) * smoothUnit((horizontalAim - 0.06) / 0.44) * smoothUnit((z + 0.95) / 0.15)
        } else {
            0.0
        }
        ordinaryCaptureWeight += (targetOrdinaryWeight - ordinaryCaptureWeight).coerceIn(-0.2, 0.2)

        if (ordinaryCaptureWeight > 0.0 && horizontalNose > 1.0E-8 && horizontalAim > 1.0E-8) {
            val horizLen = sqrt(horizontalNose)
            val hrx = fz / horizLen
            val hrz = -fx / horizLen
            val headingError = atan2(intent.directionX * hrx + intent.directionZ * hrz, (intent.directionX * fx + intent.directionZ * fz) / horizLen) * DEGREES
            val wingSpeedSquared = forwardSpeed * forwardSpeed + upSpeed * upSpeed
            val normalizedLiftCap = if (forwardSpeed > 0.0) {
                (model.effectiveNormalizedLiftSlopePerDegree * min(handling.stallAngleDegrees * 0.95, handling.pitchProtectionAngleDegrees)).coerceIn(0.0, 1.0) *
                    (1.0 - 0.8 * model.stallSeverity)
            } else {
                0.0
            }
            val liftRef = model.effectiveLiftReferenceSpeedMps
            val loadFactor = handling.gameTurnLoadFactor(min(model.effectiveMaximumLoadFactor, densityRatio * wingSpeedSquared / (liftRef * liftRef) * normalizedLiftCap))
            val maxBank = min(
                max(0.0, 80.0 - abs(model.rollRateDegreesPerSecond) / handling.angularResponsePerSecond),
                min(85.0, acos(1.0 / max(1.0, loadFactor)) * DEGREES)
            )
            val turnSpeed = max(handling.minimumControlSpeedMps, sqrt(wingSpeedSquared))
            val bankAngle = atan2(-ry, uy).coerceIn(-1.4835298641951802, 1.4835298641951802)
            val bankLead = if (rollout) {
                0.0
            } else {
                sign(bankAngle) *
                    handling.gravityMps2 /
                    turnSpeed /
                    (max(1.0, model.effectiveRollRateDegreesPerSecond * model.controlEffectiveness) / DEGREES) *
                    -ln(max(0.08, cos(bankAngle))) *
                    DEGREES
            }
            val desiredTurnBank = atan(((responseGain * (headingError - bankLead) + targetHeadingRate) / DEGREES * sqrt(wingSpeedSquared)) / handling.gravityMps2)
                .coerceIn(-maxBank / DEGREES, maxBank / DEGREES)

            val hux = -fy * fx / horizLen
            val huz = -fy * fz / horizLen
            val desUpX = hux * cos(desiredTurnBank) + hrx * sin(desiredTurnBank)
            val desUpY = horizLen * cos(desiredTurnBank)
            val desUpZ = huz * cos(desiredTurnBank) + hrz * sin(desiredTurnBank)
            val desiredBankError = atan2(desUpX * rx + desUpY * ry + desUpZ * rz, desUpX * ux + desUpY * uy + desUpZ * uz) * DEGREES
            rollError = blendAngle(rollError, desiredBankError, ordinaryCaptureWeight)

            val headingRate = if (forwardSpeed > handling.minimumControlSpeedMps) {
                targetHeadingRate + responseGain * headingError -
                    0.25 * ((model.pitchRateDegreesPerSecond * (hrx * ux + hrz * uz) + model.yawRateDegreesPerSecond * (hrx * rx + hrz * rz)) / horizLen - targetHeadingRate)
            } else {
                0.0
            }
            val pitchAngleError = (asin(intent.directionY.coerceIn(-1.0, 1.0)) - asin(fy.coerceIn(-1.0, 1.0))) * DEGREES
            val elevationRate = targetElevationRate + responseGain * pitchAngleError -
                0.25 * ((model.pitchRateDegreesPerSecond * uy + model.yawRateDegreesPerSecond * ry) / horizLen - targetElevationRate)
            val horizontalRightDotBodyRight = hrx * rx + hrz * rz
            val horizontalRightDotBodyUp = hrx * ux + hrz * uz
            ordinaryPitchRate = -headingRate * ry + elevationRate * horizontalRightDotBodyRight
            ordinaryYawRate = headingRate * uy - elevationRate * horizontalRightDotBodyUp
        }

        val wingSpeedSquared = forwardSpeed * forwardSpeed + upSpeed * upSpeed
        val pressure = ((densityRatio * wingSpeedSquared - handling.minimumControlSpeedMps * handling.minimumControlSpeedMps) /
            (handling.trimSpeedMps * handling.trimSpeedMps - handling.minimumControlSpeedMps * handling.minimumControlSpeedMps)).coerceIn(0.0, 1.0)
        val effective = pressure * pressure * (3.0 - 2.0 * pressure) * (if (grounded) 1.0 else 1.0 - 0.65 * model.stallSeverity)
        val pitchAirflow = handling.pitchAirflowAuthority(wingSpeedSquared, densityRatio)
        val rudderAuthority = handling.rudderRateDegreesPerSecond * 1.12 * effective
        val totalPressure = ((densityRatio * speedSquared - handling.minimumControlSpeedMps * handling.minimumControlSpeedMps) /
            (handling.trimSpeedMps * handling.trimSpeedMps - handling.minimumControlSpeedMps * handling.minimumControlSpeedMps)).coerceIn(0.0, 1.0)
        val passiveYawRate = (atan2(lateralSpeed, sqrt(wingSpeedSquared)) * DEGREES * handling.headingStabilityPerSecond)
            .coerceIn(-handling.rudderRateDegreesPerSecond, handling.rudderRateDegreesPerSecond) * totalPressure * totalPressure * (3.0 - 2.0 * totalPressure)

        if (ordinaryCaptureWeight > 0.0) {
            ordinaryPitchRate *= outerTravel
            ordinaryYawRate *= outerTravel
            var scale = if (abs(ordinaryPitchRate) > 1.0E-6) {
                min(1.0, model.effectivePitchRateDegreesPerSecond * pitchAirflow / abs(ordinaryPitchRate))
            } else {
                1.0
            }
            if (abs(ordinaryYawRate) > 1.0E-6) {
                val lo = (passiveYawRate - rudderAuthority) / ordinaryYawRate
                val hi = (passiveYawRate + rudderAuthority) / ordinaryYawRate
                val minScale = max(0.0, min(lo, hi))
                val maxScale = min(scale, max(lo, hi)).coerceAtLeast(0.0)
                if (maxScale >= minScale && max(lo, hi) >= 0.0) {
                    scale = maxScale
                }
            }
            ordinaryPitchRate *= scale
            ordinaryYawRate *= scale
        }

        val baselinePitchRate = targetPitchRate + responseGain * pitchErrorDegrees - 0.25 * (model.pitchRateDegreesPerSecond - targetPitchRate)
        val baselinePitchFraction = normalizedRate(
            baselinePitchRate + (ordinaryPitchRate - baselinePitchRate) * ordinaryCaptureWeight,
            model.effectivePitchRateDegreesPerSecond * pitchAirflow
        )
        val boostedPitchFraction = (baselinePitchFraction *
            if (baselinePitchFraction * pitchErrorDegrees > 0.0) 1.0 + (outerTravel - 1.0) * (1.0 - ordinaryCaptureWeight) else 1.0)
            .coerceIn(-1.0, 1.0)

        val predictionSeconds = (1.0 / handling.angularResponsePerSecond + 0.5 / handling.elevatorTravelPerSecond).coerceIn(0.1, 0.5)
        val predictedY = y + localTargetRateY * predictionSeconds + (model.rollRateDegreesPerSecond * x - model.pitchRateDegreesPerSecond * z) * predictionSeconds / DEGREES
        val predictedZ = z + localTargetRateZ * predictionSeconds + (model.pitchRateDegreesPerSecond * y + model.yawRateDegreesPerSecond * x) * predictionSeconds / DEGREES
        val predictivePitchFraction = if (pitchAirflow > 1.0E-6) {
            (targetPitchRate / (model.effectivePitchRateDegreesPerSecond * pitchAirflow) + atan2(predictedY, predictedZ) * DEGREES / 22.0).coerceIn(-1.0, 1.0)
        } else {
            0.0
        }
        val alignedPitchWeight = if (groundYaw) {
            0.0
        } else {
            val elevDelta = abs((asin(intent.directionY.coerceIn(-1.0, 1.0)) - asin(fy.coerceIn(-1.0, 1.0))) * DEGREES)
            val rudderLimitedRecovery = smoothUnit((elevDelta - 2.0) / 6.0) *
                smoothUnit((abs(passiveYawRate - ordinaryYawRate) / max(1.0E-6, rudderAuthority) - 0.85) / 0.15)
            smoothUnit((angularErrorDegrees - 2.0) / 3.0) *
                max(rudderLimitedRecovery, 1.0 - ordinaryCaptureWeight * smoothUnit(abs(yawErrorDegrees) / 2.0))
        }
        val autoPitch = inversePitchCurve(boostedPitchFraction + (predictivePitchFraction - boostedPitchFraction) * alignedPitchWeight)

        val autoRoll = if (!groundYaw && (!screenGuidanceSeen || screenRoll != null)) {
            normalizedRate(
                responseGain * (rollError - model.rollRateDegreesPerSecond * (1.0 / handling.angularResponsePerSecond + 0.5 * abs(model.aileron) / handling.aileronTravelPerSecond)),
                model.effectiveRollRateDegreesPerSecond * effective
            )
        } else {
            0.0
        }
        val rollBoost = (1.0 + 0.25 * (outerTravel - 1.0)) *
            (if (screenRoll != null) 1.0 + smoothUnit(abs(screenRoll.toDouble()) / 0.65) else 1.0)

        rudderCommand = if (groundYaw) {
            if (intent.directionX * intent.directionX + intent.directionZ * intent.directionZ > 1.0E-8 && fx * fx + fz * fz > 1.0E-8) {
                previousTaxiError = atan2(fz * intent.directionX - fx * intent.directionZ, fx * intent.directionX + fz * intent.directionZ) * DEGREES
            }
            normalizedRate(responseGain * previousTaxiError - 0.25 * model.yawRateDegreesPerSecond, handling.taxiTurnRateDegreesPerSecond(forwardSpeed))
        } else {
            val yawRate = (0.4 * responseGain * yawErrorDegrees - 0.25 * model.yawRateDegreesPerSecond).coerceIn(-0.4 * rudderAuthority, 0.4 * rudderAuthority)
            normalizedRate(yawRate + (ordinaryYawRate - yawRate) * ordinaryCaptureWeight - passiveYawRate, rudderAuthority)
        }

        val mask = intent.manualMask
        val manualPitch = (mask and 3) != 0
        val manualRoll = (mask and 12) != 0
        if (manualPitch) {
            elevatorCommand = bit(mask, 2) - bit(mask, 1)
            pitchHandover = 0
        } else {
            if (pitchWasManual) pitchHandover = 3
            elevatorCommand = handover(elevatorCommand, autoPitch, pitchHandover)
            if (pitchHandover > 0) pitchHandover--
        }

        if (manualRoll) {
            aileronCommand = bit(mask, 4) - bit(mask, 8)
            rollHandover = 0
        } else if (manualPitch) {
            aileronCommand = 0.0
            rollHandover = 0
        } else {
            if (rollWasManual || pitchWasManual) rollHandover = 3
            val screenTravel = if (screenRoll != null) 0.08 + 0.92 * smoothUnit(abs(screenRoll.toDouble()) / 0.65) else 1.0
            val levelError = atan2(ry, uy) * DEGREES
            val travelLimit = max(
                max(screenTravel, if (positiveLiftCapture) manoeuvreRollAuthority else 0.0),
                max(
                    if (autoRoll * levelError > 0.0) smoothUnit((abs(levelError) - 15.0) / 45.0) else 0.0,
                    smoothUnit((abs(levelError) - 30.0) / 45.0) * smoothUnit((abs(yawErrorDegrees) - 3.0) / 12.0)
                )
            )
            val rollDamp = if (intent.inversionRequested) {
                1.0
            } else {
                0.85 * (1.0 - 0.75 * (smoothUnit(-pitchErrorDegrees / 25.0) * abs(pitchErrorDegrees) / max(1.0E-6, abs(pitchErrorDegrees) + abs(yawErrorDegrees))))
            }
            aileronCommand = handover(aileronCommand, mouseRollResponse((autoRoll * rollBoost * rollDamp).coerceIn(-travelLimit, travelLimit)), rollHandover)
            if (rollHandover > 0) rollHandover--
        }

        pitchWasManual = manualPitch
        rollWasManual = manualRoll
        return true
    }

    private fun updateTargetRates(intent: FixedWingPilotIntent?, enabled: Boolean, maxRollRate: Double, maxPitchRate: Double): Boolean {
        val previous = previousRateIntent
        previousRateIntent = if (enabled && intent != null && intent.manualMask == 0) intent else null
        if (!enabled || intent == null || intent.manualMask != 0 || previous == null) {
            targetHeldTicks = 0
            targetHeadingRate = 0.0
            targetElevationRate = 0.0
            return false
        }

        val dot = previous.directionX * intent.directionX + previous.directionY * intent.directionY + previous.directionZ * intent.directionZ
        targetHeldTicks = if (dot >= 0.9999999657305403) (targetHeldTicks + 1).coerceAtMost(20) else 0
        val jumped = dot < 0.9986295347545738
        if (jumped || (1.0 - previous.directionY * previous.directionY < 0.06) || (1.0 - intent.directionY * intent.directionY < 0.06)) {
            targetHeadingRate = 0.0
            targetElevationRate = 0.0
            return jumped
        }

        val heading = (atan2(
            previous.directionZ * intent.directionX - previous.directionX * intent.directionZ,
            previous.directionX * intent.directionX + previous.directionZ * intent.directionZ
        ) * DEGREES / 0.05).coerceIn(-maxRollRate, maxRollRate)
        val elevation = ((asin(intent.directionY.coerceIn(-1.0, 1.0)) - asin(previous.directionY.coerceIn(-1.0, 1.0))) * DEGREES / 0.05)
            .coerceIn(-maxPitchRate, maxPitchRate)
        val blend = 1.0 - exp(-handling.angularResponsePerSecond * 0.05)
        targetHeadingRate += (heading - targetHeadingRate) * blend
        targetElevationRate += (elevation - targetElevationRate) * blend
        return false
    }

    private fun inversePitchCurve(fraction: Double): Double {
        if (fraction == 0.0) return 0.0
        val linear = handling.pitchResponseLinearFraction
        val amount = abs(fraction)
        return sign(fraction) * 2.0 * amount / (linear + sqrt(linear * linear + 4.0 * (1.0 - linear) * amount))
    }

    private fun normalizedRate(rate: Double, available: Double): Double {
        return if (available <= 1.0E-6) 0.0 else (rate / available).coerceIn(-1.0, 1.0)
    }

    private fun smoothUnit(value: Double): Double {
        val t = value.coerceIn(0.0, 1.0)
        return t * t * (3.0 - 2.0 * t)
    }

    private fun bit(mask: Int, bit: Int): Double = if ((mask and bit) != 0) 1.0 else 0.0

    private fun handover(previous: Double, next: Double, remaining: Int): Double {
        return if (remaining <= 0) next else previous + (next - previous) / remaining
    }

    private fun blendAngle(from: Double, to: Double, weight: Double): Double = wrap(from + wrap(to - from) * weight)

    private fun wrap(angle: Double): Double = ((angle + 180.0) % 360.0 + 360.0) % 360.0 - 180.0

    companion object {
        private const val DEGREES = 180.0 / Math.PI

        internal fun mouseRollResponse(command: Double): Double = command * (0.5 + 0.5 * command * command)
    }
}
