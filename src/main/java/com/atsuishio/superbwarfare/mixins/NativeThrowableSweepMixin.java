package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.NativeProjectileSweep;
import com.atsuishio.superbwarfare.api.projectile.PairedGunImpact;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.ForgeEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ThrowableProjectile.class)
public abstract class NativeThrowableSweepMixin {
   @Redirect(
      method = "tick",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getHitResultOnMoveVector(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;)Lnet/minecraft/world/phys/HitResult;"
      )
   )
   private HitResult sbw$nativeSweep(Entity entity, Predicate<Entity> filter) {
      return NativeProjectileSweep.throwableHit(entity, filter);
   }

   @Redirect(
      method = "tick",
      at = @At(
         value = "INVOKE",
         remap = false,
         target = "Lnet/minecraftforge/event/ForgeEventFactory;onProjectileImpact(Lnet/minecraft/world/entity/projectile/Projectile;Lnet/minecraft/world/phys/HitResult;)Z"
      )
   )
   private boolean sbw$projectileImpact(Projectile projectile, HitResult hit) {
      PairedGunImpact.contactStarted(projectile, hit);
      return PairedGunImpact.handlesContact(projectile) ? false : ForgeEventFactory.onProjectileImpact(projectile, hit);
   }
}
