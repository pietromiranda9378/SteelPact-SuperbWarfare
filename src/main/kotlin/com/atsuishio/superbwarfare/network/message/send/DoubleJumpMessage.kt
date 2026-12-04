package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.PayloadContext
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundSource
import org.slf4j.LoggerFactory
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

object DoubleJumpMessage : ServerPacketPayload() {

    private val LOGGER = LoggerFactory.getLogger(DoubleJumpMessage::class.java)
    private const val WARN_INTERVAL_NANOS = 10_000_000_000L

    internal val tracker = BounceTracker(10L)
    private val lastWarnNanos = ConcurrentHashMap<UUID, Long>()

    @JvmStatic
    fun recordJumpPadBounce(player: ServerPlayer, gameTime: Long) {
        tracker.recordBounce(player.uuid, gameTime)
    }

    override fun PayloadContext.handler() {
        val player = sender()
        val level = player.level()
        if (!tracker.consumeIfValid(player.uuid, level.gameTime)) {
            val now = System.nanoTime()
            val prev = lastWarnNanos[player.uuid] ?: 0L
            if (now - prev >= WARN_INTERVAL_NANOS) {
                lastWarnNanos[player.uuid] = now
                LOGGER.warn(
                    "[SBW Security] Rejected DoubleJumpMessage without recent jump-pad bounce from player={}",
                    player.gameProfile.name
                )
            }
            return
        }

        level.playSound(
            null,
            BlockPos.containing(player.x, player.y, player.z),
            ModSounds.DOUBLE_JUMP.get(),
            SoundSource.BLOCKS,
            1f,
            1f
        )
    }

    class BounceTracker(private val windowTicks: Long = 10L) {
        private val bounces = ConcurrentHashMap<UUID, Long>()

        fun recordBounce(playerId: UUID, gameTime: Long) {
            if (bounces.size > 4096) {
                bounces.clear()
            }
            bounces[playerId] = gameTime
        }

        fun consumeIfValid(playerId: UUID, gameTime: Long): Boolean {
            val stamped = bounces.remove(playerId) ?: return false
            val age = gameTime - stamped
            return age in 0L..windowTicks
        }

        fun clear() {
            bounces.clear()
        }
    }
}