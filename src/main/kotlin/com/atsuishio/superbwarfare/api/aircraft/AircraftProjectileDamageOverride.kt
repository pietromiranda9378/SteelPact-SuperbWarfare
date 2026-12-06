package com.atsuishio.superbwarfare.api.aircraft

fun interface AircraftProjectileDamageOverride {
    fun aircraftDirectHitDamage(targetMaxHealth: Float): Float
}
