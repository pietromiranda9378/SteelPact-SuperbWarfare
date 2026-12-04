package com.atsuishio.superbwarfare.mixins.compat.fx;

import com.atsuishio.superbwarfare.client.camera.VehicleScreenFx;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(
   targets = {
         "com.tacz.presence.client.handler.PresenceHandler",
         "com.tacz.presence.client.overlay.BloodOverlay",
         "com.tacz.presence.client.overlay.HitOverlay",
         "com.tacz.presence.client.overlay.DamageIndicatorOverlay",
         "com.tacz.presence.client.overlay.LowHealthOverlay",
         "com.tacz.presence.client.overlay.FireBlurOverlay"
   },
   remap = false
)
public abstract class PresenceScreenFxMixin {
   @Inject(
      method = {"onCameraSetup", "addShake", "onDamage", "trigger", "addIndicator", "onRenderGuiPre", "onRenderLevel", "onGunShoot", "onLocalPlayerShoot"},
      at = @At("HEAD"),
      cancellable = true,
      require = 0
   )
   private static void sbw$noPresenceEffectInVehicle(CallbackInfo ci) {
      if (VehicleScreenFx.riding()) {
         ci.cancel();
      }
   }

   @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0)
   private void sbw$noPresenceOverlayInVehicle(CallbackInfo ci) {
      if (VehicleScreenFx.riding()) {
         ci.cancel();
      }
   }
}
