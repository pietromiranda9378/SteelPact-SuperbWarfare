package com.atsuishio.superbwarfare.mixins.tacz;

import com.atsuishio.superbwarfare.api.aircraft.AircraftProjectileDamage;
import com.atsuishio.superbwarfare.api.aircraft.AircraftProjectileDamageOverride;
import com.atsuishio.superbwarfare.api.projectile.ActiveProjectileReduction;
import com.atsuishio.superbwarfare.api.projectile.FarProjectileAccess;
import com.atsuishio.superbwarfare.api.projectile.FarProjectileSimulation;
import com.atsuishio.superbwarfare.api.projectile.NativeVehicleHitFeedback;
import com.atsuishio.superbwarfare.api.projectile.ProfiledProjectile;
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries;
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionTarget;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactContext;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactResolver;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactResult;
import com.atsuishio.superbwarfare.compat.tacz.TaczAircraftDamage;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.OBBEntity;
import com.atsuishio.superbwarfare.entity.mixin.OBBHitter;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.OBB;
import com.atsuishio.superbwarfare.world.phys.ProjectileContact;
import com.atsuishio.superbwarfare.world.phys.ProjectileHitSelection;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.tacz.guns.entity.EntityKineticBullet", remap = false)
public abstract class EntityKineticBulletMixin extends Projectile implements ProfiledProjectile, AircraftProjectileDamageOverride, FarProjectileAccess {
   @Shadow
   private boolean explosion;
   @Shadow
   private int explosionDelayCount;
   @Shadow
   private int life;
   @Shadow
   private float explosionDamage;
   @Shadow
   private float explosionRadius;
   @Unique
   private ResourceLocation sbw$profileId;
   @Unique
   private ResolvedProjectileProfile sbw$profile;
   @Unique
   private ProjectileImpactResult sbw$impact;

   @Shadow
   public abstract ResourceLocation getAmmoId();

   @Shadow
   public abstract ResourceLocation getGunId();

   @Override
   public double farProjectileExplosionRadius() {
      return this.explosion ? this.explosionRadius : 0.0;
   }

   @Override
   public boolean farProjectileUsesBulletTtl() {
      return !this.explosion;
   }

   @Override
   public boolean farProjectileUsesLoadedFlight() {
      return !this.explosion;
   }

   @Override
   public int farProjectileMaximumLifetimeTicks() {
      return !this.explosion ? 160 : 140;
   }

   @Redirect(
      method = {"m_8119_()V", "tick()V"},
      at = @At(value = "FIELD", target = "Lcom/tacz/guns/entity/EntityKineticBullet;life:I"),
      remap = false,
      require = 1,
      allow = 1
   )
   private int sbw$flightLifetime(@Coerce Object bullet) {
      if (this.explosion) {
         return this.life;
      } else if (this.farProjectileUsesBulletTtl()) {
         int effectiveTtl = ActiveProjectileReduction.effectiveBulletTtlTicks(this.level());
         int cappedLife = Math.min(this.life, effectiveTtl);
         if (this.tickCount >= effectiveTtl) {
            return cappedLife;
         } else if (this.tickCount < cappedLife - 1) {
            return cappedLife;
         } else {
            return !this.level().isClientSide && !FarProjectileSimulation.ignoresNativeExpiry(this) ? cappedLife : Integer.MAX_VALUE;
         }
      } else if (this.tickCount < this.life - 1) {
         return this.life;
      } else {
         return !this.level().isClientSide && !FarProjectileSimulation.ignoresNativeExpiry(this) ? this.life : Integer.MAX_VALUE;
      }
   }

   @Inject(method = "onBulletTick", at = @At("HEAD"), cancellable = true, remap = false)
   private void sbw$unloadedFuse(CallbackInfo callback) {
      if (FarProjectileSimulation.isBelowBedrock(this)) {
         this.discard();
         callback.cancel();
      } else {
         if (this.explosion
            && this.explosionDelayCount <= 0
            && !ProjectileCollisionQueries.allowsEffectCenter(this.level(), this.getX(), this.getY(), this.getZ())) {
            this.discard();
            callback.cancel();
         }
      }
   }

   @Inject(method = "onBulletTick", at = @At("RETURN"), remap = false)
   private void sbw$belowBedrockAfterTick(CallbackInfo callback) {
      if (!this.isRemoved() && FarProjectileSimulation.isBelowBedrock(this)) {
         this.discard();
      }
   }

   @Override
   public String farProjectileAmmoId() {
      ResourceLocation ammo = this.getAmmoId();
      return ammo == null ? null : ammo.toString();
   }

   @Override
   public String farProjectileWeaponId() {
      ResourceLocation gun = this.getGunId();
      return gun == null ? null : gun.toString();
   }

   protected EntityKineticBulletMixin(EntityType<? extends Projectile> type, Level level) {
      super(type, level);
   }

   @Override
   public float aircraftDirectHitDamage(float targetMaxHealth) {
      return TaczAircraftDamage.damageForBullet(this.getAmmoId(), this.getGunId(), this.explosion, this.explosionDamage, this.explosionRadius, targetMaxHealth);
   }

   @Override
   public ResourceLocation getProjectileProfileId() {
      return this.sbw$profileId;
   }

   @Override
   public ResolvedProjectileProfile getResolvedProjectileProfile() {
      return this.sbw$profile;
   }

   @Override
   public void setProjectileProfileId(ResourceLocation id) {
      this.sbw$profileId = id;
      this.sbw$profile = ProjectileProfiles.resolve(id);
   }

   @Override
   public void copyProjectileProfileFrom(ProfiledProjectile source) {
      this.sbw$profileId = source.getProjectileProfileId();
      this.sbw$profile = source.getResolvedProjectileProfile();
   }

   @Inject(method = "onHitEntity", at = @At("HEAD"), cancellable = true, remap = false)
   private void sbw$entityImpact(@Coerce EntityHitResult hit, Vec3 start, Vec3 end, CallbackInfo callback) {
      if (hit.getType() != Type.MISS && FarProjectileSimulation.isBelowBedrock(this.level(), hit.getLocation().y)) {
         this.discard();
         callback.cancel();
      } else if (!this.level().isClientSide) {
         ProjectileCollisionTarget.Hit contact = null;
         if (hit.getEntity() instanceof ProjectileCollisionTarget detailed && detailed.usesDetailedProjectileCollision()) {
            contact = ProjectileCollisionQueries.loadedPartHit(this, start, end, detailed::clipProjectile);
         } else if (hit.getEntity() instanceof OBBEntity obb && !obb.enableAABB()) {
            List<OBB> boxes = obb.getOBBs();
            contact = ProjectileCollisionQueries.loadedPartHit(this, start, end, (from, to) -> ProjectileHitSelection.nearestObb(boxes, from, to, 0.0));
         }

         OBBHitter.getInstance(this)
            .sbw$setProjectileContact(
               new ProjectileContact(hit.getEntity().getUUID(), this.level().getGameTime(), contact == null ? OBB.Part.EMPTY : contact.part())
            );
         if (EliteDiagnostics.isEnabled(this.level())) {
            EliteDiagnostics.record(
               hit.getEntity(),
               "hitreg",
               "tacz_dispatch",
               "projectile",
               this.getUUID(),
               "point",
               hit.getLocation(),
               "start",
               start,
               "end",
               end,
               "part",
               contact == null ? OBB.Part.EMPTY : contact.part(),
               "profile",
               this.sbw$profileId
            );
         }

         if (this.sbw$profileId == null && !this.isRemoved() && hit.getEntity() instanceof VehicleEntity vehicle) {
            NativeVehicleHitFeedback.accepted(this, vehicle);
         }

         if (AircraftProjectileDamage.isAircraft(hit.getEntity())) {
            if (this.isRemoved()) {
               callback.cancel();
            } else {
               ProjectileImpactResult aircraft = AircraftProjectileDamage.resolve(
                  ProjectileImpactContext.entity(this.getOwner(), this, hit.getEntity(), hit.getLocation())
               );
               if (aircraft != null && !aircraft.continuesDefaultPipeline()) {
                  if (aircraft.consumesProjectile()) {
                     this.discard();
                  }

                  callback.cancel();
               }
            }
         } else if (this.sbw$profileId != null) {
            if (this.isRemoved()) {
               callback.cancel();
            } else {
               this.sbw$apply(ProjectileImpactContext.entity(this.getOwner(), this, hit.getEntity(), hit.getLocation()), callback);
            }
         }
      }
   }

   @Inject(method = "onHitBlock", at = @At("HEAD"), cancellable = true, remap = false)
   private void sbw$blockImpact(BlockHitResult hit, Vec3 start, Vec3 end, CallbackInfo callback) {
      if (hit.getType() != Type.MISS && FarProjectileSimulation.isBelowBedrock(this.level(), hit.getLocation().y)) {
         this.discard();
         callback.cancel();
      } else {
         if (hit.getType() == Type.BLOCK) {
            ProjectileCollisionQueries.noteBlockContact(this.level(), hit);
         }

         OBBHitter.getInstance(this).sbw$setProjectileContact(null);
         if (this.sbw$profileId != null && !this.level().isClientSide && hit.getType() != Type.MISS) {
            if (this.isRemoved()) {
               callback.cancel();
            } else {
               this.sbw$apply(
                  ProjectileImpactContext.block(
                     this.getOwner(), this, hit.getLocation(), hit.getBlockPos(), this.level().getBlockState(hit.getBlockPos()), hit.getDirection()
                  ),
                  callback
               );
            }
         }
      }
   }

   @Unique
   private void sbw$apply(ProjectileImpactContext context, CallbackInfo callback) {
      if (this.sbw$profile == null) {
         EliteDiagnostics.record(this, "tacz_at", "PROFILE_UNAVAILABLE", "profile", this.sbw$profileId);
         this.discard();
         callback.cancel();
      } else {
         ProjectileImpactResult result = ProjectileImpactResolver.resolve(context);
         EliteDiagnostics.record(
            this,
            "tacz_at",
            "IMPACT_RESOLVED",
            "kind",
            context.getKind(),
            "position",
            context.getHitVec(),
            "profile",
            this.sbw$profileId,
            "disposition",
            result.getDisposition(),
            "outcome",
            result.getPresentationOutcome()
         );
         if (!result.continuesDefaultPipeline()) {
            if (result.consumesProjectile()) {
               this.discard();
            }

            callback.cancel();
         } else {
            this.sbw$impact = result;
            if (result.suppressesDefaultExplosion()) {
               this.explosion = false;
            }

            if (result.getResidualExplosionDamage() != null) {
               this.explosionDamage = result.getResidualExplosionDamage();
            }

            if (result.getResidualExplosionRadius() != null) {
               this.explosionRadius = result.getResidualExplosionRadius();
            }
         }
      }
   }

   @Inject(method = "getDamage", at = @At("HEAD"), cancellable = true, remap = false)
   private void sbw$residualDamage(Vec3 position, CallbackInfoReturnable<Float> callback) {
      if (this.sbw$impact != null && this.sbw$impact.getResidualDamage() != null) {
         callback.setReturnValue(this.sbw$impact.getResidualDamage());
      }
   }

   @Inject(method = {"onHitEntity", "onHitBlock"}, at = @At("RETURN"), remap = false)
   private void sbw$impactFinished(CallbackInfo callback) {
      this.sbw$impact = null;
   }
}
