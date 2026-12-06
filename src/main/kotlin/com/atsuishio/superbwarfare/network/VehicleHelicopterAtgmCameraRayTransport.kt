package com.atsuishio.superbwarfare.network

import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponGuidance
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.send.VehicleHelicopterAtgmCameraRayMessage
import net.minecraft.network.Connection
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.phys.Vec3
import java.util.UUID
import java.util.WeakHashMap

data class VehicleHelicopterAtgmCameraRayState(
    val connection: Connection,
    val controllerUuid: UUID,
    val vehicleId: Int,
    val vehicleUuid: UUID,
    val dimension: ResourceLocation,
    val seatIndex: Int,
    val contextEpoch: Long,
    val sequence: Long,
    val clientTick: Long,
    val receivedServerTick: Long,
    val origin: Vec3,
    val direction: Vec3,
)

object VehicleHelicopterAtgmCameraRayTransport {
    const val MAX_CONTEXT_INDEX = 2047
    const val MAX_ORIGIN_DISTANCE_BLOCKS = 64.0
    const val MAX_SAMPLE_AGE_TICKS = 4L
    private const val MIN_DIRECTION_LENGTH_SQUARED = 0.9025
    private const val MAX_DIRECTION_LENGTH_SQUARED = 1.1025

    private val admissions = WeakHashMap<Connection, Admission>()

    @Synchronized
    @JvmStatic
    fun admit(player: ServerPlayer, message: VehicleHelicopterAtgmCameraRayMessage): Boolean {
        if (player.uuid != message.playerUuid || !player.isAlive || player.isSpectator) {
            return false
        }
        if (message.vehicleId < 0 ||
            message.seatIndex !in 0..MAX_CONTEXT_INDEX ||
            message.contextEpoch < 0L ||
            message.sequence < 0L ||
            message.clientTick < 0L
        ) {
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
            (!vehicle.hasAtgmCapableSeat(message.seatIndex) && !vehicle.streamsPilotTurretAim(message.seatIndex))
        ) {
            return false
        }

        val origin = Vec3(message.origin.x.toDouble(), message.origin.y.toDouble(), message.origin.z.toDouble())
        val direction = Vec3(message.direction.x.toDouble(), message.direction.y.toDouble(), message.direction.z.toDouble())
        if (!origin.isFinite() || !direction.isFinite()) {
            return false
        }

        val directionLengthSquared = direction.lengthSqr()
        if (directionLengthSquared !in MIN_DIRECTION_LENGTH_SQUARED..MAX_DIRECTION_LENGTH_SQUARED) {
            return false
        }
        if (origin.distanceToSqr(vehicle.position()) > MAX_ORIGIN_DISTANCE_BLOCKS * MAX_ORIGIN_DISTANCE_BLOCKS) {
            return false
        }

        val connection = player.connection.connection
        val key = StreamKey(
            playerUuid = player.uuid,
            vehicleId = vehicle.id,
            vehicleUuid = vehicle.uuid,
            dimension = message.dimension,
            seatIndex = message.seatIndex,
        )
        val admission = admissions.getOrPut(connection) { Admission() }
        if (message.sequence <= admission.lastSequence || message.clientTick <= admission.lastClientTick) {
            return false
        }
        if (message.contextEpoch < admission.lastContextEpoch) {
            return false
        }
        if (admission.stream != null && admission.stream != key && message.contextEpoch <= admission.lastContextEpoch) {
            return false
        }

        admission.lastSequence = message.sequence
        admission.lastClientTick = message.clientTick
        admission.lastContextEpoch = message.contextEpoch
        admission.stream = key

        vehicle.acceptHelicopterAtgmCameraRay(
            VehicleHelicopterAtgmCameraRayState(
                connection = connection,
                controllerUuid = player.uuid,
                vehicleId = vehicle.id,
                vehicleUuid = vehicle.uuid,
                dimension = message.dimension,
                seatIndex = message.seatIndex,
                contextEpoch = message.contextEpoch,
                sequence = message.sequence,
                clientTick = message.clientTick,
                receivedServerTick = vehicle.level().gameTime,
                origin = origin,
                direction = direction.normalize(),
            )
        )
        return true
    }

    private fun VehicleEntity.hasAtgmCapableSeat(seatIndex: Int): Boolean {
        if (getSeat(seatIndex) == null) return false
        return getWeaponIds(seatIndex).any { weaponName ->
            getGunData(weaponName)?.let { VehicleWeaponGuidance.isAtgm(it) } == true
        }
    }

    @JvmStatic
    fun isFresh(state: VehicleHelicopterAtgmCameraRayState, serverTick: Long): Boolean {
        return (serverTick - state.receivedServerTick) in 0L..MAX_SAMPLE_AGE_TICKS
    }

    private fun Vec3.isFinite(): Boolean {
        return x.isFinite() && y.isFinite() && z.isFinite()
    }

    private data class StreamKey(
        val playerUuid: UUID,
        val vehicleId: Int,
        val vehicleUuid: UUID,
        val dimension: ResourceLocation,
        val seatIndex: Int,
    )

    private data class Admission(
        var lastSequence: Long = -1L,
        var lastClientTick: Long = -1L,
        var lastContextEpoch: Long = -1L,
        var stream: StreamKey? = null,
    )
}
