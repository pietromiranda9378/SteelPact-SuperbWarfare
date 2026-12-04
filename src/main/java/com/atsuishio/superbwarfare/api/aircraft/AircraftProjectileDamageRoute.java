package com.atsuishio.superbwarfare.api.aircraft;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import org.jetbrains.annotations.NotNull;

public enum AircraftProjectileDamageRoute {
   UNRELATED,
   DUPLICATE,
   PHYSICAL_HIT;

   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<AircraftProjectileDamageRoute> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final AircraftProjectileDamageRoute[] $values() {
      return new AircraftProjectileDamageRoute[]{UNRELATED, DUPLICATE, PHYSICAL_HIT};
   }
}
