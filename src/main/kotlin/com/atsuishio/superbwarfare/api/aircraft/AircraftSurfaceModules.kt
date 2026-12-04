package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionTarget.Hit
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleDefinition
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleState
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftSurfaceBox
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftSurfaceModuleInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftSurfaceTransform
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.OBB
import com.atsuishio.superbwarfare.world.phys.ProjectileHitSelection
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4d
import org.joml.Quaterniond
import org.joml.Vector3d
import java.util.Locale
import java.util.WeakHashMap
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

object AircraftSurfaceModules {
    val WING_LEFT: ResourceLocation = ResourceLocation("superbwarfare", "wing_left")
    val WING_RIGHT: ResourceLocation = ResourceLocation("superbwarfare", "wing_right")
    val ELEVATOR_LEFT: ResourceLocation = ResourceLocation("superbwarfare", "elevator_left")
    val ELEVATOR_RIGHT: ResourceLocation = ResourceLocation("superbwarfare", "elevator_right")
    val RUDDER: ResourceLocation = ResourceLocation("superbwarfare", "rudder")

    @JvmField
    val ids: List<ResourceLocation> = listOf(WING_LEFT, WING_RIGHT, ELEVATOR_LEFT, ELEVATOR_RIGHT, RUDDER)

    const val WING_FRACTION: Double = 0.4
    private val fractions: Map<String, Double> = ids.associate { id ->
        id.toString() to if (id == WING_LEFT || id == WING_RIGHT) WING_FRACTION else 0.15
    }
    private val discoveryRadii = WeakHashMap<DefaultVehicleData, Double>()

    @JvmStatic
    fun ids(): List<ResourceLocation> = ids

    private fun presentModules(vehicle: VehicleEntity): List<AircraftSurfaceModuleInfo> {
        val detached = AircraftWreckBreakup.mask(vehicle)
        val modules = vehicle.computed().aircraftSurfaceModules
        if (detached == 0) return modules
        return modules.filterNot {
            (it.id == WING_LEFT.toString() && (detached and 1) != 0) ||
                (it.id == WING_RIGHT.toString() && (detached and 2) != 0)
        }
    }

    @JvmStatic
    fun state(vehicle: VehicleEntity, id: ResourceLocation): VehicleModuleState? {
        return vehicle.getVehicleModuleState(id)
    }

    @JvmStatic
    fun damaged(vehicle: VehicleEntity, id: ResourceLocation): Boolean {
        return state(vehicle, id)?.destroyed == true
    }

    @JvmStatic
    fun aileronDead(vehicle: VehicleEntity, id: ResourceLocation): Boolean {
        val s = state(vehicle, id) ?: return false
        return s.destroyed || (s.maxHealth > 0.0f && s.health <= s.maxHealth * 0.25)
    }

    @JvmStatic
    fun smokePosition(vehicle: VehicleEntity, id: ResourceLocation, partialTick: Float): Vec3? {
        val module = vehicle.computed().aircraftSurfaceModules.firstOrNull { it.id == id.toString() } ?: return null
        val box = module.hitboxes.maxByOrNull {
            (it.max.x - it.min.x) * (it.max.y - it.min.y) * (it.max.z - it.min.z)
        } ?: return null
        val center = box.min.add(box.max).scale(0.5)
        val world = Matrix4d(vehicle.getVehicleTransform(partialTick))
            .mul(boneMatrices(vehicle, partialTick)(box.bone))
            .transformPosition(Vector3d(center.x, center.y, center.z))
        return Vec3(world.x, world.y, world.z)
    }

    fun smokeEmissionPosition(vehicle: VehicleEntity, id: ResourceLocation, partialTick: Float): Vec3? {
        if (id != WING_LEFT && id != WING_RIGHT) return null
        val module = vehicle.computed().aircraftSurfaceModules.firstOrNull { it.id == id.toString() } ?: return null
        val box = module.hitboxes.maxByOrNull { abs((it.min.x + it.max.x) * 0.5) } ?: return null
        val world = Matrix4d(vehicle.getVehicleTransform(partialTick))
            .mul(boneMatrices(vehicle, partialTick)(box.bone))
            .transformPosition(
                Vector3d(
                    (box.min.x + box.max.x) * 0.5,
                    box.max.y + 0.15,
                    (box.min.z + box.max.z) * 0.5
                )
            )
        return Vec3(world.x, world.y, world.z)
    }

    fun wreckFirePosition(vehicle: VehicleEntity, id: ResourceLocation, partialTick: Float): Vec3? {
        if (id != WING_LEFT && id != WING_RIGHT) return null
        val module = vehicle.computed().aircraftSurfaceModules.firstOrNull { it.id == id.toString() } ?: return null
        val box = module.hitboxes.minByOrNull { abs((it.min.x + it.max.x) * 0.5) } ?: return null
        val world = Matrix4d(vehicle.getVehicleTransform(partialTick))
            .mul(boneMatrices(vehicle, partialTick)(box.bone))
            .transformPosition(
                Vector3d(
                    (box.min.x + box.max.x) * 0.5,
                    box.max.y + 0.15,
                    (box.min.z + box.max.z) * 0.5
                )
            )
        return Vec3(world.x, world.y, world.z)
    }

    @JvmStatic
    fun definition(vehicle: VehicleEntity, id: ResourceLocation): VehicleModuleDefinition? {
        if (!AircraftProjectileHitPolicy.appliesTo(vehicle.vehicleType)) return null
        AircraftDamageSections.definition(vehicle, id)?.let { return it }
        val info = vehicle.computed().aircraftSurfaceModules.firstOrNull { it.id == id.toString() } ?: return null
        return VehicleModuleDefinition(id, (vehicle.maxHealth * info.maxHealthFraction).toFloat())
    }

    @JvmStatic
    fun validate(data: DefaultVehicleData) {
        require(data.aircraftSurfaceModules.size <= 5)
        require(data.aircraftSurfaceModules.map { it.id }.distinct().size == data.aircraftSurfaceModules.size)
        require(data.aircraftSurfaceTransforms.size <= 64)

        val boneNameRegex = Regex("[A-Za-z][A-Za-z0-9_]{0,63}")
        for ((bone, t) in data.aircraftSurfaceTransforms) {
            if (t.nativeChannel != null) {
                require(t.nativeChannel in setOf("ELEVATOR_LEFT", "ELEVATOR_RIGHT", "RUDDER"))
            }
            require(boneNameRegex.matches(bone) && bone != "hull")
            require(finite(t.pivot) && finite(t.axis) && t.axis.lengthSqr() in 0.99..1.01)
            require(
                finite(t.controlWeights) &&
                    listOf(t.controlWeights.x, t.controlWeights.y, t.controlWeights.z).all { abs(it) <= 1.0 }
            )
            require(t.maxDeflectionDegrees.isFinite() && t.maxDeflectionDegrees in 0.0..90.0)
            require(t.angleSign == 1.0 || t.angleSign == -1.0)
            if (t.speedSchedule.isNotEmpty()) {
                require(t.speedSchedule.size in 2..16)
                require(t.speedSchedule.all { pt ->
                    pt.size == 2 && pt.all { it.isFinite() } && pt[0] >= 0.0 && pt[1] in 0.0..1.0
                })
                require(t.speedSchedule.zipWithNext().all { (a, b) -> b[0] > a[0] })
            }
            var parent = t.parent
            val visited = mutableSetOf(bone)
            while (parent != "hull") {
                require(visited.add(parent) && visited.size <= 8)
                parent = requireNotNull(data.aircraftSurfaceTransforms[parent]).parent
            }
        }

        for (entry in data.aircraftSurfaceModules) {
            require(fractions.containsKey(entry.id) && entry.maxHealthFraction > 0.0 && entry.maxHealthFraction <= 1.0)
            require(entry.hitboxes.size in 1..256)
            for (box in entry.hitboxes) {
                require(box.bone == "hull" || data.aircraftSurfaceTransforms.containsKey(box.bone))
                require(
                    finite(box.min) && finite(box.max) &&
                        box.min.x < box.max.x && box.min.y < box.max.y && box.min.z < box.max.z
                )
            }
        }
    }

    private fun finite(p: Vec3): Boolean {
        return p.x.isFinite() && p.y.isFinite() && p.z.isFinite()
    }

    @JvmStatic
    fun repairOnGround(vehicle: VehicleEntity, amount: Float) {
        if (vehicle.level().isClientSide || !vehicle.onGround() || vehicle.isWreck || !amount.isFinite() || amount <= 0.0f) {
            return
        }
        val layout = AircraftDamageSections.layout(vehicle)
        repairPass(
            order = AircraftTailMount.repairOrder(layout, ids + AircraftDamageSections.moduleIds(vehicle)),
            amount = amount.toDouble(),
            state = { id -> state(vehicle, id) },
            held = { id -> layout != null && AircraftTailMount.heldBy(layout, id) { AircraftDamageSections.gone(vehicle, it) } != null },
            setHealth = { id, health -> vehicle.setVehicleModuleHealth(id, health) }
        )
    }

    internal fun repairPass(
        order: List<ResourceLocation>,
        amount: Double,
        state: (ResourceLocation) -> VehicleModuleState?,
        held: (ResourceLocation) -> Boolean,
        setHealth: (ResourceLocation, Double) -> Unit
    ) {
        for (id in order) {
            val s = state(id) ?: continue
            if (!held(id)) {
                setHealth(id, min(s.maxHealth.toDouble(), s.health.toDouble() + amount))
            }
        }
    }

    @JvmStatic
    fun discoveryBounds(vehicle: VehicleEntity): AABB? {
        val data = vehicle.computed()
        val mesh = vehicle.detailedProjectileRadius()
        if (data.aircraftSurfaceModules.isEmpty() && mesh <= 0.0) return null

        val radius = synchronized(discoveryRadii) {
            discoveryRadii.getOrPut(data) {
                val surfaces = data.aircraftSurfaceModules.flatMap { it.hitboxes }.maxOfOrNull { box ->
                    var r = sqrt(
                        max(box.min.x * box.min.x, box.max.x * box.max.x) +
                            max(box.min.y * box.min.y, box.max.y * box.max.y) +
                            max(box.min.z * box.min.z, box.max.z * box.max.z)
                    )
                    var bone = box.bone
                    while (bone != "hull") {
                        val t = requireNotNull(data.aircraftSurfaceTransforms[bone])
                        r += 2 * t.pivot.length()
                        bone = t.parent
                    }
                    r
                } ?: 0.0
                val obb = data.obb.maxOfOrNull { it.position.length() + it.size.length() } ?: 0.0
                max(surfaces, max(mesh, obb))
            }
        }
        val center = vehicle.getVehicleTransform(1.0f).transformPosition(Vector3d())
        return AABB(
            center.x - radius,
            center.y - radius,
            center.z - radius,
            center.x + radius,
            center.y + radius,
            center.z + radius
        )
    }

    @JvmStatic
    fun clipProjectile(vehicle: VehicleEntity, start: Vec3, end: Vec3): Hit? {
        return clipGeometry(
            presentModules(vehicle),
            Matrix4d(vehicle.getVehicleTransform(1.0f)),
            boneMatrices(vehicle, 1.0f),
            ProjectileHitSelection.nearestObb(vehicle.getOBBs(), start, end, 0.0),
            start,
            end
        )
    }

    internal fun clipGeometry(
        modules: List<AircraftSurfaceModuleInfo>,
        frame: Matrix4d,
        poses: (String) -> Matrix4d,
        hull: Hit?,
        start: Vec3,
        end: Vec3
    ): Hit? {
        fun local(inverse: Matrix4d, p: Vec3): Vec3 {
            val v = inverse.transformPosition(Vector3d(p.x, p.y, p.z))
            return Vec3(v.x, v.y, v.z)
        }
        val inverse = Matrix4d(frame).invert()
        val contact = nearestContact(modules, local(inverse, start), local(inverse, end)) { bone ->
            Matrix4d(poses(bone)).invert()
        } ?: return hull
        val world = start.lerp(end, contact.fraction)
        return if (hull != null && start.distanceToSqr(hull.point()) <= start.distanceToSqr(world)) {
            hull
        } else {
            Hit(world, OBB.Part.BODY)
        }
    }

    fun nearest(
        modules: List<AircraftSurfaceModuleInfo>,
        start: Vec3,
        end: Vec3,
        inversePose: (String) -> Matrix4d = { Matrix4d() }
    ): ResourceLocation? {
        return nearestContact(modules, start, end, inversePose)?.id
    }

    internal fun nearestContact(
        modules: List<AircraftSurfaceModuleInfo>,
        start: Vec3,
        end: Vec3,
        inversePose: (String) -> Matrix4d = { Matrix4d() }
    ): SurfaceContact? {
        if (!finite(start) || !finite(end)) return null
        var nearest: ResourceLocation? = null
        var bestDistSq = Double.POSITIVE_INFINITY
        val segments = HashMap<String, Pair<Vec3, Vec3>>()

        fun local(inverse: Matrix4d, p: Vec3): Vec3 {
            val v = inverse.transformPosition(Vector3d(p.x, p.y, p.z))
            return Vec3(v.x, v.y, v.z)
        }

        for (entry in modules) {
            for (box in entry.hitboxes) {
                val (from, to) = segments.getOrPut(box.bone) {
                    val inverse = inversePose(box.bone)
                    local(inverse, start) to local(inverse, end)
                }
                val aabb = AABB(box.min, box.max)
                val hit = if (aabb.contains(from)) {
                    from
                } else {
                    aabb.clip(from, to).orElse(null) ?: continue
                }
                val distSq = from.distanceToSqr(hit)
                if (distSq < bestDistSq) {
                    bestDistSq = distSq
                    nearest = ResourceLocation(entry.id)
                }
            }
        }
        if (nearest == null) return null
        val totalLenSq = start.distanceToSqr(end)
        val fraction = if (totalLenSq > 1.0E-16) sqrt(bestDistSq / totalLenSq) else 0.0
        return SurfaceContact(nearest, fraction)
    }

    internal fun pose(p: AircraftSurfaceTransform, controls: Vec3, speed: Double): Matrix4d {
        val factor = if (p.speedSchedule.isEmpty()) {
            p.controlWeights.dot(controls).coerceIn(-1.0, 1.0)
        } else {
            sample(p.speedSchedule, speed) * p.angleSign
        }
        return Matrix4d()
            .translate(p.pivot.x, p.pivot.y, p.pivot.z)
            .rotate(Math.toRadians(factor * p.maxDeflectionDegrees), p.axis.x, p.axis.y, p.axis.z)
            .translate(-p.pivot.x, -p.pivot.y, -p.pivot.z)
    }

    private fun sample(points: List<List<Double>>, speed: Double): Double {
        if (speed <= points.first()[0]) return points.first()[1]
        for ((a, b) in points.zipWithNext()) {
            if (speed <= b[0]) {
                return a[1] + (b[1] - a[1]) * (speed - a[0]) / (b[0] - a[0])
            }
        }
        return points.last()[1]
    }

    internal fun boneMatrices(vehicle: VehicleEntity, partialTick: Float): (String) -> Matrix4d {
        val data = vehicle.computed()
        val flight = vehicle.getVehicleFlightPresentationSnapshot(partialTick)
        val c = flight.controlSurfaces
        val controls = Vec3(
            c?.elevator?.toDouble() ?: 0.0,
            c?.aileron?.toDouble() ?: 0.0,
            c?.rudder?.toDouble() ?: 0.0
        )
        val matrices = hashMapOf("hull" to Matrix4d())

        fun matrix(bone: String): Matrix4d {
            return matrices.getOrPut(bone) {
                val p = requireNotNull(data.aircraftSurfaceTransforms[bone])
                val nativeDeg: Double? = when (p.nativeChannel) {
                    "RUDDER" -> Mth.lerp(partialTick, vehicle.flap3RotO, vehicle.flap3Rot).toDouble().coerceIn(-20.0, 20.0)
                    "ELEVATOR_RIGHT" -> Mth.lerp(partialTick, vehicle.flap2RRotO, vehicle.flap2RRot).toDouble()
                    "ELEVATOR_LEFT" -> Mth.lerp(partialTick, vehicle.flap2LRotO, vehicle.flap2LRot).toDouble()
                    else -> null
                }
                val localPose = if (nativeDeg == null) {
                    pose(p, controls, flight.motion.length())
                } else {
                    Matrix4d()
                        .translate(p.pivot.x, p.pivot.y, p.pivot.z)
                        .rotate(Math.toRadians(nativeDeg), p.axis.x, p.axis.y, p.axis.z)
                        .translate(-p.pivot.x, -p.pivot.y, -p.pivot.z)
                }
                Matrix4d(matrix(p.parent)).mul(localPose)
            }
        }

        return ::matrix
    }

    @JvmStatic
    fun applyAcceptedHit(vehicle: VehicleEntity, start: Vec3, hit: Vec3, incoming: Vec3, damage: Float) {
        if (vehicle.level().isClientSide || !damage.isFinite() || damage <= 0.0f || !finite(incoming)) return
        val id = contactModule(vehicle, start, hit, incoming)
        val healthBefore = id?.let { state(vehicle, it)?.health }
        if (id != null) {
            damageWing(vehicle, id, damage.toDouble(), "hit")
        }
        if (EliteDiagnostics.isEnabled(vehicle.level())) {
            val healthAfter = id?.let { state(vehicle, it)?.health }
            EliteDiagnostics.record(
                vehicle,
                "aircraft_surface",
                "CONTACT",
                "surface",
                id,
                "start",
                start,
                "hit",
                hit,
                "damage",
                damage,
                "health_before",
                healthBefore,
                "health_after",
                healthAfter
            )
        }
    }

    @JvmStatic
    fun contactSections(vehicle: VehicleEntity, hit: Vec3, incoming: Vec3): List<ResourceLocation> {
        if (!vehicle.usesAircraftHitMesh() || !finite(hit) || incoming.lengthSqr() < 1.0E-12) {
            return emptyList()
        }
        val reach = incoming.normalize().scale(0.25)
        return vehicle.aircraftHitModules(hit.subtract(reach), hit.add(reach))
    }

    @JvmStatic
    fun damageWing(vehicle: VehicleEntity, id: ResourceLocation, damage: Double, cause: String) {
        if (vehicle.level().isClientSide || !damage.isFinite() || damage <= 0.0) return
        if (id != WING_LEFT && id != WING_RIGHT) return
        val side = if (id == WING_LEFT) 1 else 2
        if ((AircraftWreckBreakup.mask(vehicle) and side) != 0) return

        val beforeState = state(vehicle, id) ?: return
        val before = beforeState.health
        vehicle.damageVehicleModule(id, damage)
        val afterState = state(vehicle, id) ?: return
        val aileron = !aileronDeadAt(before, afterState.maxHealth) && aileronDead(vehicle, id)
        val off = afterState.destroyed || afterState.health <= 0.0f
        if (off && !vehicle.isWreck) {
            AircraftWreckBreakup.detach(vehicle, side)
        }
        val detail = java.lang.String.format(
            Locale.ROOT,
            "wing=%s via=%s damage=%.1f wing_hp=%.1f->%.1f/%.0f%s%s",
            id.path,
            cause,
            damage,
            before,
            afterState.health,
            afterState.maxHealth,
            if (aileron) " AILERON_DEAD" else "",
            if (off) " WING_OFF" else ""
        )
        AircraftDamageLog.event(vehicle, "WING", detail, !aileron && !off && damage < 10.0)
    }

    private fun aileronDeadAt(health: Float, max: Float): Boolean {
        return max > 0.0f && health <= max * 0.25
    }

    @JvmStatic
    @JvmOverloads
    fun applyBlast(vehicle: VehicleEntity, center: Vec3, hullDamage: Double, share: Double = 0.6) {
        if (vehicle.level().isClientSide || hullDamage <= 0.0 || vehicle.isWreck) return
        val data = vehicle.computed()
        if (data.aircraftDamageLayout != null) return

        val local = Matrix4d(vehicle.getVehicleTransform(1.0f))
            .invert()
            .transformPosition(Vector3d(center.x, center.y, center.z))
        var best: ResourceLocation? = null
        var bestDistance = Double.POSITIVE_INFINITY

        for (entry in presentModules(vehicle)) {
            val id = ResourceLocation(entry.id)
            if (id != WING_LEFT && id != WING_RIGHT) continue
            for (box in entry.hitboxes) {
                val dx = max(box.min.x - local.x, max(0.0, local.x - box.max.x))
                val dy = max(box.min.y - local.y, max(0.0, local.y - box.max.y))
                val dz = max(box.min.z - local.z, max(0.0, local.z - box.max.z))
                val d = dx * dx + dy * dy + dz * dz
                if (d < bestDistance) {
                    bestDistance = d
                    best = id
                }
            }
        }
        if (best != null && data.aircraftSurfaceModules.isNotEmpty()) {
            damageWing(vehicle, best, hullDamage * share, "blast")
        }
    }

    @JvmStatic
    fun debugHitboxes(vehicle: VehicleEntity, partialTick: Float): List<OBB> {
        val modules = presentModules(vehicle)
        if (modules.isEmpty()) return emptyList()
        val frame = Matrix4d(vehicle.getVehicleTransform(partialTick))
        val poses = boneMatrices(vehicle, partialTick)
        return modules.flatMap { it.hitboxes }.map { box ->
            val transform = Matrix4d(frame).mul(poses(box.bone))
            val center = box.min.add(box.max).scale(0.5)
            val half = box.max.subtract(box.min).scale(0.5)
            OBB(
                transform.transformPosition(Vector3d(center.x, center.y, center.z)),
                Vector3d(half.x, half.y, half.z),
                transform.getNormalizedRotation(Quaterniond()),
                OBB.Part.BODY
            )
        }
    }

    fun contactModule(vehicle: VehicleEntity, start: Vec3, hit: Vec3, incoming: Vec3): ResourceLocation? {
        if (!finite(start) || !finite(hit) || !finite(incoming)) return null
        if (vehicle.computed().aircraftSurfaceModules.isEmpty()) return null
        val worldInverse = Matrix4d(vehicle.getVehicleTransform(1.0f)).invert()
        fun local(p: Vec3): Vec3 {
            val v = worldInverse.transformPosition(Vector3d(p.x, p.y, p.z))
            return Vec3(v.x, v.y, v.z)
        }
        val matrix = boneMatrices(vehicle, 1.0f)
        val inverse = HashMap<String, Matrix4d>()
        val from = local(start)
        val to = local(hit.add(incoming.normalize().scale(0.05)))
        return nearest(presentModules(vehicle), from, to) { bone ->
            inverse.getOrPut(bone) { matrix(bone).invert(Matrix4d()) }
        }
    }

    internal data class SurfaceContact(
        val id: ResourceLocation,
        val fraction: Double
    )
}
