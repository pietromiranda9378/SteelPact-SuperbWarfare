package com.atsuishio.superbwarfare.client.input;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.joml.Vector4d;

public final class FixedWingJoystickBoundary {
   @NotNull
   public static final FixedWingJoystickBoundary INSTANCE = new FixedWingJoystickBoundary();

   private FixedWingJoystickBoundary() {
   }

   public final float halfSize(int width, int height) {
      return Math.min(width, height) * 0.3F;
   }

   public final float halfTravel(int width, int height) {
      return RangesKt.coerceAtLeast(this.halfSize(width, height) - 7.0F, 1.0F);
   }

   @Nullable
   public final FixedWingJoystickBoundary.Axes heldAxes(@NotNull FixedWingPilotIntent target, @NotNull FixedWingMouseAimMath.Basis body, int width, int height) {
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(body, "body");
      if (width >= 32 && height >= 32 && FixedWingMouseAimMath.INSTANCE.validBasis(body)) {
         Vector3d local = FixedWingMouseAimMath.INSTANCE.localDirection(target, body);
         double scale = height / (2.0 * this.halfTravel(width, height) * Math.tan(Math.toRadians(35.0)));
         double divisor = RangesKt.coerceAtLeast(Math.abs(local.z), 1.0E-8);
         double horizontal = local.x * scale / divisor;
         double vertical = -local.y * scale / divisor;
         if (local.z <= 0.0 && Math.hypot(horizontal, vertical) < 1.0E-8) {
            vertical = -1.0;
         }

         double length = RangesKt.coerceAtLeast(Math.hypot(horizontal, vertical), 1.0);
         return new FixedWingJoystickBoundary.Axes((float)(horizontal / length), (float)(vertical / length));
      } else {
         return null;
      }
   }

   @NotNull
   public final FixedWingPilotIntent constrainHeld(@NotNull FixedWingPilotIntent target, @NotNull FixedWingMouseAimMath.Basis body, int width, int height) {
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(body, "body");
      if (width >= 32 && height >= 32 && FixedWingMouseAimMath.INSTANCE.validBasis(body)) {
         Vector3d local = FixedWingMouseAimMath.INSTANCE.localDirection(target, body);
         double limit = 2.0 * this.halfTravel(width, height) / height * Math.tan(Math.toRadians(35.0));
         double radial = Math.hypot(local.x, local.y);
         if (local.z > 0.0 && radial <= local.z * limit) {
            return target;
         } else {
            double x = radial <= 1.0E-8 ? 0.0 : local.x / radial;
            double y = radial <= 1.0E-8 ? 1.0 : local.y / radial;
            Vector3d forward = new Vector3d((Vector3dc)body.getRight()).cross((Vector3dc)body.getUp()).negate();
            Vector3d ray = forward.fma(x * limit, (Vector3dc)body.getRight()).fma(y * limit, (Vector3dc)body.getUp()).normalize();
            FixedWingPilotIntent var10000 = FixedWingPilotIntent.Companion
               .normalized(ray.x, ray.y, ray.z, target.getManualMask(), target.getScreenRollInput(), target.getFirstPerson(), target.getInversionRequested());
            if (var10000 == null) {
               var10000 = target;
            }

            return var10000;
         }
      } else {
         return target;
      }
   }

   private final Matrix4f steeringProjection(Matrix4fc projection, int width, int height) {
      float scale = (float)(1.0 / Math.tan(Math.toRadians(35.0)));
      Matrix4f var10000 = new Matrix4f(projection).m00(scale * height / width).m11(scale);
      Intrinsics.checkNotNullExpressionValue(var10000, "m11(...)");
      return var10000;
   }

   @Nullable
   public final FixedWingJoystickBoundary.Axes axes(
      @NotNull FixedWingPilotIntent target, @NotNull Vector3d nose, @NotNull Matrix4fc modelView, @NotNull Matrix4fc projection, int width, int height
   ) {
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(nose, "nose");
      Intrinsics.checkNotNullParameter(modelView, "modelView");
      Intrinsics.checkNotNullParameter(projection, "projection");
      if (width >= 32 && height >= 32) {
         Matrix4f steering = this.steeringProjection(projection, width, height);
         Float var10000 = FixedWingMouseAimMath.INSTANCE.screenRollError(target, nose.x, nose.y, nose.z, modelView, (Matrix4fc)steering);
         if (var10000 != null) {
            float x = var10000;
            var10000 = FixedWingMouseAimMath.INSTANCE.screenVerticalError(target, nose.x, nose.y, nose.z, modelView, (Matrix4fc)steering);
            if (var10000 != null) {
               float y = var10000;
               float travel = this.halfTravel(width, height);
               float horizontal = x * width / (2.0F * travel);
               float vertical = y * height / (2.0F * travel);
               float length = RangesKt.coerceAtLeast((float)Math.hypot(horizontal, vertical), 1.0F);
               return new FixedWingJoystickBoundary.Axes(horizontal / length, vertical / length);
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

   @NotNull
   public final FixedWingPilotIntent constrain(
      @NotNull FixedWingPilotIntent target, @NotNull Vector3d nose, @NotNull Matrix4fc modelView, @NotNull Matrix4fc projection, int width, int height
   ) {
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(nose, "nose");
      Intrinsics.checkNotNullParameter(modelView, "modelView");
      Intrinsics.checkNotNullParameter(projection, "projection");
      if (width >= 32 && height >= 32) {
         Matrix4f steering = this.steeringProjection(projection, width, height);
         Vector4d aim = new Vector4d(target.getDirectionX(), target.getDirectionY(), target.getDirectionZ(), 0.0).mul(modelView).mul((Matrix4fc)steering);
         Vector4d origin = new Vector4d(nose.x, nose.y, nose.z, 0.0).mul(modelView).mul((Matrix4fc)steering);
         if (aim.isFinite() && origin.isFinite() && !(origin.w <= 1.0E-8)) {
            double spanX = 2.0 * this.halfTravel(width, height) / width;
            double spanY = 2.0 * this.halfTravel(width, height) / height;
            double ox = origin.x / origin.w;
            double oy = origin.y / origin.w;
            double divisor = RangesKt.coerceAtLeast(Math.abs(aim.w), 1.0E-8);
            double dx = aim.x / divisor - ox;
            double dy = aim.y / divisor - oy;
            double length = Math.hypot(dx / spanX, dy / spanY);
            if (aim.w > 1.0E-8 && length <= 1.0) {
               return target;
            } else {
               double scale = RangesKt.coerceAtLeast(length, 1.0);
               double x = ox + dx / scale;
               double y = oy + dy / scale;
               Vector4d viewRay = new Vector4d(x, y, -1.0, 1.0).mul((Matrix4dc)new Matrix4d((Matrix4fc)steering).invert());
               Vector3d direction = new Matrix4d(modelView).invert().transformDirection(new Vector3d(viewRay.x, viewRay.y, viewRay.z)).normalize();
               if (!direction.isFinite()) {
                  return target;
               } else {
                  FixedWingPilotIntent var10000 = FixedWingPilotIntent.Companion
                     .normalized(
                        direction.x,
                        direction.y,
                        direction.z,
                        target.getManualMask(),
                        target.getScreenRollInput(),
                        target.getFirstPerson(),
                        target.getInversionRequested()
                     );
                  if (var10000 == null) {
                     var10000 = target;
                  }

                  return var10000;
               }
            }
         } else {
            return target;
         }
      } else {
         return target;
      }
   }

      public static final class Axes {
      private final float horizontal;
      private final float vertical;

      public Axes(float horizontal, float vertical) {
         this.horizontal = horizontal;
         this.vertical = vertical;
      }

      public final float getHorizontal() {
         return this.horizontal;
      }

      public final float getVertical() {
         return this.vertical;
      }

      public final float component1() {
         return this.horizontal;
      }

      public final float component2() {
         return this.vertical;
      }

      @NotNull
      public final FixedWingJoystickBoundary.Axes copy(float horizontal, float vertical) {
         return new FixedWingJoystickBoundary.Axes(horizontal, vertical);
      }

      // $VF: synthetic method
      public static FixedWingJoystickBoundary.Axes copy$default(FixedWingJoystickBoundary.Axes var0, float var1, float var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.horizontal;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.vertical;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Axes(horizontal=" + this.horizontal + ", vertical=" + this.vertical + ")";
      }

      @Override
      public int hashCode() {
         int result = Float.hashCode(this.horizontal);
         return result * 31 + Float.hashCode(this.vertical);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FixedWingJoystickBoundary.Axes var2)) {
            return false;
         } else {
            return Float.compare(this.horizontal, var2.horizontal) != 0 ? false : Float.compare(this.vertical, var2.vertical) == 0;
         }
      }
   }
}
