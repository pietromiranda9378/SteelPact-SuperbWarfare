package com.atsuishio.superbwarfare.api.vehicle.flight

import com.atsuishio.superbwarfare.tools.OBB
import kotlin.math.max
import kotlin.math.min
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3

internal object FixedWingGearSupport {
    const val CONTACT_EPSILON = 1.0E-6

    fun rotationCreatedFloorOverlap(
        body: FixedWingContactSweep.Body,
        previous: FixedWingContactSweep.Body?,
        contact: FixedWingContactSweep.Contact,
        movement: Vec3,
        obstacle: AABB,
        supportPlane: Double?
    ): Boolean {
        if (previous == null ||
            supportPlane == null ||
            !contact.initiallyOverlapping ||
            movement.y <= 0.0 ||
            obstacle.maxY > supportPlane + 0.00501 ||
            body.bounds.minY + movement.y < obstacle.maxY - 1.0E-7
        ) {
            return false
        }
        val prevContact = previous.sweep(Vec3.ZERO, obstacle)
        return (prevContact?.penetrationDepth ?: 0.0) <= 1.0E-7
    }

    fun supportHeight(gear: List<OBB>, terrain: List<AABB>, movement: Vec3, rotationLift: Double): Double? {
        require(rotationLift.isFinite() && rotationLift in 0.0..0.5)
        if (movement.y > rotationLift + CONTACT_EPSILON) return null

        val start = Vec3(movement.x, rotationLift + CONTACT_EPSILON, movement.z)
        val fall = Vec3(0.0, min(movement.y, 0.0) - start.y - CONTACT_EPSILON, 0.0)
        var support: Double? = null

        for (wheel in gear) {
            val body = FixedWingContactSweep.Body(wheel.move(start))
            for (obstacle in terrain) {
                if (!body.bounds.expandTowards(fall).intersects(obstacle)) continue
                val contact = body.sweep(fall, obstacle) ?: continue
                if (contact.penetrationDepth > CONTACT_EPSILON) continue

                val y = obstacle.maxY
                val face = listOf(
                    Vec3(obstacle.minX, y, obstacle.minZ),
                    Vec3(obstacle.maxX, y, obstacle.minZ),
                    Vec3(obstacle.maxX, y, obstacle.maxZ),
                    Vec3(obstacle.minX, y, obstacle.maxZ)
                )
                if (body.contactPatch(face, fall.scale(contact.fraction)).isNotEmpty()) {
                    val h = start.y + fall.y * contact.fraction
                    if (h >= movement.y - CONTACT_EPSILON && h <= rotationLift + CONTACT_EPSILON) {
                        support = if (support == null) h else max(support, h)
                    }
                }
            }
        }
        return support
    }
}
