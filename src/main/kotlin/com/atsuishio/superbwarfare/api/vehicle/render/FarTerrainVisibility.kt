package com.atsuishio.superbwarfare.api.vehicle.render

import it.unimi.dsi.fastutil.HashCommon
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

object FarTerrainVisibility {
    data class Coverage(
        val chunks: Set<Long>,
        val sections: Set<Section>
    )

    data class Section(
        val chunk: Long,
        val y: Int
    ) {
        override fun hashCode(): Int = HashCommon.long2int(HashCommon.mix(chunk)) * 31 + y
    }

    @JvmStatic
    fun sections(camera: Vec3, bounds: AABB, minSection: Int, maxSection: Int): Set<Section> =
        coverage(camera, bounds, minSection, maxSection).sections

    fun coverage(camera: Vec3, bounds: AABB, minSection: Int, maxSection: Int): Coverage {
        val box = bounds.inflate(16.0)
        val result = LinkedHashSet<Section>()
        val footprint = FarTerrainPolicy.requiredCoverage(camera.x, camera.z, box.minX, box.minZ, box.maxX, box.maxZ)
        if (footprint.size > FarTerrainPolicy.MAX_CHUNKS) {
            return Coverage(footprint, result)
        }
        for (key in footprint) {
            var low = 0.0
            var high = 1.0

            fun atLeast(coefficient: Double, value: Double): Boolean {
                if (abs(coefficient) < 1.0e-12) {
                    return value <= 0.0
                }
                val t = value / coefficient
                if (coefficient > 0.0) {
                    low = max(low, t)
                } else {
                    high = min(high, t)
                }
                return low <= high
            }

            val x = FarTerrainPolicy.x(key) * 16.0
            val z = FarTerrainPolicy.z(key) * 16.0
            if (atLeast(box.maxX - camera.x, x - 1.0e-6 - camera.x) &&
                atLeast(camera.x - box.minX, camera.x - (x + 16.0 + 1.0e-6)) &&
                atLeast(box.maxZ - camera.z, z - 1.0e-6 - camera.z) &&
                atLeast(camera.z - box.minZ, camera.z - (z + 16.0 + 1.0e-6))
            ) {
                val ys = doubleArrayOf(
                    camera.y + low * (box.minY - camera.y),
                    camera.y + high * (box.minY - camera.y),
                    camera.y + low * (box.maxY - camera.y),
                    camera.y + high * (box.maxY - camera.y)
                )
                val bottom = max(minSection, floor((ys.min() - 1.0) / 16.0).toInt())
                val top = min(maxSection - 1, floor((ys.max() + 1.0) / 16.0).toInt())
                for (y in bottom..top) {
                    result.add(Section(key, y))
                }
            }
        }
        return Coverage(footprint, result)
    }
}
