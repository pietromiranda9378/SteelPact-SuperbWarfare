package com.atsuishio.superbwarfare.client.renderer.entity;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import org.jetbrains.annotations.NotNull;

public final class ResourceVehicleRenderer<T extends GeoVehicleEntity> extends VehicleRenderer<T> {
   public ResourceVehicleRenderer(@NotNull Context renderManager) {
      super(renderManager, new VehicleModel());
      Intrinsics.checkNotNullParameter(renderManager, "renderManager");
      super.shadowRadius = 1.8F;
   }
}
