package com.atsuishio.superbwarfare.api.vehicle.aim

import kotlinx.serialization.Serializable

@Serializable
enum class VehicleAimMode {
    INACTIVE,
    PLAYER_LOOK_AIM
}

enum class VehicleAimOpticalCameraPolicy {
    WEAPON_ATTACHMENT,
    SEAT_AUTHORED,
    FOV_ONLY
}
