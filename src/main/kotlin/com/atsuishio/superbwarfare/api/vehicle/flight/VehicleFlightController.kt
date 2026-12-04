package com.atsuishio.superbwarfare.api.vehicle.flight

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.diagnostics.AamTestTargets
import com.atsuishio.superbwarfare.diagnostics.WarDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import kotlin.math.roundToLong

class VehicleFlightController(private val vehicle: VehicleEntity) {
    private val wreckStrategy: AircraftWreckFlightStrategy = AircraftWreckFlightStrategy()
    private var activeStrategy: VehicleFlightStrategy? = null
    private var sequence: Int = 0
    private var payload: String = ""
    private var previous: VehicleFlightInstrumentSnapshot = VehicleFlightInstrumentSnapshot.EMPTY
    private var current: VehicleFlightInstrumentSnapshot = VehicleFlightInstrumentSnapshot.EMPTY
    private var hasSnapshot: Boolean = false
    private var acceptedClientSequence: Int? = null
    private var acceptedClientServerTick: Long = -1L
    private var clientUpdateTick: Int = Int.MIN_VALUE
    private var clientPositionInterpolationTicks: Int = 1
    private var deliveredClientSequence: Int? = null
    private var interpolatedTick: Int = Int.MIN_VALUE
    private var interpolatedPartialBits: Int = 0
    private var interpolatedPreviousSequence: Int = 0
    private var interpolatedCurrentSequence: Int = 0
    private var interpolatedDurationTicks: Int = 1
    private var interpolated: VehicleFlightInstrumentSnapshot = VehicleFlightInstrumentSnapshot.EMPTY

    var motionIncludesGravityThisTick: Boolean = false
        private set

    var strategyOwnsAttitudeThisTick: Boolean = false
        private set

    fun beginTick() {
        motionIncludesGravityThisTick = false
        strategyOwnsAttitudeThisTick = false
    }

    fun apply(strategy: VehicleFlightStrategy?): Boolean {
        val next = if (
            (vehicle.isWreck && (vehicle.vehicleType == VehicleType.AIRPLANE || vehicle.vehicleType == VehicleType.HELICOPTER)) ||
                AircraftWreckBreakup.mask(vehicle) != 0
        ) {
            wreckStrategy
        } else {
            AamTestTargets.flightStrategy(vehicle) ?: WarDiagnostics.flightStrategy(vehicle) ?: strategy
        }

        transition(next)
        val selected = activeStrategy ?: return false
        strategyOwnsAttitudeThisTick = true

        if (vehicle.level().isClientSide) {
            consumeClient(vehicle.readVehicleFlightInstrumentPayload())
            val snapshot = interpolateClientSnapshot(0.0F, clientPositionInterpolationTicks)
            motionIncludesGravityThisTick = snapshot.motionIncludesGravity
            if (hasSnapshot) {
                vehicle.applyVehicleFlightMotion(snapshot.motion, true)
                vehicle.applyVehicleFlightAttitude(snapshot.bodyYaw, snapshot.bodyPitch, snapshot.bodyRoll)
                deliverClientSnapshot(selected)
            }
            return true
        }

        selected.prepareServer(vehicle)
        val result = selected.tickServer(vehicle, vehicle.createVehicleFlightInputContext())
        motionIncludesGravityThisTick = result.motionIncludesGravity
        vehicle.applyVehicleFlightMotion(result.motion, false)
        vehicle.applyVehicleFlightAttitude(result.bodyYaw, result.bodyPitch, result.bodyRoll)
        val serverTick = vehicle.level().gameTime
        val controlSurfaces = (selected as? FixedWingFlightStrategy)?.controlSurfaceSnapshot()?.takeIf { it.serverTick == serverTick }
        if (!hasPublishableChange(result, controlSurfaces)) {
            return true
        }
        sequence++
        previous = current
        current = VehicleFlightInstrumentSnapshot.fromResult(sequence, serverTick, result, controlSurfaces)
        hasSnapshot = true
        payload = current.encode()
        vehicle.publishVehicleFlightInstrumentPayload(payload)
        return true
    }

    fun snapshot(partialTicks: Float): VehicleFlightInstrumentSnapshot {
        if (!vehicle.level().isClientSide) {
            return current
        }
        consumeClient(vehicle.readVehicleFlightInstrumentPayload())
        return interpolateClientSnapshot(partialTicks, 1)
    }

    fun acceptGroundContactPitch(pitch: Float) {
        if (vehicle.level().isClientSide || !hasSnapshot) {
            return
        }
        val strategy = activeStrategy ?: return
        (strategy as? FixedWingFlightStrategy)?.acceptGroundPitch(pitch.toDouble())
        sequence++
        val serverTick = vehicle.level().gameTime
        val controlSurfaces = (strategy as? FixedWingFlightStrategy)?.controlSurfaceSnapshot()?.takeIf { it.serverTick == serverTick }
        current = current.copy(
            sequence = sequence,
            serverTick = serverTick,
            motion = vehicle.deltaMovement,
            bodyPitch = pitch,
            controlSurfaces = controlSurfaces,
            fixedWingSignedLiftG = if (controlSurfaces != null) current.fixedWingSignedLiftG else null,
        )
        payload = current.encode()
        vehicle.publishVehicleFlightInstrumentPayload(payload)
    }

    fun presentationSnapshot(partialTicks: Float): VehicleFlightInstrumentSnapshot {
        if (!vehicle.level().isClientSide) {
            return current
        }
        consumeClient(vehicle.readVehicleFlightInstrumentPayload())
        return interpolateClientSnapshot(partialTicks - 1.0F, clientPositionInterpolationTicks)
    }

    fun controlSurfacePresentationSnapshot(partialTicks: Float): FixedWingControlSurfaceSnapshot? {
        if (!partialTicks.isFinite() || vehicle.resolveVehicleFlightStrategy() !is FixedWingFlightStrategy) {
            return null
        }
        return presentationSnapshot(partialTicks).controlSurfaces
    }

    private fun interpolateClientSnapshot(partialTicks: Float, durationTicks: Int): VehicleFlightInstrumentSnapshot {
        if (!partialTicks.isFinite()) {
            return current.copy()
        }
        if (previous.sequence == current.sequence) {
            return current
        }
        val duration = durationTicks.coerceAtLeast(1)
        val partialBits = partialTicks.toRawBits()
        if (
            interpolatedTick == vehicle.tickCount &&
                interpolatedPartialBits == partialBits &&
                interpolatedPreviousSequence == previous.sequence &&
                interpolatedCurrentSequence == current.sequence &&
                interpolatedDurationTicks == duration
        ) {
            return interpolated
        }
        interpolated = VehicleFlightInstrumentSnapshot.interpolate(
            previous,
            current,
            ((vehicle.tickCount - clientUpdateTick).toFloat() + partialTicks) / duration.toFloat(),
        )
        interpolatedTick = vehicle.tickCount
        interpolatedPartialBits = partialBits
        interpolatedPreviousSequence = previous.sequence
        interpolatedCurrentSequence = current.sequence
        interpolatedDurationTicks = duration
        return interpolated
    }

    fun beginClientPositionInterpolation(interpolationTicks: Int) {
        if (vehicle.level().isClientSide) {
            clientPositionInterpolationTicks = interpolationTicks.coerceAtLeast(1)
            interpolatedTick = Int.MIN_VALUE
        }
    }

    private fun hasPublishableChange(result: VehicleFlightTickResult, controlSurfaces: FixedWingControlSurfaceSnapshot?): Boolean {
        if (!hasSnapshot) {
            return true
        }
        val liftG = result.fixedWingSignedLiftG?.takeIf { controlSurfaces != null }
        return current.fixedWingSignedLiftG != liftG ||
            !sameControlSurfaces(current.controlSurfaces, controlSurfaces) ||
            quantize(current.rotorLift, 1000) != quantize(result.rotorLift, 1000) ||
            quantize(current.collective, 1000) != quantize(result.collective, 1000) ||
            quantize(current.thrust, 1000) != quantize(result.thrust, 1000) ||
            quantize(current.throttle, 1000) != quantize(result.throttle, 1000) ||
            quantize(current.motion.x, 10000) != quantize(result.motion.x, 10000) ||
            quantize(current.motion.y, 10000) != quantize(result.motion.y, 10000) ||
            quantize(current.motion.z, 10000) != quantize(result.motion.z, 10000) ||
            quantize(current.bodyYaw.toDouble(), 1000) != quantize(result.bodyYaw.toDouble(), 1000) ||
            quantize(current.bodyPitch.toDouble(), 1000) != quantize(result.bodyPitch.toDouble(), 1000) ||
            quantize(current.bodyRoll.toDouble(), 1000) != quantize(result.bodyRoll.toDouble(), 1000) ||
            current.motionIncludesGravity != result.motionIncludesGravity
    }

    private fun sameControlSurfaces(previous: FixedWingControlSurfaceSnapshot?, next: FixedWingControlSurfaceSnapshot?): Boolean {
        if (previous == null || next == null) {
            return previous === next
        }
        return previous.elevator == next.elevator &&
            previous.aileron == next.aileron &&
            previous.rudder == next.rudder &&
            previous.airbrake == next.airbrake &&
            previous.throttle == next.throttle &&
            previous.afterburnerActive == next.afterburnerActive &&
            previous.wheelBrakeActive == next.wheelBrakeActive
    }

    private fun quantize(value: Double, scale: Int): Long = (value * scale.toDouble()).roundToLong()

    fun hasClientInstrumentSnapshot(): Boolean {
        if (!vehicle.level().isClientSide) {
            return false
        }
        consumeClient(vehicle.readVehicleFlightInstrumentPayload())
        return hasSnapshot
    }

    fun consumeClient(incomingPayload: String?) {
        if (!vehicle.level().isClientSide) {
            return
        }
        val raw = incomingPayload ?: ""
        if (raw == payload) {
            return
        }
        payload = raw
        if (raw.isBlank()) {
            clearSnapshots()
            return
        }
        val incoming = VehicleFlightInstrumentSnapshot.decode(raw)
        if (incoming == null) {
            previous = previous.copy()
            current = current.copy()
            interpolatedTick = Int.MIN_VALUE
            return
        }
        val acceptedSeq = acceptedClientSequence
        if (acceptedSeq != null && (incoming.sequence - acceptedSeq <= 0 || incoming.serverTick < acceptedClientServerTick)) {
            return
        }
        if (!hasSnapshot) {
            previous = incoming
            current = incoming
        } else {
            if (!incoming.isNewerThan(current)) {
                return
            }
            previous = interpolateClientSnapshot(0.0F, clientPositionInterpolationTicks)
            current = incoming
        }
        hasSnapshot = true
        acceptedClientSequence = incoming.sequence
        acceptedClientServerTick = incoming.serverTick
        clientUpdateTick = vehicle.tickCount
        interpolatedTick = Int.MIN_VALUE
    }

    fun close() {
        transition(null)
        clearSnapshots()
    }

    private fun transition(next: VehicleFlightStrategy?) {
        if (activeStrategy == next) {
            return
        }
        val replacingStrategy = activeStrategy != null
        activeStrategy?.onDeactivated(vehicle)
        activeStrategy = next
        deliveredClientSequence = null
        if (replacingStrategy) {
            clearSnapshots()
        }
        next?.onActivated(vehicle)
        if (next == null && !vehicle.level().isClientSide && payload.isNotEmpty()) {
            payload = ""
            clearSnapshots()
            vehicle.publishVehicleFlightInstrumentPayload("")
        }
    }

    private fun clearSnapshots() {
        previous = VehicleFlightInstrumentSnapshot.EMPTY
        current = VehicleFlightInstrumentSnapshot.EMPTY
        hasSnapshot = false
        clientUpdateTick = Int.MIN_VALUE
        clientPositionInterpolationTicks = 1
        deliveredClientSequence = null
        interpolatedTick = Int.MIN_VALUE
    }

    private fun deliverClientSnapshot(strategy: VehicleFlightStrategy) {
        if (!hasSnapshot) {
            return
        }
        if (deliveredClientSequence == current.sequence) {
            return
        }
        strategy.onClientInstrumentSnapshot(vehicle, current)
        deliveredClientSequence = current.sequence
    }
}
