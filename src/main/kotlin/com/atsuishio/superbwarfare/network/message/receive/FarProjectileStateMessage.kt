package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.client.FarProjectilePlayback
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.network.PayloadContext
import kotlinx.serialization.Serializable
import net.minecraft.world.entity.Entity
import kotlin.math.abs

@Serializable
data class FarProjectileStateMessage(
    val id: Int,
    val uuid: String,
    val paused: Boolean,
    val x: Double,
    val y: Double,
    val z: Double,
    val vx: Double,
    val vy: Double,
    val vz: Double,
    val simulationTick: Int = 0,
) : ClientPacketPayload() {
    constructor(entity: Entity, paused: Boolean) : this(
        entity.id,
        entity.stringUUID,
        paused,
        entity.x,
        entity.y,
        entity.z,
        entity.deltaMovement.x,
        entity.deltaMovement.y,
        entity.deltaMovement.z,
        entity.tickCount,
    )

    fun valid(): Boolean {
        return uuid.length == 36
            && listOf(x, y, z, vx, vy, vz).all { it.isFinite() }
            && abs(x) <= 3.0E7
            && abs(z) <= 3.0E7
            && abs(y) <= 2.0E7
            && simulationTick in 0..40000
    }

    override fun PayloadContext.handler() {
        if (valid()) {
            FarProjectilePlayback.accept(this@FarProjectileStateMessage)
        }
    }
}
