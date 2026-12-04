package com.atsuishio.superbwarfare.api.projectile

import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet
import net.minecraft.core.SectionPos
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import kotlin.math.abs

internal object ProjectileCollisionFootprint {
    private const val MAX_PREVIEW_VOXELS: Double = 65536.0

    @JvmStatic
    fun clipChunks(from: Vec3, to: Vec3): Set<Long> {
        require(listOf(from.x, from.y, from.z, to.x, to.y, to.z).all { it.isFinite() })
        require(abs(to.x - from.x) + abs(to.y - from.y) + abs(to.z - from.z) <= MAX_PREVIEW_VOXELS) {
            "Warming preview is too large"
        }
        return BlockGetter.traverseBlocks(
            from,
            to,
            LongLinkedOpenHashSet(),
            { chunks, position ->
                chunks.add(ChunkPos.asLong(position.x shr 4, position.z shr 4))
                null
            },
            { it }
        )
    }

    @JvmStatic
    fun entityColumns(query: AABB): Set<Long> {
        require(listOf(query.minX, query.minY, query.minZ, query.maxX, query.maxY, query.maxZ).all { it.isFinite() })
        require(listOf(query.minX - 2.0, query.maxX + 2.0, query.minZ - 2.0, query.maxZ + 2.0).all { it >= -3.3554432E7 && it < 3.3554432E7 })
        val minX = SectionPos.posToSectionCoord(query.minX - 2.0)
        val maxX = SectionPos.posToSectionCoord(query.maxX + 2.0)
        val minZ = SectionPos.posToSectionCoord(query.minZ - 2.0)
        val maxZ = SectionPos.posToSectionCoord(query.maxZ + 2.0)
        require((maxX.toLong() - minX + 1L) * (maxZ.toLong() - minZ + 1L) <= Int.MAX_VALUE) {
            "Entity query column count cannot be represented by a JVM Set"
        }
        val chunks = LongLinkedOpenHashSet()
        for (x in minX..maxX) {
            for (z in minZ..maxZ) {
                chunks.add(ChunkPos.asLong(x, z))
            }
        }
        return chunks
    }
}
