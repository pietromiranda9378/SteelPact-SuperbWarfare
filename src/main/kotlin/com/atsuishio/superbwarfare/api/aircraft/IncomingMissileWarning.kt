package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.ExperienceOrb
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.minecraftforge.event.TickEvent
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.server.ServerStoppedEvent
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import java.util.UUID
import java.util.WeakHashMap

@EventBusSubscriber(modid = "superbwarfare")
object IncomingMissileWarning {
    const val INCOMING: Int = 1
    const val DECOY: Int = 2
    const val FLARE: Int = 4
    const val CHAFF: Int = 8
    private const val TRACK_LIMIT_TICKS: Long = 2400L
    private const val HEADING_COS: Double = 0.5
    private const val CLOSE_RANGE_SQR: Double = 256.0
    private val external = WeakHashMap<Entity, ExternalTrack>()
    private val samples = WeakHashMap<Entity, Sample>()
    private val capture = ThreadLocal<MutableList<Entity>?>()

    @JvmStatic
    fun flags(vehicle: VehicleEntity): Int {
        val sample = samples[vehicle] ?: return 0
        return if (sample.at >= vehicle.level().gameTime - 1L) sample.flags else 0
    }

    @JvmStatic
    fun filterByHardware(rawFlags: Int, hasRwr: Boolean, hasMaw: Boolean, strictHardware: Boolean): Int {
        if (!strictHardware || rawFlags == 0) return rawFlags
        var allowed = 0
        if (hasRwr && (rawFlags and CHAFF) != 0) {
            allowed = allowed or CHAFF
        }
        if (hasMaw) {
            if ((rawFlags and FLARE) != 0) {
                allowed = allowed or FLARE
            }
            if ((rawFlags and DECOY) != 0) {
                allowed = allowed or DECOY
            }
        }
        return when {
            allowed != 0 -> INCOMING or allowed
            rawFlags == INCOMING && hasMaw -> INCOMING
            else -> 0
        }
    }

    private fun seeker(mode: String): Int = when (mode) {
        "GROUND_INFRARED", "INFRARED" -> FLARE
        "SEMI_ACTIVE_RADAR", "ACTIVE_SURFACE_RADAR", "ACTIVE_RADAR" -> CHAFF
        else -> 0
    }

    @JvmStatic
    fun <T> launch(level: Level, mode: String, target: UUID?, action: () -> T): T {
        if (level.isClientSide || target == null) return action()
        val previous = capture.get()
        val spawned = ArrayList<Entity>(2)
        capture.set(spawned)
        return try {
            action()
        } finally {
            capture.set(previous)
            val missile = spawned.firstOrNull { it is Projectile } ?: spawned.firstOrNull()
            if (missile != null && missile.isAlive) {
                external[missile] = ExternalTrack(INCOMING or seeker(mode), target, level.gameTime)
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun onJoin(event: EntityJoinLevelEvent) {
        val spawned = capture.get() ?: return
        if (!event.level.isClientSide && !event.loadedFromDisk() && !event.isCanceled) {
            val entity = event.entity
            if (entity !is Player && entity !is VehicleEntity && entity !is ItemEntity && entity !is ExperienceOrb) {
                spawned.add(entity)
            }
        }
    }

    @SubscribeEvent
    fun tick(event: TickEvent.LevelTickEvent) {
        if (event.phase != TickEvent.Phase.END) return
        val level = event.level as? ServerLevel ?: return
        val now = level.gameTime
        AircraftNativeThreats.forEachHoming(level) { missile, target ->
            mark(target, now, if (missile is WireGuideMissileEntity) INCOMING else (INCOMING or DECOY))
        }
        val tracks = external.entries.iterator()
        while (tracks.hasNext()) {
            val (missile, track) = tracks.next()
            if (missile.level() !== level) continue
            if (missile.isRemoved || !missile.isAlive || now - track.launchedAt > TRACK_LIMIT_TICKS) {
                tracks.remove()
                continue
            }
            val position = missile.position()
            val last = track.last
            track.last = position
            val target = level.getEntity(track.target)?.takeIf { it.isAlive && !it.isRemoved } ?: continue
            if (homingOn(position, last, target)) {
                mark(target, now, track.flags)
            }
        }
    }

    private fun homingOn(position: Vec3, last: Vec3?, target: Entity): Boolean {
        val toTarget = target.boundingBox.center.subtract(position)
        if (toTarget.lengthSqr() < CLOSE_RANGE_SQR) return true
        val velocity = if (last == null) Vec3.ZERO else position.subtract(last)
        if (velocity.lengthSqr() < 1.0E-4) return true
        return velocity.dot(toTarget) >= HEADING_COS * velocity.length() * toTarget.length()
    }

    private fun mark(target: Entity, now: Long, flags: Int) {
        var current: Entity? = target
        while (current != null && current !is VehicleEntity) {
            current = current.vehicle
        }
        val vehicle = current as? VehicleEntity ?: return
        val sample = samples.getOrPut(vehicle) { Sample(0, now) }
        if (sample.at != now) {
            sample.flags = 0
            sample.at = now
        }
        sample.flags = sample.flags or flags
    }

    @SubscribeEvent
    fun stopped(event: ServerStoppedEvent) {
        external.clear()
        samples.clear()
    }

    private class ExternalTrack(
        val flags: Int,
        val target: UUID,
        val launchedAt: Long
    ) {
        var last: Vec3? = null
    }

    private class Sample(
        var flags: Int,
        var at: Long
    )
}
