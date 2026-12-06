package com.atsuishio.superbwarfare.mixins.compat.fx;

import com.atsuishio.superbwarfare.client.camera.VehicleScreenFx;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"com.senkos.explosioneffects.client.ConcussionVisuals", "com.senkos.explosioneffects.client.BlastPresentation"}, remap = false)
public abstract class SenkoExplosionEffectsMixin {
   @Inject(method = {"camera", "render"}, at = @At("HEAD"), cancellable = true, require = 0)
   private static void sbw$noConcussionPictureInVehicle(CallbackInfo ci) {
      if (VehicleScreenFx.riding()) {
         ci.cancel();
      }
   }
}
