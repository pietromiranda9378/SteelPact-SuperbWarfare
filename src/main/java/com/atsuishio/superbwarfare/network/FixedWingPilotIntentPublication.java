package com.atsuishio.superbwarfare.network;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntentSnapshot;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FixedWingPilotIntentPublication {
   @NotNull
   public static final FixedWingPilotIntentPublication INSTANCE = new FixedWingPilotIntentPublication();

   private FixedWingPilotIntentPublication() {
   }

   public final boolean shouldPublish(
      @Nullable FixedWingPilotIntentSnapshot previous, @NotNull FixedWingPilotIntentSnapshot current, long lastPublishTick, boolean centered
   ) {
      Intrinsics.checkNotNullParameter(current, "current");
      boolean changed = previous == null
         || previous.getControlEpoch() != current.getControlEpoch()
         || !Intrinsics.areEqual(previous.getIntent(), current.getIntent());
      boolean firstAcceptance = (previous != null ? previous.getAcceptedSequence() == -1L : false) && current.getAcceptedSequence() >= 0L;
      boolean bootstrapDue = current.getAcceptedSequence() == -1L && (lastPublishTick == Long.MIN_VALUE || current.getServerTick() - lastPublishTick >= 5L);
      return changed || firstAcceptance || centered || bootstrapDue;
   }
}
