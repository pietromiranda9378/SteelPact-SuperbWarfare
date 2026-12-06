package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;

public final class AircraftCameraPivot {
   @NotNull
   public static final AircraftCameraPivot INSTANCE = new AircraftCameraPivot();

   private AircraftCameraPivot() {
   }

   @NotNull
   public final Vec3 center(@NotNull VehicleEntity vehicle, float partial) {
      Vec3 var8;
      label19: {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         AircraftTerrainContact var10000 = vehicle.computed().getAircraftTerrainContact();
         AircraftTerrainBox body = var10000 != null ? var10000.getFuselage() : null;
         if (body != null) {
            var8 = body.getMinimum();
            if (var8 != null) {
               var8 = var8.add(body.getMaximum());
               if (var8 != null) {
                  var8 = var8.scale(0.5);
                  if (var8 != null) {
                     break label19;
                  }
               }
            }
         }

         var8 = new Vec3(0.0, vehicle.getBbHeight() * 0.5, 0.0);
      }

      Vec3 local = var8;
      Vector3d point = vehicle.getVehicleTransform(partial).transformPosition(new Vector3d(local.x, local.y, local.z));
      return new Vec3(point.x, point.y, point.z);
   }

   @NotNull
   public final Vec3 orbit(@NotNull Vec3 center, float yaw, float pitch, double distance) {
      Intrinsics.checkNotNullParameter(center, "center");
      double y = Math.toRadians(yaw);
      double p = Math.toRadians(pitch);
      Vec3 direction = new Vec3(-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p));
      Vec3 var10000 = center.subtract(direction.scale(distance));
      Intrinsics.checkNotNullExpressionValue(var10000, "subtract(...)");
      return var10000;
   }

   @NotNull
   public final Vec2 lookAt(@NotNull Vec3 center, @NotNull Vec3 camera) {
      Intrinsics.checkNotNullParameter(center, "center");
      Intrinsics.checkNotNullParameter(camera, "camera");
      Vec3 direction = center.subtract(camera);
      return new Vec2(
         (float)Math.toDegrees(Math.atan2(-direction.x, direction.z)), (float)Math.toDegrees(Math.atan2(-direction.y, direction.horizontalDistance()))
      );
   }
}
