package com.atsuishio.superbwarfare.client.camera;

import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FixedWingCameraReturnState {
   @NotNull
   private static final FixedWingCameraReturnState.Companion Companion = new FixedWingCameraReturnState.Companion(null);
   @Nullable
   private Object player;
   @Nullable
   private Object vehicle;
   @Nullable
   private Object level;
   private int seat = -1;
   private long bodyFrame = Long.MIN_VALUE;
   private long bodyFrameNanos = Long.MIN_VALUE;
   private long suppressedGestures;
   private long rearms;
   @Deprecated
   public static final long MAX_OBSERVATION_GAP_NANOS = 250000000L;

   public final long getSuppressedGestures() {
      return this.suppressedGestures;
   }

   public final long getRearms() {
      return this.rearms;
   }

   public final boolean isBodyCentered() {
      return this.vehicle != null;
   }

   @NotNull
   public final String getPhase() {
      return !this.isBodyCentered() ? "CHASE" : (this.bodyFrame != Long.MIN_VALUE ? "RETURN_READY" : "RETURN_FENCE");
   }

   public final void hold(@NotNull Object player, @NotNull Object vehicle, @NotNull Object level, int seat) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(level, "level");
      this.player = player;
      this.vehicle = vehicle;
      this.level = level;
      this.seat = seat;
      this.bodyFrame = Long.MIN_VALUE;
      this.bodyFrameNanos = Long.MIN_VALUE;
   }

   public final void observeBodyFrame(long frame, long nanos) {
      if (this.isBodyCentered() && frame >= 0L && frame > this.bodyFrame) {
         this.bodyFrame = frame;
         this.bodyFrameNanos = nanos;
      }
   }

   public final void retainContext(@Nullable Object player, @Nullable Object vehicle, @Nullable Object level, int seat) {
      if (this.player != player || this.vehicle != vehicle || this.level != level || this.seat != seat) {
         this.clear();
      }
   }

   public final boolean rearm(long frame, long nanos) {
      if (!this.isBodyCentered()) {
         return false;
      } else {
         if (this.bodyFrame != Long.MIN_VALUE && frame > this.bodyFrame) {
            long var5 = nanos - this.bodyFrameNanos;
            if (0L <= var5 ? var5 < 250000001L : false) {
               int var8 = (int)(this.rearms++);
               this.clear();
               return true;
            }
         }

         int var7 = (int)(this.suppressedGestures++);
         return false;
      }
   }

   private final void clear() {
      this.player = null;
      this.vehicle = null;
      this.level = null;
      this.seat = -1;
      this.bodyFrame = Long.MIN_VALUE;
      this.bodyFrameNanos = Long.MIN_VALUE;
   }

      private static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
