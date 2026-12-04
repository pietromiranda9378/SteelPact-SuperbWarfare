package com.atsuishio.superbwarfare.api.projectile;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import org.jetbrains.annotations.NotNull;

public enum ProjectileRoundQuery {
   CYCLIC_145,
   SMALL_WHITE_TRACER;

   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<ProjectileRoundQuery> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final ProjectileRoundQuery[] $values() {
      return new ProjectileRoundQuery[]{CYCLIC_145, SMALL_WHITE_TRACER};
   }
}
