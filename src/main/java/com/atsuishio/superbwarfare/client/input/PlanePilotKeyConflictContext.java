package com.atsuishio.superbwarfare.client.input;

import org.jetbrains.annotations.NotNull;

public final class PlanePilotKeyConflictContext extends VehicleProfileKeyConflictContext {
   @NotNull
   public static final PlanePilotKeyConflictContext INSTANCE = new PlanePilotKeyConflictContext();

   private PlanePilotKeyConflictContext() {
      super(VehicleControlProfile.PLANE);
   }
}
