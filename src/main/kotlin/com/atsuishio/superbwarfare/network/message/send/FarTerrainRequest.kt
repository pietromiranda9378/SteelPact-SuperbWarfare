package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainServer
import com.atsuishio.superbwarfare.network.PayloadContext
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import kotlinx.serialization.Serializable

@Serializable
data class FarTerrainRequest(
    val token: String,
    val dimension: String,
    val viewChunks: Int,
    val enabled: Boolean,
    val visibleVehicles: List<String> = emptyList(),
    val cameraOffsetX: Double = 0.0,
    val cameraOffsetZ: Double = 0.0,
) : ServerPacketPayload() {
    override fun PayloadContext.handler() {
        FarTerrainServer.request(sender(), this@FarTerrainRequest)
    }
}
