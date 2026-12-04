package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.Mod;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public final class UnmatchedImpactPoints {
   @NotNull
   public static final UnmatchedImpactPoints INSTANCE = new UnmatchedImpactPoints();
   @NotNull
   private static final ThrottledCount counter = new ThrottledCount(10000000000L, UnmatchedImpactPoints::counter$lambda$0);

   private UnmatchedImpactPoints() {
   }

   public final void report(int id, @NotNull String what) {
      Intrinsics.checkNotNullParameter(what, "what");
      counter.add("entity " + id + ": " + what, System.nanoTime());
   }

   @JvmStatic
   public static final void tick(long nowNs) {
      counter.tick(nowNs);
   }

   @JvmStatic
   public static final void flush() {
      counter.flush();
   }

   private static final Unit counter$lambda$0(int count, String example, String suffix) {
      Intrinsics.checkNotNullParameter(example, "example");
      Intrinsics.checkNotNullParameter(suffix, "suffix");
      Mod.LOGGER.error("[SBW PROJECTILE] {} server impact point(s) had no client-flown round to land on (e.g. {}){}", count, example, suffix);
      return Unit.INSTANCE;
   }
}
