package com.atsuishio.superbwarfare.api.vehicle.destruction

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.internal.OrderedProviderRegistry
import com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity
import java.util.concurrent.CopyOnWriteArraySet
import net.minecraft.resources.ResourceLocation

object VehicleDestructionContexts {
    private val crushPolicies = OrderedProviderRegistry<ResourceLocation, TurretWreckCrushPolicy>()
    private val cosmeticTurretNamespaces = CopyOnWriteArraySet<String>()

    @JvmStatic
    fun registerCrushPolicy(id: ResourceLocation, policy: TurretWreckCrushPolicy) {
        crushPolicies.register(id, policy)
    }

    @JvmStatic
    fun unregisterCrushPolicy(id: ResourceLocation): Boolean {
        return crushPolicies.unregister(id)
    }

    @JvmStatic
    fun registerCosmeticTurrets(namespace: String): Boolean {
        return cosmeticTurretNamespaces.add(namespace)
    }

    @JvmStatic
    fun cosmeticTurret(vehicleId: ResourceLocation?): Boolean {
        return vehicleId != null && cosmeticTurretNamespaces.contains(vehicleId.namespace)
    }

    @JvmStatic
    fun applyCrushPolicy(wreck: TurretWreckEntity, id: ResourceLocation) {
        val policy = crushPolicies.get(id) ?: return
        try {
            policy.apply(wreck)
        } catch (e: RuntimeException) {
            Mod.LOGGER.warn("Turret wreck crush policy {} failed for {}", id, wreck, e)
        }
    }
}
