package com.atsuishio.superbwarfare.api.vehicle.presentation

enum class VehicleModuleHudKind {
    ENGINE,
    TRACK,
    WHEEL,
    WEAPON,
    AMMO,
    MODULE,
}

data class VehicleModuleHudMarker @JvmOverloads constructor(
    val id: String,
    val kind: VehicleModuleHudKind,
    val modelX: Double,
    val modelZ: Double,
    val health: VehicleModuleHudHealth,
    val modelMinZ: Double = modelZ,
    val modelMaxZ: Double = modelZ,
    val footprints: List<DoubleArray> = emptyList()
)

interface VehicleModuleHudLayoutProvider {
    fun vehicleModuleHudLayout(partialTick: Float): List<VehicleModuleHudMarker>
}
