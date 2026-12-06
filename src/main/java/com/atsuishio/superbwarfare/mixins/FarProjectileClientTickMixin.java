package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.FarProjectileAccess;
import com.atsuishio.superbwarfare.api.projectile.FarProjectileTracking;
import com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts;
import com.atsuishio.superbwarfare.config.client.FarVehicleRenderConfig;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class FarProjectileClientTickMixin {
   @Inject(method = "isAlwaysTicking", at = @At("HEAD"), cancellable = true)
   private void sbw$tickTrackedProjectile(CallbackInfoReturnable<Boolean> callback) {
      Entity entity = (Entity)(Object)this;
      if (entity.level() instanceof ClientLevel level
         && entity instanceof FarProjectileAccess
         && ((Boolean)FarVehicleRenderConfig.ENABLED.get() || FarProjectileTracking.holdsFreeFlight(entity) || ClientProjectileTerrainImpacts.available(level))
         )
       {
         callback.setReturnValue(true);
      }
   }
}
