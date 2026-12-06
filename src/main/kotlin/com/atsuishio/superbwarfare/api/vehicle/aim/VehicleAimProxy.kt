package com.atsuishio.superbwarfare.api.vehicle.aim

import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3

class VehicleAimProxySlot(
    val seatIndex: Int,
    val weaponIndex: Int
)

data class VehicleAimProxy @JvmOverloads constructor(
    val operator: Player,
    val seatIndex: Int,
    val weaponIndex: Int,
    val direction: Vec3,
    val sightOrigin: Vec3? = null
)
