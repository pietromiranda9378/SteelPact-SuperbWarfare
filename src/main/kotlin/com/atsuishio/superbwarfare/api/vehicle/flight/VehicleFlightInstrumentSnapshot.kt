package com.atsuishio.superbwarfare.api.vehicle.flight

import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import kotlin.math.pow

data class VehicleFlightInstrumentSnapshot @JvmOverloads constructor(
    val sequence: Int,
    val serverTick: Long,
    val rotorLift: Double,
    val collective: Double,
    val thrust: Double,
    val throttle: Double,
    val motion: Vec3,
    val bodyYaw: Float,
    val bodyPitch: Float,
    val bodyRoll: Float,
    val motionIncludesGravity: Boolean,
    val controlSurfaces: FixedWingControlSurfaceSnapshot? = null,
    val fixedWingSignedLiftG: Double? = null,
) {
    init {
        require(fixedWingSignedLiftG == null || fixedWingSignedLiftG.isFinite()) { "lift load must be finite" }
    }

    fun isNewerThan(other: VehicleFlightInstrumentSnapshot): Boolean =
        sequence - other.sequence > 0 && serverTick >= other.serverTick

    fun encode(): String {
        require(!(fixedWingSignedLiftG != null && controlSurfaces == null)) {
            "Lift load requires fixed-wing controls"
        }
        val sb = StringBuilder(160)
        sb.append(sequence).append(';')
        sb.append(serverTick).append(';')
        sb.append(rotorLift).append(';')
        sb.append(collective).append(';')
        sb.append(thrust).append(';')
        sb.append(throttle).append(';')
        sb.append(motion.x).append(';')
        sb.append(motion.y).append(';')
        sb.append(motion.z).append(';')
        sb.append(bodyYaw).append(';')
        sb.append(bodyPitch).append(';')
        sb.append(bodyRoll).append(';')
        sb.append(if (motionIncludesGravity) 1 else 0)
        if (controlSurfaces != null) {
            require(controlSurfaces.serverTick == serverTick) { "Flight controls must share the body tick" }
            val schema = when {
                controlSurfaces.wheelBrakeActive -> WHEEL_BRAKE_SCHEMA
                fixedWingSignedLiftG != null -> FIXED_WING_INSTRUMENT_SCHEMA
                else -> CONTROL_SURFACE_SCHEMA
            }
            sb.append(';').append(schema)
            sb.append(';').append(controlSurfaces.elevator)
            sb.append(';').append(controlSurfaces.aileron)
            sb.append(';').append(controlSurfaces.rudder)
            sb.append(';').append(controlSurfaces.airbrake)
            sb.append(';').append(controlSurfaces.throttle)
            sb.append(';').append(if (controlSurfaces.afterburnerActive) 1 else 0)
            if (schema == WHEEL_BRAKE_SCHEMA) {
                sb.append(';').append(fixedWingSignedLiftG?.toString() ?: "")
                sb.append(';').append(if (controlSurfaces.wheelBrakeActive) 1 else 0)
            } else if (fixedWingSignedLiftG != null) {
                sb.append(';').append(fixedWingSignedLiftG)
            }
        }
        return sb.toString()
    }

    companion object {
        private const val CONTROL_SURFACE_SCHEMA = 1
        private const val FIXED_WING_INSTRUMENT_SCHEMA = 2
        private const val WHEEL_BRAKE_SCHEMA = 3
        private const val MAX_PAYLOAD_CHARS = 512

        @JvmField
        val EMPTY: VehicleFlightInstrumentSnapshot = VehicleFlightInstrumentSnapshot(
            sequence = 0,
            serverTick = 0L,
            rotorLift = 0.0,
            collective = 0.0,
            thrust = 0.0,
            throttle = 0.0,
            motion = Vec3.ZERO,
            bodyYaw = 0.0F,
            bodyPitch = 0.0F,
            bodyRoll = 0.0F,
            motionIncludesGravity = true,
        )

        @JvmOverloads
        fun fromResult(
            sequence: Int,
            serverTick: Long,
            result: VehicleFlightTickResult,
            controlSurfaces: FixedWingControlSurfaceSnapshot? = null,
        ): VehicleFlightInstrumentSnapshot {
            val acceptedControls = controlSurfaces?.takeIf { it.serverTick == serverTick }
            val signedLiftG = result.fixedWingSignedLiftG?.takeIf { acceptedControls != null }
            return VehicleFlightInstrumentSnapshot(
                sequence = sequence,
                serverTick = serverTick,
                rotorLift = result.rotorLift,
                collective = result.collective,
                thrust = result.thrust,
                throttle = result.throttle,
                motion = result.motion,
                bodyYaw = result.bodyYaw,
                bodyPitch = result.bodyPitch,
                bodyRoll = result.bodyRoll,
                motionIncludesGravity = result.motionIncludesGravity,
                controlSurfaces = acceptedControls,
                fixedWingSignedLiftG = signedLiftG,
            )
        }

        fun decode(payload: String?): VehicleFlightInstrumentSnapshot? {
            if (payload == null || payload.isBlank() || payload.length > MAX_PAYLOAD_CHARS) {
                return null
            }
            var pos = 0
            val sequenceEnd = fieldEnd(payload, pos, true)
            if (sequenceEnd < 0) return null
            val sequenceLong = parseLong(payload, pos, sequenceEnd) ?: return null
            if (sequenceLong !in Int.MIN_VALUE..Int.MAX_VALUE) return null

            pos = sequenceEnd + 1
            val serverTickEnd = fieldEnd(payload, pos, true)
            if (serverTickEnd < 0) return null
            val serverTick = parseLong(payload, pos, serverTickEnd) ?: return null
            if (serverTick < 0L) return null

            pos = serverTickEnd + 1
            val rotorLiftEnd = fieldEnd(payload, pos, true)
            if (rotorLiftEnd < 0) return null
            val rotorLift = parseDouble(payload, pos, rotorLiftEnd) ?: return null

            pos = rotorLiftEnd + 1
            val collectiveEnd = fieldEnd(payload, pos, true)
            if (collectiveEnd < 0) return null
            val collective = parseDouble(payload, pos, collectiveEnd) ?: return null

            pos = collectiveEnd + 1
            val thrustEnd = fieldEnd(payload, pos, true)
            if (thrustEnd < 0) return null
            val thrust = parseDouble(payload, pos, thrustEnd) ?: return null

            pos = thrustEnd + 1
            val throttleEnd = fieldEnd(payload, pos, true)
            if (throttleEnd < 0) return null
            val throttle = parseDouble(payload, pos, throttleEnd) ?: return null

            pos = throttleEnd + 1
            val motionXEnd = fieldEnd(payload, pos, true)
            if (motionXEnd < 0) return null
            val motionX = parseDouble(payload, pos, motionXEnd) ?: return null

            pos = motionXEnd + 1
            val motionYEnd = fieldEnd(payload, pos, true)
            if (motionYEnd < 0) return null
            val motionY = parseDouble(payload, pos, motionYEnd) ?: return null

            pos = motionYEnd + 1
            val motionZEnd = fieldEnd(payload, pos, true)
            if (motionZEnd < 0) return null
            val motionZ = parseDouble(payload, pos, motionZEnd) ?: return null

            pos = motionZEnd + 1
            val bodyYawEnd = fieldEnd(payload, pos, true)
            if (bodyYawEnd < 0) return null
            val bodyYaw = parseDouble(payload, pos, bodyYawEnd)?.toFloat() ?: return null

            pos = bodyYawEnd + 1
            val bodyPitchEnd = fieldEnd(payload, pos, true)
            if (bodyPitchEnd < 0) return null
            val bodyPitch = parseDouble(payload, pos, bodyPitchEnd)?.toFloat() ?: return null

            pos = bodyPitchEnd + 1
            val bodyRollEnd = fieldEnd(payload, pos, true)
            if (bodyRollEnd < 0) return null
            val bodyRoll = parseDouble(payload, pos, bodyRollEnd)?.toFloat() ?: return null

            val extensionStart = payload.indexOf(';', bodyRollEnd + 1)
            val motionIncludesGravity = parseFlag(
                payload,
                bodyRollEnd + 1,
                if (extensionStart < 0) payload.length else extensionStart,
            ) ?: return null

            var controlSurfaces: FixedWingControlSurfaceSnapshot? = null
            var fixedWingSignedLiftG: Double? = null

            if (extensionStart >= 0) {
                pos = extensionStart + 1
                val schemaEnd = fieldEnd(payload, pos, true)
                if (schemaEnd < 0) return null
                val schema = parseLong(payload, pos, schemaEnd) ?: return null
                if (schema != CONTROL_SURFACE_SCHEMA.toLong() && schema != FIXED_WING_INSTRUMENT_SCHEMA.toLong() && schema != WHEEL_BRAKE_SCHEMA.toLong()) {
                    return null
                }

                pos = schemaEnd + 1
                val elevatorEnd = fieldEnd(payload, pos, true)
                if (elevatorEnd < 0) return null
                val elevator = parseControl(payload, pos, elevatorEnd, -1.0) ?: return null

                pos = elevatorEnd + 1
                val aileronEnd = fieldEnd(payload, pos, true)
                if (aileronEnd < 0) return null
                val aileron = parseControl(payload, pos, aileronEnd, -1.0) ?: return null

                pos = aileronEnd + 1
                val rudderEnd = fieldEnd(payload, pos, true)
                if (rudderEnd < 0) return null
                val rudder = parseControl(payload, pos, rudderEnd, -1.0) ?: return null

                pos = rudderEnd + 1
                val airbrakeEnd = fieldEnd(payload, pos, true)
                if (airbrakeEnd < 0) return null
                val airbrake = parseControl(payload, pos, airbrakeEnd, 0.0) ?: return null

                pos = airbrakeEnd + 1
                val throttleControlEnd = fieldEnd(payload, pos, true)
                if (throttleControlEnd < 0) return null
                val throttleControl = parseControl(payload, pos, throttleControlEnd, 0.0) ?: return null

                pos = throttleControlEnd + 1
                val brakingSchema = schema == WHEEL_BRAKE_SCHEMA.toLong()
                val extended = schema >= FIXED_WING_INSTRUMENT_SCHEMA.toLong()
                val afterburnerEnd = fieldEnd(payload, pos, extended)
                if (afterburnerEnd < 0) return null
                val afterburner = parseFlag(payload, pos, afterburnerEnd) ?: return null

                var wheelBrakeActive = false
                if (extended) {
                    pos = afterburnerEnd + 1
                    val loadEnd = fieldEnd(payload, pos, brakingSchema)
                    if (loadEnd < 0) return null
                    if (loadEnd != pos || !brakingSchema) {
                        fixedWingSignedLiftG = parseDouble(payload, pos, loadEnd) ?: return null
                    }
                    if (brakingSchema) {
                        pos = loadEnd + 1
                        val brakeEnd = fieldEnd(payload, pos, false)
                        if (brakeEnd != payload.length) return null
                        wheelBrakeActive = parseFlag(payload, pos, brakeEnd) ?: return null
                    } else if (loadEnd != payload.length) {
                        return null
                    }
                } else if (afterburnerEnd != payload.length) {
                    return null
                }

                controlSurfaces = FixedWingControlSurfaceSnapshot(
                    serverTick = serverTick,
                    elevator = elevator,
                    aileron = aileron,
                    rudder = rudder,
                    airbrake = airbrake,
                    throttle = throttleControl,
                    afterburnerActive = afterburner,
                    wheelBrakeActive = wheelBrakeActive,
                )
            }

            val snapshot = VehicleFlightInstrumentSnapshot(
                sequence = sequenceLong.toInt(),
                serverTick = serverTick,
                rotorLift = rotorLift,
                collective = collective,
                thrust = thrust,
                throttle = throttle,
                motion = Vec3(motionX, motionY, motionZ),
                bodyYaw = bodyYaw,
                bodyPitch = bodyPitch,
                bodyRoll = bodyRoll,
                motionIncludesGravity = motionIncludesGravity,
                controlSurfaces = controlSurfaces,
                fixedWingSignedLiftG = fixedWingSignedLiftG,
            )
            return snapshot.takeIf {
                it.rotorLift.isFinite() &&
                    it.collective.isFinite() &&
                    it.thrust.isFinite() &&
                    it.throttle.isFinite() &&
                    it.motion.x.isFinite() &&
                    it.motion.y.isFinite() &&
                    it.motion.z.isFinite() &&
                    it.bodyYaw.isFinite() &&
                    it.bodyPitch.isFinite() &&
                    it.bodyRoll.isFinite()
            }
        }

        private fun parseFlag(payload: String, start: Int, end: Int): Boolean? {
            if (end != start + 1) return null
            return when (payload[start]) {
                '1' -> true
                '0' -> false
                else -> null
            }
        }

        private fun parseControl(payload: String, start: Int, end: Int, minimum: Double): Float? =
            parseDouble(payload, start, end)?.takeIf { it in minimum..1.0 }?.toFloat()

        private fun fieldEnd(payload: String, start: Int, delimited: Boolean): Int {
            if (start < 0 || start > payload.length) return -1
            val end = payload.indexOf(';', start)
            return if (delimited) end else if (end < 0) payload.length else -1
        }

        private fun parseLong(payload: String, start: Int, end: Int): Long? {
            if (start >= end) return null
            var index = start
            var negative = false
            when (payload[start]) {
                '-' -> {
                    negative = true
                    index = start + 1
                }
                '+' -> index = start + 1
            }
            if (index >= end) return null
            var result = 0L
            val limit = if (negative) Long.MIN_VALUE else -Long.MAX_VALUE
            val multMin = limit / 10L
            while (index < end) {
                val digit = payload[index] - '0'
                if (digit !in 0..9 || result < multMin) return null
                val next = result * 10L
                if (next < limit + digit) return null
                result = next - digit
                index++
            }
            return if (negative) result else -result
        }

        private fun parseDouble(payload: String, start: Int, end: Int): Double? {
            if (start >= end) return null
            var index = start
            var sign = 1.0
            when (payload[start]) {
                '-' -> {
                    sign = -1.0
                    index = start + 1
                }
                '+' -> index = start + 1
            }
            if (index >= end) return null
            var value = 0.0
            var digits = 0
            while (index < end) {
                val c = payload[index]
                if (c !in '0'..'9') break
                value = value * 10.0 + (c - '0')
                digits++
                index++
            }
            if (index < end && payload[index] == '.') {
                index++
                var scale = 0.1
                while (index < end) {
                    val c = payload[index]
                    if (c !in '0'..'9') break
                    value += (c - '0') * scale
                    scale *= 0.1
                    digits++
                    index++
                }
            }
            if (digits == 0) return null
            if (index < end && (payload[index] == 'e' || payload[index] == 'E')) {
                index++
                var expNegative = false
                if (index < end && (payload[index] == '-' || payload[index] == '+')) {
                    expNegative = payload[index] == '-'
                    index++
                }
                if (index >= end) return null
                var exponent = 0
                while (index < end) {
                    val c = payload[index]
                    if (c !in '0'..'9') break
                    exponent = exponent * 10 + (c - '0')
                    if (exponent > 1024) return null
                    index++
                }
                if (expNegative) exponent = -exponent
                value *= 10.0.pow(exponent)
            }
            if (index != end) return null
            return (sign * value).takeIf { it.isFinite() }
        }

        fun interpolate(
            previous: VehicleFlightInstrumentSnapshot,
            current: VehicleFlightInstrumentSnapshot,
            alpha: Float,
        ): VehicleFlightInstrumentSnapshot {
            if (!alpha.isFinite()) {
                return current.copy()
            }
            val t = Mth.clamp(alpha, 0.0F, 1.0F).toDouble()
            if (t >= 1.0) {
                return current
            }
            val previousLiftG = previous.fixedWingSignedLiftG
            val currentLiftG = current.fixedWingSignedLiftG
            val liftG = if (previousLiftG != null && currentLiftG != null) {
                ((1.0 - t) * previousLiftG + t * currentLiftG).takeIf { it.isFinite() }
            } else {
                null
            }
            val attitude = if (previous.controlSurfaces != null && current.controlSurfaces != null) {
                VehicleFlightAttitude.interpolate(
                    previous.bodyYaw,
                    previous.bodyPitch,
                    previous.bodyRoll,
                    current.bodyYaw,
                    current.bodyPitch,
                    current.bodyRoll,
                    t.toFloat(),
                )
            } else {
                null
            }
            return VehicleFlightInstrumentSnapshot(
                sequence = current.sequence,
                serverTick = current.serverTick,
                rotorLift = Mth.lerp(t, previous.rotorLift, current.rotorLift),
                collective = Mth.lerp(t, previous.collective, current.collective),
                thrust = Mth.lerp(t, previous.thrust, current.thrust),
                throttle = Mth.lerp(t, previous.throttle, current.throttle),
                motion = Vec3(
                    Mth.lerp(t, previous.motion.x, current.motion.x),
                    Mth.lerp(t, previous.motion.y, current.motion.y),
                    Mth.lerp(t, previous.motion.z, current.motion.z),
                ),
                bodyYaw = attitude?.yaw ?: Mth.rotLerp(t.toFloat(), previous.bodyYaw, current.bodyYaw),
                bodyPitch = attitude?.pitch ?: Mth.rotLerp(t.toFloat(), previous.bodyPitch, current.bodyPitch),
                bodyRoll = attitude?.roll ?: Mth.rotLerp(t.toFloat(), previous.bodyRoll, current.bodyRoll),
                motionIncludesGravity = current.motionIncludesGravity,
                controlSurfaces = interpolateControlSurfaces(previous.controlSurfaces, current.controlSurfaces, t),
                fixedWingSignedLiftG = liftG,
            )
        }

        private fun interpolateControlSurfaces(
            previous: FixedWingControlSurfaceSnapshot?,
            current: FixedWingControlSurfaceSnapshot?,
            alpha: Double,
        ): FixedWingControlSurfaceSnapshot? {
            if (current == null || previous == null) {
                return current
            }
            return FixedWingControlSurfaceSnapshot(
                serverTick = current.serverTick,
                elevator = Mth.lerp(alpha, previous.elevator.toDouble(), current.elevator.toDouble()).toFloat(),
                aileron = Mth.lerp(alpha, previous.aileron.toDouble(), current.aileron.toDouble()).toFloat(),
                rudder = Mth.lerp(alpha, previous.rudder.toDouble(), current.rudder.toDouble()).toFloat(),
                airbrake = Mth.lerp(alpha, previous.airbrake.toDouble(), current.airbrake.toDouble()).toFloat(),
                throttle = Mth.lerp(alpha, previous.throttle.toDouble(), current.throttle.toDouble()).toFloat(),
                afterburnerActive = current.afterburnerActive,
                wheelBrakeActive = current.wheelBrakeActive,
            )
        }
    }
}
