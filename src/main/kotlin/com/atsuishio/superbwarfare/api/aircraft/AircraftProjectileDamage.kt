package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.api.aircraft.AircraftHitRules.Kind
import com.atsuishio.superbwarfare.api.projectile.NativeVehicleHitFeedback
import com.atsuishio.superbwarfare.api.projectile.ProjectileCalibers
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactContext
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactDisposition
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactResult
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactVisualPolicy
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRequest
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy
import com.atsuishio.superbwarfare.api.vehicle.weapon.AircraftRoundConsolidation
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.projectile.CannonShellEntity
import com.atsuishio.superbwarfare.entity.projectile.JavelinMissileEntity
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity
import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile
import com.atsuishio.superbwarfare.entity.projectile.RpgRocketStandardEntity
import com.atsuishio.superbwarfare.entity.projectile.RpgRocketTBGEntity
import com.atsuishio.superbwarfare.entity.projectile.SmallRocketEntity
import com.atsuishio.superbwarfare.entity.projectile.SwarmDroneEntity
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.tools.DamageTypeTool
import com.atsuishio.superbwarfare.tools.blast.ExternalMunitionBlasts
import com.atsuishio.superbwarfare.tools.blast.StruckVehicles
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.DamageTypeTags
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.phys.Vec3
import java.util.Locale
import kotlin.math.max

object AircraftProjectileDamage {
    private val NATIVE_FOLLOWUP: ProjectileImpactResult =
        ProjectileImpactResult.builder(ProjectileImpactDisposition.DEFAULT)
            .suppressNativeModuleDamage(true)
            .suppressDefaultExplosion(true)
            .visualPolicy(ProjectileImpactVisualPolicy.SUPPRESS)
            .build()
    private val INVALID_CONTACT: ProjectileImpactResult =
        ProjectileImpactResult.builder(ProjectileImpactDisposition.CONSUME).build()
    private const val RAY_BACK: Double = 4.0
    private const val RAY_ON: Double = 12.0
    private const val STRUCK_SECTIONS: String = "SBWAircraftStruckSections"

    @JvmStatic
    fun isAircraft(entity: Entity?): Boolean {
        return entity is VehicleEntity && AircraftProjectileHitPolicy.appliesTo(entity.vehicleType)
    }

    @JvmStatic
    fun resolve(context: ProjectileImpactContext): ProjectileImpactResult? {
        if (context.kind != ProjectileImpactContext.Kind.ENTITY ||
            context.projectile.level().isClientSide ||
            !isAircraft(context.target)
        ) {
            return null
        }
        val vehicle = context.target as VehicleEntity
        if (vehicle.level() !== context.projectile.level()) return INVALID_CONTACT
        val hit = context.hitVec
        if (!hit.x.isFinite() || !hit.y.isFinite() || !hit.z.isFinite()) return INVALID_CONTACT
        val source = context.damageSource ?: return INVALID_CONTACT
        applyPhysicalHit(vehicle, context.projectile, source, context)
        return NATIVE_FOLLOWUP
    }

    @JvmStatic
    fun handleNativeDamage(vehicle: VehicleEntity, source: DamageSource): Boolean? {
        if (!isAircraft(vehicle)) return null
        val projectile = source.directEntity as? Projectile ?: return null
        if (projectile.level() !== vehicle.level()) return null
        val externalMissile = ExternalMunitionBlasts.isExternal(projectile) ||
            source.typeHolder().unwrapKey().map { it.location().path == "air_defense_hit" }.orElse(false)
        val route = AircraftProjectileHitPolicy.nativeRoute(
            hasReceipt = AircraftProjectileHitReceipts.contains(projectile.persistentData, vehicle.uuid),
            explosion = !externalMissile && (source.is(DamageTypeTags.IS_EXPLOSION) || source.is(ModDamageTypes.CUSTOM_EXPLOSION)),
            directProjectile = externalMissile ||
                source.is(DamageTypeTags.IS_PROJECTILE) ||
                source.is(ModDamageTypes.PROJECTILE_HIT) ||
                DamageTypeTool.isGunDamage(source)
        )
        return when (route) {
            AircraftProjectileDamageRoute.UNRELATED -> null
            AircraftProjectileDamageRoute.DUPLICATE -> true
            AircraftProjectileDamageRoute.PHYSICAL_HIT ->
                !vehicle.level().isClientSide && applyPhysicalHit(vehicle, projectile, source)
        }
    }

    @JvmStatic
    fun kindOf(projectile: Projectile, caliber: Double?): Kind {
        val descriptor = ProjectileProfiles.combatDescriptor(projectile)
        if (descriptor != null) {
            return AircraftHitRules.kind(descriptor.munitionType?.path, descriptor.hullDamageClass.name, caliber)
        }
        return when {
            projectile is JavelinMissileEntity || projectile is WireGuideMissileEntity -> Kind.ATGM
            projectile is SwarmDroneEntity -> Kind.ROCKET
            projectile is MissileProjectile -> Kind.MISSILE
            projectile is SmallRocketEntity ||
                projectile is MediumRocketEntity ||
                projectile is RpgRocketStandardEntity ||
                projectile is RpgRocketTBGEntity -> Kind.ROCKET
            projectile is CannonShellEntity -> Kind.TANK_SHELL
            ExternalMunitionBlasts.isExternal(projectile) -> Kind.MISSILE
            else -> AircraftHitRules.kind(null, null, caliber)
        }
    }

    private fun struckSections(
        vehicle: VehicleEntity,
        projectile: Projectile,
        context: ProjectileImpactContext?
    ): List<ResourceLocation> {
        val previous = Vec3(projectile.xo, projectile.yo, projectile.zo)
        val current = projectile.position()
        val path = current.subtract(previous)
        val motion = if (path.lengthSqr() > 1.0E-12) path else projectile.deltaMovement
        val velocity = context?.incomingVelocity?.takeIf { it.lengthSqr() > 1.0E-12 } ?: motion

        if (context != null && velocity.lengthSqr() > 1.0E-12) {
            val direction = velocity.normalize()
            val hits = vehicle.aircraftHitModules(
                context.hitVec.subtract(direction.scale(RAY_BACK)),
                context.hitVec.add(direction.scale(RAY_ON))
            )
            if (hits.isNotEmpty()) return hits
        }

        if (motion.lengthSqr() > 1.0E-12) {
            val direction = motion.normalize()
            val hits = vehicle.aircraftHitModules(
                previous.subtract(direction.scale(RAY_BACK)),
                current.add(direction.scale(RAY_ON))
            )
            if (hits.isNotEmpty()) return hits
        }

        return listOf(AircraftDamageSections.moduleId("fuselage", 1))
    }

    @JvmStatic
    fun directlyStruck(projectile: Entity?, vehicle: VehicleEntity): Set<ResourceLocation> {
        val tag = projectile?.persistentData?.getCompound(STRUCK_SECTIONS) ?: return emptySet()
        val raw = tag.getString(vehicle.stringUUID) ?: return emptySet()
        return raw.split(',')
            .filter { it.isNotEmpty() }
            .mapNotNull { ResourceLocation.tryParse(it) }
            .toSet()
    }

    private fun recordStruck(projectile: Projectile, vehicle: VehicleEntity, ids: Collection<ResourceLocation>) {
        val tag = projectile.persistentData.getCompound(STRUCK_SECTIONS)
        if (tag.size() < 16 || tag.contains(vehicle.stringUUID)) {
            tag.putString(vehicle.stringUUID, ids.joinToString(","))
            projectile.persistentData.put(STRUCK_SECTIONS, tag)
        }
    }

    private fun applySectionHit(
        vehicle: VehicleEntity,
        projectile: Projectile,
        source: DamageSource,
        sections: List<ResourceLocation>,
        damage: Double,
        kind: Kind?,
        caliber: Double?,
        healthBefore: Float
    ): Boolean {
        val took = ArrayList<ResourceLocation>()
        for (id in sections) {
            if (vehicle.isWreck) break
            val hitId = AircraftDamageSections.damage(vehicle, id, damage, source) ?: continue
            took.add(hitId)
            val state = vehicle.getVehicleModuleState(hitId)
            val detail = java.lang.String.format(
                Locale.ROOT,
                "hit=%s took=%s damage=%.1f hp=%.1f/%.0f%s hull=%.1f/%.0f",
                id.path,
                hitId.path,
                damage,
                state?.health ?: 0.0f,
                state?.maxHealth ?: 0.0f,
                if (state?.destroyed == true) " BROKEN" else "",
                vehicle.health,
                vehicle.maxHealth
            )
            AircraftDamageLog.event(vehicle, "SECTION", detail, damage < 10.0)
        }

        recordStruck(projectile, vehicle, took)
        StruckVehicles.mark(projectile, vehicle, max(damage, (healthBefore - vehicle.health).toDouble()))
        AircraftDamageSections.checkFuselage(vehicle, source)
        if (took.isNotEmpty() && !vehicle.isWreck && vehicle.health > 0.0f) {
            vehicle.sendHitFeedback(source, damage.toFloat(), false)
        }
        AircraftDamageLog.hit(vehicle, projectile, kind?.name ?: "TACZ_POLICY", caliber, damage, healthBefore, true)
        NativeVehicleHitFeedback.accepted(projectile, vehicle)
        return true
    }

    private fun groundGunMultiplier(projectile: Projectile, caliber: Double?): Double {
        if (caliber == null || !caliber.isFinite() || caliber >= 20.0) return 1.0
        val shooterVehicle = projectile.owner?.rootVehicle as? VehicleEntity ?: return 1.0
        return if (!isAircraft(shooterVehicle)) 1.5 else 1.0
    }

    private fun applyPhysicalHit(
        vehicle: VehicleEntity,
        projectile: Projectile,
        source: DamageSource,
        context: ProjectileImpactContext? = null
    ): Boolean {
        if (!AircraftProjectileHitReceipts.claim(projectile.persistentData, vehicle.uuid)) return true
        if (source.entity?.rootVehicle === vehicle || projectile.owner?.rootVehicle === vehicle) return false

        val directOverride = (projectile as? AircraftProjectileDamageOverride)
            ?.aircraftDirectHitDamage(vehicle.maxHealth)
        val caliber = if (directOverride == null) ProjectileCalibers.resolveMillimetres(projectile) else null
        val kind = if (directOverride == null) kindOf(projectile, caliber) else null
        val maxHealth = vehicle.maxHealth.toDouble()
        val sectioned = AircraftDamageSections.segmented(vehicle)

        val damage: Double? = when (kind) {
            null -> directOverride?.toDouble()?.takeIf { it.isFinite() && it > 0.0 }
            Kind.GUN -> AircraftHitRules.gun(caliber)?.let {
                it * AircraftRoundConsolidation.weight(projectile) * groundGunMultiplier(projectile, caliber)
            }
            Kind.TANK_SHELL -> if (sectioned) AircraftHitRules.shell(caliber) else max(maxHealth, vehicle.health.toDouble())
            Kind.ROCKET -> AircraftHitRules.rocket(maxHealth)
            Kind.ATGM -> AircraftHitRules.atgm(maxHealth)
            Kind.MISSILE -> AircraftHitRules.missile(TntEquivalents.resolve(projectile), maxHealth)
        }

        if (damage == null) {
            if (EliteDiagnostics.isEnabled(vehicle.level())) {
                EliteDiagnostics.record(
                    vehicle,
                    "aircraft_damage",
                    if (directOverride == null) "CALIBER_UNAVAILABLE" else "INVALID_PROJECTILE_POLICY",
                    "projectile",
                    projectile.uuid,
                    "projectile_type",
                    projectile.type,
                    "caliber_mm",
                    caliber
                )
            }
            return false
        }

        val healthBefore = vehicle.health
        if (sectioned) {
            return applySectionHit(vehicle, projectile, source, struckSections(vehicle, projectile, context), damage, kind, caliber, healthBefore)
        }

        val result = vehicle.applyResolvedDamage(
            ResolvedVehicleDamageRequest(
                source,
                damage.toFloat(),
                ResolvedVehicleModulePolicy.SKIP_NATIVE,
                null,
                false,
                kind == Kind.TANK_SHELL
            )
        )
        AircraftDamageLog.hit(vehicle, projectile, kind?.name ?: "TACZ_POLICY", caliber, damage, healthBefore, result.accepted)
        if (result.accepted) {
            NativeVehicleHitFeedback.accepted(projectile, vehicle)
            if (context != null) {
                AircraftSurfaceModules.applyAcceptedHit(
                    vehicle,
                    projectile.position(),
                    context.hitVec,
                    context.incomingVelocity,
                    result.appliedDamage
                )
            } else if (vehicle.usesDetailedProjectileCollision()) {
                val previous = Vec3(projectile.xo, projectile.yo, projectile.zo)
                val current = projectile.position()
                val moved = previous.distanceToSqr(current) > 1.0E-12
                val start = if (moved) previous else current
                val end = if (moved) current else current.add(projectile.deltaMovement)
                val hit = vehicle.clipProjectile(start, end)
                if (hit != null) {
                    AircraftSurfaceModules.applyAcceptedHit(
                        vehicle,
                        start,
                        hit.point(),
                        end.subtract(start),
                        result.appliedDamage
                    )
                }
            }
        }

        if (EliteDiagnostics.isEnabled(vehicle.level())) {
            EliteDiagnostics.record(
                vehicle,
                "aircraft_damage",
                "PHYSICAL_HIT",
                "projectile",
                projectile.uuid,
                "caliber_mm",
                caliber,
                "damage_policy",
                kind?.name ?: "DIRECT_PROJECTILE_POLICY",
                "requested_hp",
                damage,
                "applied_hp",
                result.appliedDamage,
                "accepted",
                result.accepted,
                "rejection",
                result.rejection
            )
        }
        return result.accepted
    }
}
