package com.atsuishio.superbwarfare.api.vehicle.render

import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

object FarTerrainPolicy {
    const val MAX_CHUNKS: Int = 2048
    const val GLOBAL_CHUNKS: Int = 8192
    const val MIN_ACQUISITION_RADIUS: Int = 160
    const val MAX_ACQUISITION_RADIUS: Int = 2560
    const val REQUEST_TTL: Long = 100L
    const val MAX_CHUNK_BYTES: Int = 1_044_480
    const val DISCOVERY_PER_TICK: Int = 8
    const val RENDER_PADDING_BLOCKS: Double = 16.0

    fun selectionDistance(distanceSquared: Double, retained: Boolean): Double =
        (sqrt(distanceSquared) - if (retained) RENDER_PADDING_BLOCKS else 0.0).coerceAtLeast(0.0)

    fun radius(clientChunks: Int, serverChunks: Int): Int =
        min(clientChunks.coerceIn(2, 32), serverChunks.coerceIn(2, 32)) * 5 * 16

    fun inside(px: Double, pz: Double, x: Double, z: Double, radius: Int): Boolean =
        !x.isInfinite() && !x.isNaN() && !z.isInfinite() && !z.isNaN() &&
            (x - px) * (x - px) + (z - pz) * (z - pz) <= radius.toDouble() * radius

    fun deferNative(
        distanceSquared: Double,
        viewChunks: Int,
        halfWidth: Double,
        enabled: Boolean,
        ridden: Boolean
    ): Boolean {
        if (!enabled || ridden) return false
        val safe = ((viewChunks.coerceAtLeast(2) - 1) * 16.0 - halfWidth.coerceAtLeast(0.0)).coerceAtLeast(0.0)
        return distanceSquared > safe * safe
    }

    fun key(x: Int, z: Int): Long = (x.toLong() and 0xFFFFFFFFL) or (z.toLong() shl 32)

    fun x(key: Long): Int = key.toInt()

    fun z(key: Long): Int = (key shr 32).toInt()

    fun chunk(value: Double): Int = floor(value / 16.0).toInt()

    fun corridor(px: Double, pz: Double, x: Double, z: Double): Set<Long> =
        coverage(px, pz, x, z, x, z)

    fun boundedUnion(current: Set<Long>, addition: Set<Long>, limit: Int = MAX_CHUNKS): Set<Long>? {
        val addedCount = addition.count { it !in current }
        if (addedCount + current.size > limit) return null
        return LongLinkedOpenHashSet(current).apply { addAll(addition) }
    }

    fun coverage(px: Double, pz: Double, minX: Double, minZ: Double, maxX: Double, maxZ: Double): Set<Long> {
        val result = LongLinkedOpenHashSet()
        for (required in renderCoverage(px, pz, minX, minZ, maxX, maxZ)) {
            for (dx in -1..1) {
                for (dz in -1..1) {
                    result.add(key(x(required) + dx, z(required) + dz))
                    if (result.size > MAX_CHUNKS) return result
                }
            }
        }
        return result
    }

    fun renderCoverage(px: Double, pz: Double, minX: Double, minZ: Double, maxX: Double, maxZ: Double): Set<Long> =
        requiredCoverage(
            px,
            pz,
            minX - RENDER_PADDING_BLOCKS,
            minZ - RENDER_PADDING_BLOCKS,
            maxX + RENDER_PADDING_BLOCKS,
            maxZ + RENDER_PADDING_BLOCKS
        )

    fun requiredCoverage(px: Double, pz: Double, minX: Double, minZ: Double, maxX: Double, maxZ: Double): Set<Long> {
        val xs = doubleArrayOf(px, minX, minX, maxX, maxX)
        val zs = doubleArrayOf(pz, minZ, maxZ, minZ, maxZ)
        val epsilon = 1.0e-7
        val result = LongLinkedOpenHashSet()
        val minCz = chunk(zs.min() - epsilon)
        val maxCz = chunk(zs.max() + epsilon)
        for (cz in minCz..maxCz) {
            val lowZ = cz * 16.0 - epsilon
            val highZ = (cz + 1) * 16.0 + epsilon
            var lowX = Double.POSITIVE_INFINITY
            var highX = Double.NEGATIVE_INFINITY
            for (i in xs.indices) {
                if (zs[i] in lowZ..highZ) {
                    lowX = min(lowX, xs[i])
                    highX = max(highX, xs[i])
                }
                for (j in i + 1 until xs.size) {
                    if (zs[i] != zs[j]) {
                        for (edge in 0..1) {
                            val edgeZ = if (edge == 0) lowZ else highZ
                            val t = (edgeZ - zs[i]) / (zs[j] - zs[i])
                            if (t in 0.0..1.0) {
                                val atX = xs[i] + t * (xs[j] - xs[i])
                                lowX = min(lowX, atX)
                                highX = max(highX, atX)
                            }
                        }
                    }
                }
            }
            if (lowX <= highX) {
                val minCx = chunk(lowX - epsilon)
                val maxCx = chunk(highX + epsilon)
                for (cx in minCx..maxCx) {
                    result.add(key(cx, cz))
                    if (result.size > MAX_CHUNKS) return result
                }
            }
        }
        return result
    }
}
