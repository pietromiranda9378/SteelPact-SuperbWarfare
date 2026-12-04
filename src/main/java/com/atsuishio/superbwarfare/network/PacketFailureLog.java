package com.atsuishio.superbwarfare.network;

import com.atsuishio.superbwarfare.Mod;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public final class PacketFailureLog {
   @NotNull
   public static final PacketFailureLog INSTANCE = new PacketFailureLog();
   private static final long INTERVAL_NANOS = 10000000000L;
   @NotNull
   private static final ConcurrentHashMap<Class<?>, Long> last = new ConcurrentHashMap<>();

   private PacketFailureLog() {
   }

   public final void report(@NotNull String side, @NotNull PacketPayload message, @NotNull Throwable failure) {
      Intrinsics.checkNotNullParameter(side, "side");
      Intrinsics.checkNotNullParameter(message, "message");
      Intrinsics.checkNotNullParameter(failure, "failure");
      long now = System.nanoTime();
      Long previous = last.get(message.getClass());
      if (previous == null || now - previous >= 10000000000L) {
         Long var7 = now;
         last.put(message.getClass(), var7);
         Mod.LOGGER.error("Superb Warfare {} packet handler {} failed (repeats suppressed for 10 s)", side, message.getClass().getSimpleName(), failure);
      }
   }
}
