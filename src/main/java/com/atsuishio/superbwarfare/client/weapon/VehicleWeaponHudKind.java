package com.atsuishio.superbwarfare.client.weapon;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import org.jetbrains.annotations.NotNull;

public enum VehicleWeaponHudKind {
   AUTOCANNON,
   TANK_CANNON,
   HMG,
   LMG,
   ATGM,
   GRENADE_LAUNCHER,
   UNKNOWN;

   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<VehicleWeaponHudKind> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final VehicleWeaponHudKind[] $values() {
      return new VehicleWeaponHudKind[]{AUTOCANNON, TANK_CANNON, HMG, LMG, ATGM, GRENADE_LAUNCHER, UNKNOWN};
   }
}
