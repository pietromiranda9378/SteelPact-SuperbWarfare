package com.atsuishio.superbwarfare.client.flightdisplay;

import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingControlSurfaceSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategy;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingSweepProfile;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy;
import com.atsuishio.superbwarfare.client.overlay.weapon.FixedWingHudMetrics;
import com.atsuishio.superbwarfare.client.weapon.HighRateAmmoHud;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.JsonElement;
import java.util.Arrays;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaterniond;
import org.joml.Vector3d;

public final class FlightDisplayState {
   @NotNull
   public static final FlightDisplayState.Companion Companion = new FlightDisplayState.Companion(null);
   private final double pitchUp;
   private final double rollRight;
   private final double heading;
   private final double speedKmh;
   private final double altitude;
   private final double verticalSpeed;
   @Nullable
   private final Double mach;
   @Nullable
   private final Double throttle;
   @Nullable
   private final Double liftG;
   @Nullable
   private final Double angleOfAttack;
   @Nullable
   private final Double pathUp;
   @Nullable
   private final Double pathRight;
   @Nullable
   private final Double rotorRpm;
   @Nullable
   private final Double torque;
   @Nullable
   private final Double fuel;
   @Nullable
   private final Double radarAltitude;
   private final double yawRate;
   private final boolean engineRunning;
   private final boolean afterburner;
   private final double airbrake;
   @Nullable
   private final Double gear;
   private final double health;
   @Nullable
   private final Long dayTime;
   @Nullable
   private final Integer ammo;
   @Nullable
   private final double[] pose;
   @Nullable
   private final Double wingSweep;
   @Nullable
   private final Double wingSweepDegrees;
   private final boolean wingSweepSwept;
   private final boolean isHelicopter;
   private final boolean hoverMode;
   @Nullable
   private final Double velRightMps;
   @Nullable
   private final Double velForwardMps;
   @JvmField
   @NotNull
   public static final FlightDisplayState STILL = new FlightDisplayState(
      0.0,
      0.0,
      0.0,
      0.0,
      0.0,
      0.0,
      0.0,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      0.0,
      false,
      false,
      0.0,
      null,
      0.0,
      null,
      null,
      null,
      null,
      null,
      false,
      false,
      false,
      null,
      null,
      -512,
      null
   );
   private static double smoothedVs;
   private static int smoothedFor = -1;
   private static long smoothedAtNanos;

   public FlightDisplayState(
      double pitchUp,
      double rollRight,
      double heading,
      double speedKmh,
      double altitude,
      double verticalSpeed,
      @Nullable Double mach,
      @Nullable Double throttle,
      @Nullable Double liftG,
      @Nullable Double angleOfAttack,
      @Nullable Double pathUp,
      @Nullable Double pathRight,
      @Nullable Double rotorRpm,
      @Nullable Double torque,
      @Nullable Double fuel,
      @Nullable Double radarAltitude,
      double yawRate,
      boolean engineRunning,
      boolean afterburner,
      double airbrake,
      @Nullable Double gear,
      double health,
      @Nullable Long dayTime,
      @Nullable Integer ammo,
      @Nullable double[] pose,
      @Nullable Double wingSweep,
      @Nullable Double wingSweepDegrees,
      boolean wingSweepSwept,
      boolean isHelicopter,
      boolean hoverMode,
      @Nullable Double velRightMps,
      @Nullable Double velForwardMps
   ) {
      this.pitchUp = pitchUp;
      this.rollRight = rollRight;
      this.heading = heading;
      this.speedKmh = speedKmh;
      this.altitude = altitude;
      this.verticalSpeed = verticalSpeed;
      this.mach = mach;
      this.throttle = throttle;
      this.liftG = liftG;
      this.angleOfAttack = angleOfAttack;
      this.pathUp = pathUp;
      this.pathRight = pathRight;
      this.rotorRpm = rotorRpm;
      this.torque = torque;
      this.fuel = fuel;
      this.radarAltitude = radarAltitude;
      this.yawRate = yawRate;
      this.engineRunning = engineRunning;
      this.afterburner = afterburner;
      this.airbrake = airbrake;
      this.gear = gear;
      this.health = health;
      this.dayTime = dayTime;
      this.ammo = ammo;
      this.pose = pose;
      this.wingSweep = wingSweep;
      this.wingSweepDegrees = wingSweepDegrees;
      this.wingSweepSwept = wingSweepSwept;
      this.isHelicopter = isHelicopter;
      this.hoverMode = hoverMode;
      this.velRightMps = velRightMps;
      this.velForwardMps = velForwardMps;
   }

   // $VF: synthetic method
   public FlightDisplayState(
      double var1,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      Double var13,
      Double var14,
      Double var15,
      Double var16,
      Double var17,
      Double var18,
      Double var19,
      Double var20,
      Double var21,
      Double var22,
      double var23,
      boolean var25,
      boolean var26,
      double var27,
      Double var29,
      double var30,
      Long var32,
      Integer var33,
      double[] var34,
      Double var35,
      Double var36,
      boolean var37,
      boolean var38,
      boolean var39,
      Double var40,
      Double var41,
      int var42,
      DefaultConstructorMarker var43
   ) {
      if ((var42 & 512) != 0) {
         var16 = null;
      }

      if ((var42 & 1024) != 0) {
         var17 = null;
      }

      if ((var42 & 2048) != 0) {
         var18 = null;
      }

      if ((var42 & 4096) != 0) {
         var19 = null;
      }

      if ((var42 & 8192) != 0) {
         var20 = null;
      }

      if ((var42 & 16384) != 0) {
         var21 = null;
      }

      if ((var42 & 32768) != 0) {
         var22 = null;
      }

      if ((var42 & 65536) != 0) {
         var23 = 0.0;
      }

      if ((var42 & 131072) != 0) {
         var25 = true;
      }

      if ((var42 & 262144) != 0) {
         var26 = false;
      }

      if ((var42 & 524288) != 0) {
         var27 = 0.0;
      }

      if ((var42 & 1048576) != 0) {
         var29 = null;
      }

      if ((var42 & 2097152) != 0) {
         var30 = 1.0;
      }

      if ((var42 & 4194304) != 0) {
         var32 = null;
      }

      if ((var42 & 8388608) != 0) {
         var33 = null;
      }

      if ((var42 & 16777216) != 0) {
         var34 = null;
      }

      if ((var42 & 33554432) != 0) {
         var35 = null;
      }

      if ((var42 & 67108864) != 0) {
         var36 = null;
      }

      if ((var42 & 134217728) != 0) {
         var37 = false;
      }

      if ((var42 & 268435456) != 0) {
         var38 = false;
      }

      if ((var42 & 536870912) != 0) {
         var39 = false;
      }

      if ((var42 & 1073741824) != 0) {
         var40 = null;
      }

      if ((var42 & -2147483648) != 0) {
         var41 = null;
      }

      this(
         var1,
         var3,
         var5,
         var7,
         var9,
         var11,
         var13,
         var14,
         var15,
         var16,
         var17,
         var18,
         var19,
         var20,
         var21,
         var22,
         var23,
         var25,
         var26,
         var27,
         var29,
         var30,
         var32,
         var33,
         var34,
         var35,
         var36,
         var37,
         var38,
         var39,
         var40,
         var41
      );
   }

   public final double getPitchUp() {
      return this.pitchUp;
   }

   public final double getRollRight() {
      return this.rollRight;
   }

   public final double getHeading() {
      return this.heading;
   }

   public final double getSpeedKmh() {
      return this.speedKmh;
   }

   public final double getAltitude() {
      return this.altitude;
   }

   public final double getVerticalSpeed() {
      return this.verticalSpeed;
   }

   @Nullable
   public final Double getMach() {
      return this.mach;
   }

   @Nullable
   public final Double getThrottle() {
      return this.throttle;
   }

   @Nullable
   public final Double getLiftG() {
      return this.liftG;
   }

   @Nullable
   public final Double getAngleOfAttack() {
      return this.angleOfAttack;
   }

   @Nullable
   public final Double getPathUp() {
      return this.pathUp;
   }

   @Nullable
   public final Double getPathRight() {
      return this.pathRight;
   }

   @Nullable
   public final Double getRotorRpm() {
      return this.rotorRpm;
   }

   @Nullable
   public final Double getTorque() {
      return this.torque;
   }

   @Nullable
   public final Double getFuel() {
      return this.fuel;
   }

   @Nullable
   public final Double getRadarAltitude() {
      return this.radarAltitude;
   }

   public final double getYawRate() {
      return this.yawRate;
   }

   public final boolean getEngineRunning() {
      return this.engineRunning;
   }

   public final boolean getAfterburner() {
      return this.afterburner;
   }

   public final double getAirbrake() {
      return this.airbrake;
   }

   @Nullable
   public final Double getGear() {
      return this.gear;
   }

   public final double getHealth() {
      return this.health;
   }

   @Nullable
   public final Long getDayTime() {
      return this.dayTime;
   }

   @Nullable
   public final Integer getAmmo() {
      return this.ammo;
   }

   @Nullable
   public final double[] getPose() {
      return this.pose;
   }

   @Nullable
   public final Double getWingSweep() {
      return this.wingSweep;
   }

   @Nullable
   public final Double getWingSweepDegrees() {
      return this.wingSweepDegrees;
   }

   public final boolean getWingSweepSwept() {
      return this.wingSweepSwept;
   }

   public final boolean isHelicopter() {
      return this.isHelicopter;
   }

   public final boolean getHoverMode() {
      return this.hoverMode;
   }

   @Nullable
   public final Double getVelRightMps() {
      return this.velRightMps;
   }

   @Nullable
   public final Double getVelForwardMps() {
      return this.velForwardMps;
   }

   public final double component1() {
      return this.pitchUp;
   }

   public final double component2() {
      return this.rollRight;
   }

   public final double component3() {
      return this.heading;
   }

   public final double component4() {
      return this.speedKmh;
   }

   public final double component5() {
      return this.altitude;
   }

   public final double component6() {
      return this.verticalSpeed;
   }

   @Nullable
   public final Double component7() {
      return this.mach;
   }

   @Nullable
   public final Double component8() {
      return this.throttle;
   }

   @Nullable
   public final Double component9() {
      return this.liftG;
   }

   @Nullable
   public final Double component10() {
      return this.angleOfAttack;
   }

   @Nullable
   public final Double component11() {
      return this.pathUp;
   }

   @Nullable
   public final Double component12() {
      return this.pathRight;
   }

   @Nullable
   public final Double component13() {
      return this.rotorRpm;
   }

   @Nullable
   public final Double component14() {
      return this.torque;
   }

   @Nullable
   public final Double component15() {
      return this.fuel;
   }

   @Nullable
   public final Double component16() {
      return this.radarAltitude;
   }

   public final double component17() {
      return this.yawRate;
   }

   public final boolean component18() {
      return this.engineRunning;
   }

   public final boolean component19() {
      return this.afterburner;
   }

   public final double component20() {
      return this.airbrake;
   }

   @Nullable
   public final Double component21() {
      return this.gear;
   }

   public final double component22() {
      return this.health;
   }

   @Nullable
   public final Long component23() {
      return this.dayTime;
   }

   @Nullable
   public final Integer component24() {
      return this.ammo;
   }

   @Nullable
   public final double[] component25() {
      return this.pose;
   }

   @Nullable
   public final Double component26() {
      return this.wingSweep;
   }

   @Nullable
   public final Double component27() {
      return this.wingSweepDegrees;
   }

   public final boolean component28() {
      return this.wingSweepSwept;
   }

   public final boolean component29() {
      return this.isHelicopter;
   }

   public final boolean component30() {
      return this.hoverMode;
   }

   @Nullable
   public final Double component31() {
      return this.velRightMps;
   }

   @Nullable
   public final Double component32() {
      return this.velForwardMps;
   }

   @NotNull
   public final FlightDisplayState copy(
      double pitchUp,
      double rollRight,
      double heading,
      double speedKmh,
      double altitude,
      double verticalSpeed,
      @Nullable Double mach,
      @Nullable Double throttle,
      @Nullable Double liftG,
      @Nullable Double angleOfAttack,
      @Nullable Double pathUp,
      @Nullable Double pathRight,
      @Nullable Double rotorRpm,
      @Nullable Double torque,
      @Nullable Double fuel,
      @Nullable Double radarAltitude,
      double yawRate,
      boolean engineRunning,
      boolean afterburner,
      double airbrake,
      @Nullable Double gear,
      double health,
      @Nullable Long dayTime,
      @Nullable Integer ammo,
      @Nullable double[] pose,
      @Nullable Double wingSweep,
      @Nullable Double wingSweepDegrees,
      boolean wingSweepSwept,
      boolean isHelicopter,
      boolean hoverMode,
      @Nullable Double velRightMps,
      @Nullable Double velForwardMps
   ) {
      return new FlightDisplayState(
         pitchUp,
         rollRight,
         heading,
         speedKmh,
         altitude,
         verticalSpeed,
         mach,
         throttle,
         liftG,
         angleOfAttack,
         pathUp,
         pathRight,
         rotorRpm,
         torque,
         fuel,
         radarAltitude,
         yawRate,
         engineRunning,
         afterburner,
         airbrake,
         gear,
         health,
         dayTime,
         ammo,
         pose,
         wingSweep,
         wingSweepDegrees,
         wingSweepSwept,
         isHelicopter,
         hoverMode,
         velRightMps,
         velForwardMps
      );
   }

   // $VF: synthetic method
   public static FlightDisplayState copy$default(
      FlightDisplayState var0,
      double var1,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      Double var13,
      Double var14,
      Double var15,
      Double var16,
      Double var17,
      Double var18,
      Double var19,
      Double var20,
      Double var21,
      Double var22,
      double var23,
      boolean var25,
      boolean var26,
      double var27,
      Double var29,
      double var30,
      Long var32,
      Integer var33,
      double[] var34,
      Double var35,
      Double var36,
      boolean var37,
      boolean var38,
      boolean var39,
      Double var40,
      Double var41,
      int var42,
      Object var43
   ) {
      if ((var42 & 1) != 0) {
         var1 = var0.pitchUp;
      }

      if ((var42 & 2) != 0) {
         var3 = var0.rollRight;
      }

      if ((var42 & 4) != 0) {
         var5 = var0.heading;
      }

      if ((var42 & 8) != 0) {
         var7 = var0.speedKmh;
      }

      if ((var42 & 16) != 0) {
         var9 = var0.altitude;
      }

      if ((var42 & 32) != 0) {
         var11 = var0.verticalSpeed;
      }

      if ((var42 & 64) != 0) {
         var13 = var0.mach;
      }

      if ((var42 & 128) != 0) {
         var14 = var0.throttle;
      }

      if ((var42 & 256) != 0) {
         var15 = var0.liftG;
      }

      if ((var42 & 512) != 0) {
         var16 = var0.angleOfAttack;
      }

      if ((var42 & 1024) != 0) {
         var17 = var0.pathUp;
      }

      if ((var42 & 2048) != 0) {
         var18 = var0.pathRight;
      }

      if ((var42 & 4096) != 0) {
         var19 = var0.rotorRpm;
      }

      if ((var42 & 8192) != 0) {
         var20 = var0.torque;
      }

      if ((var42 & 16384) != 0) {
         var21 = var0.fuel;
      }

      if ((var42 & 32768) != 0) {
         var22 = var0.radarAltitude;
      }

      if ((var42 & 65536) != 0) {
         var23 = var0.yawRate;
      }

      if ((var42 & 131072) != 0) {
         var25 = var0.engineRunning;
      }

      if ((var42 & 262144) != 0) {
         var26 = var0.afterburner;
      }

      if ((var42 & 524288) != 0) {
         var27 = var0.airbrake;
      }

      if ((var42 & 1048576) != 0) {
         var29 = var0.gear;
      }

      if ((var42 & 2097152) != 0) {
         var30 = var0.health;
      }

      if ((var42 & 4194304) != 0) {
         var32 = var0.dayTime;
      }

      if ((var42 & 8388608) != 0) {
         var33 = var0.ammo;
      }

      if ((var42 & 16777216) != 0) {
         var34 = var0.pose;
      }

      if ((var42 & 33554432) != 0) {
         var35 = var0.wingSweep;
      }

      if ((var42 & 67108864) != 0) {
         var36 = var0.wingSweepDegrees;
      }

      if ((var42 & 134217728) != 0) {
         var37 = var0.wingSweepSwept;
      }

      if ((var42 & 268435456) != 0) {
         var38 = var0.isHelicopter;
      }

      if ((var42 & 536870912) != 0) {
         var39 = var0.hoverMode;
      }

      if ((var42 & 1073741824) != 0) {
         var40 = var0.velRightMps;
      }

      if ((var42 & -2147483648) != 0) {
         var41 = var0.velForwardMps;
      }

      return var0.copy(
         var1,
         var3,
         var5,
         var7,
         var9,
         var11,
         var13,
         var14,
         var15,
         var16,
         var17,
         var18,
         var19,
         var20,
         var21,
         var22,
         var23,
         var25,
         var26,
         var27,
         var29,
         var30,
         var32,
         var33,
         var34,
         var35,
         var36,
         var37,
         var38,
         var39,
         var40,
         var41
      );
   }

   @NotNull
   @Override
   public String toString() {
      return "FlightDisplayState(pitchUp="
         + this.pitchUp
         + ", rollRight="
         + this.rollRight
         + ", heading="
         + this.heading
         + ", speedKmh="
         + this.speedKmh
         + ", altitude="
         + this.altitude
         + ", verticalSpeed="
         + this.verticalSpeed
         + ", mach="
         + this.mach
         + ", throttle="
         + this.throttle
         + ", liftG="
         + this.liftG
         + ", angleOfAttack="
         + this.angleOfAttack
         + ", pathUp="
         + this.pathUp
         + ", pathRight="
         + this.pathRight
         + ", rotorRpm="
         + this.rotorRpm
         + ", torque="
         + this.torque
         + ", fuel="
         + this.fuel
         + ", radarAltitude="
         + this.radarAltitude
         + ", yawRate="
         + this.yawRate
         + ", engineRunning="
         + this.engineRunning
         + ", afterburner="
         + this.afterburner
         + ", airbrake="
         + this.airbrake
         + ", gear="
         + this.gear
         + ", health="
         + this.health
         + ", dayTime="
         + this.dayTime
         + ", ammo="
         + this.ammo
         + ", pose="
         + Arrays.toString(this.pose)
         + ", wingSweep="
         + this.wingSweep
         + ", wingSweepDegrees="
         + this.wingSweepDegrees
         + ", wingSweepSwept="
         + this.wingSweepSwept
         + ", isHelicopter="
         + this.isHelicopter
         + ", hoverMode="
         + this.hoverMode
         + ", velRightMps="
         + this.velRightMps
         + ", velForwardMps="
         + this.velForwardMps
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Double.hashCode(this.pitchUp);
      result = result * 31 + Double.hashCode(this.rollRight);
      result = result * 31 + Double.hashCode(this.heading);
      result = result * 31 + Double.hashCode(this.speedKmh);
      result = result * 31 + Double.hashCode(this.altitude);
      result = result * 31 + Double.hashCode(this.verticalSpeed);
      result = result * 31 + (this.mach == null ? 0 : this.mach.hashCode());
      result = result * 31 + (this.throttle == null ? 0 : this.throttle.hashCode());
      result = result * 31 + (this.liftG == null ? 0 : this.liftG.hashCode());
      result = result * 31 + (this.angleOfAttack == null ? 0 : this.angleOfAttack.hashCode());
      result = result * 31 + (this.pathUp == null ? 0 : this.pathUp.hashCode());
      result = result * 31 + (this.pathRight == null ? 0 : this.pathRight.hashCode());
      result = result * 31 + (this.rotorRpm == null ? 0 : this.rotorRpm.hashCode());
      result = result * 31 + (this.torque == null ? 0 : this.torque.hashCode());
      result = result * 31 + (this.fuel == null ? 0 : this.fuel.hashCode());
      result = result * 31 + (this.radarAltitude == null ? 0 : this.radarAltitude.hashCode());
      result = result * 31 + Double.hashCode(this.yawRate);
      result = result * 31 + Boolean.hashCode(this.engineRunning);
      result = result * 31 + Boolean.hashCode(this.afterburner);
      result = result * 31 + Double.hashCode(this.airbrake);
      result = result * 31 + (this.gear == null ? 0 : this.gear.hashCode());
      result = result * 31 + Double.hashCode(this.health);
      result = result * 31 + (this.dayTime == null ? 0 : this.dayTime.hashCode());
      result = result * 31 + (this.ammo == null ? 0 : this.ammo.hashCode());
      result = result * 31 + (this.pose == null ? 0 : Arrays.hashCode(this.pose));
      result = result * 31 + (this.wingSweep == null ? 0 : this.wingSweep.hashCode());
      result = result * 31 + (this.wingSweepDegrees == null ? 0 : this.wingSweepDegrees.hashCode());
      result = result * 31 + Boolean.hashCode(this.wingSweepSwept);
      result = result * 31 + Boolean.hashCode(this.isHelicopter);
      result = result * 31 + Boolean.hashCode(this.hoverMode);
      result = result * 31 + (this.velRightMps == null ? 0 : this.velRightMps.hashCode());
      return result * 31 + (this.velForwardMps == null ? 0 : this.velForwardMps.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FlightDisplayState var2)) {
         return false;
      } else if (Double.compare(this.pitchUp, var2.pitchUp) != 0) {
         return false;
      } else if (Double.compare(this.rollRight, var2.rollRight) != 0) {
         return false;
      } else if (Double.compare(this.heading, var2.heading) != 0) {
         return false;
      } else if (Double.compare(this.speedKmh, var2.speedKmh) != 0) {
         return false;
      } else if (Double.compare(this.altitude, var2.altitude) != 0) {
         return false;
      } else if (Double.compare(this.verticalSpeed, var2.verticalSpeed) != 0) {
         return false;
      } else if (!Intrinsics.areEqual(this.mach, var2.mach)) {
         return false;
      } else if (!Intrinsics.areEqual(this.throttle, var2.throttle)) {
         return false;
      } else if (!Intrinsics.areEqual(this.liftG, var2.liftG)) {
         return false;
      } else if (!Intrinsics.areEqual(this.angleOfAttack, var2.angleOfAttack)) {
         return false;
      } else if (!Intrinsics.areEqual(this.pathUp, var2.pathUp)) {
         return false;
      } else if (!Intrinsics.areEqual(this.pathRight, var2.pathRight)) {
         return false;
      } else if (!Intrinsics.areEqual(this.rotorRpm, var2.rotorRpm)) {
         return false;
      } else if (!Intrinsics.areEqual(this.torque, var2.torque)) {
         return false;
      } else if (!Intrinsics.areEqual(this.fuel, var2.fuel)) {
         return false;
      } else if (!Intrinsics.areEqual(this.radarAltitude, var2.radarAltitude)) {
         return false;
      } else if (Double.compare(this.yawRate, var2.yawRate) != 0) {
         return false;
      } else if (this.engineRunning != var2.engineRunning) {
         return false;
      } else if (this.afterburner != var2.afterburner) {
         return false;
      } else if (Double.compare(this.airbrake, var2.airbrake) != 0) {
         return false;
      } else if (!Intrinsics.areEqual(this.gear, var2.gear)) {
         return false;
      } else if (Double.compare(this.health, var2.health) != 0) {
         return false;
      } else if (!Intrinsics.areEqual(this.dayTime, var2.dayTime)) {
         return false;
      } else if (!Intrinsics.areEqual(this.ammo, var2.ammo)) {
         return false;
      } else if (!Intrinsics.areEqual(this.pose, var2.pose)) {
         return false;
      } else if (!Intrinsics.areEqual(this.wingSweep, var2.wingSweep)) {
         return false;
      } else if (!Intrinsics.areEqual(this.wingSweepDegrees, var2.wingSweepDegrees)) {
         return false;
      } else if (this.wingSweepSwept != var2.wingSweepSwept) {
         return false;
      } else if (this.isHelicopter != var2.isHelicopter) {
         return false;
      } else if (this.hoverMode != var2.hoverMode) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.velRightMps, var2.velRightMps) ? false : Intrinsics.areEqual(this.velForwardMps, var2.velForwardMps);
      }
   }

   @JvmStatic
   public static final int crewSeat(@NotNull VehicleEntity vehicle) {
      return Companion.crewSeat(vehicle);
   }

   @JvmStatic
   @Nullable
   public static final FlightDisplayState sample(@NotNull VehicleEntity vehicle, float partialTick) {
      return Companion.sample(vehicle, partialTick);
   }

   @JvmStatic
   @NotNull
   public static final Quaterniond orientation(double yaw, double pitch, double roll) {
      return Companion.orientation(yaw, pitch, roll);
   }

         public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      public final int crewSeat(@NotNull VehicleEntity vehicle) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         LocalPlayer var10000 = Minecraft.getInstance().player;
         if (var10000 == null) {
            return -1;
         } else {
            LocalPlayer player = var10000;
            return player.getVehicle() == vehicle ? vehicle.getSeatIndex((Entity)player) : -1;
         }
      }

      @JvmStatic
      @Nullable
      public final FlightDisplayState sample(@NotNull VehicleEntity vehicle, float partialTick) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         boolean fixedWing = vehicle.isFixedWingFlightVehicle();
         boolean isHelicopter = vehicle.getVehicleType() == VehicleType.HELICOPTER;
         FixedWingFlightStrategy var10000;
         if (fixedWing) {
            VehicleFlightStrategy snapshot = vehicle.resolveVehicleFlightStrategy();
            var10000 = snapshot instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)snapshot : null;
         } else {
            var10000 = null;
         }

         FixedWingFlightStrategy strategy = var10000;
         VehicleFlightInstrumentSnapshot snapshot = strategy != null && !Float.isInfinite(partialTick) && !Float.isNaN(partialTick)
            ? FixedWingHudMetrics.INSTANCE.acceptedSnapshot(vehicle.getVehicleFlightPresentationSnapshot(partialTick))
            : null;
         if (Float.isInfinite(partialTick) || Float.isNaN(partialTick)) {
            return null;
         } else {
            boolean stampedFlight = vehicle.stampedFlightPresentationTime(partialTick) != null;
            boolean resolvedBody = fixedWing || stampedFlight;
            Float pitch = resolvedBody
               ? vehicle.getResolvedChassisYaw(partialTick)
               : FixedWingHudMetrics.INSTANCE.angle(vehicle.yRotO, vehicle.getYRot(), partialTick);
            if (pitch != null) {
               float yaw = pitch;
               Float roll = resolvedBody ? vehicle.getPitch(partialTick) : FixedWingHudMetrics.INSTANCE.angle(vehicle.xRotO, vehicle.getXRot(), partialTick);
               if (roll != null) {
                  float var130 = roll;
                  Float attitude = resolvedBody
                     ? vehicle.getRoll(partialTick)
                     : FixedWingHudMetrics.INSTANCE.angle(vehicle.getPrevRoll(), vehicle.getRoll(), partialTick);
                  if (attitude == null) {
                     return null;
                  } else {
                     float var131 = attitude;
                     if (!Float.isInfinite(yaw)
                        && !Float.isNaN(yaw)
                        && !Float.isInfinite(var130)
                        && !Float.isNaN(var130)
                        && !Float.isInfinite(var131)
                        && !Float.isNaN(var131)) {
                        double[] attitudex = this.attitude$superbwarfare(yaw, var130, var131);
                        double var290;
                        if (fixedWing) {
                           Double y = FixedWingHudMetrics.INSTANCE.speedKmh(snapshot);
                           var290 = y != null ? y : vehicle.getAbsoluteSpeed() * 72.0;
                        } else {
                           Double var16 = vehicle.getAbsoluteSpeed();
                           double it = var16.doubleValue();
                           int $i$a$-takeIf-FlightDisplayState$Companion$sample$speed$1 = 0;
                           Double var133 = !Double.isInfinite(it) && !Double.isNaN(it) ? var16 : null;
                           double var134 = var133 != null ? var133 : 0.0;
                           Double var18 = vehicle.getDeltaMovement().length();
                           double itx = var18.doubleValue();
                           int $i$a$-takeIf-FlightDisplayState$Companion$sample$speed$2 = 0;
                           Double var136 = !Double.isInfinite(itx) && !Double.isNaN(itx) ? var18 : null;
                           double var137 = var136 != null ? var136 : 0.0;
                           var290 = Math.max(var134, var137) * 72.0;
                        }

                        double speed = var290;
                        double y = stampedFlight ? vehicle.getResolvedChassisWorldY(partialTick) : Mth.lerp(partialTick, vehicle.yo, vehicle.getY());
                        Double var20 = vehicle.getDeltaMovement().y * 20.0;
                        double it = var20.doubleValue();
                        int $i$a$-takeIf-FlightDisplayState$Companion$sample$rawVs$1 = 0;
                        Double var140 = !Double.isInfinite(it) && !Double.isNaN(it) ? var20 : null;
                        double rawVs = var140 != null ? var140 : 0.0;
                        long nowNanos = System.nanoTime();
                        if (FlightDisplayState.smoothedFor == vehicle.getId() && FlightDisplayState.smoothedAtNanos != 0L) {
                           it = (nowNanos - FlightDisplayState.smoothedAtNanos) * 1.0E-9;
                           FlightDisplayState.smoothedAtNanos = nowNanos;
                           if (it > 1.0) {
                              FlightDisplayState.smoothedVs = rawVs;
                           } else if (it > 0.0) {
                              double alpha = RangesKt.coerceIn(1.0 - Math.exp(-it / 0.25), 0.0, 1.0);
                              FlightDisplayState.smoothedVs = FlightDisplayState.smoothedVs + (rawVs - FlightDisplayState.smoothedVs) * alpha;
                           }
                        } else {
                           FlightDisplayState.smoothedFor = vehicle.getId();
                           FlightDisplayState.smoothedVs = rawVs;
                           FlightDisplayState.smoothedAtNanos = nowNanos;
                        }

                        Double mach = strategy != null
                           ? FixedWingHudMetrics.INSTANCE.mach(snapshot, y, vehicle.level().getSeaLevel(), strategy.getHandling().getSimulationLengthScale())
                           : speed / 3.6 / 340.3;
                        VehicleFlightInstrumentSnapshot var291;
                        if (!fixedWing) {
                           VehicleFlightInstrumentSnapshot var146 = vehicle.getVehicleFlightPresentationSnapshot(partialTick);
                           int $i$a$-takeIf-FlightDisplayState$Companion$sample$rotor$1 = 0;
                           var291 = var146.getSequence() != 0 ? var146 : null;
                        } else {
                           var291 = null;
                        }

                        VehicleFlightInstrumentSnapshot rotor = var291;
                        Double var292;
                        if (fixedWing) {
                           var292 = snapshot != null ? snapshot.getThrottle() : null;
                        } else {
                           label784: {
                              if (rotor != null) {
                                 double var149 = rotor.getThrottle();
                                 Double pathUp = var149;
                                 double itx = pathUp.doubleValue();
                                 int $i$a$-takeIf-FlightDisplayState$Companion$sample$throttle$1 = 0;
                                 Double aoa = !Double.isInfinite(itx) && !Double.isNaN(itx) ? pathUp : null;
                                 if (aoa != null) {
                                    var293 = aoa;
                                    break label784;
                                 }
                              }

                              var293 = vehicle.getPower();
                           }

                           var292 = var293;
                        }

                        Double engineRunning = var292;
                        Double var294;
                        if (engineRunning != null) {
                           double itx = engineRunning.doubleValue();
                           int $i$a$-takeIf-FlightDisplayState$Companion$sample$throttle$2 = 0;
                           var294 = !Double.isInfinite(itx) && !Double.isNaN(itx) ? engineRunning : null;
                        } else {
                           var294 = null;
                        }

                        Double throttle = var294;
                        boolean var295;
                        if (fixedWing) {
                           var295 = !vehicle.isWreck()
                              && (vehicle.engineRunning() || vehicle.getFirstPassenger() != null || (throttle != null ? throttle : 0.0) > 0.001 || speed > 5.0);
                        } else {
                           label752: {
                              label751: {
                                 if (!vehicle.isWreck()) {
                                    if (vehicle.engineRunning()) {
                                       break label751;
                                    }

                                    double var296;
                                    if (rotor != null) {
                                       double var150 = rotor.getRotorLift();
                                       var296 = var150;
                                    } else {
                                       var296 = 0.0;
                                    }

                                    if (var296 > 0.05) {
                                       break label751;
                                    }
                                 }

                                 var295 = false;
                                 break label752;
                              }

                              var295 = true;
                           }
                        }

                        Vec3 var10001;
                        label742: {
                           engineRunning = var295;
                           if (snapshot != null) {
                              Vec3 var154 = snapshot.getMotion();
                              var10001 = var154;
                              if (var154 != null) {
                                 break label742;
                              }
                           }

                           var10001 = vehicle.getDeltaMovement();
                        }

                        Vec3 motion;
                        label737: {
                           Vec3 var152 = var10001;
                           Intrinsics.checkNotNull(var152);
                           motion = vehicle.worldDirectionToVehicleLocal(var152, partialTick);
                           if (motion.z > 0.05) {
                              double var155 = motion.x;
                              if (!Double.isInfinite(var155) && !Double.isNaN(var155)) {
                                 var155 = motion.y;
                                 if (!Double.isInfinite(var155) && !Double.isNaN(var155)) {
                                    var297 = true;
                                    break label737;
                                 }
                              }
                           }

                           var297 = false;
                        }

                        Double aoa;
                        Double pathUp;
                        Double pathRight;
                        label720: {
                           boolean moving = var297;
                           aoa = moving ? Math.toDegrees(Math.atan2(-motion.y, motion.z)) : null;
                           pathUp = moving ? Math.toDegrees(Math.atan2(motion.y, Math.sqrt(motion.x * motion.x + motion.z * motion.z))) : null;
                           pathRight = moving ? Math.toDegrees(Math.atan2(-motion.x, motion.z)) : null;
                           if (rotor != null) {
                              double var161 = rotor.getRotorLift();
                              Double ground = var161;
                              double itx = ground.doubleValue();
                              int $i$a$-takeIf-FlightDisplayState$Companion$sample$rotorRpm$1 = 0;
                              Double level = !Double.isInfinite(itx) && !Double.isNaN(itx) ? ground : null;
                              if (level != null) {
                                 var298 = RangesKt.coerceIn(level, 0.0, 1.25);
                                 break label720;
                              }
                           }

                           var298 = null;
                        }

                        Double rotorRpm;
                        rotorRpm = var298;
                        label709:
                        if (rotor != null) {
                           double surfaces = rotor.getCollective();
                           if (!Double.isInfinite(surfaces) && !Double.isNaN(surfaces)) {
                              surfaces = rotor.getRotorLift();
                              if (!Double.isInfinite(surfaces) && !Double.isNaN(surfaces)) {
                                 var299 = RangesKt.coerceIn(rotor.getCollective() * (0.35 + 0.8 * rotor.getRotorLift()), 0.0, 1.25);
                                 break label709;
                              }
                           }

                           var299 = null;
                        } else {
                           var299 = fixedWing && throttle != null ? engineRunning ? RangesKt.coerceIn(throttle * 1.05, 0.0, 1.25) : 0.0 : null;
                        }

                        Double torque;
                        FixedWingControlSurfaceSnapshot surfaces;
                        Level level;
                        int ground;
                        label688: {
                           torque = var299;
                           surfaces = snapshot != null ? snapshot.getControlSurfaces() : null;
                           level = vehicle.level();
                           ground = level.getHeight(Types.MOTION_BLOCKING, Mth.floor(vehicle.getX()), Mth.floor(vehicle.getZ()));
                           IEnergyStorage energy = vehicle.hasEnergyStorage() ? vehicle.getEnergyStorage() : null;
                           if (energy != null) {
                              int $i$a$-takeIf-FlightDisplayState$Companion$sample$fuel$1 = 0;
                              IEnergyStorage var168 = energy.getMaxEnergyStored() > 0 ? energy : null;
                              if (var168 != null) {
                                 $i$a$-takeIf-FlightDisplayState$Companion$sample$fuel$1 = 0;
                                 var300 = !vehicle.isOperationalPowerLimited() && var168.getEnergyStored() <= 0
                                    ? 1.0
                                    : (double)var168.getEnergyStored() / var168.getMaxEnergyStored();
                                 break label688;
                              }
                           }

                           var300 = null;
                        }

                        Double fuel;
                        label925: {
                           fuel = var300;
                           if (!vehicle.hasFixedWingLandingGear()) {
                              JsonElement gear = vehicle.computed().getEngineInfo().get("HasGear");
                              boolean var301;
                              if (gear != null) {
                                 int $i$a$-let-FlightDisplayState$Companion$sample$hasGear$1 = 0;
                                 var301 = gear.isJsonPrimitive() && gear.getAsJsonPrimitive().isBoolean() && gear.getAsBoolean();
                              } else {
                                 var301 = false;
                              }

                              if (!var301 && (!isHelicopter || !Annunciator.INSTANCE.hasGearLamp$superbwarfare(vehicle))) {
                                 var302 = false;
                                 break label925;
                              }
                           }

                           var302 = true;
                        }

                        boolean hasGear = var302;
                        Double var303;
                        if (hasGear) {
                           Double var173 = (double)vehicle.getSynchedGearRot();
                           double var177 = var173.doubleValue();
                           double var59 = 1.0;
                           int $i$a$-takeIf-FlightDisplayState$Companion$sample$gear$1 = 0;
                           boolean var61 = !Double.isInfinite(var177) && !Double.isNaN(var177);
                           Double hoverMode = var61 ? var173 : null;
                           double var312;
                           if (hoverMode != null) {
                              double var174 = RangesKt.coerceIn(hoverMode, 0.0, 1.0);
                              var312 = var174;
                           } else {
                              var312 = 0.0;
                           }

                           var303 = var59 - var312;
                        } else {
                           var303 = null;
                        }

                        Double gearx = var303;
                        boolean hoverMode = isHelicopter && vehicle.getHoverMode();
                        Double velForwardMps = null;
                        Double velRightMps = null;
                        if (isHelicopter) {
                           double yr = Math.toRadians(yaw);
                           double fx = -Math.sin(yr);
                           double fz = Math.cos(yr);
                           double rx = -Math.cos(yr);
                           double rz = -Math.sin(yr);
                           Vec3 dm = vehicle.getDeltaMovement();
                           Double itx = (dm.x * fx + dm.z * fz) * 20.0;
                           double itxx = itx.doubleValue();
                           int $i$a$-takeIf-FlightDisplayState$Companion$sample$1 = 0;
                           velForwardMps = !Double.isInfinite(itxx) && !Double.isNaN(itxx) ? itx : null;
                           itx = (dm.x * rx + dm.z * rz) * 20.0;
                           itxx = itx.doubleValue();
                           $i$a$-takeIf-FlightDisplayState$Companion$sample$1 = 0;
                           velRightMps = !Double.isInfinite(itxx) && !Double.isNaN(itxx) ? itx : null;
                        } else {
                           velForwardMps = null;
                           velRightMps = null;
                        }

                        float maxHealth = vehicle.getMaxHealth();
                        LocalPlayer var182 = Minecraft.getInstance().player;
                        LocalPlayer var304;
                        if (var182 != null) {
                           int $i$a$-takeIf-FlightDisplayState$Companion$sample$rider$1 = 0;
                           var304 = var182.getVehicle() == vehicle ? var182 : null;
                        } else {
                           var304 = null;
                        }

                        LocalPlayer rider = var304;
                        Integer var305;
                        if (rider != null) {
                           int $i$a$-let-FlightDisplayState$Companion$sample$ammo$1 = 0;
                           int sweepProfile = HighRateAmmoHud.INSTANCE.selected(vehicle, (Player)rider);
                           Integer var185 = sweepProfile;
                           int itx = var185.intValue();
                           $i$a$-let-FlightDisplayState$Companion$sample$ammo$1 = 0;
                           var305 = itx >= 0 ? var185 : null;
                        } else {
                           var305 = null;
                        }

                        Integer ammo = var305;
                        FixedWingSweepProfile sweepProfile = vehicle.fixedWingSweepProfile();
                        Double var307;
                        if (sweepProfile != null) {
                           int $i$a$-let-FlightDisplayState$Companion$sample$sweepFraction$1 = 0;
                           Double var210 = (double)vehicle.wingSweep(partialTick);
                           double v = var210.doubleValue();
                           int $i$a$-takeIf-FlightDisplayState$Companion$sample$sweepFraction$1$1 = 0;
                           Double var306 = !Double.isInfinite(v) && !Double.isNaN(v) ? var210 : null;
                           var307 = var306 != null ? RangesKt.coerceIn(var306, 0.0, 1.0) : 0.0;
                        } else {
                           var307 = null;
                        }

                        Double sweepFraction = var307;
                        Double var308;
                        if (sweepProfile != null && sweepFraction != null) {
                           Double var191 = sweepProfile.angleDegrees(sweepFraction);
                           double itx = var191.doubleValue();
                           int $i$a$-takeIf-FlightDisplayState$Companion$sample$sweepDegrees$1 = 0;
                           var308 = !Double.isInfinite(itx) && !Double.isNaN(itx) ? var191 : null;
                        } else {
                           var308 = null;
                        }

                        Double sweepDegrees = var308;
                        double var309 = attitudex[0];
                        double var313 = attitudex[1];
                        double var10002 = Mth.positiveModulo(attitudex[2] + 180.0, 360.0);
                        Double var201 = speed;
                        double var211 = var201.doubleValue();
                        double var65 = var10002;
                        double var63 = var313;
                        double var234 = var309;
                        int $i$a$-takeIf-FlightDisplayState$Companion$sample$3 = 0;
                        boolean var67 = !Double.isInfinite(var211) && !Double.isNaN(var211);
                        Double var192 = var67 ? var201 : null;
                        double var10003 = var192 != null ? var192 : 0.0;
                        var201 = FlightDisplayState.smoothedVs;
                        var211 = var201.doubleValue();
                        double var250 = var10003;
                        $i$a$-takeIf-FlightDisplayState$Companion$sample$3 = 0;
                        boolean var71 = !Double.isInfinite(var211) && !Double.isNaN(var211);
                        double var310 = var234;
                        double var314 = var63;
                        var10002 = var65;
                        var10003 = var250;
                        double var10004 = y;
                        var192 = var71 ? var201 : null;
                        double var10005 = var192 != null ? var192 : 0.0;
                        Double var10006;
                        if (mach != null) {
                           double var203 = mach.doubleValue();
                           double var260 = var10005;
                           int $i$a$-takeIf-FlightDisplayState$Companion$sample$5 = 0;
                           boolean var73 = !Double.isInfinite(var203) && !Double.isNaN(var203);
                           var310 = var234;
                           var314 = var63;
                           var10002 = var65;
                           var10003 = var250;
                           var10004 = y;
                           var10005 = var260;
                           var10006 = var73 ? mach : null;
                        } else {
                           var10006 = null;
                        }

                        Double var10007 = throttle;
                        Double var10008 = FixedWingHudMetrics.INSTANCE.signedLiftG(snapshot);
                        Double var10009;
                        if (aoa != null) {
                           double var204 = aoa.doubleValue();
                           Double var75 = var10008;
                           Double var266 = var10006;
                           double var261 = var10005;
                           double var69 = var10004;
                           double var251 = var10003;
                           var65 = var10002;
                           var63 = var314;
                           var234 = var310;
                           int $i$a$-takeIf-FlightDisplayState$Companion$sample$6 = 0;
                           boolean var76 = !Double.isInfinite(var204) && !Double.isNaN(var204);
                           var310 = var234;
                           var314 = var63;
                           var10002 = var65;
                           var10003 = var251;
                           var10004 = var69;
                           var10005 = var261;
                           var10006 = var266;
                           var10007 = throttle;
                           var10008 = var75;
                           var10009 = var76 ? aoa : null;
                        } else {
                           var10009 = null;
                        }

                        Double var10010;
                        if (pathUp != null) {
                           double var205 = pathUp.doubleValue();
                           Double var278 = var10009;
                           Double var274 = var10008;
                           Double var74 = var10007;
                           Double var267 = var10006;
                           double var262 = var10005;
                           double var256 = var10004;
                           double var252 = var10003;
                           var65 = var10002;
                           var63 = var314;
                           var234 = var310;
                           int $i$a$-takeIf-FlightDisplayState$Companion$sample$7 = 0;
                           boolean var77 = !Double.isInfinite(var205) && !Double.isNaN(var205);
                           var310 = var234;
                           var314 = var63;
                           var10002 = var65;
                           var10003 = var252;
                           var10004 = var256;
                           var10005 = var262;
                           var10006 = var267;
                           var10007 = var74;
                           var10008 = var274;
                           var10009 = var278;
                           var10010 = var77 ? pathUp : null;
                        } else {
                           var10010 = null;
                        }

                        Double var10011;
                        if (pathRight != null) {
                           double var206 = pathRight.doubleValue();
                           Double var282 = var10010;
                           Double var279 = var10009;
                           Double var275 = var10008;
                           Double var271 = var10007;
                           Double var268 = var10006;
                           double var263 = var10005;
                           double var257 = var10004;
                           double var253 = var10003;
                           var65 = var10002;
                           var63 = var314;
                           var234 = var310;
                           int $i$a$-takeIf-FlightDisplayState$Companion$sample$8 = 0;
                           boolean var78 = !Double.isInfinite(var206) && !Double.isNaN(var206);
                           var310 = var234;
                           var314 = var63;
                           var10002 = var65;
                           var10003 = var253;
                           var10004 = var257;
                           var10005 = var263;
                           var10006 = var268;
                           var10007 = var271;
                           var10008 = var275;
                           var10009 = var279;
                           var10010 = var282;
                           var10011 = var78 ? pathRight : null;
                        } else {
                           var10011 = null;
                        }

                        Double var10012;
                        Double var10013;
                        Double var10014;
                        label574: {
                           var10012 = rotorRpm;
                           var10013 = torque;
                           if (fuel != null) {
                              var211 = fuel.doubleValue();
                              Double var285 = var10011;
                              Double var283 = var10010;
                              Double var280 = var10009;
                              Double var276 = var10008;
                              Double var272 = var10007;
                              Double var269 = var10006;
                              double var264 = var10005;
                              double var258 = var10004;
                              double var254 = var10003;
                              var65 = var10002;
                              var63 = var314;
                              var234 = var310;
                              $i$a$-takeIf-FlightDisplayState$Companion$sample$3 = 0;
                              boolean var81 = !Double.isInfinite(var211) && !Double.isNaN(var211);
                              var310 = var234;
                              var314 = var63;
                              var10002 = var65;
                              var10003 = var254;
                              var10004 = var258;
                              var10005 = var264;
                              var10006 = var269;
                              var10007 = var272;
                              var10008 = var276;
                              var10009 = var280;
                              var10010 = var283;
                              var10011 = var285;
                              var10012 = rotorRpm;
                              var10013 = torque;
                              var192 = var81 ? fuel : null;
                              if (var192 != null) {
                                 var10014 = RangesKt.coerceIn(var192, 0.0, 1.0);
                                 break label574;
                              }
                           }

                           var10014 = null;
                        }

                        var201 = y - ground;
                        var211 = var201.doubleValue();
                        Double var287 = var10014;
                        Double var80 = var10013;
                        Double var79 = var10012;
                        Double var286 = var10011;
                        Double var284 = var10010;
                        Double var281 = var10009;
                        Double var277 = var10008;
                        Double var273 = var10007;
                        Double var270 = var10006;
                        double var265 = var10005;
                        double var259 = var10004;
                        double var255 = var10003;
                        var65 = var10002;
                        var63 = var314;
                        var234 = var310;
                        $i$a$-takeIf-FlightDisplayState$Companion$sample$3 = 0;
                        boolean var82 = !Double.isInfinite(var211) && !Double.isNaN(var211);
                        var192 = var82 ? var201 : null;
                        Double var10015 = var192 != null ? RangesKt.coerceAtLeast(var192, 0.0) : null;
                        var201 = Mth.wrapDegrees(vehicle.getYRot() - vehicle.yRotO) * 20.0;
                        var211 = var201.doubleValue();
                        Double var288 = var10015;
                        $i$a$-takeIf-FlightDisplayState$Companion$sample$3 = 0;
                        boolean var83 = !Double.isInfinite(var211) && !Double.isNaN(var211);
                        double var311 = var234;
                        double var315 = var63;
                        var10002 = var65;
                        var10003 = var255;
                        var10004 = var259;
                        var10005 = var265;
                        var10006 = var270;
                        var10007 = var273;
                        var10008 = var277;
                        var10009 = var281;
                        var10010 = var284;
                        var10011 = var286;
                        var10012 = var79;
                        var10013 = var80;
                        var10014 = var287;
                        var10015 = var288;
                        var192 = var83 ? var201 : null;
                        double var10016 = var192 != null ? var192 : 0.0;
                        boolean var10017 = engineRunning;
                        boolean var10018;
                        if (surfaces != null) {
                           boolean var197 = surfaces.getAfterburnerActive();
                           var10018 = var197;
                        } else {
                           var10018 = false;
                        }

                        double var10019;
                        label551: {
                           if (surfaces != null) {
                              float var198 = surfaces.getAirbrake();
                              double var209 = var198;
                              Double var227 = var209;
                              double var231 = var227.doubleValue();
                              boolean var86 = var10018;
                              double var289 = var10016;
                              int $i$a$-takeIf-FlightDisplayState$Companion$sample$12 = 0;
                              boolean var87 = !Double.isInfinite(var231) && !Double.isNaN(var231);
                              var311 = var234;
                              var315 = var63;
                              var10002 = var65;
                              var10003 = var255;
                              var10004 = var259;
                              var10005 = var265;
                              var10006 = var270;
                              var10007 = var273;
                              var10008 = var277;
                              var10009 = var281;
                              var10010 = var284;
                              var10011 = var286;
                              var10012 = var79;
                              var10013 = var80;
                              var10014 = var287;
                              var10015 = var288;
                              var10016 = var289;
                              var10017 = engineRunning;
                              var10018 = var86;
                              Double var221 = var87 ? var227 : null;
                              if (var221 != null) {
                                 double var228 = RangesKt.coerceIn(var221, 0.0, 1.0);
                                 var10019 = var228;
                                 break label551;
                              }
                           }

                           var10019 = 0.0;
                        }

                        double var10021 = AircraftDamageSections.segmented(vehicle)
                           ? AircraftDamageSections.weakestFuselage(vehicle)
                           : (maxHealth > 0.0F ? RangesKt.coerceIn(vehicle.getHealth() / maxHealth, 0.0, 1.0) : 1.0);
                        Long var10022 = level.getDayTime() % 24000L;
                        double[] var199 = new double[]{yaw, var130, var131};
                        boolean var92 = sweepProfile != null && vehicle.isWingSweepSwept();
                        Long var97 = var10022;
                        double var98 = var10021;
                        double var101 = var10019;
                        boolean var103 = var10018;
                        boolean var104 = var10017;
                        double var105 = var10016;
                        Double var107 = var10015;
                        Double var108 = var10014;
                        Double var109 = var10013;
                        Double var110 = var10012;
                        Double var111 = var10011;
                        Double var112 = var10010;
                        Double var113 = var10009;
                        Double var114 = var10008;
                        Double var115 = var10007;
                        Double var116 = var10006;
                        double var117 = var10005;
                        double var119 = var10004;
                        double var121 = var10003;
                        double var123 = var10002;
                        double var125 = var315;
                        double var127 = var311;
                        return new FlightDisplayState(
                           var127,
                           var125,
                           var123,
                           var121,
                           var119,
                           var117,
                           var116,
                           var115,
                           var114,
                           var113,
                           var112,
                           var111,
                           var110,
                           var109,
                           var108,
                           var107,
                           var105,
                           var104,
                           var103,
                           var101,
                           gearx,
                           var98,
                           var97,
                           ammo,
                           var199,
                           sweepFraction,
                           sweepDegrees,
                           var92,
                           isHelicopter,
                           hoverMode,
                           velRightMps,
                           velForwardMps
                        );
                     } else {
                        return null;
                     }
                  }
               } else {
                  return null;
               }
            } else {
               return null;
            }
         }
      }

      @JvmStatic
      @NotNull
      public final Quaterniond orientation(double yaw, double pitch, double roll) {
         Quaterniond var10000 = new Quaterniond().rotateY(Math.toRadians(-yaw)).rotateX(Math.toRadians(pitch)).rotateZ(Math.toRadians(roll));
         Intrinsics.checkNotNullExpressionValue(var10000, "rotateZ(...)");
         return var10000;
      }

      @NotNull
      public final double[] attitude$superbwarfare(double yaw, double pitch, double roll) {
         Quaterniond q = this.orientation(yaw, pitch, roll);
         Vector3d forward = q.transform(new Vector3d(0.0, 0.0, 1.0));
         Vector3d left = q.transform(new Vector3d(1.0, 0.0, 0.0));
         Vector3d up = q.transform(new Vector3d(0.0, 1.0, 0.0));
         double pitchUp = Math.toDegrees(Math.asin(RangesKt.coerceIn(forward.y, -1.0, 1.0)));
         boolean vertical = Math.abs(forward.y) > 0.9995;
         double bank = vertical ? roll : Math.toDegrees(Math.atan2(left.y, up.y));
         double heading = vertical ? yaw : Math.toDegrees(Math.atan2(-forward.x, forward.z));
         return new double[]{pitchUp, bank, heading};
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
