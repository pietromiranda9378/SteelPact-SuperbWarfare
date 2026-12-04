package com.atsuishio.superbwarfare.api.vehicle.flight;

import kotlin.jvm.internal.DefaultConstructorMarker;

public final class FixedWingExternalCommand implements FixedWingSurfaceInput {
   private final double elevatorCommand;
   private final double aileronCommand;
   private final double rudderCommand;
   private final double throttle;
   private final boolean afterburner;
   private final double groundRollAuthority;
   private final boolean groundYaw;

   public FixedWingExternalCommand(
      double elevatorCommand, double aileronCommand, double rudderCommand, double throttle, boolean afterburner, double groundRollAuthority, boolean groundYaw
   ) {
      this.elevatorCommand = elevatorCommand;
      this.aileronCommand = aileronCommand;
      this.rudderCommand = rudderCommand;
      this.throttle = throttle;
      this.afterburner = afterburner;
      this.groundRollAuthority = groundRollAuthority;
      this.groundYaw = groundYaw;
   }

   // $VF: synthetic method
   public FixedWingExternalCommand(
      double var1, double var3, double var5, double var7, boolean var9, double var10, boolean var12, int var13, DefaultConstructorMarker var14
   ) {
      if ((var13 & 32) != 0) {
         var10 = 1.0;
      }

      if ((var13 & 64) != 0) {
         var12 = false;
      }

      this(var1, var3, var5, var7, var9, var10, var12);
   }

   @Override
   public double getElevatorCommand() {
      return this.elevatorCommand;
   }

   @Override
   public double getAileronCommand() {
      return this.aileronCommand;
   }

   @Override
   public double getRudderCommand() {
      return this.rudderCommand;
   }

   public final double getThrottle() {
      return this.throttle;
   }

   public final boolean getAfterburner() {
      return this.afterburner;
   }

   @Override
   public double getGroundRollAuthority() {
      return this.groundRollAuthority;
   }

   @Override
   public boolean getGroundYaw() {
      return this.groundYaw;
   }

   public final boolean valid() {
      double var1 = this.getElevatorCommand();
      if (!Double.isInfinite(var1) && !Double.isNaN(var1)) {
         var1 = this.getElevatorCommand();
         if (-1.0 <= var1 ? var1 <= 1.0 : false) {
            var1 = this.getAileronCommand();
            if (!Double.isInfinite(var1) && !Double.isNaN(var1)) {
               var1 = this.getAileronCommand();
               if (-1.0 <= var1 ? var1 <= 1.0 : false) {
                  var1 = this.getRudderCommand();
                  if (!Double.isInfinite(var1) && !Double.isNaN(var1)) {
                     var1 = this.getRudderCommand();
                     if (-1.0 <= var1 ? var1 <= 1.0 : false) {
                        var1 = this.throttle;
                        if (!Double.isInfinite(var1) && !Double.isNaN(var1)) {
                           var1 = this.throttle;
                           if (0.0 <= var1 ? var1 <= 1.0 : false) {
                              var1 = this.getGroundRollAuthority();
                              if (!Double.isInfinite(var1) && !Double.isNaN(var1)) {
                                 var1 = this.getGroundRollAuthority();
                                 if (0.0 <= var1 ? var1 <= 1.0 : false) {
                                    return true;
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return false;
   }
}
