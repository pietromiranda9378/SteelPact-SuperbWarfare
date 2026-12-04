package com.atsuishio.superbwarfare.api.vehicle.camera

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimMode
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.entity.Entity

internal fun VehicleEntity.controlsPlayerLookAim(
    entity: Entity,
    seatIndex: Int,
    selectedWeaponIndex: Int,
    mode: VehicleAimMode
): Boolean {
    if (mode != VehicleAimMode.PLAYER_LOOK_AIM) return false
    val profile = resolveVehicleAimProfile(seatIndex, selectedWeaponIndex) ?: return false
    val controller = when (profile.channel) {
        VehicleAimChannel.TURRET -> getNthEntity(getTurretControllerIndex())
        VehicleAimChannel.PASSENGER_WEAPON -> getNthEntity(getPassengerWeaponStationControllerIndex())
    }
    return controller === entity
}

internal fun shouldLockSeatHeadYawToVehicle(
    seatTransform: String,
    canRotateHead: Boolean,
    controlsPlayerLookAim: Boolean,
    poseCameraMode: VehicleCameraMode? = null
): Boolean {
    if (seatTransform != "Vehicle" && seatTransform != "VehicleFlat") {
        return false
    }
    if (canRotateHead) {
        return false
    }
    return !controlsPlayerLookAim && poseCameraMode != VehicleCameraMode.PLAYER_LOOK_AIM
}
