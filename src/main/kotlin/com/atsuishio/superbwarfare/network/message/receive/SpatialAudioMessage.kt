package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.api.vehicle.VehicleSettingsCategory
import com.atsuishio.superbwarfare.client.sound.spatial.SpatialAudioPlayer
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.network.PayloadContext
import com.atsuishio.superbwarfare.serialization.kserializer.SerializedResourceLocation
import kotlinx.serialization.Serializable

@Serializable
data class SpatialAudioMessage(
    val firstPerson: SerializedResourceLocation?,
    val near: SerializedResourceLocation?,
    val far: SerializedResourceLocation?,
    val veryFar: SerializedResourceLocation?,
    val x: Double,
    val y: Double,
    val z: Double,
    val nearRange: Float,
    val farRange: Float,
    val maxRange: Float,
    val gain: Float,
    val pitch: Float,
    val sourceId: Int,
    val operatorId: Int,
    val category: Int,
    val weapon: String?,
    val vehicleCategory: Byte,
) : ClientPacketPayload() {
    init {
        VehicleSettingsCategory.fromWire(vehicleCategory)
    }

    override fun PayloadContext.handler() {
        if (x.isFinite()
            && y.isFinite()
            && z.isFinite()
            && maxRange in 1.0f..4096.0f
            && gain in 0.0f..8.0f
            && pitch in 0.1f..8.0f
            && (weapon == null || weapon.length <= 96)
        ) {
            SpatialAudioPlayer.handle(this@SpatialAudioMessage)
        }
    }
}
