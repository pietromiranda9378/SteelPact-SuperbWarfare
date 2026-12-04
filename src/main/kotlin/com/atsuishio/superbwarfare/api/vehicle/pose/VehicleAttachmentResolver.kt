package com.atsuishio.superbwarfare.api.vehicle.pose

import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleAgs30PitchFrame
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleRoofCoaxPitchFrame
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4d
import kotlin.math.atan2
import kotlin.math.sqrt

internal class VehicleAttachmentResolver {
    private var cachedSnapshot: VehicleAttachmentSnapshot? = null
    private var cachedTick: Int = Int.MIN_VALUE
    private var cachedPartialBits: Int = 0
    private var cachedPresentation: VehicleChassisPresentation? = null
    private var cachedDataOwner: DefaultVehicleData? = null
    private var cachedLegacyAttitudePath: Boolean = false
    private var cachedXRotOBits: Int = 0
    private var cachedXRotBits: Int = 0
    private var cachedPrevRollBits: Int = 0
    private var cachedRollBits: Int = 0
    private var cachedTurretYRotOBits: Int = 0
    private var cachedTurretYRotBits: Int = 0
    private var cachedTurretXRotOBits: Int = 0
    private var cachedTurretXRotBits: Int = 0
    private var cachedGunYRotOBits: Int = 0
    private var cachedGunYRotBits: Int = 0
    private var cachedGunXRotOBits: Int = 0
    private var cachedGunXRotBits: Int = 0
    private var graphOwner: DefaultVehicleData? = null
    private var graph: VehicleAttachmentGraph? = null
    private var localTransforms: Map<String, Matrix4d> = emptyMap()
    private var cachedChassisSnapshot: VehicleAttachmentSnapshot? = null
    private var cachedChassisPresentation: VehicleChassisPresentation? = null
    private var cachedChassisDataOwner: DefaultVehicleData? = null
    private var cachedChassisRotateOffsetBits: Long = 0L
    private var cachedChassisCustomPitchBits: Int = 0

    fun resolve(vehicle: VehicleEntity, partialTicks: Float): VehicleAttachmentSnapshot {
        val presentation = vehicle.resolveChassisPresentation(partialTicks)
        val pose = presentation.pose
        val partialBits = partialTicks.toRawBits()
        val data = vehicle.computed()
        val legacyAttitudePath = vehicle.flightStrategyOwnsAttitudeThisTick || vehicle.resolveVehiclePoseProvider() == null
        val xRotOBits = vehicle.xRotO.toRawBits()
        val xRotBits = vehicle.xRot.toRawBits()
        val prevRollBits = vehicle.prevRoll.toRawBits()
        val rollBits = vehicle.roll.toRawBits()
        val turretYRotOBits = vehicle.turretYRotO.toRawBits()
        val turretYRotBits = vehicle.turretYRot.toRawBits()
        val turretXRotOBits = vehicle.turretXRotO.toRawBits()
        val turretXRotBits = vehicle.turretXRot.toRawBits()
        val gunYRotOBits = vehicle.gunYRotO.toRawBits()
        val gunYRotBits = vehicle.gunYRot.toRawBits()
        val gunXRotOBits = vehicle.gunXRotO.toRawBits()
        val gunXRotBits = vehicle.gunXRot.toRawBits()

        val cached = cachedSnapshot
        if (
            cached != null &&
                cachedTick == vehicle.tickCount &&
                cachedPartialBits == partialBits &&
                cachedPresentation == presentation &&
                cachedDataOwner === data &&
                cachedLegacyAttitudePath == legacyAttitudePath &&
                cachedXRotOBits == xRotOBits &&
                cachedXRotBits == xRotBits &&
                cachedPrevRollBits == prevRollBits &&
                cachedRollBits == rollBits &&
                cachedTurretYRotOBits == turretYRotOBits &&
                cachedTurretYRotBits == turretYRotBits &&
                cachedTurretXRotOBits == turretXRotOBits &&
                cachedTurretXRotBits == turretXRotBits &&
                cachedGunYRotOBits == gunYRotOBits &&
                cachedGunYRotBits == gunYRotBits &&
                cachedGunXRotOBits == gunXRotOBits &&
                cachedGunXRotBits == gunXRotBits
        ) {
            return cached
        }

        val resolved = resolveDataAttachments(
            VehicleAttachmentSnapshot.fromOwnedMatrices(pose.sequence, pose.serverTick, nativeMatrices(vehicle, partialTicks)),
            data,
            Mth.lerp(partialTicks, vehicle.turretXRotO, vehicle.turretXRot),
        )
        cachedSnapshot = resolved
        cachedTick = vehicle.tickCount
        cachedPartialBits = partialBits
        cachedPresentation = presentation
        cachedDataOwner = data
        cachedLegacyAttitudePath = legacyAttitudePath
        cachedXRotOBits = xRotOBits
        cachedXRotBits = xRotBits
        cachedPrevRollBits = prevRollBits
        cachedRollBits = rollBits
        cachedTurretYRotOBits = turretYRotOBits
        cachedTurretYRotBits = turretYRotBits
        cachedTurretXRotOBits = turretXRotOBits
        cachedTurretXRotBits = turretXRotBits
        cachedGunYRotOBits = gunYRotOBits
        cachedGunYRotBits = gunYRotBits
        cachedGunXRotOBits = gunXRotOBits
        cachedGunXRotBits = gunXRotBits
        return resolved
    }

    fun resolveAimPresentation(
        vehicle: VehicleEntity,
        presentation: VehicleChassisPresentation,
        turretYaw: Float,
        turretPitch: Float,
        stationYaw: Float? = null,
        stationPitch: Float? = null,
        includeTurret: Boolean = true,
    ): VehicleAttachmentSnapshot? {
        if (!turretYaw.isFinite() || !turretPitch.isFinite()) return null
        if (stationYaw != null && !stationYaw.isFinite()) return null
        if (stationPitch != null && !stationPitch.isFinite()) return null
        val pose = presentation.pose
        val anchor = presentation.anchor
        if (!anchor.x.isFinite() || !anchor.y.isFinite() || !anchor.z.isFinite() || !presentation.chassisYawDegrees.isFinite()) {
            return null
        }

        val data = vehicle.computed()
        val yOffset = pose.applyBaseAttitude(
            Matrix4d()
                .translation(anchor.x, anchor.y + vehicle.rotateOffsetHeight, anchor.z)
                .rotateY(Math.toRadians(-presentation.chassisYawDegrees.toDouble())),
        )
        val vehicleTransform = Matrix4d(yOffset).translate(0.0, -vehicle.rotateOffsetHeight, 0.0)
        pose.applyExtension(vehicleTransform, vehicle.rotateOffsetHeight)

        val customPitch = Matrix4d(yOffset)
            .translate(0.0, -vehicle.rotateOffsetHeight, 0.0)
            .rotateX(Math.toRadians(vehicle.turretCustomPitch.toDouble()))
        pose.applyExtension(customPitch, vehicle.rotateOffsetHeight)

        val flat = Matrix4d()
            .translation(anchor.x, anchor.y, anchor.z)
            .rotateY(Math.toRadians(-presentation.chassisYawDegrees.toDouble()))

        val matrices = LinkedHashMap<String, Matrix4d>()
        matrices["Default"] = Matrix4d(vehicleTransform)
        matrices["Vehicle"] = Matrix4d(vehicleTransform)
        matrices["VehicleCustomPitch"] = Matrix4d(customPitch)
        matrices["VehicleFlat"] = flat

        val turretPos = vehicle.turretPos?.takeIf { includeTurret }
        val turret = turretPos?.let {
            Matrix4d(customPitch).translate(it.x, it.y, it.z).rotateY(Math.toRadians(turretYaw.toDouble()))
        }
        if (turret != null) {
            matrices["Turret"] = Matrix4d(turret)
            vehicle.barrelPosition?.let { barrelPos ->
                matrices["Barrel"] = Matrix4d(turret).translate(barrelPos.x, barrelPos.y, barrelPos.z).rotateX(Math.toRadians(turretPitch.toDouble()))
            }
            roofCoaxPitchMatrix(data.roofCoaxPitch, turret, turretPitch)?.let { matrices["RoofCoaxPitch"] = it }
            ags30PitchMatrix(data.ags30Pitch, turret, turretPitch)?.let { matrices["Ags30Pitch"] = it }
        }

        if (stationYaw != null && stationPitch != null && vehicle.hasPassengerWeaponStation()) {
            val base = stampedStationParent(vehicle.isHullParentedPassengerWeaponStation, vehicleTransform, turret)
            val stationPos = vehicle.passengerWeaponStationPosition
            if (base != null && stationPos != null) {
                val yawDegrees = if (vehicle.isHullParentedPassengerWeaponStation) stationYaw else Mth.wrapDegrees(stationYaw - turretYaw)
                val station = Matrix4d(base)
                    .translate(stationPos.x, stationPos.y, stationPos.z)
                    .rotateY(Math.toRadians((yawDegrees + vehicle.passengerWeaponStationBaseYawDegrees).toDouble()))
                matrices["WeaponStation"] = Matrix4d(station)
                vehicle.passengerWeaponStationBarrelPosition?.let { barrelPos ->
                    matrices["WeaponStationBarrel"] = Matrix4d(station)
                        .translate(barrelPos.x, barrelPos.y, barrelPos.z)
                        .rotateX(Math.toRadians(stationPitch.toDouble()))
                }
            }
        }

        return resolveDataAttachments(
            VehicleAttachmentSnapshot.fromOwnedMatrices(pose.sequence, pose.serverTick, matrices),
            data,
            turretPitch,
        )
    }

    fun resolveAimBaseTransform(vehicle: VehicleEntity, presentation: VehicleChassisPresentation): VehicleTransformSnapshot? {
        val pose = presentation.pose
        val anchor = presentation.anchor
        if (!anchor.x.isFinite() || !anchor.y.isFinite() || !anchor.z.isFinite() || !presentation.chassisYawDegrees.isFinite()) {
            return null
        }
        val rotateOffset = vehicle.rotateOffsetHeight
        val yawOffset = Matrix4d()
            .translation(anchor.x, anchor.y + rotateOffset, anchor.z)
            .rotateY(Math.toRadians(-presentation.chassisYawDegrees.toDouble()))
        val customPitch = pose.applyBaseAttitude(yawOffset)
            .translate(0.0, -rotateOffset, 0.0)
            .rotateX(Math.toRadians(vehicle.turretCustomPitch.toDouble()))
        pose.applyExtension(customPitch, rotateOffset)
        return VehicleTransformSnapshot.fromOwnedMatrix("VehicleCustomPitch", pose.sequence, pose.serverTick, customPitch)
    }

    fun resolveChassisPresentation(vehicle: VehicleEntity, presentation: VehicleChassisPresentation): VehicleAttachmentSnapshot? {
        val pose = presentation.pose
        val anchor = presentation.anchor
        if (!anchor.x.isFinite() || !anchor.y.isFinite() || !anchor.z.isFinite() || !presentation.chassisYawDegrees.isFinite()) {
            return null
        }
        val data = vehicle.computed()
        val rotateOffset = vehicle.rotateOffsetHeight
        val customPitchDegrees = vehicle.turretCustomPitch
        val cached = cachedChassisSnapshot
        if (
            cached != null &&
                cachedChassisPresentation === presentation &&
                cachedChassisDataOwner === data &&
                cachedChassisRotateOffsetBits == rotateOffset.toRawBits() &&
                cachedChassisCustomPitchBits == customPitchDegrees.toRawBits()
        ) {
            return cached
        }

        val yOffset = pose.applyBaseAttitude(
            Matrix4d()
                .translation(anchor.x, anchor.y + rotateOffset, anchor.z)
                .rotateY(Math.toRadians(-presentation.chassisYawDegrees.toDouble())),
        )
        val vehicleTransform = Matrix4d(yOffset).translate(0.0, -rotateOffset, 0.0)
        pose.applyExtension(vehicleTransform, rotateOffset)
        val customPitch = Matrix4d(yOffset)
            .translate(0.0, -rotateOffset, 0.0)
            .rotateX(Math.toRadians(customPitchDegrees.toDouble()))
        pose.applyExtension(customPitch, rotateOffset)
        val flat = Matrix4d()
            .translation(anchor.x, anchor.y, anchor.z)
            .rotateY(Math.toRadians(-presentation.chassisYawDegrees.toDouble()))

        val resolved = resolveDataAttachments(
            VehicleAttachmentSnapshot.fromOwnedMatrices(
                pose.sequence,
                pose.serverTick,
                linkedMapOf(
                    "Default" to Matrix4d(vehicleTransform),
                    "Vehicle" to Matrix4d(vehicleTransform),
                    "VehicleCustomPitch" to Matrix4d(customPitch),
                    "VehicleFlat" to flat,
                ),
            ),
            data,
        )
        cachedChassisSnapshot = resolved
        cachedChassisPresentation = presentation
        cachedChassisDataOwner = data
        cachedChassisRotateOffsetBits = rotateOffset.toRawBits()
        cachedChassisCustomPitchBits = customPitchDegrees.toRawBits()
        return resolved
    }

    fun invalidate() {
        cachedSnapshot = null
        cachedTick = Int.MIN_VALUE
        cachedPresentation = null
        cachedDataOwner = null
        cachedChassisSnapshot = null
        cachedChassisPresentation = null
        cachedChassisDataOwner = null
    }

    fun followsTurretPitch(name: String): Boolean = graph?.followsTurretPitch(name) == true

    private fun nativeMatrices(vehicle: VehicleEntity, partialTicks: Float): LinkedHashMap<String, Matrix4d> {
        val data = vehicle.computed()
        val matrices = LinkedHashMap<String, Matrix4d>()
        val vehicleTransform = vehicle.getVehicleTransform(partialTicks)
        matrices["Default"] = vehicleTransform
        matrices["Vehicle"] = vehicleTransform
        matrices["VehicleCustomPitch"] = vehicle.getVehicleTransformWithCustomPitch(partialTicks)
        matrices["VehicleFlat"] = vehicle.getVehicleFlatTransform(partialTicks)
        if (vehicle.hasTurret()) {
            val turret = vehicle.getTurretTransform(partialTicks)
            matrices["Turret"] = turret
            if (vehicle.barrelPosition != null) {
                matrices["Barrel"] = vehicle.getBarrelTransform(partialTicks)
            }
            val actualPitch = Mth.lerp(partialTicks, vehicle.turretXRotO, vehicle.turretXRot)
            roofCoaxPitchMatrix(data.roofCoaxPitch, turret, actualPitch)?.let { matrices["RoofCoaxPitch"] = it }
            ags30PitchMatrix(data.ags30Pitch, turret, actualPitch)?.let { matrices["Ags30Pitch"] = it }
        }
        if (vehicle.hasPassengerWeaponStation()) {
            matrices["WeaponStation"] = vehicle.getGunTransform(partialTicks)
            if (vehicle.passengerWeaponStationBarrelPosition != null) {
                matrices["WeaponStationBarrel"] = vehicle.getPassengerWeaponStationBarrelTransform(partialTicks)
            }
        }
        return matrices
    }

    private fun roofCoaxPitchMatrix(frame: VehicleRoofCoaxPitchFrame?, turret: Matrix4d, actualPitch: Float): Matrix4d? {
        if (frame == null || !frame.hasTypedIdentity() || !actualPitch.isFinite()) {
            return null
        }
        val pivot = frame.pivot ?: return null
        return Matrix4d(turret).translate(pivot.x, pivot.y, pivot.z).rotateX(Math.toRadians(actualPitch.toDouble()))
    }

    private fun ags30PitchMatrix(frame: VehicleAgs30PitchFrame?, turret: Matrix4d, actualPitch: Float): Matrix4d? {
        if (frame == null || !frame.hasTypedIdentity() || !actualPitch.isFinite()) {
            return null
        }
        val pivot = frame.pivot ?: return null
        return Matrix4d(turret).translate(pivot.x, pivot.y, pivot.z).rotateX(Math.toRadians(actualPitch.toDouble()))
    }

    private fun resolveDataAttachments(
        base: VehicleAttachmentSnapshot,
        data: DefaultVehicleData,
        turretPitchDegrees: Float? = null,
    ): VehicleAttachmentSnapshot {
        if (data.attachments.isEmpty()) {
            return base
        }
        if (graphOwner != data) {
            graphOwner = data
            val nodes = ArrayList<VehicleAttachmentNode>(data.attachments.size)
            val transforms = LinkedHashMap<String, Matrix4d>(data.attachments.size)
            for ((name, info) in data.attachments) {
                nodes.add(VehicleAttachmentNode(name, info.parent, info.rotationChannel))
                val direction = info.direction.normalize()
                transforms[name] = Matrix4d()
                    .translation(info.position.x, info.position.y, info.position.z)
                    .rotateY(atan2(direction.x, direction.z))
                    .rotateX(atan2(-direction.y, sqrt(direction.x * direction.x + direction.z * direction.z)))
            }
            graph = VehicleAttachmentGraph(nodes, VehicleAttachmentGraph.NATIVE_BASE_FRAMES)
            localTransforms = transforms
        }
        return graph?.resolve(base, localTransforms, turretPitchDegrees) ?: base
    }
}

internal fun stampedStationParent(hullParented: Boolean, hull: Matrix4d, turret: Matrix4d?): Matrix4d? =
    if (hullParented) hull else turret
