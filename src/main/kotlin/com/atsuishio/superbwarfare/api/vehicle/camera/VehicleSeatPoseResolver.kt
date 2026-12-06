package com.atsuishio.superbwarfare.api.vehicle.camera

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimMode
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationFrame
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleAttachmentSnapshot
import com.atsuishio.superbwarfare.data.vehicle.subdata.CameraPos
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import java.util.LinkedHashMap
import java.util.UUID
import kotlin.math.max

internal object VehicleSeatEyeRule {
    private val LEGACY_FRAMES = setOf("VehicleFlat", "Turret", "Barrel", "WeaponStation", "WeaponStationBarrel", "Default")

    fun legacyFrameName(name: String?): String {
        return if (name != null && LEGACY_FRAMES.contains(name)) name else "Default"
    }

    fun eyeAnchor(camera: CameraPos, zooming: Boolean): String? {
        if (zooming) {
            camera.zoomEyeAttachment?.takeIf { it.isNotBlank() }?.let { return it }
        }
        return camera.eyeAttachment?.takeIf { it.isNotBlank() }
    }

    fun applies(
        vehicle: VehicleEntity,
        passenger: Entity,
        seatIndex: Int,
        selectedWeaponIndex: Int,
        zooming: Boolean
    ): Boolean {
        if (passenger !is Player || seatIndex < 0 || vehicle.resolveVehicleFlightStrategy() != null) {
            return false
        }
        val type = vehicle.vehicleType
        if (type == VehicleType.AIRPLANE || type == VehicleType.HELICOPTER || type == VehicleType.BOAT) {
            return false
        }
        val profile = vehicle.resolveVehicleAimProfile(seatIndex, selectedWeaponIndex) ?: return false
        if (profile.channel !== VehicleAimChannel.TURRET || profile.defaultMode !== VehicleAimMode.PLAYER_LOOK_AIM) {
            return false
        }
        val camera = vehicle.computed().seats().getOrNull(seatIndex)?.cameraPos ?: return false
        return eyeAnchor(camera, zooming) == null
    }

    fun resolve(
        vehicle: VehicleEntity,
        passenger: Entity,
        seatIndex: Int,
        zooming: Boolean,
        point: (String, Vec3) -> Vec3?
    ): Eye? {
        val seat = vehicle.computed().seats().getOrNull(seatIndex) ?: return null
        val camera = seat.cameraPos ?: return null
        return resolve(
            seat.transform,
            seat.position,
            camera.transform,
            camera.position,
            camera.zoomPosition,
            camera.useFixedCameraPos,
            camera.useSimulate3P,
            passenger.eyeHeight.toDouble(),
            zooming,
            vehicle is VehicleSeatPoseProvider,
            point
        )
    }

    fun resolve(
        seatTransform: String?,
        seatPosition: Vec3,
        cameraTransform: String?,
        cameraPosition: Vec3,
        zoomPosition: Vec3?,
        useFixedCameraPos: Boolean,
        useSimulate3P: Boolean,
        eyeHeight: Double,
        zooming: Boolean,
        seatPoseProvider: Boolean,
        point: (String, Vec3) -> Vec3?
    ): Eye? {
        val bodyFrame = legacyFrameName(seatTransform)
        val body = point(bodyFrame, seatPosition) ?: return null
        val cameraLocal = if (seatPoseProvider) {
            if (useFixedCameraPos) {
                if (zooming) zoomPosition ?: cameraPosition else cameraPosition
            } else {
                null
            }
        } else if (zooming && zoomPosition != null) {
            zoomPosition
        } else {
            if (useSimulate3P) {
                return null
            }
            if (useFixedCameraPos) cameraPosition else null
        }

        return if (cameraLocal != null) {
            val cameraFrame = legacyFrameName(cameraTransform)
            val eye = point(cameraFrame, cameraLocal) ?: return null
            Eye(body, eye, bodyFrame, cameraFrame)
        } else {
            Eye(body, body.add(0.0, eyeHeight, 0.0), bodyFrame, bodyFrame)
        }
    }

    class Eye(
        val body: Vec3,
        val eye: Vec3,
        val bodyFrame: String,
        val eyeFrame: String
    )
}

internal object VehicleSeatPoseResolver {
    private val heldBySlot = LinkedHashMap<HoldSlot, HeldPose>(32, 0.75f, true)
    private val safeBySlot = LinkedHashMap<HoldSlot, ChassisSafePose>(32, 0.75f, true)
    private const val MAX_HELD_POSES = 64
    private const val HOLD_TICKS = 3L
    private const val COLD_START_CLEARANCE = 0.25

    fun resolve(
        vehicle: VehicleEntity,
        passenger: Entity,
        partialTicks: Float,
        zooming: Boolean
    ): VehicleSeatPoseSnapshot? {
        val seatIndex = vehicle.getSeatIndex(passenger)
        if (seatIndex < 0) return null

        val selectedWeaponIndex = vehicle.getSelectedWeapon(seatIndex)
        val coherentClientAim = vehicle.level().isClientSide &&
            (vehicle.resolveVehicleFlightStrategy() == null || vehicle.isPassengerStationLocalAimController(passenger)) &&
            passenger is Player &&
            vehicle.resolveVehicleAimProfile(seatIndex, selectedWeaponIndex) != null

        if (!coherentClientAim) {
            (vehicle as? VehicleSeatPoseProvider)
                ?.createVehicleSeatPose(passenger, seatIndex, selectedWeaponIndex, partialTicks, zooming)
                ?.let { return it }
        }

        val key = if (coherentClientAim) {
            CoherentKey(
                vehicle.level(),
                vehicle.uuid,
                (passenger as Player).uuid,
                seatIndex,
                selectedWeaponIndex,
                zooming,
                vehicle.aimPresentationEpoch
            )
        } else {
            null
        }
        val safeKey = key?.let { SafeKey(it.level, it.vehicleUuid, it.passengerUuid, it.seatIndex, it.zooming) }
        if (key != null && safeKey != null) {
            invalidateMismatched(HoldSlot(passenger.uuid, zooming), key, safeKey)
        }

        val seat = vehicle.computed().seats().getOrNull(seatIndex) ?: return null
        val camera = seat.cameraPos ?: return null

        val eyeAnchor = (if (zooming) camera.zoomEyeAttachment?.takeIf { it.isNotBlank() } else null)
            ?: camera.eyeAttachment?.takeIf { it.isNotBlank() }
        if (eyeAnchor == null) {
            return if (coherentClientAim) {
                sharedSightEyeOrNull(key!!, safeKey!!, vehicle, passenger, camera, partialTicks)
                    ?: chassisSafeOrNull(safeKey, vehicle, passenger, partialTicks)
            } else {
                null
            }
        }

        val directionAnchor = (if (zooming) camera.zoomDirectionAttachment?.takeIf { it.isNotBlank() } else null)
            ?: camera.directionAttachment?.takeIf { it.isNotBlank() }
            ?: eyeAnchor

        val authoritativeFrame = if (coherentClientAim) {
            vehicle.resolveAimPresentationFrame(passenger, partialTicks)
                ?.takeIf { it.presentationEpoch == key!!.presentationEpoch }
        } else {
            null
        }

        val presentationFrame = if (coherentClientAim) {
            authoritativeFrame ?: run {
                val held = heldFrameOrNull(key, vehicle)
                val reprojected = held?.let { vehicle.reprojectAimPresentationContinuity(it, partialTicks) }
                reprojected ?: return chassisSafeOrNull(safeKey, vehicle, passenger, partialTicks)
            }
        } else {
            null
        }

        val attachments = if (coherentClientAim) {
            presentationFrame!!.attachments
        } else {
            vehicle.getVehicleAttachmentSnapshot(partialTicks)
        }

        val bodyAnchor = seat.bodyAttachment?.takeIf { it.isNotBlank() }
            ?: seat.transform?.takeIf { it.isNotBlank() }
            ?: "Vehicle"

        var bodyPosition = attachments.point(bodyAnchor, seat.position)
        if (bodyPosition == null) {
            if (coherentClientAim) {
                return chassisSafeOrNull(safeKey, vehicle, passenger, partialTicks)
            }
            val resolved = vehicle.transformPosition(
                vehicle.getTransformFromString(seat.transform, partialTicks),
                seat.position.x,
                seat.position.y,
                seat.position.z
            )
            bodyPosition = Vec3(resolved.x, resolved.y, resolved.z)
        }

        val eyeOffset = if (zooming) camera.zoomPosition ?: camera.position else camera.position
        val eyePosition = attachments.point(eyeAnchor, eyeOffset)
            ?: return if (coherentClientAim) chassisSafeOrNull(safeKey, vehicle, passenger, partialTicks) else null

        val direction = attachments.direction(directionAnchor, Vec3(0.0, 0.0, 1.0))
            ?: return if (coherentClientAim) chassisSafeOrNull(safeKey, vehicle, passenger, partialTicks) else null

        val defaultMode = camera.cameraMode
            ?: if (camera.useAircraftCamera) VehicleCameraMode.AIRCRAFT_FREELOOK else VehicleCameraMode.FIXED_ATTACHMENT
        val aimMode = camera.aimCameraMode ?: defaultMode

        val snapshot = VehicleSeatPoseSnapshot(
            seatIndex,
            selectedWeaponIndex,
            bodyAnchor,
            eyeAnchor,
            directionAnchor,
            bodyPosition,
            eyePosition,
            direction,
            defaultMode,
            aimMode
        )

        if (key != null && authoritativeFrame != null && !authoritativeFrame.continuityReprojected) {
            remember(key, authoritativeFrame, vehicle.level().gameTime)
        }
        if (safeKey != null) {
            rememberChassisSafe(safeKey, snapshot, attachments)
        }
        return snapshot
    }

    private fun sharedSightEyeOrNull(
        key: CoherentKey,
        safeKey: SafeKey,
        vehicle: VehicleEntity,
        passenger: Entity,
        camera: CameraPos,
        partialTicks: Float
    ): VehicleSeatPoseSnapshot? {
        if (!VehicleSeatEyeRule.applies(vehicle, passenger, key.seatIndex, key.selectedWeaponIndex, key.zooming)) {
            return null
        }
        val frame = vehicle.resolveAimPresentationFrame(passenger, partialTicks)
        val authoritativeFrame = frame?.takeIf { it.presentationEpoch == key.presentationEpoch }
        val presentationFrame = authoritativeFrame ?: run {
            val held = heldFrameOrNull(key, vehicle)
            held?.let { vehicle.reprojectAimPresentationContinuity(it, partialTicks) } ?: return null
        }

        val attachments = presentationFrame.attachments
        val eye = VehicleSeatEyeRule.resolve(vehicle, passenger, key.seatIndex, key.zooming) { name, local ->
            attachments.point(name, local)
        } ?: return null

        if (!eye.body.isFinite() || !eye.eye.isFinite()) {
            return null
        }

        val defaultMode = camera.cameraMode
            ?: if (camera.useAircraftCamera) VehicleCameraMode.AIRCRAFT_FREELOOK else VehicleCameraMode.FIXED_ATTACHMENT
        val aimMode = camera.aimCameraMode ?: defaultMode

        val snapshot = VehicleSeatPoseSnapshot(
            key.seatIndex,
            key.selectedWeaponIndex,
            eye.bodyFrame,
            eye.eyeFrame,
            "Vehicle",
            eye.body,
            eye.eye,
            Vec3.directionFromRotation(passenger.xRot, passenger.yRot),
            defaultMode,
            aimMode
        )

        if (authoritativeFrame != null && !authoritativeFrame.continuityReprojected) {
            remember(key, authoritativeFrame, vehicle.level().gameTime)
        }
        rememberChassisSafe(safeKey, snapshot, attachments)
        return snapshot
    }

    private fun Vec3.isFinite(): Boolean {
        return x.isFinite() && y.isFinite() && z.isFinite()
    }

    private fun invalidateMismatched(slot: HoldSlot, current: CoherentKey, safeCurrent: SafeKey) {
        val held = heldBySlot[slot]
        if (held != null && held.key != current) {
            heldBySlot.remove(slot)
        }
        val safe = safeBySlot[slot]
        if (safe != null && safe.key != safeCurrent) {
            safeBySlot.remove(slot)
        }
    }

    private fun heldFrameOrNull(key: CoherentKey?, vehicle: VehicleEntity): VehicleAimPresentationFrame? {
        if (key == null) return null
        val slot = HoldSlot(key.passengerUuid, key.zooming)
        if (vehicle.isRemoved || vehicle.isWreck) {
            invalidatePassenger(key.passengerUuid)
            return null
        }
        val held = heldBySlot[slot] ?: return null
        val now = vehicle.level().gameTime
        if (held.key == key && now - held.capturedGameTime in 0L..HOLD_TICKS) {
            return held.authoritativeFrame
        }
        heldBySlot.remove(slot)
        return null
    }

    private fun remember(key: CoherentKey, frame: VehicleAimPresentationFrame, gameTime: Long) {
        heldBySlot[HoldSlot(key.passengerUuid, key.zooming)] = HeldPose(key, frame, gameTime)
        while (heldBySlot.size > MAX_HELD_POSES) {
            val iterator = heldBySlot.entries.iterator()
            if (!iterator.hasNext()) break
            iterator.next()
            iterator.remove()
        }
    }

    private fun rememberChassisSafe(
        key: SafeKey,
        pose: VehicleSeatPoseSnapshot,
        attachments: VehicleAttachmentSnapshot
    ) {
        val chassis = attachments.transform("Vehicle") ?: return
        safeBySlot[HoldSlot(key.passengerUuid, key.zooming)] = ChassisSafePose(
            key,
            pose,
            chassis.worldToLocal(pose.bodyPosition),
            chassis.worldToLocal(pose.eyePosition),
            pose.direction?.let { chassis.worldDirectionToLocal(it) }
        )
        trimSafeCache()
    }

    private fun chassisSafeOrNull(
        key: SafeKey?,
        vehicle: VehicleEntity,
        passenger: Entity,
        partialTicks: Float
    ): VehicleSeatPoseSnapshot? {
        if (key == null || vehicle.isRemoved || vehicle.isWreck) return null
        val safe = safeBySlot[HoldSlot(key.passengerUuid, key.zooming)]
        if (safe == null || safe.key != key) {
            return coldStartChassisSafe(key, vehicle, passenger, partialTicks)
        }
        val snapshot = vehicle.resolveChassisCameraAttachmentSnapshot(passenger, partialTicks) ?: return null
        val chassis = snapshot.transform("Vehicle") ?: return null
        return VehicleSeatPoseSnapshot(
            safe.template.seatIndex,
            vehicle.getSelectedWeapon(key.seatIndex),
            safe.template.bodyAnchor,
            safe.template.eyeAnchor,
            safe.template.directionAnchor,
            chassis.localToWorld(safe.bodyLocal),
            chassis.localToWorld(safe.eyeLocal),
            safe.directionLocal?.let { chassis.localDirectionToWorld(it) },
            safe.template.defaultCameraMode,
            safe.template.aimCameraMode
        )
    }

    private fun coldStartChassisSafe(
        key: SafeKey,
        vehicle: VehicleEntity,
        passenger: Entity,
        partialTicks: Float
    ): VehicleSeatPoseSnapshot? {
        val seat = vehicle.computed().seats().getOrNull(key.seatIndex) ?: return null
        val camera = seat.cameraPos ?: return null
        val snapshot = vehicle.resolveChassisCameraAttachmentSnapshot(passenger, partialTicks) ?: return null
        val chassis = snapshot.transform("Vehicle") ?: return null
        val eyeOffset = if (key.zooming) camera.zoomPosition ?: camera.position else camera.position
        val safeEyeLocal = Vec3(
            seat.position.x + eyeOffset.x,
            max(seat.position.y + eyeOffset.y, vehicle.bbHeight.toDouble() + COLD_START_CLEARANCE),
            seat.position.z + eyeOffset.z
        )
        val safeBodyLocal = safeEyeLocal.subtract(0.0, passenger.eyeHeight.toDouble(), 0.0)
        val body = chassis.localToWorld(safeBodyLocal)
        val eye = chassis.localToWorld(safeEyeLocal)
        val direction = Vec3.directionFromRotation(passenger.xRot, passenger.yRot)
        val defaultMode = camera.cameraMode
            ?: if (camera.useAircraftCamera) VehicleCameraMode.AIRCRAFT_FREELOOK else VehicleCameraMode.FIXED_ATTACHMENT
        val aimMode = camera.aimCameraMode ?: defaultMode
        val pose = VehicleSeatPoseSnapshot(
            key.seatIndex,
            vehicle.getSelectedWeapon(key.seatIndex),
            "Vehicle",
            "Vehicle",
            "Vehicle",
            body,
            eye,
            direction,
            defaultMode,
            aimMode
        )
        rememberChassisSafe(key, pose, snapshot)
        return pose
    }

    private fun trimSafeCache() {
        while (safeBySlot.size > MAX_HELD_POSES) {
            val iterator = safeBySlot.entries.iterator()
            if (!iterator.hasNext()) break
            iterator.next()
            iterator.remove()
        }
    }

    fun invalidatePassenger(passengerUuid: UUID) {
        heldBySlot.keys.removeIf { it.passengerUuid == passengerUuid }
        safeBySlot.keys.removeIf { it.passengerUuid == passengerUuid }
    }

    fun invalidateAuthoritativePassenger(passengerUuid: UUID) {
        heldBySlot.keys.removeIf { it.passengerUuid == passengerUuid }
    }

    fun invalidateZoomPose(passengerUuid: UUID) {
        heldBySlot.keys.removeIf { it.passengerUuid == passengerUuid && it.zooming }
        safeBySlot.keys.removeIf { it.passengerUuid == passengerUuid && it.zooming }
    }

    fun invalidateVehicle(vehicleUuid: UUID) {
        heldBySlot.entries.removeIf { it.value.key.vehicleUuid == vehicleUuid }
        safeBySlot.entries.removeIf { it.value.key.vehicleUuid == vehicleUuid }
    }

    private data class ChassisSafePose(
        val key: SafeKey,
        val template: VehicleSeatPoseSnapshot,
        val bodyLocal: Vec3,
        val eyeLocal: Vec3,
        val directionLocal: Vec3?
    )

    private data class CoherentKey(
        val level: Level,
        val vehicleUuid: UUID,
        val passengerUuid: UUID,
        val seatIndex: Int,
        val selectedWeaponIndex: Int,
        val zooming: Boolean,
        val presentationEpoch: Int
    )

    private data class HeldPose(
        val key: CoherentKey,
        val authoritativeFrame: VehicleAimPresentationFrame,
        val capturedGameTime: Long
    )

    private data class HoldSlot(
        val passengerUuid: UUID,
        val zooming: Boolean
    )

    private data class SafeKey(
        val level: Level,
        val vehicleUuid: UUID,
        val passengerUuid: UUID,
        val seatIndex: Int,
        val zooming: Boolean
    )
}
