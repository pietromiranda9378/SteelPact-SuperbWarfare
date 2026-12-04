package com.atsuishio.superbwarfare.api.vehicle.weapon

import net.minecraft.resources.ResourceLocation
import kotlin.math.max

data class VehicleWeaponScheduleProfile @JvmOverloads constructor(
    val id: ResourceLocation,
    val bulletRpm: Int,
    val eventRpm: Int,
    val projectilesPerEvent: Int,
    val soundIntervalProjectiles: Int,
    val heatPolicy: VehicleWeaponHeatPolicy? = null,
    val repeatWhileHeld: Boolean = true,
    val preserveAcceptedCadenceAcrossPresses: Boolean = false,
    val releaseGraceTicks: Int = 4,
    val maxCatchUpEvents: Int = 2,
    val halfHeatPitch: Float = 0.84F,
    val threeQuarterHeatPitch: Float = 0.68F,
    val nineTenthsHeatPitch: Float = 0.5F,
    val emitNativeSound: Boolean = true,
    val roundWeight: Int = 1,
    val spinUpTicks: Int = 0,
) {
    val roundsPerEvent: Int
        get() = projectilesPerEvent * roundWeight

    init {
        require(bulletRpm > 0) { "bulletRpm must be positive" }
        require(eventRpm > 0) { "eventRpm must be positive" }
        require(projectilesPerEvent > 0) { "projectilesPerEvent must be positive" }
        require(soundIntervalProjectiles > 0) { "soundIntervalProjectiles must be positive" }
        require(releaseGraceTicks >= 0) { "releaseGraceTicks cannot be negative" }
        require(maxCatchUpEvents > 0) { "maxCatchUpEvents must be positive" }
        require(roundWeight in 1..2) { "roundWeight out of range" }
        require(spinUpTicks >= 0) { "spinUpTicks cannot be negative" }
    }

    fun consolidated(weight: Int): VehicleWeaponScheduleProfile {
        val span = weight.coerceIn(1, AircraftRoundConsolidation.WEIGHT)
        if (span == 1 || roundWeight != 1) return this
        val rate = AircraftRoundConsolidation.eventRpm(eventRpm, span)
        return copy(
            eventRpm = rate,
            maxCatchUpEvents = max((maxCatchUpEvents + span - 1) / span, max(((rate.toLong() + 1199L) / 1200L).toInt(), 1)),
            roundWeight = span
        )
    }

    fun soundPitch(heatFraction: Double): Float {
        return when {
            heatFraction >= 0.9 -> nineTenthsHeatPitch
            heatFraction >= 0.75 -> threeQuarterHeatPitch
            heatFraction >= 0.5 -> halfHeatPitch
            else -> 1.0F
        }
    }

    companion object {
        fun fixedWindow(
            id: ResourceLocation,
            bulletRpm: Int,
            eventRpm: Int,
            projectilesPerEvent: Int,
            soundIntervalProjectiles: Int,
            overheatProjectiles: Int,
            overheatWindowTicks: Int,
            cooldownTicks: Int,
            emitNativeSound: Boolean,
        ): VehicleWeaponScheduleProfile {
            return VehicleWeaponScheduleProfile(
                id = id,
                bulletRpm = bulletRpm,
                eventRpm = eventRpm,
                projectilesPerEvent = projectilesPerEvent,
                soundIntervalProjectiles = soundIntervalProjectiles,
                heatPolicy = VehicleWeaponHeatPolicy(overheatProjectiles, overheatWindowTicks, cooldownTicks),
                emitNativeSound = emitNativeSound
            )
        }
    }
}
