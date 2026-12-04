package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.gson.JsonObject

object AircraftMissileLaunchers {
    const val CATEGORY: String = "MISSILE_LAUNCHER"
    const val WEAPON_SEAT: String = "WeaponSeat"
    const val WEAPON_SEATS: String = "WeaponSeats"

    @JvmStatic
    fun weaponSeat(definition: JsonObject?): Int {
        val element = definition?.get(WEAPON_SEAT)?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }
            ?: return 0
        return element.asInt.coerceIn(0, 31)
    }

    @JvmStatic
    fun weaponSeat(vehicle: VehicleEntity): Int {
        return weaponSeat(AircraftArmamentManager.definition(vehicle))
    }

    @JvmStatic
    fun weaponSeats(definition: JsonObject?): List<Int> {
        val primary = weaponSeat(definition)
        val extra = definition?.get(WEAPON_SEATS)
            ?.takeIf { it.isJsonArray }
            ?.asJsonArray
            ?.mapNotNull { element ->
                element.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }
                    ?.asInt
                    ?.takeIf { it in 0..31 }
            }
            ?: emptyList()
        return (listOf(primary) + extra).distinct()
    }

    @JvmStatic
    fun isWeaponSeat(definition: JsonObject?, seat: Int): Boolean {
        return seat >= 0 && weaponSeats(definition).contains(seat)
    }

    @JvmStatic
    fun isWeaponSeat(vehicle: VehicleEntity, seat: Int): Boolean {
        return isWeaponSeat(AircraftArmamentManager.definition(vehicle), seat)
    }

    @JvmStatic
    fun releasingSeat(definition: JsonObject?, shooterSeat: Int): Int {
        return if (isWeaponSeat(definition, shooterSeat)) shooterSeat else weaponSeat(definition)
    }
}
