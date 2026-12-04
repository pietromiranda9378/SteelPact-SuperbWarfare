package com.atsuishio.superbwarfare.api.vehicle.camera

import net.minecraft.world.entity.Entity

fun interface VehicleSeatPoseProvider {
    fun createVehicleSeatPose(
        passenger: Entity,
        seatIndex: Int,
        selectedWeaponIndex: Int,
        partialTicks: Float,
        zooming: Boolean
    ): VehicleSeatPoseSnapshot?
}
