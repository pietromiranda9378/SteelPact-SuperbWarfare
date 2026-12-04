package com.atsuishio.superbwarfare.api.projectile;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import org.jetbrains.annotations.NotNull;

public enum ProjectileTrailKind {
   SMALL,
   MEDIUM,
   LARGE;

   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<ProjectileTrailKind> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final ProjectileTrailKind[] $values() {
      return new ProjectileTrailKind[]{SMALL, MEDIUM, LARGE};
   }
}
