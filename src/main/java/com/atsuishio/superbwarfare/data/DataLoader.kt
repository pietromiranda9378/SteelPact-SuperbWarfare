package com.atsuishio.superbwarfare.data

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.data.ModColor.ModColorAdapter
import com.atsuishio.superbwarfare.data.StringOrVec3.StringOrVec3Adapter
import com.atsuishio.superbwarfare.data.vehicle.subdata.CollisionLevel
import com.atsuishio.superbwarfare.data.vehicle.subdata.CollisionLevel.LimitAdapter
import com.atsuishio.superbwarfare.network.PacketLimitProfiles
import com.atsuishio.superbwarfare.network.message.receive.DataSyncMessage
import com.atsuishio.superbwarfare.serialization.kserializer.CompressedStringSerializer
import com.atsuishio.superbwarfare.tools.sendPacket
import com.google.common.cache.CacheBuilder
import com.google.common.cache.CacheLoader
import com.google.common.cache.LoadingCache
import com.google.gson.FieldNamingPolicy
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.PackType
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent
import net.minecraftforge.event.AddReloadListenerEvent
import net.minecraftforge.event.OnDatapackSyncEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import java.nio.charset.StandardCharsets
import java.util.concurrent.atomic.AtomicLong
import java.util.function.Consumer
import kotlin.math.ceil

@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = Mod.MODID)
object DataLoader {

    @JvmField
    val GSON: Gson = createCommonBuilder().create()

    @OptIn(ExperimentalSerializationApi::class)
    val JSON = Json {
        isLenient = true
        ignoreUnknownKeys = true
        serializersModule = com.atsuishio.superbwarfare.serialization.serializersModule
        allowTrailingComma = true
        allowSpecialFloatingPointValues = true
    }

    @JvmField
    val JSON_OBJECT_CACHE: LoadingCache<Any, JsonObject> = CacheBuilder.newBuilder()
        .weakKeys()
        .build(object : CacheLoader<Any, JsonObject>() {
            override fun load(obj: Any): JsonObject {
                return GSON.toJsonTree(obj).getAsJsonObject()
            }
        })

    val LOADED_DATA = mutableMapOf<String, GeneralData<*>>()
    val LOADED_RESOURCE = mutableMapOf<String, GeneralData<*>>()

    val SERVER_LISTENER: ComplexJsonResourceReloadListener =
        ComplexJsonResourceReloadListener(LOADED_DATA, PackType.SERVER_DATA)
    val CLIENT_LISTENER: ComplexJsonResourceReloadListener =
        ComplexJsonResourceReloadListener(LOADED_RESOURCE, PackType.CLIENT_RESOURCES)

    internal const val DATA_SYNC_TARGET_COMPRESSED_BYTES = 524288
    internal const val DATA_SYNC_MAX_COMPRESSED_BYTES = 1047552
    internal const val DATA_SYNC_MAX_DECOMPRESSED_BYTES = 12582912
    private val NEXT_SYNC_ID = AtomicLong(0L)

    @SubscribeEvent
    fun addDataReloadListener(event: AddReloadListenerEvent) {
        event.addListener(SERVER_LISTENER)
    }

    @Suppress("unchecked_cast")
    @JvmOverloads
    fun <T> createData(
        directory: String,
        clazz: Class<T>,
        synced: Boolean = false,
        isKtData: Boolean = false,
        onReload: Consumer<Map<String, Any>>? = null
    ): DataMap<T> {
        val data = LOADED_DATA[directory]

        if (data != null) {
            return data.proxyMap as DataMap<T>
        } else {
            val proxyMap = DataMap<T>(directory, LOADED_DATA)
            LOADED_DATA[directory] = GeneralData(clazz, proxyMap, HashMap(), synced, isKtData, onReload)
            return proxyMap
        }
    }

    @Suppress("unchecked_cast")
    @JvmOverloads
    fun <T> createResource(
        directory: String,
        clazz: Class<T>,
        isKtData: Boolean = false,
        onReload: Consumer<Map<String, Any>>? = null
    ): DataMap<T> {
        val resource = LOADED_RESOURCE[directory]

        if (resource != null) {
            return resource.proxyMap as DataMap<T>
        } else {
            val proxyMap = DataMap<T>(directory, LOADED_RESOURCE)
            LOADED_RESOURCE[directory] = GeneralData(clazz, proxyMap, HashMap(), false, isKtData, onReload)
            return proxyMap
        }
    }

    // 务必在所有需要序列化GSON数据的地方调用，避免报错
    @JvmStatic
    fun createCommonBuilder(): GsonBuilder {
        return GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.UPPER_CAMEL_CASE)
            .setLenient()
            .serializeSpecialFloatingPointValues()
            .registerTypeAdapter(Vec2::class.java, Vec2Adapter())
            .registerTypeAdapter(Vec3::class.java, Vec3Adapter())
            .registerTypeAdapter(ResourceLocation::class.java, ResourceLocationAdapter())
            .registerTypeAdapter(SoundEvent::class.java, SoundEventAdapter())
            .registerTypeAdapter(ModColor::class.java, ModColorAdapter())
            .registerTypeAdapter(StringOrVec3::class.java, StringOrVec3Adapter())
            .registerTypeAdapter(CollisionLevel.Limit::class.java, LimitAdapter())
            .registerTypeAdapterFactory(ObjectToList.AdapterFactory())
            .registerTypeAdapterFactory(StringToObject.AdapterFactory())
    }


    /**
     * 将StringToObject和ObjectToList转换为原始值
     */
    @JvmStatic
    fun processValue(value: Any?): Any? {
        return when (value) {
            is ObjectToList<*> -> value.list.map { value -> processValue(value) }
            is StringToObject<*> -> processValue(value.value)
            else -> value
        }
    }

    internal fun buildSyncPackets(key: String, data: GeneralData<*>): List<DataSyncMessage> {
        val source = data.dataMap
        val cachedPackets = data.cachedSyncPackets
        if (cachedPackets != null && data.cachedSyncSource === source) {
            return cachedPackets
        }

        val fullJson = data.serializeMapToString(source)
        val fullUtf8Bytes = fullJson.toByteArray(StandardCharsets.UTF_8).size
        val fullCompressedBytes = if (fullUtf8Bytes <= DATA_SYNC_MAX_DECOMPRESSED_BYTES) {
            CompressedStringSerializer.compressedBytes(fullJson).size
        } else {
            Int.MAX_VALUE
        }

        val built = if (fullUtf8Bytes <= DATA_SYNC_MAX_DECOMPRESSED_BYTES && fullCompressedBytes <= DATA_SYNC_TARGET_COMPRESSED_BYTES) {
            listOf(DataSyncMessage(key, fullJson))
        } else {
            buildChunkedSyncPackets(key, data, source, fullUtf8Bytes, fullCompressedBytes)
        }

        data.cachedSyncSource = source
        data.cachedSyncPackets = built
        return built
    }

    private fun buildChunkedSyncPackets(
        key: String,
        data: GeneralData<*>,
        source: Map<String, Any>,
        fullUtf8Bytes: Int,
        fullCompressedBytes: Int
    ): List<DataSyncMessage> {
        if (source.isEmpty()) return listOf(DataSyncMessage(key, "{}"))

        val entries = source.entries.sortedBy { it.key }
        val estByRaw = ceil(fullUtf8Bytes.toDouble() / DATA_SYNC_MAX_DECOMPRESSED_BYTES).toInt()
        val estByCompressed = if (fullCompressedBytes == Int.MAX_VALUE) {
            estByRaw
        } else {
            ceil(fullCompressedBytes.toDouble() / DATA_SYNC_TARGET_COMPRESSED_BYTES).toInt()
        }
        val initialChunks = maxOf(2, estByRaw, estByCompressed).coerceAtMost(entries.size)
        val chunkPayloads = ArrayList<String>(initialChunks)

        fun emitRange(start: Int, endExclusive: Int) {
            val subset = LinkedHashMap<String, Any>(endExclusive - start)
            for (i in start until endExclusive) {
                val entry = entries[i]
                subset[entry.key] = entry.value
            }

            val json = data.serializeMapToString(subset)
            val utf8Bytes = json.toByteArray(StandardCharsets.UTF_8).size
            val compressedBytes = if (utf8Bytes <= PacketLimitProfiles.DATASET.maxDecompressedBytes) {
                CompressedStringSerializer.compressedBytes(json).size
            } else {
                Int.MAX_VALUE
            }

            val fits = utf8Bytes <= DATA_SYNC_MAX_DECOMPRESSED_BYTES && compressedBytes <= DATA_SYNC_TARGET_COMPRESSED_BYTES
            if (fits) {
                chunkPayloads.add(json)
            } else {
                val count = endExclusive - start
                if (count > 1) {
                    val mid = start + count / 2
                    emitRange(start, mid)
                    emitRange(mid, endExclusive)
                } else {
                    require(utf8Bytes <= PacketLimitProfiles.DATASET.maxDecompressedBytes && compressedBytes <= DATA_SYNC_MAX_COMPRESSED_BYTES) {
                        "Single data sync entry '${entries[start].key}' in '$key' exceeds wire limits ($utf8Bytes UTF-8 bytes, $compressedBytes compressed bytes)"
                    }
                    chunkPayloads.add(json)
                }
            }
        }

        val step = (entries.size + initialChunks - 1) / initialChunks
        var pos = 0
        while (pos < entries.size) {
            val next = (pos + step).coerceAtMost(entries.size)
            emitRange(pos, next)
            pos = next
        }

        if (chunkPayloads.size == 1) {
            return listOf(DataSyncMessage(key, chunkPayloads[0]))
        }

        require(chunkPayloads.size <= 128) {
            "Data sync '$key' required ${chunkPayloads.size} chunks (limit=128)"
        }

        val syncId = NEXT_SYNC_ID.incrementAndGet()
        return chunkPayloads.mapIndexed { index, payload ->
            DataSyncMessage(DataSyncMessage.chunkPath(key, syncId, index, chunkPayloads.size), payload)
        }
    }

    data class GeneralData<T>(
        val type: Class<*>,
        val proxyMap: DataMap<T>,
        @Volatile
        var dataMap: HashMap<String, Any>,
        val synced: Boolean,
        val isKtData: Boolean = false,
        val onReload: Consumer<Map<String, Any>>?
    ) {
        val mapType by lazy {
            TypeToken.getParameterized(HashMap::class.java, String::class.java, type)!!
        }

        @Volatile
        internal var cachedSyncSource: HashMap<String, Any>? = null

        @Volatile
        internal var cachedSyncPackets: List<DataSyncMessage>? = null

        fun serializeToString(): String {
            return serializeMapToString(dataMap)
        }

        internal fun serializeMapToString(map: Map<String, Any>): String {
            return if (isKtData) {
                JSON.encodeToString(serializer(mapType.type), map)
            } else {
                GSON.toJson(map)!!
            }
        }
    }

    @SubscribeEvent
    fun onDataPackSync(event: OnDatapackSyncEvent) {
        val server = event.playerList.server

        LOADED_DATA.filter { it.value.synced }.forEach { (key, data) ->
            val packets = buildSyncPackets(key, data)

            val player = event.player
            for (player in if (player != null) listOf(player) else event.playerList.players) {
                if (server.isSingleplayerOwner(player.gameProfile)) continue

                for (packet in packets) {
                    player.sendPacket(packet)
                }
            }
        }
    }

    @net.minecraftforge.fml.common.Mod.EventBusSubscriber(
        value = [Dist.CLIENT],
        modid = Mod.MODID,
        bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD
    )
    internal object ClientReloadListener {
        @SubscribeEvent
        fun addResourceReloadListener(event: RegisterClientReloadListenersEvent) {
            event.registerReloadListener(CLIENT_LISTENER)
        }
    }
}
