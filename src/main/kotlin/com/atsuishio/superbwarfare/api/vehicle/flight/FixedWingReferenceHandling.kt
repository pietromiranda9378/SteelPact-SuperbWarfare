package com.atsuishio.superbwarfare.api.vehicle.flight

import kotlin.math.sqrt

object FixedWingReferenceHandling {
    @JvmStatic
    fun scale(reference: FixedWingHandlingProfile, lengthScale: Double): FixedWingHandlingProfile {
        require(lengthScale.isFinite() && lengthScale > 0.0)
        return reference.copy(
            gravityMps2 = reference.gravityMps2 * lengthScale,
            liftReferenceSpeedMps = reference.liftReferenceSpeedMps * lengthScale,
            trimSpeedMps = reference.trimSpeedMps * lengthScale,
            minimumControlSpeedMps = reference.minimumControlSpeedMps * lengthScale,
            maximumSpeedMps = reference.maximumSpeedMps * lengthScale,
            recoverySpeedMps = reference.recoverySpeedMps * lengthScale,
            dryAccelerationMps2 = reference.dryAccelerationMps2 * lengthScale,
            parasiteDragPerMetre = reference.parasiteDragPerMetre / lengthScale,
            inducedDragMps2 = reference.inducedDragMps2 * lengthScale,
            airbrakeDragPerMetre = reference.airbrakeDragPerMetre / lengthScale,
            rollingResistanceMps2 = reference.rollingResistanceMps2 * lengthScale,
            groundBrakingMps2 = reference.groundBrakingMps2 * lengthScale,
            overspeedDragPerMetre = reference.overspeedDragPerMetre / lengthScale,
            sideDragPerMetre = reference.sideDragPerMetre / lengthScale,
            simulationLengthScale = reference.simulationLengthScale * lengthScale,
            maximumIndicatedSpeedMps = reference.maximumIndicatedSpeedMps * lengthScale,
            stallDragPerMetre = reference.stallDragPerMetre / lengthScale,
            taxiFullSteeringSpeedMps = reference.taxiFullSteeringSpeedMps * lengthScale,
            minimumStallStateSpeedMps = reference.minimumStallStateSpeedMps * lengthScale,
            propellerPowerReferenceSpeedMps = reference.propellerPowerReferenceSpeedMps * lengthScale,
            waveDragPerMetre = reference.waveDragPerMetre / lengthScale,
            takeoffHandling = reference.takeoffHandling?.let { it.copy(referenceSpeedMps = it.referenceSpeedMps * lengthScale) }
        )
    }

    @JvmStatic
    fun fromReference(reference: FixedWingFlightProfile, controls: FixedWingHandlingProfile, lengthScale: Double): FixedWingHandlingProfile {
        val forcePerSpeedSquared = 0.6125 * reference.referenceWingAreaM2 / reference.massKg
        val liftReference = sqrt(9.80665 / (forcePerSpeedSquared * reference.maxLiftCoefficient))
        require(controls.trimSpeedMps > liftReference)
        return scale(
            controls.copy(
                gravityMps2 = 9.80665,
                liftReferenceSpeedMps = liftReference,
                maximumSpeedMps = reference.maxEngineSpeedMps,
                stallAngleDegrees = reference.stallAoADegrees,
                recoveryAngleDegrees = reference.stallRecoveryAoADegrees,
                recoverySpeedMps = reference.stallRecoverySpeedMps,
                recoveryTicks = reference.stallRecoveryTicks,
                dryAccelerationMps2 = reference.dryThrustNewtons / reference.massKg,
                afterburnerMultiplier = if (reference.afterburnerEnabled) reference.afterburnerMultiplier else 1.0,
                parasiteDragPerMetre = forcePerSpeedSquared * reference.zeroLiftDragCoefficient,
                inducedDragMps2 = 9.80665 * reference.inducedDragFactor * reference.maxLiftCoefficient,
                simulationLengthScale = 1.0,
                maximumIndicatedSpeedMps = reference.maxStructuralSpeedMps,
                normalizedLiftSlopePerDegree = reference.liftSlopePerRadian * Math.PI / 180.0 / reference.maxLiftCoefficient,
                stallDragPerMetre = forcePerSpeedSquared * reference.stallDragCoefficient,
                groundBrakeGain = if (reference.massKg <= FixedWingHandlingProfile.FIGHTER_MAX_MASS_KG) {
                    FixedWingHandlingProfile.FIGHTER_GROUND_BRAKE_GAIN
                } else {
                    FixedWingHandlingProfile.HEAVY_GROUND_BRAKE_GAIN
                },
                wingSweep = controls.wingSweep
            ),
            lengthScale
        )
    }
}
