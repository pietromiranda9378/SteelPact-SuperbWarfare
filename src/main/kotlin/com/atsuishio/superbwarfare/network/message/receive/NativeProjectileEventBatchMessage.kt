package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.network.PacketFailureLog
import com.atsuishio.superbwarfare.network.PayloadContext
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

object NativeProjectileEventRecords : KSerializer<List<ClientPacketPayload>> {
    override val descriptor: SerialDescriptor =
        buildClassSerialDescriptor("NativeProjectileEventRecords")

    override fun serialize(encoder: Encoder, value: List<ClientPacketPayload>) {
        require(value.size in 2..NativeProjectileEventBatchMessage.MAX_RECORDS)
        encoder.encodeInt(value.size)
        for (record in value) {
            when (record) {
                is ClientMotionSyncMessage -> {
                    encoder.encodeByte(3)
                    encoder.encodeSerializableValue(ClientMotionSyncMessage.serializer(), record)
                }
                is ProjectileImpactPointMessage -> {
                    encoder.encodeByte(92)
                    encoder.encodeSerializableValue(ProjectileImpactPointMessage.serializer(), record)
                }
                is ProjectileContactWithdrawnMessage -> {
                    encoder.encodeByte(94)
                    encoder.encodeSerializableValue(ProjectileContactWithdrawnMessage.serializer(), record)
                }
                is ProjectileVisualContinuationMessage -> {
                    encoder.encodeByte(96)
                    encoder.encodeSerializableValue(ProjectileVisualContinuationMessage.serializer(), record)
                }
                else -> throw SerializationException("Unsupported native projectile event ${record.javaClass.name}")
            }
        }
    }

    override fun deserialize(decoder: Decoder): List<ClientPacketPayload> {
        val count = decoder.decodeInt()
        if (count !in 2..NativeProjectileEventBatchMessage.MAX_RECORDS) {
            throw SerializationException("Invalid native projectile event count $count")
        }
        return List(count) {
            when (val tag = decoder.decodeByte().toInt()) {
                3 -> decoder.decodeSerializableValue(ClientMotionSyncMessage.serializer())
                92 -> decoder.decodeSerializableValue(ProjectileImpactPointMessage.serializer())
                94 -> decoder.decodeSerializableValue(ProjectileContactWithdrawnMessage.serializer())
                96 -> decoder.decodeSerializableValue(ProjectileVisualContinuationMessage.serializer())
                else -> throw SerializationException("Unknown native projectile event tag $tag")
            }
        }
    }
}

@Serializable
data class NativeProjectileEventBatchMessage(
    @Serializable(with = NativeProjectileEventRecords::class)
    val records: List<ClientPacketPayload>,
) : ClientPacketPayload() {
    init {
        require(records.size in 2..MAX_RECORDS)
    }

    override fun PayloadContext.handler() {
        val context = this
        for (record in records) {
            try {
                with(record) {
                    context.handler()
                }
            } catch (t: Throwable) {
                PacketFailureLog.report("client", record, t)
            }
        }
    }

    companion object {
        const val MAX_RECORDS = 64
        const val MAX_WIRE_BYTES = 3073
    }
}
