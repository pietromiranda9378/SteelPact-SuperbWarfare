package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.gson.JsonObject
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape

object AircraftBombPredictor {
    const val MAX_FLIGHT_TICKS: Int = 600

    internal fun nextLaunchPosition(
        mount: JsonObject,
        store: JsonObject,
        totalCapacity: Int,
        remaining: Int,
        storeId: String? = null,
    ): Vec3? {
        val perRack = AircraftArmamentRegistry.mountCapacity(mount, store.get("Capacity")?.asInt ?: 1)
        if (totalCapacity <= 0 || totalCapacity % perRack != 0) return null
        val copies = totalCapacity / perRack
        val maxCopies = if (mount.get("Internal")?.asBoolean == true) 512 else 12
        if (copies !in 1..maxCopies) return null
        if (remaining !in 1..totalCapacity) return null
        return AircraftPylonRacks.launchPoint(mount, store, copies, totalCapacity - remaining, storeId)
    }

    @JvmStatic
    fun isFreeFall(store: JsonObject?): Boolean {
        return store?.get("Category")?.asString == "BOMB" &&
            store.getAsJsonObject("Bomb")?.get("Mode")?.asString == "DUMB"
    }

    @JvmStatic
    fun entityGravity(bomb: JsonObject): Double {
        return bomb.get("Gravity").asFloat.toDouble()
    }

    @JvmOverloads
    @JvmStatic
    fun predictImpact(vehicle: VehicleEntity, weaponId: String, release: Release? = null): Vec3? {
        val mountId = AircraftStoreWeapons.mountId(weaponId) ?: return null
        val definition = AircraftArmamentManager.definition(vehicle) ?: return null
        val mount = AircraftArmamentRegistry.mounts(definition).firstOrNull {
            it.get("Id").asString == mountId
        } ?: return null
        val store = AircraftArmamentManager.equippedStore(vehicle, mountId) ?: return null
        if (!isFreeFall(store)) return null
        val bomb = store.getAsJsonObject("Bomb") ?: return null
        val totalCapacity = AircraftArmamentManager.mountCapacity(vehicle, mountId)
        val remaining = AircraftArmamentManager.mountRemaining(vehicle, mountId)
        if (remaining <= 0) return null
        val localPoint = nextLaunchPosition(
            mount,
            store,
            totalCapacity,
            remaining,
            AircraftArmamentManager.equippedStoreId(vehicle, mountId),
        ) ?: return null

        val platformMotion = release?.motion ?: vehicle.deltaMovement
        val mountIndex = (totalCapacity - remaining) % AircraftArmamentRegistry.mountPositions(mount).size
        var origin = AircraftBombFlight.launchOrigin(
            vehicle,
            if (vehicle.hasVariableWingSweep()) {
                AircraftMountSweep.positionAtFraction(mount, mountIndex, localPoint, vehicle.synchedWingSweep.toDouble())
            } else {
                AircraftMountSweep.position(mount, mountIndex, localPoint, platformMotion.length())
            },
        )
        if (release != null) {
            origin = origin.add(release.position.subtract(vehicle.position()))
        }

        val motion = AircraftBombFlight.initialMotion(platformMotion)
        val retarder = try {
            AircraftBombRetarder.resolveFromBomb(store, bomb)?.let { AircraftBombRetarder.start(it) }
        } catch (_: RuntimeException) {
            return null
        }

        val level = vehicle.level()
        val drag = if (retarder != null) 0.0 else bomb.get("DragMultiplier").asDouble
        val gravity = entityGravity(bomb)
        return trace(origin, motion, gravity, drag, retarder) { from, to ->
            terrainSegment(level, from, to, vehicle)
        }
    }

    @JvmStatic
    fun terrainSegment(level: Level, from: Vec3, to: Vec3, source: Entity): Hit {
        if (!level.hasChunkAt(BlockPos.containing(to))) {
            return Hit.UNKNOWN
        }
        val hit = level.clip(object : ClipContext(from, to, Block.COLLIDER, Fluid.NONE, source) {
            override fun getBlockShape(state: BlockState, getter: BlockGetter, pos: BlockPos): VoxelShape {
                return Block.COLLIDER.get(state, getter, pos, CollisionContext.empty())
            }
        })
        return when {
            hit.type == HitResult.Type.BLOCK -> Hit(hit.location)
            to.y < level.minBuildHeight -> Hit.UNKNOWN
            else -> Hit.NONE
        }
    }

    internal inline fun trace(
        origin: Vec3,
        motion: Vec3,
        gravity: Double,
        drag: Double,
        retarder: AircraftBombRetarder? = null,
        segment: (Vec3, Vec3) -> Hit,
    ): Vec3? {
        if (!origin.x.isFinite() || !origin.y.isFinite() || !origin.z.isFinite() ||
            !motion.x.isFinite() || !motion.y.isFinite() || !motion.z.isFinite() ||
            !gravity.isFinite() || !drag.isFinite()
        ) {
            return null
        }
        var point = origin
        var velocity = motion
        for (tick in 0 until MAX_FLIGHT_TICKS) {
            val next = point.add(velocity)
            val hit = segment(point, next)
            if (hit === Hit.UNKNOWN) return null
            hit.point?.let { return it }
            point = next
            velocity = AircraftBombFlight.afterPredictedAirStep(velocity, gravity, drag, retarder)
        }
        return null
    }

    class Hit(val point: Vec3?) {
        companion object {
            @JvmField
            val NONE: Hit = Hit(null)

            @JvmField
            val UNKNOWN: Hit = Hit(null)
        }
    }

    data class Release(val position: Vec3, val motion: Vec3)
}
