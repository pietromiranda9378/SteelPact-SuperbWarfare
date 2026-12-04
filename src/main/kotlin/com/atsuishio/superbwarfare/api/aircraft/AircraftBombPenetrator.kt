package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.entity.projectile.AerialBombEntity
import com.google.gson.JsonObject
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Explosion
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.event.ForgeEventFactory
import net.minecraftforge.event.level.ExplosionEvent
import net.minecraftforge.fml.ModList
import java.lang.reflect.Method

object AircraftBombPenetrator {
    private const val KEY: String = "BvpBombPenetrator"
    private const val FUZING_KEY: String = "BvpBombFuzing"
    private const val DIRECTION_X: String = "DirX"
    private const val DIRECTION_Y: String = "DirY"
    private const val DIRECTION_Z: String = "DirZ"

    private val factionsLoaded: Boolean by lazy {
        runCatching { ModList.get()?.isLoaded("ffafactions") == true }.getOrDefault(false)
    }

    private val protectedAtMethod: Method? by lazy {
        runCatching {
            Class.forName("dev.ffafactions.FactionsApi").getMethod("protectedAt", ServerLevel::class.java, BlockPos::class.java)
        }.getOrNull()
    }

    fun direction(bomb: AerialBombEntity): Vec3? {
        val data = bomb.persistentData
        if (!data.contains(KEY)) return null
        val tag = data.getCompound(KEY)
        if (tag.contains(DIRECTION_X)) {
            val velocity = Vec3(tag.getDouble(DIRECTION_X), tag.getDouble(DIRECTION_Y), tag.getDouble(DIRECTION_Z))
            if (velocity.lengthSqr() > 1.0E-6) {
                return velocity.normalize()
            }
        }
        val motion = bomb.deltaMovement
        return if (motion.lengthSqr() > 1.0E-6) motion.normalize() else Vec3(0.0, -1.0, 0.0)
    }

    fun isFuzing(bomb: AerialBombEntity): Boolean {
        return bomb.persistentData.contains(FUZING_KEY)
    }

    @JvmStatic
    internal fun resolveProtected(factionsPresent: Boolean, queryResult: Boolean?): Boolean {
        return factionsPresent && (queryResult == null || queryResult)
    }

    private fun protectedAt(level: ServerLevel, pos: BlockPos): Boolean {
        val method = protectedAtMethod
        if (!factionsLoaded && method == null) return false
        val result = runCatching { method?.invoke(null, level, pos) as? Boolean }.getOrNull()
        return resolveProtected(true, result)
    }

    private fun permittedToBreak(level: ServerLevel, bomb: AerialBombEntity, pos: BlockPos): Boolean {
        if (protectedAt(level, pos)) return false
        val explosion = Explosion(
            level,
            bomb,
            pos.x + 0.5,
            pos.y + 0.5,
            pos.z + 0.5,
            0.0f,
            false,
            Explosion.BlockInteraction.DESTROY,
        )
        if (ForgeEventFactory.onExplosionStart(level, explosion)) return false
        explosion.toBlow.add(pos)
        MinecraftForge.EVENT_BUS.post(ExplosionEvent.Detonate(level, explosion, ArrayList()))
        return explosion.toBlow.contains(pos) && !protectedAt(level, pos)
    }

    fun configure(bomb: AerialBombEntity, json: JsonObject) {
        require(!bomb.level().isClientSide)
        val config = Configuration(
            json.get("MaxDepthBlocks").asInt,
            json.get("MaxBlockHardness").asDouble,
            json.get("FuzeDelayTicks").asInt,
        )
        val tag = CompoundTag()
        tag.putInt("Depth", config.maxDepthBlocks)
        tag.putDouble("Hardness", config.maxBlockHardness)
        tag.putInt("Delay", config.fuzeDelayTicks)
        bomb.persistentData.put(KEY, tag)
    }

    fun begin(bomb: AerialBombEntity, hit: BlockHitResult): Boolean {
        val level = bomb.level() as? ServerLevel ?: return false
        val tag = bomb.persistentData.getCompound(KEY)
        if (!bomb.persistentData.contains(KEY) || bomb.persistentData.contains(FUZING_KEY)) return false

        val config = try {
            Configuration(tag.getInt("Depth"), tag.getDouble("Hardness"), tag.getInt("Delay"))
        } catch (_: IllegalArgumentException) {
            return false
        }

        val velocity = bomb.deltaMovement
        val direction = if (velocity.lengthSqr() > 1.0E-6) {
            velocity.normalize()
        } else {
            Vec3.atLowerCornerOf(hit.direction.opposite.normal).normalize()
        }

        var detonation = hit.location
        var previous: BlockPos? = null
        var crossed = 0
        for (step in 1..(config.maxDepthBlocks * 4)) {
            val point = hit.location.add(direction.scale(step * 0.25))
            val pos = BlockPos.containing(point)
            if (pos == previous) continue
            previous = pos
            if (level.chunkSource.getChunkNow(pos.x shr 4, pos.z shr 4) == null) break

            val state = level.getBlockState(pos)
            if (state.isAir) {
                if (crossed > 0) {
                    detonation = point
                    break
                }
                continue
            }

            val hardness = state.getDestroySpeed(level, pos).toDouble()
            if (!hardness.isFinite() || hardness < 0.0 || hardness > config.maxBlockHardness || !ExplosionConfig.explosionsBreakBlocks()) {
                break
            }
            if (!permittedToBreak(level, bomb, pos) || !level.destroyBlock(pos, false)) {
                break
            }
            crossed++
            detonation = point
            if (crossed >= config.maxDepthBlocks) break
        }

        tag.putDouble(DIRECTION_X, direction.x)
        tag.putDouble(DIRECTION_Y, direction.y)
        tag.putDouble(DIRECTION_Z, direction.z)
        bomb.persistentData.putInt(FUZING_KEY, config.fuzeDelayTicks)
        bomb.noPhysics = true
        bomb.setGravity(0.0f)
        bomb.deltaMovement = Vec3.ZERO
        bomb.setPos(detonation.x, detonation.y, detonation.z)
        AircraftMunitionDebug.log(bomb, "penetrator embedded blocks=$crossed fuzeTicks=${config.fuzeDelayTicks}")
        return true
    }

    fun tick(bomb: AerialBombEntity): Boolean {
        if (bomb.level().isClientSide || !bomb.persistentData.contains(FUZING_KEY)) return false
        bomb.deltaMovement = Vec3.ZERO
        bomb.noPhysics = true
        val remaining = bomb.persistentData.getInt(FUZING_KEY) - 1
        if (remaining > 0) {
            bomb.persistentData.putInt(FUZING_KEY, remaining)
        } else {
            bomb.persistentData.remove(FUZING_KEY)
            bomb.causeExplode(bomb.position())
            bomb.discard()
        }
        return true
    }

    data class Configuration(val maxDepthBlocks: Int, val maxBlockHardness: Double, val fuzeDelayTicks: Int) {
        init {
            require(maxDepthBlocks in 1..8)
            require(maxBlockHardness.isFinite() && maxBlockHardness in 0.1..50.0)
            require(fuzeDelayTicks in 1..20)
        }
    }
}
