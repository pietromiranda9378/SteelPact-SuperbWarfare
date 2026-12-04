package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.gson.JsonObject
import net.minecraft.resources.ResourceLocation
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.min

object AircraftRearmPolicy {
    const val INTEGRATED_GUN_RELOAD_TICKS: Int = 1200
    const val REARM_DURATION_TICKS: Int = 300
    const val PARTIAL_CONFIRM_WINDOW_TICKS: Int = 200
    const val MAX_STOPPED_HORIZ_SPEED: Double = 0.05
    const val MAX_STOPPED_VERT_SPEED: Double = 0.1

    private val NON_GUN_TOKENS: List<String> = listOf(
        "rocket",
        "missile",
        "bomb",
        "hydra",
        "zuni",
        "ffar",
        "atgm",
        "torpedo",
        "pod",
        "agm",
        "aim",
        "mk8",
        "fab",
        "s5",
        "s8",
        "s13",
        "s24",
        "s25",
        "mighty_mouse",
        "sneb"
    )
    private val NON_GUN_PROJECTILE_TOKENS: List<String> = listOf(
        "rocket",
        "missile",
        "bomb",
        "agm",
        "torpedo",
        "atgm",
        "wire_guide",
        "tv_rocket"
    )

    @JvmStatic
    fun isStoppedOnGround(onGround: Boolean, dx: Double, dy: Double, dz: Double): Boolean {
        if (!onGround) return false
        if (!dx.isFinite() || !dy.isFinite() || !dz.isFinite()) return false
        return dx * dx + dz * dz <= MAX_STOPPED_HORIZ_SPEED * MAX_STOPPED_HORIZ_SPEED &&
            abs(dy) <= MAX_STOPPED_VERT_SPEED
    }

    @JvmStatic
    fun isStoppedOnGround(vehicle: VehicleEntity): Boolean {
        return vehicle.isAlive &&
            !vehicle.isWreck &&
            !vehicle.isRemoved &&
            isStoppedOnGround(
                vehicle.onGround(),
                vehicle.deltaMovement.x,
                vehicle.deltaMovement.y,
                vehicle.deltaMovement.z
            )
    }

    @JvmStatic
    @JvmOverloads
    fun isIntegratedAircraftGun(
        isAircraft: Boolean,
        weaponName: String?,
        builtInWeapons: Collection<String>,
        suspendedWeapons: Collection<String>,
        gunPodChannels: Collection<String>,
        turretChannels: Collection<String>,
        isNativeGunChannel: Boolean = true
    ): Boolean {
        if (!isAircraft || weaponName.isNullOrBlank()) return false
        if (AircraftStoreWeapons.mountId(weaponName) != null) return false
        if (AircraftGunPodGroups.isAlias(weaponName)) return false
        if (weaponName in gunPodChannels) return false
        if (weaponName in builtInWeapons) return true
        if (weaponName in turretChannels) return true
        return weaponName !in suspendedWeapons && isNativeGunChannel
    }

    @JvmStatic
    @JvmOverloads
    fun isIntegratedAircraftGun(
        vehicle: VehicleEntity,
        weaponName: String?,
        data: GunData? = null
    ): Boolean {
        if (!AircraftCountermeasures.isAircraft(vehicle)) return false
        if (weaponName.isNullOrBlank()) return false
        if (AircraftStoreWeapons.mountId(weaponName) != null || AircraftGunPodGroups.isAlias(weaponName)) return false

        val def = AircraftArmamentManager.definition(vehicle)
        val builtIn = def?.getAsJsonArray("BuiltInWeapons")?.map { it.asString } ?: emptyList()
        val suspended = def?.getAsJsonArray("SuspendedWeapons")?.map { it.asString } ?: emptyList()
        val gunPods = AircraftArmamentManager.gunPodChannels(vehicle, false)
        val turrets = turretWeaponChannels(vehicle, def)

        val isGunChannel = if (def == null || (weaponName !in builtIn && weaponName !in turrets && weaponName !in suspended)) {
            isNativeBulletOrAutocannon(data ?: vehicle.gunDataMap[weaponName], weaponName)
        } else {
            true
        }
        return isIntegratedAircraftGun(true, weaponName, builtIn, suspended, gunPods, turrets, isGunChannel)
    }

    private fun turretWeaponChannels(vehicle: VehicleEntity, def: JsonObject?): Set<String> {
        if (def == null) return emptySet()
        val out = LinkedHashSet<String>()
        for (mount in AircraftArmamentRegistry.mounts(def)) {
            val mountId = mount.get("Id")?.asString ?: continue
            val storeId = AircraftArmamentManager.equippedStoreId(vehicle, mountId) ?: continue
            val store = AircraftArmamentRegistry.stores[ResourceLocation.tryParse(storeId)] ?: continue
            if (store.get("Category")?.asString == "GUN_TURRET") {
                out.addAll(AircraftArmamentManager.nativeWeapons(mount, storeId))
            }
        }
        return out
    }

    internal fun isNativeBulletOrAutocannon(data: GunData?, weaponName: String): Boolean {
        val lower = weaponName.lowercase(Locale.ROOT)
        if (NON_GUN_TOKENS.any { it in lower }) return false
        val projectileId = data?.get(GunProp.PROJECTILE)?.itemId?.lowercase(Locale.ROOT) ?: ""
        return NON_GUN_PROJECTILE_TOKENS.none { it in projectileId }
    }

    @JvmStatic
    fun canInAirReload(shooter: Any?, data: GunData): Boolean {
        val vehicle = shooter as? VehicleEntity ?: return true
        return !AircraftCountermeasures.isAircraft(vehicle) ||
            isIntegratedAircraftGun(vehicle, data.vehicleWeaponIdentity, data)
    }

    @JvmStatic
    fun reloadDurationOverrideTicks(shooter: Any?, data: GunData): Int? {
        val vehicle = shooter as? VehicleEntity ?: return null
        if (!AircraftCountermeasures.isAircraft(vehicle)) return null
        return if (isIntegratedAircraftGun(vehicle, data.vehicleWeaponIdentity, data)) {
            INTEGRATED_GUN_RELOAD_TICKS
        } else {
            null
        }
    }

    @JvmStatic
    fun plan(
        lines: List<DemandLine>,
        availableItems: Map<String, Int>,
        exempt: Boolean
    ): Plan {
        val activeLines = lines.filter { it.unitsMissing > 0 || it.freePylonRestore }
        if (activeLines.isEmpty()) {
            return Plan(Outcome.UP_TO_DATE, emptyMap(), emptyList(), emptyList(), emptyMap())
        }
        if (exempt) {
            return Plan(
                Outcome.FULL,
                emptyMap(),
                emptyList(),
                activeLines.map { AllocatedLine(it, it.unitsMissing, 0) },
                emptyMap()
            )
        }

        val totalRequired = LinkedHashMap<String, Int>()
        for (line in activeLines) {
            val itemId = line.ammoItemId ?: continue
            val needed = line.itemsNeeded
            if (needed > 0) {
                totalRequired.merge(itemId, needed, Int::plus)
            }
        }

        val shortfalls = totalRequired.entries.mapNotNull { (itemId, needed) ->
            val have = (availableItems[itemId] ?: 0).coerceAtLeast(0)
            if (have >= needed) null else Shortfall(itemId, needed, have)
        }

        val pool = LinkedHashMap<String, Int>()
        for ((itemId, count) in availableItems) {
            if (count > 0) pool[itemId] = count
        }

        val allocations = ArrayList<AllocatedLine>(activeLines.size)
        val itemsToConsume = LinkedHashMap<String, Int>()
        var anyProgress = false

        for (line in activeLines) {
            val itemId = line.ammoItemId
            if (itemId == null || line.itemsNeeded == 0) {
                allocations.add(AllocatedLine(line, line.unitsMissing, 0))
                if (line.unitsMissing > 0 || line.freePylonRestore) {
                    anyProgress = true
                }
                continue
            }

            val freeUnits = min(line.unitsMissing, line.freeVirtualUnits.coerceAtLeast(0))
            val remainingUnits = (line.unitsMissing - freeUnits).coerceAtLeast(0)
            val haveItems = (pool[itemId] ?: 0).coerceAtLeast(0)
            val unitsPerItem = line.unitsPerItem.coerceAtLeast(1)
            val consumeItems = min(haveItems, ceil(remainingUnits.toDouble() / unitsPerItem.toDouble()).toInt())
            val addedUnits = freeUnits + min(remainingUnits, consumeItems * unitsPerItem)
            if (consumeItems > 0) {
                pool[itemId] = haveItems - consumeItems
                itemsToConsume.merge(itemId, consumeItems, Int::plus)
            }
            if (addedUnits > 0 || line.freePylonRestore) {
                allocations.add(AllocatedLine(line, addedUnits, consumeItems))
                anyProgress = true
            }
        }

        val outcome = when {
            shortfalls.isEmpty() -> Outcome.FULL
            anyProgress -> Outcome.PARTIAL
            else -> Outcome.NONE
        }
        return Plan(outcome, totalRequired, shortfalls, allocations, itemsToConsume)
    }

    @JvmStatic
    fun formatMissing(shortfalls: List<Shortfall>, nameLookup: (String) -> String): String {
        return shortfalls.joinToString(", ") { s ->
            val name = nameLookup(s.ammoItemId)
            if (s.have > 0) "${s.needed}× $name (have ${s.have})" else "${s.needed}× $name"
        }
    }

    @JvmStatic
    fun partialPromptMessage(keyLabel: String): String {
        val label = if (keyLabel.isBlank()) "F" else keyLabel
        return "Partial re-arm possible. Press [$label] again to partially load your munitions."
    }

    data class AllocatedLine(
        val line: DemandLine,
        val unitsToRestore: Int,
        val itemsToConsume: Int
    )

    data class DemandLine(
        val id: String,
        val kind: LineKind,
        val unitsMissing: Int,
        val ammoItemId: String?,
        val unitsPerItem: Int = 1,
        val freeVirtualUnits: Int = 0,
        val freePylonRestore: Boolean = false
    ) {
        val itemsNeeded: Int
            get() {
                if (ammoItemId == null) return 0
                val netUnits = (unitsMissing - freeVirtualUnits).coerceAtLeast(0)
                return if (netUnits <= 0) 0 else ceil(netUnits.toDouble() / unitsPerItem.coerceAtLeast(1).toDouble()).toInt()
            }
    }

    enum class LineKind {
        PYLON_STORE,
        GUN_MAGAZINE,
        FLARES,
        CHAFF
    }

    enum class Outcome {
        UP_TO_DATE,
        FULL,
        PARTIAL,
        NONE
    }

    data class Plan(
        val outcome: Outcome,
        val totalRequired: Map<String, Int>,
        val shortfalls: List<Shortfall>,
        val allocations: List<AllocatedLine>,
        val itemsToConsume: Map<String, Int>
    ) {
        val needsWork: Boolean
            get() = outcome != Outcome.UP_TO_DATE
    }

    data class Shortfall(
        val ammoItemId: String,
        val needed: Int,
        val have: Int
    )
}
