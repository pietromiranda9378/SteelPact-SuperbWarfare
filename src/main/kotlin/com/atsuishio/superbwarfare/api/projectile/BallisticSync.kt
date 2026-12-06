package com.atsuishio.superbwarfare.api.projectile

import net.minecraft.world.phys.Vec3
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.sqrt

object BallisticSync {
    const val CORRECTION_INTERVAL_TICKS: Int = 10
    const val MAX_ALIGNED_STEPS: Int = 64
    const val BLEND_TICKS: Int = 3
    private const val POSITION_TOLERANCE_SQR: Double = 1.0E-6
    private const val VELOCITY_TOLERANCE_SQR: Double = 1.0E-8

    @JvmStatic
    fun deviates(
        startPosition: Vec3,
        startVelocity: Vec3,
        endPosition: Vec3,
        endVelocity: Vec3,
        predictedVelocity: Vec3
    ): Boolean {
        val dx = startPosition.x + startVelocity.x - endPosition.x
        val dy = startPosition.y + startVelocity.y - endPosition.y
        val dz = startPosition.z + startVelocity.z - endPosition.z
        if (dx * dx + dy * dy + dz * dz > POSITION_TOLERANCE_SQR) {
            return true
        }
        return predictedVelocity.distanceToSqr(endVelocity) > VELOCITY_TOLERANCE_SQR
    }

    @JvmStatic
    fun snapDistance(speed: Double): Double {
        return 4.0 + 2.0 * if (speed.isFinite()) speed.coerceAtLeast(0.0) else 0.0
    }

    @JvmStatic
    fun grossDivergence(error: Vec3, velocity: Vec3): Boolean {
        if (!finite(error)) {
            return false
        }
        val slack = MAX_ALIGNED_STEPS * max(if (finite(velocity)) velocity.length() else 0.0, 0.0) + 128.0
        return error.lengthSqr() > slack * slack
    }

    fun align(
        fromTick: Int,
        toTick: Int,
        position: Vec3,
        velocity: Vec3,
        step: (Vec3) -> Vec3,
        unstep: (Vec3) -> Vec3
    ): Pair<Vec3, Vec3>? {
        return alignAt(fromTick, toTick, position, velocity, { _, v -> step(v) }, { _, v -> unstep(v) })
    }

    fun alignAt(
        fromTick: Int,
        toTick: Int,
        position: Vec3,
        velocity: Vec3,
        step: (Int, Vec3) -> Vec3,
        unstep: (Int, Vec3) -> Vec3
    ): Pair<Vec3, Vec3>? {
        if (fromTick < 0 || toTick < 0 || !finite(position) || !finite(velocity)) {
            return null
        }
        val steps = toTick.toLong() - fromTick.toLong()
        if (steps > MAX_ALIGNED_STEPS || steps < -MAX_ALIGNED_STEPS) {
            return null
        }
        var p = position
        var v = velocity
        if (steps >= 0L) {
            for (n in fromTick + 1..toTick) {
                p = p.add(v)
                v = step(n, v)
            }
        } else {
            for (n in fromTick downTo toTick + 1) {
                v = unstep(n, v)
                p = p.subtract(v)
            }
        }
        return if (finite(p) && finite(v)) p to v else null
    }

    @JvmStatic
    fun finite(value: Vec3?): Boolean {
        return value != null && value.x.isFinite() && value.y.isFinite() && value.z.isFinite()
    }

    class Correction {
        private var x: Double = 0.0
        private var y: Double = 0.0
        private var z: Double = 0.0
        private var ticks: Int = 0

        fun offer(error: Vec3, speed: Double): Boolean {
            if (!finite(error)) {
                return false
            }
            val distance = sqrt(error.lengthSqr())
            if (distance > snapDistance(speed)) {
                clear()
                return false
            }
            this.x = error.x
            this.y = error.y
            this.z = error.z
            this.ticks = if (distance <= MIN_BLEND_STEP) 0 else blendTicks(distance, speed)
            return true
        }

        fun next(): Vec3? {
            if (ticks <= 0) {
                return null
            }
            val step = Vec3(x * (1.0 / ticks), y * (1.0 / ticks), z * (1.0 / ticks))
            x -= step.x
            y -= step.y
            z -= step.z
            ticks--
            return step
        }

        fun clear() {
            x = 0.0
            y = 0.0
            z = 0.0
            ticks = 0
        }

        fun pending(): Boolean {
            return ticks > 0
        }

        companion object {
            const val MIN_BLEND_STEP: Double = 1.0E-4

            fun blendTicks(distance: Double, speed: Double): Int {
                require(speed.isFinite() && speed >= 0.0) {
                    "Correction blend for a round with speed $speed"
                }
                require(distance.isFinite() && distance >= 0.0) {
                    "Correction blend over distance $distance"
                }
                return max(BLEND_TICKS, ceil(distance / max(speed, 0.001)).toInt())
            }
        }
    }
}
