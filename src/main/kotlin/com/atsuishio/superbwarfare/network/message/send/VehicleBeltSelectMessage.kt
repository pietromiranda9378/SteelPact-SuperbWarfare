package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleBeltSelection
import com.atsuishio.superbwarfare.network.PayloadContext
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import kotlinx.serialization.Serializable

@Serializable
data class VehicleBeltSelectMessage(
    val weapon: String,
    val primary: Int,
    val secondary: Int,
    val save: Boolean,
) : ServerPacketPayload() {
    override fun PayloadContext.handler() {
        VehicleBeltSelection.select(sender(), weapon, primary, secondary, save)
    }
}
