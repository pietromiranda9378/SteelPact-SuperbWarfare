package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo
import com.atsuishio.superbwarfare.entity.OBBEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.AircraftSurfaceProjectileIndex
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.OBB
import java.util.IdentityHashMap
import java.util.concurrent.ConcurrentHashMap
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.entity.EntityLeaveLevelEvent
import net.minecraftforge.event.level.LevelEvent.Unload
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(modid = "superbwarfare")
object ProjectileObbTargets {
    private val levels = ConcurrentHashMap<Level, State>()

    private val publishesAuthoredBoxes = object : ClassValue<Boolean>() {
        override fun computeValue(type: Class<*>): Boolean {
            return VehicleEntity::class.java.isAssignableFrom(type)
                && type.getMethod("getOBBs").declaringClass == VehicleEntity::class.java
                && type.getMethod("updateOBB").declaringClass == VehicleEntity::class.java
        }
    }

    @JvmStatic
    fun candidates(level: Level): Array<Target> {
        val state = levels[level] ?: return emptyArray()
        synchronized(state) {
            return state.spatial.order.keys.toTypedArray()
        }
    }

    @JvmStatic
    fun candidates(level: Level, bounds: AABB): List<Target> {
        val state = levels[level] ?: return emptyList()
        synchronized(state) {
            return state.spatial.query(bounds) { it.mayOverlap(bounds) }
        }
    }

    @JvmStatic
    fun mayHaveProjectileCandidates(level: Level, bounds: AABB): Boolean {
        if (AircraftSurfaceProjectileIndex.query(level, bounds).isNotEmpty()) {
            return true
        }
        val state = levels[level] ?: return false
        synchronized(state) {
            return state.spatial.mayHave(bounds) { it.mayOverlap(bounds) }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun joined(event: EntityJoinLevelEvent) {
        if (!event.isCanceled) {
            tracked(event.level, event.entity)
        }
    }

    @JvmStatic
    fun tracked(level: Level, entity: Entity) {
        if (entity is OBBEntity) {
            val state = levels.computeIfAbsent(level) { State() }
            synchronized(state) {
                if (state.owners.containsKey(entity)) return
                val target = Target(entity)
                state.owners[entity] = target
                state.spatial.add(target)
                if (entity is VehicleEntity && publishesAuthoredBoxes.get(entity.javaClass)) {
                    publish(state, target, entity.obb)
                }
            }
        }
    }

    fun updated(vehicle: VehicleEntity) {
        val state = levels[vehicle.level()] ?: return
        if (publishesAuthoredBoxes.get(vehicle.javaClass)) {
            synchronized(state) {
                val target = state.owners[vehicle] ?: return
                publish(state, target, vehicle.obb)
            }
        }
    }

    private fun publish(state: State, target: Target, boxes: List<OBBInfo>) {
        val bounds = boundsOf(boxes) { it.getOBB() }
        if (boxes.isNotEmpty() && bounds == null) {
            state.spatial.invalidate(target)
            target.published = false
        } else if (!target.published || target.bounds != bounds) {
            state.spatial.publish(target, bounds)
            target.bounds = bounds
            target.published = true
        }
    }

    @SubscribeEvent
    fun left(event: EntityLeaveLevelEvent) {
        val state = levels[event.level] ?: return
        synchronized(state) {
            val target = state.owners.remove(event.entity) ?: return
            state.spatial.remove(target)
        }
    }

    @SubscribeEvent
    fun unloaded(event: Unload) {
        val level = event.level as? Level ?: return
        levels.remove(level)
    }

    internal inline fun <T> boundsOf(boxes: List<T>, obbOf: (T) -> OBB): AABB? {
        if (boxes.isEmpty()) return null
        var x0 = Double.POSITIVE_INFINITY
        var y0 = Double.POSITIVE_INFINITY
        var z0 = Double.POSITIVE_INFINITY
        var x1 = Double.NEGATIVE_INFINITY
        var y1 = Double.NEGATIVE_INFINITY
        var z1 = Double.NEGATIVE_INFINITY

        for (source in boxes) {
            val box = obbOf(source)
            val r = box.extents().length()
            val p = box.center
            x0 = minOf(x0, p.x - r)
            y0 = minOf(y0, p.y - r)
            z0 = minOf(z0, p.z - r)
            x1 = maxOf(x1, p.x + r)
            y1 = maxOf(y1, p.y + r)
            z1 = maxOf(z1, p.z + r)
        }

        return if (x0.isFinite() && y0.isFinite() && z0.isFinite() && x1.isFinite() && y1.isFinite() && z1.isFinite()) {
            AABB(Math.nextDown(x0), Math.nextDown(y0), Math.nextDown(z0), Math.nextUp(x1), Math.nextUp(y1), Math.nextUp(z1))
        } else {
            null
        }
    }

    internal fun sphereIntersects(bounds: AABB, x: Double, y: Double, z: Double, radius: Double): Boolean {
        val dx = maxOf(maxOf(bounds.minX - x, x - bounds.maxX), 0.0)
        val dy = maxOf(maxOf(bounds.minY - y, y - bounds.maxY), 0.0)
        val dz = maxOf(maxOf(bounds.minZ - z, z - bounds.maxZ), 0.0)
        return dx * dx + dy * dy + dz * dz <= radius * radius
    }

    private class State {
        val owners = IdentityHashMap<Entity, Target>()
        val spatial = ProjectileTargetIndex<Target>()
    }

    class Target internal constructor(val entity: Entity) {
        internal var bounds: AABB? = null
        internal var published: Boolean = false

        fun mayOverlap(bounds: AABB): Boolean {
            return (entity as OBBEntity).getOBBs().any { overlaps(it, bounds) }
        }

        fun collides(bounds: AABB): Boolean {
            return (entity as OBBEntity).getOBBs().any { overlaps(it, bounds) && OBB.isColliding(it, bounds) }
        }

        private fun overlaps(obb: OBB, bounds: AABB): Boolean {
            val p = obb.center
            return sphereIntersects(bounds, p.x, p.y, p.z, obb.extents().length())
        }
    }
}
