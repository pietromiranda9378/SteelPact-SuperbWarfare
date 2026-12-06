package com.atsuishio.superbwarfare.client.aircraft;

import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class TvCameraCollision {
   @NotNull
   public static final TvCameraCollision INSTANCE = new TvCameraCollision();
   public static final double SURFACE_CLEARANCE = 0.25;
   public static final double SOLID_BACKOFF_STEP = 0.25;
   public static final double SOLID_BACKOFF_MAX = 1.5;

   private TvCameraCollision() {
   }

   @NotNull
   public final Vec3 resolveEye(
      @NotNull Vec3 base,
      @NotNull Vec3 heading,
      double eyeAhead,
      @NotNull Function2<? super Vec3, ? super Vec3, Double> clipHitDistance,
      @NotNull Function1<? super Vec3, Boolean> isSolid
   ) {
      Intrinsics.checkNotNullParameter(base, "base");
      Intrinsics.checkNotNullParameter(heading, "heading");
      Intrinsics.checkNotNullParameter(clipHitDistance, "clipHitDistance");
      Intrinsics.checkNotNullParameter(isSolid, "isSolid");
      if (heading.lengthSqr() > 1.0E-8) {
         Vec3 var17 = null;
         Vec3 dir = heading.normalize();
         double ahead = RangesKt.coerceAtLeast(eyeAhead, 0.0);
         Vec3 desired = base.add(dir.scale(ahead));
         Double var10000;
         if (ahead > 1.0E-4) {
            Intrinsics.checkNotNull(desired);
            var10000 = (Double)clipHitDistance.invoke(base, desired);
         } else {
            var10000 = null;
         }

         label40: {
            Double hitDist = var10000;
            if (hitDist != null) {
               double backed = hitDist;
               if (!Double.isInfinite(backed) && !Double.isNaN(backed)) {
                  var17 = base.add(dir.scale(RangesKt.coerceAtLeast(hitDist - 0.25, 0.0)));
                  break label40;
               }
            }

            var17 = desired;
         }

         Vec3 eye = var17;

         for (double backed = 0.0; backed < 1.5; eye = eye.subtract(dir.scale(0.25))) {
            Intrinsics.checkNotNull(eye);
            if (!(Boolean)isSolid.invoke(eye)) {
               break;
            }

            backed += 0.25;
         }

         Intrinsics.checkNotNull(eye);
         return eye;
      } else {
         return base;
      }
   }
}
