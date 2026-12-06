package com.atsuishio.superbwarfare.network

import com.atsuishio.superbwarfare.mixins.FarProjectileChunkMapAccessor
import com.atsuishio.superbwarfare.mixins.FarProjectileTrackedEntityAccessor
import com.atsuishio.superbwarfare.network.message.receive.ClientMotionSyncMessage
import com.atsuishio.superbwarfare.network.message.receive.ProjectileContactWithdrawnMessage
import com.atsuishio.superbwarfare.network.message.receive.ProjectileImpactPointMessage
import com.atsuishio.superbwarfare.network.message.receive.ProjectileVisualContinuationMessage
import net.minecraft.network.protocol.Packet
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.network.ServerGamePacketListenerImpl
import net.minecraft.world.entity.Entity
import net.minecraftforge.network.NetworkDirection

object NativeProjectileEvents {
    fun sendToTracking(entity: Entity, packet: Any): Boolean {
        val record: ClientPacketPayload = when (packet) {
            is ClientMotionSyncMessage -> {
                if (!packet.positioned || packet.tick < 0) return false
                packet
            }
            is ProjectileImpactPointMessage -> packet
            is ProjectileContactWithdrawnMessage -> packet
            is ProjectileVisualContinuationMessage -> packet
            else -> return false
        }

        val level = entity.level() as? ServerLevel ?: return false
        if (!level.server.isSameThread) return false

        val tick = level.server as NativeProjectileTick
        if (!tick.`sbw$collectingProjectileEvents`()) return false

        val tracked = (level.chunkSource.chunkMap as FarProjectileChunkMapAccessor).`sbw$trackedEntities`()[entity.id]
        val entry = tracked as? FarProjectileTrackedEntityAccessor ?: return true
        if (entry.`sbw$entity`() !== entity) return false

        var single: Packet<*>? = null
        for (watcher in entry.`sbw$seenBy`()) {
            val connection = (watcher as? ServerGamePacketListenerImpl)?.connection
            if (connection is NativeProjectileConnection && connection.isConnected) {
                connection.`sbw$queueProjectileEvent`(tick, record)
            } else {
                val vanilla = single ?: NetworkRegistry.PACKET_HANDLER.toVanillaPacket(packet, NetworkDirection.PLAY_TO_CLIENT)
                    .also { single = it }
                watcher.send(vanilla)
            }
        }
        return true
    }
}
