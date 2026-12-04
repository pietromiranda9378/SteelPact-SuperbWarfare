package com.atsuishio.superbwarfare.api.vehicle.flight

import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections
import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity

data class FixedWingSurfaceDamage(
    val leftAileronDead: Boolean = false,
    val rightAileronDead: Boolean = false,
    val leftWingGone: Boolean = false,
    val rightWingGone: Boolean = false,
    val sectionRollAuthority: Double = 1.0,
    val sectionRollBias: Double = 0.0,
    val pitchAuthority: Double = 1.0,
    val yawAuthority: Double = 1.0,
    val yawBiasDegreesPerSecond: Double = 0.0,
    val elevatorRollCoupling: Double = 0.0,
    val thrustCap: Double = 1.0,
    val afterburnerEfficiency: Double = 1.0,
) {
    val rollAuthority: Double
        get() =
            sectionRollAuthority *
                (if (!leftAileronDead && !leftWingGone) 1.0 else 0.5) *
                (if (!rightAileronDead && !rightWingGone) 1.0 else 0.5)

    val rollBiasDegreesPerSecond: Double
        get() =
            sectionRollBias +
                ((if (leftWingGone) 1 else 0) - (if (rightWingGone) 1 else 0)) * 55.0 +
                ((if (leftAileronDead) 1 else 0) - (if (rightAileronDead) 1 else 0)) * 1.5

    fun thrustFraction(throttle: Double): Double =
        if (thrustCap < 1.0 && throttle > 0.0) minOf(throttle, thrustCap) / throttle else 1.0

    companion object {
        const val AILERON_DEAD_FRACTION: Double = 0.25
        const val WING_LOSS_ROLL_DEGREES_PER_SECOND: Double = 55.0

        val INTACT: FixedWingSurfaceDamage = FixedWingSurfaceDamage()

        fun from(vehicle: VehicleEntity): FixedWingSurfaceDamage {
            val gone = AircraftWreckBreakup.mask(vehicle)
            val flight = AircraftDamageSections.flight(vehicle)
            return if (flight != null) {
                FixedWingSurfaceDamage(
                    leftAileronDead = false,
                    rightAileronDead = false,
                    leftWingGone = (gone and 1) != 0,
                    rightWingGone = (gone and 2) != 0,
                    sectionRollAuthority = flight.rollAuthority,
                    sectionRollBias = flight.rollBias,
                    pitchAuthority = flight.pitchAuthority,
                    yawAuthority = flight.yawAuthority,
                    yawBiasDegreesPerSecond = flight.yawBias,
                    elevatorRollCoupling = flight.elevatorRollCoupling,
                    thrustCap = flight.thrust,
                    afterburnerEfficiency = flight.afterburner,
                )
            } else {
                FixedWingSurfaceDamage(
                    leftAileronDead = AircraftSurfaceModules.aileronDead(vehicle, AircraftSurfaceModules.WING_LEFT),
                    rightAileronDead = AircraftSurfaceModules.aileronDead(vehicle, AircraftSurfaceModules.WING_RIGHT),
                    leftWingGone = (gone and 1) != 0,
                    rightWingGone = (gone and 2) != 0,
                )
            }
        }
    }
}
