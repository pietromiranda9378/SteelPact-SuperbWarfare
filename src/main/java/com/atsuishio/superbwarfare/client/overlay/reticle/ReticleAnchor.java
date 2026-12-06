package com.atsuishio.superbwarfare.client.overlay.reticle;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import org.jetbrains.annotations.NotNull;

public enum ReticleAnchor {
   AIM,
   BORE;

   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<ReticleAnchor> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final ReticleAnchor[] $values() {
      return new ReticleAnchor[]{AIM, BORE};
   }
}
