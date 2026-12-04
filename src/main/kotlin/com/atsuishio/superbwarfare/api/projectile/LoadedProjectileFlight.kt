package com.atsuishio.superbwarfare.api.projectile

import net.minecraft.world.phys.Vec3
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.nextDown

internal object LoadedProjectileFlight {
    fun floorPoint(from: Vec3, to: Vec3, floorY: Int): Vec3? {
        val floor = floorY.toDouble()
        if (from.y <= floorY) {
            return if (to.y <= floor) Vec3(from.x, floor, from.z) else null
        }
        if (to.y > floor) {
            return null
        }
        val t = (from.y - floor) / (from.y - to.y)
        return Vec3(from.x + t * (to.x - from.x), floor, from.z + t * (to.z - from.z))
    }

    inline fun crossesGap(from: Vec3, to: Vec3, loaded: (Int, Int) -> Boolean): Boolean {
        visitColumns(from, to) { x, z ->
            if (!loaded(x, z)) {
                return true
            }
        }
        return false
    }

    inline fun firstLoadedEntry(from: Vec3, to: Vec3, loaded: (Int, Int) -> Boolean): Vec3? {
        visitColumns(from, to) { x, z ->
            if (loaded(x, z)) {
                val dx = to.x - from.x
                val dz = to.z - from.z
                val t = max(
                    0.0,
                    max(entryFraction(x * 16.0, from.x, dx), entryFraction(z * 16.0, from.z, dz))
                ).coerceAtMost(1.0)
                val point = from.lerp(to, t)
                return Vec3(
                    point.x.coerceIn(x * 16.0, (x * 16.0 + 16.0).nextDown()),
                    point.y,
                    point.z.coerceIn(z * 16.0, (z * 16.0 + 16.0).nextDown())
                )
            }
        }
        return null
    }

    private fun entryFraction(min: Double, start: Double, delta: Double): Double {
        return when {
            delta > 0.0 -> (min - start) / delta
            delta < 0.0 -> (min + 16.0 - start) / delta
            else -> 0.0
        }
    }

    private inline fun visitColumns(from: Vec3, to: Vec3, visit: (Int, Int) -> Unit) {
        var x = column(from.x)
        var z = column(from.z)
        val lastX = column(to.x)
        val lastZ = column(to.z)
        val stepX = lastX.compareTo(x)
        val stepZ = lastZ.compareTo(z)
        val dx = abs(to.x - from.x)
        val dz = abs(to.z - from.z)

        while (true) {
            visit(x, z)
            if (x == lastX && z == lastZ) {
                return
            }
            if (x == lastX) {
                z += stepZ
            } else if (z == lastZ) {
                x += stepX
            } else {
                val boundaryX = (x + if (stepX > 0) 1 else 0) * 16.0
                val boundaryZ = (z + if (stepZ > 0) 1 else 0) * 16.0
                val alongX = abs(boundaryX - from.x) * dz
                val alongZ = abs(boundaryZ - from.z) * dx
                if (alongX <= alongZ) {
                    x += stepX
                }
                if (alongZ <= alongX) {
                    z += stepZ
                }
            }
        }
    }

    private fun column(position: Double): Int {
        val result = floor(floor(position) / 16.0)
        require(result >= -2.1474836E9f && result <= 2.147483647E9) {
            "Projectile movement has an invalid chunk coordinate at $position"
        }
        return result.toInt()
    }
}
