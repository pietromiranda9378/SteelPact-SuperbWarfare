package com.atsuishio.superbwarfare.api.aircraft

import java.util.function.Function

object AircraftNativePayloadVisibility {
    @JvmStatic
    fun present(
        positions: Int,
        copies: Int,
        position: Int,
        channels: List<String>,
        ammo: Function<String, Int?>
    ): Boolean {
        if (positions != 1 || copies != 1 || position != 0 || channels.size != 1) return false
        val channel = channels[0]
        if (channel.isBlank()) return false
        val count = ammo.apply(channel) ?: return false
        return count > 0
    }
}
