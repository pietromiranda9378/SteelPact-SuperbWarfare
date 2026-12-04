package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context

public class ResourceVehicleRenderer<T extends GeoVehicleEntity>(renderManager: Context) : VehicleRenderer(renderManager, VehicleModel()) {
   init {
      this.f_114477_ = 1.8F
   }
}
