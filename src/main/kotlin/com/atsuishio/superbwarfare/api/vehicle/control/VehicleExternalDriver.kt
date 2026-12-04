package com.atsuishio.superbwarfare.api.vehicle.control

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.server.level.ServerPlayer
import java.util.IdentityHashMap

interface VehicleExternalDriver {
    fun applyControls(vehicle: VehicleEntity) {
    }

    fun resolveOperator(vehicle: VehicleEntity): ServerPlayer? {
        return null
    }

    companion object {
        private val drivers = IdentityHashMap<VehicleEntity, VehicleExternalDriver>()

        @JvmStatic
        fun register(vehicle: VehicleEntity, driver: VehicleExternalDriver) {
            drivers[vehicle] = driver
        }

        @JvmStatic
        fun unregister(vehicle: VehicleEntity) {
            drivers.remove(vehicle)
        }

        @JvmStatic
        fun of(vehicle: VehicleEntity): VehicleExternalDriver? {
            return if (vehicle.level().isClientSide) null else drivers[vehicle]
        }

        @JvmStatic
        fun operator(vehicle: VehicleEntity): ServerPlayer? {
            return of(vehicle)?.resolveOperator(vehicle)
        }

        @JvmStatic
        fun clear() {
            drivers.clear()
        }
    }
}
