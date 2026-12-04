package com.atsuishio.superbwarfare.api.vehicle.collision

import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo
import com.atsuishio.superbwarfare.tools.OBB
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4d
import org.joml.Quaterniond
import org.joml.Vector3d
import java.util.Collections
import kotlin.math.max
import kotlin.math.min

enum class AircraftCollisionRole {
    FUSELAGE,
    LANDING_GEAR
}

class AircraftCollisionPart internal constructor(
    val role: AircraftCollisionRole,
    val active: Boolean,
    private val center: Vec3,
    private val halfExtents: Vec3,
    rotation: Quaterniond,
    val wingSide: Int = 0,
    val onSection: Boolean = false
) {
    private val orientation = Quaterniond(rotation)

    val worldVertices: List<Vec3> = Collections.unmodifiableList(
        (0..7).map { corner ->
            val local = Vector3d(
                if ((corner and 1) == 0) -halfExtents.x else halfExtents.x,
                if ((corner and 2) == 0) -halfExtents.y else halfExtents.y,
                if ((corner and 4) == 0) -halfExtents.z else halfExtents.z
            )
            orientation.transform(local)
            Vec3(local.x + center.x, local.y + center.y, local.z + center.z)
        }
    )

    val worldBounds: AABB = AABB(
        worldVertices.minOf { it.x },
        worldVertices.minOf { it.y },
        worldVertices.minOf { it.z },
        worldVertices.maxOf { it.x },
        worldVertices.maxOf { it.y },
        worldVertices.maxOf { it.z }
    )

    internal fun toObb(): OBB {
        return OBB(
            Vector3d(center.x, center.y, center.z),
            Vector3d(halfExtents.x, halfExtents.y, halfExtents.z),
            Quaterniond(orientation),
            OBB.Part.BODY
        )
    }

    internal fun toTerrainInfo(): OBBInfo {
        return OBBInfo().apply {
            size = halfExtents
            isLandingGear = role === AircraftCollisionRole.LANDING_GEAR
            obb.center.set(center.x, center.y, center.z)
            obb.updateRotation(orientation)
        }
    }

    internal fun clip(start: Vec3, end: Vec3): Vec3? {
        val box = toObb()
        return if (box.contains(start)) {
            start
        } else {
            box.clip(Vector3d(start.x, start.y, start.z), Vector3d(end.x, end.y, end.z))
                .map { Vec3(it.x, it.y, it.z) }
                .orElse(null)
        }
    }
}

class AircraftCollisionSnapshot private constructor(parts: List<AircraftCollisionPart>) {
    val parts: List<AircraftCollisionPart> = Collections.unmodifiableList(parts)
    val queryBounds: AABB = parts.filter { it.active }.map { it.worldBounds }.reduce { a, b -> a.minmax(b) }

    internal fun activeObbs(): List<OBB> {
        return parts.filter { it.active }.map { it.toObb() }
    }

    internal fun terrainInfos(): List<OBBInfo> {
        return parts.filter { it.active }.map { it.toTerrainInfo() }
    }

    fun clip(start: Vec3, end: Vec3): Vec3? {
        return parts.asSequence()
            .filter { it.active }
            .mapNotNull { it.clip(start, end) }
            .minByOrNull { start.distanceToSqr(it) }
    }

    companion object {
        internal fun covered(box: AircraftTerrainBox, others: List<AircraftTerrainBox>): Boolean {
            if (others.isEmpty()) return false
            val size = box.maximum.subtract(box.minimum)
            val volume = size.x * size.y * size.z
            if (volume <= 0.0) return false
            var inside = 0.0
            for (other in others) {
                val x = min(box.maximum.x, other.maximum.x) - max(box.minimum.x, other.minimum.x)
                val y = min(box.maximum.y, other.maximum.y) - max(box.minimum.y, other.minimum.y)
                val z = min(box.maximum.z, other.maximum.z) - max(box.minimum.z, other.minimum.z)
                if (x > 0.0 && y > 0.0 && z > 0.0) {
                    inside += x * y * z
                }
            }
            return inside / volume >= 0.6
        }

        @JvmOverloads
        fun create(
            definition: AircraftTerrainContact,
            frame: Matrix4d,
            gearFraction: Float,
            detachedWings: Int = 0,
            fragmented: Boolean = false,
            bonePose: ((String) -> Matrix4d)? = null,
            goneBoxes: List<AircraftTerrainBox> = emptyList(),
            sectionBoxes: List<AircraftTerrainBox> = emptyList()
        ): AircraftCollisionSnapshot {
            require(definition.valid())

            fun part(
                orientation: Quaterniond,
                role: AircraftCollisionRole,
                source: AircraftTerrainBox,
                active: Boolean,
                side: Int = 0,
                onSection: Boolean = false
            ): AircraftCollisionPart {
                val transform = if (source.bone == "hull") {
                    frame
                } else {
                    requireNotNull(bonePose) { "Missing physical bone pose: ${source.bone}" }
                    Matrix4d(frame).mul(bonePose(source.bone))
                }
                val localCenter = source.minimum.add(source.maximum).scale(0.5)
                val world = transform.transformPosition(Vector3d(localCenter.x, localCenter.y, localCenter.z))
                val worldCenter = Vec3(world.x, world.y, world.z)
                val halfExtents = source.maximum.subtract(source.minimum).scale(0.5)
                val partOrientation = if (transform === frame) orientation else transform.getNormalizedRotation(Quaterniond())
                return AircraftCollisionPart(role, active, worldCenter, halfExtents, partOrientation, side, onSection)
            }

            val orientation = frame.getNormalizedRotation(Quaterniond())
            if (fragmented && definition.wreckSections.size == 4) {
                return AircraftCollisionSnapshot(
                    listOf(part(orientation, AircraftCollisionRole.FUSELAGE, definition.wreckSections[1], true))
                )
            }

            val bodies = definition.bodyVolumes().map { box ->
                val side = if (box.wingSide >= 0) {
                    box.wingSide
                } else if (box.minimum.x >= 0.0) {
                    1
                } else if (box.maximum.x <= 0.0) {
                    2
                } else {
                    0
                }
                part(
                    orientation,
                    AircraftCollisionRole.FUSELAGE,
                    box,
                    (detachedWings and side) == 0 && !covered(box, goneBoxes),
                    side,
                    covered(box, sectionBoxes)
                )
            }

            val gearBoxes = if (definition.hasWheelVolumes()) {
                definition.wheelContacts.map { it.bounds }
            } else {
                listOf(definition.landingGear)
            }
            val gear = gearBoxes.map { box ->
                part(
                    orientation,
                    AircraftCollisionRole.LANDING_GEAR,
                    box,
                    definition.gearDeployed(gearFraction)
                )
            }

            return AircraftCollisionSnapshot(bodies + gear)
        }
    }
}
