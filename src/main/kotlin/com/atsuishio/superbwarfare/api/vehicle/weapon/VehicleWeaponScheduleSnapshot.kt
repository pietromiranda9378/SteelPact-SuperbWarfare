package com.atsuishio.superbwarfare.api.vehicle.weapon

import net.minecraft.resources.ResourceLocation

data class VehicleWeaponScheduleSnapshot(
    val profileId: ResourceLocation,
    val seatIndex: Int,
    val weaponIndex: Int,
    val triggerHeld: Boolean,
    val visualStage: Int,
    val currentRpm: Int,
    val maxRpm: Int,
    val shotCredits: Double,
    val heatFraction: Double,
    val overheatTicks: Int,
    val acceptedSequence: Long,
    val lastDecision: String,
)
