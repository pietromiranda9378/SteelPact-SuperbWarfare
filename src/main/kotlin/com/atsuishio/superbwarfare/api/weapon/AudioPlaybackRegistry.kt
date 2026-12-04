package com.atsuishio.superbwarfare.api.weapon

import java.util.UUID

class AudioPlaybackRegistry<T>(private val stopInstance: (T) -> Unit) {
    private val active = LinkedHashMap<UUID, T>()
    private val retired = LinkedHashSet<UUID>()

    fun start(id: UUID, createAndPlay: () -> T): Boolean {
        if (active.containsKey(id) || retired.contains(id)) {
            return false
        }
        if (active.size >= MAX_ACTIVE) {
            stop(active.keys.first())
        }
        active[id] = createAndPlay()
        return true
    }

    fun stop(id: UUID) {
        active.remove(id)?.let(stopInstance)
        retire(id)
    }

    fun retire(id: UUID) {
        active.remove(id)
        retired.add(id)
        while (retired.size > MAX_RETIRED) {
            retired.remove(retired.first())
        }
    }

    fun stopMatching(predicate: (T) -> Boolean) {
        active.filterValues(predicate).keys.forEach { stop(it) }
    }

    fun forEachActive(action: (T) -> Unit) {
        active.values.forEach(action)
    }

    fun clear() {
        active.values.forEach(stopInstance)
        active.clear()
        retired.clear()
    }

    internal fun activeCount(): Int = active.size

    companion object {
        private const val MAX_ACTIVE: Int = 512
        private const val MAX_RETIRED: Int = 2048
    }
}
