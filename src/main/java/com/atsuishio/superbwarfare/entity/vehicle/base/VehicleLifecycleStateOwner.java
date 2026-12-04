package com.atsuishio.superbwarfare.entity.vehicle.base;


public final class VehicleLifecycleStateOwner {
   private boolean wasEngineRunning;
   private boolean wasHornWorking;
   private boolean wasStuka;
   private boolean wasHeliCrash;
   private boolean wasVehicleSkip;
   private boolean wasFiring;

   public final boolean getWasEngineRunning() {
      return this.wasEngineRunning;
   }

   public final void setWasEngineRunning(boolean var1) {
      this.wasEngineRunning = value;
   }

   public final boolean getWasHornWorking() {
      return this.wasHornWorking;
   }

   public final void setWasHornWorking(boolean var1) {
      this.wasHornWorking = value;
   }

   public final boolean getWasStuka() {
      return this.wasStuka;
   }

   public final void setWasStuka(boolean var1) {
      this.wasStuka = value;
   }

   public final boolean getWasHeliCrash() {
      return this.wasHeliCrash;
   }

   public final void setWasHeliCrash(boolean var1) {
      this.wasHeliCrash = value;
   }

   public final boolean getWasVehicleSkip() {
      return this.wasVehicleSkip;
   }

   public final void setWasVehicleSkip(boolean var1) {
      this.wasVehicleSkip = value;
   }

   public final boolean getWasFiring() {
      return this.wasFiring;
   }

   public final void setWasFiring(boolean var1) {
      this.wasFiring = value;
   }
}
