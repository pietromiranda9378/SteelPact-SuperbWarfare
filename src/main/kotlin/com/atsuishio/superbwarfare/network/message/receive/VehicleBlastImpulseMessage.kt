package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.network.PayloadContext
import com.atsuishio.superbwarfare.tools.MinecraftUtil.clientLevel
import kotlinx.serialization.Serializable

@Serializable
data class VehicleBlastImpulseMessage(
    val entityId: Int,
    val vx: Float,
    val vy: Float,
    val vz: Float,
    val yawSpin: Float,
    val pitchSpin: Float,
    val rollSpin: Float,
) : ClientPacketPayload() {
    override fun PayloadContext.handler() {
        if (!valid()) return
        val vehicle = clientLevel?.getEntity(entityId) as? VehicleEntity ?: return
        if (vehicle.isControlledByLocalInstance) {
            vehicle.receiveBlastImpulse(
                vx.toDouble(),
                vy.toDouble(),
                vz.toDouble(),
                yawSpin,
                pitchSpin,
                rollSpin,
            )
        }
    }

    fun valid(): Boolean {
        return listOf(vx, vy, vz, yawSpin, pitchSpin, rollSpin).all { it.isFinite() && it in -64.0f..64.0f }
    }
}
