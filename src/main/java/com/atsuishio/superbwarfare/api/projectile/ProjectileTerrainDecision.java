package com.atsuishio.superbwarfare.api.projectile;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import org.jetbrains.annotations.NotNull;

public enum ProjectileTerrainDecision {
   INHERIT,
   KEEP,
   DEFAULT;

   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<ProjectileTerrainDecision> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final ProjectileTerrainDecision[] $values() {
      return new ProjectileTerrainDecision[]{INHERIT, KEEP, DEFAULT};
   }
}
