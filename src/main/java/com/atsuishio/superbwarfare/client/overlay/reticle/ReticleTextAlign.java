package com.atsuishio.superbwarfare.client.overlay.reticle;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import org.jetbrains.annotations.NotNull;

public enum ReticleTextAlign {
   LEFT,
   CENTER,
   RIGHT;

   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<ReticleTextAlign> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final ReticleTextAlign[] $values() {
      return new ReticleTextAlign[]{LEFT, CENTER, RIGHT};
   }
}
