package com.atsuishio.superbwarfare.api.vehicle.aim

import com.mojang.serialization.Codec
import net.minecraft.SharedConstants
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps.INSTANCE
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ChunkMap
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.PalettedContainer
import net.minecraft.world.level.chunk.storage.ChunkStorage
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.level.storage.DimensionDataStorage
import net.minecraft.world.phys.Vec3
import java.util.HashMap
import java.util.LinkedHashMap
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Semaphore
import java.util.concurrent.TimeUnit
import java.util.function.Supplier
import kotlin.math.min

internal object VehicleLaserSavedTerrain {
    private val reads = Semaphore(24)
    private val blockCodec: Codec<PalettedContainer<BlockState>> = PalettedContainer.codecRW(
        Block.BLOCK_STATE_REGISTRY,
        BlockState.CODEC,
        PalettedContainer.Strategy.SECTION_STATES,
        Blocks.AIR.defaultBlockState()
    )
    private const val READ_AHEAD = 16
    private val TERRAIN_STATUSES = setOf(
        "surface", "carvers", "liquid_carvers", "features", "light", "spawn", "heightmaps", "full"
    )

    fun trace(
        level: ServerLevel,
        start: Vec3,
        end: Vec3,
        missing: LinkedHashMap<ChunkPos, MutableList<BlockPos>>,
        known: Vec3?
    ): CompletableFuture<Double?> {
        val chunks = missing.entries.toList()
        if (chunks.size > 1536) {
            return CompletableFuture.completedFuture(null)
        }
        val acquired = try {
            reads.tryAcquire(250L, TimeUnit.MILLISECONDS)
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
            false
        }
        if (!acquired) {
            return CompletableFuture.completedFuture(null)
        }

        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(8L)
        val chunkMap = level.chunkSource.chunkMap
        val dimension = level.dimension()
        val storage = Supplier<DimensionDataStorage> { level.dataStorage }
        val current = SharedConstants.getCurrentVersion().dataVersion.version
        val pending = arrayOfNulls<CompletableFuture<BlockGetter?>>(chunks.size)

        fun load(index: Int): CompletableFuture<BlockGetter?> {
            pending[index]?.let { return it }
            val chunkPos = chunks[index].key
            val future = chunkMap.read(chunkPos)
                .thenApplyAsync { saved ->
                    val raw = saved.orElse(null) ?: return@thenApplyAsync null
                    val tag = if (ChunkStorage.getVersion(raw) < current) {
                        chunkMap.upgradeChunkTag(dimension, storage, raw, java.util.Optional.empty())
                    } else {
                        raw
                    }
                    decode(tag, chunkPos, level.minBuildHeight, level.height)
                }
                .exceptionally { null }
            pending[index] = future
            return future
        }

        fun next(index: Int): CompletableFuture<Double?> {
            if (index == chunks.size) {
                return CompletableFuture.completedFuture(known?.let { start.distanceTo(it) })
            }
            if (System.nanoTime() >= deadline) {
                return CompletableFuture.completedFuture(null)
            }
            for (ahead in index until min(chunks.size, index + READ_AHEAD)) {
                load(ahead)
            }
            return load(index).thenComposeAsync { view ->
                pending[index] = null
                val hit = if (view != null) {
                    firstHit(view, chunks[index].value, start, end)
                } else {
                    null
                }
                if (hit != null) {
                    CompletableFuture.completedFuture(start.distanceTo(hit))
                } else {
                    next(index + 1)
                }
            }
        }

        return try {
            next(0)
                .orTimeout(8L, TimeUnit.SECONDS)
                .exceptionally { null }
                .whenComplete { _, _ -> reads.release() }
        } catch (_: RuntimeException) {
            reads.release()
            CompletableFuture.completedFuture(null)
        }
    }

    internal fun firstHit(view: BlockGetter, cells: List<BlockPos>, start: Vec3, end: Vec3): Vec3? {
        for (pos in cells) {
            val state = view.getBlockState(pos)
            if (!VehicleLaserRangefinder.isLaserTransparent(state)) {
                val hit = state.getCollisionShape(view, pos).clip(start, end, pos)
                if (hit != null) {
                    return hit.location
                }
            }
        }
        return null
    }

    internal fun terrainFinal(status: String): Boolean {
        return TERRAIN_STATUSES.contains(status.removePrefix("minecraft:"))
    }

    internal fun decode(tag: CompoundTag, expected: ChunkPos, minimumY: Int, worldHeight: Int): BlockGetter? {
        if (!tag.contains("sections", 9) || tag.getInt("xPos") != expected.x || tag.getInt("zPos") != expected.z) {
            return null
        }
        if (!terrainFinal(tag.getString("Status"))) {
            return null
        }

        val sections = HashMap<Int, PalettedContainer<BlockState>>()
        val list = tag.getList("sections", 10)
        for (index in 0 until list.size) {
            val section = list.getCompound(index)
            if (section.contains("block_states", 10)) {
                val palette = blockCodec.parse(NbtOps.INSTANCE, section.getCompound("block_states"))
                    .result()
                    .orElse(null) ?: return null
                sections[section.getByte("Y").toInt()] = palette
            }
        }

        return object : BlockGetter {
            override fun getHeight(): Int = worldHeight

            override fun getMinBuildHeight(): Int = minimumY

            override fun getBlockEntity(pos: BlockPos): BlockEntity? = null

            override fun getFluidState(pos: BlockPos): FluidState = getBlockState(pos).fluidState

            override fun getBlockState(pos: BlockPos): BlockState {
                if ((pos.x shr 4) != expected.x || (pos.z shr 4) != expected.z) {
                    return Blocks.AIR.defaultBlockState()
                }
                return sections[pos.y shr 4]?.get(pos.x and 15, pos.y and 15, pos.z and 15)
                    ?: Blocks.AIR.defaultBlockState()
            }
        }
    }
}
