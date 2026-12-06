package com.atsuishio.superbwarfare.data.vehicle.subdata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
class PassengerWeaponStationBinding {
    @SerialName("Schema")
    var schema: String = SCHEMA

    @SerialName("Parent")
    var parent: PassengerWeaponStationParent? = PassengerWeaponStationParent.TURRET

    @SerialName("WeaponId")
    var weaponId: String = ""

    @SerialName("WeaponIds")
    var weaponIds: List<String> = emptyList()

    @SerialName("BaseYawDegrees")
    var baseYawDegrees: Float = 0.0f

    @SerialName("FireExclusions")
    var fireExclusions: List<PassengerWeaponFireExclusion> = emptyList()

    @SerialName("SlewStops")
    var slewStops: List<PassengerWeaponFireExclusion> = emptyList()

    @SerialName("WeaponKind")
    var weaponKind: PassengerWeaponStationWeaponKind? = PassengerWeaponStationWeaponKind.UNSPECIFIED

    @SerialName("CameraAttachment")
    var cameraAttachment: String? = null

    @SerialName("MuzzleAttachment")
    var muzzleAttachment: String? = null

    fun hasTypedIdentity(): Boolean {
        return schema == SCHEMA &&
            parent != null &&
            weaponId.isNotBlank() &&
            baseYawDegrees.isFinite() &&
            baseYawDegrees in -180.0f..180.0f &&
            hasValidWeaponIds() &&
            fireExclusions.size <= 8 &&
            fireExclusions.all { it.valid() } &&
            slewStops.size <= 8 &&
            slewStops.all { it.valid() } &&
            weaponKind != null &&
            weaponKind != PassengerWeaponStationWeaponKind.UNSPECIFIED
    }

    fun containsWeapon(name: String): Boolean {
        return hasTypedIdentity() && if (weaponIds.isEmpty()) name == weaponId else weaponIds.contains(name)
    }

    fun permitsFire(yawDegrees: Float, pitchDegrees: Float): Boolean {
        if (!hasTypedIdentity()) return false
        if (fireExclusions.isEmpty()) return true
        if (!yawDegrees.isFinite() || !pitchDegrees.isFinite()) return false
        return fireExclusions.none { it.contains(yawDegrees, pitchDegrees) }
    }

    fun stopSlew(previousYaw: Float, previousPitch: Float, yaw: Float, pitch: Float): FloatArray {
        if (slewStops.isEmpty() || !hasTypedIdentity()) return floatArrayOf(yaw, pitch)

        fun stopped(y: Float, p: Float): Boolean = slewStops.any { it.contains(y, p) }

        if (!stopped(yaw, pitch)) return floatArrayOf(yaw, pitch)
        if (!stopped(previousYaw, pitch)) return floatArrayOf(previousYaw, pitch)

        var candidatePitch = pitch
        repeat(slewStops.size) {
            val exclusion = slewStops.firstOrNull { it.contains(yaw, candidatePitch) }
                ?: return floatArrayOf(yaw, candidatePitch)
            val low = exclusion.pitch[0]
            val high = exclusion.pitch[1]
            candidatePitch = when {
                high <= 0.0f -> high + STOP_CLEARANCE
                low >= 0.0f -> low - STOP_CLEARANCE
                high - candidatePitch <= candidatePitch - low -> high + STOP_CLEARANCE
                else -> low - STOP_CLEARANCE
            }
        }

        return if (stopped(yaw, candidatePitch)) {
            floatArrayOf(previousYaw, previousPitch)
        } else {
            floatArrayOf(yaw, candidatePitch)
        }
    }

    private fun hasValidWeaponIds(): Boolean {
        if (weaponIds.isEmpty()) return true
        if (weaponIds.size !in 1..8 || weaponIds.first() != weaponId) return false
        for (index in weaponIds.indices) {
            val name = weaponIds[index]
            if (!WEAPON_ID.matches(name)) return false
            for (previous in 0 until index) {
                if (weaponIds[previous] == name) return false
            }
        }
        return true
    }

    companion object {
        const val SCHEMA = "berts_vehicle_pack:passenger_bed_weapon_station/v1"
        private const val STOP_CLEARANCE = 0.01f
        private val WEAPON_ID = Regex("[A-Za-z][A-Za-z0-9_.-]{0,95}")
    }
}
