package com.atsuishio.superbwarfare.client.model.entity

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.Mod.Companion.loc
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimOpticalCameraPolicy
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimReticleProfileProvider
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearProfile
import com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearProfiles
import com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearRenderState
import com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearSide
import com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearTrackEvaluator
import com.atsuishio.superbwarfare.client.renderer.vehicle.TrackRenderMode
import com.atsuishio.superbwarfare.client.renderer.vehicle.VehicleRenderPartSnapshot
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource
import com.atsuishio.superbwarfare.tools.ResourceOnceLogger
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import software.bernie.geckolib.core.animatable.GeoAnimatable
import software.bernie.geckolib.core.animatable.model.CoreGeoBone
import software.bernie.geckolib.core.animation.AnimationState
import software.bernie.geckolib.model.GeoModel
import java.util.IdentityHashMap
import java.util.regex.Pattern

open class VehicleModel<T> : GeoModel<T>() where T : VehicleEntity, T : GeoAnimatable {
    protected var leftWheelRot = 0f
    protected var rightWheelRot = 0f
    protected var leftTrack = 0f
    protected var rightTrack = 0f

    protected var turretYRot = 0f
    protected var turretXRot = 0f
    protected var barrelPitch = 0f
    protected var recoilShake = 0f
    protected var passengerWeaponStationYaw = 0f
    protected var passengerWeaponStationPitchRadians = 0f
    protected var nativeTurretHidden = false
    protected var rudderRotation = 0f
    protected var runningGearTrackAnimationLength = 1
    protected var runningGearProfile: RunningGearProfile? = null
    private val profiledTrackPose = FloatArray(4)

    protected var hideForTurretControllerWhileZooming = false
    protected var hideForPassengerWeaponStationControllerWhileZooming = false

    private val LOGGER = ResourceOnceLogger()

    override fun getAnimationResource(vehicle: T): ResourceLocation? {
        return getDefault(vehicle).model.animation
    }

    protected var modelCache: ResourceLocation? = null

    override fun getModelResource(vehicle: T): ResourceLocation? {
        if (RenderHelper.isInGui()) {
            return getDefault(vehicle).model.model
        }

        val lodLevel = getLODLevel(vehicle)
        val lodModel: ResourceLocation? = getDefault(vehicle).model.getLODModel(lodLevel)

        if (lodModel == null) {
            if (modelCache != null) {
                return modelCache
            }

            LOGGER.log(vehicle) { logger -> logger.error("failed to load model for {}!", vehicle) }
            val loc = loc("geo/" + EntityType.getKey(vehicle.type).path + ".geo.json")
            modelCache = loc
            return loc
        }

        modelCache = lodModel
        return lodModel
    }

    fun getPreciseModelResource(vehicle: T): ResourceLocation? = getDefault(vehicle).model.model

    protected var textureCache: ResourceLocation? = null

    override fun getTextureResource(vehicle: T): ResourceLocation? {
        if (RenderHelper.isInGui()) {
            return getDefault(vehicle).model.texture
        }

        val lodLevel = getLODLevel(vehicle)
        val lodTexture: ResourceLocation? = getDefault(vehicle).model.getLODTexture(lodLevel)

        if (lodTexture == null) {
            if (textureCache != null) {
                return textureCache
            }

            LOGGER.log(vehicle) { logger -> logger.error("failed to load texture for {}!", vehicle) }
            val loc = loc("textures/entity/" + EntityType.getKey(vehicle.type).path + ".png")
            textureCache = loc
            return loc
        }

        textureCache = lodTexture
        return lodTexture
    }

    fun getPreciseTextureResource(vehicle: T): ResourceLocation? = getDefault(vehicle).model.texture

    fun getLODLevel(vehicle: T): Int {
        val defaultData: DefaultVehicleResource = getDefault(vehicle)
        val model = defaultData.model
        if (defaultData.lodDistance == null || defaultData.lodDistance.list.isEmpty() || !model.hasLOD()) return 0

        val player: Player? = Minecraft.getInstance().player
        if (player == null || player.isScoping) return 0

        val distance = player.position().distanceTo(vehicle.position())
        for (i in defaultData.lodDistance.list.indices) {
            if (distance <= defaultData.lodDistance.list[i]) {
                return i
            }
        }

        return Int.MAX_VALUE
    }

    fun interface TransformContext<T> where T : VehicleEntity, T : GeoAnimatable {
        fun transform(bone: CoreGeoBone, vehicle: T, animationState: AnimationState<T>)
    }

    private val transformsByBoneSet = mutableMapOf<List<String>, List<Pair<String, TransformContext<T>>>>()
    private val transformsByFirstBone = IdentityHashMap<Any, Pair<Int, List<Pair<String, TransformContext<T>>>>>()
    private var trackPoseCacheLeft = FloatArray(0)
    private var trackPoseCacheRight = FloatArray(0)
    private var trackPoseCacheProfile: Any? = null

    open fun collectTransform(boneName: String): TransformContext<T>? {
        if (boneName == "root") {
            return TransformContext { bone, _, _ ->
                bone.isHidden = hideForTurretControllerWhileZooming
            }
        }

        if (boneName == "passengerWeaponStation") {
            return TransformContext { bone, _, _ ->
                bone.isHidden = hideForPassengerWeaponStationControllerWhileZooming
            }
        }

        if (boneName == "laser") {
            return TransformContext { bone, vehicle, state ->
                bone.scaleZ = 10 * vehicle.laserLength
                val scale = Mth.lerp(
                    state.partialTick,
                    vehicle.laserScaleO,
                    vehicle.laserScale
                ).coerceAtMost(1.2f)

                bone.scaleX = scale
                bone.scaleY = scale
            }
        }

        when (boneName) {
            "base" -> {
                return TransformContext { bone, vehicle, _ ->
                    val a = vehicle.yawWhileShoot
                    val r = (Mth.abs(a) - 90f) / 90f

                    val r2 = if (Mth.abs(a) <= 90f) {
                        a / 90f
                    } else {
                        if (a < 0) {
                            -(180f + a) / 90f
                        } else {
                            (180f - a) / 90f
                        }
                    }

                    bone.posX = r2 * recoilShake * 0.5f
                    bone.posZ = r * recoilShake * 1f
                    bone.rotX = r * recoilShake * Mth.DEG_TO_RAD
                    bone.rotZ = r2 * recoilShake * Mth.DEG_TO_RAD
                }
            }

            "turret" -> {
                return TransformContext { bone, _, _ ->
                    bone.rotY = turretYRot * Mth.DEG_TO_RAD
                    val turretLaser = animationProcessor.getBone("turretLaser")
                    turretLaser?.rotY = bone.rotY

                    bone.isHidden = nativeTurretHidden
                }
            }

            "barrel" -> {
                return TransformContext { bone, _, _ ->
                    bone.rotX = barrelPitch * Mth.DEG_TO_RAD

                    val barrelLaser = animationProcessor.getBone("barrelLaser")
                    barrelLaser?.rotX = bone.rotX
                }
            }

            "passengerWeaponStationYaw" -> {
                return TransformContext { bone, _, _ ->
                    bone.rotY = passengerWeaponStationYaw * Mth.DEG_TO_RAD
                }
            }

            "passengerWeaponStationPitch" -> {
                return TransformContext { bone, _, _ ->
                    bone.rotX = passengerWeaponStationPitchRadians
                }
            }
        }

        val trackMatcher = TRACK_PATTERN.matcher(boneName)
        if (trackMatcher.matches()) {
            val isRot = trackMatcher.group("type") == "Rot"
            val isL = trackMatcher.group("direction") == "L"
            val index = trackMatcher.group("id").toInt()

            return if (isRot) {
                TransformContext { bone, _, _ ->
                    val hasProfile = profiledTrackPoseInto(isL, index)
                    bone.rotX = if (hasProfile) {
                        profiledTrackPose[2] * Mth.DEG_TO_RAD
                    } else {
                        -getBoneRotX(
                            wrap(
                                (if (isL) leftTrack else rightTrack) + getTrackDistance() * index,
                                runningGearTrackAnimationLength
                            )
                        ) * Mth.DEG_TO_RAD
                    }
                    bone.scaleZ = if (hasProfile) profiledTrackPose[3] else 1f
                }
            } else {
                TransformContext { bone, _, _ ->
                    if (profiledTrackPoseInto(isL, index)) {
                        bone.posY = profiledTrackPose[0]
                        bone.posZ = profiledTrackPose[1]
                    } else {
                        val t = wrap(
                            (if (isL) leftTrack else rightTrack) + getTrackDistance() * index,
                            runningGearTrackAnimationLength
                        )
                        bone.posY = getBoneMoveY(t)
                        bone.posZ = getBoneMoveZ(t)
                    }
                }
            }
        }

        val wheelMatcher = WHEEL_PATTERN.matcher(boneName)
        if (wheelMatcher.matches()) {
            val isL = wheelMatcher.group("direction") == "L"

            return if (boneName.endsWith("Turn")) {
                TransformContext { bone, _, _ ->
                    bone.rotX = 1.5f * (if (isL) leftWheelRot else rightWheelRot)
                    bone.rotY = rudderRotation
                }
            } else {
                TransformContext { bone, _, _ ->
                    bone.rotX = 1.5f * (if (isL) leftWheelRot else rightWheelRot)
                }
            }
        }

        return null
    }

    override fun setCustomAnimations(vehicle: T, instanceId: Long, animationState: AnimationState<T>) {
        val registered = animationProcessor.registeredBones
        val first = registered.firstOrNull()
        val cachedSet = first?.let { transformsByFirstBone[it] }?.takeIf { it.first == registered.size }

        val transforms = cachedSet?.second ?: transformsByBoneSet.getOrPut(registered.map { it.name }) {
            buildList {
                animationProcessor.registeredBones.forEach { bone ->
                    val name = bone.name
                    try {
                        val transform = collectTransform(name)
                        if (transform != null) {
                            add(name to transform)
                        }
                    } catch (exception: Exception) {
                        Mod.LOGGER.error("failed to collect transform for vehicle {} bone {}:", vehicle, name, exception)
                    }
                }
            }
        }

        if (first != null && cachedSet == null) {
            transformsByFirstBone[first] = registered.size to transforms
        }

        val partialTick = animationState.partialTick
        val parts = VehicleRenderPartSnapshot.capture(vehicle, partialTick)
        val runningGear = RunningGearRenderState.capture(vehicle, partialTick)
        runningGearProfile = RunningGearProfiles.resolve(vehicle)

        leftWheelRot = runningGear.leftWheelRotation
        rightWheelRot = runningGear.rightWheelRotation
        leftTrack = runningGear.leftTrackPhase
        rightTrack = runningGear.rightTrackPhase
        turretYRot = parts.turretWorldYawDegrees
        turretXRot = parts.turretPitchDegrees
        barrelPitch = parts.barrelPitchDegrees
        recoilShake = parts.recoilShake
        passengerWeaponStationYaw = parts.stationYawRelativeToTurretDegrees
        passengerWeaponStationPitchRadians = parts.stationPitchRadians
        nativeTurretHidden = parts.turretHiddenByVehicleState
        rudderRotation = runningGear.rudderRotation
        runningGearTrackAnimationLength = runningGear.trackAnimationLength

        val minecraft = Minecraft.getInstance()
        val localPlayer = minecraft.player
        val turretSeat = vehicle.turretControllerIndex
        val turretWeapon = turretSeat.takeIf { it >= 0 }?.let { vehicle.getSelectedWeapon(it) } ?: -1
        val reticleProvider = vehicle as? VehicleAimReticleProfileProvider
        val turretOpticalPolicy = reticleProvider?.getVehicleAimReticleRole(turretSeat, turretWeapon)?.opticalCameraPolicy
        val hideTypedBvpRoot = if (reticleProvider != null) {
            turretOpticalPolicy === VehicleAimOpticalCameraPolicy.WEAPON_ATTACHMENT
        } else {
            hideForTurretControllerWhileZooming()
        }

        val stationSeat = vehicle.passengerWeaponStationControllerIndex
        val stationWeapon = stationSeat.takeIf { it >= 0 }?.let { vehicle.getSelectedWeapon(it) } ?: -1
        val stationOpticalPolicy = reticleProvider?.getVehicleAimReticleRole(stationSeat, stationWeapon)?.opticalCameraPolicy
        val hideTypedBvpStation = if (reticleProvider != null) {
            stationOpticalPolicy === VehicleAimOpticalCameraPolicy.WEAPON_ATTACHMENT
        } else {
            hideForPassengerWeaponStationControllerWhileZooming()
        }

        hideForTurretControllerWhileZooming =
            ClientEventHandler.zoomVehicle &&
            minecraft.options.cameraType === CameraType.FIRST_PERSON &&
            vehicle.getNthEntity(turretSeat) === localPlayer &&
            hideTypedBvpRoot

        hideForPassengerWeaponStationControllerWhileZooming =
            ClientEventHandler.zoomVehicle &&
            minecraft.options.cameraType === CameraType.FIRST_PERSON &&
            vehicle.getNthEntity(stationSeat) === localPlayer &&
            hideTypedBvpStation

        transforms.forEach { (name, transform) ->
            val bone = animationProcessor.getBone(name)
            if (bone != null) {
                transform.transform(bone, vehicle, animationState)
            }
        }
    }

    open fun hideForTurretControllerWhileZooming() = false

    open fun hideForPassengerWeaponStationControllerWhileZooming() = hideForTurretControllerWhileZooming()

    open fun getBoneRotX(t: Float) = t
    open fun getBoneMoveY(t: Float) = t
    open fun getBoneMoveZ(t: Float) = t
    open fun getTrackDistance() = 2f

    private fun profiledTrackPoseInto(left: Boolean, index: Int): Boolean {
        val profile = runningGearProfile?.trackRender ?: return false
        if (profile.mode != TrackRenderMode.LINKS) {
            return false
        }

        val side = if (left) RunningGearSide.LEFT else RunningGearSide.RIGHT
        val phase = RunningGearTrackEvaluator.normalizePhase(
            if (left) leftTrack else rightTrack,
            runningGearTrackAnimationLength
        ) * profile.side(side).direction

        if (trackPoseCacheProfile !== profile) {
            trackPoseCacheLeft.fill(Float.NaN)
            trackPoseCacheRight.fill(Float.NaN)
            trackPoseCacheProfile = profile
        }

        var cache = if (left) trackPoseCacheLeft else trackPoseCacheRight
        val base = index * 5
        if (index >= 0 && base + 4 < cache.size && cache[base] == phase) {
            System.arraycopy(cache, base + 1, profiledTrackPose, 0, 4)
            return true
        }

        RunningGearTrackEvaluator.linkPoseInto(profile, side, index, phase, profiledTrackPose, 0)
        if (index in 0 until 4096) {
            if (base + 4 >= cache.size) {
                val newSize = maxOf(base + 5, cache.size * 2)
                val grown = FloatArray(newSize) { Float.NaN }
                System.arraycopy(cache, 0, grown, 0, cache.size)
                cache = grown
                if (left) {
                    trackPoseCacheLeft = grown
                } else {
                    trackPoseCacheRight = grown
                }
            }
            cache[base] = phase
            System.arraycopy(profiledTrackPose, 0, cache, base + 1, 4)
        }

        return true
    }

    protected fun wrap(value: Float, range: Int) = ((value % range) + range) % range

    companion object {
        private fun <T> getDefault(vehicle: T): DefaultVehicleResource where T : VehicleEntity, T : GeoAnimatable {
            return VehicleResource.getDefault(vehicle)
        }

        val TRACK_PATTERN: Pattern = Pattern.compile("^track(?<type>Mov|Rot)(?<direction>[LR])(?<id>\\d+)$")
        val WHEEL_PATTERN: Pattern = Pattern.compile("^wheel(?<direction>[LR]).*$")
    }
}
