package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.EntityTrackingResume;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.server.level.ServerLevel$EntityCallbacks")
public abstract class EntityTrackingResumeMixin {
   @Inject(method = "onTrackingStart(Lnet/minecraft/world/entity/Entity;)V", at = @At("TAIL"))
   private void superbwarfare$trackingStarted(Entity entity, CallbackInfo ci) {
      EntityTrackingResume.started(entity);
   }
}
