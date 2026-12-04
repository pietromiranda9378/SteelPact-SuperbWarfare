package com.atsuishio.superbwarfare.mixins;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
public abstract class TrackedEntityRangeMixin {
   @Shadow
   @Final
   Entity entity;
   @Shadow
   @Final
   private int range;

   @Shadow
   private int scaledRange(int range) {
      throw new AssertionError();
   }

   @Inject(method = "getEffectiveRange", at = @At("HEAD"), cancellable = true)
   private void sbw$rangeWithoutPassengers(CallbackInfoReturnable<Integer> callback) {
      if (!this.entity.isVehicle()) {
         callback.setReturnValue(this.scaledRange(this.range));
      }
   }
}
