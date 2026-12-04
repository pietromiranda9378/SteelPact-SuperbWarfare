package com.atsuishio.superbwarfare.init;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class NearFlybyPolicy {
   @NotNull
   public static final NearFlybyPolicy INSTANCE = new NearFlybyPolicy();
   public static final double MIN_SPEED_BLOCKS_PER_TICK = 1.2;
   public static final double MAX_DISTANCE_BLOCKS = 24.0;

   private NearFlybyPolicy() {
   }

   public final boolean shouldPlay(
      boolean unguidedRocket, boolean ownOrOwnVehicle, @NotNull Vec3 velocity, @NotNull Vec3 previousRelative, @NotNull Vec3 currentRelative
   ) {
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      Intrinsics.checkNotNullParameter(previousRelative, "previousRelative");
      Intrinsics.checkNotNullParameter(currentRelative, "currentRelative");
      if (!unguidedRocket && !ownOrOwnVehicle) {
         double speedSqr = velocity.lengthSqr();
         if (!Double.isInfinite(speedSqr) && !Double.isNaN(speedSqr) && !(speedSqr < 1.44)) {
            double distSqr = currentRelative.lengthSqr();
            return !Double.isInfinite(distSqr) && !Double.isNaN(distSqr) && !(distSqr > 576.0)
               ? velocity.dot(previousRelative) < 0.0 && velocity.dot(currentRelative) >= 0.0
               : false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
