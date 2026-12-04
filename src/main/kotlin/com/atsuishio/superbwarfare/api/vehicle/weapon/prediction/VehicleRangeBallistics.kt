package com.atsuishio.superbwarfare.api.vehicle.weapon.prediction

import com.atsuishio.superbwarfare.api.projectile.RocketMotorFlight
import net.minecraft.world.phys.Vec3
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.copySign
import kotlin.math.sqrt

object VehicleRangeBallistics {
    private const val ROCKET_SOLVER_PASSES = 36

    fun solve(
        snapshot: NominalShotSnapshot,
        target: Vec3,
        allowed: (Vec3) -> Boolean = { true },
    ): Solution? {
        if (!valid(snapshot) || !finite(target)) return null
        val offset = target.subtract(snapshot.muzzle.position)
        if (offset.lengthSqr() < 1.0E-8 || offset.length() > snapshot.supportedMaxRangeBlocks) return null
        if (snapshot.rocketFlight != null) {
            return solveRocket(snapshot, target, offset, allowed)
        }

        var coefficient = 0.0
        var velocityCoefficient = 1.0
        var gravityPosition = Vec3.ZERO
        var gravityVelocity = Vec3.ZERO
        val speed = snapshot.launchSpeedBlocksPerTick

        for (step in 0 until snapshot.horizonTicks) {
            val q = offset.subtract(gravityPosition).subtract(snapshot.inheritedPlatformMotion.scale(coefficient))
            val r = gravityVelocity.add(snapshot.inheritedPlatformMotion.scale(velocityCoefficient)).scale(-1.0)
            val roots = roots(
                r.lengthSqr() - speed * speed * velocityCoefficient * velocityCoefficient,
                2.0 * (q.dot(r) - speed * speed * coefficient * velocityCoefficient),
                q.lengthSqr() - speed * speed * coefficient * coefficient
            )
            for (fraction in roots) {
                if (fraction < 0.0 || fraction > 1.0 || step + fraction <= 1.0E-8) continue
                val scale = coefficient + velocityCoefficient * fraction
                if (scale <= 1.0E-8) continue
                val direction = q.add(r.scale(fraction)).scale(1.0 / (scale * speed)).normalize()
                if (finite(direction) && allowed(direction)) {
                    val hit = atTime(
                        snapshot.copy(
                            initialMotion = NominalProjectileMotion.initialMotion(direction, speed, snapshot.inheritedPlatformMotion)
                        ),
                        step + fraction
                    )
                    if (hit != null && hit.distanceToSqr(target) <= 0.0025) {
                        return Solution(direction, step + fraction)
                    }
                }
            }

            coefficient += velocityCoefficient
            gravityPosition = gravityPosition.add(gravityVelocity)
            velocityCoefficient = NominalProjectileMotion.afterAirStep(Vec3(velocityCoefficient, 0.0, 0.0), 0.0, snapshot.motionModel).x
            gravityVelocity = NominalProjectileMotion.afterAirStep(gravityVelocity, snapshot.gravityPerTick, snapshot.motionModel)
        }
        return null
    }

    private fun solveRocket(
        snapshot: NominalShotSnapshot,
        target: Vec3,
        offset: Vec3,
        allowed: (Vec3) -> Boolean,
    ): Solution? {
        val range = offset.length()
        val sight = offset.scale(1.0 / range)
        var direction = sight
        for (pass in 0 until ROCKET_SOLVER_PASSES) {
            if (!allowed(direction)) return null
            val shot = snapshot.copy(
                initialMotion = NominalProjectileMotion.initialMotion(direction, snapshot.launchSpeedBlocksPerTick, snapshot.inheritedPlatformMotion),
                rocketFlight = snapshot.rocketFlight?.let { RocketMotorFlight(it.motor, 0.0, 0.0, direction) }
            )
            val ticks = crossing(shot, sight, range) ?: return null
            val point = atTime(shot, ticks) ?: return null
            val error = target.subtract(point)
            if (error.lengthSqr() <= 0.0025) {
                return Solution(direction, ticks)
            }
            direction = direction.add(error.scale(1.0 / range)).normalize()
            if (!finite(direction)) return null
        }
        return null
    }

    private fun crossing(snapshot: NominalShotSnapshot, sight: Vec3, range: Double): Double? {
        val trajectory = NominalRelativeTrajectoryCache.get(snapshot)
        for (step in 0 until trajectory.stepCount) {
            val depth = Vec3(trajectory.positionX[step], trajectory.positionY[step], trajectory.positionZ[step]).dot(sight)
            val advance = Vec3(trajectory.motionX[step], trajectory.motionY[step], trajectory.motionZ[step]).dot(sight)
            if (advance <= 1.0E-8) continue
            val fraction = (range - depth) / advance
            if (fraction in 0.0..1.0 && step + fraction > 1.0E-8) {
                return step + fraction
            }
        }
        return null
    }

    fun atRangePlane(snapshot: NominalShotSnapshot, cameraOrigin: Vec3, cameraDirection: Vec3, range: Double): Vec3? {
        if (!valid(snapshot) ||
            !finite(cameraOrigin) ||
            !finite(cameraDirection) ||
            cameraDirection.lengthSqr() < 1.0E-8 ||
            !range.isFinite() ||
            range <= 0.0
        ) {
            return null
        }
        val normal = cameraDirection.normalize()
        val originDepth = snapshot.muzzle.position.subtract(cameraOrigin).dot(normal)
        val trajectory = NominalRelativeTrajectoryCache.get(snapshot)
        for (step in 0 until trajectory.stepCount) {
            val depth = originDepth + Vec3(trajectory.positionX[step], trajectory.positionY[step], trajectory.positionZ[step]).dot(normal)
            val advance = Vec3(trajectory.motionX[step], trajectory.motionY[step], trajectory.motionZ[step]).dot(normal)
            if (advance <= 1.0E-8) continue
            val fraction = (range - depth) / advance
            if (fraction in 0.0..1.0) {
                return atTime(snapshot, step + fraction)
            }
        }
        return null
    }

    internal fun atTime(snapshot: NominalShotSnapshot, ticks: Double): Vec3? {
        if (ticks <= 0.0 || !ticks.isFinite()) return null
        val trajectory = NominalRelativeTrajectoryCache.get(snapshot)
        val step = (ceil(ticks).toInt() - 1).coerceAtLeast(0)
        if (step >= trajectory.stepCount ||
            ticks > snapshot.horizonTicks ||
            (trajectory.ownerExpiredStep != 0 && step + 1 >= trajectory.ownerExpiredStep)
        ) {
            return null
        }
        val baseTravel = if (step == 0) 0.0 else trajectory.cumulativeTravel[step - 1]
        if (baseTravel + trajectory.segmentLength[step] * (ticks - step) > snapshot.supportedMaxRangeBlocks) {
            return null
        }
        val dt = ticks - step.toDouble()
        return snapshot.muzzle.position.add(
            trajectory.positionX[step] + trajectory.motionX[step] * dt,
            trajectory.positionY[step] + trajectory.motionY[step] * dt,
            trajectory.positionZ[step] + trajectory.motionZ[step] * dt
        )
    }

    private fun roots(a: Double, b: Double, c: Double): List<Double> {
        if (abs(a) < 1.0E-12) {
            return if (abs(b) < 1.0E-12) emptyList() else listOf(-c / b)
        }
        val discriminant = b * b - 4.0 * a * c
        if (discriminant < 0.0 || !discriminant.isFinite()) return emptyList()
        val q = -0.5 * (b + copySign(sqrt(discriminant), b))
        return if (abs(q) < 1.0E-12) {
            listOf(-b / (2.0 * a))
        } else {
            listOf(q / a, c / q).sorted()
        }
    }

    private fun valid(s: NominalShotSnapshot): Boolean {
        if (s.horizonTicks !in 1..VehicleShotPredictionService.MAX_PREDICTION_TICKS ||
            s.configuredLifetimeTicks < 0 ||
            s.horizonTicks > s.configuredLifetimeTicks + 1L ||
            !s.launchSpeedBlocksPerTick.isFinite() ||
            s.launchSpeedBlocksPerTick <= 0.0 ||
            !s.gravityPerTick.isFinite() ||
            s.gravityPerTick < 0.0 ||
            !finite(s.initialMotion) ||
            !finite(s.muzzle.position) ||
            !finite(s.inheritedPlatformMotion) ||
            !s.supportedMaxRangeBlocks.isFinite() ||
            s.supportedMaxRangeBlocks !in 0.0..VehicleShotPredictionService.MAX_PREDICTION_PATH_BLOCKS
        ) {
            return false
        }
        val model = NominalProjectileModels.model(s.projectileTypeId) ?: return false
        return model.motion === s.motionModel && model.collision === s.collisionModel
    }

    private fun finite(v: Vec3): Boolean = v.x.isFinite() && v.y.isFinite() && v.z.isFinite()

    data class Solution(
        val direction: Vec3,
        val flightTicks: Double,
    )
}
