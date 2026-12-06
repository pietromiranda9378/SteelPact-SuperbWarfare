package com.atsuishio.superbwarfare.client.renderer.vehicle;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import org.jetbrains.annotations.NotNull;

public enum TrackLinkFit {
   CONTACT_INTERVAL,
   RIGID_PATH;

   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<TrackLinkFit> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final TrackLinkFit[] $values() {
      return new TrackLinkFit[]{CONTACT_INTERVAL, RIGID_PATH};
   }
}
