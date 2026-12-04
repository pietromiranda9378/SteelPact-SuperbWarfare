package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player

object AircraftTerminalAccess {
    @JvmStatic
    fun canOpen(player: Player, entity: Entity): Boolean {
        val vehicle = entity as? VehicleEntity ?: return false
        if (player.vehicle != vehicle || vehicle.getSeatIndex(player) != 0 || vehicle.isWreck || vehicle.health <= 0.0f) {
            return false
        }
        return radarRange(player, entity) > 0 || gpsCapable(entity)
    }

    @JvmStatic
    fun gpsCapable(entity: Entity): Boolean {
        val vehicle = entity as? VehicleEntity ?: return false
        val definition = AircraftArmamentManager.definition(vehicle) ?: return false
        return AircraftArmamentRegistry.mounts(definition).any { mount ->
            val store = AircraftArmamentManager.equippedStore(vehicle, mount.get("Id").asString)
            store?.getAsJsonObject("Bomb")?.get("Mode")?.asString == "GPS" ||
                store?.get("Category")?.asString == "CRUISE"
        }
    }

    @JvmStatic
    fun radarRange(player: Player, entity: Entity): Int {
        val vehicle = entity as? VehicleEntity ?: return 0
        if (player.vehicle !== vehicle || vehicle.getSeatIndex(player) != 0 || vehicle.isWreck || vehicle.health <= 0.0f) {
            return 0
        }
        val radar = AircraftArmamentManager.definition(vehicle)?.getAsJsonObject("Radar") ?: return 0
        if (radar.get("Enabled")?.asBoolean != true) return 0
        val range = radar.get("Range")?.asInt ?: 500
        return range.takeIf { it in 16..5000 } ?: 0
    }
}
