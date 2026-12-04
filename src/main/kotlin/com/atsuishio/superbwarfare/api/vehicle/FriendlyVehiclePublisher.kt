package com.atsuishio.superbwarfare.api.vehicle

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.receive.FriendlyVehicleStateMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.ServerTickEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import java.lang.reflect.Method

@EventBusSubscriber(modid = "superbwarfare")
object FriendlyVehiclePublisher {
    private data class Api(val get: Method, val teammates: Method)

    private val api: Api? by lazy {
        runCatching {
            val type = Class.forName("com.synergy902.projectrose.game.MatchManager")
            Api(
                get = type.getMethod("get", MinecraftServer::class.java),
                teammates = type.getMethod("areTeammates", ServerPlayer::class.java, ServerPlayer::class.java)
            )
        }.getOrNull()
    }

    @SubscribeEvent
    fun tick(event: ServerTickEvent) {
        if (event.phase != Phase.END || event.server.tickCount % 10 != 0) return
        val bridge = api ?: return
        val manager = runCatching { bridge.get.invoke(null, event.server) }.getOrNull() ?: return
        val players = event.server.playerList.players
        val occupied = players.mapNotNull { crew ->
            val vehicle = crew.vehicle as? VehicleEntity ?: return@mapNotNull null
            if (crew.isAlive && !crew.isSpectator && !vehicle.isRemoved && !vehicle.isWreck && vehicle.health > 0.0f) {
                crew to vehicle
            } else {
                null
            }
        }

        for (viewer in players) {
            val ids = LinkedHashSet<String>()
            if (viewer.isAlive && !viewer.isSpectator) {
                for ((crew, vehicle) in occupied) {
                    if (viewer != crew && viewer.vehicle != vehicle && viewer.level() === vehicle.level()) {
                        val isTeammate = runCatching { bridge.teammates.invoke(manager, viewer, crew) == true }
                            .getOrDefault(false)
                        if (isTeammate) {
                            ids.add(vehicle.uuid.toString())
                        }
                        if (ids.size >= 256) break
                    }
                }
            }
            MinecraftUtil.sendPacketTo(
                viewer,
                FriendlyVehicleStateMessage(viewer.level().dimension().location().toString(), ids.toList())
            )
        }
    }
}
