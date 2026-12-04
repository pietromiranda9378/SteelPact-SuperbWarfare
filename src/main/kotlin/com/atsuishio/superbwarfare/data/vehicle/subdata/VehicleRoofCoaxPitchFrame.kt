package com.atsuishio.superbwarfare.data.vehicle.subdata

import com.atsuishio.superbwarfare.serialization.kserializer.SerializedVec3
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
class VehicleRoofCoaxPitchFrame {
    @SerialName("Schema")
    var schema: String = SCHEMA

    @SerialName("Parent")
    var parent: VehicleRoofCoaxPitchParent? = VehicleRoofCoaxPitchParent.TURRET

    @SerialName("Pivot")
    var pivot: SerializedVec3? = null

    @SerialName("MuzzleAttachment")
    var muzzleAttachment: String? = null

    fun hasTypedIdentity(): Boolean {
        val authoredPivot = pivot ?: return false
        return schema == SCHEMA &&
            parent === VehicleRoofCoaxPitchParent.TURRET &&
            !muzzleAttachment.isNullOrBlank() &&
            authoredPivot.x.isFinite() &&
            authoredPivot.y.isFinite() &&
            authoredPivot.z.isFinite()
    }

    companion object {
        const val SCHEMA = "berts_vehicle_pack:roof_coax_pitch/v1"
        const val NATIVE_FRAME = "RoofCoaxPitch"
    }
}
