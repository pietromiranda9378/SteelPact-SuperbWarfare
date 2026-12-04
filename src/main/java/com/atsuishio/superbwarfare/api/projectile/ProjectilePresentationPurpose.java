package com.atsuishio.superbwarfare.api.projectile;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import org.jetbrains.annotations.NotNull;

public enum ProjectilePresentationPurpose {
   SHOT_TRACER,
   SMALL_WHITE_TRACER,
   IMPACT_FRAGMENT;

   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<ProjectilePresentationPurpose> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final ProjectilePresentationPurpose[] $values() {
      return new ProjectilePresentationPurpose[]{SHOT_TRACER, SMALL_WHITE_TRACER, IMPACT_FRAGMENT};
   }
}
