package com.atsuishio.superbwarfare.api.vehicle.flight

import kotlin.math.abs
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3

internal object FixedWingContactSurface {
    private const val EPSILON = 1.0E-7
    private const val MAX_FRAGMENTS = 128

    class Budget(var remaining: Int = 32768)

    data class Result(val normal: Vec3?, val complete: Boolean)

    fun resolve(
        body: FixedWingContactSweep.Body,
        movement: Vec3,
        obstacle: AABB,
        contact: FixedWingContactSweep.Contact,
        terrain: List<AABB>,
        budget: Budget,
        allowGearSupportPoint: Boolean = false,
        preferUpwardSupport: Boolean = false
    ): Result {
        var best: Vec3? = null
        var bestSpeed = Double.NEGATIVE_INFINITY

        for (axis in 0 until 3) {
            val component = coordinate(contact.normal, axis)
            if (!contact.initiallyOverlapping && abs(component) < EPSILON) continue

            val signs = if (contact.initiallyOverlapping) listOf(false, true) else listOf(component > 0.0)
            for (positive in signs) {
                val plane = if (positive) upper(obstacle, axis) else lower(obstacle, axis)
                val u = (axis + 1) % 3
                val v = (axis + 2) % 3
                val face = listOf(
                    point(axis, plane, u, lower(obstacle, u), v, lower(obstacle, v)),
                    point(axis, plane, u, upper(obstacle, u), v, lower(obstacle, v)),
                    point(axis, plane, u, upper(obstacle, u), v, upper(obstacle, v)),
                    point(axis, plane, u, lower(obstacle, u), v, upper(obstacle, v))
                )
                val patch = body.contactPatch(face, movement.scale(contact.fraction))
                val supportPoint = allowGearSupportPoint &&
                    axis == 1 &&
                    positive &&
                    contact.normal.y > 0.5 &&
                    contact.penetrationDepth <= 1.0E-6 &&
                    movement.y < 0.0

                if (patch.isEmpty() || (contact.initiallyOverlapping && !hasArea(patch) && !supportPoint)) continue

                var fragments: List<List<Vec3>> = listOf(patch)
                for (neighbor in terrain) {
                    if (neighbor == obstacle) continue
                    budget.remaining--
                    if (budget.remaining < 0) return Result(best, false)

                    val crosses = if (positive) {
                        lower(neighbor, axis) <= plane + EPSILON && upper(neighbor, axis) > plane + EPSILON
                    } else {
                        upper(neighbor, axis) >= plane - EPSILON && lower(neighbor, axis) < plane - EPSILON
                    }
                    if (!crosses ||
                        upper(neighbor, u) < lower(obstacle, u) - EPSILON ||
                        lower(neighbor, u) > upper(obstacle, u) + EPSILON ||
                        upper(neighbor, v) < lower(obstacle, v) - EPSILON ||
                        lower(neighbor, v) > upper(obstacle, v) + EPSILON
                    ) {
                        continue
                    }

                    val next = ArrayList<List<Vec3>>()
                    for (fragment in fragments) {
                        budget.remaining--
                        if (budget.remaining < 0) return Result(best, false)
                        next.addAll(subtract(fragment, neighbor, u, v))
                        if (next.size > MAX_FRAGMENTS) return Result(best, false)
                    }
                    fragments = next
                    if (fragments.isEmpty()) break
                }

                if (fragments.any { !contact.initiallyOverlapping || hasArea(it) || supportPoint }) {
                    val normal = unit(axis, if (positive) 1.0 else -1.0)
                    if (preferUpwardSupport && axis == 1 && positive) {
                        return Result(normal, true)
                    }
                    val speed = -movement.dot(normal)
                    if (speed > bestSpeed) {
                        best = normal
                        bestSpeed = speed
                    }
                }
            }
        }
        return Result(best, true)
    }

    private fun hasArea(polygon: List<Vec3>): Boolean {
        if (polygon.size < 3) return false
        val origin = polygon.first()
        var area = Vec3.ZERO
        for (index in 1 until polygon.size - 1) {
            area = area.add(polygon[index].subtract(origin).cross(polygon[index + 1].subtract(origin)))
        }
        return area.lengthSqr() > 1.0E-18
    }

    private fun subtract(polygon: List<Vec3>, cover: AABB, u: Int, v: Int): List<List<Vec3>> {
        var inside = polygon
        val outside = ArrayList<List<Vec3>>()
        for (axis in listOf(u, v)) {
            for (positive in listOf(false, true)) {
                val normal = unit(axis, if (positive) 1.0 else -1.0)
                val limit = if (positive) upper(cover, axis) else -lower(cover, axis)
                val remainder = clip(inside, normal.scale(-1.0), -limit - 2.0 * EPSILON)
                if (remainder.isNotEmpty()) {
                    outside.add(remainder)
                }
                inside = clip(inside, normal, limit + EPSILON)
                if (inside.isEmpty()) break
            }
        }
        return outside
    }

    internal fun clip(polygon: List<Vec3>, normal: Vec3, limit: Double): List<Vec3> {
        if (polygon.isEmpty()) return emptyList()
        val result = ArrayList<Vec3>()
        var previous = polygon.last()
        var previousDistance = previous.dot(normal) - limit
        for (current in polygon) {
            val distance = current.dot(normal) - limit
            val previousInside = previousDistance <= EPSILON
            val currentInside = distance <= EPSILON
            if (previousInside != currentInside) {
                val t = (previousDistance / (previousDistance - distance)).coerceIn(0.0, 1.0)
                result.add(previous.add(current.subtract(previous).scale(t)))
            }
            if (currentInside) {
                result.add(current)
            }
            previous = current
            previousDistance = distance
        }
        return result
    }

    private fun coordinate(point: Vec3, axis: Int): Double = when (axis) {
        0 -> point.x
        1 -> point.y
        else -> point.z
    }

    private fun lower(box: AABB, axis: Int): Double = when (axis) {
        0 -> box.minX
        1 -> box.minY
        else -> box.minZ
    }

    private fun upper(box: AABB, axis: Int): Double = when (axis) {
        0 -> box.maxX
        1 -> box.maxY
        else -> box.maxZ
    }

    private fun unit(axis: Int, sign: Double): Vec3 = point(axis, sign, (axis + 1) % 3, 0.0, (axis + 2) % 3, 0.0)

    private fun point(a: Int, av: Double, b: Int, bv: Double, c: Int, cv: Double): Vec3 {
        val values = DoubleArray(3)
        values[a] = av
        values[b] = bv
        values[c] = cv
        return Vec3(values[0], values[1], values[2])
    }
}
