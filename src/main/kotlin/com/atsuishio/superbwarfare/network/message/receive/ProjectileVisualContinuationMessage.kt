package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.client.ClientProjectileVisuals
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.network.PayloadContext
import com.atsuishio.superbwarfare.serialization.kserializer.SerializedUUID
import com.atsuishio.superbwarfare.serialization.kserializer.SerializedVec3
import kotlinx.serialization.Serializable

@Serializable
data class ProjectileVisualContinuationMessage(
    val nativeId: Int,
    val id: SerializedUUID,
    val flight: Int,
) : ClientPacketPayload() {
    init {
        require(flight in 1..24001)
    }

    override fun PayloadContext.handler() {
        ClientProjectileVisuals.transfer(this@ProjectileVisualContinuationMessage)
    }
}

@Serializable
data class ProjectileVisualLaunchMessage(
    val id: SerializedUUID,
    val position: SerializedVec3,
    val velocity: SerializedVec3,
    val gravity: Float,
    val flight: Int,
    val profileHandle: Int,
    val shotSequence: Long,
    val fast: Boolean,
    val clipsTerrain: Boolean,
    val red: Float,
    val green: Float,
    val blue: Float,
) : ClientPacketPayload() {
    init {
        require(flight in 2..24001 && profileHandle >= 0)
    }

    override fun PayloadContext.handler() {
        ClientProjectileVisuals.launch(this@ProjectileVisualLaunchMessage)
    }
}
