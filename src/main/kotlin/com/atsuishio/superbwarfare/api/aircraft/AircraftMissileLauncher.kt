package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.aircraft.AircraftHelmetSight.Line
import com.atsuishio.superbwarfare.api.aircraft.MissileMotorTable.Entry
import com.atsuishio.superbwarfare.api.aircraft.MissileMotorTable.Seeker
import com.atsuishio.superbwarfare.api.projectile.PhysicalRocketFlight
import com.atsuishio.superbwarfare.compat.ffa.AircraftFfaBridge
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.blast.ExternalMunitionBlasts
import com.google.gson.JsonObject
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import org.joml.Vector3d
import java.lang.reflect.Method
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

object AircraftMissileLauncher {
    private val AIR_TO_AIR_MODES: Set<String> = setOf("INFRARED", "ACTIVE_RADAR", "SEMI_ACTIVE_RADAR")
    private const val AIR_TO_AIR_LIFETIME_TICKS: Int = 2400

    private val api: Api? by lazy {
        runCatching {
            val cls = Class.forName("dev.ballistics.AircraftMissileHooks")
            val update = cls.getMethod(
                "updateLock",
                Entity::class.java,
                Entity::class.java,
                String::class.java,
                Vec3::class.java,
                String::class.java,
                Int::class.javaPrimitiveType,
                Double::class.javaPrimitiveType,
                Double::class.javaPrimitiveType
            )
            val launch = cls.getMethod(
                "launch",
                Entity::class.java,
                Entity::class.java,
                String::class.java,
                Vec3::class.java,
                Vec3::class.java,
                String::class.java,
                Int::class.javaPrimitiveType,
                Double::class.javaPrimitiveType,
                Double::class.javaPrimitiveType,
                Double::class.javaPrimitiveType
            )
            val launchProfile = runCatching {
                cls.getMethod(
                    "launch",
                    Entity::class.java,
                    Entity::class.java,
                    String::class.java,
                    Vec3::class.java,
                    Vec3::class.java,
                    String::class.java,
                    Int::class.javaPrimitiveType,
                    Double::class.javaPrimitiveType,
                    Double::class.javaPrimitiveType,
                    Double::class.javaPrimitiveType,
                    CompoundTag::class.java
                )
            }.getOrNull()
            val clear = cls.getMethod("clearLock", Entity::class.java)
            val clearChannel = cls.getMethod("clearLock", Entity::class.java, String::class.java)
            val state = cls.getMethod("getLockState", Entity::class.java, String::class.java)
            val physicalMotor = runCatching { cls.getMethod("supportsPhysicalMotorV1") }.getOrNull()
            val motorModel = runCatching { cls.getMethod("supportsMissileMotorV1") }.getOrNull()
            val updateSeeker = runCatching {
                cls.getMethod(
                    "updateLockSeeker",
                    Entity::class.java,
                    Entity::class.java,
                    String::class.java,
                    Vec3::class.java,
                    Vec3::class.java,
                    Double::class.javaPrimitiveType,
                    String::class.java,
                    Int::class.javaPrimitiveType,
                    Double::class.javaPrimitiveType,
                    Double::class.javaPrimitiveType,
                    CompoundTag::class.java
                )
            }.getOrNull()
            val seekerLock = runCatching { cls.getMethod("supportsSeekerLockV1") }.getOrNull()
            Api(
                update = update,
                launch = launch,
                launchProfile = launchProfile,
                clear = clear,
                clearChannel = clearChannel,
                state = state,
                physicalMotor = physicalMotor,
                motorModel = motorModel,
                updateSeeker = updateSeeker,
                seekerLock = seekerLock
            )
        }.onFailure {
            Mod.LOGGER.warn("FFA aircraft missile hooks are unavailable; aircraft missiles cannot lock or launch", it)
        }.getOrNull()
    }

    private const val FAILURE_LOG_INTERVAL_MS: Long = 10000L
    private val lastFailureLog = ConcurrentHashMap<String, Long>()

    fun guidance(store: JsonObject): Guidance? {
        val g = store.getAsJsonObject("Guidance") ?: return null
        val mode = g.get("Mode").asString
        val ticks = g.get("LockTicks").asDouble
        val range = g.get("Range").asDouble
        val cone = g.get("ConeDegrees").asDouble
        val vulnerability = g.get("CountermeasureVulnerability").asDouble

        require(mode in setOf("ACTIVE_RADAR", "SEMI_ACTIVE_RADAR", "INFRARED", "ANTI_RADIATION", "GROUND_INFRARED", "ACTIVE_SURFACE_RADAR"))
        require(ticks.isFinite() && ticks == floor(ticks) && ticks in 0.0..200.0)
        if (mode in setOf("INFRARED", "GROUND_INFRARED")) {
            require(ticks >= 1.0)
        }
        require(range.isFinite() && range in 16.0..5000.0 && cone.isFinite() && cone in 1.0..120.0)
        require(vulnerability.isFinite() && vulnerability in 0.0..2.0)

        return Guidance(
            mode = mode,
            lockTicks = ticks.toInt(),
            range = range.coerceAtMost(AircraftMobileRadar.ffaMaxRange.toDouble()),
            cone = cone,
            vulnerability = vulnerability
        )
    }

    private fun ffaMaxCone(): Double = if (AircraftFfaBridge.supportsOverhaulV1()) 120.0 else 60.0

    private fun logFailure(operation: String, failure: Throwable) {
        val now = System.currentTimeMillis()
        val last = lastFailureLog[operation]
        if (last == null || now - last >= FAILURE_LOG_INTERVAL_MS) {
            lastFailureLog[operation] = now
            Mod.LOGGER.warn("FFA aircraft missile hook '{}' failed (repeats suppressed for {} s)", operation, 10L, failure)
        }
    }

    internal fun visualModel(store: JsonObject): String? {
        val model = store.get("Model")?.asString ?: return null
        if (store.get("MissileId")?.asString == "igla") return "heli_igla"
        return Regex("berts_vehicle_pack:custom_geo/aircraft_stores/([a-z0-9_]+)\\.geo\\.json")
            .matchEntire(model)
            ?.groupValues
            ?.getOrNull(1)
    }

    private fun forward(vehicle: VehicleEntity): Vec3 {
        val d = vehicle.getVehicleTransform(1.0f).transformDirection(Vector3d(0.0, 0.0, 1.0)).normalize()
        return Vec3(d.x, d.y, d.z)
    }

    fun clear(vehicle: VehicleEntity) {
        runCatching {
            api?.clear?.invoke(null, vehicle)
        }
    }

    fun clear(vehicle: VehicleEntity, channel: String) {
        runCatching {
            api?.clearChannel?.invoke(null, vehicle, channel)
        }
    }

    fun state(vehicle: VehicleEntity, channel: String): CompoundTag {
        return runCatching {
            api?.state?.invoke(null, vehicle, channel) as? CompoundTag ?: CompoundTag()
        }.getOrElse { CompoundTag() }
    }

    fun update(vehicle: VehicleEntity, player: ServerPlayer, channel: String, store: JsonObject, line: Line? = null): Int {
        return runCatching {
            val g = guidance(store) ?: return -1
            if (!AircraftArmamentManager.antiRadiationReceiverAvailable(vehicle, store) || !physicalFlightAvailable(store)) {
                clear(vehicle, channel)
                return -1
            }
            val seeker = seeker(store)
            val seekerMethod = api?.updateSeeker
            if (seeker != null && seekerMethod != null) {
                val nose = forward(vehicle)
                val cueLine = line?.takeIf { it.cue }
                val effectiveCone = effectiveSeekerHalfCone(store, seeker, vehicle).coerceAtMost(ffaMaxCone())
                val seekerTag = effectiveSeekerTag(store, seeker, vehicle)
                return seekerMethod.invoke(
                    null,
                    vehicle,
                    player,
                    channel,
                    nose,
                    cueLine?.forward ?: nose,
                    cueLine?.coneDegrees ?: 0.0,
                    g.mode,
                    g.lockTicks,
                    g.range,
                    effectiveCone,
                    seekerTag
                ) as? Int ?: -1
            }
            api?.update?.invoke(
                null,
                vehicle,
                player,
                channel,
                line?.forward ?: forward(vehicle),
                g.mode,
                g.lockTicks,
                g.range,
                (line?.coneDegrees ?: g.cone).coerceAtMost(ffaMaxCone())
            ) as? Int ?: -1
        }.onFailure { logFailure("update", it) }.getOrDefault(-1)
    }

    internal fun seeker(
        store: JsonObject,
        supports: () -> Boolean = {
            runCatching { api?.seekerLock?.invoke(null) == true }.getOrDefault(false)
        }
    ): Seeker? {
        val mode = store.getAsJsonObject("Guidance")?.get("Mode")?.asString ?: return null
        if (mode !in AIR_TO_AIR_MODES) return null
        val motor = MissileMotorTable.resolve(store) ?: return null
        val s = motor.seeker ?: return null
        if ((s.kind == "RADAR") != (mode != "INFRARED")) return null
        return if (supports()) s else null
    }

    internal fun effectiveSeekerHalfCone(store: JsonObject, seeker: Seeker, vehicle: VehicleEntity? = null): Double {
        if (seeker.kind == "RADAR" || (seeker.radarDesignation && vehicle != null && radarOn(vehicle))) {
            return seeker.lockAngleMaxDegrees.coerceIn(1.0, 120.0)
        }
        val g = guidance(store)
        return max(
            seeker.fovDegrees / 2.0,
            max(
                min(seeker.lockAngleMaxDegrees, g?.cone ?: seeker.lockAngleMaxDegrees),
                min(seeker.gimbalDegrees, 15.0)
            )
        ).coerceIn(1.0, 120.0)
    }

    internal fun effectiveSeekerTag(
        store: JsonObject,
        seeker: Seeker,
        vehicle: VehicleEntity? = null,
        allowGroundSam: Boolean = false
    ): CompoundTag {
        val tag = seeker.toTag()
        tag.putDouble("FovDegrees", seeker.fovDegrees)
        val halfCone = effectiveSeekerHalfCone(store, seeker, vehicle)
        tag.putDouble("LockAngleMaxDegrees", max(seeker.lockAngleMaxDegrees, halfCone))
        tag.putDouble("GimbalDegrees", max(seeker.gimbalDegrees, halfCone))
        val seekerClass = MissileSeekerClasses.resolve(store)
        val rearAspectOnly = seekerClass?.rearAspectOnly == true
        val uncaged = seeker.kind == "RADAR" ||
            !rearAspectOnly ||
            (seeker.radarDesignation && vehicle != null && radarOn(vehicle))
        val warmUp = if (seeker.warmUpSeconds > 0.0) {
            seeker.warmUpSeconds
        } else if (seeker.kind == "IR" && seeker.lockSeconds == 0.0) {
            0.35
        } else {
            0.0
        }
        tag.putDouble("SearchConeDegrees", halfCone)
        tag.putBoolean("Uncaged", uncaged)
        tag.putBoolean("RearAspectOnly", rearAspectOnly)
        if (warmUp > 0.0) {
            tag.putDouble("WarmUpSeconds", warmUp)
        }
        if (allowGroundSam) {
            tag.putBoolean("AllowGroundSam", true)
        }
        return tag
    }

    @JvmOverloads
    fun seekerDisplayCone(store: JsonObject, vehicle: VehicleEntity? = null): Double? {
        val s = seeker(store) ?: return null
        return effectiveSeekerHalfCone(store, s, vehicle)
    }

    fun seekerFovDegrees(store: JsonObject): Double? = seeker(store)?.fovDegrees

    fun seekerLockCone(store: JsonObject): Double? = seeker(store)?.lockAngleMaxDegrees?.coerceIn(0.0, 120.0)

    internal fun radarOn(vehicle: VehicleEntity): Boolean {
        val enabled = AircraftArmamentManager.definition(vehicle)
            ?.getAsJsonObject("Radar")
            ?.get("Enabled")
            ?.asBoolean == true
        return enabled && !vehicle.persistentData.getBoolean("FfaRadarOff")
    }

    fun updateToward(vehicle: VehicleEntity, player: ServerPlayer, channel: String, forward: Vec3, store: JsonObject): Int {
        return runCatching {
            val g = guidance(store) ?: return -1
            if (!AircraftArmamentManager.antiRadiationReceiverAvailable(vehicle, store) || !physicalFlightAvailable(store)) {
                clear(vehicle, channel)
                return -1
            }
            api?.update?.invoke(
                null,
                vehicle,
                player,
                channel,
                forward,
                g.mode,
                g.lockTicks,
                g.range,
                g.cone.coerceAtMost(ffaMaxCone())
            ) as? Int ?: -1
        }.onFailure { logFailure("updateToward", it) }.getOrDefault(-1)
    }

    fun updateTowardSeeker(
        vehicle: VehicleEntity,
        player: ServerPlayer,
        channel: String,
        forward: Vec3,
        store: JsonObject,
        allowGroundSam: Boolean = true
    ): Int {
        return runCatching {
            val g = guidance(store) ?: return -1
            if (!AircraftArmamentManager.antiRadiationReceiverAvailable(vehicle, store) || !physicalFlightAvailable(store)) {
                clear(vehicle, channel)
                return -1
            }
            val seeker = seeker(store)
            val seekerMethod = api?.updateSeeker
            if (seeker != null && seekerMethod != null) {
                return seekerMethod.invoke(
                    null,
                    vehicle,
                    player,
                    channel,
                    forward,
                    forward,
                    0.0,
                    g.mode,
                    g.lockTicks,
                    g.range,
                    effectiveSeekerHalfCone(store, seeker, vehicle).coerceAtMost(ffaMaxCone()),
                    effectiveSeekerTag(store, seeker, vehicle, allowGroundSam)
                ) as? Int ?: -1
            }
            updateToward(vehicle, player, channel, forward, store)
        }.onFailure { logFailure("updateTowardSeeker", it) }.getOrDefault(-1)
    }

    fun available(): Boolean = api?.launchProfile != null

    internal fun physicalFlightAvailable(
        store: JsonObject,
        supports: () -> Boolean = {
            runCatching { api?.physicalMotor?.invoke(null) == true }.getOrDefault(false)
        }
    ): Boolean {
        val flight = store.getAsJsonObject("Flight")
        return flight == null || !flight.has("PhysicalMotor") || supports()
    }

    fun launchAt(
        vehicle: VehicleEntity,
        player: ServerPlayer,
        channel: String,
        origin: Vec3,
        forward: Vec3,
        store: JsonObject
    ): Boolean {
        return runCatching {
            val g = guidance(store) ?: return false
            if (!AircraftArmamentManager.antiRadiationReceiverAvailable(vehicle, store) || !physicalFlightAvailable(store)) {
                return false
            }
            val profile = flightProfile(store, launchMotor(store))
            profile.putDouble("LauncherRadarConeDeg", 180.0)
            MissileSeekerClasses.writeIfKinematic(profile, store, MissileMotorTable.resolve(store))
            val tnt = ExternalMunitionBlasts.storeCharge(store)
            val method = api?.launchProfile ?: return false
            IncomingMissileWarning.launch(vehicle.level(), g.mode, lockedTarget(vehicle, channel)) {
                ExternalMunitionBlasts.launch(
                    vehicle.level(),
                    tnt,
                    ExternalMunitionBlasts.storeShapedBlast(store),
                    ExternalMunitionBlasts.storeHitClass(store)
                ) {
                    method.invoke(
                        null,
                        vehicle,
                        player,
                        channel,
                        origin,
                        forward,
                        g.mode,
                        g.lockTicks,
                        g.range,
                        g.cone.coerceAtMost(ffaMaxCone()),
                        g.vulnerability,
                        profile
                    ) == true
                }
            }
        }.onFailure { logFailure("launchAt", it) }.getOrDefault(false)
    }

    private fun lockedTarget(vehicle: VehicleEntity, channel: String): UUID? {
        val state = state(vehicle, channel)
        return if (state.hasUUID("TargetUUID")) state.getUUID("TargetUUID") else null
    }

    private fun launchMotor(store: JsonObject): Entry? {
        val entry = MissileMotorTable.resolve(store) ?: return null
        val supported = runCatching { api?.motorModel?.invoke(null) == true }.getOrDefault(false)
        return if (supported) entry else null
    }

    internal fun flightProfile(store: JsonObject, motor: Entry? = null): CompoundTag {
        val flight = store.getAsJsonObject("Flight")
        val profile = CompoundTag()
        val usesTableMotor = (flight == null || !flight.has("PhysicalMotor")) && motor != null
        val enforceTurnCap = flight?.get("EnforceTurnDegreesCap")
            ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isBoolean }
            ?.asBoolean
            ?: false

        for (key in listOf(
            "InitialSpeed",
            "MaxSpeed",
            "AccelerationPerTick",
            "TurnDegreesPerSecond",
            "Damage",
            "BlastRadius",
            "MaxLoadFactorG",
            "BodyTurnLimitScale"
        )) {
            if ((key != "TurnDegreesPerSecond" || !usesTableMotor || enforceTurnCap) && flight != null) {
                flight.get(key)?.let { profile.putDouble(key, it.asDouble) }
            }
        }

        visualModel(store)?.let { profile.putString("VisualModel", it) }

        flight?.getAsJsonObject("PhysicalMotor")?.let {
            profile.put("PhysicalMotor", PhysicalRocketFlight.parseConfiguration(it).toTag())
        }

        flight?.get("LifetimeTicks")?.let { el ->
            require(el.isJsonPrimitive && el.asJsonPrimitive.isNumber)
            val ticks = el.asBigDecimal.intValueExact()
            require(ticks in 20..4800)
            profile.putInt("LifetimeTicks", ticks)
        }

        if (usesTableMotor) {
            motor!!.writeTo(profile)
            val category = store.get("Category")?.asString
            val mode = store.getAsJsonObject("Guidance")?.get("Mode")?.asString
            val isAirToAir = category == "AIR_TO_AIR" || (category == null && (mode == null || mode in AIR_TO_AIR_MODES))
            if (isAirToAir ||
                category == "GROUND_SAM" ||
                mode in setOf("GROUND_INFRARED", "GROUND_SEMI_ACTIVE_RADAR", "GROUND_ACTIVE_RADAR", "GROUND_SACLOS")
            ) {
                profile.putBoolean("LoftEnabled", false)
            }
            if (!isAirToAir) {
                val authoredG = flight?.get("MaxLoadFactorG")?.asDouble ?: 0.0
                profile.putDouble("MaxLoadFactorG", max(authoredG, motor.maxLoadFactorG))
                if (motor.peakMach <= 1.0 && motor.cornerMach > 1.0) {
                    profile.putDouble("CornerMach", 1.0)
                }
            }
        }

        return profile
    }

    internal fun applyAirToAirLifetimeDefault(profile: CompoundTag, mode: String) {
        if (mode in AIR_TO_AIR_MODES && !profile.contains("LifetimeTicks")) {
            profile.putInt("LifetimeTicks", AIR_TO_AIR_LIFETIME_TICKS)
        }
    }

    fun launch(
        vehicle: VehicleEntity,
        player: ServerPlayer,
        channel: String,
        mount: Vec3,
        store: JsonObject,
        launchOffset: Vec3? = null,
        launchForward: Vec3? = null
    ): Boolean {
        return runCatching {
            val g = guidance(store) ?: return false
            if (!AircraftArmamentManager.antiRadiationReceiverAvailable(vehicle, store) || !physicalFlightAvailable(store)) {
                return false
            }
            val offset = launchOffset ?: if (store.has("LaunchOffset")) {
                requireNotNull(AircraftArmamentRegistry.vector(store.get("LaunchOffset")))
            } else {
                Vec3.ZERO
            }
            val local = mount.add(offset)
            val worldOrigin = vehicle.getVehicleTransform(1.0f).transformPosition(Vector3d(local.x, local.y, local.z))
            val profile = flightProfile(store, launchMotor(store))
            val radarCone = AircraftArmamentManager.definition(vehicle)
                ?.getAsJsonObject("Radar")
                ?.get("ConeDeg")
                ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }
                ?.asDouble
                ?.takeIf { it.isFinite() && it in 10.0..180.0 }
                ?: 60.0
            profile.putDouble("LauncherRadarConeDeg", radarCone)
            applyAirToAirLifetimeDefault(profile, g.mode)
            MissileSeekerClasses.writeIfKinematic(profile, store, MissileMotorTable.resolve(store))

            val tnt = ExternalMunitionBlasts.storeCharge(store)
            val method = if (profile.isEmpty) api?.launch else api?.launchProfile
            val direction = launchForward
                ?.takeIf { it.x.isFinite() && it.y.isFinite() && it.z.isFinite() && it.lengthSqr() > 1.0E-6 }
                ?.normalize()
                ?: forward(vehicle)
            val seeker = MissileMotorTable.resolve(store)?.seeker
            val effectiveCone = max(
                g.cone,
                max(seeker?.gimbalDegrees ?: 0.0, seeker?.lockAngleMaxDegrees ?: 0.0)
            ).coerceIn(1.0, ffaMaxCone())
            val args = arrayOf<Any>(
                vehicle,
                player,
                channel,
                Vec3(worldOrigin.x, worldOrigin.y, worldOrigin.z),
                direction,
                g.mode,
                g.lockTicks,
                g.range,
                effectiveCone,
                g.vulnerability
            )

            IncomingMissileWarning.launch(vehicle.level(), g.mode, lockedTarget(vehicle, channel)) {
                ExternalMunitionBlasts.launch(
                    vehicle.level(),
                    tnt,
                    ExternalMunitionBlasts.storeShapedBlast(store),
                    ExternalMunitionBlasts.storeHitClass(store)
                ) {
                    if (method == api?.launchProfile) {
                        method?.invoke(null, *args, profile) == true
                    } else {
                        method?.invoke(null, *args) == true
                    }
                }
            }
        }.onFailure { logFailure("launch", it) }.getOrDefault(false)
    }

    private data class Api(
        val update: Method,
        val launch: Method,
        val launchProfile: Method?,
        val clear: Method,
        val clearChannel: Method,
        val state: Method,
        val physicalMotor: Method?,
        val motorModel: Method?,
        val updateSeeker: Method?,
        val seekerLock: Method?
    )

    data class Guidance(
        val mode: String,
        val lockTicks: Int,
        val range: Double,
        val cone: Double,
        val vulnerability: Double
    )
}
