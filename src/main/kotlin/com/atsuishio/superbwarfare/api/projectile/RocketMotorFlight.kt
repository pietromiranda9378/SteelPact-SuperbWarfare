package com.atsuishio.superbwarfare.api.projectile

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.util.Optional
import java.util.WeakHashMap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.DoubleTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.NbtAccounter
import net.minecraft.nbt.Tag
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.RandomSource
import net.minecraft.world.phys.Vec3

class RocketMotorFlight(
    val motor: Motor,
    val misalignmentRadians: Double,
    val rollPhaseRadians: Double,
    val launchAxis: Vec3
) {
    val burnoutFlightSeconds: Double
        get() = (motor.burnSeconds - motor.railSeconds).coerceAtLeast(0.0)

    val ignitionBurstStrength: Double
        get() = ignitionBurstStrength(motor.burnSeconds)

    init {
        require(misalignmentRadians.isFinite() && misalignmentRadians in 0.0..MAX_MISALIGNMENT_RADIANS)
        require(rollPhaseRadians.isFinite() && abs(rollPhaseRadians) <= 4.0 * PI)
        require(finite(launchAxis) && abs(launchAxis.lengthSqr() - 1.0) <= 1.0E-6)
    }

    private fun motorTime(tick: Int): Double {
        return (tick - 1) * SECONDS_PER_TICK + motor.railSeconds
    }

    fun thrusting(tick: Int): Boolean {
        return tick >= 1 && motorTime(tick) < motor.burnSeconds
    }

    fun burning(flightSeconds: Double): Boolean {
        return flightSeconds + motor.railSeconds < motor.burnSeconds
    }

    fun spinHz(motorSeconds: Double): Double {
        val b = motor.burnSeconds
        return if (motorSeconds <= 0.0) {
            motor.spinExitHz
        } else if (motorSeconds <= b) {
            motor.spinExitHz + (motor.spinBurnoutHz - motor.spinExitHz) * motorSeconds / b
        } else {
            motor.spinBurnoutHz * exp(-(motorSeconds - b) / SPIN_DECAY_SECONDS)
        }
    }

    fun turns(motorSeconds: Double): Double {
        if (motorSeconds <= 0.0) return 0.0
        val b = motor.burnSeconds
        val r0 = motor.spinExitHz
        val r1 = motor.spinBurnoutHz
        return if (motorSeconds <= b) {
            r0 * motorSeconds + 0.5 * (r1 - r0) / b * motorSeconds * motorSeconds
        } else {
            r0 * b + 0.5 * (r1 - r0) * b + r1 * SPIN_DECAY_SECONDS * (1.0 - exp(-(motorSeconds - b) / SPIN_DECAY_SECONDS))
        }
    }

    fun rollTurns(flightSeconds: Double): Double {
        return rollPhaseRadians / (2.0 * PI) + turns(flightSeconds.coerceAtLeast(0.0) + motor.railSeconds)
    }

    fun drawnRollTurns(flightSeconds: Double): Double {
        val peak = maxOf(motor.spinExitHz, motor.spinBurnoutHz)
        val scale = if (peak > MAX_DRAWN_ROLL_HZ) MAX_DRAWN_ROLL_HZ / peak else 1.0
        return rollPhaseRadians / (2.0 * PI) + scale * turns(flightSeconds.coerceAtLeast(0.0) + motor.railSeconds)
    }

    fun step(tick: Int, velocity: Vec3): Vec3 {
        require(tick >= 1 && finite(velocity))
        val t0 = motorTime(tick)
        val t1 = t0 + SECONDS_PER_TICK
        val b = motor.burnSeconds
        val burning = (minOf(t1, b) - maxOf(t0, 0.0)).coerceAtLeast(0.0)
        val fraction = burning / SECONDS_PER_TICK
        val midFrac = ((if (burning > 0.0) (t0 + minOf(t1, b)) * 0.5 else b) / b).coerceIn(0.0, 1.0)
        val mass = motor.massKg - (motor.massKg - motor.massEndKg) * midFrac

        val metresPerTick = BLOCKS_PER_METRE * SECONDS_PER_TICK
        val vx = velocity.x / metresPerTick
        val vy = velocity.y / metresPerTick
        val vz = velocity.z / metresPerTick
        val speed = sqrt(vx * vx + vy * vy + vz * vz)

        val hx: Double
        val hy: Double
        val hz: Double
        if (speed > 1.0E-9) {
            hx = vx / speed
            hy = vy / speed
            hz = vz / speed
        } else {
            hx = launchAxis.x
            hy = launchAxis.y
            hz = launchAxis.z
        }

        var ax = 0.0
        var ay = -GRAVITY
        var az = 0.0

        if (fraction > 0.0) {
            val flightMid = (tick - 0.5) * SECONDS_PER_TICK
            val axial = vx * launchAxis.x + vy * launchAxis.y + vz * launchAxis.z
            val vAxial = maxOf(axial, motor.exitSpeedMetresPerSecond)
            val gravityDropY = (vy - launchAxis.y * axial).coerceIn(-GRAVITY * flightMid, 0.0)
            val rx = launchAxis.x * vAxial
            val ry = launchAxis.y * vAxial + gravityDropY
            val rz = launchAxis.z * vAxial
            val rSpeed = sqrt(rx * rx + ry * ry + rz * rz)
            val rhx = if (rSpeed > 1.0E-9) rx / rSpeed else launchAxis.x
            val rhy = if (rSpeed > 1.0E-9) ry / rSpeed else launchAxis.y
            val rhz = if (rSpeed > 1.0E-9) rz / rSpeed else launchAxis.z

            val w = 1.0 - exp(-flightMid / WEATHERVANE_SECONDS)
            var bx = launchAxis.x * (1.0 - w) + rhx * w
            var by = launchAxis.y * (1.0 - w) + rhy * w
            var bz = launchAxis.z * (1.0 - w) + rhz * w
            val bn = sqrt(bx * bx + by * by + bz * bz)
            if (bn > 1.0E-9) {
                bx /= bn
                by /= bn
                bz /= bn
            } else {
                bx = rhx
                by = rhy
                bz = rhz
            }

            val vertical = abs(by) >= 0.95
            var e1x = if (vertical) 0.0 else bz
            var e1y = if (vertical) -bz else 0.0
            var e1z = if (vertical) by else -bx
            val n = sqrt(e1x * e1x + e1y * e1y + e1z * e1z)
            e1x /= n
            e1y /= n
            e1z /= n
            val e2x = by * e1z - bz * e1y
            val e2y = bz * e1x - bx * e1z
            val e2z = bx * e1y - by * e1x

            val tStart = maxOf(t0, 0.0)
            val tEnd = minOf(t1, b)
            val phi0 = rollPhaseRadians + 2.0 * PI * turns(tStart)
            val phi1 = rollPhaseRadians + 2.0 * PI * turns(tEnd)
            val dPhi = phi1 - phi0
            val phiMid = 0.5 * (phi0 + phi1)
            val sd = sin(misalignmentRadians) * (if (abs(dPhi) > 1.0E-6) sin(0.5 * dPhi) / (0.5 * dPhi) else 1.0)
            val cd = cos(misalignmentRadians)
            val cp = cos(phiMid)
            val sp = sin(phiMid)
            val thrust = motor.thrustNewtons * fraction / mass
            ax += thrust * (bx * cd + (e1x * cp + e2x * sp) * sd)
            ay += thrust * (by * cd + (e1y * cp + e2y * sp) * sd)
            az += thrust * (bz * cd + (e1z * cp + e2z * sp) * sd)
        }

        if (speed > 1.0E-9) {
            val area = (PI / 4.0) * motor.caliberMetres * motor.caliberMetres
            val drag = 0.5 * AIR_DENSITY * dragCoefficient(speed / SOUND_SPEED) * motor.dragFactor * area * speed * speed / mass
            ax -= drag * hx
            ay -= drag * hy
            az -= drag * hz
        }

        return Vec3(
            (vx + ax * SECONDS_PER_TICK) * metresPerTick,
            (vy + ay * SECONDS_PER_TICK) * metresPerTick,
            (vz + az * SECONDS_PER_TICK) * metresPerTick
        )
    }

    fun unstep(tick: Int, velocity: Vec3): Vec3 {
        var current = velocity
        repeat(3) {
            current = current.add(velocity.subtract(step(tick, current)))
        }
        return current
    }

    fun toTag(): CompoundTag {
        return CompoundTag().apply {
            putInt("Version", VERSION)
            put("Motor", motor.toTag())
            putDouble("Misalignment", misalignmentRadians)
            putDouble("RollPhase", rollPhaseRadians)
            put(
                "LaunchAxis",
                ListTag().apply {
                    add(DoubleTag.valueOf(launchAxis.x))
                    add(DoubleTag.valueOf(launchAxis.y))
                    add(DoubleTag.valueOf(launchAxis.z))
                }
            )
        }
    }

    companion object {
        @JvmField
        val ID = ResourceLocation("superbwarfare", "rocket_motor_v1")
        private val EXTENSION_KEYS = setOf("Schema", "Rocket", "Motor")
        private val motorCache = WeakHashMap<ResolvedProjectileProfile, Optional<Motor>>()
        const val SAVE_KEY = "SbwRocketMotorFlight"
        const val VERSION = 1
        const val BLOCKS_PER_METRE = 0.32652
        const val SECONDS_PER_TICK = 0.05
        const val TICKS_PER_SECOND = 20.0
        const val AIR_DENSITY = 1.112
        const val GRAVITY = 9.80665
        const val SOUND_SPEED = 340.29
        const val SPIN_DECAY_SECONDS = 5.0
        const val WEATHERVANE_SECONDS = 0.15
        const val MAX_MISALIGNMENT_RADIANS = 0.5
        const val MAX_DRAWN_ROLL_HZ = 6.0
        private val TAG_KEYS = setOf("Version", "Motor", "Misalignment", "RollPhase", "LaunchAxis")

        @JvmStatic
        fun motorOf(profile: ResolvedProjectileProfile?): Motor? {
            if (profile == null) return null
            val cached = synchronized(motorCache) {
                motorCache.getOrPut(profile) {
                    Optional.ofNullable(runCatching { parse(profile) }.getOrNull())
                }
            }
            return cached.orElse(null)
        }

        @JvmStatic
        fun parse(profile: ResolvedProjectileProfile): Motor? {
            return parseExtension(profile.extension(ID))
        }

        @JvmStatic
        fun parseExtension(raw: JsonElement?): Motor? {
            if (raw == null || raw.isJsonNull) return null
            require(raw.isJsonObject) { "rocket_motor_v1 must be an object" }
            val json = raw.asJsonObject
            require(json.keySet() == EXTENSION_KEYS && json.get("Schema").asInt == 1 && json.get("Rocket").asString.isNotBlank())
            return Motor.fromJson(json.getAsJsonObject("Motor"))
        }

        @JvmStatic
        fun ignitionBurstStrength(burnSeconds: Double): Double {
            return if (burnSeconds <= 0.0) 1.0 else sqrt(1.0 / burnSeconds).coerceIn(0.6, 2.0)
        }

        @JvmStatic
        fun dragCoefficient(mach: Double): Double {
            return when {
                mach < 0.8 -> 0.3
                mach < 1.1 -> 0.3 + (mach - 0.8) / 0.3 * 0.25
                else -> 0.55 * sqrt(1.1 / mach)
            }
        }

        @JvmStatic
        fun launch(motor: Motor, axis: Vec3, random: RandomSource): RocketMotorFlight {
            require(finite(axis) && axis.lengthSqr() > 1.0E-12)
            val misalignment = motor.maxMisalignmentRadians * sqrt(random.nextDouble())
            val rollPhase = random.nextDouble() * 2.0 * PI
            return RocketMotorFlight(motor, misalignment, rollPhase, axis.normalize())
        }

        @JvmStatic
        fun fromTag(tag: CompoundTag): RocketMotorFlight {
            require(tag.allKeys == TAG_KEYS && tag.getInt("Version") == VERSION && tag.contains("Motor", Tag.TAG_COMPOUND.toInt()) && tag.contains("LaunchAxis", Tag.TAG_LIST.toInt()))
            val a = tag.getList("LaunchAxis", Tag.TAG_DOUBLE.toInt())
            require(a.size == 3)
            return RocketMotorFlight(
                Motor.fromTag(tag.getCompound("Motor")),
                tag.getDouble("Misalignment"),
                tag.getDouble("RollPhase"),
                Vec3(a.getDouble(0), a.getDouble(1), a.getDouble(2))
            )
        }

        @JvmStatic
        fun writeSpawn(state: RocketMotorFlight?, buffer: FriendlyByteBuf) {
            buffer.writeBoolean(state != null)
            if (state != null) {
                buffer.writeNbt(state.toTag())
            }
        }

        @JvmStatic
        fun readSpawn(buffer: FriendlyByteBuf): RocketMotorFlight? {
            if (!buffer.readBoolean()) return null
            val tag = requireNotNull(buffer.readNbt(NbtAccounter(8192L)))
            return fromTag(tag)
        }

        private fun finite(v: Vec3): Boolean {
            return v.x.isFinite() && v.y.isFinite() && v.z.isFinite()
        }
    }

    data class Motor(
        val massKg: Double,
        val massEndKg: Double,
        val burnSeconds: Double,
        val thrustNewtons: Double,
        val caliberMetres: Double,
        val dragFactor: Double,
        val railMetres: Double,
        val spinExitHz: Double,
        val spinBurnoutHz: Double,
        val maxMisalignmentRadians: Double
    ) {
        private val startAcceleration: Double
            get() = thrustNewtons / massKg

        val exitSpeedMetresPerSecond: Double
            get() = sqrt(2.0 * startAcceleration * railMetres)

        val railSeconds: Double
            get() = exitSpeedMetresPerSecond / startAcceleration

        val burnTicks: Int
            get() = ceil(((burnSeconds - railSeconds) / SECONDS_PER_TICK).coerceAtLeast(0.0)).toInt()

        val impulseNewtonSeconds: Double
            get() = thrustNewtons * burnSeconds

        init {
            require(massKg.isFinite() && massKg in 0.1..5000.0)
            require(massEndKg.isFinite() && massEndKg > 0.05 && massEndKg <= massKg)
            require(burnSeconds.isFinite() && burnSeconds in 0.01..60.0)
            require(thrustNewtons.isFinite() && thrustNewtons > 0.0 && thrustNewtons <= 2000000.0)
            require(thrustNewtons / massEndKg <= 20000.0) { "Motor acceleration out of range" }
            require(caliberMetres.isFinite() && caliberMetres in 0.01..1.5)
            require(dragFactor.isFinite() && dragFactor in 0.1..5.0)
            require(railMetres.isFinite() && railMetres in 0.0..10.0)
            require(spinExitHz.isFinite() && spinExitHz in 0.0..100.0)
            require(spinBurnoutHz.isFinite() && spinBurnoutHz in 0.0..100.0)
            require(maxMisalignmentRadians.isFinite() && maxMisalignmentRadians in 0.0..MAX_MISALIGNMENT_RADIANS)
        }

        fun toTag(): CompoundTag {
            return CompoundTag().apply {
                putDouble("MassKg", massKg)
                putDouble("MassEndKg", massEndKg)
                putDouble("BurnSeconds", burnSeconds)
                putDouble("ThrustN", thrustNewtons)
                putDouble("CaliberM", caliberMetres)
                putDouble("CxK", dragFactor)
                putDouble("RailM", railMetres)
                putDouble("SpinExitHz", spinExitHz)
                putDouble("SpinBurnoutHz", spinBurnoutHz)
                putDouble("MaxMisalignmentRad", maxMisalignmentRadians)
            }
        }

        companion object {
            private val KEYS = setOf(
                "MassKg",
                "MassEndKg",
                "BurnSeconds",
                "ThrustN",
                "CaliberM",
                "CxK",
                "RailM",
                "SpinExitHz",
                "SpinBurnoutHz",
                "MaxMisalignmentRad"
            )
            private val JSON_KEYS = setOf(
                "MassKg",
                "MassEndKg",
                "BurnSeconds",
                "ThrustN",
                "CaliberM",
                "CxK",
                "RailM",
                "SpinExitHz",
                "SpinBurnoutHz",
                "MisalignmentMaxDeg"
            )

            @JvmStatic
            fun fromJson(json: JsonObject): Motor {
                require(json.keySet() == JSON_KEYS) { "Rocket motor keys ${json.keySet()}" }
                fun number(key: String): Double {
                    val value = json.get(key)
                    require(value.isJsonPrimitive && value.asJsonPrimitive.isNumber) {
                        "Rocket motor $key must be a number"
                    }
                    return value.asDouble
                }
                return Motor(
                    number("MassKg"),
                    number("MassEndKg"),
                    number("BurnSeconds"),
                    number("ThrustN"),
                    number("CaliberM"),
                    number("CxK"),
                    number("RailM"),
                    number("SpinExitHz"),
                    number("SpinBurnoutHz"),
                    Math.toRadians(number("MisalignmentMaxDeg"))
                )
            }

            @JvmStatic
            fun fromTag(tag: CompoundTag): Motor {
                require(tag.allKeys == KEYS && KEYS.all { tag.contains(it, Tag.TAG_DOUBLE.toInt()) })
                return Motor(
                    tag.getDouble("MassKg"),
                    tag.getDouble("MassEndKg"),
                    tag.getDouble("BurnSeconds"),
                    tag.getDouble("ThrustN"),
                    tag.getDouble("CaliberM"),
                    tag.getDouble("CxK"),
                    tag.getDouble("RailM"),
                    tag.getDouble("SpinExitHz"),
                    tag.getDouble("SpinBurnoutHz"),
                    tag.getDouble("MaxMisalignmentRad")
                )
            }
        }
    }
}
