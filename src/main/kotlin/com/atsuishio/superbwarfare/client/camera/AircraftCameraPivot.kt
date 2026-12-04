package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import org.joml.Vector3d
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

object AircraftCameraPivot {
    fun center(vehicle: VehicleEntity, partial: Float): Vec3 {
        val body = vehicle.computed().aircraftTerrainContact?.fuselage
        val local = body?.minimum?.add(body.maximum)?.scale(0.5)
            ?: Vec3(0.0, vehicle.bbHeight * 0.5, 0.0)
        val point = vehicle.getVehicleTransform(partial).transformPosition(Vector3d(local.x, local.y, local.z))
        return Vec3(point.x, point.y, point.z)
    }

    fun orbit(center: Vec3, yaw: Float, pitch: Float, distance: Double): Vec3 {
        val y = Math.toRadians(yaw.toDouble())
        val p = Math.toRadians(pitch.toDouble())
        return center.subtract(Vec3(-sin(y) * cos(p), -sin(p), cos(y) * cos(p)).scale(distance))
    }

    fun lookAt(center: Vec3, camera: Vec3): Vec2 {
        val direction = center.subtract(camera)
        return Vec2(
            Math.toDegrees(atan2(-direction.x, direction.z)).toFloat(),
            Math.toDegrees(atan2(-direction.y, direction.horizontalDistance())).toFloat()
        )
    }
}
