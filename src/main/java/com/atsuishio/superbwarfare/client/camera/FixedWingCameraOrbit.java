package com.atsuishio.superbwarfare.client.camera;

import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector4d;

public final class FixedWingCameraOrbit {
   @NotNull
   public static final FixedWingCameraOrbit INSTANCE = new FixedWingCameraOrbit();

   private FixedWingCameraOrbit() {
   }

   public final float pitchOffsetForBranch(float canonicalYaw, float viewYaw, float pitchOffset) {
      return Math.abs(Math.IEEEremainder(viewYaw - canonicalYaw, 360.0)) > 90.0 ? -pitchOffset : pitchOffset;
   }

   public final boolean apply(@NotNull Vector4d position, double pivotX, double pivotY, double pivotZ, float baseYaw, float yawOffset, float pitchOffset) {
      Intrinsics.checkNotNullParameter(position, "position");
      double yaw = position.x;
      if (!Double.isInfinite(yaw) && !Double.isNaN(yaw)) {
         yaw = position.y;
         if (!Double.isInfinite(yaw) && !Double.isNaN(yaw)) {
            yaw = position.z;
            if (!Double.isInfinite(yaw)
               && !Double.isNaN(yaw)
               && !Double.isInfinite(pivotX)
               && !Double.isNaN(pivotX)
               && !Double.isInfinite(pivotY)
               && !Double.isNaN(pivotY)
               && !Double.isInfinite(pivotZ)
               && !Double.isNaN(pivotZ)
               && !Float.isInfinite(baseYaw)
               && !Float.isNaN(baseYaw)
               && !Float.isInfinite(yawOffset)
               && !Float.isNaN(yawOffset)
               && !Float.isInfinite(pitchOffset)
               && !Float.isNaN(pitchOffset)) {
               if (yawOffset == 0.0F && pitchOffset == 0.0F) {
                  return true;
               }

               yaw = Math.toRadians(baseYaw);
               double targetYaw = Math.toRadians((double)baseYaw + yawOffset);
               double pitch = Math.toRadians(pitchOffset);
               double dx = position.x - pivotX;
               double dy = position.y - pivotY;
               double dz = position.z - pivotZ;
               double localX = Math.cos(yaw) * dx + Math.sin(yaw) * dz;
               double localZ = -Math.sin(yaw) * dx + Math.cos(yaw) * dz;
               double pitchedY = Math.cos(pitch) * dy - Math.sin(pitch) * localZ;
               double pitchedZ = Math.sin(pitch) * dy + Math.cos(pitch) * localZ;
               double x = pivotX + Math.cos(targetYaw) * localX - Math.sin(targetYaw) * pitchedZ;
               double y = pivotY + pitchedY;
               double z = pivotZ + Math.sin(targetYaw) * localX + Math.cos(targetYaw) * pitchedZ;
               if (!Double.isInfinite(x) && !Double.isNaN(x) && !Double.isInfinite(y) && !Double.isNaN(y) && !Double.isInfinite(z) && !Double.isNaN(z)) {
                  position.set(x, y, z, position.w);
                  return true;
               }

               return false;
            }
         }
      }

      return false;
   }
}
