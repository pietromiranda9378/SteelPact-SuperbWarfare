package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.api.projectile.GuidedManeuverPolicy
import com.atsuishio.superbwarfare.api.projectile.PhysicalRocketFlight
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.api.projectile.RocketMotorFlight
import com.atsuishio.superbwarfare.api.projectile.TvPhysicalRocketFlight
import com.atsuishio.superbwarfare.data.CustomData
import com.atsuishio.superbwarfare.item.gun.resolvedProfileId
import com.atsuishio.superbwarfare.tools.blast.ExternalMunitionBlasts
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents
import com.google.gson.JsonObject
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3
import kotlin.math.ceil

object AircraftStorePerformance {
    const val TICKS_PER_SECOND: Double = 20.0
    const val UNGUIDED: String = "Unguided"
    const val UNPOWERED: String = "Unpowered"
    const val FREE_FALL: String = "Free fall"
    const val NO_CHARGE: String = "None"
    const val FFA_DEFAULT: String = "Ballistics mod default"
    const val NOT_AUTHORED: String = "Not authored"

    fun of(store: JsonObject, sources: Sources): Stats? {
        val category = store.get("Category")?.takeIf { it.isJsonPrimitive }?.asString ?: return null
        val flight = store.getAsJsonObject("Flight")
        if (category in setOf("VISUAL_ONLY", "TARGETING_POD", "ECM_POD", "MISSILE_LAUNCHER", "GUN_TURRET")) {
            return null
        }
        if (category == "BOMB") {
            return bomb(store)
        }
        val motorObj = motor(store)
        if (store.has("Guidance") && motorObj != null) {
            return motorStats(store, motorObj, flight)
        }
        if (flight != null) {
            return Stats(
                turnRateDegreesPerSecond = positive(flight, "TurnDegreesPerSecond"),
                explosiveKgTnt = charge(ExternalMunitionBlasts.storeCharge(store)),
                accelerationBlocksPerTickSquared = positive(flight, "AccelerationPerTick"),
                topSpeedBlocksPerTick = positive(flight, "MaxSpeed")
            )
        }
        if (store.has("Guidance")) {
            return Stats(
                turnRateDegreesPerSecond = Figure.none(FFA_DEFAULT),
                explosiveKgTnt = charge(ExternalMunitionBlasts.storeCharge(store)),
                accelerationBlocksPerTickSquared = Figure.none(FFA_DEFAULT),
                topSpeedBlocksPerTick = Figure.none(FFA_DEFAULT)
            )
        }
        return if (category == "AIR_TO_AIR") null else launched(store, category, sources)
    }

    private fun motor(store: JsonObject): JsonObject? {
        store.getAsJsonObject("MotorSummary")?.let { return it }
        val entry = MissileMotorTable.resolve(store) ?: return null
        val flight = store.getAsJsonObject("Flight")
        return if (flight == null || !flight.has("PhysicalMotor")) entry.summary() else null
    }

    private fun motorStats(store: JsonObject, motor: JsonObject, flight: JsonObject?): Stats {
        val corner = motor.get("T").asDouble
        val mach = motor.get("M").asDouble
        val scale = motor.get("S")
            ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }
            ?.asDouble
            ?.takeIf { it.isFinite() && it >= 1.0 }
            ?: 1.0
        val enforceCap = flight?.get("EnforceTurnDegreesCap")
            ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isBoolean }
            ?.asBoolean
            ?: false
        val turn = if (enforceCap) {
            flight?.let { number(it, "TurnDegreesPerSecond") }?.coerceAtMost(corner) ?: corner
        } else {
            corner
        }
        val _unused = scale
        return Stats(
            turnRateDegreesPerSecond = Figure.of(turn),
            explosiveKgTnt = charge(ExternalMunitionBlasts.storeCharge(store)),
            accelerationBlocksPerTickSquared = Figure.of(motor.get("A").asDouble * turn),
            topSpeedBlocksPerTick = Figure.of(mach * 400.0 * turn / 3.6 / TICKS_PER_SECOND),
            maxLoadFactorG = motor.get("G").asDouble,
            motorBurnSeconds = motor.get("B").asDouble,
            topSpeedMach = mach
        )
    }

    fun burnAcceleration(propulsion: PropulsionFigures): Double {
        return propulsion.averageAccelerationBlocksPerTickSquared
            ?: ((propulsion.maxSpeedBlocksPerTick - propulsion.launchSpeedBlocksPerTick).coerceAtLeast(0.0) /
                propulsion.thrustDurationTicks.coerceAtLeast(1))
    }

    private fun bomb(store: JsonObject): Stats? {
        val bomb = store.getAsJsonObject("Bomb") ?: return null
        val turnPerTick = number(bomb, "TurnDegreesPerTick") ?: 0.0
        val cluster = bomb.getAsJsonObject("Cluster")
        val tntKg = if (cluster != null) {
            val bomblet = TntEquivalents.sanitize(number(cluster, "BombletTntEquivalentKg") ?: 0.0)
            val count = number(cluster, "Count") ?: 0.0
            bomblet * count
        } else {
            TntEquivalents.sanitize(number(bomb, "TntEquivalentKg") ?: 0.0)
        }
        return Stats(
            turnRateDegreesPerSecond = if (turnPerTick > 0.0) Figure.of(turnPerTick * TICKS_PER_SECOND) else Figure.none(UNGUIDED),
            explosiveKgTnt = charge(tntKg),
            accelerationBlocksPerTickSquared = Figure.none(UNPOWERED),
            topSpeedBlocksPerTick = Figure.none(FREE_FALL)
        )
    }

    private fun launched(store: JsonObject, category: String, sources: Sources): Stats {
        val gunId = (if (category in setOf("GUN_POD", "ROCKET_POD")) text(store, "GunProfile") else null)
            ?: text(store, "LaunchGunProfile")
        val gun = gunId?.let { sources.gun(it) }
        val profileId = text(store, "ProjectileProfile") ?: gun?.projectileProfile
        val propulsion = profileId?.let { sources.propulsion(it) }
        val tnt = gun?.tntEquivalentKg?.takeIf { it > 0.0 } ?: (number(store, "TntEquivalentKg") ?: 0.0)
        val guided = category in setOf("LASER_GUIDED", "COMMAND_GUIDED")

        if (propulsion != null) {
            val burnSeconds = propulsion.thrustDurationTicks.takeIf { it > 0 }?.let { it.toDouble() / TICKS_PER_SECOND }
            return Stats(
                turnRateDegreesPerSecond = if (guided) Figure.of(propulsion.maxTurnRateDegreesPerSecond) else Figure.none(UNGUIDED),
                explosiveKgTnt = charge(TntEquivalents.sanitize(tnt)),
                accelerationBlocksPerTickSquared = Figure.of(burnAcceleration(propulsion)),
                topSpeedBlocksPerTick = Figure.of(propulsion.maxSpeedBlocksPerTick),
                maxLoadFactorG = if (guided) propulsion.maxLoadFactorG else null,
                motorBurnSeconds = burnSeconds,
                topSpeedMach = if (guided) propulsion.maxSpeedBlocksPerTick * TICKS_PER_SECOND * 3.6 / 400.0 else null
            )
        }

        val accelReason = if (gun == null) NOT_AUTHORED else UNPOWERED
        val speedFigure = gun?.velocityBlocksPerTick
            ?.takeIf { it.isFinite() && it > 0.0 }
            ?.let { Figure.of(it) }
            ?: Figure.none(NOT_AUTHORED)
        return Stats(
            turnRateDegreesPerSecond = if (guided) Figure.none(NOT_AUTHORED) else Figure.none(UNGUIDED),
            explosiveKgTnt = charge(TntEquivalents.sanitize(tnt)),
            accelerationBlocksPerTickSquared = Figure.none(accelReason),
            topSpeedBlocksPerTick = speedFigure
        )
    }

    private fun charge(kg: Double): Figure {
        return if (kg > 0.0) Figure.of(kg) else Figure.none(NO_CHARGE)
    }

    private fun positive(json: JsonObject, key: String): Figure {
        return number(json, key)?.takeIf { it > 0.0 }?.let { Figure.of(it) } ?: Figure.none(NOT_AUTHORED)
    }

    private fun number(json: JsonObject, key: String): Double? {
        val el = json.get(key)?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber } ?: return null
        return el.asDouble.takeIf { it.isFinite() }
    }

    private fun text(json: JsonObject, key: String): String? {
        val el = json.get(key)?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString } ?: return null
        return el.asString
    }

    data class Figure(
        val value: Double?,
        val reason: String?
    ) {
        companion object {
            fun of(value: Double): Figure = Figure(value, null)
            fun none(reason: String): Figure = Figure(null, reason)
        }
    }

    data class GunFigures(
        val velocityBlocksPerTick: Double,
        val tntEquivalentKg: Double,
        val projectileProfile: String?
    )

    object LoadedProfiles : Sources {
        override fun gun(id: String): GunFigures? {
            val data = CustomData.GUN_DATA.get(id) ?: return null
            val profileId = data.projectile.value.resolvedProfileId()
            return GunFigures(data.velocity, data.tntEquivalentKg, profileId?.toString())
        }

        override fun propulsion(profileId: String): PropulsionFigures? {
            val profile = ProjectileProfiles.resolve(ResourceLocation.tryParse(profileId)) ?: return null
            val tv = runCatching { TvPhysicalRocketFlight.fromProfile(profile) }.getOrNull()
            if (tv != null) {
                val motor = tv.guided.flight.motor
                val burnSec = motor.burnDurationSeconds
                return PropulsionFigures(
                    launchSpeedBlocksPerTick = 0.0,
                    maxSpeedBlocksPerTick = tv.guided.flight.maximumSpeedMetresPerSecond / TICKS_PER_SECOND * 0.3265188842196688,
                    thrustDurationTicks = ceil(burnSec * TICKS_PER_SECOND).toInt(),
                    maxTurnRateDegreesPerSecond = tv.guided.turnDegreesPerSecond,
                    averageAccelerationBlocksPerTickSquared = motor.deltaVelocityMetresPerSecond(0.0, burnSec) / burnSec / 400.0 * 0.3265188842196688,
                    maxLoadFactorG = tv.guided.maneuver.maxLoadFactorG
                )
            }

            val guided = profile.guidedPropulsion?.takeIf { it.isValid }
            if (guided != null) {
                return PropulsionFigures(
                    launchSpeedBlocksPerTick = guided.launchSpeed(),
                    maxSpeedBlocksPerTick = guided.maxSpeed,
                    thrustDurationTicks = guided.thrustDurationTicks,
                    maxTurnRateDegreesPerSecond = guided.maxTurnRateDegreesPerSecond,
                    averageAccelerationBlocksPerTickSquared = null,
                    maxLoadFactorG = GuidedManeuverPolicy.from(profile)?.maxLoadFactorG
                )
            }

            val motor = RocketMotorFlight.motorOf(profile)
            if (motor != null) {
                val launchSpeed = motor.exitSpeedMetresPerSecond * 0.32652 / TICKS_PER_SECOND
                val burnTicks = motor.burnTicks.coerceAtLeast(1)
                val sim = RocketMotorFlight(motor, 0.0, 0.0, Vec3(0.0, 0.0, 1.0))
                var v = Vec3(0.0, 0.0, launchSpeed)
                var peak = launchSpeed
                for (tick in 1..burnTicks) {
                    val stepped = sim.step(tick, v)
                    val speed = Vec3(stepped.x, stepped.y + 0.008005168395, stepped.z).length()
                    if (speed > peak) peak = speed
                    v = Vec3(0.0, 0.0, speed)
                }
                return PropulsionFigures(
                    launchSpeedBlocksPerTick = launchSpeed,
                    maxSpeedBlocksPerTick = peak,
                    thrustDurationTicks = burnTicks,
                    maxTurnRateDegreesPerSecond = 0.0,
                    averageAccelerationBlocksPerTickSquared = (peak - launchSpeed).coerceAtLeast(0.0) / burnTicks
                )
            }

            val physical = runCatching {
                profile.extension(PhysicalRocketFlight.ID)?.asJsonObject?.let { PhysicalRocketFlight.parseConfiguration(it) }
            }.getOrNull() ?: return null

            val burnSec = physical.motor.burnDurationSeconds
            return PropulsionFigures(
                launchSpeedBlocksPerTick = 0.0,
                maxSpeedBlocksPerTick = physical.maximumSpeedMetresPerSecond / TICKS_PER_SECOND,
                thrustDurationTicks = ceil(burnSec * TICKS_PER_SECOND).toInt().coerceAtLeast(1),
                maxTurnRateDegreesPerSecond = 0.0,
                averageAccelerationBlocksPerTickSquared = physical.motor.deltaVelocityMetresPerSecond(0.0, burnSec) / burnSec / 400.0
            )
        }
    }

    data class PropulsionFigures(
        val launchSpeedBlocksPerTick: Double,
        val maxSpeedBlocksPerTick: Double,
        val thrustDurationTicks: Int,
        val maxTurnRateDegreesPerSecond: Double,
        val averageAccelerationBlocksPerTickSquared: Double? = null,
        val maxLoadFactorG: Double? = null
    )

    interface Sources {
        fun gun(id: String): GunFigures?
        fun propulsion(profileId: String): PropulsionFigures?
    }

    data class Stats(
        val turnRateDegreesPerSecond: Figure,
        val explosiveKgTnt: Figure,
        val accelerationBlocksPerTickSquared: Figure,
        val topSpeedBlocksPerTick: Figure,
        val maxLoadFactorG: Double? = null,
        val motorBurnSeconds: Double? = null,
        val topSpeedMach: Double? = null
    )
}
