package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponSelection
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.common.collect.MapMaker

object AircraftGunPodGroups {
    const val GROUP: String = "AircraftGunPods"
    const val MAX_GROUP_MEMBERS: Int = 24
    private val aliases: MutableMap<VehicleEntity, MutableMap<String, Alias>> = MapMaker().weakKeys().makeMap()

    fun equipped(vehicle: VehicleEntity): List<String> {
        return AircraftArmamentManager.gunPodChannels(vehicle, true)
    }

    fun isPod(vehicle: VehicleEntity, name: String): Boolean {
        return AircraftArmamentManager.gunPodChannels(vehicle, false).contains(name)
    }

    fun isAlias(name: String): Boolean {
        return name == GROUP || name.startsWith("$GROUP:")
    }

    fun members(vehicle: VehicleEntity, alias: String): List<String> {
        return AircraftArmamentManager.groupMembers(vehicle, alias).orEmpty()
    }

    fun loaded(vehicle: VehicleEntity, alias: String = GROUP): List<String> {
        return members(vehicle, alias).filter { (vehicle.gunDataMap[it]?.ammo?.get() ?: 0) > 0 }
    }

    fun data(vehicle: VehicleEntity, identity: String = GROUP): GunData? {
        val members = members(vehicle, identity)
        val first = members.firstOrNull()?.let { vehicle.gunDataMap[it] } ?: return null
        val entries = aliases.getOrPut(vehicle) { LinkedHashMap() }
        val previous = entries[identity]
        val data = if (previous?.source === first && previous.tick == vehicle.tickCount) {
            previous.data
        } else {
            first.copy().also {
                entries[identity] = Alias(first, vehicle.tickCount, identity, it)
            }
        }
        data.vehicleWeaponIdentity = identity
        val remaining = members.sumOf { vehicle.gunDataMap[it]?.ammo?.get() ?: 0 }
        if (data.ammo.get() != remaining) {
            data.ammo.set(remaining)
        }
        return data
    }

    fun presentation(vehicle: VehicleEntity, identity: String = GROUP): AircraftWeaponPresentation? {
        val members = members(vehicle, identity)
        if (members.isEmpty()) return null
        return AircraftWeaponPresentation(
            category = "CNN",
            label = "Gun pods",
            ammo = members.sumOf { vehicle.gunDataMap[it]?.ammo?.get() ?: 0 },
            capacity = members.sumOf { vehicle.gunDataMap[it]?.get(GunProp.MAGAZINE) ?: 0 },
        )
    }

    fun bank(selection: VehicleWeaponSelection): List<String>? {
        val vehicle = selection.vehicle
        val definition = AircraftArmamentManager.definition(vehicle) ?: return null
        if (isAlias(selection.weaponName)) return members(vehicle, selection.weaponName)
        if (selection.seatIndex != 0) return null

        val builtIn = definition.getAsJsonArray("BuiltInWeapons")?.map { it.asString } ?: emptyList()
        val own = vehicle.getWeaponIds(0)
        val group = members(selection.weaponName, builtIn, emptyList()) ?: return null
        return pilotBank(group, selection.weaponName) { name ->
            val index = own.indexOf(name)
            index >= 0 && pilotBankable(vehicle, index, name)
        }
    }

    internal fun pilotBank(builtIn: List<String>, selected: String, bankable: (String) -> Boolean): List<String>? {
        val bank = builtIn.filter(bankable)
        return if (selected in bank) bank else null
    }

    private fun pilotBankable(vehicle: VehicleEntity, index: Int, name: String): Boolean {
        val transform = vehicle.gunDataMap[name]?.get(GunProp.SHOOT_POS)?.transform
        return transform == "Vehicle" ||
            (transform == "WeaponStationBarrel" &&
                vehicle.isHullParentedPassengerWeaponStation &&
                vehicle.isPassengerWeaponStationWeapon(0, index))
    }

    fun pilotBankTypes(vehicle: VehicleEntity): Map<String, List<String>> {
        val definition = AircraftArmamentManager.definition(vehicle) ?: return emptyMap()
        val builtIn = definition.getAsJsonArray("BuiltInWeapons")?.map { it.asString } ?: return emptyMap()
        val own = vehicle.getWeaponIds(0)
        val pilotBank = builtIn.distinct().filter { name ->
            val index = own.indexOf(name)
            index >= 0 && vehicle.gunDataMap[name] != null && pilotBankable(vehicle, index, name)
        }
        return sameType(pilotBank) { name ->
            vehicle.gunDataMap[name]?.default?.name?.takeIf { it.isNotBlank() }
        }
    }

    fun pilotBankTwins(vehicle: VehicleEntity): Set<String> {
        return pilotBankTypes(vehicle).values.flatMapTo(HashSet()) { it.drop(1) }
    }

    internal fun sameType(bank: List<String>, type: (String) -> String?): Map<String, List<String>> {
        val byType = LinkedHashMap<String, MutableList<String>>()
        for (name in bank) {
            val key = type(name)?.let { "type:$it" } ?: "gun:$name"
            byType.getOrPut(key) { ArrayList() }.add(name)
        }
        return byType.values.associateBy { it.first() }
    }

    internal fun members(trigger: String, builtIn: List<String>, pods: List<String>): List<String>? {
        return when {
            trigger == GROUP -> pods.distinct()
            trigger in builtIn -> builtIn.distinct()
            else -> null
        }
    }

    private data class Alias(
        val source: GunData,
        val tick: Int,
        val identity: String,
        val data: GunData,
    )
}
