package com.atsuishio.superbwarfare.api.vehicle.flight

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager
import com.atsuishio.superbwarfare.api.aircraft.AircraftExternalFuelTanks
import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutLoad
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.math.rint
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3

open class FixedWingFlightStrategy @JvmOverloads constructor(
    val profile: FixedWingFlightProfile,
    val handling: FixedWingHandlingProfile = FixedWingHandlingProfile.GAME_JET
) : VehicleFlightStrategy, PilotIntentFlightStrategy {
    override val strategyKind: VehicleFlightStrategyKind = VehicleFlightStrategyKind.FIXED_WING

    private val model = FixedWingFlightModel(handling)
    private val mouseAim = FixedWingMouseAimController(handling)
    private val pilotIntent = FixedWingPilotIntentState()
    private var initialized = false
    private var lastServerTick = Long.MIN_VALUE
    private var controllerUuid: UUID? = null
    private var afterburnerRemaining = profile.afterburnerFuelSeconds ?: 0.0
    private val limitedAfterburner = profile.afterburnerFuelSeconds != null
    private var surfaceSnapshot: FixedWingControlSurfaceSnapshot? = null
    private val afterburnerControl = FixedWingAfterburnerControl()
    private val sonicCrossing = FixedWingSonicCrossing()
    private val afterburnerFuelCostPerTick = profile.afterburnerConsumptionPerSecond / TICKS_PER_SECOND
    private var groundPitchSource: AircraftTerrainContact? = null
    private var groundPitchLimit = FixedWingFlightModel.MAX_GROUND_PITCH_DEGREES
    private var cachedTankRevision = Long.MIN_VALUE
    private var cachedTankBreakup = Int.MIN_VALUE
    private var cachedExternalFuelLitres = 0.0
    private var appliedExtraAfterburnerSec = 0.0
    private var storeLoadCache: FixedWingStoreLoad? = null
    private var storeLoadRevision = 0
    private var storeLoadTick = 0L

    override fun acceptIntent(
        vehicle: VehicleEntity,
        controller: Player,
        controlEpoch: Long,
        sequence: Long,
        worldX: Double,
        worldY: Double,
        worldZ: Double,
        manualMask: Int,
        centerAim: Boolean,
        screenRollInput: Float?,
        firstPerson: Boolean,
        inversionRequested: Boolean
    ): Boolean {
        return acceptPilotIntent(
            vehicle,
            controller,
            controlEpoch,
            sequence,
            worldX,
            worldY,
            worldZ,
            manualMask,
            centerAim,
            screenRollInput,
            firstPerson,
            inversionRequested
        )
    }

    override fun intentSnapshot(vehicle: VehicleEntity, controller: Player): FixedWingPilotIntentSnapshot? {
        return pilotIntentSnapshot(vehicle, controller)
    }

    override fun clearIntentControls() {
        clearPilotControls()
    }

    private fun syncExternalFuelTanks(vehicle: VehicleEntity) {
        val rev = AircraftArmamentManager.equipmentRevision(vehicle)
        val mask = AircraftWreckBreakup.mask(vehicle)
        if (rev != cachedTankRevision || mask != cachedTankBreakup) {
            cachedTankRevision = rev
            cachedTankBreakup = mask
            val litres = AircraftArmamentManager.externalFuelLitres(vehicle)
            cachedExternalFuelLitres = litres
            if (limitedAfterburner) {
                val base = profile.afterburnerFuelSeconds ?: 0.0
                val nextExtra = AircraftExternalFuelTanks.extraAfterburnerSeconds(litres)
                afterburnerRemaining = (afterburnerRemaining + (nextExtra - appliedExtraAfterburnerSec)).coerceIn(0.0, base + nextExtra)
                appliedExtraAfterburnerSec = nextExtra
            }
        }
    }

    private fun effectiveAfterburnerFuelCostPerTick(): Double {
        return afterburnerFuelCostPerTick * AircraftExternalFuelTanks.fuelBurnMultiplier(cachedExternalFuelLitres)
    }

    private fun effectiveEnergyCost(baseCost: Int): Int {
        return if (baseCost > 0 && cachedExternalFuelLitres > 0.0) {
            max(1, rint(baseCost.toDouble() * AircraftExternalFuelTanks.fuelBurnMultiplier(cachedExternalFuelLitres)).toInt())
        } else {
            baseCost
        }
    }

    fun observePilotThrottleInput(vehicle: VehicleEntity, throttleAxis: Double) {
        if (vehicle.level().isClientSide) return
        val driver = vehicle.getNthEntity(0) as? Player
        val validDriver = driver != null &&
            driver.vehicle === vehicle &&
            driver.isAlive &&
            !driver.isSpectator &&
            driver.uuid == controllerUuid
        afterburnerControl.update(
            model.throttle,
            throttleAxis,
            afterburnerEligible(vehicle, validDriver, engineAvailability(vehicle))
        )
    }

    private fun afterburnerEligible(vehicle: VehicleEntity, controlsEnabled: Boolean, engineAvailability: Double): Boolean {
        return controlsEnabled &&
            !vehicle.isWreck &&
            !vehicle.isInFluidType &&
            profile.afterburnerEnabled &&
            vehicle.computed().afterburner &&
            engineAvailability > 0.0 &&
            vehicle.hasOperationalPower(effectiveEnergyCost(handling.afterburnerOperationalEnergyPerTick)) &&
            (!limitedAfterburner || (afterburnerRemaining > 0.0 && afterburnerRemaining >= effectiveAfterburnerFuelCostPerTick()))
    }

    override fun onActivated(vehicle: VehicleEntity) {
        resetFromPhysicalPose(vehicle)
        cachedTankRevision = Long.MIN_VALUE
        cachedTankBreakup = Int.MIN_VALUE
        appliedExtraAfterburnerSec = 0.0
        afterburnerRemaining = profile.afterburnerFuelSeconds ?: 0.0
        syncExternalFuelTanks(vehicle)
    }

    override fun onDeactivated(vehicle: VehicleEntity) {
        sonicCrossing.reset()
        clearPilotControls()
        initialized = false
        lastServerTick = Long.MIN_VALUE
    }

    fun clearPilotControls() {
        controllerUuid = null
        pilotIntent.clear()
        mouseAim.reset()
        model.resetControls(true)
        afterburnerControl.reset()
        surfaceSnapshot = null
    }

    override fun tickServer(vehicle: VehicleEntity, input: VehicleFlightInputContext): VehicleFlightTickResult {
        check(!vehicle.level().isClientSide) { "Fixed-wing dynamics are server-authoritative" }

        FixedWingArcade.sync()
        if (!initialized ||
            (lastServerTick != Long.MIN_VALUE && input.serverTick - lastServerTick != 1L) ||
            attitudeDiscontinuous(input)
        ) {
            resetFromPhysicalPose(vehicle)
        }

        val pilot = synchronizePilot(vehicle)
        val playerControls = pilot != null && input.occupied && !input.wreck
        val externalCommand = if (pilot == null && !input.wreck) {
            FixedWingExternalPilot.of(vehicle)?.command(vehicle, this, model, input)?.takeIf { it.valid() }
        } else {
            null
        }

        val controlsEnabled = playerControls || externalCommand != null
        if (externalCommand != null) {
            model.holdThrottle(externalCommand.throttle)
        }

        val throttleAxis = if (externalCommand != null) 0.0 else input.fixedWingThrottleAxis
        syncExternalFuelTanks(vehicle)

        val energyCost = effectiveEnergyCost(handling.operationalEnergyPerTick)
        val engineAvailability = if (!input.wreck && !input.inFluid && vehicle.hasOperationalPower(energyCost)) {
            engineAvailability(vehicle)
        } else {
            0.0
        }

        val afterburnerRequested = if (externalCommand != null) {
            afterburnerControl.reset()
            externalCommand.afterburner &&
                model.throttle >= 0.999999999 &&
                afterburnerEligible(vehicle, controlsEnabled = true, engineAvailability = engineAvailability)
        } else {
            afterburnerControl.update(
                model.throttle,
                throttleAxis,
                afterburnerEligible(vehicle, controlsEnabled, engineAvailability)
            )
        }

        val referenceAltitude = (vehicle.y - vehicle.level().seaLevel) / handling.simulationLengthScale
        val density = FixedWingAtmosphere.densityRatio(referenceAltitude)
        val temperature = FixedWingAtmosphere.temperatureKelvin(referenceAltitude)
        val vx = input.airVelocity.x * TICKS_PER_SECOND
        val vy = input.airVelocity.y * TICKS_PER_SECOND
        val vz = input.airVelocity.z * TICKS_PER_SECOND

        mouseAim.update(model, pilotIntent.sample(input.serverTick), playerControls, input.onGround, vx, vy, vz, density)
        model.groundPitchLimitDegrees = groundPitchLimit(vehicle)
        model.aoaLimiterOverride = playerControls && (input.rawInputBits and FixedWingAoaLimiter.OVERRIDE_INPUT_BIT) != 0

        val gearDeployment = if (vehicle.hasFixedWingLandingGear()) 1.0 - vehicle.synchedGearRot else 0.0
        val terrainContact = vehicle.computed().aircraftTerrainContact
        val wheelsDeployed = terrainContact != null && terrainContact.validWheelContacts() && terrainContact.gearDeployed(vehicle.synchedGearRot)

        val validStep = model.step(
            serverTick = input.serverTick,
            inputVelocityX = vx,
            inputVelocityY = vy,
            inputVelocityZ = vz,
            grounded = input.onGround,
            controlsEnabled = controlsEnabled,
            throttleAxis = throttleAxis,
            airbrakeRequested = externalCommand == null && input.fixedWingAirbrakeRequested,
            afterburnerRequested = afterburnerRequested,
            engineAvailability = engineAvailability,
            airDensityRatio = density,
            airTemperatureKelvin = temperature,
            surfaces = externalCommand ?: mouseAim,
            gearDeployment = gearDeployment,
            wheelsDeployed = wheelsDeployed,
            surfaceDamage = FixedWingSurfaceDamage.from(vehicle),
            storeLoad = storeLoad(vehicle),
            wingSweep = if (vehicle.hasVariableWingSweep()) vehicle.synchedWingSweep.toDouble() else 0.0
        )

        if (!validStep) {
            afterburnerControl.reset()
        }

        if (input.serverTick % 2L == 0L && pilot != null && EliteDiagnostics.isServerEnabled()) {
            EliteDiagnostics.record(
                vehicle,
                "fixed_wing",
                "SPEED_STEP",
                "input_kmh",
                input.airVelocity.length() * 72.0,
                "output_kmh",
                model.speedMps * 3.6,
                "grounded",
                input.onGround,
                "throttle",
                model.throttle,
                "engine",
                engineAvailability,
                "afterburner",
                model.afterburnerActive,
                "thrust",
                model.thrustAccelerationMps2,
                "wheel_contact_admitted",
                model.runwayContactAdmitted,
                "runway_launch_multiplier",
                model.runwayLaunchMultiplier,
                "runway_base_horizontal_thrust_mps2",
                model.runwayBaseHorizontalThrustMps2,
                "drag",
                model.dragAccelerationMps2,
                "maneuver_drag",
                model.maneuverDragAccelerationMps2,
                "valid",
                validStep
            )
        }

        if (validStep && !input.onGround && !input.wreck) {
            if (sonicCrossing.update(model.speedMps * 3.6, input.serverTick)) {
                FixedWingSonicBoom.emit(vehicle)
                EliteDiagnostics.record(
                    vehicle,
                    "fixed_wing",
                    "SONIC_BOOM",
                    "speed_kmh",
                    model.speedMps * 3.6,
                    "threshold_kmh",
                    350
                )
            }
        } else {
            sonicCrossing.reset()
        }

        if (model.thrustAccelerationMps2 > 0.0) {
            vehicle.consumeOperationalPower(
                if (model.afterburnerActive) effectiveEnergyCost(handling.afterburnerOperationalEnergyPerTick) else energyCost
            )
        }

        if (model.afterburnerActive && limitedAfterburner) {
            afterburnerRemaining = max(0.0, afterburnerRemaining - effectiveAfterburnerFuelCostPerTick())
        }

        lastServerTick = input.serverTick
        initialized = true
        surfaceSnapshot = null

        val motion = Vec3(model.velocityX / TICKS_PER_SECOND, model.velocityY / TICKS_PER_SECOND, model.velocityZ / TICKS_PER_SECOND)
        val gLoad = if (validStep) (model.liftAccelerationMps2 / handling.gravityMps2).takeIf { it.isFinite() } else null

        return VehicleFlightTickResult(
            motion = motion,
            throttle = model.normalizedLift,
            forwardSpeed = model.angleOfAttackDegrees,
            liftForce = model.thrustAccelerationMps2 * profile.massKg,
            dragForce = model.throttle,
            yaw = model.yawDegrees.toFloat(),
            pitch = model.pitchDegrees.toFloat(),
            roll = model.rollDegrees.toFloat(),
            resetControls = true,
            gLoad = gLoad
        )
    }

    fun controlSurfaceSnapshot(): FixedWingControlSurfaceSnapshot? {
        if (lastServerTick == Long.MIN_VALUE) return null
        surfaceSnapshot?.let { return it }
        return FixedWingControlSurfaceSnapshot(
            lastServerTick,
            model.elevator.toFloat(),
            model.aileron.toFloat(),
            model.rudder.toFloat(),
            model.airbrake.toFloat(),
            model.throttle.toFloat(),
            model.afterburnerActive,
            model.wheelBrakeActive
        ).also { surfaceSnapshot = it }
    }

    fun stateSnapshot(): FixedWingFlightState {
        val referenceSpeed = model.speedMps / handling.simulationLengthScale
        val dynamicPressure = 0.5 * AIR_DENSITY_KG_PER_M3 * model.sampledDensityRatio * referenceSpeed * referenceSpeed
        val referenceForce = dynamicPressure * profile.referenceWingAreaM2
        val liftForce = model.liftAccelerationMps2 / handling.simulationLengthScale * profile.massKg
        val dragForce = model.dragAccelerationMps2 / handling.simulationLengthScale * profile.massKg

        return FixedWingFlightState(
            serverTick = if (lastServerTick == Long.MIN_VALUE) 0L else lastServerTick,
            speedMps = model.speedMps,
            angleOfAttackDegrees = model.angleOfAttackDegrees,
            throttle = model.throttle,
            afterburnerActive = model.afterburnerActive,
            stallActive = model.stallActive,
            bodyYawDegrees = model.yawDegrees,
            bodyPitchDegrees = model.pitchDegrees,
            bodyRollDegrees = model.rollDegrees,
            forwardVelocityMps = model.forwardVelocityMps,
            lateralVelocityMps = model.lateralVelocityMps,
            verticalVelocityMps = model.verticalVelocityMps,
            dynamicPressurePa = dynamicPressure,
            liftCoefficient = if (referenceForce > 1.0E-9) liftForce / referenceForce else 0.0,
            dragCoefficient = if (referenceForce > 1.0E-9) dragForce / referenceForce else 0.0,
            liftForceNewtons = liftForce,
            dragForceNewtons = dragForce,
            thrustForceNewtons = model.thrustAccelerationMps2 / handling.simulationLengthScale * profile.massKg,
            gravityAccelerationMps2 = handling.gravityMps2,
            controlEffectiveness = model.controlEffectiveness,
            stallSeverity = model.stallSeverity,
            yawRateDegPerSecond = model.yawRateDegreesPerSecond,
            pitchRateDegPerSecond = model.pitchRateDegreesPerSecond,
            rollRateDegPerSecond = model.rollRateDegreesPerSecond,
            profileId = profile.id,
            massKg = profile.massKg,
            maxStructuralSpeedMps = handling.maximumIndicatedSpeedMps,
            maxEngineSpeedMps = handling.maximumSpeedMps,
            stallSpeedMps = model.effectiveLiftReferenceSpeedMps,
            stallAoADegrees = handling.stallAngleDegrees,
            worldSpeedEnvelopeMps = handling.maximumSpeedMps,
            worldSpeedEnvelopeResponsePerSecond = 0.0,
            joystickSensitivity = handling.stickSensitivity,
            joystickDeadzone = handling.stickDeadzone,
            joystickSmoothingPerSecond = handling.stickResponsePerSecond,
            joystickReturnPerSecond = handling.automaticReturnPerSecond,
            quaternionX = model.quaternionX,
            quaternionY = model.quaternionY,
            quaternionZ = model.quaternionZ,
            quaternionW = model.quaternionW,
            virtualPitchTarget = model.virtualPitchTarget,
            virtualRollTarget = model.virtualRollTarget,
            airflowAuthority = model.airflowAuthority,
            sideslipDegrees = model.sideslipDegrees,
            signedLiftAccelerationMps2 = model.liftAccelerationMps2,
            dragAccelerationMps2 = model.dragAccelerationMps2,
            sideDragAccelerationMps2 = model.sideDragAccelerationMps2,
            overspeedDragAccelerationMps2 = model.overspeedDragAccelerationMps2,
            thrustAccelerationMps2 = model.thrustAccelerationMps2,
            preStepKineticEnergyPerKg = model.preStepKineticEnergyPerKg,
            postStepKineticEnergyPerKg = model.postStepKineticEnergyPerKg,
            stepThrustWorkPerKg = model.stepThrustWorkPerKg,
            stepGravityWorkPerKg = model.stepGravityWorkPerKg,
            stepDragWorkPerKg = model.stepDragWorkPerKg,
            stepSideWorkPerKg = model.stepSideWorkPerKg,
            stepLiftWorkPerKg = model.stepLiftWorkPerKg,
            stepGroundResistanceWorkPerKg = model.stepGroundResistanceWorkPerKg
        )
    }

    @JvmOverloads
    fun acceptPilotIntent(
        vehicle: VehicleEntity,
        controller: Player,
        controlEpoch: Long,
        sequence: Long,
        worldX: Double,
        worldY: Double,
        worldZ: Double,
        manualMask: Int,
        centerAim: Boolean,
        screenRollInput: Float? = null,
        firstPerson: Boolean = false,
        inversionRequested: Boolean = false
    ): Boolean {
        val directionSquared = worldX * worldX + worldY * worldY + worldZ * worldZ
        if (!directionSquared.isFinite() || directionSquared !in 0.998001..1.002001 || (manualMask and 15) != manualMask) {
            return false
        }
        if (screenRollInput != null && (!screenRollInput.isFinite() || screenRollInput !in -1.0f..1.0f)) {
            return false
        }
        if (inversionRequested && screenRollInput == null) return false

        if (vehicle.level().isClientSide ||
            controller.vehicle !== vehicle ||
            controller.level() !== vehicle.level() ||
            vehicle.getNthEntity(0) !== controller ||
            !controller.isAlive ||
            controller.isSpectator ||
            vehicle.isWreck
        ) {
            return false
        }
        if (synchronizePilot(vehicle) !== controller) return false

        val qx = model.quaternionX
        val qy = model.quaternionY
        val qz = model.quaternionZ
        val qw = model.quaternionW
        val accepted = pilotIntent.offer(
            controller.uuid,
            controlEpoch,
            sequence,
            vehicle.level().gameTime,
            if (centerAim) 2.0 * (qx * qz + qy * qw) else worldX,
            if (centerAim) 2.0 * (qy * qz - qx * qw) else worldY,
            if (centerAim) 1.0 - 2.0 * (qx * qx + qy * qy) else worldZ,
            manualMask,
            if (centerAim) null else screenRollInput,
            firstPerson,
            !centerAim && inversionRequested
        )
        if (accepted && centerAim) {
            mouseAim.resetGuidance()
        }
        return accepted
    }

    fun pilotIntentSnapshot(vehicle: VehicleEntity, controller: Player): FixedWingPilotIntentSnapshot? {
        if (vehicle.level().isClientSide ||
            controller.vehicle !== vehicle ||
            controller.level() !== vehicle.level() ||
            vehicle.getNthEntity(0) !== controller ||
            !controller.isAlive ||
            controller.isSpectator ||
            vehicle.isWreck
        ) {
            return null
        }
        return if (synchronizePilot(vehicle) !== controller) null else pilotIntent.snapshot(vehicle.level().gameTime)
    }

    private fun synchronizePilot(vehicle: VehicleEntity): Player? {
        if (!initialized) {
            resetFromPhysicalPose(vehicle)
        }
        val seatZero = vehicle.getNthEntity(0) as? Player
        val activePilot = seatZero?.takeIf {
            it.vehicle === vehicle && it.isAlive && !it.isSpectator && !vehicle.isWreck
        }
        if (activePilot?.uuid != controllerUuid) {
            model.resetControls(true)
            mouseAim.reset()
            afterburnerControl.reset()
            controllerUuid = activePilot?.uuid
            val qx = model.quaternionX
            val qy = model.quaternionY
            val qz = model.quaternionZ
            val qw = model.quaternionW
            pilotIntent.bind(
                controllerUuid,
                2.0 * (qx * qz + qy * qw),
                2.0 * (qy * qz - qx * qw),
                1.0 - 2.0 * (qx * qx + qy * qy)
            )
        }
        return activePilot
    }

    private fun storeLoad(vehicle: VehicleEntity): FixedWingStoreLoad {
        val revision = AircraftArmamentManager.weaponSelectionRevision(vehicle)
        val tick = vehicle.level().gameTime
        storeLoadCache?.let { cached ->
            if (storeLoadRevision == revision && tick - storeLoadTick < TICKS_PER_SECOND.toLong()) {
                return cached
            }
        }

        val load = runCatching {
            val effect = FixedWingArcade.storeEffect(profile.massKg, AircraftLoadoutLoad.of(vehicle))
            val drag = effect.parasiteDragPerMetre(handling.simulationLengthScale) / 1.7057934061994329
            FixedWingStoreLoad(
                effect.thrustScale.coerceIn(0.05, 1.0),
                effect.rollScale.coerceIn(0.05, 1.0),
                drag.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
            )
        }.getOrElse { FixedWingStoreLoad.CLEAN }

        storeLoadCache = load
        storeLoadRevision = revision
        storeLoadTick = tick
        return load
    }

    fun currentStoreLoad(): FixedWingStoreLoad = model.storeLoad

    private fun engineAvailability(vehicle: VehicleEntity): Double {
        if (vehicle.mainEngineDamaged || vehicle.subEngineDamaged) return 0.0
        val maximum = vehicle.engineMaxHealth
        val main = vehicle.mainEngineHealth
        val sub = vehicle.subEngineHealth
        return if (maximum.isFinite() && maximum > 0.0 && main.isFinite() && sub.isFinite()) {
            (min(main, sub) / maximum).coerceIn(0.0, 1.0)
        } else {
            0.0
        }
    }

    private fun resetFromPhysicalPose(vehicle: VehicleEntity) {
        sonicCrossing.reset()
        model.reset(vehicle.yRot.toDouble(), vehicle.xRot.toDouble(), vehicle.roll.toDouble())
        pilotIntent.clear()
        mouseAim.reset()
        afterburnerControl.reset()
        controllerUuid = null
        surfaceSnapshot = null
        initialized = true
        lastServerTick = Long.MIN_VALUE
    }

    internal fun groundGearSettleWeight(speedMps: Double): Double {
        return FixedWingGroundAttitude.settleWeight(
            speedMps,
            handling.takeoffHandling?.referenceSpeedMps ?: handling.liftReferenceSpeedMps
        )
    }

    internal fun acceptGroundPitch(pitchDegrees: Double) {
        model.acceptGroundPitch(pitchDegrees)
    }

    private fun groundPitchLimit(vehicle: VehicleEntity): Double {
        val terrain = vehicle.computed().aircraftTerrainContact
        if (terrain !== groundPitchSource) {
            groundPitchSource = terrain
            groundPitchLimit = terrain?.takeIf { it.valid() }?.groundPitchLimitDegrees()
                ?: FixedWingFlightModel.MAX_GROUND_PITCH_DEGREES
        }
        return groundPitchLimit
    }

    private fun attitudeDiscontinuous(input: VehicleFlightInputContext): Boolean {
        return VehicleFlightAttitude.separationDegrees(
            input.bodyYawDegrees.toFloat(),
            input.bodyPitchDegrees.toFloat(),
            input.bodyRollDegrees.toFloat(),
            model.yawDegrees.toFloat(),
            model.pitchDegrees.toFloat(),
            model.rollDegrees.toFloat()
        ) > 45.0
    }

    companion object {
        private const val TICKS_PER_SECOND = 20.0
        private const val AIR_DENSITY_KG_PER_M3 = 1.225
    }
}
