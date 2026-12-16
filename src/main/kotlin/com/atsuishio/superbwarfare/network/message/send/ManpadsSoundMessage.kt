package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import kotlinx.serialization.Serializable
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraftforge.network.NetworkEvent
import java.util.function.Supplier

@Serializable
data class ManpadsSoundMessage(val state: Int) : ServerPacketPayload() {
    override fun handler(context: Supplier<NetworkEvent.Context>) {
        val player = sender(context)
        val level = player.level() as? ServerLevel ?: return
        if (!player.mainHandItem.`is`(ModItems.IGLA_9K38.get())) {
            stopNearby(level, player.x, player.y, player.z, ModSounds.IGLA_LOCKING.get())
            stopNearby(level, player.x, player.y, player.z, ModSounds.IGLA_LOCKED.get())
            return
        }
        when (state) {
            0 -> {
                stopNearby(level, player.x, player.y, player.z, ModSounds.IGLA_LOCKING.get())
                stopNearby(level, player.x, player.y, player.z, ModSounds.IGLA_LOCKED.get())
            }
            1 -> {
                stopNearby(level, player.x, player.y, player.z, ModSounds.IGLA_LOCKED.get())
                level.playSound(null, player.x, player.y, player.z, ModSounds.IGLA_LOCKING.get(), SoundSource.PLAYERS, 1.8F, 1.0F)
            }
            2 -> {
                stopNearby(level, player.x, player.y, player.z, ModSounds.IGLA_LOCKING.get())
                level.playSound(null, player.x, player.y, player.z, ModSounds.IGLA_LOCKED.get(), SoundSource.PLAYERS, 1.8F, 1.0F)
            }
        }
    }

    companion object {
        fun stopNearby(level: ServerLevel, x: Double, y: Double, z: Double, sound: SoundEvent) {
            val pkt = ClientboundStopSoundPacket(sound.location, SoundSource.PLAYERS)
            for (sp in level.players()) {
                val dx = sp.x - x
                val dy = sp.y - y
                val dz = sp.z - z
                if (dx * dx + dy * dy + dz * dz <= 48.0 * 48.0) {
                    sp.connection.send(pkt)
                }
            }
        }
    }
}
