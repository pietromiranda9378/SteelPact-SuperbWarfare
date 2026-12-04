package com.atsuishio.superbwarfare.entity.vehicle.base;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class PendingVehiclePoseAbsolute {
   @NotNull
   private final Vec3 target;
   private final float wireYaw;
   private final int afterSequence;
   private final boolean hardDiscontinuity;

   public PendingVehiclePoseAbsolute(@NotNull Vec3 target, float wireYaw, int afterSequence, boolean hardDiscontinuity) {
      super();
      Intrinsics.checkNotNullParameter(target, "target");
      this.target = target;
      this.wireYaw = wireYaw;
      this.afterSequence = afterSequence;
      this.hardDiscontinuity = hardDiscontinuity;
   }

   @NotNull
   public final Vec3 getTarget() {
      return this.target;
   }

   public final float getWireYaw() {
      return this.wireYaw;
   }

   public final int getAfterSequence() {
      return this.afterSequence;
   }

   public final boolean getHardDiscontinuity() {
      return this.hardDiscontinuity;
   }

   @NotNull
   public final Vec3 component1() {
      return this.target;
   }

   public final float component2() {
      return this.wireYaw;
   }

   public final int component3() {
      return this.afterSequence;
   }

   public final boolean component4() {
      return this.hardDiscontinuity;
   }

   @NotNull
   public final PendingVehiclePoseAbsolute copy(@NotNull Vec3 target, float wireYaw, int afterSequence, boolean hardDiscontinuity) {
      Intrinsics.checkNotNullParameter(target, "target");
      return new PendingVehiclePoseAbsolute(target, wireYaw, afterSequence, hardDiscontinuity);
   }

   // $VF: synthetic method
   public static PendingVehiclePoseAbsolute copy$default(PendingVehiclePoseAbsolute var0, Vec3 var1, float var2, int var3, boolean var4, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.target;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.wireYaw;
      }

      if ((var5 & 4) != 0) {
         var3 = var0.afterSequence;
      }

      if ((var5 & 8) != 0) {
         var4 = var0.hardDiscontinuity;
      }

      return var0.copy(var1, var2, var3, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "PendingVehiclePoseAbsolute(target="
         + this.target
         + ", wireYaw="
         + this.wireYaw
         + ", afterSequence="
         + this.afterSequence
         + ", hardDiscontinuity="
         + this.hardDiscontinuity
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.target.hashCode();
      result = result * 31 + Float.hashCode(this.wireYaw);
      result = result * 31 + Integer.hashCode(this.afterSequence);
      return result * 31 + Boolean.hashCode(this.hardDiscontinuity);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PendingVehiclePoseAbsolute var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.target, var2.target)) {
         return false;
      } else if (Float.compare(this.wireYaw, var2.wireYaw) != 0) {
         return false;
      } else {
         return this.afterSequence != var2.afterSequence ? false : this.hardDiscontinuity == var2.hardDiscontinuity;
      }
   }
}
