package com.atsuishio.superbwarfare.api.vehicle.weapon;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface VehicleWeaponCadencePolicy {
   @Nullable
   Integer eventRpm(@NotNull VehicleWeaponCadenceInput var1);
}
