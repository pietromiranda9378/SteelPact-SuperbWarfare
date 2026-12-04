package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.Mod;
import java.util.Arrays;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

public final class PresentationReport {
   @NotNull
   public static final PresentationReport INSTANCE = new PresentationReport();
   private static final long EVERY_NS = 10000000000L;
   private static int moved;
   private static double movedWorst;
   @NotNull
   private static String movedLabel = "";
   private static long lastMovedNs = Long.MIN_VALUE;
   private static int rebased;
   @NotNull
   private static String rebasedLabel = "";
   private static long lastRebasedNs = Long.MIN_VALUE;

   private PresentationReport() {
   }

   public final void movedBetweenTicks$superbwarfare(double distance, @NotNull Function0<String> label) {
      Intrinsics.checkNotNullParameter(label, "label");
      int now = moved++;
      if (distance >= movedWorst) {
         movedWorst = distance;
         movedLabel = (String)label.invoke();
      }

      long nowx = System.nanoTime();
      if (lastMovedNs == Long.MIN_VALUE || nowx - lastMovedNs > 10000000000L) {
         lastMovedNs = nowx;
         this.logMoved("");
      }
   }

   @JvmStatic
   public static final void rebasedFarFromServer(@NotNull Function0<String> label) {
      Intrinsics.checkNotNullParameter(label, "label");
      int now = rebased++;
      rebasedLabel = (String)label.invoke();
      long nowx = System.nanoTime();
      if (lastRebasedNs == Long.MIN_VALUE || nowx - lastRebasedNs > 10000000000L) {
         lastRebasedNs = nowx;
         INSTANCE.logRebased("");
      }
   }

   private final void logMoved(String suffix) {
      Logger var10000 = Mod.LOGGER;
      Integer var10002 = moved;
      String var2 = "%.3f";
      Object[] var3 = new Object[]{movedWorst};
      String var10003 = String.format(var2, Arrays.copyOf(var3, var3.length));
      Intrinsics.checkNotNullExpressionValue(var10003, "format(...)");
      var10000.error(
         "[SBW PROJECTILE] {} presented round tick(s) found the round moved off its drawn point between ticks (worst {} blocks: {}); something sets client-flown round positions past their presentation{}",
         var10002,
         var10003,
         movedLabel,
         suffix
      );
      moved = 0;
      movedWorst = 0.0;
      movedLabel = "";
   }

   private final void logRebased(String suffix) {
      Mod.LOGGER
         .warn(
            "[SBW PROJECTILE] {} client-flown round(s) got a server state more than {} steps from their copy and were rebased to it (a jump; last: {}){}",
            rebased,
            64,
            rebasedLabel,
            suffix
         );
      rebased = 0;
   }

   @JvmStatic
   public static final void flush() {
      if (moved > 0) {
         INSTANCE.logMoved(" (logged at disconnect)");
      }

      if (rebased > 0) {
         INSTANCE.logRebased(" (logged at disconnect)");
      }

      lastMovedNs = Long.MIN_VALUE;
      lastRebasedNs = Long.MIN_VALUE;
   }
}
