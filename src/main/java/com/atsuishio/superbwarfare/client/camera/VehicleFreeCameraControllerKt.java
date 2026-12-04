package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import org.jetbrains.annotations.Nullable;

public final class VehicleFreeCameraControllerKt {
   public static final boolean aircraftBodyReturn(@Nullable VehicleType type) {
      return type == VehicleType.AIRPLANE || type == VehicleType.HELICOPTER;
   }
}
