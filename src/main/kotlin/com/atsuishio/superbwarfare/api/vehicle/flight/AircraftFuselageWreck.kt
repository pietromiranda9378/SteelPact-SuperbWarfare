package com.atsuishio.superbwarfare.api.vehicle.flight

import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import kotlin.math.rint
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3

object AircraftFuselageWreck {
    const val LIFETIME_TICKS = 400

    internal fun bounce(incoming: Vec3, completed: Int): Vec3 {
        return if (completed == 0) {
            WreckDebrisPhysics.deflect(incoming, Vec3(0.0, 1.0, 0.0))
        } else {
            Vec3(incoming.x, 0.0, incoming.z)
        }
    }

    @JvmStatic
    fun fragmented(vehicle: VehicleEntity): Boolean {
        return vehicle.computed().aircraftTerrainContact?.wreckSections?.size == 4
    }

    fun contact(vehicle: VehicleEntity, incoming: Vec3, below: Boolean) {
        if (vehicle.level().isClientSide || !vehicle.isWreck || !fragmented(vehicle)) return

        val now = vehicle.level().gameTime
        val first = vehicle.aircraftWreckImpactTime < 0L
        val firstGround = !first && below && vehicle.aircraftLastWreckBounce == Long.MIN_VALUE

        if (firstGround) {
            vehicle.aircraftWreckImpactTime = now
            AircraftWreckBreakup.recordMomentum(vehicle, incoming)
        }

        if (!first && AircraftWreckBreakup.mask(vehicle) != 3 && AircraftDamageSections.segmented(vehicle)) {
            AircraftWreckBreakup.detach(vehicle, 3, incoming)
            AircraftDamageSections.onCrash(vehicle)
        }

        if (first) {
            vehicle.aircraftWreckImpactTime = now
            AircraftWreckBreakup.recordMomentum(vehicle, incoming)
            AircraftWreckBreakup.detach(vehicle, 3, incoming)
            AircraftDamageSections.onCrash(vehicle)
        }

        if (first ||
            firstGround ||
            (below && incoming.y < -0.02 &&
                (vehicle.aircraftLastWreckBounce == Long.MIN_VALUE || now - vehicle.aircraftLastWreckBounce >= 2L))
        ) {
            if (below) {
                vehicle.deltaMovement = bounce(incoming, vehicle.aircraftWreckBounces)
                vehicle.aircraftWreckBounces = (vehicle.aircraftWreckBounces + 1).coerceAtMost(3)
                vehicle.aircraftLastWreckBounce = now
            }
        }
    }

    internal fun hullMotion(previous: Vec3, resting: Boolean, inFluid: Boolean, gravity: Double): Vec3 {
        return when {
            inFluid -> previous.scale(0.92).add(0.0, -gravity, 0.0)
            resting -> {
                val slidden = WreckDebrisPhysics.slide(previous.scale(0.998), 0.55, gravity)
                if (slidden.horizontalDistanceSqr() < 2.5E-5) {
                    Vec3(0.0, -gravity, 0.0)
                } else {
                    slidden.add(0.0, -gravity, 0.0)
                }
            }
            else -> previous.scale(0.998).add(0.0, -gravity, 0.0)
        }
    }

    internal fun step(vehicle: VehicleEntity, input: VehicleFlightInputContext, gravity: Double): VehicleFlightTickResult? {
        if (vehicle.aircraftWreckImpactTime < 0L) return null

        val resting = vehicle.onGround() && !input.inFluid
        val motion = hullMotion(input.previousMotion, resting, input.inFluid, gravity)
        val sign = if ((vehicle.uuid.leastSignificantBits and 1L) == 0L) 1 else -1

        val box = vehicle.computed().aircraftTerrainContact?.wreckSections?.getOrNull(1)
        val size = box?.maximum?.subtract(box.minimum)
        val restingRoll = if (size != null && size.x < size.y * 0.5) 90.0 else 0.0

        fun settled(angle: Double, offset: Double = 0.0): Float {
            val target = offset + rint((angle - offset) / 180.0) * 180.0
            return Mth.wrapDegrees(angle + Mth.wrapDegrees(target - angle) * 0.16).toFloat()
        }

        return VehicleFlightTickResult(
            motion = motion,
            throttle = 0.0,
            forwardSpeed = 0.0,
            liftForce = 0.0,
            dragForce = 0.0,
            yaw = Mth.wrapDegrees(input.bodyYawDegrees + if (resting) 0.0 else sign * 0.6).toFloat(),
            pitch = if (resting) settled(input.bodyPitchDegrees) else Mth.wrapDegrees(input.bodyPitchDegrees + 0.7).toFloat(),
            roll = if (resting) settled(input.bodyRollDegrees, restingRoll) else Mth.wrapDegrees(input.bodyRollDegrees + sign * 1.0).toFloat(),
            resetControls = true
        )
    }
}
