package com.atsuishio.superbwarfare.api.vehicle.aim

import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sqrt

internal object VehicleAimMath {
    private const val FULL_YAW_RANGE_DEGREES = 360.0f
    private const val FULL_YAW_EPSILON_DEGREES = 1.0E-4f

    fun closeAimMultiplier(errorDegrees: Double): Float {
        if (!errorDegrees.isFinite() || errorDegrees < 0.0) {
            return 1.0f
        }
        val blend = ((3.0 - errorDegrees) / 2.0).coerceIn(0.0, 1.0)
        return (1.0 + 2.0 * blend * blend * (3.0 - 2.0 * blend)).toFloat()
    }

    fun shouldSnap(yawError: Float, pitchError: Float, zoom: Float): Boolean {
        if (!yawError.isFinite() || !pitchError.isFinite()) {
            return false
        }
        val effectiveZoom = if (zoom.isFinite()) zoom.coerceIn(1.0f, 24.0f) else 1.0f
        val threshold = (0.2 + 0.055 * (effectiveZoom - 1.0f)).coerceAtMost(0.8)
        return hypot(yawError.toDouble(), pitchError.toDouble()) <= threshold
    }

    fun applyYawRange(yaw: Float, minYaw: Float, maxYaw: Float): Float {
        return if (isFullYawRange(minYaw, maxYaw)) Mth.wrapDegrees(yaw) else Mth.clamp(yaw, minYaw, maxYaw)
    }

    fun previousYawForInterpolation(previousYaw: Float, nextYaw: Float, minYaw: Float, maxYaw: Float): Float {
        return if (isFullYawRange(minYaw, maxYaw)) nextYaw - Mth.wrapDegrees(nextYaw - previousYaw) else previousYaw
    }

    fun softenDeltaNearRange(current: Float, delta: Float, minimum: Float, maximum: Float, softZone: Float): Float {
        if (softZone <= 0.0f || delta == 0.0f || isFullYawRange(minimum, maximum)) {
            return delta
        }
        val distance = if (delta > 0.0f) maximum - current else current - minimum
        if (distance >= softZone) {
            return delta
        }
        if (distance <= 0.0f) {
            return 0.0f
        }
        val t = Mth.clamp(distance / softZone, 0.0f, 1.0f)
        return delta * (t * t * (3.0f - 2.0f * t))
    }

    fun isFullYawRange(minYaw: Float, maxYaw: Float): Boolean {
        return maxYaw - minYaw >= FULL_YAW_RANGE_DEGREES - FULL_YAW_EPSILON_DEGREES
    }

    fun directionAngles(x: Double, y: Double, z: Double): DirectionAngles {
        return DirectionAngles(
            Math.toDegrees(atan2(x, z)).toFloat(),
            -Math.toDegrees(atan2(y, sqrt(x * x + z * z))).toFloat()
        )
    }

    fun viewDirection(pitchDegrees: Float, yawDegrees: Float): Vec3 {
        val pitch = pitchDegrees * (Math.PI / 180.0).toFloat()
        val cosYaw = Mth.cos(-yawDegrees * (Math.PI / 180.0).toFloat())
        val sinYaw = Mth.sin(-yawDegrees * (Math.PI / 180.0).toFloat())
        val cosPitch = Mth.cos(pitch)
        return Vec3((sinYaw * cosPitch).toDouble(), -Mth.sin(pitch).toDouble(), (cosYaw * cosPitch).toDouble())
    }

    fun isNewerSequence(candidate: Int, previous: Int): Boolean {
        return candidate - previous != 0 && Integer.compareUnsigned(candidate - previous, Integer.MIN_VALUE) < 0
    }

    data class DirectionAngles(val yaw: Float, val pitch: Float)
}
