package com.atsuishio.superbwarfare.data.vehicle.subdata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
class AircraftSurfaceModuleInfo {
    @SerialName("Id")
    var id: String = ""

    @SerialName("MaxHealthFraction")
    var maxHealthFraction: Double = 0.0

    @SerialName("Hitboxes")
    var hitboxes: List<AircraftSurfaceBox> = emptyList()
}
