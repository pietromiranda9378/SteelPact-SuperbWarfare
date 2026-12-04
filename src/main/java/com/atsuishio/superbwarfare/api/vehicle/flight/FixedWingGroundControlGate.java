package com.atsuishio.superbwarfare.api.vehicle.flight;

import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;

public final class FixedWingGroundControlGate {
   @NotNull
   private final FixedWingHandlingProfile handling;
   private final double rotationReferenceSpeedMps;
   private double rollAuthority;
   private boolean groundYaw;
   private boolean initialized;
   private int airborneTicks;
   private boolean rollEnabled;

   public FixedWingGroundControlGate(@NotNull FixedWingHandlingProfile handling) {
      Intrinsics.checkNotNullParameter(handling, "handling");
      super();
      this.handling = handling;
      this.rotationReferenceSpeedMps = this.handling.getLiftReferenceSpeedMps()
         / Math.sqrt(
            RangesKt.coerceAtMost(Math.min(18.0, this.handling.getPitchProtectionAngleDegrees()) * this.handling.getNormalizedLiftSlopePerDegree(), 1.0)
         );
   }

   public final double getRotationReferenceSpeedMps() {
      return this.rotationReferenceSpeedMps;
   }

   public final double getRollAuthority() {
      return this.rollAuthority;
   }

   public final boolean getGroundYaw() {
      return this.groundYaw;
   }

   public final void reset() {
      this.initialized = false;
      this.airborneTicks = 0;
      this.rollEnabled = false;
      this.rollAuthority = 0.0;
      this.groundYaw = false;
   }

   public final void update(boolean grounded, double forwardSpeedMps, double densityRatio) {
      if (Double.isInfinite(forwardSpeedMps)
         || Double.isNaN(forwardSpeedMps)
         || Double.isInfinite(densityRatio)
         || Double.isNaN(densityRatio)
         || !(densityRatio > 0.0)) {
         String var7 = "Failed requirement.";
         throw new IllegalArgumentException(var7.toString());
      } else {
         if (!this.initialized) {
            this.groundYaw = grounded;
            this.rollAuthority = grounded ? 0.0 : 1.0;
            this.initialized = true;
         }

         if (grounded) {
            this.groundYaw = true;
            this.airborneTicks = 0;
         } else if (this.groundYaw) {
            this.airborneTicks = Math.min(this.airborneTicks + 1, 3);
            if (this.airborneTicks == 3) {
               this.groundYaw = false;
            }
         }

         double ratio = Math.max(0.0, forwardSpeedMps) * Math.sqrt(densityRatio) / this.rotationReferenceSpeedMps;
         if (ratio >= 0.9) {
            this.rollEnabled = true;
         } else if (ratio <= 0.85) {
            this.rollEnabled = false;
         }

         double t = RangesKt.coerceIn((ratio - 0.85) / 0.15, 0.0, 1.0);
         double target = !this.groundYaw ? 1.0 : (this.rollEnabled ? t * t * (3.0 - 2.0 * t) : 0.0);
         this.rollAuthority = this.rollAuthority + RangesKt.coerceIn(target - this.rollAuthority, -0.2, 0.2);
      }
   }
}
