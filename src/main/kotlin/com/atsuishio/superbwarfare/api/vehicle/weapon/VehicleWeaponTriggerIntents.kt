package com.atsuishio.superbwarfare.api.vehicle.weapon

import java.util.UUID

internal class VehicleWeaponTriggerIntents<T, R>(
    private val currentSeat: (UUID) -> Int?,
    private val resolve: (UUID, VehicleWeaponSlot) -> R?,
) {
    private val primary = LinkedHashMap<UUID, Held<T>>()
    private val secondary = LinkedHashMap<UUID, Held<T>>()

    private fun entries(slot: VehicleWeaponSlot): LinkedHashMap<UUID, Held<T>> {
        return when (slot) {
            VehicleWeaponSlot.PRIMARY -> primary
            VehicleWeaponSlot.SECONDARY -> secondary
        }
    }

    fun retain(slot: VehicleWeaponSlot, controller: UUID, seatIndex: Int, payload: T) {
        require(seatIndex >= 0)
        entries(slot)[controller] = Held(seatIndex, payload)
    }

    fun release(slot: VehicleWeaponSlot, controller: UUID) {
        entries(slot).remove(controller)
    }

    fun holds(controller: UUID, seatIndex: Int, matches: (R, VehicleWeaponSlot) -> Boolean): Boolean {
        if (seatIndex < 0 || currentSeat(controller) != seatIndex) return false
        for (slot in VehicleWeaponSlot.entries) {
            val held = entries(slot)[controller] ?: continue
            if (held.seatIndex == seatIndex) {
                val resolved = resolve(controller, slot) ?: continue
                if (matches(resolved, slot)) return true
            }
        }
        return false
    }

    fun anyHolding(matches: (R, VehicleWeaponSlot) -> Boolean): Boolean {
        for (controller in primary.keys + secondary.keys) {
            val seat = currentSeat(controller) ?: continue
            if (holds(controller, seat, matches)) return true
        }
        return false
    }

    fun refresh(slot: VehicleWeaponSlot, unresolved: (UUID) -> Unit, activate: (R, T, VehicleWeaponSlot) -> Boolean) {
        val iterator = entries(slot).entries.iterator()
        while (iterator.hasNext()) {
            val (controller, held) = iterator.next()
            if (currentSeat(controller) != held.seatIndex) {
                iterator.remove()
                continue
            }
            val resolved = resolve(controller, slot)
            if (resolved == null) {
                iterator.remove()
                unresolved(controller)
            } else if (!activate(resolved, held.payload, slot)) {
                iterator.remove()
            }
        }
    }

    private data class Held<T>(
        val seatIndex: Int,
        val payload: T,
    )
}
