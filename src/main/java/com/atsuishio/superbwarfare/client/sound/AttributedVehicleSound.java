package com.atsuishio.superbwarfare.client.sound;

import java.util.UUID;

public interface AttributedVehicleSound {
   UUID eliteSourceEntity();

   default String eliteWeapon() {
      return null;
   }

   default String eliteChannel() {
      return this.getClass().getSimpleName();
   }

   default UUID eliteCycle() {
      return null;
   }

   default int eliteReloadRevision() {
      return 0;
   }
}
