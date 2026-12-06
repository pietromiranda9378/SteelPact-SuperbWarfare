package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.api.projectile.ProjectileTrailProviders;
import com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals;
import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SmallRocketEntity extends FastThrowableProjectile implements BasicGeoProjectileEntity {
   public SmallRocketEntity(@NotNull EntityType<? extends SmallRocketEntity> type, @NotNull Level level) {
      super(type, level);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      super.noCulling = true;
      this.setDamageValue(140.0F);
      this.setExplosionDamageValue(60.0F);
      this.setExplosionRadiusValue(5.0F);
      this.setDurability(20);
   }

   @NotNull
   @Override
   public ResourceLocation getModel() {
      return BedrockModelLoader.INSTANCE.getSMALL_ROCKET_MODEL();
   }

   @NotNull
   protected Item getDefaultItem() {
      Object var10000 = ModItems.SMALL_ROCKET.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (Item)var10000;
   }

   protected void onHitEntity(@NotNull EntityHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      super.onHitEntity(result);
      Entity entity = result.getEntity();
      Entity owner = this.getOwner();
      if (owner == null || owner.getVehicle() == null || !Intrinsics.areEqual(entity, owner.getVehicle())) {
         if (this.level() instanceof ServerLevel) {
            if (owner instanceof ServerPlayer) {
               this.level().playSound(null, ((ServerPlayer)owner).blockPosition(), (SoundEvent)ModSounds.INDICATION.get(), SoundSource.VOICE, 1.0F, 1.0F);
               MinecraftUtil.sendPacketTo((Player)owner, new ClientIndicatorMessage(0, 5));
            }

            RegistryAccess var10001 = this.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
            DamageHandlerKt.forceHurt(entity, ModDamageTypes.causeProjectileHitDamage(var10001, (Entity)this, this.getOwner()), this.getDamageValue());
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

   public void onHitBlock(@NotNull BlockHitResult blockHitResult) {
      Intrinsics.checkNotNullParameter(blockHitResult, "blockHitResult");
      super.onHitBlock(blockHitResult);
      if (this.level() instanceof ServerLevel) {
         this.destroyBlock(blockHitResult);
      }
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.isRemoved()) {
         this.mediumTrail();
         Level level = this.level();
         if (super.tickCount == 3
            && !ProjectileTrailProviders.suppressesNativeLaunchFx((Entity)this)
            && !FlightRoundVisuals.isEnrolled((Entity)this)
            && level instanceof ServerLevel var10000) {
            SimpleParticleType var10001 = ParticleTypes.CLOUD;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.CLOUD, "CLOUD");
            ParticleTool.sendParticle(var10000, (ParticleOptions)var10001, super.xo, super.yo, super.zo, 15, 0.8, 0.8, 0.8, 0.01, true);
            ServerLevel var2 = (ServerLevel)level;
            var10001 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
            ParticleTool.sendParticle(var2, (ParticleOptions)var10001, super.xo, super.yo, super.zo, 10, 0.8, 0.8, 0.8, 0.01, true);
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

   @Override
   public boolean smoothsBallisticFlight() {
      return !this.hasPhysicalRocketMotor() && this.motionSyncMode() != FastThrowableProjectile.MotionSyncMode.NONE;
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
}
