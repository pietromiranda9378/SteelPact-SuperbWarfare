package com.atsuishio.superbwarfare.api.vehicle.flight

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.entity.player.Player

interface PilotIntentFlightStrategy {
    fun acceptIntent(
        vehicle: VehicleEntity,
        controller: Player,
        controlEpoch: Long,
        sequence: Long,
        worldX: Double,
        worldY: Double,
        worldZ: Double,
        manualMask: Int,
        centerAim: Boolean,
        screenRollInput: Float?,
        firstPerson: Boolean,
        inversionRequested: Boolean,
    ): Boolean

    fun intentSnapshot(vehicle: VehicleEntity, controller: Player): FixedWingPilotIntentSnapshot?

    fun clearIntentControls()
}
