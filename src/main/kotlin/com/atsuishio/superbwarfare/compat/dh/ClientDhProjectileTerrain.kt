package com.atsuishio.superbwarfare.compat.dh

import com.atsuishio.superbwarfare.compat.voxy.ClientVoxyProjectileTerrain
import java.lang.reflect.Field
import java.lang.reflect.Method
import java.util.WeakHashMap
import kotlin.math.abs
import kotlin.math.ceil
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraftforge.fml.ModList
import org.slf4j.LoggerFactory

object ClientDhProjectileTerrain {

    private val logger = LoggerFactory.getLogger(ClientDhProjectileTerrain::class.java)
    private val noContact = ClientVoxyProjectileTerrain.Result(null, false)

    private var resolved = false
    private var terrainRepoField: Field? = null
    private var worldProxyField: Field? = null
    private var worldLoadedMethod: Method? = null
    private var getAllLoadedLevelWrappersMethod: Method? = null
    private var getWrappedMcObjectMethod: Method? = null
    private var raycastMethod: Method? = null
    private var createSoftCacheMethod: Method? = null
    private var resultSuccessField: Field? = null
    private var resultPayloadField: Field? = null
    private var raycastPosField: Field? = null
    private var raycastDataPointField: Field? = null
    private var vecXField: Field? = null
    private var vecYField: Field? = null
    private var vecZField: Field? = null
    private var dpDetailLevelField: Field? = null
    private var dpBlockStateField: Field? = null
    private var blockIsAirMethod: Method? = null
    private var blockIsLiquidMethod: Method? = null

    private val softCaches = WeakHashMap<Level, Any?>()

    private fun ensureResolved(): Boolean {
        if (resolved) return raycastMethod != null
        resolved = true
        if (!ModList.get().isLoaded("distanthorizons")) return false
        return try {
            val delayedClass = Class.forName("com.seibel.distanthorizons.api.DhApi\$Delayed")
            terrainRepoField = delayedClass.getField("terrainRepo")
            worldProxyField = delayedClass.getField("worldProxy")

            val worldProxyClass = Class.forName("com.seibel.distanthorizons.api.interfaces.world.IDhApiWorldProxy")
            worldLoadedMethod = worldProxyClass.getMethod("worldLoaded")
            getAllLoadedLevelWrappersMethod = worldProxyClass.getMethod("getAllLoadedLevelWrappers")

            val unsafeWrapperClass = Class.forName("com.seibel.distanthorizons.api.interfaces.IDhApiUnsafeWrapper")
            getWrappedMcObjectMethod = unsafeWrapperClass.getMethod("getWrappedMcObject")

            val repoClass = Class.forName("com.seibel.distanthorizons.api.interfaces.data.IDhApiTerrainDataRepo")
            val levelWrapperClass = Class.forName("com.seibel.distanthorizons.api.interfaces.world.IDhApiLevelWrapper")
            val cacheClass = Class.forName("com.seibel.distanthorizons.api.interfaces.data.IDhApiTerrainDataCache")
            raycastMethod = repoClass.getMethod(
                "raycast",
                levelWrapperClass,
                Double::class.javaPrimitiveType,
                Double::class.javaPrimitiveType,
                Double::class.javaPrimitiveType,
                Float::class.javaPrimitiveType,
                Float::class.javaPrimitiveType,
                Float::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
                cacheClass,
            )
            createSoftCacheMethod = repoClass.getMethod("createSoftCache")

            val resultClass = Class.forName("com.seibel.distanthorizons.api.objects.DhApiResult")
            resultSuccessField = resultClass.getField("success")
            resultPayloadField = resultClass.getField("payload")

            val raycastResultClass = Class.forName("com.seibel.distanthorizons.api.objects.data.DhApiRaycastResult")
            raycastPosField = raycastResultClass.getField("pos")
            raycastDataPointField = raycastResultClass.getField("dataPoint")

            val vec3iClass = Class.forName("com.seibel.distanthorizons.api.objects.math.DhApiVec3i")
            vecXField = vec3iClass.getField("x")
            vecYField = vec3iClass.getField("y")
            vecZField = vec3iClass.getField("z")

            val dataPointClass = Class.forName("com.seibel.distanthorizons.api.objects.data.DhApiTerrainDataPoint")
            dpDetailLevelField = dataPointClass.getField("detailLevel")
            dpBlockStateField = dataPointClass.getField("blockStateWrapper")

            val blockWrapperClass = Class.forName("com.seibel.distanthorizons.api.interfaces.block.IDhApiBlockStateWrapper")
            blockIsAirMethod = blockWrapperClass.getMethod("isAir")
            blockIsLiquidMethod = blockWrapperClass.getMethod("isLiquid")
            true
        } catch (t: Throwable) {
            logger.debug("Distant Horizons API unavailable for projectile terrain", t)
            raycastMethod = null
            false
        }
    }

    private fun resolveLevelWrapper(level: Level): Any? {
        if (!ensureResolved()) return null
        return try {
            val proxy = worldProxyField?.get(null) ?: return null
            if (worldLoadedMethod?.invoke(proxy) != true) return null
            val wrappers = getAllLoadedLevelWrappersMethod?.invoke(proxy) as? Iterable<*> ?: return null
            for (wrapper in wrappers) {
                if (wrapper == null) continue
                if (getWrappedMcObjectMethod?.invoke(wrapper) === level) {
                    return wrapper
                }
            }
            null
        } catch (_: Throwable) {
            null
        }
    }

    @JvmStatic
    fun available(level: Level): Boolean {
        if (!ensureResolved()) return false
        return try {
            terrainRepoField?.get(null) != null && resolveLevelWrapper(level) != null
        } catch (_: Throwable) {
            false
        }
    }

    @JvmStatic
    fun trace(level: Level, context: ClipContext, isLoaded: (Int, Int) -> Boolean): ClientVoxyProjectileTerrain.Result {
        if (!ensureResolved()) return noContact
        val repo = terrainRepoField?.get(null) ?: return noContact
        val wrapper = resolveLevelWrapper(level) ?: return noContact

        val from = context.from
        val to = context.to
        val delta = to.subtract(from)
        val length = delta.length()
        if (!length.isFinite() || length <= 1.0E-6) return noContact

        val dir = delta.scale(1.0 / length)
        val maxDistance = ceil(length).toInt().coerceAtLeast(1) + 2

        return try {
            val cache = softCaches.getOrPut(level) { createSoftCacheMethod?.invoke(repo) }
            val result = raycastMethod?.invoke(
                repo,
                wrapper,
                from.x,
                from.y,
                from.z,
                dir.x.toFloat(),
                dir.y.toFloat(),
                dir.z.toFloat(),
                maxDistance,
                cache,
            ) ?: return noContact

            val success = resultSuccessField?.getBoolean(result) == true
            val payload = resultPayloadField?.get(result) ?: return noContact
            if (!success) return noContact

            val dataPoint = raycastDataPointField?.get(payload) ?: return noContact
            val blockWrapper = dpBlockStateField?.get(dataPoint) ?: return noContact
            if (blockIsAirMethod?.invoke(blockWrapper) == true) return noContact
            if (blockIsLiquidMethod?.invoke(blockWrapper) == true &&
                context.getFluidShape(Blocks.WATER.defaultBlockState().fluidState, level, BlockPos.ZERO).isEmpty
            ) {
                return noContact
            }

            val posObj = raycastPosField?.get(payload) ?: return noContact
            val hitX = vecXField?.getInt(posObj) ?: return noContact
            val hitY = vecYField?.getInt(posObj) ?: return noContact
            val hitZ = vecZField?.getInt(posObj) ?: return noContact

            val detailLevel = (dpDetailLevelField?.getByte(dataPoint)?.toInt() ?: 0).coerceIn(0, 12)
            val cellSize = 1 shl detailLevel

            // Intersect ray against the LOD cell or block bounds, falling back to projection along the segment.
            val minX = hitX.toDouble()
            val minY = hitY.toDouble()
            val minZ = hitZ.toDouble()
            val maxX = minX + cellSize.toDouble()
            val maxY = minY + cellSize.toDouble()
            val maxZ = minZ + cellSize.toDouble()

            val hitDist = intersectBoxDistance(from, dir, minX, minY, minZ, maxX, maxY, maxZ)
                ?: dir.dot(Vec3(minX + cellSize * 0.5, minY + cellSize * 0.5, minZ + cellSize * 0.5).subtract(from))

            if (!hitDist.isFinite() || hitDist < 0.0 || hitDist > length + cellSize.toDouble()) {
                return noContact
            }

            val clampedDist = hitDist.coerceIn(0.0, length)
            val hitVec = from.add(dir.scale(clampedDist))
            val hitBlockPos = BlockPos.containing(hitVec)
            if (isLoaded(hitBlockPos.x shr 4, hitBlockPos.z shr 4)) {
                return noContact
            }

            val state = (getWrappedMcObjectMethod?.invoke(blockWrapper) as? BlockState) ?: Blocks.STONE.defaultBlockState()
            val hitDir = dominantDirection(dir.scale(-1.0))
            val hitResult = BlockHitResult(hitVec, hitDir, hitBlockPos, false)
            ClientVoxyProjectileTerrain.Result(hitResult, false, cellSize, state)
        } catch (t: Throwable) {
            logger.debug("Distant Horizons raycast failed", t)
            noContact
        }
    }

    private fun intersectBoxDistance(
        origin: Vec3,
        dir: Vec3,
        minX: Double,
        minY: Double,
        minZ: Double,
        maxX: Double,
        maxY: Double,
        maxZ: Double,
    ): Double? {
        var tMin = 0.0
        var tMax = Double.POSITIVE_INFINITY

        val origins = doubleArrayOf(origin.x, origin.y, origin.z)
        val dirs = doubleArrayOf(dir.x, dir.y, dir.z)
        val mins = doubleArrayOf(minX, minY, minZ)
        val maxs = doubleArrayOf(maxX, maxY, maxZ)

        for (i in 0..2) {
            if (abs(dirs[i]) < 1.0E-9) {
                if (origins[i] < mins[i] || origins[i] > maxs[i]) return null
            } else {
                val inv = 1.0 / dirs[i]
                var t1 = (mins[i] - origins[i]) * inv
                var t2 = (maxs[i] - origins[i]) * inv
                if (t1 > t2) {
                    val tmp = t1
                    t1 = t2
                    t2 = tmp
                }
                tMin = maxOf(tMin, t1)
                tMax = minOf(tMax, t2)
                if (tMin > tMax) return null
            }
        }
        return tMin
    }

    private fun dominantDirection(vec: Vec3): Direction {
        val ax = abs(vec.x)
        val ay = abs(vec.y)
        val az = abs(vec.z)
        return when {
            ay >= ax && ay >= az -> if (vec.y >= 0.0) Direction.UP else Direction.DOWN
            ax >= az -> if (vec.x >= 0.0) Direction.EAST else Direction.WEST
            else -> if (vec.z >= 0.0) Direction.SOUTH else Direction.NORTH
        }
    }
}
