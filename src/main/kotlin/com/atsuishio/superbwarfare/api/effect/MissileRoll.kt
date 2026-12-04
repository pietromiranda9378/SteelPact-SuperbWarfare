package com.atsuishio.superbwarfare.api.effect

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile
import com.google.gson.JsonElement
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import java.util.WeakHashMap
import kotlin.math.min

object MissileRoll {
    const val MAX_HZ: Double = 12.0
    @JvmField
    val EXTENSION: ResourceLocation = ResourceLocation("superbwarfare", "missile_roll_v1")
    private val cache = WeakHashMap<ResolvedProjectileProfile, Roll>()
    private val NONE = Roll(-1.0, 0.0, 1.0)
    const val STILL_FRACTION: Double = 0.6

    @JvmStatic
    fun of(entity: Entity): Roll? {
        val profile = runCatching { ProjectileProfiles.resolve(entity) }.getOrNull() ?: return null
        val roll = synchronized(cache) {
            cache.getOrPut(profile) { parse(profile) }
        }
        return roll.takeIf { it != NONE }
    }

    private fun parse(profile: ResolvedProjectileProfile): Roll {
        return runCatching {
            val obj = profile.extension(EXTENSION)?.asJsonObject ?: return NONE
            val hz = obj.get("RollHz").asDouble
            val acceleration = obj.get("RollAccelerationHzPerSecond")?.asDouble ?: 0.0
            require(hz.isFinite() && hz in 0.0..100.0 && acceleration.isFinite() && acceleration in 0.0..1000.0)
            val direction: JsonElement? = obj.get("Direction")
            val sign = if (direction?.asString == "COUNTERCLOCKWISE") 1.0 else -1.0
            Roll(min(hz, MAX_HZ), acceleration, sign)
        }.getOrDefault(NONE)
    }

    @JvmStatic
    fun state(entity: Entity, seconds: Double): DoubleArray? {
        val roll = of(entity) ?: return null
        return doubleArrayOf(roll.turns(seconds), if (roll.hz > 0.0) roll.fraction(seconds) else STILL_FRACTION)
    }

    @JvmStatic
    fun plumeScale(fraction: Double): Double {
        return 0.25 + 1.25 * fraction.coerceIn(0.0, 1.0)
    }

    class Roll(val hz: Double, val acceleration: Double, val sign: Double) {
        val spinUp: Double
            get() = if (hz > 0.0 && acceleration > 0.0) hz / acceleration else 0.0

        fun rate(seconds: Double): Double {
            if (hz <= 0.0 || seconds <= 0.0) return 0.0
            return if (acceleration <= 0.0) hz else min(hz, acceleration * seconds)
        }

        fun turns(seconds: Double): Double {
            if (hz <= 0.0 || seconds <= 0.0) return 0.0
            if (acceleration <= 0.0) return sign * hz * seconds
            val rampTime = hz / acceleration
            val rawTurns = if (seconds <= rampTime) {
                0.5 * acceleration * seconds * seconds
            } else {
                0.5 * hz * rampTime + hz * (seconds - rampTime)
            }
            return sign * rawTurns
        }

        fun fraction(seconds: Double): Double {
            return if (hz <= 0.0) 0.0 else (rate(seconds) / hz).coerceIn(0.0, 1.0)
        }
    }
}
