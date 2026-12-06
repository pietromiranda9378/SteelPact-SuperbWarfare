package com.atsuishio.superbwarfare.mixins.compat.fx;

import com.atsuishio.superbwarfare.client.camera.VehicleScreenFx;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.senko.combateffects.nativefx.client.SuppressionClientEffects", remap = false)
public abstract class SenkoCombatSuppressionMixin {
   @Inject(method = {"onCameraAngles", "onRenderGuiPre"}, at = @At("HEAD"), cancellable = true, require = 0)
   private static void sbw$noSuppressionInVehicle(CallbackInfo ci) {
      if (VehicleScreenFx.riding()) {
         ci.cancel();
      }
   }
}
