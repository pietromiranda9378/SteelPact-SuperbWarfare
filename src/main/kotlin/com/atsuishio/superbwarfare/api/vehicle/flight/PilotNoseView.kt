package com.atsuishio.superbwarfare.api.vehicle.flight

import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtGunnerLimits.Look
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object PilotNoseView {
    const val YAW_LIMIT_DEGREES: Float = 90.0F
    const val PITCH_UP_DEGREES: Float = 60.0F
    const val PITCH_DOWN_DEGREES: Float = 60.0F
    const val NOSE_AHEAD: Double = 0.35
    const val CENTRELINE_TOLERANCE: Double = 0.1

    fun clampLook(lookYaw: Float, lookPitch: Float, bodyYaw: Float, bodyPitch: Float, bodyRoll: Float): Look =
        HelicopterWtGunnerLimits.clamp(lookYaw, lookPitch, bodyYaw, bodyPitch, bodyRoll, YAW_LIMIT_DEGREES, PITCH_UP_DEGREES, PITCH_DOWN_DEGREES)

    @JvmStatic
    fun clampDirection(x: Double, y: Double, z: Double, bodyYaw: Float, bodyPitch: Float, bodyRoll: Float): Direction? {
        if (!x.isFinite() || !y.isFinite() || !z.isFinite()) {
            return null
        }
        val length = sqrt(x * x + y * y + z * z)
        if (!length.isFinite() || length < 1.0E-6) {
            return null
        }
        val look = clampLook(
            HelicopterWtAim.yawDegrees(x, z).toFloat(),
            HelicopterWtAim.pitchDegrees(x, y, z).toFloat(),
            bodyYaw,
            bodyPitch,
            bodyRoll,
        )
        if (!look.changed) {
            return Direction(x / length, y / length, z / length, false)
        }
        val yawRad = Math.toRadians(look.yaw.toDouble())
        val pitchRad = Math.toRadians(look.pitch.toDouble())
        return Direction(-sin(yawRad) * cos(pitchRad), -sin(pitchRad), cos(yawRad) * cos(pitchRad), true)
    }

    @JvmStatic
    fun clampHeadYaw(yaw: Double): Double = yaw.coerceIn(-YAW_LIMIT_DEGREES.toDouble(), YAW_LIMIT_DEGREES.toDouble())

    @JvmStatic
    fun clampHeadPitch(pitch: Double): Double = pitch.coerceIn(-PITCH_UP_DEGREES.toDouble(), PITCH_DOWN_DEGREES.toDouble())

    @JvmStatic
    fun nosePoint(parts: List<HullPart>): Point? {
        var front: HullPart? = null
        for (part in parts) {
            if (doubleArrayOf(part.minX, part.minY, part.minZ, part.maxX, part.maxY, part.maxZ).any { !it.isFinite() }) {
                return null
            }
            if (part.wingSide != 1 && part.wingSide != 2 && part.minX <= CENTRELINE_TOLERANCE && part.maxX >= -CENTRELINE_TOLERANCE) {
                if (front == null || part.maxZ > front.maxZ) {
                    front = part
                }
            }
        }
        if (front == null) {
            return null
        }
        val midX = (front.minX + front.maxX) * 0.5
        return Point(
            x = if (abs(midX) < 1.0E-9) 0.0 else midX,
            y = (front.minY + front.maxY) * 0.5,
            z = front.maxZ + NOSE_AHEAD,
        )
    }

    data class Direction(
        val x: Double,
        val y: Double,
        val z: Double,
        val changed: Boolean,
    )

    data class HullPart(
        val minX: Double,
        val minY: Double,
        val minZ: Double,
        val maxX: Double,
        val maxY: Double,
        val maxZ: Double,
        val wingSide: Int,
    )

    data class Point(
        val x: Double,
        val y: Double,
        val z: Double,
    )
}
