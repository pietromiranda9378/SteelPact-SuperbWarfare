package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRequest
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleDefinition
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleState
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageEngine
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageLayout
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageSurface
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.OBB
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.phys.Vec3
import net.minecraftforge.registries.ForgeRegistries
import org.joml.Matrix4d
import org.joml.Quaterniond
import org.joml.Vector3d
import java.util.Locale
import java.util.WeakHashMap
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

object AircraftDamageSections {
    private const val PREFIX: String = "sec_"
    private const val FUSELAGE: String = "fuselage"
    private const val ENGINE: String = "engine"
    const val FUSELAGE_SEGMENTS: Int = 3
    private val WING_SHARES: DoubleArray = doubleArrayOf(0.5, 0.5, 0.25, 0.25)
    private val ROTORCRAFT_WING_SHARES: DoubleArray = doubleArrayOf(0.3, 0.2)
    private val SURFACE_SHARES: DoubleArray = doubleArrayOf(0.5, 0.35, 0.2)
    private const val ENGINE_SHARE: Double = 0.4
    private const val BOMBER_ENGINE_SHARE: Double = 0.15
    private const val FUSELAGE_SHARE: Double = 1.0
    const val FUSELAGE_TRANSFER: Double = 0.5
    const val TAIL_TRANSFER: Double = 0.4
    const val ENGINE_TRANSFER: Double = 0.25
    private val FAR_MODULE: Regex = Regex("sec_[a-z0-9_]{1,48}")
    private const val MOUNT_MARGIN: Double = 0.15
    private const val PYLON_DROP: Double = 1.2
    const val MIN_SPLASH: Double = 1.0
    const val MAX_SPLASH: Double = 8.0
    const val MISSILE_BREAK_REACH: Double = 3.0
    const val FORCE_BREAK_MIN_TNT_KG: Double = 3.0
    private val FUSELAGE_OF_WRECK: IntArray = intArrayOf(0, 1, 1, 2)
    const val KILL_BREAK_CHANCE: Double = 0.3
    private const val KILL_ROLLED: String = "SbwAircraftKillBreakRolled"
    const val VIOLENT_IMPACT: Double = 35.0
    const val MODERATE_IMPACT: Double = 12.0
    private val spinClock: WeakHashMap<VehicleEntity, Long> = WeakHashMap()
    private const val ENGINE_OUT_YAW_PER_BLOCK: Double = 6.0
    private const val ELEVATOR_ROLL_COUPLING: Double = 18.0
    private const val WING_SECTION_LIFT: Double = 0.03
    private const val WING_SECTION_ROLL: Double = 1.5

    private fun transfer(engine: AircraftDamageEngine): Double = engineTransfer(engine.role)

    internal fun engineTransfer(role: String): Double = if (role == "TAIL_ROTOR") TAIL_TRANSFER else ENGINE_TRANSFER

    @JvmStatic
    fun transfer(surface: AircraftDamageSurface): Double = if (surface.kind == "WING") FUSELAGE_TRANSFER else TAIL_TRANSFER

    private fun fuselageOf(surface: AircraftDamageSurface): Int = if (surface.kind == "WING") 1 else 2

    private fun fuselageOf(vehicle: VehicleEntity, engine: AircraftDamageEngine): Int {
        val z = (engine.minimum.z + engine.maximum.z) / 2.0
        val boxes = vehicle.computed().aircraftTerrainContact?.wreckSections ?: return 1
        val nearest = boxes.indices.minByOrNull { i ->
            val bx = boxes[i]
            max(bx.minimum.z - z, max(0.0, z - bx.maximum.z))
        }
        return if (nearest != null) FUSELAGE_OF_WRECK[nearest.coerceAtMost(3)] else 1
    }

    private fun damageEngine(
        vehicle: VehicleEntity,
        layout: AircraftDamageLayout,
        index: Int,
        amount: Double,
        source: DamageSource,
    ): Double {
        val id = moduleId(ENGINE, index)
        val wasAlive = !gone(vehicle, id)
        val absorbed = absorbInto(vehicle, id, amount)
        val engine = layout.engines.getOrNull(index)
        if (wasAlive && gone(vehicle, id)) {
            AircraftDamageLog.event(vehicle, "ENGINE_OUT", "engine=$index role=${engine?.role}")
        }
        if (engine == null) return 0.0
        val share = transfer(engine)
        return if (share > 0.0) damageFuselage(vehicle, fuselageOf(vehicle, engine), absorbed * share, source) else 0.0
    }

    @JvmStatic
    fun moduleId(part: String, index: Int): ResourceLocation = ResourceLocation(Mod.MODID, "$PREFIX${part}_$index")

    @JvmStatic
    fun layout(vehicle: VehicleEntity): AircraftDamageLayout? = vehicle.computed().aircraftDamageLayout

    @JvmStatic
    fun segmented(vehicle: VehicleEntity): Boolean = layout(vehicle) != null

    private fun split(id: ResourceLocation): Pair<String, Int>? {
        if (id.namespace != Mod.MODID) return null
        val path = id.path
        if (!path.startsWith(PREFIX)) return null
        val cut = path.lastIndexOf('_')
        val index = path.substring(cut + 1).toIntOrNull() ?: return null
        return path.substring(PREFIX.length, cut) to index
    }

    @JvmStatic
    fun brokenModules(vehicle: VehicleEntity): String? {
        if (layout(vehicle) == null) return null
        return moduleIds(vehicle).filter { gone(vehicle, it) }.joinToString(",") { it.path }
    }

    @JvmStatic
    fun farModuleSnapshot(broken: String): String {
        return broken.split(',')
            .filter { FAR_MODULE.matches(it) }
            .distinct()
            .take(128)
            .sorted()
            .joinToString(";") { "${Mod.MODID}:$it,1.0,0.0,1" }
    }

    @JvmStatic
    fun moduleIds(vehicle: VehicleEntity): List<ResourceLocation> {
        val layout = layout(vehicle) ?: return emptyList()
        val fuselageIds = (0 until FUSELAGE_SEGMENTS).map { moduleId(FUSELAGE, it) }
        val engineIds = layout.engines.indices.map { moduleId(ENGINE, it) }
        val surfaceIds = layout.surfaces.flatMap { surface ->
            surface.sections.indices.map { moduleId(surface.id, it) }
        }
        return fuselageIds + engineIds + surfaceIds
    }

    private fun share(layout: AircraftDamageLayout, part: String, index: Int, rotorcraft: Boolean = false): Double? {
        return when (part) {
            FUSELAGE -> if (index in 0 until FUSELAGE_SEGMENTS) FUSELAGE_SHARE else null
            ENGINE -> if (index in layout.engines.indices) {
                if (layout.bomber) BOMBER_ENGINE_SHARE else ENGINE_SHARE
            } else {
                null
            }
            else -> {
                val surface = layout.surfaces.firstOrNull { it.id == part }
                    ?.takeIf { index in it.sections.indices } ?: return null
                val shares = if (surface.kind == "WING") {
                    if (rotorcraft) ROTORCRAFT_WING_SHARES else WING_SHARES
                } else {
                    SURFACE_SHARES
                }
                shares.getOrNull(index)
            }
        }
    }

    @JvmStatic
    fun definition(vehicle: VehicleEntity, id: ResourceLocation): VehicleModuleDefinition? {
        val layout = layout(vehicle) ?: return null
        val (part, index) = split(id) ?: return null
        val s = share(layout, part, index, vehicle.vehicleType === VehicleType.HELICOPTER) ?: return null
        return VehicleModuleDefinition(id, (vehicle.maxHealth * s).toFloat())
    }

    @JvmStatic
    fun gone(vehicle: VehicleEntity, id: ResourceLocation): Boolean {
        return vehicle.getVehicleModuleState(id)?.destroyed == true
    }

    private fun gone(vehicle: VehicleEntity, surface: AircraftDamageSurface, index: Int): Boolean {
        return gone(vehicle, moduleId(surface.id, index))
    }

    private fun destroy(vehicle: VehicleEntity, id: ResourceLocation) {
        val state = vehicle.getVehicleModuleState(id) ?: return
        if (!state.destroyed) {
            vehicle.damageVehicleModule(id, state.maxHealth * 2.0 + 1.0)
            vehicle.refreshSectionCollision()
        }
    }

    @JvmStatic
    fun writeModuleState(
        vehicle: VehicleEntity,
        id: ResourceLocation,
        health: Double,
        destroyed: Boolean,
        write: (ResourceLocation, Double, Boolean) -> VehicleModuleState?,
    ): VehicleModuleState? {
        if (vehicle.level().isClientSide) return write(id, health, destroyed)
        return AircraftTailMount.write(
            layout(vehicle),
            id,
            health,
            destroyed,
            { gone(vehicle, it) },
            { h, d -> write(id, h, d) },
            { destroy(vehicle, it) },
            { reportTailMount(vehicle, it) },
        )
    }

    private fun reportTailMount(vehicle: VehicleEntity, event: AircraftTailMount.Event) {
        when (event) {
            is AircraftTailMount.Event.Carried -> {
                AircraftDamageLog.event(
                    vehicle,
                    "TAIL_CARRIED",
                    "carrier=${event.carrier.path} elevators=${event.elevators.joinToString(",") { it.path }}",
                )
            }
            is AircraftTailMount.Event.Refused -> {
                Mod.LOGGER.error(
                    "[Aircraft Damage] TAIL_MOUNT_REFUSED aircraft={} module={} asked health={} destroyed={}: its carrier {} is broken, so it stays broken at 0. Repair the fin section first.",
                    ForgeRegistries.ENTITY_TYPES.getKey(vehicle.type),
                    event.module.path,
                    event.health,
                    event.destroyed,
                    event.carrier.path,
                )
            }
        }
    }

    @JvmStatic
    fun enforceTailMount(vehicle: VehicleEntity, cause: String) {
        if (vehicle.level().isClientSide) return
        val layout = layout(vehicle) ?: return
        val elevators = AircraftTailMount.owed(layout) { gone(vehicle, it) }
        if (elevators.isEmpty()) return
        elevators.forEach { destroy(vehicle, it) }
        AircraftDamageLog.event(
            vehicle,
            "TAIL_CARRIED",
            "cause=$cause elevators=${elevators.joinToString(",") { it.path }}",
        )
    }

    @JvmStatic
    fun goneBoxes(vehicle: VehicleEntity): List<AircraftTerrainBox> {
        val layout = layout(vehicle) ?: return emptyList()
        return layout.surfaces.flatMap { surface ->
            surface.sections.filterIndexed { index, _ -> gone(vehicle, surface, index) }
        }
    }

    @JvmStatic
    fun surfaceBoxes(vehicle: VehicleEntity): List<AircraftTerrainBox> {
        return layout(vehicle)?.surfaces?.flatMap { it.sections } ?: emptyList()
    }

    @JvmStatic
    fun onBrokenSection(vehicle: VehicleEntity, point: Vec3): Boolean {
        val layout = layout(vehicle) ?: return false
        for (surface in layout.surfaces) {
            if (surface.kind != "WING") continue
            for ((index, box) in surface.sections.withIndex()) {
                if (!gone(vehicle, surface, index)) continue
                val min = box.minimum
                val max = box.maximum
                if (point.x in (min.x - MOUNT_MARGIN)..(max.x + MOUNT_MARGIN) &&
                    point.z in (min.z - MOUNT_MARGIN)..(max.z + MOUNT_MARGIN) &&
                    point.y in (min.y - PYLON_DROP)..(max.y + MOUNT_MARGIN)
                ) {
                    return true
                }
            }
        }
        return false
    }

    @JvmStatic
    fun tear(vehicle: VehicleEntity, surface: AircraftDamageSurface, index: Int) {
        for (outer in index..surface.sections.lastIndex) {
            destroy(vehicle, moduleId(surface.id, outer))
        }
        if (surface.kind == "WING" && index <= 1) {
            AircraftWreckBreakup.detach(vehicle, if (surface.id == "wing_left") 1 else 2)
        }
    }

    @JvmStatic
    fun fraction(vehicle: VehicleEntity, id: ResourceLocation): Double {
        if (split(id)?.first == FUSELAGE) {
            return if (gone(vehicle, id)) 0.0 else fuselageFraction(vehicle)
        }
        val state = vehicle.getVehicleModuleState(id) ?: return 1.0
        if (state.destroyed) return 0.0
        return if (state.maxHealth > 0.0f) (state.health / state.maxHealth).toDouble().coerceIn(0.0, 1.0) else 1.0
    }

    @JvmStatic
    fun fuselageFraction(vehicle: VehicleEntity): Double {
        return if (vehicle.maxHealth > 0.0f) (vehicle.health / vehicle.maxHealth).toDouble().coerceIn(0.0, 1.0) else 1.0
    }

    @JvmStatic
    fun weakestFuselage(vehicle: VehicleEntity): Double = fuselageFraction(vehicle)

    @JvmStatic
    fun damageFuselage(vehicle: VehicleEntity, segment: Int, amount: Double, source: DamageSource): Double {
        if (vehicle.level().isClientSide || vehicle.isWreck || amount <= 0.0 || !amount.isFinite()) return 0.0
        if (!vehicle.acceptsDamageSource(source)) return 0.0
        val before = vehicle.health
        if (amount >= before) {
            vehicle.getVehicleModuleState(moduleId(FUSELAGE, segment.coerceIn(0, 2)))?.let { state ->
                vehicle.damageVehicleModule(state.id, state.maxHealth * 2.0 + 1.0)
            }
            checkFuselage(vehicle, source)
            return before.toDouble()
        }
        vehicle.applyResolvedDamage(
            ResolvedVehicleDamageRequest(source, amount.toFloat(), ResolvedVehicleModulePolicy.SKIP_NATIVE)
        )
        return (before - vehicle.health).toDouble()
    }

    @JvmStatic
    fun checkFuselage(vehicle: VehicleEntity, source: DamageSource) {
        if (vehicle.level().isClientSide || vehicle.isWreck) return
        val broken = (0 until FUSELAGE_SEGMENTS).firstOrNull { gone(vehicle, moduleId(FUSELAGE, it)) } ?: return
        val layout = layout(vehicle) ?: return
        if (broken >= 1) {
            for (surface in layout.surfaces) {
                if (surface.kind == "WING") continue
                for (index in surface.sections.indices) {
                    destroy(vehicle, moduleId(surface.id, index))
                }
            }
        }
        for (index in broken until FUSELAGE_SEGMENTS) {
            destroy(vehicle, moduleId(FUSELAGE, index))
        }
        AircraftWreckBreakup.recordMomentum(vehicle, vehicle.deltaMovement)
        vehicle.applyResolvedDamage(
            ResolvedVehicleDamageRequest(source, vehicle.maxHealth, ResolvedVehicleModulePolicy.SKIP_NATIVE, lethal = true)
        )
        if (vehicle.aircraftWreckImpactTime < 0L) {
            vehicle.aircraftWreckImpactTime = vehicle.level().gameTime
        }
        AircraftDamageLog.event(vehicle, "FUSELAGE_BREAK", "segment=$broken")
    }

    internal fun blastTargets(vehicle: VehicleEntity, center: Vec3): List<BlastTarget> {
        val layout = layout(vehicle) ?: return emptyList()
        val local = Matrix4d(vehicle.getVehicleTransform(1.0f)).invert()
            .transformPosition(Vector3d(center.x, center.y, center.z))

        fun distance(min: Vec3, max: Vec3): Double {
            val dx = max(min.x - local.x, max(0.0, local.x - max.x))
            val dy = max(min.y - local.y, max(0.0, local.y - max.y))
            val dz = max(min.z - local.z, max(0.0, local.z - max.z))
            return sqrt(dx * dx + dy * dy + dz * dz)
        }

        val out = ArrayList<BlastTarget>()
        for (surface in layout.surfaces) {
            for ((index, box) in surface.sections.withIndex()) {
                val id = moduleId(surface.id, index)
                if (!gone(vehicle, id)) {
                    out.add(BlastTarget(id, distance(box.minimum, box.maximum)))
                }
            }
        }
        var nearestFuselage: BlastTarget? = null
        vehicle.computed().aircraftTerrainContact?.wreckSections?.forEachIndexed { index, box ->
            val d = distance(box.minimum, box.maximum)
            if (nearestFuselage == null || d < nearestFuselage!!.distance) {
                nearestFuselage = BlastTarget(moduleId(FUSELAGE, FUSELAGE_OF_WRECK[index.coerceAtMost(3)]), d)
            }
        }
        val fuselageTarget = nearestFuselage?.let { it.copy(distance = it.distance + 0.01) }
            ?: BlastTarget(moduleId(FUSELAGE, 1), out.minOfOrNull { it.distance } ?: 0.0)
        out.add(fuselageTarget)

        layout.engines.forEachIndexed { index, engine ->
            val id = moduleId(ENGINE, index)
            if (!gone(vehicle, id)) {
                out.add(BlastTarget(id, distance(engine.minimum, engine.maximum)))
            }
        }
        return out.sortedBy { it.distance }
    }

    @JvmStatic
    fun distanceTo(vehicle: VehicleEntity, point: Vec3): Double? {
        return blastTargets(vehicle, point).firstOrNull()?.distance
    }

    @JvmStatic
    fun splashRadius(severeRadius: Double): Double {
        return if (severeRadius.isFinite()) severeRadius.coerceIn(MIN_SPLASH, MAX_SPLASH) else MIN_SPLASH
    }

    internal fun splash(
        targets: List<BlastTarget>,
        total: Double,
        radius: Double,
        struck: Set<ResourceLocation> = emptySet(),
    ): Map<ResourceLocation, Double> {
        if (targets.isEmpty() || total <= 0.0 || !total.isFinite()) return emptyMap()
        val nearest = targets.minOf { it.distance }
        val r = if (radius > 0.0 && radius.isFinite()) radius else 1.0
        val weights = targets.associate { target ->
            val w = (1.0 - (target.distance - nearest) / r).coerceAtLeast(0.0)
            target.id to w * w
        }
        val sum = weights.values.sum()
        if (sum <= 0.0) return emptyMap()
        return weights.filter { (id, w) -> w > 0.0 && id !in struck }
            .mapValues { (_, w) -> total * w / sum }
    }

    @JvmOverloads
    @JvmStatic
    fun blast(
        vehicle: VehicleEntity,
        center: Vec3,
        total: Double,
        severeRadius: Double,
        source: DamageSource,
        struck: Set<ResourceLocation> = emptySet(),
    ): Double {
        if (vehicle.level().isClientSide || vehicle.isWreck) return 0.0
        val before = vehicle.health
        val shares = splash(blastTargets(vehicle, center), total, splashRadius(severeRadius), struck)
        var dealt = 0.0
        for ((id, amount) in shares) {
            if (vehicle.isWreck) break
            dealt += sectionBlast(vehicle, id, amount, source)
        }
        if (shares.isNotEmpty()) {
            val detail = java.lang.String.format(
                Locale.ROOT,
                "total=%.1f radius=%.1f modules=%s hull=%.1f->%.1f",
                total,
                splashRadius(severeRadius),
                shares.entries.joinToString(",") { (id, v) -> java.lang.String.format(Locale.ROOT, "%s:%.0f", id.path, v) },
                before,
                vehicle.health,
            )
            AircraftDamageLog.event(vehicle, "BLAST", detail, total < 10.0)
        }
        return dealt
    }

    @JvmOverloads
    @JvmStatic
    fun missileBlast(
        vehicle: VehicleEntity,
        center: Vec3,
        hull: Double,
        severeRadius: Double,
        source: DamageSource,
        secondSection: Double = -1.0,
        tntEquivalent: Double = -1.0,
    ): Double {
        if (vehicle.level().isClientSide || vehicle.isWreck || hull <= 0.0 || !hull.isFinite()) return 0.0
        val before = vehicle.health.toDouble()
        val targets = blastTargets(vehicle, center)
        val segment = targets.firstNotNullOfOrNull { target ->
            split(target.id)?.takeIf { it.first == FUSELAGE }?.second
        } ?: 1
        blast(vehicle, center, hull, severeRadius, source)
        if (secondSection >= 0.0) {
            val nearestSurface = targets.firstOrNull { target ->
                val part = split(target.id)?.first
                part != FUSELAGE && part != ENGINE
            }
            val nearestHp = if (nearestSurface != null) {
                vehicle.getVehicleModuleState(nearestSurface.id)
                    ?.takeIf { !it.destroyed }
                    ?.health?.toDouble() ?: 0.0
            } else {
                Double.POSITIVE_INFINITY
            }
            if (shouldForceStructuralBreak(tntEquivalent, nearestHp)) {
                breakNearest(vehicle, targets, max(splashRadius(severeRadius), MISSILE_BREAK_REACH), secondSection)
            }
        }
        val remaining = hull - (before - vehicle.health)
        if (!vehicle.isWreck && remaining > 1.0E-6) {
            damageFuselage(vehicle, segment, remaining, source)
        }
        return if (vehicle.isWreck) before else before - vehicle.health
    }

    @JvmStatic
    internal fun shouldForceStructuralBreak(tntEquivalent: Double, nearestRemainingHp: Double): Boolean {
        return (tntEquivalent.isFinite() && tntEquivalent >= FORCE_BREAK_MIN_TNT_KG) || nearestRemainingHp <= 0.0
    }

    internal fun breakNearest(vehicle: VehicleEntity, targets: List<BlastTarget>, reach: Double, second: Double) {
        val layout = layout(vehicle) ?: return
        val first = targets.firstOrNull { target ->
            val part = split(target.id)?.first
            part != FUSELAGE && part != ENGINE
        } ?: return
        if (first.distance > reach) return
        val (part, index) = split(first.id) ?: return
        val surface = layout.surfaces.firstOrNull { it.id == part } ?: return
        val from = if (index > 0 && vehicle.level().random.nextDouble() < second) index - 1 else index
        tear(vehicle, surface, from)
        val detail = java.lang.String.format(
            Locale.ROOT,
            "surface=%s from=%d nearest=%d distance=%.1f",
            part,
            from,
            index,
            first.distance,
        )
        AircraftDamageLog.event(vehicle, "MISSILE_BREAK", detail)
    }

    private fun sectionBlast(vehicle: VehicleEntity, id: ResourceLocation, amount: Double, source: DamageSource): Double {
        val layout = layout(vehicle) ?: return 0.0
        val (part, index) = split(id) ?: return 0.0
        if (part == FUSELAGE) return damageFuselage(vehicle, index, amount, source)
        if (part == ENGINE) {
            val moduleHealth = vehicle.getVehicleModuleState(id)?.health?.toDouble() ?: 0.0
            return amount.coerceAtMost(moduleHealth) + damageEngine(vehicle, layout, index, amount, source)
        }
        val surface = layout.surfaces.firstOrNull { it.id == part } ?: return 0.0
        val absorbed = absorbInto(vehicle, id, amount)
        if (gone(vehicle, id)) {
            tear(vehicle, surface, index)
        }
        return absorbed + damageFuselage(vehicle, fuselageOf(surface), absorbed * transfer(surface), source)
    }

    private fun absorbInto(vehicle: VehicleEntity, id: ResourceLocation, amount: Double): Double {
        val module = vehicle.getVehicleModuleState(id)?.takeIf { !it.destroyed } ?: return 0.0
        val before = module.health.toDouble()
        vehicle.damageVehicleModule(id, amount)
        return min(amount, before)
    }

    @JvmStatic
    fun debugColour(id: ResourceLocation): FloatArray {
        val (part, index) = split(id) ?: return floatArrayOf(1.0f, 1.0f, 1.0f)
        return when {
            part.startsWith("wing") -> floatArrayOf(0.0f, 0.85f * (1.0f - 0.2f * index), 1.0f * (1.0f - 0.2f * index))
            part.startsWith("elevator") -> floatArrayOf(1.0f * (1.0f - 0.2f * index), 0.85f * (1.0f - 0.2f * index), 0.0f)
            part.startsWith("rudder") -> floatArrayOf(1.0f * (1.0f - 0.2f * index), 0.0f, 1.0f * (1.0f - 0.2f * index))
            part == "tail" -> floatArrayOf(0.0f, 1.0f * (1.0f - 0.2f * index), 0.2f)
            part == ENGINE -> floatArrayOf(1.0f, 0.1f, 0.1f)
            else -> floatArrayOf(0.55f + 0.2f * index, 0.55f + 0.2f * index, 0.55f + 0.2f * index)
        }
    }

    @JvmStatic
    fun debugBoxes(vehicle: VehicleEntity, partialTick: Float): List<DebugBox> {
        val layout = layout(vehicle) ?: return emptyList()
        val frame = Matrix4d(vehicle.getVehicleTransform(partialTick))
        val rotation = frame.getNormalizedRotation(Quaterniond())

        fun make(min: Vec3, max: Vec3, r: Float, g: Float, b: Float): DebugBox {
            val c = min.add(max).scale(0.5)
            val h = max.subtract(min).scale(0.5)
            return DebugBox(
                OBB(
                    frame.transformPosition(Vector3d(c.x, c.y, c.z)),
                    Vector3d(h.x, h.y, h.z),
                    rotation,
                    OBB.Part.BODY,
                ),
                r,
                g,
                b,
            )
        }

        val out = ArrayList<DebugBox>()
        for (surface in layout.surfaces) {
            for ((index, box) in surface.sections.withIndex()) {
                if (gone(vehicle, surface, index)) continue
                val shade = 1.0f - 0.22f * index
                val debugBox = when (surface.kind) {
                    "WING" -> make(box.minimum, box.maximum, 0.0f, 0.85f * shade, 1.0f * shade)
                    "ELEVATOR" -> make(box.minimum, box.maximum, 1.0f * shade, 0.85f * shade, 0.0f)
                    "RUDDER" -> make(box.minimum, box.maximum, 1.0f * shade, 0.0f, 1.0f * shade)
                    else -> make(box.minimum, box.maximum, 0.0f, 1.0f * shade, 0.2f)
                }
                out.add(debugBox)
            }
        }
        vehicle.computed().aircraftTerrainContact?.wreckSections?.forEach { box ->
            out.add(make(box.minimum, box.maximum, 0.75f, 0.75f, 0.75f))
        }
        for (engine in layout.engines) {
            val box = make(engine.minimum, engine.maximum, 1.0f, 0.1f, 0.1f)
            out.add(DebugBox(box.box, box.red, box.green, box.blue, true))
        }
        return out
    }

    @JvmStatic
    fun damage(vehicle: VehicleEntity, id: ResourceLocation, amount: Double, source: DamageSource): ResourceLocation? {
        val layout = layout(vehicle) ?: return null
        if (vehicle.level().isClientSide || vehicle.isWreck || amount <= 0.0) return null
        val (part, index) = split(id) ?: return null
        if (part == FUSELAGE) {
            damageFuselage(vehicle, index, amount, source)
            return id
        }
        if (part == ENGINE) {
            damageEngine(vehicle, layout, index, amount, source)
            return id
        }
        val surface = layout.surfaces.firstOrNull { it.id == part } ?: return null
        val last = surface.sections.lastIndex
        val rootCount = if (surface.kind == "WING") 2 else 1
        val targetIndex = if (index < rootCount) {
            index
        } else {
            (last downTo rootCount).firstOrNull { !gone(vehicle, surface, it) } ?: index
        }
        val targetId = moduleId(part, targetIndex)
        val absorbed = absorbInto(vehicle, targetId, amount)
        if (gone(vehicle, targetId) && targetIndex < rootCount) {
            for (outer in (targetIndex + 1)..last) {
                destroy(vehicle, moduleId(part, outer))
            }
            if (surface.kind == "WING") {
                AircraftWreckBreakup.detach(vehicle, if (part == "wing_left") 1 else 2)
            }
        }
        damageFuselage(vehicle, fuselageOf(surface), absorbed * transfer(surface), source)
        return targetId
    }

    @JvmStatic
    fun onWingDetached(vehicle: VehicleEntity, sides: Int) {
        val layout = layout(vehicle) ?: return
        for ((bit, name) in listOf(1 to "wing_left", 2 to "wing_right")) {
            if ((sides and bit) == 0) continue
            val surface = layout.surfaces.firstOrNull { it.id == name } ?: continue
            val keepRoot = surface.sections.size > 1 && gone(vehicle, surface, 1)
            for (index in surface.sections.indices) {
                if (index > 0 || !keepRoot) {
                    destroy(vehicle, moduleId(name, index))
                }
            }
        }
    }

    @JvmStatic
    fun onKilled(vehicle: VehicleEntity): Boolean {
        val layout = layout(vehicle) ?: return false
        if (vehicle.level().isClientSide || vehicle.persistentData.getBoolean(KILL_ROLLED)) return false
        vehicle.persistentData.putBoolean(KILL_ROLLED, true)
        val random = vehicle.level().random
        val broke = ArrayList<String>()
        for (surface in layout.surfaces) {
            for (index in surface.sections.indices) {
                if (!gone(vehicle, surface, index) && random.nextDouble() < KILL_BREAK_CHANCE) {
                    tear(vehicle, surface, index)
                    broke.add("${surface.id}_$index")
                }
            }
        }
        val summary = broke.joinToString(",").ifEmpty { "none" }
        AircraftDamageLog.event(vehicle, "KILL_BREAK", "broke=$summary")
        return true
    }

    @JvmStatic
    fun clearKillRoll(vehicle: VehicleEntity) {
        vehicle.persistentData.remove(KILL_ROLLED)
    }

    @JvmStatic
    fun onCrash(vehicle: VehicleEntity) {
        val layout = layout(vehicle) ?: return
        for (surface in layout.surfaces) {
            for (index in surface.sections.indices) {
                destroy(vehicle, moduleId(surface.id, index))
            }
        }
    }

    @JvmStatic
    fun band(fraction: Double): EngineBand {
        return when {
            fraction > 0.8 -> EngineBand(1.0, 1.0)
            fraction > 0.6 -> EngineBand(0.8, 0.5)
            fraction > 0.4 -> EngineBand(0.6, 0.25)
            fraction > 0.2 -> EngineBand(0.4, 0.0)
            fraction > 0.0 -> EngineBand(0.2, 0.0)
            else -> EngineBand(0.0, 0.0)
        }
    }

    @JvmStatic
    fun engineFraction(vehicle: VehicleEntity, index: Int): Double {
        val state = vehicle.getVehicleModuleState(moduleId(ENGINE, index)) ?: return 1.0
        if (state.destroyed) return 0.0
        return if (state.maxHealth > 0.0f) (state.health / state.maxHealth).toDouble() else 1.0
    }

    internal fun severed(surface: AircraftDamageSurface, gone: (ResourceLocation) -> Boolean): Int {
        val firstGone = surface.sections.indices.firstOrNull { gone(moduleId(surface.id, it)) } ?: return 0
        return surface.sections.size - firstGone
    }

    private fun severed(vehicle: VehicleEntity, surface: AircraftDamageSurface): Int {
        return severed(surface) { gone(vehicle, it) }
    }

    internal fun elevatorSide(layout: AircraftDamageLayout, id: String, gone: (ResourceLocation) -> Boolean): Double {
        val surface = layout.surfaces.firstOrNull { it.kind == "ELEVATOR" && it.id == id } ?: return 1.0
        return elevatorAuthority(severed(surface, gone))
    }

    private fun pitchOf(left: Double, right: Double): Double = (left + right) / 2.0

    internal fun pitchAuthority(layout: AircraftDamageLayout, gone: (ResourceLocation) -> Boolean): Double {
        return pitchOf(elevatorSide(layout, "elevator_left", gone), elevatorSide(layout, "elevator_right", gone))
    }

    internal fun elevatorAuthority(lost: Int): Double = when (lost) {
        0 -> 1.0
        1 -> 1.0 / 3.0
        else -> 0.0
    }

    internal fun rudderAuthority(lost: Int): Double = (1.0 - lost / 3.0).coerceAtLeast(0.0)

    internal fun yawWander(lost: Int): Double = when (lost) {
        0 -> 0.0
        1 -> 1.5
        2 -> 4.0
        else -> 14.0
    }

    internal fun wingEffect(lost: Int): WingEffect = when (lost) {
        0 -> WingEffect(1.0, 0.0)
        1 -> WingEffect(0.85, 3.0)
        2 -> WingEffect(0.4, 35.0)
        else -> WingEffect(0.5, 0.0)
    }

    @JvmStatic
    fun flight(vehicle: VehicleEntity): Flight? {
        val layout = layout(vehicle) ?: return null
        fun lost(id: String): Int {
            val surface = layout.surfaces.firstOrNull { it.id == id } ?: return 0
            return severed(vehicle, surface)
        }

        val leftLost = lost("wing_left")
        val rightLost = lost("wing_right")
        val left = wingEffect(leftLost)
        val right = wingEffect(rightLost)
        val leftElevator = elevatorSide(layout, "elevator_left") { gone(vehicle, it) }
        val rightElevator = elevatorSide(layout, "elevator_right") { gone(vehicle, it) }

        val rudders = layout.surfaces.filter { it.kind == "RUDDER" }
        val ruddersLost = rudders.map { severed(vehicle, it) }
        val yawAuthority = if (rudders.isEmpty()) 1.0 else ruddersLost.sumOf { rudderAuthority(it) } / rudders.size
        val wander = if (rudders.isEmpty()) 0.0 else ruddersLost.sumOf { yawWander(it) } / rudders.size

        val now = vehicle.level().gameTime
        val seed = (vehicle.uuid.leastSignificantBits and 1023L).toDouble()
        var yawBias = wander * (0.65 * sin(now / 20.0 * 0.9 + seed) + 0.35 * sin(now / 20.0 * 2.3 + seed * 2.0))
        if (rudders.isNotEmpty() && ruddersLost.all { it >= 3 }) {
            val started = spinClock.getOrPut(vehicle) { now }
            val spinRamp = ((now - started) / 20.0 - (20.0 + seed % 40.0)) / 20.0
            yawBias += spinRamp.coerceIn(0.0, 1.0) * 70.0 * (if (seed.toInt() % 2 == 0) 1.0 else -1.0)
        } else {
            spinClock.remove(vehicle)
        }

        var thrust = 1.0
        var afterburner = 1.0
        val thrustEngines = layout.engines.withIndex().filter { it.value.role == "THRUST" }
        if (thrustEngines.isNotEmpty()) {
            val bands = thrustEngines.map { band(engineFraction(vehicle, it.index)) }
            thrust = bands.sumOf { it.cap } / bands.size
            afterburner = bands.sumOf { it.afterburner } / bands.size
            val engineYaw = thrustEngines.indices.sumOf { i ->
                (1.0 - bands[i].cap) * thrustEngines[i].value.exhaust.x
            }
            yawBias += (engineYaw / bands.size).coerceIn(-3.0, 3.0) * ENGINE_OUT_YAW_PER_BLOCK
        }

        return Flight(
            rollAuthority = left.rollAuthority * right.rollAuthority,
            rollBias = left.rollBias - right.rollBias,
            pitchAuthority = pitchOf(leftElevator, rightElevator),
            yawAuthority = yawAuthority,
            yawBias = yawBias,
            elevatorRollCoupling = (leftElevator - rightElevator) * ELEVATOR_ROLL_COUPLING,
            thrust = thrust,
            afterburner = afterburner,
            leftWingOutLost = leftLost,
            rightWingOutLost = rightLost,
        )
    }

    @JvmStatic
    fun rotorcraft(vehicle: VehicleEntity): Rotorcraft? {
        val layout = layout(vehicle) ?: return null
        val rotors = layout.engines.withIndex().filter { it.value.role == "ROTOR" }
        val shafts = layout.engines.withIndex().filter { it.value.role == "TURBOSHAFT" }
        val power = if (shafts.isEmpty()) 1.0 else shafts.sumOf { band(engineFraction(vehicle, it.index)).cap } / shafts.size
        val rotor = if (rotors.isEmpty()) 1.0 else rotors.sumOf { band(engineFraction(vehicle, it.index)).cap } / rotors.size

        val wingLost = layout.surfaces
            .filter { it.kind == "WING" }
            .associate { surface -> surface.id to surface.sections.indices.count { gone(vehicle, surface, it) } }
        val leftLost = wingLost["wing_left"] ?: 0
        val rightLost = wingLost["wing_right"] ?: 0
        val lift = power * rotor * (1.0 - WING_SECTION_LIFT * (leftLost + rightLost))
        val rollBias = WING_SECTION_ROLL * (leftLost - rightLost)

        val tailLost = layout.surfaces.firstOrNull { it.kind == "TAIL" }?.let { severed(vehicle, it) } ?: 0
        val tailRotorCap = layout.engines.withIndex()
            .firstOrNull { it.value.role == "TAIL_ROTOR" }
            ?.let { band(engineFraction(vehicle, it.index)).cap } ?: 1.0
        val sign = if ((vehicle.uuid.leastSignificantBits and 1L) == 0L) 1.0 else -1.0

        return if (layout.coaxial) {
            Rotorcraft(lift, 1.0 - 0.2 * tailLost, 0.0, 1.0 - 0.25 * tailLost, power, rotor, rollBias)
        } else if (tailLost <= 0 && tailRotorCap > 0.0) {
            Rotorcraft(lift, tailRotorCap, 0.0, 1.0, power, rotor, rollBias)
        } else {
            Rotorcraft(lift, 0.0, 120.0 * sign * lift, 0.35, power, rotor, rollBias)
        }
    }

    internal data class BlastTarget(val id: ResourceLocation, val distance: Double)

    class DebugBox(
        val box: OBB,
        val red: Float,
        val green: Float,
        val blue: Float,
        val engine: Boolean = false,
    )

    data class EngineBand(val cap: Double, val afterburner: Double)

    data class Flight(
        val rollAuthority: Double,
        val rollBias: Double,
        val pitchAuthority: Double,
        val yawAuthority: Double,
        val yawBias: Double,
        val elevatorRollCoupling: Double,
        val thrust: Double,
        val afterburner: Double,
        val leftWingOutLost: Int,
        val rightWingOutLost: Int,
    )

    data class Rotorcraft(
        val lift: Double,
        val yawAuthority: Double,
        val spinDegreesPerSecond: Double,
        val control: Double,
        val power: Double = lift,
        val rotor: Double = 1.0,
        val rollBiasDegreesPerSecond: Double = 0.0,
    )

    internal data class WingEffect(val rollAuthority: Double, val rollBias: Double)
}
