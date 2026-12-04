package com.atsuishio.superbwarfare.api.vehicle.render

import com.atsuishio.superbwarfare.api.aircraft.AircraftCountermeasures
import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections
import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentation
import com.atsuishio.superbwarfare.api.vehicle.pose.VehiclePoseSnapshot
import com.atsuishio.superbwarfare.client.renderer.AircraftCountermeasureEffects
import com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearRenderState
import com.atsuishio.superbwarfare.client.renderer.vehicle.VehicleRenderPartSnapshot
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import java.util.IdentityHashMap
import java.util.UUID
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt

internal class FarVehicleCopyRegistry<K, V>(private val capacity: Int) {
    private val entries = IdentityHashMap<K, V?>()

    init {
        require(capacity > 0)
    }

    @Synchronized
    fun contains(key: K): Boolean = entries.containsKey(key)

    @Synchronized
    operator fun get(key: K): V? = entries[key]

    @Synchronized
    fun size(): Int = entries.size

    @Synchronized
    fun register(key: K) {
        check(entries.containsKey(key) || entries.size < capacity) { "Far vehicle copy capacity exceeded" }
        entries[key] = null
    }

    @Synchronized
    fun update(key: K, value: V) {
        check(entries.containsKey(key)) { "Unregistered far vehicle copy" }
        entries[key] = value
    }

    @Synchronized
    fun remove(key: K) {
        entries.remove(key)
    }

    @Synchronized
    fun clear() {
        entries.clear()
    }

    @Synchronized
    fun find(predicate: (K) -> Boolean): K? = entries.keys.firstOrNull(predicate)
}

object FarVehicleCopies {
    const val SURFACE_DAMAGE_KEY: String = "sbw_surface_damage"
    const val SECTIONS_KEY: String = "sbw_sections"
    const val COUNTERMEASURE_KEY: String = "sbw_cm"

    private val copies = FarVehicleCopyRegistry<VehicleEntity, FarVehiclePresentation>(256)
    private val visualRadii = IdentityHashMap<VehicleEntity, Double>()

    fun find(id: UUID): VehicleEntity? = copies.find { it.uuid == id }

    @JvmStatic
    fun isRadarEmitting(snapshot: FarVehicleSnapshot): Boolean {
        val raw = snapshot.visualData[COUNTERMEASURE_KEY] ?: return false
        val parts = raw.split(',')
        return parts.size >= 4 && parts[3] == "1"
    }

    @JvmStatic
    fun isCopy(vehicle: VehicleEntity): Boolean = copies.contains(vehicle)

    @JvmStatic
    fun frame(vehicle: VehicleEntity): FarVehiclePresentation? = copies[vehicle]

    fun register(vehicle: VehicleEntity) {
        require(vehicle.level().isClientSide && vehicle.level().getEntity(vehicle.id) !== vehicle)
        copies.register(vehicle)
        val contact = vehicle.computed().aircraftTerrainContact
        if (contact != null) {
            val boxes = listOf(contact.fuselage, contact.landingGear)
            val hx = boxes.maxOf { max(abs(it.minimum.x), abs(it.maximum.x)) }
            val hy = boxes.maxOf { max(abs(it.minimum.y), abs(it.maximum.y)) }
            val hz = boxes.maxOf { max(abs(it.minimum.z), abs(it.maximum.z)) }
            visualRadii[vehicle] = sqrt(hx * hx + hy * hy + hz * hz)
        }
    }

    fun visualBounds(vehicle: VehicleEntity): AABB? {
        val radius = visualRadii[vehicle] ?: return null
        return AABB(
            vehicle.x - radius,
            vehicle.y - radius,
            vehicle.z - radius,
            vehicle.x + radius,
            vehicle.y + radius,
            vehicle.z + radius
        )
    }

    fun remove(vehicle: VehicleEntity) {
        copies.remove(vehicle)
        visualRadii.remove(vehicle)
    }

    fun clear() {
        copies.clear()
        visualRadii.clear()
    }

    fun capture(vehicle: VehicleEntity): FarVehicleSnapshot {
        require(!vehicle.level().isClientSide)
        val pose = vehicle.getVehiclePoseSnapshot(1.0f).copy(
            yawDegrees = vehicle.yRot,
            anchor = vehicle.position()
        )
        val rawParts = VehicleRenderPartSnapshot.capture(vehicle, vehicle.yRot, 1.0f)
        val controllerIndex = vehicle.turretControllerIndex
        val selectedWeapon = if (controllerIndex >= 0) vehicle.getSelectedWeapon(controllerIndex) else -1
        val barrelPitchOverride = if (!vehicle.isWreck &&
            controllerIndex >= 0 &&
            selectedWeapon >= 0 &&
            vehicle.getNthEntity(controllerIndex) is Player &&
            vehicle.getGunName(controllerIndex, selectedWeapon) == "GrenadeLauncher" &&
            vehicle.resolveVehicleAimProfile(controllerIndex, selectedWeapon)?.channel === VehicleAimChannel.TURRET
        ) {
            rawParts.barrelPitchDegrees
        } else {
            null
        }

        val visuals = (vehicle as? FarVehicleVisualExtension)?.captureFarRenderVisuals()?.toMutableMap()
            ?: LinkedHashMap()
        visuals.remove("sbw.fixed_wing_controls_v1")
        visuals.remove(SURFACE_DAMAGE_KEY)
        visuals.remove(SECTIONS_KEY)
        visuals.remove(COUNTERMEASURE_KEY)

        if (!vehicle.isWreck) {
            val radar = vehicle.isRadarEmitting()
            if (radar || AircraftCountermeasures.isAircraft(vehicle)) {
                val cm = "${vehicle.flareBurstSeq},${vehicle.chaffBurstSeq}," +
                    "${if (vehicle.isChaffEmitting) 1 else 0},${if (radar) 1 else 0}," +
                    "${vehicle.chaffLevel.coerceIn(0, 12)}"
                if (visuals.size < 12) {
                    visuals[COUNTERMEASURE_KEY] = cm
                }
            }
        }

        val broken = AircraftDamageSections.brokenModules(vehicle)
        if (broken != null) {
            val overrideBytes = vehicle.override.toByteArray(Charsets.UTF_8).size
            val existingBytes = visuals.entries.sumOf { (k, v) ->
                k.toByteArray(Charsets.UTF_8).size + v.toByteArray(Charsets.UTF_8).size
            }
            if (visuals.size < 12 && overrideBytes + existingBytes + broken.length + 12 <= 8192) {
                visuals[SECTIONS_KEY] = broken
            }
        }

        if (!vehicle.isWreck && vehicle.isFixedWingFlightVehicle) {
            var mask = 0
            AircraftSurfaceModules.ids.forEachIndexed { index, id ->
                if (AircraftSurfaceModules.damaged(vehicle, id)) {
                    mask = mask or (1 shl index)
                }
            }
            if (visuals.size < 11) {
                visuals[SURFACE_DAMAGE_KEY] = mask.toString()
            }

            val flight = vehicle.getVehicleFlightPresentationSnapshot(1.0f)
            val surfaces = flight.controlSurfaces
            if (surfaces != null && surfaces.serverTick == flight.serverTick) {
                val sweep = if (vehicle.hasVariableWingSweep()) {
                    val rawSweep = vehicle.synchedWingSweep
                    if (!rawSweep.isInfinite() && !rawSweep.isNaN()) rawSweep.coerceIn(0.0f, 1.0f) else 0.0f
                } else {
                    0.0f
                }
                val state = FarFixedWingVisualState.create(
                    flight.sequence,
                    flight.serverTick,
                    surfaces.elevator,
                    surfaces.aileron,
                    surfaces.rudder,
                    flight.throttle,
                    surfaces.airbrake,
                    surfaces.afterburnerActive,
                    sweep
                )
                if (state != null) {
                    val encoded = state.encode()
                    val overrideBytes = vehicle.override.toByteArray(Charsets.UTF_8).size
                    val existingBytes = visuals.entries.sumOf { (k, v) ->
                        k.toByteArray(Charsets.UTF_8).size + v.toByteArray(Charsets.UTF_8).size
                    }
                    if (visuals.size < 12 && overrideBytes + existingBytes + encoded.length + 26 <= 8192) {
                        visuals["sbw.fixed_wing_controls_v1"] = encoded
                    }
                }
            }
        }

        return FarVehicleSnapshot(
            id = vehicle.id,
            uuid = vehicle.uuid.toString(),
            type = BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.type).toString(),
            x = vehicle.x,
            y = vehicle.y,
            z = vehicle.z,
            yaw = vehicle.yRot,
            pitch = vehicle.xRot,
            roll = vehicle.roll,
            age = vehicle.tickCount,
            poseData = pose.encode(),
            parts = rawParts.copy(barrelPitchDegrees = barrelPitchOverride),
            runningGear = RunningGearRenderState.capture(vehicle, 1.0f),
            power = vehicle.power,
            targetSpeed = vehicle.targetSpeed,
            motionX = vehicle.deltaMovement.x,
            motionY = vehicle.deltaMovement.y,
            motionZ = vehicle.deltaMovement.z,
            propeller = vehicle.propellerRot,
            gear = vehicle.gearRot,
            flaps = listOf(
                vehicle.flap1LRot,
                vehicle.flap1RRot,
                vehicle.flap1L2Rot,
                vehicle.flap1R2Rot,
                vehicle.flap2LRot,
                vehicle.flap2RRot,
                vehicle.flap3Rot
            ),
            selectedWeapons = vehicle.selectedWeapon.toList(),
            health = vehicle.health,
            wreck = vehicle.isWreck,
            turretEjected = vehicle.sympatheticDetonated,
            turretBurned = vehicle.turretBurned,
            occupied = vehicle.passengers.isNotEmpty(),
            overrideData = vehicle.override,
            visualData = visuals.toMap(),
            aircraftWreckStart = vehicle.aircraftWreckStart,
            aircraftWreckWings = vehicle.aircraftWreckWings,
            aircraftWreckMotionX = vehicle.aircraftWreckMotionX,
            aircraftWreckMotionY = vehicle.aircraftWreckMotionY,
            aircraftWreckMotionZ = vehicle.aircraftWreckMotionZ,
            aircraftWreckImpactTime = vehicle.aircraftWreckImpactTime,
            grounded = vehicle.onGround()
        )
    }

    fun apply(vehicle: VehicleEntity, entry: FarVehicleStore.Entry, renderTick: Double) {
        require(isCopy(vehicle) && vehicle.level().isClientSide && vehicle.level().getEntity(vehicle.id) !== vehicle) {
            "Far state may only mutate a render copy"
        }
        val previousFrame = frame(vehicle)
        val segment = FarVehicleStore.segment(entry, renderTick)
        val alpha = FarVehicleStore.alpha(segment, renderTick)
        val s = FarVehicleStore.interpolate(segment, alpha, entry.current)
        val anchor = Vec3(s.x, s.y, s.z)
        val pose = VehiclePoseSnapshot.interpolate(segment.previousPose, segment.currentPose, alpha)
            .copy(yawDegrees = s.yaw, anchor = anchor)
        val fixedWing = FarVehicleStore.fixedWingControls(entry, segment, alpha)

        copies.update(
            vehicle,
            FarVehiclePresentation(
                snapshot = s,
                chassis = VehicleChassisPresentation(
                    pose = pose,
                    anchor = anchor,
                    yawDegrees = s.yaw,
                    renderTick = pose.serverTick.toDouble(),
                    alpha = alpha,
                    previousSequence = segment.previousPose.sequence,
                    currentSequence = segment.currentPose.sequence,
                    sampleCount = 2,
                    mode = VehicleChassisPresentation.Mode.REMOTE_INTERPOLATED
                ),
                fixedWingControls = fixedWing
            )
        )

        vehicle.setPos(anchor)
        vehicle.xo = s.x
        vehicle.yo = s.y
        vehicle.zo = s.z
        vehicle.yRot = s.yaw
        vehicle.yRotO = s.yaw
        vehicle.xRot = s.pitch
        vehicle.xRotO = s.pitch
        vehicle.roll = s.roll
        vehicle.prevRoll = s.roll
        vehicle.tickCount = s.age
        vehicle.deltaMovement = Vec3(s.motionX, s.motionY, s.motionZ)
        vehicle.power = s.power
        vehicle.targetSpeed = s.targetSpeed
        vehicle.turretYRot = s.parts.turretWorldYawDegrees
        vehicle.turretYRotO = vehicle.turretYRot
        vehicle.turretXRot = s.parts.turretPitchDegrees
        vehicle.turretXRotO = vehicle.turretXRot
        vehicle.gunYRot = s.parts.stationYawFromRenderedHullDegrees + s.parts.turretYawFromRenderedHullDegrees
        vehicle.gunYRotO = vehicle.gunYRot
        vehicle.gunXRot = -s.parts.stationPitchDegrees
        vehicle.gunXRotO = vehicle.gunXRot
        vehicle.leftWheelRot = s.runningGear.leftWheelRotation
        vehicle.leftWheelRotO = vehicle.leftWheelRot
        vehicle.rightWheelRot = s.runningGear.rightWheelRotation
        vehicle.rightWheelRotO = vehicle.rightWheelRot
        vehicle.leftTrack = s.runningGear.leftTrackPhase
        vehicle.leftTrackO = vehicle.leftTrack
        vehicle.rightTrack = s.runningGear.rightTrackPhase
        vehicle.rightTrackO = vehicle.rightTrack
        vehicle.rudderRot = s.runningGear.rudderRotation
        vehicle.rudderRotO = vehicle.rudderRot
        vehicle.propellerRot = s.propeller
        vehicle.propellerRotO = s.propeller
        vehicle.synchedPropellerRot = s.propeller
        vehicle.gearRot = s.gear
        vehicle.synchedGearRot = s.gear
        val sweep = fixedWing?.wingSweep ?: 0.0f
        vehicle.wingSweep = sweep
        vehicle.wingSweepO = sweep
        vehicle.synchedWingSweep = sweep
        vehicle.flap1LRot = s.flaps[0]
        vehicle.flap1LRotO = s.flaps[0]
        vehicle.flap1RRot = s.flaps[1]
        vehicle.flap1RRotO = s.flaps[1]
        vehicle.flap1L2Rot = s.flaps[2]
        vehicle.flap1L2RotO = s.flaps[2]
        vehicle.flap1R2Rot = s.flaps[3]
        vehicle.flap1R2RotO = s.flaps[3]
        vehicle.flap2LRot = s.flaps[4]
        vehicle.flap2LRotO = s.flaps[4]
        vehicle.flap2RRot = s.flaps[5]
        vehicle.flap2RRotO = s.flaps[5]
        vehicle.flap3Rot = s.flaps[6]
        vehicle.flap3RotO = s.flaps[6]
        vehicle.cannonRecoilTime = s.parts.cannonRecoilTime
        vehicle.cannonRecoilForce = s.parts.cannonRecoilForce
        vehicle.recoilShake = s.parts.recoilShake.toDouble()
        vehicle.recoilShakeO = vehicle.recoilShake
        if (vehicle.selectedWeapon != s.selectedWeapons) {
            vehicle.selectedWeapon = s.selectedWeapons
        }
        vehicle.health = s.health
        vehicle.isWreck = s.wreck
        vehicle.aircraftWreckStart = s.aircraftWreckStart
        vehicle.aircraftWreckWings = s.aircraftWreckWings
        vehicle.aircraftWreckMotionX = s.aircraftWreckMotionX
        vehicle.aircraftWreckMotionY = s.aircraftWreckMotionY
        vehicle.aircraftWreckMotionZ = s.aircraftWreckMotionZ
        vehicle.aircraftWreckImpactTime = s.aircraftWreckImpactTime
        vehicle.setOnGround(s.grounded)
        vehicle.sympatheticDetonated = s.turretEjected
        vehicle.turretBurned = s.turretBurned

        val modules = sectionUpdate(previousFrame?.snapshot, s)
        if (modules != null && vehicle.entityData.get(VehicleEntity.MODULE_STATE_SNAPSHOT) != modules) {
            vehicle.entityData.set(VehicleEntity.MODULE_STATE_SNAPSHOT, modules)
        }

        val cmValue = s.visualData[COUNTERMEASURE_KEY]
        if (!s.wreck && cmValue != null) {
            val previousCm = previousFrame?.snapshot?.visualData?.get(COUNTERMEASURE_KEY)
            if (cmValue != previousCm) {
                AircraftCountermeasureEffects.onFarCountermeasures(vehicle, previousCm, cmValue)
            }
        }

        (vehicle as? FarVehicleVisualExtension)?.applyFarRenderVisuals(s.visualData)
    }

    internal fun sectionUpdate(previous: FarVehicleSnapshot?, current: FarVehicleSnapshot): String? {
        val sections = current.visualData[SECTIONS_KEY]
        if (previous != null && previous.visualData[SECTIONS_KEY] == sections) {
            return null
        }
        return AircraftDamageSections.farModuleSnapshot(sections ?: "")
    }
}
