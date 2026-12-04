package com.atsuishio.superbwarfare.client.input;

import org.jetbrains.annotations.NotNull;

public final class DroneKeyConflictContext extends VehicleProfileKeyConflictContext {
   @NotNull
   public static final DroneKeyConflictContext INSTANCE = new DroneKeyConflictContext();

   private DroneKeyConflictContext() {
      super(VehicleControlProfile.DRONE);
   }
}
