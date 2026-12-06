package com.atsuishio.superbwarfare.tools.blast

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Explosion
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3

object BlastExposure {
    private const val VEHICLE_SAMPLES_PER_AXIS = 3

    @JvmStatic
    fun seenFraction(level: Level, center: Vec3, entity: Entity): Double =
        if (entity is VehicleEntity) {
            sampled(level, center, entity.boundingBox, VEHICLE_SAMPLES_PER_AXIS)
        } else {
            Explosion.getSeenPercent(center, entity).toDouble()
        }

    @JvmStatic
    fun sampled(level: Level, center: Vec3, box: AABB, perAxis: Int): Double {
        val steps = perAxis.coerceIn(1, 5)
        var clear = 0
        var total = 0
        for (i in 0 until steps) {
            val fx = if (steps == 1) 0.5 else i / (steps - 1.0)
            val px = box.minX + (box.maxX - box.minX) * (0.05 + 0.9 * fx)
            for (j in 0 until steps) {
                val fy = if (steps == 1) 0.5 else j / (steps - 1.0)
                val py = box.minY + (box.maxY - box.minY) * (0.05 + 0.9 * fy)
                for (k in 0 until steps) {
                    val fz = if (steps == 1) 0.5 else k / (steps - 1.0)
                    val pz = box.minZ + (box.maxZ - box.minZ) * (0.05 + 0.9 * fz)
                    total++
                    val hit = level.clip(
                        ClipContext(
                            Vec3(px, py, pz),
                            center,
                            ClipContext.Block.COLLIDER,
                            ClipContext.Fluid.NONE,
                            null,
                        ),
                    )
                    if (hit.type === HitResult.Type.MISS) {
                        clear++
                    }
                }
            }
        }
        return if (total == 0) 0.0 else clear.toDouble() / total
    }
}
