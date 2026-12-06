package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.mixins.FarProjectileChunkMapAccessor
import com.atsuishio.superbwarfare.mixins.FarProjectileTrackedEntityAccessor
import com.atsuishio.superbwarfare.network.message.receive.ServerTickClockMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.ServerTickEvent
import net.minecraftforge.event.server.ServerStoppingEvent
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(modid = "superbwarfare")
object ServerTickClock {
    @JvmStatic
    fun hasTrackers(level: ServerLevel, entity: Entity): Boolean {
        if (entity is ServerPlayer) return true
        val tracked = (level.chunkSource.chunkMap as FarProjectileChunkMapAccessor).`sbw$trackedEntities`()[entity.id]
            as? FarProjectileTrackedEntityAccessor ?: return false
        return tracked.`sbw$seenBy`().isNotEmpty()
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun serverTickEnded(event: ServerTickEvent) {
        if (event.phase !== Phase.END) return
        ServerImpactLookahead.flushWithdrawn(System.nanoTime(), false)
        PassVelocityReport.flush(System.nanoTime(), false)
        for (player in event.server.playerList.players) {
            if (!player.hasDisconnected()) {
                MinecraftUtil.sendPacketTo(player, ServerTickClockMessage(player.serverLevel().gameTime))
            }
        }
    }

    @SubscribeEvent
    fun serverStopping(event: ServerStoppingEvent) {
        ServerImpactLookahead.flushWithdrawn(System.nanoTime(), true)
        PassVelocityReport.flush(System.nanoTime(), true)
    }
}
