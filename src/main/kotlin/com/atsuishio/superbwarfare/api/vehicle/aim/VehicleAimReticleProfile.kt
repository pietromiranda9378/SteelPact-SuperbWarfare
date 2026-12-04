package com.atsuishio.superbwarfare.api.vehicle.aim

enum class VehicleAimReticleRole(
    val showsCameraCommandReticle: Boolean,
    val opticalCameraPolicy: VehicleAimOpticalCameraPolicy
) {
    MAIN_CANNON(true, VehicleAimOpticalCameraPolicy.FOV_ONLY),
    COAX(false, VehicleAimOpticalCameraPolicy.FOV_ONLY),
    PASSENGER_HMG(false, VehicleAimOpticalCameraPolicy.SEAT_AUTHORED),
    EMPLACEMENT_OPTIC(true, VehicleAimOpticalCameraPolicy.SEAT_AUTHORED),
    OTHER(true, VehicleAimOpticalCameraPolicy.WEAPON_ATTACHMENT)
}

interface VehicleAimReticleProfileProvider {
    fun getVehicleAimReticleProfile(seatIndex: Int, selectedWeaponIndex: Int): VehicleAimReticleProfile?
    fun getVehicleAimReticleRole(seatIndex: Int, selectedWeaponIndex: Int): VehicleAimReticleRole
}

data class VehicleAimReticleProfile(
    val transitColor: Int,
    val lockedColor: Int,
    val centerSnapPixels: Double,
    val clampMarginPixels: Int,
    val armLengthPixels: Int,
    val gapPixels: Int
) {
    init {
        require(centerSnapPixels.isFinite() && centerSnapPixels >= 0.0)
        require(clampMarginPixels >= 0)
        require(armLengthPixels > 0)
        require(gapPixels >= 0 && gapPixels < armLengthPixels)
    }
}
