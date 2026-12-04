package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.data.DataLoader
import com.atsuishio.superbwarfare.data.IDBasedData
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.network.PayloadContext
import com.atsuishio.superbwarfare.serialization.kserializer.CompressedString
import com.atsuishio.superbwarfare.tools.invoke
import kotlinx.serialization.Serializable
import kotlinx.serialization.serializer
import net.minecraft.network.chat.Component

@Serializable
data class DataSyncMessage(
    val path: String,
    val jsonData: CompressedString,
) : ClientPacketPayload() {

    override fun PayloadContext.handler() {
        try {
            applyDataSync(path, jsonData)
        } catch (exception: Exception) {
            Mod.LOGGER.error("Superb Warfare could not apply the server's {} data; disconnecting", path, exception)
            get().networkManager.disconnect(
                Component.literal(
                    "Superb Warfare could not apply the server's $path data: ${exception.message ?: exception.javaClass.simpleName}. See the client log."
                )
            )
        }
    }

    companion object {
        internal const val CHUNK_MARKER = "#chunk/"
        internal const val MAX_SYNC_CHUNKS = 128

        internal fun chunkPath(directory: String, syncId: Long, index: Int, total: Int): String {
            require(!directory.contains(CHUNK_MARKER)) {
                "Data directory '$directory' must not contain '$CHUNK_MARKER'"
            }
            require(total in 2..MAX_SYNC_CHUNKS) {
                "Invalid data sync chunk total $total for '$directory'"
            }
            require(index in 0 until total) {
                "Invalid data sync chunk index $index/$total for '$directory'"
            }
            return "$directory$CHUNK_MARKER$syncId/$index/$total"
        }
    }
}

private data class ChunkDescriptor(
    val directory: String,
    val syncId: Long,
    val index: Int,
    val total: Int,
)

private class PendingChunkSync(
    val syncId: Long,
    val total: Int,
    var nextIndex: Int,
    val merged: HashMap<String, Any>,
)

private val PENDING_CHUNK_SYNCS = HashMap<String, PendingChunkSync>()

internal fun clearPendingDataSyncs() {
    synchronized(PENDING_CHUNK_SYNCS) {
        PENDING_CHUNK_SYNCS.clear()
    }
}

private fun parseChunkDescriptor(path: String): ChunkDescriptor? {
    val markerIndex = path.indexOf(DataSyncMessage.CHUNK_MARKER)
    if (markerIndex < 0) return null

    val directory = path.substring(0, markerIndex)
    val parts = path.substring(markerIndex + DataSyncMessage.CHUNK_MARKER.length).split('/')
    if (parts.size != 3) {
        throw IllegalStateException("Malformed data sync chunk header '$path'")
    }
    val syncId = parts[0].toLongOrNull()
        ?: throw IllegalStateException("Malformed data sync chunk id in '$path'")
    val index = parts[1].toIntOrNull()
        ?: throw IllegalStateException("Malformed data sync chunk index in '$path'")
    val total = parts[2].toIntOrNull()
        ?: throw IllegalStateException("Malformed data sync chunk total in '$path'")
    if (total !in 2..DataSyncMessage.MAX_SYNC_CHUNKS || index !in 0 until total) {
        throw IllegalStateException("Out-of-range data sync chunk $index/$total in '$path'")
    }
    return ChunkDescriptor(directory, syncId, index, total)
}

@Suppress("UNCHECKED_CAST")
private fun decodeDataSyncMap(
    directory: String,
    data: DataLoader.GeneralData<*>,
    jsonData: String,
): Map<String, Any> {
    val map = if (data.isKtData) {
        DataLoader.JSON.decodeFromString(serializer(data.mapType.type), jsonData)
    } else {
        DataLoader.GSON.fromJson(jsonData, data.mapType)
    } as? Map<String, Any>
    return map ?: throw IllegalStateException("the server's $directory data decodes to nothing")
}

private fun populateIds(map: Map<String, Any>) {
    for ((key, value) in map) {
        if (value is IDBasedData) {
            value.setId(key)
        }
    }
}

internal fun applyDataSync(path: String, jsonData: String) {
    val chunk = parseChunkDescriptor(path)
    if (chunk == null) {
        val data = DataLoader.LOADED_DATA[path]
            ?: throw IllegalStateException("the server sent data for '$path', a directory this client's Superb Warfare does not load (different mod versions?)")
        val map = decodeDataSyncMap(path, data, jsonData)
        synchronized(PENDING_CHUNK_SYNCS) {
            PENDING_CHUNK_SYNCS.remove(path)
        }
        val nextMap = HashMap(map)
        populateIds(nextMap)
        data.dataMap = nextMap
        data.onReload?.invoke(nextMap)
        return
    }

    val data = DataLoader.LOADED_DATA[chunk.directory]
        ?: throw IllegalStateException("the server sent data for '${chunk.directory}', a directory this client's Superb Warfare does not load (different mod versions?)")
    val chunkMap = try {
        decodeDataSyncMap(chunk.directory, data, jsonData)
    } catch (exception: Exception) {
        synchronized(PENDING_CHUNK_SYNCS) {
            PENDING_CHUNK_SYNCS.remove(chunk.directory)
        }
        throw exception
    }

    val completedMap = synchronized(PENDING_CHUNK_SYNCS) {
        if (chunk.index == 0) {
            PENDING_CHUNK_SYNCS[chunk.directory] = PendingChunkSync(
                chunk.syncId,
                chunk.total,
                1,
                HashMap(chunkMap),
            )
            null
        } else {
            val pending = PENDING_CHUNK_SYNCS[chunk.directory]
            if (pending == null ||
                pending.syncId != chunk.syncId ||
                pending.total != chunk.total ||
                pending.nextIndex != chunk.index
            ) {
                PENDING_CHUNK_SYNCS.remove(chunk.directory)
                throw IllegalStateException(
                    "Unexpected data sync chunk ${chunk.index + 1}/${chunk.total} (sync ${chunk.syncId}) for '${chunk.directory}'"
                )
            }
            pending.merged.putAll(chunkMap)
            pending.nextIndex += 1
            if (pending.nextIndex == pending.total) {
                PENDING_CHUNK_SYNCS.remove(chunk.directory)
                pending.merged
            } else {
                null
            }
        }
    }

    if (completedMap != null) {
        populateIds(completedMap)
        data.dataMap = completedMap
        data.onReload?.invoke(completedMap)
    }
}