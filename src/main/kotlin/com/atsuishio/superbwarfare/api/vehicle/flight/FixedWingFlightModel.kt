package com.atsuishio.superbwarfare.api.vehicle.flight

import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt

class FixedWingFlightModel(val handling: FixedWingHandlingProfile = FixedWingHandlingProfile.GAME_JET) {
    var velocityX: Double = 0.0
        private set
    var velocityY: Double = 0.0
        private set
    var velocityZ: Double = 0.0
        private set
    var yawDegrees: Double = 0.0
        private set
    var pitchDegrees: Double = 0.0
        private set
    var rollDegrees: Double = 0.0
        private set
    var throttle: Double = 0.0
        private set
    var elevator: Double = 0.0
        private set
    var aileron: Double = 0.0
        private set
    var rudder: Double = 0.0
        private set
    var airbrake: Double = 0.0
        private set
    var wingSweep: Double = 0.0
        private set
    var wheelBrakeActive: Boolean = false
        private set

    val effectiveLiftReferenceSpeedMps: Double
        get() = handling.liftReferenceSpeedMps * (handling.wingSweep?.liftRefSpeedScale(wingSweep) ?: 1.0)

    val effectiveNormalizedLiftSlopePerDegree: Double
        get() = handling.normalizedLiftSlopePerDegree * (handling.wingSweep?.liftSlopeScale(wingSweep) ?: 1.0)

    val effectiveMaximumLoadFactor: Double
        get() = handling.maximumLoadFactor * (handling.wingSweep?.maxLoadScale(wingSweep) ?: 1.0)

    val effectiveRollRateDegreesPerSecond: Double
        get() = handling.gameRollRateDegreesPerSecond * (handling.wingSweep?.rollRateScale(wingSweep) ?: 1.0)

    val effectivePitchRateDegreesPerSecond: Double
        get() = handling.gamePitchRateDegreesPerSecond * (handling.wingSweep?.pitchRateScale(wingSweep) ?: 1.0)

    val effectiveSoftSpeedLimitMps: Double
        get() = handling.effectiveSoftSpeedLimitMps * (handling.wingSweep?.softSpeedLimitScale(wingSweep) ?: 1.0)

    val effectiveParasiteDragPerMetre: Double
        get() = handling.parasiteDragPerMetre * (handling.wingSweep?.parasiteDragScale(wingSweep) ?: 1.0)

    val effectiveInducedDragMps2: Double
        get() = handling.inducedDragMps2 * (handling.wingSweep?.inducedDragScale(wingSweep) ?: 1.0)

    val effectiveWaveDragOnsetMach: Double
        get() = handling.wingSweep?.let { (handling.waveDragOnsetMach + it.waveDragOnsetShiftMach(wingSweep)).coerceAtLeast(0.05) }
            ?: handling.waveDragOnsetMach

    val effectiveWaveDragPerMetre: Double
        get() = handling.waveDragPerMetre * (handling.wingSweep?.waveDragScale(wingSweep) ?: 1.0)

    private var effectiveEnginePower: Double = 0.0
    private var gearDeployment: Double = 0.0
    private var poweredGroundTicks: Int = 0

    var afterburnerActive: Boolean = false
        private set
    var stallActive: Boolean = false
        private set
    var stallSeverity: Double = 0.0
        private set
    private var stallRecoveryTicks: Int = 0

    var speedMps: Double = 0.0
        private set
    var angleOfAttackDegrees: Double = 0.0
        private set
    var forwardVelocityMps: Double = 0.0
        private set
    var lateralVelocityMps: Double = 0.0
        private set
    var verticalVelocityMps: Double = 0.0
        private set
    var normalizedLift: Double = 0.0
        private set
    var liftAccelerationMps2: Double = 0.0
        private set
    var dragAccelerationMps2: Double = 0.0
        private set
    var maneuverDragAccelerationMps2: Double = 0.0
        private set
    private var groundedForDrag: Boolean = false

    var groundPitchLimitDegrees: Double = MAX_GROUND_PITCH_DEGREES
        internal set(value) {
            field = if (value.isFinite()) value.coerceIn(0.0, MAX_GROUND_PITCH_DEGREES) else MAX_GROUND_PITCH_DEGREES
            takeoffFlapIncidenceDegrees = takeoffFlapIncidence(field)
        }

    var takeoffFlapIncidenceDegrees: Double = 0.0
        private set
    var thrustAccelerationMps2: Double = 0.0
        private set
    var runwayLaunchMultiplier: Double = 1.0
        private set
    var runwayContactAdmitted: Boolean = false
        private set
    var runwayBaseHorizontalThrustMps2: Double = 0.0
        private set
    var controlEffectiveness: Double = 0.0
        private set
    var pitchRateDegreesPerSecond: Double = 0.0
        private set
    var rollRateDegreesPerSecond: Double = 0.0
        private set
    var yawRateDegreesPerSecond: Double = 0.0
        private set
    var thrustVectorAngleDegrees: Double = 0.0
        private set
    var thrustVectorPitchRateDegreesPerSecond: Double = 0.0
        private set

    var aoaLimiterOverride: Boolean = false
        internal set
    val aoaLimiterFitted: Boolean = FixedWingAoaLimiter.fitted(handling)
    val aoaLimiting: Boolean
        get() = aoaLimiterFitted && !aoaLimiterOverride
    private val aoaLimitOverridden: Boolean
        get() = aoaLimiterFitted && aoaLimiterOverride
    private val protectionAngleDegrees: Double
        get() = if (aoaLimitOverridden) handling.stallAngleDegrees - OVERRIDE_STALL_MARGIN_DEGREES else handling.pitchProtectionAngleDegrees

    var airflowAuthority: Double = 0.0
        private set
    var sideslipDegrees: Double = 0.0
        private set
    var sideDragAccelerationMps2: Double = 0.0
        private set
    var overspeedDragAccelerationMps2: Double = 0.0
        private set
    var waveDragAccelerationMps2: Double = 0.0
        private set
    var jetThrustEnvironmentFraction: Double = 1.0
        private set
    var preStepKineticEnergyPerKg: Double = 0.0
        private set
    var postStepKineticEnergyPerKg: Double = 0.0
        private set
    var stepThrustWorkPerKg: Double = 0.0
        private set
    var stepGravityWorkPerKg: Double = 0.0
        private set
    var stepDragWorkPerKg: Double = 0.0
        private set
    var stepSideWorkPerKg: Double = 0.0
        private set
    var stepLiftWorkPerKg: Double = 0.0
        private set
    var stepGroundResistanceWorkPerKg: Double = 0.0
        private set

    val quaternionX: Double get() = qx
    val quaternionY: Double get() = qy
    val quaternionZ: Double get() = qz
    val quaternionW: Double get() = qw
    val virtualPitchTarget: Double get() = pitchTarget
    val virtualRollTarget: Double get() = rollTarget

    private var qx: Double = 0.0
    private var qy: Double = 0.0
    private var qz: Double = 0.0
    private var qw: Double = 1.0
    private var rightX: Double = 1.0
    private var rightY: Double = 0.0
    private var rightZ: Double = 0.0
    private var upX: Double = 0.0
    private var upY: Double = 1.0
    private var upZ: Double = 0.0
    private var forwardX: Double = 0.0
    private var forwardY: Double = 0.0
    private var forwardZ: Double = 1.0
    private var pitchTarget: Double = 0.0
    private var rollTarget: Double = 0.0
    private var pitchStick: Double = 0.0
    private var rollStick: Double = 0.0
    private var recoveryTicks: Int = 0
    private var wingDropSign: Double = 1.0
    private val forces = FixedWingForceIntegrator()
    private val afterburnerBoost = FixedWingAfterburnerBoost()
    private var diveFraction: Double = 0.0
    private var densityRatio: Double = 1.0
    private var worldSoundSpeedMps: Double = 340.294 * handling.simulationLengthScale
    private var structuralTrueSpeedLimitMps: Double = handling.maximumIndicatedSpeedMps

    var storeLoad: FixedWingStoreLoad = FixedWingStoreLoad.CLEAN
        private set

    val sampledDensityRatio: Double
        get() = densityRatio

    private fun takeoffFlapIncidence(limit: Double): Double {
        return (min(handling.pitchProtectionAngleDegrees, MAX_GROUND_PITCH_DEGREES) - limit).coerceAtLeast(0.0)
    }

    internal fun takeoffFlapFraction(wingSpeedSquared: Double): Double {
        if (takeoffFlapIncidenceDegrees <= 0.0) return 0.0
        val reference = handling.takeoffHandling?.referenceSpeedMps ?: effectiveLiftReferenceSpeedMps
        if (reference <= 0.0) return 0.0
        val t = ((sqrt(wingSpeedSquared) / reference - FLAP_FULL_SPEED_RATIO) / (FLAP_RETRACTED_SPEED_RATIO - FLAP_FULL_SPEED_RATIO)).coerceIn(0.0, 1.0)
        return 1.0 - t * t * (3.0 - 2.0 * t)
    }

    fun reset(yaw: Double, pitch: Double, roll: Double) {
        qx = 0.0
        qy = 0.0
        qz = 0.0
        qw = 1.0
        rotate(0.0, -finiteAngle(yaw) * RADIANS, 0.0)
        rotate(finiteAngle(pitch) * RADIANS, 0.0, 0.0)
        rotate(0.0, 0.0, finiteAngle(roll) * RADIANS)
        updateBasis()
        resetControls()
        pitchRateDegreesPerSecond = 0.0
        rollRateDegreesPerSecond = 0.0
        yawRateDegreesPerSecond = 0.0
        stallActive = false
        stallSeverity = 0.0
        stallRecoveryTicks = 0
        recoveryTicks = 0
        velocityX = 0.0
        velocityY = 0.0
        velocityZ = 0.0
        resetTelemetry()
    }

    internal fun acceptGroundPitch(pitchDegrees: Double) {
        val yaw = yawDegrees
        val roll = rollDegrees
        qx = 0.0
        qy = 0.0
        qz = 0.0
        qw = 1.0
        rotate(0.0, -yaw * RADIANS, 0.0)
        rotate(finiteAngle(pitchDegrees) * RADIANS, 0.0, 0.0)
        rotate(0.0, 0.0, roll * RADIANS)
        updateBasis()
        pitchRateDegreesPerSecond = 0.0
    }

    @JvmOverloads
    fun resetControls(preserveThrottle: Boolean = false) {
        if (!preserveThrottle) throttle = 0.0
        pitchTarget = 0.0
        rollTarget = 0.0
        pitchStick = 0.0
        rollStick = 0.0
        elevator = 0.0
        aileron = 0.0
        rudder = 0.0
        airbrake = 0.0
        thrustVectorAngleDegrees = 0.0
        thrustVectorPitchRateDegreesPerSecond = 0.0
        wheelBrakeActive = false
        effectiveEnginePower = 0.0
        poweredGroundTicks = 0
        afterburnerActive = false
        afterburnerBoost.reset()
        diveFraction = 0.0
    }

    internal fun holdThrottle(value: Double) {
        if (value.isFinite()) {
            throttle = value.coerceIn(0.0, 1.0)
        }
    }

    @JvmOverloads
    fun step(
        serverTick: Long,
        inputVelocityX: Double,
        inputVelocityY: Double,
        inputVelocityZ: Double,
        grounded: Boolean,
        controlsEnabled: Boolean,
        throttleAxis: Double = 0.0,
        pitchDelta: Double = 0.0,
        rollDelta: Double = 0.0,
        rudderInput: Double = 0.0,
        airbrakeRequested: Boolean = false,
        afterburnerRequested: Boolean = false,
        recenterRequested: Boolean = false,
        engineAvailability: Double = 1.0,
        keyboardRollInput: Double = 0.0,
        airDensityRatio: Double = 1.0,
        airTemperatureKelvin: Double = 288.15,
        surfaces: FixedWingSurfaceInput? = null,
        gearDeployment: Double = 0.0,
        wheelsDeployed: Boolean = gearDeployment >= 0.999999999,
        surfaceDamage: FixedWingSurfaceDamage = FixedWingSurfaceDamage.INTACT,
        storeLoad: FixedWingStoreLoad = FixedWingStoreLoad.CLEAN,
        wingSweep: Double = 0.0
    ): Boolean {
        this.storeLoad = storeLoad
        if (!gearDeployment.isFinite() || gearDeployment !in 0.0..1.0 ||
            !wingSweep.isFinite() ||
            !inputVelocityX.isFinite() || !inputVelocityY.isFinite() || !inputVelocityZ.isFinite() ||
            !throttleAxis.isFinite() || !pitchDelta.isFinite() || !rollDelta.isFinite() ||
            !rudderInput.isFinite() || !engineAvailability.isFinite() ||
            !keyboardRollInput.isFinite() || keyboardRollInput !in -1.0..1.0 ||
            !airDensityRatio.isFinite() || airDensityRatio !in 0.02..1.5 ||
            !airTemperatureKelvin.isFinite() || airTemperatureKelvin !in 160.0..330.0
        ) {
            return failClosed()
        }

        if (surfaces != null) {
            if (!surfaces.elevatorCommand.isFinite() || surfaces.elevatorCommand !in -1.0..1.0 ||
                !surfaces.aileronCommand.isFinite() || surfaces.aileronCommand !in -1.0..1.0 ||
                !surfaces.rudderCommand.isFinite() || surfaces.rudderCommand !in -1.0..1.0 ||
                !surfaces.groundRollAuthority.isFinite() || surfaces.groundRollAuthority !in 0.0..1.0
            ) {
                return failClosed()
            }
        }

        this.gearDeployment = gearDeployment
        this.wingSweep = wingSweep.coerceIn(0.0, 1.0)
        this.groundedForDrag = grounded
        this.densityRatio = airDensityRatio
        this.worldSoundSpeedMps = sqrt(401.874018 * airTemperatureKelvin) * handling.simulationLengthScale * 1.3060602613200636
        if (!worldSoundSpeedMps.isFinite() || worldSoundSpeedMps <= 0.0) return failClosed()

        this.structuralTrueSpeedLimitMps = FixedWingAtmosphere.trueSpeedForIndicatedLimit(
            handling.maximumIndicatedSpeedMps / handling.simulationLengthScale,
            airDensityRatio,
            airTemperatureKelvin
        ) * handling.simulationLengthScale
        if (!structuralTrueSpeedLimitMps.isFinite()) return failClosed()

        val speedSquared = inputVelocityX * inputVelocityX + inputVelocityY * inputVelocityY + inputVelocityZ * inputVelocityZ
        val maxAllowedSpeed = max(handling.maximumSpeedMps, handling.hardSpeedLimitMps) * 8.0
        if (!speedSquared.isFinite() || speedSquared > square(maxAllowedSpeed)) return failClosed()

        val speed = sqrt(speedSquared)
        val previousForward = inputVelocityX * forwardX + inputVelocityY * forwardY + inputVelocityZ * forwardZ
        val previousLateral = inputVelocityX * rightX + inputVelocityY * rightY + inputVelocityZ * rightZ
        val previousUp = inputVelocityX * upX + inputVelocityY * upY + inputVelocityZ * upZ
        val wingSpeedSquared = square(previousForward) + square(previousUp)
        val center = recenterRequested || !controlsEnabled

        if (controlsEnabled) {
            val clampedThrottleAxis = throttleAxis.coerceIn(-1.0, 1.0)
            val spoolRate = if (clampedThrottleAxis >= 0.0) handling.spoolUpPerSecond else handling.spoolDownPerSecond
            throttle = (throttle + clampedThrottleAxis * spoolRate * FixedWingArcade.spoolMultiplier * DT).coerceIn(0.0, 1.0)
            if (surfaces == null && !center) {
                val decay = exp(-handling.automaticReturnPerSecond * DT)
                pitchTarget = (pitchTarget * decay + pitchDelta.coerceIn(-512.0, 512.0) * handling.stickSensitivity).coerceIn(-1.0, 1.0)
                rollTarget = (rollTarget * decay + rollDelta.coerceIn(-512.0, 512.0) * handling.stickSensitivity).coerceIn(-1.0, 1.0)
            }
        } else {
            throttle = max(0.0, throttle - handling.spoolDownPerSecond * DT)
        }

        if (center) {
            pitchTarget = 0.0
            rollTarget = 0.0
        }

        val stickResponse = response(if (center) handling.recenterResponsePerSecond else handling.stickResponsePerSecond)
        val oldElevator = elevator
        val oldAileron = aileron
        val oldRudder = rudder
        if (surfaces != null) {
            pitchTarget = 0.0
            rollTarget = 0.0
            pitchStick = 0.0
            rollStick = 0.0
            elevator = if (controlsEnabled) surfaces.elevatorCommand else 0.0
            aileron = if (controlsEnabled) surfaces.aileronCommand else 0.0
            rudder = if (controlsEnabled) surfaces.rudderCommand else 0.0
        } else {
            pitchStick += (pitchTarget - pitchStick) * stickResponse
            rollStick += (rollTarget - rollStick) * stickResponse
            elevator = deadzone(pitchStick)
            aileron = (deadzone(rollStick) + if (controlsEnabled) keyboardRollInput else 0.0).coerceIn(-1.0, 1.0)
            rudder = if (controlsEnabled) rudderInput.coerceIn(-1.0, 1.0) else 0.0
        }

        val travel = FixedWingArcade.controlResponseMultiplier
        elevator = FixedWingSurfaceActuator.advance(oldElevator, elevator, handling.elevatorTravelPerSecond * travel, DT)
        aileron = FixedWingSurfaceActuator.advance(oldAileron, aileron, handling.aileronTravelPerSecond * travel, DT)
        rudder = FixedWingSurfaceActuator.advance(oldRudder, rudder, handling.rudderTravelPerSecond * travel, DT)

        val engine = engineAvailability.coerceIn(0.0, 1.0)
        effectiveEnginePower = throttle * engine
        val targetAirbrake = if (controlsEnabled && airbrakeRequested && effectiveEnginePower <= EPSILON && handling.airbrakeDragPerMetre > 0.0) 1.0 else 0.0
        airbrake = FixedWingSurfaceActuator.advance(airbrake, targetAirbrake, handling.elevatorTravelPerSecond, DT)
        wheelBrakeActive = grounded && (!controlsEnabled || throttleAxis < 0.0 || airbrakeRequested)
        poweredGroundTicks = if (grounded && controlsEnabled && !wheelBrakeActive && effectiveEnginePower > EPSILON && previousForward >= abs(previousLateral) && wheelsDeployed) {
            min(2, poweredGroundTicks + 1)
        } else {
            0
        }

        afterburnerActive = controlsEnabled && afterburnerRequested && surfaceDamage.afterburnerEfficiency > 0.0 && engine > 0.0 && throttle >= 0.999999999
        val engagementBoost = afterburnerBoost.update(afterburnerActive, serverTick)
        diveFraction = if (!grounded && previousForward > handling.minimumControlSpeedMps && speed > EPSILON) {
            min((-inputVelocityY / speed).coerceIn(0.0, 1.0), (-forwardY).coerceIn(0.0, 1.0))
        } else {
            0.0
        }

        val propellerReference = handling.propellerPowerReferenceSpeedMps
        val powerFraction = if (propellerReference > 0.0) propellerReference / max(propellerReference, speed) else 1.0
        val inletMach = max(0.0, previousForward) / worldSoundSpeedMps
        val machBlend = boundedSquareBlend(inletMach)
        val highMachFactor = if (afterburnerActive) handling.jetAfterburnerMachFactor else handling.jetDryMachFactor
        val densityKnee = handling.jetThrustDensityKneeRatio
        val densityFactor = if (densityKnee > 0.0 && densityRatio < densityKnee) {
            densityKnee.pow(handling.jetThrustDensityExponent) * (densityRatio / densityKnee)
        } else {
            densityRatio.pow(handling.jetThrustDensityExponent)
        }
        jetThrustEnvironmentFraction = densityFactor * (1.0 + (highMachFactor - 1.0) * machBlend)

        thrustAccelerationMps2 = handling.gameDryAccelerationMps2 *
            throttle *
            engine *
            powerFraction *
            jetThrustEnvironmentFraction *
            handling.lowSpeedThrustMultiplier(speed) *
            (if (grounded) handling.launchThrustMultiplier(speed) else 1.0) *
            (if (grounded) 1.0 else 1.0 - 0.15 * gearDeployment) *
            surfaceDamage.thrustFraction(throttle) *
            (if (afterburnerActive) 1.0 + (handling.gameAfterburnerMultiplier * engagementBoost - 1.0) * surfaceDamage.afterburnerEfficiency else 1.0) *
            storeLoad.massScale

        handling.speedTuning?.let { thrustAccelerationMps2 *= it.thrustMultiplier(speed * 3.6) }

        if (thrustAccelerationMps2 > dragAccelerationMps2) {
            val transonicShare = if (handling.speedTuning != null) 1.0 else FixedWingHandlingProfile.transonicSurplusShare(inletMach)
            val share = transonicShare *
                handling.lowSpeedSurplusMultiplier(speed * 3.6) *
                FixedWingArcade.accelerationShare(speed, effectiveSoftSpeedLimitMps)
            if (share != 1.0) {
                thrustAccelerationMps2 = dragAccelerationMps2 + (thrustAccelerationMps2 - dragAccelerationMps2) * share
            }
        }

        airflowAuthority = pressureAuthority(wingSpeedSquared)
        controlEffectiveness = airflowAuthority * (if (grounded) 1.0 else 1.0 - 0.65 * stallSeverity)

        val previousAlpha = atan2(-previousUp, previousForward) / RADIANS
        val pitchAirflow = handling.pitchAirflowAuthority(wingSpeedSquared, densityRatio)
        val pitchAuthority = if (!grounded && elevator * previousAlpha >= 0.0) pitchAirflow * (1.0 - 0.65 * stallSeverity) else pitchAirflow
        val pitchCurve = handling.pitchResponseLinearFraction + (1.0 - handling.pitchResponseLinearFraction) * abs(elevator)
        val rotationAuthority = if (grounded) {
            FixedWingGroundAttitude.rotationAuthority(speed, handling.takeoffHandling?.referenceSpeedMps ?: effectiveLiftReferenceSpeedMps)
        } else {
            1.0
        }

        val desiredPitch = limitPitchLoading(
            elevator * pitchCurve * effectivePitchRateDegreesPerSecond * pitchAuthority,
            grounded,
            previousForward,
            previousUp,
            previousLateral,
            wingSpeedSquared,
            previousAlpha
        ) * surfaceDamage.pitchAuthority * rotationAuthority + stallNoseRate(grounded, previousForward, previousUp)

        val desiredRoll = aileron *
            effectiveRollRateDegreesPerSecond *
            storeLoad.rollScale *
            controlEffectiveness *
            (surfaces?.groundRollAuthority ?: 1.0) *
            surfaceDamage.rollAuthority *
            rotationAuthority +
            (if (grounded) 0.0 else (surfaceDamage.rollBiasDegreesPerSecond + surfaceDamage.elevatorRollCoupling * elevator) * controlEffectiveness) +
            (if (grounded) rollDegrees * 3.0 else 0.0) +
            (if (stallActive && !grounded) wingDropSign * handling.wingDropDegreesPerSecond * stallSeverity * controlEffectiveness else 0.0)

        val yawAuthority = if (grounded) square(speed / handling.trimSpeedMps).coerceIn(0.12, 1.0) else controlEffectiveness
        val yawStability = if (grounded) {
            0.0
        } else {
            (atan2(previousLateral, sqrt(wingSpeedSquared)) / RADIANS * handling.headingStabilityPerSecond)
                .coerceIn(-handling.rudderRateDegreesPerSecond, handling.rudderRateDegreesPerSecond) * pressureAuthority(speedSquared)
        }
        val coordinationLimit = handling.rudderRateDegreesPerSecond * controlEffectiveness
        val yawCoordination = if (!grounded && !stallActive && previousForward > handling.minimumControlSpeedMps && abs(atan2(-previousUp, previousForward)) < handling.stallAngleDegrees * RADIANS) {
            ((-handling.gravityMps2 * rightY - rollRateDegreesPerSecond * RADIANS * previousUp) / previousForward / RADIANS)
                .coerceIn(-coordinationLimit, coordinationLimit)
        } else {
            0.0
        }
        val automaticYawLimit = handling.rudderRateDegreesPerSecond * pressureAuthority(speedSquared)
        val desiredYaw = if (grounded) {
            rudder * handling.taxiTurnRateDegreesPerSecond(previousForward)
        } else {
            rudder * handling.rudderRateDegreesPerSecond * YAW_AUTHORITY_SCALE * yawAuthority * surfaceDamage.yawAuthority +
                (if (surfaces == null) yawStability + yawCoordination else yawStability).coerceIn(-automaticYawLimit, automaticYawLimit) +
                surfaceDamage.yawBiasDegreesPerSecond * controlEffectiveness
        }

        val angularResponse = response(handling.angularResponsePerSecond * FixedWingArcade.controlResponseMultiplier)
        val buffet = if (grounded) 0.0 else FixedWingSpeedEffects.buffetDegrees(speed, handling)
        val time = serverTick * DT

        val vectoring = handling.thrustVectoring
        val nozzleDegrees = vectoring?.nozzleAngleDegrees(elevator) ?: 0.0
        thrustVectorAngleDegrees = nozzleDegrees
        val vectoringActive = vectoring != null && !grounded
        val targetVectorRate = if (vectoring != null && !grounded) {
            vectoring.pitchAccelerationRadPerS2(thrustAccelerationMps2 / handling.simulationLengthScale, nozzleDegrees) *
                FixedWingThrustVectoring.alphaAuthority(previousAlpha, nozzleDegrees, pitchAirflow, handling.stallAngleDegrees) /
                RADIANS /
                handling.angularResponsePerSecond
        } else {
            0.0
        }
        thrustVectorPitchRateDegreesPerSecond += (targetVectorRate - thrustVectorPitchRateDegreesPerSecond) * response(handling.angularResponsePerSecond)

        pitchRateDegreesPerSecond += (desiredPitch - pitchRateDegreesPerSecond) * angularResponse
        rollRateDegreesPerSecond += (desiredRoll + buffet * sin(time * 5.3) - rollRateDegreesPerSecond) * angularResponse
        yawRateDegreesPerSecond += (desiredYaw - yawRateDegreesPerSecond) * angularResponse

        pitchRateDegreesPerSecond = limitPitchLoading(
            pitchRateDegreesPerSecond,
            grounded,
            previousForward,
            previousUp,
            previousLateral,
            wingSpeedSquared,
            previousAlpha
        )
        if (aoaLimiting && thrustVectorPitchRateDegreesPerSecond != 0.0) {
            thrustVectorPitchRateDegreesPerSecond = limitPitchLoading(
                pitchRateDegreesPerSecond + thrustVectorPitchRateDegreesPerSecond,
                grounded,
                previousForward,
                previousUp,
                previousLateral,
                wingSpeedSquared,
                previousAlpha
            ) - pitchRateDegreesPerSecond
        }

        if (grounded) {
            pitchRateDegreesPerSecond = boundedRate(-pitchDegrees, pitchRateDegreesPerSecond, 0.0, groundPitchLimitDegrees) * rotationAuthority
            rollRateDegreesPerSecond = boundedRate(-rollDegrees, rollRateDegreesPerSecond, -8.0, 8.0)
        }

        val groundYaw = surfaces != null && surfaces.groundYaw
        rotate(
            -(pitchRateDegreesPerSecond + thrustVectorPitchRateDegreesPerSecond) * RADIANS * DT,
            if (groundYaw) 0.0 else yawRateDegreesPerSecond * RADIANS * DT,
            -rollRateDegreesPerSecond * RADIANS * DT
        )
        if (groundYaw) {
            rotate(0.0, yawRateDegreesPerSecond * RADIANS * DT, 0.0, world = true)
        }

        updateBasis()
        forwardVelocityMps = inputVelocityX * forwardX + inputVelocityY * forwardY + inputVelocityZ * forwardZ
        lateralVelocityMps = inputVelocityX * rightX + inputVelocityY * rightY + inputVelocityZ * rightZ
        verticalVelocityMps = inputVelocityX * upX + inputVelocityY * upY + inputVelocityZ * upZ
        angleOfAttackDegrees = angleOfAttack(inputVelocityX, inputVelocityY, inputVelocityZ, speed)
        updateStall(grounded, speed, serverTick)
        val targetSeverity = if (stallActive) {
            (0.25 + 0.75 * (abs(angleOfAttackDegrees) - handling.recoveryAngleDegrees) / 80.0).coerceIn(0.25, 1.0)
        } else {
            0.0
        }
        stallSeverity += (targetSeverity - stallSeverity) * response(3.5)

        preStepKineticEnergyPerKg = speedSquared * 0.5
        forces.reset(inputVelocityX, inputVelocityY, inputVelocityZ)
        val substep = DT / FORCE_SUBSTEPS
        val halfStep = substep * 0.5

        val horizontalForward = sqrt(forwardX * forwardX + forwardZ * forwardZ)
        val takeoffRef = max(13.88888888888889, handling.takeoffHandling?.referenceSpeedMps ?: handling.trimSpeedMps)
        val launchFade = (speed / takeoffRef).coerceIn(0.0, 1.0)
        val assistScale = if (horizontalForward > EPSILON) {
            if (poweredGroundTicks == 2 && gearDeployment >= 0.999999999) {
                9.0 * handling.launchGroundAssistMultiplier(speed) * thrustAccelerationMps2 * (1.0 - launchFade * launchFade * (3.0 - 2.0 * launchFade)) / horizontalForward
            } else {
                0.0
            }
        } else {
            0.0
        }

        val thrustDirection = if (vectoringActive) FixedWingThrustVectoring.thrustDirection(nozzleDegrees) else null
        val thrustX = if (thrustDirection == null) forwardX * (thrustAccelerationMps2 + assistScale) else (forwardX * thrustDirection[0] + upX * thrustDirection[1]) * thrustAccelerationMps2
        val thrustY = if (thrustDirection == null) forwardY * thrustAccelerationMps2 else (forwardY * thrustDirection[0] + upY * thrustDirection[1]) * thrustAccelerationMps2
        val thrustZ = if (thrustDirection == null) forwardZ * (thrustAccelerationMps2 + assistScale) else (forwardZ * thrustDirection[0] + upZ * thrustDirection[1]) * thrustAccelerationMps2

        val runwayLaunch = poweredGroundTicks == 2 && speed < 13.88888888888889
        runwayContactAdmitted = poweredGroundTicks == 2
        runwayBaseHorizontalThrustMps2 = sqrt(thrustX * thrustX + thrustZ * thrustZ)
        runwayLaunchMultiplier = 1.0

        fun kickThrust() {
            val horizontalThrust = sqrt(thrustX * thrustX + thrustZ * thrustZ)
            val boost = if (runwayLaunch && horizontalThrust > EPSILON) {
                ((13.88888888888889 - sqrt(forces.x * forces.x + forces.z * forces.z)) / (horizontalThrust * halfStep) - 1.0).coerceIn(0.0, 1.0)
            } else {
                0.0
            }
            runwayLaunchMultiplier += boost / 10.0
            forces.kick(thrustX * (1.0 + boost), thrustY, thrustZ * (1.0 + boost), handling.gravityMps2, halfStep)
        }

        repeat(FORCE_SUBSTEPS) {
            kickThrust()
            updateAerodynamicForces(forces.x, forces.y, forces.z)
            forces.drag(dragAccelerationMps2, halfStep)
            forces.sideDragLinear(handling.sideDragPerMetre * densityRatio, rightX, rightY, rightZ, halfStep)
            updateAerodynamicForces(forces.x, forces.y, forces.z)
            forces.lift(liftAccelerationMps2, rightX, rightY, rightZ, substep)
            forces.sideDragLinear(handling.sideDragPerMetre * densityRatio, rightX, rightY, rightZ, halfStep)
            updateAerodynamicForces(forces.x, forces.y, forces.z)
            forces.drag(dragAccelerationMps2, halfStep)
            kickThrust()
        }

        forces.limitSpeed(handling.hardSpeedLimitMps)
        velocityX = forces.x
        velocityY = forces.y
        velocityZ = forces.z
        val kineticBeforeGear = forces.speedSquared() * 0.5
        if (grounded) {
            applyLandingGearResistance((velocityY - inputVelocityY) / DT)
        }
        postStepKineticEnergyPerKg = (square(velocityX) + square(velocityY) + square(velocityZ)) * 0.5
        stepGroundResistanceWorkPerKg = postStepKineticEnergyPerKg - kineticBeforeGear
        stepThrustWorkPerKg = forces.thrustWork
        stepGravityWorkPerKg = forces.gravityWork
        stepDragWorkPerKg = forces.dragWork
        stepSideWorkPerKg = forces.sideWork
        stepLiftWorkPerKg = forces.liftWork

        updateAerodynamicForces(velocityX, velocityY, velocityZ)
        speedMps = sqrt(velocityX * velocityX + velocityY * velocityY + velocityZ * velocityZ)
        if (!speedMps.isFinite() || !yawDegrees.isFinite() || !pitchDegrees.isFinite() || !rollDegrees.isFinite()) {
            return failClosed()
        }
        return true
    }

    private fun limitPitchLoading(
        rate: Double,
        grounded: Boolean,
        forward: Double,
        up: Double,
        lateral: Double,
        wingSpeedSquared: Double,
        alphaDegrees: Double
    ): Double {
        if (grounded || rate == 0.0 || rate * alphaDegrees < 0.0) return rate
        if (stallActive || abs(alphaDegrees) >= handling.stallAngleDegrees) return 0.0
        if (forward <= handling.minimumControlSpeedMps || wingSpeedSquared <= square(handling.minimumControlSpeedMps)) return rate

        val wingSpeed = sqrt(wingSpeedSquared)
        val direction = sign(rate)
        val bodyPathRate = (
            -handling.gravityMps2 * (forward * upY - up * forwardY) -
                thrustAccelerationMps2 * up +
                RADIANS * lateral * (rollRateDegreesPerSecond * forward - yawRateDegreesPerSecond * up)
            ) / wingSpeedSquared
        val pathRate = signedLiftAcceleration(alphaDegrees, forward, wingSpeedSquared) / wingSpeed + bodyPathRate
        val protection = protectionAngleDegrees
        val curvatureLimit = direction * signedLiftAcceleration(direction * protection, forward, wingSpeedSquared) / wingSpeed + direction * bodyPathRate
        val headroomLimit = direction * pathRate + handling.pitchAoAResponsePerSecond * (protection - direction * alphaDegrees) * RADIANS
        val pathLimited = min(curvatureLimit, headroomLimit)
        val allowed = max(0.0, pathLimited + (max(pathLimited, headroomLimit) - pathLimited) * highAlphaAuthority()) / RADIANS
        return direction * min(abs(rate), allowed)
    }

    private fun highAlphaAuthority(): Double = if (aoaLimitOverridden) handling.highAlphaAuthority else 0.0

    private fun highAlphaDragPerMetre(): Double {
        val authority = highAlphaAuthority()
        if (authority <= 0.0) return 0.0
        val peak = 1.0 / effectiveNormalizedLiftSlopePerDegree
        val range = protectionAngleDegrees - peak
        if (range <= 0.0) return 0.0
        val past = ((abs(angleOfAttackDegrees) - peak) / range).coerceIn(0.0, 1.0)
        return handling.stallDragPerMetre * authority * past * past
    }

    private fun requestedNormalizedLift(alpha: Double, forward: Double, wingSpeedSquared: Double): Double {
        if (forward <= 0.0) return 0.0
        val effectiveAlpha = alpha + takeoffFlapIncidenceDegrees * takeoffFlapFraction(wingSpeedSquared)
        return (effectiveAlpha * effectiveNormalizedLiftSlopePerDegree).coerceIn(-1.0, 1.0) * (1.0 - 0.8 * stallSeverity)
    }

    private fun signedLiftAcceleration(alpha: Double, forward: Double, wingSpeedSquared: Double): Double {
        val requested = handling.gravityMps2 *
            (densityRatio * wingSpeedSquared / square(effectiveLiftReferenceSpeedMps)) *
            storeLoad.massScale *
            requestedNormalizedLift(alpha, forward, wingSpeedSquared)
        val maxNeg = handling.maximumNegativeLoadFactor * (handling.wingSweep?.maxLoadScale(wingSweep) ?: 1.0)
        val limited = requested.coerceIn(-maxNeg * handling.gravityMps2, effectiveMaximumLoadFactor * handling.gravityMps2)
        return if (groundedForDrag) limited else handling.gameTurnLoadFactor(limited / handling.gravityMps2) * handling.gravityMps2
    }

    private fun updateAerodynamicForces(vx: Double, vy: Double, vz: Double) {
        val speedSquared = square(vx) + square(vy) + square(vz)
        val speed = sqrt(speedSquared)
        forwardVelocityMps = vx * forwardX + vy * forwardY + vz * forwardZ
        lateralVelocityMps = vx * rightX + vy * rightY + vz * rightZ
        verticalVelocityMps = vx * upX + vy * upY + vz * upZ
        val wingSpeedSquared = square(forwardVelocityMps) + square(verticalVelocityMps)
        angleOfAttackDegrees = angleOfAttack(vx, vy, vz, speed)
        sideslipDegrees = atan2(lateralVelocityMps, sqrt(wingSpeedSquared)) / RADIANS

        val pressure = densityRatio * wingSpeedSquared / square(effectiveLiftReferenceSpeedMps)
        val massScale = storeLoad.massScale
        val accelerationPerNormalizedCl = handling.gravityMps2 * pressure * massScale
        liftAccelerationMps2 = signedLiftAcceleration(angleOfAttackDegrees, forwardVelocityMps, wingSpeedSquared)
        normalizedLift = if (accelerationPerNormalizedCl > EPSILON) liftAccelerationMps2 / accelerationPerNormalizedCl else 0.0

        val excessSpeed = max(0.0, speed - effectiveSoftSpeedLimitMps)
        overspeedDragAccelerationMps2 = (0.22 * excessSpeed + 0.005 * square(excessSpeed)) * (1.0 - 0.95 * diveFraction)

        val waveDrag = effectiveWaveDragPerMetre
        waveDragAccelerationMps2 = if (waveDrag > 0.0) {
            densityRatio * waveDrag * speedSquared *
                boundedSquareBlend(max(0.0, speed / worldSoundSpeedMps - effectiveWaveDragOnsetMach) / handling.waveDragWidthMach)
        } else {
            0.0
        }

        val diveScale = 1.0 - 0.6 * diveFraction
        maneuverDragAccelerationMps2 = handling.maneuverDragMps2(speed, vy, rollRateDegreesPerSecond, groundedForDrag)
        dragAccelerationMps2 = densityRatio * (
            (effectiveParasiteDragPerMetre * (1.0 + handling.idleDragFactor * square(1.0 - effectiveEnginePower)) * diveScale +
                handling.stallDragPerMetre * stallSeverity +
                handling.gameAirbrakeDragPerMetre * airbrake) * massScale +
                storeLoad.extraDragPerMetre * diveScale
            ) * speedSquared +
            effectiveInducedDragMps2 * FixedWingArcade.inducedDragScale * square(normalizedLift) * pressure * massScale +
            highAlphaDragPerMetre() * densityRatio * speedSquared * massScale +
            waveDragAccelerationMps2 * massScale * diveScale +
            overspeedDragAccelerationMps2 +
            maneuverDragAccelerationMps2
        sideDragAccelerationMps2 = handling.sideDragPerMetre * densityRatio * speed * abs(lateralVelocityMps)
    }

    private fun applyLandingGearResistance(netVerticalAcceleration: Double) {
        val horizontalLength = sqrt(forwardX * forwardX + forwardZ * forwardZ)
        if (horizontalLength <= EPSILON) return

        val fx = forwardX / horizontalLength
        val fz = forwardZ / horizontalLength
        val longitudinal = velocityX * fx + velocityZ * fz
        val lateral = velocityX * fz - velocityZ * fx
        val load = (-netVerticalAcceleration / handling.gravityMps2).coerceIn(0.0, 1.0)
        val braking = if (wheelBrakeActive) handling.gameGroundBrakingMps2 * max(load, 0.5) else 0.0
        val longitudinalChange = sign(longitudinal) * min(abs(longitudinal), (handling.rollingResistanceMps2 * load + braking) * DT)
        val lateralChange = lateral * response(handling.groundLateralResponsePerSecond * load)
        velocityX -= fx * longitudinalChange + fz * lateralChange
        velocityZ -= fz * longitudinalChange - fx * lateralChange
    }

    private fun updateStall(grounded: Boolean, speed: Double, serverTick: Long) {
        if (grounded || speed < handling.minimumStallStateSpeedMps) {
            stallActive = false
            recoveryTicks = 0
            return
        }
        if (!stallActive && abs(angleOfAttackDegrees) >= handling.stallAngleDegrees) {
            stallActive = true
            recoveryTicks = 0
            wingDropSign = if (abs(rollDegrees) > 2.0) -sign(rollDegrees) else if ((serverTick and 1L) == 0L) 1.0 else -1.0
        } else if (stallActive) {
            if (abs(angleOfAttackDegrees) <= handling.recoveryAngleDegrees &&
                densityRatio * speed * speed >= square(handling.recoverySpeedMps)
            ) {
                recoveryTicks++
                if (recoveryTicks >= handling.recoveryTicks) {
                    stallActive = false
                    recoveryTicks = 0
                }
            } else {
                recoveryTicks = 0
            }
        }
    }

    private fun angleOfAttack(vx: Double, vy: Double, vz: Double, speed: Double): Double {
        if (speed <= EPSILON) return 0.0
        return atan2(-(vx * upX + vy * upY + vz * upZ), vx * forwardX + vy * forwardY + vz * forwardZ) / RADIANS
    }

    private fun stallNoseRate(grounded: Boolean, previousForward: Double, previousUp: Double): Double {
        if (grounded) {
            stallRecoveryTicks = 0
            return 0.0
        }
        val weight = ((STALL_RECOVERY_AUTHORITY - airflowAuthority) / STALL_RECOVERY_AUTHORITY).coerceIn(0.0, 1.0)
        if (weight <= 0.0) {
            stallRecoveryTicks = 0
            return 0.0
        }
        val airspeed = sqrt(previousForward * previousForward + previousUp * previousUp)
        if (airspeed < STALL_RECOVERY_STILL_MPS) {
            stallRecoveryTicks = 0
            return 0.0
        }
        val offPath = if (airspeed < STALL_RECOVERY_PARKED_MPS) {
            1.0
        } else {
            ((abs(atan2(previousUp, previousForward) / RADIANS) - handling.stallAngleDegrees - 5.0) / 20.0).coerceIn(0.0, 1.0)
        }
        if (offPath <= 0.0) {
            stallRecoveryTicks = 0
            return 0.0
        }
        stallRecoveryTicks = min(stallRecoveryTicks + 1, STALL_RECOVERY_DELAY_TICKS * 2)
        val onset = ((stallRecoveryTicks - STALL_RECOVERY_DELAY_TICKS).toDouble() / STALL_RECOVERY_DELAY_TICKS.toDouble()).coerceIn(0.0, 1.0)
        if (onset <= 0.0) return 0.0

        val fall = 0.5 * (1.0 - airspeed / 8.0).coerceIn(0.0, 1.0)
        val targetForward = previousForward - fall * handling.gravityMps2 * forwardY
        val targetUp = previousUp - fall * handling.gravityMps2 * upY
        if (abs(targetForward) + abs(targetUp) < EPSILON) return 0.0
        return (atan2(targetUp, targetForward) / RADIANS * STALL_WEATHERVANE_PER_SECOND)
            .coerceIn(-STALL_NOSE_RATE_LIMIT_DEGREES, STALL_NOSE_RATE_LIMIT_DEGREES) * weight * offPath * onset
    }

    private fun pressureAuthority(speedSquared: Double): Double {
        val fraction = ((densityRatio * speedSquared - square(handling.minimumControlSpeedMps)) /
            (square(handling.trimSpeedMps) - square(handling.minimumControlSpeedMps))).coerceIn(0.0, 1.0)
        return fraction * fraction * (3.0 - 2.0 * fraction)
    }

    private fun rotate(x: Double, y: Double, z: Double, world: Boolean = false) {
        val angle = sqrt(x * x + y * y + z * z)
        if (angle <= EPSILON) return

        val factor = sin(angle * 0.5) / angle
        val dx = x * factor
        val dy = y * factor
        val dz = z * factor
        val dw = cos(angle * 0.5)

        val ax = if (world) dx else qx
        val ay = if (world) dy else qy
        val az = if (world) dz else qz
        val aw = if (world) dw else qw
        val bx = if (world) qx else dx
        val by = if (world) qy else dy
        val bz = if (world) qz else dz
        val bw = if (world) qw else dw

        qx = aw * bx + ax * bw + ay * bz - az * by
        qy = aw * by - ax * bz + ay * bw + az * bx
        qz = aw * bz + ax * by - ay * bx + az * bw
        qw = aw * bw - ax * bx - ay * by - az * bz

        val inverseNorm = 1.0 / sqrt(qx * qx + qy * qy + qz * qz + qw * qw)
        qx *= inverseNorm
        qy *= inverseNorm
        qz *= inverseNorm
        qw *= inverseNorm
    }

    private fun updateBasis() {
        rightX = 1.0 - 2.0 * (qy * qy + qz * qz)
        rightY = 2.0 * (qx * qy + qz * qw)
        rightZ = 2.0 * (qx * qz - qy * qw)
        upX = 2.0 * (qx * qy - qz * qw)
        upY = 1.0 - 2.0 * (qx * qx + qz * qz)
        upZ = 2.0 * (qy * qz + qx * qw)
        forwardX = 2.0 * (qx * qz + qy * qw)
        forwardY = 2.0 * (qy * qz - qx * qw)
        forwardZ = 1.0 - 2.0 * (qx * qx + qy * qy)

        yawDegrees = atan2(-forwardX, forwardZ) / RADIANS
        pitchDegrees = -asin(forwardY.coerceIn(-1.0, 1.0)) / RADIANS
        rollDegrees = atan2(rightY, upY) / RADIANS
    }

    private fun deadzone(value: Double): Double {
        return if (abs(value) <= handling.stickDeadzone) {
            0.0
        } else {
            sign(value) * (abs(value) - handling.stickDeadzone) / (1.0 - handling.stickDeadzone)
        }
    }

    private fun boundedSquareBlend(value: Double): Double {
        val v2 = value * value
        return if (value <= 1.0) v2 / (1.0 + v2) else 1.0 / (1.0 + 1.0 / v2)
    }

    private fun boundedRate(angle: Double, rate: Double, low: Double, high: Double): Double {
        return if (rate >= 0.0) {
            if (angle >= high) 0.0 else min(rate, (high - angle) / DT)
        } else {
            if (angle <= low) 0.0 else max(rate, (low - angle) / DT)
        }
    }

    private fun failClosed(): Boolean {
        resetControls()
        velocityX = 0.0
        velocityY = -handling.gravityMps2 * DT
        velocityZ = 0.0
        resetTelemetry()
        speedMps = abs(velocityY)
        return false
    }

    private fun resetTelemetry() {
        speedMps = 0.0
        angleOfAttackDegrees = 0.0
        forwardVelocityMps = 0.0
        lateralVelocityMps = 0.0
        verticalVelocityMps = 0.0
        normalizedLift = 0.0
        liftAccelerationMps2 = 0.0
        dragAccelerationMps2 = 0.0
        maneuverDragAccelerationMps2 = 0.0
        thrustAccelerationMps2 = 0.0
        thrustVectorAngleDegrees = 0.0
        thrustVectorPitchRateDegreesPerSecond = 0.0
        runwayLaunchMultiplier = 1.0
        runwayContactAdmitted = false
        runwayBaseHorizontalThrustMps2 = 0.0
        controlEffectiveness = 0.0
        airflowAuthority = 0.0
        sideslipDegrees = 0.0
        sideDragAccelerationMps2 = 0.0
        overspeedDragAccelerationMps2 = 0.0
        waveDragAccelerationMps2 = 0.0
        jetThrustEnvironmentFraction = 1.0
        preStepKineticEnergyPerKg = 0.0
        postStepKineticEnergyPerKg = 0.0
        stepThrustWorkPerKg = 0.0
        stepGravityWorkPerKg = 0.0
        stepDragWorkPerKg = 0.0
        stepSideWorkPerKg = 0.0
        stepLiftWorkPerKg = 0.0
        stepGroundResistanceWorkPerKg = 0.0
    }

    private fun finiteAngle(value: Double): Double = if (value.isFinite()) wrap(value) else 0.0

    private fun response(perSecond: Double): Double = 1.0 - exp(-perSecond * DT)

    private fun square(value: Double): Double = value * value

    private fun wrap(value: Double): Double {
        val m = value % 360.0
        return when {
            m > 180.0 -> m - 360.0
            m <= -180.0 -> m + 360.0
            else -> m
        }
    }

    companion object {
        const val YAW_AUTHORITY_SCALE = 1.12
        const val STALL_WEATHERVANE_PER_SECOND = 1.2
        const val STALL_NOSE_RATE_LIMIT_DEGREES = 50.0
        const val STALL_RECOVERY_AUTHORITY = 0.2
        const val STALL_RECOVERY_STILL_MPS = 0.05
        const val STALL_RECOVERY_DELAY_TICKS = 20
        const val STALL_RECOVERY_PARKED_MPS = 4.0
        const val OVERRIDE_STALL_MARGIN_DEGREES = 0.5
        const val DT = 0.05
        const val MAX_GROUND_PITCH_DEGREES = 18.0
        private const val FLAP_FULL_SPEED_RATIO = 1.3
        private const val FLAP_RETRACTED_SPEED_RATIO = 2.0
        private const val EPSILON = 1.0E-9
        private const val FORCE_SUBSTEPS = 5
        private const val RADIANS = Math.PI / 180.0
    }
}
