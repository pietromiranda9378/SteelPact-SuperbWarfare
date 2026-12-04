package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.ActiveProjectileReduction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PersistentEntitySectionManager.class)
public abstract class ActiveProjectileReductionInsertionMixin {
   @Inject(method = "addEntityWithoutEvent", remap = false, at = @At("RETURN"))
   private void sbw$registerLiveVehicleBullet(EntityAccess access, boolean loaded, CallbackInfoReturnable<Boolean> result) {
      if (result.getReturnValueZ() && access instanceof Entity entity && entity.level() instanceof ServerLevel) {
         ActiveProjectileReduction.admitted(entity);
      }
   }
}
