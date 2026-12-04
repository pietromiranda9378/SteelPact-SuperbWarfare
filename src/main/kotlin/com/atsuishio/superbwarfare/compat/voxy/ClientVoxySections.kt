package com.atsuishio.superbwarfare.compat.voxy

import java.lang.invoke.MethodHandles
import java.lang.reflect.InvocationTargetException
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ExecutionException
import java.util.concurrent.Future
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import java.util.function.LongToIntFunction
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.SectionPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraftforge.fml.ModList
import org.slf4j.LoggerFactory

internal class VoxyBlockSection(
    private val cells: Array<BlockState?>?,
    private val occupiedOctants: Int,
    val lod: Int = 0,
) {
    val voxelSize: Int
        get() = 1 shl lod

    fun atLod(level: Int): VoxyBlockSection {
        return if (level != lod && cells != null) VoxyBlockSection(cells, occupiedOctants, level) else this
    }

    fun containsBlocks(chunkX: Int, sectionY: Int, chunkZ: Int): Boolean {
        return (occupiedOctants and (1 shl octant(chunkX shr lod, sectionY shr lod, chunkZ shr lod))) != 0
    }

    fun block(x: Int, y: Int, z: Int): BlockState? {
        return cells?.get(
            ((x shr lod) and 31) or
                (((z shr lod) and 31) shl 5) or
                (((y shr lod) and 31) shl 10)
        )
    }

    companion object {
        val EMPTY = VoxyBlockSection(null, 0)

        private fun octant(x: Int, y: Int, z: Int): Int {
            return (x and 1) or ((z and 1) shl 1) or ((y and 1) shl 2)
        }

        fun copy(values: LongArray, blockId: LongToIntFunction, state: (Int) -> BlockState): VoxyBlockSection {
            require(values.size == 32768) { "Voxy LOD-zero section has ${values.size} cells, expected 32768" }
            var cells: Array<BlockState?>? = null
            var mask = 0
            val palette = HashMap<Int, BlockState>()
            var previousId = -1
            var previousState: BlockState? = null
            for (index in values.indices) {
                val id = blockId.applyAsInt(values[index])
                if (id == 0) continue
                if (previousId != id) {
                    previousState = palette.getOrPut(id) { state(id) }
                    previousId = id
                }
                val block = checkNotNull(previousState)
                if (!block.isAir) {
                    if (cells == null) {
                        cells = arrayOfNulls(values.size)
                    }
                    cells[index] = block
                    mask = mask or (1 shl octant(index ushr 4, index ushr 14, index ushr 9))
                }
            }
            return if (cells == null) EMPTY else VoxyBlockSection(cells, mask)
        }
    }
}

internal object ClientVoxySections {

    private val logger = LoggerFactory.getLogger(ClientVoxySections::class.java)
    private const val MAX_CACHED = 192
    private const val MAX_IN_FLIGHT = 32
    private const val MAX_NEW_PER_TICK = 12
    private const val MAX_PREFETCH = 4

    private val reader = ThreadPoolExecutor(
        2,
        2,
        10L,
        TimeUnit.SECONDS,
        ArrayBlockingQueue(32),
        { task -> Thread(task, "SBW Voxy collision reader").apply { isDaemon = true } },
    ).apply {
        allowCoreThreadTimeOut(true)
    }

    private val cache = LinkedHashMap<Key, Cached>(256, 0.75f, true)
    private val pending = HashMap<Key, Future<VoxyBlockSection?>>()
    private var world: Level? = null
    private var engine: Any? = null
    private var checkedTick = Long.MIN_VALUE
    private var starts = 0
    private var prefetchStarts = 0
    private var attempted = false
    private var api: Api? = null

    @Volatile
    private var epoch = 0L

    val WAITING = VoxyBlockSection(null, 0)
    private val failed = VoxyBlockSection(null, 0)

    private fun resolve(): Api? {
        if (attempted) return api
        attempted = true
        if (!ModList.get().isLoaded("voxy")) return null
        try {
            api = Api(ClientVoxySections::class.java.classLoader)
        } catch (e: Exception) {
            logger.error("Installed Voxy has an unsupported client collision API", e)
        } catch (e: LinkageError) {
            logger.error("Installed Voxy cannot link its client collision API", e)
        }
        return api
    }

    private fun invalidate(next: Any?) {
        epoch++
        pending.clear()
        cache.clear()
        engine = next
        starts = 0
        prefetchStarts = 0
    }

    fun clear() {
        invalidate(null)
        world = null
        checkedTick = Long.MIN_VALUE
    }

    fun tickIfUsed(level: Level) {
        if (world == level) {
            available(level)
        }
    }

    fun available(level: Level): Boolean {
        if (!level.isClientSide || Minecraft.getInstance().level !== level) return false
        if (world != level) {
            clear()
            world = level
        }
        val tick = (level as ClientLevel).gameTime
        if (checkedTick != tick) {
            checkedTick = tick
            starts = 0
            prefetchStarts = 0
            val bridge = resolve() ?: return false
            val current = try {
                bridge.current(level)
            } catch (e: ReflectiveOperationException) {
                logger.error("Voxy client collision world lookup failed", e)
                api = null
                null
            }
            if (current !== engine) {
                invalidate(current)
            }
            val iterator = pending.entries.iterator()
            while (iterator.hasNext()) {
                val entry = iterator.next()
                if (collect(entry.key, entry.value) != null) {
                    iterator.remove()
                }
            }
        }
        return engine != null
    }

    fun section(x: Int, y: Int, z: Int): VoxyBlockSection? = sample(0, x, y, z)

    fun prefetch(x: Int, y: Int, z: Int) {
        if (!canPrefetch()) return
        preferredSection(x, y, z) { lod, sx, sy, sz -> sample(lod, sx, sy, sz, prefetch = true) }
    }

    fun canPrefetch(): Boolean {
        return engine != null && prefetchStarts < MAX_PREFETCH && pending.size < MAX_PREFETCH && starts < MAX_NEW_PER_TICK - 1
    }

    fun preferredSection(x: Int, y: Int, z: Int): VoxyBlockSection? {
        return preferredSection(x, y, z) { lod, sx, sy, sz -> sample(lod, sx, sy, sz) }
    }

    internal inline fun preferredSection(x: Int, y: Int, z: Int, read: (Int, Int, Int, Int) -> VoxyBlockSection?): VoxyBlockSection? {
        for (lod in 0 until 5) {
            val result = read(lod, x shr lod, y shr lod, z shr lod)
            if (result != null) return result
        }
        return null
    }

    private fun collect(key: Key, future: Future<VoxyBlockSection?>): Cached? {
        if (!future.isDone) return null
        val completed = try {
            future.get(0L, TimeUnit.NANOSECONDS)
        } catch (_: TimeoutException) {
            return null
        } catch (e: ExecutionException) {
            logger.error(
                "Voxy LOD {} collision read failed for section [{},{},{}]",
                key.lod,
                SectionPos.x(key.pos),
                SectionPos.y(key.pos),
                SectionPos.z(key.pos),
                e.cause,
            )
            failed
        }
        return Cached(completed, checkedTick).also {
            cache[key] = it
            if (cache.size > MAX_CACHED) {
                cache.remove(cache.keys.first())
            }
        }
    }

    private fun sample(lod: Int, x: Int, y: Int, z: Int, prefetch: Boolean = false): VoxyBlockSection? {
        val key = Key(lod, SectionPos.asLong(x, y, z))
        cache[key]?.let { cached ->
            val ttl = if (cached.section != null && cached.section != failed) 200L else 40L
            if (checkedTick - cached.tick in 0L..ttl) {
                return cached.section
            }
            cache.remove(key)
        }

        pending[key]?.let { future ->
            val completed = collect(key, future) ?: return WAITING
            pending.remove(key)
            return completed.section
        }

        if (pending.size >= MAX_IN_FLIGHT || starts >= MAX_NEW_PER_TICK) {
            return WAITING
        }
        val bridge = api ?: return null
        val current = engine ?: return null
        val expectedEpoch = epoch
        try {
            bridge.retain.invoke(current)
        } catch (e: InvocationTargetException) {
            logger.warn("Voxy client collision engine stopped before acquiring section [{},{},{}]", x, y, z, e.cause)
            invalidate(null)
            return null
        }

        try {
            pending[key] = reader.submit<VoxyBlockSection?> {
                try {
                    if (expectedEpoch == epoch) bridge.read(current, lod, x, y, z) else null
                } finally {
                    bridge.release.invoke(current)
                }
            }
            starts++
            if (prefetch) {
                prefetchStarts++
            }
        } catch (_: RejectedExecutionException) {
            bridge.release.invoke(current)
        }
        return WAITING
    }

    internal class Api(private val loader: ClassLoader) {
        private val identifier = type("commonImpl.WorldIdentifier")
        private val engine = type("common.world.WorldEngine")
        private val section = type("common.world.WorldSection")
        private val mapper = type("common.world.other.Mapper")
        private val config = type("client.config.VoxyConfig")
        private val configInstance = config.getField("CONFIG")
        private val enabled = config.getField("enabled")
        private val rendering = config.getField("enableRendering")
        private val worldEngine = identifier.getMethod("ofEngineNullable", Level::class.java)
        private val live = engine.getMethod("isLive")
        val retain = engine.getMethod("acquireRef")
        val release = engine.getMethod("releaseRef")
        private val int = Int::class.javaPrimitiveType!!
        private val acquire = engine.getMethod("acquireIfExists", int, int, int, int)
        private val releaseSection = section.getMethod("release")
        private val copy = section.getMethod("copyData")
        private val getMapper = engine.getMethod("getMapper")
        private val getBlock = mapper.getMethod("getBlockStateFromBlockId", int)
        private val getId = MethodHandles.publicLookup().unreflect(mapper.getMethod("getBlockId", Long::class.javaPrimitiveType!!))

        init {
            val index = section.getMethod("getIndex", int, int, int)
            check(
                index.invoke(null, 1, 0, 0) == 1 &&
                    index.invoke(null, 0, 1, 0) == 1024 &&
                    index.invoke(null, 0, 0, 1) == 32 &&
                    index.invoke(null, 31, 31, 31) == 32767
            ) { "Unsupported Voxy section block index layout" }
            check(engine.getField("MAX_LOD_LAYER").getInt(null) == 4) {
                "Unsupported Voxy LOD hierarchy"
            }
        }

        private fun type(name: String): Class<*> = Class.forName("me.cortex.voxy.$name", false, loader)

        fun current(level: Level): Any? {
            val settings = configInstance.get(null) ?: return null
            if (!enabled.getBoolean(settings) || !rendering.getBoolean(settings)) return null
            return worldEngine.invoke(null, level)?.takeIf { live.invoke(it) == true }
        }

        fun read(worldEngine: Any, lod: Int, x: Int, y: Int, z: Int): VoxyBlockSection? {
            val sectionRef = acquire.invoke(worldEngine, lod, x, y, z) ?: return null
            return try {
                val values = copy.invoke(sectionRef) as LongArray
                val registry = getMapper.invoke(worldEngine)
                VoxyBlockSection.copy(
                    values,
                    { value -> getId.invokeExact(value) as Int },
                    { id ->
                        checkNotNull(getBlock.invoke(registry, id) as? BlockState) {
                            "Unknown Voxy block mapping $id in section [$x,$y,$z]"
                        }
                    },
                ).atLod(lod)
            } finally {
                releaseSection.invoke(sectionRef)
            }
        }
    }

    private data class Cached(
        val section: VoxyBlockSection?,
        val tick: Long,
    )

    private data class Key(
        val lod: Int,
        val pos: Long,
    )
}
