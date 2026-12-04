package com.atsuishio.superbwarfare.client.camera;


public final class FixedWingDynamicCameraKt {
   public static final boolean isCameraObservationAvailable(long observedTick, long renderTick) {
      return observedTick != Long.MIN_VALUE && renderTick >= observedTick;
   }
}
