package com.atsuishio.superbwarfare.network;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import org.jetbrains.annotations.NotNull;

public enum PacketRejectReason {
   MALFORMED,
   RATE_LIMIT,
   QUEUE_LIMIT,
   WRONG_DIRECTION,
   MISSING_SENDER;

   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<PacketRejectReason> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final PacketRejectReason[] $values() {
      return new PacketRejectReason[]{MALFORMED, RATE_LIMIT, QUEUE_LIMIT, WRONG_DIRECTION, MISSING_SENDER};
   }
}
