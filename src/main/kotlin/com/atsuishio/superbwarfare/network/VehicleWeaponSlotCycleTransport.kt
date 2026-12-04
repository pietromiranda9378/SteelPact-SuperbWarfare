package com.atsuishio.superbwarfare.network

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.send.CycleVehicleWeaponSlotMessage
import net.minecraft.network.Connection
import net.minecraft.server.level.ServerPlayer
import java.util.WeakHashMap

object VehicleWeaponSlotCycleTransport {
    const val MAX_SEAT_INDEX = 2047
    private val lastAcceptedSequence = WeakHashMap<Connection, Long>()

    @Synchronized
    @JvmStatic
    fun admit(player: ServerPlayer, message: CycleVehicleWeaponSlotMessage): Boolean {
        if (!player.isAlive || player.isSpectator || player.isRemoved) return false
        if (message.vehicleId < 0 ||
            message.seatIndex !in 0..MAX_SEAT_INDEX ||
            message.sequence <= 0L ||
            message.direction !in setOf(-1, 1)
        ) {
            return false
        }

        val vehicle = player.vehicle as? VehicleEntity ?: return false
        if (vehicle.id != message.vehicleId ||
            vehicle.uuid != message.vehicleUuid ||
            vehicle.level() !== player.level() ||
            vehicle.level().dimension().location() != message.dimension ||
            vehicle.isRemoved ||
            vehicle.isWreck
        ) {
            return false
        }

        if (vehicle.getSeatIndex(player) != message.seatIndex || vehicle.getNthEntity(message.seatIndex) !== player) {
            return false
        }

        val connection = player.connection.connection
        val previous = lastAcceptedSequence[connection]
        if (previous != null && message.sequence <= previous) {
            return false
        }

        lastAcceptedSequence[connection] = message.sequence
        return vehicle.cycleWeaponSlot(message.seatIndex, message.slot, message.direction)
    }
}
