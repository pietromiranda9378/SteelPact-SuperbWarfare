package com.atsuishio.superbwarfare.mixins.compat.fx;

import com.atsuishio.superbwarfare.client.camera.VehicleScreenFx;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"dev.ballistics.client.ConventionalVisuals", "dev.ballistics.client.NuclearVisuals"}, remap = false)
public abstract class FireFromAboveVisualsMixin {
   @Inject(method = {"shake", "flash"}, at = @At("HEAD"), cancellable = true, require = 0)
   private static void sbw$noBlastShakeOrFlashInVehicle(CallbackInfo ci) {
      if (VehicleScreenFx.riding()) {
         ci.cancel();
      }
   }
}
