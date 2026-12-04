package com.atsuishio.superbwarfare.api.vehicle.module

import net.minecraft.resources.ResourceLocation

enum class VehicleModuleAdapter {
    GENERIC,
    LEGACY_TURRET,
    LEGACY_RUNNING_GEAR_LEFT,
    LEGACY_RUNNING_GEAR_RIGHT,
    LEGACY_ENGINE_MAIN,
    LEGACY_ENGINE_SUB,
}

data class VehicleModuleDefinition @JvmOverloads constructor(
    val id: ResourceLocation,
    val maxHealth: Float,
    val adapter: VehicleModuleAdapter = VehicleModuleAdapter.GENERIC,
)

data class VehicleModuleState(
    val id: ResourceLocation,
    val maxHealth: Float,
    val health: Float,
    val destroyed: Boolean,
)

fun interface VehicleModuleDefinitionProvider {
    fun resolve(vehicle: com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity, id: ResourceLocation): VehicleModuleDefinition?
}
