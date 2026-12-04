package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.atsuishio.superbwarfare.tools.CustomExplosion;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.RangeTool;
import com.atsuishio.superbwarfare.tools.blast.TntBlast;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PtkmProjectileEntity extends FastThrowableProjectile implements BasicGeoProjectileEntity {
   @NotNull
   public static final PtkmProjectileEntity.Companion Companion = new PtkmProjectileEntity.Companion(null);
   private int shootTime;
   @Nullable
   private Entity target;

   public PtkmProjectileEntity(@NotNull EntityType<? extends PtkmProjectileEntity> type, @NotNull Level level) {
      super(type, level);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      this.shootTime = 3;
      this.setDamageValue(((Number)ExplosionConfig.PTKM_1R_PROJECTILE_HIT_DAMAGE.get()).intValue());
      this.setExplosionDamageValue(((Number)ExplosionConfig.PTKM_1R_PROJECTILE_EXPLOSION_DAMAGE.get()).intValue());
      this.setExplosionRadiusValue(((Number)ExplosionConfig.PTKM_1R_PROJECTILE_EXPLOSION_RADIUS.get()).intValue());
   }

   public PtkmProjectileEntity(@Nullable LivingEntity entity, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(level, "level");
      Object var10001 = ModEntities.PTKM_PROJECTILE.get();
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      super((EntityType<? extends ThrowableItemProjectile>)var10001, (Entity)entity, level);
      this.shootTime = 3;
      this.setDamageValue(((Number)ExplosionConfig.PTKM_1R_PROJECTILE_HIT_DAMAGE.get()).intValue());
      this.setExplosionDamageValue(((Number)ExplosionConfig.PTKM_1R_PROJECTILE_EXPLOSION_DAMAGE.get()).intValue());
      this.setExplosionRadiusValue(((Number)ExplosionConfig.PTKM_1R_PROJECTILE_EXPLOSION_RADIUS.get()).intValue());
   }

   @NotNull
   protected Item getDefaultItem() {
      Object var10000 = ModItems.PTKM_1R.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (Item)var10000;
   }

   public boolean isPickable() {
      return !this.isRemoved();
   }

   public void onHitEntity(@NotNull EntityHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      super.onHitEntity(result);
      if (this.level() instanceof ServerLevel) {
         Entity entity = result.getEntity();
         Entity owner = this.getOwner();
         if (owner != null && Intrinsics.areEqual(entity, owner.getVehicle())) {
            return;
         }

         if (this.target != null && super.tickCount > this.shootTime) {
            RegistryAccess var4 = this.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var4, "registryAccess(...)");
            DamageHandlerKt.forceHurt(entity, ModDamageTypes.causeProjectileHitDamage(var4, (Entity)this, owner), this.getDamageValue());
         } else {
            RegistryAccess var10001 = this.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
            DamageHandlerKt.forceHurt(entity, ModDamageTypes.causeProjectileHitDamage(var10001, (Entity)this, owner), this.getDamageValue() / 25.0F);
         }

         if (entity instanceof LivingEntity) {
            ((LivingEntity)entity).invulnerableTime = 0;
         }

         Vec3 var5 = result.getLocation();
         Intrinsics.checkNotNullExpressionValue(var5, "getLocation(...)");
         this.explode(var5);
         this.discard();
      }
   }

   public void onHitBlock(@NotNull BlockHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      super.onHitBlock(result);
      if (this.level() instanceof ServerLevel) {
         Vec3 var10001 = result.getLocation();
         Intrinsics.checkNotNullExpressionValue(var10001, "getLocation(...)");
         this.explode(var10001);
         this.discard();
      }
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.isRemoved()) {
         this.largeTrail();
         if (this.target != null) {
            if (super.tickCount == this.shootTime) {
               Entity var10000 = this.target;
               Intrinsics.checkNotNull(this.target);
               Vec3 targetVel = var10000.getDeltaMovement();
               Vec3 var8 = this.position();
               Intrinsics.checkNotNullExpressionValue(var8, "position(...)");
               Entity var10001 = this.target;
               Intrinsics.checkNotNull(this.target);
               Vec3 var18 = var10001.getBoundingBox().getCenter();
               Intrinsics.checkNotNullExpressionValue(var18, "getCenter(...)");
               Intrinsics.checkNotNull(targetVel);
               Vec3 targetVec = RangeTool.calculateFiringSolution(var8, var18, targetVel, 15.0, 0.05);
               this.setDeltaMovement(targetVec.scale(15.0));
               Level level = this.level();
               if (level instanceof ServerLevel) {
                  ((ServerLevel)level)
                     .playSound(null, BlockPos.containing((Position)this.position()), (SoundEvent)ModSounds.EXPLOSION_AIR.get(), SoundSource.BLOCKS, 8.0F, 1.0F);
                  Vec3 var19 = this.position();
                  Intrinsics.checkNotNullExpressionValue(var19, "position(...)");
                  ParticleTool.spawnSmallExplosionParticles$default(level, var19, false, 4, null);
                  ServerLevel var9 = (ServerLevel)level;
                  SimpleParticleType var20 = ParticleTypes.LARGE_SMOKE;
                  Intrinsics.checkNotNullExpressionValue(ParticleTypes.LARGE_SMOKE, "LARGE_SMOKE");
                  ParticleTool.sendParticle(
                     var9, (ParticleOptions)var20, this.position().x, this.position().y, this.position().z, 40, 0.5, 0.25, 0.5, 0.01, true
                  );
                  ServerLevel var10 = (ServerLevel)level;
                  SimpleParticleType var21 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
                  Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
                  ParticleTool.sendParticle(
                     var10, (ParticleOptions)var21, this.position().x, this.position().y, this.position().z, 30, 0.5, 0.25, 0.5, 0.005, true
                  );
                  PtkmProjectileEntity.Companion var11 = Companion;
                  var10001 = (Entity)this;
                  ServerLevel var10004 = (ServerLevel)level;
                  SimpleParticleType var10005 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
                  Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
                  var11.spawnDirectionalParticles(var10001, 55, 3.25, var10004, var10005);
                  PtkmProjectileEntity.Companion var12 = Companion;
                  var10001 = (Entity)this;
                  var10004 = (ServerLevel)level;
                  var10005 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
                  Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
                  var12.spawnDirectionalParticles(var10001, 50, 3.0, var10004, var10005);
                  PtkmProjectileEntity.Companion var13 = Companion;
                  var10001 = (Entity)this;
                  var10004 = (ServerLevel)level;
                  var10005 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
                  Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
                  var13.spawnDirectionalParticles(var10001, 45, 2.75, var10004, var10005);
                  PtkmProjectileEntity.Companion var14 = Companion;
                  var10001 = (Entity)this;
                  var10004 = (ServerLevel)level;
                  var10005 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
                  Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
                  var14.spawnDirectionalParticles(var10001, 40, 2.5, var10004, var10005);
                  int count = 8;
                  float i = 0.0F;

                  while (true) {
                     Entity var10002 = this.target;
                     Intrinsics.checkNotNull(this.target);
                     if (!(i < this.distanceTo(var10002))) {
                        for (float j = 0.0F; j < 16.0F; j += 0.5F) {
                           ServerLevel var17 = (ServerLevel)level;
                           SimpleParticleType var30 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
                           Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
                           ParticleTool.sendParticle(
                              var17,
                              (ParticleOptions)var30,
                              this.position().x + j * this.getDeltaMovement().scale(-1.0).normalize().x,
                              this.position().y + j * this.getDeltaMovement().scale(-1.0).normalize().y,
                              this.position().z + j * this.getDeltaMovement().scale(-1.0).normalize().z,
                              RangesKt.coerceIn(--count, 2, 8),
                              0.25,
                              0.25,
                              0.25,
                              0.0025,
                              true
                           );
                        }
                        break;
                     }

                     ServerLevel var15 = (ServerLevel)level;
                     SimpleParticleType var26 = ParticleTypes.CLOUD;
                     Intrinsics.checkNotNullExpressionValue(ParticleTypes.CLOUD, "CLOUD");
                     ParticleTool.sendParticle(
                        var15,
                        (ParticleOptions)var26,
                        this.position().x + i * this.getDeltaMovement().normalize().x,
                        this.position().y + i * this.getDeltaMovement().normalize().y,
                        this.position().z + i * this.getDeltaMovement().normalize().z,
                        RangesKt.coerceIn(--count, 2, 8),
                        0.25,
                        0.25,
                        0.25,
                        0.0025,
                        true
                     );
                     ServerLevel var16 = (ServerLevel)level;
                     SimpleParticleType var28 = ParticleTypes.FLAME;
                     Intrinsics.checkNotNullExpressionValue(ParticleTypes.FLAME, "FLAME");
                     ParticleTool.sendParticle(
                        var16,
                        (ParticleOptions)var28,
                        this.position().x + i * this.getDeltaMovement().normalize().x,
                        this.position().y + i * this.getDeltaMovement().normalize().y,
                        this.position().z + i * this.getDeltaMovement().normalize().z,
                        RangesKt.coerceIn(--count, 2, 8),
                        0.25,
                        0.25,
                        0.25,
                        0.0025,
                        true
                     );
                     i += 0.5F;
                  }
               }
            }
         } else if (super.tickCount > 100) {
            Vec3 var32 = this.position();
            Intrinsics.checkNotNullExpressionValue(var32, "position(...)");
            this.explode(var32);
         }
      }
   }

   public final void explode(@NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      CustomExplosion.Builder var10000 = new CustomExplosion.Builder((Entity)this);
      RegistryAccess var10001 = this.level().registryAccess();
      Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
      var10000.damageSource(ModDamageTypes.causeCustomExplosionDamage(var10001, (Entity)this, this.getOwner()))
         .damage(this.getExplosionDamageValue())
         .radius(this.getExplosionRadiusValue())
         .position(pos)
         .withParticleType(ParticleTool.ParticleType.MEDIUM)
         .particlePosition(pos)
         .tntEquivalent(TntBlast.configuredCharge((Entity)this, ExplosionConfig.PTKM_1R_PROJECTILE_TNT_EQUIVALENT_KG, "superbwarfare:ptkm_projectile"))
         .explode();
   }

   public final void setShootTime(int time) {
      this.shootTime = time;
   }

   public final void setTarget(@Nullable Entity entity) {
      this.target = entity;
   }

   @Override
   public void largeTrail() {
      if (this.level().isClientSide && super.tickCount > 0) {
         double l = this.getDeltaMovement().length();

         for (double i = 0.0; i < l; i++) {
            Vec3 startPos = new Vec3(super.xo, super.yo, super.zo);
            Vec3 pos = startPos.add(this.getDeltaMovement().normalize().scale(-i));
            this.level().addParticle((ParticleOptions)ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.x, pos.y, pos.z, 0.0, 0.0, 0.0);
         }
      }
   }

   @Override
   public boolean isFastMoving() {
      return false;
   }

   @NotNull
   @Override
   public ResourceLocation getModel() {
      return BedrockModelLoader.INSTANCE.getPTKM_PROJECTILE_MODEL();
   }

   @Nullable
   @Override
   public ResourceLocation getAnimation() {
      return BasicGeoProjectileEntity.DefaultImpls.getAnimation(this);
   }

   @Nullable
   @Override
   public BasicProjectileAnimationInstance<?> getAnimationInstance() {
      return BasicGeoProjectileEntity.DefaultImpls.getAnimationInstance(this);
   }

   @Nullable
   @Override
   public ResourceLocation getEmissiveTexture() {
      return BasicGeoProjectileEntity.DefaultImpls.getEmissiveTexture(this);
   }

   @Override
   public int getHiddenTicks() {
      return BasicGeoProjectileEntity.DefaultImpls.getHiddenTicks(this);
   }

   @Override
   public int getFlareHiddenTicks() {
      return BasicGeoProjectileEntity.DefaultImpls.getFlareHiddenTicks(this);
   }

      public static final class Companion {
      private Companion() {
      }

      public final void spawnDirectionalParticles(
         @NotNull Entity projectile, int count, double radius, @NotNull ServerLevel level, @NotNull SimpleParticleType particle
      ) {
         Intrinsics.checkNotNullParameter(projectile, "projectile");
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(particle, "particle");
         Vec3 deltaMovement = projectile.getDeltaMovement();
         Vec3 direction = deltaMovement.normalize();
         Vec3 position = projectile.position();
         Intrinsics.checkNotNull(direction);
         Vec3 randomPerp = this.getRandomPerpendicular(direction);
         Vec3 u = randomPerp.normalize();
         Vec3 v = direction.cross(u).normalize();
         Intrinsics.checkNotNull(position);
         Intrinsics.checkNotNull(u);
         Intrinsics.checkNotNull(v);
         this.spawnCircularParticles(level, position, u, v, count, radius, particle);
      }

      private final Vec3 getRandomPerpendicular(Vec3 dir) {
         Vec3 candidate1 = new Vec3(dir.y, -dir.x, 0.0);
         return candidate1.lengthSqr() > 1.0E-4 ? candidate1 : new Vec3(0.0, dir.z, -dir.y);
      }

      private final void spawnCircularParticles(ServerLevel level, Vec3 center, Vec3 u, Vec3 v, int count, double radius, SimpleParticleType particle) {
         for (int i = 0; i < count; i++) {
            double theta = (Math.PI * 2) * i / count;
            double xOffset = radius * (Math.cos(theta) * u.x + Math.sin(theta) * v.x);
            double yOffset = radius * (Math.cos(theta) * u.y + Math.sin(theta) * v.y);
            double zOffset = radius * (Math.cos(theta) * u.z + Math.sin(theta) * v.z);
            Vec3 pos = center.add(xOffset, yOffset, zOffset);
            Intrinsics.checkNotNull(pos);
            this.spawnParticle(level, pos, particle);
         }
      }

      private final void spawnParticle(ServerLevel level, Vec3 pos, SimpleParticleType particle) {
         ParticleTool.sendParticle(level, (ParticleOptions)particle, pos.x, pos.y, pos.z, 1, 0.02, 0.02, 0.02, 1.0E-4, true);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
