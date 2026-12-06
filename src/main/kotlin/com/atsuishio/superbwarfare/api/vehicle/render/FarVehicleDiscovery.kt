package com.atsuishio.superbwarfare.api.vehicle.render

import com.atsuishio.superbwarfare.mixins.FarTerrainEntityManagerAccessor
import com.atsuishio.superbwarfare.mixins.FarTerrainEntityStorageAccessor
import com.atsuishio.superbwarfare.mixins.FarTerrainServerLevelAccessor
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.chunk.storage.IOWorker
import net.minecraft.world.level.dimension.DimensionType
import net.minecraft.world.level.storage.LevelResource
import java.nio.file.Files
import java.nio.file.Path
import java.util.Optional
import java.util.concurrent.CompletableFuture

internal class FarVehicleDiscovery(private val level: ServerLevel) {
    private val visited = LinkedHashMap<Long, Long>()
    private val pending = LinkedHashMap<Long, CompletableFuture<Optional<CompoundTag>>>()
    private val regions = HashMap<Long, Pair<Long, Boolean>>()

    private val directory: Path by lazy {
        DimensionType.getStorageFolder(level.dimension(), level.server.getWorldPath(LevelResource.ROOT))
            .resolve("entities")
    }

    private val worker: IOWorker by lazy {
        val manager = (level as FarTerrainServerLevelAccessor).`sbw$getEntityManager`()
        val storage = (manager as FarTerrainEntityManagerAccessor).`sbw$getStorage`()
        (storage as FarTerrainEntityStorageAccessor).`sbw$getWorker`()
    }

    fun pump(candidates: Iterator<Long>, tick: Long) {
        val iterator = pending.entries.iterator()
        while (iterator.hasNext()) {
            val (key, future) = iterator.next()
            if (future.isDone) {
                iterator.remove()
                if (!future.isCompletedExceptionally) {
                    future.getNow(Optional.empty()).ifPresent { tag ->
                        FarVehicleIndex.get(level).discover(tag.getList("Entities", 10))
                    }
                    visited[key] = tick
                } else {
                    visited[key] = tick - 500L
                }
            }
        }

        var attempts = 0
        while (pending.size < 8 && candidates.hasNext() && attempts++ < 64) {
            val key = candidates.next()
            if (key in pending) continue
            val lastVisited = visited[key] ?: -12000L
            if (tick - lastVisited < 600L) continue
            if (level.areEntitiesLoaded(key)) {
                visited[key] = tick
                continue
            }
            val pos = ChunkPos(key)
            val regionKey = FarTerrainPolicy.key(pos.x shr 5, pos.z shr 5)
            val cachedRegion = regions[regionKey]
            val regionExists = if (cachedRegion != null && tick - cachedRegion.first < 600L) {
                cachedRegion.second
            } else {
                Files.isRegularFile(directory.resolve("r.${pos.x shr 5}.${pos.z shr 5}.mca")).also {
                    regions[regionKey] = tick to it
                }
            }
            if (!regionExists) {
                visited[key] = tick
            } else {
                pending[key] = worker.loadAsync(pos)
            }
        }

        while (visited.size > 32768) {
            visited.remove(visited.keys.first())
        }
        if (regions.size > 1024) {
            regions.entries.removeIf { tick - it.value.first > 600L }
        }
    }
}
