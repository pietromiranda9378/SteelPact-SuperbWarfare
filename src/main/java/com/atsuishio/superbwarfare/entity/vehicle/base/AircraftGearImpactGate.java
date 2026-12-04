package com.atsuishio.superbwarfare.entity.vehicle.base;

import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.Nullable;

public final class AircraftGearImpactGate {
   private final double minimumImpactSpeedBlocksPerTick;
   @Nullable
   private Long previousTick;
   @Nullable
   private Long lastImpactTick;
   private int clearTicks;
   private boolean armed;

   public AircraftGearImpactGate(double minimumImpactSpeedBlocksPerTick) {
      this.minimumImpactSpeedBlocksPerTick = minimumImpactSpeedBlocksPerTick;
   }

   // $VF: synthetic method
   public AircraftGearImpactGate(double var1, int var3, DefaultConstructorMarker var4) {
      if ((var3 & 1) != 0) {
         var1 = 0.01;
      }

      this(var1);
   }

   public final double sample(long tick, boolean complete, boolean gearGroundContact, double speedBlocksPerTick) {
      Long previous = this.previousTick;
      if (previous != null && tick <= previous) {
         return 0.0;
      } else {
         this.previousTick = tick;
         if (previous != null && tick != previous + 1L) {
            this.armed = false;
            this.clearTicks = 0;
         }

         if (!complete || Double.isInfinite(speedBlocksPerTick) || Double.isNaN(speedBlocksPerTick) || speedBlocksPerTick < 0.0) {
            this.armed = false;
            this.clearTicks = 0;
            return 0.0;
         } else if (!gearGroundContact) {
            this.clearTicks = RangesKt.coerceAtMost(this.clearTicks + 1, 2);
            if (this.clearTicks == 2) {
               this.armed = true;
            }

            return 0.0;
         } else {
            this.clearTicks = 0;
            Long previousImpact = this.lastImpactTick;
            boolean emit = this.armed && speedBlocksPerTick >= this.minimumImpactSpeedBlocksPerTick && (previousImpact == null || tick - previousImpact >= 8L);
            this.armed = false;
            if (!emit) {
               return 0.0;
            } else {
               this.lastImpactTick = tick;
               return speedBlocksPerTick;
            }
         }
      }
   }

   public AircraftGearImpactGate() {
      this(0.0, 1, null);
   }
}
