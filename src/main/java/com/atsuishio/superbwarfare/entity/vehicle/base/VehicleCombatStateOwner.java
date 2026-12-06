package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.network.VehicleHelicopterAtgmCameraRayState;
import java.util.LinkedHashMap;
import org.jetbrains.annotations.NotNull;

public final class VehicleCombatStateOwner {
   @NotNull
   private final LinkedHashMap<HelicopterAtgmCameraRayKey, VehicleHelicopterAtgmCameraRayState> acceptedHelicopterAtgmCameraRays = new LinkedHashMap<>();
   @NotNull
   private final VehicleCollisionBoxes collisionBoxes = new VehicleCollisionBoxes();

   @NotNull
   public final LinkedHashMap<HelicopterAtgmCameraRayKey, VehicleHelicopterAtgmCameraRayState> getAcceptedHelicopterAtgmCameraRays() {
      return this.acceptedHelicopterAtgmCameraRays;
   }

   @NotNull
   public final VehicleCollisionBoxes getCollisionBoxes() {
      return this.collisionBoxes;
   }
}
