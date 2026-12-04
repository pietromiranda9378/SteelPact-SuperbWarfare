package com.atsuishio.superbwarfare.api.aircraft

object AircraftSeekerDisplayPolicy {
    fun choose(channels: List<Channel>): Channel? {
        return channels.firstOrNull {
            it.category in setOf("AIR_TO_GROUND", "BOMB") &&
                it.mode == "GROUND_INFRARED" &&
                it.slot == "PRIMARY"
        }
            ?: channels.firstOrNull { it.category == "AIR_TO_AIR" && it.mode == "INFRARED" }
            ?: channels.firstOrNull { it.category == "AIR_TO_AIR" }
            ?: channels.firstOrNull()
    }

    data class Channel(
        val weaponId: String,
        val category: String,
        val mode: String,
        val slot: String
    )
}
