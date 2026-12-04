package com.atsuishio.superbwarfare.network;

import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AimPresentationTraceSample {
   @NotNull
   private final String stage;
   private final int entityId;
   private final int clientTick;
   private final int partialBits;
   private final int channel;
   private final int seatIndex;
   private final int weaponIndex;
   private final int sequence;
   private final int upperSequence;
   private final long serverTick;
   private final double sourceServerTick;
   private final int epoch;
   @NotNull
   private final String reason;
   private final boolean cacheHit;
   private final boolean direct;
   private final boolean continuity;
   private final boolean tailHeld;
   private final float alpha;
   private final boolean axesValid;
   private final float actualYaw;
   private final float actualPitch;
   private final float presentedYaw;
   private final float presentedPitch;

   public AimPresentationTraceSample(
      @NotNull String stage,
      int entityId,
      int clientTick,
      int partialBits,
      int channel,
      int seatIndex,
      int weaponIndex,
      int sequence,
      int upperSequence,
      long serverTick,
      double sourceServerTick,
      int epoch,
      @NotNull String reason,
      boolean cacheHit,
      boolean direct,
      boolean continuity,
      boolean tailHeld,
      float alpha,
      boolean axesValid,
      float actualYaw,
      float actualPitch,
      float presentedYaw,
      float presentedPitch
   ) {
      Intrinsics.checkNotNullParameter(stage, "stage");
      Intrinsics.checkNotNullParameter(reason, "reason");
      super();
      this.stage = stage;
      this.entityId = entityId;
      this.clientTick = clientTick;
      this.partialBits = partialBits;
      this.channel = channel;
      this.seatIndex = seatIndex;
      this.weaponIndex = weaponIndex;
      this.sequence = sequence;
      this.upperSequence = upperSequence;
      this.serverTick = serverTick;
      this.sourceServerTick = sourceServerTick;
      this.epoch = epoch;
      this.reason = reason;
      this.cacheHit = cacheHit;
      this.direct = direct;
      this.continuity = continuity;
      this.tailHeld = tailHeld;
      this.alpha = alpha;
      this.axesValid = axesValid;
      this.actualYaw = actualYaw;
      this.actualPitch = actualPitch;
      this.presentedYaw = presentedYaw;
      this.presentedPitch = presentedPitch;
   }

   @NotNull
   public final String getStage() {
      return this.stage;
   }

   public final int getEntityId() {
      return this.entityId;
   }

   public final int getClientTick() {
      return this.clientTick;
   }

   public final int getPartialBits() {
      return this.partialBits;
   }

   public final int getChannel() {
      return this.channel;
   }

   public final int getSeatIndex() {
      return this.seatIndex;
   }

   public final int getWeaponIndex() {
      return this.weaponIndex;
   }

   public final int getSequence() {
      return this.sequence;
   }

   public final int getUpperSequence() {
      return this.upperSequence;
   }

   public final long getServerTick() {
      return this.serverTick;
   }

   public final double getSourceServerTick() {
      return this.sourceServerTick;
   }

   public final int getEpoch() {
      return this.epoch;
   }

   @NotNull
   public final String getReason() {
      return this.reason;
   }

   public final boolean getCacheHit() {
      return this.cacheHit;
   }

   public final boolean getDirect() {
      return this.direct;
   }

   public final boolean getContinuity() {
      return this.continuity;
   }

   public final boolean getTailHeld() {
      return this.tailHeld;
   }

   public final float getAlpha() {
      return this.alpha;
   }

   public final boolean getAxesValid() {
      return this.axesValid;
   }

   public final float getActualYaw() {
      return this.actualYaw;
   }

   public final float getActualPitch() {
      return this.actualPitch;
   }

   public final float getPresentedYaw() {
      return this.presentedYaw;
   }

   public final float getPresentedPitch() {
      return this.presentedPitch;
   }

   @NotNull
   public final String component1() {
      return this.stage;
   }

   public final int component2() {
      return this.entityId;
   }

   public final int component3() {
      return this.clientTick;
   }

   public final int component4() {
      return this.partialBits;
   }

   public final int component5() {
      return this.channel;
   }

   public final int component6() {
      return this.seatIndex;
   }

   public final int component7() {
      return this.weaponIndex;
   }

   public final int component8() {
      return this.sequence;
   }

   public final int component9() {
      return this.upperSequence;
   }

   public final long component10() {
      return this.serverTick;
   }

   public final double component11() {
      return this.sourceServerTick;
   }

   public final int component12() {
      return this.epoch;
   }

   @NotNull
   public final String component13() {
      return this.reason;
   }

   public final boolean component14() {
      return this.cacheHit;
   }

   public final boolean component15() {
      return this.direct;
   }

   public final boolean component16() {
      return this.continuity;
   }

   public final boolean component17() {
      return this.tailHeld;
   }

   public final float component18() {
      return this.alpha;
   }

   public final boolean component19() {
      return this.axesValid;
   }

   public final float component20() {
      return this.actualYaw;
   }

   public final float component21() {
      return this.actualPitch;
   }

   public final float component22() {
      return this.presentedYaw;
   }

   public final float component23() {
      return this.presentedPitch;
   }

   @NotNull
   public final AimPresentationTraceSample copy(
      @NotNull String stage,
      int entityId,
      int clientTick,
      int partialBits,
      int channel,
      int seatIndex,
      int weaponIndex,
      int sequence,
      int upperSequence,
      long serverTick,
      double sourceServerTick,
      int epoch,
      @NotNull String reason,
      boolean cacheHit,
      boolean direct,
      boolean continuity,
      boolean tailHeld,
      float alpha,
      boolean axesValid,
      float actualYaw,
      float actualPitch,
      float presentedYaw,
      float presentedPitch
   ) {
      Intrinsics.checkNotNullParameter(stage, "stage");
      Intrinsics.checkNotNullParameter(reason, "reason");
      return new AimPresentationTraceSample(
         stage,
         entityId,
         clientTick,
         partialBits,
         channel,
         seatIndex,
         weaponIndex,
         sequence,
         upperSequence,
         serverTick,
         sourceServerTick,
         epoch,
         reason,
         cacheHit,
         direct,
         continuity,
         tailHeld,
         alpha,
         axesValid,
         actualYaw,
         actualPitch,
         presentedYaw,
         presentedPitch
      );
   }

   // $VF: synthetic method
   public static AimPresentationTraceSample copy$default(
      AimPresentationTraceSample var0,
      String var1,
      int var2,
      int var3,
      int var4,
      int var5,
      int var6,
      int var7,
      int var8,
      int var9,
      long var10,
      double var12,
      int var14,
      String var15,
      boolean var16,
      boolean var17,
      boolean var18,
      boolean var19,
      float var20,
      boolean var21,
      float var22,
      float var23,
      float var24,
      float var25,
      int var26,
      Object var27
   ) {
      if ((var26 & 1) != 0) {
         var1 = var0.stage;
      }

      if ((var26 & 2) != 0) {
         var2 = var0.entityId;
      }

      if ((var26 & 4) != 0) {
         var3 = var0.clientTick;
      }

      if ((var26 & 8) != 0) {
         var4 = var0.partialBits;
      }

      if ((var26 & 16) != 0) {
         var5 = var0.channel;
      }

      if ((var26 & 32) != 0) {
         var6 = var0.seatIndex;
      }

      if ((var26 & 64) != 0) {
         var7 = var0.weaponIndex;
      }

      if ((var26 & 128) != 0) {
         var8 = var0.sequence;
      }

      if ((var26 & 256) != 0) {
         var9 = var0.upperSequence;
      }

      if ((var26 & 512) != 0) {
         var10 = var0.serverTick;
      }

      if ((var26 & 1024) != 0) {
         var12 = var0.sourceServerTick;
      }

      if ((var26 & 2048) != 0) {
         var14 = var0.epoch;
      }

      if ((var26 & 4096) != 0) {
         var15 = var0.reason;
      }

      if ((var26 & 8192) != 0) {
         var16 = var0.cacheHit;
      }

      if ((var26 & 16384) != 0) {
         var17 = var0.direct;
      }

      if ((var26 & 32768) != 0) {
         var18 = var0.continuity;
      }

      if ((var26 & 65536) != 0) {
         var19 = var0.tailHeld;
      }

      if ((var26 & 131072) != 0) {
         var20 = var0.alpha;
      }

      if ((var26 & 262144) != 0) {
         var21 = var0.axesValid;
      }

      if ((var26 & 524288) != 0) {
         var22 = var0.actualYaw;
      }

      if ((var26 & 1048576) != 0) {
         var23 = var0.actualPitch;
      }

      if ((var26 & 2097152) != 0) {
         var24 = var0.presentedYaw;
      }

      if ((var26 & 4194304) != 0) {
         var25 = var0.presentedPitch;
      }

      return var0.copy(
         var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var12, var14, var15, var16, var17, var18, var19, var20, var21, var22, var23, var24, var25
      );
   }

   @NotNull
   @Override
   public String toString() {
      return "AimPresentationTraceSample(stage="
         + this.stage
         + ", entityId="
         + this.entityId
         + ", clientTick="
         + this.clientTick
         + ", partialBits="
         + this.partialBits
         + ", channel="
         + this.channel
         + ", seatIndex="
         + this.seatIndex
         + ", weaponIndex="
         + this.weaponIndex
         + ", sequence="
         + this.sequence
         + ", upperSequence="
         + this.upperSequence
         + ", serverTick="
         + this.serverTick
         + ", sourceServerTick="
         + this.sourceServerTick
         + ", epoch="
         + this.epoch
         + ", reason="
         + this.reason
         + ", cacheHit="
         + this.cacheHit
         + ", direct="
         + this.direct
         + ", continuity="
         + this.continuity
         + ", tailHeld="
         + this.tailHeld
         + ", alpha="
         + this.alpha
         + ", axesValid="
         + this.axesValid
         + ", actualYaw="
         + this.actualYaw
         + ", actualPitch="
         + this.actualPitch
         + ", presentedYaw="
         + this.presentedYaw
         + ", presentedPitch="
         + this.presentedPitch
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.stage.hashCode();
      result = result * 31 + Integer.hashCode(this.entityId);
      result = result * 31 + Integer.hashCode(this.clientTick);
      result = result * 31 + Integer.hashCode(this.partialBits);
      result = result * 31 + Integer.hashCode(this.channel);
      result = result * 31 + Integer.hashCode(this.seatIndex);
      result = result * 31 + Integer.hashCode(this.weaponIndex);
      result = result * 31 + Integer.hashCode(this.sequence);
      result = result * 31 + Integer.hashCode(this.upperSequence);
      result = result * 31 + Long.hashCode(this.serverTick);
      result = result * 31 + Double.hashCode(this.sourceServerTick);
      result = result * 31 + Integer.hashCode(this.epoch);
      result = result * 31 + this.reason.hashCode();
      result = result * 31 + Boolean.hashCode(this.cacheHit);
      result = result * 31 + Boolean.hashCode(this.direct);
      result = result * 31 + Boolean.hashCode(this.continuity);
      result = result * 31 + Boolean.hashCode(this.tailHeld);
      result = result * 31 + Float.hashCode(this.alpha);
      result = result * 31 + Boolean.hashCode(this.axesValid);
      result = result * 31 + Float.hashCode(this.actualYaw);
      result = result * 31 + Float.hashCode(this.actualPitch);
      result = result * 31 + Float.hashCode(this.presentedYaw);
      return result * 31 + Float.hashCode(this.presentedPitch);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AimPresentationTraceSample var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.stage, var2.stage)) {
         return false;
      } else if (this.entityId != var2.entityId) {
         return false;
      } else if (this.clientTick != var2.clientTick) {
         return false;
      } else if (this.partialBits != var2.partialBits) {
         return false;
      } else if (this.channel != var2.channel) {
         return false;
      } else if (this.seatIndex != var2.seatIndex) {
         return false;
      } else if (this.weaponIndex != var2.weaponIndex) {
         return false;
      } else if (this.sequence != var2.sequence) {
         return false;
      } else if (this.upperSequence != var2.upperSequence) {
         return false;
      } else if (this.serverTick != var2.serverTick) {
         return false;
      } else if (Double.compare(this.sourceServerTick, var2.sourceServerTick) != 0) {
         return false;
      } else if (this.epoch != var2.epoch) {
         return false;
      } else if (!Intrinsics.areEqual(this.reason, var2.reason)) {
         return false;
      } else if (this.cacheHit != var2.cacheHit) {
         return false;
      } else if (this.direct != var2.direct) {
         return false;
      } else if (this.continuity != var2.continuity) {
         return false;
      } else if (this.tailHeld != var2.tailHeld) {
         return false;
      } else if (Float.compare(this.alpha, var2.alpha) != 0) {
         return false;
      } else if (this.axesValid != var2.axesValid) {
         return false;
      } else if (Float.compare(this.actualYaw, var2.actualYaw) != 0) {
         return false;
      } else if (Float.compare(this.actualPitch, var2.actualPitch) != 0) {
         return false;
      } else {
         return Float.compare(this.presentedYaw, var2.presentedYaw) != 0 ? false : Float.compare(this.presentedPitch, var2.presentedPitch) == 0;
      }
   }
}
