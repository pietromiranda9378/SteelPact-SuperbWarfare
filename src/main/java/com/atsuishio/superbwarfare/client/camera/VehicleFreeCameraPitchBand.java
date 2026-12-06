package com.atsuishio.superbwarfare.client.camera;

import kotlin.ranges.RangesKt;

public final class VehicleFreeCameraPitchBand {
   private final float center;

   public VehicleFreeCameraPitchBand(float entryPitch) {
      this.center = Math.abs(entryPitch) <= 90.0F ? 0.0F : 180.0F * (float)Math.rint(entryPitch / 180.0F);
   }

   public final float clamp(float proposedPitch) {
      return RangesKt.coerceIn(proposedPitch, this.center - 90.0F, this.center + 90.0F);
   }
}
