package com.atsuishio.superbwarfare.client.aircraft;

import org.jetbrains.annotations.NotNull;

public final class TvLink {
   @NotNull
   public static final TvLink INSTANCE = new TvLink();
   public static final int SPAWN_GRACE_TICKS = 10;

   private TvLink() {
   }

   public final boolean lost(boolean seen, int missingTicks) {
      return seen || missingTicks >= 10;
   }
}
