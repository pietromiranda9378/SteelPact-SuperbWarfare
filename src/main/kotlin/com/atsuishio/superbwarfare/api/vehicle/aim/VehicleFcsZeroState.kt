package com.atsuishio.superbwarfare.api.vehicle.aim

import java.util.UUID

enum class VehicleFcsZeroStatus {
    INACTIVE,
    UNSUPPORTED,
    NO_BLOCK_HIT,
    NO_SOLUTION,
    SOLUTION
}

data class VehicleFcsZeroState(
    val vehicleUuid: UUID,
    val operatorUuid: UUID?,
    val seatIndex: Int,
    val selectedWeaponIndex: Int,
    val weaponName: String?,
    val requestSequence: Long,
    val revision: Long,
    val contextEpoch: Long,
    val authoritativeServerTick: Long,
    val status: VehicleFcsZeroStatus,
    val measuredRangeBlocks: Double?,
    val elevationOffsetDegrees: Double?,
    val sourceTransformSequence: Int,
    val sourceTransformServerTick: Long
) {
    val hasSolution: Boolean
        get() = status === VehicleFcsZeroStatus.SOLUTION &&
            measuredRangeBlocks != null && measuredRangeBlocks.isFinite() &&
            elevationOffsetDegrees != null && elevationOffsetDegrees.isFinite()

    companion object {
        fun inactive(
            vehicleUuid: UUID,
            revision: Long,
            contextEpoch: Long,
            serverTick: Long,
            requestSequence: Long = -1L
        ): VehicleFcsZeroState {
            return VehicleFcsZeroState(
                vehicleUuid = vehicleUuid,
                operatorUuid = null,
                seatIndex = -1,
                selectedWeaponIndex = -1,
                weaponName = null,
                requestSequence = requestSequence,
                revision = revision,
                contextEpoch = contextEpoch,
                authoritativeServerTick = serverTick,
                status = VehicleFcsZeroStatus.INACTIVE,
                measuredRangeBlocks = null,
                elevationOffsetDegrees = null,
                sourceTransformSequence = -1,
                sourceTransformServerTick = -1L
            )
        }
    }
}
