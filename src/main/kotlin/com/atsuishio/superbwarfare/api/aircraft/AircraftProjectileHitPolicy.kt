package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType

object AircraftProjectileHitPolicy {
    @JvmStatic
    fun appliesTo(type: VehicleType?): Boolean = when (type) {
        VehicleType.AIRPLANE, VehicleType.HELICOPTER, VehicleType.DRONE -> true
        else -> false
    }

    @JvmStatic
    fun damageForCaliberMillimetres(caliber: Double?): Float? {
        return AircraftHitRules.gun(caliber)?.toFloat()
    }

    internal fun resolveDamage(caliber: Double?, directOverride: Float?): Float? {
        return directOverride?.takeIf { it.isFinite() && it > 0.0f }
            ?: damageForCaliberMillimetres(caliber)
    }

    internal fun nativeRoute(
        hasReceipt: Boolean,
        explosion: Boolean,
        directProjectile: Boolean
    ): AircraftProjectileDamageRoute {
        return when {
            hasReceipt -> AircraftProjectileDamageRoute.DUPLICATE
            !explosion && directProjectile -> AircraftProjectileDamageRoute.PHYSICAL_HIT
            else -> AircraftProjectileDamageRoute.UNRELATED
        }
    }
}
