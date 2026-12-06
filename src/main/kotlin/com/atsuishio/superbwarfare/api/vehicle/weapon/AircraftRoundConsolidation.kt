package com.atsuishio.superbwarfare.api.vehicle.weapon

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.entity.Entity
import java.lang.Math.floorMod
import java.util.Locale

object AircraftRoundConsolidation {
    const val ENABLED = false
    const val MIN_RPM = 700
    const val WEIGHT = 2
    private const val TAG = "SBWRoundWeight"

    val GUN_ROUND_TYPES: Set<String> = setOf("superbwarfare:projectile", "superbwarfare:small_cannon_shell")
    private val requestedSlot: ThreadLocal<Int> = ThreadLocal.withInitial { 1 }
    private val launchSlot: ThreadLocal<Int> = ThreadLocal.withInitial { 1 }

    @JvmStatic
    fun applies(aircraft: Boolean, rpm: Int): Boolean = false

    @JvmStatic
    fun mark(projectile: Entity, weight: Int) {
        if (weight > 1) {
            projectile.persistentData.putInt(TAG, weight)
        } else {
            projectile.persistentData.remove(TAG)
        }
    }

    @JvmStatic
    fun weight(projectile: Entity?): Int {
        val tag = projectile?.persistentData ?: return 1
        val value = tag.getInt(TAG)
        return if (value in 2 until 3) value else 1
    }

    @JvmStatic
    fun tracerRound(sequence: Long, everyNth: Int, weight: Int): Boolean {
        if (everyNth <= 1) return true
        val span = weight.coerceIn(1, WEIGHT).toLong()
        val first = sequence * span
        for (index in 0L until span) {
            if (floorMod(first + index, everyNth.toLong()) == 0L) {
                return true
            }
        }
        return false
    }

    @JvmStatic
    fun isAircraftType(type: VehicleType?): Boolean {
        return type === VehicleType.AIRPLANE || type === VehicleType.HELICOPTER
    }

    @JvmStatic
    fun isAircraft(vehicle: VehicleEntity): Boolean {
        return isAircraftType(vehicle.vehicleType) || vehicle.isFixedWingFlightVehicle()
    }

    @JvmStatic
    fun isGunRound(projectileItemId: String?): Boolean {
        return projectileItemId != null && GUN_ROUND_TYPES.contains(projectileItemId.trim().lowercase(Locale.ROOT))
    }

    @JvmStatic
    fun scheduleWeight(aircraft: Boolean, rpm: Int, automatic: Boolean, gunRound: Boolean): Int {
        return if (automatic && gunRound && applies(aircraft, rpm)) WEIGHT else 1
    }

    @JvmStatic
    fun eventRpm(rpm: Int, weight: Int): Int {
        val span = weight.coerceIn(1, WEIGHT)
        return if (span != 1 && rpm > 0) ((rpm.toLong() + span - 1L) / span).toInt() else rpm
    }

    @JvmStatic
    fun affordableWeight(requested: Int, ammoCostPerRound: Int, availableAmmo: Int): Int {
        val span = requested.coerceIn(1, WEIGHT)
        return if (span != 1 && ammoCostPerRound > 0) (availableAmmo / ammoCostPerRound).coerceIn(1, span) else span
    }

    @JvmStatic
    fun extraAmmo(weight: Int, ammoCostPerRound: Int): Int {
        return ammoCostPerRound.coerceAtLeast(0) * (weight.coerceIn(1, WEIGHT) - 1)
    }

    fun <T> withRequestedWeight(weight: Int, action: () -> T): T = withWeight(requestedSlot, weight, action)

    @JvmStatic
    fun requestedWeight(): Int = requestedSlot.get()

    fun <T> withLaunchWeight(weight: Int, action: () -> T): T = withWeight(launchSlot, weight, action)

    @JvmStatic
    fun launchWeight(): Int = launchSlot.get()

    private fun <T> withWeight(slot: ThreadLocal<Int>, weight: Int, action: () -> T): T {
        val previous = slot.get()
        slot.set(weight.coerceIn(1, WEIGHT))
        return try {
            action()
        } finally {
            slot.set(previous)
        }
    }
}
