package com.atsuishio.superbwarfare.entity.vehicle.base;

import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class LandingGearFireNotice {
   @Nullable
   private UUID controller;
   @Nullable
   private Long lastTick;

   public final boolean shouldNotify(@NotNull UUID player, long tick) {
      Intrinsics.checkNotNullParameter(player, "player");
      Long last = this.lastTick;
      if (Intrinsics.areEqual(this.controller, player) && last != null && tick >= last && tick - last < 40L) {
         return false;
      } else {
         this.controller = player;
         this.lastTick = tick;
         return true;
      }
   }
}
