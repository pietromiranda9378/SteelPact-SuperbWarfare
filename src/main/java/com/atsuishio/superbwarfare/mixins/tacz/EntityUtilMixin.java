package com.atsuishio.superbwarfare.mixins.tacz;

import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries;
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionTarget;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.diagnostics.ProjectileHitDiagnostics;
import com.atsuishio.superbwarfare.entity.OBBEntity;
import com.atsuishio.superbwarfare.init.ModParticleTypes;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.tools.OBB;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.world.phys.ProjectileHitSelection;
import com.tacz.guns.entity.EntityKineticBullet.EntityResult;
import com.tacz.guns.util.EntityUtil;
import com.tacz.guns.util.HitboxHelper;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityUtil.class)
public class EntityUtilMixin {
   @Inject(
      method = "getHitResult(Lnet/minecraft/world/entity/projectile/Projectile;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Lcom/tacz/guns/entity/EntityKineticBullet$EntityResult;",
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void getHitResult(Projectile bulletEntity, Entity entity, Vec3 startVec, Vec3 endVec, CallbackInfoReturnable<EntityResult> cir) {
      if (!entity.level().isClientSide && entity instanceof ProjectileCollisionTarget detailed && detailed.usesDetailedProjectileCollision()) {
         ProjectileCollisionTarget.Hit hit = ProjectileHitDiagnostics.query(
            bulletEntity,
            entity,
            "tacz_detailed",
            startVec,
            endVec,
            ProjectileCollisionQueries.loadedPartHit(bulletEntity, startVec, endVec, detailed::clipProjectile)
         );
         cir.setReturnValue(hit == null ? null : new EntityResult(entity, hit.point(), false));
      } else {
         if (entity instanceof OBBEntity obbEntity && !obbEntity.enableAABB()) {
            List<OBB> boxes = obbEntity.getOBBs();
            ProjectileCollisionTarget.Hit hit = ProjectileHitDiagnostics.query(
               bulletEntity,
               entity,
               "tacz_obb",
               startVec,
               endVec,
               ProjectileCollisionQueries.loadedPartHit(bulletEntity, startVec, endVec, (from, to) -> ProjectileHitSelection.nearestObb(boxes, from, to, 0.0))
            );
            cir.setReturnValue(hit == null ? null : new EntityResult(entity, hit.point(), false));
            if (hit != null
               && ProjectileProfiles.profileId(bulletEntity) == null
               && bulletEntity.level() instanceof ServerLevel serverLevel
               && bulletEntity.getDeltaMovement().lengthSqr() > 0.01) {
               Vec3 hitPos = hit.point();
               bulletEntity.level().playSound(null, BlockPos.containing(hitPos), (SoundEvent)ModSounds.HIT.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
               ParticleTool.sendParticle(
                  serverLevel, (SimpleParticleType)ModParticleTypes.FIRE_STAR.get(), hitPos.x, hitPos.y, hitPos.z, 2, 0.0, 0.0, 0.0, 0.2, false
               );
               ParticleTool.sendParticle(serverLevel, ParticleTypes.SMOKE, hitPos.x, hitPos.y, hitPos.z, 2, 0.0, 0.0, 0.0, 0.01, false);
            }
         }
      }
   }

   @Redirect(
      method = "getHitResult",
      at = @At(value = "INVOKE", target = "Ljava/util/Optional;orElse(Ljava/lang/Object;)Ljava/lang/Object;"),
      remap = false,
      require = 1,
      allow = 1
   )
   private static Object sbw$loadedBoxContact(Optional<?> clipped, Object missing, Projectile round, Entity target, Vec3 start, Vec3 end) {
      Object original = clipped.orElse(null);
      if (original instanceof Vec3 point && ProjectileCollisionQueries.permitsContact(round, point)) {
         return point;
      } else if (original == null && ProjectileCollisionQueries.allowsInteraction(round.level(), start.x, start.z)) {
         return missing;
      } else {
         AABB box = HitboxHelper.getFixedBoundingBox(target, round.getOwner());
         return original == null && !box.contains(start) ? missing : ProjectileCollisionQueries.loadedBoxHit(round, box, start, end, false);
      }
   }
}
