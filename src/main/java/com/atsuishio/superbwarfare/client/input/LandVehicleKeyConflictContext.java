package com.atsuishio.superbwarfare.client.input;

import org.jetbrains.annotations.NotNull;

public final class LandVehicleKeyConflictContext extends VehicleProfileKeyConflictContext {
   @NotNull
   public static final LandVehicleKeyConflictContext INSTANCE = new LandVehicleKeyConflictContext();

   private LandVehicleKeyConflictContext() {
      super(VehicleControlProfile.LAND);
   }
}
