package com.atsuishio.superbwarfare.client.renderer.vehicle;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import org.jetbrains.annotations.NotNull;

public enum TrackVisualState {
   INTACT,
   BROKEN,
   FALLBACK;

   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<TrackVisualState> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final TrackVisualState[] $values() {
      return new TrackVisualState[]{INTACT, BROKEN, FALLBACK};
   }
}
