package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.data.projectile.PenetrationCurve
import com.atsuishio.superbwarfare.data.projectile.RicochetCurve
import net.minecraft.resources.ResourceLocation

data class ProjectileCombatDescriptor(
    val profileId: ResourceLocation,
    val weaponId: ResourceLocation?,
    val roundId: ResourceLocation?,
    val munitionType: ResourceLocation?,
    val damageType: ResourceLocation?,
    val caliberMm: Double?,
    val penetrationMm: Double?,
    val tandem: Boolean,
    val penetrationCurve: PenetrationCurve? = null,
    val ricochetCurve: RicochetCurve? = null,
    val diameterMm: Double? = null,
    val hullDamageClass: ProjectileHullDamageClass,
    val hullDamage: Int,
    val moduleDamage: Int,
    val heAspect: ProjectileHeAspect? = null
) {
    init {
        require(hullDamage >= 0) { "HullDamage must be non-negative" }
        require(moduleDamage >= 0) { "ModuleDamage must be non-negative" }
        val hasPositiveCaliber = caliberMm != null && caliberMm.isFinite() && caliberMm > 0.0
        val hasPositiveDiameter = diameterMm != null && diameterMm.isFinite() && diameterMm > 0.0
        require(hasPositiveCaliber || hasPositiveDiameter) {
            "ProjectileCombatDescriptor requires a positive caliber or diameter"
        }
    }

    fun hasPrecomputedDamage(): Boolean = hullDamage >= 0 && moduleDamage >= 0

    fun penetrationAtTravelRange(distanceMetres: Double): Double? {
        return penetrationCurve?.sample(distanceMetres) ?: penetrationMm
    }

    fun ricochetProbabilityAtIncidence(angleDegrees: Double): Double? {
        return ricochetCurve?.probabilityAtIncidence(angleDegrees)
    }
}
