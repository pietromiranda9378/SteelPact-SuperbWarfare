package com.atsuishio.superbwarfare.data.vehicle.subdata

import com.atsuishio.superbwarfare.serialization.kserializer.SerializedVec3
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
class VehicleAgs30PitchFrame {
    @SerialName("Schema")
    var schema: String = SCHEMA

    @SerialName("Parent")
    var parent: VehicleAgs30PitchParent? = VehicleAgs30PitchParent.TURRET

    @SerialName("Pivot")
    var pivot: SerializedVec3? = null

    @SerialName("MuzzleAttachment")
    var muzzleAttachment: String? = null

    @SerialName("WeaponId")
    var weaponId: String = WEAPON_ID

    fun hasTypedIdentity(): Boolean {
        val authoredPivot = pivot ?: return false
        return schema == SCHEMA &&
            parent === VehicleAgs30PitchParent.TURRET &&
            weaponId == WEAPON_ID &&
            !muzzleAttachment.isNullOrBlank() &&
            authoredPivot.x.isFinite() &&
            authoredPivot.y.isFinite() &&
            authoredPivot.z.isFinite()
    }

    companion object {
        const val SCHEMA = "berts_vehicle_pack:ags30_pitch/v1"
        const val NATIVE_FRAME = "Ags30Pitch"
        const val WEAPON_ID = "GrenadeLauncher"
    }
}
