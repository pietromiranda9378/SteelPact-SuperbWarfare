package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.client.particle.SonicBoomClient
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.network.PayloadContext
import com.atsuishio.superbwarfare.serialization.kserializer.SerializedVec3
import kotlinx.serialization.Serializable
import net.minecraft.world.phys.Vec3
import kotlin.math.abs

@Serializable
data class SonicBoomMessage(
    val position: SerializedVec3,
    val forward: SerializedVec3,
    val size: Float,
    val nativeBursts: List<SonicParticleBurst> = emptyList(),
) : ClientPacketPayload() {
    override fun PayloadContext.handler() {
        if (!position.lengthSqr().isFinite() || !forward.lengthSqr().isFinite() || size !in 1.0f..12.0f) return
        if (nativeBursts.isNotEmpty()) {
            if (nativeBursts.size > 64) return
            if (nativeBursts.any { !it.valid(position) }) return
            if (nativeBursts.sumOf { maxOf(1, it.count) } > 512) return
            SonicBoomClient.emitNative(nativeBursts)
        } else {
            SonicBoomClient.emit(position, forward, size)
        }
    }
}

@Serializable
data class SonicParticleBurst(
    val particle: String,
    val x: Double,
    val y: Double,
    val z: Double,
    val count: Int,
    val dx: Double,
    val dy: Double,
    val dz: Double,
    val speed: Double,
) {
    fun valid(center: Vec3): Boolean {
        return particle.length <= 128
            && count in 0..512
            && listOf(x, y, z, dx, dy, dz, speed).all { it.isFinite() }
            && center.distanceToSqr(x, y, z) < 256.0
            && abs(dx) <= 4.0
            && abs(dy) <= 4.0
            && abs(dz) <= 4.0
            && speed in 0.0..4.0
    }
}
