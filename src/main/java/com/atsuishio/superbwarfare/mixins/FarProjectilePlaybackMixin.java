package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts;
import com.atsuishio.superbwarfare.client.FarProjectilePlayback;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class FarProjectilePlaybackMixin {
   @Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
   private void sbw$holdServerPausedProjectile(Entity entity, CallbackInfo callback) {
      if (ClientProjectileTerrainImpacts.ended(entity) || FarProjectilePlayback.hold(entity)) {
         callback.cancel();
      }
   }

   @Inject(method = "tickNonPassenger", at = @At("TAIL"))
   private void sbw$clipDisplayedProjectile(Entity entity, CallbackInfo callback) {
      ClientProjectileTerrainImpacts.moved(entity);
   }
}
