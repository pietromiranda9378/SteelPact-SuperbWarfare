package com.atsuishio.superbwarfare.client.sound.vehicle;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public final class FireLoopChannelState {
   @NotNull
   public static final FireLoopChannelState.Companion Companion = new FireLoopChannelState.Companion(null);
   @NotNull
   private final List<Pair<String, FireLoopLatch>> latches;
   @NotNull
   private final FireLoopTimeline timeline;

   public FireLoopChannelState(@NotNull Map<String, Integer> holdTicks, int startTicks) {
      super();
      Intrinsics.checkNotNullParameter(holdTicks, "holdTicks");
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(holdTicks.size());
      int $i$f$mapTo = 0;

      for (Entry item$iv$iv : (java.util.Set<Entry>)(java.util.Set)holdTicks.entrySet()) {
         int $i$a$_map_FireLoopChannelState$latches$1 = 0;
         String name = (String)item$iv$iv.getKey();
         int hold = ((Number)item$iv$iv.getValue()).intValue();
         destination$iv$iv.add(TuplesKt.to(name, new FireLoopLatch(hold)));
      }

      this.latches = (List<Pair<String, FireLoopLatch>>)destination$iv$iv;
      this.timeline = new FireLoopTimeline(startTicks, 0, 2, null);
   }

   public final boolean getActive() {
      return this.timeline.getActive();
   }

   public final boolean read(@NotNull Function1<? super String, Integer> shootTimer) {
      Intrinsics.checkNotNullParameter(shootTimer, "shootTimer");
      boolean firing = false;

      for (Pair var4 : this.latches) {
         String name = (String)var4.component1();
         FireLoopLatch latch = (FireLoopLatch)var4.component2();
         if (latch.tick(((Number)shootTimer.invoke(name)).intValue())) {
            firing = true;
         }
      }

      return firing;
   }

   @NotNull
   public final List<FireLoopTimeline.Cue> cues(boolean firing, long now, int lag, int joinTicks) {
      return this.timeline.tick(firing, now, lag, joinTicks);
   }

   // $VF: synthetic method
   public static List cues$default(FireLoopChannelState var0, boolean var1, long var2, int var4, int var5, int var6, Object var7) {
      if ((var6 & 8) != 0) {
         var5 = Integer.MAX_VALUE;
      }

      return var0.cues(var1, var2, var4, var5);
   }

         public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final <L> Map<FireLoopChannel<L>, List<String>> channels(@NotNull Iterable<? extends Triple<String, Integer, ? extends L>> weapons) {
         Intrinsics.checkNotNullParameter(weapons, "weapons");
         int $i$f$groupBy = 0;
         Map destination$iv$iv = new LinkedHashMap();
         int $i$f$groupByTo = 0;

         for (Object element$iv$iv : weapons) {
            Triple it = (Triple)element$iv$iv;
            int $i$a$_groupBy_FireLoopChannelState$Companion$channels$1 = 0;
            Object key$iv$iv = new FireLoopChannel<>(((Number)it.getSecond()).intValue(), it.getThird());
            int $i$f$getOrPut = 0;
            Object value$iv$iv$iv = destination$iv$iv.get(key$iv$iv);
            Object var10000;
            if (value$iv$iv$iv == null) {
               int $i$a$_getOrPut_CollectionsKt___CollectionsKt$groupByTo$list$2$iv$iv = 0;
               Object answer$iv$iv$iv = new ArrayList();
               destination$iv$iv.put(key$iv$iv, answer$iv$iv$iv);
               var10000 = answer$iv$iv$iv;
            } else {
               var10000 = value$iv$iv$iv;
            }

            List list$iv$iv = (List)var10000;
            Triple var19 = (Triple)element$iv$iv;
            int $i$a$_groupBy_FireLoopChannelState$Companion$channels$2 = 0;
            list$iv$iv.add((String)var19.getFirst());
         }

         return destination$iv$iv;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
