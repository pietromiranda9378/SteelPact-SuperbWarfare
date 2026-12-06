package com.atsuishio.superbwarfare.api.projectile

import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3
import kotlin.math.cos

data class GuidedManeuverPolicy @JvmOverloads constructor(
    val maxLoadFactorG: Double,
    val seekerConeDegrees: Double,
    val seekerRateDegrees: Double,
    val bodyTurnLimitScale: Double = 1.0,
    val cornerMach: Double = 0.0,
    val metresPerBlock: Double = WORLD_METRES_PER_BLOCK
) {
    val bodyTurnCeiling: Double
        get() = 180.0 * bodyTurnLimitScale

    init {
        require(bodyTurnLimitScale.isFinite() && bodyTurnLimitScale in 1.0..3.0)
        require(cornerMach.isFinite() && cornerMach >= 0.0 && metresPerBlock.isFinite() && metresPerBlock > 0.0)
    }

    fun effectiveTurnRate(speedBlocksPerTick: Double, configuredTurnRate: Double): Double {
        return minOf(turnRate(speedBlocksPerTick), configuredTurnRate * bodyTurnLimitScale)
    }

    fun aerodynamicLift(speedBlocksPerTick: Double): Double {
        if (!speedBlocksPerTick.isFinite() || speedBlocksPerTick <= 0.0) {
            return 0.0
        }
        if (cornerMach <= 0.0) {
            return 1.0
        }
        val machRatio = speedBlocksPerTick * 20.0 * metresPerBlock / SOUND_SPEED_MPS / cornerMach
        return (machRatio * machRatio).coerceIn(MIN_POST_IGNITION_LIFT, 1.0)
    }

    fun turnRate(speedBlocksPerTick: Double): Double {
        if (!speedBlocksPerTick.isFinite() || speedBlocksPerTick <= 0.0) {
            return 0.0
        }
        val metresPerSecond = speedBlocksPerTick * 20.0 * metresPerBlock
        return Math.toDegrees(maxLoadFactorG * aerodynamicLift(speedBlocksPerTick) * G / metresPerSecond)
            .coerceAtMost(bodyTurnCeiling)
    }

    fun oneToOneScale(): GuidedManeuverPolicy {
        return copy(metresPerBlock = 1.0)
    }

    fun captures(forward: Vec3, desired: Vec3): Boolean {
        return forward.lengthSqr() > 1.0E-12 &&
            desired.lengthSqr() > 1.0E-12 &&
            forward.normalize().dot(desired.normalize()) >= cos(Math.toRadians(seekerConeDegrees))
    }

    companion object {
        private const val G: Double = 9.80665
        const val MIN_POST_IGNITION_LIFT: Double = 0.35
        const val SOUND_SPEED_MPS: Double = 340.29
        const val WORLD_METRES_PER_BLOCK: Double = 3.0626100000000003
        val ID: ResourceLocation = ResourceLocation("superbwarfare", "guided_maneuver_v1")

        fun from(profile: ResolvedProjectileProfile?): GuidedManeuverPolicy? {
            return runCatching {
                val obj = profile?.extension(ID)?.asJsonObject ?: return null
                val g = obj.get("MaxLoadFactorG").asDouble
                val cone = obj.get("SeekerConeDegrees").asDouble
                val rate = obj.get("SeekerRateDegreesPerSecond").asDouble
                val corner = obj.get("CornerMach")?.asDouble ?: 0.0
                require(g.isFinite() && g in 0.1..120.0)
                require(cone.isFinite() && cone in 1.0..90.0)
                require(rate.isFinite() && rate in 0.1..180.0)
                require(corner == 0.0 || (corner.isFinite() && corner in 0.1..10.0))
                val scale = obj.get("BodyTurnLimitScale")?.asDouble ?: 1.0
                GuidedManeuverPolicy(g, cone, rate, scale, corner)
            }.getOrNull()
        }
    }
}
