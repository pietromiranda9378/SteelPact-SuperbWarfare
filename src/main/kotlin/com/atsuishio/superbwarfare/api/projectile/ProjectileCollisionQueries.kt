package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionTarget.Hit
import com.atsuishio.superbwarfare.compat.dh.ClientDhProjectileTerrain
import net.minecraft.core.BlockPos
import net.minecraft.core.SectionPos
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.biome.Biomes
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.EmptyLevelChunk
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.level.material.Fluids
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult.Type
import net.minecraft.world.phys.Vec3

object ProjectileCollisionQueries {
    private const val FACE_EPSILON: Double = 1.0E-7
    private val current = ThreadLocal<Scope>()

    @JvmStatic
    fun inScope(level: Level): Boolean {
        return current.get()?.level === level
    }

    @JvmStatic
    fun currentProjectile(): Entity? {
        return current.get()?.round
    }

    @JvmStatic
    fun isLoaded(level: ServerLevel, chunkX: Int, chunkZ: Int): Boolean {
        return level.chunkSource.getChunkNow(chunkX, chunkZ) != null
    }

    @JvmStatic
    fun allowsInteraction(level: Level, x: Double, z: Double): Boolean {
        return !inScope(level) || isLoaded(level as ServerLevel, SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z))
    }

    @JvmStatic
    fun noteBlockContact(level: Level, hit: BlockHitResult) {
        val scope = current.get() ?: return
        if (scope.level !== level) return
        scope.boundaryHit = null
        if (hit.type === Type.BLOCK) {
            val owner = ChunkPos(hit.blockPos)
            val point = hit.location
            if (!allowsInteraction(level, point.x, point.z)
                && isLoaded(scope.level, owner.x, owner.z)
                && point.x >= owner.minBlockX - FACE_EPSILON
                && point.x <= owner.maxBlockX + 1.0 + FACE_EPSILON
                && point.z >= owner.minBlockZ - FACE_EPSILON
                && point.z <= owner.maxBlockZ + 1.0 + FACE_EPSILON
            ) {
                scope.boundaryHit = hit
            }
        }
    }

    @JvmStatic
    fun clipWithDistantHorizons(level: ServerLevel, context: ClipContext): BlockHitResult? {
        val scope = current.get() ?: return null
        if (scope.level !== level) return null
        val result = ClientDhProjectileTerrain.trace(level, context) { cx, cz -> isLoaded(level, cx, cz) }
        val hit = result.hit ?: return null
        scope.dhHit = hit
        return hit
    }

    @JvmStatic
    fun allowsEffectCenter(level: Level, x: Double, y: Double, z: Double): Boolean {
        val scope = current.get() ?: return true
        if (scope.level != level) return true
        if (!FarProjectileSimulation.permitsContactHeight(scope.round, y)) return false
        if (isLoaded(scope.level, SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z))) {
            return true
        }
        val dhHit = scope.dhHit
        if (dhHit != null && dhHit.location.distanceToSqr(x, y, z) <= 256.0) {
            return true
        }
        val hit = scope.boundaryHit ?: return false
        return hit.location.distanceToSqr(x, y, z) <= FACE_EPSILON * FACE_EPSILON
            && isLoaded(scope.level, hit.blockPos.x shr 4, hit.blockPos.z shr 4)
    }

    @JvmStatic
    fun permitsContact(round: Entity, point: Vec3): Boolean {
        if (inScope(round.level())) {
            if (!allowsInteraction(round.level(), point.x, point.z) || !FarProjectileSimulation.permitsContactHeight(round, point.y)) {
                return false
            }
        }
        return true
    }

    @JvmStatic
    fun loadedPartHit(round: Entity?, from: Vec3, to: Vec3, clip: (Vec3, Vec3) -> Hit?): Hit? {
        return loadedHit(round, from, to, { it.point() }, clip)
    }

    @JvmStatic
    fun loadedPointHit(round: Entity?, from: Vec3, to: Vec3, clip: (Vec3, Vec3) -> Vec3?): Vec3? {
        return loadedHit(round, from, to, { it }, clip)
    }

    @JvmStatic
    fun loadedBoxHit(round: Entity?, box: AABB, from: Vec3, to: Vec3, allowStartInside: Boolean): Vec3? {
        return loadedPointHit(round, from, to) { start, end ->
            if (box.contains(start)) {
                if (allowStartInside || start != from) {
                    return@loadedPointHit start
                }
                if (round != null && !allowsInteraction(round.level(), start.x, start.z)) {
                    return@loadedPointHit start
                }
            }
            box.clip(start, end).orElse(null)
        }
    }

    private inline fun <T : Any> loadedHit(
        round: Entity?,
        from: Vec3,
        to: Vec3,
        point: (T) -> Vec3,
        clip: (Vec3, Vec3) -> T?
    ): T? {
        val hit = clip(from, to) ?: return null
        val scope = current.get() ?: return hit
        return if (round != null && scope.level === round.level()) {
            firstResidentHit(
                hit,
                to,
                point,
                { x, z -> isLoaded(scope.level, x, z) },
                { y -> FarProjectileSimulation.permitsContactHeight(round, y) },
                clip
            )
        } else {
            hit
        }
    }

    internal inline fun <T : Any> firstResidentHit(
        first: T,
        to: Vec3,
        point: (T) -> Vec3,
        loaded: (Int, Int) -> Boolean,
        permitsHeight: (Double) -> Boolean,
        clip: (Vec3, Vec3) -> T?
    ): T? {
        var hit = first
        var remaining = Double.POSITIVE_INFINITY

        while (true) {
            val at = point(hit)
            if (!permitsHeight(at.y)) {
                return null
            }
            if (loaded(SectionPos.blockToSectionCoord(at.x), SectionPos.blockToSectionCoord(at.z))) {
                return hit
            }

            val start = LoadedProjectileFlight.firstLoadedEntry(at, to, loaded) ?: return null
            val next = start.distanceToSqr(to)
            if (next >= remaining) {
                return null
            }

            remaining = next
            hit = clip(start, to) ?: return null
        }
    }

    @JvmStatic
    fun blockState(level: ServerLevel, pos: BlockPos): BlockState {
        if (!level.isOutsideBuildHeight(pos)) {
            val chunk = level.chunkSource.getChunkNow(pos.x shr 4, pos.z shr 4)
            if (chunk != null) {
                return chunk.getBlockState(pos)
            }
        }
        return Blocks.VOID_AIR.defaultBlockState()
    }

    @JvmStatic
    fun fluidState(level: ServerLevel, pos: BlockPos): FluidState {
        if (!level.isOutsideBuildHeight(pos)) {
            val chunk = level.chunkSource.getChunkNow(pos.x shr 4, pos.z shr 4)
            if (chunk != null) {
                return chunk.getFluidState(pos)
            }
        }
        return Fluids.EMPTY.defaultFluidState()
    }

    @JvmStatic
    fun chunk(level: ServerLevel, chunkX: Int, chunkZ: Int, load: Boolean): LevelChunk? {
        val real = level.chunkSource.getChunkNow(chunkX, chunkZ)
        if (real == null && load) {
            val scope = checkNotNull(current.get()) {
                "Missing projectile scope for [$chunkX,$chunkZ] in ${level.dimension()}"
            }
            val previous = scope.empty
            if (previous != null && previous.pos.x == chunkX && previous.pos.z == chunkZ) {
                return previous
            }
            val biome = level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.THE_VOID)
            return object : EmptyLevelChunk(level, ChunkPos(chunkX, chunkZ), biome) {
                override fun getHeight(type: Types, x: Int, z: Int): Int {
                    return minBuildHeight - 1
                }

                override fun getFluidState(x: Int, y: Int, z: Int): FluidState {
                    return Fluids.EMPTY.defaultFluidState()
                }
            }.also { scope.empty = it }
        }
        return real
    }

    fun <T> withLoadedColumns(level: ServerLevel, round: Entity, block: () -> T): T {
        val previous = current.get()
        if (previous?.round === round && previous.level === level) {
            return block()
        }
        current.set(Scope(level, round))
        return try {
            block()
        } finally {
            if (previous == null) {
                current.remove()
            } else {
                current.set(previous)
            }
        }
    }

    @JvmStatic
    fun tick(entity: Entity) {
        val level = entity.level()
        if (level is ServerLevel && entity is FarProjectileAccess) {
            withLoadedColumns(level, entity) {
                FarProjectileSimulation.tickLoadedTerrain(level, entity)
            }
        } else {
            entity.tick()
        }
    }

    private class Scope(val level: ServerLevel, val round: Entity) {
        var empty: EmptyLevelChunk? = null
        var boundaryHit: BlockHitResult? = null
        var dhHit: BlockHitResult? = null
    }
}
