package com.atsuishio.superbwarfare.client.aircraft;

import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Vector3d;

public final class AircraftPodStabilizer {
   @Nullable
   private Vec3 anchor;
   private double cursorX = Double.NaN;
   private double cursorY = Double.NaN;

   public final void reset() {
      this.anchor = null;
      this.resetCursor();
   }

   public final void resetCursor() {
      this.cursorX = Double.NaN;
      this.cursorY = Double.NaN;
   }

   public final void begin(@NotNull AircraftPodView pod, @NotNull Matrix4d hull, @NotNull Vec3 origin) {
      Intrinsics.checkNotNullParameter(pod, "pod");
      Intrinsics.checkNotNullParameter(hull, "hull");
      Intrinsics.checkNotNullParameter(origin, "origin");
      Vec3 local = this.preciseDirection(RangesKt.coerceIn(30.0, pod.getPitchMin(), pod.getPitchMax()), 0.0);
      Vector3d world = hull.transformDirection(new Vector3d(local.x, local.y, local.z)).normalize();
      this.anchor = origin.add(new Vec3(world.x, world.y, world.z).scale(pod.getRange()));
      this.resetCursor();
   }

   public final void designate(@NotNull Vec3 point) {
      Intrinsics.checkNotNullParameter(point, "point");
      if (this.finite(point)) {
         this.anchor = point;
      }
   }

   @Nullable
   public final Vec3 direction(@NotNull AircraftPodView pod, @NotNull Matrix4d hull, @NotNull Vec3 origin) {
      Intrinsics.checkNotNullParameter(pod, "pod");
      Intrinsics.checkNotNullParameter(hull, "hull");
      Intrinsics.checkNotNullParameter(origin, "origin");
      if (this.anchor == null) {
         return null;
      } else {
         Vec3 target = this.anchor;
         Vec3 delta = target.subtract(origin);
         Intrinsics.checkNotNull(delta);
         if (this.finite(delta) && !(delta.lengthSqr() < 1.0E-8)) {
            Vec3 wanted = delta.normalize();
            Vector3d local = new Matrix4d((Matrix4dc)hull).invert().transformDirection(new Vector3d(wanted.x, wanted.y, wanted.z)).normalize();
            double yaw = Math.toDegrees(Math.atan2(-local.x, local.z));
            double pitch = Math.toDegrees(Math.atan2(-local.y, Math.hypot(local.x, local.z)));
            double boundedYaw = RangesKt.coerceIn(yaw, -pod.getYawLimit(), pod.getYawLimit());
            double boundedPitch = RangesKt.coerceIn(pitch, pod.getPitchMin(), pod.getPitchMax());
            if (Math.abs(yaw - boundedYaw) < 1.0E-5 && Math.abs(pitch - boundedPitch) < 1.0E-5) {
               return wanted;
            } else {
               Vec3 constrained = this.preciseDirection(boundedPitch, boundedYaw);
               Vector3d world = hull.transformDirection(new Vector3d(constrained.x, constrained.y, constrained.z)).normalize();
               Vec3 result = new Vec3(world.x, world.y, world.z);
               this.anchor = origin.add(result.scale(RangesKt.coerceIn(delta.length(), 1.0, pod.getRange())));
               return result;
            }
         } else {
            return null;
         }
      }
   }

   public final boolean sample(double x, double y, double sensitivity, double zoom, @NotNull AircraftPodView pod, @NotNull Matrix4d hull, @NotNull Vec3 origin) {
      Intrinsics.checkNotNullParameter(pod, "pod");
      Intrinsics.checkNotNullParameter(hull, "hull");
      Intrinsics.checkNotNullParameter(origin, "origin");
      if (!Double.isInfinite(x)
         && !Double.isNaN(x)
         && !Double.isInfinite(y)
         && !Double.isNaN(y)
         && !Double.isInfinite(sensitivity)
         && !Double.isNaN(sensitivity)) {
         Vec3 var10000 = this.direction(pod, hull, origin);
         if (var10000 == null) {
            return false;
         } else {
            Vec3 direction = var10000;
            boolean moved = false;
            double scale = this.cursorX;
            if (!Double.isInfinite(scale) && !Double.isNaN(scale)) {
               scale = this.cursorY;
               if (!Double.isInfinite(scale) && !Double.isNaN(scale) && (x != this.cursorX || y != this.cursorY)) {
                  moved = true;
                  scale = RangesKt.coerceIn(sensitivity, 0.01, 2.0) / RangesKt.coerceIn(zoom, 1.0, pod.getMaxZoom());
                  double yaw = Math.toDegrees(Math.atan2(-direction.x, direction.z)) + RangesKt.coerceIn(x - this.cursorX, -256.0, 256.0) * scale;
                  double pitch = RangesKt.coerceIn(
                     Math.toDegrees(Math.atan2(-direction.y, Math.hypot(direction.x, direction.z)))
                        + RangesKt.coerceIn(y - this.cursorY, -256.0, 256.0) * scale,
                     -89.99,
                     89.99
                  );
                  var10000 = this.anchor;
                  Intrinsics.checkNotNull(this.anchor);
                  double distance = RangesKt.coerceIn(var10000.distanceTo(origin), 1.0, pod.getRange());
                  this.anchor = origin.add(this.preciseDirection(pitch, yaw).scale(distance));
                  this.direction(pod, hull, origin);
               }
            }

            this.cursorX = x;
            this.cursorY = y;
            return moved;
         }
      } else {
         this.resetCursor();
         return false;
      }
   }

   private final boolean finite(Vec3 v) {
      double var2 = v.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = v.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = v.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               return true;
            }
         }
      }

      return false;
   }

   private final Vec3 preciseDirection(double pitch, double yaw) {
      double p = Math.toRadians(pitch);
      double y = Math.toRadians(yaw);
      return new Vec3(-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p));
   }
}
