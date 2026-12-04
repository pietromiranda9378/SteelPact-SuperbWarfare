package com.atsuishio.superbwarfare.api.vehicle.camera

import kotlinx.serialization.Serializable

@Serializable
enum class VehicleCameraMode {
    PLAYER_LOOK_AIM,
    FIXED_ATTACHMENT,
    AIRCRAFT_FREELOOK
}
