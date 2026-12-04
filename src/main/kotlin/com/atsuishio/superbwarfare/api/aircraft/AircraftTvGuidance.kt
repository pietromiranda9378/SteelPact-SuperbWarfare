package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleLaserRangefinder
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainServer
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.AircraftArmamentNetwork
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import java.util.UUID
import java.util.WeakHashMap
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

object AircraftTvGuidance {
    const val OPERATOR: String = "BvpTvOperator"
    const val AIRCRAFT: String = "BvpTvAircraft"
    private const val POINT: String = "BvpTvPoint"
    private const val TRACK: String = "BvpTvTrack"
    private const val TRACK_OFFSET: String = "BvpTvTrackOffset"
    private const val DIRECTION: String = "BvpTvCameraDirection"
    private const val COMMAND_TICK: String = "BvpTvCameraTick"
    const val RANGE: Double = 2048.0
    const val GIMBAL_DEGREES: Double = 45.0
    private const val SERVER_SLACK_DEGREES: Double = 5.0
    private val operators = WeakHashMap<Entity, UUID>()

    @JvmOverloads
    @JvmStatic
    fun clampToSeekerBox(nose: Vec3, line: Vec3, limitDegrees: Double = GIMBAL_DEGREES): Vec3 {
        if (nose.lengthSqr() < 1.0E-12 || line.lengthSqr() < 1.0E-12 || !limitDegrees.isFinite()) {
            return line
        }
        val forward = nose.normalize()
        val unit = line.normalize()
        val upHint = if (abs(forward.y) < 0.9999) Vec3(0.0, 1.0, 0.0) else Vec3(1.0, 0.0, 0.0)
        val right = forward.cross(upHint).normalize()
        val up = right.cross(forward).normalize()
        val x = unit.dot(right)
        val y = unit.dot(up)
        val z = unit.dot(forward)
        val limit = Math.toRadians(limitDegrees.coerceIn(0.0, 89.0))
        val yaw = atan2(x, z)
        val pitch = atan2(y, hypot(x, z))
        if (abs(yaw) <= limit && abs(pitch) <= limit) {
            return unit
        }
        val clampedYaw = yaw.coerceIn(-limit, limit)
        val clampedPitch = pitch.coerceIn(-limit, limit)
        return right.scale(sin(clampedYaw))
            .add(forward.scale(cos(clampedYaw)))
            .scale(cos(clampedPitch))
            .add(up.scale(sin(clampedPitch)))
            .normalize()
    }

    fun isTv(munition: Entity): Boolean {
        return munition.persistentData.hasUUID(OPERATOR)
    }

    fun hasOperators(): Boolean {
        return operators.isNotEmpty()
    }

    fun operatorOf(entity: Entity): UUID? {
        if (operators.isEmpty()) return null
        val uuid = operators[entity] ?: return null
        return uuid.takeIf { !entity.isRemoved }
    }

    fun activeMunitions(): List<Entity> {
        if (operators.isEmpty()) return emptyList()
        val live = ArrayList<Entity>(operators.size)
        val it = operators.entries.iterator()
        while (it.hasNext()) {
            val entity = it.next().key
            if (entity.isRemoved) {
                it.remove()
            } else if (entity.level() is ServerLevel) {
                live.add(entity)
            }
        }
        return live
    }

    fun attach(
        munition: Entity,
        aircraft: VehicleEntity,
        operator: ServerPlayer,
        track: Entity? = null,
        point: Vec3? = null
    ) {
        val data = munition.persistentData
        data.putUUID(OPERATOR, operator.uuid)
        operators[munition] = operator.uuid
        data.putUUID(AIRCRAFT, aircraft.uuid)
        val vehicle = track as? VehicleEntity
        if (vehicle != null) {
            setTrack(munition, vehicle, vehicle.boundingBox.center)
        } else {
            val resolvedPoint = track?.boundingBox?.center ?: point
            if (resolvedPoint != null) {
                setPoint(munition, resolvedPoint)
            }
        }
        val level = munition.level() as? ServerLevel ?: return
        FarTerrainServer.ensureTvMunitionChunks(level, munition)
    }

    fun openView(munition: Entity, aircraft: VehicleEntity, operator: ServerPlayer) {
        val payload = JsonObject().apply {
            addProperty("Vehicle", aircraft.uuid.toString())
            addProperty("EntityId", aircraft.id)
            addProperty("Dimension", aircraft.level().dimension().location().toString())
            addProperty("TvMunition", munition.id)
            val aim = aimPoint(munition)
            if (aim != null) {
                add(
                    "TvPoint",
                    JsonArray().apply {
                        add(aim.x)
                        add(aim.y)
                        add(aim.z)
                    }
                )
            }
        }
        AircraftArmamentNetwork.send(operator, payload)
    }

    fun command(player: ServerPlayer, aircraft: VehicleEntity, body: JsonObject) {
        val level = player.serverLevel()
        val munition = level.getEntity(body.get("Entity").asInt) ?: return
        val data = munition.persistentData
        if (munition.isRemoved ||
            !data.hasUUID(OPERATOR) ||
            data.getUUID(OPERATOR) != player.uuid ||
            !data.hasUUID(AIRCRAFT) ||
            data.getUUID(AIRCRAFT) != aircraft.uuid
        ) {
            return
        }
        if (body.get("Release")?.asBoolean == true) {
            data.remove(DIRECTION)
            data.remove(COMMAND_TICK)
            return
        }
        val direction = AircraftArmamentRegistry.vector(body.get("Direction"))
            ?: throw IllegalArgumentException("Invalid seeker direction.")
        val lenSq = direction.lengthSqr()
        if (lenSq !in 0.98..1.02) {
            throw IllegalArgumentException("Invalid seeker direction.")
        }
        val nose = munition.deltaMovement
            .takeIf { it.lengthSqr() > 1.0E-6 }
            ?.normalize()
            ?: munition.lookAngle
        val line = clampToSeekerBox(nose, direction.normalize(), GIMBAL_DEGREES + SERVER_SLACK_DEGREES)
        if (munition is WireGuideMissileEntity) {
            data.put(DIRECTION, write(line))
            data.putLong(COMMAND_TICK, level.gameTime)
        }
        val slack = 12.0 + munition.deltaMovement.length() * 7.0
        val origin = AircraftArmamentRegistry.vector(body.get("Origin"))
            ?.takeIf {
                it.x.isFinite() && it.y.isFinite() && it.z.isFinite() &&
                    it.distanceToSqr(munition.position()) <= slack * slack
            }
            ?: munition.position()
        val laser = VehicleLaserRangefinder.measureReturn(level, munition, origin, line, RANGE)
        if (laser == null) {
            setPoint(munition, origin.add(line.scale(RANGE)))
        } else {
            val hitPoint = origin.add(line.scale(laser.distance))
            val targetVehicle = laser.vehicle
            if (targetVehicle != null && targetVehicle.isAlive && !targetVehicle.isWreck) {
                setTrack(munition, targetVehicle, hitPoint)
            } else {
                setPoint(munition, hitPoint)
            }
        }
    }

    @JvmStatic
    fun steeringDirection(munition: Entity): Vec3? {
        val data = munition.persistentData
        if (data.contains(DIRECTION, 10) && data.contains(COMMAND_TICK, 4)) {
            val age = munition.level().gameTime - data.getLong(COMMAND_TICK)
            if (age in 0L..20L) {
                read(data.getCompound(DIRECTION))
                    ?.takeIf { it.lengthSqr() > 1.0E-9 }
                    ?.let { return it.normalize() }
            }
        }
        return aimPoint(munition)
            ?.subtract(munition.position())
            ?.takeIf { it.lengthSqr() > 1.0E-9 }
            ?.normalize()
    }

    @JvmStatic
    fun aimPoint(munition: Entity): Vec3? {
        val data = munition.persistentData
        val level = munition.level() as? ServerLevel
        if (level != null && data.hasUUID(TRACK) && data.contains(TRACK_OFFSET, 10)) {
            val vehicle = level.getEntity(data.getUUID(TRACK)) as? VehicleEntity
            if (vehicle != null && vehicle.isAlive && !vehicle.isRemoved && !vehicle.isWreck) {
                val offset = read(data.getCompound(TRACK_OFFSET)) ?: return point(data)
                AircraftDesignationData.worldPoint(vehicle, offset)?.let { return it }
            }
        }
        return point(data)
    }

    fun trackedVehicle(munition: Entity): UUID? {
        val data = munition.persistentData
        return if (data.hasUUID(TRACK)) data.getUUID(TRACK) else null
    }

    private fun setPoint(munition: Entity, point: Vec3) {
        val data = munition.persistentData
        data.remove(TRACK)
        data.remove(TRACK_OFFSET)
        data.put(POINT, write(point))
    }

    private fun setTrack(munition: Entity, vehicle: VehicleEntity, point: Vec3) {
        val data = munition.persistentData
        val local = AircraftDesignationData.localPoint(vehicle, point)
        if (local == null) {
            setPoint(munition, point)
        } else {
            data.putUUID(TRACK, vehicle.uuid)
            data.put(TRACK_OFFSET, write(local))
            data.put(POINT, write(point))
        }
    }

    private fun point(data: CompoundTag): Vec3? {
        return if (data.contains(POINT, 10)) read(data.getCompound(POINT)) else null
    }

    private fun write(v: Vec3): CompoundTag {
        return CompoundTag().apply {
            putDouble("X", v.x)
            putDouble("Y", v.y)
            putDouble("Z", v.z)
        }
    }

    private fun read(tag: CompoundTag): Vec3? {
        val v = Vec3(tag.getDouble("X"), tag.getDouble("Y"), tag.getDouble("Z"))
        return v.takeIf { it.x.isFinite() && it.y.isFinite() && it.z.isFinite() }
    }
}
