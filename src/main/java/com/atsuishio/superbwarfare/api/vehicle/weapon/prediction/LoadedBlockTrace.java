package com.atsuishio.superbwarfare.api.vehicle.weapon.prediction;

import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class LoadedBlockTrace {
   @NotNull
   private final LoadedTraceEvent event;
   @Nullable
   private final BlockHitResult hit;
   private final double completedFraction;
   @NotNull
   private final Vec3 frontier;

   public LoadedBlockTrace(@NotNull LoadedTraceEvent event, @Nullable BlockHitResult hit, double completedFraction, @NotNull Vec3 frontier) {
      super();
      Intrinsics.checkNotNullParameter(event, "event");
      Intrinsics.checkNotNullParameter(frontier, "frontier");
      this.event = event;
      this.hit = hit;
      this.completedFraction = completedFraction;
      this.frontier = frontier;
   }

   // $VF: synthetic method
   public LoadedBlockTrace(LoadedTraceEvent var1, BlockHitResult var2, double var3, Vec3 var5, int var6, DefaultConstructorMarker var7) {
      if ((var6 & 2) != 0) {
         var2 = null;
      }

      if ((var6 & 4) != 0) {
         var3 = 1.0;
      }

      this(var1, var2, var3, var5);
   }

   @NotNull
   public final LoadedTraceEvent getEvent() {
      return this.event;
   }

   @Nullable
   public final BlockHitResult getHit() {
      return this.hit;
   }

   public final double getCompletedFraction() {
      return this.completedFraction;
   }

   @NotNull
   public final Vec3 getFrontier() {
      return this.frontier;
   }

   @NotNull
   public final LoadedTraceEvent component1() {
      return this.event;
   }

   @Nullable
   public final BlockHitResult component2() {
      return this.hit;
   }

   public final double component3() {
      return this.completedFraction;
   }

   @NotNull
   public final Vec3 component4() {
      return this.frontier;
   }

   @NotNull
   public final LoadedBlockTrace copy(@NotNull LoadedTraceEvent event, @Nullable BlockHitResult hit, double completedFraction, @NotNull Vec3 frontier) {
      Intrinsics.checkNotNullParameter(event, "event");
      Intrinsics.checkNotNullParameter(frontier, "frontier");
      return new LoadedBlockTrace(event, hit, completedFraction, frontier);
   }

   // $VF: synthetic method
   public static LoadedBlockTrace copy$default(LoadedBlockTrace var0, LoadedTraceEvent var1, BlockHitResult var2, double var3, Vec3 var5, int var6, Object var7) {
      if ((var6 & 1) != 0) {
         var1 = var0.event;
      }

      if ((var6 & 2) != 0) {
         var2 = var0.hit;
      }

      if ((var6 & 4) != 0) {
         var3 = var0.completedFraction;
      }

      if ((var6 & 8) != 0) {
         var5 = var0.frontier;
      }

      return var0.copy(var1, var2, var3, var5);
   }

   @NotNull
   @Override
   public String toString() {
      return "LoadedBlockTrace(event="
         + this.event
         + ", hit="
         + this.hit
         + ", completedFraction="
         + this.completedFraction
         + ", frontier="
         + this.frontier
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.event.hashCode();
      result = result * 31 + (this.hit == null ? 0 : this.hit.hashCode());
      result = result * 31 + Double.hashCode(this.completedFraction);
      return result * 31 + this.frontier.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof LoadedBlockTrace var2)) {
         return false;
      } else if (this.event != var2.event) {
         return false;
      } else if (!Intrinsics.areEqual(this.hit, var2.hit)) {
         return false;
      } else {
         return Double.compare(this.completedFraction, var2.completedFraction) != 0 ? false : Intrinsics.areEqual(this.frontier, var2.frontier);
      }
   }
}
