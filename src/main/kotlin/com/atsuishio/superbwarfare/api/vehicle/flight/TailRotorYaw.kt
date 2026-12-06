package com.atsuishio.superbwarfare.api.vehicle.flight

import kotlin.math.abs

class TailRotorYaw(val spec: Spec) {
    var pedal: Double = 0.0
        private set

    var rate: Double = 0.0
        private set

    fun reset() {
        pedal = 0.0
        rate = 0.0
    }

    fun thrust(air: Air): Double {
        val rotor = air.rotor.coerceIn(0.0, 1.0)
        return spec.fullPedalAccelDps2 * air.tailAuthority.coerceIn(0.0, 1.0) * rotor * rotor * (if (air.onGround) GROUND_SHARE else 1.0)
    }

    fun damping(air: Air): Double {
        val base = spec.fullPedalAccelDps2 / spec.fullPedalRateDps
        val fin = air.speedFade.coerceIn(0.0, 1.0) * (1.0 / spec.atSpeedRateShare - 1.0)
        return base * (maxOf(air.rotor.coerceIn(0.0, 1.0), FUSELAGE_DAMPING_FLOOR) + fin)
    }

    fun aerodynamic(air: Air): Double =
        WEATHERCOCK_SHARE_PER_DEGREE * spec.fullPedalAccelDps2 * air.speedFade.coerceIn(0.0, 1.0) * air.slipDegrees.coerceIn(-90.0, 90.0) +
            spec.torqueSense * TORQUE_COUPLING_SHARE * spec.fullPedalAccelDps2 * air.liftDelta

    fun step(command: Double, air: Air, dtSeconds: Double): Double {
        require(command.isFinite()) { "Tail rotor: pedal command $command is not a number" }
        require(dtSeconds.isFinite() && dtSeconds > 0.0) { "Tail rotor: time step $dtSeconds" }
        val bad = air.invalid()
        require(bad == null) { "Tail rotor: $bad is not a number" }
        val target = command.coerceIn(-1.0, 1.0)
        val maxStep = PEDAL_TRAVEL_PER_SECOND * dtSeconds
        pedal += (target - pedal).coerceIn(-maxStep, maxStep)
        rate += (thrust(air) * pedal - damping(air) * rate + aerodynamic(air)) * dtSeconds
        if (abs(rate) < SETTLED_DPS) {
            rate = 0.0
        }
        return rate
    }

    fun assistCommand(targetRateDps: Double, air: Air): Double {
        require(targetRateDps.isFinite()) { "Tail rotor: assist target $targetRateDps is not a number" }
        val bad = air.invalid()
        require(bad == null) { "Tail rotor: $bad is not a number" }
        val availableThrust = thrust(air)
        if (availableThrust <= 1.0E-9) {
            return 0.0
        }
        return ((ASSIST_RATE_GAIN * (targetRateDps - rate) + damping(air) * rate - aerodynamic(air)) / availableThrust).coerceIn(-1.0, 1.0)
    }

    data class Air(
        val rotor: Double,
        val tailAuthority: Double,
        val onGround: Boolean,
        val speedFade: Double,
        val slipDegrees: Double,
        val liftDelta: Double,
    ) {
        fun invalid(): String? = HelicopterWtFaultLog.notNumber(
            "rotor" to rotor,
            "tailAuthority" to tailAuthority,
            "speedFade" to speedFade,
            "slipDegrees" to slipDegrees,
            "liftDelta" to liftDelta,
        )
    }

    data class Spec(
        val fullPedalAccelDps2: Double,
        val fullPedalRateDps: Double,
        val atSpeedRateShare: Double,
        val torqueSense: Int,
    ) {
        init {
            require(fullPedalAccelDps2.isFinite() && fullPedalAccelDps2 > 0.0) {
                "Tail rotor: fullPedalAccelDps2 $fullPedalAccelDps2 is not above 0"
            }
            require(fullPedalRateDps.isFinite() && fullPedalRateDps > 0.0) {
                "Tail rotor: fullPedalRateDps $fullPedalRateDps is not above 0"
            }
            require(atSpeedRateShare.isFinite() && atSpeedRateShare > 0.0 && atSpeedRateShare <= 1.0) {
                "Tail rotor: atSpeedRateShare $atSpeedRateShare is outside (0, 1]"
            }
            require(torqueSense in -1..1) {
                "Tail rotor: torqueSense $torqueSense is outside -1..1"
            }
        }
    }

    companion object {
        const val PEDAL_TRAVEL_PER_SECOND: Double = 8.0
        const val GROUND_SHARE: Double = 0.15
        const val FUSELAGE_DAMPING_FLOOR: Double = 0.1
        const val WEATHERCOCK_SHARE_PER_DEGREE: Double = 0.03
        const val TORQUE_COUPLING_SHARE: Double = 0.4
        const val ASSIST_RATE_GAIN: Double = 10.0
        const val SETTLED_DPS: Double = 1.0E-4
    }
}
