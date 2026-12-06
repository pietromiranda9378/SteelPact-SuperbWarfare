package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import net.minecraft.resources.ResourceLocation

data class GroundVehicleBlastPolicy(
    val innerRadius: Double,
    val outerRadius: Double,
    val edgeDamage: Float
) {
    fun appliesTo(type: VehicleType?): Boolean {
        return type != VehicleType.AIRPLANE && type != VehicleType.HELICOPTER
    }

    fun lethal(distance: Double): Boolean {
        return distance.isFinite() && distance >= 0.0 && distance <= innerRadius
    }

    fun damage(distance: Double): Float {
        if (!distance.isFinite() || distance < 0.0 || distance >= outerRadius) {
            return 0.0f
        }
        val ratio = ((outerRadius - distance) / (outerRadius - innerRadius)).coerceIn(0.0, 1.0)
        return (edgeDamage * ratio).toFloat()
    }

    companion object {
        val ID: ResourceLocation = ResourceLocation("superbwarfare", "ground_vehicle_blast_v1")

        fun from(profile: ResolvedProjectileProfile?): GroundVehicleBlastPolicy? {
            return runCatching { parse(profile) }.getOrNull()
        }

        fun parse(profile: ResolvedProjectileProfile?): GroundVehicleBlastPolicy? {
            val obj = profile?.extension(ID)?.asJsonObject ?: return null
            val inner = obj.get("InnerRadius").asDouble
            val outer = obj.get("OuterRadius").asDouble
            val damage = obj.get("DamageAtInnerEdge").asFloat
            require(inner.isFinite() && outer.isFinite() && damage.isFinite())
            require(inner > 0.0 && inner < outer && outer <= 32.0 && damage > 0.0f && damage <= 100000.0f)
            return GroundVehicleBlastPolicy(inner, outer, damage)
        }
    }
}
