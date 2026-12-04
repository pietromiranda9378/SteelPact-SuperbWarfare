package com.atsuishio.superbwarfare.client.camera;

import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TvCameraLook {
   @NotNull
   public static final TvCameraLook INSTANCE = new TvCameraLook();

   private TvCameraLook() {
   }

   @NotNull
   public final TvCameraLook.Angles turn(double yaw, double pitch, double deltaYaw, double deltaPitch, double zoom) {
      if (!Double.isInfinite(deltaYaw)
         && !Double.isNaN(deltaYaw)
         && !Double.isInfinite(deltaPitch)
         && !Double.isNaN(deltaPitch)
         && !Double.isInfinite(zoom)
         && !Double.isNaN(zoom)
         && !(zoom < 1.0)) {
         double next = yaw + deltaYaw / zoom;
         return new TvCameraLook.Angles(next - Math.floor((next + 180.0) / 360.0) * 360.0, RangesKt.coerceIn(pitch + deltaPitch / zoom, -89.9, 89.9));
      } else {
         return new TvCameraLook.Angles(yaw, pitch);
      }
   }

      public static final class Angles {
      private final double yaw;
      private final double pitch;

      public Angles(double yaw, double pitch) {
         this.yaw = yaw;
         this.pitch = pitch;
      }

      public final double getYaw() {
         return this.yaw;
      }

      public final double getPitch() {
         return this.pitch;
      }

      public final double component1() {
         return this.yaw;
      }

      public final double component2() {
         return this.pitch;
      }

      @NotNull
      public final TvCameraLook.Angles copy(double yaw, double pitch) {
         return new TvCameraLook.Angles(yaw, pitch);
      }

      // $VF: synthetic method
      public static TvCameraLook.Angles copy$default(TvCameraLook.Angles var0, double var1, double var3, int var5, Object var6) {
         if ((var5 & 1) != 0) {
            var1 = var0.yaw;
         }

         if ((var5 & 2) != 0) {
            var3 = var0.pitch;
         }

         return var0.copy(var1, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Angles(yaw=" + this.yaw + ", pitch=" + this.pitch + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.yaw);
         return result * 31 + Double.hashCode(this.pitch);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof TvCameraLook.Angles var2)) {
            return false;
         } else {
            return Double.compare(this.yaw, var2.yaw) != 0 ? false : Double.compare(this.pitch, var2.pitch) == 0;
         }
      }
   }
}
