package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile
import com.atsuishio.superbwarfare.network.NetworkTelemetry
import com.atsuishio.superbwarfare.network.message.receive.MunitionFlightMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.server.level.ServerLevel
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.ServerTickEvent
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.server.ServerLifecycleHooks
import java.util.Collections
import java.util.WeakHashMap

@EventBusSubscriber(modid = "superbwarfare")
object MunitionFlightSync {
    private val pending: MutableSet<FastThrowableProjectile> = Collections.newSetFromMap(WeakHashMap())

    @JvmStatic
    fun queue(projectile: FastThrowableProjectile) {
        if (!projectile.isRemoved && projectile.level() is ServerLevel) {
            pending.add(projectile)
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun tick(event: ServerTickEvent) {
        if (event.phase != Phase.END || pending.isEmpty()) return
        val server = ServerLifecycleHooks.getCurrentServer() ?: return
        val stamp = server.tickCount
        val batch = pending.toList()
        pending.clear()
        for (projectile in batch) {
            if (!projectile.isRemoved && projectile.level() is ServerLevel) {
                NetworkTelemetry.recordSystemWork("projectile.flight_state")
                MinecraftUtil.sendPacketToTrackingThis(projectile, MunitionFlightMessage.of(projectile, stamp))
            }
        }
    }
}
