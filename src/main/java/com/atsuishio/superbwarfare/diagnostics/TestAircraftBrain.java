package com.atsuishio.superbwarfare.diagnostics;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TestAircraftBrain {
   private final boolean fighter;
   @NotNull
   private final Random random;
   @NotNull
   private final List<TestAircraftBrain.Maneuver> allowed;
   @NotNull
   private TestAircraftBrain.Maneuver maneuver;
   @NotNull
   private String mode;
   private int orbitDirection;
   private long tick;
   private long started;
   private long ends;
   private double startHeading;
   private double startY;
   private double targetY;
   private double climbAngle;
   private int turn;
   private double bearing;
   private int phase;
   private boolean pullingUp;
   private boolean recovering;
   private boolean leashed;
   private double previousGamma;
   @Nullable
   private TestAircraftPilotLogic.Controls previous;

   public TestAircraftBrain(boolean fighter, @NotNull Random random, int orbitDirection) {
      super();
      Intrinsics.checkNotNullParameter(random, "random");
      this.fighter = fighter;
      this.random = random;
      List var10001;
      if (this.fighter) {
         var10001 = (List)TestAircraftBrain.Maneuver.getEntries();
      } else {
         TestAircraftBrain.Maneuver[] var4 = new TestAircraftBrain.Maneuver[]{
            TestAircraftBrain.Maneuver.ORBIT, TestAircraftBrain.Maneuver.CLIMB, TestAircraftBrain.Maneuver.EXTEND, TestAircraftBrain.Maneuver.PASS
         };
         var10001 = CollectionsKt.listOf(var4);
      }

      this.allowed = var10001;
      this.maneuver = TestAircraftBrain.Maneuver.ORBIT;
      this.mode = "steer";
      this.orbitDirection = orbitDirection < 0 ? -1 : 1;
      this.turn = 1;
      this.previousGamma = Double.NaN;
      this.ends = this.durationTicks();
   }

   @NotNull
   public final List<TestAircraftBrain.Maneuver> getAllowed() {
      return this.allowed;
   }

   @NotNull
   public final TestAircraftBrain.Maneuver getManeuver() {
      return this.maneuver;
   }

   @NotNull
   public final String getMode() {
      return this.mode;
   }

   private final long durationTicks() {
      return 120L + this.random.nextInt(161);
   }

   @NotNull
   public final TestAircraftPilotLogic.Controls tick(
      @NotNull TestAircraftPilotLogic.Sensors s, @NotNull TestAircraftPilotLogic.Airframe a, @NotNull TestAircraftArea area
   ) {
      Intrinsics.checkNotNullParameter(s, "s");
      Intrinsics.checkNotNullParameter(a, "a");
      Intrinsics.checkNotNullParameter(area, "area");
      int controls = (int)(this.tick++);
      if (Double.isNaN(this.previousGamma)) {
         this.previousGamma = s.getGamma();
      }

      TestAircraftPilotLogic.Controls controlsx = TestAircraftPilotLogic.INSTANCE.limitRates(this.decide(s, a, area), this.previous);
      this.previous = controlsx;
      this.previousGamma = s.getGamma();
      this.mode = controlsx.getMode();
      return controlsx;
   }

   private final TestAircraftPilotLogic.Controls decide(TestAircraftPilotLogic.Sensors s, TestAircraftPilotLogic.Airframe a, TestAircraftArea requested) {
      TestAircraftPilotLogic logic = TestAircraftPilotLogic.INSTANCE;
      TestAircraftArea area = logic.reachableArea(requested, s, a);
      boolean threat = logic.terrainThreat(s) || logic.belowFloor(s);
      this.pullingUp = threat || this.pullingUp && (s.getY() - s.getTerrainBelow() < 60.0 || s.getVy() < 0.0);
      if (this.pullingUp) {
         return logic.pullUp(s, a, threat);
      } else {
         this.recovering = logic.stallRecovering(s.getSpeed(), a.getStallSpeed(), s.getStalled(), this.recovering);
         if (this.recovering) {
            return logic.unload(s, a);
         } else {
            TestAircraftPilotLogic.Goal goal = this.behaviour(s, a, area);
            double dx = s.getX() - area.getAnchorX();
            double dz = s.getZ() - area.getAnchorZ();
            double range = Math.sqrt(dx * dx + dz * dz);
            this.leashed = range > area.getLeashRadius() || this.leashed && range > area.getLeashRadius() - 100.0;
            if (this.leashed) {
               goal = TestAircraftPilotLogic.Goal.copy$default(goal, logic.yawOf(-dx, -dz), 0.0, null, 0.0, false, 26, null);
            }

            double floor = s.getTerrainBelow() + 65.0;
            goal = TestAircraftPilotLogic.Goal.copy$default(
               goal,
               0.0,
               RangesKt.coerceIn(goal.getAltitude(), Math.min(floor, area.getCeiling() - 10.0), area.getCeiling() - 10.0),
               null,
               0.0,
               false,
               29,
               null
            );
            if (s.getY() > area.getCeiling()) {
               Double var10003 = goal.getGamma();
               double var16 = var10003 != null ? var10003 : -5.0;
               double var18 = -5.0;
               goal = TestAircraftPilotLogic.Goal.copy$default(goal, 0.0, 0.0, Math.min(var16, var18), 0.0, false, 27, null);
            } else if (goal.getGamma() != null) {
               Double var10000 = goal.getGamma();
               Intrinsics.checkNotNull(var10000);
               if (var10000 > 0.0 && s.getY() > area.getCeiling() - 20.0) {
                  goal = TestAircraftPilotLogic.Goal.copy$default(goal, 0.0, 0.0, null, 0.0, false, 27, null);
               }
            }

            return logic.steer(goal, s, a, this.previousGamma);
         }
      }
   }

   private final double baseAltitude(TestAircraftPilotLogic.Sensors s, TestAircraftArea area) {
      return Math.max(area.getAnchorY(), s.getTerrainBelow()) + (this.fighter ? 70.0 : 100.0) + area.getStagger();
   }

   private final void pick(TestAircraftPilotLogic.Sensors s, TestAircraftArea area) {
      Iterable $this$filter$iv = this.allowed;
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         TestAircraftBrain.Maneuver it = (TestAircraftBrain.Maneuver)element$iv$iv;
         int $i$a$_filter_TestAircraftBrain$pick$options$1 = 0;
         if (it != this.maneuver) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      List options = (List)destination$iv$iv;
      this.maneuver = (TestAircraftBrain.Maneuver)options.get(this.random.nextInt(options.size()));
      this.started = this.tick;
      this.ends = this.tick + this.durationTicks();
      this.startHeading = s.getTrack();
      this.startY = s.getY();
      this.phase = 0;
      double dx = s.getX() - area.getAnchorX();
      double dz = s.getZ() - area.getAnchorZ();
      this.bearing = TestAircraftPilotLogic.INSTANCE.yawOf(dx, dz);
      switch (this.maneuver) {
         case ORBIT:
            if (this.random.nextBoolean()) {
               this.orbitDirection = -this.orbitDirection;
            }
            break;
         case CLIMB:
            this.targetY = s.getY() + 60.0 + this.random.nextInt(61);
            this.climbAngle = this.fighter ? 20.0 + this.random.nextInt(16) : 8.0 + this.random.nextInt(5);
            break;
         case EXTEND:
            this.targetY = this.baseAltitude(s, area) - 30.0 - this.random.nextInt(31);
            break;
         case REVERSAL:
            this.turn = this.random.nextBoolean() ? 1 : -1;
            break;
         case S_TURNS:
            this.startHeading = TestAircraftPilotLogic.INSTANCE.yawOf(-dx, -dz);
         case PASS:
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   private final TestAircraftPilotLogic.Goal behaviour(TestAircraftPilotLogic.Sensors s, TestAircraftPilotLogic.Airframe a, TestAircraftArea area) {
      TestAircraftPilotLogic logic = TestAircraftPilotLogic.INSTANCE;
      if (this.tick >= this.ends) {
         this.pick(s, area);
      }

      double base = this.baseAltitude(s, area);
      double dx = s.getX() - area.getAnchorX();
      double dz = s.getZ() - area.getAnchorZ();
      double range = Math.sqrt(dx * dx + dz * dz);
      long elapsed = this.tick - this.started;
      double bank = a.getMaxBank();

      return switch (this.maneuver) {
         case ORBIT -> {
            double tangent = logic.yawOf(dx, dz) + 90.0 * this.orbitDirection;
            double radius = area.getOrbitRadius();
            double correction = RangesKt.coerceIn((range - radius) / radius * 90.0, -60.0, 60.0);
            yield new TestAircraftPilotLogic.Goal(tangent + this.orbitDirection * correction, base, null, bank, false, 20, null);
         }
         case CLIMB -> s.getY() < this.targetY - 5.0
            ? new TestAircraftPilotLogic.Goal(this.startHeading, this.targetY, this.climbAngle, bank, true)
            : new TestAircraftPilotLogic.Goal(this.startHeading, this.targetY, null, bank, false, 20, null);
         case EXTEND -> {
            if (this.phase == 0 && (elapsed > (this.ends - this.started) / 2 || range > area.getOrbitRadius() + 250.0)) {
               this.phase = 1;
            }

            yield this.phase == 0
               ? new TestAircraftPilotLogic.Goal(this.bearing, this.targetY, null, bank, true, 4, null)
               : new TestAircraftPilotLogic.Goal(logic.yawOf(-dx, -dz), base, null, bank, false, 20, null);
         }
         case REVERSAL -> new TestAircraftPilotLogic.Goal(this.startHeading + this.turn * 175.0, base, null, bank, true, 4, null);
         case S_TURNS -> new TestAircraftPilotLogic.Goal(
            this.startHeading + 55.0 * Math.sin((Math.PI * 2) * elapsed / 100.0), base, null, bank, false, 20, null
         );
         case PASS -> {
            double toAnchor = logic.yawOf(-dx, -dz);
            if (this.phase == 0 && (range < 60.0 || elapsed > 40L && Math.abs(logic.wrap(toAnchor - s.getTrack())) > 100.0)) {
               this.phase = 1;
               this.startHeading = s.getTrack();
            }

            yield new TestAircraftPilotLogic.Goal(this.phase == 0 ? toAnchor : this.startHeading, base, null, bank, false, 20, null);
         }
         default -> throw new NoWhenBranchMatchedException();
      };
   }

      public static enum Maneuver {
      ORBIT,
      CLIMB,
      EXTEND,
      REVERSAL,
      S_TURNS,
      PASS;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<TestAircraftBrain.Maneuver> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final TestAircraftBrain.Maneuver[] $values() {
         return new TestAircraftBrain.Maneuver[]{ORBIT, CLIMB, EXTEND, REVERSAL, S_TURNS, PASS};
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[TestAircraftBrain.Maneuver.values().length];

         try {
            var0[TestAircraftBrain.Maneuver.ORBIT.ordinal()] = 1;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[TestAircraftBrain.Maneuver.CLIMB.ordinal()] = 2;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[TestAircraftBrain.Maneuver.EXTEND.ordinal()] = 3;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[TestAircraftBrain.Maneuver.REVERSAL.ordinal()] = 4;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[TestAircraftBrain.Maneuver.S_TURNS.ordinal()] = 5;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[TestAircraftBrain.Maneuver.PASS.ordinal()] = 6;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
