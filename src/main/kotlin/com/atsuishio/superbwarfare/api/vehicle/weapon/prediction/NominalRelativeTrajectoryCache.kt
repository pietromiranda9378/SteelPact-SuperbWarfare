package com.atsuishio.superbwarfare.api.vehicle.weapon.prediction

import com.atsuishio.superbwarfare.api.projectile.RocketMotorFlight
import net.minecraft.world.phys.Vec3
import kotlin.math.min
import kotlin.math.sqrt

internal object NominalRelativeTrajectoryCache {
    private const val CACHE_SIZE = 64

    private val trajectories = object : LinkedHashMap<Key, Trajectory>(CACHE_SIZE, 0.75F, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Key, Trajectory>): Boolean {
            return size > CACHE_SIZE
        }
    }

    fun get(snapshot: NominalShotSnapshot): Trajectory {
        val ownerRelative = snapshot.ownerKinematics?.position?.subtract(snapshot.muzzle.position)
        val owner = snapshot.ownerKinematics?.let {
            OwnerKey(
                relativeXBits = java.lang.Double.doubleToRawLongBits(ownerRelative!!.x),
                relativeYBits = java.lang.Double.doubleToRawLongBits(ownerRelative.y),
                relativeZBits = java.lang.Double.doubleToRawLongBits(ownerRelative.z),
                motionXBits = java.lang.Double.doubleToRawLongBits(it.motionPerTick.x),
                motionYBits = java.lang.Double.doubleToRawLongBits(it.motionPerTick.y),
                motionZBits = java.lang.Double.doubleToRawLongBits(it.motionPerTick.z),
                maximumDistanceBits = java.lang.Double.doubleToRawLongBits(it.maximumDistanceBlocks),
                uncertaintyBits = java.lang.Double.doubleToRawLongBits(it.uncertaintyMarginBlocks)
            )
        }
        val key = Key(
            motionXBits = java.lang.Double.doubleToRawLongBits(snapshot.initialMotion.x),
            motionYBits = java.lang.Double.doubleToRawLongBits(snapshot.initialMotion.y),
            motionZBits = java.lang.Double.doubleToRawLongBits(snapshot.initialMotion.z),
            gravityBits = java.lang.Double.doubleToRawLongBits(snapshot.gravityPerTick),
            horizonTicks = snapshot.horizonTicks,
            motionModel = snapshot.motionModel,
            owner = owner,
            rocketMotor = snapshot.rocketFlight?.motor
        )
        synchronized(trajectories) {
            trajectories[key]?.let { return it }
        }
        val built = build(snapshot, ownerRelative)
        return synchronized(trajectories) {
            trajectories[key] ?: built.also { trajectories[key] = it }
        }
    }

    private fun build(snapshot: NominalShotSnapshot, ownerRelative: Vec3?): Trajectory {
        val horizon = snapshot.horizonTicks
        val positionX = DoubleArray(horizon + 1)
        val positionY = DoubleArray(horizon + 1)
        val positionZ = DoubleArray(horizon + 1)
        val motionX = DoubleArray(horizon)
        val motionY = DoubleArray(horizon)
        val motionZ = DoubleArray(horizon)
        val segmentLength = DoubleArray(horizon)
        val cumulativeTravel = DoubleArray(horizon)
        var motion = snapshot.initialMotion
        var ownerX = ownerRelative?.x ?: 0.0
        var ownerY = ownerRelative?.y ?: 0.0
        var ownerZ = ownerRelative?.z ?: 0.0
        var path = 0.0
        var steps = 0
        var expiredStep = 0

        for (step in 1..horizon) {
            val index = step - 1
            motionX[index] = motion.x
            motionY[index] = motion.y
            motionZ[index] = motion.z
            val length = sqrt(motion.x * motion.x + motion.y * motion.y + motion.z * motion.z)
            segmentLength[index] = length
            positionX[step] = positionX[index] + motion.x
            positionY[step] = positionY[index] + motion.y
            positionZ[step] = positionZ[index] + motion.z
            path += length
            cumulativeTravel[index] = path
            steps = step

            snapshot.ownerKinematics?.let { owner ->
                ownerX += owner.motionPerTick.x
                ownerY += owner.motionPerTick.y
                ownerZ += owner.motionPerTick.z
                val threshold = owner.maximumDistanceBlocks - owner.uncertaintyMarginBlocks
                val dx = positionX[step] - ownerX
                val dy = positionY[step] - ownerY
                val dz = positionZ[step] - ownerZ
                if (threshold <= 0.0 || dx * dx + dy * dy + dz * dz > threshold * threshold) {
                    expiredStep = step
                }
            }

            if (!length.isFinite() || expiredStep != 0) break

            motion = NominalProjectileMotion.afterAirStep(motion, snapshot.gravityPerTick, snapshot.motionModel)
            snapshot.rocketFlight?.let { rocket ->
                motion = rocket.step(step, motion)
            }
        }

        return Trajectory(
            positionX = positionX,
            positionY = positionY,
            positionZ = positionZ,
            motionX = motionX,
            motionY = motionY,
            motionZ = motionZ,
            segmentLength = segmentLength,
            cumulativeTravel = cumulativeTravel,
            stepCount = steps,
            ownerExpiredStep = expiredStep,
            supportedRangeBlocks = min(path, VehicleShotPredictionService.MAX_PREDICTION_PATH_BLOCKS)
        )
    }

    private data class Key(
        val motionXBits: Long,
        val motionYBits: Long,
        val motionZBits: Long,
        val gravityBits: Long,
        val horizonTicks: Int,
        val motionModel: NominalMotionModel,
        val owner: OwnerKey?,
        val rocketMotor: RocketMotorFlight.Motor?,
    )

    private data class OwnerKey(
        val relativeXBits: Long,
        val relativeYBits: Long,
        val relativeZBits: Long,
        val motionXBits: Long,
        val motionYBits: Long,
        val motionZBits: Long,
        val maximumDistanceBits: Long,
        val uncertaintyBits: Long,
    )

    internal class Trajectory(
        val positionX: DoubleArray,
        val positionY: DoubleArray,
        val positionZ: DoubleArray,
        val motionX: DoubleArray,
        val motionY: DoubleArray,
        val motionZ: DoubleArray,
        val segmentLength: DoubleArray,
        val cumulativeTravel: DoubleArray,
        val stepCount: Int,
        val ownerExpiredStep: Int,
        val supportedRangeBlocks: Double,
    )
}
