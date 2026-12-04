package com.atsuishio.superbwarfare.network;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent;
import com.atsuishio.superbwarfare.network.message.send.FixedWingPilotIntentMessage;
import java.util.UUID;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FixedWingPilotIntentMailbox {
   @NotNull
   public static final FixedWingPilotIntentMailbox.Companion Companion = new FixedWingPilotIntentMailbox.Companion(null);
   private long sequence = -1L;
   private double tokens = 40.0;
   private long updatedNanos = Long.MIN_VALUE;
   @Nullable
   private FixedWingPilotIntentMessage pending;
   @Nullable
   private FixedWingPilotInputReservation reservation;
   public static final int RATE = 20;
   public static final int BURST = 40;
   public static final long HEARTBEAT_TICKS = 5L;

   @Nullable
   public final FixedWingPilotInputReservation getReservation() {
      return this.reservation;
   }

   @Nullable
   public final FixedWingPilotInputReservation reserve(
      @NotNull FixedWingPilotIntentKey key, @NotNull UUID runToken, long epoch, long serverTick, long nowNanos, int durationTicks
   ) {
      Intrinsics.checkNotNullParameter(key, "key");
      Intrinsics.checkNotNullParameter(runToken, "runToken");
      if (this.reservation == null && FixedWingPilotInputReservation.Companion.validRequest$superbwarfare(runToken, epoch, serverTick, durationTicks)) {
         this.discardPending();
         FixedWingPilotInputReservation var10 = new FixedWingPilotInputReservation(key, runToken, epoch, serverTick, durationTicks, nowNanos);
         int $i$a$-also-FixedWingPilotIntentMailbox$reserve$1 = 0;
         this.reservation = var10;
         return var10;
      } else {
         return null;
      }
   }

   public final boolean release(@NotNull FixedWingPilotInputReservation reservation) {
      Intrinsics.checkNotNullParameter(reservation, "reservation");
      if (this.reservation != reservation) {
         return false;
      } else {
         this.discardPending();
         this.reservation = null;
         return true;
      }
   }

   public final boolean offer(@NotNull FixedWingPilotIntentMessage message, @NotNull FixedWingPilotIntentKey key, long issuedEpoch, long nowNanos) {
      Intrinsics.checkNotNullParameter(message, "message");
      Intrinsics.checkNotNullParameter(key, "key");
      if (this.reservation != null) {
         return false;
      } else if (message.getVehicleId() >= 0
         && message.getVehicleId() == key.getVehicleId()
         && Intrinsics.areEqual(message.getVehicleUuid(), key.getVehicleUuid())
         && Intrinsics.areEqual(message.getDimension(), key.getDimension())
         && issuedEpoch > 0L
         && message.getControlEpoch() == issuedEpoch
         && message.getSequence() >= 0L
         && message.getSequence() > this.sequence
         && FixedWingPilotIntent.Companion
               .normalized(
                  message.getWorldX(),
                  message.getWorldY(),
                  message.getWorldZ(),
                  message.getManualMask(),
                  message.getScreenRollInput(),
                  message.getFirstPerson(),
                  message.getInversionRequested()
               )
            != null) {
         if (this.updatedNanos != Long.MIN_VALUE) {
            if (nowNanos < this.updatedNanos) {
               return false;
            }

            this.tokens = Math.min(40.0, this.tokens + (nowNanos - this.updatedNanos) / 1.0E9 * 20);
         }

         this.updatedNanos = nowNanos;
         if (this.tokens < 1.0) {
            return false;
         } else {
            boolean var10;
            label58: {
               this.tokens--;
               this.sequence = message.getSequence();
               if (!message.getCenterAim()) {
                  if (this.pending == null) {
                     var10 = false;
                  } else {
                     FixedWingPilotIntentMessage it = this.pending;
                     int $i$a$-let-FixedWingPilotIntentMailbox$offer$center$1 = 0;
                     var10 = it.getControlEpoch() == message.getControlEpoch() && it.getCenterAim();
                  }

                  if (!var10) {
                     var10 = false;
                     break label58;
                  }
               }

               var10 = true;
            }

            boolean center = var10;
            this.pending = center
               ? FixedWingPilotIntentMessage.copy$default(message, 0, null, null, 0L, 0L, 0.0, 0.0, 0.0, (byte)0, true, null, false, false, 2559, null)
               : message;
            return true;
         }
      } else {
         return false;
      }
   }

   @Nullable
   public final FixedWingPilotIntentMessage take() {
      FixedWingPilotIntentMessage var10000;
      if (this.reservation != null) {
         var10000 = null;
      } else {
         FixedWingPilotIntentMessage var1 = this.pending;
         int $i$a$-also-FixedWingPilotIntentMailbox$take$1 = 0;
         this.pending = null;
         var10000 = var1;
      }

      return var10000;
   }

   public final void discardPending() {
      this.pending = null;
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
