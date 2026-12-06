package com.atsuishio.superbwarfare.api.projectile.impact

interface ProjectileImpactDamagePolicy {
    fun suppressesNativeVehicleModuleDamage(): Boolean
}
