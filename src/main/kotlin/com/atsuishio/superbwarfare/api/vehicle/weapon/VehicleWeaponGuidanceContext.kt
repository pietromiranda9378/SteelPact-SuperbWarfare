package com.atsuishio.superbwarfare.api.vehicle.weapon

import net.minecraft.resources.ResourceLocation
import java.util.UUID

data class VehicleWeaponGuidanceContext(
    val launcherVehicleUUID: UUID,
    val launcherControllerUUID: UUID?,
    val seatIndex: Int,
    val weaponIndex: Int,
    val weaponName: String,
    val helicopterAtgm: Boolean,
    val roundId: ResourceLocation? = null,
) {
    init {
        require(seatIndex >= 0) { "seatIndex must be non-negative" }
        require(weaponIndex >= 0) { "weaponIndex must be non-negative" }
        require(weaponName.isNotBlank()) { "weaponName must not be blank" }
        require(!helicopterAtgm || roundId != null) { "helicopter ATGM guidance requires a typed projectile round id" }
        require(!helicopterAtgm || launcherControllerUUID != null) { "helicopter ATGM guidance requires an immutable launcher controller" }
    }
}
