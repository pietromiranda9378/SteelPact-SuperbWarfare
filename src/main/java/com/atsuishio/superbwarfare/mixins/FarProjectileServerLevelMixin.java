package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.FarProjectileSimulation;
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries;
import com.atsuishio.superbwarfare.tools.blast.ProjectileExplosionEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level.ExplosionInteraction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public abstract class FarProjectileServerLevelMixin {
   @Inject(
      method = "explode(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/level/ExplosionDamageCalculator;DDDFZLnet/minecraft/world/level/Level$ExplosionInteraction;)Lnet/minecraft/world/level/Explosion;",
      at = @At("HEAD"),
      cancellable = true
   )
   private void sbw$loadedExplosionCenter(
      Entity source,
      DamageSource damage,
      ExplosionDamageCalculator calculator,
      double x,
      double y,
      double z,
      float radius,
      boolean fire,
      ExplosionInteraction interaction,
      CallbackInfoReturnable<Explosion> result
   ) {
      Explosion empty = ProjectileExplosionEffects.emptyAtMissingCenter((ServerLevel)(Object)this, source, damage, calculator, x, y, z, radius);
      if (empty != null) {
         result.setReturnValue(empty);
      }
   }

   @Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
   private void sbw$projectileTickBoundary(Entity entity, CallbackInfo callback) {
      if (!FarProjectileSimulation.beforeEntityTick((ServerLevel)(Object)this, entity)) {
         callback.cancel();
      }
   }

   @Redirect(method = "tickNonPassenger", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V"))
   private void sbw$continuousProjectileCollision(Entity entity) {
      ProjectileCollisionQueries.tick(entity);
   }
}
