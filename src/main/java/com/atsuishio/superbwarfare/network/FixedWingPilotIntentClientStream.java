package com.atsuishio.superbwarfare.network;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent;
import com.atsuishio.superbwarfare.network.message.receive.FixedWingPilotIntentStateMessage;
import com.atsuishio.superbwarfare.network.message.send.FixedWingPilotIntentMessage;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FixedWingPilotIntentClientStream {
   @Nullable
   private FixedWingPilotIntentKey key;
   private long retiredEpoch;
   private long epoch;
   private long acceptedSequence = -1L;
   private long serverTick = -1L;
   private long nextSequence;
   private long lastSentSequence = -1L;
   private long lastSentTick = Long.MIN_VALUE;
   @Nullable
   private FixedWingPilotIntent intent;
   private boolean dirty;
   private boolean centerQueued;
   private long centerSequence = -1L;
   private int desiredManualMask;
   private boolean desiredFirstPerson;

   public final void bind(@Nullable FixedWingPilotIntentKey next) {
      if (!Intrinsics.areEqual(this.key, next)) {
         this.retire();
         this.key = next;
      }
   }

   public final void retire() {
      this.retiredEpoch = Math.max(this.retiredEpoch, this.epoch);
      this.epoch = 0L;
      this.acceptedSequence = -1L;
      this.serverTick = -1L;
      this.intent = null;
      this.dirty = false;
      this.centerQueued = false;
      this.centerSequence = -1L;
      this.desiredManualMask = 0;
      this.desiredFirstPerson = false;
      this.lastSentTick = Long.MIN_VALUE;
   }

   public final void resetConnection() {
      this.key = null;
      this.retire();
      this.retiredEpoch = 0L;
      this.nextSequence = 0L;
      this.lastSentSequence = -1L;
   }

   @Nullable
   public final FixedWingPilotIntentClientStream.View view() {
      FixedWingPilotIntentClientStream.View var10000;
      if (this.intent != null) {
         FixedWingPilotIntent it = this.intent;
         int $i$a$_let_FixedWingPilotIntentClientStream$view$1 = 0;
         var10000 = new FixedWingPilotIntentClientStream.View(
            this.epoch,
            this.acceptedSequence,
            this.serverTick,
            it.getDirectionX(),
            it.getDirectionY(),
            it.getDirectionZ(),
            it.getManualMask(),
            this.centerQueued || this.centerSequence >= 0L,
            it.getScreenRollInput(),
            it.getFirstPerson(),
            it.getInversionRequested()
         );
      } else {
         var10000 = null;
      }

      return var10000;
   }

   @JvmOverloads
   public final boolean offer(
      double x, double y, double z, int manualMask, boolean centerAim, @Nullable Float screenRollInput, boolean firstPerson, boolean inversionRequested
   ) {
      if (this.intent == null) {
         return false;
      } else {
         FixedWingPilotIntent current = this.intent;
         FixedWingPilotIntent var10000 = FixedWingPilotIntent.Companion.normalized(x, y, z, manualMask, screenRollInput, firstPerson, inversionRequested);
         if (var10000 == null) {
            return false;
         } else {
            FixedWingPilotIntent next = var10000;
            this.desiredManualMask = manualMask;
            this.desiredFirstPerson = firstPerson;
            if (this.centerSequence >= 0L) {
               return true;
            } else {
               FixedWingPilotIntent value = this.centerQueued
                  ? (current).copy(current.getDirectionX(), current.getDirectionY(), current.getDirectionZ(), manualMask, null, firstPerson, false)
                  : (centerAim ? (next).copy(next.getDirectionX(), next.getDirectionY(), next.getDirectionZ(), next.getManualMask(), null, next.getFirstPerson(), false) : next);
               if (!Intrinsics.areEqual(current, value)) {
                  this.intent = value;
                  this.dirty = true;
               }

               if (centerAim) {
                  this.centerQueued = true;
                  this.dirty = true;
               }

               return true;
            }
         }
      }
   }

   // $VF: synthetic method
   public static boolean offer$default(
      FixedWingPilotIntentClientStream var0,
      double var1,
      double var3,
      double var5,
      int var7,
      boolean var8,
      Float var9,
      boolean var10,
      boolean var11,
      int var12,
      Object var13
   ) {
      if ((var12 & 32) != 0) {
         var9 = null;
      }

      if ((var12 & 64) != 0) {
         var10 = false;
      }

      if ((var12 & 128) != 0) {
         var11 = false;
      }

      return var0.offer(var1, var3, var5, var7, var8, var9, var10, var11);
   }

   public final void releaseManual() {
      this.desiredManualMask = 0;
      this.desiredFirstPerson = false;
      this.centerQueued = false;
      if (this.intent != null) {
         FixedWingPilotIntent current = this.intent;
         if (current.getManualMask() != 0 || current.getScreenRollInput() != null || current.getFirstPerson() || current.getInversionRequested()) {
            this.intent = (current).copy(current.getDirectionX(), current.getDirectionY(), current.getDirectionZ(), 0, null, false, false);
            this.dirty = true;
         }
      }
   }

   public final void clearScreenGuidance() {
      if (this.intent != null) {
         FixedWingPilotIntent current = this.intent;
         if (current.getScreenRollInput() != null || current.getInversionRequested()) {
            this.intent = (current).copy(current.getDirectionX(), current.getDirectionY(), current.getDirectionZ(), current.getManualMask(), null, current.getFirstPerson(), false);
            this.dirty = true;
         }
      }
   }

   public final void setFirstPerson(boolean firstPerson) {
      this.desiredFirstPerson = firstPerson;
      if (this.intent != null) {
         FixedWingPilotIntent current = this.intent;
         if (this.centerSequence < 0L && current.getFirstPerson() != firstPerson) {
            this.intent = (current).copy(current.getDirectionX(), current.getDirectionY(), current.getDirectionZ(), current.getManualMask(), current.getScreenRollInput(), firstPerson, current.getInversionRequested());
            this.dirty = true;
         }
      }
   }

   @Nullable
   public final FixedWingPilotIntentMessage nextMessage(long clientTick) {
      if (this.key == null) {
         return null;
      } else {
         FixedWingPilotIntentKey context = this.key;
         if (this.intent == null) {
            return null;
         } else {
            FixedWingPilotIntent current = this.intent;
            if (clientTick < 0L || clientTick == this.lastSentTick || this.centerSequence >= 0L || this.nextSequence == Long.MAX_VALUE) {
               return null;
            } else if (this.lastSentTick != Long.MIN_VALUE && clientTick < this.lastSentTick) {
               this.retire();
               return null;
            } else if (!this.dirty && this.lastSentTick != Long.MIN_VALUE && clientTick - this.lastSentTick < 5L) {
               return null;
            } else {
               long message = (long)(this.nextSequence++);
               FixedWingPilotIntentMessage messagex = new FixedWingPilotIntentMessage(
                  context.getVehicleId(),
                  context.getVehicleUuid(),
                  context.getDimension(),
                  this.epoch,
                  message,
                  current.getDirectionX(),
                  current.getDirectionY(),
                  current.getDirectionZ(),
                  (byte)current.getManualMask(),
                  this.centerQueued,
                  current.getScreenRollInput(),
                  current.getFirstPerson(),
                  current.getInversionRequested()
               );
               this.lastSentTick = clientTick;
               this.lastSentSequence = message;
               if (this.centerQueued) {
                  this.centerSequence = message;
               }

               this.centerQueued = false;
               this.dirty = false;
               return messagex;
            }
         }
      }
   }

   public final boolean accept(@NotNull FixedWingPilotIntentStateMessage message) {
      Intrinsics.checkNotNullParameter(message, "message");
      if (this.key == null) {
         return false;
      } else {
         FixedWingPilotIntentKey context = this.key;
         if (!message.valid()
            || !Intrinsics.areEqual(message.getOperatorUuid(), context.getOperatorUuid())
            || message.getVehicleId() != context.getVehicleId()
            || !Intrinsics.areEqual(message.getVehicleUuid(), context.getVehicleUuid())
            || !Intrinsics.areEqual(message.getDimension(), context.getDimension())
            || message.getControlEpoch() <= this.retiredEpoch
            || message.getControlEpoch() < this.epoch) {
            return false;
         } else if (!message.getActive()) {
            this.retiredEpoch = Math.max(this.retiredEpoch, message.getControlEpoch());
            this.retire();
            return true;
         } else {
            FixedWingPilotIntentWireValue var10000 = message.getValue();
            if (var10000 == null) {
               return false;
            } else {
               FixedWingPilotIntentWireValue value = var10000;
               FixedWingPilotIntent var5 = value.intent();
               if (var5 == null) {
                  return false;
               } else {
                  FixedWingPilotIntent observed = var5;
                  if (message.getControlEpoch() > this.epoch) {
                     if (value.getAcceptedSequence() != -1L) {
                        return false;
                     } else {
                        this.retire();
                        this.epoch = message.getControlEpoch();
                        this.intent = observed;
                        this.desiredManualMask = observed.getManualMask();
                        this.desiredFirstPerson = observed.getFirstPerson();
                        this.acceptedSequence = -1L;
                        this.serverTick = message.getServerTick();
                        this.dirty = true;
                        return true;
                     }
                  } else if (value.getAcceptedSequence() >= this.acceptedSequence
                     && value.getAcceptedSequence() <= this.lastSentSequence
                     && message.getServerTick() >= this.serverTick
                     && (value.getAcceptedSequence() != this.acceptedSequence || message.getServerTick() != this.serverTick)) {
                     this.acceptedSequence = value.getAcceptedSequence();
                     this.serverTick = message.getServerTick();
                     if (this.centerSequence >= 0L && value.getAcceptedSequence() >= this.centerSequence) {
                        this.intent = (observed).copy(observed.getDirectionX(), observed.getDirectionY(), observed.getDirectionZ(), this.desiredManualMask, null, this.desiredFirstPerson, false);
                        this.centerSequence = -1L;
                        this.dirty = true;
                     }

                     return true;
                  } else {
                     return false;
                  }
               }
            }
         }
      }
   }

   @JvmOverloads
   public final boolean offer(double x, double y, double z, int manualMask, boolean centerAim, @Nullable Float screenRollInput, boolean firstPerson) {
      return offer$default(this, x, y, z, manualMask, centerAim, screenRollInput, firstPerson, false, 128, null);
   }

   @JvmOverloads
   public final boolean offer(double x, double y, double z, int manualMask, boolean centerAim, @Nullable Float screenRollInput) {
      return offer$default(this, x, y, z, manualMask, centerAim, screenRollInput, false, false, 192, null);
   }

   @JvmOverloads
   public final boolean offer(double x, double y, double z, int manualMask, boolean centerAim) {
      return offer$default(this, x, y, z, manualMask, centerAim, null, false, false, 224, null);
   }

      public static final class View {
      private final long controlEpoch;
      private final long acceptedSequence;
      private final long serverTick;
      private final double directionX;
      private final double directionY;
      private final double directionZ;
      private final int manualMask;
      private final boolean centeringPending;
      @Nullable
      private final Float screenRollInput;
      private final boolean firstPerson;
      private final boolean inversionRequested;

      @JvmOverloads
      public View(
         long controlEpoch,
         long acceptedSequence,
         long serverTick,
         double directionX,
         double directionY,
         double directionZ,
         int manualMask,
         boolean centeringPending,
         @Nullable Float screenRollInput,
         boolean firstPerson,
         boolean inversionRequested
      ) {
         this.controlEpoch = controlEpoch;
         this.acceptedSequence = acceptedSequence;
         this.serverTick = serverTick;
         this.directionX = directionX;
         this.directionY = directionY;
         this.directionZ = directionZ;
         this.manualMask = manualMask;
         this.centeringPending = centeringPending;
         this.screenRollInput = screenRollInput;
         this.firstPerson = firstPerson;
         this.inversionRequested = inversionRequested;
      }

      // $VF: synthetic method
      public View(
         long var1,
         long var3,
         long var5,
         double var7,
         double var9,
         double var11,
         int var13,
         boolean var14,
         Float var15,
         boolean var16,
         boolean var17,
         int var18,
         DefaultConstructorMarker var19
      ) {
      this(var1, var3, var5, var7, var9, var11, var13, var14, ((var18 & 256) != 0 ? (null) : var15), ((var18 & 512) != 0 ? (false) : var16), ((var18 & 1024) != 0 ? (false) : var17));
   }

      public final long getControlEpoch() {
         return this.controlEpoch;
      }

      public final long getAcceptedSequence() {
         return this.acceptedSequence;
      }

      public final long getServerTick() {
         return this.serverTick;
      }

      public final double getDirectionX() {
         return this.directionX;
      }

      public final double getDirectionY() {
         return this.directionY;
      }

      public final double getDirectionZ() {
         return this.directionZ;
      }

      public final int getManualMask() {
         return this.manualMask;
      }

      public final boolean getCenteringPending() {
         return this.centeringPending;
      }

      @Nullable
      public final Float getScreenRollInput() {
         return this.screenRollInput;
      }

      public final boolean getFirstPerson() {
         return this.firstPerson;
      }

      public final boolean getInversionRequested() {
         return this.inversionRequested;
      }

      public final long component1() {
         return this.controlEpoch;
      }

      public final long component2() {
         return this.acceptedSequence;
      }

      public final long component3() {
         return this.serverTick;
      }

      public final double component4() {
         return this.directionX;
      }

      public final double component5() {
         return this.directionY;
      }

      public final double component6() {
         return this.directionZ;
      }

      public final int component7() {
         return this.manualMask;
      }

      public final boolean component8() {
         return this.centeringPending;
      }

      @Nullable
      public final Float component9() {
         return this.screenRollInput;
      }

      public final boolean component10() {
         return this.firstPerson;
      }

      public final boolean component11() {
         return this.inversionRequested;
      }

      @NotNull
      public final FixedWingPilotIntentClientStream.View copy(
         long controlEpoch,
         long acceptedSequence,
         long serverTick,
         double directionX,
         double directionY,
         double directionZ,
         int manualMask,
         boolean centeringPending,
         @Nullable Float screenRollInput,
         boolean firstPerson,
         boolean inversionRequested
      ) {
         return new FixedWingPilotIntentClientStream.View(
            controlEpoch,
            acceptedSequence,
            serverTick,
            directionX,
            directionY,
            directionZ,
            manualMask,
            centeringPending,
            screenRollInput,
            firstPerson,
            inversionRequested
         );
      }

      // $VF: synthetic method
      public static FixedWingPilotIntentClientStream.View copy$default(
         FixedWingPilotIntentClientStream.View var0,
         long var1,
         long var3,
         long var5,
         double var7,
         double var9,
         double var11,
         int var13,
         boolean var14,
         Float var15,
         boolean var16,
         boolean var17,
         int var18,
         Object var19
      ) {
         if ((var18 & 1) != 0) {
            var1 = var0.controlEpoch;
         }

         if ((var18 & 2) != 0) {
            var3 = var0.acceptedSequence;
         }

         if ((var18 & 4) != 0) {
            var5 = var0.serverTick;
         }

         if ((var18 & 8) != 0) {
            var7 = var0.directionX;
         }

         if ((var18 & 16) != 0) {
            var9 = var0.directionY;
         }

         if ((var18 & 32) != 0) {
            var11 = var0.directionZ;
         }

         if ((var18 & 64) != 0) {
            var13 = var0.manualMask;
         }

         if ((var18 & 128) != 0) {
            var14 = var0.centeringPending;
         }

         if ((var18 & 256) != 0) {
            var15 = var0.screenRollInput;
         }

         if ((var18 & 512) != 0) {
            var16 = var0.firstPerson;
         }

         if ((var18 & 1024) != 0) {
            var17 = var0.inversionRequested;
         }

         return var0.copy(var1, var3, var5, var7, var9, var11, var13, var14, var15, var16, var17);
      }

      @NotNull
      @Override
      public String toString() {
         return "View(controlEpoch="
            + this.controlEpoch
            + ", acceptedSequence="
            + this.acceptedSequence
            + ", serverTick="
            + this.serverTick
            + ", directionX="
            + this.directionX
            + ", directionY="
            + this.directionY
            + ", directionZ="
            + this.directionZ
            + ", manualMask="
            + this.manualMask
            + ", centeringPending="
            + this.centeringPending
            + ", screenRollInput="
            + this.screenRollInput
            + ", firstPerson="
            + this.firstPerson
            + ", inversionRequested="
            + this.inversionRequested
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Long.hashCode(this.controlEpoch);
         result = result * 31 + Long.hashCode(this.acceptedSequence);
         result = result * 31 + Long.hashCode(this.serverTick);
         result = result * 31 + Double.hashCode(this.directionX);
         result = result * 31 + Double.hashCode(this.directionY);
         result = result * 31 + Double.hashCode(this.directionZ);
         result = result * 31 + Integer.hashCode(this.manualMask);
         result = result * 31 + Boolean.hashCode(this.centeringPending);
         result = result * 31 + (this.screenRollInput == null ? 0 : this.screenRollInput.hashCode());
         result = result * 31 + Boolean.hashCode(this.firstPerson);
         return result * 31 + Boolean.hashCode(this.inversionRequested);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FixedWingPilotIntentClientStream.View var2)) {
            return false;
         } else if (this.controlEpoch != var2.controlEpoch) {
            return false;
         } else if (this.acceptedSequence != var2.acceptedSequence) {
            return false;
         } else if (this.serverTick != var2.serverTick) {
            return false;
         } else if (Double.compare(this.directionX, var2.directionX) != 0) {
            return false;
         } else if (Double.compare(this.directionY, var2.directionY) != 0) {
            return false;
         } else if (Double.compare(this.directionZ, var2.directionZ) != 0) {
            return false;
         } else if (this.manualMask != var2.manualMask) {
            return false;
         } else if (this.centeringPending != var2.centeringPending) {
            return false;
         } else if (!Intrinsics.areEqual(this.screenRollInput, var2.screenRollInput)) {
            return false;
         } else {
            return this.firstPerson != var2.firstPerson ? false : this.inversionRequested == var2.inversionRequested;
         }
      }

      @JvmOverloads
      public View(
         long controlEpoch,
         long acceptedSequence,
         long serverTick,
         double directionX,
         double directionY,
         double directionZ,
         int manualMask,
         boolean centeringPending,
         @Nullable Float screenRollInput,
         boolean firstPerson
      ) {
         this(
            controlEpoch,
            acceptedSequence,
            serverTick,
            directionX,
            directionY,
            directionZ,
            manualMask,
            centeringPending,
            screenRollInput,
            firstPerson,
            false,
            1024,
            null
         );
      }

      @JvmOverloads
      public View(
         long controlEpoch,
         long acceptedSequence,
         long serverTick,
         double directionX,
         double directionY,
         double directionZ,
         int manualMask,
         boolean centeringPending,
         @Nullable Float screenRollInput
      ) {
         this(
            controlEpoch,
            acceptedSequence,
            serverTick,
            directionX,
            directionY,
            directionZ,
            manualMask,
            centeringPending,
            screenRollInput,
            false,
            false,
            1536,
            null
         );
      }

      @JvmOverloads
      public View(
         long controlEpoch,
         long acceptedSequence,
         long serverTick,
         double directionX,
         double directionY,
         double directionZ,
         int manualMask,
         boolean centeringPending
      ) {
         this(controlEpoch, acceptedSequence, serverTick, directionX, directionY, directionZ, manualMask, centeringPending, null, false, false, 1792, null);
      }
   }
}
