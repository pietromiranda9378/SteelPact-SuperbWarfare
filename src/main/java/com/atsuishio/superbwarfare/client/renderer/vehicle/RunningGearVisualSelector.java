package com.atsuishio.superbwarfare.client.renderer.vehicle;

import kotlin.jvm.JvmStatic;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class RunningGearVisualSelector {
   @NotNull
   public static final RunningGearVisualSelector INSTANCE = new RunningGearVisualSelector();

   private RunningGearVisualSelector() {
   }

   @JvmStatic
   @Nullable
   public static final TrackVisualState select(boolean brokenRequested, boolean intactReady, boolean brokenReady, boolean fallbackReady) {
      if (brokenRequested) {
         if (brokenReady) {
            return TrackVisualState.BROKEN;
         } else if (fallbackReady) {
            return TrackVisualState.FALLBACK;
         } else {
            return intactReady ? TrackVisualState.INTACT : null;
         }
      } else if (intactReady) {
         return TrackVisualState.INTACT;
      } else {
         return fallbackReady ? TrackVisualState.FALLBACK : null;
      }
   }
}
