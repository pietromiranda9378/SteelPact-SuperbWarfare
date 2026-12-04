package com.atsuishio.superbwarfare.data.vehicle.subdata;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import org.jetbrains.annotations.NotNull;

public enum VehicleLoopSoundChannel {
   ENGINE,
   TRACK;

   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<VehicleLoopSoundChannel> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final VehicleLoopSoundChannel[] $values() {
      return new VehicleLoopSoundChannel[]{ENGINE, TRACK};
   }
}
