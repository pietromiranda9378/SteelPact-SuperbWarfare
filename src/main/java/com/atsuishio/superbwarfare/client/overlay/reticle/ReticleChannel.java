package com.atsuishio.superbwarfare.client.overlay.reticle;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import org.jetbrains.annotations.NotNull;

public enum ReticleChannel {
   DAY,
   THERMAL;

   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<ReticleChannel> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final ReticleChannel[] $values() {
      return new ReticleChannel[]{DAY, THERMAL};
   }
}
