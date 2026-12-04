package com.atsuishio.superbwarfare.mixins.compat.fx;

import com.atsuishio.superbwarfare.client.camera.VehicleScreenFx;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.raiiiden.ragdollified.death.ClientDamageEffects", remap = false)
public abstract class RagdollifiedDamageEffectsMixin {
   @Unique
   private static boolean sbw$wasRiding;

   @Inject(method = {"camera", "overlay"}, at = @At("HEAD"), cancellable = true, require = 0)
   private static void sbw$noScreenDamageInVehicle(CallbackInfo ci) {
      if (VehicleScreenFx.riding()) {
         ci.cancel();
      }
   }

   @Inject(method = "tick", at = @At("HEAD"), require = 0)
   private static void sbw$clearOnBoarding(CallbackInfo ci) {
      sbw$wasRiding = VehicleScreenFx.resetOnBoarding(
         VehicleScreenFx.riding(), sbw$wasRiding, "com.raiiiden.ragdollified.death.ClientDamageEffects", "resetView"
      );
   }
}
