package com.atsuishio.superbwarfare.data.vehicle.subdata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
class VehicleOperatorPoseInfo {
    @SerialName("LeftHandAttachment")
    var leftHandAttachment: String = ""

    @SerialName("RightHandAttachment")
    var rightHandAttachment: String = ""

    @SerialName("MaxForwardLeanDegrees")
    var maxForwardLeanDegrees: Float = 60.0f

    @SerialName("MaxBackwardLeanDegrees")
    var maxBackwardLeanDegrees: Float = 15.0f
}
