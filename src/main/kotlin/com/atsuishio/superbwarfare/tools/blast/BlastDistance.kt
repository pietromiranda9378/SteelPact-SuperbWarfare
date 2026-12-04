package com.atsuishio.superbwarfare.tools.blast

import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.OBB
import net.minecraft.world.phys.Vec3
import org.joml.Quaterniond
import org.joml.Quaterniondc
import org.joml.Vector3d
import kotlin.math.abs
import kotlin.math.sqrt

object BlastDistance {
    const val VEHICLE_QUERY_MARGIN = 4.0

    @JvmStatic
    fun toVehicle(vehicle: VehicleEntity, point: Vec3): Double {
        AircraftDamageSections.distanceTo(vehicle, point)?.takeIf { it.isFinite() }?.let { return it }

        var best = sqrt(vehicle.boundingBox.distanceToSqr(point))
        if (best <= 0.0) return 0.0

        val boxes = runCatching { vehicle.getOBBs() }.getOrNull() ?: return best
        for (box in boxes) {
            val d = toBox(box.center, box.extents(), box.rotation(), point.x, point.y, point.z)
            if (d < best) best = d
            if (best <= 0.0) return 0.0
        }
        return best
    }

    @JvmStatic
    fun toBox(box: OBB, point: Vec3): Double =
        toBox(box.center, box.extents(), box.rotation(), point.x, point.y, point.z)

    @JvmStatic
    fun toBox(
        center: Vector3d,
        extents: Vector3d,
        rotation: Quaterniond,
        x: Double,
        y: Double,
        z: Double,
    ): Double {
        val local = Vector3d(x - center.x, y - center.y, z - center.z)
        Quaterniond(rotation as Quaterniondc).invert().transform(local)
        val dx = excess(local.x, extents.x)
        val dy = excess(local.y, extents.y)
        val dz = excess(local.z, extents.z)
        val d = sqrt(dx * dx + dy * dy + dz * dz)
        return if (d.isFinite()) d else Double.POSITIVE_INFINITY
    }

    private fun excess(v: Double, half: Double): Double {
        val a = abs(v) - abs(half)
        return if (a > 0.0) a else 0.0
    }
}
