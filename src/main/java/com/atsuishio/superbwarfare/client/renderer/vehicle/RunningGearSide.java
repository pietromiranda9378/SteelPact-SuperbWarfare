package com.atsuishio.superbwarfare.client.renderer.vehicle;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import org.jetbrains.annotations.NotNull;

public enum RunningGearSide {
   LEFT,
   RIGHT;

   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<RunningGearSide> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final RunningGearSide[] $values() {
      return new RunningGearSide[]{LEFT, RIGHT};
   }
}
