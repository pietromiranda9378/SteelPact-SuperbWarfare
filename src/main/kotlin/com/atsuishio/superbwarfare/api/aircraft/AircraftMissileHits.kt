package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRequest
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy
import com.atsuishio.superbwarfare.config.server.BlastConfig
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.blast.BlastDistance
import com.atsuishio.superbwarfare.tools.blast.BlastModel
import com.atsuishio.superbwarfare.tools.blast.ExternalMunitionBlasts
import com.atsuishio.superbwarfare.tools.blast.StruckVehicles
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.EntityType
import java.util.Locale

object AircraftMissileHits {
    private val FFA_SAM_INTERCEPTOR: ResourceLocation = ResourceLocation("ballistics", "interceptor")
    private val FFA_VLS_INTERCEPTOR: ResourceLocation = ResourceLocation("ballistics", "long_range_interceptor")

    @JvmStatic
    fun ffaSiteDefenseSpec(entityTypeId: ResourceLocation?): Pair<AircraftHitRules.MissileClass, Double>? {
        return when (entityTypeId) {
            FFA_SAM_INTERCEPTOR -> AircraftHitRules.MissileClass.MEDIUM to 16.5
            FFA_VLS_INTERCEPTOR -> AircraftHitRules.MissileClass.EXTREME to 28.0
            else -> null
        }
    }

    @JvmStatic
    fun handle(vehicle: VehicleEntity, source: DamageSource): Boolean? {
        if (!AircraftProjectileDamage.isAircraft(vehicle)) return null
        val direct = source.directEntity ?: return null
        val stampedClass = ExternalMunitionBlasts.hitClass(direct)
        val ffaSiteSpec = if (stampedClass == null && !ExternalMunitionBlasts.isExternal(direct)) {
            ffaSiteDefenseSpec(EntityType.getKey(direct.type))
        } else {
            null
        }
        val missileClass = stampedClass ?: ffaSiteSpec?.first ?: return null
        if (vehicle.level().isClientSide || vehicle.isWreck) return false
        if (StruckVehicles.struck(direct, vehicle)) return true
        StruckVehicles.mark(direct, vehicle)
        if (!vehicle.acceptsDamageSource(source)) return false

        val kg = ffaSiteSpec?.second ?: TntEquivalents.resolve(direct)
        val severe = if (BlastModel.valid(kg)) BlastModel.radii(kg, BlastConfig.parameters()).severe else 0.0
        val center = direct.position()
        val distance = BlastDistance.toVehicle(vehicle, center)
        val proximity = AircraftHitRules.missileProximity(distance, severe)
        if (proximity <= 0.0) return true

        val maxHealth = vehicle.maxHealth.toDouble()
        val hull = proximity * if (kg > 0.0) {
            AircraftHitRules.aamHit(kg, maxHealth)
        } else {
            AircraftHitRules.missileHit(missileClass, maxHealth)
        }
        val before = vehicle.health
        if (AircraftDamageSections.segmented(vehicle)) {
            AircraftDamageSections.missileBlast(
                vehicle,
                center,
                hull,
                severe,
                source,
                AircraftHitRules.aamSecondSection(kg),
                kg,
            )
            if (!vehicle.isWreck && vehicle.health > 0.0f) {
                vehicle.sendHitFeedback(source, hull.toFloat(), false)
            }
        } else {
            vehicle.applyResolvedDamage(
                ResolvedVehicleDamageRequest(source, hull.toFloat(), ResolvedVehicleModulePolicy.SKIP_NATIVE)
            )
        }
        val detail = java.lang.String.format(
            Locale.ROOT,
            "class=%s tnt_kg=%.1f distance=%.1f proximity=%.2f hit=%.1f hull=%.1f->%.1f/%.0f",
            missileClass.name,
            kg,
            distance,
            proximity,
            hull,
            before,
            vehicle.health,
            vehicle.maxHealth,
        )
        AircraftDamageLog.event(vehicle, "MISSILE", detail)
        return true
    }
}
