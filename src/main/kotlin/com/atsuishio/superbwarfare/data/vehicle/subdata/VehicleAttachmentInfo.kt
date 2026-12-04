package com.atsuishio.superbwarfare.data.vehicle.subdata

import com.atsuishio.superbwarfare.serialization.kserializer.SerializedVec3
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.minecraft.world.phys.Vec3

@Serializable
class VehicleAttachmentInfo {
    @SerialName("Parent")
    var parent: String = "Vehicle"

    @SerialName("Position")
    var position: SerializedVec3 = Vec3.ZERO

    @SerialName("RotationChannel")
    var rotationChannel: VehicleAttachmentRotationChannel? = null

    @SerialName("Direction")
    var direction: SerializedVec3 = Vec3(0.0, 0.0, 1.0)
}
