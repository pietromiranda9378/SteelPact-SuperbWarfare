package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.AircraftArmamentNetwork
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.ExperienceOrb
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.phys.Vec3
import net.minecraftforge.event.TickEvent
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.server.ServerStoppedEvent
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import java.util.UUID

@EventBusSubscriber(modid = "superbwarfare")
object AircraftSensorTelemetry {
    internal val AUTONOMOUS: Set<String> = setOf(
        "INFRARED",
        "GROUND_INFRARED",
        "ACTIVE_RADAR",
        "ACTIVE_SURFACE_RADAR",
        "ANTI_RADIATION"
    )
    private val tracks = HashMap<UUID, Track>()
    private val capture = ThreadLocal<MutableList<Entity>?>()
    private var sequence: Long = 0L

    fun launch(
        vehicle: VehicleEntity,
        player: ServerPlayer,
        channel: String,
        store: JsonObject,
        release: () -> Boolean
    ): Boolean {
        val mode = store.getAsJsonObject("Guidance")?.get("Mode")?.asString
        val state = if (mode in AUTONOMOUS) AircraftMissileLauncher.state(vehicle, channel) else null
        val target = state?.takeIf { it.hasUUID("TargetUUID") }?.getUUID("TargetUUID")
        val gps = AircraftBombTargeting.isGpsStore(store)
        val beforeWaypoints = if (gps) AircraftBombTargeting.storedWaypoints(vehicle) else emptyList()
        val gpsPoint = if (gps) AircraftBombTargeting.gpsTarget(vehicle) else null
        if (target == null && gpsPoint == null) return release()

        val previous = capture.get()
        val spawned = ArrayList<Entity>(2)
        capture.set(spawned)
        val launched = try {
            release()
        } finally {
            capture.set(previous)
        }
        if (launched) {
            val point = if (gps) {
                AircraftBombTargeting.usedWaypoint(beforeWaypoints, AircraftBombTargeting.storedWaypoints(vehicle))
                    ?: gpsPoint
            } else {
                gpsPoint
            }
            val missile = spawned.firstOrNull { it is Projectile && it.isAlive }
                ?: spawned.firstOrNull { it.isAlive }
            if (missile != null) {
                val track = Track(player, vehicle, missile, target, point, ++sequence)
                tracks[player.uuid] = track
                send(track, true)
            }
        }
        return launched
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun joined(event: EntityJoinLevelEvent) {
        val spawned = capture.get() ?: return
        val entity = event.entity
        if (!event.level.isClientSide &&
            !event.isCanceled &&
            !event.loadedFromDisk() &&
            entity !is Player &&
            entity !is VehicleEntity &&
            entity !is ItemEntity &&
            entity !is ExperienceOrb
        ) {
            spawned.add(entity)
        }
    }

    private fun send(track: Track, active: Boolean) {
        val level = track.operator.serverLevel()
        val targetPoint = track.target
            ?.let { level.getEntity(it) }
            ?.takeIf { it.isAlive && !it.isRemoved }
            ?.boundingBox
            ?.center
            ?: if (track.target == null) track.point else null
        val missile = track.missile
        val origin = missile.position()
        val visible = active && targetPoint != null

        val payload = JsonObject().apply {
            addProperty("Vehicle", track.aircraft.uuid.toString())
            addProperty("EntityId", track.aircraft.id)
            addProperty("Dimension", level.dimension().location().toString())
            add(
                "SensorFeed",
                JsonObject().apply {
                    addProperty("Sequence", track.sequence)
                    addProperty("Tick", level.gameTime)
                    addProperty("Active", visible)
                    addProperty("Munition", missile.id)
                    addProperty("MunitionUUID", missile.uuid.toString())
                    if (visible) {
                        add("Origin", vector(origin))
                        add("Target", vector(targetPoint!!))
                        add("Velocity", vector(missile.deltaMovement))
                    }
                }
            )
        }
        AircraftArmamentNetwork.send(track.operator, payload)
    }

    private fun vector(v: Vec3): JsonArray {
        return JsonArray().apply {
            add(v.x)
            add(v.y)
            add(v.z)
        }
    }

    @SubscribeEvent
    fun tick(event: TickEvent.ServerTickEvent) {
        if (event.phase != TickEvent.Phase.END) return
        val iterator = tracks.values.iterator()
        while (iterator.hasNext()) {
            val track = iterator.next()
            val player = track.operator
            val now = player.serverLevel().gameTime
            if (player.hasDisconnected() ||
                !player.isAlive ||
                player.vehicle !== track.aircraft ||
                track.aircraft.isRemoved ||
                track.aircraft.isWreck ||
                !track.missile.isAlive ||
                track.missile.isRemoved ||
                track.missile.level() !== player.level()
            ) {
                if (!player.hasDisconnected()) {
                    send(track, false)
                }
                iterator.remove()
            } else if (now % 2L == 0L) {
                send(track, true)
            }
        }
    }

    @SubscribeEvent
    fun stopped(event: ServerStoppedEvent) {
        tracks.clear()
        sequence = 0L
        capture.remove()
    }

    private data class Track(
        val operator: ServerPlayer,
        val aircraft: VehicleEntity,
        val missile: Entity,
        val target: UUID?,
        val point: Vec3?,
        val sequence: Long
    )
}
