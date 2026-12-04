package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.client.DetachedRoundsClient
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.network.PayloadContext
import com.atsuishio.superbwarfare.serialization.ByteBufDecoder
import com.atsuishio.superbwarfare.serialization.ByteBufEncoder
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

object DetachedRoundBytes : KSerializer<ByteArray> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("DetachedRoundBytes", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: ByteArray) {
        (encoder as ByteBufEncoder).encodeBoundedByteArray(value, DetachedRoundBurstMessage.MAX_BYTES)
    }

    override fun deserialize(decoder: Decoder): ByteArray {
        return (decoder as ByteBufDecoder).decodeBoundedByteArray(DetachedRoundBurstMessage.MAX_BYTES)
    }
}

@Serializable
data class DetachedRoundBurstMessage(
    @Serializable(with = DetachedRoundBytes::class)
    val records: ByteArray,
) : ClientPacketPayload() {
    override fun PayloadContext.handler() {
        DetachedRoundsClient.accept(records)
    }

    companion object {
        const val MAX_BYTES = 122880
    }
}
