package com.atsuishio.superbwarfare.client.aircraft;

import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.NotNull;

public final class AircraftPodAim {
   @NotNull
   public static final AircraftPodAim.Companion Companion = new AircraftPodAim.Companion(null);
   private float yaw;
   private float pitch;
   private double cursorX = Double.NaN;
   private double cursorY = Double.NaN;
   private static final float INITIAL_PITCH_DEGREES = 30.0F;

   public final float getYaw() {
      return this.yaw;
   }

   public final float getPitch() {
      return this.pitch;
   }

   public final void reset() {
      this.yaw = 0.0F;
      this.pitch = 0.0F;
      this.resetCursor();
   }

   public final void begin(@NotNull AircraftPodView pod) {
      Intrinsics.checkNotNullParameter(pod, "pod");
      this.yaw = 0.0F;
      this.pitch = RangesKt.coerceIn(30.0F, pod.getPitchMin(), pod.getPitchMax());
      this.resetCursor();
   }

   public final void resetCursor() {
      this.cursorX = Double.NaN;
      this.cursorY = Double.NaN;
   }

   public final void sample(double x, double y, double sensitivity, @NotNull AircraftPodView pod) {
      Intrinsics.checkNotNullParameter(pod, "pod");
      if (!Double.isInfinite(x)
         && !Double.isNaN(x)
         && !Double.isInfinite(y)
         && !Double.isNaN(y)
         && !Double.isInfinite(sensitivity)
         && !Double.isNaN(sensitivity)
         && !(sensitivity <= 0.0)) {
         double var8 = this.cursorX;
         if (!Double.isInfinite(var8) && !Double.isNaN(var8)) {
            var8 = this.cursorY;
            if (!Double.isInfinite(var8) && !Double.isNaN(var8)) {
               this.yaw = (float)RangesKt.coerceIn(
                  this.yaw + RangesKt.coerceIn(x - this.cursorX, -256.0, 256.0) * sensitivity, -pod.getYawLimit(), pod.getYawLimit()
               );
               this.pitch = (float)RangesKt.coerceIn(
                  this.pitch + RangesKt.coerceIn(y - this.cursorY, -256.0, 256.0) * sensitivity, pod.getPitchMin(), pod.getPitchMax()
               );
            }
         }

         this.cursorX = x;
         this.cursorY = y;
      } else {
         this.resetCursor();
      }
   }

         public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final Vec2 legacyAxes(int mask, double sensitivity) {
         Double pitch = sensitivity;
         double it = pitch.doubleValue();
         int $i$a$_takeIf_AircraftPodAim$Companion$legacyAxes$scale$1 = 0;
         Double var10000 = !Double.isInfinite(it) && !Double.isNaN(it) ? pitch : null;
         double scale = var10000 != null ? RangesKt.coerceIn((double)((double)(var10000)), (double)((double)(0.0)), (double)((double)(2.0))) : 0.0;
         int roll = ((mask & 8) != 0 ? 1 : 0) - ((mask & 4) != 0 ? 1 : 0);
         int pitchx = ((mask & 1) != 0 ? 1 : 0) - ((mask & 2) != 0 ? 1 : 0);
         return new Vec2((float)(roll * scale), (float)(pitchx * scale));
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
