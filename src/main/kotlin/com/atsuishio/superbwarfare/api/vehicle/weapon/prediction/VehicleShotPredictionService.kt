package com.atsuishio.superbwarfare.api.vehicle.weapon.prediction

import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.api.projectile.RocketMotorFlight
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleMuzzleFrame
import com.atsuishio.superbwarfare.api.weapon.ShotFrameReference
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.item.gun.resolvedProfileId
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.tools.VectorTool
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min

object VehicleShotPredictionService {
    const val MAX_PREDICTION_PATH_BLOCKS = 8192.0
    const val MAX_PREDICTION_TICKS = 480
    const val MIN_VEHICLE_BALLISTIC_RANGE_BLOCKS = 4608.0
    private const val CLIENT_OWNER_DISTANCE_UNCERTAINTY_BLOCKS = 64.0
    private const val STALE_POSITION_DELTA_SQ = 1.0E-4
    private const val STALE_DIRECTION_DELTA_SQ = 1.0E-8
    private const val STALE_MOTION_DELTA_SQ = 1.0E-6

    @JvmStatic
    fun effectiveBallisticLifetimeTicks(
        isVehicleWeapon: Boolean,
        projectileTypeId: ResourceLocation?,
        configuredLifetimeTicks: Int,
        launchSpeedBlocksPerTick: Double,
    ): Int {
        when (projectileTypeId?.toString()) {
            "superbwarfare:cannon_shell",
            "superbwarfare:projectile",
            "superbwarfare:small_cannon_shell" -> return 160
        }
        if (isVehicleWeapon &&
            projectileTypeId != null &&
            configuredLifetimeTicks > 0 &&
            launchSpeedBlocksPerTick.isFinite() &&
            launchSpeedBlocksPerTick > 0.0 &&
            projectileTypeId.toString() == "superbwarfare:gun_grenade"
        ) {
            val ratio = 4.838400000000001 / launchSpeedBlocksPerTick
            val computed = if (ratio >= 0.95) {
                MAX_PREDICTION_TICKS
            } else {
                ceil(ln(1.0 - ratio) / ln(0.999)).toInt()
            }
            return max(configuredLifetimeTicks, computed.coerceAtMost(MAX_PREDICTION_TICKS))
        }
        return configuredLifetimeTicks
    }

    @JvmStatic
    fun predictClientIfFiredNow(vehicle: VehicleEntity, controller: Entity, partialTicks: Float): NominalShotResult {
        if (partialTicks != 1.0F) {
            return NominalShotResult(NominalShotStatus.INVALID_CONTEXT, diagnostic = NominalShotDiagnostic.CLIENT_CONTEXT)
        }
        return predictClientSampledIfFiredNow(vehicle, controller, partialTicks)
    }

    @JvmStatic
    fun isClientNominalSnapshotMateriallyStale(pending: NominalShotSnapshot, latest: NominalShotSnapshot): Boolean {
        if (pending.vehicleUuid != latest.vehicleUuid ||
            pending.seatIndex != latest.seatIndex ||
            pending.selectedWeaponIndex != latest.selectedWeaponIndex ||
            pending.weaponName != latest.weaponName ||
            pending.projectileTypeId != latest.projectileTypeId ||
            pending.projectileProfileId != latest.projectileProfileId ||
            pending.configuredLifetimeTicks != latest.configuredLifetimeTicks ||
            pending.horizonTicks != latest.horizonTicks ||
            pending.collisionModel !== latest.collisionModel ||
            pending.motionModel !== latest.motionModel ||
            frameSemanticsChanged(pending.muzzle.frameReference, latest.muzzle.frameReference) ||
            (pending.ownerKinematics == null) != (latest.ownerKinematics == null)
        ) {
            return true
        }
        if (vectorChanged(pending.muzzle.position, latest.muzzle.position, STALE_POSITION_DELTA_SQ) ||
            vectorChanged(pending.muzzle.direction, latest.muzzle.direction, STALE_DIRECTION_DELTA_SQ) ||
            vectorChanged(pending.inheritedPlatformMotion, latest.inheritedPlatformMotion, STALE_MOTION_DELTA_SQ) ||
            vectorChanged(pending.initialMotion, latest.initialMotion, STALE_MOTION_DELTA_SQ)
        ) {
            return true
        }
        if (!pending.launchSpeedBlocksPerTick.closeTo(latest.launchSpeedBlocksPerTick) ||
            !pending.gravityPerTick.closeTo(latest.gravityPerTick) ||
            !pending.supportedMaxRangeBlocks.closeTo(latest.supportedMaxRangeBlocks)
        ) {
            return true
        }
        val pendingOwner = pending.ownerKinematics
        val latestOwner = latest.ownerKinematics
        return pendingOwner != null &&
            latestOwner != null &&
            (vectorChanged(pendingOwner.position, latestOwner.position, STALE_POSITION_DELTA_SQ) ||
                vectorChanged(pendingOwner.motionPerTick, latestOwner.motionPerTick, STALE_MOTION_DELTA_SQ) ||
                !pendingOwner.maximumDistanceBlocks.closeTo(latestOwner.maximumDistanceBlocks) ||
                !pendingOwner.uncertaintyMarginBlocks.closeTo(latestOwner.uncertaintyMarginBlocks))
    }

    @JvmStatic
    fun captureClientNominalSnapshotIfFiredNow(
        vehicle: VehicleEntity,
        controller: Entity,
        partialTicks: Float,
    ): NominalShotCaptureResult {
        if (!vehicle.level().isClientSide || controller.vehicle != vehicle) {
            return NominalShotCaptureResult(NominalShotStatus.INVALID_CONTEXT, diagnostic = NominalShotDiagnostic.CLIENT_CONTEXT)
        }
        if (!partialTicks.isFinite() || partialTicks !in 0.0F..1.0F) {
            return NominalShotCaptureResult(NominalShotStatus.INVALID_CONTEXT, diagnostic = NominalShotDiagnostic.CLIENT_SAMPLE_TIME_INVALID)
        }
        val seatIndex = vehicle.getSeatIndex(controller)
        val profile = vehicle.resolveVehicleAimProfile(seatIndex, vehicle.getSelectedWeapon(seatIndex))
        val flightStrategy = vehicle.resolveVehicleFlightStrategy()
        val clientFlightMotion = if (flightStrategy != null) {
            vehicle.getVehicleFlightInstrumentSnapshot(1.0F)
                .takeIf { it.sequence != 0 && valid(it.motion) }
                ?.motion
        } else {
            vehicle.deltaMovement.takeIf { valid(it) }
        }
        val muzzle = if (profile != null && flightStrategy == null) {
            vehicle.resolveAimPresentationFrame(controller, partialTicks)?.muzzle
        } else {
            vehicle.resolveMuzzleFrame(controller, partialTicks)
        }
        return captureSelected(vehicle, controller, muzzle, clientFlightMotion)
    }

    @JvmStatic
    fun predictClientSampledIfFiredNow(vehicle: VehicleEntity, controller: Entity, partialTicks: Float): NominalShotResult {
        val capture = captureClientNominalSnapshotIfFiredNow(vehicle, controller, partialTicks)
        val snapshot = capture.snapshot ?: run {
            ClientNominalCollisionResultCache.invalidate()
            return NominalShotResult(capture.status, diagnostic = capture.diagnostic)
        }
        val data = vehicle.getGunData(snapshot.seatIndex, snapshot.selectedWeaponIndex) ?: run {
            ClientNominalCollisionResultCache.invalidate()
            return NominalShotResult(NominalShotStatus.INVALID_CONTEXT, diagnostic = NominalShotDiagnostic.GUN_DATA_UNAVAILABLE)
        }
        val gunState = ClientNominalCollisionResultCache.captureGunState(data)
        ClientNominalCollisionResultCache.lookup(vehicle.level(), snapshot, gunState)?.let { return it }
        return predictFirstBlock(snapshot, vehicle.level()).also {
            ClientNominalCollisionResultCache.store(vehicle.level(), snapshot, gunState, it)
        }
    }

    @JvmStatic
    fun predictFirstBlock(snapshot: NominalShotSnapshot, level: Level): NominalShotResult {
        if (!valid(snapshot.muzzle.position) || !valid(snapshot.initialMotion)) {
            return NominalShotResult(NominalShotStatus.NON_FINITE, diagnostic = NominalShotDiagnostic.LAUNCH_STATE_NON_FINITE)
        }
        val owner = snapshot.ownerKinematics
        if (owner != null && (!valid(owner.position) || !valid(owner.motionPerTick))) {
            return NominalShotResult(NominalShotStatus.NON_FINITE, diagnostic = NominalShotDiagnostic.LAUNCH_STATE_NON_FINITE)
        }
        return ClientNominalPredictionEngine.advance(
            ClientNominalPredictionEngine.begin(snapshot, level),
            snapshot,
            level,
            NominalPredictionSliceBudget(Int.MAX_VALUE, Int.MAX_VALUE, 0L)
        ).result ?: NominalShotResult(NominalShotStatus.INVALID_CONTEXT, diagnostic = NominalShotDiagnostic.PREDICTION_CANCELLED)
    }

    @JvmStatic
    fun beginClientNominalPrediction(snapshot: NominalShotSnapshot, level: Level): NominalPredictionCursor {
        return ClientNominalPredictionEngine.begin(snapshot, level)
    }

    @JvmStatic
    fun advanceClientNominalPrediction(
        cursor: NominalPredictionCursor,
        snapshot: NominalShotSnapshot,
        level: Level,
        budget: NominalPredictionSliceBudget,
    ): NominalPredictionSlice {
        return ClientNominalPredictionEngine.advance(cursor, snapshot, level, budget)
    }

    @JvmStatic
    fun cancelClientNominalPrediction(): NominalPredictionSlice {
        return NominalPredictionSlice(
            status = NominalPredictionSliceStatus.CANCELLED,
            result = NominalShotResult(NominalShotStatus.INVALID_CONTEXT, diagnostic = NominalShotDiagnostic.PREDICTION_CANCELLED)
        )
    }

    @JvmStatic
    fun solveFreeAirPitchOnly(
        snapshot: NominalShotSnapshot,
        targetPoint: Vec3,
        family: PitchOnlyDirectionFamily,
        minElevationDegrees: Double,
        maxElevationDegrees: Double,
        acquisition: HasFcsGAcquisition?,
    ): PitchOnlyFireControlResult {
        return PitchOnlyFireControl.solveFreeAirPitchOnly(
            snapshot,
            targetPoint,
            family,
            minElevationDegrees,
            maxElevationDegrees,
            acquisition
        )
    }

    @JvmStatic
    fun solveFreeAirPitchOnly(
        snapshot: NominalShotSnapshot,
        targetPoint: Vec3,
        targetRangeBlocks: Double,
        family: PitchOnlyDirectionFamily,
        minElevationDegrees: Double,
        maxElevationDegrees: Double,
        acquisition: HasFcsGAcquisition?,
    ): PitchOnlyFireControlResult {
        return PitchOnlyFireControl.solveFreeAirPitchOnly(
            snapshot,
            targetPoint,
            targetRangeBlocks,
            family,
            minElevationDegrees,
            maxElevationDegrees,
            acquisition
        )
    }

    private fun captureSelected(
        vehicle: VehicleEntity,
        controller: Entity,
        muzzle: VehicleMuzzleFrame?,
        clientFlightMotion: Vec3? = null,
    ): NominalShotCaptureResult {
        val seatIndex = vehicle.getSeatIndex(controller)
        if (seatIndex < 0) {
            return NominalShotCaptureResult(NominalShotStatus.INVALID_CONTEXT, diagnostic = NominalShotDiagnostic.SEAT_OR_WEAPON_CONTEXT)
        }
        val weaponIndex = vehicle.getSelectedWeapon(seatIndex)
        val weaponName = vehicle.getGunName(seatIndex, weaponIndex)
            ?: return NominalShotCaptureResult(NominalShotStatus.INVALID_CONTEXT, diagnostic = NominalShotDiagnostic.SEAT_OR_WEAPON_CONTEXT)
        val data = vehicle.getGunData(seatIndex, weaponIndex)
            ?: return NominalShotCaptureResult(NominalShotStatus.INVALID_CONTEXT, diagnostic = NominalShotDiagnostic.GUN_DATA_UNAVAILABLE)
        if (muzzle == null) {
            return NominalShotCaptureResult(NominalShotStatus.INVALID_CONTEXT, diagnostic = NominalShotDiagnostic.MUZZLE_FRAME_UNAVAILABLE)
        }
        if (muzzle.weaponName != weaponName || !validMuzzle(muzzle)) {
            return NominalShotCaptureResult(NominalShotStatus.INVALID_CONTEXT, diagnostic = NominalShotDiagnostic.MUZZLE_FRAME_MISMATCH)
        }
        if (Perk.Type.entries.any { data.perk.getInstances(it).isNotEmpty() }) {
            return NominalShotCaptureResult(NominalShotStatus.UNSUPPORTED, diagnostic = NominalShotDiagnostic.ACTIVE_PROJECTILE_PERK)
        }

        val resolution = resolveClientBallistics(data)
        val ballistics = resolution.ballistics
            ?: return NominalShotCaptureResult(NominalShotStatus.UNSUPPORTED, diagnostic = resolution.diagnostic)
        val model = NominalProjectileModels.model(ballistics.projectileTypeId)
            ?: return NominalShotCaptureResult(NominalShotStatus.UNSUPPORTED, diagnostic = NominalShotDiagnostic.PROJECTILE_MODEL_UNREGISTERED)
        if (VectorTool.isInLiquid(vehicle.level(), muzzle.position)) {
            return NominalShotCaptureResult(NominalShotStatus.UNSUPPORTED, diagnostic = NominalShotDiagnostic.MUZZLE_IN_LIQUID)
        }

        val addsPlatformMotion = data.get(GunProp.ADD_SHOOTER_DELTA_MOVEMENT)
        if (addsPlatformMotion && vehicle.level().isClientSide && clientFlightMotion == null) {
            return NominalShotCaptureResult(NominalShotStatus.UNSUPPORTED, diagnostic = NominalShotDiagnostic.CLIENT_PLATFORM_MOTION_UNAVAILABLE)
        }
        val inheritedMotion = when {
            !addsPlatformMotion -> Vec3.ZERO
            vehicle.level().isClientSide -> clientFlightMotion!!
            else -> controller.rootVehicle.deltaMovement
        }
        if (!valid(inheritedMotion)) {
            return NominalShotCaptureResult(NominalShotStatus.NON_FINITE, diagnostic = NominalShotDiagnostic.LAUNCH_STATE_NON_FINITE)
        }

        val motor = ballistics.projectileProfileId?.let { RocketMotorFlight.motorOf(ProjectileProfiles.resolve(it)) }
        val rocketFlight = motor?.let { RocketMotorFlight(it, 0.0, 0.0, muzzle.direction.normalize()) }
        val launchSpeed = if (motor != null) {
            motor.exitSpeedMetresPerSecond * 0.32652 / 20.0
        } else {
            NominalProjectileMotion.launchSpeed(data, vehicle.level(), muzzle.position)
        }
        val gravity = if (motor != null) 0.0 else data.get(GunProp.GRAVITY).toFloat().toDouble()
        val lifetime = effectiveBallisticLifetimeTicks(true, ballistics.projectileTypeId, ballistics.projectileLife, launchSpeed)
        if (!launchSpeed.isFinite() || launchSpeed <= 0.0 || !gravity.isFinite() || gravity < 0.0 || lifetime < 0) {
            return NominalShotCaptureResult(NominalShotStatus.NON_FINITE, diagnostic = NominalShotDiagnostic.LAUNCH_STATE_NON_FINITE)
        }
        val initialMotion = NominalProjectileMotion.initialMotion(muzzle.direction, launchSpeed, inheritedMotion)
        if (!valid(initialMotion)) {
            return NominalShotCaptureResult(NominalShotStatus.NON_FINITE, diagnostic = NominalShotDiagnostic.LAUNCH_STATE_NON_FINITE)
        }

        val horizonTicks = min(lifetime.toLong() + 1L, MAX_PREDICTION_TICKS.toLong()).toInt()
        val ownerKinematics = model.ownerDistanceLimitBlocks?.let { limit ->
            val ownerPosition = controller.position()
            val ownerMotion = controller.rootVehicle.deltaMovement
            if (!valid(ownerPosition) || !valid(ownerMotion)) {
                return NominalShotCaptureResult(NominalShotStatus.NON_FINITE, diagnostic = NominalShotDiagnostic.OWNER_STATE_NON_FINITE)
            }
            NominalOwnerKinematics(
                position = ownerPosition,
                motionPerTick = ownerMotion,
                maximumDistanceBlocks = limit,
                uncertaintyMarginBlocks = if (vehicle.level().isClientSide) CLIENT_OWNER_DISTANCE_UNCERTAINTY_BLOCKS else 0.0
            )
        }

        val preliminarySnapshot = NominalShotSnapshot(
            vehicleUuid = vehicle.uuid,
            seatIndex = seatIndex,
            selectedWeaponIndex = weaponIndex,
            weaponName = weaponName,
            projectileTypeId = ballistics.projectileTypeId,
            projectileProfileId = ballistics.projectileProfileId,
            muzzle = muzzle,
            launchSpeedBlocksPerTick = launchSpeed,
            inheritedPlatformMotion = inheritedMotion,
            initialMotion = initialMotion,
            gravityPerTick = gravity,
            configuredLifetimeTicks = lifetime,
            horizonTicks = horizonTicks,
            supportedMaxRangeBlocks = MAX_PREDICTION_PATH_BLOCKS,
            collisionModel = model.collision,
            motionModel = model.motion,
            ownerKinematics = ownerKinematics,
            rocketFlight = rocketFlight
        )
        val supportedRange = NominalRelativeTrajectoryCache.get(preliminarySnapshot).supportedRangeBlocks
        return if (supportedRange.isFinite() && supportedRange > 0.0) {
            NominalShotCaptureResult(
                NominalShotStatus.READY,
                preliminarySnapshot.copy(supportedMaxRangeBlocks = supportedRange)
            )
        } else {
            NominalShotCaptureResult(NominalShotStatus.NON_FINITE, diagnostic = NominalShotDiagnostic.LAUNCH_STATE_NON_FINITE)
        }
    }

    private fun resolveClientBallistics(data: GunData): BallisticsResolution {
        val descriptor = data.get(GunProp.NOMINAL_BALLISTICS)
            ?: return BallisticsResolution(diagnostic = NominalShotDiagnostic.CLIENT_DESCRIPTOR_MISSING)
        if (!descriptor.supported) {
            return BallisticsResolution(diagnostic = NominalShotDiagnostic.CLIENT_DESCRIPTOR_DISABLED)
        }
        val typeId = ResourceLocation.tryParse(descriptor.projectileType.trim())
            ?: return BallisticsResolution(diagnostic = NominalShotDiagnostic.CLIENT_DESCRIPTOR_INVALID_TYPE)
        val rawProfile = descriptor.projectileProfile?.trim()?.takeIf { it.isNotEmpty() }
        val descriptorProfile = if (rawProfile == null) {
            null
        } else {
            ResourceLocation.tryParse(rawProfile)
                ?: return BallisticsResolution(diagnostic = NominalShotDiagnostic.CLIENT_DESCRIPTOR_INVALID_PROFILE)
        }
        val authoredProfile = resolvedProfileId(data.get(GunProp.PROJECTILE))?.takeIf { ProjectileProfiles.resolve(it) != null }
        if (descriptor.projectileLife < 0) {
            return BallisticsResolution(diagnostic = NominalShotDiagnostic.CLIENT_DESCRIPTOR_INVALID_LIFETIME)
        }
        return BallisticsResolution(
            ballistics = ResolvedBallistics(typeId, authoredProfile ?: descriptorProfile, descriptor.projectileLife)
        )
    }

    private fun validMuzzle(muzzle: VehicleMuzzleFrame): Boolean {
        return valid(muzzle.position) && valid(muzzle.direction) && muzzle.direction.lengthSqr() > 1.0E-12
    }

    private fun vectorChanged(first: Vec3, second: Vec3, toleranceSquared: Double): Boolean {
        return !valid(first) || !valid(second) || first.distanceToSqr(second) > toleranceSquared
    }

    private fun frameSemanticsChanged(first: ShotFrameReference, second: ShotFrameReference): Boolean {
        return first.weaponName != second.weaponName ||
            first.positionSlot != second.positionSlot ||
            first.directionSlot != second.directionSlot ||
            first.muzzlePositionAttachment != second.muzzlePositionAttachment ||
            first.muzzleDirectionAttachment != second.muzzleDirectionAttachment ||
            first.effectPositionAttachment != second.effectPositionAttachment ||
            first.effectDirectionAttachment != second.effectDirectionAttachment
    }

    private fun Double.closeTo(other: Double): Boolean {
        return isFinite() && other.isFinite() && abs(this - other) <= 1.0E-9
    }

    private fun valid(vector: Vec3): Boolean = vector.x.isFinite() && vector.y.isFinite() && vector.z.isFinite()

    private data class BallisticsResolution(
        val ballistics: ResolvedBallistics? = null,
        val diagnostic: NominalShotDiagnostic = NominalShotDiagnostic.NONE,
    )

    private data class ResolvedBallistics(
        val projectileTypeId: ResourceLocation,
        val projectileProfileId: ResourceLocation?,
        val projectileLife: Int,
    )
}
