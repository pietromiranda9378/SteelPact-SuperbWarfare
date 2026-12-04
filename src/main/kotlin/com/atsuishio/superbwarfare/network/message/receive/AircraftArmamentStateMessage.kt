package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.network.AircraftArmamentNetwork
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.network.PayloadContext
import com.google.gson.JsonParser
import kotlinx.serialization.Serializable

@Serializable
data class AircraftArmamentStateMessage(
    val body: String,
) : ClientPacketPayload() {
    override fun PayloadContext.handler() {
        if (body.length > 786432) return
        val payload = runCatching { JsonParser.parseString(body).asJsonObject }.getOrNull() ?: return
        AircraftArmamentNetwork.receive(payload)
    }
}
