package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleSeatPoseSnapshot;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.data.vehicle.subdata.CameraPos;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class FixedWingCockpitCamera {
   private FixedWingCockpitCamera() {
   }

   public static FixedWingCockpitCamera.Frame capture(Entity passenger, boolean firstPerson, float partialTick) {
      if (firstPerson
         && Float.isFinite(partialTick)
         && passenger instanceof Player
         && passenger.getVehicle() instanceof VehicleEntity vehicle
         && vehicle.isFixedWingFlightVehicle()
         && !AircraftArmamentClient.sensorView(vehicle)
         && !vehicle.isPassengerStationLocalAimController(passenger)) {
         int seatIndex = vehicle.getSeatIndex(passenger);
         List<SeatInfo> seats = vehicle.computed().seats();
         if (seatIndex >= 0 && seatIndex < seats.size()) {
            CameraPos camera = seats.get(seatIndex).getCameraPos();
            if (camera != null && camera.getEyeAttachment() != null && !camera.getEyeAttachment().isBlank()) {
               VehicleSeatPoseSnapshot pose = vehicle.resolveVehicleSeatPose(passenger, partialTick, false);
               if (pose != null
                  && Double.isFinite(pose.getEyePosition().x)
                  && Double.isFinite(pose.getEyePosition().y)
                  && Double.isFinite(pose.getEyePosition().z)) {
                  float yaw = vehicle.getResolvedChassisYaw(partialTick);
                  float pitch = vehicle.getPitch(partialTick);
                  float roll = vehicle.getRoll(partialTick);
                  return Float.isFinite(yaw) && Float.isFinite(pitch) && Float.isFinite(roll)
                     ? new FixedWingCockpitCamera.Frame(passenger, yaw, pitch, roll)
                     : null;
               } else {
                  return null;
               }
            } else {
               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static float rollDegrees(float viewYaw, float viewPitch, float bodyYaw, float bodyPitch, float bodyRoll) {
      if (Float.isFinite(viewYaw) && Float.isFinite(viewPitch) && Float.isFinite(bodyYaw) && Float.isFinite(bodyPitch) && Float.isFinite(bodyRoll)) {
         double y = Math.toRadians(bodyYaw);
         double p = Math.toRadians(bodyPitch);
         double r = Math.toRadians(bodyRoll);
         double cy = Math.cos(y);
         double sy = Math.sin(y);
         double cp = Math.cos(p);
         double sp = Math.sin(p);
         double cr = Math.cos(r);
         double sr = Math.sin(r);
         double upX = -cy * sr - sy * sp * cr;
         double upY = cp * cr;
         double upZ = -sy * sr + cy * sp * cr;
         double vy = Math.toRadians(viewYaw);
         double vp = Math.toRadians(viewPitch);
         double cvy = Math.cos(vy);
         double svy = Math.sin(vy);
         double cvp = Math.cos(vp);
         double svp = Math.sin(vp);
         double horizontal = -upX * cvy - upZ * svy;
         double vertical = -upX * svy * svp + upY * cvp + upZ * cvy * svp;
         if (horizontal * horizontal + vertical * vertical < 1.0E-12) {
            double rightX = -cy * cr + sy * sp * sr;
            double rightY = -cp * sr;
            double rightZ = -sy * cr - cy * sp * sr;
            horizontal = rightX * svy * svp - rightY * cvp - rightZ * cvy * svp;
            vertical = -rightX * cvy - rightZ * svy;
         }

         return (float)Math.toDegrees(Math.atan2(horizontal, vertical));
      } else {
         return 0.0F;
      }
   }

   public record Frame(Entity passenger, float bodyYaw, float bodyPitch, float bodyRoll) {
   }
}
