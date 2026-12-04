package com.atsuishio.superbwarfare.api.vehicle.flight

import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutLoad
import com.atsuishio.superbwarfare.config.server.VehicleConfig

object FixedWingArcade {
    data class Factors(
        val accelerationAssist: Double,
        val spoolMultiplier: Double,
        val inducedDragScale: Double,
        val turnLoadAssist: Double,
        val controlResponseMultiplier: Double,
        val pitchRateMultiplier: Double,
        val rollRateMultiplier: Double
    )

    var accelerationAssist: Double = 1.0
        private set
    var spoolMultiplier: Double = 1.0
        private set
    var inducedDragScale: Double = 1.0
        private set
    var turnLoadAssist: Double = 1.12
        private set
    var controlResponseMultiplier: Double = 1.0
        private set
    var pitchRateMultiplier: Double = 1.0
        private set
    var rollRateMultiplier: Double = 1.0
        private set

    val NEUTRAL = Factors(1.0, 1.0, 1.0, 1.12, 1.0, 1.0, 1.0)
    val ARCADE_DEFAULTS = Factors(1.5, 2.0, 0.8, 1.3, 1.35, 1.1, 1.1)

    var storeWeightScale: Double = 1.0
        private set

    const val STORE_WEIGHT_SCALE_DEFAULT = 0.5

    fun current(): Factors = Factors(
        accelerationAssist,
        spoolMultiplier,
        inducedDragScale,
        turnLoadAssist,
        controlResponseMultiplier,
        pitchRateMultiplier,
        rollRateMultiplier
    )

    @JvmStatic
    fun set(f: Factors) {
        accelerationAssist = f.accelerationAssist.takeIf { it.isFinite() }?.coerceIn(1.0, 6.0) ?: 1.0
        spoolMultiplier = f.spoolMultiplier.takeIf { it.isFinite() }?.coerceIn(0.25, 6.0) ?: 1.0
        inducedDragScale = f.inducedDragScale.takeIf { it.isFinite() }?.coerceIn(0.2, 2.0) ?: 1.0
        turnLoadAssist = f.turnLoadAssist.takeIf { it.isFinite() }?.coerceIn(1.0, 2.0) ?: 1.12
        controlResponseMultiplier = f.controlResponseMultiplier.takeIf { it.isFinite() }?.coerceIn(0.5, 3.0) ?: 1.0
        pitchRateMultiplier = f.pitchRateMultiplier.takeIf { it.isFinite() }?.coerceIn(0.5, 2.0) ?: 1.0
        rollRateMultiplier = f.rollRateMultiplier.takeIf { it.isFinite() }?.coerceIn(0.5, 2.0) ?: 1.0
    }

    @JvmStatic
    fun accelerationShare(speedMps: Double, softCapMps: Double): Double {
        if (accelerationAssist <= 1.0 || softCapMps <= 0.0 || !speedMps.isFinite()) return 1.0
        val remaining = (1.0 - speedMps / softCapMps).coerceIn(0.0, 1.0)
        return 1.0 + (accelerationAssist - 1.0) * remaining * remaining
    }

    @JvmStatic
    fun storeEffect(referenceMassKg: Double, load: AircraftLoadoutLoad.Load): AircraftLoadoutLoad.Effect {
        val k = storeWeightScale.takeIf { it.isFinite() }?.coerceIn(0.0, 1.0) ?: 1.0
        return AircraftLoadoutLoad.effect(
            referenceMassKg,
            load.copy(massKg = load.massKg * k, rollInertiaKgM2 = load.rollInertiaKgM2 * k)
        )
    }

    @JvmStatic
    fun sync() {
        runCatching {
            storeWeightScale = VehicleConfig.FLIGHT_STORE_WEIGHT_SCALE.get().toDouble().coerceIn(0.0, 1.0)
            set(
                Factors(
                    VehicleConfig.FLIGHT_ACCELERATION_ASSIST.get().toDouble(),
                    VehicleConfig.FLIGHT_SPOOL_MULTIPLIER.get().toDouble(),
                    VehicleConfig.FLIGHT_INDUCED_DRAG_SCALE.get().toDouble(),
                    VehicleConfig.FLIGHT_TURN_LOAD_ASSIST.get().toDouble(),
                    VehicleConfig.FLIGHT_CONTROL_RESPONSE_MULTIPLIER.get().toDouble(),
                    VehicleConfig.FLIGHT_PITCH_RATE_MULTIPLIER.get().toDouble(),
                    VehicleConfig.FLIGHT_ROLL_RATE_MULTIPLIER.get().toDouble()
                )
            )
        }
    }
}
