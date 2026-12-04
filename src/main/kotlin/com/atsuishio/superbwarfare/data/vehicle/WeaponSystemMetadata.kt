package com.atsuishio.superbwarfare.data.vehicle

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class WeaponSystemKind {
    AUTOCANNON,
    TANK_CANNON,
    HMG,
    LMG,
    ATGM,
    UNKNOWN,
}

@Serializable
data class WeaponSystemMetadata(
    @SerialName("Kind")
    val kind: WeaponSystemKind? = null,

    @SerialName("Systems")
    val systems: Map<String, WeaponSystemKind> = emptyMap(),
) {
    init {
        require(kind == null || systems.isEmpty()) { "use either Kind or Systems, not both" }
        require(systems.size <= 64) { "at most 64 weapon channels per vehicle metadata record" }
        require(systems.keys.all { CHANNEL_ID.matches(it) }) { "invalid weapon channel identity" }
    }

    companion object {
        private val CHANNEL_ID = Regex("[A-Za-z][A-Za-z0-9_.-]{0,95}")

        fun resolve(
            vehicleId: String?,
            channelId: String,
            projectileWeaponId: String?,
            lookup: (String) -> WeaponSystemMetadata?,
        ): WeaponSystemKind? {
            if (vehicleId != null) {
                lookup(vehicleId)?.systems?.get(channelId)?.let { return it }
            }
            if (projectileWeaponId != null) {
                lookup(projectileWeaponId)?.kind?.let { return it }
            }
            return null
        }
    }
}
