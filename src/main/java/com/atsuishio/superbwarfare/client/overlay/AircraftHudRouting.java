package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftHudRouting {
   @NotNull
   public static final AircraftHudRouting INSTANCE = new AircraftHudRouting();

   private AircraftHudRouting() {
   }

   public final boolean isAircraft(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return this.isAircraft(vehicle.isFixedWingFlightVehicle(), vehicle.getVehicleType());
   }

   public final boolean isAircraft(boolean fixedWing, @Nullable VehicleType type) {
      return fixedWing || type == VehicleType.AIRPLANE || type == VehicleType.HELICOPTER;
   }

   public final boolean legacyFlightHud(boolean aircraft, boolean firstPerson) {
      return !aircraft || firstPerson;
   }
}
