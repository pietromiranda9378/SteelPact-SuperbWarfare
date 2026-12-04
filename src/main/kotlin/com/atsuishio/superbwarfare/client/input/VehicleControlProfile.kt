package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import net.minecraft.world.entity.player.Player

enum class VehicleControlProfile {
    LAND,
    PLANE,
    HELICOPTER,
    DRONE;

    companion object {
        fun resolve(player: Player): VehicleControlProfile? {
            if (!player.isAlive || player.isSpectator) {
                return null
            }
            val vehicle = player.vehicle as? VehicleEntity
            if (vehicle == null || vehicle.firstPassenger != player) {
                return if (controlsLinkedDrone(player)) DRONE else null
            }
            return if (!vehicle.isRemoved && !vehicle.isWreck) {
                classify(vehicle.vehicleType, vehicle.isFixedWingFlightVehicle)
            } else {
                null
            }
        }

        fun classify(type: VehicleType?, fixedWing: Boolean): VehicleControlProfile {
            return when {
                fixedWing || type == VehicleType.AIRPLANE -> PLANE
                type === VehicleType.HELICOPTER -> HELICOPTER
                type === VehicleType.DRONE -> DRONE
                else -> LAND
            }
        }

        fun controlsLinkedDrone(player: Player): Boolean {
            val stack = player.mainHandItem
            if (!stack.`is`(ModItems.MONITOR.get())) {
                return false
            }
            val tag = stack.tag ?: return false
            if (!tag.getBoolean("Using") || !tag.getBoolean("Linked")) {
                return false
            }
            val drone = EntityFindUtil.findDrone(player.level(), tag.getString("LinkedDrone")) ?: return false
            return !drone.isRemoved && !drone.isWreck
        }
    }
}
