package com.atsuishio.superbwarfare.api.vehicle.flight

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class FixedWingThrustVectoring(
    val pitchDegrees: Double,
    val armMetres: Double,
    val gyrationRadiusMetres: Double,
) {
    init {
        require(pitchDegrees.isFinite() && pitchDegrees > 0.0 && pitchDegrees <= MAX_PITCH_DEGREES)
        require(armMetres.isFinite() && armMetres > 0.0 && armMetres <= 40.0)
        require(gyrationRadiusMetres.isFinite() && gyrationRadiusMetres in 0.5..40.0)
    }

    fun nozzleAngleDegrees(elevator: Double): Double =
        if (elevator.isFinite()) elevator.coerceIn(-1.0, 1.0) * pitchDegrees else 0.0

    fun pitchAccelerationRadPerS2(thrustAccelerationMps2: Double, nozzleDegrees: Double): Double =
        thrustAccelerationMps2 * sin(nozzleDegrees * Math.PI / 180.0) * armMetres / (gyrationRadiusMetres * gyrationRadiusMetres)

    companion object {
        const val MAX_PITCH_DEGREES: Double = 45.0
        const val FULL_AUTHORITY_ALPHA: Double = 45.0
        const val NO_AUTHORITY_ALPHA: Double = 70.0
        const val SURFACES_WORKING_AIRFLOW: Double = 0.5

        @JvmStatic
        fun thrustDirection(nozzleDegrees: Double): DoubleArray {
            val radians = nozzleDegrees * Math.PI / 180.0
            return doubleArrayOf(cos(radians), -sin(radians))
        }

        @JvmStatic
        fun swingPitch(y: Double, z: Double, nozzleDegrees: Double, out: DoubleArray) {
            val radians = nozzleDegrees * Math.PI / 180.0
            val c = cos(radians)
            val s = sin(radians)
            out[0] = y * c - z * s
            out[1] = y * s + z * c
        }

        @JvmStatic
        fun alphaAuthority(alphaDegrees: Double, nozzleDegrees: Double): Double =
            alphaAuthority(alphaDegrees, nozzleDegrees, 0.0, FULL_AUTHORITY_ALPHA)

        @JvmStatic
        fun alphaAuthority(alphaDegrees: Double, nozzleDegrees: Double, airflow: Double, stallAlphaDegrees: Double): Double {
            if (alphaDegrees * nozzleDegrees <= 0.0) {
                return 1.0
            }
            val flow = if (airflow.isFinite()) (airflow / SURFACES_WORKING_AIRFLOW).coerceIn(0.0, 1.0) else 0.0
            val flowSmooth = flow * flow * (3.0 - 2.0 * flow)
            val startAlpha = FULL_AUTHORITY_ALPHA + (stallAlphaDegrees - FULL_AUTHORITY_ALPHA) * flowSmooth
            val endAlpha = NO_AUTHORITY_ALPHA + (stallAlphaDegrees + 12.0 - NO_AUTHORITY_ALPHA) * flowSmooth
            val t = ((abs(alphaDegrees) - startAlpha) / (endAlpha - startAlpha)).coerceIn(0.0, 1.0)
            return 1.0 - t * t * (3.0 - 2.0 * t)
        }
    }
}
