package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData
import com.atsuishio.superbwarfare.diagnostics.EliteVehicleDiagnostics

internal class VehicleTickPipeline(vehicle: VehicleEntity) {
   private final val vehicle: VehicleEntity

   init {
      this.vehicle = vehicle
   }

   public fun beforeVanillaLifecycle(): DefaultVehicleData {
      return this.vehicle.tickPipelineBeforeVanillaLifecycle$superbwarfare()
   }

   public fun afterVanillaLifecycle(computed: DefaultVehicleData) {
      this.vehicle.tickPipelineLifecycleAfterVanilla$superbwarfare(computed)
      this.vehicle.tickPipelineTravel$superbwarfare()
      this.vehicle.tickPipelineControlBeforeMovement$superbwarfare(computed)
      this.vehicle.tickPipelineMovement$superbwarfare()
      this.vehicle.tickPipelinePostMovement$superbwarfare(computed)
      this.vehicle.tickPipelinePoseDamageAndChunk$superbwarfare(computed)
      this.vehicle.tickPipelineAimAndWeapons$superbwarfare()
      this.vehicle.tickPipelineRecoil$superbwarfare()
      EliteVehicleDiagnostics.vehicle(this.vehicle)
   }
}
