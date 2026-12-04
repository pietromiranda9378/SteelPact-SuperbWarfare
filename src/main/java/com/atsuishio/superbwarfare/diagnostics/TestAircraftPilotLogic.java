package com.atsuishio.superbwarfare.diagnostics;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingHandlingProfile;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TestAircraftPilotLogic {
   @NotNull
   public static final TestAircraftPilotLogic INSTANCE = new TestAircraftPilotLogic();
   public static final double DT = 0.05;
   @NotNull
   private static final double[] LOOKAHEAD_SECONDS;
   public static final double TERRAIN_CLEARANCE = 45.0;
   public static final double TIME_TO_IMPACT_SECONDS = 6.0;
   public static final double HARD_FLOOR = 35.0;
   public static final double PULL_UP_RELEASE = 60.0;
   public static final double STALL_ENTER = 1.35;
   public static final double STALL_EXIT = 1.6;
   public static final double PULL_UP_AOA = 0.85;
   public static final double FIGHTER_BANK = 85.0;
   public static final double BOMBER_BANK = 60.0;

   private TestAircraftPilotLogic() {
   }

   @NotNull
   public final double[] getLOOKAHEAD_SECONDS() {
      return LOOKAHEAD_SECONDS;
   }

   public final double yawOf(double dx, double dz) {
      return Math.toDegrees(Math.atan2(-dx, dz));
   }

   public final double wrap(double degrees) {
      double r = degrees % 360.0;
      return r > 180.0 ? r - 360.0 : (r <= -180.0 ? r + 360.0 : r);
   }

   public final boolean terrainThreat(@NotNull TestAircraftPilotLogic.Sensors s) {
      Intrinsics.checkNotNullParameter(s, "s");
      double highest = s.getTerrainBelow();
      double[] var4 = LOOKAHEAD_SECONDS;
      int var5 = 0;

      for (int var6 = var4.length; var5 < var6; var5++) {
         double t = var4[var5];
         Double var10000 = ArraysKt.getOrNull(s.getTerrainAhead(), var5);
         if (var10000 != null) {
            double ground = var10000;
            if (!Double.isInfinite(ground) && !Double.isNaN(ground)) {
               highest = Math.max(highest, ground);
               if (s.getY() + s.getVy() * t - ground < 45.0) {
                  return true;
               }
            }
         }
      }

      return s.getVy() < 0.0 && (s.getY() - highest) / -s.getVy() < 6.0;
   }

   public final boolean belowFloor(@NotNull TestAircraftPilotLogic.Sensors s) {
      Intrinsics.checkNotNullParameter(s, "s");
      return s.getY() - s.getTerrainBelow() < 35.0;
   }

   public final boolean stallRecovering(double speed, double stallSpeed, boolean stalled, boolean recovering) {
      return !stalled && !(speed < 1.35 * stallSpeed) ? (speed > 1.6 * stallSpeed ? false : recovering) : true;
   }

   public final double ceiling(double anchorY, double worldMaxY) {
      return Math.min(anchorY + 300.0, worldMaxY - 30.0);
   }

   public final double loadBankLimit(double speed, double stallSpeed) {
      if (stallSpeed <= 0.0) {
         return 80.0;
      } else {
         double load = 0.8 * (speed / stallSpeed) * (speed / stallSpeed);
         return load <= 1.0 ? 0.0 : RangesKt.coerceAtMost(Math.toDegrees(Math.acos(1.0 / load)), 88.0);
      }
   }

   public final double bankLimit(double speed, @NotNull TestAircraftPilotLogic.Airframe a) {
      Intrinsics.checkNotNullParameter(a, "a");
      return Math.min(
         a.getMaxBank(), Math.min(this.loadBankLimit(speed, a.getStallSpeed()), Math.toDegrees(Math.acos(1.0 / Math.max(1.0, 0.95 * a.getMaxLoad()))))
      );
   }

   public final double inversePitchCurve(double fraction, double linear) {
      double f = RangesKt.coerceIn(fraction, -1.0, 1.0);
      if (linear >= 1.0) {
         return f;
      } else {
         double quadratic = 1.0 - linear;
         double e = (-linear + Math.sqrt(linear * linear + 4.0 * quadratic * Math.abs(f))) / (2.0 * quadratic);
         return Math.signum(f) * RangesKt.coerceIn(e, 0.0, 1.0);
      }
   }

   public final double rollToward(double bankTarget, @NotNull TestAircraftPilotLogic.Sensors s, @NotNull TestAircraftPilotLogic.Airframe a) {
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(a, "a");
      if (a.getRollRate() <= 1.0E-6) {
         return 0.0;
      } else {
         double error = this.wrap(s.getRoll() - bankTarget);
         double wanted = 3.0 * (error - s.getRollRate() * 0.25);
         return RangesKt.coerceIn(wanted / a.getRollRate(), -1.0, 1.0);
      }
   }

   public final double coordinate(@NotNull TestAircraftPilotLogic.Sensors s) {
      Intrinsics.checkNotNullParameter(s, "s");
      return RangesKt.coerceIn(0.08 * s.getSideslip(), -0.6, 0.6);
   }

   public final double turnRadius(double speed, double gravity, double bankDegrees) {
      return speed * speed / (gravity * Math.tan(Math.toRadians(bankDegrees)));
   }

   @NotNull
   public final TestAircraftArea reachableArea(
      @NotNull TestAircraftArea area, @NotNull TestAircraftPilotLogic.Sensors s, @NotNull TestAircraftPilotLogic.Airframe a
   ) {
      Intrinsics.checkNotNullParameter(area, "area");
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(a, "a");
      double speed = Math.max(s.getSpeed(), a.getStallSpeed());
      double radius = this.turnRadius(speed, a.getGravity(), Math.max(1.0, this.bankLimit(speed, a)));
      double orbit = Math.max(area.getOrbitRadius(), 1.2 * radius);
      return TestAircraftArea.copy$default(area, 0.0, 0.0, 0.0, orbit, Math.max(area.getLeashRadius(), orbit + 600.0), 0.0, 0.0, 103, null);
   }

   public final double bankTarget(
      @NotNull TestAircraftPilotLogic.Goal goal, @NotNull TestAircraftPilotLogic.Sensors s, @NotNull TestAircraftPilotLogic.Airframe a
   ) {
      Intrinsics.checkNotNullParameter(goal, "goal");
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(a, "a");
      double headingError = this.wrap(goal.getHeading() - s.getTrack());
      if (Math.abs(headingError) > 135.0 && Math.abs(s.getRoll()) > 20.0 && s.getRoll() * headingError < 0.0) {
         headingError += Math.signum(s.getRoll()) * 360.0;
      }

      double limit = Math.min(goal.getMaxBank(), this.bankLimit(Math.max(s.getSpeed(), 1.0), a));
      return RangesKt.coerceIn((a.getFighter() ? 2.5 : 1.5) * headingError, -limit, limit);
   }

   @NotNull
   public final TestAircraftPilotLogic.Controls steer(
      @NotNull TestAircraftPilotLogic.Goal goal, @NotNull TestAircraftPilotLogic.Sensors s, @NotNull TestAircraftPilotLogic.Airframe a, double previousGamma
   ) {
      Intrinsics.checkNotNullParameter(goal, "goal");
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(a, "a");
      double speed = Math.max(s.getSpeed(), 1.0);
      double bankTarget = this.bankTarget(goal, s, a);
      double aileron = this.rollToward(bankTarget, s, a);
      double sinkLimit = Math.max(0.0, s.getY() - s.getTerrainBelow() - 45.0 - 5.0) / ArraysKt.last(LOOKAHEAD_SECONDS);
      double lowestGamma = Math.toDegrees(Math.asin(RangesKt.coerceIn(sinkLimit / speed, 0.0, 0.95)));
      Double var10000 = goal.getGamma();
      double var37;
      if (var10000 != null) {
         var37 = var10000;
      } else {
         TestAircraftPilotLogic $this$steer_u24lambda_u240 = this;
         int $i$a$-run-TestAircraftPilotLogic$steer$gammaTarget$1 = 0;
         double climbRate = RangesKt.coerceIn(0.35 * (goal.getAltitude() - s.getY()), -0.35 * speed, 0.5 * speed);
         var37 = Math.toDegrees(Math.asin(RangesKt.coerceIn(climbRate / speed, -0.95, 0.95)));
      }

      double gammaTarget = RangesKt.coerceIn(var37, -Math.min(a.getMaxDive(), lowestGamma), a.getMaxClimb());
      double gamma = s.getGamma();
      double gammaRate = (gamma - previousGamma) / 0.05;
      if (Math.abs(s.getRoll()) > 100.0) {
         var37 = 0.0;
      } else {
         double bank = Math.toRadians(Math.min(Math.abs(s.getRoll()), 86.0));
         double cosBank = Math.max(Math.cos(bank), 0.3);
         double turn = Math.toDegrees(a.getGravity() / speed * Math.sin(bank) * Math.tan(bank)) * Math.cos(Math.toRadians(gamma));
         double correction = (1.2 * (gammaTarget - gamma) - 0.35 * gammaRate) / cosBank;
         double pitchRate = turn + (Math.abs(s.getRoll()) > 45.0 ? Math.max(correction, -0.5 * turn) : correction);
         var37 = a.getPitchRate() <= 1.0E-6
            ? 0.0
            : RangesKt.coerceIn(this.inversePitchCurve(pitchRate / a.getPitchRate(), a.getPitchLinearFraction()), -0.6, a.getMaxPull());
      }

      double elevator = var37;
      boolean afterburner = goal.getAfterburner()
         || gammaTarget > 4.0
         || speed < a.getCruiseSpeed()
         || Math.abs(bankTarget) > 45.0 && speed < 1.1 * a.getCruiseSpeed();
      return new TestAircraftPilotLogic.Controls(elevator, aileron, this.coordinate(s), afterburner, "steer");
   }

   public final double pullUpClimb(@NotNull TestAircraftPilotLogic.Airframe a) {
      Intrinsics.checkNotNullParameter(a, "a");
      return a.getFighter() ? 45.0 : 20.0;
   }

   @NotNull
   public final TestAircraftPilotLogic.Controls pullUp(@NotNull TestAircraftPilotLogic.Sensors s, @NotNull TestAircraftPilotLogic.Airframe a, boolean threat) {
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(a, "a");
      double climbLimit = RangesKt.coerceIn((this.pullUpClimb(a) - s.getGamma()) / 20.0, -0.3, 1.0);
      double elevator = Math.abs(s.getRoll()) < 60.0 ? Math.min(1.0, climbLimit) : (Math.abs(s.getRoll()) < 100.0 ? Math.min(0.3, climbLimit) : 0.0);
      double aoaLimit = 0.85 * a.getStallAngle();
      if (s.getStalled() || s.getAngleOfAttack() > aoaLimit - 2.0) {
         double excess = RangesKt.coerceIn((s.getAngleOfAttack() - (aoaLimit - 2.0)) / 4.0, 0.0, 1.0);
         elevator = Math.min(elevator, 1.0 - 0.9 * excess);
         if (s.getStalled()) {
            elevator = Math.min(elevator, 0.1);
         }
      }

      if (threat) {
         elevator = Math.max(elevator, 0.0);
      }

      return new TestAircraftPilotLogic.Controls(elevator, this.rollToward(0.0, s, a), this.coordinate(s), true, "pull-up");
   }

   @NotNull
   public final TestAircraftPilotLogic.Controls unload(@NotNull TestAircraftPilotLogic.Sensors s, @NotNull TestAircraftPilotLogic.Airframe a) {
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(a, "a");
      double noseUp = -s.getPitch();
      double elevator = RangesKt.coerceIn(0.06 * (-5.0 - noseUp), -0.6, 0.25);
      if (s.getAngleOfAttack() > 0.6 * a.getStallAngle()) {
         elevator = Math.min(elevator, 0.0);
      }

      return new TestAircraftPilotLogic.Controls(elevator, this.rollToward(0.0, s, a), this.coordinate(s), true, "unload");
   }

   public final double cruiseSpeed(@NotNull FixedWingHandlingProfile handling) {
      Intrinsics.checkNotNullParameter(handling, "handling");
      double floor = 1.6 * handling.getLiftReferenceSpeedMps();
      double top = Math.min(handling.getMaximumSpeedMps(), handling.getEffectiveSoftSpeedLimitMps());
      return RangesKt.coerceAtMost(Math.max(floor, 0.7 * top), Math.max(handling.getMaximumSpeedMps(), floor));
   }

   @NotNull
   public final TestAircraftPilotLogic.Airframe airframe(@NotNull FixedWingHandlingProfile handling, double density, double speedSquared, boolean fighter) {
      Intrinsics.checkNotNullParameter(handling, "handling");
      double minimum = handling.getMinimumControlSpeedMps() * handling.getMinimumControlSpeedMps();
      double pressure = RangesKt.coerceIn((density * speedSquared - minimum) / (handling.getTrimSpeedMps() * handling.getTrimSpeedMps() - minimum), 0.0, 1.0);
      return new TestAircraftPilotLogic.Airframe(
         handling.getLiftReferenceSpeedMps(),
         this.cruiseSpeed(handling),
         handling.getGamePitchRateDegreesPerSecond() * handling.pitchAirflowAuthority(speedSquared, density),
         handling.getGameRollRateDegreesPerSecond() * pressure * pressure * (3.0 - 2.0 * pressure),
         handling.getPitchResponseLinearFraction(),
         handling.getStallAngleDegrees(),
         handling.getGravityMps2(),
         fighter,
         handling.getMaximumLoadFactor()
      );
   }

   @NotNull
   public final TestAircraftPilotLogic.Controls limitRates(@NotNull TestAircraftPilotLogic.Controls next, @Nullable TestAircraftPilotLogic.Controls previous) {
      Intrinsics.checkNotNullParameter(next, "next");
      return previous == null
         ? next
         : TestAircraftPilotLogic.Controls.copy$default(
            next,
            limitRates$step(next.getElevator(), previous.getElevator(), 0.15),
            limitRates$step(next.getAileron(), previous.getAileron(), 0.25),
            limitRates$step(next.getRudder(), previous.getRudder(), 0.1),
            false,
            null,
            24,
            null
         );
   }

   private static final double limitRates$step(double to, double from, double limit) {
      return from + RangesKt.coerceIn(to - from, -limit, limit);
   }

   static {
      double[] var0 = new double[]{1.0, 2.0, 4.0, 6.0};
      LOOKAHEAD_SECONDS = var0;
   }

      public static final class Airframe {
      private final double stallSpeed;
      private final double cruiseSpeed;
      private final double pitchRate;
      private final double rollRate;
      private final double pitchLinearFraction;
      private final double stallAngle;
      private final double gravity;
      private final boolean fighter;
      private final double maxLoad;

      public Airframe(
         double stallSpeed,
         double cruiseSpeed,
         double pitchRate,
         double rollRate,
         double pitchLinearFraction,
         double stallAngle,
         double gravity,
         boolean fighter,
         double maxLoad
      ) {
         this.stallSpeed = stallSpeed;
         this.cruiseSpeed = cruiseSpeed;
         this.pitchRate = pitchRate;
         this.rollRate = rollRate;
         this.pitchLinearFraction = pitchLinearFraction;
         this.stallAngle = stallAngle;
         this.gravity = gravity;
         this.fighter = fighter;
         this.maxLoad = maxLoad;
      }

      // $VF: synthetic method
      public Airframe(
         double var1,
         double var3,
         double var5,
         double var7,
         double var9,
         double var11,
         double var13,
         boolean var15,
         double var16,
         int var18,
         DefaultConstructorMarker var19
      ) {
         if ((var18 & 256) != 0) {
            var16 = 7.5;
         }

         this(var1, var3, var5, var7, var9, var11, var13, var15, var16);
      }

      public final double getStallSpeed() {
         return this.stallSpeed;
      }

      public final double getCruiseSpeed() {
         return this.cruiseSpeed;
      }

      public final double getPitchRate() {
         return this.pitchRate;
      }

      public final double getRollRate() {
         return this.rollRate;
      }

      public final double getPitchLinearFraction() {
         return this.pitchLinearFraction;
      }

      public final double getStallAngle() {
         return this.stallAngle;
      }

      public final double getGravity() {
         return this.gravity;
      }

      public final boolean getFighter() {
         return this.fighter;
      }

      public final double getMaxLoad() {
         return this.maxLoad;
      }

      public final double getMaxBank() {
         return this.fighter ? 85.0 : 60.0;
      }

      public final double getMaxClimb() {
         return this.fighter ? 35.0 : 12.0;
      }

      public final double getMaxDive() {
         return this.fighter ? 20.0 : 8.0;
      }

      public final double getMaxPull() {
         return this.fighter ? 1.0 : 0.55;
      }

      public final double component1() {
         return this.stallSpeed;
      }

      public final double component2() {
         return this.cruiseSpeed;
      }

      public final double component3() {
         return this.pitchRate;
      }

      public final double component4() {
         return this.rollRate;
      }

      public final double component5() {
         return this.pitchLinearFraction;
      }

      public final double component6() {
         return this.stallAngle;
      }

      public final double component7() {
         return this.gravity;
      }

      public final boolean component8() {
         return this.fighter;
      }

      public final double component9() {
         return this.maxLoad;
      }

      @NotNull
      public final TestAircraftPilotLogic.Airframe copy(
         double stallSpeed,
         double cruiseSpeed,
         double pitchRate,
         double rollRate,
         double pitchLinearFraction,
         double stallAngle,
         double gravity,
         boolean fighter,
         double maxLoad
      ) {
         return new TestAircraftPilotLogic.Airframe(stallSpeed, cruiseSpeed, pitchRate, rollRate, pitchLinearFraction, stallAngle, gravity, fighter, maxLoad);
      }

      // $VF: synthetic method
      public static TestAircraftPilotLogic.Airframe copy$default(
         TestAircraftPilotLogic.Airframe var0,
         double var1,
         double var3,
         double var5,
         double var7,
         double var9,
         double var11,
         double var13,
         boolean var15,
         double var16,
         int var18,
         Object var19
      ) {
         if ((var18 & 1) != 0) {
            var1 = var0.stallSpeed;
         }

         if ((var18 & 2) != 0) {
            var3 = var0.cruiseSpeed;
         }

         if ((var18 & 4) != 0) {
            var5 = var0.pitchRate;
         }

         if ((var18 & 8) != 0) {
            var7 = var0.rollRate;
         }

         if ((var18 & 16) != 0) {
            var9 = var0.pitchLinearFraction;
         }

         if ((var18 & 32) != 0) {
            var11 = var0.stallAngle;
         }

         if ((var18 & 64) != 0) {
            var13 = var0.gravity;
         }

         if ((var18 & 128) != 0) {
            var15 = var0.fighter;
         }

         if ((var18 & 256) != 0) {
            var16 = var0.maxLoad;
         }

         return var0.copy(var1, var3, var5, var7, var9, var11, var13, var15, var16);
      }

      @NotNull
      @Override
      public String toString() {
         return "Airframe(stallSpeed="
            + this.stallSpeed
            + ", cruiseSpeed="
            + this.cruiseSpeed
            + ", pitchRate="
            + this.pitchRate
            + ", rollRate="
            + this.rollRate
            + ", pitchLinearFraction="
            + this.pitchLinearFraction
            + ", stallAngle="
            + this.stallAngle
            + ", gravity="
            + this.gravity
            + ", fighter="
            + this.fighter
            + ", maxLoad="
            + this.maxLoad
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.stallSpeed);
         result = result * 31 + Double.hashCode(this.cruiseSpeed);
         result = result * 31 + Double.hashCode(this.pitchRate);
         result = result * 31 + Double.hashCode(this.rollRate);
         result = result * 31 + Double.hashCode(this.pitchLinearFraction);
         result = result * 31 + Double.hashCode(this.stallAngle);
         result = result * 31 + Double.hashCode(this.gravity);
         result = result * 31 + Boolean.hashCode(this.fighter);
         return result * 31 + Double.hashCode(this.maxLoad);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof TestAircraftPilotLogic.Airframe var2)) {
            return false;
         } else if (Double.compare(this.stallSpeed, var2.stallSpeed) != 0) {
            return false;
         } else if (Double.compare(this.cruiseSpeed, var2.cruiseSpeed) != 0) {
            return false;
         } else if (Double.compare(this.pitchRate, var2.pitchRate) != 0) {
            return false;
         } else if (Double.compare(this.rollRate, var2.rollRate) != 0) {
            return false;
         } else if (Double.compare(this.pitchLinearFraction, var2.pitchLinearFraction) != 0) {
            return false;
         } else if (Double.compare(this.stallAngle, var2.stallAngle) != 0) {
            return false;
         } else if (Double.compare(this.gravity, var2.gravity) != 0) {
            return false;
         } else {
            return this.fighter != var2.fighter ? false : Double.compare(this.maxLoad, var2.maxLoad) == 0;
         }
      }
   }

      public static final class Controls {
      private final double elevator;
      private final double aileron;
      private final double rudder;
      private final boolean afterburner;
      @NotNull
      private final String mode;

      public Controls(double elevator, double aileron, double rudder, boolean afterburner, @NotNull String mode) {
         Intrinsics.checkNotNullParameter(mode, "mode");
         super();
         this.elevator = elevator;
         this.aileron = aileron;
         this.rudder = rudder;
         this.afterburner = afterburner;
         this.mode = mode;
      }

      public final double getElevator() {
         return this.elevator;
      }

      public final double getAileron() {
         return this.aileron;
      }

      public final double getRudder() {
         return this.rudder;
      }

      public final boolean getAfterburner() {
         return this.afterburner;
      }

      @NotNull
      public final String getMode() {
         return this.mode;
      }

      public final boolean finite() {
         double var1 = this.elevator;
         if (!Double.isInfinite(var1) && !Double.isNaN(var1)) {
            var1 = this.aileron;
            if (!Double.isInfinite(var1) && !Double.isNaN(var1)) {
               var1 = this.rudder;
               if (!Double.isInfinite(var1) && !Double.isNaN(var1)) {
                  var1 = this.elevator;
                  if (-1.0 <= var1 ? var1 <= 1.0 : false) {
                     var1 = this.aileron;
                     if (-1.0 <= var1 ? var1 <= 1.0 : false) {
                        var1 = this.rudder;
                        if (-1.0 <= var1 ? var1 <= 1.0 : false) {
                           return true;
                        }
                     }
                  }
               }
            }
         }

         return false;
      }

      public final double component1() {
         return this.elevator;
      }

      public final double component2() {
         return this.aileron;
      }

      public final double component3() {
         return this.rudder;
      }

      public final boolean component4() {
         return this.afterburner;
      }

      @NotNull
      public final String component5() {
         return this.mode;
      }

      @NotNull
      public final TestAircraftPilotLogic.Controls copy(double elevator, double aileron, double rudder, boolean afterburner, @NotNull String mode) {
         Intrinsics.checkNotNullParameter(mode, "mode");
         return new TestAircraftPilotLogic.Controls(elevator, aileron, rudder, afterburner, mode);
      }

      // $VF: synthetic method
      public static TestAircraftPilotLogic.Controls copy$default(
         TestAircraftPilotLogic.Controls var0, double var1, double var3, double var5, boolean var7, String var8, int var9, Object var10
      ) {
         if ((var9 & 1) != 0) {
            var1 = var0.elevator;
         }

         if ((var9 & 2) != 0) {
            var3 = var0.aileron;
         }

         if ((var9 & 4) != 0) {
            var5 = var0.rudder;
         }

         if ((var9 & 8) != 0) {
            var7 = var0.afterburner;
         }

         if ((var9 & 16) != 0) {
            var8 = var0.mode;
         }

         return var0.copy(var1, var3, var5, var7, var8);
      }

      @NotNull
      @Override
      public String toString() {
         return "Controls(elevator="
            + this.elevator
            + ", aileron="
            + this.aileron
            + ", rudder="
            + this.rudder
            + ", afterburner="
            + this.afterburner
            + ", mode="
            + this.mode
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.elevator);
         result = result * 31 + Double.hashCode(this.aileron);
         result = result * 31 + Double.hashCode(this.rudder);
         result = result * 31 + Boolean.hashCode(this.afterburner);
         return result * 31 + this.mode.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof TestAircraftPilotLogic.Controls var2)) {
            return false;
         } else if (Double.compare(this.elevator, var2.elevator) != 0) {
            return false;
         } else if (Double.compare(this.aileron, var2.aileron) != 0) {
            return false;
         } else if (Double.compare(this.rudder, var2.rudder) != 0) {
            return false;
         } else {
            return this.afterburner != var2.afterburner ? false : Intrinsics.areEqual(this.mode, var2.mode);
         }
      }
   }

      public static final class Goal {
      private final double heading;
      private final double altitude;
      @Nullable
      private final Double gamma;
      private final double maxBank;
      private final boolean afterburner;

      public Goal(double heading, double altitude, @Nullable Double gamma, double maxBank, boolean afterburner) {
         this.heading = heading;
         this.altitude = altitude;
         this.gamma = gamma;
         this.maxBank = maxBank;
         this.afterburner = afterburner;
      }

      // $VF: synthetic method
      public Goal(double var1, double var3, Double var5, double var6, boolean var8, int var9, DefaultConstructorMarker var10) {
         if ((var9 & 4) != 0) {
            var5 = null;
         }

         if ((var9 & 16) != 0) {
            var8 = false;
         }

         this(var1, var3, var5, var6, var8);
      }

      public final double getHeading() {
         return this.heading;
      }

      public final double getAltitude() {
         return this.altitude;
      }

      @Nullable
      public final Double getGamma() {
         return this.gamma;
      }

      public final double getMaxBank() {
         return this.maxBank;
      }

      public final boolean getAfterburner() {
         return this.afterburner;
      }

      public final double component1() {
         return this.heading;
      }

      public final double component2() {
         return this.altitude;
      }

      @Nullable
      public final Double component3() {
         return this.gamma;
      }

      public final double component4() {
         return this.maxBank;
      }

      public final boolean component5() {
         return this.afterburner;
      }

      @NotNull
      public final TestAircraftPilotLogic.Goal copy(double heading, double altitude, @Nullable Double gamma, double maxBank, boolean afterburner) {
         return new TestAircraftPilotLogic.Goal(heading, altitude, gamma, maxBank, afterburner);
      }

      // $VF: synthetic method
      public static TestAircraftPilotLogic.Goal copy$default(
         TestAircraftPilotLogic.Goal var0, double var1, double var3, Double var5, double var6, boolean var8, int var9, Object var10
      ) {
         if ((var9 & 1) != 0) {
            var1 = var0.heading;
         }

         if ((var9 & 2) != 0) {
            var3 = var0.altitude;
         }

         if ((var9 & 4) != 0) {
            var5 = var0.gamma;
         }

         if ((var9 & 8) != 0) {
            var6 = var0.maxBank;
         }

         if ((var9 & 16) != 0) {
            var8 = var0.afterburner;
         }

         return var0.copy(var1, var3, var5, var6, var8);
      }

      @NotNull
      @Override
      public String toString() {
         return "Goal(heading="
            + this.heading
            + ", altitude="
            + this.altitude
            + ", gamma="
            + this.gamma
            + ", maxBank="
            + this.maxBank
            + ", afterburner="
            + this.afterburner
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.heading);
         result = result * 31 + Double.hashCode(this.altitude);
         result = result * 31 + (this.gamma == null ? 0 : this.gamma.hashCode());
         result = result * 31 + Double.hashCode(this.maxBank);
         return result * 31 + Boolean.hashCode(this.afterburner);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof TestAircraftPilotLogic.Goal var2)) {
            return false;
         } else if (Double.compare(this.heading, var2.heading) != 0) {
            return false;
         } else if (Double.compare(this.altitude, var2.altitude) != 0) {
            return false;
         } else if (!Intrinsics.areEqual(this.gamma, var2.gamma)) {
            return false;
         } else {
            return Double.compare(this.maxBank, var2.maxBank) != 0 ? false : this.afterburner == var2.afterburner;
         }
      }
   }

         public static final class Sensors {
      private final double x;
      private final double y;
      private final double z;
      private final double vx;
      private final double vy;
      private final double vz;
      private final double yaw;
      private final double pitch;
      private final double roll;
      private final double rollRate;
      private final double sideslip;
      private final double angleOfAttack;
      private final boolean stalled;
      private final double terrainBelow;
      @NotNull
      private final double[] terrainAhead;

      public Sensors(
         double x,
         double y,
         double z,
         double vx,
         double vy,
         double vz,
         double yaw,
         double pitch,
         double roll,
         double rollRate,
         double sideslip,
         double angleOfAttack,
         boolean stalled,
         double terrainBelow,
         @NotNull double[] terrainAhead
      ) {
         Intrinsics.checkNotNullParameter(terrainAhead, "terrainAhead");
         super();
         this.x = x;
         this.y = y;
         this.z = z;
         this.vx = vx;
         this.vy = vy;
         this.vz = vz;
         this.yaw = yaw;
         this.pitch = pitch;
         this.roll = roll;
         this.rollRate = rollRate;
         this.sideslip = sideslip;
         this.angleOfAttack = angleOfAttack;
         this.stalled = stalled;
         this.terrainBelow = terrainBelow;
         this.terrainAhead = terrainAhead;
      }

      public final double getX() {
         return this.x;
      }

      public final double getY() {
         return this.y;
      }

      public final double getZ() {
         return this.z;
      }

      public final double getVx() {
         return this.vx;
      }

      public final double getVy() {
         return this.vy;
      }

      public final double getVz() {
         return this.vz;
      }

      public final double getYaw() {
         return this.yaw;
      }

      public final double getPitch() {
         return this.pitch;
      }

      public final double getRoll() {
         return this.roll;
      }

      public final double getRollRate() {
         return this.rollRate;
      }

      public final double getSideslip() {
         return this.sideslip;
      }

      public final double getAngleOfAttack() {
         return this.angleOfAttack;
      }

      public final boolean getStalled() {
         return this.stalled;
      }

      public final double getTerrainBelow() {
         return this.terrainBelow;
      }

      @NotNull
      public final double[] getTerrainAhead() {
         return this.terrainAhead;
      }

      public final double getSpeed() {
         return Math.sqrt(this.vx * this.vx + this.vy * this.vy + this.vz * this.vz);
      }

      public final double getHorizontalSpeed() {
         return Math.sqrt(this.vx * this.vx + this.vz * this.vz);
      }

      public final double getTrack() {
         return this.getHorizontalSpeed() > 1.0 ? TestAircraftPilotLogic.INSTANCE.yawOf(this.vx, this.vz) : this.yaw;
      }

      public final double getGamma() {
         return Math.toDegrees(Math.atan2(this.vy, this.getHorizontalSpeed()));
      }

      public final boolean finite() {
         Double[] $this$all$iv = new Double[]{
            this.x,
            this.y,
            this.z,
            this.vx,
            this.vy,
            this.vz,
            this.yaw,
            this.pitch,
            this.roll,
            this.rollRate,
            this.sideslip,
            this.angleOfAttack,
            this.terrainBelow
         };
         var var10 = CollectionsKt.listOf($this$all$iv);
         int $i$f$all = 0;
         boolean var10000;
         if (var10 instanceof Collection && ((Collection)var10).isEmpty()) {
            var10000 = true;
         } else {
            Iterator var3 = var10.iterator();

            while (true) {
               if (!var3.hasNext()) {
                  var10000 = true;
                  break;
               }

               Object element$iv = var3.next();
               double p0 = ((Number)element$iv).doubleValue();
               int $i$a$-all-TestAircraftPilotLogic$Sensors$finite$1 = 0;
               if (Double.isInfinite(p0) || Double.isNaN(p0)) {
                  var10000 = false;
                  break;
               }
            }
         }

         return var10000;
      }

      public final double component1() {
         return this.x;
      }

      public final double component2() {
         return this.y;
      }

      public final double component3() {
         return this.z;
      }

      public final double component4() {
         return this.vx;
      }

      public final double component5() {
         return this.vy;
      }

      public final double component6() {
         return this.vz;
      }

      public final double component7() {
         return this.yaw;
      }

      public final double component8() {
         return this.pitch;
      }

      public final double component9() {
         return this.roll;
      }

      public final double component10() {
         return this.rollRate;
      }

      public final double component11() {
         return this.sideslip;
      }

      public final double component12() {
         return this.angleOfAttack;
      }

      public final boolean component13() {
         return this.stalled;
      }

      public final double component14() {
         return this.terrainBelow;
      }

      @NotNull
      public final double[] component15() {
         return this.terrainAhead;
      }

      @NotNull
      public final TestAircraftPilotLogic.Sensors copy(
         double x,
         double y,
         double z,
         double vx,
         double vy,
         double vz,
         double yaw,
         double pitch,
         double roll,
         double rollRate,
         double sideslip,
         double angleOfAttack,
         boolean stalled,
         double terrainBelow,
         @NotNull double[] terrainAhead
      ) {
         Intrinsics.checkNotNullParameter(terrainAhead, "terrainAhead");
         return new TestAircraftPilotLogic.Sensors(
            x, y, z, vx, vy, vz, yaw, pitch, roll, rollRate, sideslip, angleOfAttack, stalled, terrainBelow, terrainAhead
         );
      }

      // $VF: synthetic method
      public static TestAircraftPilotLogic.Sensors copy$default(
         TestAircraftPilotLogic.Sensors var0,
         double var1,
         double var3,
         double var5,
         double var7,
         double var9,
         double var11,
         double var13,
         double var15,
         double var17,
         double var19,
         double var21,
         double var23,
         boolean var25,
         double var26,
         double[] var28,
         int var29,
         Object var30
      ) {
         if ((var29 & 1) != 0) {
            var1 = var0.x;
         }

         if ((var29 & 2) != 0) {
            var3 = var0.y;
         }

         if ((var29 & 4) != 0) {
            var5 = var0.z;
         }

         if ((var29 & 8) != 0) {
            var7 = var0.vx;
         }

         if ((var29 & 16) != 0) {
            var9 = var0.vy;
         }

         if ((var29 & 32) != 0) {
            var11 = var0.vz;
         }

         if ((var29 & 64) != 0) {
            var13 = var0.yaw;
         }

         if ((var29 & 128) != 0) {
            var15 = var0.pitch;
         }

         if ((var29 & 256) != 0) {
            var17 = var0.roll;
         }

         if ((var29 & 512) != 0) {
            var19 = var0.rollRate;
         }

         if ((var29 & 1024) != 0) {
            var21 = var0.sideslip;
         }

         if ((var29 & 2048) != 0) {
            var23 = var0.angleOfAttack;
         }

         if ((var29 & 4096) != 0) {
            var25 = var0.stalled;
         }

         if ((var29 & 8192) != 0) {
            var26 = var0.terrainBelow;
         }

         if ((var29 & 16384) != 0) {
            var28 = var0.terrainAhead;
         }

         return var0.copy(var1, var3, var5, var7, var9, var11, var13, var15, var17, var19, var21, var23, var25, var26, var28);
      }

      @NotNull
      @Override
      public String toString() {
         return "Sensors(x="
            + this.x
            + ", y="
            + this.y
            + ", z="
            + this.z
            + ", vx="
            + this.vx
            + ", vy="
            + this.vy
            + ", vz="
            + this.vz
            + ", yaw="
            + this.yaw
            + ", pitch="
            + this.pitch
            + ", roll="
            + this.roll
            + ", rollRate="
            + this.rollRate
            + ", sideslip="
            + this.sideslip
            + ", angleOfAttack="
            + this.angleOfAttack
            + ", stalled="
            + this.stalled
            + ", terrainBelow="
            + this.terrainBelow
            + ", terrainAhead="
            + Arrays.toString(this.terrainAhead)
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.x);
         result = result * 31 + Double.hashCode(this.y);
         result = result * 31 + Double.hashCode(this.z);
         result = result * 31 + Double.hashCode(this.vx);
         result = result * 31 + Double.hashCode(this.vy);
         result = result * 31 + Double.hashCode(this.vz);
         result = result * 31 + Double.hashCode(this.yaw);
         result = result * 31 + Double.hashCode(this.pitch);
         result = result * 31 + Double.hashCode(this.roll);
         result = result * 31 + Double.hashCode(this.rollRate);
         result = result * 31 + Double.hashCode(this.sideslip);
         result = result * 31 + Double.hashCode(this.angleOfAttack);
         result = result * 31 + Boolean.hashCode(this.stalled);
         result = result * 31 + Double.hashCode(this.terrainBelow);
         return result * 31 + Arrays.hashCode(this.terrainAhead);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof TestAircraftPilotLogic.Sensors var2)) {
            return false;
         } else if (Double.compare(this.x, var2.x) != 0) {
            return false;
         } else if (Double.compare(this.y, var2.y) != 0) {
            return false;
         } else if (Double.compare(this.z, var2.z) != 0) {
            return false;
         } else if (Double.compare(this.vx, var2.vx) != 0) {
            return false;
         } else if (Double.compare(this.vy, var2.vy) != 0) {
            return false;
         } else if (Double.compare(this.vz, var2.vz) != 0) {
            return false;
         } else if (Double.compare(this.yaw, var2.yaw) != 0) {
            return false;
         } else if (Double.compare(this.pitch, var2.pitch) != 0) {
            return false;
         } else if (Double.compare(this.roll, var2.roll) != 0) {
            return false;
         } else if (Double.compare(this.rollRate, var2.rollRate) != 0) {
            return false;
         } else if (Double.compare(this.sideslip, var2.sideslip) != 0) {
            return false;
         } else if (Double.compare(this.angleOfAttack, var2.angleOfAttack) != 0) {
            return false;
         } else if (this.stalled != var2.stalled) {
            return false;
         } else {
            return Double.compare(this.terrainBelow, var2.terrainBelow) != 0 ? false : Intrinsics.areEqual(this.terrainAhead, var2.terrainAhead);
         }
      }
   }
}
