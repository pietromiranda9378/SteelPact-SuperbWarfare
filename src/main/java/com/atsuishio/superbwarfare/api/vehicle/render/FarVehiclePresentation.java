package com.atsuishio.superbwarfare.api.vehicle.render;

import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentation;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FarVehiclePresentation {
   @NotNull
   private final FarVehicleSnapshot snapshot;
   @NotNull
   private final VehicleChassisPresentation chassis;
   @Nullable
   private final FarFixedWingVisualState fixedWingControls;

   @JvmOverloads
   public FarVehiclePresentation(
      @NotNull FarVehicleSnapshot snapshot, @NotNull VehicleChassisPresentation chassis, @Nullable FarFixedWingVisualState fixedWingControls
   ) {
      super();
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      Intrinsics.checkNotNullParameter(chassis, "chassis");
      this.snapshot = snapshot;
      this.chassis = chassis;
      this.fixedWingControls = fixedWingControls;
   }

   // $VF: synthetic method
   public FarVehiclePresentation(
      FarVehicleSnapshot var1, VehicleChassisPresentation var2, FarFixedWingVisualState var3, int var4, DefaultConstructorMarker var5
   ) {
      if ((var4 & 4) != 0) {
         var3 = null;
      }

      this(var1, var2, var3);
   }

   @NotNull
   public final FarVehicleSnapshot getSnapshot() {
      return this.snapshot;
   }

   @NotNull
   public final VehicleChassisPresentation getChassis() {
      return this.chassis;
   }

   @Nullable
   public final FarFixedWingVisualState getFixedWingControls() {
      return this.fixedWingControls;
   }

   @NotNull
   public final FarVehicleSnapshot component1() {
      return this.snapshot;
   }

   @NotNull
   public final VehicleChassisPresentation component2() {
      return this.chassis;
   }

   @Nullable
   public final FarFixedWingVisualState component3() {
      return this.fixedWingControls;
   }

   @NotNull
   public final FarVehiclePresentation copy(
      @NotNull FarVehicleSnapshot snapshot, @NotNull VehicleChassisPresentation chassis, @Nullable FarFixedWingVisualState fixedWingControls
   ) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      Intrinsics.checkNotNullParameter(chassis, "chassis");
      return new FarVehiclePresentation(snapshot, chassis, fixedWingControls);
   }

   // $VF: synthetic method
   public static FarVehiclePresentation copy$default(
      FarVehiclePresentation var0, FarVehicleSnapshot var1, VehicleChassisPresentation var2, FarFixedWingVisualState var3, int var4, Object var5
   ) {
      if ((var4 & 1) != 0) {
         var1 = var0.snapshot;
      }

      if ((var4 & 2) != 0) {
         var2 = var0.chassis;
      }

      if ((var4 & 4) != 0) {
         var3 = var0.fixedWingControls;
      }

      return var0.copy(var1, var2, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "FarVehiclePresentation(snapshot=" + this.snapshot + ", chassis=" + this.chassis + ", fixedWingControls=" + this.fixedWingControls + ")";
   }

   @Override
   public int hashCode() {
      int result = this.snapshot.hashCode();
      result = result * 31 + this.chassis.hashCode();
      return result * 31 + (this.fixedWingControls == null ? 0 : this.fixedWingControls.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FarVehiclePresentation var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.snapshot, var2.snapshot)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.chassis, var2.chassis) ? false : Intrinsics.areEqual(this.fixedWingControls, var2.fixedWingControls);
      }
   }

   @JvmOverloads
   public FarVehiclePresentation(@NotNull FarVehicleSnapshot snapshot, @NotNull VehicleChassisPresentation chassis) {
      this(snapshot, chassis, null, 4, null);
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      Intrinsics.checkNotNullParameter(chassis, "chassis");
   }
}
