package com.atsuishio.superbwarfare.data.vehicle.subdata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
class AircraftDamageLayout {
    @SerialName("Surfaces")
    var surfaces: List<AircraftDamageSurface> = emptyList()

    @SerialName("Engines")
    var engines: List<AircraftDamageEngine> = emptyList()

    @SerialName("Bomber")
    var bomber: Boolean = false

    @SerialName("Coaxial")
    var coaxial: Boolean = false

    @SerialName("FuselageParts")
    var fuselageParts: Map<String, Int> = emptyMap()
}
