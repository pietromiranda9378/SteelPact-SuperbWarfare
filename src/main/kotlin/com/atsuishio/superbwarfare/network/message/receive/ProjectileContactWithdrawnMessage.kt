package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile
import com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.network.PayloadContext
import com.atsuishio.superbwarfare.tools.MinecraftUtil.clientLevel
import kotlinx.serialization.Serializable

@Serializable
data class ProjectileContactWithdrawnMessage(
    val id: Int,
    val step: Int,
) : ClientPacketPayload() {
    override fun PayloadContext.handler() {
        check(step in 1..40000) { "Invalid withdrawn contact step $step for entity $id" }
        val entity = clientLevel?.getEntity(id)
        if (entity != null && ClientProjectileTerrainImpacts.ended(entity)) return
        if (entity is SmoothedBallisticProjectile && entity.smoothsBallisticFlight()) {
            entity.withdrawPredictedContact(step)
        } else {
            UnmatchedImpactPoints.report(
                id,
                entity?.let { "${it.type} (not a client-flown ballistic round)" } ?: "no such entity",
            )
        }
    }
}
