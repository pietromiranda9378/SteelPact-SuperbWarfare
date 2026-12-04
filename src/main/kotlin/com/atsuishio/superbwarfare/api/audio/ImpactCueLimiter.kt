package com.atsuishio.superbwarfare.api.audio

class ImpactCueLimiter @JvmOverloads constructor(
    private val minGapTicks: Long = 2L,
    private val cellBlocks: Int = 8
) {
    private val last = HashMap<Long, Long>()

    fun admit(clipHash: Int, x: Double, y: Double, z: Double, now: Long): Boolean {
        val cell = cellBlocks.toLong()
        val key = (clipHash.toLong() shl 32) xor
            (Math.floorDiv(x.toLong(), cell) * 73856093L) xor
            (Math.floorDiv(y.toLong(), cell) * 19349663L) xor
            (Math.floorDiv(z.toLong(), cell) * 83492791L)
        val previous = last[key]
        if (previous != null && now >= previous && now - previous < minGapTicks) {
            return false
        }
        last[key] = now
        if (last.size > MAX_ENTRIES) {
            last.entries.removeIf { now - it.value > minGapTicks }
        }
        return true
    }

    fun clear() {
        last.clear()
    }

    private companion object {
        const val MAX_ENTRIES: Int = 512
    }
}
