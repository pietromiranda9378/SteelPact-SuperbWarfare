package com.atsuishio.superbwarfare.api.vehicle.deck

import java.util.concurrent.ConcurrentHashMap
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.entity.EntityLeaveLevelEvent
import net.minecraftforge.event.level.LevelEvent
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(modid = "superbwarfare")
object DeckRegistry {
    private val EMPTY: Array<Entity> = emptyArray()
    private val levels = ConcurrentHashMap<Level, Array<Entity>>()

    @JvmStatic
    fun providers(level: Level): Array<Entity> = levels[level] ?: EMPTY

    @JvmStatic
    fun isEmpty(level: Level): Boolean = (levels[level] ?: EMPTY).isEmpty()

    @JvmStatic
    fun near(level: Level, bounds: AABB): List<Entity> {
        val all = levels[level] ?: return emptyList()
        if (all.isEmpty()) return emptyList()

        var out: ArrayList<Entity>? = null
        for (entity in all) {
            if (entity.isRemoved) continue
            val surface = (entity as DeckSurfaceEntity).deckSurface() ?: continue
            if (DeckPose.of(entity).envelope(surface).intersects(bounds)) {
                if (out == null) out = ArrayList(2)
                out.add(entity)
            }
        }
        return out ?: emptyList()
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun joined(event: EntityJoinLevelEvent) {
        if (!event.isCanceled) {
            tracked(event.level, event.entity)
        }
    }

    @JvmStatic
    fun tracked(level: Level, entity: Entity) {
        if (entity is DeckSurfaceEntity) {
            levels.compute(level) { _, current ->
                val list = current ?: EMPTY
                if (list.any { it === entity }) list else list + entity
            }
        }
    }

    @SubscribeEvent
    fun left(event: EntityLeaveLevelEvent) {
        val entity = event.entity
        if (entity is DeckSurfaceEntity) {
            levels.computeIfPresent(event.level) { _, current ->
                val remaining = current.filter { it != entity }
                if (remaining.isEmpty()) null else remaining.toTypedArray()
            }
            DeckCarry.forget(entity)
        }
    }

    @SubscribeEvent
    fun unloaded(event: LevelEvent.Unload) {
        val level = event.level as? Level ?: return
        levels.remove(level)
    }
}
