package com.atsuishio.superbwarfare.entity.vehicle.base;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class VehicleKinematicStateOwner {
   @NotNull
   private Vec3 lastRequestedMovement;
   @NotNull
   private Vec3 lastResolvedMovement;
   private double lastCollisionStepCandidateDeltaY;
   private double lastCollisionStepAppliedDeltaY;

   public VehicleKinematicStateOwner() {
      Vec3 var10001 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      this.lastRequestedMovement = var10001;
      var10001 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      this.lastResolvedMovement = var10001;
   }

   @NotNull
   public final Vec3 getLastRequestedMovement() {
      return this.lastRequestedMovement;
   }

   public final void setLastRequestedMovement(@NotNull Vec3 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.lastRequestedMovement = <set-?>;
   }

   @NotNull
   public final Vec3 getLastResolvedMovement() {
      return this.lastResolvedMovement;
   }

   public final void setLastResolvedMovement(@NotNull Vec3 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.lastResolvedMovement = <set-?>;
   }

   public final double getLastCollisionStepCandidateDeltaY() {
      return this.lastCollisionStepCandidateDeltaY;
   }

   public final void setLastCollisionStepCandidateDeltaY(double var1) {
      this.lastCollisionStepCandidateDeltaY = <set-?>;
   }

   public final double getLastCollisionStepAppliedDeltaY() {
      return this.lastCollisionStepAppliedDeltaY;
   }

   public final void setLastCollisionStepAppliedDeltaY(double var1) {
      this.lastCollisionStepAppliedDeltaY = <set-?>;
   }
}
