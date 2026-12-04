package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.entity.EntityLeaveLevelEvent
import net.minecraftforge.event.level.LevelEvent
import net.minecraftforge.event.server.ServerStoppedEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import java.util.Collections
import java.util.IdentityHashMap
import java.util.WeakHashMap
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

@EventBusSubscriber(modid = "superbwarfare")
object AircraftProximityIndex {
    private val levels = WeakHashMap<ServerLevel, MutableSet<VehicleEntity>>()

    private fun isTrackableAircraft(entity: Entity): Boolean {
        return entity is VehicleEntity && AircraftCountermeasures.isAircraft(entity)
    }

    @SubscribeEvent
    fun onJoin(event: EntityJoinLevelEvent) {
        if (!event.level.isClientSide) {
            tracked(event.entity)
        }
    }

    @JvmStatic
    fun tracked(entity: Entity) {
        val level = entity.level() as? ServerLevel ?: return
        if (isTrackableAircraft(entity)) {
            levels.computeIfAbsent(level) { Collections.newSetFromMap(IdentityHashMap()) }
                .add(entity as VehicleEntity)
        }
    }

    @SubscribeEvent
    fun onLeave(event: EntityLeaveLevelEvent) {
        val level = event.level() as? ServerLevel ?: return
        val vehicle = event.entity as? VehicleEntity ?: return
        levels[level]?.remove(vehicle)
    }

    @SubscribeEvent
    fun onWorldUnload(event: LevelEvent.Unload) {
        val level = event.level as? ServerLevel ?: return
        levels.remove(level)
    }

    @SubscribeEvent
    fun onServerStopped(event: ServerStoppedEvent) {
        levels.clear()
    }

    @JvmStatic
    fun forEachAircraft(level: ServerLevel, action: (VehicleEntity) -> Unit) {
        val set = levels[level] ?: return
        val iterator = set.iterator()
        while (iterator.hasNext()) {
            val vehicle = iterator.next()
            if (vehicle.isRemoved || !vehicle.isAlive || vehicle.level() !== level) {
                iterator.remove()
            } else if (!vehicle.isWreck) {
                action(vehicle)
            }
        }
    }

    @JvmStatic
    fun forEachAirborne(level: ServerLevel, action: (VehicleEntity) -> Unit) {
        val set = levels[level] ?: return
        if (set.isEmpty()) return
        val iterator = set.iterator()
        while (iterator.hasNext()) {
            val aircraft = iterator.next()
            if (aircraft.isRemoved || !aircraft.isAlive || aircraft.level() !== level) {
                iterator.remove()
            } else if (!aircraft.isWreck && !aircraft.onGround()) {
                action(aircraft)
            }
        }
    }

    @JvmStatic
    fun airborne(level: ServerLevel): List<VehicleEntity> {
        val set = levels[level] ?: return emptyList()
        if (set.isEmpty()) return emptyList()
        val out = ArrayList<VehicleEntity>(set.size)
        forEachAirborne(level) { out.add(it) }
        return out
    }

    @JvmStatic
    fun sweptProximityCpa(
        shellStart: Vec3,
        shellEnd: Vec3,
        targetEndBox: AABB,
        targetShift: Vec3,
        fuzeRadius: Double
    ): ProximityHit? {
        if (!fuzeRadius.isFinite() || fuzeRadius <= 0.0) return null
        if (!finite(shellStart) || !finite(shellEnd) || !finite(targetShift)) return null

        val relStart = shellStart.add(targetShift)
        val seg = shellEnd.subtract(relStart)
        val segLenSq = seg.lengthSqr()
        val expanded = targetEndBox.inflate(fuzeRadius)
        if (max(relStart.x, shellEnd.x) < expanded.minX ||
            min(relStart.x, shellEnd.x) > expanded.maxX ||
            max(relStart.y, shellEnd.y) < expanded.minY ||
            min(relStart.y, shellEnd.y) > expanded.maxY ||
            max(relStart.z, shellEnd.z) < expanded.minZ ||
            min(relStart.z, shellEnd.z) > expanded.maxZ
        ) {
            return null
        }

        val tCenter = if (segLenSq > 1.0E-12) {
            (targetEndBox.center.subtract(relStart).dot(seg) / segLenSq).coerceIn(0.0, 1.0)
        } else {
            0.0
        }
        var bestT = tCenter
        var bestDistSq = distanceToBoxSqr(relStart.add(seg.scale(tCenter)), targetEndBox)

        for (t in doubleArrayOf(0.0, 1.0, tCenter * 0.5, (tCenter + 1.0) * 0.5)) {
            val dSq = distanceToBoxSqr(relStart.add(seg.scale(t)), targetEndBox)
            if (dSq < bestDistSq) {
                bestDistSq = dSq
                bestT = t
            }
        }

        if (bestDistSq > fuzeRadius * fuzeRadius && segLenSq > 1.0E-12) {
            val clipped = expanded.clip(relStart, shellEnd).orElse(null)
            if (clipped != null) {
                val tClip = (clipped.subtract(relStart).dot(seg) / segLenSq).coerceIn(0.0, 1.0)
                val dSq = distanceToBoxSqr(relStart.add(seg.scale(tClip)), targetEndBox)
                if (dSq < bestDistSq) {
                    bestDistSq = dSq
                    bestT = tClip
                }
            }
        }

        if (bestDistSq > fuzeRadius * fuzeRadius) return null
        val worldBurst = shellStart.lerp(shellEnd, bestT)
        return ProximityHit(bestT, worldBurst, sqrt(bestDistSq))
    }

    private fun distanceToBoxSqr(point: Vec3, box: AABB): Double {
        val dx = max(box.minX - point.x, max(0.0, point.x - box.maxX))
        val dy = max(box.minY - point.y, max(0.0, point.y - box.maxY))
        val dz = max(box.minZ - point.z, max(0.0, point.z - box.maxZ))
        return dx * dx + dy * dy + dz * dz
    }

    private fun finite(v: Vec3): Boolean {
        return v.x.isFinite() && v.y.isFinite() && v.z.isFinite()
    }

    class LevelSet<T> {
        private val entries: MutableSet<T> = Collections.newSetFromMap(IdentityHashMap())

        val size: Int
            get() = entries.size

        fun add(entry: T): Boolean = entries.add(entry)

        fun remove(entry: T): Boolean = entries.remove(entry)

        fun clear() = entries.clear()

        fun filterLive(stale: (T) -> Boolean, airborne: (T) -> Boolean, action: (T) -> Unit) {
            val iterator = entries.iterator()
            while (iterator.hasNext()) {
                val entry = iterator.next()
                if (stale(entry)) {
                    iterator.remove()
                } else if (airborne(entry)) {
                    action(entry)
                }
            }
        }
    }

    data class ProximityHit(
        val fraction: Double,
        val burstPoint: Vec3,
        val distance: Double
    )
}
