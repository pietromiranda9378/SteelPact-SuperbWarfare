package com.atsuishio.superbwarfare.api.projectile

import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.phys.Vec3
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

object ProjectileClearTerrain {
    @JvmStatic
    fun isClear(level: ServerLevel, from: Vec3, to: Vec3): Boolean {
        if (outsideTerrainHeight(from, to, level.minBuildHeight, level.maxBuildHeight)) {
            return true
        }
        val cov = coverage(level, from, to) { x, z -> level.chunkSource.getChunkNow(x, z) }
        return cov != Coverage.UNKNOWN
    }

    internal fun outsideTerrainHeight(from: Vec3, to: Vec3, minHeight: Int, maxHeight: Int): Boolean {
        val halo = 2.0 + abs(to.y - from.y) * 1.0E-7
        return (min(from.y, to.y) - halo >= maxHeight || max(from.y, to.y) + halo < minHeight) &&
            withinLimit(from) &&
            withinLimit(to)
    }

    internal inline fun coverage(
        level: Level,
        from: Vec3,
        to: Vec3,
        chunkAt: (Int, Int) -> LevelChunk?
    ): Coverage {
        return visit(from, to) { x, z, y0, y1 ->
            val chunk = chunkAt(x, z)
            if (chunk == null) {
                Coverage.NO_RESIDENT_COLUMN
            } else {
                val bottom = max(y0, level.minSection)
                val top = min(y1, level.maxSection - 1)
                for (y in bottom..top) {
                    if (!chunk.getSection(y - level.minSection).hasOnlyAir()) {
                        return Coverage.UNKNOWN
                    }
                }
                Coverage.ONLY_AIR
            }
        }
    }

    internal inline fun visit(
        from: Vec3,
        to: Vec3,
        column: (Int, Int, Int, Int) -> Coverage
    ): Coverage {
        if (!withinLimit(from) || !withinLimit(to)) {
            return Coverage.UNKNOWN
        }
        val x0 = Mth.floor(min(from.x, to.x) - 2.0) shr 4
        val x1 = Mth.floor(max(from.x, to.x) + 2.0) shr 4
        val z0 = Mth.floor(min(from.z, to.z) - 2.0) shr 4
        val z1 = Mth.floor(max(from.z, to.z) + 2.0) shr 4
        val y0 = Mth.floor(min(from.y, to.y) - 2.0) shr 4
        val y1 = Mth.floor(max(from.y, to.y) + 2.0) shr 4

        val cols = (x1.toLong() - x0 + 1L) * (z1.toLong() - z0 + 1L)
        if (cols > 256L || cols * (y1.toLong() - y0 + 1L) > 512L) {
            return Coverage.UNKNOWN
        }

        var result = Coverage.NO_RESIDENT_COLUMN
        for (x in x0..x1) {
            for (z in z0..z1) {
                when (column(x, z, y0, y1)) {
                    Coverage.UNKNOWN -> return Coverage.UNKNOWN
                    Coverage.ONLY_AIR -> result = Coverage.ONLY_AIR
                    Coverage.NO_RESIDENT_COLUMN -> Unit
                }
            }
        }
        return result
    }

    internal fun withinLimit(p: Vec3): Boolean {
        return abs(p.x) <= 3.0000001E7 && abs(p.y) <= 3.0000001E7 && abs(p.z) <= 3.0000001E7
    }

    internal enum class Coverage {
        NO_RESIDENT_COLUMN,
        ONLY_AIR,
        UNKNOWN
    }
}
