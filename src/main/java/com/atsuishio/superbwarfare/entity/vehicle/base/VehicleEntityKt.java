package com.atsuishio.superbwarfare.entity.vehicle.base;

import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public final class VehicleEntityKt {
   @NotNull
   public static final IllegalArgumentException unknownVehicleWeapon(@NotNull String vehicle, @NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      return new IllegalArgumentException("Vehicle " + vehicle + " has no weapon named '" + weaponName + "'");
   }
}
