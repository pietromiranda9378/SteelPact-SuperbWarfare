package com.atsuishio.superbwarfare.network;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ChassisTraceSample {
   private final int entityId;
   private final long serverTick;
   private final int sequence;
   private final double requestedMovementY;
   private final double resolvedMovementY;
   private final double collisionStepCandidateDeltaY;
   private final double collisionStepAppliedDeltaY;
   private final double anchorX;
   private final double anchorY;
   private final double anchorZ;
   private final float chassisYawDegrees;
   private final double groundBias;
   private final double collisionStepOffset;
   private final double collisionStepVelocity;
   private final double resolvedChassisWorldY;

   public ChassisTraceSample(
      int entityId,
      long serverTick,
      int sequence,
      double requestedMovementY,
      double resolvedMovementY,
      double collisionStepCandidateDeltaY,
      double collisionStepAppliedDeltaY,
      double anchorX,
      double anchorY,
      double anchorZ,
      float chassisYawDegrees,
      double groundBias,
      double collisionStepOffset,
      double collisionStepVelocity,
      double resolvedChassisWorldY
   ) {
      this.entityId = entityId;
      this.serverTick = serverTick;
      this.sequence = sequence;
      this.requestedMovementY = requestedMovementY;
      this.resolvedMovementY = resolvedMovementY;
      this.collisionStepCandidateDeltaY = collisionStepCandidateDeltaY;
      this.collisionStepAppliedDeltaY = collisionStepAppliedDeltaY;
      this.anchorX = anchorX;
      this.anchorY = anchorY;
      this.anchorZ = anchorZ;
      this.chassisYawDegrees = chassisYawDegrees;
      this.groundBias = groundBias;
      this.collisionStepOffset = collisionStepOffset;
      this.collisionStepVelocity = collisionStepVelocity;
      this.resolvedChassisWorldY = resolvedChassisWorldY;
   }

   public final int getEntityId() {
      return this.entityId;
   }

   public final long getServerTick() {
      return this.serverTick;
   }

   public final int getSequence() {
      return this.sequence;
   }

   public final double getRequestedMovementY() {
      return this.requestedMovementY;
   }

   public final double getResolvedMovementY() {
      return this.resolvedMovementY;
   }

   public final double getCollisionStepCandidateDeltaY() {
      return this.collisionStepCandidateDeltaY;
   }

   public final double getCollisionStepAppliedDeltaY() {
      return this.collisionStepAppliedDeltaY;
   }

   public final double getAnchorX() {
      return this.anchorX;
   }

   public final double getAnchorY() {
      return this.anchorY;
   }

   public final double getAnchorZ() {
      return this.anchorZ;
   }

   public final float getChassisYawDegrees() {
      return this.chassisYawDegrees;
   }

   public final double getGroundBias() {
      return this.groundBias;
   }

   public final double getCollisionStepOffset() {
      return this.collisionStepOffset;
   }

   public final double getCollisionStepVelocity() {
      return this.collisionStepVelocity;
   }

   public final double getResolvedChassisWorldY() {
      return this.resolvedChassisWorldY;
   }

   public final int component1() {
      return this.entityId;
   }

   public final long component2() {
      return this.serverTick;
   }

   public final int component3() {
      return this.sequence;
   }

   public final double component4() {
      return this.requestedMovementY;
   }

   public final double component5() {
      return this.resolvedMovementY;
   }

   public final double component6() {
      return this.collisionStepCandidateDeltaY;
   }

   public final double component7() {
      return this.collisionStepAppliedDeltaY;
   }

   public final double component8() {
      return this.anchorX;
   }

   public final double component9() {
      return this.anchorY;
   }

   public final double component10() {
      return this.anchorZ;
   }

   public final float component11() {
      return this.chassisYawDegrees;
   }

   public final double component12() {
      return this.groundBias;
   }

   public final double component13() {
      return this.collisionStepOffset;
   }

   public final double component14() {
      return this.collisionStepVelocity;
   }

   public final double component15() {
      return this.resolvedChassisWorldY;
   }

   @NotNull
   public final ChassisTraceSample copy(
      int entityId,
      long serverTick,
      int sequence,
      double requestedMovementY,
      double resolvedMovementY,
      double collisionStepCandidateDeltaY,
      double collisionStepAppliedDeltaY,
      double anchorX,
      double anchorY,
      double anchorZ,
      float chassisYawDegrees,
      double groundBias,
      double collisionStepOffset,
      double collisionStepVelocity,
      double resolvedChassisWorldY
   ) {
      return new ChassisTraceSample(
         entityId,
         serverTick,
         sequence,
         requestedMovementY,
         resolvedMovementY,
         collisionStepCandidateDeltaY,
         collisionStepAppliedDeltaY,
         anchorX,
         anchorY,
         anchorZ,
         chassisYawDegrees,
         groundBias,
         collisionStepOffset,
         collisionStepVelocity,
         resolvedChassisWorldY
      );
   }

   // $VF: synthetic method
   public static ChassisTraceSample copy$default(
      ChassisTraceSample var0,
      int var1,
      long var2,
      int var4,
      double var5,
      double var7,
      double var9,
      double var11,
      double var13,
      double var15,
      double var17,
      float var19,
      double var20,
      double var22,
      double var24,
      double var26,
      int var28,
      Object var29
   ) {
      if ((var28 & 1) != 0) {
         var1 = var0.entityId;
      }

      if ((var28 & 2) != 0) {
         var2 = var0.serverTick;
      }

      if ((var28 & 4) != 0) {
         var4 = var0.sequence;
      }

      if ((var28 & 8) != 0) {
         var5 = var0.requestedMovementY;
      }

      if ((var28 & 16) != 0) {
         var7 = var0.resolvedMovementY;
      }

      if ((var28 & 32) != 0) {
         var9 = var0.collisionStepCandidateDeltaY;
      }

      if ((var28 & 64) != 0) {
         var11 = var0.collisionStepAppliedDeltaY;
      }

      if ((var28 & 128) != 0) {
         var13 = var0.anchorX;
      }

      if ((var28 & 256) != 0) {
         var15 = var0.anchorY;
      }

      if ((var28 & 512) != 0) {
         var17 = var0.anchorZ;
      }

      if ((var28 & 1024) != 0) {
         var19 = var0.chassisYawDegrees;
      }

      if ((var28 & 2048) != 0) {
         var20 = var0.groundBias;
      }

      if ((var28 & 4096) != 0) {
         var22 = var0.collisionStepOffset;
      }

      if ((var28 & 8192) != 0) {
         var24 = var0.collisionStepVelocity;
      }

      if ((var28 & 16384) != 0) {
         var26 = var0.resolvedChassisWorldY;
      }

      return var0.copy(var1, var2, var4, var5, var7, var9, var11, var13, var15, var17, var19, var20, var22, var24, var26);
   }

   @NotNull
   @Override
   public String toString() {
      return "ChassisTraceSample(entityId="
         + this.entityId
         + ", serverTick="
         + this.serverTick
         + ", sequence="
         + this.sequence
         + ", requestedMovementY="
         + this.requestedMovementY
         + ", resolvedMovementY="
         + this.resolvedMovementY
         + ", collisionStepCandidateDeltaY="
         + this.collisionStepCandidateDeltaY
         + ", collisionStepAppliedDeltaY="
         + this.collisionStepAppliedDeltaY
         + ", anchorX="
         + this.anchorX
         + ", anchorY="
         + this.anchorY
         + ", anchorZ="
         + this.anchorZ
         + ", chassisYawDegrees="
         + this.chassisYawDegrees
         + ", groundBias="
         + this.groundBias
         + ", collisionStepOffset="
         + this.collisionStepOffset
         + ", collisionStepVelocity="
         + this.collisionStepVelocity
         + ", resolvedChassisWorldY="
         + this.resolvedChassisWorldY
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.entityId);
      result = result * 31 + Long.hashCode(this.serverTick);
      result = result * 31 + Integer.hashCode(this.sequence);
      result = result * 31 + Double.hashCode(this.requestedMovementY);
      result = result * 31 + Double.hashCode(this.resolvedMovementY);
      result = result * 31 + Double.hashCode(this.collisionStepCandidateDeltaY);
      result = result * 31 + Double.hashCode(this.collisionStepAppliedDeltaY);
      result = result * 31 + Double.hashCode(this.anchorX);
      result = result * 31 + Double.hashCode(this.anchorY);
      result = result * 31 + Double.hashCode(this.anchorZ);
      result = result * 31 + Float.hashCode(this.chassisYawDegrees);
      result = result * 31 + Double.hashCode(this.groundBias);
      result = result * 31 + Double.hashCode(this.collisionStepOffset);
      result = result * 31 + Double.hashCode(this.collisionStepVelocity);
      return result * 31 + Double.hashCode(this.resolvedChassisWorldY);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ChassisTraceSample var2)) {
         return false;
      } else if (this.entityId != var2.entityId) {
         return false;
      } else if (this.serverTick != var2.serverTick) {
         return false;
      } else if (this.sequence != var2.sequence) {
         return false;
      } else if (Double.compare(this.requestedMovementY, var2.requestedMovementY) != 0) {
         return false;
      } else if (Double.compare(this.resolvedMovementY, var2.resolvedMovementY) != 0) {
         return false;
      } else if (Double.compare(this.collisionStepCandidateDeltaY, var2.collisionStepCandidateDeltaY) != 0) {
         return false;
      } else if (Double.compare(this.collisionStepAppliedDeltaY, var2.collisionStepAppliedDeltaY) != 0) {
         return false;
      } else if (Double.compare(this.anchorX, var2.anchorX) != 0) {
         return false;
      } else if (Double.compare(this.anchorY, var2.anchorY) != 0) {
         return false;
      } else if (Double.compare(this.anchorZ, var2.anchorZ) != 0) {
         return false;
      } else if (Float.compare(this.chassisYawDegrees, var2.chassisYawDegrees) != 0) {
         return false;
      } else if (Double.compare(this.groundBias, var2.groundBias) != 0) {
         return false;
      } else if (Double.compare(this.collisionStepOffset, var2.collisionStepOffset) != 0) {
         return false;
      } else {
         return Double.compare(this.collisionStepVelocity, var2.collisionStepVelocity) != 0
            ? false
            : Double.compare(this.resolvedChassisWorldY, var2.resolvedChassisWorldY) == 0;
      }
   }
}
