package com.atsuishio.superbwarfare.client.overlay;

import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.JvmStatic;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleReticleEdge {
   @NotNull
   public static final VehicleReticleEdge INSTANCE = new VehicleReticleEdge();
   public static final double BEHIND_DEAD_BAND_DEGREES = 2.0;
   public static final double DEFAULT_ANGLE = -Math.PI / 2;

   private VehicleReticleEdge() {
   }

   @JvmStatic
   @Nullable
   public static final Double edgeAngle(
      double right, double up, double forward, double screenX, double screenY, double width, double height, @Nullable Double previous
   ) {
      if (!(forward > 0.0) || Double.isInfinite(screenX) || Double.isNaN(screenX) || Double.isInfinite(screenY) || Double.isNaN(screenY)) {
         return cameraAngle(right, up, forward, previous);
      } else {
         return isOnScreen(screenX, screenY, width, height) ? null : screenAngle(screenX, screenY, width, height);
      }
   }

   @JvmStatic
   public static final boolean isOnScreen(double x, double y, double width, double height) {
      return (0.0 <= x ? x <= width : false) && (0.0 <= y ? y <= height : false);
   }

   @JvmStatic
   public static final double screenAngle(double x, double y, double width, double height) {
      return Math.atan2(height / 2.0 - y, x - width / 2.0);
   }

   @JvmStatic
   public static final double cameraAngle(double right, double up, double forward, @Nullable Double previous) {
      double lateral = Math.hypot(right, up);
      boolean inDeadBand = Double.isInfinite(lateral)
         || Double.isNaN(lateral)
         || lateral <= 1.0E-9
         || forward < 0.0 && lateral <= Math.tan(Math.toRadians(2.0)) * -forward;
      if (!inDeadBand) {
         return Math.atan2(up, right);
      } else {
         if (previous != null) {
            double it = previous.doubleValue();
            int $i$a$-takeIf-VehicleReticleEdge$cameraAngle$1 = 0;
            Double var10000 = !Double.isInfinite(it) && !Double.isNaN(it) ? previous : null;
            if (var10000 != null) {
               return var10000;
            }
         }

         return -Math.PI / 2;
      }
   }

   @JvmStatic
   @NotNull
   public static final Pair<Double, Double> edgePoint(double angle, double width, double height, double margin) {
      double cx = width / 2.0;
      double cy = height / 2.0;
      double halfX = RangesKt.coerceAtLeast(cx - margin, 0.0);
      double halfY = RangesKt.coerceAtLeast(cy - margin, 0.0);
      double dx = Math.cos(angle);
      double dy = -Math.sin(angle);
      double tx = Math.abs(dx) > 1.0E-9 ? halfX / Math.abs(dx) : Double.POSITIVE_INFINITY;
      double ty = Math.abs(dy) > 1.0E-9 ? halfY / Math.abs(dy) : Double.POSITIVE_INFINITY;
      Double var26 = Math.min(tx, ty);
      double it = var26.doubleValue();
      int $i$a$-takeIf-VehicleReticleEdge$edgePoint$t$1 = 0;
      Double var10000 = !Double.isInfinite(it) && !Double.isNaN(it) ? var26 : null;
      double t = var10000 != null ? var10000 : 0.0;
      return TuplesKt.to(cx + dx * t, cy + dy * t);
   }

   @JvmStatic
   public static final double markerCoordinate(double projected, int margin, int extent) {
      return RangesKt.coerceIn(projected, margin, RangesKt.coerceAtLeast(extent - margin - 1, margin));
   }
}
