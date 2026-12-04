package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData;
import com.atsuishio.superbwarfare.diagnostics.EliteVehicleDiagnostics;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public final class VehicleTickPipeline {
   @NotNull
   private final VehicleEntity vehicle;

   public VehicleTickPipeline(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      super();
      this.vehicle = vehicle;
   }

   @NotNull
   public final DefaultVehicleData beforeVanillaLifecycle() {
      return this.vehicle.tickPipelineBeforeVanillaLifecycle$superbwarfare();
   }

   public final void afterVanillaLifecycle(@NotNull DefaultVehicleData computed) {
      Intrinsics.checkNotNullParameter(computed, "computed");
      this.vehicle.tickPipelineLifecycleAfterVanilla$superbwarfare(computed);
      this.vehicle.tickPipelineTravel$superbwarfare();
      this.vehicle.tickPipelineControlBeforeMovement$superbwarfare(computed);
      this.vehicle.tickPipelineMovement$superbwarfare();
      this.vehicle.tickPipelinePostMovement$superbwarfare(computed);
      this.vehicle.tickPipelinePoseDamageAndChunk$superbwarfare(computed);
      this.vehicle.tickPipelineAimAndWeapons$superbwarfare();
      this.vehicle.tickPipelineRecoil$superbwarfare();
      EliteVehicleDiagnostics.vehicle(this.vehicle);
   }
}
