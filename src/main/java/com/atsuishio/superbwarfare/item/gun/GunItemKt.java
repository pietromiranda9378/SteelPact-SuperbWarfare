package com.atsuishio.superbwarfare.item.gun;

import org.jetbrains.annotations.NotNull;

public final class GunItemKt {
   @NotNull
   private static final ThreadLocal<Long> activeProjectileShotSequence = new ThreadLocal<>();

   public static final long currentProjectileShotSequence() {
      Long var10000 = activeProjectileShotSequence.get();
      return var10000 != null ? var10000 : 0L;
   }

   // $VF: synthetic method
   public static final ThreadLocal access$getActiveProjectileShotSequence$p() {
      return activeProjectileShotSequence;
   }
}
