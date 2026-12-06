package com.atsuishio.superbwarfare.api.vehicle.flight

import org.joml.Quaterniond
import org.joml.Vector3d
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

object HelicopterJoystickEnvelope {
    const val MAX_YAW_DEGREES: Double = 60.0
    const val MAX_PITCH_DEGREES: Double = 60.0

    @JvmStatic
    fun constrain(x: Double, y: Double, z: Double, yaw: Float, pitch: Float, roll: Float): Direction? {
        if (!x.isFinite() || !y.isFinite() || !z.isFinite() || !yaw.isFinite() || !pitch.isFinite() || !roll.isFinite()) {
            return null
        }
        val ray = Vector3d(x, y, z)
        val length = ray.length()
        if (!length.isFinite() || length < 1.0E-6) {
            return null
        }
        ray.div(length)
        val body = VehicleFlightAttitude.quaternion(yaw, pitch, roll)
        body.conjugate(Quaterniond()).transform(ray)
        val horizontal = hypot(ray.x, ray.z)
        val localYaw = if (horizontal < 1.0E-10) 0.0 else Math.toDegrees(atan2(-ray.x, ray.z))
        val localPitch = Math.toDegrees(atan2(-ray.y, horizontal))
        val limitedYaw = localYaw.coerceIn(-MAX_YAW_DEGREES, MAX_YAW_DEGREES)
        val limitedPitch = localPitch.coerceIn(-MAX_PITCH_DEGREES, MAX_PITCH_DEGREES)
        if (limitedYaw == localYaw && limitedPitch == localPitch) {
            return Direction(x / length, y / length, z / length)
        }
        val h = Math.toRadians(limitedYaw)
        val v = Math.toRadians(limitedPitch)
        body.transform(ray.set(-sin(h) * cos(v), -sin(v), cos(h) * cos(v)))
        return Direction(ray.x, ray.y, ray.z)
    }

    data class Direction(
        val x: Double,
        val y: Double,
        val z: Double,
    )
}
