package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import org.joml.Vector3d

public object AircraftCameraPivot {
   public fun center(vehicle: VehicleEntity, partial: Float): Vec3 {
      var var8: Vec3
      run label19@{
         val var10000: AircraftTerrainContact = vehicle.computed().getAircraftTerrainContact()
         val body: AircraftTerrainBox = if (var10000 != null) var10000.getFuselage() else null
         if (body != null) {
            var8 = body.getMinimum()
            if (var8 != null) {
               var8 = var8.add(body.getMaximum())
               if (var8 != null) {
                  var8 = var8.scale(0.5)
                  if (var8 != null) {
                     return@label19
                  }
               }
            }
         }

         var8 = Vec3(0.0, vehicle.getBbHeight() * 0.5, 0.0)
      }

      val point: Vector3d = vehicle.getVehicleTransform(partial).transformPosition(Vector3d(var8.x, var8.y, var8.z))
      return Vec3(point.x, point.y, point.z)
   }

   public fun orbit(center: Vec3, yaw: Float, pitch: Float, distance: Double): Vec3 {
      val y: Double = Math.toRadians(yaw.toDouble())
      val p: Double = Math.toRadians(pitch.toDouble())
      val var10000: Vec3 = center.subtract(Vec3(-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p)).scale(distance))
      return var10000
   }

   public fun lookAt(center: Vec3, camera: Vec3): Vec2 {
      val direction: Vec3 = center.subtract(camera)
      return Vec2(
         Math.toDegrees.toFloat()(Math.atan2(-direction.x, direction.z)), Math.toDegrees.toFloat()(Math.atan2(-direction.y, direction.horizontalDistance()))
      )
   }
}
