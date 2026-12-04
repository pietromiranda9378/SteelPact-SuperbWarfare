package com.atsuishio.superbwarfare.api.vehicle.module

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules
import com.atsuishio.superbwarfare.api.internal.OrderedProviderRegistry
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.resources.ResourceLocation

object VehicleModuleProviders {
    private val definitionProviders = OrderedProviderRegistry<ResourceLocation, VehicleModuleDefinitionProvider>()

    @JvmStatic
    fun registerDefinitionProvider(id: ResourceLocation, provider: VehicleModuleDefinitionProvider) {
        definitionProviders.register(id, provider)
    }

    @JvmStatic
    fun unregisterDefinitionProvider(id: ResourceLocation): Boolean =
        definitionProviders.unregister(id)

    @JvmStatic
    fun resolve(vehicle: VehicleEntity, id: ResourceLocation): VehicleModuleDefinition? {
        val surface = AircraftSurfaceModules.definition(vehicle, id)
        if (surface != null) {
            return surface
        }
        for ((providerId, provider) in definitionProviders.snapshot()) {
            try {
                val resolved = provider.resolve(vehicle, id)
                if (resolved != null) {
                    return resolved.sanitized()
                }
            } catch (e: RuntimeException) {
                Mod.LOGGER.warn("Vehicle module definition provider {} failed for {} on {}", providerId, id, vehicle, e)
            }
        }
        return null
    }

    private fun VehicleModuleDefinition.sanitized(): VehicleModuleDefinition =
        if (maxHealth.isFinite() && maxHealth > 0.0F) this else copy(maxHealth = 1.0F)
}
