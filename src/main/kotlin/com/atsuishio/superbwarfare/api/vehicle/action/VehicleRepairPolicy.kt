package com.atsuishio.superbwarfare.api.vehicle.action

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.internal.OrderedProviderRegistry
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.resources.ResourceLocation

enum class VehicleDamagedRecoveryMode {
    HEALTH_THRESHOLD,
    EXPLICIT,
}

enum class VehicleCriticalPartFailureMode {
    LEGACY_VEHICLE_TYPE,
    TURRET_AND_ENGINES,
    NONE,
}

data class VehicleRepairPolicy(
    val passiveHullRepairEnabled: Boolean = true,
    val passiveModuleRepairFractionPerTick: Float = 0.0025f,
    val damagedRecoveryMode: VehicleDamagedRecoveryMode = VehicleDamagedRecoveryMode.HEALTH_THRESHOLD,
    val damagedRecoveryThreshold: Float = 0.95f,
    val criticalPartFailureMode: VehicleCriticalPartFailureMode = VehicleCriticalPartFailureMode.LEGACY_VEHICLE_TYPE
) {
    companion object {
        @JvmField
        val DEFAULT = VehicleRepairPolicy()
    }
}

fun interface VehicleRepairPolicyProvider {
    fun resolve(vehicle: VehicleEntity): VehicleRepairPolicy?
}

object VehicleRepairPolicies {
    private val providers = OrderedProviderRegistry<ResourceLocation, VehicleRepairPolicyProvider>()

    @JvmStatic
    fun register(id: ResourceLocation, provider: VehicleRepairPolicyProvider) {
        providers.register(id, provider)
    }

    @JvmStatic
    fun unregister(id: ResourceLocation): Boolean = providers.unregister(id)

    @JvmStatic
    fun resolve(vehicle: VehicleEntity): VehicleRepairPolicy {
        for ((providerId, provider) in providers.snapshot()) {
            try {
                val resolved = provider.resolve(vehicle)
                if (resolved != null) {
                    return resolved.sanitized()
                }
            } catch (ex: RuntimeException) {
                Mod.LOGGER.warn("Vehicle repair policy provider {} failed for {}", providerId, vehicle, ex)
            }
        }
        return VehicleRepairPolicy.DEFAULT
    }

    private fun VehicleRepairPolicy.sanitized(): VehicleRepairPolicy {
        if (!passiveModuleRepairFractionPerTick.isInfinite()
            && !passiveModuleRepairFractionPerTick.isNaN()
            && passiveModuleRepairFractionPerTick >= 0.0f
            && !damagedRecoveryThreshold.isInfinite()
            && !damagedRecoveryThreshold.isNaN()
            && damagedRecoveryThreshold in 0.0f..1.0f
        ) {
            return this
        }
        val cleanFraction = passiveModuleRepairFractionPerTick
            .takeIf { !it.isInfinite() && !it.isNaN() && it >= 0.0f } ?: 0.0f
        val cleanThreshold = damagedRecoveryThreshold
            .takeIf { !it.isInfinite() && !it.isNaN() }?.coerceIn(0.0f, 1.0f) ?: 0.95f
        return copy(
            passiveModuleRepairFractionPerTick = cleanFraction,
            damagedRecoveryThreshold = cleanThreshold
        )
    }
}
