package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public final class VehicleTargetSnapshot {
   @NotNull
   private final VehicleEntity target;
   private final double range;
   @NotNull
   private final Vec3 tracePosition;
   @NotNull
   private final Vec3 traceDirection;
   @NotNull
   private final VehicleTargetTraceSource traceSource;

   public VehicleTargetSnapshot(
      @NotNull VehicleEntity target, double range, @NotNull Vec3 tracePosition, @NotNull Vec3 traceDirection, @NotNull VehicleTargetTraceSource traceSource
   ) {
      super();
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(tracePosition, "tracePosition");
      Intrinsics.checkNotNullParameter(traceDirection, "traceDirection");
      Intrinsics.checkNotNullParameter(traceSource, "traceSource");
      this.target = target;
      this.range = range;
      this.tracePosition = tracePosition;
      this.traceDirection = traceDirection;
      this.traceSource = traceSource;
   }

   @NotNull
   public final VehicleEntity getTarget() {
      return this.target;
   }

   public final double getRange() {
      return this.range;
   }

   @NotNull
   public final Vec3 getTracePosition() {
      return this.tracePosition;
   }

   @NotNull
   public final Vec3 getTraceDirection() {
      return this.traceDirection;
   }

   @NotNull
   public final VehicleTargetTraceSource getTraceSource() {
      return this.traceSource;
   }

   @NotNull
   public final VehicleEntity component1() {
      return this.target;
   }

   public final double component2() {
      return this.range;
   }

   @NotNull
   public final Vec3 component3() {
      return this.tracePosition;
   }

   @NotNull
   public final Vec3 component4() {
      return this.traceDirection;
   }

   @NotNull
   public final VehicleTargetTraceSource component5() {
      return this.traceSource;
   }

   @NotNull
   public final VehicleTargetSnapshot copy(
      @NotNull VehicleEntity target, double range, @NotNull Vec3 tracePosition, @NotNull Vec3 traceDirection, @NotNull VehicleTargetTraceSource traceSource
   ) {
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(tracePosition, "tracePosition");
      Intrinsics.checkNotNullParameter(traceDirection, "traceDirection");
      Intrinsics.checkNotNullParameter(traceSource, "traceSource");
      return new VehicleTargetSnapshot(target, range, tracePosition, traceDirection, traceSource);
   }

   // $VF: synthetic method
   public static VehicleTargetSnapshot copy$default(
      VehicleTargetSnapshot var0, VehicleEntity var1, double var2, Vec3 var4, Vec3 var5, VehicleTargetTraceSource var6, int var7, Object var8
   ) {
      if ((var7 & 1) != 0) {
         var1 = var0.target;
      }

      if ((var7 & 2) != 0) {
         var2 = var0.range;
      }

      if ((var7 & 4) != 0) {
         var4 = var0.tracePosition;
      }

      if ((var7 & 8) != 0) {
         var5 = var0.traceDirection;
      }

      if ((var7 & 16) != 0) {
         var6 = var0.traceSource;
      }

      return var0.copy(var1, var2, var4, var5, var6);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleTargetSnapshot(target="
         + this.target
         + ", range="
         + this.range
         + ", tracePosition="
         + this.tracePosition
         + ", traceDirection="
         + this.traceDirection
         + ", traceSource="
         + this.traceSource
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.target.hashCode();
      result = result * 31 + Double.hashCode(this.range);
      result = result * 31 + this.tracePosition.hashCode();
      result = result * 31 + this.traceDirection.hashCode();
      return result * 31 + this.traceSource.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleTargetSnapshot var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.target, var2.target)) {
         return false;
      } else if (Double.compare(this.range, var2.range) != 0) {
         return false;
      } else if (!Intrinsics.areEqual(this.tracePosition, var2.tracePosition)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.traceDirection, var2.traceDirection) ? false : this.traceSource == var2.traceSource;
      }
   }
}
