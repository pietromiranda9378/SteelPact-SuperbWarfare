package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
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

public class RpgRocketStandardEntity extends FastThrowableProjectile implements BasicGeoProjectileEntity {
   public RpgRocketStandardEntity(@NotNull EntityType<? extends RpgRocketStandardEntity> type, @NotNull Level level) {
      super(type, level);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      super.noCulling = true;
      this.setDurability(50);
      this.setDamageValue(340.0F);
      this.setExplosionDamageValue(80.0F);
      this.setExplosionRadiusValue(5.0F);
      this.setGravityValue(0.015F);
   }

   public RpgRocketStandardEntity(
      @NotNull EntityType<? extends ThrowableItemProjectile> pEntityType,
      double pX,
      double pY,
      double pZ,
      @NotNull Level pLevel,
      float damage,
      float explosionDamage,
      float explosionRadius
   ) {
      super(pEntityType, pX, pY, pZ, pLevel);
      Intrinsics.checkNotNullParameter(pEntityType, "pEntityType");
      Intrinsics.checkNotNullParameter(pLevel, "pLevel");
      super.noCulling = true;
      this.setDurability(50);
      this.setDamageValue(damage);
      this.setExplosionDamageValue(explosionDamage);
      this.setExplosionRadiusValue(explosionRadius);
      this.setGravityValue(0.015F);
   }

   @NotNull
   protected Item getDefaultItem() {
      Object var10000 = ModItems.RPG_ROCKET_STANDARD.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (Item)var10000;
   }

   public void onHitBlock(@NotNull BlockHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      super.onHitBlock(result);
      if (this.level() instanceof ServerLevel) {
         this.destroyBlock(result);
      }
   }

   protected void onHitEntity(@NotNull EntityHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      super.onHitEntity(result);
      Entity entity = result.getEntity();
      Entity owner = this.getOwner();
      if (owner == null || owner.getVehicle() == null || !Intrinsics.areEqual(entity, owner.getVehicle())) {
         if (this.level() instanceof ServerLevel) {
            RegistryAccess var10001 = this.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
            DamageHandlerKt.forceHurt(entity, ModDamageTypes.causeProjectileHitDamage(var10001, (Entity)this, owner), this.getDamageValue());
            if (entity instanceof LivingEntity) {
               ((LivingEntity)entity).invulnerableTime = 0;
            }

            Vec3 var4 = result.getLocation();
            Intrinsics.checkNotNullExpressionValue(var4, "getLocation(...)");
            this.causeExplode(var4);
            this.discard();
         }
      }
   }

   @Override
   public boolean interpolatesFlight() {
      return true;
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.isRemoved()) {
         this.mediumTrail();
         if (super.tickCount == 3) {
            Level level = this.level();
            if (level instanceof ServerLevel var10000) {
               SimpleParticleType var10001 = ParticleTypes.CLOUD;
               Intrinsics.checkNotNullExpressionValue(ParticleTypes.CLOUD, "CLOUD");
               ParticleTool.sendParticle(var10000, (ParticleOptions)var10001, super.xo, super.yo, super.zo, 15, 0.8, 0.8, 0.8, 0.01, true);
               ServerLevel var2 = (ServerLevel)level;
               var10001 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
               Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
               ParticleTool.sendParticle(var2, (ParticleOptions)var10001, super.xo, super.yo, super.zo, 10, 0.8, 0.8, 0.8, 0.01, true);
            }
         }

         if (super.tickCount > 2) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.03, 1.03, 1.03));
         }
      }
   }

   @NotNull
   @Override
   public SoundEvent getSound() {
      Object var10000 = ModSounds.ROCKET_FLY.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (SoundEvent)var10000;
   }

   @Override
   public float getVolume() {
      return 0.2F;
   }

   @NotNull
   @Override
   public ResourceLocation getModel() {
      return BedrockModelLoader.INSTANCE.getRPG_ROCKET_STANDARD_MODEL();
   }

   @Override
   public int getHiddenTicks() {
      return 1;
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
   public int getFlareHiddenTicks() {
      return BasicGeoProjectileEntity.DefaultImpls.getFlareHiddenTicks(this);
   }
}
