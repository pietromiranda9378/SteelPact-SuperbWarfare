package com.atsuishio.superbwarfare.api.vehicle.action

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.internal.OrderedProviderRegistry
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightActionIds
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleSecondaryFireAction
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponActionIds
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.resources.ResourceLocation

object VehicleActionRegistry {
    private val factories = OrderedProviderRegistry<ResourceLocation, VehicleActionFactory>()

    init {
        register(VehicleWeaponActionIds.FIRE_SECONDARY) { vehicle -> VehicleSecondaryFireAction(vehicle) }
        register(VehicleFlightActionIds.LANDING_GEAR) { vehicle ->
            if (vehicle.hasFixedWingLandingGear()) FixedWingLandingGearAction() else null
        }
        register(VehicleFlightActionIds.WING_SWEEP) { vehicle ->
            if (vehicle.hasVariableWingSweep()) FixedWingWingSweepAction() else null
        }
    }

    @JvmStatic
    fun register(id: ResourceLocation, factory: VehicleActionFactory) {
        factories.register(id, factory)
    }

    @JvmStatic
    fun unregister(id: ResourceLocation): Boolean = factories.unregister(id)

    @JvmStatic
    fun isRegistered(id: ResourceLocation): Boolean = factories.get(id) != null

    internal fun create(vehicle: VehicleEntity, id: ResourceLocation): VehicleAction? {
        val factory = factories.get(id) ?: return null
        return try {
            factory.create(vehicle)
        } catch (ex: RuntimeException) {
            Mod.LOGGER.warn("Vehicle action factory {} failed for {}", id, vehicle, ex)
            null
        }
    }
}
