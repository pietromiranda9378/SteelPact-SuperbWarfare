package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.Mod;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

public final class StallHoldReport {
   @NotNull
   public static final StallHoldReport INSTANCE = new StallHoldReport();
   public static final long NORMAL_GAP_NS = 100000000L;
   public static final double SLOW_RATE = 0.98;
   private static final long INFO_EVERY_NS = 30000000000L;
   @NotNull
   private static final HashMap<Integer, Long> holding = new HashMap<>();
   @NotNull
   private static final HashSet<Integer> seenThisTick = new HashSet<>();
   private static int episodeRounds;
   private static long episodeLongestNs;
   private static long lastWarnNs = Long.MIN_VALUE;
   private static int unreportedEpisodes;
   private static int wrongBoundCount;
   private static long lastWrongBoundNs = Long.MIN_VALUE;
   private static int slowTicks;
   private static double slowRateSum;
   private static double slowRateMin = Double.POSITIVE_INFINITY;
   private static long lastSlowInfoNs = Long.MIN_VALUE;

   private StallHoldReport() {
   }

   @JvmStatic
   public static final void holding(int roundId, double lead, long nowNs) {
      if (holding.putIfAbsent(roundId, nowNs) == null) {
         int age = episodeRounds++;
         Long agex = ClientServerClock.ageNs(nowNs);
         if (agex != null && agex < 150000000L && ClientServerClock.runningNormally(10, 100000000L)) {
            int var6 = wrongBoundCount++;
            if (lastWrongBoundNs == Long.MIN_VALUE || nowNs - lastWrongBoundNs > 10000000000L) {
               lastWrongBoundNs = nowNs;
               Logger var10000 = Mod.LOGGER;
               Integer var10002 = wrongBoundCount;
               Long var10003 = agex / 1000000;
               Integer var10004 = 10;
               String var9 = "%.2f";
               Object[] var7 = new Object[]{lead};
               String var10005 = String.format(var9, Arrays.copyOf(var7, var7.length));
               Intrinsics.checkNotNullExpressionValue(var10005, "format(...)");
               var10000.error(
                  "[SBW PROJECTILE] {} presented round(s) held while the server clock was arriving normally (newest clock {} ms old, no gap over 100 ms in the last {}, lead {} at bound {}): the hold bound or the presentation clock is wrong",
                  var10002,
                  var10003,
                  var10004,
                  var10005,
                  8
               );
               wrongBoundCount = 0;
            }
         }
      }

      seenThisTick.add(roundId);
   }

   @JvmStatic
   public static final void presented(double rate) {
      if (!(rate >= 0.98)) {
         int var2 = slowTicks++;
         slowRateSum += rate;
         slowRateMin = Math.min(slowRateMin, rate);
      }
   }

   @JvmStatic
   public static final void tick(long nowNs) {
      if (slowTicks > 0 && (lastSlowInfoNs == Long.MIN_VALUE || nowNs - lastSlowInfoNs > 30000000000L)) {
         lastSlowInfoNs = nowNs;
         INSTANCE.logSlow("");
      }

      if (!holding.isEmpty()) {
         Set var10000 = holding.entrySet();
         Intrinsics.checkNotNullExpressionValue(var10000, "<get-entries>(...)");
         Iterable $this$filter$iv = var10000;
         int $i$f$filter = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            Entry it = (Entry)element$iv$iv;
            int $i$a$_filter_StallHoldReport$tick$ended$1 = 0;
            if (!seenThisTick.contains(it.getKey())) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         for (Object var16 : (List)destination$iv$iv) {
            Intrinsics.checkNotNullExpressionValue(var16, "next(...)");
            Entry entry = (Entry)var16;
            long $this$filterTo$iv$iv = episodeLongestNs;
            Object var10001 = entry.getValue();
            Intrinsics.checkNotNullExpressionValue(var10001, "<get-value>(...)");
            long var15 = nowNs - ((Number)var10001).longValue();
            episodeLongestNs = Math.max($this$filterTo$iv$iv, var15);
            holding.remove(entry.getKey());
         }

         seenThisTick.clear();
         if (holding.isEmpty()) {
            int var13 = unreportedEpisodes++;
            if (lastWarnNs == Long.MIN_VALUE || nowNs - lastWarnNs > 1000000000L) {
               lastWarnNs = nowNs;
               Mod.LOGGER
                  .warn(
                     "[SBW PROJECTILE] Server stall hold: {} round(s) held in {} stall(s), longest {} ms (server clock stopped; rounds slowed, stood still at the bound and then caught up)",
                     episodeRounds,
                     unreportedEpisodes,
                     episodeLongestNs / 1000000
                  );
               episodeRounds = 0;
               episodeLongestNs = 0L;
               unreportedEpisodes = 0;
            }
         }
      }
   }

   private final void logSlow(String suffix) {
      Logger var10000 = Mod.LOGGER;
      String var2 = "%.0f";
      Object[] var3 = new Object[]{100.0 * slowRateSum / slowTicks};
      String var10002 = String.format(var2, Arrays.copyOf(var3, var3.length));
      Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
      var2 = "%.0f";
      var3 = new Object[]{100.0 * slowRateMin};
      String var10003 = String.format(var2, Arrays.copyOf(var3, var3.length));
      Intrinsics.checkNotNullExpressionValue(var10003, "format(...)");
      var10000.info(
         "[SBW PROJECTILE] Server below 20 TPS: rounds presented at {}% speed on average, {}% at the slowest, over {} presented round tick(s){}",
         var10002,
         var10003,
         slowTicks,
         suffix
      );
      slowTicks = 0;
      slowRateSum = 0.0;
      slowRateMin = Double.POSITIVE_INFINITY;
   }

   @JvmStatic
   public static final void flush() {
      if (episodeRounds > 0) {
         Mod.LOGGER
            .warn(
               "[SBW PROJECTILE] Server stall hold: {} round(s) held in {} stall(s), longest {} ms (logged at disconnect)",
               episodeRounds,
               unreportedEpisodes,
               episodeLongestNs / 1000000
            );
      }

      if (wrongBoundCount > 0) {
         Mod.LOGGER.error("[SBW PROJECTILE] {} presented round(s) held while the server clock was arriving (logged at disconnect)", wrongBoundCount);
      }

      if (slowTicks > 0) {
         INSTANCE.logSlow(" (logged at disconnect)");
      }

      holding.clear();
      seenThisTick.clear();
      episodeRounds = 0;
      episodeLongestNs = 0L;
      unreportedEpisodes = 0;
      wrongBoundCount = 0;
      lastWrongBoundNs = Long.MIN_VALUE;
   }
}
