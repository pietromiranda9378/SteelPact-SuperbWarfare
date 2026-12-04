package com.atsuishio.superbwarfare.api.vehicle.render;

import org.jetbrains.annotations.NotNull;

public final class FarVehicleObservationCadence {
   @NotNull
   public static final FarVehicleObservationCadence INSTANCE = new FarVehicleObservationCadence();

   private FarVehicleObservationCadence() {
   }

   public final boolean observesAt(long terrainTick) {
      return terrainTick % 10L == 0L;
   }

   public final boolean needsVisibilityBeforeTick(long terrainTick, boolean publishing, boolean subscribed) {
      return this.observesAt(terrainTick + 1L) || publishing && subscribed;
   }
}
