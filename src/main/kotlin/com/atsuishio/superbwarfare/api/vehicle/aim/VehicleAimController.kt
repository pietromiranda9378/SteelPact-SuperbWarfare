package com.atsuishio.superbwarfare.api.vehicle.aim

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.api.projectile.RocketMotorFlight
import com.atsuishio.superbwarfare.api.projectile.VisiblePopulation
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleTransformSnapshot
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleMuzzleFrame
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalBlockCollisionModel
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalMotionModel
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalOwnerKinematics
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalProjectileMotion
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalRelativeTrajectoryCache
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotSnapshot
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.VehicleRangeBallistics
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.VehicleShotPredictionService
import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.item.gun.resolvedProfileId
import com.atsuishio.superbwarfare.network.AimPresentationTraceSample
import com.atsuishio.superbwarfare.network.NetworkTelemetry
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.tools.VectorTool
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4d
import org.joml.Vector3d
import java.util.EnumMap
import java.util.EnumSet
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executor
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

class VehicleAimController(private val vehicle: VehicleEntity) {
    private val snapshots = EnumMap<VehicleAimChannel, VehicleAimSnapshot>(VehicleAimChannel::class.java)
    private val clientPresentationTimeline = VehicleAimPresentationTimeline()
    private var snapshotSequence: Int = 0
    private var clientPayload: String = ""
    private var zoomController: Entity? = null
    private var zoomReceiptTick: Long = -100L
    private var opticalZoom: Float = 1.0f
    private var closeAimYawMultiplier: Float = 1.0f
    private var closeAimPitchMultiplier: Float = 1.0f
    private var turretGeometricZeroDistanceBlocks: Int = VehicleAimProfile.DEFAULT_GEOMETRIC_ZERO_DISTANCE_BLOCKS
    private var turretGeometricZeroController: Entity? = null
    private var turretGeometricZeroSeatIndex: Int = -1
    private var turretGeometricZeroProfile: VehicleAimProfile? = null
    private var fcsZeroState: VehicleFcsZeroState? = null
    private var fcsZeroController: Entity? = null
    private var fcsZeroProfile: VehicleAimProfile? = null
    private var fcsZeroLevel: Level? = null
    private var fcsZeroLastRequestSequence: Long = -1L
    private var fcsZeroRevision: Long = 0L
    private var fcsZeroContextEpoch: Long = 0L
    private val turretStabilizer = VehicleGunStabilizerState()
    private var turretStabilizerBase: VehicleTransformSnapshot? = null
    private var turretStabilizerContext: StabilizerContext? = null
    private var turretStabilizerTick: Long = Long.MIN_VALUE

    internal val clientPresentationEpoch: Int
        get() = clientPresentationTimeline.epoch

    private val stationStabilizer = VehicleGunStabilizerState()
    private var stationStabilizerBase: Matrix4d? = null
    private var stationStabilizerContext: StabilizerContext? = null
    private var stationStabilizerTick: Long = Long.MIN_VALUE

    internal var turretConvergenceRangeBlocks: Double = Double.NaN
        private set

    internal var turretConvergenceRangeTick: Long = Long.MIN_VALUE
        private set

    fun acceptOpticalZoom(player: Entity, magnification: Float) {
        if (!vehicle.level().isClientSide && controller(VehicleAimChannel.TURRET) === player) {
            zoomController = player
            zoomReceiptTick = vehicle.level().gameTime
            opticalZoom = if (magnification.isFinite()) magnification.coerceIn(1.0f, 24.0f) else 1.0f
        }
    }

    fun sightZoomed(controller: Entity): Boolean {
        return zoomController === controller &&
            vehicle.level().gameTime - zoomReceiptTick in 0L..40L &&
            opticalZoom > 1.0001f
    }

    fun profileFor(controller: Entity?, channel: VehicleAimChannel): VehicleAimProfile? {
        if (controller == null) return null
        val seatIndex = vehicle.getSeatIndex(controller)
        if (seatIndex < 0) return null
        return resolveProfile(seatIndex, vehicle.getSelectedWeapon(seatIndex))
            ?.takeIf { it.channel === channel }
    }

    fun handles(controller: Entity?, channel: VehicleAimChannel): Boolean {
        return controller is Player && profileFor(controller, channel) != null
    }

    fun capturesMouseInput(controller: Player): Boolean {
        if (vehicle.level().isClientSide) return false
        for (channel in VehicleAimChannel.entries) {
            if (controller(channel) === controller && profileFor(controller, channel)?.defaultMode === VehicleAimMode.PLAYER_LOOK_AIM) {
                return true
            }
        }
        return false
    }

    fun tickServer() {
        if (vehicle.level().isClientSide) return
        if (vehicle.isWreck) {
            resetTurretGeometricZeroState()
            clearFcsZeroState()
            snapshots.clear()
            vehicle.setTurretYRotLock(0.0f)
            vehicle.publishVehicleAimSnapshots(VehicleAimSnapshots.encode(emptyList()))
            return
        }

        snapshots.clear()
        var turretContextSeen = false

        for (channel in VehicleAimChannel.entries) {
            if (vehicle.isVehicleAimChannelStowed(channel)) {
                stow(channel)?.let { snapshots[channel] = it }
            } else if (channel === VehicleAimChannel.TURRET && isTurretReloadStowed()) {
                slewToReloadStow()?.let { snapshots[channel] = it }
            } else {
                val controller = controller(channel)
                if (controller == null) {
                    val proxy = vehicle.vehicleAimProxy(channel)
                    if (proxy != null) {
                        val profile = resolveProfile(proxy.seatIndex, proxy.weaponIndex)
                        if (profile != null && profile.channel === channel && profile.defaultMode !== VehicleAimMode.INACTIVE) {
                            snapshots[channel] = updateChannel(proxy.operator, proxy.seatIndex, proxy.weaponIndex, profile, proxy)
                        }
                    }
                } else if (controller is Player) {
                    val seatIndex = vehicle.getSeatIndex(controller)
                    if (seatIndex >= 0) {
                        val weaponIndex = vehicle.getSelectedWeapon(seatIndex)
                        val profile = resolveProfile(seatIndex, weaponIndex)
                        if (profile != null && profile.channel === channel) {
                            if (channel === VehicleAimChannel.TURRET) {
                                if (profile.defaultMode === VehicleAimMode.PLAYER_LOOK_AIM && vehicle.resolveVehicleFlightStrategy() == null) {
                                    turretContextSeen = true
                                    syncTurretGeometricZeroContext(controller, seatIndex, weaponIndex, profile)
                                    syncFcsZeroContext(controller, seatIndex, weaponIndex, profile)
                                } else {
                                    resetTurretGeometricZeroState()
                                    clearFcsZeroState()
                                }
                            }
                            snapshots[channel] = updateChannel(controller, seatIndex, weaponIndex, profile)
                        }
                    }
                }
            }
        }

        if (!turretContextSeen) {
            resetTurretGeometricZeroState()
            clearFcsZeroState()
        }

        ensurePassiveParentTurretSnapshot()
        publishPassiveStampedFlightChannels()
        vehicle.publishVehicleAimSnapshots(VehicleAimSnapshots.encode(snapshots.values))
    }

    fun onPassengerRemoved(passenger: Entity) {
        if (controller(VehicleAimChannel.TURRET) === passenger ||
            turretGeometricZeroController === passenger ||
            fcsZeroController === passenger
        ) {
            resetTurretGeometricZeroState()
            clearFcsZeroState()
        }
        publishRemainingContextBaselines()
    }

    fun onControlContextChanged(controller: Entity) {
        if (controller(VehicleAimChannel.TURRET) === controller ||
            turretGeometricZeroController === controller ||
            fcsZeroController === controller
        ) {
            resetTurretGeometricZeroState()
            clearFcsZeroState()
        }
        publishContextTransitionBaseline(controller)
    }

    fun setGeometricZeroDistance(controller: Entity?, requestedDistanceBlocks: Int): Boolean {
        if (!VehicleAimProfile.isSupportedGeometricZeroDistance(requestedDistanceBlocks)) {
            return false
        }
        val context = resolveLiveTurretContext(controller) ?: return false
        syncTurretGeometricZeroContext(context.controller, context.seatIndex, context.weaponIndex, context.profile)
        if (VehicleLaserRangefinder.enabled(vehicle, context.seatIndex, context.weaponIndex)) {
            return false
        }
        turretGeometricZeroDistanceBlocks = requestedDistanceBlocks
        return true
    }

    fun geometricZeroDistanceBlocks(): Int = turretGeometricZeroDistanceBlocks

    fun requestFcsZero(controller: Entity?, requestSequence: Long): VehicleFcsZeroState {
        return beginFcsZero(controller, requestSequence, savedTerrain = false).join()
    }

    fun requestFcsZeroAsync(controller: Entity?, requestSequence: Long): CompletableFuture<VehicleFcsZeroState> {
        return beginFcsZero(controller, requestSequence, savedTerrain = true)
    }

    private fun beginFcsZero(
        controller: Entity?,
        requestSequence: Long,
        savedTerrain: Boolean
    ): CompletableFuture<VehicleFcsZeroState> {
        fun done(state: VehicleFcsZeroState): CompletableFuture<VehicleFcsZeroState> {
            return CompletableFuture.completedFuture(state)
        }

        val context = resolveLiveTurretContext(controller)
        if (requestSequence < 0L || context == null) {
            return done(
                VehicleFcsZeroState.inactive(
                    vehicle.uuid,
                    fcsZeroRevision,
                    fcsZeroContextEpoch,
                    vehicle.level().gameTime,
                    requestSequence
                )
            )
        }
        if (requestSequence <= fcsZeroLastRequestSequence) {
            return done(fcsZeroState())
        }

        fcsZeroLastRequestSequence = requestSequence
        clearFcsZeroState(forceEpoch = true)
        fcsZeroController = context.controller
        fcsZeroProfile = context.profile
        fcsZeroLevel = vehicle.level()

        if (!VehicleLaserRangefinder.enabled(vehicle, context.seatIndex, context.weaponIndex)) {
            return done(publishFcsResult(context, VehicleFcsZeroStatus.UNSUPPORTED))
        }
        val level = vehicle.level() as? ServerLevel
            ?: return done(publishFcsResult(context, VehicleFcsZeroStatus.UNSUPPORTED))
        val ray = vehicle.resolveVehicleAimCameraRay(context.controller, VehicleAimChannel.TURRET, 1.0f)
            ?: return done(publishFcsResult(context, VehicleFcsZeroStatus.UNSUPPORTED))
        val muzzle = vehicle.resolveMuzzleFrame(context.controller, 1.0f)
            ?.takeIf { it.weaponName == vehicle.getGunName(context.seatIndex, context.weaponIndex) }
            ?: return done(publishFcsResult(context, VehicleFcsZeroStatus.UNSUPPORTED))
        if (!finite(muzzle.position) || !finite(muzzle.direction) || muzzle.direction.lengthSqr() <= MIN_DIRECTION_LENGTH_SQR) {
            return done(publishFcsResult(context, VehicleFcsZeroStatus.UNSUPPORTED))
        }

        publishFcsResult(context, VehicleFcsZeroStatus.INACTIVE)
        val epoch = fcsZeroContextEpoch
        val base = vehicle.getTurretBaseTransformSnapshot(1.0f)
        val snapshot = buildFcsNominalSnapshot(context, muzzle, level)
        if (snapshot == null && !supportsDirectLineRangeZero(context, muzzle, level)) {
            return done(publishFcsResult(context, VehicleFcsZeroStatus.UNSUPPORTED))
        }

        val measureFuture = if (savedTerrain) {
            VehicleLaserRangefinder.measureAsync(level, vehicle, ray.origin, ray.direction, MAX_FCS_ZERO_RANGE_BLOCKS)
        } else {
            CompletableFuture.completedFuture(
                VehicleLaserRangefinder.measure(level, vehicle, ray.origin, ray.direction, MAX_FCS_ZERO_RANGE_BLOCKS)
            )
        }

        return measureFuture.thenApplyAsync(
            { measured ->
                val live = resolveLiveTurretContext(controller)
                if (epoch == fcsZeroContextEpoch &&
                    requestSequence == fcsZeroLastRequestSequence &&
                    live != null &&
                    live.controller === context.controller &&
                    live.profile === context.profile &&
                    live.seatIndex == context.seatIndex &&
                    live.weaponIndex == context.weaponIndex &&
                    vehicle.level() === level
                ) {
                    if (measured == null) {
                        publishFcsResult(context, VehicleFcsZeroStatus.NO_BLOCK_HIT)
                    } else if (snapshot != null) {
                        solveFcsRange(context, ray, muzzle, base, snapshot, measured)
                    } else {
                        solveDirectLineFcsRange(context, ray, base, measured)
                    }
                } else {
                    VehicleFcsZeroState.inactive(
                        vehicle.uuid,
                        fcsZeroRevision,
                        fcsZeroContextEpoch,
                        level.gameTime,
                        requestSequence
                    )
                }
            },
            Executor { action ->
                if (level.server.isSameThread) {
                    action.run()
                } else {
                    level.server.execute(action)
                }
            }
        )
    }

    private fun solveDirectLineFcsRange(
        context: LiveTurretContext,
        ray: VehicleAimCameraRay,
        base: VehicleTransformSnapshot,
        measuredRange: Double
    ): VehicleFcsZeroState {
        if (!measuredRange.isFinite() || measuredRange <= MIN_DIRECTION_LENGTH_SQR || measuredRange > MAX_FCS_ZERO_RANGE_BLOCKS) {
            return publishFcsResult(context, VehicleFcsZeroStatus.NO_SOLUTION, measuredRangeBlocks = measuredRange)
        }
        val target = ray.pointAt(measuredRange)
        val local = base.worldDirectionToLocal(ray.direction.normalize())
        val angles = VehicleAimMath.directionAngles(local.x, local.y, local.z)
        if (!isLaseDirectionAdmissible(context.profile, angles.yaw, angles.pitch)) {
            return publishFcsResult(context, VehicleFcsZeroStatus.NO_SOLUTION, measuredRangeBlocks = measuredRange, source = base)
        }
        return if (finite(target)) {
            publishFcsResult(context, VehicleFcsZeroStatus.SOLUTION, measuredRange, 0.0, base)
        } else {
            publishFcsResult(context, VehicleFcsZeroStatus.NO_SOLUTION, measuredRangeBlocks = measuredRange, source = base)
        }
    }

    private fun solveFcsRange(
        context: LiveTurretContext,
        ray: VehicleAimCameraRay,
        muzzle: VehicleMuzzleFrame,
        base: VehicleTransformSnapshot,
        snapshot: NominalShotSnapshot,
        measuredRange: Double
    ): VehicleFcsZeroState {
        if (!measuredRange.isFinite() || measuredRange <= MIN_DIRECTION_LENGTH_SQR || measuredRange > MAX_FCS_ZERO_RANGE_BLOCKS) {
            return publishFcsResult(context, VehicleFcsZeroStatus.NO_SOLUTION, measuredRangeBlocks = measuredRange)
        }
        val target = ray.pointAt(measuredRange)
        val solution = solveRangeDirection(context, snapshot, base, target)
            ?: return publishFcsResult(context, VehicleFcsZeroStatus.NO_SOLUTION, measuredRangeBlocks = measuredRange, source = base)
        val raw = target.subtract(muzzle.position)
        val elevationOffset = (VehicleAimMath.directionAngles(raw.x, raw.y, raw.z).pitch -
            VehicleAimMath.directionAngles(solution.x, solution.y, solution.z).pitch).toDouble()
        return publishFcsResult(context, VehicleFcsZeroStatus.SOLUTION, measuredRange, elevationOffset, base)
    }

    private fun isLaseDirectionAdmissible(profile: VehicleAimProfile, localYaw: Float, localPitch: Float): Boolean {
        val yawOk = VehicleAimMath.isFullYawRange(profile.minYaw, profile.maxYaw) ||
            (localYaw >= profile.minYaw - LASE_STOP_MARGIN_DEGREES && localYaw <= profile.maxYaw + LASE_STOP_MARGIN_DEGREES)
        val pitchOk = localPitch >= min(profile.minPitch - LASE_STOP_MARGIN_DEGREES, -45.0f) &&
            localPitch <= max(profile.maxPitch + LASE_STOP_MARGIN_DEGREES, 45.0f)
        return yawOk && pitchOk
    }

    private fun solveRangeDirection(
        context: LiveTurretContext,
        snapshot: NominalShotSnapshot,
        base: VehicleTransformSnapshot,
        target: Vec3
    ): Vec3? {
        return VehicleRangeBallistics.solve(snapshot, target) { direction ->
            val local = base.worldDirectionToLocal(direction)
            val angles = VehicleAimMath.directionAngles(local.x, local.y, local.z)
            isLaseDirectionAdmissible(context.profile, angles.yaw, angles.pitch)
        }?.direction
    }

    fun fcsZeroState(): VehicleFcsZeroState {
        return fcsZeroState ?: VehicleFcsZeroState.inactive(
            vehicle.uuid,
            fcsZeroRevision,
            fcsZeroContextEpoch,
            vehicle.level().gameTime,
            fcsZeroLastRequestSequence
        )
    }

    fun onWeaponContextChanged(controller: Entity, seatIndex: Int, previousWeaponIndex: Int, selectedWeaponIndex: Int) {
        clearFcsZeroState()
        val previousProfile = resolveProfile(seatIndex, previousWeaponIndex)
        val selectedProfile = resolveProfile(seatIndex, selectedWeaponIndex)
        if (controller is Player &&
            vehicle.getSeatIndex(controller) == seatIndex &&
            vehicle.getSelectedWeapon(seatIndex) == selectedWeaponIndex &&
            previousProfile != null &&
            selectedProfile != null &&
            sharesPhysicalAimSemantics(previousProfile, selectedProfile) &&
            controller(selectedProfile.channel) === controller
        ) {
            syncTurretGeometricZeroContext(controller, seatIndex, selectedWeaponIndex, selectedProfile)
            val previousSnapshot = snapshots[selectedProfile.channel]
                ?.takeIf { it.seatIndex == seatIndex && it.selectedWeaponIndex == previousWeaponIndex }
            publishContextTransitionBaseline(controller, previousSnapshot)
        } else {
            onControlContextChanged(controller)
        }
    }

    fun consumeClient(payload: String?, receiptPartialTicks: Float = 0.0f) {
        if (!vehicle.level().isClientSide || payload == clientPayload) return
        NetworkTelemetry.recordSystemWork("aim.snapshot.received")
        recordClientAimTrace("RECEIVED", reason = "PAYLOAD_RECEIVED")
        clientPayload = payload ?: ""
        val decoded = VehicleAimSnapshots.decodeStrict(payload)
        if (decoded == null) {
            NetworkTelemetry.recordSystemWork("aim.snapshot.rejected")
            recordClientAimTrace("REJECTED", reason = "MALFORMED")
            return
        }
        NetworkTelemetry.recordSystemWork("aim.snapshot.decoded", decoded.size)
        if (decoded.isEmpty()) {
            snapshots.clear()
            clientPresentationTimeline.clear()
            applyClientActuals()
            recordClientAimTrace("REJECTED", reason = "EMPTY_RESET")
            return
        }

        decoded.forEach { recordClientAimTrace("DECODED", it, "DECODED_PAYLOAD") }
        val activeChannels = EnumSet.noneOf(VehicleAimChannel::class.java)
        decoded.mapTo(activeChannels) { it.channel }

        if (decoded.none { clientPresentationTimeline.canAccept(it) }) {
            decoded.forEach {
                NetworkTelemetry.recordSystemWork("aim.snapshot.rejected")
                recordClientAimTrace("REJECTED", it, "STALE_OR_REORDERED")
            }
            return
        }

        clientPresentationTimeline.retainChannels(activeChannels)
        for (channel in VehicleAimChannel.entries) {
            if (!activeChannels.contains(channel)) {
                snapshots.remove(channel)
            }
        }

        for (snapshot in decoded) {
            if (!clientPresentationTimeline.canAccept(snapshot)) {
                NetworkTelemetry.recordSystemWork("aim.snapshot.rejected")
                recordClientAimTrace("REJECTED", snapshot, "STALE_OR_REORDERED")
                continue
            }
            clientPresentationTimeline.rebindCompatibleContext(
                snapshot.channel,
                snapshot.seatIndex,
                snapshot.selectedWeaponIndex,
                snapshot.mode,
                vehicle.tickCount
            ) { previousWeaponIndex ->
                vehicle.sharesClientPhysicalAimSemantics(snapshot.seatIndex, previousWeaponIndex, snapshot.selectedWeaponIndex)
            }
            if (clientPresentationTimeline.offer(
                    snapshot,
                    vehicle.tickCount,
                    receiptPartialTicks,
                    clientHullBasis(snapshot.channel),
                    clientHullPitchBasis(snapshot.channel)
                )
            ) {
                snapshots[snapshot.channel] = snapshot
                NetworkTelemetry.recordSystemWork("aim.snapshot.admitted")
                recordClientAimTrace("ADMITTED", snapshot, "ADMITTED", clientPresentationEpoch)
            } else {
                NetworkTelemetry.recordSystemWork("aim.snapshot.rejected")
                recordClientAimTrace("REJECTED", snapshot, "TIMELINE_REJECTED")
            }
        }
        applyClientActuals()
    }

    private fun clientHullBasis(channel: VehicleAimChannel): Float {
        return if (channel === VehicleAimChannel.TURRET && vehicle.resolveVehicleFlightStrategy() == null) {
            vehicle.serverYaw
        } else {
            Float.NaN
        }
    }

    private fun clientHullPitchBasis(channel: VehicleAimChannel): Float {
        return if (channel === VehicleAimChannel.TURRET && groundHullBasis()) vehicle.serverPitch else Float.NaN
    }

    private fun groundHullBasis(): Boolean {
        return vehicle.resolveVehicleFlightStrategy() == null && vehicle.engineInfo is EngineInfo.Wheel
    }

    internal fun serverHullBasisAfterServo() {
        if (!vehicle.level().isClientSide && vehicle.resolveVehicleFlightStrategy() == null) {
            vehicle.serverYaw = vehicle.yRot
            if (groundHullBasis()) {
                vehicle.serverPitch = vehicle.xRot
            }
        }
    }

    private fun recordClientAimTrace(
        stage: String,
        snapshot: VehicleAimSnapshot? = null,
        reason: String,
        epoch: Int = clientPresentationEpoch
    ) {
        if (!NetworkTelemetry.isAimPresentationTraceEnabled()) return
        NetworkTelemetry.recordAimPresentationTrace(
            AimPresentationTraceSample(
                stage = stage,
                vehicleId = vehicle.id,
                clientTick = vehicle.tickCount,
                cameraEpoch = 0,
                channelOrdinal = snapshot?.channel?.ordinal ?: -1,
                seatIndex = snapshot?.seatIndex ?: -1,
                selectedWeaponIndex = snapshot?.selectedWeaponIndex ?: -1,
                lowerSequence = snapshot?.sequence ?: -1,
                upperSequence = snapshot?.sequence ?: -1,
                sourceServerTick = snapshot?.serverTick ?: -1L,
                presentationServerTick = snapshot?.serverTick?.toDouble() ?: -1.0,
                presentationEpoch = epoch,
                reason = reason,
                tailHeld = false,
                contextRebound = false,
                lockedDiagnostic = false,
                continuityReprojected = false,
                alpha = 1.0f,
                hasSnapshot = snapshot != null,
                aimYaw = snapshot?.actualYaw ?: 0.0f,
                aimPitch = snapshot?.actualPitch ?: 0.0f,
                presentedYaw = snapshot?.actualYaw ?: 0.0f,
                presentedPitch = snapshot?.actualPitch ?: 0.0f
            )
        )
    }

    internal fun resolveClientPresentationAt(
        channel: VehicleAimChannel,
        seatIndex: Int,
        weaponIndex: Int,
        serverTick: Double
    ): VehicleAimPresentationSample? {
        return clientPresentationTimeline.resolveAt(channel, seatIndex, weaponIndex, serverTick)
    }

    internal fun resolveLatestClientPresentation(
        channel: VehicleAimChannel,
        seatIndex: Int,
        weaponIndex: Int,
        partialTicks: Float,
        presentationServerTick: Double,
        presentedHullYaw: Float = Float.NaN,
        presentedHullPitch: Float = Float.NaN,
        presentedHullRoll: Float = 0.0f,
        turretCustomPitch: Float = 0.0f
    ): VehicleAimPresentationSample? {
        return clientPresentationTimeline.resolveLatest(
            channel,
            seatIndex,
            weaponIndex,
            partialTicks,
            vehicle.tickCount,
            presentationServerTick,
            presentedHullYaw,
            presentedHullPitch,
            presentedHullRoll,
            turretCustomPitch
        )
    }

    internal fun resolveClientChannelPresentationAt(
        channel: VehicleAimChannel,
        serverTick: Double
    ): VehicleAimPresentationSample? {
        return clientPresentationTimeline.resolveChannelAt(channel, serverTick)
    }

    internal fun resolveLatestClientChannelPresentation(
        channel: VehicleAimChannel,
        partialTicks: Float,
        presentationServerTick: Double,
        presentedHullYaw: Float = Float.NaN,
        presentedHullPitch: Float = Float.NaN,
        presentedHullRoll: Float = 0.0f,
        turretCustomPitch: Float = 0.0f
    ): VehicleAimPresentationSample? {
        return clientPresentationTimeline.resolveLatestChannel(
            channel,
            partialTicks,
            vehicle.tickCount,
            presentationServerTick,
            presentedHullYaw,
            presentedHullPitch,
            presentedHullRoll,
            turretCustomPitch
        )
    }

    internal fun rebindCompatibleClientPresentation(
        channel: VehicleAimChannel,
        seatIndex: Int,
        selectedWeaponIndex: Int,
        mode: VehicleAimMode,
        compatible: (Int) -> Boolean
    ): Boolean {
        return clientPresentationTimeline.rebindCompatibleContext(
            channel,
            seatIndex,
            selectedWeaponIndex,
            mode,
            vehicle.tickCount,
            compatible
        )
    }

    internal fun clearClientPresentation() {
        clientPayload = ""
        clientPresentationTimeline.clear()
    }

    internal fun beginClientControllerEpoch(changedChannels: Set<VehicleAimChannel>) {
        clientPresentationTimeline.beginControllerEpoch(changedChannels)
    }

    fun snapshot(seatIndex: Int, weaponIndex: Int): VehicleAimSnapshot? {
        return snapshots.values.firstOrNull { it.seatIndex == seatIndex && it.selectedWeaponIndex == weaponIndex }
    }

    fun snapshot(channel: VehicleAimChannel): VehicleAimSnapshot? = snapshots[channel]

    private fun updateChannel(
        controller: Entity,
        seatIndex: Int,
        weaponIndex: Int,
        profile: VehicleAimProfile,
        proxy: VehicleAimProxy? = null
    ): VehicleAimSnapshot {
        val mode = profile.defaultMode
        if (mode === VehicleAimMode.INACTIVE) {
            if (profile.snapToNeutralWhenInactive) {
                setInactiveNeutral(profile)
            }
            val parentedToTurret = usesTurretParentYawFrame(profile)
            val parentYaw = if (parentedToTurret) Mth.wrapDegrees(vehicle.turretYRot) else 0.0f
            val neutralLocalYaw = VehicleAimMath.applyYawRange(profile.neutralYaw, profile.minYaw, profile.maxYaw)
            val neutralWorldYaw = toPassengerWorldYaw(neutralLocalYaw, parentedToTurret, parentYaw)
            val actualYaw = actualYaw(profile.channel)
            val actualPitch = actualPitch(profile.channel)
            return snapshot(
                profile.channel,
                seatIndex,
                weaponIndex,
                mode,
                neutralWorldYaw,
                profile.neutralPitch,
                actualYaw,
                actualPitch,
                abs(Mth.wrapDegrees(actualYaw - neutralWorldYaw)) <= profile.lockToleranceDegrees &&
                    abs(actualPitch - profile.neutralPitch) <= profile.lockToleranceDegrees
            )
        }

        val rawDesired = proxy?.direction ?: if (profile.channel === VehicleAimChannel.TURRET && vehicle.resolveVehicleFlightStrategy() == null) {
            serverAimLook(controller)
        } else {
            controller.getViewVector(1.0f)
        }
        val hasFcs = proxy == null &&
            profile.channel === VehicleAimChannel.TURRET &&
            VehicleLaserRangefinder.enabled(vehicle, seatIndex, weaponIndex) &&
            vehicle.resolveVehicleFlightStrategy() == null
        val fcsDesired = if (hasFcs) resolveFcsDesiredDirection(controller, seatIndex, weaponIndex, profile, rawDesired) else null
        val convergedDesired = if (fcsDesired != null) {
            null
        } else if (proxy != null) {
            resolveProxyConvergenceDirection(proxy, profile)
        } else {
            resolveSightConvergenceDirection(controller, profile)
                ?: resolveHelicopterStationConvergence(controller, seatIndex, profile)
        }
        val desired = fcsDesired ?: convergedDesired ?: rawDesired
        val laidRangeBlocks = if ((fcsDesired != null || convergedDesired != null) &&
            turretConvergenceRangeTick == vehicle.level().gameTime
        ) {
            turretConvergenceRangeBlocks.toFloat()
        } else {
            Float.NaN
        }

        val stationLocal = profile.directionFrame === VehicleAimDirectionFrame.PASSENGER_STATION_LOCAL
        val stationBase = if (stationLocal) vehicle.getPassengerStationAimBase(1.0f) else null
        val stationAngles = stationBase?.let { VehiclePassengerStationFrame.angles(it, desired) }
        if (stationLocal && stationAngles == null) {
            val yaw = actualYaw(profile.channel)
            val pitch = actualPitch(profile.channel)
            return snapshot(profile.channel, seatIndex, weaponIndex, mode, yaw, pitch, yaw, pitch, false)
        }

        val currentVector = when (profile.channel) {
            VehicleAimChannel.TURRET -> vehicle.getBarrelVector(1.0f)
            VehicleAimChannel.PASSENGER_WEAPON -> vehicle.getPassengerWeaponStationVector(1.0f)
        }

        val parentedToTurret = usesTurretParentYawFrame(profile)
        val parentYaw = if (parentedToTurret) Mth.wrapDegrees(vehicle.turretYRot) else 0.0f
        val previousWorldYaw = actualYaw(profile.channel)
        val previousYaw = toPassengerLocalYaw(previousWorldYaw, parentedToTurret, parentYaw)
        val previousPitch = actualPitch(profile.channel)

        val turretBase = if (profile.channel === VehicleAimChannel.TURRET) vehicle.getTurretBaseTransformSnapshot(1.0f) else null
        val turretDesiredAngles = turretBase?.let {
            val local = it.worldDirectionToLocal(desired)
            VehicleAimMath.directionAngles(local.x, local.y, local.z)
        }

        val stabilizerResidual = turretBase?.takeIf { stationAngles == null }?.let {
            turretStabilizerResidual(controller, seatIndex, it, previousYaw, previousPitch)
        } ?: stationBase?.takeIf {
            stationAngles != null && HelicopterTurretAim.gunner(vehicle.vehicleType, profile.channel, seatIndex)
        }?.let {
            stationStabilizerResidual(controller, seatIndex, it, previousYaw, previousPitch)
        }

        val worldYawDelta = Mth.wrapDegrees(-VehicleVecUtils.getYRotFromVector(desired) + VehicleVecUtils.getYRotFromVector(currentVector)).toFloat()
        val commandPitchDelta = (turretDesiredAngles ?: stationAngles)?.let { it.pitch - previousPitch }
            ?: Mth.wrapDegrees(-VehicleVecUtils.getXRotFromVector(desired) + VehicleVecUtils.getXRotFromVector(currentVector)).toFloat()
        val pitchDelta = commandPitchDelta - (stabilizerResidual?.pitch ?: 0.0f)

        val targetWorldYaw = previousWorldYaw - worldYawDelta
        val commandYaw = (turretDesiredAngles ?: stationAngles)?.yaw
            ?: toPassengerLocalYaw(targetWorldYaw, parentedToTurret, parentYaw)
        val targetYaw = commandYaw - (stabilizerResidual?.yaw ?: 0.0f)
        val commandYawDelta = Mth.wrapDegrees(previousYaw - commandYaw)
        val yawDelta = Mth.wrapDegrees(previousYaw - targetYaw)
        val pitchTarget = previousPitch + pitchDelta

        val closeAimDesired = when {
            stabilizerResidual != null && turretBase != null -> VehicleGunStabilizerMath.closeAimDirection(
                desired,
                stabilizerResidual.spec,
                targetYaw,
                pitchTarget,
                turretBase::localDirectionToWorld
            )
            stabilizerResidual != null && stationBase != null -> VehicleGunStabilizerMath.closeAimDirection(
                desired,
                stabilizerResidual.spec,
                targetYaw,
                pitchTarget
            ) { stationDirectionToWorld(stationBase, it) }
            else -> desired
        }

        val closeAimReachable = isCommandReachable(profile, targetYaw, pitchTarget) &&
            (!hasFcs || fcsZeroState?.hasSolution != true || fcsDesired != null)
        updateCloseAimState(profile, currentVector, closeAimDesired, closeAimReachable)

        val yawStep = vehicle.resolveVehicleAimYawRateDegreesPerSecond(profile.channel, profile.yawRateDegreesPerSecond) *
            closeAimYawMultiplier / TICKS_PER_SECOND
        val pitchStep = vehicle.resolveVehicleAimPitchRateDegreesPerSecond(profile.channel, profile.pitchRateDegreesPerSecond) *
            closeAimPitchMultiplier / TICKS_PER_SECOND

        val zoom = if (zoomController === controller && vehicle.level().gameTime - zoomReceiptTick in 0L..40L) {
            opticalZoom
        } else {
            1.0f
        }
        val snap = profile.channel === VehicleAimChannel.TURRET &&
            closeAimReachable &&
            yawStep > 0.0f &&
            pitchStep > 0.0f &&
            VehicleAimMath.shouldSnap(yawDelta, pitchDelta, zoom)

        val appliedYaw = if (snap) yawDelta else Mth.clamp(yawDelta, -yawStep, yawStep)
        val appliedPitch = if (snap) pitchDelta else Mth.clamp(pitchDelta, -pitchStep, pitchStep)
        val yawChange = if (snap) {
            -appliedYaw
        } else {
            VehicleAimMath.softenDeltaNearRange(previousYaw, -appliedYaw, profile.minYaw, profile.maxYaw, profile.softYawLimitDegrees)
        }
        val pitchChange = if (snap) {
            appliedPitch
        } else {
            VehicleAimMath.softenDeltaNearRange(previousPitch, appliedPitch, profile.minPitch, profile.maxPitch, profile.softPitchLimitDegrees)
        }

        val rangedYaw = VehicleAimMath.applyYawRange(previousYaw + yawChange, profile.minYaw, profile.maxYaw)
        val rangedPitch = Mth.clamp(previousPitch + pitchChange, profile.minPitch, profile.maxPitch)
        val stopped = if (profile.channel === VehicleAimChannel.PASSENGER_WEAPON && !parentedToTurret) {
            vehicle.stopPassengerWeaponSlew(previousYaw, previousPitch, rangedYaw, rangedPitch)
        } else {
            null
        }
        val nextYaw = stopped?.get(0) ?: rangedYaw
        val nextPitch = stopped?.get(1) ?: rangedPitch
        val locked = abs(commandYawDelta - actualAppliedYaw(previousYaw, nextYaw, profile.minYaw, profile.maxYaw)) <= profile.lockToleranceDegrees &&
            abs(commandPitchDelta - (nextPitch - previousPitch)) <= profile.lockToleranceDegrees

        val nextWorldYaw = toPassengerWorldYaw(nextYaw, parentedToTurret, parentYaw)
        val boundedTargetWorldYaw = toPassengerWorldYaw(
            VehicleAimMath.applyYawRange(commandYaw, profile.minYaw, profile.maxYaw),
            parentedToTurret,
            parentYaw
        )
        setActual(profile.channel, nextWorldYaw, nextPitch, profile.minYaw, profile.maxYaw)
        return snapshot(
            profile.channel,
            seatIndex,
            weaponIndex,
            mode,
            boundedTargetWorldYaw,
            Mth.clamp(previousPitch + commandPitchDelta, profile.minPitch, profile.maxPitch),
            nextWorldYaw,
            nextPitch,
            locked,
            laidRangeBlocks
        )
    }

    private fun turretStabilizerResidual(
        controller: Entity,
        seatIndex: Int,
        base: VehicleTransformSnapshot,
        previousYaw: Float,
        previousPitch: Float
    ): StabilizerResidual? {
        val now = vehicle.level().gameTime
        val context = StabilizerContext(controller.uuid, seatIndex)
        val previousBase = if (stabilizerContinuous(turretStabilizerTick, now, turretStabilizerContext, context)) {
            turretStabilizerBase
        } else {
            null
        }
        turretStabilizerBase = base
        turretStabilizerTick = now
        turretStabilizerContext = context

        val spec = if (gunStabilizerSimulationEnabled()) {
            vehicle.resolveVehicleGunStabilizer(VehicleAimChannel.TURRET)
        } else {
            null
        }
        if (spec == null || previousBase == null) {
            turretStabilizer.reset()
            return null
        }

        val disturbance = VehicleGunStabilizerMath.hullDisturbance(
            previousBase::localDirectionToWorld,
            base::worldDirectionToLocal,
            previousYaw,
            previousPitch
        )
        val operational = vehicle.isVehicleGunStabilizerOperational(VehicleAimChannel.TURRET) &&
            !VehicleGunStabilizerMath.overturned(base::localDirectionToWorld)
        turretStabilizer.step(spec, disturbance.yaw, disturbance.pitch, operational)
        return StabilizerResidual(turretStabilizer.yawResidual, turretStabilizer.pitchResidual, spec)
    }

    private fun stationStabilizerResidual(
        controller: Entity,
        seatIndex: Int,
        base: Matrix4d,
        previousYaw: Float,
        previousPitch: Float
    ): StabilizerResidual? {
        val now = vehicle.level().gameTime
        val context = StabilizerContext(controller.uuid, seatIndex)
        val previousBase = if (stabilizerContinuous(stationStabilizerTick, now, stationStabilizerContext, context)) {
            stationStabilizerBase
        } else {
            null
        }
        stationStabilizerBase = Matrix4d(base)
        stationStabilizerTick = now
        stationStabilizerContext = context

        val spec = if (gunStabilizerSimulationEnabled()) {
            vehicle.resolveVehicleGunStabilizer(VehicleAimChannel.PASSENGER_WEAPON)
        } else {
            null
        }
        if (spec == null || previousBase == null) {
            stationStabilizer.reset()
            return null
        }

        val inverse = Matrix4d(base).invert()
        val disturbance = VehicleGunStabilizerMath.hullDisturbance(
            { stationDirectionToWorld(previousBase, it) },
            { stationDirectionToWorld(inverse, it) },
            previousYaw,
            previousPitch
        )
        val operational = vehicle.isVehicleGunStabilizerOperational(VehicleAimChannel.PASSENGER_WEAPON) &&
            !VehicleGunStabilizerMath.overturned { stationDirectionToWorld(base, it) }
        stationStabilizer.step(spec, disturbance.yaw, disturbance.pitch, operational)
        return StabilizerResidual(stationStabilizer.yawResidual, stationStabilizer.pitchResidual, spec)
    }

    private fun stationDirectionToWorld(matrix: Matrix4d, direction: Vec3): Vec3 {
        val out = matrix.transformDirection(Vector3d(direction.x, direction.y, direction.z))
        return Vec3(out.x, out.y, out.z)
    }

    private fun resolveHelicopterStationConvergence(controller: Entity, seatIndex: Int, profile: VehicleAimProfile): Vec3? {
        if (profile.channel !== VehicleAimChannel.PASSENGER_WEAPON ||
            !HelicopterTurretAim.gunner(vehicle.vehicleType, profile.channel, seatIndex)
        ) {
            return null
        }
        val level = vehicle.level() as? ServerLevel ?: return null
        val ray = vehicle.resolveVehicleAimCameraRay(controller, profile.channel, 1.0f) ?: return null
        val stationBase = vehicle.getPassengerStationAimBase(1.0f)
        if (stationBase == null) {
            if (stationFrameFaultReported.add(vehicle.type)) {
                Mod.LOGGER.error(
                    "Helicopter gunner station of {} has no hull-parented station frame (getPassengerStationAimBase): its gun is laid parallel to the gunner's look and its crosshair does not converge on the screen centre",
                    vehicle.type
                )
            }
            return null
        }

        val pivot = Vec3(stationBase.m30(), stationBase.m31(), stationBase.m32())
        val trunnion = vehicle.passengerWeaponStationBarrelPosition ?: Vec3.ZERO
        val weaponIndex = vehicle.getSelectedWeapon(seatIndex)
        val muzzleLocal = if (vehicle.isPassengerWeaponStationWeapon(seatIndex, weaponIndex)) {
            val shootPos = vehicle.getGunData(seatIndex, weaponIndex)?.get(GunProp.SHOOT_POS)
            when (shootPos?.transform) {
                "WeaponStationBarrel" -> shootPos.positions.firstOrNull() ?: Vec3.ZERO
                "WeaponStation" -> (shootPos.positions.firstOrNull() ?: Vec3.ZERO).subtract(trunnion)
                else -> Vec3.ZERO
            }
        } else {
            Vec3.ZERO
        }

        val geometry = VehicleSightConvergence.TurretBoreGeometry(Vec3.ZERO, trunnion, muzzleLocal)
        val invBase = Matrix4d(stationBase).invert()

        fun localTarget(candidateRange: Double): Vec3 {
            val p = ray.pointAt(candidateRange)
            val v = invBase.transformPosition(Vector3d(p.x, p.y, p.z))
            return Vec3(v.x, v.y, v.z)
        }

        val measured = VehicleSightConvergence.measure(level, vehicle, ray.origin, ray.direction, VisiblePopulation.forLevel(level))
        val minReach = ray.origin.distanceTo(pivot) + trunnion.length() + muzzleLocal.length() + VehicleSightConvergence.TURRET_MUZZLE_CLEARANCE_BLOCKS
        val near = max(measured, ray.origin.distanceTo(pivot) + HelicopterTurretAim.STATION_MIN_CONVERGENCE_BEYOND_PIVOT)
        val range = VehicleSightConvergence.nearestLayableRange(
            near,
            max(near, min(minReach, VehicleSightConvergence.MAX_RANGE_BLOCKS))
        ) { candidate ->
            VehicleSightConvergence.solveBoreAngles(geometry, localTarget(candidate), VehicleSightConvergence.TURRET_MUZZLE_CLEARANCE_BLOCKS) != null
        }

        val angles = VehicleSightConvergence.solveBoreAngles(geometry, localTarget(range))
        if (angles != null) {
            val toPoint = stationDirectionToWorld(stationBase, angles.localDirection())
            if (finite(toPoint) && toPoint.lengthSqr() > MIN_DIRECTION_LENGTH_SQR) {
                turretConvergenceRangeBlocks = range
                turretConvergenceRangeTick = vehicle.level().gameTime
                return toPoint.normalize()
            }
        }

        val fallback = ray.pointAt(range).subtract(pivot)
        if (!finite(fallback) || fallback.lengthSqr() <= MIN_DIRECTION_LENGTH_SQR) {
            return null
        }
        turretConvergenceRangeBlocks = range
        turretConvergenceRangeTick = vehicle.level().gameTime
        return fallback.normalize()
    }

    private fun gunStabilizerSimulationEnabled(): Boolean {
        return runCatching { VehicleConfig.GUN_STABILIZER_SIMULATION.get() }.getOrDefault(true)
    }

    private fun usesTurretParentYawFrame(profile: VehicleAimProfile): Boolean {
        return profile.channel === VehicleAimChannel.PASSENGER_WEAPON &&
            !vehicle.isHullParentedPassengerWeaponStation &&
            !VehicleAimMath.isFullYawRange(profile.minYaw, profile.maxYaw)
    }

    private fun toPassengerLocalYaw(worldYaw: Float, parentedToTurret: Boolean, parentYaw: Float): Float {
        return if (parentedToTurret) Mth.wrapDegrees(worldYaw - parentYaw) else worldYaw
    }

    private fun toPassengerWorldYaw(localYaw: Float, parentedToTurret: Boolean, parentYaw: Float): Float {
        return if (parentedToTurret) Mth.wrapDegrees(parentYaw + localYaw) else localYaw
    }

    private fun resolveSightConvergenceDirection(controller: Entity, profile: VehicleAimProfile): Vec3? {
        if (profile.channel !== VehicleAimChannel.TURRET) return null
        val level = vehicle.level() as? ServerLevel ?: return null
        val ray = vehicle.resolveVehicleAimCameraRay(controller, profile.channel, 1.0f) ?: return null
        val measured = VehicleSightConvergence.measure(level, vehicle, ray.origin, ray.direction, VisiblePopulation.forLevel(level))
        val muzzle = vehicle.getShootPos(controller, 1.0f)
        val range = VehicleSightConvergence.turretConvergenceRange(vehicle, muzzle, ray.origin, ray.direction, measured, 1.0f)
        return layTurretBore(muzzle, ray.pointAt(range), range, ray.direction)
    }

    private fun resolveProxyConvergenceDirection(proxy: VehicleAimProxy, profile: VehicleAimProfile): Vec3? {
        val sightOrigin = proxy.sightOrigin ?: return null
        if (profile.channel !== VehicleAimChannel.TURRET) return null
        val level = vehicle.level() as? ServerLevel ?: return null
        val ray = VehicleAimCameraRay.validated(sightOrigin, proxy.direction) ?: return null
        val measured = VehicleSightConvergence.measure(level, vehicle, ray.origin, ray.direction, VisiblePopulation.forLevel(level))
        val gunName = vehicle.getGunName(proxy.seatIndex, proxy.weaponIndex) ?: return null
        val muzzle = vehicle.getShootPos(gunName, 1.0f)
        val range = VehicleSightConvergence.turretConvergenceRange(vehicle, muzzle, ray.origin, ray.direction, measured, 1.0f)
        return layTurretBore(muzzle, ray.pointAt(range), range, ray.direction)
    }

    private fun layTurretBore(muzzle: Vec3, aimPoint: Vec3, range: Double, fallback: Vec3): Vec3 {
        val solved = VehicleSightConvergence.turretBoreThrough(vehicle, muzzle, aimPoint, 1.0f)
        turretConvergenceRangeBlocks = if (solved != null) range else Double.NaN
        turretConvergenceRangeTick = vehicle.level().gameTime
        return solved ?: fallback.normalize()
    }

    private fun resolveFcsDesiredDirection(
        controller: Entity,
        seatIndex: Int,
        weaponIndex: Int,
        profile: VehicleAimProfile,
        rawDesired: Vec3
    ): Vec3? {
        val state = fcsZeroState ?: return null
        if (!state.hasSolution ||
            fcsZeroController !== controller ||
            state.operatorUuid != controller.uuid ||
            state.seatIndex != seatIndex ||
            state.selectedWeaponIndex != weaponIndex ||
            state.weaponName != vehicle.getGunName(seatIndex, weaponIndex) ||
            state.status !== VehicleFcsZeroStatus.SOLUTION
        ) {
            return null
        }

        val range = state.measuredRangeBlocks ?: return null
        val level = vehicle.level() as? ServerLevel ?: return null
        val muzzle = vehicle.resolveMuzzleFrame(controller, 1.0f) ?: return null
        val context = LiveTurretContext(controller, seatIndex, weaponIndex, profile)
        val snapshot = buildFcsNominalSnapshot(context, muzzle, level)
        if (snapshot == null && !supportsDirectLineRangeZero(context, muzzle, level)) {
            return null
        }
        val ray = vehicle.resolveVehicleAimCameraRay(controller, profile.channel, 1.0f) ?: return null
        val laidRange = VehicleSightConvergence.turretConvergenceRange(vehicle, muzzle.position, ray.origin, ray.direction, range, 1.0f)
        val target = ray.pointAt(laidRange)
        if (snapshot == null) {
            val line = muzzle.position.vectorTo(target)
            return if (finite(line) && line.lengthSqr() > MIN_DIRECTION_LENGTH_SQR) {
                layTurretBore(muzzle.position, target, laidRange, line.normalize())
            } else {
                null
            }
        }
        val layDirection = solveFcsLayDirection(snapshot, target) ?: return null
        val aimPoint = muzzle.position.add(layDirection.scale(muzzle.position.distanceTo(target)))
        return layTurretBore(muzzle.position, aimPoint, laidRange, layDirection)
    }

    private fun supportsDirectLineRangeZero(
        context: LiveTurretContext,
        muzzle: VehicleMuzzleFrame,
        level: ServerLevel
    ): Boolean {
        if (!vehicle.computed().hasFCS) return false
        val data = vehicle.getGunData(context.seatIndex, context.weaponIndex) ?: return false
        if (VectorTool.isInLiquid(level, muzzle.position)) return false
        val descriptor = data.get(GunProp.NOMINAL_BALLISTICS)
        if (descriptor != null && !descriptor.supported) return true
        val rawType = data.get(GunProp.PROJECTILE).itemId.trim()
        return rawType.contains("missile") || rawType.contains("atgm")
    }

    private fun buildFcsNominalSnapshot(
        context: LiveTurretContext,
        muzzle: VehicleMuzzleFrame,
        level: ServerLevel
    ): NominalShotSnapshot? {
        val data = vehicle.getGunData(context.seatIndex, context.weaponIndex) ?: return null
        if (Perk.Type.entries.any { data.perk.getInstances(it).isNotEmpty() }) return null

        val descriptor = data.get(GunProp.NOMINAL_BALLISTICS) ?: return null
        if (!descriptor.supported || descriptor.projectileLife < 0) return null

        val projectileType = ResourceLocation.tryParse(descriptor.projectileType.trim()) ?: return null
        val model = resolveFcsNominalModel(projectileType) ?: return null

        val descriptorProfile = descriptor.projectileProfile
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?.let { ResourceLocation.tryParse(it) ?: return null }
        val profileId = data.get(GunProp.PROJECTILE).resolvedProfileId()
            ?.takeIf { ProjectileProfiles.resolve(it) != null }
            ?: descriptorProfile

        if (VectorTool.isInLiquid(level, muzzle.position)) return null

        val ownerMotion = if (data.get(GunProp.ADD_SHOOTER_DELTA_MOVEMENT)) {
            context.controller.rootVehicle.deltaMovement
        } else {
            Vec3.ZERO
        }
        if (!finite(ownerMotion)) return null

        val rocketMotor = profileId?.let { RocketMotorFlight.motorOf(ProjectileProfiles.resolve(it)) }
        val motorFlight = rocketMotor?.let { RocketMotorFlight(it, 0.0, 0.0, muzzle.direction.normalize()) }
        val launchSpeed = if (rocketMotor != null) {
            rocketMotor.exitSpeedMetresPerSecond * 0.32652 / 20.0
        } else {
            NominalProjectileMotion.launchSpeed(data, level, muzzle.position)
        }
        val gravity = if (rocketMotor != null) 0.0 else data.get(GunProp.GRAVITY).toFloat().toDouble()
        if (!launchSpeed.isFinite() || launchSpeed <= 0.0 || !gravity.isFinite() || gravity < 0.0) {
            return null
        }

        val initialMotion = NominalProjectileMotion.initialMotion(muzzle.direction.normalize(), launchSpeed, ownerMotion)
        if (!finite(initialMotion)) return null

        val ownerKinematics = model.ownerDistanceLimitBlocks?.let { limit ->
            val pos = context.controller.position()
            val vel = context.controller.rootVehicle.deltaMovement
            if (!finite(pos) || !finite(vel)) return null
            NominalOwnerKinematics(pos, vel, limit, 0.0)
        }

        val life = VehicleShotPredictionService.effectiveBallisticLifetimeTicks(true, projectileType, descriptor.projectileLife, launchSpeed)
        val horizon = min(life.toLong() + 1L, 480L).toInt()
        if (horizon !in 1..480) return null

        val preliminary = NominalShotSnapshot(
            vehicle.uuid,
            context.seatIndex,
            context.weaponIndex,
            muzzle.weaponName,
            projectileType,
            profileId,
            muzzle,
            launchSpeed,
            ownerMotion,
            initialMotion,
            gravity,
            life,
            horizon,
            MAX_FCS_ZERO_RANGE_BLOCKS,
            model.collision,
            model.motion,
            ownerKinematics,
            motorFlight
        )
        val supportedRange = NominalRelativeTrajectoryCache.get(preliminary).supportedRangeBlocks
        return if (supportedRange.isFinite() && supportedRange > 0.0) {
            preliminary.copy(supportedRangeBlocks = supportedRange)
        } else {
            null
        }
    }

    private fun resolveFcsNominalModel(type: ResourceLocation): FcsNominalModel? {
        return when (type.toString()) {
            "superbwarfare:projectile" -> FcsNominalModel(
                NominalBlockCollisionModel.SBW_PROJECTILE,
                NominalMotionModel.DIRECT_LINEAR_GRAVITY
            )
            "superbwarfare:cannon_shell",
            "superbwarfare:gun_grenade",
            "superbwarfare:small_rocket",
            "superbwarfare:medium_rocket" -> FcsNominalModel(
                NominalBlockCollisionModel.STANDARD_PROJECTILE,
                NominalMotionModel.FAST_THROWABLE_LINEAR_GRAVITY_AIR
            )
            "superbwarfare:small_cannon_shell" -> FcsNominalModel(
                NominalBlockCollisionModel.STANDARD_PROJECTILE,
                NominalMotionModel.FAST_THROWABLE_LINEAR_GRAVITY_AIR,
                4608.0
            )
            else -> null
        }
    }

    private fun publishFcsResult(
        context: LiveTurretContext,
        status: VehicleFcsZeroStatus,
        measuredRangeBlocks: Double? = null,
        elevationOffsetDegrees: Double? = null,
        source: VehicleTransformSnapshot? = null
    ): VehicleFcsZeroState {
        fcsZeroRevision++
        val state = VehicleFcsZeroState(
            vehicleUuid = vehicle.uuid,
            operatorUuid = context.controller.uuid,
            seatIndex = context.seatIndex,
            selectedWeaponIndex = context.weaponIndex,
            weaponName = vehicle.getGunName(context.seatIndex, context.weaponIndex),
            requestSequence = fcsZeroLastRequestSequence,
            revision = fcsZeroRevision,
            contextEpoch = fcsZeroContextEpoch,
            authoritativeServerTick = vehicle.level().gameTime,
            status = status,
            measuredRangeBlocks = measuredRangeBlocks?.takeIf { it.isFinite() && it >= 0.0 },
            elevationOffsetDegrees = elevationOffsetDegrees?.takeIf { it.isFinite() },
            sourceTransformSequence = source?.sequence ?: -1,
            sourceTransformServerTick = source?.serverTick ?: -1L
        )
        fcsZeroState = state
        return state
    }

    private fun syncFcsZeroContext(controller: Entity, seatIndex: Int, weaponIndex: Int, profile: VehicleAimProfile) {
        val state = fcsZeroState ?: return
        if (state.status === VehicleFcsZeroStatus.INACTIVE && fcsZeroController == null) return
        if (fcsZeroController !== controller ||
            fcsZeroLevel !== vehicle.level() ||
            fcsZeroProfile !== profile ||
            state.operatorUuid != controller.uuid ||
            state.seatIndex != seatIndex ||
            state.selectedWeaponIndex != weaponIndex ||
            state.weaponName != vehicle.getGunName(seatIndex, weaponIndex) ||
            profile.channel !== VehicleAimChannel.TURRET ||
            profile.defaultMode !== VehicleAimMode.PLAYER_LOOK_AIM ||
            (state.status !== VehicleFcsZeroStatus.INACTIVE && !VehicleLaserRangefinder.enabled(vehicle, seatIndex, weaponIndex))
        ) {
            clearFcsZeroState()
        }
    }

    private fun clearFcsZeroState(forceEpoch: Boolean = false) {
        if (forceEpoch || fcsZeroState != null || fcsZeroController != null) {
            fcsZeroContextEpoch++
            fcsZeroRevision++
            fcsZeroController = null
            fcsZeroProfile = null
            fcsZeroLevel = null
            fcsZeroState = VehicleFcsZeroState.inactive(
                vehicle.uuid,
                fcsZeroRevision,
                fcsZeroContextEpoch,
                vehicle.level().gameTime,
                fcsZeroLastRequestSequence
            )
        }
    }

    private fun directionFromAngles(yawDegrees: Double, pitchDegrees: Double): Vec3 {
        val yaw = Math.toRadians(yawDegrees)
        val pitch = Math.toRadians(pitchDegrees)
        val horizontal = cos(pitch)
        return Vec3(sin(yaw) * horizontal, -sin(pitch), cos(yaw) * horizontal)
    }

    private fun finite(vector: Vec3): Boolean {
        return vector.x.isFinite() && vector.y.isFinite() && vector.z.isFinite()
    }

    private fun isCommandReachable(profile: VehicleAimProfile, targetYaw: Float, targetPitch: Float): Boolean {
        return (VehicleAimMath.isFullYawRange(profile.minYaw, profile.maxYaw) ||
            targetYaw in profile.minYaw..profile.maxYaw) &&
            targetPitch in profile.minPitch..profile.maxPitch
    }

    private fun updateCloseAimState(
        profile: VehicleAimProfile,
        currentVector: Vec3,
        desired: Vec3,
        commandReachable: Boolean
    ) {
        closeAimYawMultiplier = 1.0f
        closeAimPitchMultiplier = 1.0f
        if (profile.channel !== VehicleAimChannel.TURRET || !commandReachable) return
        val currentLengthSqr = currentVector.lengthSqr()
        val desiredLengthSqr = desired.lengthSqr()
        if (!currentLengthSqr.isFinite() || !desiredLengthSqr.isFinite() ||
            currentLengthSqr <= MIN_DIRECTION_LENGTH_SQR || desiredLengthSqr <= MIN_DIRECTION_LENGTH_SQR
        ) {
            return
        }
        val dot = (currentVector.dot(desired) / sqrt(currentLengthSqr * desiredLengthSqr)).coerceIn(-1.0, 1.0)
        val gain = VehicleAimMath.closeAimMultiplier(Math.toDegrees(acos(dot)))
        closeAimYawMultiplier = gain
        closeAimPitchMultiplier = gain
    }

    private fun snapshot(
        channel: VehicleAimChannel,
        seatIndex: Int,
        weaponIndex: Int,
        mode: VehicleAimMode,
        targetYaw: Float,
        targetPitch: Float,
        actualYaw: Float,
        actualPitch: Float,
        locked: Boolean,
        laidRangeBlocks: Float = Float.NaN
    ): VehicleAimSnapshot {
        snapshotSequence++
        return VehicleAimSnapshot(
            snapshotSequence,
            vehicle.level().gameTime,
            channel,
            seatIndex,
            weaponIndex,
            mode,
            targetYaw,
            targetPitch,
            actualYaw,
            actualPitch,
            locked,
            laidRangeBlocks
        )
    }

    private fun setActual(
        channel: VehicleAimChannel,
        yaw: Float,
        pitch: Float,
        minYaw: Float = -180.0f,
        maxYaw: Float = 180.0f
    ) {
        when (channel) {
            VehicleAimChannel.TURRET -> {
                vehicle.turretYRotO = VehicleAimMath.previousYawForInterpolation(vehicle.turretYRot, yaw, minYaw, maxYaw)
                vehicle.turretXRotO = vehicle.turretXRot
                vehicle.turretYRot = yaw
                vehicle.turretXRot = pitch
                vehicle.setTurretYRotLock(Mth.wrapDegrees(yaw - vehicle.turretYRotO))
            }
            VehicleAimChannel.PASSENGER_WEAPON -> {
                vehicle.gunYRotO = VehicleAimMath.previousYawForInterpolation(vehicle.gunYRot, yaw, minYaw, maxYaw)
                vehicle.gunXRotO = vehicle.gunXRot
                vehicle.gunYRot = yaw
                vehicle.gunXRot = pitch
            }
        }
    }

    private fun stow(channel: VehicleAimChannel): VehicleAimSnapshot? {
        val seatIndex = when (channel) {
            VehicleAimChannel.TURRET -> if (vehicle.hasTurret()) vehicle.getTurretControllerIndex() else -1
            VehicleAimChannel.PASSENGER_WEAPON -> if (vehicle.hasPassengerWeaponStation()) vehicle.getPassengerWeaponStationControllerIndex() else -1
        }
        if (seatIndex < 0) return null

        val yaw: Float
        val pitch: Float
        when (channel) {
            VehicleAimChannel.TURRET -> {
                yaw = stowedAngle(-vehicle.turretMaxYaw, -vehicle.turretMinYaw)
                pitch = stowedAngle(-vehicle.turretMaxPitch, -vehicle.turretMinPitch)
                vehicle.turretYRotO = yaw
                vehicle.turretXRotO = pitch
                vehicle.turretYRot = yaw
                vehicle.turretXRot = pitch
                vehicle.setTurretYRotLock(0.0f)
            }
            VehicleAimChannel.PASSENGER_WEAPON -> {
                val baseYaw = if (!vehicle.isHullParentedPassengerWeaponStation && vehicle.hasTurret()) {
                    Mth.wrapDegrees(vehicle.turretYRot)
                } else {
                    0.0f
                }
                yaw = Mth.wrapDegrees(baseYaw + stowedAngle(-vehicle.passengerWeaponMaxYaw, -vehicle.passengerWeaponMinYaw))
                pitch = stowedAngle(-vehicle.passengerWeaponMaxPitch, -vehicle.passengerWeaponMinPitch)
                vehicle.gunYRotO = yaw
                vehicle.gunXRotO = pitch
                vehicle.gunYRot = yaw
                vehicle.gunXRot = pitch
            }
        }
        return snapshot(
            channel,
            seatIndex,
            vehicle.getSelectedWeapon(seatIndex).coerceAtLeast(0),
            VehicleAimMode.INACTIVE,
            yaw,
            pitch,
            yaw,
            pitch,
            true
        )
    }

    private fun isTurretReloadStowed(): Boolean {
        if (!vehicle.hasTurret()) return false
        val seatIndex = vehicle.getTurretControllerIndex()
        val weaponIndex = if (seatIndex >= 0) vehicle.getSelectedWeapon(seatIndex).coerceAtLeast(0) else 0
        return vehicle.isVehicleAimChannelReloadStowed(weaponIndex)
    }

    private fun slewToReloadStow(): VehicleAimSnapshot? {
        val seatIndex = vehicle.getTurretControllerIndex()
        if (seatIndex < 0) return null
        val weaponIndex = vehicle.getSelectedWeapon(seatIndex).coerceAtLeast(0)
        val profile = if (controller(VehicleAimChannel.TURRET) is Player) {
            resolveProfile(seatIndex, weaponIndex)?.takeIf { it.channel === VehicleAimChannel.TURRET }
        } else {
            null
        }

        val minYaw = profile?.minYaw ?: -vehicle.turretMaxYaw
        val maxYaw = profile?.maxYaw ?: -vehicle.turretMinYaw
        val minPitch = profile?.minPitch ?: -vehicle.turretMaxPitch
        val maxPitch = profile?.maxPitch ?: -vehicle.turretMinPitch
        val targetYaw = stowedAngle(minYaw, maxYaw)
        val targetPitch = stowedAngle(minPitch, maxPitch)
        val step = stepReloadStow(
            vehicle.turretYRot,
            vehicle.turretXRot,
            targetYaw,
            targetPitch,
            minYaw,
            maxYaw,
            minPitch,
            maxPitch,
            vehicle.resolveVehicleAimYawRateDegreesPerSecond(
                VehicleAimChannel.TURRET,
                profile?.yawRateDegreesPerSecond ?: abs(vehicle.turretTurnYSpeed)
            ),
            vehicle.resolveVehicleAimPitchRateDegreesPerSecond(
                VehicleAimChannel.TURRET,
                profile?.pitchRateDegreesPerSecond ?: abs(vehicle.turretTurnXSpeed)
            ),
            profile?.lockToleranceDegrees ?: 0.25f
        )
        turretStabilizer.reset()
        setActual(VehicleAimChannel.TURRET, step.nextYaw, step.nextPitch, minYaw, maxYaw)
        return snapshot(
            VehicleAimChannel.TURRET,
            seatIndex,
            weaponIndex,
            profile?.defaultMode ?: VehicleAimMode.INACTIVE,
            targetYaw,
            targetPitch,
            step.nextYaw,
            step.nextPitch,
            step.locked
        )
    }

    private fun setInactiveNeutral(profile: VehicleAimProfile) {
        val parentedToTurret = usesTurretParentYawFrame(profile)
        val parentYaw = if (parentedToTurret) Mth.wrapDegrees(vehicle.turretYRot) else 0.0f
        val yaw = toPassengerWorldYaw(
            VehicleAimMath.applyYawRange(profile.neutralYaw, profile.minYaw, profile.maxYaw),
            parentedToTurret,
            parentYaw
        )
        val pitch = Mth.clamp(profile.neutralPitch, profile.minPitch, profile.maxPitch)
        when (profile.channel) {
            VehicleAimChannel.TURRET -> {
                vehicle.turretYRotO = yaw
                vehicle.turretXRotO = pitch
                vehicle.turretYRot = yaw
                vehicle.turretXRot = pitch
                vehicle.setTurretYRotLock(0.0f)
            }
            VehicleAimChannel.PASSENGER_WEAPON -> {
                vehicle.gunYRotO = yaw
                vehicle.gunXRotO = pitch
                vehicle.gunYRot = yaw
                vehicle.gunXRot = pitch
            }
        }
    }

    private fun actualYaw(channel: VehicleAimChannel): Float {
        return when (channel) {
            VehicleAimChannel.TURRET -> vehicle.turretYRot
            VehicleAimChannel.PASSENGER_WEAPON -> vehicle.gunYRot
        }
    }

    private fun actualPitch(channel: VehicleAimChannel): Float {
        return when (channel) {
            VehicleAimChannel.TURRET -> vehicle.turretXRot
            VehicleAimChannel.PASSENGER_WEAPON -> vehicle.gunXRot
        }
    }

    private fun applyClientActuals() {
        for (snapshot in snapshots.values) {
            if (vehicle.shouldApplyClientAimChannel(snapshot.channel)) {
                setActual(snapshot.channel, snapshot.actualYaw, snapshot.actualPitch)
            }
        }
    }

    private fun publishContextTransitionBaseline(controller: Entity, preservedPhysicalState: VehicleAimSnapshot? = null) {
        if (writeContextTransitionBaseline(controller, preservedPhysicalState)) {
            ensurePassiveParentTurretSnapshot()
            vehicle.publishVehicleAimSnapshots(VehicleAimSnapshots.encode(snapshots.values))
        }
    }

    private fun writeContextTransitionBaseline(controller: Entity, preservedPhysicalState: VehicleAimSnapshot? = null): Boolean {
        if (vehicle.level().isClientSide || vehicle.isWreck || controller !is Player) return false
        val seatIndex = vehicle.getSeatIndex(controller)
        if (seatIndex < 0) return false
        val weaponIndex = vehicle.getSelectedWeapon(seatIndex)
        val profile = resolveProfile(seatIndex, weaponIndex) ?: return false
        if (controller(profile.channel) != controller) return false

        val yaw = actualYaw(profile.channel)
        val pitch = actualPitch(profile.channel)
        val preserved = preservedPhysicalState?.takeIf { it.channel === profile.channel }
        val laidRangeBlocks = (preserved ?: snapshots[profile.channel])
            ?.takeIf { it.seatIndex == seatIndex }
            ?.laidRangeBlocks
            ?: Float.NaN

        snapshots[profile.channel] = snapshot(
            profile.channel,
            seatIndex,
            weaponIndex,
            profile.defaultMode,
            preserved?.targetYaw ?: yaw,
            preserved?.targetPitch ?: pitch,
            yaw,
            pitch,
            false,
            laidRangeBlocks
        )
        return true
    }

    private fun publishRemainingContextBaselines() {
        if (vehicle.level().isClientSide || vehicle.isWreck) return
        var wroteBaseline = false
        var removedStaleChannel = false
        for (channel in VehicleAimChannel.entries) {
            val remainingController = controller(channel)
            if (remainingController == null) {
                if (snapshots.remove(channel) != null) {
                    removedStaleChannel = true
                }
            } else if (writeContextTransitionBaseline(remainingController)) {
                wroteBaseline = true
            }
        }
        if (wroteBaseline || removedStaleChannel) {
            ensurePassiveParentTurretSnapshot()
            vehicle.publishVehicleAimSnapshots(VehicleAimSnapshots.encode(snapshots.values))
        }
    }

    private fun sharesPhysicalAimSemantics(previous: VehicleAimProfile, selected: VehicleAimProfile): Boolean {
        return previous.channel === selected.channel &&
            previous.directionFrame === selected.directionFrame &&
            previous.yawRateDegreesPerSecond == selected.yawRateDegreesPerSecond &&
            previous.pitchRateDegreesPerSecond == selected.pitchRateDegreesPerSecond &&
            previous.minYaw == selected.minYaw &&
            previous.maxYaw == selected.maxYaw &&
            previous.minPitch == selected.minPitch &&
            previous.maxPitch == selected.maxPitch &&
            previous.softYawLimitDegrees == selected.softYawLimitDegrees &&
            previous.softPitchLimitDegrees == selected.softPitchLimitDegrees &&
            previous.defaultMode === selected.defaultMode &&
            previous.snapToNeutralWhenInactive == selected.snapToNeutralWhenInactive &&
            previous.neutralYaw == selected.neutralYaw &&
            previous.neutralPitch == selected.neutralPitch &&
            previous.geometricZeroDistanceBlocks == selected.geometricZeroDistanceBlocks
    }

    private fun resolveLiveTurretContext(controller: Entity?): LiveTurretContext? {
        if (vehicle.level().isClientSide ||
            controller !is Player ||
            controller.vehicle !== vehicle ||
            controller.level() !== vehicle.level() ||
            !controller.isAlive ||
            vehicle.isRemoved ||
            vehicle.isWreck ||
            vehicle.resolveVehicleFlightStrategy() != null ||
            controller(VehicleAimChannel.TURRET) !== controller
        ) {
            return null
        }
        val seatIndex = vehicle.getSeatIndex(controller)
        if (seatIndex < 0) return null
        val weaponIndex = vehicle.getSelectedWeapon(seatIndex)
        val profile = resolveProfile(seatIndex, weaponIndex) ?: return null
        return if (profile.channel === VehicleAimChannel.TURRET && profile.defaultMode === VehicleAimMode.PLAYER_LOOK_AIM) {
            LiveTurretContext(controller, seatIndex, weaponIndex, profile)
        } else {
            null
        }
    }

    private fun syncTurretGeometricZeroContext(controller: Entity, seatIndex: Int, weaponIndex: Int, profile: VehicleAimProfile) {
        if (profile.channel === VehicleAimChannel.TURRET &&
            profile.defaultMode === VehicleAimMode.PLAYER_LOOK_AIM &&
            vehicle.resolveVehicleFlightStrategy() == null
        ) {
            if (turretGeometricZeroController !== controller ||
                turretGeometricZeroSeatIndex != seatIndex ||
                turretGeometricZeroProfile == null ||
                !sharesPhysicalAimSemantics(turretGeometricZeroProfile!!, profile)
            ) {
                turretGeometricZeroDistanceBlocks = profile.geometricZeroDistanceBlocks
            }
            turretGeometricZeroController = controller
            turretGeometricZeroSeatIndex = seatIndex
            turretGeometricZeroProfile = profile
        } else {
            resetTurretGeometricZeroState()
        }
    }

    private fun resetTurretGeometricZeroState() {
        turretGeometricZeroDistanceBlocks = VehicleAimProfile.DEFAULT_GEOMETRIC_ZERO_DISTANCE_BLOCKS
        turretGeometricZeroController = null
        turretGeometricZeroSeatIndex = -1
        turretGeometricZeroProfile = null
    }

    private fun publishPassiveStampedFlightChannels() {
        if (!vehicle.usesStampedFlightPresentation()) return
        for (channel in VehicleAimChannel.entries) {
            if (snapshots.containsKey(channel)) continue
            val hasMount = when (channel) {
                VehicleAimChannel.TURRET -> vehicle.hasTurret()
                VehicleAimChannel.PASSENGER_WEAPON -> vehicle.hasPassengerWeaponStation()
            }
            if (!hasMount) continue
            val seatIndex = when (channel) {
                VehicleAimChannel.TURRET -> vehicle.getTurretControllerIndex()
                VehicleAimChannel.PASSENGER_WEAPON -> vehicle.getPassengerWeaponStationControllerIndex()
            }
            if (seatIndex < 0) continue
            val weapon = vehicle.getSelectedWeapon(seatIndex)
            if (weapon >= 0 && vehicle.getGunName(seatIndex, weapon) != null) {
                val yaw = actualYaw(channel)
                val pitch = actualPitch(channel)
                snapshots[channel] = snapshot(channel, seatIndex, weapon, VehicleAimMode.INACTIVE, yaw, pitch, yaw, pitch, false)
            }
        }
    }

    private fun ensurePassiveParentTurretSnapshot() {
        if (!snapshots.containsKey(VehicleAimChannel.PASSENGER_WEAPON) || !vehicle.hasTurret()) return
        val currentTick = vehicle.level().gameTime
        val turretSnapshot = snapshots[VehicleAimChannel.TURRET]
        if (turretSnapshot == null || turretSnapshot.serverTick != currentTick) {
            val seatIndex = vehicle.getTurretControllerIndex()
            val weaponIndex = vehicle.getSelectedWeapon(seatIndex)
            if (seatIndex >= 0 && weaponIndex >= 0 && vehicle.getGunName(seatIndex, weaponIndex) != null) {
                val yaw = actualYaw(VehicleAimChannel.TURRET)
                val pitch = actualPitch(VehicleAimChannel.TURRET)
                snapshots[VehicleAimChannel.TURRET] = snapshot(
                    VehicleAimChannel.TURRET,
                    seatIndex,
                    weaponIndex,
                    VehicleAimMode.INACTIVE,
                    yaw,
                    pitch,
                    yaw,
                    pitch,
                    false
                )
            }
        }
    }

    private fun resolveProfile(seatIndex: Int, weaponIndex: Int): VehicleAimProfile? {
        val profile = vehicle.resolveVehicleAimProfile(seatIndex, weaponIndex) ?: return null
        return if (profile.directionFrame !== VehicleAimDirectionFrame.PASSENGER_STATION_LOCAL ||
            vehicle.isPassengerStationLocalAim(seatIndex, weaponIndex)
        ) {
            profile
        } else {
            null
        }
    }

    private fun controller(channel: VehicleAimChannel): Entity? {
        return when (channel) {
            VehicleAimChannel.TURRET -> vehicle.getNthEntity(vehicle.getTurretControllerIndex())
            VehicleAimChannel.PASSENGER_WEAPON -> vehicle.getNthEntity(vehicle.getPassengerWeaponStationControllerIndex())
        }
    }

    private fun actualAppliedYaw(previousYaw: Float, nextYaw: Float, minYaw: Float, maxYaw: Float): Float {
        return if (VehicleAimMath.isFullYawRange(minYaw, maxYaw)) Mth.wrapDegrees(previousYaw - nextYaw) else previousYaw - nextYaw
    }

    companion object {
        private val stationFrameFaultReported = ConcurrentHashMap.newKeySet<Any>()
        private const val TICKS_PER_SECOND = 20.0f
        private const val RELOAD_STOW_MIN_YAW_RATE_DPS = 225.0f
        private const val RELOAD_STOW_MIN_PITCH_RATE_DPS = 90.0f
        private const val MIN_DIRECTION_LENGTH_SQR = 1.0E-12
        private const val MAX_FCS_ZERO_RANGE_BLOCKS = 8192.0
        private const val LASE_STOP_MARGIN_DEGREES = 15.0f
        private const val LOCAL_YAW_TOLERANCE_DEGREES = 1.0E-4
        private const val PITCH_LIMIT_EPSILON = 1.0E-4f

        internal fun serverAimLook(controller: Entity): Vec3 {
            return VehicleAimMath.viewDirection(controller.xRot, controller.yRot)
        }

        internal fun stabilizerContinuous(
            previousTick: Long,
            now: Long,
            previousContext: StabilizerContext?,
            context: StabilizerContext
        ): Boolean {
            return previousTick == now - 1L && previousContext == context
        }

        internal fun solveFcsLayDirection(snapshot: NominalShotSnapshot, target: Vec3): Vec3? {
            return VehicleRangeBallistics.solve(snapshot, target)?.direction
        }

        internal fun stowedAngle(minimum: Float, maximum: Float): Float {
            return if (minimum <= maximum) Mth.clamp(0.0f, minimum, maximum) else 0.0f
        }

        internal fun stepReloadStow(
            previousYaw: Float,
            previousPitch: Float,
            targetYaw: Float,
            targetPitch: Float,
            minYaw: Float,
            maxYaw: Float,
            minPitch: Float,
            maxPitch: Float,
            yawRateDegreesPerSecond: Float,
            pitchRateDegreesPerSecond: Float,
            lockToleranceDegrees: Float
        ): ReloadStowStep {
            val fullYaw = VehicleAimMath.isFullYawRange(minYaw, maxYaw)
            val yawError = if (fullYaw) Mth.wrapDegrees(targetYaw - previousYaw) else targetYaw - previousYaw
            val pitchError = targetPitch - previousPitch
            val yawStep = max(yawRateDegreesPerSecond, RELOAD_STOW_MIN_YAW_RATE_DPS) / TICKS_PER_SECOND
            val pitchStep = max(pitchRateDegreesPerSecond, RELOAD_STOW_MIN_PITCH_RATE_DPS) / TICKS_PER_SECOND
            val nextYaw = VehicleAimMath.applyYawRange(previousYaw + Mth.clamp(yawError, -yawStep, yawStep), minYaw, maxYaw)
            val nextPitch = Mth.clamp(previousPitch + Mth.clamp(pitchError, -pitchStep, pitchStep), minPitch, maxPitch)
            val yawRemaining = if (fullYaw) Mth.wrapDegrees(targetYaw - nextYaw) else targetYaw - nextYaw
            return ReloadStowStep(
                nextYaw,
                nextPitch,
                abs(yawRemaining) <= lockToleranceDegrees && abs(targetPitch - nextPitch) <= lockToleranceDegrees
            )
        }

        internal data class ReloadStowStep(
            val nextYaw: Float,
            val nextPitch: Float,
            val locked: Boolean
        )
    }

    private data class FcsNominalModel(
        val collision: NominalBlockCollisionModel,
        val motion: NominalMotionModel,
        val ownerDistanceLimitBlocks: Double? = null
    )

    private data class LiveTurretContext(
        val controller: Entity,
        val seatIndex: Int,
        val weaponIndex: Int,
        val profile: VehicleAimProfile
    )

    internal data class StabilizerContext(
        val controller: UUID,
        val seatIndex: Int
    )

    private class StabilizerResidual(
        val yaw: Float,
        val pitch: Float,
        val spec: VehicleGunStabilizerSpec
    )
}
