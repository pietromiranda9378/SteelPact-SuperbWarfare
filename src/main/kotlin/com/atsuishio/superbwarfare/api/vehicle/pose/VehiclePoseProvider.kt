package com.atsuishio.superbwarfare.api.vehicle.pose

fun interface VehiclePoseProvider {
    fun updateVehiclePose(previous: VehiclePoseSnapshot): VehiclePoseSnapshot

    fun usesLegacyBasePose(): Boolean = false
}
