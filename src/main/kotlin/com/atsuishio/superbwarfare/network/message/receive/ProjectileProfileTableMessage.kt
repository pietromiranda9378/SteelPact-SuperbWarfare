package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.api.projectile.ProjectileProfileTable
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.network.PayloadContext
import com.atsuishio.superbwarfare.serialization.kserializer.SerializedTag
import kotlinx.serialization.Serializable

@Serializable
data class ProjectileProfileTableMessage(
    val handle: Int,
    val snapshot: SerializedTag,
) : ClientPacketPayload() {
    init {
        require(handle > 0)
    }

    override fun PayloadContext.handler() {
        ProjectileProfileTable.receive(handle, snapshot)
    }
}
