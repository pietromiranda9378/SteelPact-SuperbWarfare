package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionTarget
import com.atsuishio.superbwarfare.entity.mixin.OBBHitter
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.OBB
import com.atsuishio.superbwarfare.world.phys.ProjectileContact
import com.atsuishio.superbwarfare.world.phys.ProjectileHitSelection
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.Vec3
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

object AircraftContactFuze {
    const val RAYS: Int = 8
    private const val QUERY_MARGIN: Double = 16.0

    @JvmStatic
    fun firstContact(
        start: Vec3,
        end: Vec3,
        targetShift: Vec3,
        radius: Double,
        clip: (Vec3, Vec3) -> ProjectileCollisionTarget.Hit?,
    ): ProjectileCollisionTarget.Hit? {
        if (!finite(start) || !finite(end) || !finite(targetShift) || !radius.isFinite() || radius < 0.0) {
            return null
        }
        val from = start.add(targetShift)
        val path = end.subtract(from)
        if (path.lengthSqr() < 1.0E-12) return null

        var best: ProjectileCollisionTarget.Hit? = null
        var bestFraction = Double.POSITIVE_INFINITY
        for (offset in bodyOffsets(path, radius)) {
            val s = from.add(offset)
            val e = end.add(offset)
            val hit = clip(s, e) ?: continue
            if (!finite(hit.point())) continue
            val fraction = hit.point().subtract(s).dot(path) / path.lengthSqr()
            if (fraction < bestFraction) {
                bestFraction = fraction
                best = hit
            }
        }
        return best
    }

    @JvmStatic
    fun bodyOffsets(path: Vec3, radius: Double): List<Vec3> {
        if (radius <= 0.0 || path.lengthSqr() < 1.0E-12) {
            return listOf(Vec3.ZERO)
        }
        val axis = path.normalize()
        val u = axis.cross(if (abs(axis.y) < 0.9) Vec3(0.0, 1.0, 0.0) else Vec3(1.0, 0.0, 0.0)).normalize()
        val v = axis.cross(u).normalize()
        val ring = List(RAYS) { i ->
            val angle = (Math.PI * 2.0) * i / RAYS
            u.scale(cos(angle) * radius).add(v.scale(sin(angle) * radius))
        }
        return listOf(Vec3.ZERO) + ring
    }

    @JvmStatic
    fun strike(
        missile: Projectile,
        start: Vec3,
        end: Vec3,
        radius: Double,
        canHit: (VehicleEntity) -> Boolean,
    ): EntityHitResult? {
        val level = missile.level() as? ServerLevel ?: return null
        val broadphase = AABB(start, end).inflate(radius + QUERY_MARGIN)
        var best: Triple<VehicleEntity, ProjectileCollisionTarget.Hit, Double>? = null
        AircraftProximityIndex.forEachAircraft(level) { aircraft ->
            if (!aircraft.boundingBox.intersects(broadphase) || !canHit(aircraft)) return@forEachAircraft
            val shift = aircraft.position().subtract(aircraft.xo, aircraft.yo, aircraft.zo)
            val hit = firstContact(start, end, shift, radius) { s, e -> clip(aircraft, s, e) } ?: return@forEachAircraft
            val distance = start.add(shift).distanceToSqr(hit.point())
            if (best == null || distance < best!!.third) {
                best = Triple(aircraft, hit, distance)
            }
        }
        val result = best ?: return null
        val aircraft = result.first
        val hit = result.second
        OBBHitter.getInstance(missile).`sbw$setProjectileContact`(
            ProjectileContact(aircraft.uuid, level.gameTime, hit.part() ?: OBB.Part.EMPTY)
        )
        return EntityHitResult(aircraft, hit.point())
    }

    private fun clip(aircraft: VehicleEntity, start: Vec3, end: Vec3): ProjectileCollisionTarget.Hit? {
        return when {
            aircraft.usesDetailedProjectileCollision() -> aircraft.clipProjectile(start, end)
            !aircraft.enableAABB() -> ProjectileHitSelection.nearestObb(aircraft.obBs, start, end, 0.0)
            else -> aircraft.boundingBox.clip(start, end).orElse(null)?.let {
                ProjectileCollisionTarget.Hit(it, OBB.Part.BODY)
            }
        }
    }

    private fun finite(v: Vec3): Boolean {
        return v.x.isFinite() && v.y.isFinite() && v.z.isFinite()
    }
}
