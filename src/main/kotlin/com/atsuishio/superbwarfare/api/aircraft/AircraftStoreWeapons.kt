package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.data.CustomData
import com.atsuishio.superbwarfare.data.DataLoader
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.google.common.collect.MapMaker
import com.google.gson.JsonObject
import net.minecraft.world.item.ItemStack
import kotlin.math.max

object AircraftStoreWeapons {
    const val PREFIX: String = "AircraftStore:"
    const val RELEASE_INTERVAL_TICKS: Int = 2
    const val RELEASE_RPM: Int = 600
    private val cache: MutableMap<VehicleEntity, MutableMap<String, Cached>> =
        MapMaker().weakKeys().makeMap()

    private fun withReleaseRate(profile: DefaultGunData, capacity: Int): DefaultGunData {
        return runCatching {
            val json = DataLoader.JSON
            val copy = json.decodeFromJsonElement(
                DefaultGunData.serializer(),
                json.encodeToJsonElement(DefaultGunData.serializer(), profile)
            )
            copy.rpm = RELEASE_RPM
            copy.magazine = max(1, capacity)
            copy.emptyReloadTime = 0
            copy.normalReloadTime = 0
            copy
        }.getOrDefault(profile)
    }

    fun mountId(weapon: String): String? {
        return if (weapon.startsWith(PREFIX)) weapon.removePrefix(PREFIX) else null
    }

    internal fun launchable(store: JsonObject): Boolean {
        return when (store.get("Category")?.asString) {
            "LASER_GUIDED", "COMMAND_GUIDED" -> true
            "AIR_TO_AIR", "AIR_TO_GROUND", "ANTI_RADIATION" -> store.has("Guidance")
            "BOMB" -> store.has("Bomb")
            "CRUISE" -> store.has("Flight")
            else -> false
        }
    }

    fun ids(vehicle: VehicleEntity, seat: Int, native: List<String>): List<String> {
        val definition = AircraftArmamentManager.definition(vehicle) ?: return native
        val storeIds = if (AircraftMissileLaunchers.isWeaponSeat(definition, seat)) {
            AircraftArmamentRegistry.mounts(definition).map { "$PREFIX${it.get("Id").asString}" }
        } else {
            emptyList()
        }
        return native + storeIds + AircraftArmamentManager.gunPodAliases(vehicle, seat, native)
    }

    fun available(vehicle: VehicleEntity, weapon: String): Boolean {
        val id = mountId(weapon) ?: return false
        val store = AircraftArmamentManager.equippedStore(vehicle, id) ?: return false
        return launchable(store) && AircraftArmamentManager.mountRemaining(vehicle, id) > 0
    }

    fun data(vehicle: VehicleEntity, weapon: String): GunData? {
        if (AircraftGunPodGroups.isAlias(weapon)) {
            return AircraftGunPodGroups.data(vehicle, weapon)
        }
        val id = mountId(weapon) ?: return null
        val members = AircraftArmamentManager.groupMembers(vehicle, weapon) ?: return null
        val store = AircraftArmamentManager.equippedStore(vehicle, id) ?: return null
        val capacity = members.sumOf { member ->
            val memberId = mountId(member)
            if (memberId == null) 0 else AircraftArmamentManager.mountCapacity(vehicle, memberId)
        }

        val perVehicle = cache.getOrPut(vehicle) { LinkedHashMap() }
        var cached = perVehicle[weapon]
        if (cached?.store != store || cached.capacity != capacity) {
            val profile = if (store.get("Category")?.asString == "COMMAND_GUIDED") {
                val base = CustomData.GUN_DATA.get(store.get("LaunchGunProfile")?.asString)
                    ?: return null
                withReleaseRate(base, capacity)
            } else {
                DefaultGunData().apply {
                    name = store.get("Name").asString
                    magazine = capacity
                    rpm = RELEASE_RPM
                    projectileAmount = 1
                    defaultFireMode = "Semi"
                }
            }
            cached = Cached(
                store = store,
                capacity = capacity,
                data = GunData.from(ItemStack(ModItems.VEHICLE_GUN.get())) { profile }
            )
            perVehicle[weapon] = cached
        }

        val gunData = cached.data
        gunData.vehicleWeaponIdentity = weapon
        val remaining = members.sumOf { member ->
            val memberId = mountId(member)
            if (memberId == null) 0 else AircraftArmamentManager.mountRemaining(vehicle, memberId)
        }
        if (gunData.ammo.get() != remaining) {
            gunData.ammo.set(remaining)
        }
        return gunData
    }

    fun clear() {
        cache.clear()
    }

    private data class Cached(
        val store: JsonObject,
        val capacity: Int,
        val data: GunData
    )
}
