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
        val tag = player.persistentData
        if (!player.mainHandItem.`is`(ModItems.IGLA_9K38.get())) {
            tag.putInt(TAG_SOUND_STATE, 0)
            stopAll(level, player.x, player.y, player.z)
            return
        }
        val prev = tag.getInt(TAG_SOUND_STATE)
        when (state) {
            0 -> {
                // Back to seeking/active: stop locking & locked so active tone can resume cleanly
                tag.putInt(TAG_SOUND_STATE, 0)
                stopNearby(level, player.x, player.y, player.z, ModSounds.IGLA_LOCKING.get())
                stopNearby(level, player.x, player.y, player.z, ModSounds.IGLA_LOCKED.get())
                if (prev != 0) {
                    tag.putLong("sbw_igla_active_tick", 0L)
                }
            }
            1 -> {
                // Locking: stop active & locked & any prior locking instance
                tag.putInt(TAG_SOUND_STATE, 1)
                stopAll(level, player.x, player.y, player.z)
                level.playSound(null, player.x, player.y, player.z, ModSounds.IGLA_LOCKING.get(), SoundSource.PLAYERS, 1.8F, 1.0F)
            }
            2 -> {
                // Locked: stop active & locking & any prior locked instance
                tag.putInt(TAG_SOUND_STATE, 2)
                stopAll(level, player.x, player.y, player.z)
                level.playSound(null, player.x, player.y, player.z, ModSounds.IGLA_LOCKED.get(), SoundSource.PLAYERS, 1.8F, 1.0F)
            }
        }
    }

    companion object {
        const val TAG_SOUND_STATE = "sbw_igla_sound_state"

        fun stopAll(level: ServerLevel, x: Double, y: Double, z: Double) {
            stopNearby(level, x, y, z, ModSounds.IGLA_ACTIVE.get())
            stopNearby(level, x, y, z, ModSounds.IGLA_LOCKING.get())
            stopNearby(level, x, y, z, ModSounds.IGLA_LOCKED.get())
        }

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
