package com.atsuishio.superbwarfare.entity.vehicle.utils;

import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public final class GroundRestPolicy {
   @NotNull
   public static final GroundRestPolicy INSTANCE = new GroundRestPolicy();
   private static final float REST_YAW_SNAP_DEGREES = 0.02F;
   private static final float REST_YAW_JUMP_DEGREES = 10.0F;
   private static final float REST_YAW_BLEND = 0.5F;

   private GroundRestPolicy() {
   }

   public final boolean isAtRest(boolean onGround, boolean inFluid, double horizontalSpeedSquared, boolean hasDriveInput) {
      return onGround
         && !inFluid
         && !hasDriveInput
         && !Double.isInfinite(horizontalSpeedSquared)
         && !Double.isNaN(horizontalSpeedSquared)
         && horizontalSpeedSquared <= 2.5E-5;
   }

   public final float settleAngle(float previous, float candidate, boolean atRest) {
      return atRest && Math.abs(Mth.wrapDegrees(candidate - previous)) <= 0.015F ? previous : candidate;
   }

   public final float settleSteering(float rotation, boolean atRest) {
      return atRest && Math.abs(rotation) <= 0.015F ? 0.0F : rotation;
   }

   public final float reconcileYaw(float clientYaw, float serverYaw, boolean atRest) {
      if (atRest && !Float.isInfinite(clientYaw) && !Float.isNaN(clientYaw) && !Float.isInfinite(serverYaw) && !Float.isNaN(serverYaw)) {
         float gap = Mth.wrapDegrees(serverYaw - clientYaw);
         return !(Math.abs(gap) <= 0.02F) && !(Math.abs(gap) >= 10.0F) ? clientYaw + gap * 0.5F : clientYaw + gap;
      } else {
         return clientYaw;
      }
   }
}
