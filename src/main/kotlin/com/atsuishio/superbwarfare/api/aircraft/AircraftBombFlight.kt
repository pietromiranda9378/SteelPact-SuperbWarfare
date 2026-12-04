package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalProjectileMotion
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.gson.JsonObject
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.phys.Vec3
import org.joml.Vector3d
import kotlin.math.acos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

object AircraftBombFlight {
    const val MAX_CLIMB_SINE: Double = 0.0
    const val TV_SPEED_CAP: Double = 5.555555555555555
    const val TV_OVERSPEED_RETAIN: Double = 0.97
    const val TV_SPEED_HOLD_GAIN: Double = 0.6
    const val TV_MAX_RECOVERY_SINE: Double = 0.7
    const val TV_LIFETIME_TICKS: Int = 1800

    @JvmStatic
    fun launchOrigin(vehicle: VehicleEntity, local: Vec3): Vec3 {
        val point = vehicle.getVehicleTransform(1.0f).transformPosition(Vector3d(local.x, local.y, local.z))
        return Vec3(point.x, point.y, point.z)
    }

    @JvmStatic
    fun initialMotion(platformMotion: Vec3): Vec3 {
        return platformMotion.add(0.0, -0.04, 0.0)
    }

    @JvmStatic
    fun horizontalDragFactor(multiplier: Double): Double {
        return (1.0 - 0.0025 * multiplier.coerceIn(0.0, 20.0)).coerceIn(0.8, 1.0)
    }

    @JvmStatic
    fun applyHorizontalDrag(motion: Vec3, multiplier: Double): Vec3 {
        val factor = horizontalDragFactor(multiplier)
        return Vec3(motion.x * factor, motion.y, motion.z * factor)
    }

    @JvmStatic
    fun afterPredictedAirStep(motion: Vec3, gravity: Double, multiplier: Double): Vec3 {
        return applyHorizontalDrag(NominalProjectileMotion.afterFastThrowableAirStep(motion, gravity), multiplier)
    }

    @JvmStatic
    fun afterPredictedAirStep(
        motion: Vec3,
        gravity: Double,
        multiplier: Double,
        retarder: AircraftBombRetarder?,
    ): Vec3 {
        val afterGravity = NominalProjectileMotion.afterFastThrowableAirStep(motion, gravity)
        if (retarder != null) {
            retarder.advance(afterGravity)?.let { return it }
        }
        return applyHorizontalDrag(afterGravity, multiplier)
    }

    @JvmStatic
    fun limitClimb(direction: Vec3): Vec3 {
        if (direction.y <= MAX_CLIMB_SINE) {
            return direction
        }
        val horizontal = sqrt(direction.x * direction.x + direction.z * direction.z)
        if (horizontal < 1.0E-6) {
            return Vec3(0.0, 0.0, sqrt(1.0))
        }
        val scale = sqrt(1.0) / horizontal
        return Vec3(direction.x * scale, 0.0, direction.z * scale)
    }

    @JvmStatic
    fun tvGlideDirection(position: Vec3, velocity: Vec3, aim: Vec3?, glide: Glide): Vec3? {
        val speed = velocity.length()
        if (!speed.isFinite()) return null

        var heading = aim?.subtract(position)?.let { Vec3(it.x, 0.0, it.z) }
        if (heading == null || heading.lengthSqr() < 1.0E-6) {
            heading = Vec3(velocity.x, 0.0, velocity.z)
        }
        if (heading.lengthSqr() < 1.0E-10) return null

        heading = heading.normalize()
        val bestSine = 1.0 / sqrt(1.0 + glide.liftToDrag * glide.liftToDrag)
        val sinkSine = (bestSine + TV_SPEED_HOLD_GAIN * (glide.bestSpeed - speed) / glide.bestSpeed)
            .coerceIn(0.0, max(bestSine, TV_MAX_RECOVERY_SINE))

        if (aim != null) {
            val line = aim.subtract(position)
            if (line.lengthSqr() > 1.0E-6) {
                val unit = line.normalize()
                if (-unit.y >= sinkSine) {
                    return unit
                }
            }
        }

        val level = sqrt(1.0 - sinkSine * sinkSine)
        return Vec3(heading.x * level, -sinkSine, heading.z * level)
    }

    @JvmStatic
    fun guidedDirection(position: Vec3, target: Vec3, glide: Glide): Vec3? {
        val line = target.subtract(position)
        if (line.lengthSqr() <= 1.0) return null

        val unit = line.normalize()
        if (-unit.y >= 1.0 / sqrt(1.0 + glide.liftToDrag * glide.liftToDrag)) {
            return unit
        }

        val aim = line.add(
            0.0,
            min(35.0, min((-line.y).coerceAtLeast(0.0) * 0.5, hypot(line.x, line.z) * 0.8)),
            0.0,
        )
        if (aim.lengthSqr() <= 1.0) return null
        return limitClimb(aim.normalize())
    }

    @JvmStatic
    fun envelopeTurn(speed: Double, gravity: Double, glide: Glide): Double {
        if (speed <= 1.0E-6 || !speed.isFinite()) return 0.0
        val g = if (gravity.isFinite()) gravity.coerceAtLeast(0.0) else 0.0
        val ratio = speed / glide.bestSpeed
        val liftMax = glide.maxG * g * ratio * ratio
        return if (liftMax * liftMax - g * g > 0.0) sqrt(liftMax * liftMax - g * g) / speed else 0.0
    }

    @JvmStatic
    fun tvMaxTurn(speed: Double, gravity: Double, maxTurn: Double, glide: Glide): Double {
        return min(maxTurn, envelopeTurn(speed, gravity, glide))
    }

    @JvmStatic
    fun limitTvSpeed(velocity: Vec3, previousSpeed: Double): Vec3 {
        val speed = velocity.length()
        val prev = if (previousSpeed.isFinite()) previousSpeed else 0.0
        val ceiling = max(TV_SPEED_CAP, TV_SPEED_CAP + (prev - TV_SPEED_CAP) * TV_OVERSPEED_RETAIN)
        return if (speed > ceiling && speed.isFinite()) velocity.scale(ceiling / speed) else velocity
    }

    @JvmStatic
    fun glideStep(start: Vec3, gravity: Double, desired: Vec3?, maxTurn: Double, glide: Glide): Vec3 {
        val speed0 = start.length()
        val g = if (gravity.isFinite()) gravity.coerceAtLeast(0.0) else 0.0
        if (speed0 <= 1.0E-6 || !speed0.isFinite()) {
            return start.add(0.0, -g, 0.0)
        }

        val dir = start.scale(1.0 / speed0)
        val speed = (speed0 - g * dir.y).coerceAtLeast(0.0)
        val down = Vec3(0.0, -g, 0.0)
        val across = down.subtract(dir.scale(down.dot(dir)))
        var turned = dir
        if (desired != null && maxTurn > 0.0) {
            val wanted = acos(dir.dot(desired).coerceIn(-1.0, 1.0))
            if (wanted > 1.0E-6) {
                val ratio = (maxTurn / wanted).coerceAtMost(1.0)
                turned = dir.scale(1.0 - ratio).add(desired.scale(ratio)).normalize()
            }
        }

        val liftRequired = turned.subtract(dir).scale(speed).subtract(across)
        val ratio = speed / glide.bestSpeed
        val liftMax = glide.maxG * g * ratio * ratio
        val required = liftRequired.length()
        val lift = if (required > liftMax && required > 1.0E-12) liftRequired.scale(liftMax / required) else liftRequired
        val newDirection = dir.scale(speed).add(across).add(lift)
        if (newDirection.lengthSqr() < 1.0E-12) {
            return start.add(0.0, -g, 0.0)
        }

        val k = g / (2.0 * glide.liftToDrag * glide.bestSpeed * glide.bestSpeed)
        val bigK = glide.bestSpeed * glide.bestSpeed / (2.0 * glide.liftToDrag * max(g, 1.0E-9))
        val a = lift.length()
        return newDirection.normalize().scale(
            (speed - (k * speed * speed + bigK * a * a / max(speed * speed, 1.0E-4))).coerceAtLeast(0.0)
        )
    }

    data class Glide(val liftToDrag: Double, val bestSpeed: Double, val maxG: Double) {
        init {
            require(liftToDrag.isFinite() && liftToDrag in 0.5..20.0)
            require(bestSpeed.isFinite() && bestSpeed in 1.0..40.0)
            require(maxG.isFinite() && maxG in 0.5..10.0)
        }

        companion object {
            const val LD_KEY: String = "BvpBombLiftToDrag"
            const val SPEED_KEY: String = "BvpBombBestGlideSpeed"
            const val MAX_G_KEY: String = "BvpBombMaxG"
            const val LD_JSON: String = "LiftToDrag"
            const val SPEED_JSON: String = "BestGlideSpeed"
            const val MAX_G_JSON: String = "MaxG"
            val DEFAULT: Glide = Glide(3.0, 6.0, 2.5)
            val TV_DEFAULT: Glide = Glide(4.5, 4.5, 4.0)

            @JvmOverloads
            fun of(data: CompoundTag, fallback: Glide = DEFAULT): Glide {
                return runCatching {
                    Glide(
                        if (data.contains(LD_KEY)) data.getDouble(LD_KEY) else fallback.liftToDrag,
                        if (data.contains(SPEED_KEY)) data.getDouble(SPEED_KEY) else fallback.bestSpeed,
                        if (data.contains(MAX_G_KEY)) data.getDouble(MAX_G_KEY) else fallback.maxG,
                    )
                }.getOrDefault(fallback)
            }

            fun store(data: CompoundTag, bomb: JsonObject) {
                bomb.get(LD_JSON)?.let { data.putDouble(LD_KEY, it.asDouble) }
                bomb.get(SPEED_JSON)?.let { data.putDouble(SPEED_KEY, it.asDouble) }
                bomb.get(MAX_G_JSON)?.let { data.putDouble(MAX_G_KEY, it.asDouble) }
            }
        }
    }
}
