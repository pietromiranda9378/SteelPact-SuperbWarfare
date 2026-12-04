package com.atsuishio.superbwarfare.api

import com.atsuishio.superbwarfare.api.aircraft.AircraftMobileRadar
import com.atsuishio.superbwarfare.api.aircraft.AircraftNativeThreats
import com.atsuishio.superbwarfare.api.aircraft.AircraftProximityIndex
import com.atsuishio.superbwarfare.api.projectile.ProjectileObbTargets
import com.atsuishio.superbwarfare.api.vehicle.deck.DeckRegistry
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraftforge.event.entity.EntityLeaveLevelEvent
import net.minecraftforge.event.server.ServerStoppedEvent
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import java.util.Collections
import java.util.WeakHashMap

@EventBusSubscriber(modid = "superbwarfare")
object EntityTrackingResume {
    private val untracked: MutableSet<Entity> = Collections.newSetFromMap(WeakHashMap())

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun left(event: EntityLeaveLevelEvent) {
        if (event.level is ServerLevel && !event.entity.isRemoved) {
            untracked.add(event.entity)
        }
    }

    @JvmStatic
    fun started(entity: Entity) {
        if (!untracked.remove(entity)) return
        val level = entity.level() as? ServerLevel ?: return
        if (entity.isRemoved) return

        if (entity is VehicleEntity && !entity.isAddedToWorld) {
            entity.onAddedToWorld()
        }

        ProjectileObbTargets.tracked(level, entity)
        DeckRegistry.tracked(level, entity)
        AircraftMobileRadar.tracked(entity)
        AircraftNativeThreats.tracked(entity)
        AircraftProximityIndex.tracked(entity)
    }

    @SubscribeEvent
    fun stopped(event: ServerStoppedEvent) {
        untracked.clear()
    }
}
