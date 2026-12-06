package com.atsuishio.superbwarfare.client.camera;

import net.minecraftforge.client.event.ViewportEvent.ComputeCameraAngles;

public final class ScreenShakeCameraEffect {
   private ScreenShakeCameraEffect() {
   }

   public static float apply(ComputeCameraAngles event, double phase, double amplitude, float radiusGain, double direction, boolean mounted) {
      double impulse = phase * Math.sin((Math.PI / 2) * phase) * amplitude * radiusGain;
      double axis = impulse * direction * (mounted ? 0.1 : 1.0);
      double roll = impulse * (mounted ? 0.1 : 1.0);
      if (direction > 0.0) {
         event.setYaw((float)(event.getYaw() + axis));
         event.setPitch((float)(event.getPitch() - axis));
         return (float)(event.getRoll() - roll);
      } else {
         event.setYaw((float)(event.getYaw() - axis));
         event.setPitch((float)(event.getPitch() + axis));
         return (float)(event.getRoll() + roll);
      }
   }
}
