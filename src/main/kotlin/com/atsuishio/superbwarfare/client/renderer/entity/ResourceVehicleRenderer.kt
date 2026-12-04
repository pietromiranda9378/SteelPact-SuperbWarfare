package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context

public class ResourceVehicleRenderer<T : GeoVehicleEntity>(renderManager: Context) : VehicleRenderer<T>(renderManager, VehicleModel()) {
   init {
      this.f_114477_ = 1.8F
   }
}
