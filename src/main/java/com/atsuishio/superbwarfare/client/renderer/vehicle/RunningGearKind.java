package com.atsuishio.superbwarfare.client.renderer.vehicle;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import org.jetbrains.annotations.NotNull;

public enum RunningGearKind {
   WHEELED,
   TRACKED;

   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<RunningGearKind> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final RunningGearKind[] $values() {
      return new RunningGearKind[]{WHEELED, TRACKED};
   }
}
