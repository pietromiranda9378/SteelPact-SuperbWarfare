package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.config.server.ProjectileConfig
import com.atsuishio.superbwarfare.data.gun.ShootParameters
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.item.gun.vehicle.VehicleGun
import com.atsuishio.superbwarfare.mixins.FarProjectileChunkMapAccessor
import com.atsuishio.superbwarfare.mixins.FarProjectileTrackedEntityAccessor
import com.atsuishio.superbwarfare.network.NetworkRegistry
import com.atsuishio.superbwarfare.network.message.receive.ProjectileVisualContinuationMessage
import com.atsuishio.superbwarfare.network.message.receive.ProjectileVisualLaunchMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import java.util.function.Predicate
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraftforge.network.NetworkDirection

object ProjectileVisualContinuation {
    private var visible: Predicate<Entity>? = null

    @JvmStatic
    fun setVisibilityFilter(filter: Predicate<Entity>) {
        visible = filter
    }

    @JvmStatic
    fun reductionDiscardCommitted(entity: Entity) {
        if (!ProjectileConfig.CONTINUE_REDUCED_TRACERS.get()) return
        if (entity.level() !is ServerLevel || !supportsLaunch(entity)) return
        val filter = visible ?: return
        if (!filter.test(entity)) return

        val bulletTtl = entity is FarProjectileAccess && entity.farProjectileUsesBulletTtl()
        val limit = if (!bulletTtl && FarProjectileSimulation.ignoresNativeExpiry(entity)) 1 else flightLimit(entity)
        MinecraftUtil.sendPacketToTrackingEntity(
            entity,
            ProjectileVisualContinuationMessage(entity.id, entity.uuid, limit)
        )
    }

    private fun flightLimit(entity: Entity): Int {
        val access = entity as FarProjectileAccess
        val rawLifetime = if (entity is ProjectileEntity) {
            entity.presentationLifetime()
        } else {
            ((entity as SmallCannonShellEntity).lifeValue + 1).coerceIn(1, 12000)
        }
        val bulletTtl = access.farProjectileUsesBulletTtl()
        val ticks = if (bulletTtl) {
            minOf(rawLifetime, ActiveProjectileReduction.effectiveBulletTtlTicks(entity.level()) + 1)
        } else {
            rawLifetime
        }
        return (ticks shl 1) or (if (access.farProjectileUsesLoadedFlight() && !bulletTtl) 1 else 0)
    }

    @JvmStatic
    fun supportsLaunch(entity: Entity): Boolean {
        return visible != null && (entity.javaClass == ProjectileEntity::class.java || entity.javaClass == SmallCannonShellEntity::class.java)
    }

    @JvmStatic
    fun visualOnlyLaunch(entity: Entity, parameters: ShootParameters): Boolean {
        if (entity.level() !== parameters.level || !supportsLaunch(entity)) return false
        val anchor: Entity = (if (parameters.data.item is VehicleGun) parameters.ammoSupplier as? VehicleEntity else null)
            ?: parameters.shooter
            ?: return false

        val profile = ProjectileProfiles.resolve(entity)
        val filter = visible
        if (filter == null || !filter.test(entity)) return true

        val shooterPlayer = parameters.shooter as? ServerPlayer
        val chunkMap = parameters.level.chunkSource.chunkMap
        val tracked = (chunkMap as FarProjectileChunkMapAccessor).`sbw$trackedEntities`()[anchor.id]
        val watchers = (tracked as? FarProjectileTrackedEntityAccessor)
            ?.takeIf { it.`sbw$entity`() === anchor }
            ?.`sbw$seenBy`()
            ?: emptySet()

        if (watchers.isEmpty() && shooterPlayer == null) return true

        val bullet = entity as? ProjectileEntity
        val shell = entity as? SmallCannonShellEntity
        val rgb = bullet?.tracerRgb()
        val gravity = bullet?.gravityPerTick() ?: shell!!.gravityValue
        val wire = NetworkRegistry.PACKET_HANDLER.toVanillaPacket(
            ProjectileVisualLaunchMessage(
                entity.uuid,
                entity.position(),
                entity.deltaMovement,
                gravity,
                flightLimit(entity),
                if (profile != null) ProjectileProfileTable.handleOf(profile) else 0,
                ProjectileProfiles.shotSequence(entity),
                shell != null,
                bullet == null || bullet.clipsClientVisualTerrain(),
                rgb?.get(0) ?: 1.0f,
                rgb?.get(1) ?: 0.87058824f,
                rgb?.get(2) ?: 0.15294118f
            ),
            NetworkDirection.PLAY_TO_CLIENT
        )

        var shooterSaw = false
        for (watcher in watchers) {
            val player = watcher.player
            ProjectileProfileTable.ensureSent(player, entity)
            watcher.send(wire)
            if (player === shooterPlayer) {
                shooterSaw = true
            }
        }
        if (shooterPlayer != null && !shooterSaw) {
            ProjectileProfileTable.ensureSent(shooterPlayer, entity)
            shooterPlayer.connection.send(wire)
        }
        return true
    }
}
