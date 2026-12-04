package com.atsuishio.superbwarfare.api.vehicle.render

import java.util.Collections
import java.util.IdentityHashMap

internal class FarVehicleRegistry<T>(
    private val capacity: Int,
    private val removed: (T) -> Boolean,
    private val accessible: (T) -> Boolean
) {
    private val entities: MutableSet<T> = Collections.newSetFromMap(IdentityHashMap())

    val size: Int
        get() = entities.size

    fun joined(entity: T) {
        if (!removed(entity) && entities.size < capacity) {
            entities.add(entity)
        }
    }

    fun left(entity: T) {
        if (removed(entity)) {
            entities.remove(entity)
        }
    }

    fun prune() {
        entities.removeIf { removed(it) }
    }

    fun visible(): List<T> {
        prune()
        return entities.filter(accessible)
    }

    fun clear() {
        entities.clear()
    }
}
