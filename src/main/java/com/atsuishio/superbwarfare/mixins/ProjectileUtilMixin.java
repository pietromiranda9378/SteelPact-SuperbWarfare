package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries;
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionTarget;
import com.atsuishio.superbwarfare.api.vehicle.deck.DeckCollisions;
import com.atsuishio.superbwarfare.api.vehicle.deck.DeckSurfaceEntity;
import com.atsuishio.superbwarfare.diagnostics.ProjectileHitDiagnostics;
import com.atsuishio.superbwarfare.entity.OBBEntity;
import com.atsuishio.superbwarfare.entity.mixin.OBBHitter;
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity;
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModParticleTypes;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.tools.OBB;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.world.phys.ProjectileContact;
import com.atsuishio.superbwarfare.world.phys.ProjectileHitSelection;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ProjectileUtil.class)
public class ProjectileUtilMixin {
   @Inject(
      method = "getHitResultOnMoveVector(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;)Lnet/minecraft/world/phys/HitResult;",
      at = @At("RETURN"),
      cancellable = true
   )
   private static void sbw$dhFallbackMoveVector(Entity projectile, Predicate<Entity> filter, CallbackInfoReturnable<HitResult> cir) {
      HitResult current = cir.getReturnValue();
      if (current != null && current.getType() == HitResult.Type.MISS && projectile.level() instanceof ServerLevel serverLevel && ProjectileCollisionQueries.inScope(serverLevel)) {
         Vec3 start = projectile.position();
         Vec3 end = start.add(projectile.getDeltaMovement());
         BlockHitResult dhHit = ProjectileCollisionQueries.clipWithDistantHorizons(
            serverLevel, new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, projectile)
         );
         if (dhHit != null && dhHit.getType() != HitResult.Type.MISS) {
            cir.setReturnValue(dhHit);
         }
      }
   }

   @Inject(
      method = "getEntityHitResult(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;F)Lnet/minecraft/world/phys/EntityHitResult;",
      at = @At("HEAD"),
      cancellable = true
   )
   private static void getEntityHitResult(
      Level pLevel,
      Entity pProjectile,
      Vec3 pStartVec,
      Vec3 pEndVec,
      AABB pBoundingBox,
      Predicate<Entity> pFilter,
      float pInflationAmount,
      CallbackInfoReturnable<EntityHitResult> cir
   ) {
      OBBHitter.getInstance(pProjectile).sbw$setProjectileContact(null);
      if (sbw$clientShellWithoutEntityHits(pLevel, pProjectile)) {
         cir.setReturnValue(null);
      } else {
         List<Entity> candidates = pLevel.getEntities(pProjectile, pBoundingBox.inflate(8.0), pFilter);
         if (!requiresCustomQuery(candidates, pProjectile)) {
            Optional<EntityHitResult> vanilla = sbw$vanillaHit(candidates, pProjectile, pStartVec, pEndVec, pBoundingBox, pInflationAmount);
            if (vanilla != null) {
               cir.setReturnValue(vanilla.orElse(null));
            }
         } else {
            cir.setReturnValue(
               resolveEntityHits(candidates, pProjectile, pStartVec, pEndVec, pBoundingBox, pInflationAmount, pStartVec.distanceToSqr(pEndVec), false)
            );
         }
      }
   }

   @Nullable
   private static Optional<EntityHitResult> sbw$vanillaHit(List<Entity> candidates, Entity shooter, Vec3 start, Vec3 end, AABB box, float inflation) {
      double nearest = Double.MAX_VALUE;
      Entity hit = null;

      for (Entity entity : candidates) {
         if (entity instanceof VehicleEntity) {
            return null;
         }

         if (entity.getBoundingBox().intersects(box)) {
            Vec3 point = ProjectileCollisionQueries.loadedBoxHit(shooter, entity.getBoundingBox().inflate(inflation), start, end, false);
            if (point != null) {
               double distance = start.distanceToSqr(point);
               if (distance < nearest) {
                  hit = entity;
                  nearest = distance;
               }
            }
         }
      }

      return Optional.ofNullable(hit == null ? null : new EntityHitResult(hit));
   }

   @Redirect(
      method = {
            "getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;",
            "getEntityHitResult(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;F)Lnet/minecraft/world/phys/EntityHitResult;"
      },
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/phys/AABB;clip(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Ljava/util/Optional;"
      )
   )
   private static Optional<Vec3> sbw$loadedVanillaContact(AABB box, Vec3 start, Vec3 end) {
      return Optional.ofNullable(ProjectileCollisionQueries.loadedBoxHit(ProjectileCollisionQueries.currentProjectile(), box, start, end, false));
   }

   @Redirect(
      method = "getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;contains(Lnet/minecraft/world/phys/Vec3;)Z")
   )
   private static boolean sbw$loadedVanillaStart(AABB box, Vec3 start) {
      Entity round = ProjectileCollisionQueries.currentProjectile();
      return box.contains(start) && (round == null || ProjectileCollisionQueries.permitsContact(round, start));
   }

   @Inject(
      method = "getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;",
      at = @At("HEAD"),
      cancellable = true
   )
   private static void getEntityHitResult(
      Entity pShooter,
      Vec3 pStartVec,
      Vec3 pEndVec,
      AABB pBoundingBox,
      Predicate<Entity> pFilter,
      double pDistance,
      CallbackInfoReturnable<EntityHitResult> cir
   ) {
      OBBHitter.getInstance(pShooter).sbw$setProjectileContact(null);
      if (sbw$clientShellWithoutEntityHits(pShooter.level(), pShooter)) {
         cir.setReturnValue(null);
      } else {
         List<Entity> candidates = pShooter.level().getEntities(pShooter, pBoundingBox.inflate(8.0), pFilter);
         if (requiresCustomQuery(candidates, pShooter)) {
            cir.setReturnValue(resolveEntityHits(candidates, pShooter, pStartVec, pEndVec, pBoundingBox, 0.0F, pDistance, true));
         }
      }
   }

   private static boolean sbw$clientShellWithoutEntityHits(Level level, Entity projectile) {
      return level.isClientSide && projectile instanceof SmallCannonShellEntity;
   }

   private static boolean requiresCustomQuery(Iterable<Entity> entities, Entity shooter) {
      for (Entity entity : entities) {
         if (usesDetailedTarget(entity, shooter)
            || isNarrowAtgm(entity, shooter)
            || isHiddenCrew(entity, shooter)
            || entity instanceof OBBEntity obbEntity && !obbEntity.enableAABB()) {
            return true;
         }
      }

      return false;
   }

   private static boolean usesDetailedTarget(Entity entity, Entity shooter) {
      return shooter instanceof Projectile
         && !shooter.level().isClientSide
         && entity instanceof ProjectileCollisionTarget target
         && target.usesDetailedProjectileCollision();
   }

   private static EntityHitResult resolveEntityHits(
      Iterable<Entity> entities, Entity shooter, Vec3 start, Vec3 end, AABB queryBounds, float inflation, double maxDistance, boolean shooterOverload
   ) {
      ProjectileHitSelection.Nearest<Entity> nearest = new ProjectileHitSelection.Nearest<>(start, maxDistance == 0.0 ? Double.MAX_VALUE : maxDistance);

      for (Entity entity : entities) {
         if (!(shooter instanceof Projectile projectile && (projectile.getOwner() == entity || entity.getPassengers().contains(projectile.getOwner())))
            && (
               !shooterOverload
                  || !entity.getPassengers().contains(shooter)
                     && (maxDistance == 0.0 || entity.getRootVehicle() != shooter.getRootVehicle() || entity.canRiderInteract())
            )
            && !isHiddenCrew(entity, shooter)) {
            OBB.Part part = null;
            Vec3 point;
            if (usesDetailedTarget(entity, shooter)) {
               ProjectileCollisionTarget.Hit hit = ProjectileHitDiagnostics.query(
                  shooter,
                  entity,
                  "shell_detailed",
                  start,
                  end,
                  ProjectileCollisionQueries.loadedPartHit(shooter, start, end, ((ProjectileCollisionTarget)entity)::clipProjectile)
               );
               if (hit == null) {
                  continue;
               }

               point = hit.point();
               part = hit.part();
            } else if (isNarrowAtgm(entity, shooter)) {
               point = ProjectileCollisionQueries.loadedPointHit(
                  shooter, start, end, (a, b) -> WireGuideMissileEntity.preciseInterceptionHitPoint((WireGuideMissileEntity)entity, a, b)
               );
            } else if (entity instanceof OBBEntity obbEntity && !obbEntity.enableAABB()) {
               List<OBB> obbs = !(shooter instanceof Projectile) && entity instanceof DeckSurfaceEntity
                  ? DeckCollisions.pickableObbs(entity, obbEntity.getOBBs())
                  : obbEntity.getOBBs();
               ProjectileCollisionTarget.Hit hit = ProjectileHitDiagnostics.query(
                  shooter,
                  entity,
                  "shell_obb",
                  start,
                  end,
                  ProjectileCollisionQueries.loadedPartHit(
                     shooter, start, end, (a, b) -> ProjectileHitSelection.nearestObb(obbs, a, b, entity.getPickRadius() * 2.0F)
                  )
               );
               if (hit == null) {
                  continue;
               }

               point = hit.point();
               part = hit.part();
            } else {
               if (!entity.getBoundingBox().intersects(queryBounds)) {
                  continue;
               }

               AABB box = entity.getBoundingBox().inflate(shooterOverload ? entity.getPickRadius() : inflation);
               point = ProjectileCollisionQueries.loadedBoxHit(shooter, box, start, end, shooterOverload);
            }

            if (point != null) {
               nearest.consider(entity, point, part);
            }
         }
      }

      if (nearest.target() == null) {
         return null;
      } else {
         EntityHitResult result = new EntityHitResult(nearest.target(), nearest.point());
         OBBHitter.getInstance(shooter)
            .sbw$setProjectileContact(
               new ProjectileContact(nearest.target().getUUID(), shooter.level().getGameTime(), nearest.part() == null ? OBB.Part.EMPTY : nearest.part())
            );
         if (nearest.part() != null) {
            emitObbHitEffects(shooter, result);
         }

         return result;
      }
   }

   private static boolean isHiddenCrew(Entity entity, Entity shooter) {
      return shooter instanceof Projectile
         && entity.getVehicle() instanceof VehicleEntity vehicle
         && !vehicle.enableAABB()
         && (vehicle.hidePassenger(entity) || vehicle.isEnclosed(entity))
         && !vehicle.exposesPassengerToFire(entity);
   }

   private static boolean isNarrowAtgm(Entity entity, Entity shooter) {
      return shooter instanceof Projectile && !(shooter instanceof WireGuideMissileEntity) && entity instanceof WireGuideMissileEntity;
   }

   private static void emitObbHitEffects(Entity shooter, EntityHitResult hitResult) {
      if (shooter.level() instanceof ServerLevel serverLevel && shooter.getDeltaMovement().lengthSqr() > 0.01 && shooter instanceof Projectile) {
         Vec3 hitPos = hitResult.getLocation();
         shooter.level().playSound(null, BlockPos.containing(hitPos), (SoundEvent)ModSounds.HIT.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
         ParticleTool.sendParticle(
            serverLevel, (SimpleParticleType)ModParticleTypes.FIRE_STAR.get(), hitPos.x, hitPos.y, hitPos.z, 2, 0.0, 0.0, 0.0, 0.2, false
         );
         ParticleTool.sendParticle(serverLevel, ParticleTypes.SMOKE, hitPos.x, hitPos.y, hitPos.z, 2, 0.0, 0.0, 0.0, 0.01, false);
      }
   }
}
