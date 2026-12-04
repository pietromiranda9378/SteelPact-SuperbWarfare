package com.atsuishio.superbwarfare.api.vehicle.flight;

import kotlin.jvm.JvmStatic;
import org.jetbrains.annotations.NotNull;

public final class HelicopterPilotInputPolicy {
   @NotNull
   public static final HelicopterPilotInputPolicy INSTANCE = new HelicopterPilotInputPolicy();

   private HelicopterPilotInputPolicy() {
   }

   @JvmStatic
   public static final boolean weaponCapturesFlightMouse(boolean rotorCoupled, boolean weaponLookAim) {
      return !rotorCoupled && weaponLookAim;
   }

   @JvmStatic
   public static final boolean bodyJoystickCamera(boolean helicopter, boolean pilot, boolean joystick, boolean zoom) {
      return helicopter && pilot && joystick && !zoom;
   }
}
