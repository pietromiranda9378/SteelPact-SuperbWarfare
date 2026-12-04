package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent
import com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Basis
import org.joml.Vector3d
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

object HelicopterDirectorSpring {
    const val QUIET_NANOS = 150_000_000L
    const val RETURN_HALF_LIFE_SECONDS = 1.5
    private const val SOFT_START_DEGREES = 30.0
    private const val EDGE_STIFFNESS = 4.0

    fun rotate(
        from: FixedWingPilotIntent,
        input: Basis,
        body: Basis,
        dx: Double,
        dy: Double,
        sensitivity: Double,
        inverted: Boolean
    ): FixedWingPilotIntent? {
        if (!dx.isFinite() || !dy.isFinite() || !sensitivity.isFinite() || sensitivity < 0.0) {
            return null
        }

        val length = hypot(dx, dy)
        if (length == 0.0 || sensitivity == 0.0) {
            return from
        }

        var scale = min(1.0, FixedWingMouseAimMath.MAX_PIXELS_PER_SAMPLE / length)
        val degrees = length * scale * sensitivity * FixedWingMouseAimMath.DEGREES_PER_PIXEL
        if (!degrees.isFinite()) {
            return null
        }

        scale *= min(1.0, Math.toDegrees(FixedWingMouseAimMath.MAX_RADIANS_PER_SAMPLE) / degrees)
        val steps = ceil(min(degrees, 90.0)).toInt().coerceAtLeast(1)
        var current = from

        for (i in 0 until steps) {
            val proposed = FixedWingMouseAimMath.rotate(
                current,
                input,
                dx * scale / steps,
                dy * scale / steps,
                sensitivity,
                inverted
            ) ?: return null
            current = resist(current, proposed, body)
        }

        return current
    }

    fun resist(
        from: FixedWingPilotIntent,
        proposed: FixedWingPilotIntent,
        body: Basis
    ): FixedWingPilotIntent {
        val a = FixedWingMouseAimMath.localDirection(from, body)
        val b = FixedWingMouseAimMath.localDirection(proposed, body)
        val yaw = Math.toRadians(resistAxis(heading(a), heading(b), 60.0))
        val pitch = Math.toRadians(resistAxis(elevation(a), elevation(b), 60.0))
        val forward = Vector3d(body.right).cross(body.up).negate()
        val ray = Vector3d(body.right)
            .mul(sin(yaw) * cos(pitch))
            .fma(-sin(pitch), body.up)
            .fma(cos(yaw) * cos(pitch), forward)
        return FixedWingPilotIntent.normalized(ray.x, ray.y, ray.z, proposed.manualMask) ?: from
    }

    private fun heading(ray: Vector3d): Double {
        return if (hypot(ray.x, ray.z) < 1.0E-10) 0.0 else Math.toDegrees(atan2(ray.x, ray.z))
    }

    private fun elevation(ray: Vector3d): Double {
        return Math.toDegrees(atan2(-ray.y, hypot(ray.x, ray.z)))
    }

    private fun resistAxis(from: Double, proposed: Double, limit: Double): Double {
        if (abs(proposed) <= abs(from) && from * proposed >= 0.0) {
            return proposed.coerceIn(-limit, limit)
        }

        val start = if (from * proposed > 0.0) abs(from).coerceAtMost(limit) else 0.0
        val delta = if (from * proposed > 0.0) abs(proposed) - start else abs(proposed)
        val wanted = extension(start, limit) + delta.coerceAtLeast(0.0)

        if (wanted <= SOFT_START_DEGREES) {
            return Math.copySign(wanted, proposed)
        }
        if (wanted >= extension(limit, limit)) {
            return Math.copySign(limit, proposed)
        }

        var lo = start
        var hi = limit
        repeat(32) {
            val mid = (lo + hi) * 0.5
            if (extension(mid, limit) < wanted) {
                lo = mid
            } else {
                hi = mid
            }
        }
        return Math.copySign((lo + hi) * 0.5, proposed)
    }

    private fun extension(angle: Double, limit: Double): Double {
        val d = (angle - SOFT_START_DEGREES).coerceAtLeast(0.0)
        return angle + EDGE_STIFFNESS * d * d * d / (3.0 * (limit - SOFT_START_DEGREES) * (limit - SOFT_START_DEGREES))
    }
}
