package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.network.PayloadContext
import com.atsuishio.superbwarfare.serialization.kserializer.SerializedUUID
import com.atsuishio.superbwarfare.serialization.kserializer.SerializedVec3
import kotlinx.serialization.Serializable

@Serializable
data class FlightRoundStateMessage(
    val projectileId: SerializedUUID,
    val sourceId: SerializedUUID,
    val serverTime: Double,
    val position: SerializedVec3,
    val velocity: SerializedVec3,
    val terminal: Boolean,
    val simulationAge: Double,
    val held: Boolean = false,
    val impact: Boolean = false,
) : ClientPacketPayload() {
    init {
        require(serverTime.isFinite() && serverTime >= 0.0 && simulationAge.isFinite() && simulationAge in 0.0..12001.0)
        require(position.x.isFinite() && position.y.isFinite() && position.z.isFinite())
        require(velocity.x.isFinite() && velocity.y.isFinite() && velocity.z.isFinite())
    }

    override fun PayloadContext.handler() {
        FlightRoundVisuals.receive(this@FlightRoundStateMessage)
    }
}
