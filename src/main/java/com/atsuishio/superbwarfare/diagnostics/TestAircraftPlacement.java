package com.atsuishio.superbwarfare.diagnostics;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TestAircraftPlacement {
   @NotNull
   public static final TestAircraftPlacement INSTANCE = new TestAircraftPlacement();
   public static final int MIN_DISTANCE = 0;
   public static final int MAX_DISTANCE = 1000;
   public static final int MIN_AMOUNT = 1;
   public static final int MAX_AMOUNT = 5;
   public static final long LIFETIME_TICKS = 6000L;
   public static final int MAX_LIVE = 20;
   public static final double STAGGER = 15.0;
   public static final double FIGHTER_LIFT = 70.0;
   public static final double BOMBER_LIFT = 100.0;
   public static final double TOP_MARGIN = 30.0;
   public static final double MIN_CLEARANCE = 30.0;

   private TestAircraftPlacement() {
   }

   public final boolean validDistance(int distance) {
      return 0 <= distance ? distance < 1001 : false;
   }

   public final boolean validAmount(int amount) {
      return 1 <= amount ? amount < 6 : false;
   }

   @NotNull
   public final double[] bearings(int amount, @NotNull Random random) {
      Intrinsics.checkNotNullParameter(random, "random");
      if (!this.validAmount(amount)) {
         String var4 = "Failed requirement.";
         throw new IllegalArgumentException(var4.toString());
      } else {
         double spacing = 360.0 / amount;
         double start = random.nextDouble() * 360.0;
         int var7 = 0;

         double[] var8;
         for (var8 = new double[amount]; var7 < amount; var7++) {
            var8[var7] = TestAircraftPilotLogic.INSTANCE.wrap(start + var7 * spacing + (random.nextDouble() - 0.5) * 0.4 * spacing);
         }

         return var8;
      }
   }

   @NotNull
   public final Pair<Double, Double> offset(double distance, double bearing) {
      double radians = Math.toRadians(bearing);
      return TuplesKt.to(-Math.sin(radians) * distance, Math.cos(radians) * distance);
   }

   @Nullable
   public final Double altitude(double anchorY, double terrainY, boolean bomber, int index, int amount, int maxBuildHeight) {
      if (!this.validAmount(amount) || (0 <= index ? index >= amount : true)) {
         String var10 = "Failed requirement.";
         throw new IllegalArgumentException(var10.toString());
      } else {
         double wanted = Math.max(anchorY, terrainY) + (bomber ? 100.0 : 70.0);
         double base = Math.min(wanted, maxBuildHeight - 30.0 - 15.0 * (amount - 1));
         double y = base + 15.0 * index;
         return y >= terrainY + 30.0 ? y : null;
      }
   }

   public final double heading(double bearing, int distance, int direction) {
      return distance == 0 ? TestAircraftPilotLogic.INSTANCE.wrap(bearing) : TestAircraftPilotLogic.INSTANCE.wrap(bearing + 90.0 * direction);
   }

   public final double orbitRadius(int distance) {
      return Math.max(150.0, Math.min((double)distance, 600.0));
   }

   public final double leashRadius(int distance) {
      return distance + 600.0;
   }

   public final boolean expired(long spawnTick, long now) {
      return now - spawnTick >= 6000L;
   }

   @NotNull
   public final <T> List<T> picks(@NotNull List<? extends T> candidates, int amount, @NotNull Random random) {
      Intrinsics.checkNotNullParameter(candidates, "candidates");
      Intrinsics.checkNotNullParameter(random, "random");
      if (candidates.isEmpty() || amount < 0) {
         String var6 = "Failed requirement.";
         throw new IllegalArgumentException(var6.toString());
      } else {
         ArrayList out = new ArrayList(amount);

         for (List round = CollectionsKt.emptyList(); out.size() < amount; round = CollectionsKt.drop(round, 1)) {
            if (round.isEmpty()) {
               round = CollectionsKt.shuffled(candidates, random);
            }

            out.add(CollectionsKt.first(round));
         }

         return out;
      }
   }
}
