package com.atsuishio.superbwarfare.api.diagnostics

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.damagesource.DamageSource

object VehicleHitObserver {
    @JvmStatic
    var listener: Listener? = null

    fun interface Listener {
        fun hit(vehicle: VehicleEntity, source: DamageSource, requested: Float, lost: Float)
    }
}
