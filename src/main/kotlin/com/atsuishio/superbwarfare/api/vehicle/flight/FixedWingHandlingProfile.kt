package com.atsuishio.superbwarfare.api.vehicle.flight

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign

data class FixedWingHandlingProfile @JvmOverloads constructor(
    val gravityMps2: Double = 9.80665,
    val liftReferenceSpeedMps: Double = 14.0,
    val trimSpeedMps: Double = 24.0,
    val minimumControlSpeedMps: Double = 6.0,
    val maximumSpeedMps: Double = 36.0,
    val stallAngleDegrees: Double = 16.0,
    val recoveryAngleDegrees: Double = 10.0,
    val recoverySpeedMps: Double = 16.0,
    val recoveryTicks: Int = 8,
    val dryAccelerationMps2: Double = 10.752,
    val afterburnerMultiplier: Double = 1.6,
    val spoolUpPerSecond: Double = 0.5,
    val spoolDownPerSecond: Double = 0.75,
    val parasiteDragPerMetre: Double = 0.003,
    val inducedDragMps2: Double = 0.9,
    val airbrakeDragPerMetre: Double = 0.01,
    val rollingResistanceMps2: Double = 0.25,
    val groundBrakingMps2: Double = 6.0,
    val groundLateralResponsePerSecond: Double = 6.0,
    val pitchRateDegreesPerSecond: Double = 40.0,
    val rollRateDegreesPerSecond: Double = 120.0,
    val rudderRateDegreesPerSecond: Double = 18.0,
    val angularResponsePerSecond: Double = 8.0,
    val pitchStabilityPerSecond: Double = 1.2,
    val headingStabilityPerSecond: Double = 1.5,
    val wingDropDegreesPerSecond: Double = 20.0,
    val overspeedResponsePerSecond: Double = 3.0,
    val stickSensitivity: Double = 0.01,
    val stickDeadzone: Double = 0.04,
    val stickResponsePerSecond: Double = 16.0,
    val recenterResponsePerSecond: Double = 24.0,
    val operationalEnergyPerTick: Int = 1,
    val afterburnerEnergyMultiplier: Int = 2,
    val automaticReturnPerSecond: Double = 1.25,
    val overspeedDragPerMetre: Double = 0.25,
    val sideDragPerMetre: Double = 0.006,
    val maximumLoadFactor: Double = 7.5,
    val pitchResponseLinearFraction: Double = 0.4,
    val pitchProtectionAngleDegrees: Double = 13.5,
    val pitchAoAResponsePerSecond: Double = 3.0,
    val simulationLengthScale: Double = 1.0,
    val maximumIndicatedSpeedMps: Double = maximumSpeedMps,
    val maximumNegativeLoadFactor: Double = maximumLoadFactor,
    val normalizedLiftSlopePerDegree: Double = 1.0 / stallAngleDegrees,
    val stallDragPerMetre: Double = 0.012,
    val taxiFullSteeringSpeedMps: Double = 6.0,
    val minimumStallStateSpeedMps: Double = 1.0,
    val propellerPowerReferenceSpeedMps: Double = 0.0,
    val jetThrustDensityExponent: Double = 0.0,
    val jetThrustDensityKneeRatio: Double = 0.0,
    val jetDryMachFactor: Double = 1.0,
    val jetAfterburnerMachFactor: Double = 1.0,
    val waveDragOnsetMach: Double = 0.82,
    val waveDragWidthMach: Double = 0.25,
    val waveDragPerMetre: Double = 0.0,
    val takeoffHandling: FixedWingTakeoffHandling? = null,
    val firstSoftSpeedLimitMps: Double = 0.0,
    val lowSpeedSurplusBoost: Double = 1.0,
    val groundBrakeGain: Double = 1.0,
    val thrustVectoring: FixedWingThrustVectoring? = null,
    val speedTuning: FixedWingSpeedTuning? = null,
    val highAlphaAuthority: Double = 0.0,
    val wingSweep: FixedWingSweepProfile? = null
) {
    val gamePitchRateDegreesPerSecond: Double
        get() = pitchRateDegreesPerSecond * 1.1 * ACCELERATION_BUMP * FixedWingArcade.pitchRateMultiplier

    val gameRollRateDegreesPerSecond: Double
        get() = rollRateDegreesPerSecond * 0.9 * FixedWingArcade.rollRateMultiplier

    val gameAirbrakeDragPerMetre: Double
        get() = airbrakeDragPerMetre * 0.12

    val gameDryAccelerationMps2: Double
        get() = dryAccelerationMps2 * (if (propellerPowerReferenceSpeedMps > 0.0) 1.6 else 1.0) * ACCELERATION_BUMP

    val gameGroundBrakingMps2: Double
        get() = max(groundBrakingMps2, 0.8 * gravityMps2) * groundBrakeGain

    val softSpeedLimitMps: Double
        get() = (speedTuning?.softCapKmh ?: GLOBAL_SOFT_CAP_KMH) / 3.6

    val hardSpeedLimitMps: Double
        get() = (speedTuning?.hardCapKmh ?: HARD_CAP_KMH) / 3.6

    val effectiveSoftSpeedLimitMps: Double
        get() = if (speedTuning != null) {
            softSpeedLimitMps
        } else if (firstSoftSpeedLimitMps > 0.0) {
            min(firstSoftSpeedLimitMps, softSpeedLimitMps)
        } else {
            softSpeedLimitMps
        }

    val gameAfterburnerMultiplier: Double
        get() = max(1.0, afterburnerMultiplier)

    val elevatorTravelPerSecond: Double
        get() = (0.5 * angularResponsePerSecond).coerceIn(1.0, 4.0)

    val aileronTravelPerSecond: Double
        get() = angularResponsePerSecond.coerceIn(1.5, 10.0)

    val rudderTravelPerSecond: Double
        get() = (elevatorTravelPerSecond * 1.3).coerceAtMost(5.2)

    val idleDragFactor: Double
        get() = if (propellerPowerReferenceSpeedMps > 0.0) 3.0 else 1.0

    val afterburnerOperationalEnergyPerTick: Int
        get() = operationalEnergyPerTick * afterburnerEnergyMultiplier

    val trimAngleDegrees: Double
        get() = (liftReferenceSpeedMps / trimSpeedMps).let { it * it } / normalizedLiftSlopePerDegree

    init {
        require(simulationLengthScale.isFinite() && simulationLengthScale > 0.0)
        require(maximumIndicatedSpeedMps.isFinite() && maximumIndicatedSpeedMps > 0.0)
        require(maximumNegativeLoadFactor.isFinite() && maximumNegativeLoadFactor > 0.0)
        require(normalizedLiftSlopePerDegree.isFinite() && normalizedLiftSlopePerDegree > 0.0)
        require(stallDragPerMetre.isFinite() && stallDragPerMetre >= 0.0)
        require(taxiFullSteeringSpeedMps.isFinite() && taxiFullSteeringSpeedMps > 0.0)
        require(minimumStallStateSpeedMps.isFinite() && minimumStallStateSpeedMps > 0.0)
        require(propellerPowerReferenceSpeedMps.isFinite() && propellerPowerReferenceSpeedMps >= 0.0)
        require(jetThrustDensityExponent.isFinite() && jetThrustDensityExponent in 0.0..2.0)
        require(jetThrustDensityKneeRatio.isFinite() && jetThrustDensityKneeRatio in 0.0..1.5)
        require(jetDryMachFactor.isFinite() && jetDryMachFactor > 0.0)
        require(jetAfterburnerMachFactor.isFinite() && jetAfterburnerMachFactor > 0.0)
        require(waveDragOnsetMach.isFinite() && waveDragOnsetMach >= 0.0)
        require(waveDragWidthMach.isFinite() && waveDragWidthMach > 0.0)
        require(waveDragPerMetre.isFinite() && waveDragPerMetre >= 0.0)

        val positives = doubleArrayOf(
            gravityMps2,
            liftReferenceSpeedMps,
            trimSpeedMps,
            minimumControlSpeedMps,
            maximumSpeedMps,
            stallAngleDegrees,
            recoverySpeedMps,
            angularResponsePerSecond,
            stickSensitivity,
            stickResponsePerSecond,
            recenterResponsePerSecond,
            maximumLoadFactor,
            pitchProtectionAngleDegrees,
            pitchAoAResponsePerSecond
        )
        require(positives.all { it.isFinite() && it > 0.0 })

        val nonNegatives = doubleArrayOf(
            recoveryAngleDegrees,
            dryAccelerationMps2,
            spoolUpPerSecond,
            spoolDownPerSecond,
            parasiteDragPerMetre,
            inducedDragMps2,
            airbrakeDragPerMetre,
            rollingResistanceMps2,
            groundBrakingMps2,
            groundLateralResponsePerSecond,
            groundBrakeGain,
            pitchRateDegreesPerSecond,
            rollRateDegreesPerSecond,
            rudderRateDegreesPerSecond,
            pitchStabilityPerSecond,
            headingStabilityPerSecond,
            wingDropDegreesPerSecond,
            automaticReturnPerSecond,
            overspeedResponsePerSecond,
            overspeedDragPerMetre,
            sideDragPerMetre
        )
        require(nonNegatives.all { it.isFinite() && it >= 0.0 })

        require(liftReferenceSpeedMps < trimSpeedMps && trimSpeedMps < maximumSpeedMps)
        require(minimumControlSpeedMps < liftReferenceSpeedMps)
        if (takeoffHandling != null) {
            require(takeoffHandling.referenceSpeedMps > minimumControlSpeedMps && takeoffHandling.referenceSpeedMps < trimSpeedMps)
        }
        require(recoverySpeedMps >= liftReferenceSpeedMps && recoverySpeedMps < maximumSpeedMps)
        require(recoveryAngleDegrees < stallAngleDegrees && stallAngleDegrees < 45.0)
        require(pitchProtectionAngleDegrees < stallAngleDegrees)
        require(pitchResponseLinearFraction.isFinite() && pitchResponseLinearFraction in 0.0..1.0)
        require(recoveryTicks > 0)
        require(afterburnerMultiplier.isFinite() && afterburnerMultiplier >= 1.0)
        require(stickDeadzone.isFinite() && stickDeadzone in 0.0..0.25)
        require(operationalEnergyPerTick >= 0)
        require(afterburnerEnergyMultiplier >= 1)
        require(firstSoftSpeedLimitMps.isFinite() && firstSoftSpeedLimitMps >= 0.0)
        require(lowSpeedSurplusBoost.isFinite() && lowSpeedSurplusBoost in 1.0..4.0)
        require(highAlphaAuthority.isFinite() && highAlphaAuthority in 0.0..1.0)
        require(operationalEnergyPerTick.toLong() * afterburnerEnergyMultiplier.toLong() <= Int.MAX_VALUE.toLong())
    }

    fun gameTurnLoadFactor(load: Double): Double {
        val magnitude = abs(load)
        return if (magnitude <= 1.0) load else sign(load) * (1.0 + (magnitude - 1.0) * FixedWingArcade.turnLoadAssist)
    }

    fun maneuverDragMps2(speed: Double, verticalSpeed: Double, rollRate: Double, grounded: Boolean): Double {
        if (grounded || speed <= 0.0) return 0.0
        val rollFraction = (abs(rollRate) / max(1.0, gameRollRateDegreesPerSecond)).coerceIn(0.0, 1.0)
        return 4.0E-4 * speed * speed * rollFraction * rollFraction +
            0.4 * gravityMps2 * (verticalSpeed / speed).coerceIn(0.0, 1.0)
    }

    fun launchThrustMultiplier(speedMps: Double): Double = 0.35 + 0.65 * launchBlend(speedMps)

    fun launchGroundAssistMultiplier(speedMps: Double): Double = 0.15 + 0.85 * launchBlend(speedMps)

    private fun launchBlend(speedMps: Double): Double {
        val t = ((speedMps * 3.6 - 50.0) / 20.0).coerceIn(0.0, 1.0)
        return t * t * (3.0 - 2.0 * t)
    }

    fun lowSpeedSurplusMultiplier(speedKmh: Double): Double {
        if (lowSpeedSurplusBoost <= 1.0 || !speedKmh.isFinite()) return 1.0
        val progress = ((speedKmh - LOW_SPEED_BOOST_FULL_KMH) / (LOW_SPEED_BOOST_END_KMH - LOW_SPEED_BOOST_FULL_KMH)).coerceIn(0.0, 1.0)
        return lowSpeedSurplusBoost + (1.0 - lowSpeedSurplusBoost) * progress
    }

    fun taxiTurnRateDegreesPerSecond(speedMps: Double): Double {
        val speed = abs(speedMps)
        return 45.0 * (speed / 1.3888888888888888).coerceIn(0.0, 1.0) / (1.0 + max(0.0, speed - 2.2222222222222223) / 2.0)
    }

    fun pitchAirflowAuthority(speedSquared: Double, densityRatio: Double): Double {
        val reference = takeoffHandling?.referenceSpeedMps ?: trimSpeedMps
        val pressure = ((densityRatio * speedSquared - minimumControlSpeedMps * minimumControlSpeedMps) /
            (reference * reference - minimumControlSpeedMps * minimumControlSpeedMps)).coerceIn(0.0, 1.0)
        return pressure * pressure * (3.0 - 2.0 * pressure)
    }

    fun lowSpeedThrustMultiplier(trueSpeedMps: Double): Double {
        val calibration = takeoffHandling ?: return 1.0
        val progress = ((trueSpeedMps - calibration.referenceSpeedMps) / (trimSpeedMps - calibration.referenceSpeedMps)).coerceIn(0.0, 1.0)
        return 1.0 + (calibration.lowSpeedThrustMultiplier - 1.0) * (1.0 - progress * progress * (3.0 - 2.0 * progress))
    }

    companion object {
        const val GAME_MACH_ONE_KMH = 400.0
        private const val SEA_LEVEL_SOUND_SPEED_MPS = 340.29398
        const val MACH_STRETCH = 1.3060602613200636
        const val GLOBAL_SOFT_CAP_KMH = 650.0
        const val HARD_CAP_KMH = 750.0
        const val OVERSPEED_LINEAR_PER_SECOND = 0.22
        const val OVERSPEED_QUADRATIC_PER_METRE = 0.005
        const val OVERSPEED_DIVE_RELIEF = 0.95
        const val DIVE_DRAG_RELIEF = 0.6
        const val ACCELERATION_BUMP = 1.12
        const val FIGHTER_GROUND_BRAKE_GAIN = 4.0
        const val HEAVY_GROUND_BRAKE_GAIN = 2.5
        const val FIGHTER_MAX_MASS_KG = 40000.0
        const val BRAKE_MIN_WHEEL_LOAD = 0.5
        const val TRANSONIC_SURPLUS_START_MACH = 0.85
        const val TRANSONIC_SURPLUS_FULL_MACH = 1.1
        const val TRANSONIC_SURPLUS = 0.22
        const val JET_LOW_SPEED_BOOST = 1.8
        const val LOW_SPEED_BOOST_FULL_KMH = 150.0
        const val LOW_SPEED_BOOST_END_KMH = 300.0

        @JvmField
        val GAME_JET = FixedWingHandlingProfile()

        fun transonicSurplusShare(mach: Double): Double {
            if (!mach.isFinite() || mach <= TRANSONIC_SURPLUS_START_MACH) return 1.0
            val progress = ((mach - TRANSONIC_SURPLUS_START_MACH) / (TRANSONIC_SURPLUS_FULL_MACH - TRANSONIC_SURPLUS_START_MACH)).coerceIn(0.0, 1.0)
            return 1.0 - (1.0 - TRANSONIC_SURPLUS) * progress
        }
    }
}
