package com.atsuishio.superbwarfare.api.vehicle.flight

import org.joml.Quaterniond
import org.joml.Vector3d
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

interface HelicopterWtSuite {
    fun wtSuiteActive(): Boolean

    fun wtViewData(): HelicopterWtViewData?

    fun wtThrottle(): Double

    fun wtCollective(): Double

    fun wtRotor(): Double
}

object HelicopterWtSuites {
    @JvmStatic
    fun of(vehicle: Any?): HelicopterWtSuite? =
        (vehicle as? HelicopterWtSuite)?.takeIf { it.wtSuiteActive() }

    @JvmStatic
    fun active(vehicle: Any?): Boolean = of(vehicle) != null
}

enum class HelicopterWtPilotView(val firstPerson: Boolean) {
    COCKPIT(true),
    NOSE(true),
    CHASE(false);

    fun next(): HelicopterWtPilotView {
        val all = entries
        return all[(ordinal + 1) % all.size]
    }

    companion object {
        @JvmField
        val FIRST: HelicopterWtPilotView = COCKPIT
    }
}

data class HelicopterWtGunnerView(
    val seat: Int,
    val sightX: Double,
    val sightY: Double,
    val sightZ: Double,
    val yawLimit: Float,
    val pitchUp: Float,
    val pitchDown: Float,
) {
    init {
        for ((name, value) in listOf("sightX" to sightX, "sightY" to sightY, "sightZ" to sightZ)) {
            require(value.isFinite()) { "Helicopter suite view data: $name = $value is not a number" }
        }
        require(seat >= 1) { "Helicopter suite view data: gunner seat = $seat, a gunner seat is 1 or higher" }
        require(yawLimit > 0.0F && yawLimit <= 180.0F) { "Helicopter suite view data: gunner yawLimit = $yawLimit is outside (0, 180]" }
        require(pitchUp > 0.0F && pitchUp <= 90.0F) { "Helicopter suite view data: gunner pitchUp = $pitchUp is outside (0, 90]" }
        require(pitchDown > 0.0F && pitchDown <= 90.0F) { "Helicopter suite view data: gunner pitchDown = $pitchDown is outside (0, 90]" }
    }
}

data class HelicopterWtViewData(
    val noseX: Double,
    val noseY: Double,
    val noseZ: Double,
    val gunner: HelicopterWtGunnerView?,
    val topSpeedKmh: Double,
) {
    init {
        for ((name, value) in listOf("noseX" to noseX, "noseY" to noseY, "noseZ" to noseZ)) {
            require(value.isFinite()) { "Helicopter suite view data: $name = $value is not a number" }
        }
        require(topSpeedKmh.isFinite() && topSpeedKmh > 0.0) {
            "Helicopter suite view data: topSpeedKmh = $topSpeedKmh is not above 0"
        }
    }

    fun isGunnerSeat(seat: Int): Boolean = gunner != null && seat == gunner.seat
}

object HelicopterWtFaultLog {
    private val seen = ConcurrentHashMap.newKeySet<String>()

    @JvmStatic
    fun first(vehicleId: String, key: String): Boolean = seen.add("$vehicleId|$key")

    @JvmStatic
    fun text(vehicleId: String, what: String, consequence: String): String =
        "Helicopter suite fault on $vehicleId: $what. $consequence."

    @JvmStatic
    fun notNumber(vararg named: Pair<String, Double>): String? =
        named.firstOrNull { !it.second.isFinite() }?.first

    @JvmStatic
    fun forget() {
        seen.clear()
    }
}

object HelicopterWtGunnerLimits {
    @JvmStatic
    fun invalid(lookYaw: Float, lookPitch: Float, bodyYaw: Float, bodyPitch: Float, bodyRoll: Float): String? =
        HelicopterWtFaultLog.notNumber(
            "lookYaw" to lookYaw.toDouble(),
            "lookPitch" to lookPitch.toDouble(),
            "bodyYaw" to bodyYaw.toDouble(),
            "bodyPitch" to bodyPitch.toDouble(),
            "bodyRoll" to bodyRoll.toDouble(),
        )

    @JvmStatic
    fun relative(lookYaw: Float, lookPitch: Float, bodyYaw: Float, bodyPitch: Float, bodyRoll: Float): Relative {
        val bad = invalid(lookYaw, lookPitch, bodyYaw, bodyPitch, bodyRoll)
        require(bad == null) { "Helicopter suite gunner look: $bad is not a number" }
        val ray = direction(lookYaw.toDouble(), lookPitch.toDouble())
        body(bodyYaw, bodyPitch, bodyRoll).conjugate(Quaterniond()).transform(ray)
        val horizontal = hypot(ray.x, ray.z)
        return Relative(
            yaw = if (horizontal < 1.0E-10) 0.0 else Math.toDegrees(atan2(-ray.x, ray.z)),
            pitch = Math.toDegrees(atan2(-ray.y, horizontal)),
        )
    }

    @JvmStatic
    fun clamp(
        lookYaw: Float,
        lookPitch: Float,
        bodyYaw: Float,
        bodyPitch: Float,
        bodyRoll: Float,
        yawLimit: Float,
        pitchUp: Float,
        pitchDown: Float,
    ): Look {
        require(yawLimit > 0.0F && pitchUp > 0.0F && pitchDown > 0.0F) {
            "Helicopter suite gunner limits must be above zero: yaw $yawLimit, up $pitchUp, down $pitchDown"
        }
        val local = relative(lookYaw, lookPitch, bodyYaw, bodyPitch, bodyRoll)
        val yaw = local.yaw.coerceIn(-yawLimit.toDouble(), yawLimit.toDouble())
        val pitch = local.pitch.coerceIn(-pitchUp.toDouble(), pitchDown.toDouble())
        if (yaw == local.yaw && pitch == local.pitch) {
            return Look(lookYaw, lookPitch, false)
        }
        val ray = direction(yaw, pitch)
        body(bodyYaw, bodyPitch, bodyRoll).transform(ray)
        return Look(
            yaw = (lookYaw + wrap(Math.toDegrees(atan2(-ray.x, ray.z)) - lookYaw)).toFloat(),
            pitch = Math.toDegrees(atan2(-ray.y, hypot(ray.x, ray.z))).toFloat(),
            changed = true,
        )
    }

    private fun body(yaw: Float, pitch: Float, roll: Float): Quaterniond =
        VehicleFlightAttitude.quaternion(yaw, pitch, roll)

    private fun direction(yawDegrees: Double, pitchDegrees: Double): Vector3d {
        val yaw = Math.toRadians(yawDegrees)
        val pitch = Math.toRadians(pitchDegrees)
        return Vector3d(-sin(yaw) * cos(pitch), -sin(pitch), cos(yaw) * cos(pitch))
    }

    private fun wrap(degrees: Double): Double {
        var wrapped = degrees % 360.0
        if (wrapped >= 180.0) {
            wrapped -= 360.0
        }
        if (wrapped < -180.0) {
            wrapped += 360.0
        }
        return wrapped
    }

    data class Look(
        val yaw: Float,
        val pitch: Float,
        val changed: Boolean,
    )

    data class Relative(
        val yaw: Double,
        val pitch: Double,
    )
}

object HelicopterWtAim {
    const val MAX_ELEVATION_DEGREES: Double = 60.0
    const val SENSITIVITY: Double = 0.6
    const val PITCH_TRAVEL_SCALE: Double = 1.5

    @JvmStatic
    fun clamp(x: Double, y: Double, z: Double): Direction? {
        if (!x.isFinite() || !y.isFinite() || !z.isFinite()) {
            return null
        }
        val length = sqrt(x * x + y * y + z * z)
        if (!length.isFinite() || length < 1.0E-6) {
            return null
        }
        val horizontal = hypot(x, z)
        val elevation = Math.toDegrees(atan2(y, horizontal))
        if (elevation in -MAX_ELEVATION_DEGREES..MAX_ELEVATION_DEGREES && horizontal > 1.0E-9) {
            return Direction(x / length, y / length, z / length)
        }
        val yaw = if (horizontal > 1.0E-9) atan2(-x, z) else 0.0
        val limited = Math.toRadians(elevation.coerceIn(-MAX_ELEVATION_DEGREES, MAX_ELEVATION_DEGREES))
        return Direction(-sin(yaw) * cos(limited), sin(limited), cos(yaw) * cos(limited))
    }

    @JvmStatic
    fun yawDegrees(x: Double, z: Double): Double = Math.toDegrees(atan2(-x, z))

    @JvmStatic
    fun elevationDegrees(x: Double, y: Double, z: Double): Double = Math.toDegrees(atan2(y, hypot(x, z)))

    @JvmStatic
    fun pitchDegrees(x: Double, y: Double, z: Double): Double = -elevationDegrees(x, y, z)

    @JvmStatic
    fun rightOf(x: Double, z: Double): Vector3d {
        val horizontal = hypot(x, z)
        return if (horizontal < 1.0E-9) Vector3d(-1.0, 0.0, 0.0) else Vector3d(-z / horizontal, 0.0, x / horizontal)
    }

    data class Direction(
        val x: Double,
        val y: Double,
        val z: Double,
    )
}
