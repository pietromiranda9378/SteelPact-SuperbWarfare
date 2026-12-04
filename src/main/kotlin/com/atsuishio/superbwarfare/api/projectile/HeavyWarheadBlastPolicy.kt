package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.google.gson.JsonObject
import net.minecraft.resources.ResourceLocation
import kotlin.math.max

data class HeavyWarheadBlastPolicy @JvmOverloads constructor(
    val innerRadius: Double,
    val outerRadius: Double,
    val heavyFraction: Float,
    val lightFraction: Float,
    val overridesTntVehicleBlast: Boolean = false,
    val linearFalloff: Boolean = false
) {
    init {
        require(innerRadius.isFinite() && outerRadius.isFinite() && innerRadius > 0.0 && outerRadius > innerRadius && outerRadius <= 32.0)
        require(heavyFraction.isFinite() && lightFraction.isFinite() && heavyFraction in 0.0f..1.0f && lightFraction in 0.0f..1.0f)
    }

    fun affects(distance: Double): Boolean {
        return distance.isFinite() && distance >= 0.0 && distance <= outerRadius
    }

    fun lethal(distance: Double, type: VehicleType?): Boolean {
        return affects(distance) &&
            (distance <= innerRadius || type == VehicleType.AIRPLANE || type == VehicleType.HELICOPTER || type == VehicleType.DRONE)
    }

    fun damage(distance: Double, type: VehicleType?, light: Boolean, health: Float, maximum: Float): Float {
        if (!affects(distance) || !health.isFinite() || !maximum.isFinite() || maximum <= 0.0f) {
            return 0.0f
        }
        if (lethal(distance, type)) {
            return max(health, maximum)
        }
        val fraction = if (!light && type != VehicleType.APC) heavyFraction else lightFraction
        return if (linearFalloff) {
            maximum * fraction * ((outerRadius - distance) / (outerRadius - innerRadius)).toFloat()
        } else {
            maximum * fraction
        }
    }

    companion object {
        val ID: ResourceLocation = ResourceLocation("superbwarfare", "heavy_warhead_blast_v1")

        fun from(profile: ResolvedProjectileProfile?): HeavyWarheadBlastPolicy? {
            return runCatching {
                val obj = profile?.extension(ID)?.asJsonObject ?: return null
                parse(obj)
            }.getOrNull()
        }

        fun parse(j: JsonObject): HeavyWarheadBlastPolicy {
            return HeavyWarheadBlastPolicy(
                j.get("InnerRadius").asDouble,
                j.get("OuterRadius").asDouble,
                j.get("HeavyDamageFraction").asFloat,
                j.get("LightDamageFraction").asFloat,
                j.get("OverridesTntVehicleBlast")?.asBoolean ?: false,
                j.get("LinearFalloff")?.asBoolean ?: false
            )
        }
    }
}
