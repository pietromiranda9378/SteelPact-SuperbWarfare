package com.atsuishio.superbwarfare.api.internal

internal class OrderedProviderRegistry<K, V> {
    private var entries: Map<K, V> = emptyMap()

    fun register(key: K, value: V) {
        synchronized(this) {
            val next = LinkedHashMap(entries)
            next[key] = value
            entries = next
        }
    }

    fun unregister(key: K): Boolean {
        synchronized(this) {
            val present = entries.containsKey(key)
            if (present) {
                entries = entries - key
            }
            return present
        }
    }

    operator fun get(key: K): V? = entries[key]

    fun snapshot(): Map<K, V> = entries
}
