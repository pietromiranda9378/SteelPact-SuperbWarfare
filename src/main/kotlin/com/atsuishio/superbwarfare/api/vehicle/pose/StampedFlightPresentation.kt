package com.atsuishio.superbwarfare.api.vehicle.pose

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationSample
import com.atsuishio.superbwarfare.api.vehicle.flight.FlightPositionCorrection
import net.minecraft.util.Mth
import kotlin.math.abs

internal object StampedFlightPresentation {
    fun canInterpolate(previous: VehiclePoseSnapshot, current: VehiclePoseSnapshot): Boolean {
        val gap = current.serverTick - previous.serverTick
        return gap in 1L..3L && current.sequence - previous.sequence == gap.toInt()
    }

    fun isSpatialDiscontinuity(previous: VehiclePoseSnapshot, current: VehiclePoseSnapshot, blocksPerTick: Double): Boolean {
        val from = previous.anchor ?: return false
        val to = current.anchor ?: return false
        val elapsed = (current.serverTick - previous.serverTick).coerceIn(1L, 3L)
        return FlightPositionCorrection.shouldSnap(from.distanceToSqr(to), blocksPerTick) ||
            abs(Mth.wrapDegrees(current.chassisYawDegrees - previous.chassisYawDegrees)) > 30.0F * elapsed
    }

    fun certifies(sample: VehicleAimPresentationSample, time: Double): Boolean =
        !sample.tailHeld && !sample.contextRebound && abs(sample.sourceServerTick - time) <= 1.0E-6

    fun sampledTime(sample: VehicleChassisPresentation): VehicleChassisPresentation =
        if (sample.mode == VehicleChassisPresentation.Mode.REMOTE_INTERPOLATED) {
            sample
        } else {
            sample.copy(presentationServerTick = sample.pose.serverTick.toDouble())
        }
}
