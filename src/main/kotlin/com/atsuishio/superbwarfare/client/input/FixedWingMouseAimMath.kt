package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightAttitude
import org.joml.Matrix4d
import org.joml.Matrix4fc
import org.joml.Vector3d
import org.joml.Vector4d
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min

object FixedWingMouseAimMath {
    const val MAX_PIXELS_PER_SAMPLE = 256.0
    const val DEGREES_PER_PIXEL = 0.15
    const val MAX_RADIANS_PER_SAMPLE = Math.PI / 2.0

    data class Basis(val right: Vector3d, val up: Vector3d)

    data class Marker(val x: Float, val y: Float, val onScreen: Boolean)

    private data class Projection(val horizontal: Double, val vertical: Double, val onScreen: Boolean)

    fun cameraBasis(modelView: Matrix4fc): Basis {
        val inverse = Matrix4d(modelView).invert()
        val right = inverse.transformDirection(Vector3d(1.0, 0.0, 0.0)).normalize()
        val up = inverse.transformDirection(Vector3d(0.0, 1.0, 0.0)).normalize()
        return Basis(right, up)
    }

    fun steeringBasis(nose: Vector3d, camera: Basis): Basis? {
        if (!nose.isFinite || nose.lengthSquared() < 1.0E-8 || !validBasis(camera)) {
            return null
        }

        val forward = Vector3d(nose).normalize()
        val right = Vector3d(camera.right).fma(-camera.right.dot(forward), forward)
        if (right.lengthSquared() < 1.0E-8) {
            right.set(forward).cross(camera.up)
        }
        if (right.lengthSquared() < 1.0E-8) {
            return null
        }

        right.normalize()
        val up = Vector3d(right).cross(forward).normalize()
        return Basis(right, up)
    }

    fun aircraftBasis(yaw: Float, pitch: Float, roll: Float): Basis {
        val attitude = VehicleFlightAttitude.quaternion(yaw, pitch, roll)
        val right = attitude.transform(Vector3d(-1.0, 0.0, 0.0))
        val up = attitude.transform(Vector3d(0.0, 1.0, 0.0))
        return Basis(right, up)
    }

    fun localDirection(intent: FixedWingPilotIntent, frame: Basis): Vector3d {
        val ray = Vector3d(intent.directionX, intent.directionY, intent.directionZ)
        val forward = Vector3d(frame.right).cross(frame.up).negate()
        return Vector3d(
            ray.dot(frame.right),
            ray.dot(frame.up),
            ray.dot(forward)
        )
    }

    fun rotate(
        intent: FixedWingPilotIntent,
        basis: Basis,
        dx: Double,
        dy: Double,
        sensitivity: Double,
        inverted: Boolean
    ): FixedWingPilotIntent? {
        if (!dx.isFinite() || !dy.isFinite() || !sensitivity.isFinite() || sensitivity < 0.0 || !validBasis(basis)) {
            return null
        }
        if (dx == 0.0 && dy == 0.0) {
            return intent
        }

        val scale = min(1.0, MAX_PIXELS_PER_SAMPLE / hypot(dx, dy))
        val axis = Vector3d(basis.up)
            .mul(Math.toRadians(-dx * scale * sensitivity * DEGREES_PER_PIXEL))
            .fma(
                Math.toRadians(-dy * scale * sensitivity * DEGREES_PER_PIXEL) * (if (inverted) -1.0 else 1.0),
                basis.right
            )
        val angle = axis.length()
        if (!angle.isFinite()) {
            return null
        }
        if (angle == 0.0) {
            return intent
        }

        axis.div(angle)
        val result = Vector3d(intent.directionX, intent.directionY, intent.directionZ)
            .rotateAxis(min(angle, MAX_RADIANS_PER_SAMPLE), axis.x, axis.y, axis.z)
            .normalize()
        return FixedWingPilotIntent.normalized(result.x, result.y, result.z, intent.manualMask)
    }

    fun validBasis(basis: Basis): Boolean {
        return basis.right.isFinite &&
            basis.up.isFinite &&
            abs(basis.right.lengthSquared() - 1.0) < 1.0E-4 &&
            abs(basis.up.lengthSquared() - 1.0) < 1.0E-4 &&
            abs(basis.right.dot(basis.up)) < 1.0E-4
    }

    fun rebase(intent: FixedWingPilotIntent, old: Basis, next: Basis): FixedWingPilotIntent {
        val ray = Vector3d(intent.directionX, intent.directionY, intent.directionZ)
        val oldForward = Vector3d(old.right).cross(old.up).negate()
        val nextForward = Vector3d(next.right).cross(next.up).negate()
        val result = Vector3d(next.right)
            .mul(ray.dot(old.right))
            .fma(ray.dot(old.up), next.up)
            .fma(ray.dot(oldForward), nextForward)
        return FixedWingPilotIntent.normalized(result.x, result.y, result.z, intent.manualMask) ?: intent
    }

    fun smooth(current: FixedWingPilotIntent, target: FixedWingPilotIntent, seconds: Double): FixedWingPilotIntent {
        if (current.directionX == target.directionX &&
            current.directionY == target.directionY &&
            current.directionZ == target.directionZ
        ) {
            return target
        }

        val blend = 1.0 - exp(-seconds.coerceIn(0.0, 0.1) / 0.018)
        val a = Vector3d(current.directionX, current.directionY, current.directionZ)
        val b = Vector3d(target.directionX, target.directionY, target.directionZ)
        if (a.distanceSquared(b) < 1.0E-16) {
            return target
        }

        val axis = Vector3d(a).cross(b)
        val angle = atan2(axis.length(), a.dot(b).coerceIn(-1.0, 1.0))
        if (axis.lengthSquared() < 1.0E-20) {
            return target
        }

        axis.normalize()
        a.rotateAxis(angle * blend, axis.x, axis.y, axis.z)
        return FixedWingPilotIntent.normalized(a.x, a.y, a.z, target.manualMask) ?: target
    }

    fun relax(intent: FixedWingPilotIntent, body: Basis, seconds: Double): FixedWingPilotIntent {
        return relax(intent, body, seconds, 20.0)
    }

    fun relax(
        intent: FixedWingPilotIntent,
        body: Basis,
        seconds: Double,
        halfLifeSeconds: Double
    ): FixedWingPilotIntent {
        if (!halfLifeSeconds.isFinite() || halfLifeSeconds <= 0.0) {
            return intent
        }

        val nose = Vector3d(body.right).cross(body.up).negate()
        val ray = Vector3d(intent.directionX, intent.directionY, intent.directionZ)
        val axis = Vector3d(ray).cross(nose)
        if (axis.lengthSquared() < 1.0E-20) {
            return intent
        }

        val angle = atan2(axis.length(), ray.dot(nose).coerceIn(-1.0, 1.0))
        axis.normalize()
        val blend = 1.0 - exp(-ln(2.0) * seconds.coerceIn(0.0, 0.5) / halfLifeSeconds)
        ray.rotateAxis(angle * blend, axis.x, axis.y, axis.z)
        return FixedWingPilotIntent.normalized(ray.x, ray.y, ray.z, intent.manualMask) ?: intent
    }

    fun project(
        x: Double,
        y: Double,
        z: Double,
        modelView: Matrix4fc,
        projection: Matrix4fc,
        width: Int,
        height: Int
    ): Marker? {
        if (width < 32 || height < 32) {
            return null
        }

        val projected = projectDirection(x, y, z, modelView, projection) ?: return null
        return Marker(
            (width * (0.5 + projected.horizontal * 0.5)).toFloat().coerceIn(10.0f, width - 11.0f),
            (height * (0.5 + projected.vertical * 0.5)).toFloat().coerceIn(10.0f, height - 11.0f),
            projected.onScreen
        )
    }

    fun screenRollInput(x: Double, y: Double, z: Double, modelView: Matrix4fc, projection: Matrix4fc): Float? {
        val projected = projectDirection(x, y, z, modelView, projection) ?: return null
        return projected.horizontal.coerceIn(-1.0, 1.0).toFloat()
    }

    fun screenVerticalInput(x: Double, y: Double, z: Double, modelView: Matrix4fc, projection: Matrix4fc): Float? {
        val projected = projectDirection(x, y, z, modelView, projection) ?: return null
        return projected.vertical.coerceIn(-1.0, 1.0).toFloat()
    }

    fun screenRollError(
        target: FixedWingPilotIntent,
        noseX: Double,
        noseY: Double,
        noseZ: Double,
        modelView: Matrix4fc,
        projection: Matrix4fc
    ): Float? {
        return screenAxisError(target, noseX, noseY, noseZ, modelView, projection, vertical = false)
    }

    fun screenVerticalError(
        target: FixedWingPilotIntent,
        noseX: Double,
        noseY: Double,
        noseZ: Double,
        modelView: Matrix4fc,
        projection: Matrix4fc
    ): Float? {
        return screenAxisError(target, noseX, noseY, noseZ, modelView, projection, vertical = true)
    }

    private fun screenAxisError(
        target: FixedWingPilotIntent,
        noseX: Double,
        noseY: Double,
        noseZ: Double,
        modelView: Matrix4fc,
        projection: Matrix4fc,
        vertical: Boolean
    ): Float? {
        fun coordinate(x: Double, y: Double, z: Double): Double? {
            if (!x.isFinite() || !y.isFinite() || !z.isFinite() || x * x + y * y + z * z < 1.0E-12) {
                return null
            }
            val clip = Vector4d(x, y, z, 0.0).mul(modelView).mul(projection)
            if (!clip.isFinite) {
                return null
            }
            return if (clip.w > 1.0E-8) {
                (if (vertical) -clip.y else clip.x) / clip.w
            } else {
                projectDirection(x, y, z, modelView, projection)?.let {
                    if (vertical) it.vertical else it.horizontal
                }
            }
        }

        val aim = coordinate(target.directionX, target.directionY, target.directionZ) ?: return null
        val nose = coordinate(noseX, noseY, noseZ) ?: return null
        val delta = (aim - nose).takeIf { it.isFinite() } ?: return null
        return delta.coerceIn(-1.0, 1.0).toFloat()
    }

    private fun projectDirection(
        x: Double,
        y: Double,
        z: Double,
        modelView: Matrix4fc,
        projection: Matrix4fc
    ): Projection? {
        if (!x.isFinite() || !y.isFinite() || !z.isFinite()) {
            return null
        }

        val clip = Vector4d(x, y, z, 0.0).mul(modelView).mul(projection)
        if (!clip.isFinite || x * x + y * y + z * z < 1.0E-12) {
            return null
        }

        val inFront = clip.w > 1.0E-8
        val divisor = max(abs(clip.w), 1.0E-8)
        var horizontal = clip.x / divisor
        var vertical = -clip.y / divisor
        val onScreen = inFront && abs(horizontal) <= 1.0 && abs(vertical) <= 1.0
        if (!onScreen) {
            if (abs(horizontal) + abs(vertical) < 1.0E-8) {
                vertical = -1.0
            }
            val edge = max(abs(horizontal), abs(vertical))
            horizontal /= edge
            vertical /= edge
        }

        return Projection(horizontal, vertical, onScreen)
    }
}
