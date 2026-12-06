package com.atsuishio.superbwarfare.api.vehicle.render

import java.util.UUID

internal class FarVehiclePublication<T>(private val identity: (T) -> UUID) {
    private val retained = LinkedHashMap<UUID, T>()

    fun reconcile(selected: Set<UUID>, updates: Iterable<T>): List<T> {
        retained.keys.retainAll(selected)
        for (value in updates) {
            val id = identity(value)
            if (id in selected) {
                retained[id] = value
            }
        }
        return selected.mapNotNull { retained[it] }
    }
}
