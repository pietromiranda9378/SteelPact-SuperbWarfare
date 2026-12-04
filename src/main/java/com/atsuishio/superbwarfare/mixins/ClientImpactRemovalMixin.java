package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.ClientImpactRemoval;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity.RemovalReason;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class ClientImpactRemovalMixin {
   @Inject(method = "removeEntity", at = @At("HEAD"), cancellable = true)
   private void sbw$showImpactBeforeRemoval(int id, RemovalReason reason, CallbackInfo callback) {
      if (ClientImpactRemoval.defer((ClientLevel)(Object)this, id, reason)) {
         callback.cancel();
      }
   }
}
