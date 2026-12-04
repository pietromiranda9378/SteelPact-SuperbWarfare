package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import org.jetbrains.annotations.Nullable;

public final class VehiclePassengerCameraKt {
   public static final boolean transportPassengerView(@Nullable VehicleType type, int seatIndex, boolean armed) {
      return (type == VehicleType.TANK || type == VehicleType.APC) && seatIndex > 0 && !armed;
   }
}
