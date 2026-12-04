package com.atsuishio.superbwarfare.api.vehicle.flight

import com.atsuishio.superbwarfare.tools.OBB
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.joml.Vector3d

internal object FixedWingContactSweep {
    private data class Axis(val x: Double, val y: Double, val z: Double, val radius: Double)

    data class Contact(
        val fraction: Double,
        val normal: Vec3,
        val initiallyOverlapping: Boolean,
        val penetrationDepth: Double = 0.0
    )

    class Body(box: OBB) {
        private val center = Vector3d(box.center)
        private val basis: Array<Vector3d> = box.axes
        private val extents = Vector3d(box.extents())
        private val axes: List<Axis>
        val bounds: AABB

        init {
            require(center.isFinite && extents.isFinite && extents.x >= 0.0 && extents.y >= 0.0 && extents.z >= 0.0)
            require(basis.all { it.isFinite && abs(it.lengthSquared() - 1.0) < 1.0E-6 })

            val world = arrayOf(
                Vector3d(1.0, 0.0, 0.0),
                Vector3d(0.0, 1.0, 0.0),
                Vector3d(0.0, 0.0, 1.0)
            )
            val candidates = ArrayList<Vector3d>(15)
            candidates.addAll(world)
            candidates.addAll(basis)
            for (local in basis) {
                for (fixed in world) {
                    candidates.add(local.cross(fixed, Vector3d()))
                }
            }

            axes = candidates
                .filter { it.lengthSquared() > 1.0E-12 }
                .map { unit ->
                    unit.mul(1.0 / sqrt(unit.lengthSquared()))
                    val radius = abs(unit.dot(basis[0])) * extents.x +
                        abs(unit.dot(basis[1])) * extents.y +
                        abs(unit.dot(basis[2])) * extents.z
                    Axis(unit.x, unit.y, unit.z, radius)
                }

            val rx = abs(basis[0].x) * extents.x + abs(basis[1].x) * extents.y + abs(basis[2].x) * extents.z
            val ry = abs(basis[0].y) * extents.x + abs(basis[1].y) * extents.y + abs(basis[2].y) * extents.z
            val rz = abs(basis[0].z) * extents.x + abs(basis[1].z) * extents.y + abs(basis[2].z) * extents.z
            bounds = AABB(
                center.x - rx, center.y - ry, center.z - rz,
                center.x + rx, center.y + ry, center.z + rz
            )
        }

        fun sweep(displacement: Vec3, obstacle: AABB): Contact? {
            require(displacement.x.isFinite() && displacement.y.isFinite() && displacement.z.isFinite())

            val boxCenter = obstacle.center
            val halfX = obstacle.xsize * 0.5
            val halfY = obstacle.ysize * 0.5
            val halfZ = obstacle.zsize * 0.5
            val rx = center.x - boxCenter.x
            val ry = center.y - boxCenter.y
            val rz = center.z - boxCenter.z

            var entry = 0.0
            var exit = 1.0
            var entryNormal = Vec3.ZERO
            var minimumPenetration = Double.POSITIVE_INFINITY
            var overlapNormal = Vec3.ZERO
            var overlapping = true

            for (axis in axes) {
                val radius = axis.radius + abs(axis.x) * halfX + abs(axis.y) * halfY + abs(axis.z) * halfZ
                val distance = rx * axis.x + ry * axis.y + rz * axis.z
                val velocity = displacement.x * axis.x + displacement.y * axis.y + displacement.z * axis.z
                val penetration = radius - abs(distance)
                if (penetration < -1.0E-9) {
                    overlapping = false
                }
                if (penetration < minimumPenetration) {
                    minimumPenetration = penetration
                    val sign = if (distance < 0.0) -1.0 else 1.0
                    overlapNormal = Vec3(axis.x * sign, axis.y * sign, axis.z * sign)
                }

                if (abs(velocity) < 1.0E-12) {
                    if (penetration < -1.0E-9) return null
                } else {
                    val t0 = (-radius - distance) / velocity
                    val t1 = (radius - distance) / velocity
                    val first = min(t0, t1)
                    val last = max(t0, t1)
                    if (first > entry) {
                        entry = first
                        val sign = if (velocity > 0.0) -1.0 else 1.0
                        entryNormal = Vec3(axis.x * sign, axis.y * sign, axis.z * sign)
                    }
                    exit = min(exit, last)
                    if (entry > exit + 1.0E-9) return null
                }
            }

            if (exit < 0.0 || entry > 1.0) return null
            if (!overlapping) {
                return Contact(entry.coerceIn(0.0, 1.0), entryNormal, initiallyOverlapping = false)
            }
            if (minimumPenetration <= 1.0E-8 && displacement.dot(overlapNormal) > 0.0) return null
            return Contact(0.0, overlapNormal, initiallyOverlapping = true, penetrationDepth = minimumPenetration.coerceAtLeast(0.0))
        }

        fun contactPatch(face: List<Vec3>, displacement: Vec3): List<Vec3> {
            var polygon = face
            val position = Vec3(center.x, center.y, center.z).add(displacement)
            for (axis in 0 until 3) {
                for (sign in listOf(-1.0, 1.0)) {
                    val normal = Vec3(basis[axis].x * sign, basis[axis].y * sign, basis[axis].z * sign)
                    polygon = FixedWingContactSurface.clip(polygon, normal, position.dot(normal) + extents.get(axis))
                    if (polygon.isEmpty()) return polygon
                }
            }
            return polygon
        }
    }
}
