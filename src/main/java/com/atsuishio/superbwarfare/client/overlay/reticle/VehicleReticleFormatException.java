package com.atsuishio.superbwarfare.client.overlay.reticle;

import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public final class VehicleReticleFormatException extends IllegalArgumentException {
   public VehicleReticleFormatException(@NotNull String message) {
      super(message);
      Intrinsics.checkNotNullParameter(message, "message");
   }
}
