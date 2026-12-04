package com.atsuishio.superbwarfare.client.camera

import kotlin.math.floor

object TvCameraLook {
    fun turn(yaw: Double, pitch: Double, deltaYaw: Double, deltaPitch: Double, zoom: Double): Angles {
        if (!deltaYaw.isFinite() || !deltaPitch.isFinite() || !zoom.isFinite() || zoom < 1.0) {
            return Angles(yaw, pitch)
        }
        val nextYaw = yaw + deltaYaw / zoom
        val wrappedYaw = nextYaw - floor((nextYaw + 180.0) / 360.0) * 360.0
        val nextPitch = (pitch + deltaPitch / zoom).coerceIn(-89.9, 89.9)
        return Angles(wrappedYaw, nextPitch)
    }

    data class Angles(
        val yaw: Double,
        val pitch: Double
    )
}
