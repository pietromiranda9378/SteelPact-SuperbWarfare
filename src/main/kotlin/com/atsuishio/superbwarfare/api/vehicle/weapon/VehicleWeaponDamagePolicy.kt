package com.atsuishio.superbwarfare.api.vehicle.weapon

import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ShootParameters
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.item.gun.vehicle.VehicleGun
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import kotlin.math.abs

object VehicleWeaponDamagePolicy {
    private const val TAG = "SBWVehicleDirectDamageScale"

    @JvmStatic
    fun factor(vehicleMounted: Boolean, munition: String?, caliberMm: Double?, nativeScale: Double = 1.0): Double {
        if (!vehicleMounted) return 1.0
        if (munition == null) {
            return nativeScale.takeIf { it == 0.33 || it == 0.5 } ?: 1.0
        }
        if (munition != "bullet" && munition != "autocannon_shell") return 1.0
        if (caliberMm == null || !caliberMm.isFinite()) return 1.0
        return when {
            abs(caliberMm - 12.7) < 0.001 -> 0.33
            munition == "autocannon_shell" && caliberMm > 0.0 && caliberMm <= 30.0 -> 0.5
            else -> 1.0
        }
    }

    @JvmStatic
    fun capture(projectile: Entity, parameters: ShootParameters) {
        val mounted = parameters.data.item is VehicleGun && parameters.ammoSupplier is VehicleEntity
        val combat = ProjectileProfiles.combatDescriptor(projectile)
        val value = factor(
            mounted,
            combat?.munitionType?.path,
            combat?.caliberMm,
            parameters.data.get(GunProp.VEHICLE_DIRECT_DAMAGE_SCALE)
        )
        if (value < 1.0) {
            projectile.persistentData.putDouble(TAG, value)
        } else {
            projectile.persistentData.remove(TAG)
        }
    }

    @JvmStatic
    fun scale(projectile: Entity?): Double {
        return combinedScale(capturedScale(projectile), AircraftRoundConsolidation.weight(projectile))
    }

    private fun capturedScale(projectile: Entity?): Double {
        val tag = projectile?.persistentData ?: return 1.0
        return tag.getDouble(TAG).takeIf { it == 0.33 || it == 0.5 } ?: 1.0
    }

    internal fun combinedScale(capturedFactor: Double, roundWeight: Int): Double {
        return capturedFactor * roundWeight.coerceIn(1, AircraftRoundConsolidation.WEIGHT)
    }

    @JvmStatic
    fun damage(source: DamageSource, amount: Float): Float {
        return scaleDamage(amount, scale(source.directEntity))
    }

    internal fun scaleDamage(amount: Float, capturedFactor: Double): Float {
        return (amount * capturedFactor).toFloat()
    }
}
