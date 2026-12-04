package com.atsuishio.superbwarfare.client.input;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public final class HelicopterDirectorSpring {
   @NotNull
   public static final HelicopterDirectorSpring INSTANCE = new HelicopterDirectorSpring();
   public static final long QUIET_NANOS = 150000000L;
   public static final double RETURN_HALF_LIFE_SECONDS = 1.5;
   private static final double SOFT_START_DEGREES = 30.0;
   private static final double EDGE_STIFFNESS = 4.0;

   private HelicopterDirectorSpring() {
   }

   @Nullable
   public final FixedWingPilotIntent rotate(
      @NotNull FixedWingPilotIntent from,
      @NotNull FixedWingMouseAimMath.Basis input,
      @NotNull FixedWingMouseAimMath.Basis body,
      double dx,
      double dy,
      double sensitivity,
      boolean inverted
   ) {
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(input, "input");
      Intrinsics.checkNotNullParameter(body, "body");
      if (!Double.isInfinite(dx)
         && !Double.isNaN(dx)
         && !Double.isInfinite(dy)
         && !Double.isNaN(dy)
         && !Double.isInfinite(sensitivity)
         && !Double.isNaN(sensitivity)
         && !(sensitivity < 0.0)) {
         double length = Math.hypot(dx, dy);
         if (length != 0.0 && sensitivity != 0.0) {
            double scale = 0.0;
            scale = Math.min(1.0, 256.0 / length);
            double degrees = length * scale * sensitivity * 0.15;
            if (Double.isInfinite(degrees) || Double.isNaN(degrees)) {
               return null;
            } else {
               scale *= Math.min(1.0, Math.toDegrees(Math.PI / 2) / degrees);
               int steps = RangesKt.coerceAtLeast((int)Math.ceil(Math.min(degrees, 90.0)), 1);
               Object result = null;
               result = from;

               for (int var17 = 0; var17 < steps; var17++) {
                  int $i$a$-repeat-HelicopterDirectorSpring$rotate$1 = 0;
                  FixedWingPilotIntent var10000 = FixedWingMouseAimMath.INSTANCE
                     .rotate((FixedWingPilotIntent)result, input, dx * scale / steps, dy * scale / steps, sensitivity, inverted);
                  if (var10000 == null) {
                     return null;
                  }

                  FixedWingPilotIntent proposed = var10000;
                  result = INSTANCE.resist((FixedWingPilotIntent)result, proposed, body);
               }

               return (FixedWingPilotIntent)result;
            }
         } else {
            return from;
         }
      } else {
         return null;
      }
   }

   @NotNull
   public final FixedWingPilotIntent resist(
      @NotNull FixedWingPilotIntent from, @NotNull FixedWingPilotIntent proposed, @NotNull FixedWingMouseAimMath.Basis body
   ) {
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(proposed, "proposed");
      Intrinsics.checkNotNullParameter(body, "body");
      Vector3d a = FixedWingMouseAimMath.INSTANCE.localDirection(from, body);
      Vector3d b = FixedWingMouseAimMath.INSTANCE.localDirection(proposed, body);
      double h = this.resistAxis(this.heading(a), this.heading(b), 60.0);
      double v = this.resistAxis(this.elevation(a), this.elevation(b), 60.0);
      double yaw = Math.toRadians(h);
      double pitch = Math.toRadians(v);
      Vector3d forward = new Vector3d((Vector3dc)body.getRight()).cross((Vector3dc)body.getUp()).negate();
      Vector3d ray = new Vector3d((Vector3dc)body.getRight())
         .mul(Math.sin(yaw) * Math.cos(pitch))
         .fma(-Math.sin(pitch), (Vector3dc)body.getUp())
         .fma(Math.cos(yaw) * Math.cos(pitch), (Vector3dc)forward);
      FixedWingPilotIntent var10000 = FixedWingPilotIntent.Companion.normalized$default(
         FixedWingPilotIntent.Companion, ray.x, ray.y, ray.z, proposed.getManualMask(), null, false, false, 112, null
      );
      if (var10000 == null) {
         var10000 = from;
      }

      return var10000;
   }

   private final double heading(Vector3d ray) {
      return Math.hypot(ray.x, ray.z) < 1.0E-10 ? 0.0 : Math.toDegrees(Math.atan2(ray.x, ray.z));
   }

   private final double elevation(Vector3d ray) {
      return Math.toDegrees(Math.atan2(-ray.y, Math.hypot(ray.x, ray.z)));
   }

   private final double resistAxis(double from, double proposed, double limit) {
      if (Math.abs(proposed) <= Math.abs(from) && from * proposed >= 0.0) {
         return RangesKt.coerceIn(proposed, -limit, limit);
      } else {
         double start = from * proposed > 0.0 ? RangesKt.coerceAtMost(Math.abs(from), limit) : 0.0;
         double travel = from * proposed > 0.0 ? Math.abs(proposed) - start : Math.abs(proposed);
         double wanted = this.extension(start, limit) + RangesKt.coerceAtLeast(travel, 0.0);
         if (wanted <= 30.0) {
            return Math.copySign(wanted, proposed);
         } else if (wanted >= this.extension(limit, limit)) {
            return Math.copySign(limit, proposed);
         } else {
            double low = 0.0;
            low = start;
            double high = 0.0;
            high = limit;
            byte var13 = 32;

            for (int var14 = 0; var14 < var13; var14++) {
               int $i$a$-repeat-HelicopterDirectorSpring$resistAxis$1 = 0;
               double mid = (low + high) * 0.5;
               if (INSTANCE.extension(mid, limit) < wanted) {
                  low = mid;
               } else {
                  high = mid;
               }
            }

            return Math.copySign((low + high) * 0.5, proposed);
         }
      }
   }

   private final double extension(double angle, double limit) {
      double d = RangesKt.coerceAtLeast(angle - 30.0, 0.0);
      double span = limit - 30.0;
      return angle + 4.0 * d * d * d / (3.0 * span * span);
   }
}
