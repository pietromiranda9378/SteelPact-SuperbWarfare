package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.entity.OBBEntity
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.world.phys.ProjectileHitSelection
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3

object ClientImpactClip {
    @JvmOverloads
    @JvmStatic
    fun clip(
        level: Level,
        round: Entity,
        from: Vec3,
        to: Vec3,
        shooterId: Int,
        shooterRootId: Int,
        blocks: ((ClipContext) -> BlockHitResult)?,
        bodies: BodyTest?,
        passes: ((Entity, Vec3, Vec3) -> Boolean)? = null
    ): Contact? {
        return clip(
            level,
            round,
            from,
            to,
            { it.id == shooterId || (shooterRootId >= 0 && it.rootVehicle.id == shooterRootId) },
            blocks,
            bodies,
            null,
            passes
        )
    }

    @JvmOverloads
    @JvmStatic
    fun clip(
        level: Level,
        round: Entity?,
        from: Vec3,
        to: Vec3,
        excluded: (Entity) -> Boolean,
        blocks: ((ClipContext) -> BlockHitResult)?,
        bodies: BodyTest?,
        candidates: ((AABB) -> Iterable<Entity>)? = null,
        passes: ((Entity, Vec3, Vec3) -> Boolean)? = null
    ): Contact? {
        val hit = clipStep(level, round, from, to, excluded, blocks, bodies, candidates, passes, 0)
        return if (hit != null && !hit.passes) hit else null
    }

    @JvmStatic
    fun clipStep(
        level: Level,
        round: Entity?,
        from: Vec3,
        to: Vec3,
        excluded: (Entity) -> Boolean,
        blocks: ((ClipContext) -> BlockHitResult)?,
        bodies: BodyTest?,
        candidates: ((AABB) -> Iterable<Entity>)?,
        passes: ((Entity, Vec3, Vec3) -> Boolean)?,
        ticksAhead: Int
    ): Contact? {
        if (from.distanceToSqr(to) < 1.0E-12) {
            return null
        }

        var nearest: Contact? = null
        var nearestSqr = Double.POSITIVE_INFINITY
        if (blocks != null) {
            val end = blocks(ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, round))
            if (end.type != HitResult.Type.MISS) {
                nearest = Contact(end.location, null)
                nearestSqr = from.distanceToSqr(end.location)
            }
        }

        if (bodies == null) {
            return nearest
        }

        val reach = nearest?.point ?: to
        val sweep = AABB(from, reach).inflate(1.0)
        val entities = candidates?.invoke(sweep) ?: level.getEntities(round, sweep) {
            it.isPickable && !it.isSpectator && it.isAlive
        }

        for (entity in entities) {
            if (entity != round &&
                !excluded(entity) &&
                entity.isPickable &&
                !entity.isSpectator &&
                entity.isAlive &&
                (candidates == null || entity.boundingBox.intersects(sweep))
            ) {
                val point = bodyHit(level, round, entity, from, reach, bodies, ticksAhead)
                if (point != null) {
                    val distanceSqr = from.distanceToSqr(point)
                    if (distanceSqr < nearestSqr) {
                        nearest = Contact(point, entity)
                        nearestSqr = distanceSqr
                    }
                }
            }
        }

        val hitEntity = nearest?.entity
        if (passes != null && hitEntity != null) {
            if (passes(hitEntity, nearest.point, to.subtract(from))) {
                return Contact(nearest.point, hitEntity, true)
            }
        }

        return nearest
    }

    private fun bodyHit(
        level: Level,
        round: Entity?,
        entity: Entity,
        from: Vec3,
        to: Vec3,
        test: BodyTest,
        ticksAhead: Int
    ): Vec3? {
        val obbInflation = if (test.obbPickInflation) entity.pickRadius * 2.0 else 0.0
        return when {
            entity is VehicleEntity && entity.usesDetailedProjectileCollision() ->
                ProjectileCollisionQueries.loadedPartHit(round, from, to, entity::clipProjectile)?.point()
            entity is WireGuideMissileEntity && round !is WireGuideMissileEntity ->
                ProjectileCollisionQueries.loadedPointHit(round, from, to) { a, b ->
                    WireGuideMissileEntity.preciseInterceptionHitPoint(entity, a, b)
                }
            entity is OBBEntity && !entity.enableAABB() ->
                ProjectileCollisionQueries.loadedPartHit(round, from, to) { a, b ->
                    ProjectileHitSelection.nearestObb(entity.getOBBs(), a, b, obbInflation)
                }?.point()
            else -> {
                val box = if (test == BodyTest.BULLET) {
                    bulletBox(level, round, entity, ticksAhead)
                } else {
                    entity.boundingBox.inflate(test.boxInflation)
                }
                ProjectileCollisionQueries.loadedBoxHit(round, box, from, to, false)
            }
        }
    }

    private fun bulletBox(level: Level, round: Entity?, entity: Entity, ticksAhead: Int): AABB {
        if (round !is ProjectileEntity) {
            throw IllegalStateException("A bullet body test needs the bullet (its shooter decides the box); round: $round")
        }
        return if (!level.isClientSide) {
            BulletHitBox.predicted(entity, round.shooter, ticksAhead)
        } else {
            val shooterId = round.clientShooterId()
            val shooter = shooterId?.let { level.getEntity(it) }
            BulletHitBox.client(entity, shooterId != null && (shooter == null || shooter is Player))
        }
    }

    enum class BodyTest(val boxInflation: Double, val obbPickInflation: Boolean) {
        BULLET(0.0, false),
        SHELL(0.3, true)
    }

    class Contact @JvmOverloads constructor(
        val point: Vec3,
        val entity: Entity?,
        val passes: Boolean = false
    )
}
