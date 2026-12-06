package com.atsuishio.superbwarfare.api.vehicle.collision;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import org.jetbrains.annotations.NotNull;

public enum AircraftCollisionRole {
   FUSELAGE,
   LANDING_GEAR;

   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<AircraftCollisionRole> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final AircraftCollisionRole[] $values() {
      return new AircraftCollisionRole[]{FUSELAGE, LANDING_GEAR};
   }
}
