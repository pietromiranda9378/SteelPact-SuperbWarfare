package com.atsuishio.superbwarfare.client.input;

import org.jetbrains.annotations.NotNull;

public final class HelicopterPilotKeyConflictContext extends VehicleProfileKeyConflictContext {
   @NotNull
   public static final HelicopterPilotKeyConflictContext INSTANCE = new HelicopterPilotKeyConflictContext();

   private HelicopterPilotKeyConflictContext() {
      super(VehicleControlProfile.HELICOPTER);
   }
}
