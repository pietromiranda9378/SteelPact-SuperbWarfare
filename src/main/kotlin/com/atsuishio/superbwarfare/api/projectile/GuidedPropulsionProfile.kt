package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.data.projectile.GuidedPropulsionData
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.phys.Vec3
import kotlin.math.max
import kotlin.math.min

data class GuidedPropulsionProfile @JvmOverloads constructor(
    val initialSpeed: Double,
    val maxSpeed: Double,
    val accelerationPerTick: Double,
    val thrustDurationTicks: Int,
    val maxTurnRateDegreesPerSecond: Double,
    val guidanceLookAheadTicks: Int,
    val ignitionDelayTicks: Int = 6,
    val ejectionSpeed: Double = 0.5,
    val ejectionGravityPerTick: Double = 0.0125,
    val glideDragAreaM2: Double = 0.0,
    val glideMassKg: Double = 0.0,
    val rocketMotor: RocketMotorFlight.Motor? = null
) {
    val hasGlide: Boolean
        get() = glideDragAreaM2 > 0.0 || rocketMotor != null

    val rocketBurnTicks: Int
        get() = min(rocketMotor?.burnTicks ?: 0, thrustDurationTicks)

    fun isValid(): Boolean {
        if (!initialSpeed.isFinite() || initialSpeed <= 0.0 || initialSpeed > MAX_SPEED_BLOCKS_PER_TICK) return false
        if (!maxSpeed.isFinite() || maxSpeed < initialSpeed || maxSpeed > MAX_SPEED_BLOCKS_PER_TICK) return false
        if (!accelerationPerTick.isFinite() || accelerationPerTick <= 0.0 || accelerationPerTick > MAX_SPEED_BLOCKS_PER_TICK) return false
        if (thrustDurationTicks !in 1..MAX_THRUST_DURATION_TICKS) return false
        if (!maxTurnRateDegreesPerSecond.isFinite() || maxTurnRateDegreesPerSecond <= 0.0 || maxTurnRateDegreesPerSecond > MAX_TURN_RATE_DEGREES_PER_SECOND) return false
        if (guidanceLookAheadTicks !in 1..MAX_GUIDANCE_LOOK_AHEAD_TICKS) return false
        if (ignitionDelayTicks !in 1..MAX_GUIDANCE_LOOK_AHEAD_TICKS) return false
        if (!ejectionSpeed.isFinite() || ejectionSpeed <= 0.0 || ejectionSpeed > MAX_SPEED_BLOCKS_PER_TICK) return false
        if (!ejectionGravityPerTick.isFinite() || ejectionGravityPerTick <= 0.0 || ejectionGravityPerTick > 0.1) return false
        if (!glideDragAreaM2.isFinite() || glideDragAreaM2 !in 0.0..100.0) return false
        if (!glideMassKg.isFinite()) return false
        return (glideDragAreaM2 == 0.0 && glideMassKg == 0.0) || (glideDragAreaM2 > 0.0 && glideMassKg in 0.1..100000.0)
    }

    fun rocketSpeed(speed: Double, tick: Int): Double {
        val motor = rocketMotor ?: throw IllegalArgumentException("Required value was null.")
        val next = RocketMotorFlight(motor, 0.0, 0.0, Vec3(0.0, 0.0, 1.0)).step(tick, Vec3(0.0, 0.0, speed))
        return Vec3(next.x, next.y + 0.008005168395, next.z).length().coerceIn(MIN_GLIDE_SPEED, MAX_SPEED_BLOCKS_PER_TICK)
    }

    fun glideSpeed(speed: Double): Double {
        val mps = speed * 20.0 * GuidedManeuverPolicy.WORLD_METRES_PER_BLOCK
        val mach = mps / GuidedManeuverPolicy.SOUND_SPEED_MPS
        val dragFactor = when {
            mach < 0.8 -> 1.0
            mach < 1.05 -> 1.0 + (mach - 0.8) / 0.25
            else -> max(1.3, 2.0 - 0.35 * (mach - 1.05))
        }
        val nextMps = mps - 0.5 * AIR_DENSITY * glideDragAreaM2 * mps * mps * dragFactor / glideMassKg / 20.0
        return max(MIN_GLIDE_SPEED, nextMps / 61.2522)
    }

    fun coastSpeed(speed: Double): Double {
        return max(MIN_GLIDE_SPEED, speed * (1.0 - DEFAULT_COAST_DRAG_PER_TICK))
    }

    fun launchSpeed(): Double {
        return if (rocketMotor != null) {
            min(rocketMotor.exitSpeedMetresPerSecond * 0.32652 / 20.0, MAX_SPEED_BLOCKS_PER_TICK)
        } else {
            min(ejectionSpeed, maxSpeed)
        }
    }

    fun speedAfterIgnition(ignitionSpeed: Double, elapsedThrustTicks: Int): Double {
        require(ignitionSpeed.isFinite() && ignitionSpeed > 0.0)
        return if (elapsedThrustTicks >= thrustDurationTicks) {
            maxSpeed
        } else {
            ignitionSpeed + (maxSpeed - ignitionSpeed) * elapsedThrustTicks.coerceAtLeast(0) / thrustDurationTicks
        }
    }

    fun toTag(): CompoundTag {
        val tag = CompoundTag()
        tag.putDouble("InitialSpeed", initialSpeed)
        tag.putDouble("MaxSpeed", maxSpeed)
        tag.putDouble("AccelerationPerTick", accelerationPerTick)
        tag.putInt("ThrustDurationTicks", thrustDurationTicks)
        tag.putDouble("MaxTurnRateDegreesPerSecond", maxTurnRateDegreesPerSecond)
        tag.putInt("GuidanceLookAheadTicks", guidanceLookAheadTicks)
        tag.putInt("IgnitionDelayTicks", ignitionDelayTicks)
        tag.putDouble("EjectionSpeed", ejectionSpeed)
        tag.putDouble("EjectionGravityPerTick", ejectionGravityPerTick)
        if (glideDragAreaM2 > 0.0) {
            tag.putDouble("GlideDragAreaM2", glideDragAreaM2)
            tag.putDouble("GlideMassKg", glideMassKg)
        }
        rocketMotor?.let { tag.put("RocketMotor", it.toTag()) }
        return tag
    }

    fun speedAfter(elapsedThrustTicks: Int): Double {
        return (initialSpeed + accelerationPerTick * elapsedThrustTicks.coerceAtLeast(0).toDouble()).coerceAtMost(maxSpeed)
    }

    companion object {
        const val MAX_SPEED_BLOCKS_PER_TICK: Double = 16.0
        const val MAX_THRUST_DURATION_TICKS: Int = 1200
        const val MAX_TURN_RATE_DEGREES_PER_SECOND: Double = 180.0
        const val MAX_GUIDANCE_LOOK_AHEAD_TICKS: Int = 60
        private const val AIR_DENSITY: Double = 1.112
        private const val MIN_GLIDE_SPEED: Double = 0.1
        const val DEFAULT_COAST_DRAG_PER_TICK: Double = 0.004

        @JvmField
        val DEFAULT: GuidedPropulsionProfile = GuidedPropulsionProfile(
            2.0,
            6.0,
            0.2,
            20,
            24.0,
            12,
            ignitionDelayTicks = 0,
            ejectionSpeed = 2.0,
            ejectionGravityPerTick = 0.0
        )

        @JvmStatic
        fun from(data: GuidedPropulsionData): GuidedPropulsionProfile? {
            val initial = data.initialSpeed ?: return null
            val maximum = data.maxSpeed ?: return null
            val acceleration = data.accelerationPerTick ?: return null
            val duration = data.thrustDurationTicks ?: return null
            val turnRate = data.maxTurnRateDegreesPerSecond ?: return null
            val lookAhead = data.guidanceLookAheadTicks ?: return null

            val base = if (data.ignitionDelayTicks == null && data.ejectionSpeed == null && data.ejectionGravityPerTick == null) {
                GuidedPropulsionProfile(initial, maximum, acceleration, duration, turnRate, lookAhead)
            } else {
                val delay = data.ignitionDelayTicks ?: return null
                val ejSpeed = data.ejectionSpeed ?: return null
                val ejGravity = data.ejectionGravityPerTick ?: return null
                GuidedPropulsionProfile(initial, maximum, acceleration, duration, turnRate, lookAhead, delay, ejSpeed, ejGravity)
            }

            val profile = base.copy(
                glideDragAreaM2 = data.glideDragAreaM2 ?: 0.0,
                glideMassKg = data.glideMassKg ?: 0.0
            )
            return if (profile.isValid()) profile else null
        }

        @JvmStatic
        fun fromTag(tag: CompoundTag): GuidedPropulsionProfile? {
            fun doubleOrNull(key: String): Double? = if (tag.contains(key, 6)) tag.getDouble(key) else null
            fun intOrNull(key: String): Int? = if (tag.contains(key, 3)) tag.getInt(key) else null

            val ejectionFields = listOf("IgnitionDelayTicks", "EjectionSpeed", "EjectionGravityPerTick")
            if (ejectionFields.any { tag.contains(it) } &&
                (intOrNull(ejectionFields[0]) == null || doubleOrNull(ejectionFields[1]) == null || doubleOrNull(ejectionFields[2]) == null)
            ) {
                return null
            }

            val motor = if (tag.contains("RocketMotor", 10)) {
                runCatching { RocketMotorFlight.Motor.fromTag(tag.getCompound("RocketMotor")) }.getOrNull() ?: return null
            } else {
                null
            }

            val profile = from(
                GuidedPropulsionData(
                    doubleOrNull("InitialSpeed"),
                    doubleOrNull("MaxSpeed"),
                    doubleOrNull("AccelerationPerTick"),
                    intOrNull("ThrustDurationTicks"),
                    doubleOrNull("MaxTurnRateDegreesPerSecond"),
                    intOrNull("GuidanceLookAheadTicks"),
                    intOrNull("IgnitionDelayTicks"),
                    doubleOrNull("EjectionSpeed"),
                    doubleOrNull("EjectionGravityPerTick"),
                    doubleOrNull("GlideDragAreaM2"),
                    doubleOrNull("GlideMassKg")
                )
            ) ?: return null

            return profile.copy(rocketMotor = motor)
        }

        @JvmStatic
        fun from(
            initialSpeed: Double?,
            maxSpeed: Double?,
            accelerationPerTick: Double?,
            thrustDurationTicks: Int?,
            maxTurnRateDegreesPerSecond: Double?,
            guidanceLookAheadTicks: Int?
        ): GuidedPropulsionProfile? {
            return from(
                GuidedPropulsionData(
                    initialSpeed,
                    maxSpeed,
                    accelerationPerTick,
                    thrustDurationTicks,
                    maxTurnRateDegreesPerSecond,
                    guidanceLookAheadTicks
                )
            )
        }
    }
}
