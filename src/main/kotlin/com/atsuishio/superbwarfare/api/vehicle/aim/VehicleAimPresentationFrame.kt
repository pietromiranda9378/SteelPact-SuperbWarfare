package com.atsuishio.superbwarfare.api.vehicle.aim

import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleAttachmentSnapshot
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentation
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleMuzzleFrame
import net.minecraft.world.phys.Vec3
import java.util.UUID

data class VehicleAimPresentationSample(
    val channel: VehicleAimChannel,
    val seatIndex: Int,
    val selectedWeaponIndex: Int,
    val mode: VehicleAimMode,
    val actualYaw: Float,
    val actualPitch: Float,
    val presentationServerTick: Double,
    val sourceServerTick: Double,
    val tailHeld: Boolean,
    val contextRebound: Boolean,
    val lowerSequence: Int,
    val upperSequence: Int,
    val alpha: Float,
    val lockedDiagnostic: Boolean,
    val laidRangeBlocks: Float = Float.NaN
)

data class VehicleAimPresentationFrame(
    val vehicleUuid: UUID,
    val presentationEpoch: Int,
    val channel: VehicleAimChannel,
    val seatIndex: Int,
    val selectedWeaponIndex: Int,
    val weaponName: String,
    val source: Source,
    val aim: VehicleAimPresentationSample,
    val sourceChassis: VehicleChassisPresentation,
    val presentedChassis: VehicleChassisPresentation,
    val presentedTurretYaw: Float,
    val presentedTurretPitch: Float,
    val presentedStationYaw: Float?,
    val presentedStationPitch: Float?,
    val authoritativeWorldDirection: Vec3,
    val attachments: VehicleAttachmentSnapshot,
    val muzzle: VehicleMuzzleFrame,
    val capturedClientTick: Int,
    val continuityReprojected: Boolean = false
) {
    val laidRangeBlocks: Float
        get() = aim.laidRangeBlocks

    enum class Source {
        AUTHORITATIVE_REMOTE,
        AUTHORITATIVE_LOCAL_REPROJECTED,
        AUTHORITATIVE_LEGACY_CHASSIS
    }
}
