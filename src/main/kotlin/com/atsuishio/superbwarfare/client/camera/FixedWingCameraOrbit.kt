package com.atsuishio.superbwarfare.client.camera

import org.joml.Vector4d
import kotlin.math.IEEEremainder
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal object FixedWingCameraOrbit {
    fun pitchOffsetForBranch(canonicalYaw: Float, viewYaw: Float, pitchOffset: Float): Float {
        return if (abs((viewYaw - canonicalYaw).toDouble().IEEEremainder(360.0)) > 90.0) -pitchOffset else pitchOffset
    }

    fun apply(
        position: Vector4d,
        pivotX: Double,
        pivotY: Double,
        pivotZ: Double,
        baseYaw: Float,
        yawOffset: Float,
        pitchOffset: Float
    ): Boolean {
        if (!position.x.isFinite() ||
            !position.y.isFinite() ||
            !position.z.isFinite() ||
            !pivotX.isFinite() ||
            !pivotY.isFinite() ||
            !pivotZ.isFinite() ||
            !baseYaw.isFinite() ||
            !yawOffset.isFinite() ||
            !pitchOffset.isFinite()
        ) {
            return false
        }

        if (yawOffset == 0.0F && pitchOffset == 0.0F) {
            return true
        }

        val yaw = Math.toRadians(baseYaw.toDouble())
        val targetYaw = Math.toRadians(baseYaw.toDouble() + yawOffset.toDouble())
        val pitch = Math.toRadians(pitchOffset.toDouble())
        val dx = position.x - pivotX
        val dy = position.y - pivotY
        val dz = position.z - pivotZ
        val localX = cos(yaw) * dx + sin(yaw) * dz
        val localZ = -sin(yaw) * dx + cos(yaw) * dz
        val pitchedY = cos(pitch) * dy - sin(pitch) * localZ
        val pitchedZ = sin(pitch) * dy + cos(pitch) * localZ
        val x = pivotX + cos(targetYaw) * localX - sin(targetYaw) * pitchedZ
        val y = pivotY + pitchedY
        val z = pivotZ + sin(targetYaw) * localX + cos(targetYaw) * pitchedZ
        if (!x.isFinite() || !y.isFinite() || !z.isFinite()) {
            return false
        }

        position.set(x, y, z, position.w)
        return true
    }
}
