package com.atsuishio.superbwarfare.api.vehicle.aim

import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleTransformSnapshot
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4d
import org.joml.Vector3d
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

object VehicleSightConvergence {
    const val MAX_RANGE_BLOCKS = 512.0
    const val MIN_RANGE_BLOCKS = 5.0
    private const val MIN_DIRECTION_LENGTH_SQR = 1.0E-12
    const val TURRET_MUZZLE_CLEARANCE_BLOCKS = 1.0
    private const val MIN_MUZZLE_TO_TARGET_BLOCKS = 0.25
    private const val RANGE_BISECTION_STEPS = 24
    private const val HULL_CLEARANCE_BLOCKS = 1.5

    fun measure(level: Level, vehicle: VehicleEntity, origin: Vec3, direction: Vec3, candidates: Iterable<Entity>): Double {
        if (!finite(origin) || !finite(direction) || direction.lengthSqr() <= MIN_DIRECTION_LENGTH_SQR) {
            return MAX_RANGE_BLOCKS
        }
        val end = origin.add(direction.normalize().scale(MAX_RANGE_BLOCKS))
        val context = ClipContext(origin, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, vehicle)
        val terrain = VehicleLaserRangefinder.traceTerrain(origin, end) { pos ->
            if (!level.hasChunkAt(pos)) {
                VehicleLaserRangefinder.TerrainProbe(false, null)
            } else {
                VehicleLaserRangefinder.TerrainProbe(
                    true,
                    VehicleLaserRangefinder.clipLaserBlock(context, level.getBlockState(pos), level, pos, origin, end)
                )
            }
        }

        var nearestSqr = terrain.point?.let { origin.distanceToSqr(it) } ?: Double.POSITIVE_INFINITY
        val reachEnd = origin.add(direction.normalize().scale(sqrt(min(nearestSqr, terrain.limitSquared))))
        val ray = AABB(origin, reachEnd)
        val hullClearance = vehicle.boundingBox.inflate(HULL_CLEARANCE_BLOCKS)

        for (target in candidates) {
            if (target === vehicle || target.isRemoved || !target.isAlive || target.isSpectator ||
                target.vehicle === vehicle ||
                (target is LivingEntity && (target.isInvisible || target.boundingBox.intersects(hullClearance)))
            ) {
                continue
            }
            val hit = when {
                target is VehicleEntity -> {
                    if (!target.boundingBox.inflate(64.0).intersects(ray)) continue
                    VehicleLaserRangefinder.vehicleRayHit(target, origin, reachEnd)
                }
                target is LivingEntity -> {
                    if (!target.boundingBox.intersects(ray)) continue
                    target.boundingBox.clip(origin, reachEnd).orElse(null)
                }
                else -> null
            }
            if (hit != null) {
                val distanceSqr = origin.distanceToSqr(hit)
                if (distanceSqr.isFinite() && distanceSqr < nearestSqr) {
                    nearestSqr = distanceSqr
                }
            }
        }

        return clampRange(if (nearestSqr.isFinite()) sqrt(nearestSqr) else null)
    }

    fun clampRange(measured: Double?): Double {
        return if (measured != null && measured.isFinite()) {
            measured.coerceIn(MIN_RANGE_BLOCKS, MAX_RANGE_BLOCKS)
        } else {
            MAX_RANGE_BLOCKS
        }
    }

    fun direction(muzzle: Vec3, sightOrigin: Vec3, sightDirection: Vec3, range: Double): Vec3? {
        if (sightDirection.lengthSqr() <= MIN_DIRECTION_LENGTH_SQR) {
            return null
        }
        val bore = muzzle.vectorTo(sightOrigin.add(sightDirection.normalize().scale(range)))
        val lengthSqr = bore.lengthSqr()
        return if (lengthSqr.isFinite() && lengthSqr > MIN_DIRECTION_LENGTH_SQR) bore.normalize() else null
    }

    fun turretConvergenceRange(
        vehicle: VehicleEntity,
        muzzle: Vec3,
        sightOrigin: Vec3,
        sightDirection: Vec3,
        range: Double,
        partialTicks: Float
    ): Double {
        if (!finite(sightOrigin) || !finite(sightDirection) ||
            sightDirection.lengthSqr() <= MIN_DIRECTION_LENGTH_SQR || !range.isFinite()
        ) {
            return range
        }
        val sample = sampleTurret(vehicle, muzzle, partialTicks) ?: return range
        val farthest = sightOrigin.distanceTo(sample.ringWorld) +
            sample.ringWorld.distanceTo(sample.trunnionWorld) +
            sample.trunnionWorld.distanceTo(muzzle) +
            TURRET_MUZZLE_CLEARANCE_BLOCKS
        if (!farthest.isFinite() || range >= farthest) {
            return range
        }
        val unit = sightDirection.normalize()
        return nearestLayableRange(range, min(farthest, MAX_RANGE_BLOCKS)) { candidate ->
            solveBoreAngles(sample.geometry, sample.base.worldToLocal(sightOrigin.add(unit.scale(candidate))), TURRET_MUZZLE_CLEARANCE_BLOCKS) != null
        }
    }

    fun nearestLayableRange(near: Double, far: Double, layable: (Double) -> Boolean): Double {
        if (near >= far || layable(near)) return near
        if (!layable(far)) return far
        var lo = near
        var hi = far
        repeat(RANGE_BISECTION_STEPS) {
            val middle = 0.5 * (lo + hi)
            if (layable(middle)) {
                hi = middle
            } else {
                lo = middle
            }
        }
        return hi
    }

    fun turretBoreThrough(vehicle: VehicleEntity, muzzle: Vec3, target: Vec3, partialTicks: Float): Vec3? {
        if (!finite(muzzle) || !finite(target)) return null
        val sample = sampleTurret(vehicle, muzzle, partialTicks)
        if (sample == null) {
            if (vehicle.hasTurret() && vehicle.barrelPosition != null) return null
            val line = muzzle.vectorTo(target)
            return if (line.lengthSqr() > MIN_DIRECTION_LENGTH_SQR) line.normalize() else null
        }
        val solved = solveBoreAngles(sample.geometry, sample.base.worldToLocal(target)) ?: return null
        val direction = sample.base.localDirectionToWorld(solved.localDirection())
        return if (finite(direction) && direction.lengthSqr() > MIN_DIRECTION_LENGTH_SQR) direction else null
    }

    private fun sampleTurret(vehicle: VehicleEntity, muzzle: Vec3, partialTicks: Float): TurretSample? {
        if (!finite(muzzle)) return null
        if (!vehicle.hasTurret() || vehicle.barrelPosition == null) {
            return sampleHelicopterStation(vehicle, muzzle, partialTicks)
        }
        val base = vehicle.getTurretBaseTransformSnapshot(partialTicks)
        val turret = vehicle.getTurretTransform(partialTicks)
        val barrel = vehicle.getBarrelTransform(partialTicks)
        val ringWorld = origin(turret)
        val trunnionWorld = origin(barrel)
        val geometry = TurretBoreGeometry(
            base.worldToLocal(ringWorld),
            inverseTransform(turret, trunnionWorld),
            inverseTransform(barrel, muzzle)
        )
        return if (finite(geometry.ring) && finite(geometry.trunnion) && finite(geometry.muzzle)) {
            TurretSample(base, geometry, ringWorld, trunnionWorld)
        } else {
            null
        }
    }

    private fun sampleHelicopterStation(vehicle: VehicleEntity, muzzle: Vec3, partialTicks: Float): TurretSample? {
        if (!vehicle.hasPassengerWeaponStation() || !vehicle.isHullParentedPassengerWeaponStation) {
            return null
        }
        if (!HelicopterTurretAim.gunner(
                vehicle.vehicleType,
                VehicleAimChannel.PASSENGER_WEAPON,
                vehicle.passengerWeaponStationControllerIndex
            )
        ) {
            return null
        }
        val baseMatrix = vehicle.getPassengerStationAimBase(partialTicks) ?: return null
        val base = VehicleTransformSnapshot("WeaponStationBase", 0, 0L, baseMatrix)
        val station = vehicle.getGunTransform(partialTicks)
        val barrel = if (vehicle.passengerWeaponStationBarrelPosition != null) {
            vehicle.getPassengerWeaponStationBarrelTransform(partialTicks)
        } else {
            station
        }
        val ringWorld = origin(station)
        val trunnionWorld = origin(barrel)
        val geometry = TurretBoreGeometry(
            base.worldToLocal(ringWorld),
            inverseTransform(station, trunnionWorld),
            inverseTransform(barrel, muzzle)
        )
        return if (finite(geometry.ring) && finite(geometry.trunnion) && finite(geometry.muzzle)) {
            TurretSample(base, geometry, ringWorld, trunnionWorld)
        } else {
            null
        }
    }

    fun solveBoreAngles(
        geometry: TurretBoreGeometry,
        target: Vec3,
        minMuzzleToTarget: Double = MIN_MUZZLE_TO_TARGET_BLOCKS
    ): BoreAngles? {
        val tx = target.x - geometry.ring.x
        val ty = target.y - geometry.ring.y
        val tz = target.z - geometry.ring.z
        val rho = sqrt(tx * tx + tz * tz)
        val lateral = geometry.trunnion.x + geometry.muzzle.x
        if (!rho.isFinite() || rho <= abs(lateral) + MIN_MUZZLE_TO_TARGET_BLOCKS) {
            return null
        }
        val yaw = atan2(tx, tz) - asin(lateral / rho)
        val forward = sqrt(rho * rho - lateral * lateral)
        val qy = ty - geometry.trunnion.y
        val qz = forward - geometry.trunnion.z
        if (qz <= 0.0) {
            return null
        }
        val sigma = sqrt(qy * qy + qz * qz)
        val rise = geometry.muzzle.y
        if (sigma <= abs(rise)) {
            return null
        }
        if (sqrt(sigma * sigma - rise * rise) - geometry.muzzle.z < minMuzzleToTarget) {
            return null
        }
        val pitch = asin(rise / sigma) - atan2(qy, qz)
        return if (yaw.isFinite() && pitch.isFinite()) {
            BoreAngles(Math.toDegrees(yaw), Math.toDegrees(pitch))
        } else {
            null
        }
    }

    fun muzzleAt(geometry: TurretBoreGeometry, angles: BoreAngles): Vec3 {
        val yaw = Math.toRadians(angles.yawDegrees)
        val pitch = Math.toRadians(angles.pitchDegrees)
        val m = geometry.muzzle
        val bx = m.x + geometry.trunnion.x
        val by = m.y * cos(pitch) - m.z * sin(pitch) + geometry.trunnion.y
        val bz = m.y * sin(pitch) + m.z * cos(pitch) + geometry.trunnion.z
        return Vec3(
            cos(yaw) * bx + sin(yaw) * bz + geometry.ring.x,
            by + geometry.ring.y,
            -sin(yaw) * bx + cos(yaw) * bz + geometry.ring.z
        )
    }

    private fun origin(matrix: Matrix4d): Vec3 = Vec3(matrix.m30(), matrix.m31(), matrix.m32())

    private fun inverseTransform(matrix: Matrix4d, point: Vec3): Vec3 {
        val local = Matrix4d(matrix).invert().transformPosition(Vector3d(point.x, point.y, point.z))
        return Vec3(local.x, local.y, local.z)
    }

    fun borePointNear(muzzle: Vec3, boreDirection: Vec3, sightPoint: Vec3): Vec3? {
        if (boreDirection.lengthSqr() <= MIN_DIRECTION_LENGTH_SQR) return null
        val unit = boreDirection.normalize()
        val along = muzzle.vectorTo(sightPoint).dot(unit)
        return if (along.isFinite() && along > 0.0) muzzle.add(unit.scale(along)) else null
    }

    fun elevate(direction: Vec3, elevationDegrees: Double): Vec3 {
        if (elevationDegrees == 0.0 || !elevationDegrees.isFinite()) {
            return direction
        }
        val unit = direction.normalize()
        val horizontal = sqrt(unit.x * unit.x + unit.z * unit.z)
        val pitch = atan2(unit.y, horizontal) + Math.toRadians(elevationDegrees)
        val scale = if (horizontal > 1.0E-9) cos(pitch) / horizontal else 0.0
        return Vec3(unit.x * scale, sin(pitch), unit.z * scale)
    }

    private fun finite(value: Vec3): Boolean {
        return value.x.isFinite() && value.y.isFinite() && value.z.isFinite()
    }

    data class BoreAngles(val yawDegrees: Double, val pitchDegrees: Double) {
        fun localDirection(): Vec3 {
            val yaw = Math.toRadians(yawDegrees)
            val pitch = Math.toRadians(pitchDegrees)
            val horizontal = cos(pitch)
            return Vec3(sin(yaw) * horizontal, -sin(pitch), cos(yaw) * horizontal)
        }
    }

    class TurretBoreGeometry(val ring: Vec3, val trunnion: Vec3, val muzzle: Vec3)

    private class TurretSample(
        val base: VehicleTransformSnapshot,
        val geometry: TurretBoreGeometry,
        val ringWorld: Vec3,
        val trunnionWorld: Vec3
    )
}
