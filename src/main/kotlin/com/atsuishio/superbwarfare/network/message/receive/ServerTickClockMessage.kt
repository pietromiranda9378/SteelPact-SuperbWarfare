package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.api.projectile.ClientServerClock
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.network.PayloadContext
import kotlinx.serialization.Serializable

@Serializable
data class ServerTickClockMessage(
    val gameTime: Long,
) : ClientPacketPayload() {
    override fun PayloadContext.handler() {
        ClientServerClock.accept(gameTime, System.nanoTime())
    }
}
