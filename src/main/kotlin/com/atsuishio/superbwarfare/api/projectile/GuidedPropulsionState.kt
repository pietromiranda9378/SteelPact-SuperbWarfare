package com.atsuishio.superbwarfare.api.projectile

import net.minecraft.nbt.CompoundTag
import kotlin.math.min

class GuidedPropulsionState private constructor(
    val profile: GuidedPropulsionProfile,
    phase: GuidedPropulsionPhase,
    speed: Double,
    ejectionTicks: Int,
    motorTicks: Int,
    ignitionSpeed: Double,
    val burnMode: BurnMode
) {
    var phase: GuidedPropulsionPhase = phase
        internal set

    var speed: Double = speed
        internal set

    var ejectionTicks: Int = ejectionTicks
        internal set

    var motorTicks: Int = motorTicks
        internal set

    var ignitionSpeed: Double = ignitionSpeed
        internal set

    fun completeMovement(relativeSpeed: Double): Double? {
        require(relativeSpeed.isFinite() && relativeSpeed >= 0.0)
        if (profile.rocketMotor != null) {
            return completeRocketMovement(relativeSpeed)
        }
        return when (phase) {
            GuidedPropulsionPhase.EJECTION -> {
                speed = relativeSpeed
                ejectionTicks++
                if (ejectionTicks >= profile.ignitionDelayTicks) {
                    require(relativeSpeed > 0.0)
                    ignitionSpeed = relativeSpeed
                    phase = GuidedPropulsionPhase.THRUST
                }
                null
            }
            GuidedPropulsionPhase.THRUST -> {
                if (motorTicks >= profile.thrustDurationTicks) {
                    phase = GuidedPropulsionPhase.FUEL_OUT
                    null
                } else {
                    motorTicks++
                    speed = when (burnMode) {
                        BurnMode.DERIVED -> profile.speedAfter(motorTicks)
                        BurnMode.LEGACY_AUTHORED -> {
                            val base = if (motorTicks == 1) ignitionSpeed else (relativeSpeed.takeIf { it > 0.0 } ?: speed)
                            when {
                                base < profile.maxSpeed -> min(profile.maxSpeed, base + profile.accelerationPerTick)
                                base > profile.maxSpeed -> profile.maxSpeed + (base - profile.maxSpeed) * 0.92
                                else -> profile.maxSpeed
                            }
                        }
                        BurnMode.FIXED -> profile.speedAfterIgnition(ignitionSpeed, motorTicks)
                    }
                    if (motorTicks == profile.thrustDurationTicks) {
                        phase = GuidedPropulsionPhase.FUEL_OUT
                    }
                    speed
                }
            }
            GuidedPropulsionPhase.FUEL_OUT -> {
                when {
                    profile.hasGlide && relativeSpeed > 0.0 -> {
                        speed = profile.glideSpeed(relativeSpeed)
                        speed
                    }
                    burnMode == BurnMode.FIXED && relativeSpeed > 0.0 -> {
                        speed = profile.coastSpeed(relativeSpeed)
                        speed
                    }
                    else -> null
                }
            }
        }
    }

    private fun completeRocketMovement(relativeSpeed: Double): Double? {
        val current = relativeSpeed.takeIf { it > 0.0 } ?: speed
        return when (phase) {
            GuidedPropulsionPhase.EJECTION -> {
                phase = GuidedPropulsionPhase.THRUST
                completeRocketMovement(relativeSpeed)
            }
            GuidedPropulsionPhase.THRUST -> {
                motorTicks++
                speed = profile.rocketSpeed(current, motorTicks)
                if (motorTicks >= profile.rocketBurnTicks) {
                    phase = GuidedPropulsionPhase.FUEL_OUT
                }
                speed
            }
            GuidedPropulsionPhase.FUEL_OUT -> {
                speed = profile.rocketSpeed(current, AFTER_BURNOUT_TICK)
                speed
            }
        }
    }

    fun writeTo(tag: CompoundTag) {
        tag.putInt("GuidedPropulsionVersion", 2)
        tag.putBoolean("GuidedPropulsionEnabled", true)
        tag.putByte("GuidedPropulsionPhase", phase.code)
        tag.putDouble("GuidedPropulsionSpeed", speed)
        tag.putInt("GuidedPropulsionElapsed", motorTicks)
        tag.putInt("GuidedPropulsionEjectionElapsed", ejectionTicks)
        tag.putDouble("GuidedPropulsionIgnitionSpeed", ignitionSpeed)
        tag.putString("GuidedPropulsionBurnMode", burnMode.name)
        tag.put("GuidedPropulsionFrozenProfile", profile.toTag())
    }

    enum class BurnMode {
        DERIVED,
        LEGACY_AUTHORED,
        FIXED
    }

    companion object {
        private const val AFTER_BURNOUT_TICK: Int = 1_000_000

        @JvmStatic
        fun launch(profile: GuidedPropulsionProfile): GuidedPropulsionState {
            require(profile.isValid())
            return if (profile.rocketMotor != null) {
                GuidedPropulsionState(
                    profile,
                    GuidedPropulsionPhase.THRUST,
                    profile.launchSpeed(),
                    profile.ignitionDelayTicks,
                    0,
                    profile.launchSpeed(),
                    BurnMode.DERIVED
                )
            } else {
                val mode = if (profile.accelerationPerTick > 0.0) BurnMode.FIXED else BurnMode.DERIVED
                GuidedPropulsionState(
                    profile,
                    GuidedPropulsionPhase.EJECTION,
                    profile.launchSpeed(),
                    0,
                    0,
                    0.0,
                    mode
                )
            }
        }

        @JvmStatic
        fun restore(tag: CompoundTag, legacyProfile: GuidedPropulsionProfile): GuidedPropulsionState? {
            if (!tag.getBoolean("GuidedPropulsionEnabled") ||
                !tag.contains("GuidedPropulsionPhase", 1) ||
                !tag.contains("GuidedPropulsionSpeed", 6) ||
                !tag.contains("GuidedPropulsionElapsed", 3)
            ) {
                return null
            }

            val code = tag.getByte("GuidedPropulsionPhase")
            val phase = GuidedPropulsionPhase.entries.firstOrNull { it.code == code } ?: return null
            val speed = tag.getDouble("GuidedPropulsionSpeed")
            val elapsed = tag.getInt("GuidedPropulsionElapsed")
            val versioned = tag.contains("GuidedPropulsionVersion")
            if (versioned && (!tag.contains("GuidedPropulsionVersion", 3) || tag.getInt("GuidedPropulsionVersion") != 2)) {
                return null
            }

            val profile = if (versioned) {
                if (!tag.contains("GuidedPropulsionFrozenProfile", 10)) {
                    return null
                }
                GuidedPropulsionProfile.fromTag(tag.getCompound("GuidedPropulsionFrozenProfile")) ?: return null
            } else {
                legacyProfile
            }

            if (!profile.isValid() ||
                !speed.isFinite() ||
                speed < 0.0 ||
                speed > GuidedPropulsionProfile.MAX_SPEED_BLOCKS_PER_TICK ||
                elapsed !in 0..profile.thrustDurationTicks
            ) {
                return null
            }

            if (!versioned) {
                return if (phase != GuidedPropulsionPhase.EJECTION &&
                    speed >= profile.initialSpeed &&
                    speed <= profile.maxSpeed
                ) {
                    GuidedPropulsionState(
                        profile,
                        phase,
                        speed,
                        profile.ignitionDelayTicks,
                        elapsed,
                        profile.initialSpeed,
                        BurnMode.LEGACY_AUTHORED
                    )
                } else {
                    null
                }
            }

            if (!tag.contains("GuidedPropulsionEjectionElapsed", 3) ||
                !tag.contains("GuidedPropulsionIgnitionSpeed", 6) ||
                !tag.contains("GuidedPropulsionBurnMode", 8)
            ) {
                return null
            }

            val ejectionElapsed = tag.getInt("GuidedPropulsionEjectionElapsed")
            val ignitionSpeed = tag.getDouble("GuidedPropulsionIgnitionSpeed")
            val burnModeName = tag.getString("GuidedPropulsionBurnMode")
            val burnMode = BurnMode.entries.firstOrNull { it.name == burnModeName } ?: return null

            if (ejectionElapsed !in 0..profile.ignitionDelayTicks ||
                !ignitionSpeed.isFinite() ||
                ignitionSpeed < 0.0 ||
                ignitionSpeed > GuidedPropulsionProfile.MAX_SPEED_BLOCKS_PER_TICK
            ) {
                return null
            }

            if (phase == GuidedPropulsionPhase.EJECTION) {
                if (ejectionElapsed >= profile.ignitionDelayTicks ||
                    elapsed != 0 ||
                    ignitionSpeed != 0.0 ||
                    (burnMode != BurnMode.DERIVED && burnMode != BurnMode.FIXED)
                ) {
                    return null
                }
            } else if (ejectionElapsed != profile.ignitionDelayTicks || ignitionSpeed <= 0.0) {
                return null
            }

            if (phase == GuidedPropulsionPhase.THRUST && elapsed >= profile.thrustDurationTicks) {
                return null
            }

            return GuidedPropulsionState(profile, phase, speed, ejectionElapsed, elapsed, ignitionSpeed, burnMode)
        }
    }
}
