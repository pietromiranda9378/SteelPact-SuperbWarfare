package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.api.vehicle.flight.PilotNoseView;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public final class AircraftHeadLook {
   @NotNull
   public static final AircraftHeadLook INSTANCE = new AircraftHeadLook();
   public static final double MAX_PITCH = 90.0;

   private AircraftHeadLook() {
   }

   @Nullable
   public final AircraftHeadLook.Angles fromWorld(@NotNull Matrix4d body, @NotNull Vector3d view) {
      Intrinsics.checkNotNullParameter(body, "body");
      Intrinsics.checkNotNullParameter(view, "view");
      if (view.isFinite() && !(view.lengthSquared() < 1.0E-12)) {
         Matrix4d inverse = new Matrix4d((Matrix4dc)body).invert();
         if (!inverse.isFinite()) {
            return null;
         } else {
            Vector3d l = inverse.transformDirection(new Vector3d((Vector3dc)view)).normalize();
            return !l.isFinite()
               ? null
               : new AircraftHeadLook.Angles(Math.toDegrees(Math.atan2(-l.x, l.z)), Math.toDegrees(Math.asin(RangesKt.coerceIn(-l.y, -1.0, 1.0))));
         }
      } else {
         return null;
      }
   }

         public static final class Angles {
      private double yaw;
      private double pitch;
      private boolean noseView;

      public Angles(double yaw, double pitch) {
         this.yaw = Mth.wrapDegrees(yaw);
         this.pitch = RangesKt.coerceIn(pitch, -90.0, 90.0);
      }

      public final double getYaw() {
         return this.yaw;
      }

      public final double getPitch() {
         return this.pitch;
      }

      public final boolean getNoseView() {
         return this.noseView;
      }

      public final void limitToNoseView() {
         this.noseView = true;
         this.yaw = PilotNoseView.clampHeadYaw(this.yaw);
         this.pitch = PilotNoseView.clampHeadPitch(this.pitch);
      }

      public final double turn(double deltaYaw, double deltaPitch) {
         if (!Double.isInfinite(deltaYaw) && !Double.isNaN(deltaYaw) && !Double.isInfinite(deltaPitch) && !Double.isNaN(deltaPitch)) {
            this.yaw = this.noseView ? PilotNoseView.clampHeadYaw(this.yaw + deltaYaw) : Mth.wrapDegrees(this.yaw + deltaYaw);
            double free = RangesKt.coerceIn(this.pitch + deltaPitch, -90.0, 90.0);
            double next = this.noseView ? PilotNoseView.clampHeadPitch(free) : free;
            double var9 = next - this.pitch;
            int $i$a$_also_AircraftHeadLook$Angles$turn$1 = 0;
            this.pitch = next;
            return var9;
         } else {
            return 0.0;
         }
      }

      @NotNull
      public final Vector3d local() {
         double y = Math.toRadians(this.yaw);
         double p = Math.toRadians(this.pitch);
         return new Vector3d(-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p));
      }

      @Nullable
      public final Vec2 world(@NotNull Matrix4d body) {
         Intrinsics.checkNotNullParameter(body, "body");
         Vector3d d = body.transformDirection(this.local());
         if (d.isFinite() && !(d.lengthSquared() < 1.0E-12)) {
            d.normalize();
            return new Vec2((float)Math.toDegrees(Math.atan2(-d.x, d.z)), (float)Math.toDegrees(Math.atan2(-d.y, Math.sqrt(d.x * d.x + d.z * d.z))));
         } else {
            return null;
         }
      }
   }
}
