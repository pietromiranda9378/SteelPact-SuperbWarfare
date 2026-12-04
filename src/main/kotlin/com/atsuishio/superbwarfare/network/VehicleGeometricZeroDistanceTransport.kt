package com.atsuishio.superbwarfare.network

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimMode
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfile
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleFcsZeroState
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleFcsZeroStatus
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleLaserRangefinder
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.receive.VehicleGeometricZeroDistanceAckMessage
import com.atsuishio.superbwarfare.network.message.send.SetVehicleGeometricZeroDistanceMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.network.Connection
import net.minecraft.server.level.ServerPlayer
import java.util.WeakHashMap
import kotlin.math.abs

object VehicleGeometricZeroDistanceTransport {
    const val MAX_SEAT_INDEX = 2047
    const val MAX_FCS_ZERO_RANGE_BLOCKS = 8192.0
    const val MAX_FCS_ZERO_ELEVATION_DEGREES = 180.0

    private val lastAcceptedSequence = WeakHashMap<Connection, Long>()
    private val pending = WeakHashMap<Connection, Long>()

    @Synchronized
    @JvmStatic
    fun admit(player: ServerPlayer, message: SetVehicleGeometricZeroDistanceMessage): Boolean {
        val requestedDistance = message.requestedDistanceBlocks
        if (!player.isAlive || player.isSpectator || player.isRemoved) return false
        if (message.vehicleId < 0 ||
            message.seatIndex !in 0..MAX_SEAT_INDEX ||
            message.selectedWeaponIndex < 0 ||
            message.requestSequence <= 0L
        ) {
            return false
        }
        if (requestedDistance != null && !VehicleAimProfile.isSupportedGeometricZeroDistance(requestedDistance)) {
            return false
        }

        val vehicle = player.vehicle as? VehicleEntity ?: return false
        if (vehicle.id != message.vehicleId ||
            vehicle.uuid != message.vehicleUuid ||
            vehicle.level() !== player.level() ||
            vehicle.level().dimension().location() != message.dimension ||
            vehicle.isRemoved ||
            vehicle.isWreck
        ) {
            return false
        }

        if (vehicle.getSeatIndex(player) != message.seatIndex ||
            vehicle.getNthEntity(message.seatIndex) !== player ||
            vehicle.turretControllerIndex != message.seatIndex ||
            vehicle.getNthEntity(vehicle.turretControllerIndex) !== player
        ) {
            return false
        }

        val selectedWeaponIndex = vehicle.getSelectedWeapon(message.seatIndex)
        if (selectedWeaponIndex != message.selectedWeaponIndex || vehicle.resolveVehicleFlightStrategy() != null) {
            return false
        }

        val profile = vehicle.resolveVehicleAimProfile(message.seatIndex, selectedWeaponIndex)
        if (profile == null ||
            profile.channel != VehicleAimChannel.TURRET ||
            profile.defaultMode != VehicleAimMode.PLAYER_LOOK_AIM
        ) {
            return false
        }

        val hasFcs = VehicleLaserRangefinder.enabled(vehicle, message.seatIndex, selectedWeaponIndex)
        if ((hasFcs && requestedDistance != null) || (!hasFcs && requestedDistance == null)) {
            return false
        }

        val connection = player.connection.connection
        val previous = lastAcceptedSequence[connection]
        if (previous != null && message.requestSequence <= previous) {
            return false
        }
        if (pending.containsKey(connection)) {
            return false
        }

        if (hasFcs) {
            lastAcceptedSequence[connection] = message.requestSequence
            pending[connection] = message.requestSequence
            vehicle.requestVehicleFcsZeroAsync(player, message.requestSequence).whenComplete { result, error ->
                player.server.execute {
                    synchronized(this) {
                        pending.remove(connection)
                    }
                    if (player.connection.connection === connection) {
                        val completed = if (error == null && result != null) {
                            result
                        } else {
                            VehicleFcsZeroState.inactive(
                                vehicle.uuid,
                                0L,
                                0L,
                                vehicle.level().gameTime,
                                message.requestSequence,
                            )
                        }
                        fcsAcknowledgement(player, vehicle, message, completed)?.let {
                            MinecraftUtil.sendPacketTo(player, it)
                        }
                    }
                }
            }
            return true
        }

        if (requestedDistance != null) {
            if (!vehicle.setVehicleGeometricZeroDistance(player, requestedDistance)) {
                return false
            }
            val acknowledgement = manualAcknowledgement(player, vehicle, message, requestedDistance)
            lastAcceptedSequence[connection] = message.requestSequence
            MinecraftUtil.sendPacketTo(player, acknowledgement)
            return true
        }

        return false
    }

    private fun manualAcknowledgement(
        player: ServerPlayer,
        vehicle: VehicleEntity,
        message: SetVehicleGeometricZeroDistanceMessage,
        distance: Int,
    ): VehicleGeometricZeroDistanceAckMessage {
        return VehicleGeometricZeroDistanceAckMessage(
            vehicleId = vehicle.id,
            vehicleUuid = vehicle.uuid,
            dimension = vehicle.level().dimension().location(),
            operatorUuid = player.uuid,
            seatIndex = message.seatIndex,
            selectedWeaponIndex = message.selectedWeaponIndex,
            requestSequence = message.requestSequence,
            revision = 0L,
            contextEpoch = 0L,
            authoritativeServerTick = vehicle.level().gameTime,
            status = VehicleGeometricZeroWireStatus.MANUAL,
            distanceBlocks = distance,
            measuredRangeBlocks = null,
            elevationOffsetDegrees = null,
            sourceTransformSequence = -1,
            sourceTransformServerTick = -1L,
        )
    }

    private fun fcsAcknowledgement(
        player: ServerPlayer,
        vehicle: VehicleEntity,
        message: SetVehicleGeometricZeroDistanceMessage,
        state: VehicleFcsZeroState,
    ): VehicleGeometricZeroDistanceAckMessage? {
        if (state.vehicleUuid != vehicle.uuid ||
            state.requestSequence != message.requestSequence ||
            (state.operatorUuid != null && state.operatorUuid != player.uuid) ||
            (state.seatIndex >= 0 && state.seatIndex != message.seatIndex) ||
            (state.selectedWeaponIndex >= 0 && state.selectedWeaponIndex != message.selectedWeaponIndex) ||
            !wireSafe(state)
        ) {
            return null
        }

        val operatorUuid = state.operatorUuid ?: player.uuid
        val seatIndex = if (state.seatIndex >= 0) state.seatIndex else message.seatIndex
        val selectedWeaponIndex = if (state.selectedWeaponIndex >= 0) state.selectedWeaponIndex else message.selectedWeaponIndex

        return VehicleGeometricZeroDistanceAckMessage(
            vehicleId = vehicle.id,
            vehicleUuid = vehicle.uuid,
            dimension = vehicle.level().dimension().location(),
            operatorUuid = operatorUuid,
            seatIndex = seatIndex,
            selectedWeaponIndex = selectedWeaponIndex,
            requestSequence = state.requestSequence,
            revision = state.revision,
            contextEpoch = state.contextEpoch,
            authoritativeServerTick = state.authoritativeServerTick,
            status = wireStatus(state.status),
            distanceBlocks = null,
            measuredRangeBlocks = state.measuredRangeBlocks,
            elevationOffsetDegrees = state.elevationOffsetDegrees,
            sourceTransformSequence = state.sourceTransformSequence,
            sourceTransformServerTick = state.sourceTransformServerTick,
        )
    }

    private fun wireStatus(status: VehicleFcsZeroStatus): VehicleGeometricZeroWireStatus {
        return when (status) {
            VehicleFcsZeroStatus.INACTIVE -> VehicleGeometricZeroWireStatus.INACTIVE
            VehicleFcsZeroStatus.UNSUPPORTED -> VehicleGeometricZeroWireStatus.UNSUPPORTED
            VehicleFcsZeroStatus.NO_BLOCK_HIT -> VehicleGeometricZeroWireStatus.NO_BLOCK_HIT
            VehicleFcsZeroStatus.NO_SOLUTION -> VehicleGeometricZeroWireStatus.NO_SOLUTION
            VehicleFcsZeroStatus.SOLUTION -> VehicleGeometricZeroWireStatus.SOLUTION
        }
    }

    private fun wireSafe(state: VehicleFcsZeroState): Boolean {
        if (state.requestSequence <= 0L ||
            state.revision < 0L ||
            state.contextEpoch < 0L ||
            state.authoritativeServerTick < 0L ||
            state.sourceTransformServerTick < -1L
        ) {
            return false
        }

        val range = state.measuredRangeBlocks
        if (range != null && (!range.isFinite() || range < 0.0 || range > MAX_FCS_ZERO_RANGE_BLOCKS)) {
            return false
        }

        val elevation = state.elevationOffsetDegrees
        if (elevation != null && (!elevation.isFinite() || abs(elevation) > MAX_FCS_ZERO_ELEVATION_DEGREES)) {
            return false
        }

        return when (state.status) {
            VehicleFcsZeroStatus.INACTIVE, VehicleFcsZeroStatus.NO_BLOCK_HIT -> range == null && elevation == null
            VehicleFcsZeroStatus.UNSUPPORTED -> elevation == null
            VehicleFcsZeroStatus.NO_SOLUTION -> range != null && elevation == null
            VehicleFcsZeroStatus.SOLUTION -> range != null && elevation != null
        }
    }
}
