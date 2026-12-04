package com.atsuishio.superbwarfare.api.vehicle.render

import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet

internal object FarTerrainDelivery {
    const val NEW_TICKETS_PER_TICK: Int = 8
    const val PACKETS_PER_TICK: Int = 8
    const val BYTES_PER_TICK: Int = 2_097_152

    fun prioritize(required: Set<Long>, desired: Set<Long>): Set<Long> {
        val result = LongLinkedOpenHashSet()
        for (key in required) {
            if (key in desired) {
                result.add(key)
            }
        }
        result.addAll(desired)
        return result
    }

    inline fun <K> forEachPrioritized(
        required: Map<K, Set<Long>>,
        resident: Map<K, Set<Long>>,
        visit: (K, Long) -> Unit
    ) {
        for ((level, chunks) in required) {
            val urgent = resident[level] ?: continue
            for (key in chunks) {
                if (key in urgent) {
                    visit(level, key)
                }
            }
        }
        for ((level, chunks) in resident) {
            val urgent = required[level]
            for (key in chunks) {
                if (urgent == null || key !in urgent) {
                    visit(level, key)
                }
            }
        }
    }

    fun appendWithinBudget(
        current: Set<Long>,
        addition: Iterable<Long>,
        shared: Set<Long>,
        globalUsed: Int,
        maxNewChunks: Int = 2048
    ): Set<Long> {
        val result = LongLinkedOpenHashSet(current)
        var extra = result.count { it !in shared }
        var added = 0
        for (key in addition) {
            if (added >= maxNewChunks) break
            if (key !in result && result.size < 2048 && (key in shared || globalUsed + extra < 8192)) {
                result.add(key)
                added++
                if (key !in shared) {
                    extra++
                }
            }
        }
        return result
    }
}
