package com.atsuishio.superbwarfare.api.projectile

import net.minecraft.world.level.ChunkPos
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

class BlockClipCache<C>(private val epochOf: (C) -> Int) {
    private var previous: ArrayList<Entry<C>> = ArrayList(0)
    private var current: ArrayList<Entry<C>> = ArrayList(9)

    var reused: Long = 0L
        private set

    var computed: Long = 0L
        private set

    fun clip(
        from: Vec3,
        to: Vec3,
        chunkAt: (Long) -> C?,
        compute: () -> BlockHitResult
    ): BlockHitResult {
        for (entry in previous) {
            if (entry.from == from && entry.to == to && valid(entry, chunkAt)) {
                reused++
                current.add(entry)
                return entry.result
            }
        }

        val result = compute()
        computed++
        val columns = columnsOf(from, to)
        val chunks = ArrayList<C?>(columns.size)
        val epochs = IntArray(columns.size)
        for (i in columns.indices) {
            val chunk = chunkAt(columns[i])
            chunks.add(chunk)
            if (chunk != null) {
                epochs[i] = epochOf(chunk)
            }
        }
        current.add(Entry(from, to, result, columns, chunks, epochs))
        return result
    }

    fun commit() {
        previous = current
        current = ArrayList(9)
    }

    private fun valid(entry: Entry<C>, chunkAt: (Long) -> C?): Boolean {
        for (i in entry.columns.indices) {
            val chunk = chunkAt(entry.columns[i])
            if (chunk != entry.chunks[i] || (chunk != null && epochOf(chunk) != entry.epochs[i])) {
                return false
            }
        }
        return true
    }

    companion object {
        fun columnsOf(from: Vec3, to: Vec3): LongArray {
            val minX = floor((min(from.x, to.x) - 1.0) / 16.0).toInt()
            val maxX = floor((max(from.x, to.x) + 1.0) / 16.0).toInt()
            val minZ = floor((min(from.z, to.z) - 1.0) / 16.0).toInt()
            val maxZ = floor((max(from.z, to.z) + 1.0) / 16.0).toInt()
            val out = LongArray((maxX - minX + 1) * (maxZ - minZ + 1))
            var i = 0
            for (x in minX..maxX) {
                for (z in minZ..maxZ) {
                    out[i++] = ChunkPos.asLong(x, z)
                }
            }
            return out
        }
    }

    private class Entry<C>(
        val from: Vec3,
        val to: Vec3,
        val result: BlockHitResult,
        val columns: LongArray,
        val chunks: List<C?>,
        val epochs: IntArray
    )
}
