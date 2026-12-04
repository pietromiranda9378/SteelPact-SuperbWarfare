package com.atsuishio.superbwarfare.api.vehicle.weapon

import com.atsuishio.superbwarfare.api.internal.OrderedProviderRegistry
import net.minecraft.resources.ResourceLocation

object VehicleWeaponCadencePolicies {
    private val policies = OrderedProviderRegistry<ResourceLocation, VehicleWeaponCadencePolicy>()

    @JvmStatic
    fun register(id: ResourceLocation, policy: VehicleWeaponCadencePolicy) {
        policies.register(id, policy)
    }

    @JvmStatic
    fun unregister(id: ResourceLocation): Boolean = policies.unregister(id)

    @JvmStatic
    fun apply(input: VehicleWeaponCadenceInput, profile: VehicleWeaponScheduleProfile): VehicleWeaponScheduleProfile {
        for (policy in policies.snapshot().values) {
            val rate = policy.eventRpm(input) ?: continue
            require(rate > 0) { "Cadence policy must provide a positive event rate" }
            return profile.copy(
                bulletRpm = (rate.toLong() * profile.projectilesPerEvent.toLong()).coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
                eventRpm = rate
            )
        }
        return profile
    }
}
