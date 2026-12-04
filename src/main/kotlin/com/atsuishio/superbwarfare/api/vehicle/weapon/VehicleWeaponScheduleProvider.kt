package com.atsuishio.superbwarfare.api.vehicle.weapon

import com.atsuishio.superbwarfare.api.weapon.ShotResult

interface VehicleWeaponScheduleProvider {
    fun resolve(selection: VehicleWeaponSelection): VehicleWeaponScheduleProfile?

    fun onAcceptedShot(
        selection: VehicleWeaponSelection,
        result: ShotResult,
        snapshot: VehicleWeaponScheduleSnapshot,
        scheduledSoundDue: Boolean,
        scheduledSoundPitch: Float,
    ) {}
}
