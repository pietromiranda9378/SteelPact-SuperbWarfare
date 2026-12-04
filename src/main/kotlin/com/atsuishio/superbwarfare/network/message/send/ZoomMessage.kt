package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.network.PayloadContext
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import kotlinx.serialization.Serializable

@Serializable
data class ZoomMessage(val msgType: Int) : ServerPacketPayload() {
    override fun PayloadContext.handler() {
    }
}
