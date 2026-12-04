package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals
import com.atsuishio.superbwarfare.mixins.FarProjectileChunkMapAccessor
import com.atsuishio.superbwarfare.mixins.FarProjectileTrackedEntityAccessor
import com.atsuishio.superbwarfare.network.message.receive.FarProjectileStateMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.projectile.Projectile

object FarProjectileTracking {
    @JvmStatic
    fun pause(entity: Entity, value: Boolean) {
        if (!entity.isRemoved && entity is Projectile && entity is FarProjectileAccess && entity.level() is ServerLevel) {
            val tracking = entity as ProjectileTrackingState
            FlightRoundVisuals.pause(entity, value)
            if (tracking.`sbw$isFlightPaused`() != value) {
                tracking.`sbw$setFlightPaused`(value)
                MinecraftUtil.sendPacketToTrackingThis(entity, FarProjectileStateMessage(entity, value))
            }
        }
    }

    @JvmStatic
    fun holdsFreeFlight(entity: Entity): Boolean {
        return entity is SmoothedBallisticProjectile && entity.smoothsBallisticFlight()
    }

    @JvmStatic
    fun paired(entity: Entity, player: ServerPlayer) {
        if (entity is Projectile && (entity as ProjectileTrackingState).`sbw$isFlightPaused`()) {
            MinecraftUtil.sendPacket(player, FarProjectileStateMessage(entity, true))
        }
    }

    @JvmStatic
    fun sent(entity: Entity) {
        if (entity is Projectile && entity is FarProjectileAccess) {
            (entity as ProjectileTrackingState).`sbw$markSent`(entity.level().gameTime)
        }
    }

    @JvmStatic
    fun flush(entity: Entity) {
        val level = entity.level() as? ServerLevel ?: return
        if (!entity.isRemoved && (entity !is Projectile || !(entity as ProjectileTrackingState).`sbw$sentAt`(level.gameTime))) {
            val chunkMap = level.chunkSource.chunkMap
            val tracked = (chunkMap as FarProjectileChunkMapAccessor).`sbw$trackedEntities`()[entity.id]
            val accessor = tracked as? FarProjectileTrackedEntityAccessor ?: return
            accessor.`sbw$serverEntity`().sendChanges()
        }
    }
}
