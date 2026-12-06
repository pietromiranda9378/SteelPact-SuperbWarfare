package com.atsuishio.superbwarfare.api.vehicle.flight

import net.minecraft.world.phys.Vec3
import org.joml.Quaternionf
import org.joml.Vector3f
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sqrt

object WreckDebrisPhysics {
    const val AIR_DRAG: Double = 0.998
    const val CONTACT_SLOP: Double = 0.18
    const val FUSELAGE_FRICTION: Double = 0.55
    const val WING_FRICTION: Double = 0.65
    const val GROUND_PLOW: Double = 0.985
    const val STEP_HEIGHT: Double = 1.05
    const val STEP_RETENTION: Double = 0.9
    const val SCRAPE_SPEED: Double = 0.02
    const val CAPTURE_IMPULSE: Double = 0.1
    const val LATE_CAPTURE_TICKS: Long = 3L
    const val TIP_ACCEL: Float = 0.008F
    const val TIP_MAX: Float = 0.1F
    const val SUPPORT_BAND: Double = 0.06
    const val SUPPORT_MARGIN: Double = 0.03
    const val FRAGMENT_GROUND_TICKS: Int = 200
    const val WRECK_LIFETIME_TICKS: Int = 400

    fun deflect(incoming: Vec3, contactNormal: Vec3): Vec3 {
        val normal = contactNormal.normalize()
        val approach = incoming.dot(normal)
        if (approach >= 0.0) {
            return incoming
        }
        val tangent = incoming.subtract(normal.scale(approach))
        val glancing = (tangent.length() / incoming.length().coerceAtLeast(1.0E-9)).coerceIn(0.0, 1.0)
        return tangent.scale(0.82 + 0.12 * glancing).add(normal.scale((-approach * 0.035 * glancing).coerceAtMost(0.035)))
    }

    fun slide(velocity: Vec3, friction: Double, gravity: Double): Vec3 {
        val speed = velocity.horizontalDistance()
        if (speed < 1.0E-9) {
            return Vec3(0.0, velocity.y, 0.0)
        }
        val next = (speed * GROUND_PLOW - friction * gravity).coerceAtLeast(0.0)
        return Vec3(velocity.x * next / speed, velocity.y, velocity.z * next / speed)
    }

    fun slidingSpeedAfter(speed: Double, ticks: Long, friction: Double, gravity: Double): Double {
        var current = speed.coerceAtLeast(0.0)
        var remaining = ticks.coerceIn(0L, 1200L)
        while (remaining-- > 0L && current > 0.0) {
            current = (current * AIR_DRAG * GROUND_PLOW - friction * gravity).coerceAtLeast(0.0)
        }
        return current
    }

    fun lateCaptureVelocity(stored: Vec3, elapsed: Long, friction: Double, gravity: Double): Vec3 {
        if (elapsed <= LATE_CAPTURE_TICKS) {
            return stored
        }
        val impacted = deflect(stored, Vec3(0.0, 1.0, 0.0))
        val speed = impacted.horizontalDistance()
        if (speed < 1.0E-9) {
            return Vec3.ZERO
        }
        val kept = slidingSpeedAfter(speed, elapsed, friction, gravity) / speed
        return Vec3(impacted.x * kept, 0.0, impacted.z * kept)
    }

    private fun axis(index: Int): Vector3f = when (index) {
        0 -> Vector3f(1.0F, 0.0F, 0.0F)
        1 -> Vector3f(0.0F, 1.0F, 0.0F)
        else -> Vector3f(0.0F, 0.0F, 1.0F)
    }

    fun verticalAxis(orientation: Quaternionf, normal: Vec3): Int {
        val up = Vector3f(normal.x.toFloat(), normal.y.toFloat(), normal.z.toFloat()).normalize()
        return (0..2).maxBy { index -> abs(orientation.transform(axis(index)).dot(up)) }
    }

    fun restAxis(orientation: Quaternionf, normal: Vec3, halfExtents: Vec3?, rest: Rest = Rest.ANY): Int {
        val up = Vector3f(normal.x.toFloat(), normal.y.toFloat(), normal.z.toFloat()).normalize()
        val alignment: (Int) -> Float = { index -> abs(orientation.transform(axis(index)).dot(up)) }
        val extents = halfExtents?.let { doubleArrayOf(it.x, it.y, it.z) }
        val lowest = extents?.let { values -> rest.axes.minOf { values[it] } }
        val candidates = if (extents != null && lowest != null && lowest > 0.0) {
            rest.axes.filter { extents[it] <= lowest * 1.15 }
        } else {
            rest.axes.toList()
        }
        return candidates.maxBy(alignment)
    }

    fun restTarget(orientation: Quaternionf, normal: Vec3, halfExtents: Vec3?, rest: Rest = Rest.ANY): Quaternionf {
        val targetNormal = Vector3f(normal.x.toFloat(), normal.y.toFloat(), normal.z.toFloat()).normalize()
        val face = orientation.transform(axis(restAxis(orientation, normal, halfExtents, rest)))
        if (face.dot(targetNormal) < 0.0F) {
            face.negate()
        }
        return Quaternionf().rotationTo(face, targetNormal).mul(orientation).normalize()
    }

    fun settle(
        orientation: Quaternionf,
        normal: Vec3,
        fraction: Float,
        halfExtents: Vec3? = null,
        rest: Rest = Rest.ANY,
    ): Quaternionf = Quaternionf(orientation)
        .slerp(restTarget(orientation, normal, halfExtents, rest), fraction.coerceIn(0.0F, 1.0F))
        .normalize()

    fun overhang(contacts: List<Vec3>, margin: Double, hint: Vec3): Overhang? {
        if (contacts.isEmpty()) {
            return null
        }
        val hull = hull(contacts)
        val floorY = contacts.minOf { it.y }
        if (hull.size < 3) {
            val a = hull[0]
            val b = if (1 < hull.size) hull[1] else a
            val dx = b.x - a.x
            val dz = b.z - a.z
            val lenSq = dx * dx + dz * dz
            val t = if (lenSq < 1.0E-12) 0.0 else ((-a.x * dx - a.z * dz) / lenSq).coerceIn(0.0, 1.0)
            val pivot = Vec3(a.x + dx * t, floorY, a.z + dz * t)
            var lean = Vec3(-pivot.x, 0.0, -pivot.z)
            if (lean.lengthSqr() < 1.0E-8) {
                var fallback = Vec3(hint.x, 0.0, hint.z).takeIf { it.lengthSqr() > 1.0E-8 } ?: Vec3(1.0, 0.0, 0.0)
                if (lenSq >= 1.0E-12) {
                    val edge = Vec3(dx, 0.0, dz).normalize()
                    fallback = fallback.subtract(edge.scale(fallback.dot(edge))).takeIf { it.lengthSqr() > 1.0E-8 }
                        ?: Vec3(-edge.z, 0.0, edge.x)
                }
                lean = fallback
            }
            return Overhang(pivot, lean.normalize())
        }

        var inside = true
        var bestDistSq = Double.POSITIVE_INFINITY
        var bestPivot = Vec3.ZERO
        var bestOutward = Vec3.ZERO
        for (i in hull.indices) {
            val a = hull[i]
            val b = hull[(i + 1) % hull.size]
            val ex = b.x - a.x
            val ez = b.z - a.z
            val edge = sqrt(ex * ex + ez * ez)
            if (edge < 1.0E-9) continue
            if ((ex * -a.z - ez * -a.x) / edge < 0.0) {
                inside = false
            }
            val t = ((-a.x * ex - a.z * ez) / (edge * edge)).coerceIn(0.0, 1.0)
            val px = a.x + ex * t
            val pz = a.z + ez * t
            val distSq = px * px + pz * pz
            if (distSq < bestDistSq) {
                bestDistSq = distSq
                bestPivot = Vec3(px, floorY, pz)
                bestOutward = Vec3(ez / edge, 0.0, -ex / edge)
            }
        }
        if (inside && sqrt(bestDistSq) >= margin) {
            return null
        }
        val lean = if (!inside && bestDistSq > 1.0E-8) Vec3(-bestPivot.x, 0.0, -bestPivot.z).normalize() else bestOutward
        return Overhang(bestPivot, lean)
    }

    private fun hull(points: List<Vec3>): List<Vec3> {
        val sorted = points.sortedWith(compareBy({ it.x }, { it.z }))
        val unique = ArrayList<Vec3>()
        for (point in sorted) {
            if (unique.none { abs(it.x - point.x) < 1.0E-4 && abs(it.z - point.z) < 1.0E-4 }) {
                unique.add(point)
            }
        }
        if (unique.size <= 2) {
            return unique
        }
        fun cross(o: Vec3, a: Vec3, b: Vec3): Double = (a.x - o.x) * (b.z - o.z) - (a.z - o.z) * (b.x - o.x)

        val lower = ArrayList<Vec3>()
        for (point in unique) {
            while (lower.size >= 2 && cross(lower[lower.size - 2], lower[lower.size - 1], point) <= 1.0E-9) {
                lower.removeAt(lower.size - 1)
            }
            lower.add(point)
        }

        val upper = ArrayList<Vec3>()
        for (point in unique.asReversed()) {
            while (upper.size >= 2 && cross(upper[upper.size - 2], upper[upper.size - 1], point) <= 1.0E-9) {
                upper.removeAt(upper.size - 1)
            }
            upper.add(point)
        }

        lower.removeAt(lower.size - 1)
        upper.removeAt(upper.size - 1)
        val result = lower + upper
        return if (result.size >= 3) result else result.distinct()
    }

    fun flameStrength(age: Long, seed: Long): Float =
        (1.0 - (age - (120L + Math.floorMod(seed, 121L))).coerceAtLeast(0L) / 100.0).coerceIn(0.0, 1.0).toFloat()

    fun rearSectionImpulse(side: Int, impulse: Vec3, inherited: Vec3, forward: Vec3): Vec3 {
        if (side != 7 || forward.lengthSqr() <= 1.0E-6) {
            return impulse
        }
        val fwd = forward.normalize()
        val maxBackward = min(0.08, 0.12 * maxOf(0.0, inherited.dot(fwd)))
        val along = impulse.dot(fwd)
        return if (along < -maxBackward) impulse.add(fwd.scale(-maxBackward - along)) else impulse
    }

    data class Overhang(
        val pivot: Vec3,
        val lean: Vec3,
    )

    enum class Rest(val axes: IntArray) {
        ANY(intArrayOf(0, 1, 2)),
        FUSELAGE(intArrayOf(0, 1)),
        WING(intArrayOf(1)),
    }
}
