package com.atsuishio.superbwarfare.api.aircraft

import com.google.gson.JsonObject
import net.minecraft.world.phys.Vec3
import org.joml.Quaterniond
import org.joml.Vector3d
import kotlin.math.abs

data class AircraftMountSweep @JvmOverloads constructor(
    val pivot: Vec3,
    val axis: Vec3,
    val maxDegrees: Double,
    val points: List<Pair<Double, Double>>,
    val swivelPivot: Vec3? = null
) {
    fun positionAtFraction(point: Vec3, fraction: Double): Vec3 {
        val f = if (fraction.isFinite()) fraction.coerceIn(0.0, 1.0) else 0.0
        if (f == 0.0) return point
        val q = Quaterniond().rotationAxis(Math.toRadians(maxDegrees * f), axis.x, axis.y, axis.z)
        return if (swivelPivot != null) {
            val baseOffset = swivelPivot.subtract(pivot)
            val rotated = q.transform(Vector3d(baseOffset.x, baseOffset.y, baseOffset.z))
            point.add(rotated.x - baseOffset.x, rotated.y - baseOffset.y, rotated.z - baseOffset.z)
        } else {
            val offset = point.subtract(pivot)
            val rotated = q.transform(Vector3d(offset.x, offset.y, offset.z))
            pivot.add(rotated.x, rotated.y, rotated.z)
        }
    }

    fun position(point: Vec3, speed: Double): Vec3 {
        return positionAtFraction(point, fraction(speed))
    }

    fun fraction(speed: Double): Double {
        if (!speed.isFinite() || speed <= 0.0) return 0.0
        for (i in 1 until points.size) {
            if (speed < points[i].first) {
                val a = points[i - 1]
                val b = points[i]
                return a.second + (b.second - a.second) * (speed - a.first) / (b.first - a.first)
            }
        }
        return 1.0
    }

    companion object {
        fun decode(mount: JsonObject, positions: Int): List<AircraftMountSweep> {
            val frames = mount.getAsJsonArray("SweepFrames") ?: return emptyList()
            require(mount.get("Internal")?.asBoolean != true && frames.size() == positions)
            return frames.map { element ->
                val frame = element.asJsonObject
                val pivot = requireNotNull(AircraftArmamentRegistry.vector(frame.get("Pivot")))
                require(pivot.length() <= 128.0)
                val axis = requireNotNull(AircraftArmamentRegistry.vector(frame.get("Axis")))
                val axisLenSq = axis.lengthSqr()
                require(axisLenSq in 0.999..1.001)
                val angle = frame.get("MaxDegrees").asDouble
                require(angle.isFinite() && abs(angle) in 0.001..90.0)
                val raw = frame.getAsJsonArray("Points")
                require(raw.size() in 2..16)
                val points = raw.map { pointEl ->
                    val point = pointEl.asJsonArray
                    require(point.size() == 2)
                    val speed = point[0].asDouble
                    val fraction = point[1].asDouble
                    require(speed.isFinite() && speed in 0.0..100000.0 && fraction.isFinite() && fraction in 0.0..1.0)
                    speed to fraction
                }
                require(points.first() == (0.0 to 0.0) && points.last().second == 1.0)
                require(points.zipWithNext().all { (a, b) -> b.first > a.first && b.second >= a.second })
                val swivelPivot = if (frame.has("SwivelPivot")) {
                    requireNotNull(AircraftArmamentRegistry.vector(frame.get("SwivelPivot"))).also {
                        require(it.length() <= 128.0)
                    }
                } else {
                    null
                }
                AircraftMountSweep(pivot, axis.normalize(), angle, points, swivelPivot)
            }
        }

        fun positionAtFraction(mount: JsonObject, index: Int, point: Vec3, fraction: Double): Vec3 {
            val positions = AircraftArmamentRegistry.mountPositions(mount)
            val sweep = decode(mount, positions.size).getOrNull(index) ?: return point
            return point.add(sweep.positionAtFraction(positions[index], fraction).subtract(positions[index]))
        }

        fun position(mount: JsonObject, index: Int, point: Vec3, speed: Double): Vec3 {
            val positions = AircraftArmamentRegistry.mountPositions(mount)
            val sweep = decode(mount, positions.size).getOrNull(index) ?: return point
            return point.add(sweep.position(positions[index], speed).subtract(positions[index]))
        }
    }
}
