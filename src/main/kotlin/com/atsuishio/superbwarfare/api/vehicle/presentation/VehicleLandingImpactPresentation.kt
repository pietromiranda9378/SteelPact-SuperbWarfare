package com.atsuishio.superbwarfare.api.vehicle.presentation

import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftWheelContactGroup
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftWheelTouchdown
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.message.receive.ShakeClientMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundSource
import kotlin.math.roundToInt

object VehicleLandingImpactPresentation {
    internal const val IMPULSE_PHASE: Double = 1.0
    internal const val OCCUPANT_RADIUS: Double = 32.0
    internal const val MAX_PEAK_DEGREES: Double = 0.65
    private const val DEGREES_PER_BLOCK_PER_TICK: Double = 2.0
    private const val EXISTING_MOUNTED_ATTENUATION: Double = 0.1
    internal const val MAX_WHEEL_PEAK_DEGREES: Double = 3.0
    internal const val MIN_WHEEL_PEAK_DEGREES: Double = 2.0
    internal const val MAX_SMOKE_PER_CONTACT_GROUP: Int = 32

    internal fun amplitude(impactSpeedBlocksPerTick: Double): Double {
        if (impactSpeedBlocksPerTick.isInfinite() || impactSpeedBlocksPerTick.isNaN() || impactSpeedBlocksPerTick <= 0.0) {
            return 0.0
        }
        return (impactSpeedBlocksPerTick * DEGREES_PER_BLOCK_PER_TICK).coerceAtMost(MAX_PEAK_DEGREES) / 0.0017453292f
    }

    @JvmStatic
    fun onGearImpact(vehicle: VehicleEntity, impactSpeedBlocksPerTick: Double) {
        if (vehicle.level().isClientSide || vehicle.isRemoved || vehicle.isWreck) return
        val type = vehicle.vehicleType
        if (type != VehicleType.AIRPLANE && type != VehicleType.HELICOPTER) return
        val amplitude = amplitude(impactSpeedBlocksPerTick)
        if (amplitude > 0.0) {
            shakeOccupants(vehicle, amplitude)
        }
    }

    internal fun wheelAmplitude(group: AircraftWheelContactGroup, sinkSpeedBlocksPerTick: Double): Double {
        if (sinkSpeedBlocksPerTick.isInfinite() || sinkSpeedBlocksPerTick.isNaN() || sinkSpeedBlocksPerTick <= 0.0) {
            return 0.0
        }
        val groupScale = when (group) {
            AircraftWheelContactGroup.MAIN -> 1.0
            AircraftWheelContactGroup.NOSE -> 0.6
            AircraftWheelContactGroup.TAIL -> 0.5
        }
        return (MIN_WHEEL_PEAK_DEGREES + sinkSpeedBlocksPerTick * 5.0).coerceAtMost(MAX_WHEEL_PEAK_DEGREES) *
            groupScale / 0.0017453292f
    }

    internal fun wheelSmokeCount(contacts: Int, sinkSpeedBlocksPerTick: Double): Int {
        if (contacts !in 1..32 ||
            sinkSpeedBlocksPerTick.isInfinite() ||
            sinkSpeedBlocksPerTick.isNaN() ||
            sinkSpeedBlocksPerTick <= 0.0
        ) {
            return 0
        }
        val perContact = 12 + (sinkSpeedBlocksPerTick.coerceAtMost(1.0) * 8.0).toInt()
        return (contacts * perContact).coerceAtMost(MAX_SMOKE_PER_CONTACT_GROUP)
    }

    internal fun tireVolume(horizontalSpeedBlocksPerTick: Double): Float {
        if (horizontalSpeedBlocksPerTick.isInfinite() ||
            horizontalSpeedBlocksPerTick.isNaN() ||
            horizontalSpeedBlocksPerTick < 0.25
        ) {
            return 0.0f
        }
        return (0.2 + (horizontalSpeedBlocksPerTick - 0.25) * 0.35).coerceAtMost(0.95).toFloat()
    }

    @JvmStatic
    fun onWheelTouchdown(vehicle: VehicleEntity, event: AircraftWheelTouchdown) {
        val level = vehicle.level() as? ServerLevel ?: return
        if (vehicle.isRemoved || vehicle.isWreck || vehicle.vehicleType != VehicleType.AIRPLANE) return
        val amplitude = wheelAmplitude(event.group, event.sinkSpeedBlocksPerTick)
        if (amplitude <= 0.0) return
        shakeOccupants(vehicle, amplitude)

        val contacts = event.contacts
        val volume = tireVolume(vehicle.deltaMovement.horizontalDistance())
        if (volume > 0.0f) {
            val x = contacts.sumOf { it.x } / contacts.size
            val y = contacts.sumOf { it.y } / contacts.size
            val z = contacts.sumOf { it.z } / contacts.size
            val pitch = when (event.group) {
                AircraftWheelContactGroup.MAIN -> 0.95f
                AircraftWheelContactGroup.NOSE -> 1.1f
                AircraftWheelContactGroup.TAIL -> 1.16f
            }
            level.playSound(
                null,
                x,
                y,
                z,
                ModSounds.AIRCRAFT_TIRE_TOUCHDOWN.get(),
                SoundSource.NEUTRAL,
                volume,
                pitch
            )
        }

        val total = wheelSmokeCount(contacts.size, event.sinkSpeedBlocksPerTick)
        val each = total / contacts.size
        val remainder = total % contacts.size
        for (index in contacts.indices) {
            val count = each + if (index < remainder) 1 else 0
            if (count != 0) {
                val point = contacts[index]
                level.sendParticles(
                    ParticleTypes.LARGE_SMOKE,
                    point.x,
                    point.y,
                    point.z,
                    count,
                    0.12,
                    0.05,
                    0.12,
                    0.025
                )
            }
        }
    }

    private fun shakeOccupants(vehicle: VehicleEntity, amplitude: Double) {
        for (occupant in vehicle.passengers) {
            if (occupant is ServerPlayer &&
                occupant.isAlive &&
                !occupant.isSpectator &&
                occupant.vehicle === vehicle &&
                occupant.level() === vehicle.level() &&
                !VehicleScreenEffects.shields(occupant)
            ) {
                MinecraftUtil.sendPacket(
                    occupant,
                    ShakeClientMessage(
                        IMPULSE_PHASE,
                        OCCUPANT_RADIUS,
                        amplitude,
                        occupant.x,
                        occupant.y,
                        occupant.z
                    )
                )
            }
        }
    }
}
