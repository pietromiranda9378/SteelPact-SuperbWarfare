package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.Mod;
import org.jetbrains.annotations.NotNull;

public final class MissingClockReport {
   @NotNull
   public static final MissingClockReport INSTANCE = new MissingClockReport();
   private static final long GRACE_NS = 2000000000L;
   private static long lastReport = Long.MIN_VALUE;
   private static int count;

   private MissingClockReport() {
   }

   public final void check$superbwarfare(long anchoredAtNs, long nowNs) {
      if (ClientServerClock.getReceived() <= 0L && nowNs - anchoredAtNs >= 2000000000L) {
         int var5 = count++;
         if (lastReport == Long.MIN_VALUE || nowNs - lastReport > 10000000000L) {
            lastReport = nowNs;
            Mod.LOGGER
               .error(
                  "[SBW PROJECTILE] No server tick clock received this session while {} client-flown round check(s) waited for one for over {} s; those rounds hold",
                  count,
                  2L
               );
            count = 0;
         }
      }
   }
}
