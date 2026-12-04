package com.atsuishio.superbwarfare.api.vehicle.weapon

data class VehicleWeaponPair(
    val primaryWeaponId: String,
    val secondaryWeaponId: String?,
) {
    init {
        require(primaryWeaponId.isNotBlank()) { "primaryWeaponId must not be blank" }
        require(secondaryWeaponId == null || secondaryWeaponId.isNotBlank()) { "secondaryWeaponId must be null or non-blank" }
        require(secondaryWeaponId == null || primaryWeaponId != secondaryWeaponId) { "primary and secondary weapon ids must differ" }
    }

    fun forSelected(selectedWeaponId: String?): ActiveVehicleWeaponPair? {
        return if (selectedWeaponId != null && (selectedWeaponId == primaryWeaponId || selectedWeaponId == secondaryWeaponId)) {
            ActiveVehicleWeaponPair(primaryWeaponId, secondaryWeaponId)
        } else {
            null
        }
    }
}
