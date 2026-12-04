package com.atsuishio.superbwarfare.entity.projectile

import net.minecraft.world.phys.Vec3
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal object MissileTurn {
    const val TURN_FRACTION: Double = 0.95
    const val MIN_HORIZONTAL_FOR_YAW: Double = 0.001

    fun rotateToward(facing: Vec3, target: Vec3, maxDegrees: Double): Vec3? {
        if (maxDegrees <= 0.0 || !finite(facing) || !finite(target)) {
            return null
        }

        val facingLength = facing.length()
        val targetLength = target.length()
        if (facingLength < 1.0E-9 || targetLength < 1.0E-9) {
            return null
        }

        val from = facing.scale(1.0 / facingLength)
        val to = target.scale(1.0 / targetLength)
        val angle = acos(from.dot(to).coerceIn(-1.0, 1.0))
        if (angle < 1.0E-9) {
            return to
        }

        val step = min(angle * TURN_FRACTION, Math.toRadians(maxDegrees))
        var axis = from.cross(to)
        if (axis.lengthSqr() < 1.0E-18) {
            axis = from.cross(if (abs(from.y) < 0.9) Vec3(0.0, 1.0, 0.0) else Vec3(1.0, 0.0, 0.0))
        }
        axis = axis.normalize()

        val turned = from.scale(cos(step)).add(axis.cross(from).scale(sin(step))).normalize()
        return if (finite(turned)) turned else null
    }

    private fun finite(v: Vec3): Boolean {
        return v.x.isFinite() && v.y.isFinite() && v.z.isFinite()
    }
}
