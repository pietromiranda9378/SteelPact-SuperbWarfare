package com.atsuishio.superbwarfare.tools.blast

import com.atsuishio.superbwarfare.api.aircraft.AircraftProjectileHitReceipts
import net.minecraft.world.entity.Entity
import kotlin.math.max

object StruckVehicles {
    private const val KEY = "SbwStruckVehicles"
    private const val MAX = 16

    @JvmStatic
    fun mark(munition: Entity?, vehicle: Entity?) {
        mark(munition, vehicle, Double.POSITIVE_INFINITY)
    }

    @JvmStatic
    fun mark(munition: Entity?, vehicle: Entity?, damage: Double) {
        if (munition == null || vehicle == null || munition.level().isClientSide) return
        val data = munition.persistentData
        val set = data.getCompound(KEY)
        val key = vehicle.stringUUID
        if (set.contains(key) || set.size() < MAX) {
            val amount = if (!damage.isNaN() && damage >= 0.0) damage else 0.0
            val previous = if (set.contains(key)) set.getDouble(key) else 0.0
            set.putDouble(key, max(previous, amount))
            data.put(KEY, set)
        }
    }

    @JvmStatic
    fun struck(munition: Entity?, vehicle: Entity): Boolean =
        directDamage(munition, vehicle) != null

    @JvmStatic
    fun directDamage(munition: Entity?, vehicle: Entity): Double? {
        val data = munition?.persistentData ?: return null
        if (data.contains(KEY, 10)) {
            val set = data.getCompound(KEY)
            if (set.contains(vehicle.stringUUID)) {
                return set.getDouble(vehicle.stringUUID)
            }
        }
        if (AircraftProjectileHitReceipts.contains(data, vehicle.uuid)) {
            return Double.POSITIVE_INFINITY
        }
        return null
    }

    @JvmStatic
    fun remainingBlast(blastDamage: Double, direct: Double?): Double =
        if (direct == null) blastDamage else max(0.0, blastDamage - direct)
}
