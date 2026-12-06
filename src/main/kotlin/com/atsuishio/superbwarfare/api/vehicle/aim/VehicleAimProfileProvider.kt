package com.atsuishio.superbwarfare.api.vehicle.aim

fun interface VehicleAimProfileProvider {
    fun createVehicleAimProfile(seatIndex: Int, selectedWeaponIndex: Int): VehicleAimProfile?
}
