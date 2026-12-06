package com.atsuishio.superbwarfare.api.vehicle.pose

import net.minecraft.world.phys.Vec3

data class VehicleChassisPresentation(
    val pose: VehiclePoseSnapshot,
    val anchor: Vec3,
    val chassisYawDegrees: Float,
    val presentationServerTick: Double,
    val alpha: Float,
    val lowerSequence: Int,
    val upperSequence: Int,
    val bufferDepth: Int,
    val mode: Mode,
    val localHorizontalCorrection: Double = 0.0,
    val localComposedYCorrection: Double = 0.0,
    val localYawCorrection: Float = 0.0F,
) {
    val sequence: Int
        get() = pose.sequence

    val serverTick: Long
        get() = pose.serverTick

    val resolvedWorldY: Double
        get() = anchor.y + pose.verticalOffset

    enum class Mode {
        AUTHORITATIVE,
        LEGACY,
        REMOTE_BASELINE,
        REMOTE_INTERPOLATED,
        REMOTE_HELD,
        LOCAL_PREDICTED,
        LOCAL_RECONCILED,
        DISCONTINUITY,
    }
}
