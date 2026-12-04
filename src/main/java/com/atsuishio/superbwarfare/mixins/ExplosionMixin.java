package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries;
import com.atsuishio.superbwarfare.entity.mixin.ExplosionAccess;
import com.atsuishio.superbwarfare.tools.blast.ProjectileExplosionEffects;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Explosion.class)
public class ExplosionMixin implements ExplosionAccess {
   @Shadow
   @Final
   private float radius;
   @Shadow
   @Final
   private Level level;
   @Shadow
   @Final
   private double x;
   @Shadow
   @Final
   private double y;
   @Shadow
   @Final
   private double z;

   @Inject(method = {"explode", "finalizeExplosion"}, at = @At("HEAD"), cancellable = true)
   private void sbw$skipMissingBlastCenter(CallbackInfo callback) {
      if (!ProjectileCollisionQueries.allowsEffectCenter(this.level, this.x, this.y, this.z)) {
         callback.cancel();
      }
   }

   @Override
   public float superbwarfare$getRadius() {
      return this.radius;
   }

   @Redirect(
      method = "explode",
      at = @At(
         value = "INVOKE",
         remap = false,
         target = "Lnet/minecraftforge/event/ForgeEventFactory;onExplosionDetonate(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/Explosion;Ljava/util/List;D)V"
      )
   )
   private void sbw$loadedProjectileBlast(Level level, Explosion explosion, List<Entity> targets, double radius) {
      ProjectileExplosionEffects.detonate(level, explosion, targets, radius);
   }
}
