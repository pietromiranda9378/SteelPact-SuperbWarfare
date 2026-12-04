package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent
import com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Basis
import org.joml.Matrix4d
import org.joml.Matrix4f
import org.joml.Matrix4fc
import org.joml.Vector3d
import org.joml.Vector4d
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.tan

object FixedWingJoystickBoundary {
    fun halfSize(width: Int, height: Int): Float {
        return min(width, height) * 0.3F
    }

    fun halfTravel(width: Int, height: Int): Float {
        return (halfSize(width, height) - 7.0F).coerceAtLeast(1.0F)
    }

    fun heldAxes(target: FixedWingPilotIntent, body: Basis, width: Int, height: Int): Axes? {
        if (width < 32 || height < 32 || !FixedWingMouseAimMath.validBasis(body)) {
            return null
        }
        val local = FixedWingMouseAimMath.localDirection(target, body)
        val scale = height / (2.0 * halfTravel(width, height) * tan(Math.toRadians(35.0)))
        val divisor = abs(local.z).coerceAtLeast(1.0E-8)
        val horizontal = local.x * scale / divisor
        var vertical = -local.y * scale / divisor
        if (local.z <= 0.0 && hypot(horizontal, vertical) < 1.0E-8) {
            vertical = -1.0
        }
        val length = hypot(horizontal, vertical).coerceAtLeast(1.0)
        return Axes((horizontal / length).toFloat(), (vertical / length).toFloat())
    }

    fun constrainHeld(target: FixedWingPilotIntent, body: Basis, width: Int, height: Int): FixedWingPilotIntent {
        if (width < 32 || height < 32 || !FixedWingMouseAimMath.validBasis(body)) {
            return target
        }
        val local = FixedWingMouseAimMath.localDirection(target, body)
        val limit = 2.0 * halfTravel(width, height) / height * tan(Math.toRadians(35.0))
        val radial = hypot(local.x, local.y)
        if (local.z > 0.0 && radial <= local.z * limit) {
            return target
        }
        val x = if (radial <= 1.0E-8) 0.0 else local.x / radial
        val y = if (radial <= 1.0E-8) 1.0 else local.y / radial
        val ray = Vector3d(body.right)
            .cross(body.up)
            .negate()
            .fma(x * limit, body.right)
            .fma(y * limit, body.up)
            .normalize()
        return FixedWingPilotIntent.normalized(
            ray.x,
            ray.y,
            ray.z,
            target.manualMask,
            target.screenRollInput,
            target.firstPerson,
            target.inversionRequested
        ) ?: target
    }

    private fun steeringProjection(projection: Matrix4fc, width: Int, height: Int): Matrix4f {
        val scale = (1.0 / tan(Math.toRadians(35.0))).toFloat()
        return Matrix4f(projection).m00(scale * height.toFloat() / width.toFloat()).m11(scale)
    }

    fun axes(
        target: FixedWingPilotIntent,
        nose: Vector3d,
        modelView: Matrix4fc,
        projection: Matrix4fc,
        width: Int,
        height: Int
    ): Axes? {
        if (width < 32 || height < 32) {
            return null
        }
        val steering = steeringProjection(projection, width, height)
        val x = FixedWingMouseAimMath.screenRollError(target, nose.x, nose.y, nose.z, modelView, steering) ?: return null
        val y = FixedWingMouseAimMath.screenVerticalError(target, nose.x, nose.y, nose.z, modelView, steering) ?: return null
        val travel = halfTravel(width, height)
        val length = hypot(
            (x * width / (2.0F * travel)).toDouble(),
            (y * height / (2.0F * travel)).toDouble()
        ).toFloat().coerceAtLeast(1.0F)
        return Axes(x * width / (2.0F * travel) / length, y * height / (2.0F * travel) / length)
    }

    fun constrain(
        target: FixedWingPilotIntent,
        nose: Vector3d,
        modelView: Matrix4fc,
        projection: Matrix4fc,
        width: Int,
        height: Int
    ): FixedWingPilotIntent {
        if (width < 32 || height < 32) {
            return target
        }
        val steering = steeringProjection(projection, width, height)
        val aim = Vector4d(target.directionX, target.directionY, target.directionZ, 0.0)
            .mul(modelView)
            .mul(steering)
        val origin = Vector4d(nose.x, nose.y, nose.z, 0.0)
            .mul(modelView)
            .mul(steering)
        if (!aim.isFinite || !origin.isFinite || origin.w <= 1.0E-8) {
            return target
        }
        val spanX = 2.0 * halfTravel(width, height) / width
        val spanY = 2.0 * halfTravel(width, height) / height
        val ox = origin.x / origin.w
        val oy = origin.y / origin.w
        val divisor = abs(aim.w).coerceAtLeast(1.0E-8)
        val dx = aim.x / divisor - ox
        val dy = aim.y / divisor - oy
        val length = hypot(dx / spanX, dy / spanY)
        if (aim.w > 1.0E-8 && length <= 1.0) {
            return target
        }
        val scale = length.coerceAtLeast(1.0)
        val viewRay = Vector4d(ox + dx / scale, oy + dy / scale, -1.0, 1.0)
            .mul(Matrix4d(steering).invert())
        val direction = Matrix4d(modelView)
            .invert()
            .transformDirection(Vector3d(viewRay.x, viewRay.y, viewRay.z))
            .normalize()
        if (!direction.isFinite) {
            return target
        }
        return FixedWingPilotIntent.normalized(
            direction.x,
            direction.y,
            direction.z,
            target.manualMask,
            target.screenRollInput,
            target.firstPerson,
            target.inversionRequested
        ) ?: target
    }

    data class Axes(
        val horizontal: Float,
        val vertical: Float
    )
}
