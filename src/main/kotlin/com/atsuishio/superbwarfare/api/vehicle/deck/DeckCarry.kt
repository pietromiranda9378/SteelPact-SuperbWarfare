package com.atsuishio.superbwarfare.api.vehicle.deck

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.WeakHashMap
import kotlin.math.abs
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.phys.Vec3

object DeckCarry {
    const val MAX_STEP = 16.0
    const val BELOW = 0.4
    const val LIVING_ABOVE = 4.0
    const val VEHICLE_ABOVE = 1.25

    @JvmStatic
    var localPlayerHook: LocalCarry? = null

    private val serverPoses = WeakHashMap<Entity, DeckPose>()
    private val clientPoses = WeakHashMap<Entity, DeckPose>()

    fun interface LocalCarry {
        fun carry(owner: Entity, from: DeckPose, to: DeckPose, surface: DeckSurface)
    }

    @JvmStatic
    fun afterOwnerMoved(owner: Entity) {
        val surface = (owner as? DeckSurfaceEntity)?.deckSurface() ?: return
        val now = DeckPose.of(owner)
        val client = owner.level().isClientSide
        val poses = if (client) clientPoses else serverPoses
        val previous = synchronized(poses) { poses.put(owner, now) } ?: return
        if (previous.sameAs(now)) return

        val dx = now.x - previous.x
        val dz = now.z - previous.z
        if (dx * dx + dz * dz > MAX_STEP * MAX_STEP || abs(now.y - previous.y) > MAX_STEP) return

        if (client) {
            localPlayerHook?.carry(owner, previous, now, surface)
        } else {
            carryServer(owner, previous, now, surface)
        }
    }

    @JvmStatic
    fun forget(owner: Entity) {
        synchronized(serverPoses) { serverPoses.remove(owner) }
        synchronized(clientPoses) { clientPoses.remove(owner) }
    }

    private fun carryServer(owner: Entity, from: DeckPose, to: DeckPose, surface: DeckSurface) {
        val riders = owner.level().getEntities(owner, from.envelope(surface).inflate(1.0, 5.0, 1.0)) { e ->
            e.vehicle == null &&
                e !is Player &&
                e !is Projectile &&
                e !is DeckSurfaceEntity &&
                e.isAlive &&
                !e.noPhysics &&
                !DeckCollisions.ignores(owner, e)
        }
        for (rider in riders) {
            if (isOnDeck(rider, from, surface)) {
                move(rider, from, to)
            }
        }
    }

    @JvmStatic
    fun isOnDeck(entity: Entity, pose: DeckPose, surface: DeckSurface): Boolean {
        val above = if (entity is VehicleEntity) VEHICLE_ABOVE else LIVING_ABOVE
        return !DeckCollisions.supportTop(entity, pose, surface, BELOW, above).isNaN()
    }

    @JvmStatic
    fun move(entity: Entity, from: DeckPose, to: DeckPose): Vec3 {
        val lx = from.localX(entity.x, entity.z)
        val lz = from.localZ(entity.x, entity.z)
        val nx = to.worldX(lx, lz)
        val nz = to.worldZ(lx, lz)
        val ny = entity.y + (to.y - from.y)
        val moved = Vec3(nx - entity.x, ny - entity.y, nz - entity.z)
        entity.setPos(nx, ny, nz)
        val turn = Mth.wrapDegrees(to.yaw - from.yaw)
        if (turn != 0.0f) {
            entity.yRot = entity.yRot + turn
            if (entity is LivingEntity) {
                entity.yHeadRot += turn
                entity.yBodyRot += turn
            }
        }
        return moved
    }
}
