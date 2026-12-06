package com.atsuishio.superbwarfare.api.vehicle.weapon.prediction;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import org.jetbrains.annotations.NotNull;

public enum LoadedTraceEvent {
   BLOCK,
   LIQUID,
   CONTEXT_SENSITIVE,
   UNLOADED,
   CLEAR;

   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<LoadedTraceEvent> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final LoadedTraceEvent[] $values() {
      return new LoadedTraceEvent[]{BLOCK, LIQUID, CONTEXT_SENSITIVE, UNLOADED, CLEAR};
   }
}
