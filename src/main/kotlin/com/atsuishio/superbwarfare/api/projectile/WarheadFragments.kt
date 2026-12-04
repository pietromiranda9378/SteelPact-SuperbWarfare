package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.api.projectile.WarheadFragmentPolicy.Pattern
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRequest
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.LinkedHashMap
import kotlin.math.PI
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.HitResult.Type
import net.minecraft.world.phys.Vec3

object WarheadFragments {
    fun compute(
        level: ServerLevel,
        source: Entity?,
        origin: Vec3,
        candidates: List<Entity>,
        policy: WarheadFragmentPolicy,
        patternOverride: Pattern? = null,
        axis: Vec3? = null,
        damageOwnedByBlast: (Entity) -> Boolean = { false }
    ): MutableMap<Entity, Float> {
        val result = LinkedHashMap<Entity, Float>()
        if (source == null || source.persistentData.getBoolean("SbwWarheadFragmentsCommitted")) {
            return result
        }
        source.persistentData.putBoolean("SbwWarheadFragmentsCommitted", true)

        val effectivePattern = if (policy.pattern != Pattern.ISOTROPIC) {
            policy.pattern
        } else {
            patternOverride ?: Pattern.ISOTROPIC
        }

        val targets = candidates.asSequence()
            .filter {
                it != source
                    && it.isAlive
                    && !it.isRemoved
                    && !it.ignoreExplosion()
                    && (it is LivingEntity || it is VehicleEntity)
                    && it.boundingBox.distanceToSqr(origin) <= policy.range * policy.range
            }
            .sortedBy { it.boundingBox.distanceToSqr(origin) }
            .take(128)
            .toList()

        val hits = LinkedHashMap<Entity, Int>()
        val seedAngle = ((source.uuid.leastSignificantBits and 65535L).toDouble() / 65536.0) * 2.0 * PI

        for (index in 0 until policy.count) {
            val dir = policy.direction(index, seedAngle, effectivePattern, axis)
            val from = origin.add(dir.scale(0.03))
            val to = origin.add(dir.scale(policy.range))
            var closest = from.distanceToSqr(to)
            var contact = to
            var struck: Entity? = null

            for (target in targets) {
                val hit = if (target.boundingBox.contains(from)) {
                    from
                } else {
                    target.boundingBox.clip(from, to).orElse(null) ?: continue
                }
                val distSq = from.distanceToSqr(hit)
                if (distSq < closest) {
                    closest = distSq
                    struck = target
                    contact = hit
                }
            }

            if (struck != null) {
                val end = if (closest == 0.0) from.add(dir.scale(1.0E-6)) else contact
                val crossesGap = LoadedProjectileFlight.crossesGap(from, end) { x, z ->
                    ProjectileCollisionQueries.isLoaded(level, x, z)
                }
                if (!crossesGap) {
                    val blockHit = level.clip(ClipContext(from, end, Block.COLLIDER, Fluid.NONE, source))
                    if (blockHit.type === Type.MISS || closest < from.distanceToSqr(blockHit.location)) {
                        hits[struck] = (hits[struck] ?: 0) + 1
                    }
                }
            }
        }

        for ((target, hitCount) in hits) {
            if (!damageOwnedByBlast(target)) {
                val damage = policy.damageFor(hitCount)
                if (damage > 0.0f) {
                    result[target] = damage
                }
            }
        }
        return result
    }

    fun apply(
        level: ServerLevel,
        source: Entity?,
        damageSource: DamageSource,
        origin: Vec3,
        candidates: List<Entity>,
        policy: WarheadFragmentPolicy,
        damageOwnedByBlast: (Entity) -> Boolean = { false }
    ): Boolean {
        return apply(level, source, damageSource, origin, candidates, policy, null, null, damageOwnedByBlast)
    }

    fun apply(
        level: ServerLevel,
        source: Entity?,
        damageSource: DamageSource,
        origin: Vec3,
        candidates: List<Entity>,
        policy: WarheadFragmentPolicy,
        patternOverride: Pattern?,
        axis: Vec3?,
        damageOwnedByBlast: (Entity) -> Boolean = { false }
    ): Boolean {
        return commitRemaining(compute(level, source, origin, candidates, policy, patternOverride, axis, damageOwnedByBlast), damageSource)
    }

    fun commitRemaining(damages: Map<Entity, Float>, damageSource: DamageSource): Boolean {
        var accepted = false
        for ((target, amount) in damages) {
            if (amount <= 0.0f || !target.isAlive || target.isRemoved) continue
            val hit = if (target is VehicleEntity) {
                target.applyResolvedDamage(ResolvedVehicleDamageRequest(damageSource, amount)).accepted
            } else {
                target.hurt(damageSource, amount)
            }
            accepted = accepted || hit
        }
        return accepted
    }
}
