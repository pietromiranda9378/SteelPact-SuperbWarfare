package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.api.projectile.FarProjectileSimulation;
import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.atsuishio.superbwarfare.tools.CustomExplosion;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.ProjectileToolKt;
import com.atsuishio.superbwarfare.tools.blast.TntBlast;
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class RgoGrenadeEntity extends FastThrowableProjectile implements BasicGeoProjectileEntity {
   public RgoGrenadeEntity(@NotNull EntityType<? extends RgoGrenadeEntity> type, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      super(type, level);
      super.noCulling = true;
      this.setExplosionDamageValue(((Number)ExplosionConfig.RGO_GRENADE_EXPLOSION_DAMAGE.get()).intValue());
      this.setExplosionRadiusValue(((Number)ExplosionConfig.RGO_GRENADE_EXPLOSION_RADIUS.get()).intValue());
   }

   public RgoGrenadeEntity(@NotNull EntityType<? extends RgoGrenadeEntity> type, double x, double y, double z, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      super(type, x, y, z, level);
      super.noCulling = true;
      this.setExplosionDamageValue(((Number)ExplosionConfig.RGO_GRENADE_EXPLOSION_DAMAGE.get()).intValue());
      this.setExplosionRadiusValue(((Number)ExplosionConfig.RGO_GRENADE_EXPLOSION_RADIUS.get()).intValue());
   }

   public RgoGrenadeEntity(@Nullable LivingEntity entity, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(level, "level");
      Object var10001 = ModEntities.RGO_GRENADE.get();
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      super((EntityType<? extends ThrowableItemProjectile>)var10001, (Entity)entity, level);
      super.noCulling = true;
      this.setExplosionDamageValue(((Number)ExplosionConfig.RGO_GRENADE_EXPLOSION_DAMAGE.get()).intValue());
      this.setExplosionRadiusValue(((Number)ExplosionConfig.RGO_GRENADE_EXPLOSION_RADIUS.get()).intValue());
   }

   public RgoGrenadeEntity(@Nullable LivingEntity entity, @NotNull Level level, int life) {
      Intrinsics.checkNotNullParameter(level, "level");
      this(entity, level);
      this.setLifeValue(life);
   }

   private final void stampConfiguredCharge() {
      TntEquivalents.set((Entity)this, TntBlast.configuredCharge((Entity)this, ExplosionConfig.RGO_GRENADE_TNT_EQUIVALENT_KG, "superbwarfare:rgo_grenade"));
   }

   @NotNull
   @Override
   public CustomExplosion.Builder buildExplosion(@NotNull Vec3 vec3) {
      Intrinsics.checkNotNullParameter(vec3, "vec3");
      this.stampConfiguredCharge();
      return super.buildExplosion(vec3);
   }

   @NotNull
   protected Item getDefaultItem() {
      Object var10000 = ModItems.RGO_GRENADE.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (Item)var10000;
   }

   @Override
   protected void onHit(@NotNull HitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      if (result.getType() != Type.MISS && FarProjectileSimulation.isBelowBedrock(this.level(), result.getLocation().y)) {
         this.discard();
      } else {
         if (this.level() instanceof ServerLevel) {
            Type var10000 = result.getType();
            switch (var10000 == null ? -1 : RgoGrenadeEntity.WhenMappings.$EnumSwitchMapping$0[var10000.ordinal()]) {
               case 1:
                  BlockHitResult blockResult = (BlockHitResult)result;
                  BlockPos resultPos = blockResult.getBlockPos();
                  BlockState state = this.level().getBlockState(resultPos);
                  Block block = state.getBlock();
                  if (block instanceof BellBlock) {
                     ((BellBlock)block).attemptToRing(this.level(), resultPos, blockResult.getDirection());
                  }

                  this.stampConfiguredCharge();
                  ProjectileToolKt.customExplode(this, this.getExplosionDamageValue(), this.getExplosionRadiusValue(), 1.2F);
                  break;
               case 2:
                  EntityHitResult entityResult = (EntityHitResult)result;
                  Entity entity = entityResult.getEntity();
                  if (this.getOwner() != null) {
                     Entity var8 = this.getOwner();
                     Intrinsics.checkNotNull(var8);
                     if (var8.getVehicle() != null) {
                        Entity var10001 = this.getOwner();
                        Intrinsics.checkNotNull(var10001);
                        if (entity == var10001.getVehicle()) {
                           return;
                        }
                     }
                  }

                  if (!(entity instanceof DroneEntity)) {
                     this.stampConfiguredCharge();
                     ProjectileToolKt.customExplode(this, this.getExplosionDamageValue(), this.getExplosionRadiusValue(), 1.2F);
                  }
            }
         }
      }
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.isRemoved()) {
         Level var2 = this.level();
         ServerLevel var10000 = var2 instanceof ServerLevel ? (ServerLevel)var2 : null;
         if ((var2 instanceof ServerLevel ? (ServerLevel)var2 : null) != null) {
            ServerLevel level = var10000;
            SimpleParticleType var10001 = ParticleTypes.SMOKE;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.SMOKE, "SMOKE");
            ParticleTool.sendParticle(level, (ParticleOptions)var10001, super.xo, super.yo, super.zo, 1, 0.0, 0.0, 0.0, 0.01, true);
            if (this.isInFluidType()) {
               this.setDeltaMovement(this.getDeltaMovement().scale(0.75));
            }
         }
      }
   }

   @NotNull
   @Override
   public ResourceLocation getModel() {
      return BedrockModelLoader.INSTANCE.getRGO_GRENADE_MODEL();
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

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[Type.values().length];

         try {
            var0[Type.BLOCK.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[Type.ENTITY.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
