package com.atsuishio.superbwarfare.api.vehicle.flight;


public interface FixedWingSurfaceInput {
   double getElevatorCommand();

   double getAileronCommand();

   double getRudderCommand();

   double getGroundRollAuthority();

   boolean getGroundYaw();
}
