package com.atsuishio.superbwarfare.client.input;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightAttitude;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4fc;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.joml.Vector4d;

public final class FixedWingMouseAimMath {
   @NotNull
   public static final FixedWingMouseAimMath INSTANCE = new FixedWingMouseAimMath();
   public static final double MAX_PIXELS_PER_SAMPLE = 256.0;
   public static final double DEGREES_PER_PIXEL = 0.15;
   public static final double MAX_RADIANS_PER_SAMPLE = Math.PI / 2;

   private FixedWingMouseAimMath() {
   }

   @NotNull
   public final FixedWingMouseAimMath.Basis cameraBasis(@NotNull Matrix4fc modelView) {
      Intrinsics.checkNotNullParameter(modelView, "modelView");
      Matrix4d inverse = new Matrix4d(modelView).invert();
      Vector3d var10002 = inverse.transformDirection(new Vector3d(1.0, 0.0, 0.0)).normalize();
      Intrinsics.checkNotNullExpressionValue(var10002, "normalize(...)");
      Vector3d var10003 = inverse.transformDirection(new Vector3d(0.0, 1.0, 0.0)).normalize();
      Intrinsics.checkNotNullExpressionValue(var10003, "normalize(...)");
      return new FixedWingMouseAimMath.Basis(var10002, var10003);
   }

   @Nullable
   public final FixedWingMouseAimMath.Basis steeringBasis(@NotNull Vector3d nose, @NotNull FixedWingMouseAimMath.Basis camera) {
      Intrinsics.checkNotNullParameter(nose, "nose");
      Intrinsics.checkNotNullParameter(camera, "camera");
      if (nose.isFinite() && !(nose.lengthSquared() < 1.0E-8) && this.validBasis(camera)) {
         Vector3d forward = new Vector3d((Vector3dc)nose).normalize();
         Vector3d right = new Vector3d((Vector3dc)camera.getRight()).fma(-camera.getRight().dot((Vector3dc)forward), (Vector3dc)forward);
         if (right.lengthSquared() < 1.0E-8) {
            right.set((Vector3dc)forward).cross((Vector3dc)camera.getUp());
         }

         if (right.lengthSquared() < 1.0E-8) {
            return null;
         } else {
            right.normalize();
            Intrinsics.checkNotNull(right);
            Vector3d var10003 = new Vector3d((Vector3dc)right).cross((Vector3dc)forward).normalize();
            Intrinsics.checkNotNullExpressionValue(var10003, "normalize(...)");
            return new FixedWingMouseAimMath.Basis(right, var10003);
         }
      } else {
         return null;
      }
   }

   @NotNull
   public final FixedWingMouseAimMath.Basis aircraftBasis(float yaw, float pitch, float roll) {
      Quaterniond attitude = VehicleFlightAttitude.INSTANCE.quaternion(yaw, pitch, roll);
      Vector3d var10002 = attitude.transform(new Vector3d(-1.0, 0.0, 0.0));
      Intrinsics.checkNotNullExpressionValue(var10002, "transform(...)");
      Vector3d var10003 = attitude.transform(new Vector3d(0.0, 1.0, 0.0));
      Intrinsics.checkNotNullExpressionValue(var10003, "transform(...)");
      return new FixedWingMouseAimMath.Basis(var10002, var10003);
   }

   @NotNull
   public final Vector3d localDirection(@NotNull FixedWingPilotIntent intent, @NotNull FixedWingMouseAimMath.Basis frame) {
      Intrinsics.checkNotNullParameter(intent, "intent");
      Intrinsics.checkNotNullParameter(frame, "frame");
      Vector3d ray = new Vector3d(intent.getDirectionX(), intent.getDirectionY(), intent.getDirectionZ());
      Vector3d forward = new Vector3d((Vector3dc)frame.getRight()).cross((Vector3dc)frame.getUp()).negate();
      return new Vector3d(ray.dot((Vector3dc)frame.getRight()), ray.dot((Vector3dc)frame.getUp()), ray.dot((Vector3dc)forward));
   }

   @Nullable
   public final FixedWingPilotIntent rotate(
      @NotNull FixedWingPilotIntent intent, @NotNull FixedWingMouseAimMath.Basis basis, double dx, double dy, double sensitivity, boolean inverted
   ) {
      Intrinsics.checkNotNullParameter(intent, "intent");
      Intrinsics.checkNotNullParameter(basis, "basis");
      if (Double.isInfinite(dx)
         || Double.isNaN(dx)
         || Double.isInfinite(dy)
         || Double.isNaN(dy)
         || Double.isInfinite(sensitivity)
         || Double.isNaN(sensitivity)
         || sensitivity < 0.0
         || !this.validBasis(basis)) {
         return null;
      } else if (dx == 0.0 && dy == 0.0) {
         return intent;
      } else {
         double length = Math.hypot(dx, dy);
         double scale = Math.min(1.0, 256.0 / length);
         double yaw = Math.toRadians(-dx * scale * sensitivity * 0.15);
         double pitch = Math.toRadians(-dy * scale * sensitivity * 0.15) * (inverted ? -1.0 : 1.0);
         Vector3d axis = new Vector3d((Vector3dc)basis.getUp()).mul(yaw).fma(pitch, (Vector3dc)basis.getRight());
         double angle = axis.length();
         if (Double.isInfinite(angle) || Double.isNaN(angle)) {
            return null;
         } else if (angle == 0.0) {
            return intent;
         } else {
            axis.div(angle);
            Vector3d result = new Vector3d(intent.getDirectionX(), intent.getDirectionY(), intent.getDirectionZ())
               .rotateAxis(Math.min(angle, Math.PI / 2), axis.x, axis.y, axis.z)
               .normalize();
            return FixedWingPilotIntent.Companion.normalized$default(
               FixedWingPilotIntent.Companion, result.x, result.y, result.z, intent.getManualMask(), null, false, false, 112, null
            );
         }
      }
   }

   public final boolean validBasis(@NotNull FixedWingMouseAimMath.Basis basis) {
      Intrinsics.checkNotNullParameter(basis, "basis");
      return basis.getRight().isFinite()
         && basis.getUp().isFinite()
         && Math.abs(basis.getRight().lengthSquared() - 1.0) < 1.0E-4
         && Math.abs(basis.getUp().lengthSquared() - 1.0) < 1.0E-4
         && Math.abs(basis.getRight().dot((Vector3dc)basis.getUp())) < 1.0E-4;
   }

   @NotNull
   public final FixedWingPilotIntent rebase(
      @NotNull FixedWingPilotIntent intent, @NotNull FixedWingMouseAimMath.Basis old, @NotNull FixedWingMouseAimMath.Basis next
   ) {
      Intrinsics.checkNotNullParameter(intent, "intent");
      Intrinsics.checkNotNullParameter(old, "old");
      Intrinsics.checkNotNullParameter(next, "next");
      Vector3d ray = new Vector3d(intent.getDirectionX(), intent.getDirectionY(), intent.getDirectionZ());
      Vector3d oldForward = new Vector3d((Vector3dc)old.getRight()).cross((Vector3dc)old.getUp()).negate();
      Vector3d nextForward = new Vector3d((Vector3dc)next.getRight()).cross((Vector3dc)next.getUp()).negate();
      Vector3d result = new Vector3d((Vector3dc)next.getRight())
         .mul(ray.dot((Vector3dc)old.getRight()))
         .fma(ray.dot((Vector3dc)old.getUp()), (Vector3dc)next.getUp())
         .fma(ray.dot((Vector3dc)oldForward), (Vector3dc)nextForward);
      FixedWingPilotIntent var10000 = FixedWingPilotIntent.Companion.normalized$default(
         FixedWingPilotIntent.Companion, result.x, result.y, result.z, intent.getManualMask(), null, false, false, 112, null
      );
      if (var10000 == null) {
         var10000 = intent;
      }

      return var10000;
   }

   @NotNull
   public final FixedWingPilotIntent smooth(@NotNull FixedWingPilotIntent current, @NotNull FixedWingPilotIntent target, double seconds) {
      Intrinsics.checkNotNullParameter(current, "current");
      Intrinsics.checkNotNullParameter(target, "target");
      if (current.getDirectionX() == target.getDirectionX()
         && current.getDirectionY() == target.getDirectionY()
         && current.getDirectionZ() == target.getDirectionZ()) {
         return target;
      } else {
         double blend = 1.0 - Math.exp(-RangesKt.coerceIn(seconds, 0.0, 0.1) / 0.018);
         Vector3d a = new Vector3d(current.getDirectionX(), current.getDirectionY(), current.getDirectionZ());
         Vector3d b = new Vector3d(target.getDirectionX(), target.getDirectionY(), target.getDirectionZ());
         if (a.distanceSquared((Vector3dc)b) < 1.0E-16) {
            return target;
         } else {
            Vector3d axis = new Vector3d((Vector3dc)a).cross((Vector3dc)b);
            double angle = Math.atan2(axis.length(), RangesKt.coerceIn(a.dot((Vector3dc)b), -1.0, 1.0));
            if (axis.lengthSquared() < 1.0E-20) {
               return target;
            } else {
               axis.normalize();
               a.rotateAxis(angle * blend, axis.x, axis.y, axis.z);
               FixedWingPilotIntent var10000 = FixedWingPilotIntent.Companion.normalized$default(
                  FixedWingPilotIntent.Companion, a.x, a.y, a.z, target.getManualMask(), null, false, false, 112, null
               );
               if (var10000 == null) {
                  var10000 = target;
               }

               return var10000;
            }
         }
      }
   }

   @NotNull
   public final FixedWingPilotIntent relax(@NotNull FixedWingPilotIntent intent, @NotNull FixedWingMouseAimMath.Basis body, double seconds) {
      Intrinsics.checkNotNullParameter(intent, "intent");
      Intrinsics.checkNotNullParameter(body, "body");
      return this.relax(intent, body, seconds, 20.0);
   }

   @NotNull
   public final FixedWingPilotIntent relax(
      @NotNull FixedWingPilotIntent intent, @NotNull FixedWingMouseAimMath.Basis body, double seconds, double halfLifeSeconds
   ) {
      Intrinsics.checkNotNullParameter(intent, "intent");
      Intrinsics.checkNotNullParameter(body, "body");
      if (!Double.isInfinite(halfLifeSeconds) && !Double.isNaN(halfLifeSeconds) && !(halfLifeSeconds <= 0.0)) {
         Vector3d nose = new Vector3d((Vector3dc)body.getRight()).cross((Vector3dc)body.getUp()).negate();
         Vector3d ray = new Vector3d(intent.getDirectionX(), intent.getDirectionY(), intent.getDirectionZ());
         Vector3d axis = new Vector3d((Vector3dc)ray).cross((Vector3dc)nose);
         if (axis.lengthSquared() < 1.0E-20) {
            return intent;
         } else {
            double angle = Math.atan2(axis.length(), RangesKt.coerceIn(ray.dot((Vector3dc)nose), -1.0, 1.0));
            axis.normalize();
            double fraction = 1.0 - Math.exp(-Math.log(2.0) * RangesKt.coerceIn(seconds, 0.0, 0.5) / halfLifeSeconds);
            ray.rotateAxis(angle * fraction, axis.x, axis.y, axis.z);
            FixedWingPilotIntent var10000 = FixedWingPilotIntent.Companion.normalized$default(
               FixedWingPilotIntent.Companion, ray.x, ray.y, ray.z, intent.getManualMask(), null, false, false, 112, null
            );
            if (var10000 == null) {
               var10000 = intent;
            }

            return var10000;
         }
      } else {
         return intent;
      }
   }

   @Nullable
   public final FixedWingMouseAimMath.Marker project(
      double x, double y, double z, @NotNull Matrix4fc modelView, @NotNull Matrix4fc projection, int width, int height
   ) {
      Intrinsics.checkNotNullParameter(modelView, "modelView");
      Intrinsics.checkNotNullParameter(projection, "projection");
      if (width >= 32 && height >= 32) {
         FixedWingMouseAimMath.Projection var10000 = this.projectDirection(x, y, z, modelView, projection);
         if (var10000 == null) {
            return null;
         } else {
            FixedWingMouseAimMath.Projection direction = var10000;
            float px = RangesKt.coerceIn((float)(width * (0.5 + direction.getHorizontal() * 0.5)), 10.0F, width - 11.0F);
            float py = RangesKt.coerceIn((float)(height * (0.5 + direction.getVertical() * 0.5)), 10.0F, height - 11.0F);
            return new FixedWingMouseAimMath.Marker(px, py, direction.getOnScreen());
         }
      } else {
         return null;
      }
   }

   @Nullable
   public final Float screenRollInput(double x, double y, double z, @NotNull Matrix4fc modelView, @NotNull Matrix4fc projection) {
      Intrinsics.checkNotNullParameter(modelView, "modelView");
      Intrinsics.checkNotNullParameter(projection, "projection");
      FixedWingMouseAimMath.Projection var10000 = this.projectDirection(x, y, z, modelView, projection);
      return var10000 != null ? (float)RangesKt.coerceIn(var10000.getHorizontal(), -1.0, 1.0) : null;
   }

   @Nullable
   public final Float screenVerticalInput(double x, double y, double z, @NotNull Matrix4fc modelView, @NotNull Matrix4fc projection) {
      Intrinsics.checkNotNullParameter(modelView, "modelView");
      Intrinsics.checkNotNullParameter(projection, "projection");
      FixedWingMouseAimMath.Projection var10000 = this.projectDirection(x, y, z, modelView, projection);
      return var10000 != null ? (float)RangesKt.coerceIn(var10000.getVertical(), -1.0, 1.0) : null;
   }

   @Nullable
   public final Float screenRollError(
      @NotNull FixedWingPilotIntent target, double noseX, double noseY, double noseZ, @NotNull Matrix4fc modelView, @NotNull Matrix4fc projection
   ) {
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(modelView, "modelView");
      Intrinsics.checkNotNullParameter(projection, "projection");
      return this.screenAxisError(target, noseX, noseY, noseZ, modelView, projection, false);
   }

   @Nullable
   public final Float screenVerticalError(
      @NotNull FixedWingPilotIntent target, double noseX, double noseY, double noseZ, @NotNull Matrix4fc modelView, @NotNull Matrix4fc projection
   ) {
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(modelView, "modelView");
      Intrinsics.checkNotNullParameter(projection, "projection");
      return this.screenAxisError(target, noseX, noseY, noseZ, modelView, projection, true);
   }

   private final Float screenAxisError(
      FixedWingPilotIntent target, double noseX, double noseY, double noseZ, Matrix4fc modelView, Matrix4fc projection, boolean vertical
   ) {
      Double var10000 = screenAxisError$coordinate(modelView, projection, vertical, target.getDirectionX(), target.getDirectionY(), target.getDirectionZ());
      if (var10000 != null) {
         double aim = var10000;
         var10000 = screenAxisError$coordinate(modelView, projection, vertical, noseX, noseY, noseZ);
         if (var10000 == null) {
            return null;
         } else {
            double nose = var10000;
            Double var15 = aim - nose;
            double it = var15.doubleValue();
            boolean var18 = false;
            var10000 = !Double.isInfinite(it) && !Double.isNaN(it) ? var15 : null;
            return var10000 != null ? (float)RangesKt.coerceIn((double)((double)(var10000)), (double)((double)(-1.0)), (double)((double)(1.0))) : null;
         }
      } else {
         return null;
      }
   }

   private final FixedWingMouseAimMath.Projection projectDirection(double x, double y, double z, Matrix4fc modelView, Matrix4fc projection) {
      if (!Double.isInfinite(x) && !Double.isNaN(x) && !Double.isInfinite(y) && !Double.isNaN(y) && !Double.isInfinite(z) && !Double.isNaN(z)) {
         Vector4d clip = new Vector4d(x, y, z, 0.0).mul(modelView).mul(projection);
         if (clip.isFinite() && !(x * x + y * y + z * z < 1.0E-12)) {
            boolean inFront = clip.w > 1.0E-8;
            double divisor = Math.max(Math.abs(clip.w), 1.0E-8);
            double horizontal = clip.x / divisor;
            double vertical = -clip.y / divisor;
            boolean onScreen = inFront && Math.abs(horizontal) <= 1.0 && Math.abs(vertical) <= 1.0;
            if (!onScreen) {
               if (Math.abs(horizontal) + Math.abs(vertical) < 1.0E-8) {
                  vertical = -1.0;
               }

               double edge = Math.max(Math.abs(horizontal), Math.abs(vertical));
               horizontal /= edge;
               vertical /= edge;
            }

            return new FixedWingMouseAimMath.Projection(horizontal, vertical, onScreen);
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static final Double screenAxisError$coordinate(Matrix4fc $modelView, Matrix4fc $projection, boolean $vertical, double x, double y, double z) {
      if (!Double.isInfinite(x)
         && !Double.isNaN(x)
         && !Double.isInfinite(y)
         && !Double.isNaN(y)
         && !Double.isInfinite(z)
         && !Double.isNaN(z)
         && !(x * x + y * y + z * z < 1.0E-12)) {
         Vector4d clip = new Vector4d(x, y, z, 0.0).mul($modelView).mul($projection);
         if (!clip.isFinite()) {
            return null;
         } else {
            Double var10000;
            if (clip.w > 1.0E-8) {
               var10000 = ($vertical ? -clip.y : clip.x) / clip.w;
            } else {
               FixedWingMouseAimMath.Projection var13 = INSTANCE.projectDirection(x, y, z, $modelView, $projection);
               if (var13 != null) {
                  FixedWingMouseAimMath.Projection it = var13;
                  int $i$a$_let_FixedWingMouseAimMath$screenAxisError$coordinate$1 = 0;
                  var10000 = $vertical ? it.getVertical() : it.getHorizontal();
               } else {
                  var10000 = null;
               }
            }

            return var10000;
         }
      } else {
         return null;
      }
   }

      public static final class Basis {
      @NotNull
      private final Vector3d right;
      @NotNull
      private final Vector3d up;

      public Basis(@NotNull Vector3d right, @NotNull Vector3d up) {
         super();
         Intrinsics.checkNotNullParameter(right, "right");
         Intrinsics.checkNotNullParameter(up, "up");
         this.right = right;
         this.up = up;
      }

      @NotNull
      public final Vector3d getRight() {
         return this.right;
      }

      @NotNull
      public final Vector3d getUp() {
         return this.up;
      }

      @NotNull
      public final Vector3d component1() {
         return this.right;
      }

      @NotNull
      public final Vector3d component2() {
         return this.up;
      }

      @NotNull
      public final FixedWingMouseAimMath.Basis copy(@NotNull Vector3d right, @NotNull Vector3d up) {
         Intrinsics.checkNotNullParameter(right, "right");
         Intrinsics.checkNotNullParameter(up, "up");
         return new FixedWingMouseAimMath.Basis(right, up);
      }

      // $VF: synthetic method
      public static FixedWingMouseAimMath.Basis copy$default(FixedWingMouseAimMath.Basis var0, Vector3d var1, Vector3d var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.right;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.up;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Basis(right=" + this.right + ", up=" + this.up + ")";
      }

      @Override
      public int hashCode() {
         int result = this.right.hashCode();
         return result * 31 + this.up.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FixedWingMouseAimMath.Basis var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.right, var2.right) ? false : Intrinsics.areEqual(this.up, var2.up);
         }
      }
   }

      public static final class Marker {
      private final float x;
      private final float y;
      private final boolean onScreen;

      public Marker(float x, float y, boolean onScreen) {
         this.x = x;
         this.y = y;
         this.onScreen = onScreen;
      }

      public final float getX() {
         return this.x;
      }

      public final float getY() {
         return this.y;
      }

      public final boolean getOnScreen() {
         return this.onScreen;
      }

      public final float component1() {
         return this.x;
      }

      public final float component2() {
         return this.y;
      }

      public final boolean component3() {
         return this.onScreen;
      }

      @NotNull
      public final FixedWingMouseAimMath.Marker copy(float x, float y, boolean onScreen) {
         return new FixedWingMouseAimMath.Marker(x, y, onScreen);
      }

      // $VF: synthetic method
      public static FixedWingMouseAimMath.Marker copy$default(FixedWingMouseAimMath.Marker var0, float var1, float var2, boolean var3, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = var0.x;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.y;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.onScreen;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Marker(x=" + this.x + ", y=" + this.y + ", onScreen=" + this.onScreen + ")";
      }

      @Override
      public int hashCode() {
         int result = Float.hashCode(this.x);
         result = result * 31 + Float.hashCode(this.y);
         return result * 31 + Boolean.hashCode(this.onScreen);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FixedWingMouseAimMath.Marker var2)) {
            return false;
         } else if (Float.compare(this.x, var2.x) != 0) {
            return false;
         } else {
            return Float.compare(this.y, var2.y) != 0 ? false : this.onScreen == var2.onScreen;
         }
      }
   }

      private static final class Projection {
      private final double horizontal;
      private final double vertical;
      private final boolean onScreen;

      public Projection(double horizontal, double vertical, boolean onScreen) {
         this.horizontal = horizontal;
         this.vertical = vertical;
         this.onScreen = onScreen;
      }

      public final double getHorizontal() {
         return this.horizontal;
      }

      public final double getVertical() {
         return this.vertical;
      }

      public final boolean getOnScreen() {
         return this.onScreen;
      }

      public final double component1() {
         return this.horizontal;
      }

      public final double component2() {
         return this.vertical;
      }

      public final boolean component3() {
         return this.onScreen;
      }

      @NotNull
      public final FixedWingMouseAimMath.Projection copy(double horizontal, double vertical, boolean onScreen) {
         return new FixedWingMouseAimMath.Projection(horizontal, vertical, onScreen);
      }

      // $VF: synthetic method
      public static FixedWingMouseAimMath.Projection copy$default(
         FixedWingMouseAimMath.Projection var0, double var1, double var3, boolean var5, int var6, Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.horizontal;
         }

         if ((var6 & 2) != 0) {
            var3 = var0.vertical;
         }

         if ((var6 & 4) != 0) {
            var5 = var0.onScreen;
         }

         return var0.copy(var1, var3, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "Projection(horizontal=" + this.horizontal + ", vertical=" + this.vertical + ", onScreen=" + this.onScreen + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.horizontal);
         result = result * 31 + Double.hashCode(this.vertical);
         return result * 31 + Boolean.hashCode(this.onScreen);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FixedWingMouseAimMath.Projection var2)) {
            return false;
         } else if (Double.compare(this.horizontal, var2.horizontal) != 0) {
            return false;
         } else {
            return Double.compare(this.vertical, var2.vertical) != 0 ? false : this.onScreen == var2.onScreen;
         }
      }
   }
}
