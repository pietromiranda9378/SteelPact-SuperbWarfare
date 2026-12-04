package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.NativeProjectileSweep;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class DryProjectileFluidMixin {
   @Inject(
      method = "updateInWaterStateAndDoFluidPushing",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;updateInWaterStateAndDoWaterCurrentPushing()V", shift = Shift.AFTER),
      cancellable = true
   )
   private void sbw$emptyFluidMap(CallbackInfoReturnable<Boolean> result) {
      if (NativeProjectileSweep.finishDryFluidUpdate((Entity)(Object)this)) {
         result.setReturnValue(false);
      }
   }
}
