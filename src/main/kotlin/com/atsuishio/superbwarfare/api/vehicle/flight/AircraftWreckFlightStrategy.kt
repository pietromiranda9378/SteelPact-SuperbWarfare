package com.atsuishio.superbwarfare.api.vehicle.flight

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import kotlin.math.sin
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3

class AircraftWreckFlightStrategy : VehicleFlightStrategy {
    private var ticks = 0
    private var initialPitch = 0.0
    private var initialRoll = 0.0

    override fun onActivated(vehicle: VehicleEntity) {
        ticks = 0
    }

    override fun tickServer(vehicle: VehicleEntity, input: VehicleFlightInputContext): VehicleFlightTickResult {
        if (ticks == 0) {
            initialPitch = input.bodyPitchDegrees
            initialRoll = input.bodyRollDegrees
        }

        val fixedWing = vehicle.resolveVehicleFlightStrategy() as? FixedWingFlightStrategy
        val gravity = gravityPerTick(fixedWing?.handling?.gravityMps2, input.gravityPerTick)
        val effectiveGravity = if (AircraftWreckBreakup.mask(vehicle) != 0) gravity.coerceAtLeast(0.024516625) else gravity

        AircraftFuselageWreck.step(vehicle, input, effectiveGravity)?.let { return it }

        return step(
            input = input.copy(gravityPerTick = effectiveGravity),
            ticks = ticks++,
            direction = if ((vehicle.uuid.leastSignificantBits and 1L) == 0L) 1 else -1,
            impacted = vehicle.sympatheticDetonated,
            initialPitch = initialPitch,
            initialRoll = initialRoll,
            seed = vehicle.uuid.leastSignificantBits,
            detachedWings = AircraftWreckBreakup.mask(vehicle),
            slideOnGround = AircraftFuselageWreck.fragmented(vehicle)
        )
    }

    companion object {
        internal const val MOMENTUM_RETENTION = 0.9995

        internal fun gravityPerTick(fixedWingGravityMps2: Double?, legacyPerTick: Double): Double {
            return (fixedWingGravityMps2?.div(400.0) ?: legacyPerTick).coerceAtLeast(0.0)
        }

        private fun smooth(value: Double): Double {
            val t = value.coerceIn(0.0, 1.0)
            return t * t * (3.0 - 2.0 * t)
        }

        internal fun noseDownIntensity(pitchDegrees: Double): Double {
            return if (pitchDegrees.isFinite()) smooth((Mth.wrapDegrees(pitchDegrees) - 15.0) / 60.0) else 0.0
        }

        internal fun step(
            input: VehicleFlightInputContext,
            ticks: Int,
            direction: Int,
            impacted: Boolean,
            initialPitch: Double = input.bodyPitchDegrees,
            initialRoll: Double = input.bodyRollDegrees,
            seed: Long = 0L,
            detachedWings: Int = 0,
            slideOnGround: Boolean = false
        ): VehicleFlightTickResult {
            val grounded = !input.inFluid && (impacted || (input.onGround && input.wreck))
            val horizontalRetention = when {
                input.inFluid -> 0.92
                detachedWings == 3 -> 0.99
                detachedWings != 0 -> 0.992
                else -> MOMENTUM_RETENTION
            }
            val verticalRetention = if (input.inFluid) 0.92 else MOMENTUM_RETENTION

            val motion = if (grounded) {
                if (slideOnGround) {
                    AircraftFuselageWreck.hullMotion(input.previousMotion, resting = true, inFluid = false, gravity = input.gravityPerTick)
                } else {
                    Vec3.ZERO
                }
            } else {
                Vec3(
                    input.previousMotion.x * horizontalRetention,
                    input.previousMotion.y * verticalRetention - input.gravityPerTick.coerceAtLeast(if (input.inFluid) 0.018 else 0.0),
                    input.previousMotion.z * horizontalRetention
                )
            }

            val instability = smooth((ticks - if (detachedWings != 0) 3.0 else 30.0) / 45.0)
            val dive = when {
                detachedWings == 3 -> smooth((ticks - 10.0) / 65.0)
                detachedWings != 0 -> smooth((ticks - 30.0) / 85.0)
                else -> smooth((ticks - 95.0) / 85.0)
            }

            val phase = (seed and 65535L) / 65536.0 * Math.PI * 2.0
            val secondPhase = ((seed ushr 16) and 65535L) / 65536.0 * Math.PI * 2.0
            val handedness = direction.coerceIn(-1, 1)

            val spin = handedness *
                (1.2 + sin(ticks * 0.047 + phase) * 1.7 + sin(ticks * 0.083 + secondPhase) * 0.8) *
                instability *
                (1.0 - dive * 0.65)

            val wanderingPitch = 12.0 + sin(ticks * 0.043 + secondPhase) * 9.0
            val coastPitch = initialPitch + Mth.wrapDegrees(wanderingPitch - initialPitch) * instability
            val targetPitch = coastPitch + Mth.wrapDegrees(82.0 - coastPitch) * dive
            val pitch = if (grounded) {
                input.bodyPitchDegrees
            } else {
                input.bodyPitchDegrees + Mth.wrapDegrees(targetPitch - input.bodyPitchDegrees).coerceIn(-1.8, 1.8)
            }

            val wanderingRoll = initialRoll + sin(ticks * 0.039 + phase) * 60.0 + sin(ticks * 0.071 + secondPhase) * 38.0
            val flatRock = Mth.wrapDegrees(wanderingRoll - input.bodyRollDegrees).coerceIn(-3.0, 3.0) * instability
            val wingRoll = when (detachedWings) {
                1 -> 1.0
                2 -> -1.0
                else -> 0.0
            }
            val rollStep = if (wingRoll != 0.0) {
                wingRoll * (1.0 + 5.0 * smooth(ticks / 25.0)) + sin(ticks * 0.17 + phase) * 0.4
            } else {
                flatRock * (1.0 - dive) + handedness * 2.5 * dive
            }
            val roll = if (grounded) {
                input.bodyRollDegrees
            } else {
                Mth.wrapDegrees(input.bodyRollDegrees + rollStep)
            }

            return VehicleFlightTickResult(
                motion = motion,
                throttle = 0.0,
                forwardSpeed = 0.0,
                liftForce = 0.0,
                dragForce = 0.0,
                yaw = Mth.wrapDegrees(input.bodyYawDegrees + if (grounded) 0.0 else spin).toFloat(),
                pitch = pitch.toFloat(),
                roll = roll.toFloat(),
                resetControls = true
            )
        }
    }
}
