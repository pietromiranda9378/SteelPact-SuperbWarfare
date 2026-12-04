package com.atsuishio.superbwarfare.api.vehicle.aim

import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionTarget
import com.atsuishio.superbwarfare.data.CustomData
import com.atsuishio.superbwarfare.data.vehicle.WeaponSystemKind
import com.atsuishio.superbwarfare.data.vehicle.WeaponSystemMetadata
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.world.phys.ProjectileHitSelection
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.BlockTags
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.block.LeavesBlock
import net.minecraft.world.level.block.SnowLayerBlock
import net.minecraft.world.level.block.VineBlock
import net.minecraft.world.level.block.WebBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.minecraftforge.registries.ForgeRegistries
import java.util.LinkedHashMap
import java.util.concurrent.CompletableFuture
import kotlin.math.min

object VehicleLaserRangefinder {
    fun enabled(vehicle: VehicleEntity, seat: Int, weapon: Int): Boolean {
        if (vehicle.resolveVehicleFlightStrategy() != null ||
            vehicle.vehicleType == VehicleType.AIRPLANE ||
            vehicle.vehicleType == VehicleType.HELICOPTER
        ) {
            return false
        }
        val name = vehicle.getGunName(seat, weapon) ?: return false
        val gun = vehicle.getGunData(name) ?: return false
        val nominal = gun.default.nominalBallistics
        val combat = nominal?.projectileProfile?.let { CustomData.PROJECTILE_PROFILE.get(it)?.combat }
        val kind = WeaponSystemMetadata.resolve(
            ForgeRegistries.ENTITY_TYPES.getKey(vehicle.type)?.toString(),
            name,
            combat?.weaponId?.toString()
        ) { CustomData.WEAPON_SYSTEM_METADATA.get(it) }
        return vehicle.computed().hasFCS || isCannon(kind, nominal?.projectileType)
    }

    internal fun isCannon(kind: WeaponSystemKind?, projectileType: String?): Boolean {
        return if (kind != null) {
            kind === WeaponSystemKind.TANK_CANNON || kind === WeaponSystemKind.AUTOCANNON
        } else {
            projectileType == "superbwarfare:cannon_shell" ||
                projectileType == "superbwarfare:small_cannon_shell" ||
                projectileType == "superbwarfare:gun_grenade"
        }
    }

    internal fun isLaserTransparent(state: BlockState): Boolean {
        if (state.isAir) return true
        val block = state.block
        if (block is LeavesBlock || block is WebBlock || block is VineBlock) return true
        if (block is SnowLayerBlock && state.getValue(SnowLayerBlock.LAYERS) <= 1) return true
        return state.`is`(BlockTags.LEAVES) || BuiltInRegistries.BLOCK.getKey(block).path == "barbed_wire"
    }

    internal fun clipLaserBlock(
        context: ClipContext,
        state: BlockState,
        level: BlockGetter,
        pos: BlockPos,
        start: Vec3,
        end: Vec3
    ): Vec3? {
        if (isLaserTransparent(state)) return null
        return context.getBlockShape(state, level, pos).clip(start, end, pos)?.location
    }

    fun measure(level: ServerLevel, source: Entity?, start: Vec3, direction: Vec3, range: Double): Double? {
        val end = start.add(direction.normalize().scale(range))
        val context = ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, source)
        val terrain = traceTerrain(start, end) { pos ->
            if (!level.hasChunkAt(pos)) {
                TerrainProbe(false, null)
            } else {
                TerrainProbe(true, clipLaserBlock(context, level.getBlockState(pos), level, pos, start, end))
            }
        }
        return nearestSurfaceHit(level, source, start, end, terrain.point, terrain.limitSquared)
            ?.first
            ?.let { start.distanceTo(it) }
    }

    fun measureReturn(level: ServerLevel, source: Entity?, start: Vec3, direction: Vec3, range: Double): LaserReturn? {
        val end = start.add(direction.normalize().scale(range))
        val context = ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, source)
        val terrain = traceTerrain(start, end) { pos ->
            if (!level.hasChunkAt(pos)) {
                TerrainProbe(false, null)
            } else {
                TerrainProbe(true, clipLaserBlock(context, level.getBlockState(pos), level, pos, start, end))
            }
        }
        val hit = nearestSurfaceHit(level, source, start, end, terrain.point, terrain.limitSquared) ?: return null
        return LaserReturn(start.distanceTo(hit.first), hit.second)
    }

    fun measureAsync(
        level: ServerLevel,
        source: Entity?,
        start: Vec3,
        direction: Vec3,
        range: Double,
        includeVehicles: Boolean = true
    ): CompletableFuture<Double?> {
        return measureReturnAsync(level, source, start, direction, range, includeVehicles)
            .thenApply { it?.distance }
    }

    fun measureReturnAsync(
        level: ServerLevel,
        source: Entity?,
        start: Vec3,
        direction: Vec3,
        range: Double,
        includeVehicles: Boolean = true
    ): CompletableFuture<LaserReturn?> {
        val fullEnd = start.add(direction.normalize().scale(range))
        val entityHit = if (includeVehicles) {
            nearestEntityHit(level, source, start, fullEnd, range * range)
        } else {
            null
        }
        val end = entityHit?.first ?: fullEnd
        val context = ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, source)
        val missing = LinkedHashMap<ChunkPos, MutableList<BlockPos>>()
        val terrain = traceTerrain(start, end) { pos ->
            if (!level.hasChunkAt(pos)) {
                if (!level.isOutsideBuildHeight(pos)) {
                    missing.getOrPut(ChunkPos(pos)) { ArrayList() }.add(pos.immutable())
                }
                TerrainProbe(true, null)
            } else {
                TerrainProbe(true, clipLaserBlock(context, level.getBlockState(pos), level, pos, start, end))
            }
        }
        val entityDistance = entityHit?.first?.let { start.distanceTo(it) }
        val known = terrain.point ?: entityHit?.first

        fun resolve(distance: Double?): LaserReturn? {
            return distance?.let { dist ->
                val vehicle = entityHit?.second?.takeIf {
                    terrain.point == null && entityDistance != null && dist >= entityDistance - 1.0E-6
                }
                LaserReturn(dist, vehicle)
            }
        }

        return if (missing.isEmpty()) {
            CompletableFuture.completedFuture(resolve(known?.let { start.distanceTo(it) }))
        } else {
            VehicleLaserSavedTerrain.trace(level, start, end, missing, known)
                .thenApply { resolve(it) }
        }
    }

    private fun nearestSurfaceHit(
        level: ServerLevel,
        source: Entity?,
        start: Vec3,
        end: Vec3,
        known: Vec3?,
        maximumSquared: Double
    ): Pair<Vec3, VehicleEntity?>? {
        return nearestEntityHit(level, source, start, end, maximumSquared, known)
            ?: known?.let { it to null }
    }

    private fun nearestEntityHit(
        level: ServerLevel,
        source: Entity?,
        start: Vec3,
        end: Vec3,
        maximumSquared: Double,
        known: Vec3? = null
    ): Pair<Vec3, VehicleEntity?>? {
        var closest: Pair<Vec3, VehicleEntity?>? = null
        var distanceSquared = if (known != null) min(maximumSquared, start.distanceToSqr(known)) else maximumSquared
        val ray = AABB(start, end)
        val sourceRoot = source?.rootVehicle
        val hullClearance = sourceRoot?.boundingBox?.inflate(1.5)

        for (target in level.allEntities) {
            if (target === source || target.isRemoved || !target.isAlive || target.isSpectator ||
                (sourceRoot != null && target.rootVehicle === sourceRoot)
            ) {
                continue
            }
            if (target is VehicleEntity) {
                if (target.boundingBox.inflate(64.0).intersects(ray)) {
                    val hit = vehicleRayHit(target, start, end)
                    if (isNearer(start, hit, distanceSquared)) {
                        closest = hit!! to target
                        distanceSquared = start.distanceToSqr(hit)
                    }
                }
            } else if (target is LivingEntity &&
                !target.isInvisible &&
                (hullClearance == null || !target.boundingBox.intersects(hullClearance)) &&
                target.boundingBox.intersects(ray)
            ) {
                val hit = target.boundingBox.clip(start, end).orElse(null)
                if (isNearer(start, hit, distanceSquared)) {
                    closest = hit!! to null
                    distanceSquared = start.distanceToSqr(hit)
                }
            }
        }

        return closest
    }

    internal fun vehicleRayHit(target: VehicleEntity, start: Vec3, end: Vec3): Vec3? {
        return if (target is ProjectileCollisionTarget && target.usesDetailedProjectileCollision()) {
            target.clipProjectile(start, end)?.point()
        } else if (!target.enableAABB()) {
            ProjectileHitSelection.nearestObb(target.obbs, start, end, 0.0)?.point()
        } else {
            target.boundingBox.clip(start, end).orElse(null)
        }
    }

    internal fun traceTerrain(start: Vec3, end: Vec3, probe: (BlockPos) -> TerrainProbe): TerrainLimit {
        return BlockGetter.traverseBlocks(
            start,
            end,
            probe,
            { lookup, pos ->
                val cell = lookup(pos)
                if (!cell.loaded) {
                    val box = AABB(pos)
                    val hitPoint = if (box.contains(start)) start else box.clip(start, end).orElse(start)
                    TerrainLimit(null, start.distanceToSqr(hitPoint))
                } else if (cell.point != null) {
                    TerrainLimit(cell.point, start.distanceToSqr(cell.point))
                } else {
                    null
                }
            },
            { TerrainLimit(null, start.distanceToSqr(end)) }
        )
    }

    internal fun isNearer(start: Vec3, point: Vec3?, limitSquared: Double): Boolean {
        if (point == null) return false
        val distance = start.distanceToSqr(point)
        return distance.isFinite() && distance >= 0.0 && distance < limitSquared
    }

    data class LaserReturn(val distance: Double, val vehicle: VehicleEntity?)

    internal data class TerrainLimit(val point: Vec3?, val limitSquared: Double)

    internal data class TerrainProbe(val loaded: Boolean, val point: Vec3?)
}
