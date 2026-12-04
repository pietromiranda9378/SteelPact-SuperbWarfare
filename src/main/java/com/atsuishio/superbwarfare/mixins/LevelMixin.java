package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries;
import com.atsuishio.superbwarfare.api.projectile.ProjectileObbTargets;
import com.atsuishio.superbwarfare.api.vehicle.deck.DeckRegistry;
import com.atsuishio.superbwarfare.entity.vehicle.base.AircraftCollisionIndex;
import com.atsuishio.superbwarfare.entity.vehicle.base.AircraftSurfaceProjectileIndex;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.blast.ProjectileExplosionEffects;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class LevelMixin {
   @Inject(method = "getBlockState", at = @At("HEAD"), cancellable = true)
   private void sbw$loadedProjectileBlock(BlockPos pos, CallbackInfoReturnable<BlockState> cir) {
      Level level = (Level)(Object)this;
      if (ProjectileCollisionQueries.inScope(level)) {
         cir.setReturnValue(ProjectileCollisionQueries.blockState((ServerLevel)level, pos));
      }
   }

   @Inject(method = "getFluidState", at = @At("HEAD"), cancellable = true)
   private void sbw$loadedProjectileFluid(BlockPos pos, CallbackInfoReturnable<FluidState> cir) {
      Level level = (Level)(Object)this;
      if (ProjectileCollisionQueries.inScope(level)) {
         cir.setReturnValue(ProjectileCollisionQueries.fluidState((ServerLevel)level, pos));
      }
   }

   @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("HEAD"), cancellable = true)
   private void sbw$loadedProjectileWrite(BlockPos pos, BlockState state, int flags, int depth, CallbackInfoReturnable<Boolean> cir) {
      if (!ProjectileCollisionQueries.allowsInteraction((Level)(Object)this, pos.getX(), pos.getZ())) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "setBlockEntity", at = @At("HEAD"), cancellable = true)
   private void sbw$loadedProjectileBlockEntity(BlockEntity block, CallbackInfo ci) {
      BlockPos pos = block.getBlockPos();
      if (!ProjectileCollisionQueries.allowsInteraction((Level)(Object)this, pos.getX(), pos.getZ())) {
         ci.cancel();
      }
   }

   @Inject(method = "removeBlockEntity", at = @At("HEAD"), cancellable = true)
   private void sbw$loadedProjectileRemoveBlockEntity(BlockPos pos, CallbackInfo ci) {
      if (!ProjectileCollisionQueries.allowsInteraction((Level)(Object)this, pos.getX(), pos.getZ())) {
         ci.cancel();
      }
   }

   @Inject(method = "getBlockEntity", at = @At("HEAD"), cancellable = true)
   private void sbw$loadedProjectileReadBlockEntity(BlockPos pos, CallbackInfoReturnable<BlockEntity> cir) {
      if (!ProjectileCollisionQueries.allowsInteraction((Level)(Object)this, pos.getX(), pos.getZ())) {
         cir.setReturnValue(null);
      }
   }

   @ModifyVariable(
      method = {
            "getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;",
            "getEntities(Lnet/minecraft/world/level/entity/EntityTypeTest;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;Ljava/util/List;I)V"
      },
      at = @At("HEAD"),
      argsOnly = true
   )
   private <T extends Entity> Predicate<? super T> sbw$loadedProjectileTargets(Predicate<? super T> predicate) {
      Level level = (Level)(Object)this;
      return !ProjectileCollisionQueries.inScope(level)
         ? predicate
         : entity -> ProjectileCollisionQueries.allowsInteraction(level, entity.getX(), entity.getZ()) && predicate.test(entity);
   }

   @Inject(
      method = "getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;",
      at = @At("RETURN")
   )
   public void getEntities(Entity pEntity, AABB pBoundingBox, Predicate<? super Entity> pPredicate, CallbackInfoReturnable<List<Entity>> cir) {
      if (!(pEntity instanceof Projectile)) {
         for (Entity aircraft : AircraftCollisionIndex.query((Level)(Object)this, pBoundingBox)) {
            if (aircraft != pEntity && pPredicate.test(aircraft) && !((List)cir.getReturnValue()).contains(aircraft)) {
               ((List)cir.getReturnValue()).add(aircraft);
            }
         }

         for (Entity deck : DeckRegistry.near((Level)(Object)this, pBoundingBox)) {
            if (deck != pEntity && pPredicate.test(deck) && !((List)cir.getReturnValue()).contains(deck)) {
               ((List)cir.getReturnValue()).add(deck);
            }
         }
      } else {
         Level level = (Level)(Object)this;
         List<Entity> result = (List<Entity>)cir.getReturnValue();

         for (Entity aircraftx : AircraftSurfaceProjectileIndex.query(level, pBoundingBox)) {
            if (aircraftx != pEntity && pPredicate.test(aircraftx) && !result.contains(aircraftx)) {
               result.add(aircraftx);
            }
         }

         boolean server = !level.isClientSide;

         for (ProjectileObbTargets.Target target : ProjectileObbTargets.candidates(level, pBoundingBox)) {
            Entity entity = target.getEntity();
            if (entity != pEntity
               && !(entity instanceof Projectile)
               && !entity.isRemoved()
               && entity.level() == level
               && (!(server && entity instanceof VehicleEntity vehicle) || vehicle.computed().getAircraftSurfaceModules().isEmpty())
               && pPredicate.test(entity)
               && target.collides(pBoundingBox)
               && !result.contains(entity)) {
               result.add(entity);
            }
         }
      }
   }

   @Inject(
      method = "getEntities(Lnet/minecraft/world/level/entity/EntityTypeTest;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;Ljava/util/List;I)V",
      at = @At("RETURN")
   )
   private <T extends Entity> void sbw$physicalAircraftCandidates(
      EntityTypeTest<Entity, T> type, AABB bounds, Predicate<? super T> predicate, List<? super T> result, int limit, CallbackInfo ci
   ) {
      if (result.size() < limit) {
         for (Entity aircraft : AircraftCollisionIndex.query((Level)(Object)this, bounds)) {
            T candidate = (T)type.tryCast(aircraft);
            if (candidate != null && predicate.test(candidate) && !result.contains(candidate)) {
               result.add(candidate);
               if (result.size() >= limit) {
                  return;
               }
            }
         }
      }
   }

   @Inject(
      method = "explode(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/level/ExplosionDamageCalculator;DDDFZLnet/minecraft/world/level/Level$ExplosionInteraction;Z)Lnet/minecraft/world/level/Explosion;",
      at = @At("HEAD"),
      cancellable = true
   )
   private void sbw$loadedExplosionWithParticles(
      Entity source,
      DamageSource damage,
      ExplosionDamageCalculator calculator,
      double x,
      double y,
      double z,
      float radius,
      boolean fire,
      ExplosionInteraction interaction,
      boolean particles,
      CallbackInfoReturnable<Explosion> result
   ) {
      Explosion empty = ProjectileExplosionEffects.emptyAtMissingCenter((Level)(Object)this, source, damage, calculator, x, y, z, radius);
      if (empty != null) {
         result.setReturnValue(empty);
      }
   }
}
