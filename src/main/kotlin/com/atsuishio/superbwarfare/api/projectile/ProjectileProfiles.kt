package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.data.CustomData
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltTracer
import com.atsuishio.superbwarfare.data.projectile.DefaultProjectileProfile
import com.atsuishio.superbwarfare.data.projectile.MotionSyncPolicy
import com.atsuishio.superbwarfare.data.projectile.PenetrationCurve
import com.atsuishio.superbwarfare.data.projectile.ProjectileCombatData
import com.atsuishio.superbwarfare.data.projectile.ProjectileTrailMode
import com.atsuishio.superbwarfare.data.projectile.RicochetCurve
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile.MotionSyncMode
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.util.Collections
import java.util.Locale
import java.util.WeakHashMap
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.DoubleTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.Tag
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.phys.Vec3

object ProjectileProfiles {
    private const val PROFILE_TAG = "SBWProjectileProfile"
    private const val PROFILE_SNAPSHOT_TAG = "SBWProjectileProfileSnapshot"
    private const val SHOT_SEQUENCE_TAG = "SBWProjectileShotSequence"
    private const val PROFILE_SNAPSHOT_VERSION = 1

    private val cacheGeneration = AtomicLong()
    private val resolvedProfiles = ConcurrentHashMap<ResourceLocation, CachedProfile>()
    private val serverLaunchPositions: MutableMap<Entity, Vec3> = Collections.synchronizedMap(WeakHashMap())

    @JvmStatic
    fun assign(entity: Entity, id: ResourceLocation?) {
        (entity as? ProfiledProjectile)?.setProjectileProfileId(id)
    }

    @JvmStatic
    fun assignShotTracerPolicy(entity: Entity, policy: ProjectileBeltTracer?): Boolean {
        if (policy == null || policy == ProjectileBeltTracer.INHERIT) {
            return true
        }
        val profiled = entity as? ProfiledProjectile ?: return false
        val current = profiled.resolvedProjectileProfile ?: return false
        val snapshot = shotTracerProfile(current, policy)
        profiled.copyProjectileProfileFrom(SnapshotProfileSource(snapshot.id, snapshot))
        return true
    }

    internal fun shotTracerProfile(template: ResolvedProjectileProfile, policy: ProjectileBeltTracer): ResolvedProjectileProfile {
        if (policy === ProjectileBeltTracer.INHERIT) return template
        val patch = ProjectileProfilePolicies.presentation(
            ProjectilePresentationInput(template, ProjectilePresentationPurpose.SHOT_TRACER, policy, template.renderScale)
        )
        val suppressed = policy === ProjectileBeltTracer.NONE || policy === ProjectileBeltTracer.SUPPRESS
        return if (patch == null && !suppressed) {
            template
        } else {
            presentationSnapshot(
                template,
                patch,
                template.trailMode,
                fragment = false,
                forcedTrail = if (suppressed) ProjectileTrailMode.SUPPRESS else null
            )
        }
    }

    @JvmStatic
    fun assignTypedSmallWhiteTracerPresentation(entity: Entity): Boolean {
        val profiled = entity as? ProfiledProjectile ?: return false
        val current = profiled.resolvedProjectileProfile ?: return false
        val patch = ProjectileProfilePolicies.presentation(
            ProjectilePresentationInput(current, ProjectilePresentationPurpose.SMALL_WHITE_TRACER, null, current.renderScale)
        ) ?: return true
        val snapshot = presentationSnapshot(current, patch, current.trailMode, fragment = false)
        profiled.copyProjectileProfileFrom(SnapshotProfileSource(snapshot.id, snapshot))
        return true
    }

    internal fun presentationSnapshot(
        template: ResolvedProjectileProfile,
        patch: ProjectilePresentationPatch?,
        fallbackTrail: ProjectileTrailMode,
        fragment: Boolean,
        forcedTrail: ProjectileTrailMode? = null
    ): ResolvedProjectileProfile {
        return ResolvedProjectileProfile(
            id = template.id,
            combat = template.combat,
            visualProfileId = template.visualProfileId,
            impactVisualProfileId = if (fragment) null else template.impactVisualProfileId,
            motionSync = template.motionSync,
            collision = template.collision,
            luminance = template.luminance,
            trailMode = forcedTrail ?: patch?.trailMode ?: fallbackTrail,
            renderScale = patch?.renderScale ?: template.renderScale,
            extensions = patch?.extensions() ?: template.extensions(),
            guidedPropulsion = template.guidedPropulsion
        )
    }

    @JvmStatic
    fun assignShotSequence(entity: Entity, sequence: Long) {
        (entity as? SequencedProjectile)?.setProjectileShotSequence(sequence.coerceAtLeast(0L))
    }

    @JvmStatic
    fun shotSequence(entity: Entity): Long {
        return (entity as? SequencedProjectile)?.projectileShotSequence?.coerceAtLeast(0L) ?: 0L
    }

    @JvmStatic
    fun profileId(entity: Entity): ResourceLocation? {
        return (entity as? ProfiledProjectile)?.projectileProfileId
    }

    @JvmStatic
    fun resolve(entity: Entity): ResolvedProjectileProfile? {
        return (entity as? ProfiledProjectile)?.resolvedProjectileProfile
    }

    @JvmStatic
    fun hasConflictingPhysicalPropulsion(id: ResourceLocation?): Boolean {
        val data = id?.let { CustomData.PROJECTILE_PROFILE[it.toString()] } ?: return false
        return hasConflictingPhysicalPropulsion(data)
    }

    internal fun hasConflictingPhysicalPropulsion(data: DefaultProjectileProfile): Boolean {
        val hasFlightExtension = data.extensions.has(PhysicalRocketFlight.ID.toString())
            || data.extensions.has(GuidedPhysicalRocketFlight.ID.toString())
            || data.extensions.has(TvPhysicalRocketFlight.ID.toString())
        return (data.guidedPropulsion != null && hasFlightExtension)
            || (data.extensions.has(GuidedPhysicalRocketFlight.ID.toString()) && data.extensions.has(TvPhysicalRocketFlight.ID.toString()))
    }

    @JvmStatic
    fun guidedPropulsion(entity: Entity): GuidedPropulsionProfile? {
        return resolve(entity)?.guidedPropulsion
    }

    @JvmStatic
    fun resolve(id: ResourceLocation?): ResolvedProjectileProfile? {
        if (id == null) return null
        while (true) {
            val generation = cacheGeneration.get()
            val cached = resolvedProfiles[id]?.takeIf { it.generation == generation }
            if (cached != null) return cached.profile

            val resolved = resolveUncached(id)
            if (cacheGeneration.get() == generation) {
                if (resolved == null) return null
                val entry = CachedProfile(generation, resolved)
                resolvedProfiles[id] = entry
                if (cacheGeneration.get() == generation) {
                    return resolved
                }
                resolvedProfiles.remove(id, entry)
            }
        }
    }

    @JvmStatic
    fun invalidateCache() {
        cacheGeneration.incrementAndGet()
        resolvedProfiles.clear()
    }

    @JvmStatic
    fun recordServerLaunchPosition(entity: Entity, position: Vec3?) {
        if (!entity.level().isClientSide && finite(position)) {
            serverLaunchPositions[entity] = Vec3(position!!.x, position.y, position.z)
        } else {
            serverLaunchPositions.remove(entity)
        }
    }

    @JvmStatic
    fun clearServerLaunchPosition(entity: Entity) {
        serverLaunchPositions.remove(entity)
    }

    @JvmStatic
    fun launchToImpactTravelRangeMetres(entity: Entity, impactPosition: Vec3?): Double? {
        if (entity.level().isClientSide || !finite(impactPosition)) return null
        val origin = serverLaunchPositions[entity] ?: return null
        val dx = impactPosition!!.x - origin.x
        val dy = impactPosition.y - origin.y
        val dz = impactPosition.z - origin.z
        val distance = kotlin.math.sqrt(dx * dx + dy * dy + dz * dz)
        return distance.takeIf { it.isFinite() && it >= 0.0 }
    }

    private fun resolveUncached(id: ResourceLocation): ResolvedProjectileProfile? {
        val data = CustomData.PROJECTILE_PROFILE[id.toString()] ?: return null
        if (hasConflictingPhysicalPropulsion(data)) return null

        val combat = data.combat?.let { completeCombatDescriptor(id, it) ?: return null }
        val collision = data.collision?.let {
            if (it.width > 0.0f && it.height > 0.0f) ResolvedProjectileCollision(it.width, it.height) else null
        }
        val renderScale = data.renderScale?.takeIf { it > 0.0f } ?: 1.0f

        val guidedPropulsion = data.guidedPropulsion
            ?.takeIf { supportsGuidedMunition(combat?.munitionType) }
            ?.let { GuidedPropulsionProfile.from(it) }
            ?.let { base ->
                val motorResult = runCatching {
                    RocketMotorFlight.parseExtension(data.extensions.get(RocketMotorFlight.ID.toString()))
                }
                if (motorResult.isFailure) {
                    null
                } else {
                    base.copy(rocketMotor = motorResult.getOrNull())
                }
            }

        return ResolvedProjectileProfile(
            id = id,
            combat = combat,
            visualProfileId = data.visualProfile,
            impactVisualProfileId = data.impactVisualProfile,
            motionSync = data.motionSync,
            collision = collision,
            luminance = data.luminance.coerceIn(0, 15),
            trailMode = data.trailMode,
            renderScale = renderScale,
            extensions = data.extensions,
            guidedPropulsion = guidedPropulsion
        )
    }

    private fun supportsGuidedMunition(munitionType: ResourceLocation?): Boolean {
        val path = munitionType?.path?.lowercase(Locale.ROOT) ?: return false
        return path == "atgm" || path == "guided" || path == "sam"
    }

    private fun completeCombatDescriptor(profileId: ResourceLocation, data: ProjectileCombatData): ProjectileCombatDescriptor? {
        val hullDamageClass = data.hullDamageClass ?: return null
        val hullDamage = data.hullDamage ?: return null
        val moduleDamage = data.moduleDamage ?: return null
        if (hullDamage < 0 || moduleDamage < 0) return null

        val caliberMm = data.caliberMm?.takeIf { it.isFinite() && it > 0.0 }
        if (data.caliberMm != null && caliberMm == null) return null

        val diameterMm = data.diameterMm?.takeIf { it.isFinite() && it > 0.0 }
        if (data.diameterMm != null && diameterMm == null) return null

        if (caliberMm == null && diameterMm == null) return null

        val heAspect = data.heAspect?.let { aspect ->
            val penetration = aspect.penetrationMm?.takeIf { it.isFinite() && it >= 0.0 } ?: return null
            val heHull = aspect.hullDamage?.takeIf { it >= 0 } ?: return null
            val heModule = aspect.moduleDamage?.takeIf { it >= 0 } ?: return null
            ProjectileHeAspect(penetration, heHull, heModule)
        }

        return ProjectileCombatDescriptor(
            profileId = profileId,
            weaponId = data.weaponId,
            roundId = data.roundId,
            munitionType = data.munitionType,
            damageType = data.damageType,
            caliberMm = caliberMm,
            penetrationMm = data.penetrationMm,
            tandem = data.tandem,
            penetrationCurve = data.penetrationCurve?.takeIf { it.isValid() },
            ricochetCurve = data.ricochetCurve?.takeIf { it.isValid() },
            diameterMm = diameterMm,
            hullDamageClass = hullDamageClass,
            hullDamage = hullDamage,
            moduleDamage = moduleDamage,
            heAspect = heAspect
        )
    }

    @JvmStatic
    fun copy(source: Entity, target: Entity) {
        val sourceProfiled = source as? ProfiledProjectile ?: return
        val targetProfiled = target as? ProfiledProjectile ?: return
        targetProfiled.copyProjectileProfileFrom(sourceProfiled)
        val sourceSequence = (source as? SequencedProjectile)?.projectileShotSequence ?: 0L
        (target as? SequencedProjectile)?.setProjectileShotSequence(sourceSequence)
    }

    @JvmStatic
    fun assignImpactTracerProfile(entity: Entity, templateId: ResourceLocation?, renderScale: Float): Boolean {
        val template = resolve(templateId) ?: return false
        return assignImpactFragmentProfile(entity, template, renderScale)
    }

    @JvmStatic
    fun assignImpactFragmentProfile(entity: Entity, template: ResolvedProjectileProfile, renderScale: Float): Boolean {
        val profiled = entity as? ProfiledProjectile ?: return false
        if (template.combat == null) return false
        val snapshot = impactFragmentProfile(template, renderScale)
        profiled.copyProjectileProfileFrom(SnapshotProfileSource(snapshot.id, snapshot))
        return true
    }

    internal fun impactFragmentProfile(template: ResolvedProjectileProfile, renderScale: Float): ResolvedProjectileProfile {
        val patch = if (renderScale.isFinite() && renderScale > 0.0f) {
            ProjectileProfilePolicies.presentation(
                ProjectilePresentationInput(template, ProjectilePresentationPurpose.IMPACT_FRAGMENT, null, renderScale)
            )
        } else {
            null
        }
        return presentationSnapshot(template, patch, ProjectileTrailMode.SUPPRESS, fragment = true)
    }

    @JvmStatic
    fun combatDescriptor(entity: Entity): ProjectileCombatDescriptor? {
        return resolve(entity)?.combat
    }

    @JvmStatic
    fun suppressesVehicleBlockDamage(entity: Entity): Boolean {
        val projectile = entity as? Projectile ?: return false
        val owner = projectile.owner ?: return false
        val profiled = entity as? ProfiledProjectile ?: return false
        val input = ProjectileTerrainInput(
            profiled.projectileProfileId,
            profiled.resolvedProjectileProfile?.combat?.weaponId,
            owner.rootVehicle is VehicleEntity
        )
        return ProjectileProfilePolicies.terrain(input) === ProjectileTerrainDecision.KEEP
    }

    @JvmStatic
    fun isKpvtRoundId(roundId: ResourceLocation?): Boolean {
        return ProjectileProfilePolicies.roundMatches(ProjectileRoundQuery.CYCLIC_145, roundId)
    }

    @JvmStatic
    fun isKpvtProjectile(entity: Entity): Boolean {
        return isKpvtRoundId(combatDescriptor(entity)?.roundId)
    }

    @JvmStatic
    fun isSmallWhiteTracerRoundId(roundId: ResourceLocation?): Boolean {
        return ProjectileProfilePolicies.roundMatches(ProjectileRoundQuery.SMALL_WHITE_TRACER, roundId)
    }

    @JvmStatic
    fun penetrationMm(entity: Entity, travelRangeMetres: Double): Double? {
        return resolve(entity)?.combat?.penetrationAtTravelRange(travelRangeMetres)
    }

    private fun finite(position: Vec3?): Boolean {
        return position != null && position.x.isFinite() && position.y.isFinite() && position.z.isFinite()
    }

    @JvmStatic
    fun motionSyncMode(projectile: ProfiledProjectile, legacy: MotionSyncMode): MotionSyncMode {
        val policy = projectile.resolvedProjectileProfile?.motionSync ?: MotionSyncPolicy.INHERIT
        return when (policy) {
            MotionSyncPolicy.INHERIT -> legacy
            MotionSyncPolicy.NONE -> MotionSyncMode.NONE
            MotionSyncPolicy.ENTITY_INTERVAL -> MotionSyncMode.ENTITY_INTERVAL
            MotionSyncPolicy.EVERY_TICK -> MotionSyncMode.EVERY_TICK
        }
    }

    @JvmStatic
    fun writeSpawnData(projectile: ProfiledProjectile, buffer: FriendlyByteBuf) {
        val id = projectile.projectileProfileId
        buffer.writeBoolean(id != null)
        if (id != null) {
            buffer.writeResourceLocation(id)
        }
        val snapshot = projectile.resolvedProjectileProfile
        buffer.writeVarInt(if (snapshot != null) ProjectileProfileTable.handleOf(snapshot) else 0)
        val sequence = (projectile as? SequencedProjectile)?.projectileShotSequence?.coerceAtLeast(0L) ?: 0L
        buffer.writeVarLong(sequence)
    }

    @JvmStatic
    fun readSpawnData(projectile: ProfiledProjectile, buffer: FriendlyByteBuf) {
        if (!buffer.isReadable) return
        val id = if (buffer.readBoolean()) {
            if (!buffer.isReadable) return
            runCatching { buffer.readResourceLocation() }.getOrNull() ?: return
        } else {
            null
        }
        val snapshot = if (buffer.isReadable) {
            val handle = runCatching { buffer.readVarInt() }.getOrNull()
            handle?.let { ProjectileProfileTable.received(it) }?.takeIf { id == null || it.id == id }
        } else {
            null
        }
        applyDecodedProfile(projectile, id, snapshot)
        if (buffer.isReadable) {
            val sequence = runCatching { buffer.readVarLong() }.getOrNull()
            if (sequence != null) {
                (projectile as? SequencedProjectile)?.setProjectileShotSequence(sequence.coerceAtLeast(0L))
            }
        }
    }

    @JvmStatic
    fun writeAdditionalSaveData(projectile: ProfiledProjectile, compound: CompoundTag) {
        projectile.projectileProfileId?.let {
            compound.putString(PROFILE_TAG, it.toString())
        }
        projectile.resolvedProjectileProfile?.let {
            compound.put(PROFILE_SNAPSHOT_TAG, encodeSnapshot(it))
        }
        val shotSequence = (projectile as? SequencedProjectile)?.projectileShotSequence ?: 0L
        if (shotSequence > 0L) {
            compound.putLong(SHOT_SEQUENCE_TAG, shotSequence)
        }
    }

    @JvmStatic
    fun readAdditionalSaveData(projectile: ProfiledProjectile, compound: CompoundTag) {
        val hasLegacyId = compound.contains(PROFILE_TAG, Tag.TAG_STRING.toInt())
        val rawId = if (hasLegacyId) compound.getString(PROFILE_TAG) else null
        val id = rawId?.let { ResourceLocation.tryParse(it) }
        val snapshot = if (compound.contains(PROFILE_SNAPSHOT_TAG, Tag.TAG_COMPOUND.toInt())) {
            decodeSnapshot(compound.getCompound(PROFILE_SNAPSHOT_TAG), id)
        } else {
            null
        }
        if (hasLegacyId || snapshot != null) {
            applyDecodedProfile(projectile, id, snapshot)
        }
        if (projectile is SequencedProjectile && compound.contains(SHOT_SEQUENCE_TAG, Tag.TAG_LONG.toInt())) {
            projectile.setProjectileShotSequence(compound.getLong(SHOT_SEQUENCE_TAG).coerceAtLeast(0L))
        }
    }

    private fun applyDecodedProfile(projectile: ProfiledProjectile, legacyId: ResourceLocation?, snapshot: ResolvedProjectileProfile?) {
        if (snapshot == null) {
            projectile.setProjectileProfileId(legacyId)
        } else {
            projectile.copyProjectileProfileFrom(SnapshotProfileSource(snapshot.id, snapshot))
        }
    }

    @JvmStatic
    fun presentationSnapshot(profile: ResolvedProjectileProfile): CompoundTag {
        return encodeSnapshot(profile)
    }

    @JvmStatic
    fun readPresentationSnapshot(tag: CompoundTag, id: ResourceLocation): ResolvedProjectileProfile? {
        return decodeSnapshot(tag, id)
    }

    private fun encodeSnapshot(profile: ResolvedProjectileProfile): CompoundTag {
        val root = CompoundTag()
        root.putInt("Version", PROFILE_SNAPSHOT_VERSION)
        root.putString("Id", profile.id.toString())

        profile.combat?.let { combat ->
            val combatTag = CompoundTag()
            combatTag.putString("ProfileId", combat.profileId.toString())
            combat.weaponId?.let { combatTag.putString("WeaponId", it.toString()) }
            combat.roundId?.let { combatTag.putString("RoundId", it.toString()) }
            combat.munitionType?.let { combatTag.putString("MunitionType", it.toString()) }
            combat.damageType?.let { combatTag.putString("DamageType", it.toString()) }
            combat.caliberMm?.let { combatTag.putDouble("CaliberMm", it) }
            combat.diameterMm?.let { combatTag.putDouble("DiameterMm", it) }
            combatTag.putString("HullDamageClass", combat.hullDamageClass.name)
            combatTag.putInt("HullDamage", combat.hullDamage)
            combatTag.putInt("ModuleDamage", combat.moduleDamage)
            combat.penetrationMm?.let { combatTag.putDouble("PenetrationMm", it) }
            combat.penetrationCurve?.takeIf { it.isValid() }?.let { curve ->
                val curveTag = CompoundTag()
                curveTag.put("DistancesMetres", doubleListTag(curve.distancesMetres))
                curveTag.put("PenetrationMm", doubleListTag(curve.penetrationMm))
                combatTag.put("PenetrationCurve", curveTag)
            }
            combat.ricochetCurve?.takeIf { it.isValid() }?.let { curve ->
                val curveTag = CompoundTag()
                curveTag.put("IncidenceAnglesDegrees", doubleListTag(curve.incidenceAnglesDegrees))
                curveTag.put("Probability", doubleListTag(curve.probability))
                combatTag.put("RicochetCurve", curveTag)
            }
            combatTag.putBoolean("Tandem", combat.tandem)
            combat.heAspect?.let { aspect ->
                val heTag = CompoundTag()
                heTag.putDouble("PenetrationMm", aspect.penetrationMm)
                heTag.putInt("HullDamage", aspect.hullDamage)
                heTag.putInt("ModuleDamage", aspect.moduleDamage)
                combatTag.put("HeAspect", heTag)
            }
            root.put("Combat", combatTag)
        }

        profile.visualProfileId?.let { root.putString("VisualProfileId", it.toString()) }
        profile.impactVisualProfileId?.let { root.putString("ImpactVisualProfileId", it.toString()) }
        root.putString("MotionSync", profile.motionSync.name)
        profile.collision?.let { collision ->
            val collisionTag = CompoundTag()
            collisionTag.putFloat("Width", collision.width)
            collisionTag.putFloat("Height", collision.height)
            root.put("Collision", collisionTag)
        }
        root.putInt("Luminance", profile.luminance)
        root.putString("TrailMode", profile.trailMode.name)
        root.putFloat("RenderScale", profile.renderScale)
        profile.guidedPropulsion?.let { root.put("GuidedPropulsion", it.toTag()) }
        root.putString("Extensions", profile.extensions().toString())
        return root
    }

    private fun decodeSnapshot(tag: CompoundTag, expectedId: ResourceLocation?): ResolvedProjectileProfile? {
        if (!tag.contains("Version", Tag.TAG_INT.toInt()) || tag.getInt("Version") != PROFILE_SNAPSHOT_VERSION) {
            return null
        }
        val id = readResourceLocation(tag, "Id") ?: return null
        if (expectedId != null && id != expectedId) return null

        val combat = if (tag.contains("Combat", Tag.TAG_COMPOUND.toInt())) {
            val combatTag = tag.getCompound("Combat")
            val hullDamageClass = if (combatTag.contains("HullDamageClass", Tag.TAG_STRING.toInt())) {
                val name = combatTag.getString("HullDamageClass")
                ProjectileHullDamageClass.entries.firstOrNull { it.name == name }
            } else {
                null
            } ?: return null

            val hullDamage = readNonNegativeInt(combatTag, "HullDamage") ?: return null
            val moduleDamage = readNonNegativeInt(combatTag, "ModuleDamage") ?: return null
            val hasCaliber = combatTag.contains("CaliberMm")
            val hasDiameter = combatTag.contains("DiameterMm")
            val caliberMm = readFiniteDouble(combatTag, "CaliberMm")
            val diameterMm = readFiniteDouble(combatTag, "DiameterMm")
            if ((hasCaliber && caliberMm == null)
                || (hasDiameter && diameterMm == null)
                || (caliberMm != null && caliberMm <= 0.0)
                || (diameterMm != null && diameterMm <= 0.0)
                || (caliberMm == null && diameterMm == null)
            ) {
                return null
            }

            val heAspect = if (combatTag.contains("HeAspect", Tag.TAG_COMPOUND.toInt())) {
                val heTag = combatTag.getCompound("HeAspect")
                val penetration = readFiniteDouble(heTag, "PenetrationMm")?.takeIf { it >= 0.0 } ?: return null
                val heHull = readNonNegativeInt(heTag, "HullDamage") ?: return null
                val heModule = readNonNegativeInt(heTag, "ModuleDamage") ?: return null
                ProjectileHeAspect(penetration, heHull, heModule)
            } else {
                null
            }

            ProjectileCombatDescriptor(
                profileId = readResourceLocation(combatTag, "ProfileId") ?: id,
                weaponId = readResourceLocation(combatTag, "WeaponId"),
                roundId = readResourceLocation(combatTag, "RoundId"),
                munitionType = readResourceLocation(combatTag, "MunitionType"),
                damageType = readResourceLocation(combatTag, "DamageType"),
                caliberMm = caliberMm,
                penetrationMm = readFiniteDouble(combatTag, "PenetrationMm"),
                tandem = combatTag.contains("Tandem", Tag.TAG_BYTE.toInt()) && combatTag.getBoolean("Tandem"),
                penetrationCurve = readPenetrationCurve(combatTag),
                ricochetCurve = readRicochetCurve(combatTag),
                diameterMm = diameterMm,
                hullDamageClass = hullDamageClass,
                hullDamage = hullDamage,
                moduleDamage = moduleDamage,
                heAspect = heAspect
            )
        } else {
            null
        }

        val collision = if (tag.contains("Collision", Tag.TAG_COMPOUND.toInt())) {
            val collisionTag = tag.getCompound("Collision")
            val width = collisionTag.getFloat("Width")
            val height = collisionTag.getFloat("Height")
            if (collisionTag.contains("Width", Tag.TAG_FLOAT.toInt())
                && collisionTag.contains("Height", Tag.TAG_FLOAT.toInt())
                && width.isFinite() && height.isFinite() && width > 0.0f && height > 0.0f
            ) {
                ResolvedProjectileCollision(width, height)
            } else {
                null
            }
        } else {
            null
        }

        val luminance = if (tag.contains("Luminance", Tag.TAG_INT.toInt())) tag.getInt("Luminance").coerceIn(0, 15) else 0
        val rawScale = tag.getFloat("RenderScale")
        val renderScale = if (tag.contains("RenderScale", Tag.TAG_FLOAT.toInt()) && rawScale.isFinite() && rawScale > 0.0f) {
            rawScale
        } else {
            1.0f
        }
        val motionSync = if (tag.contains("MotionSync", Tag.TAG_STRING.toInt())) {
            val name = tag.getString("MotionSync")
            MotionSyncPolicy.entries.firstOrNull { it.name == name } ?: MotionSyncPolicy.INHERIT
        } else {
            MotionSyncPolicy.INHERIT
        }
        val trailMode = if (tag.contains("TrailMode", Tag.TAG_STRING.toInt())) {
            val name = tag.getString("TrailMode")
            ProjectileTrailMode.entries.firstOrNull { it.name == name } ?: ProjectileTrailMode.DEFAULT
        } else {
            ProjectileTrailMode.DEFAULT
        }

        return ResolvedProjectileProfile(
            id = id,
            combat = combat,
            visualProfileId = readResourceLocation(tag, "VisualProfileId"),
            impactVisualProfileId = readResourceLocation(tag, "ImpactVisualProfileId"),
            motionSync = motionSync,
            collision = collision,
            luminance = luminance,
            trailMode = trailMode,
            renderScale = renderScale,
            extensions = readExtensions(tag),
            guidedPropulsion = readGuidedPropulsion(tag, combat)
        )
    }

    private fun readResourceLocation(tag: CompoundTag, key: String): ResourceLocation? {
        return if (tag.contains(key, Tag.TAG_STRING.toInt())) ResourceLocation.tryParse(tag.getString(key)) else null
    }

    private fun readFiniteDouble(tag: CompoundTag, key: String): Double? {
        if (!tag.contains(key, Tag.TAG_DOUBLE.toInt())) return null
        return tag.getDouble(key).takeIf { it.isFinite() }
    }

    private fun readNonNegativeInt(tag: CompoundTag, key: String): Int? {
        if (!tag.contains(key, Tag.TAG_INT.toInt())) return null
        return tag.getInt(key).takeIf { it >= 0 }
    }

    private fun readPenetrationCurve(tag: CompoundTag): PenetrationCurve? {
        if (!tag.contains("PenetrationCurve", Tag.TAG_COMPOUND.toInt())) return null
        val curveTag = tag.getCompound("PenetrationCurve")
        val distances = readDoubleList(curveTag, "DistancesMetres") ?: return null
        val values = readDoubleList(curveTag, "PenetrationMm") ?: return null
        if (distances.size != values.size) return null
        return PenetrationCurve(distances, values).takeIf { it.isValid() }
    }

    private fun readRicochetCurve(tag: CompoundTag): RicochetCurve? {
        if (!tag.contains("RicochetCurve", Tag.TAG_COMPOUND.toInt())) return null
        val curveTag = tag.getCompound("RicochetCurve")
        val angles = readDoubleList(curveTag, "IncidenceAnglesDegrees") ?: return null
        val probabilities = readDoubleList(curveTag, "Probability") ?: return null
        if (angles.size != probabilities.size) return null
        return RicochetCurve(angles, probabilities).takeIf { it.isValid() }
    }

    private fun readGuidedPropulsion(tag: CompoundTag, combat: ProjectileCombatDescriptor?): GuidedPropulsionProfile? {
        if (supportsGuidedMunition(combat?.munitionType) && tag.contains("GuidedPropulsion", Tag.TAG_COMPOUND.toInt())) {
            return GuidedPropulsionProfile.fromTag(tag.getCompound("GuidedPropulsion"))
        }
        return null
    }

    private fun doubleListTag(values: List<Double>): ListTag {
        val list = ListTag()
        values.forEach { list.add(DoubleTag.valueOf(it)) }
        return list
    }

    private fun readDoubleList(tag: CompoundTag, key: String): List<Double>? {
        if (!tag.contains(key, Tag.TAG_LIST.toInt())) return null
        val list = tag.getList(key, Tag.TAG_DOUBLE.toInt())
        if (list.size !in 1..32) return null
        val result = ArrayList<Double>(list.size)
        for (index in 0 until list.size) {
            val element = list[index] as? DoubleTag ?: return null
            val value = element.asDouble
            if (!value.isFinite() || value < 0.0) return null
            result.add(value)
        }
        return result
    }

    private fun readExtensions(tag: CompoundTag): JsonObject {
        if (!tag.contains("Extensions", Tag.TAG_STRING.toInt())) return JsonObject()
        val parsed = runCatching { JsonParser.parseString(tag.getString("Extensions")) }.getOrNull()
        return parsed?.takeIf { it.isJsonObject }?.asJsonObject ?: JsonObject()
    }

    private data class CachedProfile(
        val generation: Long,
        val profile: ResolvedProjectileProfile
    )

    private class SnapshotProfileSource(
        private val id: ResourceLocation,
        private val profile: ResolvedProjectileProfile
    ) : ProfiledProjectile {
        override fun getProjectileProfileId(): ResourceLocation = id

        override fun getResolvedProjectileProfile(): ResolvedProjectileProfile = profile

        override fun setProjectileProfileId(id: ResourceLocation?) {
            throw UnsupportedOperationException("Decoded projectile profile snapshots are immutable")
        }
    }
}
